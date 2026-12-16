// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import static java.lang.foreign.ValueLayout.JAVA_LONG;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandles;
import org.graalvm.nativeimage.hosted.Feature;
import org.graalvm.nativeimage.hosted.RuntimeForeignAccess;

/** Exercise two simultaneous signatures. Only the outer call is an MDC1 plan. */
public final class Conformance {
  private static final MemoryLayout TRIPLE =
      MemoryLayout.structLayout(JAVA_LONG, JAVA_LONG, JAVA_LONG);
  private static final FunctionDescriptor RETURN_TRIPLE = FunctionDescriptor.of(TRIPLE);

  public static final class Registration implements Feature {
    @Override
    public void duringSetup(DuringSetupAccess access) {
      RuntimeForeignAccess.registerForUpcall(RETURN_TRIPLE);
    }
  }

  @SuppressWarnings("restricted")
  static void run(DynCall.Plan plan, long target) {
    try (var context = new DynCall.CallbackContext(2)) {
      var compare =
          context.register(arena ->
              HandlersFFM.CompareUpcalls.createDirect(
                  (left, right) ->
                      Long.compare(
                          left.reinterpret(8).get(JAVA_LONG, 0),
                          right.reinterpret(8).get(JAVA_LONG, 0)),
                  0,
                  arena));
      // A separately registered FFM shape exercises an indirect ABI result without
      // extending the scalar plan format or permitting record callbacks in the DSL.
      var triple =
          context.register(arena -> {
            var result = arena.allocate(TRIPLE);
            result.setAtIndex(JAVA_LONG, 0, 9);
            result.setAtIndex(JAVA_LONG, 1, 11);
            result.setAtIndex(JAVA_LONG, 2, 22);
            return Linker.nativeLinker()
                .upcallStub(
                    MethodHandles.constant(MemorySegment.class, result), RETURN_TRIPLE, arena);
          });
      long[] args = {compare.address(), triple.address()};
      if (plan.call(target, args, new long[plan.scratchWords()]) != 42)
        throw new AssertionError("qsort or struct callback");
    }
  }
}
