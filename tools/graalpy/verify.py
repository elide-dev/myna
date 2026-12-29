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


def affinity_sources():
    # Use the matching GraalPy host and tests without shipping them in the Myna runtime.
    revision = "493914c4c47b6f363ee61e043ef56a9396b06bc6"
    base = (f"https://raw.githubusercontent.com/elide-dev/graalpython/{revision}/"
            "graalpython/com.oracle.graal.python.test/src/com/oracle/graal/python/test/interop")
    for name, digest in {
        "TestElidePosixSupport.java": "80d162b6d3c3df5718abee003c54095238555534a25d6fdf5a65d378cbeca22b",
        "ElideNativeAffinity.java": "1c3b3e5bf75182c6c6761d661d329c616e9f7191cabe67cae41e6524a1e18344",
    }.items():
        path = WORK / name
        if not path.exists() or hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            run("curl", "--fail", "--silent", "--show-error", "--location", "--retry", "3",
                "--output", path, f"{base}/{name}")
        if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            raise RuntimeError(f"Unexpected GraalPy affinity fixture: {name}")
        yield path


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
    sources.extend(affinity_sources())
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
             "-H:+UnlockExperimentalVMOptions", "-H:+VMContinuations",
             "-H:+VMContinuationsWithRuntimeCompilation", *objects, "-H:-UnlockExperimentalVMOptions"]
    run(SDK / "native-image", *flags, "-cp", cp, entry, "-o", binary)
    run(WORK / binary)
    run(WORK / binary, "--measure")
    run(WORK / binary, "-Dpolyglot.python.CompressionModulesBackend=native",
        "-Dpolyglot.python.PosixModuleBackend=native", HERE / "native_libraries.py")
    if platform.system() == "Linux":
        run(WORK / binary, "--isolated-contexts")
        for mode in ("platform", "virtual", "cancel", "callback"):
            run(WORK / binary, "--affinity", mode)
    if options.profile:
        from measure import digest
        metadata = {"graalvm": VERSION, "flags": flags, "binary_sha256": digest(WORK / binary),
                    "classes_sha256": {str(p.relative_to(classes)): digest(p) for p in classes.rglob("*.class")},
                    "jars_sha256": {jar.name: digest(jar) for jar in jars},
                    "source_sha256": {p.name: digest(p) for p in [*sources, HERE / "verify.py", HERE / "pom.xml"]}}
        (WORK / (binary + ".json")).write_text(json.dumps(metadata, indent=2) + "\n")


if __name__ == "__main__":
    main()
