# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Check the join between compiled GraalPy builtin IDs and generated upcall targets."""
from pathlib import Path
import tempfile
import unittest

from generate import PACKAGE, REGISTRY, downcalls, emit, match_registry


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


class DowncallTest(unittest.TestCase):
    def test_retains_lookup_and_transitions_and_shares_shapes(self):
        with tempfile.TemporaryDirectory() as temp:
            downcalls("builtins.objects.cext.capi.ExternalFunctionInvoker -1 invokeTEST (JJDI)I\n"
                      "runtime.SampleGen 0 init ()V\nruntime.SampleGen 1 helper (JDI)I", Path(temp))
            source = (Path(temp) / "GraalPyCalls.java").read_text()
            self.assertEqual(2, source.count("@InvokeCFunctionPointer"))
            self.assertEqual(3, source.count("@Substitute"))
            self.assertIn('long address = lookup(1, "helper");', source)
            self.assertIn("long address = a0;", source)
            self.assertIn("WordFactory.pointer(address)).invoke(a1, a2, a3)", source)
            self.assertNotIn("NO_TRANSITION", source)

    def test_only_extension_calls_follow_the_native_twin(self):
        with tempfile.TemporaryDirectory() as temp:
            downcalls("builtins.objects.cext.capi.ExternalFunctionInvoker -1 invokeVOID (JJ)V\n"
                      "builtins.objects.cext.capi.ExternalFunctionInvoker -1 invokeINT (J)I\n"
                      "runtime.SampleGen 0 helper ()V", Path(temp))
            source = (Path(temp) / "GraalPyCalls.java").read_text()
            guard = "Thread.currentThread().isVirtual() && PythonContext.get(null).hasNativeThreadAffinity()"
            self.assertEqual(2, source.count(guard))
            self.assertEqual(2, source.count("context.callOnNativeThread("))
            self.assertIn("ExternalFunctionInvoker.invokeVOID(a0, a1); return null;", source)
            self.assertIn("return GraalPyCalls.twin_invokeINT(PythonContext.get(null), a0);", source)
            self.assertNotIn("twin_helper", source)

    def test_invalid_or_stateful_bridges_are_not_substituted(self):
        for bad in ("", "runtime.SampleGen 1 ptr ()I", "runtime.SampleGen 0 ptr (JLjava/lang/Object;)V",
                    "builtins.objects.cext.capi.ExternalFunctionInvoker -1 invokeTEST (D)I"):
            with tempfile.TemporaryDirectory() as temp, self.assertRaises(ValueError):
                downcalls(bad, Path(temp))
