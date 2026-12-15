# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Check the join between compiled GraalPy builtin IDs and generated upcall targets."""
from pathlib import Path
import tempfile
import unittest

from generate import PACKAGE, REGISTRY, emit, match_registry


class RegistryTest(unittest.TestCase):
    listing = f"""0 Sum {REGISTRY} upcall_Sum (JD)I
1 _Clear {PACKAGE}.Direct Clear ()V
"""
    entries = [
        {"class": REGISTRY, "method": "upcall_Sum", "parameterTypes": ["jlong", "jdouble"], "returnType": "jint"},
        {"class": PACKAGE + ".Direct", "method": "Clear", "parameterTypes": [], "returnType": "void"},
        {"class": PACKAGE + ".Other", "method": "extra", "parameterTypes": [], "returnType": "jlong"},
    ]

    def test_only_ids_with_matching_targets(self):
        matched = match_registry(self.entries, self.listing)
        self.assertEqual(["Sum", "_Clear"], [name for name, _ in matched])
        with tempfile.TemporaryDirectory() as temp:
            out = Path(temp)
            emit(matched, "aarch64-apple-darwin", out)
            seam = (out / "graalpy.seam").read_text()
            self.assertIn("param a1 type=f64", seam)
            self.assertIn("builtin1 symbol=myna_capi__Clear return=void", seam)
            self.assertIn("isolate=attach", seam)
            self.assertNotIn("extra", seam)
            self.assertIn("case 0: return (int64_t)(uintptr_t)&myna_capi_Sum;", (out / "capi-table.c").read_text())

    def test_rejects_mismatched_ids_and_carriers(self):
        for listing in ("", self.listing.replace("0 Sum", "2 Sum"), self.listing.replace("(JD)I", "(JJ)I"),
                        self.listing.replace("_Clear", "Sum"), self.listing.replace("Direct", "Other"),
                        self.listing.replace("upcall_Sum", "Other")):
            with self.assertRaises(ValueError):
                match_registry(self.entries, listing)
        for entries in (self.entries[::-1], self.entries[:1],
                        [dict(self.entries[0], returnType="object"), self.entries[1]],
                        [dict(self.entries[0], parameterTypes=["void"]), self.entries[1]]):
            with self.assertRaises(ValueError):
                match_registry(entries, self.listing)
