# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Extract named ARM64 and AMD64 scalar adapter call sites without rebuilding or remeasuring."""
import argparse
import hashlib
import json
from pathlib import Path
import re


def digest(path):
    checksum = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            checksum.update(block)
    return checksum.hexdigest()


def functions(path, prefixes):
    blocks = {}
    symbols = set()
    current = None
    format_seen = False
    with path.open() as stream:
        for line in stream:
            line = line.rstrip("\n")
            if "file format " in line:
                file_format = line.partition("file format ")[2].strip()
                if file_format != expected_format:
                    raise RuntimeError("Unsupported objdump format: " + file_format)
                format_seen = True
            header = re.fullmatch(r"([0-9a-f]+) <(.+)>:", line)
            if header:
                symbol = header[2]
                symbols.add(symbol)
                current = symbol if any(symbol.removeprefix("_").startswith(prefix.removeprefix("_"))
                                        for prefix in prefixes) else None
                if current is not None:
                    blocks[current] = [line]
            elif current is not None:
                blocks[current].append(line)
    if not format_seen:
        raise RuntimeError("Missing objdump file format")
    return blocks, symbols


def instructions(lines):
    result = []
    for line in lines:
        instruction = decoder.match(line)
        if instruction and "<unknown>" not in instruction[1]:
            result.append(instruction[1].split(comment, 1)[0].strip())
    return result


def normalized(symbol, lines):
    result = []
    for instruction in instructions(lines):
        def target(match):
            name = match[1]
            return "<SELF" + name[len(symbol):] + ">" if name.startswith(symbol) else "<" + name + ">"
        result.append(re.sub(r"\s+", " ", re.sub(r"0x[0-9a-f]+ <([^>]+)>", target, instruction)))
    return result


parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("directory", type=Path)
parser.add_argument("output", type=Path)
args = parser.parse_args()
work = args.directory.resolve()
root = work.parent.parent
build = json.loads((work / "build.json").read_text())
formats = {"aarch64-apple-darwin": "mach-o arm64", "aarch64-unknown-linux-gnu": "elf64-littleaarch64",
           "x86_64-unknown-linux-gnu": "elf64-x86-64"}
expected_format = formats.get(build["target"])
if not expected_format:
    raise RuntimeError("Unsupported objdump target: " + build["target"])
amd64 = expected_format == "elf64-x86-64"
# LLVM prints one instruction word on ARM64 and a variable number of bytes on AMD64.
encoding = r"(?:[0-9a-f]{2}\s+){1,15}" if amd64 else r"[0-9a-f]{8}\s+"
decoder = re.compile(r"\s*[0-9a-f]+:\s+" + encoding + r"(.+)")
comment = "#" if amd64 else ";"
direct = re.compile(r"^(?:bl|callq?)\s+0x[0-9a-f]+ <([^>]+)>")
indirect = re.compile(r"^(?:blr\s|callq?\s+\*)")
nop = re.compile(r"^(?:data16\s+|cs\s+)*nop[lwq]?\b")
for name, expected in build["assembly"].items():
    if digest(root / name) != expected:
        raise RuntimeError("Assembly changed since build: " + name)
for name in ("native", "ffm-aot"):
    if digest(work / name) != build["binaries"][str((work / name).relative_to(root))]:
        raise RuntimeError("Executable changed since build: " + name)

selectors = {
    "native": {
        "generated-normal": "_Native$GeneratedNormal_run_",
        "manual-normal": "_Native$ManualNormal_run_",
        "generated-leaf": "_Native$GeneratedLeaf_run_",
        "manual-leaf": "_Native$ManualLeaf_run_",
        "manual-leaf-stub": "_Native_leaf_",
        "generated-static-jni": "_Native$GeneratedStaticJni_run_",
        "manual-static-jni": "_Native$ManualStaticJni_run_",
        "generated-jni-java-stub": "_GeneratedJNI_step_",
        "manual-jni-java-stub": "_ManualJNI_step_",
        "generated-jni-c-wrapper": "_Java_bench_GeneratedJNI_step__J",
        "manual-jni-c-wrapper": "_Java_bench_ManualJNI_step",
    },
    "ffm-aot": {
        "generated-ffm": "_Jvm$GeneratedFfm_run_",
        "manual-ffm": "_Jvm$ManualFfm_run_",
        "generated-library-ffm": "_Jvm$GeneratedLibraryFfm_run_",
        "manual-library-ffm": "_Jvm$ManualLibraryFfm_run_",
        "generated-critical-ffm": "_Jvm$GeneratedCriticalFfm_run_",
        "manual-bound-critical-ffm": "_Jvm$ManualBoundCriticalFfm_run_",
        "manual-bound-ffm": "_Jvm$ManualBoundFfm_run_",
        "generated-typed-critical-ffm": "_Jvm$GeneratedTypedCriticalFfm_run_",
        "generated-static-critical-ffm": "_Jvm$GeneratedStaticCriticalFfm_run_",
        "generated-loader-critical-ffm": "_Jvm$GeneratedLoaderCriticalFfm_run_",
        "manual-instance-critical-ffm": "_Jvm$ManualInstanceCriticalFfm_run_",
        "manual-instance-library-ffm": "_Jvm$ManualInstanceLibraryFfm_run_",
        "manual-unbound-critical-ffm": "_Jvm$ManualUnboundCriticalFfm_run_",
    },
}
# Older scalar-recurrence-v3 builds predate the constant loader handle.
has_loader_handle = "generated-loader-critical-ffm" in build["cases"]["ffm-aot"]
if not has_loader_handle:
    del selectors["ffm-aot"]["generated-loader-critical-ffm"]
selection = {}
normalized_code = {}
assembly = []
absence = {}
for mode, cases in selectors.items():
    blocks, symbols = functions(work / f"{mode}.asm", cases.values())
    for case, prefix in cases.items():
        matches = [symbol for symbol in blocks if symbol.removeprefix("_").startswith(prefix.removeprefix("_"))]
        if len(matches) != 1:
            raise RuntimeError(f"Expected one symbol for {mode}/{case}: {matches}")
        symbol = matches[0]
        lines = blocks[symbol]
        code = instructions(lines)
        if not code:
            raise RuntimeError(f"No decoded instructions for {mode}/{case}")
        key = f"{mode}/{case}"
        normalized_code[key] = normalized(symbol, lines)
        selection[key] = {
            "symbol": symbol,
            "instructions_including_nops": len(code),
            "nops": sum(bool(nop.match(line)) for line in code),
            "direct_call_targets": sorted(set(match[1] for line in code
                if (match := direct.match(line)))),
            "indirect_call_sites_including_cold_paths": sum(bool(indirect.match(line)) for line in code),
            "normalized_sha256": hashlib.sha256("\n".join(normalized_code[key]).encode()).hexdigest(),
        }
        assembly.extend([f"; {key}", *lines, ""])
    if mode == "native":
        for prefix in ("_Generated_leaf_", "_Generated$leaf_Leaf_invoke_"):
            absence[prefix] = not any(symbol.removeprefix("_").startswith(prefix.removeprefix("_")) for symbol in symbols)
            if not absence[prefix]:
                raise RuntimeError("Generated leaf adapter unexpectedly retained: " + prefix)

pairs = {}
for title, left, right in (
        ("loader-handle", "ffm-aot/generated-static-critical-ffm", "ffm-aot/generated-loader-critical-ffm"),
        ("normal-direct", "native/generated-normal", "native/manual-normal"),
        ("jni-c-wrappers", "native/generated-jni-c-wrapper", "native/manual-jni-c-wrapper")):
    if title == "loader-handle" and not has_loader_handle:
        continue
    equal = normalized_code[left] == normalized_code[right]
    pairs[title] = {"left": left, "right": right, "equal_after_target_normalization": equal}
    # RIP-relative displacements and alignment may differ even for equivalent AMD64 loops.
    # Preserve the literal operands and report differences for review on that target.
    if not equal and not amd64:
        raise RuntimeError("Previously equivalent scalar instruction sequence changed: " + title)

asm_path = args.output.with_suffix(".asm")
asm_path.parent.mkdir(parents=True, exist_ok=True)
asm_path.write_text("\n".join(assembly).rstrip() + "\n")
evidence = {
    "schema": 1,
    "target": build["target"],
    "build": build,
    "extractor_sha256": digest(Path(__file__)),
    "extraction_command": ["python3", str(Path(__file__).resolve()), str(work), str(args.output)],
    "selected_assembly_sha256": digest(asm_path),
    "selection": selection,
    "normalized_pairs": pairs,
    "absent_generated_leaf_stubs": absence,
    "limits": [
        "Static instruction counts include cold paths and alignment nops; they are not dynamic instruction counts.",
        "Target normalization removes disassembly addresses, preserves target symbol names, and makes self-relative labels explicit.",
        "See normalized_pairs for exact matches. AMD64 RIP-relative displacements and alignment are preserved.",
        "Leaf and critical loops retain safepoint checks between bounded loop chunks; lack of a normal transition is not lack of GC cooperation.",
        "Allocation calls on cold error paths do not establish steady-state allocation; use per-sample allocation counters.",
    ],
}
args.output.with_suffix(".json").write_text(json.dumps(evidence, indent=2) + "\n")
for key, value in selection.items():
    print(key, value["instructions_including_nops"], "instructions", value["nops"], "nops")
print(json.dumps(pairs))
