// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Arrays;
import org.graalvm.nativeimage.CurrentIsolate;
import org.graalvm.nativeimage.ImageInfo;
import org.graalvm.nativeimage.IsolateThread;
import org.graalvm.nativeimage.c.function.CEntryPoint;
import org.graalvm.nativeimage.c.function.CEntryPointLiteral;
import org.graalvm.nativeimage.c.function.CFunctionPointer;

/** A synchronous Java -> C -> Java -> C call through the same normal-transition plan. */
public final class Reentry {
  private static final ThreadLocal<Reentry> ACTIVE = new ThreadLocal<>();

  static final class Literal {
    static final CEntryPointLiteral<CFunctionPointer> ENTRY =
        CEntryPointLiteral.create(Reentry.class, "callback", IsolateThread.class, long.class);
  }

  private final DynCall.Plan plan;
  private final long target;
  private final long[] outer;
  private int calls;
  private Throwable failure;

  Reentry(DynCall.Plan plan, long target) {
    this.plan = plan;
    this.target = target;
    outer = new long[plan.scratchWords()];
    if (outer.length == 0) throw new AssertionError("reentry needs a prepared frame");
    Arrays.fill(outer, -1);
  }

  @CEntryPoint(name = "dc_callback")
  public static long callback(IsolateThread thread, long n) {
    return nested(n);
  }

  private static long nested(long n) {
    Reentry active = ACTIVE.get();
    if (active == null) return -1; // Wrong thread or outside the synchronous call.
    try {
      active.calls++;
      if (n != -3) throw new AssertionError("spilled callback argument " + n);
      long[] snapshot = active.outer.clone();
      long[] raw = new long[active.plan.arity()];
      // Null callback stops the recursion. Change both register and stack arguments.
      raw[2] = n;
      raw[raw.length - 1] = 42;
      long[] scratch = new long[active.plan.scratchWords()];
      long result = active.plan.call(active.target, raw, scratch);
      if (!Arrays.equals(snapshot, active.outer)) throw new AssertionError("outer scratch changed");
      return result;
    } catch (Throwable error) {
      active.failure = error;
      return -1;
    }
  }

  @SuppressWarnings("restricted")
  private static long jvmCallback(Arena arena) throws ReflectiveOperationException {
    var type = MethodType.methodType(long.class, long.class);
    var nested = MethodHandles.lookup().findStatic(Reentry.class, "nested", type);
    var handle = MethodHandles.dropArguments(nested, 0, ValueLayout.ADDRESS.carrier());
    var signature =
        FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG);
    return Linker.nativeLinker().upcallStub(handle, signature, arena).address();
  }

  void run(long[] raw, long expected, long[] reference) throws ReflectiveOperationException {
    try (Arena arena = Arena.ofConfined()) {
      if (ImageInfo.inImageRuntimeCode()) {
        raw[0] = Literal.ENTRY.getFunctionPointer().rawValue();
        raw[1] = CurrentIsolate.getCurrentThread().rawValue();
      } else {
        raw[0] = jvmCallback(arena);
      }
      // Replace the Rust frame's two placeholder pointers with this process's addresses.
      reference[0] = raw[0];
      reference[1] = raw[1];
      ACTIVE.set(this);
      long result;
      try {
        result = plan.call(target, raw, outer);
      } finally {
        ACTIVE.remove();
      }
      if (failure != null) throw new AssertionError("nested dynamic call failed", failure);
      if (calls != 1 || result != expected)
        throw new AssertionError("reentry got " + result + " after " + calls + " callbacks");
      if (ImageInfo.inImageRuntimeCode() && !Arrays.equals(outer, reference))
        throw new AssertionError("outer frame after reentry");
    }
  }
}
