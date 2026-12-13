// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.serialize.Fingerprint;
import dev.elide.myna.serialize.SeamJson;
import dev.elide.myna.validate.Validator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** {@code include} of a constants-only seam (myna#159). */
class IncludeTest {
  static final String SHARED =
      """
      const TAPE_VERSION type=u32 value=3
      enum Status type=u8
        value ok = 0
        value retry = 2
      end
      flags TapeFlags type=u32
        bit interned = 0
      end
      """;
  static final String TAPE = "module tape target=x86_64-unknown-linux-gnu\n" + SHARED;
  static final String HEAD = "module json target=x86_64-unknown-linux-gnu\n";
  static final String STRUCT =
      "struct Result size=1 align=1\n  field status type=u8 offset=0 enum=Status\nend\n";

  @TempDir Path dir;

  Path write(String name, String text) throws IOException {
    Path file = dir.resolve(name);
    Files.createDirectories(file.getParent());
    Files.writeString(file, text);
    return file;
  }

  Path json(String body) throws IOException {
    write("tape.seam", TAPE);
    return write("json.seam", HEAD + body);
  }

  String error(Path file) {
    return assertThrows(IllegalArgumentException.class, () -> Dsl.parse(file)).getMessage();
  }

  @Test
  void includedDeclarationsMatchInline() throws IOException {
    Module included = Dsl.parse(json(STRUCT + "include tape.seam\n"));
    Module inline = Dsl.parse(HEAD + STRUCT + SHARED);
    assertEquals(SeamJson.canonical(inline), SeamJson.canonical(included));
    assertEquals(SeamJson.fingerprint(inline), SeamJson.fingerprint(included));
    assertEquals(
        Generator.generate(inline, true, new Fingerprint(inline), false),
        Generator.generate(included, true, new Fingerprint(included), false));
  }

  @Test
  void includedTargetAndNameAreIgnored() throws IOException {
    write("shared/tape.seam", "module other target=aarch64-apple-darwin\n" + SHARED);
    Module m = Dsl.parse(write("json.seam", HEAD + "include shared/tape.seam\n" + STRUCT));
    assertEquals("json", m.name());
    assertEquals("x86_64-unknown-linux-gnu", m.targetTriple());
    assertEquals(1, m.constants().size());
  }

  @Test
  void crlfAndCommentsInIncludedFile() throws IOException {
    write("tape.seam", ("# shared tape constants\n" + TAPE).replace("\n", "\r\n"));
    Module m = Dsl.parse(write("json.seam", HEAD + "include tape.seam # the tape\n" + STRUCT));
    assertEquals(1, m.enums().size());
    assertEquals(1, m.flagSets().size());
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "include tape2.seam|include tape2.seam: cannot read",
        "include /tmp/tape.seam|include path must be relative",
        "include tape.seam\\ninclude ./tape.seam|tape.seam is already included",
        "include json.seam|includes do not nest",
        "struct S size=4 align=4\\ninclude tape.seam\\nend|expected include PATH outside a block",
      })
  void rejections(String body, String message) throws IOException {
    String error = error(json(body.replace("\\n", "\n")));
    assertTrue(error.contains(message), error);
  }

  @ParameterizedTest
  @CsvSource({
    "include nested.seam,includes do not nest",
    "opaque Thing,'an included seam holds only const, enum and flags'",
    "import f symbol=f return=void,'an included seam holds only const, enum and flags'",
  })
  void includedSeamsHoldOnlyConstants(String extra, String message) throws IOException {
    write("nested.seam", TAPE);
    write("tape.seam", TAPE + extra + "\n");
    String error = error(write("json.seam", HEAD + "include tape.seam\n"));
    assertTrue(error.contains("tape.seam: line 10: " + message), error);
    assertTrue(error.startsWith("line 2: "), error);
  }

  @Test
  void errorsInsideTheIncludedFileNameItsLine() throws IOException {
    write("tape.seam", TAPE.replace("value retry = 2", "value retry 2"));
    String error = error(write("json.seam", HEAD + "include tape.seam\n"));
    assertEquals("line 2: tape.seam: line 5: expected: value NAME = INTEGER", error);
  }

  @Test
  void theSeamPathIsReadAsGiven() throws IOException {
    write("real/sub/keep", "");
    Files.createSymbolicLink(dir.resolve("link"), dir.resolve("real/sub"));
    write("real/tape.seam", TAPE);
    write("real/json.seam", HEAD + "include tape.seam\n" + STRUCT);
    // The OS resolves link/.. to real/, so the seam and its include are found there.
    Module m = Dsl.parse(dir.resolve("link/../json.seam"));
    assertEquals(1, m.constants().size());
    var missing = assertThrows(IOException.class, () -> Dsl.parse(Path.of("nope.seam")));
    assertEquals("nope.seam", missing.getMessage());
  }

  @Test
  void includeNeedsModuleFirst() throws IOException {
    write("tape.seam", TAPE);
    String error = error(write("json.seam", "include tape.seam\n" + HEAD));
    assertTrue(error.contains("line 1: missing module"), error);
  }

  @Test
  void parseFromSourceRejectsInclude() {
    var e =
        assertThrows(IllegalArgumentException.class, () -> Dsl.parse(HEAD + "include tape.seam\n"));
    assertTrue(
        e.getMessage().contains("include needs a file: parse the seam from its path"),
        e.getMessage());
  }

  @Test
  void duplicateNamesAcrossTheIncludeAreRejected() throws IOException {
    Module m = Dsl.parse(json("include tape.seam\nconst TAPE_VERSION type=u32 value=3\n"));
    var e = assertThrows(IllegalArgumentException.class, () -> Validator.validate(m, true));
    assertTrue(e.getMessage().contains("duplicate constant: TAPE_VERSION"), e.getMessage());
  }
}
