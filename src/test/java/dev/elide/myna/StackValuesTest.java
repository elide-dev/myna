// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.NativeStackValues;
import dev.elide.myna.serialize.SeamJson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@code native_stack_values=unsafe}: the Native Image ownership wrappers allocate with the Elide
 * fork's {@code UnsafeStackValue}, and take each stack address only once no consumer code is left
 * to run before the native call that uses it.
 */
class StackValuesTest {
  private static final String UNSAFE =
      "com.oracle.svm.guest.staging.core.graal.stackvalue.UnsafeStackValue";
  private static final String CHECKED = "org.graalvm.nativeimage.StackValue";

  /** Fixtures that exercise every stack value site: out slots, dummies, batches, held buffers. */
  private static final List<String> FIXTURES =
      List.of(
          "tests/ownership/ownership.seam",
          "tests/ownership/held_shapes.seam",
          "tests/ownership/combinations.seam",
          "examples/ownership.seam");

  private static String unsafe(String source) {
    return Pattern.compile("(?m)^(module .*)$")
        .matcher(source)
        .replaceFirst("$1 native_stack_values=unsafe");
  }

  private static String ownership(Map<String, String> output) {
    return output.entrySet().stream()
        .filter(e -> e.getKey().endsWith("Ownership.java"))
        .map(Map.Entry::getValue)
        .findFirst()
        .orElseThrow();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "tests/ownership/ownership.seam",
        "tests/ownership/held_shapes.seam",
        "tests/ownership/combinations.seam",
        "examples/ownership.seam"
      })
  void checkedIsTheDefaultAndChangesNothing(String fixture) throws Exception {
    String source = Files.readString(Path.of(fixture));
    String explicit =
        Pattern.compile("(?m)^(module .*)$")
            .matcher(source)
            .replaceFirst("$1 native_stack_values=checked");
    var module = Dsl.parse(source);
    assertFalse(Seam.unsafeStackValues(module));
    assertEquals(SeamJson.canonical(module), SeamJson.canonical(Dsl.parse(explicit)));
    assertFalse(SeamJson.canonical(module).contains("stackValues"));
    var output = Generator.generate(module, true);
    assertEquals(output, Generator.generate(Dsl.parse(explicit), true));
    String java = ownership(output);
    assertTrue(java.contains(CHECKED) || java.contains(".empty$()"), java);
    assertFalse(java.contains("UnsafeStackValue"), java);
  }

  @Test
  void unsafeIsSerializedAndFingerprinted() throws Exception {
    String source = Files.readString(Path.of(FIXTURES.getFirst()));
    var checked = Dsl.parse(source);
    var module = Dsl.parse(unsafe(source));
    assertEquals(NativeStackValues.UNSAFE, module.nativeConfig().stackValues());
    assertTrue(
        SeamJson.canonical(module)
            .contains(
                "\"nativeConfig\": {\"cContext\":null,\"cLibrary\":null,\"requireStatic\":false,"
                    + "\"stackValues\":\"UNSAFE\"}"),
        SeamJson.canonical(module));
    assertNotEquals(SeamJson.fingerprint(checked), SeamJson.fingerprint(module));
    // Beside c_library, the option rides in the same block.
    var library =
        Dsl.parse(
            unsafe(source)
                .replace("native_stack_values=unsafe", "c_library=api native_stack_values=unsafe"));
    assertEquals("api", library.nativeConfig().cLibrary());
    assertEquals(NativeStackValues.UNSAFE, library.nativeConfig().stackValues());
  }

  @Test
  void unknownValuesAreRejected() throws Exception {
    String source = Files.readString(Path.of(FIXTURES.getFirst()));
    var error =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Dsl.parse(
                    unsafe(source)
                        .replace("native_stack_values=unsafe", "native_stack_values=fast")));
    assertTrue(
        error.getMessage().contains("invalid native_stack_values: fast"), error.getMessage());
  }

  /**
   * The fixtures, an out-pointer create over the raw binding as well as over a buffer wrapper, and
   * several arrays where one is copied to meet an align fact.
   */
  static Stream<Arguments> shapes() throws Exception {
    var shapes = new java.util.ArrayList<Arguments>();
    for (String fixture : FIXTURES)
      shapes.add(Arguments.of(fixture, Files.readString(Path.of(fixture))));
    shapes.add(Arguments.of("out pointer over a buffer wrapper", OwnershipTest.OUT_POINTER));
    shapes.add(
        Arguments.of(
            "out pointer over the raw binding",
            OwnershipTest.OUT_POINTER.replace(
                "borrow open error length=capacity lifetime=call\n", "")));
    shapes.add(
        Arguments.of(
            "several arrays, one copied",
            OwnershipTest.DECODE.replace(
                " readonly=true@explicit_contract\n  param length type=u64\n",
                " readonly=true@explicit_contract align=16@explicit_contract\n"
                    + "  param length type=u64\n")));
    return shapes.stream();
  }

  /**
   * Every stack address is taken after the last consumer hook, pin or callback that precedes its
   * native call, and an out slot is read before onFailure or the factory runs.
   */
  @ParameterizedTest(name = "{0}")
  @MethodSource("shapes")
  void stackAddressesAreTakenOnlyAroundTheNativeCall(String name, String source) throws Exception {
    var module = Dsl.parse(unsafe(source));
    var output = Generator.generate(module, true);
    String java = ownership(output);
    assertFalse(java.contains(CHECKED), java);
    assertTrue(java.contains(UNSAFE + ".get("), java);
    // The rule is stated once, at the top of the file.
    assertEquals(1, java.split("native_stack_values=unsafe: ", -1).length - 1, java);
    assertTrue(java.startsWith("// Generated by myna."), java);
    String call = module.nativeClass() + ".";
    List<String> forbidden =
        List.of(
            ".acquire(",
            ".release(",
            "PinnedObject.create",
            ".addressOfArrayElement(",
            "lendStaged(",
            "pinStaged(",
            "onFailure.",
            "factory.",
            "adoptUnsafe(",
            "toCString(",
            module.ownershipClass() + ".");
    int sites = 0;
    for (int at = java.indexOf(UNSAFE + "."); at >= 0; at = java.indexOf(UNSAFE + ".", at + 1)) {
      sites++;
      int end = java.indexOf(call, at);
      assertTrue(end > at, "no native call after the stack value at " + at);
      String live = java.substring(at, end);
      for (String token : forbidden)
        assertFalse(live.contains(token), token + " while stack memory is live:\n" + live);
      // An out slot is consumed straight after the call.
      String line = java.substring(java.lastIndexOf('\n', at) + 1, java.indexOf('\n', at));
      if (line.contains(" slot = ")) {
        String after = java.substring(java.indexOf('\n', end) + 1);
        assertTrue(after.strip().startsWith("long address = slot.readLong(0);"), after);
      }
    }
    assertTrue(sites > 0);
    // A constructor over a buffer or string wrapper keeps its slot in unmanaged memory.
    String wrapped = "status = " + module.ownershipClass() + ".";
    if (java.contains(wrapped)) {
      int at = java.indexOf(wrapped);
      String method = java.substring(java.lastIndexOf("public static", at), at);
      assertTrue(
          method.contains(
              "org.graalvm.word.Pointer slot = org.graalvm.nativeimage.UnmanagedMemory.malloc("),
          method);
      assertTrue(
          java.substring(at, java.indexOf("onFailure.failed", at))
              .contains("org.graalvm.nativeimage.UnmanagedMemory.free(slot);"),
          java);
    }
    OwnershipTest.compileJava(
        output,
        output.keySet().stream()
            .filter(f -> f.endsWith(".java"))
            .filter(f -> !f.contains("FFM") && !f.contains("Truffle") && !f.contains("Foreign"))
            .toArray(String[]::new));
  }

  @Test
  void batchesAreStagedBeforeTheirRegionIsTaken() throws Exception {
    var module = Dsl.parse(unsafe(BatchBorrowTest.BATCH));
    String java = ownership(Generator.generate(module, true));
    assertTrue(java.contains("private static void lendStaged("), java);
    assertTrue(java.contains("private static void pinStaged("), java);
    assertTrue(java.contains("private static void fillBatch("), java);
    assertFalse(java.contains("private static void lendBatch("), java);
    assertFalse(java.contains("private static void pinBatch("), java);
    // merge lends a buffer and two batches: every acquire and lend precedes the first region.
    int merge = java.indexOf("public static long merge(NativeBuffer arg0");
    String body = java.substring(merge, java.indexOf("\n    }\n", merge));
    int region = body.indexOf(UNSAFE);
    assertTrue(region > body.lastIndexOf("lendStaged("), body);
    assertTrue(region > body.lastIndexOf(".acquire("), body);
    assertTrue(
        body.contains(
            "fillBatch(held5, staged5, arrays5, count5, false);\n"
                + "                                    return Api.merge("),
        body);
    // The region is freed (when on the heap) before the elements are released.
    assertTrue(body.indexOf("UnmanagedMemory.free(arrays2)") < body.indexOf("releaseBatch("), body);
  }
}
