# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Compare C API initialization in fresh, already initialized GraalPy engines."""
import argparse
import hashlib
import json
from pathlib import Path
import platform
import re
import statistics
import subprocess

ROOT = Path(__file__).resolve().parents[2]
WORK = ROOT / "build/graalpy"


def digest(path):
    with path.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pairs", type=int, default=12)
    parser.add_argument("--bolt", action="store_true", help="use both Linux ELF builds with relocations")
    args = parser.parse_args()
    if args.pairs < 2:
        parser.error("at least two pairs required")
    modes = ["engine", "reference"]
    flags = ["-Ob", "-H:+AddAllCharsets", "-J-Xmx16g"]
    if args.bolt:
        modes = [m + "-bolt" for m in modes]
        flags.extend(["-H:-StripDebugInfo", "-H:-DeleteLocalSymbols", "-H:NativeLinkerOption=-Wl,--emit-relocs"])
    sources = [p for p in (ROOT / "tools/graalpy").rglob("*") if p.suffix in (".java", ".py", ".xml")]
    sources.extend(WORK / path for path in ("graalpy.seam", "capi-table.c", "GraalPyCalls.java", "bindings/seam-attach.c",
                                            "bindings/MynaCApi.java", "bindings/MynaCApiDirectives.java"))
    cpu = (subprocess.check_output(["sysctl", "-n", "machdep.cpu.brand_string"], text=True).strip()
           if platform.system() == "Darwin" else subprocess.check_output(["lscpu"], text=True))
    data = {"cpu": cpu, "source_sha256": {str(p.relative_to(ROOT)): digest(p) for p in sources},
            "machine": platform.machine(), "os": platform.platform(),
            "revision": subprocess.check_output(["git", "rev-parse", "HEAD"], text=True, cwd=ROOT).strip(),
            "binary_sha256": {mode: digest(WORK / mode) for mode in modes},
            "toolchain": json.loads((ROOT / "tools/graalvm.json").read_text())["version"],
            "native_image_flags": flags, "samples": []}
    for i in range(args.pairs):
        for mode in modes[::1 if i % 2 == 0 else -1]:
            result = subprocess.run([WORK / mode, "--measure"], text=True, stdout=subprocess.PIPE, check=True, cwd=WORK)
            time = re.search(r"^C API initialization \(ns\) (\d+)$", result.stdout, re.MULTILINE)
            if not time or "GraalPy C API smoke passed" not in result.stdout:
                raise RuntimeError(result.stdout)
            data["samples"].append(dict(pair=i, mode=mode, ns=int(time[1])))
    (WORK / "startup.json").write_text(json.dumps(data, indent=2) + "\n")
    for mode in modes:
        samples = [s["ns"] / 1e6 for s in data["samples"] if s["mode"] == mode]
        print(f"{mode} median {statistics.median(samples):.2f} ms, range {min(samples):.2f}–{max(samples):.2f} ms")


if __name__ == "__main__":
    main()
