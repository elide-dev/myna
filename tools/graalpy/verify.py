# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Compile and exercise the GraalPy adapter on HotSpot and in a Native Image."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import sys
import subprocess

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
VERSION = json.loads((ROOT / "tools/graalvm.json").read_text())["version"]
WORK = ROOT / "build/graalpy"
SDK = Path(os.environ["GRAALVM_HOME"]) / "bin"
MYNA = Path(os.environ.get("MYNA_BIN", ROOT / "build/dist/myna")).resolve()


def run(*command):
    subprocess.run(command, cwd=WORK, check=True)


def main():
    import platform
    parser = argparse.ArgumentParser()
    parser.add_argument("--reference", action="store_true", help="build the FFM engine without Myna upcalls")
    parser.add_argument("--jvm-only", action="store_true")
    parser.add_argument("--bolt", action="store_true", help="retain Linux ELF symbols and relocations for perf2bolt")
    parser.add_argument("--profile", action="store_true", help="optimized Linux FFM control for perf record")
    options = parser.parse_args()
    if options.profile and (not options.reference or options.jvm_only or options.bolt or platform.system() != "Linux"):
        parser.error("--profile requires --reference on Linux, without --bolt or --jvm-only")
    if options.bolt and (platform.system() != "Linux" or options.jvm_only):
        parser.error("--bolt requires a Linux Native Image build")
    target = {("Darwin", "arm64"): "aarch64-apple-darwin", ("Linux", "aarch64"): "aarch64-unknown-linux-gnu",
              ("Linux", "x86_64"): "x86_64-unknown-linux-gnu"}[platform.system(), platform.machine()]
    WORK.mkdir(exist_ok=True, parents=True)
    shutil.copyfile(HERE / "pom.xml", WORK / "pom.xml")
    run("mvn", "-B", "-ntp", f"-Dgraal={VERSION}", "dependency:build-classpath", "-Dmdep.outputFile=classpath")
    jars = [Path(p) for p in (WORK / "classpath").read_text().strip().split(os.pathsep) if p.endswith(".jar")]
    language, = [jar for jar in jars if jar.name == f"python-language-{VERSION}.jar"]
    print(language, hashlib.sha256(language.read_bytes()).hexdigest(), flush=True)
    cp = os.pathsep.join(map(str, jars))
    objects = []
    sources = [HERE / "Smoke.java"]
    if options.reference:
        sources.append(HERE / "reference/Backend.java")
    else:
        run(sys.executable, HERE / "generate.py", language, "--classpath", cp, "--myna", MYNA, "--target", target, "--out", WORK)
        for src in ("capi-table.c", "bindings/seam-attach.c"):
            obj = WORK / Path(src).with_suffix(".o").name
            run(os.environ["CC"], "-std=c11", "-O2", "-Wall", "-Werror", "-Ibindings", "-c", src, "-o", obj)
            objects.append(f"-H:NativeLinkerOption={obj}")
        sources.extend(["bindings/MynaCApi.java", "bindings/MynaCApiDirectives.java",
                        "GraalPyCalls.java", HERE / "StaticBuiltins.java", HERE / "Backend.java"])
    binary = "reference" if options.reference else "engine"
    if options.bolt:
        binary += "-bolt"
        objects.extend(["-H:-StripDebugInfo", "-H:-DeleteLocalSymbols", "-H:NativeLinkerOption=-Wl,--emit-relocs"])
    if options.profile:
        binary += "-profile"
        objects.extend(["-H:-StripDebugInfo", "-H:-DeleteLocalSymbols"])
    classes = WORK / (binary + "-classes")
    if classes.exists():
        shutil.rmtree(classes)
    run(SDK / "javac", "-cp", cp, "-d", classes, *sources)
    cp = str(classes) + os.pathsep + cp
    entry = "dev.elide.myna.graalpy.Smoke"
    run(SDK / "java", "--enable-native-access=ALL-UNNAMED", "-cp", cp, entry)
    run(SDK / "java", "--enable-native-access=ALL-UNNAMED", "-cp", cp, entry, "--measure")
    if platform.system() == "Linux":
        run(SDK / "java", "--enable-native-access=ALL-UNNAMED", "-cp", cp, entry, "--isolated-contexts")
    if options.jvm_only:
        return
    flags = ["-O3" if options.profile else "-Ob", "-H:+AddAllCharsets", "-J-Xmx16g",
             "-J--enable-native-access=ALL-UNNAMED", "--enable-native-access=ALL-UNNAMED",
             "-H:+UnlockExperimentalVMOptions", *objects, "-H:-UnlockExperimentalVMOptions"]
    run(SDK / "native-image", *flags, "-cp", cp, entry, "-o", binary)
    run(WORK / binary)
    run(WORK / binary, "--measure")
    run(WORK / binary, "-Dpolyglot.python.CompressionModulesBackend=native",
        "-Dpolyglot.python.PosixModuleBackend=native", HERE / "native_libraries.py")
    if platform.system() == "Linux":
        run(WORK / binary, "--isolated-contexts")
    if options.profile:
        from measure import digest
        metadata = {"graalvm": VERSION, "flags": flags, "binary_sha256": digest(WORK / binary),
                    "classes_sha256": {str(p.relative_to(classes)): digest(p) for p in classes.rglob("*.class")},
                    "jars_sha256": {jar.name: digest(jar) for jar in jars},
                    "source_sha256": {p.name: digest(p) for p in [*sources, HERE / "verify.py", HERE / "pom.xml"]}}
        (WORK / (binary + ".json")).write_text(json.dumps(metadata, indent=2) + "\n")


if __name__ == "__main__":
    main()
