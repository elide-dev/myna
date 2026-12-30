# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Resource totals for one fresh process, separate from the timed loop."""
import os
from pathlib import Path
import signal
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]


def parse_time(output, darwin):
    if darwin:
        labels = {"maximum resident set size": "peak_rss_bytes",
                  "instructions retired": "instructions", "cycles elapsed": "cycles"}
        metrics = {}
        for line in output.splitlines():
            fields = line.split(maxsplit=1)
            if len(fields) == 2 and fields[1] in labels:
                metrics[labels[fields[1]]] = int(fields[0])
    else:
        # GNU time %M is KiB. Darwin reports bytes.
        metrics = {"peak_rss_bytes": int(output.strip()) * 1024}
    if metrics.get("peak_rss_bytes", 0) <= 0:
        raise ValueError(f"Missing peak RSS from time: {output}")
    return metrics


def parse_perf(output):
    metrics = {}
    scopes = set()
    for line in output.splitlines():
        if not line or line.startswith("#"):
            continue
        value, _, event, _, percent, *_ = line.split(";")
        # perf can restrict a request to user space and append :u to both events.
        name = event.removesuffix(":u")
        if name in ("instructions", "cycles"):
            scopes.add(event != name)
            if float(percent) < 99.9:
                raise ValueError(f"Multiplexed counter: {line}")
            metrics[name] = int(value)
    if len(metrics) != 2 or min(metrics.values()) <= 0:
        raise ValueError(f"Missing hardware counters: {output}")
    if len(scopes) != 1:
        raise ValueError("Mismatched perf event scopes")
    if True in scopes:
        metrics["counter_scope"] = "linux-user-process"
    return metrics


def measure_process(command, timeout=300):
    darwin = sys.platform == "darwin"
    with tempfile.TemporaryDirectory() as directory:
        path = Path(directory) / "time"
        options = ["-l"] if darwin else ["-f", "%M"]
        args = ["/usr/bin/time", *options, "-o", str(path), *map(str, command)]
        counters = not darwin and os.getenv("MYNA_BENCH_PERF") == "1"
        perf = Path(directory) / "perf"
        if counters:
            # Keep time next to the application so its RSS excludes perf.
            args = ["perf", "stat", "--no-big-num", "-x", ";", "-o", str(perf),
                    "-e", "instructions,cycles", "--", *args]
        # A timeout must also stop the executable below time.
        with subprocess.Popen(args, cwd=ROOT, text=True, stdout=subprocess.PIPE,
                              stderr=subprocess.PIPE, start_new_session=True) as proc:
            try:
                out, err = proc.communicate(timeout=timeout)
            except subprocess.TimeoutExpired:
                os.killpg(proc.pid, signal.SIGKILL)
                proc.communicate()
                raise
            result = subprocess.CompletedProcess(args, proc.returncode, out, err)
            if result.returncode:
                raise RuntimeError(f"Command failed ({result.returncode}): {args}\n{out}\n{err}")
        metrics = parse_time(path.read_text(), darwin)
        if os.getenv("MYNA_BENCH_PID"):
            # Record the image PID separately from the time or perf wrapper.
            pid, = [int(line.split("=")[1]) for line in err.splitlines() if line.startswith("myna-bench-pid=")]
            metrics["pid"] = pid
        if counters:
            metrics.update(parse_perf(perf.read_text()))
        return result, metrics
