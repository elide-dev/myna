# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Exercise generated Windows sites with and without an empty variadic tail."""
import os
from pathlib import Path
import shutil
import subprocess
import sys

HERE = Path(__file__).resolve().parent / "windows"
ROOT = HERE.parents[2]
WORK = ROOT / "build/dyncall-windows"
JDK = Path(os.environ["GRAALVM_HOME"]) / "bin"
FIXTURE = ROOT / "crates/myna-dyncall/tests/named-double.tsv"


def run(*args):
    subprocess.run(args, cwd=WORK, check=True)


def main():
    shutil.rmtree(WORK, ignore_errors=True)
    WORK.mkdir(parents=True)
    source = ROOT / "src/main/java"
    # Standalone benchmark and Windows jobs do not use elide install.
    cp = []
    if (source / "dev/elide/myna/package-info.java").exists():
        sys.path.insert(0, str(ROOT / "tests"))
        from support import jspecify_jar
        cp = ["-cp", jspecify_jar()]
    run(JDK / "javac", *cp, "-d", "compiler", *sorted(source.rglob("*.java")))
    (WORK / "windows.seam").write_text(
        "module dc target=x86_64-pc-windows-msvc java_package=fixture java_class=DynCall kind=dyncall\n"
        "stack_words 0\nend\n")
    run(JDK / "java", "-cp", "compiler", "dev.elide.myna.cli.Main", "generate",
        "windows.seam", "--out", "generated")
    run(JDK / "javac", "-d", "classes", "generated/DynCall.java", HERE / "NamedDouble.java")
    run("cl", "/nologo", "/LD", "/O2", HERE / "named.c", "/link", "/EXPORT:dc_fixed", "/EXPORT:dc_variadic")
    run(JDK / "java", "--enable-native-access=ALL-UNNAMED", "-cp", "classes",
        "fixture.NamedDouble", FIXTURE, WORK / "named.dll")
    run(JDK / "native-image.cmd", "-Ob", "-H:+UnlockExperimentalVMOptions",
        f"-H:NativeLinkerOption={WORK / 'named.obj'}", "-H:-UnlockExperimentalVMOptions",
        "-cp", "classes", "fixture.NamedDouble", "-o", "named-double")
    run(WORK / "named-double.exe", FIXTURE)


if __name__ == "__main__":
    main()
