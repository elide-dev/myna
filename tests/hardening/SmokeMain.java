// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.hardening;

import org.graalvm.nativeimage.c.function.CFunction;

/**
 * Calls smoke.c's {@code smoke_answer} through a hand-written @CFunction import: a control that the
 * mode's native flags work with Native Image's own call path. The overruns in smoke.c are seam
 * imports, called through the generated bindings by {@link HardeningMain}.
 */
public final class SmokeMain {
  @CFunction("smoke_answer")
  static native int answer(int seed);

  public static void main(String[] args) {
    String check = args.length == 0 ? "smoke" : args[0];
    switch (check) {
      case "smoke" -> System.out.println("smoke=" + answer(1));
      default -> throw new IllegalArgumentException("unknown check " + check);
    }
  }
}
