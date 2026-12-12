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
from support import BINARY, ROOT, TARGET, compile_native, main, native_image, run, sha256_file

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


# Truffle and SDK modules the image needs for runtime compilation (as tests/upcall_fixture.py).
TRUFFLE_MODULES = ("truffle-api", "truffle-runtime", "truffle-compiler", "polyglot", "collections", "nativeimage",
                   "word", "jniutils", "nativebridge")
# The consumer's own Truffle classes: partial evaluation inlines only build-time-initialized classes.
# The generated cells and upcall factory are listed by the generated native-image.properties.
BUILD_TIME = ("HardeningMain$Probe", "HardeningGuest", "HardeningGuestProvider", "HardeningGuest$AddRoot")


def build(mode, work):
    """Build the call-shape image under `mode`; returns its path.

    One image carries every shape, Truffle ones included, plus the smoke checks. The C side is built
    with the mode's CFLAGS twice from tests/hardening/impl.c: a static archive the Native Image
    binding links and a shared library beside the image that the FFM binding loads. Flags reach
    Native Image the way a consumer's CFLAGS and LDFLAGS do, through scripts/native-image-build.py.
    """
    from truffle_integration import TRUFFLE_JAR, truffle_jars
    shutil.rmtree(work, ignore_errors=True)
    shutil.rmtree(REPORTS / mode.name, ignore_errors=True)
    work.mkdir(parents=True)
    report = evidence(mode)
    generated = work / "generated"
    commands = {"generate": run(BINARY, "generate", FIXTURE / "hardening.seam", "--out", generated,
                                "--target", TARGET).args}
    cc = ("cc", "-O2", "-fPIC", "-Wall", "-Werror", *mode.cflags)
    smoke = work / "smoke.o"
    commands["cc smoke.c"] = run(*cc, "-c", FIXTURE / "smoke.c", "-o", smoke).args
    impl = work / "impl.o"
    commands["cc impl.c"] = run(*cc, "-Wmissing-prototypes", "-I", generated, "-c", FIXTURE / "impl.c", "-o", impl).args
    commands["ar"] = run("ar", "rcs", work / "libhardeningfixture.a", impl).args
    shared = work / "impl-ffm.o"
    commands["cc impl.c (FFM library)"] = run(*cc, "-Wmissing-prototypes", "-DHARDENING_FFM_LIBRARY", "-I", generated,
                                              "-c", FIXTURE / "impl.c", "-o", shared).args
    library = work / ("libhardening.dylib" if sys.platform == "darwin" else "libhardening.so")
    commands["cc -shared"] = run("cc", "-dynamiclib" if sys.platform == "darwin" else "-shared", *mode.ldflags, shared,
                                 "-o", library).args
    jars = truffle_jars()
    classes = work / "classes"
    compile_native(classes, generated, *sorted(generated.glob("*.java")),
                   *(FIXTURE / name for name in ("SmokeMain.java", "HardeningMain.java", "HardeningGuest.java")),
                   classpath=[TRUFFLE_JAR, *jars.values()], options=("-processorpath", str(jars["truffle-dsl-processor"])))
    flags = native_image_build.native_flags({"CFLAGS": shlex.join(mode.cflags), "LDFLAGS": shlex.join(mode.ldflags)})
    image = work / "hardening-app"
    result = native_image("-O1", "--macro:truffle-svm", "--enable-native-access=ALL-UNNAMED",
                          "--module-path", os.pathsep.join(str(jars[name]) for name in TRUFFLE_MODULES),
                          "-cp", os.pathsep.join(map(str, [classes, TRUFFLE_JAR])),
                          "--features=fixture.hardening.HardeningApiForeignFeature",
                          "--initialize-at-build-time=" + ",".join(f"fixture.hardening.{name}" for name in BUILD_TIME),
                          "-H:+UnlockExperimentalVMOptions", *mode.native_image, *flags,
                          f"-H:NativeLinkerOption={smoke}", f"-H:CLibraryPath={work}", "-H:-UnlockExperimentalVMOptions",
                          "fixture.hardening.HardeningMain", "-o", image, timeout=1800, ok=False)
    (report / "native-image.log").write_text(result.stdout + result.stderr)
    commands["native-image"] = result.args
    record(mode, "commands", {step: list(map(str, args)) for step, args in commands.items()})
    built = result.returncode == 0 and image.is_file()
    record(mode, "build", {"exit": result.returncode, "sha256": sha256_file(image) if built else None})
    if not enforce(mode, built, f"image build exited {result.returncode}; see {report / 'native-image.log'}"):
        raise unittest.SkipTest(f"{mode.name}: image did not build (recorded, {mode.status})")
    for obj in (smoke, impl, shared):
        (report / f"{obj.name}.disassembly.txt").write_text(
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


# Every way control crosses the border (the spec's call-shape table), each with the line the image
# prints for it. The image takes the shape as its one argument.
SHAPES = {
    "leaf": "42",             # default native leaf import, no transition
    "transition": "42",       # native_leaf=false import
    "callback": "42",         # import invoking a fn<Callback> Java handed it: an export's literal
    "export": "42",           # native code calling an export through a pointer it took itself
    "ownership": "42",        # status plus out slot constructor, then its destructor
    "cell-leaf": "42",        # Truffle cell over the leaf, from runtime-compiled code
    "cell-transition": "42",  # Truffle cell over the transitioning import, from runtime-compiled code
    "truffle-upcall": "42",   # truffle_upcall=true callback: native code calls guest code
    "ffm-downcall": "42",     # AOT FFM downcall stubs, critical and ordinary
    "ffm-upcall": "42",       # AOT FFM upcall stub handed to an FFM downcall
}


def run_shapes(mode, image):
    """Run every call shape and apply the mode's status to each; returns whether all ran."""
    outcomes = {}
    passed = True
    for shape, expected in SHAPES.items():
        result = execute(mode, image, shape)
        printed = result.stdout.strip()
        ran = result.returncode == 0 and printed == f"{shape}={expected}"
        outcomes[shape] = {"ran": ran, "outcome": describe(result), "stdout": printed}
        record(mode, "shapes", outcomes)
        passed &= enforce(mode, ran, f"shape {shape}: {describe(result)}, printed {printed!r}, "
                                     f"expected {shape}={expected}; stderr: {result.stderr.strip()[-2000:]}")
    return passed


def linker_hardening(app):
    listing = run(LLVM / "llvm-readelf", "-ld", app).stdout
    return listing, {"GNU_RELRO": "GNU_RELRO" in listing, "BIND_NOW": "BIND_NOW" in listing}


class ShapeTableTests(unittest.TestCase):
    def test_shapes_match_the_plan(self):
        self.assertEqual(list(SHAPES), ["leaf", "transition", "callback", "export", "ownership", "cell-leaf",
                                        "cell-transition", "truffle-upcall", "ffm-downcall", "ffm-upcall"])
        self.assertEqual(set(SHAPES.values()), {"42"})


class ModeTests(unittest.TestCase):
    def test_every_shape_runs_under_baseline(self):
        mode, app = image("baseline")
        self.assertTrue(run_shapes(mode, app))
        shapes = json.loads((evidence(mode) / "results.json").read_text())["shapes"]
        self.assertEqual(sorted(shapes), sorted(SHAPES))  # results.json sorts its keys
        for shape, expected in SHAPES.items():
            self.assertEqual((shapes[shape]["ran"], shapes[shape]["stdout"]), (True, f"{shape}={expected}"), shape)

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
        run_shapes(mode, app)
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
