# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Run the Native Image suites on a dedicated host and export loop wall times to CodSpeed."""
import argparse
from collections import defaultdict
import hashlib
import json
import os
from pathlib import Path
import platform
import re
from statistics import median
import subprocess
import sys

from floor.cases import ERRNO_CASES
from native.walltime import report
from survey import load, summarize

ROOT = Path(__file__).resolve().parents[1]
FORKS = 5
# CodSpeed's walltime schema uses integer nanoseconds. A single leaf can take under 1 ns.
BLOCK = 256
SOURCES = {"comparison": "Measure.java", "floor": "FloorMeasure.java",
           "cells": "CellBench.java", "upcalls": "Measure.java"}
CASES = {
    "comparison": ("generated-normal", "generated-leaf", "generated-static-jni",
                   "generated-ffm", "generated-critical-ffm", "generated-library-ffm",
                   "generated-static-critical-ffm", "generated-typed-critical-ffm",
                   "generated-loader-critical-ffm"),
    "floor": ("dyncall-k0", "dyncall-k0-leaf", "dyncall-k8", "dyncall-struct16",
              "words-k0", "words-k0-leaf", "words-k8", "words-struct16",
              *ERRNO_CASES, "batch-16", "batch-256"),
    "cells": ("typed-leaf", "typed-step", "typed-ffm-leaf", "typed-ffm-step", "glue-leaf",
              "glue-step", "interop-leaf", "typed-sum-range-32", "bounded-sum-range-32",
              "typed-sum-range-64", "bounded-sum-range-64", "typed-ranges-256", "generic-ranges-256",
              "glue-create-adopt-native-256", "glue-text-truffle-utf8"),
    # Worker handoff and registration have their own manual survey. Keep the caller's hot path here.
    "upcalls": ("static-caller", "dynamic-caller", "bound-caller", "bound-hook-caller",
                "guest-bound-batch-caller", "reducer-cell-caller"),
}


# Rebuilt images on unclemax shifted 4.00→4.25, 5→7 and 7→6 cycles/op with
# unchanged instruction counts. Keep the full evidence out of automatic wall-time comparisons.
MUTED_LINUX = {"generated-leaf", "generated-typed-critical-ffm", "words-k0-leaf"}


def mute_reason(cohort, name, times, rates):
    if cohort.startswith("linux-amd64-") and name in MUTED_LINUX:
        return "muted (build variation)"
    if rates and max(rates) > min(rates) * 1.10:
        return "muted (cycle rate)"
    center = median(times)
    if median(abs(t - center) for t in times) > center * 0.02 or max(times) > min(times) * 1.10:
        return "muted (timing spread)"
    return None


def host():
    target = {("Darwin", "arm64"): "macos-arm64", ("Linux", "x86_64"): "linux-amd64"}[
        platform.system(), platform.machine()]
    runner = os.environ.get("RUNNER_NAME", platform.node())
    cpu = (subprocess.check_output(["sysctl", "-n", "machdep.cpu.brand_string"], text=True).strip()
           if sys.platform == "darwin" else next(line.split(":", 1)[1].strip()
           for line in Path("/proc/cpuinfo").read_text().splitlines() if line.startswith("model name")))
    identity = dict(target=target, runner=runner, cpu=cpu, cores=os.cpu_count())
    key = hashlib.sha256(json.dumps(identity, sort_keys=True).encode()).hexdigest()[:12]
    return identity, f"{target}-{key}"


def command(suite):
    args = [sys.executable, f"benchmarks/{suite}/run.py", "run", "--forks", str(FORKS)]
    if suite == "upcalls":
        return args + ["--cases", ",".join(CASES[suite])]
    args += ["--counters", "--iterations", "4194304"]
    if suite == "floor":
        return args + ["--svm-cases", ",".join(CASES[suite])]
    if suite == "cells":
        return args + ["--cases", "^(" + "|".join(map(re.escape, CASES[suite])) + ")$"]
    return args + ["--native-only", "--generated-only"]


def export(suite, cohort, rows, results):
    groups = defaultdict(list)
    for row in rows:
        name = row["case"]
        if name in CASES[suite]:
            groups[name].append(row)
    for name in CASES[suite]:
        group = groups[name]
        if sorted(r["fork"] for r in group) != list(range(FORKS)):
            raise ValueError(f"Expected {FORKS} processes for {suite}/{name}")
        times = []
        durations = []
        rates = []
        for row in group:
            process = row["process"]
            if process["peak_rss_bytes"] <= 0 or process["pid"] <= 0:
                raise ValueError(f"Missing process measurements for {name}")
            if suite == "upcalls":
                if process.get("instructions", 0) <= 0:
                    raise ValueError(f"Missing process counters for {name}")
                samples, count = row["samples_ns"], row["iterations"]
                warmup = row["warmup_iters"]
            else:
                rounds = row["samples"]
                count = rounds[0]["iterations"]
                if any(s["iterations"] != count or min(s.get("instructions", 0), s.get("cycles", 0)) <= 0 for s in rounds):
                    raise ValueError(f"Invalid loop counters for {name}")
                samples, warmup = [s["ns"] for s in rounds], 10 * count
                if min(samples) <= 0:
                    raise ValueError(f"Invalid elapsed time for {name}")
                rates.append(median(s["cycles"] / s["ns"] for s in rounds))
            if count < BLOCK or count % BLOCK or min(samples) < count // BLOCK:
                raise ValueError(f"Invalid timing block for {name}")
            times.append(median(samples) / count)
            if durations and (count, warmup) != workload:
                raise ValueError(f"Mixed workloads for {name}")
            workload = count, warmup
            durations.append(round(median(samples)))
        center = median(times)
        mad = median(abs(t - center) for t in times)
        reason = mute_reason(cohort, name, times, rates)
        yield (f"| {name} | {center:.4f} | {min(times):.4f}–{max(times):.4f} | "
               f"{100 * mad / center:.2f}% | {reason or 'submitted'} |")
        if reason:
            continue
        # One series per URI. Each independent process contributes one median.
        key = f"{cohort}/{suite}/{name}/x{BLOCK}"
        payload = report(dict(case=key, pid=os.getpid(), iterations=count // BLOCK,
                              warmup_iters=warmup // BLOCK, samples_ns=durations))
        payload["benchmarks"][0]["uri"] = f"benchmarks/{suite}/{SOURCES[suite]}::{key}"
        if not results:
            results.update(payload)
        else:
            results["benchmarks"].extend(payload["benchmarks"])



def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("suites", nargs="+", choices=CASES)
    args = parser.parse_args()
    folder = Path(os.environ["CODSPEED_PROFILE_FOLDER"]) / "results"
    folder.mkdir(parents=True, exist_ok=True)
    results = {}
    machine, cohort = host()
    for suite in args.suites:
        # The native runners collect and validate raw evidence. Only this adapter publishes it.
        env = dict(os.environ, MYNA_BENCH_PID="1")
        env.pop("CODSPEED_PROFILE_FOLDER")
        env["MYNA_BENCH_PERF"] = "1" if suite == "upcalls" else "0"
        subprocess.run(command(suite), cwd=ROOT, env=env, check=True)
        directory = ROOT / "build" / suite
        revision, _, forks, rows = load(directory)
        if forks != FORKS or revision != subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip():
            raise ValueError(f"Stale or incomplete build for {suite}")
        (directory / "hardware.json").write_text(json.dumps(dict(machine=machine, cohort=cohort), indent=2))
        lines = [*summarize(directory), "", f"## {cohort} fork variation", "",
                 "| Case | ns/op | Process range | Relative MAD | CodSpeed |", "|---|---:|---:|---:|---|",
                 *export(suite, cohort, rows, results)]
        (directory / "hardware.md").write_text("\n".join(lines) + "\n")
        print("\n".join(lines), flush=True)
    if not results:
        raise ValueError("All wall times muted. Inspect hardware.md before retrying.")
    with (folder / f"{os.getpid()}.json").open("x") as out:
        json.dump(results, out)


if __name__ == "__main__":
    main()
