# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""docs/hardening.md's support matrix is generated from tests/hardening/modes.py and kept current."""
from pathlib import Path
import importlib.util
import subprocess
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
DOCUMENT = ROOT / "docs/hardening.md"


def load(name, path):
    spec = importlib.util.spec_from_file_location(name, ROOT / path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


matrix = load("hardening_matrix", "scripts/hardening-matrix.py")
modes = load("hardening_modes", "tests/hardening/modes.py")


class HardeningMatrixTests(unittest.TestCase):
    def test_document_matrix_is_current(self):
        self.assertEqual(matrix.block(DOCUMENT.read_text()), matrix.render(modes.MODES),
                         "docs/hardening.md is stale: run python3 scripts/hardening-matrix.py --write")

    def test_check_passes_on_the_checked_in_document(self):
        result = subprocess.run([sys.executable, str(ROOT / "scripts/hardening-matrix.py"), "--check"],
                                capture_output=True, text=True)
        self.assertEqual(result.returncode, 0, result.stderr)

    def test_every_mode_states_what_is_established(self):
        for mode in modes.MODES:
            with self.subTest(mode=mode.name, platforms=mode.platforms):
                self.assertTrue(mode.proven.strip())
                self.assertNotIn("|", mode.proven, "a table cell cannot hold a pipe")

    def test_matrix_shows_what_each_row_established(self):
        rendered = matrix.render(modes.MODES)
        for mode in modes.MODES:
            with self.subTest(mode=mode.name, platforms=mode.platforms):
                self.assertIn(mode.proven, rendered)
        # A required row either says it has not run or names where it ran: CI or a local run.
        for mode in modes.MODES:
            if mode.status == "required":
                with self.subTest(required=mode.name, platforms=mode.platforms):
                    self.assertTrue("Not yet run" in mode.proven or "CI" in mode.proven
                                    or "local" in mode.proven, mode.proven)
        cfi_hw = modes.find("cfi-hw", modes.LINUX_AARCH64)
        self.assertEqual(cfi_hw.status, "required")
        row = next(line for line in rendered.splitlines() if line.startswith("| `cfi-hw` | Linux aarch64 |"))
        self.assertIn("required", row)
        self.assertIn("CI", row)

    def test_issues_are_linked(self):
        rendered = matrix.render(modes.MODES)
        self.assertIn("[elide-dev/graal#336](https://github.com/elide-dev/graal/issues/336)", rendered)

    def test_stale_or_missing_block_is_detected(self):
        current = DOCUMENT.read_text()
        stale = current.replace(matrix.BEGIN + "\n", matrix.BEGIN + "\n| stale |\n", 1)
        self.assertNotEqual(matrix.block(stale), matrix.render(modes.MODES))
        with self.assertRaisesRegex(ValueError, "matrix:begin"):
            matrix.block("no markers here")
        self.assertEqual(matrix.block(matrix.update(stale, modes.MODES)), matrix.render(modes.MODES))


if __name__ == "__main__":
    unittest.main()
