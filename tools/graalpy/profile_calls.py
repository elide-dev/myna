# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Capture Linux PMU evidence and matching GraalPy JVM call counts for myna#266."""
import argparse
from collections import Counter
import json
import os
from pathlib import Path
import platform
import re
import shutil
import subprocess
import tempfile

from measure import ROOT, WORK, digest

DRIVER = Path(__file__).with_name("profile_workload.py").resolve()
CONTROL = WORK / "reference-profile"


def periods(lines):
    # perf script --hide-call-graph keeps just the sampled IP. Including callers
    # here would charge the time spent in Python and native helpers to the bridge.
    totals = Counter()
    for line in lines:
        if not line.strip() or line.startswith("#"):
            continue
        match = re.fullmatch(r"\s*(\d+)\s+[\da-fA-F]+\s+(.+?)\s*", line)
        if not match:
            raise ValueError("unexpected perf script record: " + line)
        totals[match[2]] += int(match[1])
    if not totals.total():
        raise ValueError("no cycle samples")
    return {"period": totals.total(), "symbols": dict(totals.most_common())}


def call_count(log):
    # Read the last complete interval before the marker.
    counts = re.findall(r"^\s*Total:\s+(\d+)\s+\d+ms", log, re.MULTILINE)
    if not counts:
        raise ValueError("missing GraalPy CAPITiming report")
    return int(counts[-1])


def jvm_counts(log):
    before, rest = log.split("Myna C API warmup complete", 1)
    _, rest = rest.split("Myna C API workload complete", 1)
    after, _ = rest.split("Myna C API counts complete", 1)
    counts = {"warmup": call_count(before), "full": call_count(after)}
    if counts["full"] <= counts["warmup"]:
        raise RuntimeError("no additional C API calls recorded")
    return counts


def workloads(source):
    suite = source / "graalpython/com.oracle.graal.python.benchmarks/python"
    return [suite / "macro/c-pydantic-validate.py", *sorted((suite / "micro/numpy").glob("bench_core.*.py"))]


def record(output, benchmark, packages, warmup, rounds, cp):
    folder = output / benchmark.stem
    folder.mkdir()
    args = [DRIVER, benchmark, packages, str(warmup)]
    print(benchmark.name, flush=True)
    data = folder / "perf.data"
    with tempfile.TemporaryDirectory() as temp:
        ctl, ack = Path(temp) / "control", Path(temp) / "ack"
        os.mkfifo(ctl)
        os.mkfifo(ack)
        command = ["perf", "record", "--delay=-1", f"--control=fifo:{ctl},{ack}", "-o", data,
                   "-e", "cycles:u", "--call-graph", "dwarf", "--",
                   output / CONTROL.name, *args, str(rounds), ctl, ack]
        with (folder / "native.log").open("w") as log:
            subprocess.run(command, check=True, stdout=log, stderr=subprocess.STDOUT)
    if re.search(r"lost [1-9]\d* chunks", (folder / "native.log").read_text(), re.IGNORECASE):
        raise RuntimeError("perf lost samples, retry on a quieter host or lower the sampling frequency")
    leaves = subprocess.check_output(["perf", "script", "-i", data, "--hide-call-graph",
                                      "-F", "period,ip,sym,dso"], text=True)
    result = periods(leaves.splitlines())
    with (folder / "jvm.log").open("w+") as log:
        subprocess.run(["java", "--enable-native-access=ALL-UNNAMED", "-Dpython.CAPITiming=1000",
                        "-cp", cp, "dev.elide.myna.graalpy.Smoke", *args, str(rounds)],
                       check=True, stdout=log, stderr=subprocess.STDOUT)
        log.seek(0)
        result["jvm_calls"] = jvm_counts(log.read())
    result["perf_data_sha256"] = digest(data)
    (folder / "self.json").write_text(json.dumps(result, indent=2) + "\n")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path, help="matching GraalPy checkout")
    parser.add_argument("packages", type=Path, help="GraalPy environment site-packages")
    parser.add_argument("output", type=Path, help="new evidence directory")
    parser.add_argument("--case", help="one benchmark file stem")
    parser.add_argument("--warmup", type=int, default=2)
    parser.add_argument("--rounds", type=int, default=5)
    args = parser.parse_args()
    if platform.system() != "Linux" or min(args.warmup, args.rounds) < 1:
        parser.error("Linux and positive warmup and round counts required")
    cases = workloads(args.source.resolve())
    if not args.case and len(cases) < 2:
        parser.error("NumPy suite missing")
    cases = [p for p in cases if not args.case or args.case == p.stem]
    if not cases or not all(p.is_file() for p in cases) or not args.packages.is_dir():
        parser.error("missing workload or site-packages")
    build = json.loads(CONTROL.with_suffix(".json").read_text())
    classes = WORK / (CONTROL.name + "-classes")
    jars = (WORK / "classpath").read_text().strip()
    if (build["graalvm"] != json.loads((ROOT / "tools/graalvm.json").read_text())["version"]
            or build["jars_sha256"] != {Path(p).name: digest(Path(p)) for p in jars.split(os.pathsep) if p.endswith(".jar")}
            or build["classes_sha256"] != {str(p.relative_to(classes)): digest(p) for p in classes.rglob("*.class")}):
        parser.error("the GraalPy toolchain or JVM control changed since the profile build")
    cp = str(classes) + os.pathsep + jars
    output = args.output.resolve()
    output.mkdir(parents=True)
    shutil.copy2(CONTROL, output / CONTROL.name)
    if digest(output / CONTROL.name) != build["binary_sha256"]:
        parser.error("the profile executable changed since the build")
    sources = [Path(__file__).resolve(), DRIVER, *cases]
    if any(p.parent.name == "numpy" for p in cases):
        sources.extend(cases[-1].parent / name for name in ["common.py", "bench_core.py"])
    manifest = {
        "build": build, "source_sha256": {p.name: digest(p) for p in sources},
        "cpu": subprocess.check_output(["lscpu"], text=True), "platform": platform.platform(),
        "perf": subprocess.check_output(["perf", "version"], text=True).strip(),
        "warmup": args.warmup, "rounds": args.rounds,
        "packages": sorted(p.name for p in args.packages.glob("*.dist-info")),
        "extensions_sha256": {str(p.relative_to(args.packages)): digest(p)
                              for p in sorted(args.packages.rglob("*.so"))},
        "cpus": sorted(os.sched_getaffinity(0)),
    }
    (output / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n")
    for benchmark in cases:
        record(output, benchmark, args.packages.resolve(), args.warmup, args.rounds, cp)


if __name__ == "__main__":
    main()
