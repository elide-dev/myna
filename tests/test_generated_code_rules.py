# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Tripwires for the generated-code hardening rules (docs/superpowers/specs/
2026-12-11-hardening-compatibility-design.md, "Rules for generated code").

Textual scans over every checked-in golden generated output. They are deliberately simple: a hit
means a generator change needs a hardening review, not that the code is proven unsafe, and a clean
scan proves nothing beyond the absence of these spellings."""
from pathlib import Path
import re
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
GOLDEN = ROOT / "tests/golden"

ASSEMBLY_SUFFIXES = {".s", ".S", ".sx", ".asm"}
# Inline or module-level assembly in C, Rust and LLVM IR, and naked functions.
ASSEMBLY = {
    "asm!": re.compile(r"(?<![\w])asm!"),
    "global_asm!": re.compile(r"global_asm!"),
    "naked_asm!": re.compile(r"naked_asm!"),
    "__asm__": re.compile(r"__asm__"),
    "__asm": re.compile(r"\b__asm\b"),
    "asm(": re.compile(r"\basm\s*(?:volatile\s*|goto\s*|inline\s*)*\("),
    "module asm": re.compile(r"\bmodule\s+asm\b"),
    "IR inline asm": re.compile(r"\basm\s+(?:(?:sideeffect|alignstack|inteldialect|unwind)\s+)*\""),
    "naked": re.compile(r"\bnaked\b"),
}
# Anything that switches a protection off for generated code, in C, Rust or LLVM IR.
OVERRIDES = {
    "#pragma cf/branch-protection": re.compile(r"#\s*pragma\b.*(?:cf|branch)[-_]protection"),
    "#pragma clang attribute": re.compile(r"#\s*pragma\s+clang\s+attribute\b"),
    "#pragma GCC optimize/target": re.compile(r"#\s*pragma\s+GCC\s+(?:push_options|optimize|target)\b"),
    "nocf_check": re.compile(r"nocf_check"),
    "no_sanitize": re.compile(r"no_sanitize"),
    "#![no_sanitize": re.compile(r"#!\[\s*no_sanitize"),
    "no_stack_protector": re.compile(r"no_stack_protector"),
    "disable_sanitizer_instrumentation": re.compile(r"disable_sanitizer_instrumentation"),
    "nosanitize_": re.compile(r"\bnosanitize_\w+"),
    '"sign-return-address"="none"': re.compile(r'"sign-return-address"\s*=\s*"none"'),
    '"branch-target-enforcement"="false"': re.compile(r'"branch-target-enforcement"\s*=\s*"false"'),
}
# Return-address rewriting, stack switching and non-local jumps (substrings: also sigsetjmp etc.).
CONTROL_FLOW = {name: re.compile(re.escape(name)) for name in (
    "setjmp", "longjmp", "sigaltstack", "makecontext", "swapcontext", "getcontext", "setcontext",
    "__builtin_return_address", "__builtin_frame_address", "catch_unwind",
    "llvm.returnaddress", "llvm.addressofreturnaddress", "llvm.frameaddress", "llvm.eh.sjlj")}

# FFM: handles and stubs come only from SVM's linker, and only reach symbols the lookup resolved.
FFM_FORBIDDEN = {
    "jdk.internal": re.compile(r"\bjdk\.internal\."),
    "sun.misc": re.compile(r"\bsun\.misc\."),
    "sun.invoke": re.compile(r"\bsun\.invoke\."),
    "IMPL_LOOKUP": re.compile(r"\bIMPL_LOOKUP\b"),
    "invokeWithArguments": re.compile(r"\binvokeWithArguments\("),
    "custom Linker": re.compile(r"\bimplements\s+(?:[\w.]+\s*,\s*)*(?:java\.lang\.foreign\.)?Linker\b"),
    "unexpected CGlobalDataFactory use": re.compile(r"\bCGlobalDataFactory\.(?!forSymbol\()\w+"),
    "word cast to a function pointer": re.compile(
        r"\(\s*[\w.$]+\s*\)\s*(?:org\.graalvm\.word\.)?(?:WordFactory|Word)\.(?:pointer|unsigned|signed)\("),
}
STUB_CALL = re.compile(r"\.\s*(downcallHandle|upcallStub)\s*\(")
SVM_STUB_CALL = re.compile(r"\bLinker\.nativeLinker\(\)\.(downcallHandle|upcallStub)\(")
INVOKE_EXACT = re.compile(r"([\w.$]+)\.invokeExact\(")
DOWNCALL_HANDLE = re.compile(r"^(?:[\w$]+\.)?[\w$]+_(?:Critical)?Downcall\.HANDLE$")
CALLEE = re.compile(r"MemorySegment\.ofAddress\((?:[\w$]+\.)?[\w$]+_Binding\.ADDRESS\)\s*[,)]|this\.[\w$]+_address\s*[,)]")
OF_ADDRESS = re.compile(r"MemorySegment\.ofAddress\(")
BOUND_CALLEE = re.compile(r"MemorySegment\.ofAddress\((?:[\w$]+\.)?[\w$]+_Binding\.ADDRESS\)")
ADDRESS_BINDING = re.compile(r"(?:\bstatic\s+final\s+long\s+ADDRESS|\bthis\.[\w$]+_address)\s*=(?!=)\s*(.*)")
FROM_LOOKUP = re.compile(r'^(?:SymbolLookup\.loaderLookup\(\)|lookup)\.find\("[^"]+"\)')
REGISTRATION = {"downcallHandle": "RuntimeForeignAccess.registerForDowncall(",
                "upcallStub": ("RuntimeForeignAccess.registerForUpcall(", "RuntimeForeignAccess.registerForDirectUpcall(")}


def files(root):
    return sorted(p for p in root.rglob("*") if p.is_file())


def lines(root):
    for path in files(root):
        for number, line in enumerate(path.read_text(errors="replace").splitlines(), 1):
            yield path, number, line


def scan(root, rules):
    return [f"{path.relative_to(root)}:{number}: {name}"
            for path, number, line in lines(root) for name, rule in rules.items() if rule.search(line)]


def scan_assembly(root):
    found = [f"{p.relative_to(root)}: assembly output" for p in files(root) if p.suffix in ASSEMBLY_SUFFIXES]
    return found + scan(root, ASSEMBLY)


def scan_overrides(root):
    return scan(root, OVERRIDES)


def scan_control_flow(root):
    return scan(root, CONTROL_FLOW)


# Checked empty borrows reserve zero-filled data for a non-null aligned pointer.
# Only this exact data declaration can bypass the symbol-only factory rule.
EMPTY_BORROW = re.compile(
    r"static final CGlobalData<org\.graalvm\.word\.Pointer> empty\$ = "
    r"CGlobalDataFactory\.createBytes\(\(\) -> [1-9][0-9]*\);"
)


def scan_ffm(root):
    """Generated Java may reach native code only through Linker.nativeLinker() handles and stubs
    (registered with RuntimeForeignAccess, so SVM generates them) called on addresses a
    SymbolLookup resolved, or through the Native Image C interface. Any other route is a hit."""
    found = []
    java = [p for p in files(root) if p.suffix == ".java"]
    for path in java:
        text = path.read_text(errors="replace")
        where = path.relative_to(root)
        for number, line in enumerate(text.splitlines(), 1):
            for name, rule in FFM_FORBIDDEN.items():
                if name == "unexpected CGlobalDataFactory use" and EMPTY_BORROW.fullmatch(line.strip()):
                    continue
                if rule.search(line):
                    found.append(f"{where}:{number}: {name}")
            if len(STUB_CALL.findall(line)) != len(SVM_STUB_CALL.findall(line)):
                found.append(f"{where}:{number}: handle or stub not from Linker.nativeLinker()")
            for match in INVOKE_EXACT.finditer(line):
                if not DOWNCALL_HANDLE.match(match.group(1)) or not CALLEE.match(line, match.end()):
                    found.append(f"{where}:{number}: invokeExact outside a linker handle on a looked-up symbol")
            if len(OF_ADDRESS.findall(line)) != len(BOUND_CALLEE.findall(line)):
                found.append(f"{where}:{number}: MemorySegment.ofAddress on something other than a bound symbol")
            binding = ADDRESS_BINDING.search(line)
            if binding and not FROM_LOOKUP.match(binding.group(1).strip()):
                found.append(f"{where}:{number}: callee address not from a SymbolLookup")
        # Every stub the Java asks for is registered for SVM to generate at image build time.
        for kind in sorted(set(SVM_STUB_CALL.findall(text))):
            features = [p.read_text(errors="replace") for p in path.parent.glob("*Feature.java")]
            needed = REGISTRATION[kind]
            needed = needed if isinstance(needed, tuple) else (needed,)
            if not any(n in feature for feature in features for n in needed):
                found.append(f"{where}: {kind} without RuntimeForeignAccess registration in a sibling Feature")
    return found


class GeneratedCodeRulesTest(unittest.TestCase):
    def test_goldens_exist(self):
        names = {p.suffix for p in files(GOLDEN)}
        # The scans mean nothing over an empty or C/Rust/Java-less tree.
        self.assertLessEqual({".h", ".rs", ".java", ".ll"}, names)

    def test_no_assembly_outputs(self):
        self.assertEqual([], scan_assembly(GOLDEN))

    def test_no_protection_overrides(self):
        self.assertEqual([], scan_overrides(GOLDEN))

    def test_no_custom_control_flow(self):
        self.assertEqual([], scan_control_flow(GOLDEN))

    def test_ffm_stubs_come_from_svm(self):
        self.assertEqual([], scan_ffm(GOLDEN))
        # The routes the scan allows are actually the ones the goldens use.
        text = "\n".join(p.read_text() for p in files(GOLDEN) if p.suffix == ".java")
        for used in ("Linker.nativeLinker().downcallHandle(", "Linker.nativeLinker().upcallStub(",
                     "RuntimeForeignAccess.registerForDowncall(", "CGlobalDataFactory.forSymbol(",
                     ".invokeExact(MemorySegment.ofAddress(", "SymbolLookup.loaderLookup().find("):
            self.assertIn(used, text)

    def test_scan_detects_a_violation(self):
        ffm_route = "invokeExact outside a linker handle on a looked-up symbol"
        cases = [
            (scan_assembly, "stub.S", "  .globl f\n", "stub.S: assembly output"),
            (scan_assembly, "stub.s", "  ret\n", "stub.s: assembly output"),
            (scan_assembly, "stub.asm", "  ret\n", "stub.asm: assembly output"),
            (scan_assembly, "lib.rs", 'unsafe { core::arch::asm!("nop") }\n', ": asm!"),
            (scan_assembly, "lib.rs", 'core::arch::global_asm!(".globl f");\n', ": global_asm!"),
            (scan_assembly, "seam.h", '__asm__ volatile ("nop");\n', ": __asm__"),
            (scan_assembly, "seam.h", 'asm volatile ("nop");\n', ": asm("),
            (scan_assembly, "seam.h", "__attribute__((naked)) void f(void);\n", ": naked"),
            (scan_assembly, "lib.rs", '#[unsafe(naked)]\npub extern "C" fn f() {}\n', ": naked"),
            (scan_assembly, "seam.ll", 'module asm ".globl f"\n', ": module asm"),
            (scan_assembly, "seam.ll", '  call void asm sideeffect "nop", ""()\n', ": IR inline asm"),
            (scan_overrides, "seam.h", "#pragma clang attribute push (__attribute__((nocf_check)), apply_to = function)\n",
             ": #pragma clang attribute"),
            (scan_overrides, "seam.h", '#pragma GCC optimize ("-fcf-protection=none")\n', ": #pragma GCC optimize/target"),
            (scan_overrides, "seam.h", "#pragma cf_protection off\n", ": #pragma cf/branch-protection"),
            (scan_overrides, "seam.h", "#pragma branch-protection none\n", ": #pragma cf/branch-protection"),
            (scan_overrides, "seam.h", "__attribute__((nocf_check)) void f(void);\n", ": nocf_check"),
            (scan_overrides, "seam.h", '__attribute__((no_sanitize("kcfi"))) void f(void);\n', ": no_sanitize"),
            (scan_overrides, "lib.rs", "#![no_sanitize(cfi)]\n", ": #![no_sanitize"),
            (scan_overrides, "lib.rs", "#[no_sanitize(kcfi)]\nfn f() {}\n", ": no_sanitize"),
            (scan_overrides, "seam.h", "__attribute__((no_stack_protector)) void f(void);\n", ": no_stack_protector"),
            (scan_overrides, "seam.ll", 'attributes #0 = { "sign-return-address"="none" }\n',
             ': "sign-return-address"="none"'),
            (scan_overrides, "seam.ll", 'attributes #0 = { "branch-target-enforcement"="false" }\n',
             ': "branch-target-enforcement"="false"'),
            (scan_overrides, "seam.ll", "attributes #0 = { disable_sanitizer_instrumentation }\n",
             ": disable_sanitizer_instrumentation"),
            (scan_overrides, "seam.ll", "attributes #0 = { nosanitize_bounds }\n", ": nosanitize_"),
            *((scan_control_flow, "seam.h", f"void f(void) {{ (void){name}; }}\n", f": {name}") for name in CONTROL_FLOW),
            (scan_control_flow, "seam.h", "if (sigsetjmp(env, 1)) return;\n", ": setjmp"),
            (scan_control_flow, "lib.rs", "let r = std::panic::catch_unwind(|| f());\n", ": catch_unwind"),
            # A hand-assembled stub: a raw address reinterpreted and called as code.
            (scan_ffm, "BadFFM.java", "MethodHandle h = Linker.nativeLinker().downcallHandle(DESC);\n"
                                      "h.invokeExact(MemorySegment.ofAddress(raw).reinterpret(8), x);\n", ffm_route),
            (scan_ffm, "BadFFM.java", "x_Downcall.HANDLE.invokeExact(MemorySegment.ofAddress(raw), x);\n", ffm_route),
            (scan_ffm, "BadFFM.java", "x_Downcall.HANDLE.invokeExact(segment.reinterpret(8), x);\n", ffm_route),
            (scan_ffm, "BadFFM.java", "MemorySegment code = MemorySegment.ofAddress(raw).reinterpret(16);\n",
             "MemorySegment.ofAddress on something other than a bound symbol"),
            (scan_ffm, "BadFFM.java", "static final long ADDRESS = 0x7fff0000L;\n", "callee address not from a SymbolLookup"),
            (scan_ffm, "BadFFM.java", "this.f_address = segment.reinterpret(8);\n", "callee address not from a SymbolLookup"),
            (scan_ffm, "BadFFM.java", "MethodHandle h = linker.downcallHandle(target, DESC);\n",
             "handle or stub not from Linker.nativeLinker()"),
            (scan_ffm, "BadFFM.java", "MemorySegment s = myLinker.upcallStub(h, DESC, arena);\n",
             "handle or stub not from Linker.nativeLinker()"),
            (scan_ffm, "BadFFM.java", "final class L implements Linker { }\n", ": custom Linker"),
            (scan_ffm, "BadFFM.java", "Object r = h.invokeWithArguments(a, b);\n", ": invokeWithArguments"),
            (scan_ffm, "BadFFM.java", "import jdk.internal.foreign.abi.SharedUtils;\n", ": jdk.internal"),
            (scan_ffm, "BadFFM.java", "sun.misc.Unsafe u = null;\n", ": sun.misc"),
            (scan_ffm, "BadFFM.java", "MethodHandle m = sun.invoke.util.Wrapper.x();\n", ": sun.invoke"),
            (scan_ffm, "BadFFM.java", "var l = MethodHandles.Lookup.IMPL_LOOKUP;\n", ": IMPL_LOOKUP"),
            (scan_ffm, "Bad.java", "static final CGlobalData<CFunctionPointer> empty$ = CGlobalDataFactory.createBytes(() -> 1);\n",
             ": unexpected CGlobalDataFactory use"),
            (scan_ffm, "Bad.java", "static final CGlobalData<org.graalvm.word.Pointer> empty$ = CGlobalDataFactory.createBytes(() -> raw);\n",
             ": unexpected CGlobalDataFactory use"),
            (scan_ffm, "Bad.java", "static final CGlobalData<CFunctionPointer> f = CGlobalDataFactory.createWord(raw);\n",
             ": unexpected CGlobalDataFactory use"),
            (scan_ffm, "Bad.java", "return ((f_Leaf) WordFactory.pointer(raw)).invoke(x);\n",
             ": word cast to a function pointer"),
            # Linker stubs SVM was never told to generate.
            (scan_ffm, "UnregisteredFFM.java", "MethodHandle h = Linker.nativeLinker().downcallHandle(DESC);\n",
             "downcallHandle without RuntimeForeignAccess registration"),
            (scan_ffm, "UnregisteredFFM.java", "MemorySegment s = Linker.nativeLinker().upcallStub(h, DESC, arena);\n",
             "upcallStub without RuntimeForeignAccess registration"),
        ]
        registered = ("RuntimeForeignAccess.registerForDowncall(DESC);\n"
                      "RuntimeForeignAccess.registerForUpcall(DESC);\n")
        for scanner, name, content, expected in cases:
            with self.subTest(scan=scanner.__name__, file=name, content=content.strip()):
                with tempfile.TemporaryDirectory(prefix="myna-rules-") as temp:
                    (Path(temp) / name).write_text(content)
                    if name != "UnregisteredFFM.java":
                        (Path(temp) / "RegisteredForeignFeature.java").write_text(registered)
                    found = scanner(Path(temp))
                    self.assertTrue(any(expected in f for f in found), found)
        # A registered stub on a looked-up symbol, the shape the goldens use, passes.
        with tempfile.TemporaryDirectory(prefix="myna-rules-") as temp:
            (Path(temp) / "OkFFM.java").write_text(
                "static final MethodHandle HANDLE = Linker.nativeLinker().downcallHandle(DESC);\n"
                'static final long ADDRESS = SymbolLookup.loaderLookup().find("f").orElseThrow().address();\n'
                'this.f_address = lookup.find("f").orElse(null);\n'
                'if (this.f_address == null) throw new UnsatisfiedLinkError("f");\n'
                "return (long) Ok.f_Downcall.HANDLE.invokeExact(this.f_address, x);\n"
                "return (long) Ok.f_Downcall.HANDLE.invokeExact(MemorySegment.ofAddress(Ok.f_Binding.ADDRESS), x);\n")
            (Path(temp) / "OkForeignFeature.java").write_text(registered)
            self.assertEqual([], scan_ffm(Path(temp)))

if __name__ == "__main__":
    unittest.main()
