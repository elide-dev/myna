# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Performance gates fail on consistent regressions and tolerate outlier processes."""
import contextlib
import importlib.util
import io
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location('gate', Path(__file__).parents[1] / 'benchmarks/gate.py')
gate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gate)


def results(cases):
    """One sample per process, so each process median is the given value."""
    return {'results': [{'mode': 'native', 'case': case, 'samples': [{'ns': value * 1000, 'iterations': 1000}]}
                        for case, values in cases.items() for value in values]}


def failures(cases, tolerance=0.02):
    original = gate.PAIRS
    gate.PAIRS = {'test': [('native', 'generated', 'manual', None, '')]}
    try:
        with contextlib.redirect_stdout(io.StringIO()):
            return gate.check(results(cases), 'test', tolerance)
    finally:
        gate.PAIRS = original


class GateTest(unittest.TestCase):
    def test_schedule_balances_order_and_preserves_filtered_cases(self):
        for suite, pairs in gate.PAIRS.items():
            cases = [(mode, case) if mode else case
                     for mode, gen, ref, _, _ in pairs for case in (gen, ref)]
            cases.append('control')
            for fork in range(5):
                order = gate.fork_order(suite, cases, 1729, fork)
                self.assertEqual(order, gate.fork_order(suite, cases, 1729, fork))
                self.assertCountEqual(order, cases)
                for left, right in zip(cases[::2], cases[1::2]):
                    delta = order.index(left) - order.index(right)
                    self.assertEqual(abs(delta), 1)
                    if fork:
                        self.assertEqual(delta, previous.index(right) - previous.index(left))
                previous = order
            self.assertCountEqual(gate.fork_order(suite, cases[1:], 1, 0), cases[1:])

    def test_rotating_three_way_controls(self):
        group = ['typed', 'hand', 'generic']
        orders = [gate.fork_order('cells', group, 19, fork, [group]) for fork in range(3)]
        for position in range(3):
            self.assertCountEqual([order[position] for order in orders], group)
        self.assertCountEqual(gate.fork_order('cells', group[:2], 19, 0, [group]), group[:2])

    def test_consistent_regression_fails(self):
        # The November 10 typed critical FFM gap: +15%, every process slower.
        self.assertEqual(failures({'generated': [1.595, 1.598, 1.601, 1.610, 1.646],
                                   'manual': [1.393, 1.393, 1.393, 1.394, 1.397]}), ['native/generated vs manual'])

    def test_parity_passes(self):
        self.assertEqual(failures({'generated': [1.412, 1.413, 1.414, 1.415, 1.416],
                                   'manual': [1.393, 1.393, 1.394, 1.395, 1.397]}), [])

    def test_overlapping_noise_passes(self):
        # A shared host widens both ranges; a higher median alone is not a regression.
        self.assertEqual(failures({'generated': [0.939, 0.990, 1.032, 1.200, 1.366],
                                   'manual': [0.947, 0.960, 1.009, 1.300, 1.680]}), [])

    def test_one_outlier_reference_cannot_hide_a_regression(self):
        self.assertEqual(failures({'generated': [1.60, 1.60, 1.60, 1.60, 1.60],
                                   'manual': [1.39, 1.39, 1.39, 1.39, 9.99]}), ['native/generated vs manual'])

    def test_one_outlier_generated_process_cannot_fail(self):
        self.assertEqual(failures({'generated': [1.39, 1.39, 1.39, 1.39, 9.99],
                                   'manual': [1.39, 1.39, 1.39, 1.39, 1.39]}), [])

    def test_missing_case_fails(self):
        self.assertEqual(failures({'generated': [1.0] * 5}), ['native/generated vs manual'])

    def test_every_pair_names_known_cases(self):
        for suite, pairs in gate.PAIRS.items():
            for mode, generated, reference, allowance, reason in pairs:
                with self.subTest(suite=suite, generated=generated):
                    self.assertNotEqual(generated, reference)
                    self.assertEqual(allowance is None, not reason, 'an allowance must state its reason')

    def test_cell_pairs_name_benchmarked_cases(self):
        # Every case a cells pair names is one the cell benchmark runs, with or without its size.
        source = (Path(__file__).parents[1] / 'benchmarks/cells/run.py').read_text()
        for mode, generated, reference, allowance, reason in gate.PAIRS['cells']:
            for case in (generated, reference):
                with self.subTest(case=case):
                    kind = case.rsplit('-', 1)[0] if case.rsplit('-', 1)[-1].isdigit() else case
                    self.assertIn(f"'{kind}'", source)


if __name__ == '__main__':
    unittest.main()
