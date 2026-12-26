# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Run the same MDC1 fixtures through JVM FFM, Native Image and runtime-compiled Truffle."""
import os
from pathlib import Path
import shutil
import struct
import subprocess
import sys

HERE = Path(__file__).resolve().parent / "sites"
sys.path.insert(0, str(HERE.parent.parent))
from support import BINARY, ROOT, TARGET, compile_native, native_image, run
from truffle_integration import truffle_jars, TRUFFLE_JAR
import records

WORK = ROOT / "build/dyncall-sites"
ABI = {"x86_64-unknown-linux-gnu": 0, "aarch64-unknown-linux-gnu": 1, "aarch64-apple-darwin": 2}[TARGET]
CODES = "vbBhHiIlLpfd"


def bits(value, code="d"):
    return int.from_bytes(struct.pack("<" + code, value), "little")


def cases():
    # Locations are declared independently of the classifier. Stack offsets are byte offsets.
    gp_count = 6 if ABI == 0 else 8

    def stack(*offsets):
        return [(3, i) for i in offsets]

    def gp(count):
        return [(0, i) for i in range(min(count, gp_count))] + stack(*range(0, (count - gp_count) * 8, 8))

    f0, f1 = (1, 0), (1, 1)
    yield "inc", "l", "l", [41], 42, 0, gp(1)
    yield "dec", "l", "l", [43], 42, 0, gp(1)
    yield "mixed", "d", "bBhHiIdf", [255, 255, 65534, 65535, 4294967293, 4294967295,
                                       bits(1.25), bits(2.5, "f")], bits(3.75), 0, gp(6) + [f0, f1]
    yield "single", "f", "f", [bits(0.5, "f")], bits(-0.5, "f"), 0, [f0]
    yield "echo", "p", "p", [0], 0, 0, gp(1)
    yield "nothing", "v", "", [], 0, 0, []
    offsets = [(16, 24, 32, 40), (0, 8, 16, 24), (0, 1, 2, 4)][ABI]
    yield "packed", "l", "l"*8 + "bBhi", [*range(1, 9), 255, 255, 65534, 4294967293], 285, 8, gp(8) + stack(*offsets)
    yield "wide", "l", "l"*18, list(range(1, 19)), 171, 32, gp(18)
    tail = stack(0, 8, 16) if ABI == 2 else [(0, 0), f1, (0, 1)]
    yield "variadic", "d", "d:ldi", [bits(1.25), 2, bits(3.5), 4], bits(10.75), 8 if ABI == 2 else 0, [f0] + tail
    yield "spill", "l", "l"*9, list(range(1, 10)), 45, 8, gp(9)
    yield "asdouble", "d", "l", [7], bits(7.5), 0, gp(1)
    yield "varword", "l", "l:l", [1, 8], 9, 8 if ABI == 2 else 0, gp(1) + stack(0) if ABI == 2 else gp(2)
    # Outer sum 282 plus the nested result (-3 from the packed stack, plus 42).
    outer = [0, 0, *range(3, 9), 255, 255, 65534, 4294967293]
    yield "reenter", "l", "pp" + "l"*6 + "bBhi", outer, 321, 8, gp(8) + stack(*offsets)
    yield "fixed_double", "d", "d", [bits(1.25)], bits(2.25), 0, [f0]
    yield "empty_tail", "d", "d:", [bits(1.25)], bits(3.25), 0, [f0]
    yield "dispatch", "l", "pl", [0, 0], 0, 0, gp(2)
    yield "conformance", "l", "pp", [0, 0], 42, 0, gp(2)


def descriptors():
    rows, requests = [], []
    pairs = ROOT / "crates/myna-dyncall/tests/named-double.tsv"
    by_abi = {int(index): {"fixed_double": fixed, "empty_tail": empty}
              for index, fixed, empty in (line.split("\t") for line in pairs.read_text().splitlines())}
    named_double = by_abi[ABI]
    for name, result, signature, args, expected, k, locations in cases():
        fixed = signature.index(":") if ":" in signature else 255
        header = b"MDC\x01" + bytes([ABI, k, 0, 0, fixed, len(args), CODES.index(result), 0])
        moves = b"".join(bytes([CODES.index(t), bank, index, 0]) for t, (bank, index)
                         in zip(signature.replace(":", ""), locations, strict=True))
        encoded = (header + moves).hex()
        if name in named_double and encoded != named_double[name]:
            raise AssertionError(f"{name} disagrees with {pairs}")
        rows.append([name, encoded, str(expected), *map(str, args)])
        requests.append(" ".join([result, signature or "void", *map(str, args)]))
    # Compare the independent descriptors with the Rust encoder and its reference frames.
    output = subprocess.check_output(
        ["cargo", "run", "--quiet", "--locked", "-p", "myna-dyncall", "--example", "frames", "--",
         ("sysv", "aapcs", "apple")[ABI]], cwd=ROOT, input="\n".join(requests) + "\n", text=True)
    for line, row in zip(output.splitlines(), rows, strict=True):
        descriptor, *frame = line.split()
        if descriptor != row[1]:
            raise AssertionError(f"{row[0]} descriptor mismatch: {descriptor} vs {row[1]}")
        row.extend(frame)
    path = WORK / "cases"
    path.write_text("".join(" ".join(row) + "\n" for row in rows))
    return path


def main():
    # Keep javac and the JVM on the same pinned distribution as native-image.
    os.environ["PATH"] = str(Path(os.environ["GRAALVM_HOME"]) / "bin") + os.pathsep + os.environ["PATH"]
    shutil.rmtree(WORK, ignore_errors=True)
    WORK.mkdir(parents=True)
    generated = WORK / "generated"
    run(BINARY, "generate", HERE / "sites.seam", "--out", generated, "--target", TARGET)
    callbacks = WORK / "callbacks"
    run(BINARY, "generate", HERE / "callbacks.seam", "--out", callbacks, "--target", TARGET)
    other_target = "aarch64-apple-darwin" if ABI == 0 else "x86_64-unknown-linux-gnu"
    other = WORK / "other.seam"
    other.write_text((HERE / "sites.seam").read_text().replace("DynCall", "Other").replace("truffle_cells=true truffle_coercion=strict", ""))
    run(BINARY, "generate", other, "--out", WORK / "other", "--target", other_target)
    specs = descriptors()
    records.generate(ABI,WORK)
    library = WORK / ("libtargets.dylib" if sys.platform == "darwin" else "libtargets.so")
    objects = []
    for source in (HERE / "targets.c", generated / "DynCall-helpers.c", WORK / "records.c", WORK / "references.c"):
        obj=WORK / (source.stem + ".o")
        run("cc", "-std=c11", "-Wall", "-Werror", "-O2", "-fPIC", "-c", source, "-o", obj)
        objects.append(obj)
    run("cc", "-dynamiclib" if sys.platform == "darwin" else "-shared", *objects, "-pthread", "-o", library)
    jars = truffle_jars()
    modules = [jars[name] for name in ("truffle-api", "truffle-runtime", "truffle-compiler", "polyglot",
                                       "collections", "nativeimage", "word", "jniutils", "nativebridge")]
    classes = WORK / "classes"
    compile_native(classes, generated, generated / "DynCall.java", WORK / "other/Other.java",
                   callbacks / "HandlersFFM.java", callbacks / "HandlersForeignFeature.java",
                   ROOT / "benchmarks/upcalls/dyncall/Dispatch.java",
                   HERE / "Sites.java", HERE / "Records.java", HERE / "Reentry.java", HERE / "Conformance.java", classpath=[TRUFFLE_JAR,*modules])
    cp = os.pathsep.join(map(str, [classes, TRUFFLE_JAR,*modules]))
    print(run("java", "--enable-native-access=ALL-UNNAMED", "-cp", cp, "fixture.Sites", specs, library).stdout, flush=True)
    app = WORK / "sites"
    build = native_image("-O2", "--macro:truffle-svm", "--enable-native-access=ALL-UNNAMED",
                         "--features=fixture.HandlersForeignFeature,fixture.Conformance$Registration",
                         "--initialize-at-build-time=fixture.Conformance,fixture.Sites$CallRoot,fixture.Sites$RecordRoot,fixture.Sites$GuestRoot,fixture.Reentry$Literal",
                         "--module-path", os.pathsep.join(map(str, modules)),
                         "-H:+UnlockExperimentalVMOptions", "-H:+PrintRuntimeCompileMethods",
                         "-H:ForeignUpcallSlots=2", "-H:-DeleteLocalSymbols", "-H:-StripDebugInfo",
                         *(f"-H:NativeLinkerOption={obj}" for obj in objects), "-H:-UnlockExperimentalVMOptions",
                         "-cp",os.pathsep.join(map(str,[classes,TRUFFLE_JAR])), "fixture.Sites", "-o", app,
                         timeout=600 if sys.platform == "darwin" else 300)
    (WORK / "build.log").write_text(build.stdout + build.stderr)
    for method in ("DynCall$DynCallNode.execute", "DynCall$DynCallNode.executeGuest", "DynCall$RecordCallNode.execute", "DynCall$RecordPlan.call", "DynCall$Plan.call", "DynCall.invoke", "DynCall.invokeWords"):
        if f"fixture.{method}%%R(" not in build.stdout:
            raise AssertionError(f"{method} unavailable to runtime compilation")
    print(run(app, specs).stdout, flush=True)


if __name__ == "__main__":
    main()
