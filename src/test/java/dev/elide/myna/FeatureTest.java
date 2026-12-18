// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.cli.Main;
import dev.elide.myna.nativeimage.MynaFeature;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FeatureTest {
  @TempDir Path temp;

  private static final String DYNCALL =
      """
      module dc kind=dyncall target=aarch64-apple-darwin java_package=fixture java_class=DynCall abi=1 truffle_cells=true
      stack_words 0 8 32
      end
      """;

  @Test
  void exportsDescriptorsFromExplicitInput() throws Exception {
    String oldInput = System.getProperty("myna.input"),
        oldOutput = System.getProperty("myna.output");
    try {
      System.clearProperty("myna.input");
      System.clearProperty("myna.output");
      var feature = new MynaFeature();
      assertThrows(IllegalArgumentException.class, () -> feature.beforeAnalysis(null));
      System.setProperty("myna.input", "examples/buffer.seam");
      System.setProperty("myna.output", temp.toString());
      feature.beforeAnalysis(null);
      assertTrue(Files.readString(temp.resolve("seam.ll")).contains("!myna.contract"));
      Files.writeString(temp.resolve("tape.seam"), IncludeTest.TAPE);
      Files.writeString(
          temp.resolve("json.seam"), IncludeTest.HEAD + "include tape.seam\n" + IncludeTest.STRUCT);
      Path included = temp.resolve("included");
      System.setProperty("myna.input", temp.resolve("json.seam").toString());
      System.setProperty("myna.output", included.toString());
      feature.beforeAnalysis(null);
      assertTrue(Files.readString(included.resolve("seam.json")).contains("TAPE_VERSION"));
      System.setProperty("myna.input", temp.resolve("missing").toString());
      assertThrows(IllegalStateException.class, () -> feature.beforeAnalysis(null));
    } finally {
      if (oldInput == null) System.clearProperty("myna.input");
      else System.setProperty("myna.input", oldInput);
      if (oldOutput == null) System.clearProperty("myna.output");
      else System.setProperty("myna.output", oldOutput);
    }
  }

  @Test
  void exportsDescriptorsFromDyncallInput() throws Exception {
    String oldInput = System.getProperty("myna.input"),
        oldOutput = System.getProperty("myna.output");
    try {
      Path seam = temp.resolve("dc.seam");
      Files.writeString(seam, DYNCALL);
      Path out = temp.resolve("dyncall-out");
      System.setProperty("myna.input", seam.toString());
      System.setProperty("myna.output", out.toString());
      new MynaFeature().beforeAnalysis(null);
      String java = Files.readString(out.resolve("DynCall.java"));
      assertTrue(java.contains("public final class DynCall"));
      assertTrue(java.contains("class DynCallNode"));
      assertTrue(Files.isRegularFile(out.resolve("seam.json")));
      assertTrue(Files.isRegularFile(out.resolve("seam.abi")));
      assertTrue(
          Files.readString(
                  out.resolve("META-INF/native-image/fixture.DynCall/native-image.properties"))
              .contains("--initialize-at-build-time"));
      assertTrue(
          Files.readString(
                  out.resolve("META-INF/native-image/fixture.DynCall/native-image.properties"))
              .contains("fixture.DynCall$DynCallNode"));
      Path cliOut = temp.resolve("dyncall-cli");
      assertEquals(
          0,
          Main.run(
              new String[] {"generate", seam.toString(), "--out", cliOut.toString()},
              System.out,
              System.err));
      for (String file :
          new String[] {
            "DynCall.java",
            "seam.json",
            "seam.abi",
            "META-INF/native-image/fixture.DynCall/native-image.properties"
          })
        assertEquals(
            Files.readString(cliOut.resolve(file)), Files.readString(out.resolve(file)), file);
    } finally {
      if (oldInput == null) System.clearProperty("myna.input");
      else System.setProperty("myna.input", oldInput);
      if (oldOutput == null) System.clearProperty("myna.output");
      else System.setProperty("myna.output", oldOutput);
    }
  }
}
