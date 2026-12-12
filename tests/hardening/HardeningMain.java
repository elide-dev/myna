// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.hardening;

import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.nodes.Node;
import dev.elide.myna.truffle.NativeCell;
import dev.elide.myna.truffle.NativeFunction;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.graalvm.nativeimage.CurrentIsolate;
import org.graalvm.nativeimage.ProcessProperties;
import org.graalvm.nativeimage.c.function.CFunction;
import org.graalvm.polyglot.Context;
import org.graalvm.word.WordFactory;

/**
 * The hardening call-shape image. One argument names a shape; the image prints {@code <shape>=42}
 * and exits 0, or fails. Each shape that calls back into Java counts its calls, so a native side
 * that computed the answer without the call cannot pass. The {@code smoke} check of {@link
 * SmokeMain} and the {@code stack-overrun} and {@code memcpy-overrun} canaries, which call smoke.c
 * through the generated bindings, keep their names. The {@code rust-callback} shape hands a Rust callback (callback.rs, linked only
 * under the opt-in nightly profile) to the same import as {@code callback}.
 */
public final class HardeningMain {
  private static final AtomicInteger REDUCTIONS = new AtomicInteger();
  private static final AtomicInteger COMBINATIONS = new AtomicInteger();

  private HardeningMain() {}

  /** callback.rs's callback as a {@code fn<Reducer>}, or null from rust_absent.c without Rust. */
  @CFunction("hardening_rust_reducer")
  static native HardeningApi.Reducer rustReducer();

  /** How many times the Rust callback ran; -1 from rust_absent.c without Rust. */
  @CFunction("hardening_rust_calls")
  static native long rustCalls();

  /** The export's implementation (hardening.seam's {@code reduce}). */
  public static long reduce(long left, long right) {
    REDUCTIONS.incrementAndGet();
    return left + right;
  }

  /** The static FFM upcall target ({@code ffm_java} of the {@code Combine} callback). */
  public static long combine(long left, long right) {
    COMBINATIONS.incrementAndGet();
    return left + right;
  }

  /** Wraps a cell and reports, with its result, whether it ran in compiled code. */
  static final class Probe extends NativeCell {
    @Node.Child private NativeCell inner;

    Probe(NativeCell inner) {
      super("probe:" + inner.name(), inner.arity());
      this.inner = inner;
    }

    @Override
    public Object execute(Object[] arguments) {
      return new Object[] {inner.execute(arguments), CompilerDirectives.inCompiledCode()};
    }
  }

  /**
   * The canaries (canary.c), each called through its generated leaf binding. Each prints
   * {@code <name>=survived} only if the corrupted edge was not taken and nothing trapped.
   */
  private static boolean canary(String[] args) {
    switch (args[0]) {
      case "canary-native" -> HardeningApi.canaryNativeFrame();
      case "canary-java" -> canaryJavaCaller(Long.parseLong(args[1]));
      case "canary-forward" -> HardeningApi.canaryForwardEdge(Long.parseLong(args[1]));
      default -> {
        return false;
      }
    }
    System.out.println(args[0] + "=survived");
    return true;
  }

  /**
   * Calls {@link #canaryJava}, so the address that method returns to lies in a small method whose
   * machine code the suite reads. Kept out of line by {@code -H:NeverInline}, as is canaryJava.
   */
  static long canaryJavaCaller(long slotOffset) {
    return canaryJava(slotOffset) + 1;
  }

  /**
   * The Java frame the Java-frame canary corrupts: a compiled method of its own (never inlined, see
   * the image build) that calls the leaf through the generated binding. The leaf replaces this
   * frame's saved return address, {@code slotOffset} bytes above the stack pointer at the call.
   */
  static long canaryJava(long slotOffset) {
    return HardeningApi.canaryJavaFrame(slotOffset);
  }

  public static void main(String[] args) throws Throwable {
    if (args.length == 0) throw new IllegalArgumentException("usage: <shape> [canary argument]");
    if (args[0].startsWith("canary-") && canary(args)) return;
    if (args.length != 1) throw new IllegalArgumentException("usage: <shape>");
    String shape = args[0];
    if (shape.equals("smoke")) {
      SmokeMain.main(args);
      return;
    }
    // The overrun canaries of stack-fortify-relro, through the generated bindings (smoke.c). Each
    // prints survived only if the overrun went undetected.
    switch (shape) {
      case "stack-overrun" -> {
        System.out.println("stack-overrun=survived " + HardeningApi.stackOverrun(8));
        return;
      }
      case "memcpy-overrun" -> {
        System.out.println("memcpy-overrun=survived " + HardeningApi.memcpyOverrun(8));
        return;
      }
      default -> {}
    }
    long value =
        switch (shape) {
          case "leaf" -> HardeningApi.leaf(41);
          case "transition" -> HardeningApi.transition(41);
          case "callback" ->
              once(REDUCTIONS, () -> HardeningApi.invoke(HardeningApi.Literals.reduce.getFunctionPointer(),
                  CurrentIsolate.getCurrentThread(), 20, 22));
          case "rust-callback" -> rustCallback();
          case "export" -> once(REDUCTIONS, () -> HardeningApi.callExport(CurrentIsolate.getCurrentThread(), 20, 22));
          case "ownership" -> ownership();
          case "cell-leaf" -> compiled(new HardeningApiTruffle.leaf_Cell());
          case "cell-transition" -> compiled(new HardeningApiTruffle.transition_Cell());
          case "truffle-upcall" -> withLibrary(HardeningGuest::upcall);
          case "ffm-downcall" -> withLibrary((binding, arena) -> {
            long critical = binding.leaf(41);
            long ordinary = binding.transition(41);
            if (critical != ordinary) throw new AssertionError("critical " + critical + ", ordinary " + ordinary);
            return ordinary;
          });
          case "ffm-upcall" ->
              withLibrary((binding, arena) ->
                  once(COMBINATIONS, () -> binding.combine(HardeningApiFFM.CombineUpcalls.create(arena), 20, 22)));
          default -> throw new IllegalArgumentException("unknown shape " + shape);
        };
    System.out.println(shape + "=" + value);
  }

  interface Call {
    long call() throws Throwable;
  }

  interface LibraryCall {
    long call(HardeningApiFFM.LibraryBinding binding, Arena arena) throws Throwable;
  }

  /** Runs a call that must reach its Java target exactly once. */
  private static long once(AtomicInteger counter, Call call) throws Throwable {
    int before = counter.get();
    long result = call.call();
    if (counter.get() != before + 1) throw new AssertionError("Java target ran " + (counter.get() - before) + " times");
    return result;
  }

  /** Native code calls the Rust callback through the pointer Java hands it, exactly once. */
  private static long rustCallback() {
    long before = rustCalls();
    if (before < 0) throw new IllegalStateException("callback.rs is not linked into this image");
    long result = HardeningApi.invoke(rustReducer(), CurrentIsolate.getCurrentThread(), 20, 22);
    long ran = rustCalls() - before;
    if (ran != 1) throw new AssertionError("Rust callback ran " + ran + " times");
    return result;
  }

  /** The FFM binding over the shared library built beside the image from the same impl.c. */
  private static long withLibrary(LibraryCall call) throws Throwable {
    Path library = Path.of(ProcessProperties.getExecutableName()).resolveSibling(System.mapLibraryName("hardening"));
    try (Arena arena = Arena.ofConfined()) {
      return call.call(new HardeningApiFFM.LibraryBinding(library, arena), arena);
    }
  }

  /** A token made through the out-slot constructor, read, then destroyed through its destructor. */
  private static long ownership() {
    var destroy = new AtomicLong();
    var token = HardeningApiOwnership.Token.create((address, destructor, thread) -> {
      if (thread != null) throw new AssertionError("shared resource with a required thread");
      destroy.set(address);
      return destructor;
    }, status -> {
      throw new AssertionError("tokenOpen failed with status " + status);
    }, 41);
    if (HardeningApi.tokensLive() != 1) throw new AssertionError("constructor did not create one token");
    long value = HardeningApi.tokenValue(WordFactory.pointer(destroy.get()));
    token.destroy(destroy.get());
    if (HardeningApi.tokensLive() != 0) throw new AssertionError("destructor did not release the token");
    return value;
  }

  /** Runs a cell until it executes in runtime-compiled code and returns that execution's result. */
  private static long compiled(NativeCell cell) {
    try (Context context = Context.newBuilder().allowExperimentalOptions(true)
        .option("engine.CompileImmediately", "true").option("engine.BackgroundCompilation", "false")
        .option("engine.MultiTier", "false").option("engine.CompilationFailureAction", "Throw").build()) {
      context.enter();
      try {
        NativeFunction function = new Probe(cell).function();
        for (int i = 0; i < 10; i++) {
          Object[] outcome = (Object[]) function.call(41L);
          if ((Boolean) outcome[1]) return (Long) outcome[0];
        }
        throw new AssertionError(cell.name() + " did not run in compiled code");
      } finally {
        context.leave();
      }
    }
  }
}
