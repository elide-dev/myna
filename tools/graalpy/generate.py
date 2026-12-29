# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Generate typed Native Image upcalls from GraalPy's compiled builtin registry."""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

PACKAGE = "com.oracle.graal.python.builtins.modules.cext"
REGISTRY = PACKAGE + ".PythonCextBuiltinRegistry"
METADATA = "META-INF/native-image/com.oracle.graal.python.capi/reachability-metadata.json"
TYPES = {"jlong": "i64", "jint": "i32", "jbyte": "i8", "jdouble": "f64", "void": "void"}


CARRIERS = {"jlong": "J", "jint": "I", "jbyte": "B", "jdouble": "D", "void": "V"}


def builtins(jar, classpath):
    with zipfile.ZipFile(jar) as archive:
        entries = json.loads(archive.read(METADATA))["foreign"]["directUpcalls"]
    sdk = Path(os.environ["GRAALVM_HOME"]) / "bin"
    with tempfile.TemporaryDirectory() as classes:
        subprocess.run([sdk / "javac", "-cp", classpath, "-d", classes,
                        Path(__file__).with_name("RegistryProbe.java")], check=True)
        listing = subprocess.check_output([sdk / "java", "-cp", classes + os.pathsep + classpath,
                                           PACKAGE + ".RegistryProbe"], text=True)
    return match_registry(entries, listing)


def match_registry(entries, listing):
    rows = listing.splitlines()
    if not rows or len(rows) > len(entries):
        raise ValueError("invalid GraalPy builtin count")
    result, names = [], set()
    for index, row in enumerate(rows):
        ident, name, owner, method, descriptor = row.split()
        if ident != str(index) or name in names or not re.fullmatch(r"[a-zA-Z_][a-zA-Z_0-9]*", name):
            raise ValueError(f"invalid GraalPy builtin ID or name {row}")
        names.add(name)
        entry = entries[index]
        if any(t not in TYPES or t == "void" for t in entry["parameterTypes"]) or entry["returnType"] not in TYPES:
            raise ValueError(f"unsupported carrier for builtin {name}")
        params = "".join(CARRIERS[t] for t in entry["parameterTypes"])
        signature = f"({params})" + CARRIERS[entry["returnType"]]
        if (not owner.startswith(PACKAGE + ".") or (owner, method, descriptor) !=
                (entry["class"], entry["method"], signature)):
            raise ValueError(f"builtin {row} disagrees with {entry}")
        result.append((name, entry))
    return result


def emit(entries, target, out):
    seam = [f"module graalpy target={target} java_package={PACKAGE} java_class=MynaCApi"]
    table = ['#include "seam.h"', 'int64_t myna_capi_address(int32_t id) {', '    switch (id) {']
    for i, (name, entry) in enumerate(entries):
        symbol = f"myna_capi_{name}"
        method = entry["class"] + "." + entry["method"]
        seam.append(f"export builtin{i} symbol={symbol} return={TYPES[entry['returnType']]} "
                    f"java={method} isolate=attach error=abort")
        for j, kind in enumerate(entry["parameterTypes"]):
            seam.append(f"  param a{j} type={TYPES[kind]}")
        seam.append("end")
        table.append(f"    case {i}: return (int64_t)(uintptr_t)&{symbol};")
    table.extend(["    default: return 0;", "    }", "}"])
    out.mkdir(parents=True, exist_ok=True)
    (out / "graalpy.seam").write_text("\n".join(seam) + "\n")
    (out / "capi-table.c").write_text("\n".join(table) + "\n")


def downcalls(listing, out):
    types = {"J": "long", "I": "int", "D": "double", "F": "float", "V": "void"}
    sites, owners, twins = {}, {}, []
    for row in listing.splitlines():
        owner, index, name, descriptor = row.split()
        static = index == "-1"
        if not re.fullmatch(r"\([JIFD]*\)[JIFDV]", descriptor) or (static and not descriptor.startswith("(J")):
            raise ValueError("unexpected downcall descriptor " + descriptor)
        params = descriptor[1:-2]
        result = types[descriptor[-1]]
        args = params[1:] if static else params
        key = args + "_" + descriptor[-1]
        sites[key] = f"    @InvokeCFunctionPointer {result} invoke({', '.join(f'{types[t]} a{i}' for i, t in enumerate(args))});"
        methods = owners.setdefault(owner, [])
        if not static and int(index) != len(methods):
            raise ValueError("unexpected library symbol index")
        address = "a0" if static else f'lookup({index}, "{name}")'
        declaration = ", ".join(f"{types[t]} a{i}" for i, t in enumerate(params))
        forwarded = ", ".join(f"a{i}" for i in range(int(static), len(params)))
        call = f"((GraalPyCalls.Site{key}) WordFactory.pointer(address)).invoke({forwarded});"
        affinity = ""
        if static:
            # Keep lambdas out of SVM substitution classes. Re-enter the primitive bridge
            # on GraalPy's platform twin just as the original .19 invoker does.
            actual = ", ".join(f"a{i}" for i in range(len(params)))
            operation = f"ExternalFunctionInvoker.{name}({actual})"
            if result == "void":
                operation = "{ " + operation + "; return null; }"
            ret = "" if result == "void" else "return "
            twins.append(f"""
  static {result} twin_{name}(PythonContext context, {declaration}) throws Throwable {{
    {ret}context.callOnNativeThread(() -> {operation});
  }}""")
            affinity = f"""
    if (Thread.currentThread().isVirtual() && PythonContext.get(null).hasNativeThreadAffinity()) {{
      {ret}GraalPyCalls.twin_{name}(PythonContext.get(null), {actual});{'' if ret else ' return;'}
    }}"""
        methods.append(f"""
  @Substitute
  @TruffleBoundary(allowInlining = true, transferToInterpreterOnException = false)
  {'public static ' if static else ''}{result} {name}({declaration}){' throws Throwable' if static else ''} {{{affinity}
    long address = {address};
    if (address == 0) throw new IllegalStateException("Null GraalPy function pointer");
    {'' if result == 'void' else 'return '}{call}
  }}""")
    if not sites:
        raise ValueError("no GraalPy downcalls")
    lines = ["""package dev.elide.myna.graalpy;

import com.oracle.graal.python.builtins.objects.cext.capi.ExternalFunctionInvoker;
import com.oracle.graal.python.runtime.PythonContext;
import com.oracle.svm.core.annotate.Alias;
import com.oracle.svm.core.annotate.Substitute;
import com.oracle.svm.core.annotate.TargetClass;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import org.graalvm.nativeimage.c.function.CFunctionPointer;
import org.graalvm.nativeimage.c.function.InvokeCFunctionPointer;
import org.graalvm.word.WordFactory;

final class GraalPyCalls {"""]
    for key, site in sites.items():
        lines.extend([f"  interface Site{key} extends CFunctionPointer {{", site, "  }"])
    lines.extend(twins)
    lines.append("}")
    for owner, methods in owners.items():
        lines.extend(["", f'@TargetClass(className = "com.oracle.graal.python.{owner}")',
                      f"final class Target_{owner.split('.')[-1]} {{"])
        if owner.startswith("runtime."):
            lines.append("  @Alias private native long lookup(int index, String name);")
        lines.extend(methods)
        lines.append("}")
    (out / "GraalPyCalls.java").write_text("\n".join(lines) + "\n")
    print(f"Generated {sum(map(len, owners.values()))} downcalls across {len(sites)} transition signatures")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("jar", type=Path)
    parser.add_argument("--classpath", required=True)
    parser.add_argument("--target", required=True)
    parser.add_argument("--out", required=True, type=Path)
    parser.add_argument("--myna", default="myna")
    options = parser.parse_args()
    entries = builtins(options.jar, options.classpath)
    emit(entries, options.target, options.out)
    sdk = Path(os.environ["GRAALVM_HOME"]) / "bin"
    listing = subprocess.check_output([sdk / "java", Path(__file__).with_name("DowncallProbe.java"),
                                       options.jar], text=True)
    downcalls(listing, options.out)
    subprocess.run([options.myna, "generate", options.out / "graalpy.seam", "--out", options.out / "bindings"], check=True)
    print(f"Generated {len(entries)} builtin upcalls")


if __name__ == "__main__":
    main()
