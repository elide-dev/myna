// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// `myna verify-hardening`: reports and refuses; it never adds marks or modifies its inputs.
//
// A linker keeps a GNU property only when every input carries it, so one unmarked member drops
// the mark for the whole output. Marks are therefore checked and reported per member, and a
// library's marks are the intersection over its members.
#include "hardening.h"
#include "llvm/ADT/STLExtras.h"
#include "llvm/ADT/ScopeExit.h"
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
#include "llvm/Support/AArch64AttributeParser.h"
#include "llvm/Support/CrashRecoveryContext.h"
#include "llvm/Support/Endian.h"
#include "llvm/Support/FileSystem.h"
#include "llvm/Support/JSON.h"
#include "llvm/Support/MathExtras.h"
#include "llvm/Support/MemoryBuffer.h"
#include "llvm/Support/Path.h"
#include "llvm/Support/SHA256.h"
#include "llvm/Support/ToolOutputFile.h"
#include "llvm/TargetParser/Triple.h"
#include <chrono>
#include <condition_variable>
#include <cstdio>
#include <mutex>
#include <set>
#include <thread>
#include <unistd.h>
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
Error parseBitcode(MemoryBufferRef Buffer, Member &M, std::set<std::string> &Producers) {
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
    // Code generation reads only its own architecture's flags: the CET flags on x86, the branch
    // protection flags on AArch64. A module for any other architecture, or with no triple, has no
    // architecture to generate the protection for, so its flags are no mark.
    unsigned Architecture = applicable(IR.getTargetTriple());
    M.Applicable |= Architecture;
    unsigned Found = 0;
    for (auto [Flag, Mark] : {std::make_pair("cf-protection-branch", IBT),
                              std::make_pair("cf-protection-return", SHSTK),
                              std::make_pair("branch-target-enforcement", BTI),
                              std::make_pair("sign-return-address", PAC)}) {
      Metadata *Value = IR.getModuleFlag(Flag);
      if (!Value)
        continue;
      // Code generation reads these flags as integers; any other value is no flag it understands.
      auto *Integer = mdconst::dyn_extract<ConstantInt>(Value);
      if (!Integer)
        return fail(Twine("module flag '") + Flag + "' is not an integer");
      if (!Integer->isZero())
        Found |= Mark;
    }
    Marks &= Found & Architecture;
    if (NamedMDNode *Ident = IR.getNamedMetadata("llvm.ident"))
      for (const MDNode *Node : Ident->operands())
        if (Node->getNumOperands() == 1)
          if (auto *Name = dyn_cast<MDString>(Node->getOperand(0)))
            Producers.insert(Name->getString().str());
  }
  M.Marks = Marks;
  return Error::success();
}

// Some malformed modules make LLVM's bitcode reader run for a very long time without failing. The
// reader cannot be interrupted, so a watchdog thread ends the whole process, with status 2 and the
// module's name, when one read outlasts its limit. Nothing has been reported or written by then:
// every input is read before the report and the manifest.
#ifdef MYNA_LLVM_COVERAGE
// The profile runtime's writer; a C-linkage declaration names the same function in any namespace.
extern "C" int __llvm_profile_write_file(void);
#endif
class BitcodeWatchdog {
public:
  explicit BitcodeWatchdog(unsigned LimitMs) : Limit(LimitMs), Thread([this] { watch(); }) {}
  ~BitcodeWatchdog() {
    {
      std::lock_guard<std::mutex> Guard(Lock);
      Done = true;
    }
    Changed.notify_all();
    Thread.join();
  }
  BitcodeWatchdog(const BitcodeWatchdog &) = delete;
  BitcodeWatchdog &operator=(const BitcodeWatchdog &) = delete;

  void arm(StringRef Name) {
    {
      std::lock_guard<std::mutex> Guard(Lock);
      Current = Name.str();
      Deadline = std::chrono::steady_clock::now() + Limit;
      Armed = true;
    }
    Changed.notify_all();
  }
  void disarm() {
    {
      std::lock_guard<std::mutex> Guard(Lock);
      Armed = false;
    }
    Changed.notify_all();
  }

private:
  void watch() {
    std::unique_lock<std::mutex> Guard(Lock);
    while (!Done) {
      if (!Armed) {
        Changed.wait(Guard);
        continue;
      }
      Changed.wait_until(Guard, Deadline);
      if (Armed && !Done && std::chrono::steady_clock::now() >= Deadline) {
        // The main thread is inside the reader and writes nothing, so stderr is ours alone.
        std::fprintf(stderr,
                     "myna: %s: malformed bitcode: the bitcode reader did not finish within %lld "
                     "ms\n",
                     Current.c_str(), static_cast<long long>(Limit.count()));
        std::fflush(stderr);
#ifdef MYNA_LLVM_COVERAGE
        // _exit skips the profile runtime's exit hook; keep this path in the coverage report.
        __llvm_profile_write_file();
#endif
        _exit(2);
      }
    }
  }

  std::chrono::milliseconds Limit;
  std::mutex Lock;
  std::condition_variable Changed;
  std::string Current;
  std::chrono::steady_clock::time_point Deadline;
  bool Armed = false;
  bool Done = false;
  std::thread Thread; // Last: it starts in the constructor and reads every field above.
};

BitcodeWatchdog *Watchdog = nullptr;

// LLVM's bitcode reader is not hardened against hostile input: some malformed modules reach a trap
// or a wild access inside it instead of an error. Inputs here are untrusted, so a crash while
// reading one is reported as malformed input, naming it, instead of killing the process. Nothing
// is read after a crash: the error ends the run before any report or manifest is written.
Error readBitcode(MemoryBufferRef Buffer, Member &M, std::set<std::string> &Producers) {
  Error Result = Error::success();
  CrashRecoveryContext Recovery;
  if (Watchdog)
    Watchdog->arm(Buffer.getBufferIdentifier());
  bool Finished = Recovery.RunSafely([&] { Result = parseBitcode(Buffer, M, Producers); });
  if (Watchdog)
    Watchdog->disarm();
  if (Finished)
    return Result;
  consumeError(std::move(Result));
  // RetCode is 128 plus the signal number after a crash, or the status of a fatal error in LLVM.
  int Code = Recovery.RetCode;
  std::string Cause =
      Code > 128 ? "signal " + std::to_string(Code - 128) : "status " + std::to_string(Code);
  return fail("the bitcode reader crashed (" + Cause + ")");
}

// The alignment of GNU property notes and of the properties in them: 8 on ELF64, 4 on ELF32 x86,
// and 8 on AArch64 ILP32 although it is ELF32.
template <class ELFT> uint64_t propertyAlignment(unsigned Machine) {
  return ELFT::Is64Bits || Machine == ELF::EM_AARCH64 ? 8 : 4;
}

// Ascending is cleared when property types are not strictly ascending, as a loader requires.
template <class ELFT>
Error readProperties(ArrayRef<uint8_t> Desc, uint64_t Alignment, unsigned Machine, unsigned &Marks,
                     bool &Ascending) {
  bool X86 = Machine == ELF::EM_X86_64 || Machine == ELF::EM_386;
  int64_t Previous = -1;
  while (!Desc.empty()) {
    if (Desc.size() < 8)
      return fail("malformed GNU property note");
    uint32_t Type = support::endian::read32<ELFT::Endianness>(Desc.data());
    uint32_t Size = support::endian::read32<ELFT::Endianness>(Desc.data() + 4);
    Desc = Desc.drop_front(8);
    if (Size > Desc.size())
      return fail("malformed GNU property note");
    Ascending &= Type > Previous;
    Previous = Type;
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
    if (alignTo(Size, Alignment) > Desc.size())
      return fail("malformed GNU property note: property padding runs past the note");
    Desc = Desc.drop_front(alignTo(Size, Alignment));
  }
  return Error::success();
}

struct Note {
  bool Property;
  ArrayRef<uint8_t> Desc;
};

// Splits a section or segment into notes the way lld does, padding the header and name, and the
// descriptor, each to Align.
template <class ELFT>
Expected<std::vector<Note>> splitNotes(ArrayRef<uint8_t> Data, uint64_t Align) {
  if (!isPowerOf2_64(Align))
    return fail("malformed note: alignment " + Twine(Align) + " is not a power of two");
  std::vector<Note> Notes;
  while (!Data.empty()) {
    if (Data.size() < 12)
      return fail("malformed note");
    uint64_t NameSize = support::endian::read32<ELFT::Endianness>(Data.data());
    uint64_t DescSize = support::endian::read32<ELFT::Endianness>(Data.data() + 4);
    uint32_t Type = support::endian::read32<ELFT::Endianness>(Data.data() + 8);
    // The alignment and both sizes come from the file. An alignment above the bytes that are left
    // cannot frame a note in them, and refusing it first keeps the rounding below from wrapping
    // past 64 bits to a small size that would pass the bounds check.
    if (Align > Data.size() || NameSize > Data.size() - 12)
      return fail("malformed note");
    uint64_t DescOffset = alignTo(12 + NameSize, Align);
    if (DescOffset > Data.size() || DescSize > Data.size() - DescOffset)
      return fail("malformed note");
    uint64_t Size = DescOffset + alignTo(DescSize, Align);
    if (Size > Data.size())
      return fail("malformed note");
    // lld compares the name without its last byte; loaders require the terminator.
    StringRef Name = toStringRef(Data.slice(12, NameSize));
    Notes.push_back({Type == ELF::NT_GNU_PROPERTY_TYPE_0 && Name == StringRef("GNU", 4),
                     Data.slice(DescOffset, DescSize)});
    Data = Data.drop_front(Size);
  }
  return std::move(Notes);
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
  uint64_t Alignment = propertyAlignment<ELFT>(Machine);
  // Marks count only where the tools that act on them read them: the linker reads a relocatable
  // object's from its .note.gnu.property sections, the loader a linked output's from its
  // PT_GNU_PROPERTY segment. A property note anywhere else protects nothing.
  bool Relocatable = File.getHeader().e_type == ELF::ET_REL;
  auto Notes = [&](ArrayRef<uint8_t> Data, uint64_t Align, bool Loaded) -> Expected<unsigned> {
    auto Found = splitNotes<ELFT>(Data, Align);
    if (!Found)
      return Found.takeError();
    unsigned Marks = 0;
    bool Ascending = true;
    for (const Note &N : *Found)
      if (N.Property)
        if (Error E = readProperties<ELFT>(N.Desc, Alignment, Machine, Marks, Ascending))
          return std::move(E);
    // The kernel reads only the first note of the segment and refuses any other kind there;
    // glibc skips properties out of ascending order. Neither then enables a mark.
    if (Loaded && (Found->size() != 1 || !Found->front().Property || !Ascending))
      return 0;
    return Marks;
  };
  auto Sections = File.sections();
  if (!Sections)
    return Sections.takeError();
  unsigned Marks = 0;
  // lld takes an AArch64 object's marks from its build attributes when it has them; a mark must
  // be in both to count.
  unsigned Attributes = CET | AARCH64;
  // FatLTO objects: an LTO link uses the embedded bitcode, a plain link the machine code.
  unsigned Embedded = CET | AARCH64;
  for (const auto &Section : *Sections) {
    auto Name = File.getSectionName(Section);
    if (!Name)
      return Name.takeError();
    // lld reads a section of this name whatever its type; only a note is accepted here.
    if (Relocatable && Section.sh_type == ELF::SHT_NOTE && *Name == ".note.gnu.property") {
      auto Contents = File.getSectionContents(Section);
      if (!Contents)
        return Contents.takeError();
      auto Found = Notes(*Contents, std::max<uint64_t>(Section.sh_addralign, 1), false);
      if (!Found)
        return Found.takeError();
      Marks |= *Found;
      continue;
    }
    if (Relocatable && Machine == ELF::EM_AARCH64 &&
        Section.sh_type == ELF::SHT_AARCH64_ATTRIBUTES) {
      auto Contents = File.getSectionContents(Section);
      if (!Contents)
        return Contents.takeError();
      AArch64AttributeParser Parser;
      if (Error E = Parser.parse(*Contents, ELFT::Endianness))
        return context("malformed AArch64 build attributes: ", std::move(E));
      Attributes &= (extractBuildAttributesSubsections(Parser).AndFeatures & CET) << 2;
      continue;
    }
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
  if (!Relocatable) {
    auto Headers = File.program_headers();
    if (!Headers)
      return Headers.takeError();
    // glibc reads the segment from memory, at the load address plus p_vaddr; the kernel reads an
    // executable's from the file at p_offset. The bytes at p_offset are what the loader sees only
    // when one PT_LOAD maps them, from its file data, to p_vaddr.
    auto Mapped = [&](const typename ELFT::Phdr &Header) {
      return llvm::any_of(*Headers, [&](const typename ELFT::Phdr &Load) {
        return Load.p_type == ELF::PT_LOAD && Header.p_offset >= Load.p_offset &&
               Header.p_vaddr >= Load.p_vaddr &&
               Header.p_offset - Load.p_offset == Header.p_vaddr - Load.p_vaddr &&
               Load.p_filesz >= Header.p_filesz &&
               Header.p_offset - Load.p_offset <= Load.p_filesz - Header.p_filesz;
      });
    };
    // Should there be several segments, each must carry the mark, whichever a loader reads.
    bool Found = false;
    Marks = CET | AARCH64;
    for (const auto &Header : *Headers) {
      if (Header.p_type != ELF::PT_GNU_PROPERTY)
        continue;
      Found = true;
      // glibc skips a segment aligned other than the ABI says, or one whose memory image is not
      // the file's bytes.
      if (Header.p_align != Alignment || Header.p_filesz != Header.p_memsz) {
        Marks = 0;
        continue;
      }
      auto Contents = File.getSegmentContents(Header);
      if (!Contents)
        return Contents.takeError();
      auto Segment = Notes(*Contents, Alignment, true);
      if (!Segment)
        return Segment.takeError();
      Marks &= Mapped(Header) ? *Segment : 0;
    }
    if (!Found)
      Marks = 0;
  }
  M.Marks = Marks & Attributes & Embedded;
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

void runUnderBitcodeLimit(unsigned LimitMs, StringRef Name, function_ref<void()> Work) {
  BitcodeWatchdog Guard(LimitMs);
  Guard.arm(Name);
  Work();
  Guard.disarm();
}

Error verifyHardening(ArrayRef<std::string> Inputs, StringRef Require, StringRef ManifestPath,
                      unsigned BitcodeTimeoutMs) {
  // Handlers for readBitcode's recovery; `apply` never installs them.
  CrashRecoveryContext::Enable();
  if (BitcodeTimeoutMs == 0)
    return fail("--bitcode-timeout must be at least 1 ms");
  BitcodeWatchdog Guard(BitcodeTimeoutMs);
  Watchdog = &Guard;
  llvm::scope_exit Clear([] { Watchdog = nullptr; });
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
