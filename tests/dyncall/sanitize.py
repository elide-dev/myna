# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Replay probe.py's valid MDA1 cases through the generated C carriers under ASan and UBSan."""
import os
from pathlib import Path
import re
import subprocess
import sys

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
from support import ROOT, run

PROBE = ROOT / "build/dyncall"
WORK = PROBE / "sanitize"
HELPER = PROBE / "generated/DynCall-helpers.c"


def fixtures():
    # Use the actual generated symbol names and parameter lists for each K.
    helpers = re.findall(r"^uint64_t (myna_dc_[a-f0-9]+_(\d+))\(([^)]*)\) \{", HELPER.read_text(), re.M)
    declarations, calls, sizes = [], [], {}
    for symbol, k, params in helpers:
        size = sizes[int(k)] = len(params.split(",")) - 3
        declarations.append(f"extern uint64_t {symbol}({params});")
        words = ", ".join(f"row->words[{i}]" for i in range(size))
        calls.append(f"case {k}: return {symbol}(target, row->shape, (uintptr_t)out, {words});")

    rows = []
    for index, line in enumerate((PROBE / "records").read_text().splitlines()):
        signature, descriptor, expected, *raw = line.split()
        plan = bytes.fromhex(descriptor)
        abi, k, result, width, mask, count = plan[4:10]
        if plan[:4] != b"MDA\x01" or mask or len(raw) != count or len(expected) != width * 2:
            raise ValueError(f"invalid MDA1 fixture {index}")
        # MDA1 moves place slices of raw words at byte offsets in the register/stack frame.
        frame = bytearray(8 * sizes[k])
        pointers = {}
        for j in range(12, len(plan), 4):
            src, offset, low, flags = plan[j:j + 4]
            dest = low | ((flags & 1) << 8)
            length = (flags >> 1) & 15
            if raw[src].startswith("@"):
                if offset or dest % 8 or length != 8:
                    raise ValueError(f"partial pointer in case {index}")
                name = f"arg_{index}_{src}"
                data = ",".join(map(str, bytes.fromhex(raw[src][1:])))
                declarations.append(f"_Alignas(16) static unsigned char {name}[] = {{{data}}};")
                pointers[dest // 8] = f"(uintptr_t){name}"
            else:
                word = int(raw[src]).to_bytes(8, "little")
                frame[dest:dest + length] = word[offset:offset + length]
        words = [pointers.get(i, hex(int.from_bytes(frame[i*8:i*8+8], "little"))) for i in range(sizes[k])]
        shape = result | (width << 16) | (1 << 24)  # errno
        x87 = int(abi == 0 and signature[0] in "qI")
        expected_bytes = ",".join(map(str, bytes.fromhex(expected)))
        rows.append(f'{{"{signature}", {k}, {shape}, {x87}, {{{expected_bytes}}}, {{{",".join(words)}}}}},')
    if not rows:
        raise ValueError("empty record corpus")
    (WORK / "cases.inc").write_text("\n".join([
        *declarations, "static const struct example cases[] = {", *rows, "};",
        "static uint64_t invoke(const struct example *row, uintptr_t target, void *out) {",
        "  switch (row->k) {", *calls, "  default: abort();", "  }", "}", ""
    ]))


def main():
    if not HELPER.is_file():
        raise SystemExit("Run python3 tests/dyncall/probe.py first")
    WORK.mkdir(exist_ok=True)
    flags = ["-O1", "-g", "-fno-omit-frame-pointer", "-fsanitize=address,undefined",
             "-fno-sanitize-recover=all"]
    if sys.platform == "darwin":
        if not os.environ.get("SDKROOT"):
            os.environ["SDKROOT"] = subprocess.check_output(["xcrun", "--show-sdk-path"], text=True).strip()
        flags.append("-fuse-ld=/usr/bin/ld")
    os.environ.update(ASAN_OPTIONS="halt_on_error=1", UBSAN_OPTIONS="halt_on_error=1:print_stacktrace=1")
    for name, defines, expected in [
        ("asan", [], "AddressSanitizer: heap-buffer-overflow"),
        ("ubsan", ["-DMYNA_UB_CANARY"], "runtime error: signed integer overflow"),
    ]:
        binary = WORK / name
        run("clang++", "-std=c++17", *flags, *defines, HERE.parent / "fuzz/canary.cpp", "-o", binary)
        failed = run(binary, ok=False)
        (WORK / f"{name}.log").write_text(failed.stderr)
        if failed.returncode == 0 or expected not in failed.stderr:
            raise AssertionError(f"missing {name} canary report: {failed.stderr}")

    fixtures()
    # Keep the real foreign callees from the ABI probe. Instrument the generated
    # helpers, typed reference callers and harness in separate translation units.
    run("clang", "-std=c11", *flags, "-fno-lto", "-I", WORK, HERE / "sanitize.c",
        HELPER, PROBE / "references.c", PROBE / "records.o", "-o", WORK / "check")
    print(run(WORK / "check").stdout, end="")


if __name__ == "__main__":
    main()
