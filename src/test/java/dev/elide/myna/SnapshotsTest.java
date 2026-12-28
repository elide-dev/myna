// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.elide.myna.cli.Main;
import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.model.SnapshotLayout;
import dev.elide.myna.model.Snapshots;
import dev.elide.myna.serialize.SeamJson;
import dev.elide.myna.validate.Validator;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SnapshotsTest {
  private static final String HEAD =
      "module demo target=aarch64-apple-darwin java_package=fixture.snap\n";

  private static final String SCHEMA =
      HEAD
          + """
          enum Op type=u8
            value add = 1
            value mul = 2
            value shl = 16
            value bit_xor = 20
          end
          enum WideEnum type=u64
            value zero = 0
            value top = 0x8000000000000000
          end
          flags SymFlags type=u16
            bit exported = 0
            bit inline_fn = 1
          end
          snapshot Ir version=1 magic=0x4b495231 draft=true
            limit max_bytes=4096
            limit max_rows=64
            limit max_strings=32
            header api_level
            root Sym,Expr
          end
          table Sym snapshot=Ir
            string name
            string doc optional=true
            field flags type=u16 flags=SymFlags
            field wide type=u64 enum=WideEnum
            row body table=Expr optional=true
            rows children table=Sym max=4
            field payload type=bytes max=8
            list bytes_list type=i8 max=4
            list shorts_list type=u16 max=4
            list ints_list type=i32 max=4
            list longs_list type=i64 max=4
            list floats_list type=f32 max=4
            list doubles_list type=f64 max=4
          end
          table Expr snapshot=Ir
            field span type=u32
            field tiny_i8 type=i8
            field tiny_i16 type=i16
            field f32_val type=f32
            field f64_val type=f64
            variant Lit tag=0
              field number type=i64
              field exact type=bool
            variant Binary tag=10
              field op type=u8 enum=Op
              row lhs table=Expr
              row rhs table=Expr
            variant Call tag=20
              row target table=Sym
              rows args table=Expr max=3
          end
          """;

  private static Module parse(String body) {
    return Dsl.parse(HEAD + body);
  }

  @Test
  void modelAndLayoutProperties() {
    Module m = Dsl.parse(SCHEMA);
    Validator.validate(m, true);
    assertTrue(m.formatsOnly());
    assertFalse(m.snapshots().isEmpty());
    assertEquals(Snapshots.Declarations.EMPTY, new Snapshots.Declarations(List.of(), List.of()));
    assertTrue(Snapshots.Declarations.EMPTY.isEmpty());
    assertEquals(
        m.snapshots(),
        new Snapshots.Declarations(m.snapshots().snapshots(), m.snapshots().tables()));
    assertEquals(
        m.snapshots().hashCode(),
        new Snapshots.Declarations(m.snapshots().snapshots(), m.snapshots().tables()).hashCode());
    assertNotEquals(m.snapshots(), "other");

    SnapshotLayout layout = SnapshotLayout.of(m, "Ir");
    assertFalse(layout.svmEnabled());
    assertEquals(2, layout.tables.size());
    assertEquals("Expr", layout.tables.get(0).table().name());
    assertEquals("Sym", layout.tables.get(1).table().name());
    assertNotNull(layout.tables.get(0).variant("Binary"));
    assertNull(layout.tables.get(0).variant("Missing"));
    assertNull(layout.table("Missing"));
    assertThrows(IllegalArgumentException.class, () -> SnapshotLayout.of(m, "Missing"));

    // Fingerprint ignores names, limits, svm flag, and target triple, and changes on layout edits.
    String fp = layout.fingerprint();
    assertEquals(16, fp.length());
    Module renamed =
        Dsl.parse(
            SCHEMA
                .replace("max_bytes=4096", "max_bytes=8192")
                .replace("max_rows=64", "max_rows=128")
                .replace("draft=true", "pinned=" + fp + " svm=true")
                .replace("aarch64-apple-darwin", "wasm32-unknown-unknown"));
    Validator.validate(renamed, true);
    assertEquals(fp, SnapshotLayout.of(renamed, "Ir").fingerprint());
    assertTrue(SnapshotLayout.of(renamed, "Ir").svmEnabled());

    // Canonical JSON includes snapshots only when declared.
    String json = SeamJson.canonical(renamed);
    assertTrue(json.contains("\"snapshots\": ["), json);
    assertTrue(json.contains("\"svm\":true"), json);
    String plainJson = SeamJson.canonical(Dsl.parse(HEAD + "opaque H\n"));
    assertFalse(plainJson.contains("\"snapshots\""), plainJson);

    // Changing variant tag or column changes fingerprint.
    Module changedTag = Dsl.parse(SCHEMA.replace("variant Binary tag=10", "variant Binary tag=11"));
    assertNotEquals(fp, SnapshotLayout.of(changedTag, "Ir").fingerprint());
  }

  @Test
  void generationModesAndCliDraftReporting(@TempDir Path dir) throws Exception {
    Module m = Dsl.parse(SCHEMA);
    var formatsOnlyOut = Generator.generate(m, true);
    assertTrue(formatsOnlyOut.containsKey("snapshots.rs"));
    assertTrue(formatsOnlyOut.containsKey("IrSnapshot.java"));
    assertTrue(formatsOnlyOut.containsKey("IrWriter.java"));
    assertTrue(formatsOnlyOut.containsKey("IrException.java"));
    assertFalse(formatsOnlyOut.containsKey("IrNativeSnapshot.java"));
    assertFalse(formatsOnlyOut.containsKey("seam.h"));

    // svm=true in a snapshots-only module emits IrNativeSnapshot.java
    Module withSvm = Dsl.parse(SCHEMA.replace("draft=true", "draft=true svm=true"));
    var svmOut = Generator.generate(withSvm, true);
    assertTrue(svmOut.containsKey("IrNativeSnapshot.java"));
    OwnershipTest.compileJava(
        svmOut,
        "MynaNativeConstants.java",
        "IrSnapshot.java",
        "IrNativeSnapshot.java",
        "IrWriter.java",
        "IrException.java");

    // Full module with an import defaults svmEnabled() to true unless svm=false
    Module full = Dsl.parse(SCHEMA + "import ping return=i32 error=no_failure\nend\n");
    assertFalse(full.formatsOnly());
    assertTrue(Generator.generate(full, true).containsKey("IrNativeSnapshot.java"));
    Module fullNoSvm =
        Dsl.parse(
            SCHEMA.replace("draft=true", "draft=true svm=false")
                + "import ping return=i32 error=no_failure\nend\n");
    assertFalse(Generator.generate(fullNoSvm, true).containsKey("IrNativeSnapshot.java"));

    // --rust-only on wasm32-unknown-unknown
    Path seamFile = dir.resolve("wasm.seam");
    Files.writeString(seamFile, SCHEMA.replace("aarch64-apple-darwin", "wasm32-unknown-unknown"));
    Path outDir = dir.resolve("out");
    var stdout = new ByteArrayOutputStream();
    var stderr = new ByteArrayOutputStream();
    int rc =
        Main.run(
            new String[] {
              "generate", seamFile.toString(), "--out", outDir.toString(), "--rust-only"
            },
            new PrintStream(stdout),
            new PrintStream(stderr));
    assertEquals(0, rc, stderr.toString());
    assertTrue(Files.isRegularFile(outDir.resolve("snapshots.rs")));
    assertTrue(stdout.toString().contains("draft snapshot Ir pinned="), stdout.toString());
  }

  @Test
  void parserAndValidatorRejectInvalidShapes() {
    List<String> badInputs =
        List.of(
            // Parser rejections
            "snapshot S version=1 magic=1 draft=true\n  unknown_dir x\nend\n",
            "row x table=T\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  limit max_bytes=64\n"
                + "  limit max_bytes=64\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  limit bad_key=64\n"
                + "  limit max_bytes=64\n"
                + "  limit max_rows=1\n"
                + "  limit max_strings=1\n"
                + "  root T\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  limit max_bytes=64\n"
                + "  limit max_rows=1\n"
                + "  root T\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  limit max_bytes=64\n"
                + "  limit max_rows=1\n"
                + "  limit max_strings=1\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  header a\n"
                + "  header b\n"
                + "  limit max_bytes=64\n"
                + "  limit max_rows=1\n"
                + "  limit max_strings=1\n"
                + "  root T\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n"
                + "  root A\n"
                + "  root B\n"
                + "  limit max_bytes=64\n"
                + "  limit max_rows=1\n"
                + "  limit max_strings=1\n"
                + "end\n",
            "snapshot S version=1 magic=1 draft=true\n  variant V tag=0\nend\n",
            "snapshot S version=1 magic=1 draft=true\n  string s\nend\n",
            "table T snapshot=S\n  limit max_bytes=64\nend\n",
            "table T snapshot=S\n  field x type=i32 offset=0\nend\n",
            // Validator rejections
            """
            snapshot S version=0 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=40
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=0
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header validate
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root Missing
            end
            """,
            """
            snapshot S version=1 magic=1
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 pinned=0000000000000000
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 pinned=badhex
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            snapshot S2 version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T2
            end
            table T snapshot=S
              field x type=i32
            end
            table T2 snapshot=S2
              field x type=i32
            end
            """,
            """
            table T snapshot=Unknown
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              variant V tag=1
                field x type=i32
              variant V2 tag=1
                field y type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field shared type=i32
              variant V tag=1
                field shared type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field bad type=usize
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field flag type=bool enum=Missing
            end
            """,
            """
            enum E type=u16
              value a = 1
            end
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=u8 enum=E
            end
            """,
            """
            flags F type=u16
              bit a = 0
            end
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=u8 flags=F
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              row r table=NoSuchTable
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              list xs type=bool
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field b type=bytes max=0
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table BadId snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field row type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field fn type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field hash_code type=i32
            end
            """,
            // BYTES generated name collisions (_offset / _length)
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field b type=bytes
              field b_offset type=i64
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field b type=bytes
              field b_length type=i32
            end
            """,
            // Java camelCase collisions across generatedNames in common and variant columns
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field b_1 type=bytes
              field b1_offset type=i64
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              variant V tag=1
                string s_1
                field s1_id type=i32
            end
            """,
            // Header word collisions with generated table accessors and reserved names
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header BadUpper
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header t_count
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header t_cursor
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header t_1_count
              root T1
            end
            table T1 snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header t
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header ts
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=1
              header pointer
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=2147483640
              limit max_rows=1
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=2147483648
              limit max_strings=1
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """,
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=1
              limit max_strings=2147483648
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """);
    for (String bad : badInputs) {
      assertThrows(
          IllegalArgumentException.class,
          () -> {
            Module mod = parse(bad);
            Validator.validate(mod, true);
          },
          bad);
    }
  }

  @Test
  void javaWriterMergerCursorsAndValidationRoundTrip(@TempDir Path dir) throws Exception {
    Module m = Dsl.parse(SCHEMA);
    var generated = Generator.generate(m, true);
    Path srcDir = dir.resolve("src");
    Path clsDir = Files.createDirectories(dir.resolve("classes"));
    var files = new ArrayList<String>();
    for (var entry : generated.entrySet()) {
      if (!entry.getKey().endsWith(".java")) continue;
      Path f = srcDir.resolve("fixture/snap/" + entry.getKey());
      Files.createDirectories(f.getParent());
      Files.writeString(f, entry.getValue());
      files.add(f.toString());
    }
    var compiler = ToolProvider.getSystemJavaCompiler();
    var args = new ArrayList<>(List.of("-proc:none", "-Werror", "-d", clsDir.toString()));
    args.addAll(files);
    assertEquals(0, compiler.run(null, null, null, args.toArray(String[]::new)));

    try (var loader = new URLClassLoader(new URL[] {clsDir.toUri().toURL()})) {
      Class<?> writerCls = loader.loadClass("fixture.snap.IrWriter");
      Class<?> snapCls = loader.loadClass("fixture.snap.IrSnapshot");
      Class<?> exCls = loader.loadClass("fixture.snap.IrException");
      Class<?> tagCls = loader.loadClass("fixture.snap.IrSnapshot$ExprTag");

      Object w1 = writerCls.getConstructor().newInstance();
      var stringFn = writerCls.getMethod("string", String.class);
      var reserveSym = writerCls.getMethod("reserveSym");
      var putSym =
          writerCls.getMethod(
              "putSym",
              int.class,
              int.class,
              int.class,
              short.class,
              long.class,
              int.class,
              int[].class,
              byte[].class,
              byte[].class,
              short[].class,
              int[].class,
              long[].class,
              float[].class,
              double[].class);
      var addLit =
          writerCls.getMethod(
              "addExpr_Lit",
              int.class,
              byte.class,
              short.class,
              float.class,
              double.class,
              long.class,
              boolean.class);
      var addBin =
          writerCls.getMethod(
              "addExpr_Binary",
              int.class,
              byte.class,
              short.class,
              float.class,
              double.class,
              byte.class,
              int.class,
              int.class);
      var addCall =
          writerCls.getMethod(
              "addExpr_Call",
              int.class,
              byte.class,
              short.class,
              float.class,
              double.class,
              int.class,
              int[].class);

      // Mutual reference: reserve Sym 0 first, create Call referencing Sym 0, then put Sym 0
      // referencing Call!
      int sMain = (int) stringFn.invoke(w1, "main");
      assertEquals(sMain, (int) stringFn.invoke(w1, "main")); // deduplicated!
      int sym0 = (int) reserveSym.invoke(w1);
      int lit0 = (int) addLit.invoke(w1, 10, (byte) -3, (short) -300, 1.5f, 2.5, 42L, true);
      int lit1 = (int) addLit.invoke(w1, 11, (byte) 4, (short) 400, -1.5f, -2.5, 8L, false);
      int bin = (int) addBin.invoke(w1, 12, (byte) 0, (short) 0, 0f, 0.0, (byte) 1, lit0, lit1);
      int call = (int) addCall.invoke(w1, 13, (byte) 1, (short) 2, 3f, 4.0, sym0, new int[] {bin});
      putSym.invoke(
          w1,
          sym0,
          sMain,
          -1,
          (short) 0b11,
          Long.MIN_VALUE,
          call,
          new int[] {sym0},
          new byte[] {1, 2, 3},
          new byte[] {-1, 2},
          new short[] {1000, 2000},
          new int[] {10, 20},
          new long[] {100L, 200L},
          new float[] {0.5f},
          new double[] {9.25});

      // Worker shard w2 merged into w1
      Object w2 = writerCls.getConstructor().newInstance();
      int sHelper = (int) stringFn.invoke(w2, "helper");
      int sDupMain = (int) stringFn.invoke(w2, "main");
      int w2Lit = (int) addLit.invoke(w2, 99, (byte) 1, (short) 1, 0f, 0.0, 777L, true);
      int w2Sym =
          (int)
              writerCls
                  .getMethod(
                      "addSym",
                      int.class,
                      int.class,
                      short.class,
                      long.class,
                      int.class,
                      int[].class,
                      byte[].class,
                      byte[].class,
                      short[].class,
                      int[].class,
                      long[].class,
                      float[].class,
                      double[].class)
                  .invoke(
                      w2,
                      sHelper,
                      sDupMain,
                      (short) 1,
                      0L,
                      w2Lit,
                      new int[0],
                      new byte[0],
                      new byte[0],
                      new short[0],
                      new int[0],
                      new long[0],
                      new float[0],
                      new double[0]);
      Object remap = writerCls.getMethod("merge", writerCls).invoke(w1, w2);
      int relocatedSym = (int) remap.getClass().getMethod("sym", int.class).invoke(remap, w2Sym);
      assertEquals(1, relocatedSym);
      assertEquals(
          sMain, (int) remap.getClass().getMethod("string", int.class).invoke(remap, sDupMain));

      var finishSym = writerCls.getMethod("finishSym", int.class, int.class);
      byte[] frame = (byte[]) finishSym.invoke(w1, 7, relocatedSym);
      assertEquals(0, frame.length % 8);

      // Slice read via Bytes (with non-zero base offset!)
      byte[] padded = new byte[frame.length + 16];
      System.arraycopy(frame, 0, padded, 5, frame.length);
      IntPredicate accept7 = v -> v == 7;
      Object bytesView =
          snapCls
              .getMethod("fromBytes", byte[].class, int.class, int.class, IntPredicate.class)
              .invoke(null, padded, 5, frame.length, accept7);
      assertEquals(5, bytesView.getClass().getMethod("baseOffset").invoke(bytesView));
      assertArrayEquals(
          frame, (byte[]) bytesView.getClass().getMethod("toByteArray").invoke(bytesView));

      // Segment read via Arena
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment seg =
            (MemorySegment)
                writerCls
                    .getMethod("finishSymSegment", Arena.class, int.class, int.class)
                    .invoke(w1, arena, 7, relocatedSym);
        Object segView =
            snapCls
                .getMethod("fromSegment", MemorySegment.class, IntPredicate.class)
                .invoke(null, seg, accept7);

        for (Object view : List.of(bytesView, segView)) {
          assertEquals(7, view.getClass().getMethod("apiLevel").invoke(view));
          assertEquals(1, view.getClass().getMethod("rootTable").invoke(view));
          assertEquals(1, view.getClass().getMethod("rootRow").invoke(view));
          assertEquals(2, view.getClass().getMethod("symCount").invoke(view));
          assertEquals(5, view.getClass().getMethod("exprCount").invoke(view));
          assertEquals("main", view.getClass().getMethod("sym_name", int.class).invoke(view, 0));
          assertNull(view.getClass().getMethod("sym_doc", int.class).invoke(view, 0));
          assertEquals("main", view.getClass().getMethod("sym_doc", int.class).invoke(view, 1));
          assertArrayEquals(
              new byte[] {1, 2, 3},
              (byte[]) view.getClass().getMethod("sym_payload", int.class).invoke(view, 0));

          // Cursor traversal over sum-table Expr
          Object cur = view.getClass().getMethod("exprCursor").invoke(view);
          var next = cur.getClass().getMethod("next");
          var tag = cur.getClass().getMethod("tag");
          var tagEnum = cur.getClass().getMethod("tagEnum");
          var tags = new ArrayList<Integer>();
          while ((boolean) next.invoke(cur)) {
            tags.add((int) tag.invoke(cur));
            assertNotNull(tagEnum.invoke(cur));
          }
          assertEquals(List.of(0, 0, 10, 20, 0), tags);

          // Seeking to row 2 (Binary) and reading variant field
          cur.getClass().getMethod("seek", int.class).invoke(cur, 2);
          assertEquals((byte) 1, cur.getClass().getMethod("binary_op").invoke(cur));
          // Reading Lit column on Binary row throws IllegalStateException
          var wrongVariant =
              assertThrows(
                  InvocationTargetException.class,
                  () -> cur.getClass().getMethod("lit_number").invoke(cur));
          assertTrue(wrongVariant.getCause() instanceof IllegalStateException);
        }

        // Peek check
        Object peek = snapCls.getMethod("peekSegment", MemorySegment.class).invoke(null, seg);
        assertEquals(7, peek.getClass().getMethod("totalRows").invoke(peek));
      }

      // HeaderRejected check
      var checkBytes =
          snapCls.getMethod("checkBytes", byte[].class, int.class, int.class, IntPredicate.class);
      int[] rejected =
          (int[]) checkBytes.invoke(null, frame, 0, frame.length, (IntPredicate) (v -> false));
      assertNotNull(rejected);
      assertEquals(6, rejected[0]); // ERR_HEADER_REJECTED

      // Corrupt magic -> ERR_BAD_MAGIC (2)
      byte[] badMagic = frame.clone();
      badMagic[0] ^= 1;
      var thrown =
          assertThrows(
              InvocationTargetException.class,
              () ->
                  snapCls
                      .getMethod("fromBytes", byte[].class, IntPredicate.class)
                      .invoke(null, badMagic, accept7));
      assertTrue(exCls.isInstance(thrown.getCause()));
      assertEquals("BadMagic", exCls.getMethod("kindName").invoke(thrown.getCause()));

      // Unfilled reservation rejected on finish
      Object wUnfilled = writerCls.getConstructor().newInstance();
      reserveSym.invoke(wUnfilled);
      var wErr =
          assertThrows(InvocationTargetException.class, () -> finishSym.invoke(wUnfilled, 1, 0));
      assertEquals("UnfilledReservation", exCls.getMethod("kindName").invoke(wErr.getCause()));
    }
  }

  @Test
  void singleRootNoHeaderSnapshotAndEmptyVariant(@TempDir Path dir) throws Exception {
    String simpleSchema =
        HEAD
            + """
            snapshot Simple version=1 magic=0x534d5031 draft=true svm=true
              limit max_bytes=1024
              limit max_rows=16
              limit max_strings=8
              root Entry
            end
            table Entry snapshot=Simple
              field b_u8 type=u8
              field w_u32 type=u32
              field q_u64 type=u64
              variant Empty tag=0
              variant Named tag=1
                string label
            end
            """;
    Module m = Dsl.parse(simpleSchema);
    Validator.validate(m, true);
    var generated = Generator.generate(m, true);
    assertTrue(generated.containsKey("SimpleNativeSnapshot.java"));
    assertTrue(generated.get("snapshots.rs").contains("pub fn finish(&self, root: EntryId)"));
    OwnershipTest.compileJava(
        generated,
        "SimpleSnapshot.java",
        "SimpleNativeSnapshot.java",
        "SimpleWriter.java",
        "SimpleException.java");

    Path srcDir = dir.resolve("src");
    Path clsDir = Files.createDirectories(dir.resolve("classes"));
    var files = new ArrayList<String>();
    for (String name :
        List.of("SimpleSnapshot.java", "SimpleWriter.java", "SimpleException.java")) {
      Path f = srcDir.resolve("fixture/snap/" + name);
      Files.createDirectories(f.getParent());
      Files.writeString(f, generated.get(name));
      files.add(f.toString());
    }
    var compiler = ToolProvider.getSystemJavaCompiler();
    var args = new ArrayList<>(List.of("-proc:none", "-Werror", "-d", clsDir.toString()));
    args.addAll(files);
    assertEquals(0, compiler.run(null, null, null, args.toArray(String[]::new)));

    try (var loader = new URLClassLoader(new URL[] {clsDir.toUri().toURL()})) {
      Class<?> writerCls = loader.loadClass("fixture.snap.SimpleWriter");
      Class<?> snapCls = loader.loadClass("fixture.snap.SimpleSnapshot");
      Object w = writerCls.getConstructor().newInstance();
      int r0 =
          (int)
              writerCls
                  .getMethod("addEntry_Empty", byte.class, int.class, long.class)
                  .invoke(w, (byte) 7, 42, 99L);
      int s = (int) writerCls.getMethod("string", String.class).invoke(w, "leaf");
      int r1 = (int) writerCls.getMethod("reserveEntry").invoke(w);
      writerCls
          .getMethod("putEntry_Named", int.class, byte.class, int.class, long.class, int.class)
          .invoke(w, r1, (byte) 8, 43, 100L, s);

      byte[] bytes = (byte[]) writerCls.getMethod("finish", int.class).invoke(w, r0);
      assertNull(
          snapCls
              .getMethod("checkBytes", byte[].class, int.class, int.class)
              .invoke(null, bytes, 0, bytes.length));
      Object vBytes = snapCls.getMethod("fromBytes", byte[].class).invoke(null, (Object) bytes);
      assertEquals(2, vBytes.getClass().getMethod("entryCount").invoke(vBytes));

      try (Arena arena = Arena.ofConfined()) {
        MemorySegment seg =
            (MemorySegment)
                writerCls.getMethod("finishSegment", Arena.class, int.class).invoke(w, arena, r1);
        assertNull(snapCls.getMethod("checkSegment", MemorySegment.class).invoke(null, seg));
        Object vSeg = snapCls.getMethod("fromSegment", MemorySegment.class).invoke(null, seg);
        assertEquals(
            "leaf", vSeg.getClass().getMethod("entry_Named_label", int.class).invoke(vSeg, 1));
      }
    }
  }

  @Test
  void programmaticBoundsEnumSortAndValidationHardening(@TempDir Path dir) throws Exception {
    Module base =
        parse(
            """
            snapshot S version=1 magic=1 draft=true
              limit max_bytes=64
              limit max_rows=4
              limit max_strings=0
              root T
            end
            table T snapshot=S
              field x type=i32
            end
            """);
    Validator.validate(base, true);
    Snapshots.Snapshot ok = base.snapshots().snapshots().get(0);
    List<Snapshots.Snapshot> badProgrammatic =
        List.of(
            new Snapshots.Snapshot("S", 0L, 1L, null, true, null, ok.limits(), null, ok.roots()),
            new Snapshots.Snapshot("S", -1L, 1L, null, true, null, ok.limits(), null, ok.roots()),
            new Snapshots.Snapshot(
                "S", 0x1_0000_0000L, 1L, null, true, null, ok.limits(), null, ok.roots()),
            new Snapshots.Snapshot("S", 1L, -1L, null, true, null, ok.limits(), null, ok.roots()),
            new Snapshots.Snapshot(
                "S", 1L, 0x1_0000_0000L, null, true, null, ok.limits(), null, ok.roots()),
            new Snapshots.Snapshot(
                "S",
                1L,
                1L,
                null,
                true,
                null,
                new Snapshots.Limits(64L, 4L, -1L),
                null,
                ok.roots()),
            new Snapshots.Snapshot(
                "S",
                1L,
                1L,
                null,
                true,
                null,
                new Snapshots.Limits(64L, 4L, Integer.MAX_VALUE + 1L),
                null,
                ok.roots()));
    for (Snapshots.Snapshot s : badProgrammatic) {
      Module badMod =
          new Module(
              base.name(),
              base.abiVersion(),
              base.targetTriple(),
              base.javaPackage(),
              base.javaClass(),
              base.opaqueTypes(),
              base.structs(),
              base.callbacks(),
              base.functions(),
              base.resources(),
              base.borrows(),
              base.nativeConfig(),
              base.truffleConfig(),
              base.constants(),
              base.enums(),
              base.flagSets(),
              base.abiDeclared(),
              base.rustBinding(),
              base.persisted(),
              new Snapshots.Declarations(List.of(s), base.snapshots().tables()));
      assertThrows(IllegalArgumentException.class, () -> Validator.validate(badMod, true));
    }

    // Enum values spanning >= 16 and negative signed i8/i64 across Rust and Java.
    String enumSchema =
        HEAD
            + """
            enum WideSpanOp type=u8
              value zero = 0
              value two = 2
              value ten = 10
              value sixteen = 16
              value twenty = 20
            end
            enum SignedByte type=i8
              value neg_sixteen = -16
              value minus_one = -1
              value zero = 0
              value two = 2
              value sixteen = 16
            end
            enum SignedQuad type=i64
              value min_mark = -9223372036854775808
              value minus_twenty = -20
              value minus_one = -1
              value zero = 0
              value two = 2
              value sixteen = 16
            end
            snapshot Guard version=1 magic=0x47524431 draft=true
              limit max_bytes=120
              limit max_rows=10
              limit max_strings=0
              root Rec
            end
            table Rec snapshot=Guard
              field op type=u8 enum=WideSpanOp
              field sb type=i8 enum=SignedByte
              field sq type=i64 enum=SignedQuad
              rows links table=Rec max=4
            end
            """;
    Module m = Dsl.parse(enumSchema);
    Validator.validate(m, true);
    var generated = Generator.generate(m, true);
    String rust = generated.get("snapshots.rs");
    assertTrue(rust.contains("Check::Enum(&[0x0, 0x2, 0xa, 0x10, 0x14])"), rust);
    assertTrue(rust.contains("Check::Enum(&[0x0, 0x2, 0x10, 0xf0, 0xff])"), rust);
    assertTrue(
        rust.contains(
            "Check::Enum(&[0x0, 0x2, 0x10, 0x8000000000000000, 0xffffffffffffffec,"
                + " 0xffffffffffffffff])"),
        rust);

    Path srcDir = dir.resolve("src");
    Path clsDir = Files.createDirectories(dir.resolve("classes"));
    var files = new ArrayList<String>();
    for (var entry : generated.entrySet()) {
      if (!entry.getKey().endsWith(".java")) continue;
      Path f = srcDir.resolve("fixture/snap/" + entry.getKey());
      Files.createDirectories(f.getParent());
      Files.writeString(f, entry.getValue());
      files.add(f.toString());
    }
    var compiler = ToolProvider.getSystemJavaCompiler();
    var args = new ArrayList<>(List.of("-proc:none", "-Werror", "-d", clsDir.toString()));
    args.addAll(files);
    assertEquals(0, compiler.run(null, null, null, args.toArray(String[]::new)));

    try (var loader = new URLClassLoader(new URL[] {clsDir.toUri().toURL()})) {
      Class<?> writerCls = loader.loadClass("fixture.snap.GuardWriter");
      Class<?> snapCls = loader.loadClass("fixture.snap.GuardSnapshot");
      Class<?> exCls = loader.loadClass("fixture.snap.GuardException");
      var addRec = writerCls.getMethod("addRec", byte.class, byte.class, long.class, int[].class);
      var finish = writerCls.getMethod("finish", int.class);

      // Valid >= 16 and negative signed enum values round-trip cleanly.
      Object w = writerCls.getConstructor().newInstance();
      int r0 = (int) addRec.invoke(w, (byte) 16, (byte) -16, Long.MIN_VALUE, new int[0]);
      int r1 = (int) addRec.invoke(w, (byte) 20, (byte) -1, -20L, new int[] {r0});
      int r2 = (int) addRec.invoke(w, (byte) 2, (byte) 16, 16L, new int[] {r0, r1});
      // wait: 3 rows * 24 stride = 72 + 56 header/dir + 16 refs = 144 > 120 -> TooLarge!
      // Verify tableByteLen > maxBytes check BEFORE packing when 6 rows * 24 = 144 > 120:
      addRec.invoke(w, (byte) 0, (byte) 0, 0L, new int[0]);
      addRec.invoke(w, (byte) 0, (byte) 0, 0L, new int[0]);
      addRec.invoke(w, (byte) 0, (byte) 0, 0L, new int[0]);
      var tooLarge = assertThrows(InvocationTargetException.class, () -> finish.invoke(w, r0));
      assertEquals("TooLarge", exCls.getMethod("kindName").invoke(tooLarge.getCause()));

      // Unlisted enum values rejected on write.
      var badSignedByte =
          assertThrows(
              InvocationTargetException.class,
              () -> addRec.invoke(w, (byte) 16, (byte) -2, 0L, new int[0]));
      assertEquals("BadValue", exCls.getMethod("kindName").invoke(badSignedByte.getCause()));
      var badSignedQuad =
          assertThrows(
              InvocationTargetException.class,
              () -> addRec.invoke(w, (byte) 16, (byte) -1, -2L, new int[0]));
      assertEquals("BadValue", exCls.getMethod("kindName").invoke(badSignedQuad.getCause()));

      // Fit within max_bytes=120 with 2 rows (56 + 8 refs + 48 rows = 112 <= 120).
      Object w2 = writerCls.getConstructor().newInstance();
      int a0 = (int) addRec.invoke(w2, (byte) 16, (byte) -16, Long.MIN_VALUE, new int[0]);
      addRec.setAccessible(true);
      int a1 = (int) addRec.invoke(w2, (byte) 20, (byte) -1, -20L, new int[] {a0});
      byte[] validBytes = (byte[]) finish.invoke(w2, a1);
      Object view = snapCls.getMethod("fromBytes", byte[].class).invoke(null, (Object) validBytes);
      assertEquals((byte) 16, view.getClass().getMethod("rec_op", int.class).invoke(view, 0));
      assertEquals((byte) -16, view.getClass().getMethod("rec_sb", int.class).invoke(view, 0));
      assertEquals(Long.MIN_VALUE, view.getClass().getMethod("rec_sq", int.class).invoke(view, 0));
      assertEquals((byte) 20, view.getClass().getMethod("rec_op", int.class).invoke(view, 1));
      assertEquals((byte) -1, view.getClass().getMethod("rec_sb", int.class).invoke(view, 1));
      assertEquals(-20L, view.getClass().getMethod("rec_sq", int.class).invoke(view, 1));

      // Aliased K_ROWS slice rejected with BadPool: build a 2-row frame where both have cnt=1,
      // then patch row 1's K_ROWS offset to 0 (aliasing row 0's slice).
      Object wAlias = writerCls.getConstructor().newInstance();
      int x0 = (int) writerCls.getMethod("reserveRec").invoke(wAlias);
      int x1 = (int) addRec.invoke(wAlias, (byte) 2, (byte) 2, 2L, new int[] {x0});
      writerCls
          .getMethod("putRec", int.class, byte.class, byte.class, long.class, int[].class)
          .invoke(wAlias, x0, (byte) 16, (byte) 16, 16L, new int[] {x1});
      byte[] twoSlices = (byte[]) finish.invoke(wAlias, x0);
      // Layout: 48 header + 8 dir + 8 refs = 64 table_starts[0]; Rec stride=24, links at +16..24.
      byte[] aliased = twoSlices.clone();
      ByteBuffer.wrap(aliased).order(ByteOrder.LITTLE_ENDIAN).putInt(64 + 24 + 16, 0);
      int[] aliasErr =
          (int[])
              snapCls
                  .getMethod("checkBytes", byte[].class, int.class, int.class)
                  .invoke(null, aliased, 0, aliased.length);
      assertNotNull(aliasErr);
      assertEquals("BadPool", snapCls.getMethod("errorName", int.class).invoke(null, aliasErr[0]));
      assertEquals(1, aliasErr[2]);

      // peekBytes bounds tc (> 4096 -> BadHeader at 44) and saturates totalRows to
      // Integer.MAX_VALUE.
      byte[] hugeTc = twoSlices.clone();
      ByteBuffer.wrap(hugeTc).order(ByteOrder.LITTLE_ENDIAN).putInt(44, 4097);
      var peekBadTc =
          assertThrows(
              InvocationTargetException.class,
              () -> snapCls.getMethod("peekBytes", byte[].class).invoke(null, (Object) hugeTc));
      assertEquals("BadHeader", exCls.getMethod("kindName").invoke(peekBadTc.getCause()));
      assertEquals(44L, exCls.getMethod("offset").invoke(peekBadTc.getCause()));

      byte[] saturated = new byte[48 + 16];
      ByteBuffer sb = ByteBuffer.wrap(saturated).order(ByteOrder.LITTLE_ENDIAN);
      sb.putInt(0, 0x47524431);
      sb.putInt(4, 1);
      sb.putInt(44, 2);
      sb.putInt(48, 0x7FFF_FFFF);
      sb.putInt(56, 100);
      Object peekSat =
          snapCls.getMethod("peekBytes", byte[].class).invoke(null, (Object) saturated);
      assertEquals(Integer.MAX_VALUE, peekSat.getClass().getMethod("totalRows").invoke(peekSat));
    }
  }
}
