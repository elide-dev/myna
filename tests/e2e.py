# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Run against the built native CLI, never an in-process generator."""
import json
import os
from pathlib import Path
import sys
import tempfile
import tomllib
import unittest
from support import BINARY, ROOT, TARGET, main, run

LLVM = Path(os.environ.get("LLVM_BIN", "/opt/homebrew/opt/llvm/bin" if sys.platform == "darwin" else "/usr/lib/llvm-23/bin"))
VERSION = tomllib.loads((ROOT / "Cargo.toml").read_text())["workspace"]["package"]["version"]

class NativeCliTests(unittest.TestCase):
    def test_variadic_imports(self):
        with tempfile.TemporaryDirectory(prefix="myna-varargs-") as tmp:
            work = Path(tmp)
            source = work / "config.seam"
            header = f"module config target={TARGET}\n"
            shape = """import configure symbol=db_config return=i32 variadic_after=op error=no_failure native_leaf=false@explicit_contract
  param op type=i32
  param value type=i32
  param result type=ptr<i32> nullable=true ownership=borrowed access=write
end
"""
            second = shape.replace("configure", "measure").replace("value type=i32", "value type=f64")
            source.write_text(header + shape + second)
            out = work / "gen"
            self.assertNotEqual(run(BINARY, "generate", source, "--out", out, ok=False).returncode, 0)
            run(BINARY, "generate", source, "--rust-only", "--out", out)
            self.assertEqual({p.name for p in out.iterdir()},
                             {"seam.rs", "seam_types.rs", "seam_impl.rs", "seam.json", "seam.abi"})
            # Counted and named boundaries must generate byte-for-byte identical artifacts.
            counted = second.replace(" variadic_after=op", "").replace("  param op", "  varargs fixed=1\n  param op")
            source.write_text(header + shape + counted)
            run(BINARY, "generate", source, "--rust-only", "--out", out, "--check")
            (work / "native.c").write_text("""#include <stdarg.h>
int db_config(int op, ...) {
    va_list args;
    va_start(args, op);
    int value = op ? (int)va_arg(args, double) : va_arg(args, int);
    int *result = va_arg(args, int *);
    if (result) *result = value;
    va_end(args);
    return value;
}
""")
            (work / "main.rs").write_text("""include!("gen/seam.rs");
fn main() {
    let mut result = 0;
    unsafe {
        assert_eq!(configure(0, -123, &mut result), -123);
        assert_eq!(result, -123);
        assert_eq!(measure(1, 42.5, &mut result), 42);
        assert_eq!(result, 42);
        assert_eq!(configure(0, 3, core::ptr::null_mut()), 3);
    }
}
""")
            run("cc", "-c", work / "native.c", "-o", work / "native.o")
            run("rustc", "--edition=2024", "-Dwarnings", "-O", work / "main.rs",
                "-C", f"link-arg={work / 'native.o'}", "-o", work / "run")
            run(work / "run")
            for invalid in (shape.replace("after=op", "after=typo"),
                            shape.replace("after=op", "after=result"),
                            shape.replace("value type=i32", "value type=f32"),
                            shape.replace("value type=i32", "value type=i16"),
                            shape + second.replace("op type=i32", "op type=i64"),
                            shape + second.replace("variadic_after=op", "")):
                with self.subTest(invalid=invalid):
                    source.write_text(header + invalid)
                    self.assertNotEqual(run(BINARY, "validate", source, ok=False).returncode, 0)

    def test_callback_records_are_rejected(self):
        with tempfile.TemporaryDirectory(prefix="myna-callback-record-") as tmp:
            work = Path(tmp)
            for signature in ("callback RecordCallback return=Record\nend\n",
                              "callback RecordCallback return=i64\n  param value type=Record\nend\n"):
                with self.subTest(signature=signature):
                    source = work / "records.seam"
                    source.write_text(f"module callback_records target={TARGET}\n"
                        "struct Record size=8 align=8\n  field value type=i64 offset=0\nend\n" + signature)
                    rejected = run(BINARY, "generate", source, "--out", work / "generated", ok=False)
                    self.assertNotEqual(rejected.returncode, 0)
                    self.assertIn("by-value records are function parameters and returns only; use ptr<T>",
                                  rejected.stdout + rejected.stderr)

    def test_jni_wrapper_locals_do_not_shadow_native_symbols(self):
        with tempfile.TemporaryDirectory(prefix="myna-jni-names-") as tmp:
            work = Path(tmp)
            definitions = [f"module jni_names target={TARGET}\n"]
            for symbol in ("env", "clazz", "arg0", "arg1", "pointer", "length", "empty", "error"):
                name = "call" + symbol.capitalize()
                definitions.append(f"""borrow {name} bytes length=count lifetime=call
import {name} symbol={symbol} return=u64 error=no_failure nounwind=true@explicit_contract native_leaf=false@explicit_contract
  param bytes type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
  param count type=u64
end
""")
            # Two buffers per call: each has locals of its own, named after its position.
            for symbol in ("length0", "pointer0", "empty0", "length2", "pointer2", "empty2", "arg2", "arg4"):
                name = "pair" + symbol.capitalize()
                definitions.append(f"""borrow {name} bytes length=count lifetime=call
borrow {name} other length=size lifetime=call
import {name} symbol={symbol} return=u64 error=no_failure nounwind=true@explicit_contract native_leaf=false@explicit_contract
  param bytes type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
  param count type=u64
  param other type=ptr<u8> nullable=false ownership=borrowed access=read_write nocapture=true@explicit_contract
  param size type=u32
  param extra type=ptr<void>
end
""")
            definitions.append("""struct Record size=8 align=8
  field value type=i64 offset=0
end
import recordResult symbol=result return=Record error=no_failure
  param value type=Record
end
""")
            source = work / "names.seam"
            source.write_text("".join(definitions))
            generated = work / "generated"
            run(BINARY, "generate", source, "--jni", "--out", generated)
            home = Path(os.environ["GRAALVM_HOME"])
            run("cc", "-std=c11", "-Wall", "-Werror", "-fsyntax-only", "-I", home / "include",
                "-I", home / "include" / ("darwin" if sys.platform == "darwin" else "linux"),
                generated / "seam-jni.c")
            run("javac", "-d", work / "classes", generated / "MynaFFM.java", generated / "MynaNativeJNI.java")

    def test_generated_align_assertions_compile(self):
        """An align fact on call borrows reaches every non-cell wrapper as compiled code: the FFM
        and JNI Java wrappers (Java assert), the JNI C shim (aligned empty dummy) and the Rust
        wrappers (debug_assert!, aligned static dummy)."""
        with tempfile.TemporaryDirectory(prefix="myna-align-") as tmp:
            work = Path(tmp)
            source = work / "aligned.seam"
            source.write_text(f"""module aligned target={TARGET} java_class=Api
borrow copy source length=count lifetime=call
borrow copy target length=capacity lifetime=call
import copy symbol=copy_bytes return=u64 error=no_failure nounwind=true@explicit_contract
  param source type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract align=16@explicit_contract
  param count type=u64
  param target type=ptr<u8> nullable=true ownership=borrowed access=read_write nocapture=true@explicit_contract align=2@explicit_contract
  param capacity type=u64
end
""")
            generated = work / "generated"
            run(BINARY, "generate", source, "--jni", "--out", generated)
            texts = {f.name: f.read_text() for f in generated.iterdir() if f.is_file()}
            self.assertIn('assert length0 == 0 || (arg0.address() & 15L) == 0 : "copy.source requires 16-byte alignment";',
                          texts["ApiFFM.java"])
            self.assertIn("debug_assert!(", texts["seam.rs"])
            # A nullable buffer's assertion reads the (pointer, length) pair it is bound to, so it
            # follows that binding; rustc below compiles both the nullable and the plain forms.
            rust = texts["seam.rs"]
            self.assertLess(rust.index("let target = target.map_or("), rust.index("debug_assert!(target.1 == 0"))
            self.assertIn("_Alignas(16) uint8_t", texts["seam-jni.c"])
            self.assertIn("empty.allocate(1, 16)", texts["ApiFFM.java"])
            home = Path(os.environ["GRAALVM_HOME"])
            run("cc", "-std=c11", "-Wall", "-Werror", "-fsyntax-only", "-I", home / "include",
                "-I", home / "include" / ("darwin" if sys.platform == "darwin" else "linux"), generated / "seam-jni.c")
            run("javac", "-d", work / "classes", generated / "ApiFFM.java", generated / "ApiJNI.java")
            run("rustc", "--edition=2024", "--crate-type=lib", generated / "seam.rs", "-o", work / "libseam.rlib")

    def test_record_allocator_parameter_collision(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            source = work / "collision.seam"
            source.write_text(f"""module collision target={TARGET}
struct Record size=8 align=8
  field value type=i64 offset=0
end
import transform return=Record error=no_failure
  param allocator type=Record
  param allocator_ type=i32
end
""")
            run(BINARY, "generate", source, "--out", work / "generated")
            run("javac", "-d", work / "classes", work / "generated/MynaFFM.java")

    def test_scoped_ffm_callbacks(self):
        from callback_fixture import build_callback_fixture
        _, classes, library = build_callback_fixture()
        self.assertIn("Scoped callbacks, native threads and exception status passed",
                      run("java", "--enable-native-access=ALL-UNNAMED", "-cp", classes,
                          "fixture.callbacks.CallbackMain", library).stdout)

    def test_rust_implementation_trait(self):
        """The ownership fixture's imports implemented only against the generated trait, called from C."""
        self.implemented("trait")

    def test_rust_implementation_const(self):
        """myna#142: the same implementation bound at compile time, then the bound fixture."""
        self.implemented("const", "--cfg", "bound")
        with tempfile.TemporaryDirectory(prefix="myna-rust-bound-") as tmp:
            work = Path(tmp)
            generated = work / "generated"
            run(BINARY, "generate", ROOT / "tests/ownership/bound.seam", "--out", generated, "--target", TARGET)
            os.environ["SEAM_GENERATED"] = str(generated)
            source = ROOT / "tests/ownership/bound.rs"
            # One implementation exported and reached through its symbols, a second bound in the
            # same binary through the binding's functions and its constant table.
            for name, flags in (("release", ("-Copt-level=2",)), ("debug", ("-Copt-level=0", "-Cdebug-assertions=on"))):
                test = work / f"bound_{name}"
                run("rustc", "--edition=2024", "--test", *flags, source, "-o", test)
                self.assertIn("test result: ok. 4 passed", run(test).stdout)
            # Each contract an implementation's own types and values can break fails compilation,
            # in a build that generates no code too: the layout a handle is declared to have, a
            # success status as a failure, and a noreturn import that could return.
            text = source.read_text()
            for name, changes, message in (
                    ("align", {"#[repr(align(16))]": "#[repr(align(8))]"},
                     "counterAdd.counter declares align=16, which the implementation's Counter does not meet"),
                    ("size", {"    _reserved: [u64; 2],": "    _reserved: [u64; 0],", "_reserved: [0; 2] }": "_reserved: [] }"},
                     "counterAdd.counter declares dereferenceable=32, which the implementation's Counter does not meet"),
                    ("status", {"CounterFailure::new(Status::INVALID);": "CounterFailure::new(Status::AGAIN);"},
                     "Counter: a success status is not a failure"),
                    ("noreturn", {"    fn fail(code: i32) -> ! {\n        std::process::exit(code)\n    }": "    fn fail(_code: i32) {}"},
                     "expected `!`, found `()`")):
                broken = text
                for old, new in changes.items():
                    self.assertEqual(broken.count(old), 1, (name, old))
                    broken = broken.replace(old, new)
                (work / f"{name}.rs").write_text(broken)
                rejected = run("rustc", "--edition=2024", "--crate-type=lib", "--emit=metadata", work / f"{name}.rs",
                               "-o", work / f"{name}.rmeta", ok=False)
                self.assertNotEqual(rejected.returncode, 0, name)
                self.assertIn(message, rejected.stderr, name)

    def implemented(self, binding, *cfg):
        with tempfile.TemporaryDirectory(prefix="myna-rust-implementation-") as tmp:
            work = Path(tmp)
            source = work / "implementation.seam"
            source.write_text((ROOT / "tests/ownership/ownership.seam").read_text()
                .replace("java_class=NativeApi", f"java_class=NativeApi rust_implementation={binding}"))
            generated = work / "generated"
            run(BINARY, "generate", source, "--out", generated, "--target", TARGET)
            os.environ["SEAM_GENERATED"] = str(generated)
            # Release and debug builds: the debug one checks every caller contract it can.
            for name, flags in (("release", ("-Copt-level=2",)), ("debug", ("-Copt-level=0", "-Cdebug-assertions=on"))):
                library = work / f"libimplementation_{name}.a"
                run("rustc", "--edition=2024", "--crate-type=staticlib", "-Dwarnings", *flags, *cfg,
                    ROOT / "tests/ownership/implementation.rs", "-o", library)
                # Bound, each exported symbol is the entry point itself: the binding's function
                # is inlined into it and leaves no symbol of its own, in a debug build too.
                symbols = run(LLVM / "llvm-nm", "--defined-only", library).stdout
                self.assertRegex(symbols, r" T _?buffer_checksum\b")
                self.assertNotIn("OwnershipDemoBinding", symbols)
                app = work / f"implemented_{name}"
                run("cc", "-std=c11", "-Wall", "-Werror", f"-I{generated}", ROOT / "tests/ownership/implemented.c",
                    library, "-lpthread", "-ldl", "-lm", "-o", app)
                self.assertIn("Rust implementation trait passed", run(app).stdout)
                # Contract violations: debug builds abort on each; release builds avoid undefined
                # behavior, and abort only where no result is safe to make up.
                for violation, released in (("length", "checksum 0"), ("null-buffer", "checksum 0"),
                                            ("destroy", "destroy returned"), ("query", None),
                                            ("err-success", None)):
                    result = run(app, violation, ok=False)
                    if name == "release" and released is not None:
                        self.assertEqual(result.returncode, 0, (violation, result.stderr))
                        self.assertIn(released, result.stdout)
                    else:
                        self.assertNotEqual(result.returncode, 0, (name, violation, result.stdout))
                        # Either form of the abort a panic in an extern "C" function makes.
                        self.assertRegex(result.stderr, "cannot unwind|aborting")
            # A shared resource is used and destroyed from any thread, so its type must be Send + Sync.
            local = work / "local.rs"
            local.write_text((ROOT / "tests/ownership/implementation.rs").read_text()
                .replace("pub struct Ticket {\n    _live: Live,\n}",
                         "pub struct Ticket {\n    _live: Live,\n    _local: std::marker::PhantomData<std::rc::Rc<()>>,\n}")
                .replace("Ticket { _live: live()? }", "Ticket { _live: live()?, _local: std::marker::PhantomData }"))
            self.assertIn("_local: std::marker::PhantomData }", local.read_text())
            rejected = run("rustc", "--edition=2024", "--crate-type=lib", "--emit=metadata", *cfg, local,
                           "-o", work / "local.rmeta", ok=False)
            self.assertNotEqual(rejected.returncode, 0)
            self.assertIn("cannot be sent between threads safely", rejected.stderr)

    def test_rust_records_and_checks_in_separate_crates(self):
        """myna#166: the records in one crate, the implementation and its checks in another. Bound
        at compile time, the implementation's crate instantiates the binding the records define."""
        for binding, cfg in (("trait", ()), ("const", ("--cfg", "bound"))):
            with self.subTest(binding=binding):
                self.split(binding, *cfg)

    def split(self, binding, *cfg):
        with tempfile.TemporaryDirectory(prefix="myna-rust-split-") as tmp:
            work = Path(tmp)
            source = work / "implementation.seam"
            text = (ROOT / "tests/ownership/ownership.seam").read_text().replace(
                "java_class=NativeApi", f"java_class=NativeApi rust_implementation={binding}")
            source.write_text(text)
            generated = work / "generated"
            run(BINARY, "generate", source, "--out", generated, "--target", TARGET)
            records, checks = (generated / "seam_types.rs").read_text(), (generated / "seam_impl.rs").read_text()
            # seam.rs is exactly the two parts, and the checks define no item of their own.
            self.assertEqual((generated / "seam.rs").read_text(), records + checks.split("\n", 2)[2])
            for item in ("pub struct", "pub trait", "pub mod", "pub const", "pub type", "extern \"C\" {"):
                self.assertNotIn(item, checks)
            crate = work / "records.rs"
            crate.write_text("#![allow(dead_code, non_snake_case)]\n"
                             f"pub mod seam {{ include!({json.dumps(str(generated / 'seam_types.rs'))}); }}\n")
            run("rustc", "--edition=2024", "--crate-type=rlib", "--crate-name=records", "-Dwarnings",
                crate, "-o", work / "librecords.rlib")
            implementation = (ROOT / "tests/ownership/implementation.rs").read_text()
            head = ("#[allow(dead_code, non_snake_case, unused_imports)]\nmod seam {\n"
                    "    include!(concat!(env!(\"SEAM_GENERATED\"), \"/seam.rs\"));\n}\n")
            tail = "seam::define_implementations!(Demo, seam);\n// The same entry points also satisfy the ABI pins.\nseam::assert_implementations!(seam);\n"
            self.assertIn(head, implementation)
            self.assertIn(tail, implementation)
            split = work / "implementation.rs"
            split.write_text(implementation
                .replace(head, "use records::seam;\nmod checks {\n"
                         "    include!(concat!(env!(\"SEAM_GENERATED\"), \"/seam_impl.rs\"));\n}\n")
                .replace(tail, "checks::define_implementations!(Demo, records::seam);\n"
                         "checks::assert_implementations!(records::seam);\n"))
            os.environ["SEAM_GENERATED"] = str(generated)
            library = work / "libimplementation.a"
            run("rustc", "--edition=2024", "--crate-type=staticlib", "-Dwarnings", "-Copt-level=2", *cfg,
                "-L", work, "--extern", f"records={work / 'librecords.rlib'}", split, "-o", library)
            app = work / "implemented"
            run("cc", "-std=c11", "-Wall", "-Werror", f"-I{generated}", ROOT / "tests/ownership/implemented.c",
                library, "-lpthread", "-ldl", "-lm", "-o", app)
            self.assertIn("Rust implementation trait passed", run(app).stdout)
            # Records generated from another descriptor fail the checks' ABI comparison at compile time.
            other = work / "other"
            source.write_text(text.replace("java_class=NativeApi", "java_class=NativeApi abi=9"))
            run(BINARY, "generate", source, "--out", other, "--target", TARGET)
            crate.write_text(crate.read_text().replace(str(generated), str(other)))
            run("rustc", "--edition=2024", "--crate-type=rlib", "--crate-name=records", crate,
                "-o", work / "librecords.rlib")
            rejected = run("rustc", "--edition=2024", "--crate-type=lib", "--emit=metadata", *cfg, "-L", work,
                           "--extern", f"records={work / 'librecords.rlib'}", split,
                           "-o", work / "implementation.rmeta", ok=False)
            self.assertNotEqual(rejected.returncode, 0)
            self.assertIn("records and checks come from different ABIs", rejected.stderr)

    def test_explicit_ffm_library_binding(self):
        from ffm_binding import build_binding_fixture
        _, classes, library = build_binding_fixture()
        self.assertIn("Explicit FFM library lifetime and buffer borrowing passed",
                      run("java", "--enable-native-access=ALL-UNNAMED", "-cp", classes,
                          "FfmBindingMain", library).stdout)

    def test_ffm_struct_pointers_are_sized(self):
        from ffm_pointers import build_pointers_fixture
        _, generated, classes, library = build_pointers_fixture()
        self.assertIn("public static final AddressLayout Node_POINTER", (generated / "PointersFFM.java").read_text())
        self.assertIn("FFM struct pointers passed",
                      run("java", "--enable-native-access=ALL-UNNAMED", "-cp", classes,
                          "PointersMain", library).stdout)

    def test_generate_compile_and_check(self):
        self.assertTrue(BINARY.is_file(), "run scripts/build.sh first")
        self.assertEqual(run(BINARY, "--version").stdout.strip(), VERSION)
        with tempfile.TemporaryDirectory(prefix="myna e2e ") as tmp:
            out = Path(tmp)
            run(BINARY, "generate", ROOT / "examples/buffer.seam", "--jni", "--out", out, "--target", TARGET)
            run(BINARY, "generate", ROOT / "examples/buffer.seam", "--out", out, "--target", TARGET, "--check")
            descriptor = json.loads((out / "seam.json").read_text())
            self.assertEqual(descriptor["targetAbi"], {"dataModel": "LP64", "byteOrder": "little"})
            self.assertNotIn(TARGET, (out / "seam.json").read_text())
            self.assertIn(f'target triple = "{TARGET}"', (out / "seam.ll").read_text())
            self.assertEqual(descriptor["functions"][1]["abiParameters"][0]["name"], "isolate_thread")
            (out / "check.c").write_text('#include "seam.h"\nint main(void) { return sizeof(struct BufferView) != 24; }\n')
            run("cc", "-std=c11", "-Wall", "-Werror", out / "check.c", "-o", out / "check")
            run(out / "check")
            run("c++", "-std=c++17", "-x", "c++", "-fsyntax-only", out / "check.c")
            run("rustc", "--edition=2024", "--crate-type=lib", out / "seam.rs", "-o", out / "libseam.rlib")
            run("javac", "-d", out / "classes", out / "MynaFFM.java", out / "MynaNativeJNI.java", ROOT / "tests/abi/FfmMain.java")
            library = out / ("libinspect.dylib" if sys.platform == "darwin" else "libinspect.so")
            os.environ["SEAM_GENERATED"] = str(out)
            run("rustc", "--edition=2024", "--crate-type=cdylib", "-C", "opt-level=2", "--cfg", 'feature="std"', ROOT / "tests/abi/inspect.rs", "-o", library)
            (out / "FfmCheck.java").write_text('''import dev.elide.myna.generated.MynaFFM;
import java.lang.foreign.*;
import java.nio.file.Path;
public class FfmCheck { public static void main(String[] args) throws Throwable {
 if (MynaFFM.BufferView_LAYOUT.byteSize() != 24 || MynaFFM.BufferView_flags_OFFSET != 16) throw new AssertionError();
 if (MynaFFM.sum_DESCRIPTOR.argumentLayouts().size() != 3) throw new AssertionError();
 try (var arena = Arena.ofConfined()) {
   var lookup = SymbolLookup.libraryLookup(Path.of(args[0]), arena);
   var value = arena.allocate(ValueLayout.JAVA_LONG);
   value.set(ValueLayout.JAVA_LONG, 0, 42L);
   long result = (long) MynaFFM.inspect(lookup).invokeExact(value);
   if (result != 42L) throw new AssertionError("FFM -> Rust result");
    System.load(Path.of(args[0]).toAbsolutePath().toString());
    for (int i = 0; i < 100; i++) {
      if (MynaFFM.inspect(value) != 42L) throw new AssertionError("typed FFM -> Rust result");
    }
    if (MynaFFM.widen((byte) 0, (byte) 200, (short) 0, (short) 0, false) != 200) throw new AssertionError("ffm u8 zero-extend");
    if (MynaFFM.widen((byte) 0, (byte) 0, (short) 0, (short) 0xFFFF, false) != 65535) throw new AssertionError("ffm u16 zero-extend");
    if (MynaFFM.widen((byte) -1, (byte) 255, (short) -2, (short) 65535, true) != 66787) throw new AssertionError("ffm narrow aggregate");
  }
 }
}''')
            run("javac", "-cp", out / "classes", "-d", out / "classes", out / "FfmCheck.java")
            run("java", "--enable-native-access=ALL-UNNAMED", "-cp", out / "classes", "FfmCheck", library)
            run("java", "--enable-native-access=ALL-UNNAMED", "-cp", out / "classes", "FfmMain", library)
            (out / "seam.h").write_text("drift")
            result = run(BINARY, "generate", ROOT / "examples/buffer.seam", "--out", out, "--target", TARGET, "--check", ok=False)
            self.assertEqual(result.returncode, 1)
            self.assertEqual((out / "seam.h").read_text(), "drift")

    def test_bad_contract_fails_without_output(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = Path(tmp)
            source = tmp / "bad.seam"
            source.write_text(f"module bad target={TARGET}\nimport f return=void error=no_failure\nparam p type=ptr<i64> noalias=true@heuristic\nend\n")
            result = run(BINARY, "generate", source, "--out", tmp / "out", "--relaxed", ok=False)
            self.assertEqual(result.returncode, 2)
            self.assertIn("noalias", result.stderr)
            self.assertFalse((tmp / "out").exists())

if __name__ == "__main__": main(sys.modules[__name__], "native-e2e")
