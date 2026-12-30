# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Chart comparisons must fail closed on missing evidence or mixed work."""
import unittest

from evidence import measure
from render import chip


class ChartTest(unittest.TestCase):
    def setUp(self):
        self.rows = [dict(fork=i, case="cell", process=dict(peak_rss_bytes=2**20),
                          samples=[dict(case="cell", compiled=True, iterations=100, ns=t,
                                        instructions=700, cycles=350, allocated_bytes=0) for _ in range(10)])
                     for i, t in enumerate((97, 100, 101, 102, 105))]

    def test_ranges_and_unequal_work(self):
        a = measure(self.rows, "cells")
        self.assertEqual((a.center, a.instructions, a.rss), (1.01, 7, 1))
        for row in self.rows:
            for sample in row["samples"]:
                sample["ns"] += 8
        self.assertEqual(chip(a, measure(self.rows, "cells"))[1], "neutral")
        for row in self.rows:
            for sample in row["samples"]:
                sample["ns"] *= 2
        b = measure(self.rows, "cells")
        self.assertEqual(chip(a, b)[1], "good")
        self.assertEqual(chip(b, a)[1], "bad")
        for row in self.rows:
            for sample in row["samples"]:
                sample["iterations"] *= 2
        with self.assertRaises(ValueError):
            chip(a, measure(self.rows, "cells"))

    def test_variable_timings(self):
        a = measure(self.rows, "cells")
        for sample in self.rows[0]["samples"]:
            sample["ns"] = 10
        self.assertEqual(chip(a, measure(self.rows, "cells")), ("Variable timing", "neutral"))

    def test_duplicate_and_uncompiled(self):
        with self.assertRaises(ValueError):
            measure(self.rows[1:] + self.rows[1:2], "cells")
        self.rows[1]["samples"][0]["compiled"] = False
        with self.assertRaises(ValueError):
            measure(self.rows, "cells")


if __name__ == "__main__":
    unittest.main()
