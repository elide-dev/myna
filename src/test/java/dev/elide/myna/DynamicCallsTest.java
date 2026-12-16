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
      assertEquals(
          8 * masks, java.lines().filter(line -> line.contains("@InvokeCFunctionPointer")).count());
      assertEquals(2 * masks, java.lines().filter(line -> line.contains("NO_TRANSITION")).count());
      assertFalse(java.contains("truffle"));
      String properties =
          files.get("META-INF/native-image/fixture.DynCall/native-image.properties");
      assertTrue(properties.contains("fixture.DynCall$Plan$Adapter"));
      assertFalse(properties.contains("ForeignUpcallSlots"));
      assertFalse(java.contains("static final long ADDRESS"));
    }
    var subset = DynamicCalls.read(SOURCE.replace("0 8 32", "8"), Optional.empty()).orElseThrow();
    assertFalse(subset.generate().get("DynCall.java").contains("NO_TRANSITION"));
    assertTrue(seen.add(subset.fingerprint()));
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
