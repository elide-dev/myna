# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Build and run Native Image fixtures under each hardening mode and enforce the mode statuses.

Modes come from `tests/hardening/modes.py`. Evidence and per-run results go to
`build/reports/hardening/<mode>/` and are never committed.
"""
import importlib.util
import json
import os
from pathlib import Path
import shlex
import shutil
import signal
import sys
import tempfile
import unittest
from unittest import mock
from hardening import modes
from support import ROOT, TARGET, compile_native, main, native_image, run, sha256_file

HERE = sys.modules[__name__]
FIXTURE = ROOT / "tests/hardening"
WORK = ROOT / "build/hardening-test"
REPORTS = ROOT / "build/reports/hardening"
LLVM = Path(os.environ.get("LLVM_BIN", "/usr/lib/llvm-23/bin"))

_spec = importlib.util.spec_from_file_location("native_image_build", ROOT / "scripts/native-image-build.py")
native_image_build = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(native_image_build)


def evidence(mode):
    directory = REPORTS / mode.name
    directory.mkdir(parents=True, exist_ok=True)
    return directory


def record(mode, key, value):
    """Set one key of `build/reports/hardening/<mode>/results.json`, keeping the others."""
    path = evidence(mode) / "results.json"
    results = json.loads(path.read_text()) if path.exists() else {}
    results.update(mode=mode.name, target=TARGET, status=mode.status, claim_sought=mode.claim, issue=mode.issue)
    results[key] = value
    pending = path.with_suffix(".json.tmp")
    pending.write_text(json.dumps(results, indent=2, sort_keys=True) + "\n")
    pending.replace(path)


def enforce(mode, passed, detail):
    """Record one check's outcome and apply the mode's status; returns `passed`.

    `required` raises on failure. `advisory` records and never raises. `expected-failure` records a
    failure as expected and raises on a pass, so the mode table gets updated when the defect is fixed.
    """
    if mode.status == "required":
        verdict = "passed" if passed else "failed"
    elif mode.status == "advisory":
        verdict = "advisory-pass" if passed else "advisory-failure"
    elif mode.status == "expected-failure":
        verdict = "unexpected-pass" if passed else "expected-failure"
    else:
        raise ValueError(f"{mode.name}: unknown status {mode.status!r}")
    path = evidence(mode) / "results.json"
    checks = json.loads(path.read_text()).get("checks", []) if path.exists() else []
    record(mode, "checks", [*checks, {"passed": passed, "verdict": verdict, "detail": detail}])
    if verdict == "failed":
        raise AssertionError(f"{mode.name} (required): {detail}")
    if verdict == "unexpected-pass":
        raise AssertionError(f"{mode.name} is expected to fail ({mode.issue}) but passed: {detail}. "
                             "If the defect is fixed, update its status in tests/hardening/modes.py")
    if not passed:
        print(f"hardening: {mode.name} ({mode.status}): {detail}", file=sys.stderr, flush=True)
    return passed


def build(mode, work):
    """Build the smoke image under `mode`; returns its path. Flags reach Native Image the way a
    consumer's CFLAGS and LDFLAGS do, through scripts/native-image-build.py."""
    shutil.rmtree(work, ignore_errors=True)
    shutil.rmtree(REPORTS / mode.name, ignore_errors=True)
    work.mkdir(parents=True)
    report = evidence(mode)
    obj = work / "smoke.o"
    compiled = run("cc", "-O2", "-fPIC", "-Wall", "-Werror", *mode.cflags, "-c", FIXTURE / "smoke.c", "-o", obj)
    classes = work / "classes"
    compile_native(classes, work, FIXTURE / "SmokeMain.java")
    flags = native_image_build.native_flags({"CFLAGS": shlex.join(mode.cflags), "LDFLAGS": shlex.join(mode.ldflags)})
    image = work / "smoke-app"
    result = native_image("-O1", "-cp", classes, "-H:+UnlockExperimentalVMOptions", *mode.native_image, *flags,
                          f"-H:NativeLinkerOption={obj}", "-H:-UnlockExperimentalVMOptions",
                          "fixture.hardening.SmokeMain", "-o", image, timeout=900, ok=False)
    (report / "native-image.log").write_text(result.stdout + result.stderr)
    record(mode, "commands", {"cc": list(map(str, compiled.args)), "native-image": list(map(str, result.args))})
    built = result.returncode == 0 and image.is_file()
    record(mode, "build", {"exit": result.returncode, "sha256": sha256_file(image) if built else None})
    if not enforce(mode, built, f"image build exited {result.returncode}; see {report / 'native-image.log'}"):
        raise unittest.SkipTest(f"{mode.name}: image did not build (recorded, {mode.status})")
    (report / "smoke.o.disassembly.txt").write_text(
        run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn", obj).stdout)
    return image


def execute(mode, image, check):
    result = run(image, check, ok=False)
    (evidence(mode) / f"{check}.log").write_text(
        f"exit {result.returncode}\n--- stdout\n{result.stdout}--- stderr\n{result.stderr}")
    return result


def describe(result):
    if result.returncode < 0:
        return f"killed by {signal.Signals(-result.returncode).name}"
    return f"exit {result.returncode}"


class ModeTableTests(unittest.TestCase):
    def test_mode_table_matches_spec(self):
        self.assertEqual({mode.name for mode in modes.MODES},
                         {"baseline", "cfi-hw", "cfi-hw-bti", "cfi-sw-nonative", "cfi-sw", "kcfi", "safe-stack",
                          "shadow-call-stack", "stack-fortify-relro"})
        amd64 = "x86_64-unknown-linux-gnu"
        sw = modes.find("cfi-sw", amd64)
        self.assertEqual(sw.status, "expected-failure")
        self.assertEqual(sw.issue, "elide-dev/graal#336")
        self.assertEqual(modes.find("cfi-sw-nonative", amd64).cflags, ("-fcf-protection=full",))
        for mode in modes.MODES:
            self.assertIn(mode.status, modes.STATUSES, mode.name)
            self.assertIn(mode.claim, modes.CLAIMS, mode.name)
            self.assertTrue(mode.platforms and set(mode.platforms) <= set(modes.PLATFORMS), mode.name)
            self.assertEqual(mode.status == "expected-failure", mode.issue is not None and "#" in mode.issue,
                             mode.name)
        # One row per (name, platform): the harness keys evidence by name on a given host.
        rows = [(mode.name, platform) for mode in modes.MODES for platform in mode.platforms]
        self.assertEqual(len(rows), len(set(rows)))
        self.assertEqual({mode.name for mode in modes.for_host()} >= {"baseline"}, TARGET is not None)


class StatusRuleTests(unittest.TestCase):
    def setUp(self):
        scratch = tempfile.TemporaryDirectory()
        self.addCleanup(scratch.cleanup)
        self.reports = Path(scratch.name)
        patch = mock.patch.object(HERE, "REPORTS", self.reports)
        patch.start()
        self.addCleanup(patch.stop)

    def mode(self, status):
        return modes.Mode(name=f"synthetic-{status}", platforms=(TARGET,), native_image=("-H:CFI=NONE",),
                          cflags=(), ldflags=(), rustflags=(), status=status, claim="compatible",
                          issue="elide-dev/graal#0" if status == "expected-failure" else None, marks=None)

    def results(self, mode):
        return json.loads((self.reports / mode.name / "results.json").read_text())

    def test_expected_failure_that_passes_fails_the_suite(self):
        mode = self.mode("expected-failure")
        with self.assertRaisesRegex(AssertionError, r"elide-dev/graal#0.*tests/hardening/modes\.py"):
            enforce(mode, True, "image ran")
        self.assertEqual(self.results(mode)["checks"][-1]["verdict"], "unexpected-pass")
        enforce(mode, False, "SIGTRAP at startup")
        self.assertEqual(self.results(mode)["checks"][-1]["verdict"], "expected-failure")

    def test_advisory_failure_is_recorded_not_raised(self):
        mode = self.mode("advisory")
        enforce(mode, False, "kcfi trap in an export")
        check = self.results(mode)["checks"][-1]
        self.assertEqual((check["passed"], check["verdict"], check["detail"]),
                         (False, "advisory-failure", "kcfi trap in an export"))

    def test_required_failure_raises(self):
        mode = self.mode("required")
        with self.assertRaisesRegex(AssertionError, "run failed"):
            enforce(mode, False, "run failed")
        enforce(mode, True, "ran")
        self.assertEqual([check["verdict"] for check in self.results(mode)["checks"]], ["failed", "passed"])

    def test_record_merges_keys(self):
        mode = self.mode("required")
        record(mode, "build", {"exit": 0})
        record(mode, "claim", "compatible")
        self.assertEqual(self.results(mode)["build"], {"exit": 0})
        self.assertEqual(self.results(mode)["claim"], "compatible")
        self.assertEqual(self.results(mode)["status"], "required")


OVERRUNS = {"stack-overrun": "stack smashing detected", "memcpy-overrun": "buffer overflow detected"}
_images = {}
_controls = {}


def image(name):
    """The image for `name` on this host, built once per run; skips modes that do not apply here."""
    try:
        mode = modes.find(name, TARGET)
    except KeyError:
        raise unittest.SkipTest(f"{name} does not apply to {TARGET}") from None
    if name not in _images:
        _images[name] = build(mode, WORK / name)
    return mode, _images[name]


def overrun_control(check):
    """The overrun under `baseline`, built without protection, must return normally. Otherwise the
    canary would crash for a reason other than the protection and prove nothing."""
    if check not in _controls:
        mode, app = image("baseline")
        result = execute(mode, app, check)
        reached = result.returncode == 0 and f"{check}=survived" in result.stdout
        record(mode, f"control:{check}", {"reached": reached, "outcome": describe(result)})
        if not reached:
            raise AssertionError(f"broken canary: {check} did not return normally under baseline "
                                 f"({describe(result)}): {result.stderr}")
        _controls[check] = result
    return _controls[check]


def linker_hardening(app):
    listing = run(LLVM / "llvm-readelf", "-ld", app).stdout
    return listing, {"GNU_RELRO": "GNU_RELRO" in listing, "BIND_NOW": "BIND_NOW" in listing}


class ModeTests(unittest.TestCase):
    def test_baseline(self):
        mode, app = image("baseline")
        result = execute(mode, app, "smoke")
        enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42", f"smoke: {describe(result)}")
        for check in OVERRUNS:
            overrun_control(check)
        listing, found = linker_hardening(app)
        (evidence(mode) / "readelf.txt").write_text(listing)
        record(mode, "linker", found)
        record(mode, "claim", "compatible")

    def test_stack_fortify_relro(self):
        mode, app = image("stack-fortify-relro")
        result = execute(mode, app, "smoke")
        enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42", f"smoke: {describe(result)}")
        trapped = []
        for check, message in OVERRUNS.items():
            overrun_control(check)
            result = execute(mode, app, check)
            caught = (result.returncode == -signal.SIGABRT and message in result.stderr
                      and "survived" not in result.stdout)
            trapped.append(enforce(mode, caught, f"{check}: {describe(result)}, expected SIGABRT with {message!r}"))
        listing, found = linker_hardening(app)
        (evidence(mode) / "readelf.txt").write_text(listing)
        record(mode, "linker", found)
        relro = enforce(mode, all(found.values()), f"final binary linker hardening: {found}")
        record(mode, "claim", "enforcing" if all(trapped) and relro else "compatible")


if __name__ == "__main__": main(sys.modules[__name__], "hardening-integration")
