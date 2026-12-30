// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.backend.DynamicCalls;
import dev.elide.myna.cli.Main;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DynamicCallsTest {
  private static final String SOURCE =
      """
      # Scalar stubs for runtime signatures
      module dc kind=dyncall target=aarch64-apple-darwin java_package=fixture java_class=DynCall abi=1
      stack_words 0 8 32
      end
      """;

  @Test
  void scalarCaptureIsOptionalAndUsesOneNativeInterval() {
    var plain = DynamicCalls.read(SOURCE, Optional.empty()).orElseThrow();
    var files = plain.generate();
    String metadata = "META-INF/native-image/fixture.DynCall/native-image.properties";
    assertFalse(files.get("DynCall.java").contains("callCaptured"));
    assertFalse(files.get("DynCall.java").contains("errnoLocation"));
    assertFalse(files.get(metadata).contains("JavaArgs"));
    for (String target :
        List.of(
            "aarch64-apple-darwin",
            "aarch64-unknown-linux-gnu",
            "x86_64-unknown-linux-gnu",
            "x86_64-unknown-linux-musl")) {
      var calls =
          DynamicCalls.read(SOURCE.replace("abi=1", "capture=errno"), Optional.of(target))
              .orElseThrow();
      assertNotEquals(plain.fingerprint(), calls.fingerprint());
      files = calls.generate();
      assertFalse(files.containsKey("DynCall-helpers.c"));
      assertTrue(files.get(metadata).contains("com.oracle.svm.core.nodes"));
      String code = files.get("DynCall.java");
      assertTrue(code.contains(target.contains("darwin") ? "__error" : "__errno_location"));
      assertTrue(code.contains("public long callCaptured("));
      assertEquals(
          target.startsWith("x86_64") ? 15 : 17,
          code.lines().filter(l -> l.contains("public long callWordsCaptured(")).count());
      assertTrue(code.contains("if(exact) return capturedWords("));
      assertTrue(code.contains("switch(raw.length)"));
      assertTrue(
          code.contains(
              "case 1 -> (site&1)!=0 ? inside4098(raw[0],address,errorAddress,restore) :"
                  + " transition4098("));
      int spill = target.startsWith("x86_64") ? 7 : 9;
      assertTrue(code.contains("case " + spill + " -> transition" + (4096 + 2 * spill) + "("));
      assertFalse(code.contains("case 33 -> inside32("));
      int begin = code.indexOf("private static long transition4098(");
      int enter = code.indexOf("CFunctionPrologueNode.", begin);
      int call = code.indexOf("inside4098(", enter);
      int exit = code.indexOf("CFunctionEpilogueNode.", call);
      assertTrue(begin > 0 && begin < enter && enter < call && call < exit);
    }
  }

  @Test
  void supportedShapes() {
    var seen = new java.util.HashSet<String>();
    for (String target :
        List.of(
            "x86_64-unknown-linux-gnu",
            "x86_64-unknown-linux-musl",
            "aarch64-unknown-linux-gnu",
            "aarch64-apple-darwin",
            "x86_64-pc-windows-msvc")) {
      var calls = DynamicCalls.read(SOURCE, Optional.of(target)).orElseThrow();
      var files = calls.generate();
      assertTrue(seen.add(calls.fingerprint()));
      assertTrue(files.get("seam.json").contains(target));
      String java = files.get("DynCall.java");
      int masks = target.contains("windows") ? 16 : 1;
      int arities = target.contains("windows") ? 5 : target.startsWith("x86") ? 7 : 9;
      assertTrue(
          java.contains("case 4098 -> ((Site4098) WordFactory.pointer(address)).call(a[0]);"));
      assertTrue(
          java.contains("case 4099 -> ((Site4099) WordFactory.pointer(address)).call(a[0]);"));
      assertEquals(
          arities + 8,
          java.lines().filter(line -> line.contains("public long callWords(")).count());
      assertEquals(
          arities,
          java.lines()
              .filter(line -> line.contains("@com.oracle.svm.shared.Uninterruptible"))
              .count());
      assertEquals(
          8 * masks + 2 * arities + 8,
          java.lines().filter(line -> line.contains("@InvokeCFunctionPointer")).count());
      assertEquals(
          2 * masks + arities, java.lines().filter(line -> line.contains("NO_TRANSITION")).count());
      assertFalse(java.contains("truffle"));
      String properties =
          files.get("META-INF/native-image/fixture.DynCall/native-image.properties");
      assertTrue(properties.contains("-H:CodeAlignment=64"), target);
      assertTrue(properties.contains("fixture.DynCall$Plan$Adapter"));
      assertFalse(properties.contains("ForeignUpcallSlots"));
      assertFalse(java.contains("static final long ADDRESS"));
    }
    var subset = DynamicCalls.read(SOURCE.replace("0 8 32", "8"), Optional.empty()).orElseThrow();
    String stackOnly = subset.generate().get("DynCall.java");
    assertFalse(stackOnly.contains("NO_TRANSITION"));
    assertFalse(stackOnly.contains("com.oracle.svm.shared"));
    assertEquals(
        8, stackOnly.lines().filter(line -> line.contains("public long callWords(")).count());
    assertFalse(stackOnly.contains("invokeRegisters"));
    assertTrue(stackOnly.contains("return invokeSpill(site,address,raw);"));
    String sysvStack =
        DynamicCalls.read(SOURCE.replace("0 8 32", "8"), Optional.of("x86_64-unknown-linux-gnu"))
            .orElseThrow()
            .generate()
            .get("DynCall.java");
    assertTrue(sysvStack.contains("return invokeSpill(address,raw);"));
    assertTrue(sysvStack.contains("switch (a.length)"));
    assertTrue(sysvStack.contains("case 7 -> ((Site4110)"));
    assertTrue(sysvStack.contains("case 14 -> ((Site4124)"));
    String registersOnly =
        DynamicCalls.read(SOURCE.replace("0 8 32", "0"), Optional.empty())
            .orElseThrow()
            .generate()
            .get("DynCall.java");
    assertFalse(registersOnly.contains("invokeSpill"));
    assertTrue(registersOnly.contains("return invokeRegisters(site,address,raw);"));
    String wideOnly =
        DynamicCalls.read(SOURCE.replace("0 8 32", "32"), Optional.empty())
            .orElseThrow()
            .generate()
            .get("DynCall.java");
    assertFalse(wideOnly.contains("callWords("));
    assertFalse(wideOnly.contains("invokeSpill"));
    assertFalse(wideOnly.contains("invokeRegisters"));
    assertTrue(seen.add(subset.fingerprint()));
  }

  @Test
  void helpersAndSlots() throws Exception {
    String extended = SOURCE.replace("end", "slots count=16384\nhelpers struct16 long_double\nend");
    var seen = new java.util.HashSet<String>();
    for (String target :
        List.of(
            "x86_64-unknown-linux-gnu",
            "x86_64-unknown-linux-musl",
            "aarch64-unknown-linux-gnu",
            "aarch64-apple-darwin",
            "x86_64-pc-windows-msvc")) {
      var calls = DynamicCalls.read(extended, Optional.of(target)).orElseThrow();
      var files = calls.generate();
      assertTrue(seen.add(calls.fingerprint()));
      assertTrue(files.get("seam.json").contains("\"helpers\":[\"struct16\",\"long_double\"]"));
      assertTrue(
          files
              .get("META-INF/native-image/fixture.DynCall/native-image.properties")
              .contains("-H:ForeignUpcallSlots=16384"));
      assertTrue(
          files
              .get("DynCall-helpers.c")
              .contains("myna_dc_" + calls.fingerprint().substring(0, 24) + "_8"));
      assertTrue(files.get("DynCall.java").contains("class RecordPlan"));
      if (target.contains("windows")) {
        assertTrue(files.get("DynCall-helpers.c").contains("(*)(double, ...)"));
        assertTrue(files.get("DynCall.java").contains("invokeHelperLeaf"));
        assertFalse(files.get("DynCall.java").contains("requires duplicate register adapter"));
        OwnershipTest.compileJava(files, "DynCall.java");
      }
    }
    for (String mode : List.of("last_error", "wsa", "errno")) {
      String header = extended.replace("abi=1", "capture=" + mode);
      var windows = DynamicCalls.read(header, Optional.of("x86_64-pc-windows-msvc")).orElseThrow();
      assertTrue(seen.add(windows.fingerprint()));
      assertTrue(
          windows.generate().get("DynCall.java").contains("decode(bytes,lookup,\"" + mode + "\")"));
      if (!mode.equals("errno"))
        assertThrows(
            IllegalArgumentException.class, () -> DynamicCalls.read(header, Optional.empty()));
    }
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DynamicCalls.read(
                SOURCE.replace("abi=1", "capture=errno"), Optional.of("x86_64-pc-windows-msvc")));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DynamicCalls.read(
                extended.replace("abi=1", "capture=bogus"), Optional.of("x86_64-pc-windows-msvc")));
    var smaller =
        DynamicCalls.read(
                extended
                    .replace(" long_double", "")
                    .replace("16384", "1")
                    .replace("abi=1", "truffle_cells=true"),
                Optional.empty())
            .orElseThrow();
    assertTrue(seen.add(smaller.fingerprint()));
    assertTrue(smaller.generate().get("DynCall.java").contains("class RecordCallNode"));
    for (String invalid :
        List.of("slots count=0", "slots count=4", "helpers invalid", "helpers struct16")) {
      String source =
          SOURCE.replace(
              "end", invalid + (invalid.endsWith("4") || invalid.endsWith("16") ? "" : "\nend"));
      assertThrows(
          IllegalArgumentException.class, () -> DynamicCalls.read(source, Optional.empty()));
    }
  }

  @Test
  void guestCoercionIsOptIn() {
    String truffle = SOURCE.replace("abi=1", "truffle_cells=true");
    String init =
        DynamicCalls.read(truffle, Optional.empty())
            .orElseThrow()
            .generate()
            .get("META-INF/native-image/fixture.DynCall/native-image.properties");
    assertTrue(init.contains("fixture.DynCall$Site4097"));
    assertTrue(init.contains("fixture.DynCall$Site4113"));
    assertFalse(init.contains("fixture.DynCall$Site4115"));
    assertFalse(
        DynamicCalls.read(truffle, Optional.empty())
            .orElseThrow()
            .generate()
            .get("DynCall.java")
            .contains("dev.elide.myna.truffle"));
    for (String policy : List.of("strict", "wrap")) {
      var calls =
          DynamicCalls.read(
                  truffle.replace(
                      "truffle_cells=true", "truffle_cells=true truffle_coercion=" + policy),
                  Optional.empty())
              .orElseThrow();
      var source = calls.generate();
      assertTrue(
          source
              .get("DynCall.java")
              .contains("CoercionPolicy." + policy.toUpperCase(java.util.Locale.ROOT)));
      assertTrue(source.get("DynCall.java").contains("executeGuest("));
      assertTrue(source.get("seam.json").contains("\"truffle_coercion\":\"" + policy + "\""));
    }
    for (String header :
        List.of("truffle_coercion=strict", "truffle_cells=true truffle_coercion=bad")) {
      assertThrows(
          IllegalArgumentException.class,
          () -> DynamicCalls.read(SOURCE.replace("abi=1", header), Optional.empty()));
    }
  }

  @Test
  void bindingsNamedNumberCompile() throws Exception {
    var source = SOURCE.replace("java_class=DynCall", "java_class=Number");
    var calls = DynamicCalls.read(source, Optional.empty()).orElseThrow();
    OwnershipTest.compileJava(calls.generate(), "Number.java");
  }

  @Test
  void rejectsInvalidShapes() {
    for (String source :
        List.of(
            SOURCE.replace("dc ", "0dc "),
            SOURCE.replace("fixture", "int"),
            SOURCE.replace("DynCall", "Plan"),
            SOURCE.replace("DynCall", "Scalar"),
            SOURCE.replace("DynCall", "Shape"),
            SOURCE.replace("DynCall", "CallbackContext"),
            SOURCE.replace("DynCall", "RawCallback"),
            SOURCE.replace("DynCall", "yield!"),
            SOURCE.replace("abi=1", "abi=2"),
            SOURCE.replace("abi=1", "abi=1 abi=1"),
            SOURCE.replace("abi=1", "truffle_cells=bad"),
            SOURCE.replace("abi=1", "slots=2"),
            SOURCE.replace("abi=1", "abi"),
            SOURCE.replace("aarch64-apple-darwin", "mips"),
            SOURCE.replace("stack_words", "words"),
            SOURCE.replace("0 8 32", "0 0"),
            SOURCE.replace("0 8 32", "1"),
            SOURCE.replace("0 8 32", ""),
            SOURCE.replace("end", ""),
            SOURCE.replace("end", "other"),
            SOURCE + "end\n",
            SOURCE.substring(0, SOURCE.indexOf("stack_words"))))
      assertThrows(
          IllegalArgumentException.class,
          () -> DynamicCalls.read(source, Optional.empty()),
          source);
    assertTrue(DynamicCalls.read("", Optional.empty()).isEmpty());
  }

  @Test
  void commands(@TempDir Path dir) throws IOException {
    Path input = dir.resolve("dc.seam");
    Files.writeString(input, SOURCE.replace("abi=1", "truffle_cells=true"));
    var args = new String[] {"generate", input.toString(), "--out", dir.toString()};
    assertEquals(0, Main.run(args, System.out, System.err));
    assertTrue(Files.readString(dir.resolve("DynCall.java")).contains("class DynCallNode"));
    assertEquals(0, Main.run(new String[] {"validate", input.toString()}, System.out, System.err));
    var check = java.util.Arrays.copyOf(args, 5);
    check[4] = "--check";
    assertEquals(0, Main.run(check, System.out, System.err));
    Files.writeString(dir.resolve("seam.json"), "changed");
    assertEquals(1, Main.run(check, System.out, System.err));
    for (String[] bad :
        List.of(
            new String[] {"generate", input.toString()},
            new String[] {"generate", input.toString(), "--jni"},
            new String[] {"generate", input.toString(), "--rust-only"},
            new String[] {"generate", input.toString(), "--constants-only", "fixture"},
            new String[] {"validate", input.toString(), "--targets", "one,two"},
            new String[] {"validate", input.toString(), "--check"},
            new String[] {"validate", input.toString(), "--out", dir.toString()}))
      assertEquals(2, Main.run(bad, System.out, System.err));
  }
}
