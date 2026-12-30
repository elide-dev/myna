# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
import importlib.util
from pathlib import Path
import sys
import unittest

spec = importlib.util.spec_from_file_location("metrics", Path(__file__).parents[1] / "benchmarks/process_metrics.py")
metrics = importlib.util.module_from_spec(spec)
spec.loader.exec_module(metrics)


class ProcessMetricsTest(unittest.TestCase):
    def test_units(self):
        self.assertEqual(metrics.parse_time("42\n", False), {"peak_rss_bytes": 43008})
        apple = "  2048  maximum resident set size\n  12  instructions retired\n  9  cycles elapsed"
        self.assertEqual(metrics.parse_time(apple, True),
                         {"peak_rss_bytes": 2048, "instructions": 12, "cycles": 9})
        with self.assertRaises(ValueError):
            metrics.parse_time("0", False)

    def test_perf(self):
        counters = "# header\n100;;instructions;900;100.00;\n50;;cycles;900;100.00;"
        self.assertEqual(metrics.parse_perf(counters), {"instructions": 100, "cycles": 50})
        for invalid in ("", counters.replace("100.00", "80.00"), counters.replace("50;", "<not counted>;")):
            with self.assertRaises(ValueError):
                metrics.parse_perf(invalid)

    def test_user_space_counters(self):
        report = ("5268987;;instructions:u;12195945;100.00;1.13;insn per cycle\n"
                  "4642982;;cycles:u;12195945;100.00;;")
        self.assertEqual(metrics.parse_perf(report), {"instructions": 5268987, "cycles": 4642982,
                                                       "counter_scope": "linux-user-process"})
        for invalid in (report.replace("cycles:u", "cycles"), report.replace(":u", ":k"),
                        report.replace("100.00", "80.00")):
            with self.assertRaises(ValueError):
                metrics.parse_perf(invalid)

    def test_child(self):
        result, totals = metrics.measure_process([sys.executable, "-c", "print(123)"])
        self.assertEqual(result.stdout, "123\n")
        self.assertGreater(totals["peak_rss_bytes"], 0)
        with self.assertRaisesRegex(RuntimeError, "failed"):
            metrics.measure_process([sys.executable, "-c", "raise SystemExit(1)"])


class ComparisonScheduleTest(unittest.TestCase):
    def test_native_image_subsets(self):
        import runpy
        paths = sys.path[:]
        try:
            module = runpy.run_path(str(Path(__file__).parents[1] / "benchmarks/comparison/run.py"))
        finally:
            sys.path[:] = paths
        schedule = module["schedule_cases"]
        full = schedule(False, False)
        self.assertIn(("jvm", "control"), full)
        self.assertEqual(schedule(True, False), [row for row in full if row[0] != "jvm"])
        static = schedule(False, True)
        self.assertEqual(static, schedule(True, True))
        self.assertEqual({mode for mode, _ in static}, {"native", "ffm-aot"})
        self.assertIn(("native", "generated-normal"), static)
        self.assertIn(("native", "manual-leaf"), static)
        self.assertIn(("ffm-aot", "generated-loader-critical-ffm"), static)
        self.assertNotIn(("ffm-aot", "generated-critical-ffm"), static)


class SurveyTest(unittest.TestCase):
    def test_process_medians_and_missing_counter(self):
        import json
        import tempfile
        module = importlib.util.spec_from_file_location("survey", Path(__file__).parents[1] / "benchmarks/survey.py")
        survey = importlib.util.module_from_spec(module)
        module.loader.exec_module(survey)
        with tempfile.TemporaryDirectory() as root:
            path = Path(root) / "results.json"
            rows = [{"fork": i, "case": "leaf", "mode": "svm",
                     "process": {"peak_rss_bytes": (i + 1) * 2**20},
                     "samples": [{"ns": n, "iterations": 2} for n in times]}
                    for i, times in enumerate(([2, 2, 2], [6], [50]))]
            data = {"build": {"revision": "abc"}, "host": {"machine": "arm64"},
                    "forks": 3, "results": rows}
            path.write_text(json.dumps(data))
            self.assertEqual(list(survey.summarize(path.parent))[-1],
                             "| svm | leaf | 3.000 | 2.00 | — | — |")
            for row in rows:
                for sample in row["samples"]:
                    sample.update(instructions=sample["ns"] * 5, cycles=12, allocated_bytes=0)
            path.write_text(json.dumps(data))
            self.assertEqual(list(survey.summarize(path.parent))[-1],
                             "| svm | leaf | 3.000 | 2.00 | — | — | 15.000 | 6.000 | 0.000 |")
            rows.pop()
            path.write_text(json.dumps(data))
            with self.assertRaisesRegex(ValueError, "Incomplete"):
                list(survey.summarize(path.parent))
