# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""The Native Image walltime adapter must preserve sub-nanosecond calls and every fork."""
import os
from pathlib import Path
import sys
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "benchmarks"))
import hardware


class HardwareTest(unittest.TestCase):
    def setUp(self):
        self.results = {}
        self.rows = [dict(case="leaf", fork=i, process=dict(pid=i + 1, peak_rss_bytes=32768),
                          samples=[dict(iterations=4096, instructions=8000, ns=2048 + 16 * j)
                                   for j in range(10)]) for i in range(hardware.FORKS)]

    def export(self, suite="floor"):
        with patch.dict(hardware.CASES, {suite: ("leaf",)}):
            return list(hardware.export(suite, "linux-amd64-host", self.rows, self.results))

    def test_sub_nanosecond_calls_are_not_rounded_to_zero(self):
        self.rows.append({"case": "manual"})
        self.assertEqual(len(self.export()), 1)
        payload = self.results
        self.assertEqual(payload["creator"]["pid"], os.getpid())
        bench, = payload["benchmarks"]
        self.assertIn("linux-amd64-host/floor/leaf/x256", bench["uri"])
        self.assertEqual(bench["stats"]["min_ns"], 132)
        self.assertEqual(bench["stats"]["iter_per_round"], 16)
        self.assertEqual(bench["stats"]["rounds"], hardware.FORKS)

    def test_missing_counter_or_memory_is_not_zero(self):
        self.rows[0]["samples"][0].pop("instructions")
        with self.assertRaises(ValueError):
            self.export()
        self.rows[0]["process"]["peak_rss_bytes"] = 0
        with self.assertRaises(ValueError):
            self.export("upcalls")

    def test_single_report_with_distinct_series(self):
        self.export()
        self.export("cells")
        a, b = self.results["benchmarks"]
        self.assertNotEqual(a["uri"], b["uri"])

    def test_duplicate_fork_rejected(self):
        self.rows[0]["fork"] = 1
        with self.assertRaises(ValueError):
            self.export()

    def test_process_totals_stay_out_of_walltime(self):
        for row in self.rows:
            row.update(iterations=16384, warmup_iters=49152, samples_ns=[32768] * 12)
            row["process"]["instructions"] = 1000000
        self.export("upcalls")
        stats = self.results["benchmarks"][0]["stats"]
        self.assertEqual(stats["median_ns"], 512)

    def test_no_jvm_or_nfi(self):
        self.assertIn("--generated-only", hardware.command("comparison"))
        self.assertIn("--native-only", hardware.command("comparison"))
        for cases in hardware.CASES.values():
            self.assertFalse(any("nfi" in case for case in cases))
