// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.serialize.Fingerprint;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class CapturedImportsTest {
  private static final String HEADER = "module cap target=x86_64-unknown-linux-gnu\n";
  private static final String PROBE =
      "import readCode return=i32 error=no_failure capture=errno\nend\n";

  @Test
  void captureIsAnAdditionalBindingWithTheSameCallPolicy() throws Exception {
    String source = Files.readString(Path.of("tests/capture/capture.seam"));
    var files = Generator.generate(Dsl.parse(source), true);
    var plain = Generator.generate(Dsl.parse(source.replace(" capture=errno", "")), true);
    assertFalse(plain.containsKey("seam-capture.c"));
    assertFalse(plain.get("Probe.java").contains("plusCaptured"));
    assertFalse(plain.get("seam.json").contains("\"capture\""));
    assertNotEquals(plain.get("seam.abi"), files.get("seam.abi"));
    assertTrue(files.get("seam.json").contains("\"capture\":\"errno\""));
    assertTrue(files.get("seam.h").contains("myna_capture_signal_myna_capture(uint32_t *"));
    assertFalse(files.get("seam.ll").contains("_myna_capture("));
    String java = files.get("Probe.java");
    assertTrue(java.contains("plusCaptured(int input, byte increment, CIntPointer $error)"));
    assertTrue(java.contains("plusCapturedNative(input, increment & 0xff, $error)"));
    assertTrue(
        java.contains(
            "myna_capture_plus_myna_capture\", transition = CFunction.Transition.NO_TRANSITION)"));
    assertTrue(java.contains("myna_capture_ratio_myna_capture\")"));
    assertTrue(java.contains("void signalErrorCaptured(CIntPointer $error)"));
    String shim = files.get("seam-capture.c");
    assertTrue(
        shim.contains("myna_capture_signal();\n    *myna_capture_signal_error = (uint32_t)errno;"));
    assertTrue(shim.contains(files.get("seam.abi").strip()));
    var mixed =
        Generator.generate(
            Dsl.parse(HEADER + PROBE + "import plain return=void error=no_failure\nend\n"), true);
    assertFalse(mixed.get("seam-capture.c").contains("plain"));
    var module = Dsl.parse(source);
    assertThrows(
        IllegalArgumentException.class,
        () -> Generator.generate(module, true, new Fingerprint(module), true));
  }

  @Test
  void windowsUsesTheRequestedErrorChannel() throws Exception {
    String source = Files.readString(Path.of("tests/capture/windows.seam"));
    var files = Generator.generate(Dsl.parse(source), true);
    assertTrue(files.get("seam.json").contains("LLP64"));
    String shim = files.get("seam-capture.c");
    assertTrue(shim.contains("GetLastError()"));
    assertTrue(shim.contains("WSAGetLastError()"));
    assertFalse(files.get("seam.ll").contains("signext"));
    assertThrows(
        IllegalArgumentException.class,
        () -> Generator.generate(Dsl.parse(source.replace(" capture=wsa", "")), true));
    assertThrows(
        IllegalArgumentException.class,
        () -> Generator.generate(Dsl.parse(source).withTarget("x86_64-unknown-linux-gnu"), true));
  }

  @Test
  void refusesInvalidCapture() {
    String shape = HEADER + PROBE;
    for (String invalid :
        List.of(
            shape.replace("errno", "bogus"),
            shape.replace("errno", "last_error"),
            shape.replace("errno", "wsa"),
            shape.replace("x86_64-unknown-linux-gnu", "wasm32-unknown-unknown"),
            shape.replace("import", "export"),
            shape.replace(
                "capture=errno",
                "capture=errno noreturn=true@explicit_contract"
                    + " native_leaf=false@explicit_contract"),
            shape.replace("capture=errno", "capture=errno variadic_after=x"),
            shape
                .replace(
                    "import", "struct Item size=8 align=8\nfield x type=i64 offset=0\nend\nimport")
                .replace("return=i32", "return=Item"),
            shape + "import readCodeCaptured return=i32 error=no_failure\nend\n",
            shape + "import readCodeCapturedNative return=i32 error=no_failure\nend\n",
            shape + "import readCode_myna_capture return=i32 error=no_failure\nend\n",
            shape.replace("readCode", "errno"))) {
      assertThrows(
          IllegalArgumentException.class,
          () -> Generator.generate(Dsl.parse(invalid), true),
          invalid);
    }
  }
}
