# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Summarize one Native Image survey artifact, keeping process totals separate."""
import argparse
from collections import defaultdict
import json
from pathlib import Path
from statistics import median


def load(directory):
    path = directory / "results.json"
    if path.exists():
        data = json.loads(path.read_text())
        return data["build"]["revision"], data["host"]["machine"], data["forks"], data["results"]
    directory = directory / "results"
    meta = json.loads((directory / "metadata.json").read_text())
    rows = []
    for case in meta["cases"]:
        for fork in range(meta["forks"]):
            row = json.loads((directory / f"{case}-{fork}.json").read_text())
            if row["campaign"] != meta["campaign"] or row["case"] != case:
                raise ValueError(f"Mismatched upcall record for {case}")
            rows.append(dict(row, fork=fork))
    return meta["revision"], meta["machine"], meta["forks"], rows


def summarize(directory):
    revision, machine, forks, rows = load(directory)
    groups = defaultdict(list)
    for row in rows:
        groups[row.get("mode", ""), row["case"]].append(row)
    yield f"# {machine} at `{revision}`"
    yield ""
    yield f"Medians across {forks} processes. Per-op metrics use measured rounds. Process totals include startup and warmup."
    metrics = [("instructions", "Instructions/op"), ("cycles", "Cycles/op"), ("allocated_bytes", "Java heap B/op")]
    metrics = [(key, label) for key, label in metrics
               if any(key in sample for row in rows for sample in row.get("samples", []))]
    yield ""
    yield "| Mode | Case | ns/op | Peak RSS MiB | Instructions/process | Cycles/process |" + "".join(f" {label} |" for _, label in metrics)
    yield "|---|---|---:|---:|---:|---:|" + "---:|" * len(metrics)
    for (mode, case), group in sorted(groups.items()):
        if sorted(r["fork"] for r in group) != list(range(forks)):
            raise ValueError(f"Incomplete forks for {case}")
        times = []
        for row in group:
            if "samples_ns" in row:
                times.append(median(row["samples_ns"]) / row["iterations"])
            else:
                times.append(median(s["ns"] / s["iterations"] for s in row["samples"]))
        totals = []
        for key in ("peak_rss_bytes", "instructions", "cycles"):
            values = [r.get("process", {}).get(key) for r in group]
            if None in values:
                totals.append("—")
            elif key == "peak_rss_bytes":
                totals.append(f"{median(values) / 2**20:.2f}")
            else:
                totals.append(f"{median(values):,.0f}")
        for key, _ in metrics:
            if all(r.get("samples") and all(key in s for s in r["samples"]) for r in group):
                values = [median(s[key] / s["iterations"] for s in r["samples"]) for r in group]
                totals.append(f"{median(values):.3f}")
            else:
                totals.append("—")
        yield f"| {mode} | {case} | {median(times):.3f} | " + " | ".join(totals) + " |"


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    print("\n".join(summarize(parser.parse_args().directory)))
