# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""`myna verify-hardening`: control-flow protection marks per archive member, and the manifest."""
import hashlib
import json
import os
import re
from pathlib import Path
import shutil
import struct
import sys
import tempfile
import unittest
from support import BINARY, ROOT, main, run

LLVM = Path(os.environ.get("LLVM_BIN", "/opt/homebrew/opt/llvm/bin" if sys.platform == "darwin" else "/usr/lib/llvm-23/bin"))
HELPER = Path(os.environ.get("MYNA_LLVM", ROOT / "build/llvm/myna-llvm"))
# Freestanding C, so cross targets need no sysroot; the address-taken callback needs a landing pad.
SOURCE = "int twice(int x) { return 2 * x; }\nint apply(int (*f)(int), int x) { return f(x); }\n"


def llvm(tool):
    return LLVM / tool


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


class VerifyHardeningTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix="myna-hardening-")
        self.addCleanup(self.temp.cleanup)
        self.work = Path(self.temp.name)
        self.source = self.work / "source.c"
        self.source.write_text(SOURCE)

    def cc(self, name, *flags, target=None):
        output = self.work / name
        # clang adds the macOS SDK on Darwin through support.run; ELF cross targets need none.
        run(llvm("clang"), *(["--target=" + target] if target else ["--target=x86_64-linux-gnu"]),
            "-O1", *flags, "-c", self.source, "-o", output)
        return output

    def archive(self, name, *members, thin=False):
        output = self.work / name
        run(llvm("llvm-ar"), "rcsT" if thin else "rcs", output, *members)
        return output

    def verify(self, *args, ok=None):
        result = run(BINARY, "verify-hardening", *args, "--llvm-tool", HELPER, ok=False)
        if ok is not None:
            self.assertEqual(ok, result.returncode == 0, result.stdout + result.stderr)
        return result

    def manifest(self, path):
        document = json.loads(path.read_text())
        self.assertEqual(1, document["schema"])
        return document["libraries"]

    def test_marked_object_passes(self):
        marked = self.cc("marked.o", "-fcf-protection=full")
        for require in ("cet=shstk+ibt", "cet=ibt", "cet=shstk"):
            with self.subTest(require=require):
                result = self.verify("--require", require, marked, ok=True)
                self.assertEqual("", result.stderr)
                self.assertIn(f"{marked}: cet=shstk+ibt aarch64=none members=1 unmarked=0", result.stdout)
        shstk = self.cc("shstk.o", "-fcf-protection=return")
        self.verify("--require", "cet=shstk", shstk, ok=True)
        result = self.verify("--require", "cet=shstk+ibt", shstk)
        self.assertEqual(1, result.returncode)
        self.assertEqual(f"myna: {shstk}(shstk.o): missing ibt\n", result.stderr)
        branch = self.cc("ibt.o", "-fcf-protection=branch")
        self.verify("--require", "cet=ibt", branch, ok=True)
        self.assertEqual(f"myna: {branch}(ibt.o): missing shstk\n",
                         self.verify("--require", "cet=shstk", branch).stderr)

    def test_unmarked_member_is_named(self):
        marked = self.cc("marked.o", "-fcf-protection=full")
        plain = self.cc("plain.o")
        library = self.archive("libmixed.a", marked, plain)
        before = sha256(library)
        result = self.verify("--require", "cet=shstk+ibt", library)
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertIn(f"myna: {library}(plain.o): missing ibt", result.stderr)
        self.assertNotIn("marked.o", result.stderr)
        self.assertEqual(before, sha256(library))
        # One unmarked member hidden among many marked ones is still named, and only it.
        members = []
        for i in range(40):
            member = self.work / f"m{i:02}.o"
            shutil.copyfile(marked, member)
            members.append(member)
        members.insert(23, plain)
        large = self.archive("liblarge.a", *members)
        result = self.verify("--require", "cet=shstk+ibt", large)
        self.assertEqual(1, result.returncode)
        self.assertEqual(f"myna: {large}(plain.o): missing ibt, shstk\n", result.stderr)
        self.assertIn(f"{large}: cet=none aarch64=none members=41 unmarked=1", result.stdout)
        # Every failing input is reported, not only the first.
        result = self.verify("--require", "cet=ibt", library, large)
        self.assertEqual(1, result.returncode)
        self.assertEqual([f"myna: {library}(plain.o): missing ibt", f"myna: {large}(plain.o): missing ibt"],
                         result.stderr.splitlines())

    def test_manifest_lists_marks_and_unmarked_members(self):
        marked = self.cc("marked.o", "-fcf-protection=full")
        plain = self.cc("plain.o")
        mixed = self.archive("libmixed.a", marked, plain)
        clean = self.archive("libclean.a", marked)
        manifest = self.work / "out/libmixed.hardening.json"
        manifest.parent.mkdir()
        result = self.verify("--require", "cet=shstk+ibt", "--manifest", manifest, mixed, clean)
        self.assertEqual(1, result.returncode)
        first, second = self.manifest(manifest)
        self.assertEqual({"name": str(mixed), "sha256": sha256(mixed), "format": "archive",
                          "marks": {"cet": "none", "aarch64": "none"}, "members": 2,
                          "unmarked": [{"member": "plain.o", "missing": ["ibt", "shstk"]}]},
                         {k: v for k, v in first.items() if k != "producers"})
        self.assertEqual(1, len(first["producers"]), first)
        self.assertTrue(first["producers"][0].startswith("clang version 23."), first)
        self.assertEqual({"cet": "shstk+ibt", "aarch64": "none"}, second["marks"])
        self.assertEqual([], second["unmarked"])
        self.assertEqual(1, second["members"])
        # Rewritten, never appended to; the file is the manifest of this run only.
        self.verify("--manifest", manifest, marked, ok=True)
        (only,) = self.manifest(manifest)
        self.assertEqual("elf-relocatable", only["format"])
        self.assertEqual([], only["unmarked"])
        self.assertEqual([], [p for p in manifest.parent.iterdir() if p != manifest])

    def test_bitcode_member_reads_module_flags(self):
        marked = self.cc("marked.bc.o", "-flto=thin", "-fcf-protection=full")
        plain = self.cc("plain.bc.o", "-flto=thin")
        fat = self.cc("fat.o", "-flto=thin", "-ffat-lto-objects", "-fcf-protection=full")
        self.assertEqual(b"BC", marked.read_bytes()[:2])
        library = self.archive("libbitcode.a", marked, plain, fat)
        manifest = self.work / "bitcode.json"
        result = self.verify("--require", "cet=shstk+ibt", "--manifest", manifest, library)
        self.assertEqual(1, result.returncode)
        self.assertEqual(f"myna: {library}(plain.bc.o): missing ibt, shstk\n", result.stderr)
        (entry,) = self.manifest(manifest)
        self.assertEqual(3, entry["members"])
        self.assertEqual([{"member": "plain.bc.o", "missing": ["ibt", "shstk"]}], entry["unmarked"])
        self.assertTrue(any(p.startswith("clang version 23.") for p in entry["producers"]), entry)
        self.assertTrue(any(p.startswith("LLVM23.") for p in entry["producers"]), entry)
        self.verify("--require", "cet=shstk+ibt", marked, ok=True)
        self.verify("--require", "cet=shstk+ibt", fat, ok=True)
        aarch64 = self.cc("a64.bc", "-flto=thin", "-mbranch-protection=standard", target="aarch64-linux-gnu")
        self.verify("--require", "pac-ret+bti", aarch64, ok=True)
        pac = self.cc("pac.bc", "-flto=thin", "-mbranch-protection=pac-ret", target="aarch64-linux-gnu")
        self.assertEqual(f"myna: {pac}(pac.bc): missing bti\n",
                         self.verify("--require", "pac-ret+bti", pac).stderr)

    def assemble(self, name, triple, *flags, behavior=8):
        """Bitcode assembled by llvm-as from a module with `triple` and the module `flags`."""
        source = self.work / (name + ".ll")
        header = f'target triple = "{triple}"\n' if triple is not None else ""
        operands = ", ".join(f"!{i}" for i in range(len(flags)))
        source.write_text(header + "define i32 @twice(i32 %x) {\n  %r = shl i32 %x, 1\n  ret i32 %r\n}\n"
                          + (f"!llvm.module.flags = !{{{operands}}}\n" if flags else "")
                          + "".join(f'!{i} = !{{i32 {behavior}, !"{flag}", {value}}}\n' for i, (flag, value) in enumerate(flags)))
        output = self.work / name
        run(llvm("llvm-as"), source, "-o", output)
        return output

    def test_bitcode_marks_count_only_for_the_module_architecture(self):
        # Code generation for one architecture ignores the other's flags, so they are no mark.
        cet = [("cf-protection-branch", "i32 1"), ("cf-protection-return", "i32 1")]
        aarch64 = [("branch-target-enforcement", "i32 1"), ("sign-return-address", "i32 1")]
        everything = cet + aarch64
        for triple in ("x86_64-unknown-linux-gnu", "i386-unknown-linux-gnu"):
            self.verify("--require", "cet=shstk+ibt", self.assemble("x86.bc", triple, *everything), ok=True)
        self.verify("--require", "pac-ret+bti", self.assemble("a64.bc", "aarch64-unknown-linux-gnu", *everything), ok=True)
        for label, triple, flags, require, missing, marks in (
                ("CET flags on aarch64", "aarch64-unknown-linux-gnu", cet, "cet=shstk+ibt", "ibt, shstk", "cet=none aarch64=none"),
                ("all flags on aarch64_be", "aarch64_be-unknown-linux-gnu", everything, "cet=ibt", "ibt",
                 "cet=none aarch64=pac-ret+bti"),
                ("AArch64 flags on x86-64", "x86_64-unknown-linux-gnu", aarch64, "pac-ret+bti", "bti, pac-ret",
                 "cet=none aarch64=none"),
                ("all flags on x86-64", "x86_64-unknown-linux-gnu", everything, "bti", "bti", "cet=shstk+ibt aarch64=none"),
                # A module for another architecture, or for none, carries no mark at all.
                ("all flags on RISC-V", "riscv64-unknown-linux-gnu", everything, "cet=shstk", "shstk", "cet=none aarch64=none"),
                ("all flags without a triple", None, everything, "pac-ret", "pac-ret", "cet=none aarch64=none"),
                ("all flags with an empty triple", "", everything, "cet=ibt", "ibt", "cet=none aarch64=none")):
            with self.subTest(label):
                path = self.assemble("module.bc", triple, *flags)
                result = self.verify("--require", require, path)
                self.assertEqual(1, result.returncode, result.stdout + result.stderr)
                self.assertEqual(f"myna: {path}(module.bc): missing {missing}\n", result.stderr)
                self.assertIn(f"{path}: {marks} members=1", result.stdout)

    def test_fat_lto_object_needs_marks_in_both_representations(self):
        # The native fallback is marked but the embedded bitcode, which an LTO link uses, is not.
        fat = self.cc("fat.o", "-flto=thin", "-ffat-lto-objects", "-fcf-protection=full")
        plain = self.cc("plain.bc", "-flto=thin")
        mixed = self.work / "mixed-fat.o"
        run(llvm("llvm-objcopy"), "--update-section", f".llvm.lto={plain}", fat, mixed)
        self.assertEqual(f"myna: {mixed}(mixed-fat.o): missing ibt, shstk\n",
                         self.verify("--require", "cet=shstk+ibt", mixed).stderr)

    def test_report_only_without_require_exits_zero(self):
        plain = self.cc("plain.o")
        library = self.archive("libplain.a", plain)
        manifest = self.work / "plain.json"
        result = self.verify("--manifest", manifest, library, ok=True)
        self.assertEqual("", result.stderr)
        self.assertIn(f"{library}: cet=none aarch64=none members=1 unmarked=1", result.stdout)
        (entry,) = self.manifest(manifest)
        self.assertEqual([{"member": "plain.o", "missing": ["ibt", "shstk"]}], entry["unmarked"])

    def test_non_integer_module_flag_is_malformed(self):
        # Code generation reads these flags as integers; a value of another kind is not a mark, and
        # once read through an unchecked cast it passed as one. The behavior is `error` (1), as the
        # verifier accepts any value for it.
        for value in ("float 1.0", "double 1.0", '!"full"', "!{i32 1}", "ptr null"):
            with self.subTest(value):
                path = self.assemble("float.bc", "x86_64-unknown-linux-gnu", ("cf-protection-return", "i32 1"),
                                     ("cf-protection-branch", value), behavior=1)
                for args in (("--require", "cet=ibt"), ()):
                    result = self.verify(*args, path)
                    self.assertEqual(2, result.returncode, result.stdout + result.stderr)
                    self.assertEqual(f"myna: {path}(float.bc): malformed bitcode: module flag 'cf-protection-branch' "
                                     "is not an integer\n", result.stderr)
                    self.assertEqual("", result.stdout)

    def test_bitcode_reader_crash_is_malformed_input(self):
        # LLVM's bitcode reader traps on some malformed modules instead of returning an error. This
        # one-byte patch, found by mutating this exact module, crashes it (SIGILL in
        # BitcodeReader::globalCleanup). The module is compiled from a fixed relative path, so the
        # pinned compiler gives the same bytes on every host.
        source = self.work / "crash/source.c"
        source.parent.mkdir()
        source.write_text(SOURCE)
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-O1", "-flto=thin", "-c", "source.c", "-o", "good.bc",
            cwd=source.parent)
        good = (source.parent / "good.bc").read_bytes()
        offset, before, after = CRASHING_PATCH
        self.assertEqual(
            (len(good), good[offset]), (CRASHING_SIZE, before),
            "the pinned compiler's bitcode changed, so the recorded crashing patch no longer applies; find a new "
            "one-byte patch that makes the release myna-llvm die by signal and update CRASHING_PATCH")
        crashing = self.write("crash.bc", good[:offset] + bytes([after]) + good[offset + 1:])
        fat = self.cc("fat.o", "-flto=thin", "-ffat-lto-objects", "-fcf-protection=full")
        embedded = self.work / "crashfat.o"
        run(llvm("llvm-objcopy"), "--update-section", f".llvm.lto={crashing}", fat, embedded)
        marked = self.cc("marked.o", "-fcf-protection=full")
        # Without a symbol table: building one reads the bitcode, and llvm-ar crashes on it too.
        library = self.work / "libcrash.a"
        run(llvm("llvm-ar"), "rcS", library, marked, crashing)
        crashed = ("the pinned LLVM's bitcode reader no longer crashes on the recorded patch, so this test no "
                   "longer covers a crash; find a new crashing patch and update CRASHING_PATCH")
        for path, prefix in ((crashing, f"{crashing}(crash.bc): malformed bitcode: "),
                             (library, f"{library}(crash.bc): malformed bitcode: "),
                             (embedded, f"{embedded}(crashfat.o): malformed object: embedded bitcode: ")):
            with self.subTest(path.name):
                manifest = self.work / "crash.json"
                result = self.verify("--require", "cet=ibt", "--manifest", manifest, marked, path)
                self.assertEqual(2, result.returncode, f"exit {result.returncode}: {result.stdout}{result.stderr}")
                self.assertIn("the bitcode reader crashed (signal", result.stderr, crashed)
                self.assertRegex(result.stderr, rf"^myna: {re.escape(prefix)}the bitcode reader crashed "
                                                r"\(signal (4|5|6|7|11)\)\n$")
                self.assertEqual("", result.stdout)
                self.assertFalse(manifest.exists())
                # The helper itself, without the myna front end, keeps the contract too.
                self.assertEqual(2, run(HELPER, "verify-hardening", path, ok=False).returncode)

    def test_macho_thin_archive_and_empty_archive_exit_two(self):
        macho = self.cc("macho.o", target="arm64-apple-macos")
        plain = self.cc("plain.o")
        marked = self.cc("marked.o", "-fcf-protection=full")
        text = self.work / "README"
        text.write_text("not an object")
        empty = self.work / "libempty.a"
        empty.write_bytes(b"!<arch>\n")
        truncated = self.work / "truncated.o"
        truncated.write_bytes(marked.read_bytes()[:200])
        unknown = self.work / "unknown.o"
        unknown.write_bytes(b"not an object or bitcode")
        bad_bitcode = self.work / "bad.bc"
        bad_bitcode.write_bytes(b"BC\xc0\xde" + b"\0" * 32)
        # Valid framing, corrupt module contents.
        corrupt = bytearray(self.cc("good.bc", "-flto=thin").read_bytes())
        corrupt[len(corrupt) // 2:len(corrupt) // 2 + 64] = b"\xff" * 64
        corrupt_bitcode = self.write("corrupt.bc", bytes(corrupt))
        # A FatLTO object whose embedded bitcode is not bitcode.
        fat = self.cc("fat.o", "-flto=thin", "-ffat-lto-objects", "-fcf-protection=full")
        junk = self.write("junk.bin", b"garbage!" * 2)
        bad_fat = self.work / "badfat.o"
        run(llvm("llvm-objcopy"), "--update-section", f".llvm.lto={junk}", fat, bad_fat)
        # A valid first member followed by a broken member header.
        trailing = self.write("libtrailing.a", self.archive("libgood.a", marked).read_bytes() + b"broken member header" * 4)
        cases = {
            "Mach-O": (macho, "unsupported Mach-O input"),
            "Mach-O member": (self.archive("libmacho.a", marked, macho), "(macho.o): unsupported Mach-O input"),
            "thin archive": (self.archive("libthin.a", plain, thin=True), "thin archives are unsupported"),
            "empty archive": (empty, "archive has no object members"),
            "archive without objects": (self.archive("libtext.a", text), "archive has no object members"),
            "nested archive": (self.archive("libnested.a", self.archive("libinner.a", marked)), "unsupported nested archive"),
            "malformed archive": (self.write("malformed.a", b"!<arch>\n" + b"invalid archive member" * 4), "malformed archive"),
            "truncated ELF": (truncated, "malformed object"),
            "bad bitcode": (bad_bitcode, "malformed bitcode"),
            "corrupt bitcode": (corrupt_bitcode, "malformed bitcode"),
            "bad embedded bitcode": (bad_fat, "malformed object: embedded bitcode"),
            "broken later member": (trailing, "malformed archive"),
            "unknown": (unknown, "unsupported input format"),
            "missing": (self.work / "absent.o", "cannot read"),
            "directory": (self.work, "cannot read"),
        }
        for label, (path, message) in cases.items():
            with self.subTest(label):
                manifest = self.work / "unsupported.json"
                result = self.verify("--require", "cet=ibt", "--manifest", manifest, marked, path)
                self.assertEqual(2, result.returncode, result.stdout + result.stderr)
                self.assertIn(f"myna: {path}", result.stderr)
                self.assertIn(message, result.stderr)
                self.assertFalse(manifest.exists(), "no manifest for unsupported input")
                # Unsupported input never passes, with or without a requirement.
                self.assertEqual(2, self.verify(path).returncode)

    def write(self, name, data):
        path = self.work / name
        path.write_bytes(data)
        return path

    def test_usage_errors_exit_two(self):
        marked = self.cc("marked.o", "-fcf-protection=full")
        for args, message in [
            (("--require", "cet=ibt+shstk", marked), "unknown --require value"),
            (("--require", "pac", marked), "unknown --require value"),
            (("--require=", marked), "unknown --require value"),
        ]:
            with self.subTest(args=args):
                result = run(HELPER, "verify-hardening", *args, ok=False)
                self.assertEqual(2, result.returncode)
                self.assertIn(message, result.stderr)
        result = run(HELPER, "verify-hardening", ok=False)
        self.assertNotEqual(0, result.returncode)
        # The manifest must never replace an input.
        before = sha256(marked)
        result = self.verify("--manifest", marked, marked)
        self.assertEqual(2, result.returncode)
        self.assertIn("manifest would overwrite an input", result.stderr)
        self.assertEqual(before, sha256(marked))
        for manifest in (self.work / "missing/dir.json", self.work):
            with self.subTest(manifest=manifest):
                result = self.verify("--manifest", manifest, marked)
                self.assertEqual(2, result.returncode)
                self.assertIn("cannot write manifest", result.stderr)
        self.assertEqual([], [p.name for p in self.work.iterdir() if ".tmp-" in p.name])

    def test_aarch64_pac_and_bti_bits(self):
        standard = self.cc("standard.o", "-mbranch-protection=standard", target="aarch64-linux-gnu")
        pac = self.cc("pac.o", "-mbranch-protection=pac-ret", target="aarch64-linux-gnu")
        bti = self.cc("bti.o", "-mbranch-protection=bti", target="aarch64-linux-gnu")
        plain = self.cc("plain.o", target="aarch64-linux-gnu")
        for require in ("pac-ret", "bti", "pac-ret+bti"):
            self.verify("--require", require, standard, ok=True)
        self.verify("--require", "pac-ret", pac, ok=True)
        self.assertEqual(f"myna: {pac}(pac.o): missing bti\n", self.verify("--require", "pac-ret+bti", pac).stderr)
        self.verify("--require", "bti", bti, ok=True)
        self.assertEqual(f"myna: {bti}(bti.o): missing pac-ret\n", self.verify("--require", "pac-ret", bti).stderr)
        self.assertEqual(f"myna: {plain}(plain.o): missing bti, pac-ret\n",
                         self.verify("--require", "pac-ret+bti", plain).stderr)
        # x86 marks are not aarch64 marks, and the reverse.
        self.assertEqual(f"myna: {standard}(standard.o): missing ibt, shstk\n",
                         self.verify("--require", "cet=shstk+ibt", standard).stderr)
        x86 = self.cc("x86.o", "-fcf-protection=full")
        self.assertEqual(f"myna: {x86}(x86.o): missing pac-ret\n", self.verify("--require", "pac-ret", x86).stderr)
        manifest = self.work / "a64.json"
        library = self.archive("liba64.a", standard, pac)
        self.verify("--manifest", manifest, library, ok=True)
        (entry,) = self.manifest(manifest)
        self.assertEqual({"cet": "none", "aarch64": "pac-ret"}, entry["marks"])
        self.assertEqual([{"member": "pac.o", "missing": ["bti"]}], entry["unmarked"])
        # Every ELF class and byte order carries the same property notes.
        for name, target in (("big.o", "aarch64_be-linux-gnu"), ("ilp32.o", "aarch64-linux-gnu_ilp32"),
                             ("ilp32be.o", "aarch64_be-linux-gnu_ilp32")):
            obj = self.cc(name, "-mbranch-protection=standard", target=target)
            self.verify("--require", "pac-ret+bti", obj, ok=True)
        i386 = self.cc("i386.o", "-fcf-protection=full", target="i386-linux-gnu")
        self.verify("--require", "cet=shstk+ibt", i386, ok=True)
        # On another machine the x86 property type means nothing, so it is not a mark.
        other = self.work / "other.o"
        data = bytearray(x86.read_bytes())
        data[18:20] = (243).to_bytes(2, "little")  # EM_RISCV
        other.write_bytes(bytes(data))
        self.assertEqual(f"myna: {other}(other.o): missing ibt\n", self.verify("--require", "cet=ibt", other).stderr)
        manifest = self.work / "other.json"
        self.verify("--manifest", manifest, other, ok=True)
        (entry,) = self.manifest(manifest)
        self.assertEqual({"cet": "none", "aarch64": "none"}, entry["marks"])
        self.assertEqual([], entry["unmarked"])

    def test_linked_executable_and_shared_library(self):
        objects = [self.cc("marked.o", "-fcf-protection=full", "-fPIC")]
        executable = self.work / "app"
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-fuse-ld=lld", "-nostdlib", "-static",
            "-Wl,-e,twice", *objects, "-o", executable)
        shared = self.work / "libshared.so"
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-fuse-ld=lld", "-nostdlib", "-shared",
            *objects, "-o", shared)
        manifest = self.work / "linked.json"
        self.verify("--require", "cet=shstk+ibt", "--manifest", manifest, executable, shared, ok=True)
        formats = [entry["format"] for entry in self.manifest(manifest)]
        self.assertEqual(["elf-executable", "elf-shared-object"], formats)
        # Without section headers the property note is read from the program headers.
        headerless = self.work / "app.headerless"
        run(llvm("llvm-objcopy"), "--strip-sections", executable, headerless)
        self.verify("--require", "cet=shstk+ibt", headerless, ok=True)
        # A malformed property there is malformed, not unmarked.
        image = headerless.read_bytes()
        feature = (0xc0000002).to_bytes(4, "little") + (4).to_bytes(4, "little")
        self.assertEqual(1, image.count(feature))
        broken = self.write("app.broken", image.replace(feature, feature[:4] + (64).to_bytes(4, "little")))
        result = self.verify("--require", "cet=ibt", broken)
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn("malformed GNU property note", result.stderr)
        # A linked output from one unmarked input carries no mark at all.
        plain = self.cc("plain.o", "-fPIC")
        unmarked = self.work / "app.unmarked"
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-fuse-ld=lld", "-nostdlib", "-static",
            "-Wl,-e,twice", objects[0], plain, "-Wl,--allow-multiple-definition", "-o", unmarked)
        self.assertEqual(1, self.verify("--require", "cet=ibt", unmarked).returncode)

    def test_malformed_property_note_exits_two(self):
        plain = self.cc("plain.o")

        def word(value):
            return value.to_bytes(4, "little")

        def note(descriptor):
            return word(4) + word(len(descriptor)) + word(5) + b"GNU\0" + descriptor

        x86_and = word(0xc0000002)
        cases = {
            # One property claiming more data than the descriptor holds.
            "overlong property": note(x86_and + word(64) + word(3) + word(0)),
            # A descriptor too short for one property header.
            "short property header": note(x86_and),
            # A feature word of the wrong size is malformed, not a mark.
            "odd feature size": note(x86_and + word(2) + word(3) + word(0)),
            # A note whose descriptor runs past the end of its section; llvm-objcopy refuses to add
            # one, so a valid note is added and its descriptor size patched afterwards.
            "truncated note": note(b"MYNANOTE"),
        }
        for label, data in cases.items():
            with self.subTest(label):
                payload = self.write("note.bin", data)
                broken = self.work / "broken.o"
                run(llvm("llvm-objcopy"), "--add-section", f".note.gnu.property={payload}",
                    "--set-section-alignment", ".note.gnu.property=8", plain, broken)
                if label == "truncated note":
                    image = broken.read_bytes()
                    self.assertEqual(1, image.count(data))
                    broken.write_bytes(image.replace(data, data[:4] + word(64) + data[8:]))
                result = self.verify("--require", "cet=ibt", broken)
                self.assertEqual(2, result.returncode, result.stdout + result.stderr)
                self.assertIn(f"myna: {broken}(broken.o): malformed", result.stderr)

    # The linker reads a relocatable object's marks only from sections named .note.gnu.property,
    # and the loader reads a linked output's only from its PT_GNU_PROPERTY segment. A mark anywhere
    # else protects nothing, so it must not pass.

    def objcopy(self, source, name, *args):
        output = self.work / name
        run(llvm("llvm-objcopy"), *args, source, output)
        return output

    def assertUnmarked(self, path, require, missing):
        result = self.verify("--require", require, path)
        self.assertEqual(1, result.returncode, result.stdout + result.stderr)
        self.assertEqual(f"myna: {path}({path.name}): missing {missing}\n", result.stderr)
        self.assertIn(f"{path}: cet=none aarch64=none members=1 unmarked=1", result.stdout)

    def test_property_in_differently_named_note_section_is_unmarked(self):
        marked = self.cc("marked.o", "-fcf-protection=full")
        renamed = self.objcopy(marked, "renamed.o", "--rename-section", ".note.gnu.property=.note.other")
        self.assertIn("NOTE", section(renamed, ".note.other"))
        self.assertUnmarked(renamed, "cet=shstk+ibt", "ibt, shstk")
        library = self.archive("libhidden.a", marked, renamed)
        result = self.verify("--require", "cet=shstk+ibt", library)
        self.assertEqual(1, result.returncode)
        self.assertEqual(f"myna: {library}(renamed.o): missing ibt, shstk\n", result.stderr)
        # The right name on a section that is not a note is not a mark either.
        payload = self.work / "property.bin"
        run(llvm("llvm-objcopy"), "--dump-section", f".note.gnu.property={payload}", marked)
        plain = self.cc("plain.o")
        added = self.objcopy(plain, "added.o", "--add-section", f".xprop={payload}")
        progbits = self.objcopy(added, "progbits.o", "--rename-section", ".xprop=.note.gnu.property")
        self.assertIn("PROGBITS", section(progbits, ".note.gnu.property"))
        self.assertUnmarked(progbits, "cet=shstk+ibt", "ibt, shstk")

    def test_aarch64_property_outside_gnu_property_section_is_unmarked(self):
        standard = self.cc("standard.o", "-mbranch-protection=standard", target="aarch64-linux-gnu")
        # Clang also records the protection as build attributes, which the linker reads in
        # preference to the note; drop them so that only the note could mark the object.
        notes_only = self.objcopy(standard, "notes.o", "--remove-section", ".ARM.attributes")
        self.verify("--require", "pac-ret+bti", notes_only, ok=True)
        renamed = self.objcopy(notes_only, "renamed.o", "--rename-section", ".note.gnu.property=.note.other")
        self.assertUnmarked(renamed, "pac-ret+bti", "bti, pac-ret")
        # A marked note with build attributes that clear the features links unmarked.
        image = bytearray(standard.read_bytes())
        vendor = image.index(b"aeabi_feature_and_bits\0") + len(b"aeabi_feature_and_bits\0")
        tags = vendor + 2  # optional, uleb128
        self.assertEqual(bytes([0, 1, 1, 1, 2, 1]), image[tags:tags + 6])
        image[tags + 1] = image[tags + 3] = image[tags + 5] = 0
        cleared = self.write("cleared.o", bytes(image))
        self.assertUnmarked(cleared, "pac-ret+bti", "bti, pac-ret")
        # Build attributes the verifier cannot read are malformed, not ignored.
        junk = self.write("junk.bin", b"garbage!")
        broken = self.objcopy(standard, "broken.o", "--update-section", f".ARM.attributes={junk}")
        result = self.verify("--require", "bti", broken)
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn(f"myna: {broken}(broken.o): malformed object: malformed AArch64 build attributes", result.stderr)

    def test_relocatable_property_layout_follows_the_linker(self):
        plain = self.cc("plain.o")

        def word(value):
            return value.to_bytes(4, "little")

        def note(descriptor):
            return word(4) + word(len(descriptor)) + word(5) + b"GNU\0" + descriptor

        def with_note(name, data, source=plain):
            payload = self.write(name + ".bin", data)
            return self.objcopy(source, name, "--add-section", f".note.gnu.property={payload}")

        x86_and, other = word(0xc0000002), word(0xc0000001)
        # Properties are padded to 8 on ELF64 whatever the section's alignment, so the feature word
        # read with 4-byte padding here is not one to the linker.
        shifted = with_note("shifted.o", note(other + word(4) + word(0) + x86_and + word(4) + word(3) + word(0) + word(0)))
        self.assertEqual("1", section(shifted, ".note.gnu.property")[-1])
        self.assertUnmarked(shifted, "cet=ibt", "ibt")
        # The linker reads every .note.gnu.property section of an object and keeps any feature bit.
        cleared = with_note("cleared.o", note(x86_and + word(4) + word(0) + word(0)))
        both = with_note("both.o", note(x86_and + word(4) + word(3) + word(0)), source=cleared)
        self.verify("--require", "cet=shstk+ibt", both, ok=True)
        # A property whose padding runs past its note is malformed.
        unpadded = with_note("unpadded.o", note(x86_and + word(4) + word(3)))
        # So are an alignment that is not a power of two and bytes too few for a note header.
        marked = self.cc("marked.o", "-fcf-protection=full").read_bytes()
        image = bytearray(marked)
        set_section(image, ".note.gnu.property", "addralign", 12)
        odd = self.write("odd.o", bytes(image))
        image = bytearray(marked)
        set_section(image, ".note.gnu.property", "size", 36)
        trailing = self.write("trailing.o", bytes(image))
        for broken in (unpadded, odd, trailing):
            with self.subTest(broken.name):
                result = self.verify("--require", "cet=ibt", broken)
                self.assertEqual(2, result.returncode, result.stdout + result.stderr)
                self.assertIn(f"myna: {broken}({broken.name}): malformed object: malformed", result.stderr)

    def test_slow_bitcode_read_is_malformed_after_the_timeout(self):
        # Some malformed bitcode keeps LLVM's reader busy for a very long time. A module of a few
        # thousand functions takes far longer than 1 ms to read, so with a 1 ms limit the watchdog
        # must end the run with status 2, naming the module, and write no manifest.
        big = self.work / "big.c"
        big.write_text("".join(f"int f{i}(int x) {{ return x * {i} + {i % 7}; }}\n" for i in range(4000)))
        module = self.work / "big.bc"
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-O0", "-fcf-protection=full", "-emit-llvm",
            "-c", big, "-o", module)
        manifest = self.work / "slow.hardening.json"
        result = self.verify("--require", "cet=shstk+ibt", "--bitcode-timeout", "1",
                             "--manifest", manifest, module)
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn(f"myna: {module}: malformed bitcode: the bitcode reader did not finish within 1 ms",
                      result.stderr)
        self.assertEqual("", result.stdout)
        self.assertFalse(manifest.exists())
        # The default limit reads it, and a limit of zero is refused rather than disabling it.
        self.assertEqual(0, self.verify("--require", "cet=shstk+ibt", module).returncode)
        zero = self.verify("--bitcode-timeout", "0", module)
        self.assertEqual(2, zero.returncode, zero.stdout + zero.stderr)
        self.assertIn("--bitcode-timeout must be at least 1 ms", zero.stderr)

    def test_huge_note_alignment_is_malformed_not_an_overflow(self):
        # The alignment comes from the file. Rounding a note's sizes up to 2**63 wraps past 64 bits
        # to zero, which once passed the bounds check: a read far outside the section and a loop
        # that never advanced. Each must be refused at once.
        marked = self.cc("marked.o", "-fcf-protection=full").read_bytes()
        for exponent in (16, 31, 32, 62, 63):
            with self.subTest(exponent):
                image = bytearray(marked)
                set_section(image, ".note.gnu.property", "addralign", 1 << exponent)
                huge = self.write(f"huge{exponent}.o", bytes(image))
                result = run(BINARY, "verify-hardening", "--llvm-tool", HELPER, "--require", "cet=ibt",
                             huge, ok=False, timeout=20)
                self.assertEqual(2, result.returncode, result.stdout + result.stderr)
                self.assertIn(f"myna: {huge}({huge.name}): malformed object: malformed note", result.stderr)

    def link(self, name, *objects, shared=False, script=None):
        output = self.work / name
        run(llvm("clang"), "--target=x86_64-linux-gnu", "-fuse-ld=lld", "-nostdlib",
            *(["-shared"] if shared else ["-static", "-Wl,-e,twice"]),
            *([f"-Wl,-T,{script}"] if script else []), *objects, "-o", output)
        return output

    def test_executable_marks_come_from_gnu_property_segment(self):
        marked = self.cc("marked.o", "-fcf-protection=full", "-fPIC")
        executable = self.link("app", marked)
        shared = self.link("libshared.so", marked, shared=True)
        self.verify("--require", "cet=shstk+ibt", executable, shared, ok=True)
        # The marked .note.gnu.property section is there, in a PT_NOTE segment, but there is no
        # PT_GNU_PROPERTY segment for the loader to read.
        script = self.write("no-property.ld", b"""
PHDRS { text PT_LOAD FILEHDR PHDRS; note PT_NOTE; }
SECTIONS {
  . = SIZEOF_HEADERS;
  .note.gnu.property : { *(.note.gnu.property) } :text :note
  .text : { *(.text*) } :text
}
""")
        for linked in (self.link("app.nogp", marked, script=script),
                       self.link("libnogp.so", marked, script=script, shared=True)):
            with self.subTest(linked.name):
                self.assertIn("NOTE", section(linked, ".note.gnu.property"))
                self.assertIn("x86 feature: IBT, SHSTK", run(llvm("llvm-readelf"), "-n", linked).stdout)
                self.assertEqual([4], [s["type"] for s in segments(linked.read_bytes())
                                       if s["type"] in (4, PT_GNU_PROPERTY)])
                self.assertUnmarked(linked, "cet=shstk+ibt", "ibt, shstk")
        # Without section headers, only the segment type decides.
        headerless = self.objcopy(executable, "app.headerless", "--strip-sections")
        self.verify("--require", "cet=shstk+ibt", headerless, ok=True)
        for label, fields in (("retyped", {"type": 4}), ("misaligned", {"align": 4}),
                              ("short in memory", {"memsz": 16})):
            with self.subTest(label):
                image = bytearray(headerless.read_bytes())
                set_segment(image, PT_GNU_PROPERTY, **fields)
                self.assertUnmarked(self.write("app.patched", bytes(image)), "cet=ibt", "ibt")
        image = bytearray(headerless.read_bytes())
        set_segment(image, PT_GNU_PROPERTY, offset=1 << 40)
        result = self.verify("--require", "cet=ibt", self.write("app.outside", bytes(image)))
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn("malformed object", result.stderr)

    def test_gnu_property_segment_follows_the_loader(self):
        def word(value):
            return value.to_bytes(4, "little")

        def note(descriptor, name=b"GNU\0", kind=5):
            return word(len(name)) + word(len(descriptor)) + word(kind) + name + descriptor

        marks = word(0xc0000002) + word(4) + word(3) + word(0)
        other = word(0xc0000001) + word(4) + word(0) + word(0)
        # The segment covers only the section .myna of the object, which holds these bytes; it is not
        # named as a note because llvm-objcopy refuses to add a note section holding two notes.
        script = self.write("property.ld", b"""
PHDRS { text PT_LOAD FILEHDR PHDRS; property 0x6474e553; }
SECTIONS {
  . = SIZEOF_HEADERS;
  .note.gnu.property : { *(.note.gnu.property) } :text
  .myna : ALIGN(8) { *(.myna) } :text :property
  .text : { *(.text*) } :text
}
""")
        marked = self.cc("marked.o", "-fcf-protection=full", "-fPIC", "-fno-asynchronous-unwind-tables")

        def linked(name, data):
            payload = self.write(name + ".bin", data)
            source = self.objcopy(marked, name + ".o", "--add-section", f".myna={payload}",
                                  "--set-section-flags", ".myna=alloc,readonly")
            output = self.link(name, source, script=script)
            (segment,) = [s for s in segments(output.read_bytes()) if s["type"] == PT_GNU_PROPERTY]
            self.assertEqual((len(data), 8), (segment["filesz"], segment["align"]))
            return output

        self.verify("--require", "cet=shstk+ibt", linked("app.one", note(other + marks)), ok=True)
        # The kernel reads only the first note and refuses any other kind there; glibc skips
        # properties out of ascending type order. Neither enables the marks.
        for label, data in {
            "second note": note(other) + note(marks),
            "foreign first note": note(b"", name=b"MYNA", kind=1) + note(marks),
            "unterminated name": note(marks, name=b"GNUX"),
            "descending types": note(marks + other),
            "repeated type": note(marks + marks),
        }.items():
            with self.subTest(label):
                self.assertUnmarked(linked("app.ignored", data), "cet=ibt", "ibt")
        result = self.verify("--require", "cet=ibt", linked("app.broken", note(marks[:4] + word(64) + marks[8:])))
        self.assertEqual(2, result.returncode, result.stdout + result.stderr)
        self.assertIn("malformed GNU property note", result.stderr)

    def test_gnu_property_segment_is_read_where_the_loader_maps_it(self):
        # The loader reads PT_GNU_PROPERTY from memory, at the load address plus p_vaddr, not from
        # the file at p_offset. A segment whose address does not map to the bytes at its offset
        # shows the loader something else, so the marks at the offset do not count.
        marked = self.cc("marked.o", "-fcf-protection=full", "-fPIC")
        for name, kind in (("libbuildid.so", ["-shared"]), ("app.buildid", ["-static", "-Wl,-e,twice"])):
            with self.subTest(name):
                linked = self.work / name
                run(llvm("clang"), "--target=x86_64-linux-gnu", "-fuse-ld=lld", "-nostdlib", *kind,
                    "-Wl,--build-id", marked, "-o", linked)
                self.verify("--require", "cet=shstk+ibt", linked, ok=True)
                (prop,) = [s for s in segments(linked.read_bytes()) if s["type"] == PT_GNU_PROPERTY]
                build_id = address(linked, ".note.gnu.build-id")
                (load,) = [s for s in segments(linked.read_bytes()) if s["type"] == PT_LOAD
                           and s["vaddr"] <= build_id and prop["vaddr"] + prop["filesz"] <= s["vaddr"] + s["filesz"]]
                self.assertEqual(prop["vaddr"] - load["vaddr"], prop["offset"] - load["offset"])
                for label, vaddr in (("build-id note in the same segment", build_id),
                                     ("unmapped address", 1 << 40)):
                    with self.subTest(label):
                        image = bytearray(linked.read_bytes())
                        set_segment(image, PT_GNU_PROPERTY, vaddr=vaddr)
                        self.assertUnmarked(self.write(name + ".moved", bytes(image)), "cet=shstk+ibt", "ibt, shstk")
                # Mapped where the loader reads it, but from bytes past the load segment's file data.
                image = bytearray(linked.read_bytes())
                set_segment(image, PT_LOAD, at=load["vaddr"], filesz=prop["offset"] - load["offset"])
                self.assertUnmarked(self.write(name + ".zero", bytes(image)), "cet=shstk+ibt", "ibt, shstk")


# test_bitcode_reader_crash_is_malformed_input: the size of the module the pinned clang compiles from
# SOURCE, and a one-byte patch (offset, byte before, byte after) that crashes the pinned bitcode reader.
CRASHING_SIZE = 3520
CRASHING_PATCH = (1042, 0x14, 0x15)
PT_LOAD = 1
PT_GNU_PROPERTY = 0x6474e553
PHDR = {"type": (0, "<I"), "offset": (8, "<Q"), "vaddr": (16, "<Q"), "filesz": (32, "<Q"), "memsz": (40, "<Q"),
        "align": (48, "<Q")}
SHDR = {"size": (0x20, "<Q"), "addralign": (0x30, "<Q")}


def section(path, name):
    """The llvm-readelf section header line of the section named `name`."""
    lines = [line for line in run(llvm("llvm-readelf"), "-SW", path).stdout.splitlines() if f" {name} " in line]
    assert len(lines) == 1, lines
    return lines[0].strip()


def table(image, offset, size, count):
    start = struct.unpack_from("<Q", image, offset)[0]
    entry, number = struct.unpack_from("<H", image, size)[0], struct.unpack_from("<H", image, count)[0]
    return [start + i * entry for i in range(number)]


def segments(image):
    """The program headers of an ELF64 little-endian image."""
    return [{key: struct.unpack_from(code, image, base + at)[0] for key, (at, code) in PHDR.items()}
            for base in table(image, 0x20, 0x36, 0x38)]


def set_segment(image, kind, at=None, **fields):
    """Patch the one program header of type `kind`; with several, the one at address `at`."""
    (base,) = [b for b in table(image, 0x20, 0x36, 0x38) if struct.unpack_from("<I", image, b)[0] == kind
               and (at is None or struct.unpack_from("<Q", image, b + PHDR["vaddr"][0])[0] == at)]
    for key, value in fields.items():
        struct.pack_into(PHDR[key][1], image, base + PHDR[key][0], value)


def address(path, name):
    """The address of section `name`, from llvm-readelf."""
    return int(re.search(rf" {re.escape(name)}\s+\S+\s+([0-9a-f]+) ", section(path, name)).group(1), 16)


def set_section(image, name, key, value):
    headers = table(image, 0x28, 0x3a, 0x3c)
    strings = struct.unpack_from("<Q", image, headers[struct.unpack_from("<H", image, 0x3e)[0]] + 0x18)[0]

    def named(base):
        start = strings + struct.unpack_from("<I", image, base)[0]
        return image[start:image.index(b"\0", start)].decode() == name

    (base,) = [b for b in headers if named(b)]
    struct.pack_into(SHDR[key][1], image, base + SHDR[key][0], value)


if __name__ == "__main__":
    main(sys.modules[__name__], "hardening-verify")
