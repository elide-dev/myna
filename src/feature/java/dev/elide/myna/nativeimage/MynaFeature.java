// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.nativeimage;

import dev.elide.myna.Generator;
import dev.elide.myna.backend.DynamicCalls;
import dev.elide.myna.cli.Main;
import dev.elide.myna.frontend.Dsl;
import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;
import org.graalvm.nativeimage.hosted.Feature;

/** Explicit descriptor export during image building; no inferred compiler facts in v1. */
public final class MynaFeature implements Feature {
  @Override
  public void beforeAnalysis(BeforeAnalysisAccess access) {
    String input = System.getProperty("myna.input");
    String output = System.getProperty("myna.output");
    if (input == null || output == null)
      throw new IllegalArgumentException(
          "MynaFeature requires -Dmyna.input=FILE -Dmyna.output=DIR");
    try {
      Path path = Path.of(input);
      String source = Files.readString(path);
      var dynamic = DynamicCalls.read(source, Optional.empty());
      if (dynamic.isPresent()) {
        Main.write(dynamic.get().generate(), Path.of(output));
      } else {
        Main.write(Generator.generate(Dsl.parse(path, source), true), Path.of(output));
      }
    } catch (IOException e) {
      throw new IllegalStateException("cannot export seam descriptors", e);
    }
  }
}
