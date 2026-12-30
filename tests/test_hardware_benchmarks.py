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
from floor.cases import ERRNO_PAIRS
from gate import fork_order


class HardwareTest(unittest.TestCase):
    def setUp(self):
        self.results = {}
        self.rows = [dict(case="leaf", fork=i, process=dict(pid=i + 1, peak_rss_bytes=32768),
                          samples=[dict(iterations=4096, instructions=8000, cycles=8200, ns=2048 + 16 * j)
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

    def test_clock_collapse_retains_report_and_mutes_whole_case(self):
        for sample in self.rows[0]["samples"]:
            sample["ns"] *= 6
        line, = self.export()
        self.assertIn("muted (cycle rate)", line)
        self.assertEqual(self.results, {})

    def test_mutes_build_variation_only_on_affected_target(self):
        stable = [10] * 5
        self.assertIsNotNone(hardware.mute_reason("linux-amd64-host", "generated-leaf", stable, []))
        self.assertIsNone(hardware.mute_reason("macos-arm64-host", "generated-leaf", stable, []))
        for noisy in ([10, 10, 10, 10, 12], [97, 97, 100, 103, 103]):
            self.assertIsNotNone(hardware.mute_reason("linux-amd64-host", "other", noisy, []))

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

    def test_errno_pairs_use_counters_and_alternate_adjacent_processes(self):
        command = hardware.command("floor")
        self.assertIn("--counters", command)
        cases = command[command.index("--svm-cases") + 1].split(",")
        expected = [kind + "-errno" + leaf + control for kind in ("words", "dyncall")
                    for leaf in ("", "-leaf") for control in ("", "-control")]
        self.assertCountEqual([name for name in cases if "-errno" in name], expected)
        schedule = [("svm", name) for name in cases]
        order = [fork_order("floor", schedule, 1729, fork, ERRNO_PAIRS) for fork in range(2)]
        for name in expected[::2]:
            offsets = [run.index(("svm", name)) - run.index(("svm", name + "-control")) for run in order]
            self.assertCountEqual(offsets, [-1, 1])

    def test_no_jvm_or_nfi(self):
        self.assertIn("--generated-only", hardware.command("comparison"))
        self.assertIn("--native-only", hardware.command("comparison"))
        for cases in hardware.CASES.values():
            self.assertFalse(any("nfi" in case for case in cases))
