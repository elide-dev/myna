# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Collect or read native-image survey artifacts without running a benchmark."""
import argparse
from collections import defaultdict
from dataclasses import dataclass
import gzip
import hashlib
import json
from pathlib import Path
import re
from statistics import median
import sys

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE.parent))
import survey

VERSION = "0.31.0"
REVISION = "15825ae24ffb5473bd7a80965a678f6b5da6fa97"
DATA = HERE / VERSION
FULL_UPCALLS = HERE.parent / "upcalls/baselines/readme.json"
HOSTS = {"amd64": "x86_64", "arm64": "arm64"}
# Numbers of cases in the tagged, unfiltered survey (excluding the JVM).
SUITES = {"cells": 124, "comparison": 21, "floor": 42, "upcalls": 30}


@dataclass(frozen=True)
class Measurement:
    iterations: int
    times: tuple
    rss: float
    instructions: float | None
    allocated: float | None

    @property
    def variable(self):
        center = self.center
        return (max(self.times) > 1.10 * min(self.times)
                or median(abs(t - center) for t in self.times) > 0.02 * center)

    @property
    def center(self):
        return median(self.times)


def measure(group, suite):
    if sorted(r["fork"] for r in group) != list(range(5)):
        raise ValueError("Expected five distinct forks")
    times, instructions, rss, heap = [], [], [], []
    counts = set()
    for row in group:
        rss.append(row["process"]["peak_rss_bytes"] / 2**20)
        if suite == "upcalls":
            if row["iterations"] <= 0:
                raise ValueError("Invalid upcall count")
            if len(row["samples_ns"]) != 12 or min(row["samples_ns"]) <= 0:
                raise ValueError("Invalid upcall timings")
            counts.add(row["iterations"])
            times.append(median(row["samples_ns"]) / row["iterations"])
            continue
        samples = row["samples"]
        if len(samples) != 10 or any(min(s["ns"], s["iterations"]) <= 0 or s["case"] != row["case"] for s in samples):
            raise ValueError("Invalid loop samples")
        if suite == "cells" and not all(s["compiled"] for s in samples):
            raise ValueError("Uncompiled cell sample")
        if suite in ("cells", "comparison"):
            heap.extend(s["allocated_bytes"] / s["iterations"] for s in samples)
        counts.update(s["iterations"] for s in samples)
        times.append(median(s["ns"] / s["iterations"] for s in samples))
        if suite != "floor" or row["mode"] == "svm":
            if any(s["instructions"] <= 0 or s["cycles"] <= 0 for s in samples):
                raise ValueError("Missing loop counters")
            instructions.append(median(s["instructions"] / s["iterations"] for s in samples))
    if len(counts) != 1 or min(counts) <= 0 or min(rss) <= 0:
        raise ValueError("Mixed workloads or missing memory data")
    return Measurement(counts.pop(), tuple(times), median(rss),
                       median(instructions) if instructions else None, max(heap, default=None))


def validate(data, arch, suite):
    build, host = data["build"], data["host"]
    if build["revision"] != REVISION or build["dirty"].strip() or not build["sources"] or not build["binaries"]:
        raise ValueError(f"Unexpected build for {arch}/{suite}")
    if HOSTS[arch] not in host["machine"] or not host["cpu"] or data["forks"] != 5 or data["smoke"]:
        raise ValueError(f"Unexpected host or partial run for {arch}/{suite}")
    expected = {"amd64": "Threadripper PRO 9965WX", "arm64": "Apple M5 Ultra"}
    if expected[arch] not in host["cpu"]:
        raise ValueError(f"Unexpected CPU for {arch}/{suite}")
    groups = defaultdict(list)
    for row in data["results"]:
        groups[row.get("mode", ""), row["case"]].append(row)
    # The dedicated Linux upcall run also includes two NFI closure controls.
    expected_count = 32 if (arch, suite) == ("amd64", "upcalls") else SUITES[suite]
    if len(groups) != expected_count:
        raise ValueError(f"Incomplete {suite} survey, got {len(groups)} cases")
    if suite == "upcalls":
        if (set(build["cases"]) != {case for _, case in groups}
                or any(r["campaign"] != build["campaign"] for r in data["results"])):
            raise ValueError("Mixed upcall campaigns")
    return {key: measure(rows, suite) for key, rows in groups.items()}


def upcalls_data(build, rows):
    return dict(build=build, host=dict(machine=build["machine"], cpu=build["cpu"]),
                forks=build["forks"], smoke=False, results=rows)


def full_upcalls(payload):
    report = json.loads(payload)
    rows = []
    for case, records in report["samples"].items():
        for fork, row in enumerate(records):
            if case != row["case"]:
                raise ValueError("Mismatched upcall case")
            rows.append(dict(row, fork=fork))
    return upcalls_data(report["metadata"], rows)


def read(arch, suite):
    if (arch, suite) == ("amd64", "upcalls"):
        return FULL_UPCALLS, full_upcalls(FULL_UPCALLS.read_bytes())
    source = DATA / f"{arch}-{suite}.json.gz"
    return source, json.loads(gzip.decompress(source.read_bytes()))


def collect(directory, arch, suite):
    source = directory / f"survey-{arch}-{suite}"
    if (arch, suite) == ("amd64", "upcalls"):
        payload = (directory / "svm-upcall-baseline/baseline.json").read_bytes()
        validate(full_upcalls(payload), arch, suite)
        FULL_UPCALLS.write_bytes(payload)
        return
    if suite == "upcalls":
        _, _, _, rows = survey.load(source)
        build = json.loads((source / "results/metadata.json").read_text())
        payload = json.dumps(upcalls_data(build, rows)).encode()
    else:
        payload = (source / "results.json").read_bytes()
    data = json.loads(payload)
    validate(data, arch, suite)
    DATA.mkdir(exist_ok=True)
    if suite == "comparison":
        # Keep the seven executable loop bodies, including their cold paths.
        asm = (source / "ffm-aot.asm").read_bytes()
        if hashlib.sha256(asm).hexdigest() != data["build"]["assembly"]["build/comparison/ffm-aot.asm"]:
            raise ValueError("FFM disassembly does not match this build")
        loops = re.findall(rb"^[0-9a-f]+ <_?Jvm\$\w*CriticalFfm_run_\w+>:\n.*?(?=\n\n)", asm, re.M | re.S)
        if len(loops) != 7:
            raise ValueError("Missing critical FFM loops")
        (DATA / f"{arch}-ffm.asm.gz").write_bytes(gzip.compress(b"\n\n".join(loops), compresslevel=9, mtime=0))
    if suite == "floor":
        metadata = (source / "callsite-evidence.json").read_bytes()
        asm = (source / "callsite-evidence.asm").read_bytes()
        info = json.loads(metadata)
        if info["build"] != data["build"] or hashlib.sha256(asm).hexdigest() != info["retained_disassembly_sha256"]:
            raise ValueError("Disassembly does not match this build")
        (DATA / f"{arch}-callsite.json").write_bytes(metadata)
        (DATA / f"{arch}-callsite.asm.gz").write_bytes(gzip.compress(asm, compresslevel=9, mtime=0))
    (DATA / f"{arch}-{suite}.json.gz").write_bytes(gzip.compress(payload, compresslevel=9, mtime=0))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("artifacts", type=Path)
    args = parser.parse_args()
    for host in HOSTS:
        for suite in SUITES:
            collect(args.artifacts, host, suite)
