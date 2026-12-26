# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Run one unmodified GraalPy workload under the embedded Smoke host."""
from importlib.metadata import version
from pathlib import Path
import sys
import time


def ensure_packages(**requirements):
    for name, expected in requirements.items():
        actual = version(name)
        if actual != expected:
            raise RuntimeError(f"{name} {actual}, expected {expected}")


def prepare(path):
    scope = {"__file__": str(path), "__name__": "benchmark", "ensure_packages": ensure_packages}
    exec(compile(path.read_text(), str(path), "exec"), scope)
    if path.name == "c-pydantic-validate.py":
        return scope["__benchmark__"]
    scope["setup"]()
    return scope["run"]


def run(args):
    benchmark, packages, warmups, rounds, *controls = args
    sys.path.insert(0, packages)
    workload = prepare(Path(benchmark))
    for _ in range(int(warmups)):
        workload()
    if not controls:
        # CAPITiming prints cumulative reports once per second. Surround the
        # measured rounds with settled snapshots from this same JVM. Sleeping
        # is confined to the JVM count check, outside any perf measurement.
        time.sleep(2.2)
        print("Myna C API warmup complete", flush=True)
        for _ in range(int(rounds)):
            workload()
        print("Myna C API workload complete", flush=True)
        time.sleep(2.2)
        print("Myna C API counts complete", flush=True)
        return

    # Acknowledge both transitions. Import, setup, warmup and teardown must stay outside perf.
    ctl, ack = controls
    with open(ctl, "wb", buffering=0) as send, open(ack, "rb", buffering=0) as receive:
        def command(name):
            send.write(name + b"\n")
            if receive.readline().lstrip(b"\0") != b"ack\n":
                raise RuntimeError("missing perf acknowledgement")

        command(b"enable")
        try:
            for _ in range(int(rounds)):
                workload()
        finally:
            command(b"disable")


if __name__ == "__main__":
    run(sys.argv[1:])
