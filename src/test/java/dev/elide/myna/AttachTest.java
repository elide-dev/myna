// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.serialize.Fingerprint;
import org.junit.jupiter.api.Test;

class AttachTest {
  private static final String MODULE =
      "module sample target=aarch64-apple-darwin java_package=fixture java_class=Api\n";
  private static final String EXPORT =
      "export count return=i64 java=fixture.Impl.count isolate=attach error=integer_sentinel"
          + " sentinel=-1\n"
          + "param a type=i64\n"
          + "end\n";

  @Test
  void attachedAbi() {
    var module =
        Dsl.parse(
            MODULE
                + EXPORT
                + "export reset return=void java=fixture.Impl.reset isolate=attach error=abort\n"
                + "end\n"
                + "export small return=u8 java=fixture.Impl.small isolate=attach error=abort\n"
                + "end\n"
                + "export ptr return=ptr<u8> java=fixture.Impl.ptr isolate=attach"
                + " error=null_sentinel\n"
                + "end\n"
                + "import regular return=i32 error=no_failure\n"
                + "end\n");
    var files = Generator.generate(module, false);
    String c = files.get("seam-attach.c");
    assertTrue(c.contains("#ifndef SAMPLE_SEAM_ABI_" + files.get("seam.abi").trim()));
    assertTrue(c.contains("int64_t result = count_myna_entry(thread, a0);"));
    assertTrue(c.contains("void reset(void)"));
    assertTrue(c.contains("extern int small_myna_entry(void *);"));
    assertTrue(c.contains("return NULL;"));
    assertFalse(c.contains("regular"));
    String api = files.get("Api.java");
    assertTrue(api.contains("before publishing any callback address"));
    assertTrue(api.contains("Stop new callbacks and drain all active callers before unbinding"));
    assertTrue(api.contains("before tearing down the isolate"));
    assertTrue(files.get("seam.h").contains("int64_t count(int64_t a);"));
    assertTrue(files.get("Api.java").contains("IsolateThread isolate_thread, long a"));
    assertTrue(files.get("seam.json").contains("\"isolateAttach\":true"));
    assertThrows(
        IllegalArgumentException.class,
        () -> Generator.generate(module, false, new Fingerprint(module), true));
    var plain = Generator.generate(Dsl.parse(MODULE + EXPORT.replace("attach", "thread")), false);
    assertFalse(plain.containsKey("seam-attach.c"));
    assertNotEquals(
        plain.get("seam.abi"),
        Generator.generate(Dsl.parse(MODULE + EXPORT), false).get("seam.abi"));
  }

  @Test
  void rejectsIncompatibleContracts() {
    for (String bad :
        new String[] {
          "import f return=i64 isolate=attach error=no_failure\nend",
          EXPORT.replace("attach", "none"),
          EXPORT.replace("attach", "attach include=fixture.Predicate"),
          EXPORT.replace("attach", "attach callback=Func"),
          EXPORT.replace("type=i64", "type=isolate_thread"),
          "struct Point size=8 align=8\nfield x type=i64 offset=0\nend\n"
              + EXPORT.replace("type=i64", "type=Point"),
          "struct Point size=8 align=8\nfield x type=i64 offset=0\nend\n"
              + EXPORT
                  .replace("return=i64", "return=Point")
                  .replace("error=integer_sentinel sentinel=-1", "error=abort"),
          EXPORT + "callback count_myna_entry return=i64\nend",
          EXPORT + "callback sample_myna_bind return=i64\nend",
          EXPORT + "import other symbol=myna_bound_isolate return=i64 error=no_failure\nend",
          EXPORT + "import other symbol=graal_attach_thread return=i64 error=no_failure\nend",
          EXPORT + "import count_myna_entry return=i64 error=no_failure\nend",
          EXPORT + "import sample_myna_bind return=i64 error=no_failure\nend",
          EXPORT + "import sample_myna_unbind return=i64 error=no_failure\nend",
          EXPORT + "import bindMynaIsolate return=i64 error=no_failure\nend",
          EXPORT + "import unbindMynaIsolate return=i64 error=no_failure\nend"
        })
      assertThrows(
          IllegalArgumentException.class,
          () -> Generator.generate(Dsl.parse(MODULE + bad), false),
          bad);
  }
}
