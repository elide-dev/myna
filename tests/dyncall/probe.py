# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Differential test of Rust scalar plans and Native Image call sites against typed C."""
import argparse
import os
from pathlib import Path
import platform
import random
import struct
import subprocess
import sys

import records

HERE = Path(__file__).resolve().parent
WORK = HERE.parents[1] / "build/dyncall"
TYPES = {"b": "int8_t", "B": "uint8_t", "h": "int16_t", "H": "uint16_t",
         "i": "int32_t", "I": "uint32_t", "l": "int64_t", "L": "uint64_t", "f": "float", "d": "double"}
FORMATS = {"l": "q", "L": "Q"}
GP = {"apple": 8, "aapcs": 8, "sysv": 6, "win": 4}


def cases(count):
    # Each colon separates the named parameters from the promoted variadic tail.
    for mask in range(16):
        yield "".join("d" if mask >> i & 1 else "l" for i in range(4))
    yield from ("", "i", "d:dld", "ld:lddl", "l:dddddddddl", "l" * 8 + "iifil",
                "d" * 8 + "ffdf", "bBhHiIlL", "l" * 8 + "bHbHi:dl", "l" * 8 + "bBHhl",
                "l" * 12, "l" * 36, "d" * 36, "lfdi" * 9)
    # Every exact-word arity through eight spills on AArch64, plus the first
    # wide-frame fallback. The mask corpus already includes four words.
    for n in range(1, 18):
        if n not in (4, 12):
            yield "l" * n
    rng = random.Random(264)
    for _ in range(count):
        fixed = "".join(rng.choices("bBhHiIlLffd", k=rng.randint(1, 20)))
        if rng.randrange(2):
            # va_start requires the final named parameter to survive default promotions.
            fixed = fixed[:-1] + (fixed[-1] if fixed[-1] in "iIlLd" else "d")
            fixed += ":" + "".join(rng.choices("ild", k=rng.randint(1, 15)))
        yield fixed


def argument(i, kind):
    if kind in "fd":
        return i + 1.25
    if kind.isupper():
        return (1 << (8 * struct.calcsize("<" + FORMATS.get(kind, kind)))) - 1 - i
    return -1 - i


def plans(abi, signatures, out):
    inputs = []
    for sig in signatures:
        bits = []
        for i, kind in enumerate(sig.replace(":", "")):
            raw = struct.pack("<" + FORMATS.get(kind, kind), argument(i, kind))
            bits.append(str(int.from_bytes(raw, "little")))
        for ret in ("l", "d"):
            inputs.append(" ".join([ret, sig or "void", *bits]))
    (out / "inputs").write_text("\n".join(inputs) + "\n")
    result = subprocess.run(["cargo", "run", "--locked", "--quiet", "-p", "myna-dyncall", "--example", "frames", "--", abi],
                            cwd=HERE.parents[1], input="\n".join(inputs) + "\n", check=True, text=True, stdout=subprocess.PIPE)
    for line in result.stdout.splitlines():
        descriptor, *words = line.split()
        plan = bytes.fromhex(descriptor)
        if plan[:4] != b"MDC\x01" or len(plan) != 12 + plan[9] * 4 or plan[10] not in (7, 11):
            raise ValueError(f"bad descriptor {descriptor}")
        yield plan, words


def windows_adapter(index, sig, ret, mask, k):
    # This C fixture knows each destination's variadic prototype. Its compiler
    # supplies the extra positional register copies required by Windows.
    params = [f"{'double' if mask >> i & 1 else 'int64_t'} v{i}" for i in range(4 + k)]
    body, args = [], []
    for i, t in enumerate(sig.replace(":", "")):
        body.append(f"{TYPES[t]} a{i}; memcpy(&a{i}, &v{i}, sizeof(a{i}));")
        args.append(f"a{i}")
    return (f"static {ret} adapter{index}({', '.join(params)}) {{ {' '.join(body)} "
            f"return target{index}({', '.join(args)}); }}")


def callee(index, sig, floating, mask, duplicate, k):
    fixed, _, tail = sig.partition(":")
    args = [f"{TYPES[t]} a{i}" for i, t in enumerate(fixed)]
    params = ", ".join(args + (["..."] if tail else [])) or "void"
    body, values = [], []
    if tail:
        body.append(f"va_list ap; va_start(ap, a{len(fixed)-1});")
        for i, t in enumerate(tail, len(fixed)):
            body.append(f"{TYPES[t]} a{i} = va_arg(ap, {TYPES[t]});")
        body.append("va_end(ap);")
    for i, t in enumerate(fixed + tail):
        value = argument(i, t)
        if t == "L":
            value = f"UINT64_C({value})"
        values.append(f"({TYPES[t]}){value}")
        body.append(f"if (a{i} != {value}) return -{i+1};")
    body.append(f"errno = {index+1};")
    body.append("return 42.75;" if floating else "return INT64_C(4294967337);")
    name = f"target{index}"
    ret = "double" if floating else "int64_t"
    definition = f"static {ret} {name}({params}) {{ {' '.join(body)} }}"
    if duplicate:
        definition += "\n" + windows_adapter(index, sig, ret, mask, k)
    entry = f"adapter{index}" if duplicate else name
    return (definition,
            f"case {index}: return (uintptr_t)&{entry};",
            f"case {index}: return (double){name}({', '.join(values)});")


def site(abi, mask, k, floating, leaf):
    types = (["double" if mask >> i & 1 else "long" for i in range(4)] if abi == "win"
             else ["long"] * GP[abi] + ["double"] * 8) + ["long"] * k
    key = ((mask * 33 + k) * 2 + floating) * 2 + leaf
    annotation = "(transition=CFunction.Transition.NO_TRANSITION)" if leaf else ""
    params = ", ".join(f"{t} a{i}" for i, t in enumerate(types))
    values = ", ".join(f"Double.longBitsToDouble(a[{i}])" if t == "double" else f"a[{i}]" for i, t in enumerate(types))
    return (f"interface F{key} extends CFunctionPointer {{ @InvokeCFunctionPointer{annotation} "
            f"{'double' if floating else 'long'} call({params}); }}",
            f"case {key}: return ((F{key}) WordFactory.pointer(address)).call({values});")


def generate(abi, count, out):
    rows, frames, descriptors = [], [], []
    signatures = list(cases(count))
    register_probe = None
    for index, (sig, (plan, words)) in enumerate(zip(
            (s for s in signatures for _ in range(2)), plans(abi, signatures, out), strict=True)):
        k, mask, duplicate = plan[5:8]
        floating = plan[10] == 11
        if floating != bool(index % 2):
            raise ValueError("result class changed")
        descriptors.append(f"{'d' if floating else 'l'} {sig} {plan.hex()}")
        rows.append(callee(index, sig, floating, mask, duplicate, k))
        for leaf in range(2 if not k else 1):
            key = ((mask * 33 + k) * 2 + floating) * 2 + leaf
            frames.append(" ".join(map(str, [index, key, sig or "void", *words])))
            if abi == "win" and sig == "d:dld" and not floating and not leaf:
                register_probe = " ".join(map(str, [-1, key, "registers", *words]))
    funcs, addresses, refs = ("\n".join(group) for group in zip(*rows))
    if abi == "win":
        if register_probe is None:
            raise ValueError("missing variadic register probe")
        frames.append(register_probe)
        addresses += "\ncase -1: return (uintptr_t)&probe_duplicate; case -2: return (uintptr_t)&probe_copy;"
        funcs += """
extern int64_t probe_duplicate(double, ...);
static int64_t probe_copy(double first, double second, int64_t third, double fourth) {
    return probe_duplicate(first, second, third, fourth);
}
"""
    (out / "targets.c").write_text(f"""#include <stdint.h>
#include <stdarg.h>
#include <errno.h>
#include <string.h>
{funcs}
uintptr_t probe_address(int i) {{ switch (i) {{ {addresses} default: return 0; }} }}
double probe_expected(int i) {{ switch (i) {{ {refs} default: return 0; }} }}
""")
    (out / "descriptors").write_text("\n".join(descriptors) + "\n")
    (out / "frames").write_text("\n".join(frames) + "\n")
    sites = [site(abi, m, k, f, leaf) for m in range(16 if abi == "win" else 1)
             for k in (0, 8, 32) for f in (0, 1) for leaf in range(2 if not k else 1)]
    interfaces, calls = ("\n".join(group) for group in zip(*sites))
    java = (HERE / "Probe.java.in").read_text().replace("/*interfaces*/", interfaces).replace("/*calls*/", calls)
    # On POSIX, also exercise a second module that has no C companion or K=0 sites.
    sparse = """
      var word = fixture.Sparse.Scalar.I64;
      var sparse = fixture.Sparse.Plan.decode(fixture.Sparse.Plan.encode(word, word, word, word, word));
      if (sparse.callCaptured(target(0), cell.address(), true, new long[]{-1,-2,-3,-4},
              new long[sparse.scratchWords()]) != 4294967337L || cell.get(ValueLayout.JAVA_INT, 0) != 1)
        throw new AssertionError("helper-free K=8 capture");
    """
    (out / "Probe.java").write_text(java.replace("/*sparse*/", "" if abi == "win" else sparse))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--count", type=int, default=1024)
    parser.add_argument("--musl", action="store_true")
    args = parser.parse_args()
    abi = {("Darwin", "arm64"): "apple", ("Linux", "x86_64"): "sysv",
           ("Linux", "aarch64"): "aapcs", ("Windows", "AMD64"): "win"}[platform.system(), platform.machine()]
    home = Path(os.environ["GRAALVM_HOME"])
    WORK.mkdir(parents=True, exist_ok=True)
    generate(abi, args.count, WORK)
    def run(*cmd):
        subprocess.run(cmd, cwd=WORK, check=True)
    # Compile the actual generated Java and C helper code on all five hosts.
    sys.path.insert(0, str(HERE.parent))
    from support import jspecify_jar
    source = HERE.parents[1] / "src/main/java"
    run(home / "bin/javac", "-cp", jspecify_jar(), "-d", "compiler", *sorted(source.rglob("*.java")))
    target = {"apple": "aarch64-apple-darwin", "aapcs": "aarch64-unknown-linux-gnu",
              "sysv": "x86_64-unknown-linux-musl" if args.musl else "x86_64-unknown-linux-gnu",
              "win": "x86_64-pc-windows-msvc"}[abi]
    (WORK / "records.seam").write_text((HERE / "sites/sites.seam").read_text().replace("truffle_cells=true truffle_coercion=strict", ""))
    run(home / "bin/java", "-cp", "compiler", "dev.elide.myna.cli.Main", "generate",
        "records.seam", "--target", target, "--out", "generated")
    capture = "" if abi == "win" else " capture=errno"
    (WORK / "sparse.seam").write_text(
        f"module sparse kind=dyncall target={target} java_package=fixture java_class=Sparse abi=1{capture}\nstack_words 8\nend\n")
    run(home / "bin/java", "-cp", "compiler", "dev.elide.myna.cli.Main", "generate",
        "sparse.seam", "--out", "sparse")
    records.generate(("sysv", "aapcs", "apple", "win").index(abi), WORK, args.count)
    helpers = ["records.c", "references.c", "generated/DynCall-helpers.c"]
    win = abi == "win"
    obj = WORK / ("targets.obj" if win else "targets.o")
    if win:
        run("ml64", "/nologo", "/c", HERE / "registers.asm")
        run("cl", "/nologo", "/c", "targets.c")
        run("cl", "/nologo", "/c", "/std:c11", "/O2", *helpers)
    else:
        run(os.environ.get("CC", "cc"), "-fPIC", "-Werror", "-c", "targets.c", "-o", obj)
        run(os.environ.get("CC", "cc"), "-std=c11", "-O2", "-fPIC", "-Werror", "-c", *helpers)
    os.environ["PATH"] = str(home / "bin") + os.pathsep + os.environ["PATH"]
    run(sys.executable, HERE.parents[1] / "scripts/compile-native-bindings.py",
        "--out", ".", "--generated", "generated", "--generated", "sparse",
        "Probe.java", HERE / "Encoder.java", HERE / "sites/Records.java", HERE / "fuzz/DescriptorFuzz.java")
    run(home / "bin/java", "--enable-native-access=ALL-UNNAMED", "-cp", ".", "Encoder")
    helper_objects = [(WORK / Path(name).stem).with_suffix(obj.suffix) for name in helpers]
    run(home / ("bin/native-image.cmd" if win else "bin/native-image"), "-Ob",
        *(["--static", "--libc=musl", "-H:CCompilerPath=/usr/bin/musl-gcc"] if args.musl else []),
        "-H:+UnlockExperimentalVMOptions", f"-H:NativeLinkerOption={obj}",
        *(f"-H:NativeLinkerOption={path}" for path in helper_objects),
        *([f"-H:NativeLinkerOption={WORK / 'registers.obj'}"] if win else []), "-H:-UnlockExperimentalVMOptions",
        "-cp", ".", "Probe", "-o", "probe")
    run(WORK / ("probe.exe" if win else "probe"))


if __name__ == "__main__":
    main()
