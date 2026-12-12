// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// `myna verify-hardening`: reports and refuses; it never adds marks or modifies its inputs.
//
// A linker keeps a GNU property only when every input carries it, so one unmarked member drops
// the mark for the whole output. Marks are therefore checked and reported per member, and a
// library's marks are the intersection over its members.
#include "hardening.h"
#include "llvm/ADT/STLExtras.h"
#include "llvm/ADT/SmallString.h"
#include "llvm/ADT/StringExtras.h"
#include "llvm/BinaryFormat/ELF.h"
#include "llvm/BinaryFormat/Magic.h"
#include "llvm/Bitcode/BitcodeReader.h"
#include "llvm/IR/Constants.h"
#include "llvm/IR/LLVMContext.h"
#include "llvm/IR/Metadata.h"
#include "llvm/IR/Module.h"
#include "llvm/Object/Archive.h"
#include "llvm/Object/ELFObjectFile.h"
#include "llvm/Support/Endian.h"
#include "llvm/Support/FileSystem.h"
#include "llvm/Support/JSON.h"
#include "llvm/Support/MemoryBuffer.h"
#include "llvm/Support/Path.h"
#include "llvm/Support/SHA256.h"
#include "llvm/Support/ToolOutputFile.h"
#include "llvm/TargetParser/Triple.h"
#include <set>
#include <utility>
#include <vector>

using namespace llvm;

namespace myna {

char MissingMarks::ID = 0;
void MissingMarks::log(raw_ostream &OS) const { OS << "missing required protection marks"; }
std::error_code MissingMarks::convertToErrorCode() const { return inconvertibleErrorCode(); }

namespace {

enum : unsigned { IBT = 1, SHSTK = 2, BTI = 4, PAC = 8, CET = IBT | SHSTK, AARCH64 = BTI | PAC };

// Names in failure lines and the manifest, forward edge before return edge.
constexpr std::pair<unsigned, const char *> MarkNames[] = {
    {IBT, "ibt"}, {SHSTK, "shstk"}, {BTI, "bti"}, {PAC, "pac-ret"}};

constexpr std::pair<const char *, unsigned> Requirements[] = {
    {"cet=shstk+ibt", CET}, {"cet=ibt", IBT}, {"cet=shstk", SHSTK},
    {"pac-ret", PAC},       {"bti", BTI},     {"pac-ret+bti", AARCH64}};

struct Member {
  std::string Name;
  unsigned Marks = 0;
  // The marks the member's architecture defines; the manifest lists those it lacks.
  unsigned Applicable = 0;
};

struct Library {
  std::string Name, Sha256, Format;
  std::vector<Member> Members;
  std::set<std::string> Producers;
  unsigned marks() const {
    unsigned Marks = CET | AARCH64;
    for (const Member &M : Members)
      Marks &= M.Marks;
    return Marks;
  }
};

Error fail(const Twine &Message) { return createStringError(inconvertibleErrorCode(), Message); }

Error context(const Twine &Prefix, Error E) {
  return E ? fail(Prefix + toString(std::move(E))) : Error::success();
}

std::vector<std::string> names(unsigned Marks) {
  std::vector<std::string> Out;
  for (auto [Mark, Name] : MarkNames)
    if (Marks & Mark)
      Out.push_back(Name);
  return Out;
}

const char *cetName(unsigned Marks) {
  static const char *const Names[] = {"none", "ibt", "shstk", "shstk+ibt"};
  return Names[Marks & CET];
}

const char *aarch64Name(unsigned Marks) {
  static const char *const Names[] = {"none", "bti", "pac-ret", "pac-ret+bti"};
  return Names[(Marks & AARCH64) >> 2];
}

unsigned applicable(const Triple &T) { return T.isX86() ? CET : T.isAArch64() ? AARCH64 : 0; }

// Bitcode carries the protection as module flags; LTO code generation turns them into the note.
Error readBitcode(MemoryBufferRef Buffer, Member &M, std::set<std::string> &Producers) {
  auto Modules = getBitcodeModuleList(Buffer);
  if (!Modules)
    return Modules.takeError();
  auto Producer = getBitcodeProducerString(Buffer);
  if (!Producer)
    return Producer.takeError();
  if (!Producer->empty())
    Producers.insert(*Producer);
  unsigned Marks = Modules->empty() ? 0 : CET | AARCH64;
  for (BitcodeModule &Bitcode : *Modules) {
    LLVMContext Context;
    auto Parsed = Bitcode.getLazyModule(Context, false, false);
    if (!Parsed)
      return Parsed.takeError();
    Module &IR = **Parsed;
    if (Error E = IR.materializeMetadata())
      return E;
    M.Applicable |= applicable(IR.getTargetTriple());
    unsigned Found = 0;
    for (auto [Flag, Mark] : {std::make_pair("cf-protection-branch", IBT),
                              std::make_pair("cf-protection-return", SHSTK),
                              std::make_pair("branch-target-enforcement", BTI),
                              std::make_pair("sign-return-address", PAC)}) {
      auto *Value = mdconst::extract_or_null<ConstantInt>(IR.getModuleFlag(Flag));
      if (Value && !Value->isZero())
        Found |= Mark;
    }
    Marks &= Found;
    if (NamedMDNode *Ident = IR.getNamedMetadata("llvm.ident"))
      for (const MDNode *Node : Ident->operands())
        if (Node->getNumOperands() == 1)
          if (auto *Name = dyn_cast<MDString>(Node->getOperand(0)))
            Producers.insert(Name->getString().str());
  }
  M.Marks = Marks;
  return Error::success();
}

// Properties are padded to the note's alignment: 8 on ELF64, 4 on ELF32 x86, and 8 on AArch64
// ILP32 although it is ELF32.
template <class ELFT>
Error readProperties(ArrayRef<uint8_t> Desc, uint64_t Alignment, unsigned Machine,
                     unsigned &Marks) {
  bool X86 = Machine == ELF::EM_X86_64 || Machine == ELF::EM_386;
  while (!Desc.empty()) {
    if (Desc.size() < 8)
      return fail("malformed GNU property note");
    uint32_t Type = support::endian::read32<ELFT::Endianness>(Desc.data());
    uint32_t Size = support::endian::read32<ELFT::Endianness>(Desc.data() + 4);
    Desc = Desc.drop_front(8);
    if (Size > Desc.size())
      return fail("malformed GNU property note");
    // Processor-specific property types mean something only for their own machine.
    bool Feature = (X86 && Type == ELF::GNU_PROPERTY_X86_FEATURE_1_AND) ||
                   (Machine == ELF::EM_AARCH64 && Type == ELF::GNU_PROPERTY_AARCH64_FEATURE_1_AND);
    if (Feature) {
      if (Size != 4)
        return fail("malformed GNU property note: feature word of " + Twine(Size) + " bytes");
      uint32_t Bits = support::endian::read32<ELFT::Endianness>(Desc.data());
      // IBT/BTI and SHSTK/PAC share bit positions 0 and 1.
      Marks |= X86 ? Bits & CET : (Bits & CET) << 2;
    }
    Desc = Desc.drop_front(std::min<size_t>(alignTo(Size, Alignment), Desc.size()));
  }
  return Error::success();
}

template <class ELFT>
Error readElf(const object::ELFFile<ELFT> &File, Member &M, std::set<std::string> &Producers) {
  static_assert(ELF::GNU_PROPERTY_X86_FEATURE_1_IBT == IBT &&
                ELF::GNU_PROPERTY_X86_FEATURE_1_SHSTK == SHSTK &&
                ELF::GNU_PROPERTY_AARCH64_FEATURE_1_BTI << 2 == BTI &&
                ELF::GNU_PROPERTY_AARCH64_FEATURE_1_PAC << 2 == PAC);
  unsigned Machine = File.getHeader().e_machine;
  M.Applicable = Machine == ELF::EM_X86_64 || Machine == ELF::EM_386 ? CET
                 : Machine == ELF::EM_AARCH64                        ? AARCH64
                                                                     : 0;
  auto Notes = [&](const auto &Header, uint64_t Alignment) -> Error {
    std::vector<ArrayRef<uint8_t>> Properties;
    Error Iteration = Error::success();
    for (const auto &Note : File.notes(Header, Iteration))
      if (Note.getName() == "GNU" && Note.getType() == ELF::NT_GNU_PROPERTY_TYPE_0)
        Properties.push_back(Note.getDesc(Alignment));
    if (Iteration)
      return Iteration;
    for (ArrayRef<uint8_t> Desc : Properties)
      if (Error E = readProperties<ELFT>(Desc, Alignment, Machine, M.Marks))
        return E;
    return Error::success();
  };
  auto Sections = File.sections();
  if (!Sections)
    return Sections.takeError();
  // FatLTO objects: an LTO link uses the embedded bitcode, a plain link the machine code.
  unsigned Embedded = CET | AARCH64;
  for (const auto &Section : *Sections) {
    if (Section.sh_type == ELF::SHT_NOTE) {
      if (Error E = Notes(Section, std::max<uint64_t>(Section.sh_addralign, 4)))
        return E;
      continue;
    }
    auto Name = File.getSectionName(Section);
    if (!Name)
      return Name.takeError();
    if (*Name != ".comment" && *Name != ".llvm.lto")
      continue;
    auto Contents = File.getSectionContents(Section);
    if (!Contents)
      return Contents.takeError();
    StringRef Text = toStringRef(*Contents);
    if (*Name == ".comment") {
      SmallVector<StringRef, 4> Parts;
      Text.split(Parts, '\0', -1, false);
      for (StringRef Part : Parts)
        Producers.insert(Part.str());
      continue;
    }
    Member Bitcode;
    if (Error E = context("embedded bitcode: ",
                          readBitcode(MemoryBufferRef(Text, M.Name), Bitcode, Producers)))
      return E;
    Embedded &= Bitcode.Marks;
  }
  // A linked output stripped of section headers still has its notes in program headers.
  if (Sections->empty()) {
    auto Headers = File.program_headers();
    if (!Headers)
      return Headers.takeError();
    for (const auto &Header : *Headers)
      if (Header.p_type == ELF::PT_NOTE)
        if (Error E = Notes(Header, std::max<uint64_t>(Header.p_align, 4)))
          return E;
  }
  M.Marks &= Embedded;
  return Error::success();
}

Error readObject(MemoryBufferRef Buffer, Member &M, std::set<std::string> &Producers) {
  auto Object = object::ObjectFile::createObjectFile(Buffer);
  if (!Object)
    return Object.takeError();
  const object::ObjectFile *Binary = Object->get();
  if (auto *File = dyn_cast<object::ELF64LEObjectFile>(Binary))
    return readElf(File->getELFFile(), M, Producers);
  if (auto *File = dyn_cast<object::ELF64BEObjectFile>(Binary))
    return readElf(File->getELFFile(), M, Producers);
  if (auto *File = dyn_cast<object::ELF32LEObjectFile>(Binary))
    return readElf(File->getELFFile(), M, Producers);
  return readElf(cast<object::ELF32BEObjectFile>(Binary)->getELFFile(), M, Producers);
}

bool isMachO(file_magic Magic) {
  switch (Magic) {
  case file_magic::macho_object:
  case file_magic::macho_executable:
  case file_magic::macho_fixed_virtual_memory_shared_lib:
  case file_magic::macho_core:
  case file_magic::macho_preload_executable:
  case file_magic::macho_dynamically_linked_shared_lib:
  case file_magic::macho_dynamic_linker:
  case file_magic::macho_bundle:
  case file_magic::macho_dynamically_linked_shared_lib_stub:
  case file_magic::macho_dsym_companion:
  case file_magic::macho_kext_bundle:
  case file_magic::macho_universal_binary:
  case file_magic::macho_file_set:
    return true;
  default:
    return false;
  }
}

Error readMember(MemoryBufferRef Buffer, Member &M, std::set<std::string> &Producers) {
  file_magic Magic = identify_magic(Buffer.getBuffer());
  switch (Magic) {
  case file_magic::bitcode:
    return context("malformed bitcode: ", readBitcode(Buffer, M, Producers));
  case file_magic::elf_relocatable:
  case file_magic::elf_executable:
  case file_magic::elf_shared_object:
    return context("malformed object: ", readObject(Buffer, M, Producers));
  case file_magic::archive:
    return fail("unsupported nested archive");
  default:
    return fail(isMachO(Magic) ? "unsupported Mach-O input; only ELF and LLVM bitcode carry "
                                 "checkable protection marks"
                               : "unsupported input format");
  }
}

Error readArchive(MemoryBufferRef Buffer, Library &L) {
  auto Archive = object::Archive::create(Buffer);
  if (!Archive)
    return context(": malformed archive: ", Archive.takeError());
  if ((*Archive)->isThin())
    return fail(": thin archives are unsupported; provide a regular archive");
  std::vector<object::Archive::Child> Children;
  Error Iteration = Error::success();
  for (const object::Archive::Child &Child : (*Archive)->children(Iteration))
    Children.push_back(Child);
  if (Iteration)
    return context(": malformed archive: ", std::move(Iteration));
  for (const object::Archive::Child &Child : Children) {
    auto Name = Child.getName();
    if (!Name)
      return context(": malformed archive: ", Name.takeError());
    auto Data = Child.getMemoryBufferRef();
    if (!Data)
      return context(": malformed archive: ", Data.takeError());
    // Members that are neither objects nor bitcode carry no code and are never linked.
    if (identify_magic(Data->getBuffer()) == file_magic::unknown)
      continue;
    Member M{Name->str()};
    if (Error E = context("(" + *Name + "): ", readMember(*Data, M, L.Producers)))
      return E;
    L.Members.push_back(std::move(M));
  }
  if (L.Members.empty())
    return fail(": archive has no object members");
  return Error::success();
}

Expected<Library> readLibrary(StringRef Input) {
  auto Buffer = MemoryBuffer::getFile(Input, false, false);
  if (!Buffer)
    return fail(Input + ": cannot read: " + Buffer.getError().message());
  StringRef Bytes = (*Buffer)->getBuffer();
  Library L;
  L.Name = Input.str();
  L.Sha256 = toHex(SHA256::hash(arrayRefFromStringRef(Bytes)), true);
  file_magic Magic = identify_magic(Bytes);
  if (Magic == file_magic::archive) {
    L.Format = "archive";
    if (Error E = context(Input, readArchive((*Buffer)->getMemBufferRef(), L)))
      return std::move(E);
    return std::move(L);
  }
  L.Format = Magic == file_magic::bitcode           ? "bitcode"
             : Magic == file_magic::elf_relocatable ? "elf-relocatable"
             : Magic == file_magic::elf_executable  ? "elf-executable"
                                                    : "elf-shared-object";
  Member M{sys::path::filename(Input).str()};
  if (Error E = context(Input + "(" + M.Name + "): ",
                        readMember((*Buffer)->getMemBufferRef(), M, L.Producers)))
    return std::move(E);
  L.Members.push_back(std::move(M));
  return std::move(L);
}

std::string utf8(StringRef Text) { return json::isUTF8(Text) ? Text.str() : json::fixUTF8(Text); }

Error writeManifest(StringRef Path, ArrayRef<Library> Libraries, unsigned Required) {
  std::string Text;
  raw_string_ostream Stream(Text);
  json::OStream J(Stream, 2);
  J.object([&] {
    J.attribute("schema", 1);
    J.attributeArray("libraries", [&] {
      for (const Library &L : Libraries)
        J.object([&] {
          unsigned Marks = L.marks();
          J.attribute("name", utf8(L.Name));
          J.attribute("sha256", L.Sha256);
          J.attribute("format", L.Format);
          J.attributeObject("marks", [&] {
            J.attribute("cet", cetName(Marks));
            J.attribute("aarch64", aarch64Name(Marks));
          });
          J.attribute("members", static_cast<int64_t>(L.Members.size()));
          J.attributeArray("unmarked", [&] {
            for (const Member &M : L.Members)
              if (unsigned Missing = (M.Applicable | Required) & ~M.Marks)
                J.object([&] {
                  J.attribute("member", utf8(M.Name));
                  J.attributeArray("missing", [&] {
                    for (const std::string &Name : names(Missing))
                      J.value(Name);
                  });
                });
          });
          J.attributeArray("producers", [&] {
            for (const std::string &Producer : L.Producers)
              J.value(utf8(Producer));
          });
        });
    });
  });
  Stream << '\n';
  // Replace the manifest whole, so a reader never sees a partial file.
  SmallString<256> Temporary;
  int FD;
  if (std::error_code EC = sys::fs::createUniqueFile(Path + ".tmp-%%%%%%", FD, Temporary))
    return fail("cannot write manifest " + Path + ": " + EC.message());
  ToolOutputFile File(Temporary, FD);
  File.os() << Text;
  File.os().flush();
  std::error_code EC = File.os().error();
  File.os().clear_error();
  if (!EC)
    EC = sys::fs::rename(Temporary, Path);
  if (EC)
    return fail("cannot write manifest " + Path + ": " + EC.message());
  return Error::success();
}

} // namespace

Error verifyHardening(ArrayRef<std::string> Inputs, StringRef Require, StringRef ManifestPath) {
  unsigned Required = 0;
  if (!Require.empty()) {
    const auto *Found = llvm::find_if(Requirements, [&](auto R) { return Require == R.first; });
    if (Found == std::end(Requirements))
      return fail("unknown --require value '" + Require +
                  "'; expected cet=shstk+ibt, cet=ibt, cet=shstk, pac-ret, bti or pac-ret+bti");
    Required = Found->second;
  }
  for (const std::string &Input : Inputs) {
    bool Same = false;
    if (!ManifestPath.empty() && !sys::fs::equivalent(Input, ManifestPath, Same) && Same)
      return fail(ManifestPath + ": manifest would overwrite an input");
  }
  // Every input is read before anything is reported, so unsupported input never half-passes.
  std::vector<Library> Libraries;
  for (const std::string &Input : Inputs) {
    auto L = readLibrary(Input);
    if (!L)
      return L.takeError();
    Libraries.push_back(std::move(*L));
  }
  if (!ManifestPath.empty())
    if (Error E = writeManifest(ManifestPath, Libraries, Required))
      return E;
  bool Missing = false;
  for (const Library &L : Libraries) {
    unsigned Marks = L.marks();
    size_t Unmarked = llvm::count_if(
        L.Members, [&](const Member &M) { return (M.Applicable | Required) & ~M.Marks; });
    outs() << L.Name << ": cet=" << cetName(Marks) << " aarch64=" << aarch64Name(Marks)
           << " members=" << L.Members.size() << " unmarked=" << Unmarked << '\n';
  }
  outs().flush();
  for (const Library &L : Libraries)
    for (const Member &M : L.Members)
      if (unsigned Lacking = Required & ~M.Marks) {
        errs() << "myna: " << L.Name << '(' << M.Name << "): missing "
               << llvm::join(names(Lacking), ", ") << '\n';
        Missing = true;
      }
  if (Missing)
    return make_error<MissingMarks>();
  return Error::success();
}

} // namespace myna
