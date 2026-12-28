// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.sun.source.doctree.DocCommentTree;
import com.sun.source.util.DocTrees;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import dev.elide.myna.backend.DynamicCalls;
import dev.elide.myna.backend.StaticJni;
import dev.elide.myna.frontend.Dsl;
import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import javax.lang.model.element.Element;
import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;

/**
 * Compiles generated Java outputs across every Java backend with {@code -Xdoclint:all/protected
 * -Werror} and checks that every public or protected declaration has a non-empty summary sentence
 * ending in a period.
 */
class JavadocTest {
  private static final Pattern PACKAGE = Pattern.compile("(?m)^package ([\\w.]+);");

  @Test
  void generatedJavaPassesStrictDoclintAndSummaryChecks() throws Exception {
    for (String fixture :
        List.of(
            "examples/views.seam",
            "examples/constants.seam",
            "examples/constants_ownership.seam",
            "examples/ownership.seam",
            "examples/truffle.seam",
            "tests/ownership/held_shapes.seam",
            "tests/formats/doc.seam")) {
      var outputs = Generator.generate(Dsl.parse(Files.readString(Path.of(fixture))), true);
      checkDoclint(fixture, javaOnly(outputs), Map.of());
    }

    // examples/buffer.seam exports to fixture.BufferOps.*
    checkDoclint(
        "examples/buffer.seam",
        javaOnly(
            Generator.generate(Dsl.parse(Files.readString(Path.of("examples/buffer.seam"))), true)),
        Map.of(
            "BufferOps.java",
            """
            package fixture;
            import dev.elide.myna.generated.MynaNative;
            import org.graalvm.nativeimage.c.type.CCharPointer;
            /** Export stubs for buffer.seam. */
            public final class BufferOps {
              private BufferOps() {}
              /** Sum stub.
               * @param ptr pointer
               * @param len length
               * @return sum
               */
              public static long sum(CCharPointer ptr, long len) { return len; }
              /** Classify stub.
               * @param v value
               * @param strict strict flag
               * @return tag
               */
              public static byte classify(short v, boolean strict) { return (byte) v; }
              /** High stub.
               * @param v value
               * @return flag
               */
              public static boolean isHigh(byte v) { return v != 0; }
              /** Echo stub.
               * @param v value
               * @return value
               */
              public static byte echo(byte v) { return v; }
              /** Visit stub.
               * @param value value
               * @return status
               */
              public static int visit(long value) { return (int) value; }
              /** Exercise stub.
               * @return result
               */
              public static long exercise() { return 0L; }
              /** Scale stub.
               * @param input pair
               * @param factor factor
               * @param result out pair
               */
              public static void scale(
                  MynaNative.Pair input, int factor, MynaNative.Pair result) {}
              /** Spread stub.
               * @param value triple
               * @param result out triple
               */
              public static void spread(MynaNative.Triple value, MynaNative.Triple result) {}
              /** Struct probe stub.
               * @return probe
               */
              public static int structProbe() { return 0; }
            }
            """));

    // Truffle cells over FFM (with multi-buffer scoped patterns, sliced 4-buffer calls, and
    // upcalls)
    String ffmTruffle =
        """
        module ffm_doc target=aarch64-apple-darwin java_package=fixture.ffmdoc java_class=FfmDoc truffle_cells=true truffle_backend=ffm
        const VERSION type=u32 value=1
        enum Mode type=u8
          value fast = 0
          value safe = 1
        end
        flags Opts type=u32
          bit readable = 0
          range level = 1..2 enum=Mode
        end
        callback Progress return=i32 truffle_upcall=true ffm_java=fixture.ffmdoc.HostStubs.progress ffm_sentinel=-1
          param step type=u32
        end
        callback Notify return=void truffle_upcall=true ffm_java=fixture.ffmdoc.HostStubs.notifyStep
          param step type=u32
        end
        import combine return=i64 error=no_failure nounwind=true@explicit_contract
          param a type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param aLen type=u64
          param b type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param bLen type=u64
          param c type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param cLen type=u64
          param d type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param dLen type=u64
        end
        borrow combine a length=aLen lifetime=call
        borrow combine b length=bLen lifetime=call
        borrow combine c length=cLen lifetime=call
        borrow combine d length=dLen lifetime=call
        """;
    checkDoclint(
        "ffm-truffle",
        javaOnly(Generator.generate(Dsl.parse(ffmTruffle), true)),
        Map.of(
            "HostStubs.java",
            """
            package fixture.ffmdoc;
            /** Host callback stubs. */
            public final class HostStubs {
              private HostStubs() {}
              /** Progress stub.
               * @param step the step
               * @return status
               */
              public static int progress(int step) { return step; }
              /** Notify stub.
               * @param step the step
               */
              public static void notifyStep(int step) {}
            }
            """));

    // Native Image attach + export + callback literals + c_context delegation + truffle_heap_max
    String nativeFull =
        """
        module native_doc target=aarch64-apple-darwin java_package=fixture.nativedoc java_class=NativeDoc truffle_cells=true c_context=fixture.nativedoc.ExtraDirectives c_library=nativedoc c_library_static=true
        callback Hook return=i32
          param code type=i32
        end
        import scan return=i64 error=no_failure nounwind=true@explicit_contract willreturn=true@explicit_contract truffle_heap_max=4096@explicit_contract
          param buf type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param len type=u32
          param buf2 type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
          param len2 type=u32
        end
        borrow scan buf length=len lifetime=call
        borrow scan buf2 length=len2 lifetime=call
        export onHook symbol=native_doc_hook return=i32 java=fixture.nativedoc.HostExports.onHook isolate=attach error=integer_sentinel sentinel=-1
          param code type=i32
        end
        """;
    checkDoclint(
        "native-full",
        javaOnly(Generator.generate(Dsl.parse(nativeFull), true)),
        Map.of(
            "ExtraDirectives.java",
            """
            package fixture.nativedoc;
            /** Extra C directives stub. */
            public final class ExtraDirectives implements org.graalvm.nativeimage.c.CContext.Directives {
              /** Creates stub directives. */
              public ExtraDirectives() {}
            }
            """,
            "HostExports.java",
            """
            package fixture.nativedoc;
            /** Host export target stub. */
            public final class HostExports {
              private HostExports() {}
              /** Hook export stub.
               * @param code the code
               * @return result
               */
              public static int onHook(int code) { return code; }
            }
            """,
            "DynamicHub.java",
            """
            package com.oracle.svm.guest.staging.core.hub;
            /** Stub for hosted SVM hub. */
            public final class DynamicHub {
              private DynamicHub() {}
              /** Hub lookup stub.
               * @param cls class
               * @return hub
               */
              public static DynamicHub fromClass(Class<?> cls) { return new DynamicHub(); }
              /** Layout encoding stub.
               * @return encoding
               */
              public int getLayoutEncoding() { return 0; }
            }
            """,
            "LayoutEncoding.java",
            """
            package com.oracle.svm.guest.staging.core.hub;
            /** Stub for hosted SVM layout encoding. */
            public final class LayoutEncoding {
              private LayoutEncoding() {}
              /** Base offset stub.
               * @param encoding encoding
               * @return offset
               */
              public static int getArrayBaseOffsetAsInt(int encoding) { return 16; }
            }
            """));

    // Static JNI backend
    var jniModule = Dsl.parse(Files.readString(Path.of("examples/ownership.seam")));
    checkDoclint("static-jni", javaOnly(StaticJni.generate(jniModule)), Map.of());

    // Arena snapshots + discriminated sum-tables (including NativeSnapshot over SVM Pointer)
    String snapshotsDoc =
        """
        module snap_doc target=aarch64-apple-darwin java_package=fixture.snapdoc java_class=SnapDoc
        enum Op type=u8
          value add = 0
          value sub = 1
        end
        flags Mods type=u16
          bit inline_fn = 0
        end
        snapshot HirSnap version=1 magic=0x48495231 draft=true svm=true
          limit max_bytes=65536
          limit max_rows=4096
          limit max_strings=1024
          header revision
          root Sym,Expr
        end
        table Sym snapshot=HirSnap
          string name
          string doc optional=true
          field mods type=u16 flags=Mods
          row init table=Expr optional=true
          rows children table=Sym max=64
          list spans type=u32 max=128
          field meta type=bytes max=256
        end
        table Expr snapshot=HirSnap
          field ty type=u32
          variant ConstInt tag=0
            field value type=i64
            field exact type=bool
          variant Binary tag=1
            field op type=u8 enum=Op
            row lhs table=Expr
            row rhs table=Expr
          variant Call tag=2
            row callee table=Sym
            rows args table=Expr max=32
            list weights type=f64 max=16
        end
        """;
    checkDoclint(
        "snapshots-doc", javaOnly(Generator.generate(Dsl.parse(snapshotsDoc), true)), Map.of());

    // DynamicCalls + DynamicHelpers (with Truffle nodes, guest coercions, slots, and helpers)
    String dyncall =
        """
        module dc_doc kind=dyncall target=aarch64-apple-darwin java_package=fixture.dcdoc java_class=DynDoc abi=1 truffle_cells=true truffle_coercion=strict
        stack_words 0 8 32
        slots count=16
        helpers struct16 long_double
        end
        """;
    var dc = DynamicCalls.read(dyncall, Optional.empty()).orElseThrow();
    checkDoclint("dyncall", javaOnly(dc.generate()), Map.of());
  }

  static Map<String, String> javaOnly(Map<String, String> outputs) {
    var java = new LinkedHashMap<String, String>();
    for (var entry : outputs.entrySet()) {
      if (entry.getKey().endsWith(".java")) java.put(entry.getKey(), entry.getValue());
    }
    assertFalse(java.isEmpty(), "expected generated Java outputs");
    return java;
  }

  static void checkDoclint(String label, Map<String, String> generated, Map<String, String> support)
      throws Exception {
    Path dir = Files.createTempDirectory("myna-javadoc");
    var generatedFiles = new ArrayList<Path>();
    var allFiles = new ArrayList<Path>();
    for (var entry : generated.entrySet()) {
      Path file = writeSource(dir, entry.getKey(), entry.getValue());
      generatedFiles.add(file);
      allFiles.add(file);
    }
    for (var entry : support.entrySet()) {
      allFiles.add(writeSource(dir, entry.getKey(), entry.getValue()));
    }

    var classpath = new StringBuilder(System.getProperty("java.class.path"));
    Path svm = Path.of(System.getProperty("java.home"), "lib", "svm");
    for (String jar :
        List.of("svm-guest-staging.jar", "svm-shared.jar", "svm-guest.jar", "builder/svm.jar")) {
      Path jarPath = svm.resolve(jar);
      if (Files.isRegularFile(jarPath)) classpath.append(File.pathSeparator).append(jarPath);
    }

    var compiler = ToolProvider.getSystemJavaCompiler();
    var diagnostics = new DiagnosticCollector<JavaFileObject>();
    var out = new StringWriter();
    try (var fm = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
      Path classes = Files.createDirectories(dir.resolve("classes"));
      var options =
          List.of(
              "-proc:none",
              "-Xlint:all,-restricted,-serial",
              "-Xdoclint:all/protected",
              "-Werror",
              "-cp",
              classpath.toString(),
              "-d",
              classes.toString());
      var units = fm.getJavaFileObjectsFromPaths(allFiles);
      JavacTask task = (JavacTask) compiler.getTask(out, fm, diagnostics, options, null, units);
      var trees = DocTrees.instance(task);
      var parsed = task.parse();
      task.analyze();
      task.generate();
      var problems = new ArrayList<String>();
      for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
        if (d.getKind() == Diagnostic.Kind.ERROR
            || d.getKind() == Diagnostic.Kind.WARNING
            || d.getKind() == Diagnostic.Kind.MANDATORY_WARNING) {
          problems.add(d.toString());
        }
      }
      assertEquals(List.of(), problems, () -> label + " failed doclint:\n" + out);

      var missingSummary = new ArrayList<String>();
      var generatedSet = realPaths(generatedFiles);
      for (var unit : parsed) {
        Path unitPath = Path.of(unit.getSourceFile().toUri()).toRealPath();
        if (!generatedSet.contains(unitPath)) continue;
        new TreePathScanner<Void, Void>() {
          @Override
          public Void scan(com.sun.source.tree.Tree tree, Void p) {
            if (tree != null) {
              TreePath path = new TreePath(getCurrentPath(), tree);
              Element el = trees.getElement(path);
              if (el != null
                  && (el.getModifiers().contains(Modifier.PUBLIC)
                      || el.getModifiers().contains(Modifier.PROTECTED))) {
                DocCommentTree doc = trees.getDocCommentTree(path);
                if (doc != null) {
                  String first = doc.getFirstSentence().toString().strip();
                  if (first.isEmpty() || !first.endsWith(".")) {
                    missingSummary.add(
                        unitPath.getFileName()
                            + ": "
                            + el.getKind()
                            + " "
                            + el.getSimpleName()
                            + " summary does not end with '.': '"
                            + first
                            + "'");
                  }
                }
              }
            }
            return super.scan(tree, p);
          }
        }.scan(unit, null);
      }
      assertEquals(List.of(), missingSummary, () -> label + " missing Javadoc summary period");
    }
  }

  private static Set<Path> realPaths(List<Path> paths) throws Exception {
    var set = new HashSet<Path>();
    for (Path p : paths) set.add(p.toRealPath());
    return set;
  }

  private static Path writeSource(Path dir, String filename, String text) throws Exception {
    var m = PACKAGE.matcher(text);
    String pkgPath = m.find() ? m.group(1).replace('.', '/') + "/" : "";
    Path out = dir.resolve(pkgPath + filename);
    Files.createDirectories(out.getParent());
    Files.writeString(out, text);
    return out;
  }
}
