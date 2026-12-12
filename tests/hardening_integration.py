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
import re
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


def enforce(mode, passed, detail, status=None):
    """Record one check's outcome and apply the mode's status; returns `passed`.

    `required` raises on failure. `advisory` records and never raises. `expected-failure` records a
    failure as expected and raises on a pass, so the mode table gets updated when the defect is fixed.
    `status` overrides the mode's status for one check: an expected-failure mode's recorded defect is
    one specific failure, and checks it does not touch (Myna's own marks) still apply as `required`.
    """
    status = status or mode.status
    if status == "required":
        verdict = "passed" if passed else "failed"
    elif status == "advisory":
        verdict = "advisory-pass" if passed else "advisory-failure"
    elif status == "expected-failure":
        verdict = "unexpected-pass" if passed else "expected-failure"
    else:
        raise ValueError(f"{mode.name}: unknown status {status!r}")
    path = evidence(mode) / "results.json"
    checks = json.loads(path.read_text()).get("checks", []) if path.exists() else []
    record(mode, "checks", [*checks, {"passed": passed, "verdict": verdict, "detail": detail}])
    if verdict == "failed":
        raise AssertionError(f"{mode.name} ({status}): {detail}")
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
    linked = run("cc", "-dynamiclib" if sys.platform == "darwin" else "-shared", *mode.ldflags, shared, "-o", library)
    commands["cc -shared"] = linked.args
    (report / "shared-link.log").write_text(linked.stdout + linked.stderr)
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
                          # Tracing logs each native tool's command line and output, the final link's
                          # warnings included (-z cet-report): Native Image shows neither otherwise.
                          "-H:+UnlockExperimentalVMOptions", "-H:+TraceNativeToolUsage", *mode.native_image, *flags,
                          f"-H:NativeLinkerOption={smoke}", f"-H:CLibraryPath={work}", "-H:-UnlockExperimentalVMOptions",
                          "fixture.hardening.HardeningMain", "-o", image, timeout=1800, ok=False)
    (report / "native-image.log").write_text(result.stdout + result.stderr)
    commands["native-image"] = result.args
    record(mode, "commands", {step: list(map(str, args)) for step, args in commands.items()})
    built = result.returncode == 0 and image.is_file()
    record(mode, "build", {"exit": result.returncode, "sha256": sha256_file(image) if built else None})
    detail = f"image build exited {result.returncode}; see {report / 'native-image.log'}"
    # An expected-failure mode records one specific defect. Unless that defect is the build, the
    # build is not where it fails, so a failed build is a different failure and stops the suite.
    if not enforce(mode, built, detail, status="required" if mode.status == "expected-failure" else None):
        raise unittest.SkipTest(f"{mode.name}: image did not build (recorded, {mode.status})")
    for obj in (smoke, impl, shared):
        (report / f"{obj.name}.disassembly.txt").write_text(
            run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn", obj).stdout)
    if CET_REPORT_FLAG in mode.ldflags:
        cet_report(mode, work, (report / "native-image.log").read_text(), (report / "shared-link.log").read_text())
    return image


CET_REPORT_FLAG = "-Wl,-z,cet-report=warning"
CET_WARNING = re.compile(r"warning: (?P<object>.+): -z cet-report: file does not have "
                         r"GNU_PROPERTY_X86_FEATURE_1_(?P<feature>IBT|SHSTK) property")


def parse_cet_report(log, work):
    """The linker's `-z cet-report` warnings in `log`, split into objects built from the fixture (under
    `work`) and everything else, each mapped to the features it lacks."""
    lines, fixture, others = [], {}, {}
    for line in log.splitlines():
        found = CET_WARNING.search(line)
        if not found:
            continue
        lines.append(found.group(0))
        name = found["object"]
        path = Path(name.split("(", 1)[0])
        owner = fixture if path.is_absolute() and path.is_relative_to(work) else others
        owner.setdefault(name, []).append(found["feature"])
    return lines, fixture, others


def cet_report(mode, work, image_log, shared_log):
    """Save both links' CET warnings to `cet-report.txt` and record which objects cost each output its
    marks. Objects built from the fixture's own C must not appear; `check_marks` enforces that."""
    report = {}
    text = []
    for output, log, command in (("image", image_log, "-z cet-report=warning"),
                                 ("shared library", shared_log, None)):
        lines, fixture, others = parse_cet_report(log, work)
        # The traced link command proves the option reached the image's linker, so an empty report
        # means every object is marked rather than that the option was lost on the way.
        reached = command in log if command else True
        report[output] = {"option_reached_linker": reached, "fixture": fixture, "others": others}
        text += [f"# {output}", *lines, ""]
    (evidence(mode) / "cet-report.txt").write_text("\n".join(text))
    record(mode, "cet_report", report)
    return report


def fixture_objects(mode):
    """What the fixture's own C builds into each link: the smoke object and the impl.c archive the
    image links, and the impl.c object the FFM shared library is linked from. Myna generates no C
    for this seam (no `seam-jni.c`); its `seam.h` is compiled into each of these through impl.c."""
    work = WORK / mode.name
    return [work / "smoke.o", work / "libhardeningfixture.a", work / "impl-ffm.o"]


def link_outputs(mode):
    """The linked outputs, which also hold objects that are not Myna's: recorded, never required."""
    work = WORK / mode.name
    return [work / "hardening-app", work / ("libhardening.dylib" if sys.platform == "darwin" else "libhardening.so")]


VERIFY_TOOL = Path(os.environ.get("MYNA_LLVM", ROOT / "build/dist/myna-llvm"))


def check_marks(mode, link_inputs):
    """Every object in `link_inputs` must carry `mode.marks`; the linker must name none of them.

    `myna verify-hardening` checks each archive member and writes `marks.json`. The linked outputs are
    then reported without a requirement, so `outputs.json` records what the final link kept. A mode
    without marks only records. Myna's obligation does not depend on a mode's recorded defect, so an
    expected-failure mode enforces this as required.
    """
    report = evidence(mode)
    status = "required" if mode.status == "expected-failure" else None
    outputs = run(BINARY, "verify-hardening", "--manifest", report / "outputs.json", *link_outputs(mode),
                  "--llvm-tool", VERIFY_TOOL, ok=False)
    (report / "outputs.txt").write_text(f"exit {outputs.returncode}\n{outputs.stdout}{outputs.stderr}")
    if mode.marks is None:
        record(mode, "marks", {"required": None, "passed": None})
        return
    result = run(BINARY, "verify-hardening", "--require", mode.marks, "--manifest", report / "marks.json",
                 *link_inputs, "--llvm-tool", VERIFY_TOOL, ok=False)
    (report / "marks.txt").write_text(f"exit {result.returncode}\n{result.stdout}{result.stderr}")
    linker = json.loads((report / "results.json").read_text()).get("cet_report", {})
    named = {name: missing for output in linker.values() for name, missing in output["fixture"].items()}
    lost = [output for output, found in linker.items() if not found["option_reached_linker"]]
    passed = result.returncode == 0 and not named and not lost
    record(mode, "marks", {"required": mode.marks, "passed": passed, "exit": result.returncode,
                           "missing": result.stderr.strip().splitlines(), "named_by_linker": named,
                           "outputs_exit": outputs.returncode})
    enforce(mode, passed, f"fixture objects must carry {mode.marks}: verify-hardening exited {result.returncode} "
                          f"({result.stderr.strip()}); linker named {named}; cet-report missing from {lost}",
            status=status)


RELOCATION_SECTIONS = re.compile(r"\.rela?\.(text|data|rodata|init_array|fini_array)")


def readelf(obj):
    return json.loads(run(LLVM / "llvm-readelf", "--elf-output-style=JSON", "-S", "-r", "-s", obj).stdout)[0]


def address_taken_functions(obj):
    """Functions defined in `obj` whose address can reach an indirect call: every global function
    (another module may take it, as the image's exports and FFM's symbol lookups do), and every local
    function referenced by a relocation other than a direct call's."""
    elf = readelf(obj)
    sections = {entry["Section"]["Index"]: entry["Section"]["Name"]["Name"] for entry in elf["Sections"]}
    functions = {}
    taken = set()
    for entry in elf["Symbols"]:
        symbol = entry["Symbol"]
        if symbol["Type"]["Name"] != "Function" or symbol["Section"]["Name"] == "Undefined":
            continue
        name = symbol["Name"]["Name"]
        functions[(symbol["Section"]["Value"], symbol["Value"])] = name
        if symbol["Binding"]["Name"] in ("Global", "Weak"):  # hidden ones too: other objects may take them
            taken.add(name)
    by_name = set(functions.values())
    for group in elf.get("Relocations", []):
        if not RELOCATION_SECTIONS.fullmatch(sections[group["SectionIndex"]]):
            continue  # unwind tables, debug info and notes describe functions; they do not call them
        for entry in group["Relocs"]:
            relocation = entry["Relocation"]
            kind = relocation["Type"]["Name"]
            if kind == "R_X86_64_PLT32":
                continue  # a direct call
            target = relocation["Symbol"]["Name"]
            if target in by_name:
                taken.add(target)
                continue
            addend = relocation["Addend"]
            addend = addend - (1 << 64) if addend >= 1 << 63 else addend
            # A PC-relative operand ends its instruction, so its addend is the target minus four.
            offset = addend + 4 if "PC" in kind else addend
            index = next((i for i, name in sections.items() if name == target), None)
            if (index, offset) in functions:
                taken.add(functions[(index, offset)])
    return sorted(taken)


def entry_instructions(binary, names):
    """The first instruction of each named function in `binary`; a KeyError names any not found."""
    listing = run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn", "--no-leading-addr",
                  "--disassemble-symbols=" + ",".join(names), binary).stdout
    entries = {}
    current = None
    for line in listing.splitlines():
        header = re.fullmatch(r"<(.+)>:", line.strip())
        if header:
            current = header.group(1)
        elif current and line.strip() and current not in entries:
            entries[current] = line.split()[0]
    missing = [name for name in names if name not in entries]
    if missing:
        raise KeyError(f"{binary}: no function {', '.join(missing)}")
    return entries


def check_landing_pads(mode, image):
    """Under the software modes every address-taken function in the fixture's objects, and every
    export a callback literal points at (an SVM entry point in the image), must start with `endbr64`."""
    work = WORK / mode.name
    objects = {obj: address_taken_functions(obj) for obj in (work / "smoke.o", work / "impl.o", work / "impl-ffm.o")}
    seam = json.loads((work / "generated/seam.json").read_text())
    objects[image] = sorted(function["symbolName"] for function in seam["functions"]
                            if function["direction"] == "EXPORT" and function.get("callback"))
    entries = {}
    for binary, names in objects.items():
        if not names:
            raise AssertionError(f"{binary}: no address-taken functions found; the check would be vacuous")
        entries[binary.name] = entry_instructions(binary, names)
    record(mode, "landing_pads", entries)
    missing = {binary: [name for name, first in found.items() if first != "endbr64"]
               for binary, found in entries.items()}
    missing = {binary: names for binary, names in missing.items() if names}
    enforce(mode, not missing, f"address-taken functions without endbr64: {missing}",
            status="required" if mode.status == "expected-failure" else None)


def startup_trap(result):
    """graal#336: the process dies with SIGTRAP (exit 133 from a shell) before printing anything."""
    return result.returncode in (-signal.SIGTRAP, 128 + signal.SIGTRAP) and not result.stdout.strip()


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


class AddressTakenTests(unittest.TestCase):
    """The helpers behind the `endbr64` check, against a synthetic object with a known answer."""
    SOURCE = ("static int taken(int x) { return x + 1; }\n"
              "__attribute__((noinline)) static int direct(int x) { return x * 3; }\n"
              "int (*volatile slot)(int) = taken;\n"
              "int exported(int x) { return direct(x) + slot(x); }\n")

    def compile(self, *flags):
        scratch = tempfile.TemporaryDirectory(prefix="myna-hardening-")
        self.addCleanup(scratch.cleanup)
        source = Path(scratch.name) / "probe.c"
        source.write_text(self.SOURCE)
        run("cc", "-O2", "-c", *flags, source, "-o", source.with_suffix(".o"))
        return source.with_suffix(".o")

    def test_address_taken_functions_finds_exported_and_escaping_static_functions(self):
        obj = self.compile("-fcf-protection=full")
        self.assertEqual(address_taken_functions(obj), ["exported", "taken"])
        self.assertEqual(entry_instructions(obj, ["exported", "taken"]), {"exported": "endbr64", "taken": "endbr64"})

    def test_entry_instructions_see_a_missing_landing_pad(self):
        obj = self.compile("-fcf-protection=none")
        self.assertEqual(address_taken_functions(obj), ["exported", "taken"])
        entries = entry_instructions(obj, ["exported", "taken"])
        self.assertNotIn("endbr64", entries.values())
        with self.assertRaisesRegex(KeyError, "absent"):
            entry_instructions(obj, ["absent"])

    def test_cet_report_classifies_objects(self):
        work = Path("/w/cfi")
        log = (">#  ld.lld: warning: /w/cfi/libhardeningfixture.a(impl.o): -z cet-report: file does not have "
               "GNU_PROPERTY_X86_FEATURE_1_IBT property\n"
               ">#  ld.lld: warning: hardening-app.o: -z cet-report: file does not have "
               "GNU_PROPERTY_X86_FEATURE_1_SHSTK property\n"
               "ld.lld: warning: /sysroot/usr/lib/crti.o: -z cet-report: file does not have "
               "GNU_PROPERTY_X86_FEATURE_1_IBT property\n"
               "ld.lld: warning: /sysroot/usr/lib/crti.o: -z cet-report: file does not have "
               "GNU_PROPERTY_X86_FEATURE_1_SHSTK property\nunrelated line\n")
        lines, fixture, others = parse_cet_report(log, work)
        self.assertEqual(len(lines), 4)
        self.assertEqual(fixture, {"/w/cfi/libhardeningfixture.a(impl.o)": ["IBT"]})
        self.assertEqual(others, {"hardening-app.o": ["SHSTK"], "/sysroot/usr/lib/crti.o": ["IBT", "SHSTK"]})


SOFTWARE_MODES = ("cfi-sw-nonative", "cfi-sw")


class SoftwareCfiTests(unittest.TestCase):
    """`-H:CFI=SW_NONATIVE` and `-H:CFI=SW` on amd64, with the native side built for CET."""

    def test_cfi_sw_nonative_runs_every_shape(self):
        mode, app = image("cfi-sw-nonative")
        self.assertTrue(run_shapes(mode, app))
        result = execute(mode, app, "smoke")
        enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42", f"smoke: {describe(result)}")
        record(mode, "claim", "compatible")

    def test_generated_native_code_carries_cet_marks(self):
        for name in SOFTWARE_MODES:
            with self.subTest(mode=name):
                mode, _ = image(name)
                check_marks(mode, fixture_objects(mode))
                self.assertTrue(json.loads((evidence(mode) / "results.json").read_text())["marks"]["passed"])

    def test_address_taken_functions_start_with_endbr64(self):
        for name in SOFTWARE_MODES:
            with self.subTest(mode=name):
                mode, app = image(name)
                check_landing_pads(mode, app)

    def test_cfi_sw_fails_as_recorded(self):
        mode, app = image("cfi-sw")
        self.assertEqual(mode.status, "expected-failure")
        outcomes = {}
        for shape, expected in {**SHAPES, "smoke": "42"}.items():
            result = execute(mode, app, shape)
            outcomes[shape] = {"outcome": describe(result), "stdout": result.stdout.strip(),
                               "ran": result.returncode == 0 and result.stdout.strip() == f"{shape}={expected}",
                               "as_recorded": startup_trap(result)}
        record(mode, "shapes", outcomes)
        if all(outcome["ran"] for outcome in outcomes.values()):
            enforce(mode, True, "every shape ran; update cfi-sw's status in tests/hardening/modes.py and "
                                f"close out {mode.issue}")
        different = {shape: outcome for shape, outcome in outcomes.items() if not outcome["as_recorded"]}
        self.assertFalse(different, f"cfi-sw is expected to trap at startup ({mode.issue}: SIGTRAP, exit 133, "
                                    f"nothing printed) but failed differently: {different}. Update "
                                    "tests/hardening/modes.py and the issue with what changed")
        enforce(mode, False, f"every shape traps at startup with SIGTRAP and prints nothing ({mode.issue})")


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
