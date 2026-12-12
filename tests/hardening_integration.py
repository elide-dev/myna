# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Build and run Native Image fixtures under each hardening mode and enforce the mode statuses.

Modes come from `tests/hardening/modes.py`. Evidence and per-run results go to
`build/reports/hardening/<mode>/` and are never committed.
"""
import contextlib
import importlib.util
import io
import json
import os
from pathlib import Path
import platform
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
        print(f"hardening: {mode.name} ({status}): {detail}", file=sys.stderr, flush=True)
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
    commands["cc smoke.c"] = run(*cc, "-I", generated, "-c", FIXTURE / "smoke.c", "-o", smoke).args
    impl = work / "impl.o"
    commands["cc impl.c"] = run(*cc, "-Wmissing-prototypes", "-I", generated, "-c", FIXTURE / "impl.c", "-o", impl).args
    # The canaries go into both links: the image calls them, and the FFM binding resolves every import.
    # So do the overruns in smoke.o, which the image links directly (see `link`).
    canary = work / "canary.o"
    commands["cc canary.c"] = run(*cc, "-Wmissing-prototypes", "-I", generated, "-c", FIXTURE / "canary.c",
                                  "-o", canary).args
    commands["ar"] = run("ar", "rcs", work / "libhardeningfixture.a", impl, canary).args
    shared = work / "impl-ffm.o"
    commands["cc impl.c (FFM library)"] = run(*cc, "-Wmissing-prototypes", "-DHARDENING_FFM_LIBRARY", "-I", generated,
                                              "-c", FIXTURE / "impl.c", "-o", shared).args
    library = work / ("libhardening.dylib" if sys.platform == "darwin" else "libhardening.so")
    linked = run("cc", "-dynamiclib" if sys.platform == "darwin" else "-shared", *mode.ldflags, shared, canary,
                 smoke, "-o", library)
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
                            # Symbols for the evidence and the Java-frame canary, which reads its Java
                            # frames' machine code; they change no code. NeverInline keeps those frames.
                            "-H:-DeleteLocalSymbols", *(f"-H:NeverInline={method}" for method in CANARY_FRAMES),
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
    if not built:
        missing = sorted(set(MISSING_RUNTIME.findall(result.stdout + result.stderr)))
        if missing:
            detail += f"; the toolchain package lacks the runtime {', '.join(missing)}"
            record(mode, "build_failure_cause", {"missing_runtime": missing})
    # An expected-failure mode records one specific defect. Unless that defect is the build, the
    # build is not where it fails, so a failed build is a different failure and stops the suite.
    if not enforce(mode, built, detail, status="required" if mode.status == "expected-failure" else None):
        raise unittest.SkipTest(f"{mode.name}: image did not build (recorded, {mode.status})")
    for obj in (smoke, impl, shared, canary):
        (report / f"{obj.name}.disassembly.txt").write_text(
            run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn", obj).stdout)
    if CET_REPORT_FLAG in mode.ldflags:
        cet_report(mode, work, (report / "native-image.log").read_text(), (report / "shared-link.log").read_text())
    write_evidence(mode, work, image, commands)
    return image


# The Java methods the Java-frame canary needs as frames of their own (HardeningMain.java).
CANARY_FRAMES = ("fixture.hardening.HardeningMain.canaryJava", "fixture.hardening.HardeningMain.canaryJavaCaller")


def image_functions(binary, fragments):
    """Names of the functions defined in `binary` whose symbol contains one of `fragments`."""
    listing = run(LLVM / "llvm-nm", "--defined-only", binary, ok=False).stdout
    names = set()
    for line in listing.splitlines():
        fields = line.split()
        if len(fields) == 3 and fields[1] in "tT" and any(fragment in fields[2] for fragment in fragments):
            names.add(fields[2])
    return sorted(names)


def disassemble(binary, names):
    if not names:
        return ""
    return run(LLVM / "llvm-objdump", "--disassemble", "--no-show-raw-insn",
               "--disassemble-symbols=" + ",".join(names), binary, ok=False).stdout


def write_evidence(mode, work, app, commands):
    """Static evidence under `build/reports/hardening/<mode>/`: the exact command lines, the property
    notes of the final binaries and of every input built here, and the machine code of the generated
    bindings, of the canaries' Java frames and of the Truffle cells. The C objects' disassembly is
    written by `build`. Runtime-compiled Truffle code exists only in the process, so the cells'
    evidence is their AOT-compiled code, the host side partial evaluation starts from."""
    report = evidence(mode)
    (report / "commands.txt").write_text(
        "".join(f"# {step}\n{shlex.join(map(str, args))}\n\n" for step, args in commands.items()))
    rust = _rust.get(mode.name)
    inputs = [app, *link_outputs(mode)[1:], work / "smoke.o", work / "impl.o", work / "canary.o", work / "impl-ffm.o",
              *([rust["archive"]] if rust else [])]
    notes = []
    for path in inputs:
        result = run(LLVM / "llvm-readelf", "--notes", path, ok=False)
        notes.append(f"== {path}\n{result.stdout}{result.stderr}")
    (report / "notes.txt").write_text("\n".join(notes))
    bindings = image_functions(app, ("HardeningApi_", "HardeningApiFFM", "HardeningApiOwnership",
                                     "HardeningMain_canary"))
    cells = image_functions(app, ("HardeningApiTruffle",))
    (report / "bindings.disassembly.txt").write_text(disassemble(app, bindings))
    (report / "truffle.disassembly.txt").write_text(
        "# AOT-compiled Truffle cells; runtime-compiled code is not retained in the executable.\n"
        + disassemble(app, cells))
    record(mode, "evidence", {"commands": "commands.txt", "notes": [str(path) for path in inputs],
                              "bindings": len(bindings), "truffle_cells": len(cells),
                              "truffle_runtime_compiled": "not available: generated in the process at run time"})


CET_REPORT_FLAG = "-Wl,-z,cet-report=warning"
# A sanitizer runtime the pinned toolchain package does not ship (safe-stack's, for one).
MISSING_RUNTIME = re.compile(r"cannot open \S*/(libclang_rt\.[\w.-]+\.a): No such file")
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
    """What the fixture's own C builds into each link: the smoke object and the impl.c and canary.c
    archive the image links, and the impl.c and canary.c objects the FFM shared library is linked
    from. Myna generates no C for this seam (no `seam-jni.c`); its `seam.h` is compiled into each of
    these through impl.c and canary.c."""
    work = WORK / mode.name
    stub = [work / "rust-absent.o"] if (work / "rust-absent.o").exists() else []
    return [work / "smoke.o", work / "libhardeningfixture.a", work / "impl-ffm.o", work / "canary.o", *stub]


def link_outputs(mode):
    """The linked outputs, which also hold objects that are not Myna's: recorded, never required."""
    work = WORK / mode.name
    return [work / "hardening-app", work / ("libhardening.dylib" if sys.platform == "darwin" else "libhardening.so")]


VERIFY_TOOL = Path(os.environ.get("MYNA_LLVM", ROOT / "build/dist/myna-llvm"))


def check_marks(mode, link_inputs):
    """Every object in `link_inputs` must carry `mode.marks`; the linker must name none of them.
    Returns whether they do, or None for a mode without marks.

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
        return None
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
    return enforce(mode, passed, f"fixture objects must carry {mode.marks}: verify-hardening exited "
                                 f"{result.returncode} ({result.stderr.strip()}); linker named {named}; cet-report "
                                 f"missing from {lost}", status=status)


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
    objects = {obj: address_taken_functions(obj)
               for obj in (work / "smoke.o", work / "impl.o", work / "impl-ffm.o", work / "canary.o", *stub)}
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


def execute(mode, image, check, *arguments):
    result = run(image, check, *arguments, ok=False)
    (evidence(mode) / f"{check}.log").write_text(
        f"$ {shlex.join(map(str, result.args))}\nexit {result.returncode}\n--- stdout\n{result.stdout}"
        f"--- stderr\n{result.stderr}")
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
# Each overrun (smoke.c) is an import of hardening.seam: its symbol and its generated binding method.
OVERRUN_IMPORTS = {"stack-overrun": ("smoke_stack_overrun", "stackOverrun"),
                   "memcpy-overrun": ("smoke_memcpy_overrun", "memcpyOverrun")}
_images = {}
_controls = {}


def image(name):
    """The image for `name` on this host, built once per run; skips modes that do not apply here."""
    try:
        mode = modes.find(name, TARGET)
    except KeyError:
        targets = sorted({target for mode in modes.MODES if mode.name == name for target in mode.platforms})
        notice = f"{name} runs on {', '.join(targets)}, not {TARGET}: written, not run here"
        print(f"hardening: NOT RUN: {notice}", file=sys.stderr, flush=True)
        raise unittest.SkipTest(notice) from None
    if name not in _images:
        try:
            _images[name] = build(mode, WORK / name)
        except unittest.SkipTest as skipped:  # an advisory image that did not build: recorded once
            _images[name] = skipped
            raise
    if isinstance(_images[name], unittest.SkipTest):
        raise _images[name]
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

    def test_overruns_are_called_through_generated_bindings(self):
        """`stack-fortify-relro` is enforcing only with Myna's code in the path: each overrun canary is
        an import of hardening.seam, called through its generated binding, not a hand-written
        @CFunction."""
        with tempfile.TemporaryDirectory(prefix="myna-hardening-") as scratch:
            run(BINARY, "generate", FIXTURE / "hardening.seam", "--out", scratch, "--target", modes.AMD64)
            seam = json.loads((Path(scratch) / "seam.json").read_text())
        imports = {function["symbolName"]: function for function in seam["functions"]
                   if function["direction"] == "IMPORT"}
        main_source = (FIXTURE / "HardeningMain.java").read_text()
        smoke_source = (FIXTURE / "SmokeMain.java").read_text()
        for check, (symbol, method) in OVERRUN_IMPORTS.items():
            with self.subTest(check):
                self.assertTrue(symbol in imports, f"{symbol} is not an import of hardening.seam")
                self.assertIn(check, OVERRUNS)
                self.assertNotIn(f'@CFunction("{symbol}")', smoke_source + main_source)
                self.assertRegex(main_source, rf'case "{check}" ->[^;]*HardeningApi\.{method}\(')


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
        # The helpers read x86-64 ELF, so build for it explicitly: the host compiler targets Mach-O on
        # macOS and rejects -fcf-protection on aarch64.
        run(LLVM / "clang", "--target=x86_64-unknown-linux-gnu", "-O2", "-c", *flags, source,
            "-o", source.with_suffix(".o"))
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

    # Each test applies the status of the host's row (`enforce`): on amd64 cfi-sw-nonative is
    # required and cfi-sw an expected failure; on aarch64 both are advisory and only record.

    def test_cfi_sw_nonative_runs_every_shape(self):
        mode, app = image("cfi-sw-nonative")
        compatible = run_shapes(mode, app)
        result = execute(mode, app, "smoke")
        compatible &= enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42",
                              f"smoke: {describe(result)}")
        record(mode, "claim", "compatible" if compatible else "none")

    def test_generated_native_code_carries_cet_marks(self):
        for name in SOFTWARE_MODES:
            with self.subTest(mode=name):
                mode, _ = image(name)
                check_marks(mode, fixture_objects(mode))  # enforces the marks with the row's status
                self.assertEqual(json.loads((evidence(mode) / "results.json").read_text())["marks"]["required"],
                                 mode.marks)

    def test_address_taken_functions_start_with_endbr64(self):
        for name in SOFTWARE_MODES:
            with self.subTest(mode=name):
                mode, app = image(name)
                if "-fcf-protection=full" not in mode.cflags:
                    notice = f"not evaluated: endbr64 is the x86 CET landing pad; {mode.name} builds with {mode.cflags}"
                    record(mode, "landing_pads", notice)
                    print(f"hardening: {mode.name}: landing pads {notice}", file=sys.stderr, flush=True)
                    continue
                check_landing_pads(mode, app)

    def test_cfi_sw_fails_as_recorded(self):
        mode, app = image("cfi-sw")
        if mode.status != "expected-failure":
            # Not the row of graal#336 (the aarch64 row is advisory): run it like any other mode.
            compatible = run_shapes(mode, app)
            result = execute(mode, app, "smoke")
            compatible &= enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42",
                                  f"smoke: {describe(result)}")
            record(mode, "claim", "compatible" if compatible else "none")
            return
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


class CanaryHelperFormatTests(unittest.TestCase):
    """The canary helpers over canary.c compiled for each platform's object format, without building an
    image. Mach-O prefixes C symbols with `_` and leaves a call to a local function in an object as a
    relocation, so the call to hijacked() is not annotated `<hijacked>` there. Cross compilation needs
    no SDK: these stand-in system headers declare only what canary.c uses."""
    HEADERS = {
        "stdio.h": "typedef struct FILE FILE;\nextern FILE *stderr;\nint fprintf(FILE *, const char *, ...);\n"
                   "int fflush(FILE *);\n",
        "inttypes.h": "#include <stdint.h>\n#define PRIxPTR \"lx\"\n",
        "unistd.h": "#include <stddef.h>\n#define STDOUT_FILENO 1\nlong write(int, const void *, size_t);\n"
                    "__attribute__((noreturn)) void _exit(int);\n",
        "link.h": "#include <stddef.h>\n#include <stdint.h>\n#define PT_LOAD 1\n#define PF_X 1\n#define ElfW(type) Elf64_##type\n"
                  "typedef struct { uint32_t p_type, p_flags; uint64_t p_offset, p_vaddr, p_paddr, p_filesz, p_memsz,"
                  " p_align; } Elf64_Phdr;\nstruct dl_phdr_info { uint64_t dlpi_addr; const char *dlpi_name;"
                  " const Elf64_Phdr *dlpi_phdr; uint16_t dlpi_phnum; };\n"
                  "int dl_iterate_phdr(int (*)(struct dl_phdr_info *, size_t, void *), void *);\n",
        "mach-o/loader.h": "#include <stdint.h>\nstruct mach_header_64 { uint32_t magic; };\n",
        "mach-o/dyld.h": "#include <stdint.h>\nstruct mach_header;\nconst struct mach_header *_dyld_get_image_header(uint32_t);\n"
                         "intptr_t _dyld_get_image_vmaddr_slide(uint32_t);\n",
        "mach-o/getsect.h": "#include <stdint.h>\nstruct mach_header_64;\n"
                            "uint8_t *getsegmentdata(const struct mach_header_64 *, const char *, unsigned long *);\n",
    }
    # (clang target, seam target): Linux amd64, Linux aarch64, macOS arm64.
    TARGETS = (("x86_64-linux-gnu", modes.AMD64), ("aarch64-linux-gnu", modes.LINUX_AARCH64),
               ("arm64-apple-macos11", modes.MACOS_ARM64))

    def setUp(self):
        scratch = tempfile.TemporaryDirectory(prefix="myna-hardening-")
        self.addCleanup(scratch.cleanup)
        self.work = Path(scratch.name)
        for name, text in self.HEADERS.items():
            (self.work / "include" / name).parent.mkdir(parents=True, exist_ok=True)
            (self.work / "include" / name).write_text(text)
        for patch in (mock.patch.object(HERE, "REPORTS", self.work / "reports"),
                      mock.patch.object(HERE, "WORK", self.work / "modes")):
            patch.start()
            self.addCleanup(patch.stop)

    def canary(self, clang_target, seam_target):
        """canary.c built for `clang_target` as a synthetic mode's canary.o; returns (mode, object)."""
        mode = modes.Mode(name=f"format-{seam_target}", platforms=(seam_target,), native_image=(), cflags=(),
                          ldflags=(), rustflags=(), status="advisory", claim="compatible", issue=None, marks=None)
        generated = self.work / "generated" / seam_target
        run(BINARY, "generate", FIXTURE / "hardening.seam", "--out", generated, "--target", seam_target)
        obj = WORK / mode.name / "canary.o"
        obj.parent.mkdir(parents=True)
        run(LLVM / "clang", f"--target={clang_target}", "-O2", "-fPIC", "-Wall", "-Werror", "-Wmissing-prototypes",
            "-nostdlibinc", "-I", self.work / "include", "-I", generated, "-c", FIXTURE / "canary.c", "-o", obj)
        return mode, obj

    def test_forward_offset_in_every_object_format(self):
        for clang_target, seam_target in self.TARGETS:
            with self.subTest(clang_target):
                mode, obj = self.canary(clang_target, seam_target)
                self.assertIn("file format mach-o arm64" if seam_target == modes.MACOS_ARM64 else "file format elf64",
                              run(LLVM / "llvm-objdump", "--file-headers", obj, ok=False).stdout)
                offset = forward_offset(mode)
                listing = symbol_listing(obj, "canary_forward_target")
                at = {address - listing[0][0]: text for address, text in listing}
                self.assertRegex(at[offset], r"^(callq?|bl) ", listing)
                self.assertTrue(calls_function(at[offset], "hijacked"), at[offset])
                self.assertGreater(offset, 0)
                self.assertEqual(json.loads((evidence(mode) / "results.json").read_text())["canary_forward_offset"],
                                 offset)
                # The other helpers name C functions the same way on every format.
                self.assertTrue(any(re.match(r"blr|callq?\s+\*", text)
                                    for _, text in symbol_listing(obj, "canary_forward_edge")))
                self.assertEqual(len(image_functions(obj, ("canary_forward_target",))), 1)

    def test_call_sites_in_a_linked_macho_image(self):
        """`java_frame` finds the return sites of calls to a function by name; in a linked Mach-O image
        the names are the `_`-prefixed symbols `llvm-nm` lists and `llvm-objdump` annotates calls with."""
        source = self.work / "calls.c"
        source.write_text("__attribute__((noinline)) long callee(long x) { return x * 3; }\n"
                          "__attribute__((noinline)) long caller(long x) { return callee(x) + callee(x + 1); }\n"
                          "long start(long x) { return caller(x); }\n")
        app = self.work / "calls"
        run(LLVM / "clang", "--target=arm64-apple-macos11", "-O1", "-fuse-ld=lld", "-nostdlib", "-Wl,-e,_start",
            source, "-o", app)
        self.assertIn("file format mach-o arm64", run(LLVM / "llvm-objdump", "--file-headers", app, ok=False).stdout)
        callee, caller = image_symbol(app, "callee"), image_symbol(app, "caller")
        self.assertEqual((callee, caller), ("_callee", "_caller"))
        listing = symbol_listing(app, caller)
        sites = return_sites(listing, callee)
        self.assertEqual(len(sites), 2, listing)
        calls = [address for address, text in listing if calls_function(text, "callee")]
        self.assertEqual(sites, [address + 4 for address in calls])


class HostRowStatusTests(unittest.TestCase):
    """The software-CFI tests apply the status of the row for the host they run on. Simulated: `image`
    returns another platform's row and `execute` and `run` return fixed outcomes, so no image is
    built. The aarch64 rows of cfi-sw-nonative and cfi-sw are advisory, the amd64 ones required and
    expected-failure."""
    setUp = StatusRuleTests.setUp
    results = StatusRuleTests.results

    def host(self, target, ran=True, verify_exit=0):
        """Patches standing in for `target` as the host: every shape and smoke runs (or fails) and
        `verify-hardening` exits `verify_exit`."""
        def execute(mode, app, check, *arguments):
            if ran:
                return subprocess.CompletedProcess([app, check], 0, f"{check}=42\n", "")
            return subprocess.CompletedProcess([app, check], -signal.SIGSEGV, "", "")

        def verify(*args, ok=True, **kwargs):
            manifest = Path(args[args.index("--manifest") + 1])
            manifest.write_text(json.dumps({"schema": 1, "libraries": [
                {"marks": {"cet": "none", "aarch64": "none"}, "members": 1, "unmarked": []}]}))
            return subprocess.CompletedProcess(args, verify_exit, "", "missing bti\n" if verify_exit else "")

        stack = contextlib.ExitStack()
        stack.enter_context(mock.patch.object(HERE, "image", side_effect=lambda name: (
            modes.find(name, target), self.reports / "app")))
        stack.enter_context(mock.patch.object(HERE, "execute", side_effect=execute))
        stack.enter_context(mock.patch.object(HERE, "run", side_effect=verify))
        stack.enter_context(mock.patch.object(HERE, "fixture_objects", return_value=[]))
        stack.enter_context(mock.patch.object(HERE, "link_outputs", return_value=[]))
        # The simulated outcomes carry real mode names; keep their notices out of the suite's log.
        stack.enter_context(mock.patch.object(sys, "stderr", io.StringIO()))
        self.addCleanup(stack.close)
        for name in SOFTWARE_MODES:  # as `build` leaves it
            record(modes.find(name, target), "build", {"exit": 0, "simulated": True})
        return SoftwareCfiTests()

    def verdicts(self, name, target):
        return [check["verdict"] for check in self.results(modes.find(name, target))["checks"]]

    def test_aarch64_advisory_rows_record_instead_of_raising(self):
        tests = self.host(modes.LINUX_AARCH64, ran=False, verify_exit=1)
        tests.test_cfi_sw_nonative_runs_every_shape()
        self.assertEqual(self.results(modes.find("cfi-sw-nonative", modes.LINUX_AARCH64))["claim"], "none")
        tests.test_generated_native_code_carries_cet_marks()
        tests.test_cfi_sw_fails_as_recorded()
        for name in SOFTWARE_MODES:
            self.assertIn("advisory-failure", self.verdicts(name, modes.LINUX_AARCH64), name)
            self.assertNotIn("failed", self.verdicts(name, modes.LINUX_AARCH64), name)
        # The endbr64 landing pad is an x86 instruction: not evaluated for an aarch64 row.
        tests.test_address_taken_functions_start_with_endbr64()
        for name in SOFTWARE_MODES:
            self.assertTrue(self.results(modes.find(name, modes.LINUX_AARCH64))["landing_pads"]
                            .startswith("not evaluated"), name)

    def test_aarch64_cfi_sw_that_runs_is_an_advisory_pass(self):
        tests = self.host(modes.LINUX_AARCH64)
        tests.test_cfi_sw_fails_as_recorded()  # an expected-failure row would raise: it passed
        self.assertEqual(set(self.verdicts("cfi-sw", modes.LINUX_AARCH64)), {"advisory-pass"})

    def test_amd64_rows_keep_their_status(self):
        tests = self.host(modes.AMD64, ran=False, verify_exit=1)
        with self.assertRaisesRegex(AssertionError, r"cfi-sw-nonative \(required\): shape leaf"):
            tests.test_cfi_sw_nonative_runs_every_shape()
        with self.assertRaisesRegex(AssertionError, r"\(required\): fixture objects must carry cet=shstk\+ibt"):
            tests.test_generated_native_code_carries_cet_marks()
        # A crash that is not the recorded startup trap is a different failure.
        with self.assertRaisesRegex(AssertionError, "failed differently"):
            tests.test_cfi_sw_fails_as_recorded()
        tests = self.host(modes.AMD64)
        with self.assertRaisesRegex(AssertionError, "is expected to fail"):
            tests.test_cfi_sw_fails_as_recorded()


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



# Canaries (tests/hardening/canary.c). Each corrupts one control-flow edge with Myna's generated
# leaf binding in the path. Under `baseline` each must reach hijacked(), which prints HIJACKED and
# exits 0 (the control); under a protecting mode it must die by signal after arming, without the
# marker. A canary that misses the control, reports itself broken, or crashes before arming is a
# broken test, never a trap.
HIJACKED = "HIJACKED"
BROKEN = "broken canary"
CANARIES = ("canary-native", "canary-java", "canary-forward")
# Modes claiming to stop return-address corruption (the spec's check 3), and forward-edge modes.
RETURN_CANARY_MODES = ("cfi-hw", "cfi-hw-bti", "shadow-call-stack", "cfi-sw")
FORWARD_CANARY_MODES = ("kcfi", "cfi-hw-bti", "cfi-sw-nonative", "cfi-sw")
# A shadow call stack does not trap: it returns through its own copy of the return address and
# ignores the corrupted one, so the native-frame canary survives instead (the hijack is still
# refused). Only that mode and that canary accept the outcome.
DISCARDING = {("shadow-call-stack", "canary-native")}
# The hardware forward-edge canary under the software modes is advisory whatever the mode's status
# (spec, Constraints): the final executable carries no CET property today for reasons outside Myna.
ADVISORY_CANARIES = {("cfi-sw-nonative", "canary-forward"), ("cfi-sw", "canary-forward")}
SLOT = re.compile(r"canary: (?P<name>[\w-]+) slot holds 0x(?P<address>[0-9a-f]+)")


def canaries_for(mode):
    names = []
    if mode.name in RETURN_CANARY_MODES:
        names += ["canary-native", "canary-java"]
    if mode.name in FORWARD_CANARY_MODES:
        names.append("canary-forward")
    return names


MACH_O_MAGIC = (b"\xcf\xfa\xed\xfe", b"\xfe\xed\xfa\xcf")
# `llvm-objdump --reloc` prints each relocation under its instruction: address, type, target.
RELOCATION = re.compile(r"\s+([0-9a-f]+):\s+([A-Z][A-Z0-9_]*)\s+(\S+)")


def defined_symbol(binary, name):
    """The symbol `binary` defines for `name`: the name itself, or on Mach-O, where C names carry a
    leading underscore, `_name` when `name` is not defined as given. Raises if neither is."""
    listing = run(LLVM / "llvm-nm", "--defined-only", binary, ok=False).stdout
    defined = {fields[-1] for fields in map(str.split, listing.splitlines()) if len(fields) == 3}
    with open(binary, "rb") as file:
        mach_o = file.read(4) in MACH_O_MAGIC
    for candidate in (name, *(["_" + name] if mach_o else [])):
        if candidate in defined:
            return candidate
    raise AssertionError(f"{binary}: no function {name}")


def symbol_listing(binary, name):
    """`llvm-objdump` of one function, with addresses: (address, instruction) pairs. `name` is a C name
    or a symbol (see `defined_symbol`). An instruction a relocation applies to gets the relocation
    appended as `[TYPE target]`: in a Mach-O object, a call even to a local function is left to a
    relocation, and `llvm-objdump` annotates the instruction with the caller itself."""
    name = defined_symbol(binary, name)
    listing = run(LLVM / "llvm-objdump", "--disassemble", "--reloc", "--no-show-raw-insn",
                  f"--disassemble-symbols={name}", binary).stdout
    lines = []
    for line in listing.split(f"<{name}>:", 1)[1].splitlines():
        if found := RELOCATION.fullmatch(line):
            if lines and lines[-1][0] <= int(found.group(1), 16):
                lines[-1] = (lines[-1][0], f"{lines[-1][1]} [{found.group(2)} {found.group(3)}]")
            continue
        found = re.match(r"\s*([0-9a-f]+):\s+(.*)", line)
        if found:
            lines.append((int(found.group(1), 16), " ".join(found.group(2).split())))
    if not lines:
        raise AssertionError(f"{binary}: no machine code for {name}")
    return lines


def calls_function(text, name):
    """Whether instruction `text` of `symbol_listing` calls or jumps to the C function `name`: as
    annotated (`<name>`, `<_name>` in a linked Mach-O image) or through a relocation (an object)."""
    target = re.escape(name.removeprefix("_"))
    return bool(re.match(r"(callq?|jmpq?|bl|b)\b", text)
                and re.search(rf"<_?{target}>|\[\w+ _?{target}(?:[+-]0x[0-9a-f]+)?\]", text))


def return_sites(listing, callee):
    """The return addresses of the calls to `callee` in `listing`: the address after each call."""
    return [listing[i + 1][0] for i, (_, text) in enumerate(listing[:-1])
            if CALL.match(text) and calls_function(text, callee)]


def image_symbol(app, fragment):
    names = [name for name in image_functions(app, (fragment,))]
    if len(names) != 1:
        raise AssertionError(f"{app}: expected one function named like {fragment!r}, found {names}")
    return names[0]


CALL = re.compile(r"^(callq?|bl|blr|blraa|blrab|blraaz|blrabz)\b")
NUMBER = r"(-?0x[0-9a-f]+|-?\d+)"
# Instructions that write the stack pointer: AT&T puts the destination last, AArch64 first.
# Comparisons and tests only read it.
WRITES_SP = re.compile(r"^(?!cmp|test)\w+ .*, %rsp$|^(?!cmp|tst)\w+ sp, ")


def number(text):
    return int(text, 0)


def java_slot_offset(instructions):
    """Where a compiled Java method keeps its return address, as an offset from the stack pointer it
    has when it makes its first call, read from the method's prologue (instruction text without
    addresses, as `native_image_integration.disassembly` returns it).

    AMD64 (verified on this host): the caller's `call` leaves the return address at the entry stack
    pointer, and Graal's prologue only moves the stack pointer down, so the slot is the total
    adjustment above the stack pointer at the call. Graal computes the new stack pointer in a scratch
    register, checks it against the stack limit, then installs it (`leaq -n(%rsp), %rbx` ...
    `movq %rbx, %rsp`); `sub $n, %rsp` and pushes are read as well.
    AArch64 (written from Graal's AArch64 frame layout, NOT verified on hardware): the prologue
    allocates the frame (`sub sp, sp, #n`, or a pre-indexed store) and stores the link register x30,
    with the frame pointer, in its frame record (`stp x29, x30, [sp, #o]`); the slot is that store's
    address. Under -H:CFI=HW the stored value is signed (paciasp/pacibsp first).
    Raises if the prologue does not have one of these forms, or never calls.
    """
    sp = 0            # the stack pointer relative to the entry stack pointer
    slot = None       # the return address slot relative to the entry stack pointer
    scratch = {}      # registers holding the stack pointer plus a known offset
    for text in instructions:
        if CALL.match(text):
            if text.startswith("call"):
                slot = 0  # AMD64: the caller's call pushed it at the entry stack pointer
            if slot is None:
                raise AssertionError(f"no store of the link register before the first call: {instructions}")
            return slot - sp
        if found := re.fullmatch(r"subq? \$(0x[0-9a-f]+|\d+), %rsp", text):
            sp -= number(found.group(1))
        elif re.fullmatch(r"pushq? %\w+", text):
            sp -= 8
        elif found := re.fullmatch(rf"leaq? {NUMBER}?\(%rsp\), %(\w+)", text):
            scratch[found.group(2)] = sp + number(found.group(1) or "0")
        elif found := re.fullmatch(r"(sub|add) (x\d+), sp, #(0x[0-9a-f]+|\d+)", text):
            scratch[found.group(2)] = sp + number(found.group(3)) * (-1 if found.group(1) == "sub" else 1)
        elif (found := re.fullmatch(r"movq? %(\w+), %rsp", text)) or (found := re.fullmatch(r"mov sp, (x\d+)", text)):
            if found.group(1) not in scratch:
                raise AssertionError(f"the stack pointer is set from a register of unknown value: {text!r}")
            sp = scratch[found.group(1)]
        elif found := re.fullmatch(r"sub sp, sp, #(0x[0-9a-f]+|\d+)(, lsl #12)?", text):
            sp -= number(found.group(1)) << (12 if found.group(2) else 0)
        elif found := re.fullmatch(rf"stp (x\d+|fp|lr), (x\d+|fp|lr), \[sp(?:, #{NUMBER})?\](!?)", text):
            base = sp + number(found.group(3) or "0")
            if found.group(4):
                sp = base
            for index, register in enumerate(found.group(1, 2)):
                if register in ("x30", "lr"):
                    slot = base + 8 * index
        elif found := re.fullmatch(rf"str (x30|lr), \[sp(?:, #{NUMBER})?\](!?)", text):
            base = sp + number(found.group(2) or "0")
            if found.group(3):
                sp = base
            slot = base
        elif WRITES_SP.match(text):
            raise AssertionError(f"unexpected stack pointer change in the prologue: {text!r}")
    raise AssertionError(f"the method never calls: {instructions}")


def java_frame(mode, app):
    """The Java-frame canary's slot offset and the return addresses its slot may legitimately hold:
    the addresses following each call from canaryJavaCaller to canaryJava."""
    from native_image_integration import disassembly
    directory = evidence(mode) / "canary-java"
    code = disassembly(app, "HardeningMain", "canaryJava", directory)
    offset = java_slot_offset(code)
    callee = image_symbol(app, "HardeningMain_canaryJava_")
    caller = image_symbol(app, "HardeningMain_canaryJavaCaller_")
    listing = symbol_listing(app, caller)
    (directory / "canaryJavaCaller.disassembly.txt").write_text(
        "\n".join(f"{address:x}: {text}" for address, text in listing) + "\n")
    sites = return_sites(listing, callee)
    if not sites:
        raise AssertionError(f"{caller} does not call {callee}: it was inlined; see {directory}")
    found = {"slot_offset": offset, "return_sites": [hex(site) for site in sites], "method": callee,
             "caller": caller}
    record(mode, "canary_java_frame", found)
    return offset, sites


def forward_offset(mode):
    """The offset, inside canary_forward_target, of the instruction that calls hijacked(): read from
    the mode's own canary.o, so every mode's landing pads and preambles are accounted for."""
    listing = symbol_listing(WORK / mode.name / "canary.o", "canary_forward_target")
    start = listing[0][0]
    calls = [address - start for address, text in listing if calls_function(text, "hijacked")]
    if len(calls) != 1 or calls[0] <= 0:
        raise AssertionError(f"canary_forward_target must call hijacked once, past its entry: {listing}")
    record(mode, "canary_forward_offset", calls[0])
    return calls[0]


def canary_arguments(mode, app, name):
    if name == "canary-java":
        offset, sites = java_frame(mode, app)
        return [str(offset)], sites
    if name == "canary-forward":
        return [str(forward_offset(mode))], None
    return [], None


def canary_findings(name, result, sites):
    """What one canary run shows; `broken` names the reason a run cannot count either way."""
    armed = f"canary: {name} armed" in result.stderr
    reached = result.stdout.strip() == HIJACKED
    slot = next((int(found["address"], 16) for found in SLOT.finditer(result.stderr) if found["name"] == name), None)
    broken = None
    if BROKEN in result.stderr:
        broken = result.stderr.strip()[-500:]
    elif sites is not None and slot is not None and slot not in sites:
        broken = (f"the slot held {slot:#x}, not a return address after a call to canaryJava "
                  f"({', '.join(hex(site) for site in sites)})")
    return {"outcome": describe(result), "stdout": result.stdout.strip(), "armed": armed, "reached": reached,
            "slot": hex(slot) if slot is not None else None, "broken": broken,
            "stderr": result.stderr.strip()[-2000:]}


def record_canary(mode, name, findings):
    path = evidence(mode) / "results.json"
    current = json.loads(path.read_text()).get("canaries", {}) if path.exists() else {}
    record(mode, "canaries", {**current, name: findings})


def canary_control(name):
    """The canary under `baseline`: it must arm and reach hijacked(). Otherwise it is broken."""
    if name not in _controls:
        mode, app = image("baseline")
        arguments, sites = canary_arguments(mode, app, name)
        result = execute(mode, app, name, *arguments)
        findings = canary_findings(name, result, sites)
        findings["control"] = (result.returncode == 0 and findings["reached"] and findings["armed"]
                               and not findings["broken"])
        record_canary(mode, name, findings)
        if not findings["control"]:
            raise AssertionError(f"{BROKEN}: {name} did not reach hijacked under baseline ({findings['outcome']}, "
                                 f"printed {findings['stdout']!r}, {findings['broken'] or 'not broken'}): "
                                 f"{findings['stderr']}")
        _controls[name] = findings
    return _controls[name]


def not_enforcing_reason(mode, name):
    """Why a canary that reached hijacked() under a mode is not a defect of Myna's, where known."""
    if name != "canary-forward":
        return None
    outputs = evidence(mode) / "canary-outputs.json"
    run(BINARY, "verify-hardening", "--manifest", outputs, WORK / mode.name / "hardening-app", "--llvm-tool", VERIFY_TOOL,
        ok=False)
    image_marks = json.loads(outputs.read_text())["libraries"][0]["marks"] if outputs.exists() else {}
    if mode.name in ("cfi-sw-nonative", "cfi-sw") and "ibt" not in image_marks.get("cet", "none"):
        return (f"hardware IBT is not active: the executable carries no IBT property (cet: "
                f"{image_marks.get('cet', 'unknown')}) because Native Image's own and GraalVM's objects are "
                "unmarked (cet-report.txt), so the kernel does not enable CET for the process")
    if mode.name in ("cfi-hw-bti", "cfi-sw-nonative", "cfi-sw") and "bti" not in image_marks.get("aarch64", "none"):
        return (f"BTI is not active: the executable carries no BTI property (aarch64: "
                f"{image_marks.get('aarch64', 'unknown')}), so its pages are not guarded")
    return None


def check_canary(mode, app, name):
    """Run canary `name` against the `baseline` control; returns "enforcing" when it trapped.

    A broken canary (no control, a broken report, a slot that is not a return address into the image)
    raises AssertionError("broken canary ...") whatever the mode's status. A canary that did not trap
    goes through `enforce`: it raises for a required mode and returns "not enforcing" otherwise. An
    expected-failure mode whose image dies at startup returns "not evaluated". Under `baseline` the
    control itself is checked and "control" returned.
    """
    control = canary_control(name)
    if mode.name == "baseline":
        return "control"
    arguments, sites = canary_arguments(mode, app, name)
    result = execute(mode, app, name, *arguments)
    findings = canary_findings(name, result, sites)
    findings["control"] = control["outcome"]
    if mode.status == "expected-failure" and startup_trap(result) and not findings["armed"]:
        findings["verdict"] = f"not evaluated: the image traps at startup ({mode.issue})"
        record_canary(mode, name, findings)
        return "not evaluated"
    if findings["broken"] or (result.returncode < 0 and not findings["armed"]):
        findings["verdict"] = BROKEN
        record_canary(mode, name, findings)
        raise AssertionError(f"{BROKEN}: {name} under {mode.name}: {findings['broken'] or 'crashed before arming'} "
                             f"({findings['outcome']}): {findings['stderr']}")
    trapped = result.returncode < 0 and findings["armed"] and not findings["reached"]
    discarded = ((mode.name, name) in DISCARDING and result.returncode == 0 and findings["armed"]
                 and f"{name}=survived" in result.stdout)
    findings["verdict"] = "trapped" if trapped else "discarded" if discarded else "not enforced"
    reason = None if trapped or discarded else not_enforcing_reason(mode, name)
    findings["reason"] = reason
    record_canary(mode, name, findings)
    status = "advisory" if (mode.name, name) in ADVISORY_CANARIES else None
    if trapped or discarded:
        enforce(mode, True, f"{name}: {findings['verdict']} ({findings['outcome']}) against the baseline control",
                status=status)
        return "enforcing"
    enforce(mode, False, f"{name} was not stopped: {findings['outcome']}, printed {findings['stdout']!r}"
                         + (f"; {reason}" if reason else ""), status=status)
    return "not enforcing"


# PAC (Review Focus 1): a pointer-authentication test on a CPU without it passes vacuously.
PAC_MISSING = "CPU lacks pointer authentication"


def require_pac(cpuinfo, machine):
    """Raise unless `cpuinfo` (the text of /proc/cpuinfo) reports `paca`; a no-op off aarch64.
    Returns whether the check applied."""
    if machine not in ("aarch64", "arm64"):
        return False
    features = set()
    for line in cpuinfo.splitlines():
        key, _, value = line.partition(":")
        if key.strip().lower() == "features":
            features.update(value.split())
    if "paca" not in features:
        raise AssertionError(f"{PAC_MISSING}: no 'paca' in the CPU features ({sorted(features) or 'none listed'})")
    return True


def cpu_features():
    """/proc/cpuinfo on Linux; on macOS the same `Features` line built from sysctl."""
    if sys.platform == "darwin":
        result = run("sysctl", "-n", "hw.optional.arm.FEAT_PAuth", ok=False)
        return "Features\t: paca\n" if result.stdout.strip() == "1" else "Features\t:\n"
    path = Path("/proc/cpuinfo")
    return path.read_text() if path.exists() else ""


def pac_image(name):
    """The image for a pointer-authentication mode, after checking the CPU can authenticate: on a
    CPU without PAC this fails, whatever the mode's status, instead of passing vacuously."""
    try:
        modes.find(name, TARGET)
    except KeyError:
        return image(name)  # does not apply here: image() prints the notice and skips
    applied = require_pac(cpu_features(), platform.machine())
    mode, app = image(name)
    record(mode, "cpu_pac", {"checked": applied, "machine": platform.machine()})
    return mode, app


SIGNING = re.compile(r"\b(paci[ab]sp|pacia|pacib)\b")
AUTHENTICATING = re.compile(r"\b(auti[ab]sp|autia|autib)\b")
AUTHENTICATED_RETURN = re.compile(r"\breta[ab]\b")


def signs_returns(instructions):
    """Whether machine code signs its return address and authenticates it before returning."""
    text = "\n".join(instructions)
    return bool(AUTHENTICATED_RETURN.search(text) or (SIGNING.search(text) and AUTHENTICATING.search(text)))


def calls_out(instructions):
    return any(re.match(r"(bl|blr|blraa\w*|blrab\w*)\b", text) for text in instructions)


def check_return_signing(mode, app):
    """Under -H:CFI=HW the Java frames around a Myna leaf call and every impl.c function that saves its
    return address (calls out; pac-ret leaves leaf functions alone) sign and authenticate it. Returns
    whether they all do."""
    from native_image_integration import disassembly
    directory = evidence(mode) / "pac"
    unsigned = {}
    for method in ("canaryJava", "canaryJavaCaller"):
        code = disassembly(app, "HardeningMain", method, directory)
        if not signs_returns(code):
            unsigned[f"HardeningMain.{method}"] = code
    for binding in image_functions(app, ("HardeningApi_",)):
        code = [text for _, text in symbol_listing(app, binding)]
        if calls_out(code) and not signs_returns(code):
            unsigned[binding] = code
    impl = WORK / mode.name / "impl.o"
    for function in image_functions(impl, ("hardening_",)):
        code = [text for _, text in symbol_listing(impl, function)]
        if calls_out(code) and not signs_returns(code):
            unsigned[f"impl.c:{function}"] = code
    record(mode, "return_signing", {"unsigned": sorted(unsigned)})
    return enforce(mode, not unsigned, f"functions that save a return address without signing it: {sorted(unsigned)}")


# kcfi: native code compiled with -fsanitize=kcfi checks a type hash stored just before each
# indirect call's target. Java entry points (@CEntryPoint exports and SVM's upcall stubs) are not
# compiled by clang and carry none. For each shape whose native side calls such a target, record
# the call site's check, the hash it expects, and the bytes actually found before the target.
KCFI_CALLERS = {"callback": ("impl.o", "hardening_invoke"), "export": ("impl.o", "hardening_call_export"),
                "truffle-upcall": ("impl-ffm.o", "hardening_combine"), "ffm-upcall": ("impl-ffm.o", "hardening_combine"),
                "canary-forward": ("canary.o", "canary_forward_edge")}
KCFI_CHECK_X86 = re.compile(r"movl \$0x(?P<negated>[0-9a-f]+), %r10d.*?addl -0x4\(%(?P<register>\w+)\), %r10d", re.S)
# LLVM sets w17 with `mov` or, as aarch64 CI showed, with two `movk`s; both fill all 32 bits.
KCFI_CHECK_ARM = re.compile(r"ldur w16, \[(?P<register>x\d+), #-0x4\].*?movk? w17, #0x(?P<low>[0-9a-f]+)"
                            r".*?movk w17, #0x(?P<high>[0-9a-f]+), lsl #16", re.S)


def kcfi_call_site(obj, function):
    """The kcfi check before the indirect call in `function`: its target register and expected hash."""
    code = "\n".join(text for _, text in symbol_listing(obj, function))
    if found := KCFI_CHECK_X86.search(code):
        return found["register"], (-int(found["negated"], 16)) & 0xFFFFFFFF, code
    if found := KCFI_CHECK_ARM.search(code):
        return found["register"], (int(found["high"], 16) << 16) | int(found["low"], 16), code
    return None, None, code


def kcfi_trap(mode, app, shape, register, arguments=()):
    """Run `shape` under gdb, where available, to read the trapping instruction and the bytes before
    the target the check rejected."""
    gdb = shutil.which("gdb")
    if gdb is None or sys.platform == "darwin":
        return {"debugger": "gdb not available; outcome and static call site recorded only"}
    commands = ["set pagination off", "set confirm off", "set startup-with-shell off", "run",
                "info symbol $pc", "x/2i $pc"]
    if register:
        commands += [f"p/x ${register}", f"info symbol ${register}", f"x/2xw ${register}-8", f"x/2i ${register}"]
    commands.append("bt 8")
    result = run(gdb, "-q", "-batch", "-nx", *(arg for command in commands for arg in ("-ex", command)),
                 "--args", app, shape, *arguments, ok=False, timeout=300)
    (evidence(mode) / f"kcfi-{shape}.gdb.txt").write_text(result.stdout + result.stderr)
    lines = result.stdout.splitlines()
    words = re.search(r"0x[0-9a-f]+(?: <[^>]*>)?:\s+0x([0-9a-f]+)\s+0x([0-9a-f]+)", result.stdout)
    found = {"debugger": "gdb", "log": f"kcfi-{shape}.gdb.txt",
             "signal": next((line.strip() for line in lines if "received signal" in line), None),
             "trapping_instruction": next((line.split(":", 1)[1].strip() for line in lines if line.startswith("=> ")),
                                          None),
             "trapping_function": next((line.split(" in section")[0] for line in lines if " in section " in line), None)}
    if register and (value := re.search(r"^\$1 = (0x[0-9a-f]+)", result.stdout, re.M)):
        found["target"] = value.group(1)
        symbol = [line for line in lines if " in section " in line or line.startswith("No symbol matches")]
        found["target_symbol"] = symbol[1].split(" in section")[0] if len(symbol) > 1 else None
    if words:
        found["word_before_target"] = "0x" + words.group(2)
    elif "Cannot access memory" in result.stdout + result.stderr:
        found["word_before_target"] = "unreadable: the page before the target is not mapped"
    return found


def kcfi_findings(mode, app):
    """Record, per border shape with an indirect call in its native side, what kcfi did."""
    shapes = json.loads((evidence(mode) / "results.json").read_text()).get("shapes", {})
    findings = {}
    for shape, (obj, function) in KCFI_CALLERS.items():
        if shape == "canary-forward":
            continue
        register, expected, code = kcfi_call_site(WORK / mode.name / obj, function)
        entry = {"caller": f"{obj}:{function}", "call_site": code.splitlines(), "target_register": register,
                 "expected_hash": f"{expected:#010x}" if expected is not None else None,
                 "outcome": shapes.get(shape, {}).get("outcome")}
        if shapes.get(shape, {}).get("ran") is False:
            entry.update(kcfi_trap(mode, app, shape, register))
            if str(entry.get("word_before_target", "")).startswith("0x") and expected is not None:
                entry["hash_matches"] = int(entry["word_before_target"], 16) == expected
        findings[shape] = entry
    reduce = image_functions(app, ("hardening_reduce",))
    if reduce:
        address = next(int(line.split()[0], 16) for line in run(LLVM / "llvm-nm", "--defined-only", app).stdout.splitlines()
                       if line.endswith(" hardening_reduce"))
        dump = run(LLVM / "llvm-objdump", "-s", "-j", ".text", f"--start-address={address - 16:#x}",
                   f"--stop-address={address + 8:#x}", app, ok=False).stdout
        findings["hardening_reduce"] = {"address": hex(address), "bytes_around_entry": dump.strip().splitlines()[-3:],
                                        "preamble": " __cfi_hardening_reduce\n" in run(LLVM / "llvm-nm", app).stdout}
    (evidence(mode) / "kcfi.json").write_text(json.dumps(findings, indent=2, sort_keys=True) + "\n")
    record(mode, "kcfi", {shape: {key: value for key, value in entry.items() if key != "call_site"}
                          for shape, entry in findings.items()})
    return findings


def exercise(mode, app):
    """Shapes, smoke, the mode's canaries, its marks and, under -H:CFI=HW, return signing; then records
    the claim all of that supports. Objects that lack the mode's marks were not built for the mode, so
    nothing ran under it: no claim. Code that does not sign its returns is not protected, whatever the
    canaries did: compatible at most."""
    compatible = run_shapes(mode, app)
    result = execute(mode, app, "smoke")
    compatible &= enforce(mode, result.returncode == 0 and result.stdout.strip() == "smoke=42",
                          f"smoke: {describe(result)}")
    verdicts = {name: check_canary(mode, app, name) for name in canaries_for(mode)}
    marked = check_marks(mode, fixture_objects(mode))
    signed = check_return_signing(mode, app) if "-H:CFI=HW" in mode.native_image else None
    if not compatible or marked is False:
        claim = "none"
    elif (verdicts and mode.claim == "enforcing" and all(v == "enforcing" for v in verdicts.values())
          and signed is not False):
        claim = "enforcing"
    else:
        claim = "compatible"
    record(mode, "claim", claim)
    return claim, verdicts


class CanaryTests(unittest.TestCase):
    def test_canaries_reach_hijacked_under_baseline(self):
        mode, app = image("baseline")
        for name in CANARIES:
            with self.subTest(canary=name):
                self.assertEqual(check_canary(mode, app, name), "control")
                found = json.loads((evidence(mode) / "results.json").read_text())["canaries"][name]
                self.assertEqual((found["stdout"], found["outcome"], found["armed"]), (HIJACKED, "exit 0", True))
        # The Java-frame canary hit the frame it aimed at: the slot held the return address after
        # canaryJavaCaller's call to canaryJava.
        java = json.loads((evidence(mode) / "results.json").read_text())["canaries"]["canary-java"]
        sites = json.loads((evidence(mode) / "results.json").read_text())["canary_java_frame"]["return_sites"]
        self.assertIn(java["slot"], sites)

    def test_java_slot_offset_from_prologues(self):
        amd64 = ["subq $0x18, %rsp", "cmpq 0x8(%r15), %rsp", "jbe <self+0x40>", "movq %rdi, %rax",
                 "callq *%rax", "addq $0x18, %rsp", "retq"]
        self.assertEqual(java_slot_offset(amd64), 0x18)
        # As Graal emits it on this host (baseline, canaryJava): the stack limit check comes first.
        graal = ["leaq -0x8(%rsp), %rbx", "cmpq 0x8(%r15), %rbx", "jbe <StackOverflowCheckImpl_throw>",
                 "movq %rbx, %rsp", "movq 0xcbbe8f(%rip), %r10", "movl $0x0, %eax", "nop", "callq *%r10",
                 "addq $0x8, %rsp", "retq"]
        self.assertEqual(java_slot_offset(graal), 0x8)
        with self.assertRaisesRegex(AssertionError, "unknown value"):
            java_slot_offset(["movq %rbx, %rsp", "callq *%r10"])
        self.assertEqual(java_slot_offset(["sub x9, sp, #0x30", "cmp x9, x8", "mov sp, x9",
                                           "stp x29, x30, [sp, #0x20]", "blr x8"]), 0x28)
        # AArch64 (Graal's frame record at the top of the frame); not verified on hardware.
        aarch64 = ["paciasp", "sub sp, sp, #0x20", "stp x29, x30, [sp, #0x10]", "blr x8",
                   "ldp x29, x30, [sp, #0x10]", "add sp, sp, #0x20", "autiasp", "ret"]
        self.assertEqual(java_slot_offset(aarch64), 0x18)
        self.assertEqual(java_slot_offset(["stp x29, x30, [sp, #-0x10]!", "sub sp, sp, #0x10", "bl <x>"]), 0x18)
        with self.assertRaisesRegex(AssertionError, "never calls"):
            java_slot_offset(["subq $0x8, %rsp", "retq"])
        with self.assertRaisesRegex(AssertionError, "link register"):
            java_slot_offset(["sub sp, sp, #0x20", "bl <x>"])

    def test_canary_broken_control_fails_the_suite(self):
        mode = modes.Mode(name="synthetic-protected", platforms=(TARGET,), native_image=("-H:CFI=NONE",), cflags=(),
                          ldflags=(), rustflags=(), status="advisory", claim="enforcing", issue=None, marks=None)
        baseline = modes.find("baseline", TARGET)
        scratch = tempfile.TemporaryDirectory()
        self.addCleanup(scratch.cleanup)
        crashed = subprocess.CompletedProcess(["app", "canary-native"], -signal.SIGSEGV, "", "canary: canary-native armed\n")
        silent = subprocess.CompletedProcess(["app", "canary-native"], 0, "canary-native=survived\n",
                                             "canary: canary-native armed\n")
        reporting = subprocess.CompletedProcess(["app", "canary-native"], 3, "",
                                                "broken canary: canary-native: the frame record ... (0x0)\n")
        for control in (crashed, silent, reporting):
            with self.subTest(control=control.returncode), \
                    mock.patch.object(HERE, "REPORTS", Path(scratch.name)), \
                    mock.patch.object(HERE, "_controls", {}), \
                    mock.patch.object(HERE, "image", return_value=(baseline, Path("/nonexistent/app"))), \
                    mock.patch.object(HERE, "execute", return_value=control) as executed:
                with self.assertRaisesRegex(AssertionError, "^broken canary"):
                    check_canary(mode, Path("/nonexistent/protected"), "canary-native")
                # Only the control ran: the protected mode's result never got the chance to count.
                self.assertEqual([call.args[0].name for call in executed.call_args_list], ["baseline"])
        # A protected mode's own run that reports itself broken, or crashes before arming, is not a trap.
        reached = subprocess.CompletedProcess(["app"], 0, "HIJACKED\n", "canary: canary-native armed\n")
        for outcome in (reporting, subprocess.CompletedProcess(["app"], -signal.SIGSEGV, "", "")):
            with self.subTest(protected=outcome.stderr), \
                    mock.patch.object(HERE, "REPORTS", Path(scratch.name)), \
                    mock.patch.object(HERE, "_controls", {}), \
                    mock.patch.object(HERE, "image", return_value=(baseline, Path("/nonexistent/app"))), \
                    mock.patch.object(HERE, "execute", side_effect=[reached, outcome]):
                with self.assertRaisesRegex(AssertionError, "^broken canary"):
                    check_canary(mode, Path("/nonexistent/protected"), "canary-native")
        # And a real trap after arming, against a good control, is the one way to "enforcing".
        trapped = subprocess.CompletedProcess(["app"], -signal.SIGILL, "", "canary: canary-native armed\n")
        with mock.patch.object(HERE, "REPORTS", Path(scratch.name)), mock.patch.object(HERE, "_controls", {}), \
                mock.patch.object(HERE, "image", return_value=(baseline, Path("/nonexistent/app"))), \
                mock.patch.object(HERE, "execute", side_effect=[reached, trapped]):
            self.assertEqual(check_canary(mode, Path("/nonexistent/protected"), "canary-native"), "enforcing")

    def test_recorded_claim_reflects_marks_and_return_signing(self):
        """`exercise` records the claim only after the marks and, under -H:CFI=HW, return signing are
        checked, and the claim reflects both. Simulated: no image is built."""
        hw = modes.Mode(name="synthetic-hw", platforms=(TARGET,), native_image=("-H:CFI=HW",), cflags=(), ldflags=(),
                        rustflags=(), status="advisory", claim="enforcing", issue=None, marks="pac-ret+bti")
        unmarked = modes.Mode(name="synthetic-marks", platforms=(TARGET,), native_image=("-H:CFI=NONE",), cflags=(),
                              ldflags=(), rustflags=(), status="advisory", claim="enforcing", issue=None,
                              marks="cet=shstk+ibt")
        smoke = subprocess.CompletedProcess(["app", "smoke"], 0, "smoke=42\n", "")
        scratch = tempfile.TemporaryDirectory()
        self.addCleanup(scratch.cleanup)
        for mode, marks, signed, expected, signing_checked in (
                (hw, True, True, "enforcing", True),
                (hw, True, False, "compatible", True),   # returns not signed: the canaries prove nothing
                (hw, False, True, "none", True),         # objects not built for the mode
                (unmarked, False, None, "none", False),
                (unmarked, True, None, "enforcing", False)):
            with self.subTest(mode=mode.name, marks=marks, signed=signed), \
                    mock.patch.object(HERE, "REPORTS", Path(scratch.name)), \
                    mock.patch.object(HERE, "run_shapes", return_value=True), \
                    mock.patch.object(HERE, "execute", return_value=smoke), \
                    mock.patch.object(HERE, "canaries_for", return_value=["canary-native"]), \
                    mock.patch.object(HERE, "check_canary", return_value="enforcing"), \
                    mock.patch.object(HERE, "fixture_objects", return_value=[]), \
                    mock.patch.object(HERE, "check_marks", return_value=marks), \
                    mock.patch.object(HERE, "check_return_signing", return_value=signed) as signing:
                claim, verdicts = exercise(mode, Path("/nonexistent/app"))
                self.assertEqual(verdicts, {"canary-native": "enforcing"})
                self.assertEqual(claim, expected)
                self.assertEqual(json.loads((Path(scratch.name) / mode.name / "results.json").read_text())["claim"],
                                 expected)
                self.assertEqual(signing.called, signing_checked)

    def test_pac_requires_cpu_support(self):
        without = "processor\t: 0\nFeatures\t: fp asimd evtstrm aes pmull sha1 sha2 crc32 atomics\n"
        with_pac = "processor\t: 0\nFeatures\t: fp asimd atomics paca pacg\n"
        with self.assertRaisesRegex(AssertionError, PAC_MISSING):
            require_pac(without, "aarch64")
        with self.assertRaisesRegex(AssertionError, PAC_MISSING):
            require_pac("", "aarch64")
        with self.assertRaisesRegex(AssertionError, PAC_MISSING):
            require_pac("Features\t: pacg\n", "arm64")  # generic authentication alone is not enough
        self.assertTrue(require_pac(with_pac, "aarch64"))
        self.assertFalse(require_pac(without, "x86_64"))

    def test_return_signing_detection(self):
        self.assertTrue(signs_returns(["paciasp", "stp x29, x30, [sp, #-0x10]!", "bl <f>", "autiasp", "ret"]))
        self.assertTrue(signs_returns(["pacibsp", "bl <f>", "retab"]))
        self.assertFalse(signs_returns(["stp x29, x30, [sp, #-0x10]!", "bl <f>", "ret"]))
        self.assertFalse(signs_returns(["paciasp", "bl <f>", "ret"]))

    def test_cfi_hw_traps_both_canaries(self):
        mode, app = pac_image("cfi-hw")
        claim, verdicts = exercise(mode, app)
        if mode.status == "required":
            self.assertEqual(verdicts, {"canary-native": "enforcing", "canary-java": "enforcing"})
            self.assertEqual(claim, "enforcing")

    def test_cfi_hw_code_signs_returns(self):
        mode, app = pac_image("cfi-hw")
        check_return_signing(mode, app)

    def test_cfi_hw_bti(self):
        mode, app = pac_image("cfi-hw-bti")
        exercise(mode, app)  # return signing included

    def test_shadow_call_stack(self):
        mode, app = image("shadow-call-stack")
        exercise(mode, app)

    def test_software_modes_forward_edge_canary(self):
        """Advisory: hardware IBT is not enabled for the image today (no CET property note on the
        executable), so this records the outcome rather than claiming enforcement."""
        for name in SOFTWARE_MODES:
            with self.subTest(mode=name):
                mode, app = image(name)
                verdict = check_canary(mode, app, "canary-forward")
                found = json.loads((evidence(mode) / "results.json").read_text())["canaries"]["canary-forward"]
                if verdict == "not enforcing":
                    # Required on amd64 (an expected-failure row's own obligations included); recorded
                    # for the advisory aarch64 rows.
                    enforce(mode, bool(found["reason"]), "a software mode whose forward-edge canary did not "
                            "trap must say why", status="required" if mode.status == "expected-failure" else None)
                if name == "cfi-sw":
                    for canary in ("canary-native", "canary-java"):
                        check_canary(mode, app, canary)

    def test_kcfi(self):
        mode, app = image("kcfi")
        self.assertIn("-fsanitize-cfi-icall-experimental-normalize-integers", mode.cflags)
        self.assertIn("-Zsanitizer-cfi-normalize-integers", mode.rustflags)
        claim, verdicts = exercise(mode, app)
        findings = kcfi_findings(mode, app)
        self.assertEqual(set(findings) - {"hardening_reduce"}, set(KCFI_CALLERS) - {"canary-forward"})
        if verdicts["canary-forward"] == "enforcing":
            register, _, _ = kcfi_call_site(WORK / mode.name / "canary.o", "canary_forward_edge")
            self.assertIsNotNone(register, "the forward canary trapped without a kcfi check at its call site")

    def test_safe_stack(self):
        mode, app = image("safe-stack")
        exercise(mode, app)

    def test_evidence_for_every_mode_built_here(self):
        for mode in modes.for_host():
            with self.subTest(mode=mode.name):
                try:
                    _, app = (pac_image if mode.name.startswith("cfi-hw") else image)(mode.name)
                except unittest.SkipTest:
                    continue  # an advisory mode whose image did not build is recorded as such
                report = evidence(mode)
                for name in ("commands.txt", "notes.txt", "bindings.disassembly.txt", "truffle.disassembly.txt",
                             "impl.o.disassembly.txt", "canary.o.disassembly.txt", "results.json"):
                    self.assertTrue((report / name).is_file() and (report / name).stat().st_size, f"{name} for {mode.name}")
                self.assertIn("HardeningApi", (report / "bindings.disassembly.txt").read_text())
                self.assertIn("HardeningApiTruffle", (report / "truffle.disassembly.txt").read_text())


if __name__ == "__main__": main(sys.modules[__name__], "hardening-integration")
