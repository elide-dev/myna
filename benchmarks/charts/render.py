# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Render one release's Native Image cards and full results from retained measurements."""
import argparse
import hashlib
import json
from pathlib import Path
import sys

from evidence import DATA, HERE, HOSTS, REVISION, ROOT, SUITES, VERSION, read, validate

RENDERER = ROOT / "third-party/truffledata-cards"
sys.path.insert(0, str(RENDERER))
from cards import Card, Panel, Row, render

PLATFORMS = {"amd64": "Linux AMD64", "arm64": "macOS ARM64"}
# The first row and the last row of each panel form the comparison.
# Intermediate rows show alternative implementations, without changing the ratio.
GROUPS = [
    ("comparison", "ffm", "Critical FFM calls from Native Image",
     "One C leaf, two JDK controls. Every path resolves its address at runtime.",
     [("Runtime-bound handle", "ffm-aot", [
         ("Loader handle", "generated-loader-critical-ffm"),
         ("Lookup factory", "generated-critical-ffm"),
         ("JDK bound", "manual-bound-critical-ffm")]),
      ("Prebuilt unbound adapter", "ffm-aot", [
         ("Static binding", "generated-static-critical-ffm"),
         ("JDK unbound", "manual-unbound-critical-ffm")])],
     "Both upper comparisons reuse a bound handle. The lower JDK control passes an address to a prebuilt adapter."),
    ("upcalls", "callbacks", "Native callbacks into Java",
     "A C loop calls a registered Java reducer. Both adapters are available in Myna.",
     [("Calling thread", "", [("Receiver-bound", "bound-caller"), ("Generic FFM", "dynamic-caller")]),
      ("Native worker", "", [("Receiver-bound", "bound-worker"), ("Generic FFM", "dynamic-worker")])],
     "The default factory binds the receiver at registration. The generic adapter uses createGeneric. Registration is timed separately."),
    ("cells", "truffle", "Truffle calls into C",
     "Each group calls the same C function from compiled Truffle code through Myna or Truffle NFI.",
     [("Scalar leaf", "", [("Generated cell", "glue-leaf"), ("Typed cell", "typed-leaf"),
                           ("Interop", "interop-leaf"), ("FFM cell", "typed-ffm-leaf"),
                           ("Direct binding", "direct-leaf"), ("NFI · libffi", "nfi-leaf")]),
      ("ASCII string", "", [("Generated cell", "glue-text"), ("NFI · STRING", "nfi-text")])],
     "The scalar result feeds the next call. The string case includes conversion of an 11-byte argument."),
    ("floor", "identity", "The native leaf call floor",
     "Two Java loops call one identity function. Timings include the loop and callee.",
     [("Leaf · no transition", "svm", [("Myna", "identity-generated"),
                                       ("C pointer · 4×", "identity-indirect-unrolled4"),
                                       ("Handwritten", "identity-manual")])],
     "The handwritten Java path uses @CFunction(NO_TRANSITION). The separate C reference unrolls four calls per loop."),
    ("cells", "regions", "Two regions of one buffer",
     "Each call compares equal regions of the same slab. The typed cell passes two bounded ranges directly.",
     [("32 bytes per region", "", [("Typed ranges", "typed-ranges-32"), ("Two copies", "generic-ranges-32")]),
      ("256 bytes per region", "", [("Typed ranges", "typed-ranges-256"), ("Two pins", "generic-ranges-256")])],
     "The generic path borrows the two inputs independently. These timings include the native comparison."),
    ("comparison", "bindings", "Generated and handwritten bindings",
     "Each pair calls the same scalar function with the same transition policy. Each panel has its own scale.",
     [("Direct C · leaf", "native", [("Myna", "generated-leaf"), ("Handwritten", "manual-leaf")]),
      ("Direct C · normal transition", "native", [("Myna", "generated-normal"), ("Handwritten", "manual-normal")]),
      ("Static JNI", "native", [("Myna", "generated-static-jni"), ("Handwritten", "manual-static-jni")]),
      ("AOT FFM · normal transition", "ffm-aot", [("Myna", "generated-ffm"), ("JDK unbound", "manual-ffm")])],
     "Each result feeds the next call. Compare within a panel only. The direct leaf is sensitive to image layout on Linux."),
]


def chip(a, b):
    if a.iterations != b.iterations:
        raise ValueError("Cannot compare different workload sizes")
    if a.variable or b.variable:
        return "Variable timing", "neutral"
    if max(a.times) < min(b.times) and b.center / a.center >= 1.05:
        ratio = b.center / a.center
        return (f"{ratio:,.0f}× faster" if ratio >= 100 else f"{ratio:.2f}× faster"), "good"
    if max(b.times) < min(a.times) and a.center / b.center >= 1.05:
        return f"{a.center / b.center:.2f}× slower", "bad"
    return ("Ranges overlap" if max(a.times) >= min(b.times) and max(b.times) >= min(a.times)
            else "Within 5%"), "neutral"


def make_card(results, suite, slug, title, subtitle, pairs, note):
    panels = []
    for workload, mode, paths in pairs:
        for arch, platform in PLATFORMS.items():
            group = results[arch, suite]
            rows = []
            for label, case in paths:
                native = case == "identity-indirect-unrolled4"
                m = group["native" if native else mode, case]
                ours = not native and case != paths[-1][1]
                digits = 3 if m.center < 10 else 2
                rows.append(Row(label, m.center, min(m.times), max(m.times), ours, f"{m.center:,.{digits}f}"))
            first, last = paths[0][1], paths[-1][1]
            comparison = chip(group[mode, first], group[mode, last])
            panels.append(Panel(f"{workload}  ·  {platform}", "ns/call", rows, chip=comparison))
    return Card(slug, f"Myna {VERSION}  /  Native Image  /  {suite}", title, subtitle, panels,
                [note, "Ratios compare the first and last rows. Bars show the median of five process medians. Whiskers span all five."],
                columns=2, source=f"Threadripper PRO 9965WX  ·  Apple M5 Ultra  /  {REVISION[:10]}")


def highlights(cards, update):
    """Use the same comparisons and variability rules in the README and cards."""
    rows = [
        ("ffm", 0, "Loader handle", "Runtime-bound JDK handle", "critical-ffm-calls"),
        ("ffm", 1, "Static FFM leaf", "Prebuilt unbound JDK adapter", "critical-ffm-calls"),
        ("callbacks", 0, "Receiver-bound callback", "Myna generic callback", "native-callbacks-into-java"),
        ("truffle", 0, "Generated Truffle cell", "Truffle NFI leaf", "truffle-calls-into-c"),
        ("identity", 0, "Direct C leaf", "Handwritten no-transition leaf", "direct-c-calls"),
    ]
    lines = [f"**[Native Image results · {VERSION}](#performance)**", "",
             "| Myna path | Compared with | Linux AMD64 | macOS ARM64 |", "|---|---|---:|---:|"]
    for slug, index, name, reference, anchor in rows:
        panels = cards[slug].panels
        badges = [panels[index * 2 + i].chip[0] for i in range(2)]
        lines.append(f"| [{name}](#{anchor}) | {reference} | **{badges[0]}** | **{badges[1]}** |")
    readme = ROOT / "README.md"
    start, end = "<!-- native-highlights:start -->", "<!-- native-highlights:end -->"
    text = readme.read_text()
    if text.count(start) != 1 or text.count(end) != 1 or text.index(start) > text.index(end):
        raise ValueError("Expected a single README highlights section")
    new = text[:text.index(start)] + "\n".join([start, "", *lines, "", end]) + text[text.index(end) + len(end):]
    if update:
        readme.write_text(new)
    elif new != text:
        raise SystemExit("Regenerate the benchmark table with render.py --update-readme")


def build(out, update_readme):
    out.mkdir(exist_ok=True, parents=True)
    inputs = [HERE / name for name in ("render.py", "evidence.py", "requirements.in", "requirements.txt")]
    inputs += [RENDERER / "cards.py", *(RENDERER / "fonts").glob("*.woff2")]
    for arch in HOSTS:
        inputs.extend(DATA / f"{arch}-{name}" for name in ("callsite.json", "callsite.asm.gz", "ffm.asm.gz"))
    results = {}
    summary = [f"# Myna {VERSION} Native Image measurements", "",
               "Times include the loop and callee. Each result is the median of five process medians. The range spans those medians. "
               "Peak RSS is the median high-water mark of the full processes, including startup. "
               "Loop instructions cover the measuring thread in user space on Linux and the process on macOS. "
               "Heap is the maximum current-thread Java allocation per operation across all samples. A dash indicates an unavailable metric. Mac upcall process totals are in the raw samples. The full Linux callback run collected time and RSS only.", ""]
    for arch in HOSTS:
        for suite in SUITES:
            source, data = read(arch, suite)
            inputs.append(source)
            group = results[arch, suite] = validate(data, arch, suite)
            summary += [f"## {PLATFORMS[arch]} · {suite}", "",
                        "| Mode | Case | ns/op | Range | Instructions/op | Heap B/op | Peak RSS (MiB) |",
                        "|---|---|---:|---:|---:|---:|---:|"]
            for (mode, case), m in sorted(group.items()):
                counter = "—" if m.instructions is None else f"{m.instructions:,.2f}"
                heap = "—" if m.allocated is None else f"{m.allocated:.4g}"
                summary.append(f"| {mode} | {case} | {m.center:,.3f} | {min(m.times):,.3f}–{max(m.times):,.3f} "
                               f"| {counter} | {heap} | {m.rss:.2f} |")
            summary.append("")
    outputs = [out / "measurements.md"]
    outputs[0].write_text("\n".join(summary))
    cards = {spec[1]: make_card(results, *spec) for spec in GROUPS}
    highlights(cards, update_readme)
    for card in cards.values():
        for theme in ("light", "dark"):
            path = out / f"{card.slug}-{theme}.svg"
            path.write_text(render(card, theme))
            outputs.append(path)
    manifest = {str(p.relative_to(ROOT)): hashlib.sha256(p.read_bytes()).hexdigest() for p in inputs}
    for path in outputs:
        manifest[f"docs/charts/{path.name}"] = hashlib.sha256(path.read_bytes()).hexdigest()
    (out / "native.manifest.json").write_text(json.dumps(manifest, indent=2, sort_keys=True) + "\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=ROOT / "docs/charts")
    parser.add_argument("--update-readme", action="store_true")
    args = parser.parse_args()
    build(args.output, args.update_readme)
