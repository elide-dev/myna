# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Arena snapshots and discriminated sum-tables: generated Rust and Java writers produce
identical 8-byte-aligned bytes (including across worker-shard merges and cyclic reservations),
Rust, Java Bytes, Java MemorySegment, and SubstrateVM Pointer views produce identical dumps and
(kind, offset, row) verdicts, and --rust-only compiles cleanly on wasm32-unknown-unknown."""
from pathlib import Path
import random
import shutil
import struct
import subprocess
import sys
import unittest
from support import BINARY, ROOT, TARGET, compile_native, main, native_image, run

FIXTURE = ROOT / "tests/snapshots"
NONE = 0xFFFFFFFF


def pad8(n):
    return (n + 7) & ~7


class SnapshotFrame:
    """Mutable view of an encoded snapshot frame for targeted corruption tests."""

    def __init__(self, data, strides):
        self.b = bytearray(data)
        self.strides = strides
        self.tc = struct.unpack_from("<I", self.b, 44)[0]
        self.sc, self.sb, self.rc, self.bb = struct.unpack_from("<IIII", self.b, 28)
        self.counts = [struct.unpack_from("<I", self.b, 48 + 8 * t)[0] for t in range(self.tc)]
        self.strings_start = 48 + 8 * self.tc
        self.sbytes_start = self.strings_start + 4 * self.sc
        self.refs_start = self.strings_start + pad8(4 * self.sc + self.sb)
        self.blobs_start = self.refs_start + pad8(4 * self.rc)
        cur = self.blobs_start + pad8(self.bb)
        self.table_starts = []
        for t in range(self.tc):
            self.table_starts.append(cur)
            cur += self.counts[t] * strides[t]

    def u32(self, at, val=None):
        if val is None:
            return struct.unpack_from("<I", self.b, at)[0]
        struct.pack_into("<I", self.b, at, val)

    def u16(self, at, val):
        struct.pack_into("<H", self.b, at, val)

    def row_at(self, table_idx, row_idx):
        return self.table_starts[table_idx] + row_idx * self.strides[table_idx]


# Sorted tables in Hir: 0 = Expr (stride 32), 1 = ModuleUnit (stride 16), 2 = Symbol (stride 56)
HIR_STRIDES = [32, 16, 56]


def error_cases(hir_bytes, tiny_bytes):
    cases = {}

    def hir_case(name, expected_kind, edit=None, raw=None):
        f = SnapshotFrame(hir_bytes, HIR_STRIDES)
        if edit:
            edit(f)
        cases["hir-" + name] = (bytes(f.b) if raw is None else raw, expected_kind)

    hir_case("truncated", "Truncated", raw=hir_bytes[:47])
    hir_case("bad-magic", "BadMagic", lambda f: f.u32(0, f.u32(0) ^ 1))
    hir_case("bad-version", "BadVersion", lambda f: f.u32(4, 99))
    hir_case("bad-fingerprint", "BadFingerprint", lambda f: f.u32(8, f.u32(8) ^ 1))
    hir_case("too-large", "TooLarge", raw=hir_bytes + bytes(65536))
    hir_case("header-rejected", "HeaderRejected", lambda f: f.u32(16, 99))
    hir_case("bad-table-count", "BadHeader", lambda f: f.u32(44, 99))
    hir_case("bad-dir-reserved", "BadHeader", lambda f: f.u32(52, 1))
    hir_case("bad-length-short", "BadLength", raw=hir_bytes[:-8])
    hir_case("bad-root-table", "BadRoot", lambda f: f.u32(20, 2))  # Symbol (2) is not in root
    hir_case("bad-root-row", "BadRoot", lambda f: f.u32(24, 99))
    hir_case("bad-string-ends", "BadStringTable", lambda f: f.u32(f.strings_start + 4, 0))
    hir_case("bad-utf8", "BadUtf8", lambda f: f.b.__setitem__(f.sbytes_start, 0xFF))
    hir_case(
        "bad-utf8-overlong2",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xC0),
            f.b.__setitem__(f.sbytes_start + 1, 0x80),
        ),
    )
    hir_case(
        "bad-utf8-overlong3",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xE0),
            f.b.__setitem__(f.sbytes_start + 1, 0x80),
            f.b.__setitem__(f.sbytes_start + 2, 0x80),
        ),
    )
    hir_case(
        "bad-utf8-surrogate",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xED),
            f.b.__setitem__(f.sbytes_start + 1, 0xA0),
            f.b.__setitem__(f.sbytes_start + 2, 0x80),
        ),
    )
    hir_case(
        "bad-utf8-overlong4",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xF0),
            f.b.__setitem__(f.sbytes_start + 1, 0x80),
            f.b.__setitem__(f.sbytes_start + 2, 0x80),
            f.b.__setitem__(f.sbytes_start + 3, 0x80),
        ),
    )
    hir_case(
        "bad-utf8-above-max",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xF4),
            f.b.__setitem__(f.sbytes_start + 1, 0x90),
            f.b.__setitem__(f.sbytes_start + 2, 0x80),
            f.b.__setitem__(f.sbytes_start + 3, 0x80),
        ),
    )
    hir_case("bad-utf8-trunc-end", "BadUtf8", lambda f: f.b.__setitem__(f.sbytes_start + 8, 0xE2))
    hir_case(
        "bad-utf8-bad-cont",
        "BadUtf8",
        lambda f: (
            f.b.__setitem__(f.sbytes_start, 0xE2),
            f.b.__setitem__(f.sbytes_start + 1, 0x82),
            f.b.__setitem__(f.sbytes_start + 2, 0x20),
        ),
    )
    # Expr row 0 is IntLit(tag=0, span 0..8, value i64 at 16..24, bool at 24, trailing 25..32)
    hir_case("bad-tag", "BadTag", lambda f: f.u16(f.row_at(0, 0), 999))
    hir_case("bad-tag-reserved", "BadRow", lambda f: f.u16(f.row_at(0, 0) + 2, 1))
    hir_case("bad-row-trailing", "BadRow", lambda f: f.b.__setitem__(f.row_at(0, 0) + 31, 1))
    hir_case("bad-bool", "BadValue", lambda f: f.b.__setitem__(f.row_at(0, 0) + 24, 2))
    # Expr row 2 is Binary(tag=2, op u8 at 12, pad 13..16, lhs at 16, rhs at 20)
    hir_case("bad-enum", "BadValue", lambda f: f.b.__setitem__(f.row_at(0, 2) + 12, 99))
    hir_case("bad-align-gap", "BadRow", lambda f: f.b.__setitem__(f.row_at(0, 2) + 13, 1))
    hir_case("bad-row-ref", "BadRef", lambda f: f.u32(f.row_at(0, 2) + 16, 999))
    # Symbol row 0: name u32 at 0, doc u32 at 4, modifiers u16 at 8, overloads at 16, polarity i8 at 40, sentinel i64 at 48
    hir_case("bad-string-id", "BadString", lambda f: f.u32(f.row_at(2, 0), 999))
    hir_case("bad-flags", "BadValue", lambda f: f.u16(f.row_at(2, 0) + 8, 0x100))
    hir_case("bad-i8-enum", "BadValue", lambda f: f.b.__setitem__(f.row_at(2, 0) + 40, 0xFE))
    hir_case("bad-i64-enum", "BadValue", lambda f: f.u32(f.row_at(2, 0) + 48, 99))
    hir_case("aliased-rows", "BadPool", lambda f: f.u32(f.row_at(2, 0) + 16, 0))
    # Expr row 3 is Call(tag=3, callee at 12, args (off,cnt) at 16..24, weights (off,cnt) at 24..32)
    hir_case("field-too-long", "FieldTooLong", lambda f: f.u32(f.row_at(0, 3) + 20, 99))
    hir_case("bad-list-align", "BadPool", lambda f: f.u32(f.row_at(0, 3) + 24, 1))

    # HirTiny limit & no-header cases (table 0 = TinyItem, stride 32)
    def tiny_case(name, expected_kind, edit):
        f = SnapshotFrame(tiny_bytes, [32])
        edit(f)
        cases["hirtiny-" + name] = (bytes(f.b), expected_kind)

    tiny_case("unexpected-header", "BadHeader", lambda f: f.u32(16, 1))
    tiny_case("too-many-strings", "TooManyStrings", lambda f: f.u32(28, 3))
    tiny_case("too-many-rows", "TooManyRows", lambda f: f.u32(48, 4))
    tiny_case("bad-blob-pad", "BadPool", lambda f: f.b.__setitem__(f.table_starts[0] - 1, 1))
    return cases


class SnapshotsTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.work = ROOT / "build/snapshots-test"
        shutil.rmtree(cls.work, ignore_errors=True)
        cls.generated = cls.work / "generated"
        run(BINARY, "generate", FIXTURE / "hir.seam", "--target", TARGET, "--out", cls.generated)

        # Compile native Rust test binary
        rust_dir = cls.work / "rust"
        rust_dir.mkdir(parents=True)
        shutil.copy(cls.generated / "snapshots.rs", rust_dir / "snapshots.rs")
        shutil.copy(FIXTURE / "check.rs", rust_dir / "check.rs")
        cls.rust = cls.work / "check"
        run(
            "rustc",
            "--edition=2024",
            "-Dwarnings",
            "-Wunreachable-pub",
            "-C",
            "opt-level=1",
            "-C",
            "debug-assertions",
            "-C",
            "overflow-checks",
            rust_dir / "check.rs",
            "-o",
            cls.rust,
        )

        # Compile pure-JDK Java test classes (HirSnapshot, HirTinySnapshot, Writers, Exceptions)
        classes = cls.work / "classes"
        java_sources = [
            p
            for p in sorted(cls.generated.glob("Hir*.java"))
            if not p.name.endswith("NativeSnapshot.java")
        ]
        run(
            "javac",
            "-Xlint:all,-restricted,-serial",
            "-Xdoclint:all/protected",
            "-Werror",
            "-d",
            classes,
            *java_sources,
            FIXTURE / "SnapshotsMain.java",
        )
        cls.java = (
            "java",
            "-Dfile.encoding=UTF-8",
            "-Dstdout.encoding=UTF-8",
            "-Dsun.stdout.encoding=UTF-8",
            "--enable-native-access=ALL-UNNAMED",
            "-cp",
            classes,
            "fixture.snapshots.SnapshotsMain",
        )

    def test_no_std_and_wasm32_rust_only_generation(self):
        wasm_out = self.work / "wasm-generated"
        run(
            BINARY,
            "generate",
            FIXTURE / "hir.seam",
            "--target",
            "wasm32-unknown-unknown",
            "--rust-only",
            "--out",
            wasm_out,
        )
        self.assertEqual(
            {p.name for p in wasm_out.iterdir()},
            {"seam.abi", "seam.json", "seam.rs", "snapshots.rs"},
        )
        self.assertEqual(
            (wasm_out / "snapshots.rs").read_text(),
            (self.generated / "snapshots.rs").read_text(),
        )
        # Always verify #![no_std] compilation on the host toolchain.
        nostd = self.work / "nostd.rs"
        nostd.write_text('#![no_std]\n#[path = "wasm-generated/snapshots.rs"]\npub mod snapshots;\n')
        nostd_rlib = self.work / "libnostd_snapshots.rlib"
        run(
            "rustc",
            "--edition=2024",
            "--crate-type",
            "rlib",
            "-Dwarnings",
            nostd,
            "-o",
            nostd_rlib,
        )
        self.assertTrue(nostd_rlib.is_file())

        # When the wasm32-unknown-unknown target sysroot is installed, compile for 32-bit wasm32 too.
        probe = subprocess.run(
            ["rustc", "--print", "target-libdir", "--target", "wasm32-unknown-unknown"],
            capture_output=True,
            text=True,
        )
        if probe.returncode == 0 and Path(probe.stdout.strip()).is_dir():
            wasm_rlib = self.work / "libwasm_snapshots.rlib"
            res = subprocess.run(
                [
                    "rustc",
                    "--edition=2024",
                    "--target",
                    "wasm32-unknown-unknown",
                    "--crate-type",
                    "rlib",
                    "-Dwarnings",
                    str(wasm_out / "snapshots.rs"),
                    "-o",
                    str(wasm_rlib),
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(res.returncode, 0, res.stderr)
            self.assertTrue(wasm_rlib.is_file())

    def test_writers_and_dumps_match_across_rust_bytes_and_memory_segment(self):
        out_rust = self.work / "golden-rust"
        out_java = self.work / "golden-java"
        out_rust.mkdir()
        out_java.mkdir()
        run(self.rust, "golden", out_rust)
        run(*self.java, "golden", out_java)
        for name in ("hir-full.bin", "hirtiny.bin"):
            r_bytes = (out_rust / name).read_bytes()
            j_bytes = (out_java / name).read_bytes()
            self.assertEqual(r_bytes, j_bytes, name)
            self.assertEqual(len(r_bytes) % 8, 0, name)

        r_dump = run(self.rust, "dump", out_rust / "hir-full.bin").stdout
        j_dump = run(*self.java, "dump", out_rust / "hir-full.bin").stdout
        self.assertEqual(r_dump, j_dump)
        self.assertIn("IntLit(32,true)", r_dump)
        self.assertIn("StrLit(hello café — 🦀✓)", r_dump)
        self.assertIn("Binary(16,", r_dump)
        self.assertIn("Binary(20,", r_dump)
        self.assertIn("pol=-16 sent=-9223372036854775808", r_dump)
        self.assertIn("pol=-1 sent=-20", r_dump)
        self.assertIn("pol=16 sent=16", r_dump)
        self.assertIn("Call(sym=0,args=[2],weights=[1.5, -2.25])", r_dump)

    def test_writer_errors_match(self):
        r_err = run(self.rust, "writer-errors").stdout
        j_err = run(*self.java, "writer-errors").stdout
        self.assertEqual(r_err, j_err)

    def test_reader_error_verdicts_and_random_corruptions_agree(self):
        out_bins = self.work / "verdict-bins"
        out_bins.mkdir()
        run(self.rust, "golden", out_bins)
        hir_bytes = (out_bins / "hir-full.bin").read_bytes()
        tiny_bytes = (out_bins / "hirtiny.bin").read_bytes()

        cases = error_cases(hir_bytes, tiny_bytes)
        reject_dir = self.work / "rejects"
        reject_dir.mkdir()
        for name, (payload, _) in sorted(cases.items()):
            (reject_dir / f"{name}.bin").write_bytes(payload)

        files = sorted(reject_dir.glob("*.bin"))
        r_verdicts = run(self.rust, "verdict", *files).stdout
        j_verdicts = run(*self.java, "verdict", *files).stdout
        self.assertEqual(r_verdicts, j_verdicts)

        expected_kinds = set()
        for line in r_verdicts.splitlines():
            parts = line.split()
            stem = parts[0][:-4]
            self.assertEqual(parts[1], "ERR", line)
            self.assertEqual(parts[2], cases[stem][1], line)
            expected_kinds.add(parts[2])
        # All 20 ErrorKind variants exercised!
        self.assertEqual(len(expected_kinds), 20, expected_kinds)

        # 300 seeded random byte flips / truncations: Rust, Java Bytes, and Java Segment all agree!
        fuzz_dir = self.work / "fuzz"
        fuzz_dir.mkdir()
        rng = random.Random(0x48495231)
        fuzz_files = []
        for idx in range(300):
            base = bytearray(hir_bytes if idx % 3 != 0 else tiny_bytes)
            prefix = "hir" if idx % 3 != 0 else tiny_bytes and "hirtiny"
            mode = idx % 5
            if mode == 0 and len(base) > 1:
                del base[rng.randrange(len(base)) :]
            elif mode == 1:
                base.extend(bytes(rng.randrange(1, 16)))
            else:
                for _ in range(rng.randrange(1, 4)):
                    pos = rng.randrange(len(base))
                    base[pos] ^= rng.randrange(1, 256)
            fpath = fuzz_dir / f"{prefix}-fuzz-{idx:03d}.bin"
            fpath.write_bytes(base)
            fuzz_files.append(fpath)

        r_fuzz = run(self.rust, "verdict", *fuzz_files).stdout
        j_fuzz = run(*self.java, "verdict", *fuzz_files).stdout
        self.assertEqual(r_fuzz, j_fuzz)

    def test_svm_native_snapshot_pointer_reader(self):
        svm_dir = self.work / "svm"
        svm_classes = svm_dir / "classes"
        compile_native(
            svm_classes,
            self.generated,
            *sorted(self.generated.glob("Hir*.java")),
            FIXTURE / "SnapshotsMain.java",
            FIXTURE / "NativeSnapshotsMain.java",
        )
        svm_bin = svm_dir / "hir-native-check"
        native_image(
            "-O1",
            "-cp",
            svm_classes,
            "fixture.snapshots.NativeSnapshotsMain",
            "-o",
            svm_bin,
        )
        bins = self.work / "svm-bins"
        bins.mkdir()
        run(self.rust, "golden", bins)
        native_dump = run(svm_bin, bins / "hir-full.bin").stdout
        rust_dump = run(self.rust, "dump", bins / "hir-full.bin").stdout
        self.assertEqual(native_dump, rust_dump)

        # Verify NativeSnapshot Pointer reader verdicts (including UTF-8 and aliased rows) match Rust.
        hir_bytes = (bins / "hir-full.bin").read_bytes()
        tiny_bytes = (bins / "hirtiny.bin").read_bytes()
        svm_reject_dir = self.work / "svm-rejects"
        svm_reject_dir.mkdir()
        for name, (payload, _) in sorted(error_cases(hir_bytes, tiny_bytes).items()):
            if not name.startswith("hirtiny-"):
                (svm_reject_dir / f"{name}.bin").write_bytes(payload)
        hir_files = sorted(svm_reject_dir.glob("*.bin"))
        native_verdicts = run(svm_bin, "verdict", *hir_files).stdout
        rust_verdicts = run(self.rust, "verdict", *hir_files).stdout
        self.assertEqual(native_verdicts, rust_verdicts)


if __name__ == "__main__":
    main(sys.modules[__name__], "snapshots-integration")
