// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.hardening;

import org.graalvm.nativeimage.c.function.CFunction;

/** Calls smoke.c through hand-written @CFunction imports; one argument names the check. */
public final class SmokeMain {
  @CFunction("smoke_answer")
  static native int answer(int seed);

  @CFunction("smoke_stack_overrun")
  static native int stackOverrun(int extra);

  @CFunction("smoke_memcpy_overrun")
  static native int memcpyOverrun(int extra);

  public static void main(String[] args) {
    String check = args.length == 0 ? "smoke" : args[0];
    switch (check) {
      case "smoke" -> System.out.println("smoke=" + answer(1));
      case "stack-overrun" -> System.out.println("stack-overrun=survived " + stackOverrun(8));
      case "memcpy-overrun" -> System.out.println("memcpy-overrun=survived " + memcpyOverrun(8));
      default -> throw new IllegalArgumentException("unknown check " + check);
    }
  }
}
