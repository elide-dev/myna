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
import subprocess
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

    def link(rust_inputs):
        return native_image("-O1", "--macro:truffle-svm", "--enable-native-access=ALL-UNNAMED",
                            "--module-path", os.pathsep.join(str(jars[name]) for name in TRUFFLE_MODULES),
                            "-cp", os.pathsep.join(map(str, [classes, TRUFFLE_JAR])),
                            "--features=fixture.hardening.HardeningApiForeignFeature",
                            "--initialize-at-build-time=" + ",".join(f"fixture.hardening.{name}" for name in BUILD_TIME),
                            # Tracing logs each native tool's command line and output, the final link's
                            # warnings included (-z cet-report): Native Image shows neither otherwise.
                            "-H:+UnlockExperimentalVMOptions", "-H:+TraceNativeToolUsage", *mode.native_image, *flags,
                            f"-H:NativeLinkerOption={smoke}",
                            *(f"-H:NativeLinkerOption={item}" for item in rust_inputs),
                            f"-H:CLibraryPath={work}", "-H:-UnlockExperimentalVMOptions",
                            "fixture.hardening.HardeningMain", "-o", image, timeout=1800, ok=False)

    def rust_absent():
        stub = work / "rust-absent.o"
        commands["cc rust_absent.c"] = run(*cc, "-Wmissing-prototypes", "-c", FIXTURE / "rust_absent.c", "-o", stub).args
        return [stub]

    rust = build_rust(mode, work, generated)
    result = link(rust_link_inputs(rust) if rust else rust_absent())
    if rust and result.returncode:
        # Rust is advisory: an image that does not link with it is recorded, then built without it
        # so the mode's own checks still run.
        (report / "native-image-rust.log").write_text(result.stdout + result.stderr)
        rust_result(mode, "linked", False)
        enforce(mode, False, f"image did not link with the Rust callback (exit {result.returncode}); see "
                             f"{report / 'native-image-rust.log'}", status="advisory")
        _rust.pop(mode.name, None)
        result = link(rust_absent())
    elif rust:
        rust_result(mode, "linked", True)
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
    stub = [work / "rust-absent.o"] if (work / "rust-absent.o").exists() else []
    return [work / "smoke.o", work / "libhardeningfixture.a", work / "impl-ffm.o", *stub]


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
    stub = [work / "rust-absent.o"] if (work / "rust-absent.o").exists() else []
    objects = {obj: address_taken_functions(obj) for obj in (work / "smoke.o", work / "impl.o", work / "impl-ffm.o", *stub)}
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


# Opt-in nightly Rust (MYNA_RUST_HARDENED=1): callback.rs, built with a mode's Rust flags and the
# standard library rebuilt with them, linked into that mode's image and called across the border.
# Results are advisory; the nightly's alignment with tools/rust-nightly.json is not.
RUST_MODES = ("cfi-sw-nonative", "cfi-hw", "kcfi")
RUST_HARDENED = ROOT / "scripts/rust-hardened.sh"
RUST_SYMBOLS = ("hardening_rust_reduce", "hardening_rust_reducer", "hardening_rust_calls")
# Build caches live outside the source tree; the target directory is per mode and target, since
# each mode's flags rebuild the standard library.
RUST_CACHE = (Path("/build/caches/myna/hardening-rust") if Path("/build/caches").is_dir()
              else ROOT / "build/hardening-rust")
RUST_NOT_ENABLED = "Rust hardening not enabled (set MYNA_RUST_HARDENED=1)"
_rust = {}
_rustc = []


def rust_enabled():
    return os.environ.get("MYNA_RUST_HARDENED") == "1"


def rust_aligned():
    """`rustc -vV` of the pinned nightly; raises, whatever the mode's status, if it is not the pin."""
    if not _rustc:
        result = run("sh", RUST_HARDENED, "rustc", "-vV", ok=False)
        if result.returncode:
            raise AssertionError(f"MYNA_RUST_HARDENED=1 but rustc is not tools/rust-nightly.json's nightly "
                                 f"(exit {result.returncode}): {result.stderr.strip()}")
        _rustc.append(result.stdout)
    return _rustc[0]


def rust_result(mode, key, value):
    """Set one key of the mode's `rust` record."""
    path = evidence(mode) / "results.json"
    current = json.loads(path.read_text()).get("rust") if path.exists() else None
    record(mode, "rust", {**(current if isinstance(current, dict) else {}), key: value})


def rust_manifest(directory):
    """A cargo project for callback.rs: a static library, panic=abort like the rebuilt std."""
    directory.mkdir(parents=True, exist_ok=True)
    manifest = directory / "Cargo.toml"
    manifest.write_text(f"""[package]
name = "hardening_callback"
version = "0.0.0"
edition = "2024"
publish = false

[lib]
path = "{FIXTURE / 'callback.rs'}"
crate-type = ["staticlib"]

[profile.release]
panic = "abort"

[workspace]
""")
    return manifest


def build_rust(mode, work, generated, target=TARGET):
    """Build callback.rs for `mode` on the pinned nightly; returns its archive and the system libraries
    it needs, or None. Without the switch, or for a mode with no Rust profile, Rust is recorded as
    `not built` with a notice, never as passing. A failed Rust build is an advisory failure."""
    reason = None
    if not rust_enabled():
        reason = RUST_NOT_ENABLED
    elif mode.name not in RUST_MODES or not mode.rustflags:
        reason = f"no Rust profile for {mode.name} (Rust runs under {', '.join(RUST_MODES)})"
    if reason:
        record(mode, "rust", "not built")
        record(mode, "rust_notice", reason)
        print(f"hardening: {mode.name}: Rust not built: {reason}", file=sys.stderr, flush=True)
        return None
    version = rust_aligned()
    report = evidence(mode)
    target_dir = RUST_CACHE / f"{mode.name}-{target}"
    libraries = target_dir / "native-static-libs.txt"
    # kcfi needs panic=abort on the command line; the profile and the rebuilt std abort anyway.
    rustflags = (*mode.rustflags, "-Cpanic=abort")
    command = ["sh", str(RUST_HARDENED), "cargo", "rustc", "--lib", "--release",
               "--manifest-path", str(rust_manifest(work / "rust")), "--target", target,
               "-Zbuild-std=std,panic_abort", "--target-dir", str(target_dir),
               "--", f"--print=native-static-libs={libraries}"]
    env = dict(os.environ, RUSTFLAGS=shlex.join(rustflags), MYNA_HARDENING_SEAM=str(generated))
    for key in ("CARGO_ENCODED_RUSTFLAGS", "CARGO_BUILD_RUSTFLAGS", "RUSTC", "RUSTC_WRAPPER"):
        env.pop(key, None)
    result = subprocess.run(command, cwd=ROOT, env=env, text=True, capture_output=True, timeout=1800)
    (report / "rust-build.log").write_text(f"RUSTFLAGS={env['RUSTFLAGS']}\n$ {shlex.join(command)}\n"
                                           f"exit {result.returncode}\n{result.stdout}{result.stderr}")
    if "rust-hardened: " in result.stderr:  # the script's own alignment refusal, never advisory
        raise AssertionError(f"rustc changed during the run: {result.stderr.strip()}")
    archive = target_dir / target / "release/libhardening_callback.a"
    built = result.returncode == 0 and archive.is_file() and libraries.is_file()
    fields = dict(line.split(": ", 1) for line in version.splitlines() if ": " in line)
    record(mode, "rust", {"built": built, "target": target, "rustc": version.splitlines()[0],
                          "commit": fields.get("commit-hash"), "llvm": fields.get("LLVM version"),
                          "rustflags": list(rustflags), "build_std": "std,panic_abort",
                          "archive": str(archive), "sha256": sha256_file(archive) if built else None,
                          "native_static_libs": libraries.read_text().split() if built else None})
    if not enforce(mode, built, f"Rust callback build exited {result.returncode}; see {report / 'rust-build.log'}",
                   status="advisory"):
        return None
    (report / "rust-callback.disassembly.txt").write_text(
        run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn",
            "--disassemble-symbols=" + ",".join(RUST_SYMBOLS), archive).stdout)
    _rust[mode.name] = {"archive": archive, "libraries": libraries.read_text().split()}
    return _rust[mode.name]


def rust_link_inputs(rust):
    return [rust["archive"], *rust["libraries"]]


def check_rust_marks(mode, archive):
    """`verify-hardening` over the whole Rust archive, rebuilt standard library included: required
    marks when the mode has them, a report otherwise. Advisory: unmarked members are recorded."""
    report = evidence(mode)
    require = ("--require", mode.marks) if mode.marks else ()
    result = run(BINARY, "verify-hardening", *require, "--manifest", report / "rust-marks.json", archive,
                 "--llvm-tool", VERIFY_TOOL, ok=False)
    (report / "rust-marks.txt").write_text(f"exit {result.returncode}\n{result.stdout}{result.stderr}")
    library = json.loads((report / "rust-marks.json").read_text())["libraries"][0]
    required = set(mode.marks.removeprefix("cet=").split("+")) if mode.marks else set()
    found = {"required": mode.marks, "exit": result.returncode, "marks": library["marks"],
             "members": library["members"], "unmarked": library["unmarked"],
             "missing_required": [entry for entry in library["unmarked"] if required & set(entry["missing"])],
             "producers": library.get("producers", [])}
    rust_result(mode, "marks", found)
    enforce(mode, result.returncode == 0,
            f"Rust archive ({library['members']} members) must carry {mode.marks or 'no required marks'}: "
            f"verify-hardening exited {result.returncode}: {result.stderr.strip()[-2000:]}", status="advisory")
    return found


def check_rust(mode, app):
    """The Rust callback under `mode`: it runs across the border exactly once, its archive carries the
    mode's marks, and under CET its entry is a landing pad. Every outcome is advisory."""
    rust = _rust.get(mode.name)
    if rust is None:
        return enforce(mode, False, "Rust callback is not linked into this image", status="advisory")
    result = execute(mode, app, "rust-callback")
    printed = result.stdout.strip()
    ran = result.returncode == 0 and printed == "rust-callback=42"
    rust_result(mode, "callback", {"ran": ran, "outcome": describe(result), "stdout": printed,
                                   "stderr": result.stderr.strip()[-2000:]})
    enforce(mode, ran, f"Rust callback shape: {describe(result)}, printed {printed!r}", status="advisory")
    check_rust_marks(mode, rust["archive"])
    # Native Image strips the executable (objcopy --strip-all) and these are not dynamic symbols, so
    # the entries are read from the archive the linker copies them from.
    entries = entry_instructions(rust["archive"], list(RUST_SYMBOLS))
    rust_result(mode, "entry", {"archive": entries, "image": "stripped by Native Image; read from the archive"})
    if "-Zcf-protection=full" in mode.rustflags:
        missing = [name for name, first in entries.items() if first != "endbr64"]
        enforce(mode, not missing, f"Rust functions without endbr64: {missing}", status="advisory")
    if "-Zsanitizer=kcfi" in mode.rustflags:
        symbols = run(LLVM / "llvm-nm", "--defined-only", rust["archive"], ok=False).stdout
        rust_result(mode, "kcfi_preambles", sorted(name for name in RUST_SYMBOLS if f" __cfi_{name}\n" in symbols))
    cet = json.loads((evidence(mode) / "results.json").read_text()).get("cet_report", {})
    rust_result(mode, "named_by_linker", sorted({name for output in cet.values() for name in output["others"]
                                                if name.startswith(str(rust["archive"]))}))
    return ran


class RustProfileTests(unittest.TestCase):
    """The opt-in nightly Rust profile. Without the switch every mode records Rust as `not built`."""

    def setUp(self):
        if not rust_enabled():
            print(f"hardening: {RUST_NOT_ENABLED}; Rust parts of every mode are recorded as not built",
                  file=sys.stderr, flush=True)
            self.skipTest(RUST_NOT_ENABLED)

    def test_rust_toolchain_matches_the_pin(self):
        pin = json.loads((ROOT / "tools/rust-nightly.json").read_text())
        fields = dict(line.split(": ", 1) for line in rust_aligned().splitlines() if ": " in line)
        self.assertEqual((fields["commit-hash"], fields["LLVM version"]), (pin["commit"], pin["llvm"]))

    def test_rust_callback_under_hardened_modes(self):
        for name in RUST_MODES:
            with self.subTest(mode=name):
                mode, app = image(name)
                check_rust(mode, app)
                self.assertIsInstance(json.loads((evidence(mode) / "results.json").read_text())["rust"], dict)

    def test_rust_aarch64_marks_cross_compiled(self):
        """Linux aarch64 modes cannot run here; their Rust archive's marks are still checked statically."""
        if TARGET == modes.LINUX_AARCH64:
            self.skipTest("aarch64 host: test_rust_callback_under_hardened_modes runs cfi-hw natively")
        mode = modes.find("cfi-hw", modes.LINUX_AARCH64)
        work = WORK / f"{mode.name}-rust-{modes.LINUX_AARCH64}"
        shutil.rmtree(work, ignore_errors=True)
        shutil.rmtree(evidence(mode), ignore_errors=True)
        generated = work / "generated"
        run(BINARY, "generate", FIXTURE / "hardening.seam", "--out", generated, "--target", modes.LINUX_AARCH64)
        rust = build_rust(mode, work, generated, target=modes.LINUX_AARCH64)
        rust_result(mode, "static_only", f"built on {TARGET}; the image needs an aarch64 host")
        if rust:
            check_rust_marks(mode, rust["archive"])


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


class RustSwitchTests(unittest.TestCase):
    """The Rust switch without building an image: off records `not built`; on with the wrong rustc
    fails hard, even for an advisory mode."""
    setUp = StatusRuleTests.setUp
    results = StatusRuleTests.results

    def advisory_rust_mode(self):
        return modes.Mode(name="kcfi", platforms=(TARGET,), native_image=("-H:CFI=NONE",), cflags=(), ldflags=(),
                          rustflags=("-Zsanitizer=kcfi",), status="advisory", claim="enforcing", issue=None, marks=None)

    def test_without_the_switch_rust_is_not_built(self):
        mode = self.advisory_rust_mode()
        with mock.patch.dict(os.environ), mock.patch.object(HERE, "_rustc", []):
            os.environ.pop("MYNA_RUST_HARDENED", None)
            self.assertIsNone(build_rust(mode, self.reports / "work", self.reports / "generated"))
        results = self.results(mode)
        self.assertEqual(results["rust"], "not built")
        self.assertEqual(results["rust_notice"], RUST_NOT_ENABLED)
        self.assertNotIn("checks", results)  # nothing recorded as passing

    def test_switch_with_mismatched_rustc_fails_before_compiling(self):
        tools = self.reports / "tools"
        tools.mkdir()
        (tools / "rustc").write_text("#!/bin/sh\necho 'commit-hash: 0123456789abcdef0123456789abcdef01234567'\n")
        (tools / "rustc").chmod(0o755)
        mode = self.advisory_rust_mode()
        pin = json.loads((ROOT / "tools/rust-nightly.json").read_text())["commit"]
        with mock.patch.dict(os.environ, MYNA_RUST_HARDENED="1", PATH=f"{tools}{os.pathsep}{os.environ['PATH']}"), \
                mock.patch.object(HERE, "_rustc", []):
            with self.assertRaisesRegex(AssertionError,
                                        f"expected {pin}, found 0123456789abcdef0123456789abcdef01234567"):
                build_rust(mode, self.reports / "work", self.reports / "generated")
        self.assertFalse((self.reports / "work").exists(), "compiled although rustc does not match the pin")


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
