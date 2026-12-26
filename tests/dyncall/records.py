# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Generate mixed C aggregate calls independently from the Rust MDA1 encoder."""
import random
import struct
import subprocess

FIELDS = dict(i="Q", d="d", q="e", A="QQ", B="Qd", C="dQ", D="dd",
              E="fff", F="dddd", G="BQ", H="QQQQQQQQ", I="ee")
HEADER = """
#include <errno.h>
#include <stdarg.h>
#include <string.h>
#include <stdint.h>
typedef uint64_t i;
typedef double d;
typedef long double q;
typedef struct { i v[2]; } A;
typedef struct { i x; d y; } B;
typedef struct { d x; i y; } C;
typedef struct { d v[2]; } D;
typedef struct { float v[3]; } E;
typedef struct { d v[4]; } F;
#pragma pack(push,1)
typedef struct { uint8_t x; i y; } G;
#pragma pack(pop)
typedef struct { i v[8]; } H;
typedef struct { q v[2]; } I;
"""


def value(t, field, pos):
    return 1 if t == "e" else 11 * pos + field + 1


def argument(abi, kind, pos):
    parts = []
    for field, t in enumerate(FIELDS[kind]):
        if t == "e":  # long double 1.0 in x87, IEEE binary128 or IEEE binary64.
            parts.append((bytes.fromhex("0000000000000080ff3f000000000000"),
                          bytes(14) + b"\xff\x3f", struct.pack("<d", 1), struct.pack("<d", 1))[abi])
        else:
            parts.append(struct.pack("<" + t, value(t, field, pos)))
    return b"".join(parts)


def fields(kind, pos):
    for field, t in enumerate(FIELDS[kind]):
        suffix = "" if kind.islower() else ((".x", ".y")[field] if kind in "BCG" else f".v[{field}]")
        yield suffix, str(value(t, field, pos))


def literal(kind, pos):
    content = ",".join(v for _, v in fields(kind, pos))
    if kind.islower():
        return content
    return f"({kind}){{{content}}}" if kind in "BCG" else f"({kind}){{{{{content}}}}}"


def generate(abi, work, count=1024):
    rng = random.Random(264)
    # Up to eight argument objects. At most three 64-byte objects or 32 stack words.
    cases = ["AAdi", "ii", "AA", "BCqE", "GDG", "HH", "Iq", "qq", "EFF", "DFE", "q" + "i"*10 + "q"]
    cases.extend(["Ad:ABd", "Ai:ii", "Hd:qEH", "Fi:EFd", "Gi:i", "EAd:GHq", "Bi:"])
    for _ in range(count):
        sig = "".join(rng.choices(list(FIELDS), k=rng.randint(2, 8)))
        if sum(max(8, len(argument(abi, kind, 0))) for kind in sig[1:]) <= 200:
            cases.append(sig)
            if rng.randrange(2):
                # Keep the last named argument a scalar suitable for va_start.
                at = rng.randint(1, len(sig)-1)
                cases.append(sig[:at]+rng.choice("id")+":"+sig[at:])
    plans = subprocess.check_output(
        ["cargo", "run", "--quiet", "--locked", "-p", "myna-dyncall", "--example", "records", "--", str(abi)],
        input="\n".join(cases) + "\n", text=True)
    c, addresses, rows = [HEADER], [], []
    refs, reference_names = [HEADER], []
    for index, (case, line) in enumerate(zip(cases, plans.splitlines(), strict=True)):
        plan, indirect = line.split()
        fixed, separator, tail = case[1:].partition(":")
        result, args = case[0], fixed + tail
        params = ", ".join(f"{t} a{j}" for j, t in enumerate(fixed))
        read = []
        if separator:
            params += ", ..."
            read.append(f"va_list ap; va_start(ap,a{len(fixed)-1});")
            for j, kind in enumerate(tail, start=len(fixed)):
                read.append(f"{kind} a{j}=va_arg(ap,{kind});")
            read.append("va_end(ap);")
        checks = " && ".join(f"a{j}{suffix} == {val}" for j, t in enumerate(args)
                             for suffix, val in fields(t, j))
        function = f"dc_record{index}"
        c.append(f"{result} {function}({params}) {{ {' '.join(read)} errno = ({checks}) ? 42 : 1; "
                 f"return {literal(result, 10)}; }}")
        # A separately compiled caller supplies an independent typed C reference.
        # Explicit casts keep variadic arguments at exactly the declared C widths.
        values = ", ".join((f"({t})" if t.islower() else "") + literal(t, j) for j, t in enumerate(args))
        refs.append(f"extern {result} {function}({params});")
        refs.append(f"static int ref{index}(void *out) {{ {result} value = {function}({values}); "
                    "int status=errno; memcpy(out,&value,sizeof(value)); return status; }")
        reference_names.append(f"ref{index}")
        addresses.append(f"(uintptr_t)&{function}")
        words = []
        for j, (t, indirect_arg) in enumerate(zip(args, indirect, strict=True)):
            data = argument(abi, t, j)
            if indirect_arg == "1":
                words.append("@" + data.hex())
            else:
                words.extend(str(int.from_bytes(data[n:n+8], "little")) for n in range(0, len(data), 8))
        rows.append(" ".join([case, plan, argument(abi, result, 10).hex(), *words]))
    c.append("uintptr_t dc_record_address(int n) { static const uintptr_t table[] = {")
    c.append(",\n".join(addresses))
    c.append("}; return table[n]; }")
    refs.append("int dc_record_reference(int n, void *out) { static int (*const table[])(void *) = {")
    refs.append(",\n".join(reference_names))
    refs.append("}; return table[n](out); }")
    (work / "references.c").write_text("\n".join(refs) + "\n")
    (work / "records.c").write_text("\n".join(c) + "\n")
    (work / "records").write_text("\n".join(rows) + "\n")
