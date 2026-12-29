# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Build the Java API reference and example bindings with Elide Doclet."""
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

from zipfile import ZipFile

from reproducible_zip import normalize

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "build/docs"
EXAMPLES = ("examples/buffer.seam", "examples/views.seam", "examples/constants.seam",
            "examples/constants_ownership.seam", "examples/truffle.seam", "tests/formats/doc.seam",
            "tests/snapshots/hir.seam")


def compact_index(docs, version):
    """Route agents by package and retain the original page inventory."""
    model = json.loads((docs / "api.json").read_text())
    packages = model["packages"]
    types = [t for package in packages for t in package["types"]]
    declarations = len(types) + sum(len(t.get("members", [])) for t in types)
    links = {json.loads(line)["href"] for line in (docs / "contracts.ndjson").read_text().splitlines()}
    if not types or len(links) != declarations:
        raise ValueError(f"Expected {declarations} distinct declaration links, got {len(links)}")
    pages = {link.partition("#")[0] for link in links}
    for page in pages | {"index.html"}:
        for suffix in (".html", ".md"):
            if not (docs / page).with_suffix(suffix).is_file():
                raise ValueError(f"Missing reference page for {page}")
    lines = [f"# Myna {version} Java API", "",
             "Start with a package below. For a method, open its first letter in the "
             "[declaration index](index-all.md) and match the owner and parameter types.", "",
             "## Library packages", ""]
    examples = []
    for package in packages:
        name = package["name"]
        page = name.replace(".", "/") + "/index.md"
        if not (docs / page).is_file():
            raise ValueError(f"Missing package page for {name}")
        entry = f"- [{name}]({page})"
        if name.startswith("fixture.") or name == "dev.elide.myna.generated":
            examples.append(entry)
        else:
            lines.append(entry)
    if len(examples) != len(EXAMPLES):
        raise ValueError("Expected one generated package per example")
    lines.extend(["", "## Generated examples", "",
                  "These illustrate the code Myna generates for a seam. Each seam defines its own API.",
                  "", *examples, "", "## Other entry points", "",
                  "- [Every page](llms-pages.txt)", "- [All types](types.md)",
                  "- [Declaration contracts](contracts.ndjson)", "- [API model](api.json)",
                  "- [Complete reference](llms-full.txt)", ""])
    for file in ("index-all.md", "types.md", "llms.txt", "llms-full.txt"):
        if not (docs / file).stat().st_size:
            raise ValueError(f"Empty reference file: {file}")
    (docs / "llms.txt").rename(docs / "llms-pages.txt")
    (docs / "llms.txt").write_text("\n".join(lines), encoding="utf-8")
    print(f"{len(packages)} packages, {len(types)} types, {declarations} declarations")


def main():
    version = json.loads((ROOT / ".release-please-manifest.json").read_text())["."]
    elide = Path(subprocess.check_output(["mise", "which", "elide"], text=True).strip())
    java = Path(os.environ["GRAALVM_HOME"]) / "bin/java"
    generator = ROOT / ".dev/artifacts/jar/myna/myna.jar"
    sources = ROOT / "build/api-examples"
    if sources.exists():
        shutil.rmtree(sources)
    for example in EXAMPLES:
        subprocess.run([java, "-jar", generator, "generate", example,
                        "--out", sources / Path(example).stem], cwd=ROOT, check=True)
    # The generated buffer export delegates to this test implementation.
    support = ROOT / "build/api-support"
    support.mkdir(exist_ok=True)
    shutil.copy(ROOT / "tests/abi/BufferOps.java", support)
    subprocess.run([elide, "build", ":javadoc"], cwd=ROOT, check=True)
    with tempfile.TemporaryDirectory(dir=ROOT / "build") as tmp:
        docs = Path(tmp) / "docs"
        with ZipFile(ROOT / ".dev/artifacts/jar/javadoc/javadoc-javadoc.jar") as jar:
            jar.extractall(docs)
        compact_index(docs, version)
        shutil.copytree(elide.parent.parent / "lib/resources/doclet/licenses", docs / "licenses")
        for name in ("LICENSE", "LICENSE-APACHE", "LICENSE-MIT", "THIRD_PARTY.md"):
            shutil.copy(ROOT / name, docs)
            shutil.copy(ROOT / name, docs / "META-INF")
        archive = shutil.make_archive(str(Path(tmp) / "reference"), "zip", docs)
        destination = ROOT / f"build/dist/myna-{version}-javadoc.jar"
        destination.parent.mkdir(exist_ok=True)
        normalize(archive, destination)
        shutil.rmtree(docs / "META-INF")
        if OUTPUT.exists():
            shutil.rmtree(OUTPUT)
        docs.rename(OUTPUT)
        print(destination)


if __name__ == "__main__":
    main()
