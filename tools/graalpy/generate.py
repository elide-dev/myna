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
    subprocess.run([options.myna, "generate", options.out / "graalpy.seam", "--out", options.out / "bindings"], check=True)
    print(f"Generated {len(entries)} builtin upcalls")


if __name__ == "__main__":
    main()
