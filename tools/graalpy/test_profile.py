# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Evidence checks for the GraalPy downcall decision."""
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

from profile_calls import call_count, jvm_counts, periods, workloads
from profile_workload import run


class ProfileTest(unittest.TestCase):
    def test_keep_unknown_cycles_and_weight_by_period(self):
        result = periods(["  111 7ff abc (a.so)", "   22 7ff abc (a.so)",
                          "   11 7af abc (b.so)", "  900 8ff [unknown] ([unknown])"])
        self.assertEqual(result["period"], 1044)
        self.assertEqual(result["symbols"], {"abc (a.so)": 133, "abc (b.so)": 11, "[unknown] ([unknown])": 900})

    def test_reject_missing_or_ambiguous_data(self):
        for lines in ([], ["0 1 name (host)"], ["123 7ff foo (app)", "  888 caller (app)"]):
            with self.assertRaises(ValueError):
                periods(lines)
        with self.assertRaises(ValueError):
            call_count("No timings")

    def test_use_last_cumulative_count(self):
        self.assertEqual(call_count("  Total:   50  1ms\n  Total:  178  27ms\n"), 178)

    def test_use_same_process_counts_excluding_teardown(self):
        log = ("Total: 30 1ms\nMyna C API warmup complete\nTotal: 31 2ms\n"
               "Myna C API workload complete\nTotal: 39 3ms\nMyna C API counts complete\nTotal: 91 4ms\n")
        self.assertEqual(jvm_counts(log), {"warmup": 30, "full": 39})
        with self.assertRaises(ValueError):
            jvm_counts(log.replace("Total: 39 3ms", ""))
        with self.assertRaises(RuntimeError):
            jvm_counts(log.replace("Total: 39", "Total: 30"))

    @patch.object(sys, "path", sys.path.copy())
    @patch("profile_workload.time.sleep")
    def test_numpy_and_pydantic_entry_points(self, sleep):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            macro, = workloads(root)
            numpy = macro.parents[1] / "micro/numpy/bench_core.Core.time_x.py"
            macro.parent.mkdir(parents=True)
            numpy.parent.mkdir(parents=True)
            marker = root / "runs"
            write = f"    with open({str(marker)!r}, 'a') as f: f.write('x')\n"
            macro.write_text("def __benchmark__():\n" + write)
            numpy.write_text("def setup():\n" + write + "def run():\n" + write)
            self.assertEqual(workloads(root), [macro, numpy])
            run([str(macro), temp, "1", "3"])
            run([str(numpy), temp, "1", "2"])
            self.assertEqual(marker.read_text(), "x" * 8)

    @patch.object(sys, "path", sys.path.copy())
    def test_disable_after_workload_error(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            macro = root / "c-pydantic-validate.py"
            macro.write_text("def __benchmark__():\n    raise RuntimeError('failed run')\n")
            control = root / "control"
            ack = root / "ack"
            # Linux perf writes a trailing NUL after each acknowledgement.
            ack.write_bytes(b"ack\n\0ack\n\0")
            with self.assertRaisesRegex(RuntimeError, "failed run"):
                run([str(macro), temp, "0", "1", control, ack])
            self.assertEqual(control.read_bytes(), b"enable\ndisable\n")
