# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Differential test of maximal Native Image call sites against typed C calls."""
import argparse
import os
from pathlib import Path
import platform
import random
import struct
import subprocess

HERE = Path(__file__).resolve().parent
WORK = HERE.parents[1] / "build/dyncall"
TYPES = {"i": "int32_t", "l": "int64_t", "f": "float", "d": "double"}
GP = {"apple": 8, "aapcs": 8, "sysv": 6, "win": 4}


def cases(count):
    # Each colon separates the named parameters from the promoted variadic tail.
    for mask in range(16):
        yield "".join("d" if mask >> i & 1 else "l" for i in range(4))
    yield from ("", "i", "d:dld", "ld:lddl", "l:dddddddddl", "l" * 8 + "iifil",
                "d" * 8 + "ffdf", "l" * 12, "l" * 36, "d" * 36, "lfdi" * 9)
    rng = random.Random(264)
    for _ in range(count):
        fixed = "".join(rng.choices("ilfd", k=rng.randint(1, 20)))
        if rng.randrange(2):
            # va_start requires the final named parameter to survive default promotions.
            fixed = fixed[:-1] + ("d" if fixed[-1] == "f" else fixed[-1])
            fixed += ":" + "".join(rng.choices("ild", k=rng.randint(1, 15)))
        yield fixed


def frame(abi, signature):
    gp, fp, stack, mask = [], [], bytearray(), 0
    fixed, _, tail = signature.partition(":")
    for i, kind in enumerate(fixed + tail):
        floating = kind in "fd"
        value = i + 1.25 if floating else -101 - i
        raw = struct.pack("<" + {"i": "i", "l": "q", "f": "f", "d": "d"}[kind], value)
        bits = int.from_bytes(raw, "little", signed=not floating)
        unnamed = i >= len(fixed)
        if abi == "win" and i < 4:
            # This deliberately tests the proposed positional mask. A variadic
            # function may also require a copy of a named FP value in a GP register.
            mask |= int(floating and not unnamed) << i
            gp.append(bits)
            continue
        elif abi != "win" and not (abi == "apple" and unnamed):
            bank = fp if floating else gp
            if len(bank) < (8 if floating else GP[abi]):
                bank.append(bits)
                continue
        size = len(raw) if abi == "apple" and not unnamed else 8
        stack.extend(bytes(-len(stack) % size))
        stack.extend(raw.ljust(size, b"\0"))
    stack.extend(bytes(-len(stack) % 8))
    words = [v for v, in struct.iter_unpack("<q", stack)]
    k = next(k for k in (0, 8, 32) if len(words) <= k)
    return mask, k, gp + [0] * (GP[abi] - len(gp)) + fp + [0] * ((0 if abi == "win" else 8) - len(fp)) + words + [0] * (k - len(words))


def callee(index, sig, floating):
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
        value = i + 1.25 if t in "fd" else -101 - i
        values.append(f"({TYPES[t]}){value}")
        body.append(f"if (a{i} != {value}) return -{i+1};")
    body.append("return 42.75;" if floating else "return INT64_C(4294967337);")
    name = f"target{index}"
    ret = "double" if floating else "int64_t"
    return (f"static {ret} {name}({params}) {{ {' '.join(body)} }}",
            f"case {index}: return (uintptr_t)&{name};",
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
    rows, frames = [], []
    for sig in cases(count):
        mask, k, words = frame(abi, sig)
        for floating in (False, True):
            index = len(rows)
            rows.append(callee(index, sig, floating))
            for leaf in range(2 if not k else 1):
                key = ((mask * 33 + k) * 2 + floating) * 2 + leaf
                frames.append(" ".join(map(str, [index, key, sig or "void", *words])))
    funcs, addresses, refs = ("\n".join(group) for group in zip(*rows))
    if abi == "win":
        addresses += "\ncase -1: return (uintptr_t)&probe_duplicate; case -2: return (uintptr_t)&probe_copy;"
    (out / "targets.c").write_text(f"""#include <stdint.h>
#include <stdarg.h>
extern int64_t probe_duplicate(double, ...), probe_copy(double, ...);
{funcs}
uintptr_t probe_address(int i) {{ switch (i) {{ {addresses} default: return 0; }} }}
double probe_expected(int i) {{ switch (i) {{ {refs} default: return 0; }} }}
""")
    (out / "frames").write_text("\n".join(frames) + "\n")
    sites = [site(abi, m, k, f, leaf) for m in range(16 if abi == "win" else 1)
             for k in (0, 8, 32) for f in (0, 1) for leaf in range(2 if not k else 1)]
    interfaces, calls = ("\n".join(group) for group in zip(*sites))
    if abi == "win":
        mask, k, words = frame(abi, "d:dld")
        key = (mask * 33 + k) * 4
        frames.append(" ".join(map(str, [-1, key, "registers", *words])))
        (out / "frames").write_text("\n".join(frames) + "\n")
    (out / "Probe.java").write_text((HERE / "Probe.java.in").read_text().replace("/*interfaces*/", interfaces).replace("/*calls*/", calls))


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
    win = abi == "win"
    obj = WORK / ("targets.obj" if win else "targets.o")
    if win:
        run("ml64", "/nologo", "/c", HERE / "registers.asm")
        run("cl", "/nologo", "/c", "targets.c")
    else:
        run(os.environ.get("CC", "cc"), "-fPIC", "-Werror", "-c", "targets.c", "-o", obj)
    run(home / "bin/javac", "Probe.java")
    run(home / ("bin/native-image.cmd" if win else "bin/native-image"), "-Ob",
        *(["--static", "--libc=musl", "-H:CCompilerPath=/usr/bin/musl-gcc"] if args.musl else []),
        "-H:+UnlockExperimentalVMOptions", f"-H:NativeLinkerOption={obj}",
        *([f"-H:NativeLinkerOption={WORK / 'registers.obj'}"] if win else []), "-H:-UnlockExperimentalVMOptions",
        "-cp", ".", "Probe", "-o", "probe")
    run(WORK / ("probe.exe" if win else "probe"))


if __name__ == "__main__":
    main()
