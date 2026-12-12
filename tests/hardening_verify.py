# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""`myna verify-hardening`: control-flow protection marks per archive member, and the manifest."""
import hashlib
import json
import os
from pathlib import Path
import shutil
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


if __name__ == "__main__":
    main(sys.modules[__name__], "hardening-verify")
