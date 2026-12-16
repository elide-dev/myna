# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Rebuild and measure typed and generic MDC1 callback dispatch in a linked-only image."""
import json
import os
from pathlib import Path
import platform
from statistics import median
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "tests"))
from support import BINARY, TARGET, run, sha256_file


def main():
    work = ROOT / "build/dyncall-sites"
    fixture = ROOT / "tests/dyncall"
    subprocess.run([sys.executable, fixture / "sites.py"], cwd=ROOT, check=True)
    app = work / "sites"
    sources = [fixture / "sites.py", *sorted((fixture / "sites").glob("*")),
               Path(__file__), Path(__file__).with_name("Dispatch.java"),
               *sorted(work.glob("*/*.java")), work / "cases"]
    cpu = ("sysctl", "-n", "machdep.cpu.brand_string") if sys.platform == "darwin" else ("lscpu",)
    symbols = [line.split()[-1] for line in run("llvm-nm", app).stdout.splitlines()
               if any(part in line for part in ("dc_dispatch", "ffi_upcall", "NestedUpcalls", "UpcallStub",
                                                 "Adapter__dispatch", "Dispatch__lambda"))]
    if not symbols:
        raise ValueError("missing callback symbols")
    with (work / "dispatch.disassembly").open("w") as out:
        subprocess.run(["llvm-objdump", "--disassemble-symbols=" + ",".join(symbols), app],
                       stdout=out, check=True)
    count = 16384
    results = {
        "revision": run("git", "rev-parse", "HEAD").stdout.strip(),
        "platform": platform.platform(), "cpu": run(*cpu).stdout.strip(), "target": TARGET,
        "compiler": run("cc", "--version").stdout.strip(),
        "graalvm": run(Path(os.environ["GRAALVM_HOME"]) / "bin/native-image", "--version").stdout.strip(),
        "flags": {"native_image": "-O2 --macro:truffle-svm -H:ForeignUpcallSlots=2 -H:-DeleteLocalSymbols -H:-StripDebugInfo", "kernel": "-O2 -fPIC"},
        "sources": {str(p.relative_to(ROOT)): sha256_file(p) for p in sources if p.is_file()},
        "binaries": {p.name: sha256_file(p) for p in [BINARY, app, work / "targets.o"]},
        "iterations": count, "warmup_batches": 3, "forks": [],
    }
    kinds = ("typed", "raw")
    for fork in range(5):
        for kind in kinds if fork % 2 == 0 else reversed(kinds):
            samples = list(map(int, run(app, work / "cases", kind, count, 7).stdout.splitlines()))
            if len(samples) != 12 or min(samples) <= 0:
                raise ValueError(f"invalid {kind} samples")
            results["forks"].append({"case": kind, "fork": fork, "samples_ns": samples})
    output = work / "dispatch.json"
    output.write_text(json.dumps(results, indent=2) + "\n")
    print(output)
    for kind in kinds:
        times = [median(r["samples_ns"]) / count for r in results["forks"] if r["case"] == kind]
        print(f"{kind}: {median(times):.2f} ns/call ({min(times):.2f}–{max(times):.2f})")


if __name__ == "__main__":
    main()
