# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Exercise Windows scalar error capture, record adapters and variadic argument duplication."""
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
sys.path.insert(0, str(ROOT / "tests"))
from support import jspecify_jar


def run(*args):
    subprocess.run(args, cwd=WORK, check=True)


def main():
    shutil.rmtree(WORK, ignore_errors=True)
    WORK.mkdir(parents=True)
    source = ROOT / "src/main/java"
    # The Windows runner compiles the generator directly without elide install.
    run(JDK / "javac", "-cp", jspecify_jar(), "-d", "compiler", *sorted(source.rglob("*.java")))
    # The static companion and the dynamic sites share the same Windows error channels.
    capture = ROOT / "tests/capture"
    run(JDK / "java", "-cp", "compiler", "dev.elide.myna.cli.Main", "generate",
        capture / "windows.seam", "--out", "capture")
    run("cl", "/nologo", "/MD", "/O2", "/std:c11", "/Icapture", "capture/seam-capture.c",
        capture / "windows.c", "Ws2_32.lib", "/Fe:capture-probe.exe")
    run(WORK / "capture-probe.exe")
    modules = {"DynCall": ("last_error", "0 8 32"), "ErrnoCall": ("errno", "0"),
               "SocketCall": ("wsa", "0")}
    for name, (channel, sizes) in modules.items():
        (WORK / "windows.seam").write_text(
            f"module dc target=x86_64-pc-windows-msvc java_package=fixture java_class={name} "
            f"kind=dyncall capture={channel}\nstack_words {sizes}\nhelpers struct16 long_double\nend\n")
        run(JDK / "java", "-cp", "compiler", "dev.elide.myna.cli.Main", "generate",
            "windows.seam", "--out", name)
    run(JDK / "javac", "-cp", JDK.parent / "lib/svm/svm-shared.jar", "-d", "classes",
        *(f"{name}/{name}.java" for name in modules), HERE / "NamedDouble.java")
    run("ml64", "/nologo", "/c", HERE.parent / "registers.asm")
    run("cl", "/nologo", "/c", "/MD", "/O2", "/std:c11",
        *(f"{name}/{name}-helpers.c" for name in modules))
    run("cl", "/nologo", "/LD", "/MD", "/O2", "/std:c11", HERE / "named.c", "registers.obj", "/link", "/EXPORT:dc_fixed", "/EXPORT:dc_variadic")
    run(JDK / "java", "--enable-native-access=ALL-UNNAMED", "-cp", "classes",
        "fixture.NamedDouble", FIXTURE, WORK / "named.dll")
    run(JDK / "native-image.cmd", "-Ob", "-H:+UnlockExperimentalVMOptions",
        f"-H:NativeLinkerOption={WORK / 'named.obj'}", f"-H:NativeLinkerOption={WORK / 'registers.obj'}",
        *(f"-H:NativeLinkerOption={WORK / name}-helpers.obj" for name in modules),
        "-H:-UnlockExperimentalVMOptions",
        "-cp", "classes", "fixture.NamedDouble", "-o", "named-double")
    run(WORK / "named-double.exe", FIXTURE)


if __name__ == "__main__":
    main()
