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
  private com.oracle.truffle.api.CallTarget guest;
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
    return active.call(n);
  }

  private long call(long n) {
    try {
      calls++;
      if (n != -3) throw new AssertionError("spilled callback argument " + n);
      long[] snapshot = outer.clone();
      long[] raw = new long[plan.arity()];
      // Null callback stops the recursion. Change both register and stack arguments.
      raw[2] = n;
      raw[raw.length - 1] = 42;
      long[] scratch = new long[plan.scratchWords()];
      long result =
          guest == null ? plan.call(target, raw, scratch) : (long) guest.call(target, raw, scratch);
      if (!Arrays.equals(snapshot, outer)) throw new AssertionError("outer scratch changed");
      return result;
    } catch (Throwable error) {
      failure = error;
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

  private static DynCall.Callback bind(
      DynCall.CallbackContext owner, HandlersFFM.NestedCallback fn) {
    return owner.register(arena -> HandlersFFM.NestedUpcalls.createDirect(fn, -99, arena));
  }

  static void bound(DynCall.Plan plan, long target, long[] raw, long expected, long[] frame) {
    boolean image = ImageInfo.inImageRuntimeCode();
    var site = image ? new Sites.CallRoot(plan).getCallTarget() : null;
    var a = new Reentry(plan, target);
    var b = new Reentry(plan, target);
    if (image) {
      // Warm a second Truffle site with no callback. A Boolean from the site after
      // warmup would fail the Long cast during the native-to-guest invocation.
      var guest = new Sites.CallRoot(plan).getCallTarget();
      for (int i = 0; i < 10; i++)
        guest.call(target, new long[plan.arity()], new long[plan.scratchWords()]);
      a.guest = b.guest = guest;
    }
    try (var left = new DynCall.CallbackContext(1);
        var right = new DynCall.CallbackContext(1)) {
      var first = bind(left, (data, n) -> a.call(n));
      var second = bind(right, (data, n) -> b.call(n) + 1);
      if (first.address() == second.address()) throw new AssertionError("aliased receivers");
      raw[1] = frame[1] = 0;
      for (int i = 0; i < 1024; i++) {
        boolean even = (i & 1) == 0;
        var receiver = even ? a : b;
        raw[0] = frame[0] = (even ? first : second).address();
        long want = expected + (i & 1);
        if (image) {
          Object value = site.call(target, raw, receiver.outer);
          if (!(i < 10 && Boolean.FALSE.equals(value)) && !Long.valueOf(want).equals(value))
            throw new AssertionError("compiled reentry " + i + " got " + value);
          if (!Arrays.equals(frame, receiver.outer)) throw new AssertionError("outer frame");
        } else if (plan.call(target, raw, receiver.outer) != want) {
          throw new AssertionError("JVM reentry");
        }
        if (receiver.failure != null) throw new AssertionError(receiver.failure);
      }
      if (a.calls != 512 || b.calls != 512) throw new AssertionError("receiver count");
    }
  }

  private static void limited(DynCall.CallbackContext context, boolean global) {
    try {
      bind(context, (data, n) -> n);
      throw new AssertionError("callback limit ignored");
    } catch (DynCall.CallbackLimitException expected) {
      if (global != (expected.getCause() instanceof OutOfMemoryError)) throw expected;
    }
  }

  static void dispatch(DynCall.Plan plan, long target) {
    Sites.reject(() -> new DynCall.CallbackContext(0));
    long[] scratch = new long[plan.scratchWords()];
    DynCall.Callback last;
    var context = new DynCall.CallbackContext(1);
    try (context;
        var other = new DynCall.CallbackContext(2)) {
      Sites.reject(() -> context.register(arena -> java.lang.foreign.MemorySegment.NULL));
      var unrelated = new OutOfMemoryError("unrelated");
      try {
        context.register(arena -> {
          throw unrelated;
        });
        throw new AssertionError("swallowed allocation failure");
      } catch (OutOfMemoryError failure) {
        if (failure != unrelated) throw failure;
      }
      try (var raw =
          plan.callback(
              context,
              a -> {
                if (a[0] != 0 || a[1] != 41) throw new IllegalStateException();
                return a[1] + 1;
              },
              -101)) {
        if (plan.call(target, new long[] {raw.address(), -1}, scratch) != 42
            || plan.call(target, new long[] {raw.address(), 1}, scratch) != -101)
          throw new AssertionError("raw pthread or sentinel");
      }
      var first = bind(context, (data, n) -> n + 1);
      limited(context, false);
      if (plan.call(target, new long[] {first.address(), -1}, scratch) != 42)
        throw new AssertionError("pthread or errno");
      var second =
          bind(
              other,
              (data, n) -> {
                throw new IllegalArgumentException();
              });
      if (plan.call(target, new long[] {second.address(), 1}, scratch) != -99)
        throw new AssertionError("exception sentinel");
      if (ImageInfo.inImageRuntimeCode()) limited(other, true);
      long released = second.address();
      second.close();
      second.close();
      last = bind(other, (data, n) -> n + 2);
      if (ImageInfo.inImageRuntimeCode() && released != last.address())
        throw new AssertionError("slot not reused");
      if (plan.call(target, new long[] {last.address(), -1}, scratch) != 43)
        throw new AssertionError("reused receiver");
    }
    try {
      last.address();
      throw new AssertionError("closed callback");
    } catch (IllegalStateException expected) {
      // Context close invalidates every registration.
    }
    try {
      bind(context, (data, n) -> n);
      throw new AssertionError("closed context");
    } catch (IllegalStateException expected) {
      // Closed owners cannot be reopened.
    }
  }

  static void raw(String name, byte[] descriptor, DynCall.Plan plan, long[] args, long expected) {
    try (var owner = new DynCall.CallbackContext(1)) {
      switch (name) {
        case "asdouble" -> {
          Sites.reject(() -> DynCall.Plan.boundedLeaf(descriptor).callback(owner, a -> 0, -1));
          // The double(i64) signature was deliberately omitted from callbacks.seam.
          try (var cb = plan.callback(owner, a -> Double.doubleToRawLongBits(a[0] + 0.5), -1)) {
            if (ImageInfo.inImageRuntimeCode()) throw new AssertionError("unregistered callback");
            if (plan.call(cb.address(), args, new long[plan.scratchWords()]) != expected)
              throw new AssertionError("JVM callback");
          } catch (org.graalvm.nativeimage.MissingForeignRegistrationError error) {
            if (!ImageInfo.inImageRuntimeCode()) throw error;
          }
        }
        case "empty_tail" -> Sites.reject(() -> plan.callback(owner, a -> 0, -1));
        case "echo", "nothing", "spill", "single" -> {
          boolean[] called = {false};
          try (var cb =
              plan.callback(
                  owner,
                  a -> {
                    called[0] = Arrays.equals(a, args);
                    return expected;
                  },
                  -1)) {
            long result = plan.call(cb.address(), args, new long[plan.scratchWords()]);
            if (!called[0] || expected != result) throw new AssertionError("raw " + name);
          }
        }
      }
    }
  }
}
