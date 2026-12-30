// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.frame.VirtualFrame;
import com.oracle.truffle.api.nodes.RootNode;
import dev.elide.myna.truffle.NativeCellException;
import dev.elide.myna.truffle.NativePointer;
import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.concurrent.FutureTask;
import org.graalvm.nativeimage.ImageInfo;
import org.graalvm.nativeimage.c.function.CFunction;
import org.graalvm.polyglot.Context;

public final class Sites {
  @CFunction("dc_address")
  static native long address(int index);

  static final class RecordRoot extends RootNode {
    @Child private DynCall.RecordCallNode call;

    RecordRoot(DynCall.RecordPlan plan) {
      super(null);
      call = new DynCall.RecordCallNode(plan);
    }

    @Override
    public Object execute(VirtualFrame frame) {
      Object[] args = frame.getArguments();
      int error = call.execute((long) args[0], (long[]) args[1], (long[]) args[2], (long) args[3]);
      return CompilerDirectives.inCompiledCode() ? error : -1;
    }
  }

  static void compiledRecord(
      DynCall.RecordPlan plan, long target, long[] raw, long[] scratch, long output) {
    var guest = new RecordRoot(plan).getCallTarget();
    for (int j = 0; j < 64; j++) {
      int error = (int) guest.call(target, raw, scratch, output);
      if (error != 42 && (j >= 10 || error != -1)) throw new AssertionError("compiled MDA1");
    }
  }

  static final class GuestRoot extends RootNode {
    @Child private DynCall.DynCallNode node;

    GuestRoot(DynCall.Plan plan) {
      super(null);
      node = new DynCall.DynCallNode(plan);
    }

    @Override
    public Object execute(VirtualFrame frame) {
      Object[] args = frame.getArguments();
      long address = (long) args[0];
      Object[] guest = (Object[]) args[1];
      long[] raw = (long[]) args[2];
      long[] scratch = (long[]) args[3];
      long mismatch = 0;
      for (int i = 0; i < 4096; i++) {
        mismatch |=
            node.executeGuest(address, guest, raw, scratch) ^ Double.doubleToRawLongBits(3.75);
      }
      return CompilerDirectives.inCompiledCode() && mismatch == 0;
    }
  }

  static volatile Object allocationCanary;

  static com.sun.management.ThreadMXBean allocationCounter() {
    var bean =
        (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
    if (!bean.isThreadAllocatedMemorySupported())
      throw new AssertionError("missing allocation counter");
    bean.setThreadAllocatedMemoryEnabled(true);
    long thread = Thread.currentThread().threadId();
    long start = bean.getThreadAllocatedBytes(thread);
    allocationCanary = new byte[4096];
    if (start < 0 || bean.getThreadAllocatedBytes(thread) - start < 4096)
      throw new AssertionError("invalid allocation counter");
    return bean;
  }

  static void allocated(DynCall.Plan plan, long address) {
    var target = new GuestRoot(plan).getCallTarget();
    Object[] guest = {-1, 255, -2, 65535, -3, 4294967295L, 1.25d, 2.5f};
    long[] raw = new long[plan.arity()], scratch = new long[plan.scratchWords()];
    var bean = allocationCounter();
    long thread = Thread.currentThread().threadId();
    for (int i = 0; i < 32; i++) target.call(address, guest, raw, scratch);
    long before = bean.getThreadAllocatedBytes(thread);
    Object correct = target.call(address, guest, raw, scratch);
    long bytes = bean.getThreadAllocatedBytes(thread) - before;
    // Allow only the host-to-root invocation, far below one heap object per iteration.
    if (!Boolean.TRUE.equals(correct) || bytes < 0 || bytes > 1024)
      throw new AssertionError("compiled guest call failed or allocated " + bytes);
    System.out.println("MDC1 guest allocated " + bytes + " bytes over 4096 compiled calls");
  }

  static void guestPointers(DynCall.Plan plan, long address) {
    var node = new DynCall.DynCallNode(plan);
    long[] raw = {0}, scratch = new long[plan.scratchWords()];
    if (node.executeGuest(address, new Object[] {NativePointer.of(address)}, raw, scratch)
        != address) throw new AssertionError("pointer coercion");
    reject(() -> node.executeGuest(address, new Object[0], raw, scratch));
    try {
      node.executeGuest(address, new Object[] {address}, raw, scratch);
    } catch (NativeCellException expected) {
      return;
    }
    throw new AssertionError("unexpected raw pointer");
  }

  static final class CallRoot extends RootNode {
    @Child private DynCall.DynCallNode call;

    CallRoot(DynCall.Plan plan) {
      super(null);
      call = new DynCall.DynCallNode(plan);
    }

    @Override
    public Object execute(VirtualFrame frame) {
      Object[] args = frame.getArguments();
      long result = call.execute((long) args[0], (long[]) args[1], (long[]) args[2]);
      return CompilerDirectives.inCompiledCode() ? Long.valueOf(result) : Boolean.FALSE;
    }
  }

  static void compiled(DynCall.Plan plan, long inc, long dec) {
    var target = new CallRoot(plan).getCallTarget();
    long[] scratch = new long[plan.scratchWords()];
    long[] args = new long[1];
    for (int i = 0; i < 1024; i++) {
      args[0] = i;
      boolean plus = (i & 1) == 0;
      Object actual = target.call(plus ? inc : dec, args, scratch);
      if (i < 10 && Boolean.FALSE.equals(actual)) continue;
      if (!Long.valueOf(plus ? i + 1 : i - 1).equals(actual))
        throw new AssertionError("compiled call " + i + " got " + actual);
    }
  }

  static void compiledFloat(DynCall.Plan plan, long targetAddress) {
    var target = new CallRoot(plan).getCallTarget();
    long[] scratch = new long[plan.scratchWords()];
    long[] args = new long[1];
    for (int i = 0; i < 64; i++) {
      args[0] = Float.floatToRawIntBits(i + 0.5f);
      Object actual = target.call(targetAddress, args, scratch);
      if (i < 10 && Boolean.FALSE.equals(actual)) continue;
      long expected = Integer.toUnsignedLong(Float.floatToRawIntBits(-i - 0.5f));
      if (!Long.valueOf(expected).equals(actual)) throw new AssertionError("compiled float " + i);
    }
  }

  static void reject(Runnable operation) {
    try {
      operation.run();
    } catch (IllegalArgumentException expected) {
      return;
    }
    throw new AssertionError("invalid input accepted");
  }

  static void captureWords(DynCall.Plan plan, long target, int seed) {
    try (var arena = Arena.ofConfined()) {
      // The slot is int-aligned but not word-aligned. Guard both neighbors against overwrites.
      var cell = arena.allocate(12, 8).fill((byte) 0x5a);
      long error = cell.address() + 4;
      cell.set(ValueLayout.JAVA_INT, 4, seed);
      if (plan.callWordsCaptured(target, error, true, seed + 1) != seed
          || cell.get(ValueLayout.JAVA_INT, 4) != seed + 1)
        throw new AssertionError("first word call did not restore and capture errno");

      long[] raw = {seed + 2}, scratch = new long[plan.scratchWords()];
      for (int i = 0; i < 64; i++) {
        if (Thread.currentThread().isVirtual()) Thread.yield();
        cell.set(ValueLayout.JAVA_INT, 4, seed + i);
        if (plan.callCaptured(target, error, true, raw, scratch) != seed + i
            || cell.get(ValueLayout.JAVA_INT, 4) != raw[0])
          throw new AssertionError("scalar errno round trip");
      }
      // Without restoration only the outgoing errno is defined.
      plan.callWordsCaptured(target, error, false, seed + 3);
      if (cell.get(ValueLayout.JAVA_INT, 4) != seed + 3)
        throw new AssertionError("word errno capture");
      plan.callCaptured(target, error, false, raw, scratch);
      if (cell.get(ValueLayout.JAVA_INT, 4) != raw[0])
        throw new AssertionError("scalar errno capture");

      cell.set(ValueLayout.JAVA_INT, 4, seed);
      reject(() -> plan.callWordsCaptured(0, error, true, 1));
      reject(() -> plan.callWordsCaptured(target, 0, true, 1));
      reject(() -> plan.callWordsCaptured(target, error + 1, false, 1));
      reject(() -> plan.callWordsCaptured(target, error, true));
      reject(() -> plan.callWordsCaptured(target, error, true, 1, 2));
      reject(() -> plan.callCaptured(0, error, true, raw, scratch));
      reject(() -> plan.callCaptured(target, 0, false, raw, scratch));
      reject(() -> plan.callCaptured(target, error + 1, true, raw, scratch));
      reject(() -> plan.callCaptured(target, error, true, new long[0], scratch));
      reject(() -> plan.callCaptured(target, error, true, raw, raw));
      if (cell.get(ValueLayout.JAVA_INT, 0) != 0x5a5a5a5a
          || cell.get(ValueLayout.JAVA_INT, 4) != seed
          || cell.get(ValueLayout.JAVA_INT, 8) != 0x5a5a5a5a)
        throw new AssertionError("errno slot extent or rejected call wrote errno");
    }
  }

  static void captureThreads(DynCall.Plan plan, long target) throws Exception {
    var other = new FutureTask<Void>(() -> captureWords(plan, target, 0x1234567), null);
    var virtual = new FutureTask<Void>(() -> captureWords(plan, target, 0x2345678), null);
    Thread.ofPlatform().start(other);
    Thread.ofVirtual().start(virtual);
    captureWords(plan, target, 0x7654321);
    other.get();
    virtual.get();
    if (!ImageInfo.inImageCode()) return;
    // Separate setup and validation from the steady-state calls.
    var bean = allocationCounter();
    long thread = Thread.currentThread().threadId();
    try (var arena = Arena.ofConfined()) {
      var cell = arena.allocateFrom(ValueLayout.JAVA_INT, 0);
      long error = cell.address();
      long[] raw = {0}, scratch = new long[plan.scratchWords()];
      // Materialize the caller's arrays before the allocation counter starts.
      long mismatch = plan.callCaptured(target, error, true, raw, scratch);
      long before = bean.getThreadAllocatedBytes(thread);
      for (int i = 0; i < 4096; i++) {
        raw[0] = 2 * i + 1;
        mismatch |= plan.callCaptured(target, error, true, raw, scratch) ^ (2 * i);
        mismatch |= plan.callWordsCaptured(target, error, true, 2 * i + 2) ^ raw[0];
      }
      long bytes = bean.getThreadAllocatedBytes(thread) - before;
      if (mismatch != 0 || cell.get(ValueLayout.JAVA_INT, 0) != 8192 || bytes != 0)
        throw new AssertionError("errno capture failed or allocated " + bytes);
      System.out.println("8192 scalar captures with zero allocated bytes");
    }
  }

  static void captureMixed(DynCall.Plan plan, long target, long[] raw) {
    try (var arena = Arena.ofConfined()) {
      var cell = arena.allocateFrom(ValueLayout.JAVA_INT, 37);
      long error = cell.address();
      long[] scratch = new long[plan.scratchWords()];
      Arrays.fill(scratch, -1);
      if (plan.callCaptured(target, error, true, raw, scratch)
              != Double.doubleToRawLongBits(37 + 3.75)
          || cell.get(ValueLayout.JAVA_INT, 0) != 0x10203)
        throw new AssertionError("mixed arguments, floating result or errno");
      reject(() -> plan.callCaptured(target, error, true, raw, new long[scratch.length - 1]));
    }
  }

  static void invalid(byte[] descriptor, long address) {
    for (int i = 0; i < descriptor.length; i++) {
      byte[] malformed = descriptor.clone();
      malformed[i] ^= (byte) 0x80;
      reject(() -> DynCall.Plan.decode(malformed));
    }
    reject(() -> DynCall.Plan.decode(Arrays.copyOf(descriptor, 11)));
    byte[] wrong = descriptor.clone();
    wrong[4] = (byte) (descriptor[4] == 0 ? 2 : 0);
    reject(() -> Other.Plan.decode(wrong));
    var plan = DynCall.Plan.decode(descriptor);
    long[] scratch = new long[plan.scratchWords()];
    reject(() -> plan.call(0, new long[1], scratch));
    reject(() -> plan.call(address, new long[0], scratch));
    long[] alias = new long[1];
    reject(() -> plan.call(address, alias, alias));
  }

  static void largeApplePlan(boolean image) {
    // Eight register arguments and 247 one-byte stack arguments fit in K=32.
    byte[] descriptor = new byte[12 + 4 * 255];
    byte[] header = {'M', 'D', 'C', 1, 2, 32, 0, 0, -1, -1, 0, 0};
    System.arraycopy(header, 0, descriptor, 0, header.length);
    for (int i = 0; i < 255; i++) {
      descriptor[12 + 4 * i] = 2;
      descriptor[13 + 4 * i] = (byte) (i < 8 ? 0 : 3);
      descriptor[14 + 4 * i] = (byte) (i < 8 ? i : i - 8);
    }
    try {
      if (DynCall.Plan.decode(descriptor).arity() != 255 || !image)
        throw new AssertionError("unexpected arity support");
    } catch (UnsupportedOperationException expected) {
      if (image || !expected.getMessage().contains("arity limit")) throw expected;
    }
  }

  @CFunction("dc_pair_address")
  static native long pairAddress();

  static void pair(byte abi, SymbolLookup lookup) {
    byte[] descriptor = {'M', 'D', 'A', 1, abi, 0, 3, 16, 0, 2, 0, 0, 0, 0, 0, 16, 1, 0, 8, 16};
    var plan = DynCall.RecordPlan.decode(descriptor, lookup, "none");
    long address =
        ImageInfo.inImageCode() ? pairAddress() : lookup.find("dc_pair").orElseThrow().address();
    try (var arena = Arena.ofConfined()) {
      var output = arena.allocate(24, 16).fill((byte) 0);
      long dst = output.address();
      reject(() -> plan.callPair(0, 1, 2, dst));
      reject(() -> plan.callPair(address, 1, 2, 0));
      reject(() ->
          DynCall.RecordPlan.decode(descriptor, lookup, "errno").callPair(address, 1, 2, dst));
      descriptor[7] = 15;
      reject(
          () -> DynCall.RecordPlan.decode(descriptor, lookup, "none").callPair(address, 1, 2, dst));
      plan.callPair(address, Long.MAX_VALUE, 0, dst);
      if (output.get(ValueLayout.JAVA_LONG, 0) != Long.MIN_VALUE
          || output.get(ValueLayout.JAVA_LONG, 8) != -1
          || output.get(ValueLayout.JAVA_LONG, 16) != 0)
        throw new AssertionError("pair words or result extent");
    }
  }

  @SuppressWarnings("restricted")
  public static void main(String[] args) throws Exception {
    boolean image = ImageInfo.inImageRuntimeCode();
    SymbolLookup lookup =
        image ? null : SymbolLookup.libraryLookup(Path.of(args[1]), Arena.global());
    var cases = Files.readAllLines(Path.of(args[0]));
    Path records = Path.of(args[0]).resolveSibling("records");
    if (!image) Records.run(records, lookup, null);
    byte[] inc = null, single = null, mixed = null;
    long singleAddress = 0;
    Runnable reentry = null;
    for (int i = 0; i < cases.size(); i++) {
      String[] parts = cases.get(i).split(" ", -1);
      String name = parts[0];
      boolean measure = image && args.length == 4;
      if (measure && !name.equals("dispatch")) continue;
      long target = image ? address(i) : lookup.find("dc_" + name).orElseThrow().address();
      byte[] descriptor = HexFormat.of().parseHex(parts[1]);
      var plan = DynCall.Plan.decode(descriptor);
      if (measure) {
        Dispatch.measure(plan, target, args[1], Integer.parseInt(args[2]), Long.parseLong(args[3]));
        return;
      }
      if (name.equals("single")) {
        single = descriptor;
        singleAddress = target;
      }
      int count = plan.arity();
      long[] raw = new long[count];
      for (int j = 0; j < count; j++) raw[j] = Long.parseUnsignedLong(parts[3 + j]);
      long expected = Long.parseUnsignedLong(parts[2]);
      if (name.equals("inc")) {
        long swap = image ? address(-1) : lookup.find("dc_swap_errno").orElseThrow().address();
        captureThreads(plan, swap);
        captureThreads(DynCall.Plan.boundedLeaf(descriptor), swap);
      }
      if (name.equals("reenter")) {
        // Stay out of the leaf matrix even if this signature changes.
        reject(() -> DynCall.Plan.boundedLeaf(descriptor));
        long[] frame =
            Arrays.stream(parts, 3 + count, parts.length).mapToLong(Long::parseLong).toArray();
        new Reentry(plan, target).run(raw, expected, frame);
        long nestedResult = expected;
        reentry = () -> Reentry.bound(plan, target, raw, nestedResult, frame);
        if (!image) reentry.run();
        continue;
      }
      if (name.equals("conformance")) {
        Conformance.run(plan, target);
        continue;
      }
      if (name.equals("dispatch")) {
        Reentry.dispatch(plan, target);
        continue;
      }
      if (name.equals("echo")) {
        expected = raw[0] = target;
        guestPointers(plan, target);
      }
      switch (name) {
        case "inc", "dec", "echo" -> {
          if (plan.callWords(target, raw[0]) != expected
              || DynCall.Plan.boundedLeaf(descriptor).callWords(target, raw[0]) != expected)
            throw new AssertionError(name + " word call");
          reject(() -> plan.callWords(0, raw[0]));
          reject(() -> plan.callWords(target));
          reject(() -> plan.callWords(target, raw[0], 0));
        }
        case "spill" -> {
          if (plan.callWords(
                  target, raw[0], raw[1], raw[2], raw[3], raw[4], raw[5], raw[6], raw[7], raw[8])
              != expected) throw new AssertionError("word spill");
        }
        case "single", "asdouble" -> reject(() -> plan.callWords(target, raw[0]));
        case "nothing" -> reject(() -> plan.callWords(target));
        case "varword" -> reject(() -> plan.callWords(target, raw[0], raw[1]));
      }
      Reentry.raw(name, descriptor, plan, raw, expected);
      if (i == 0) {
        pair(descriptor[4], lookup);
        invalid(descriptor, target);
        if (descriptor[4] == 2) largeApplePlan(image);
        inc = descriptor;
      }
      long[] scratch = new long[plan.scratchWords()];
      if (name.equals("mixed")) {
        mixed = descriptor;
        long swap = image ? address(-2) : lookup.find("dc_mixed_errno").orElseThrow().address();
        captureMixed(plan, swap, raw);
        captureMixed(DynCall.Plan.boundedLeaf(descriptor), swap, raw);
        reject(() -> plan.call(target, raw, new long[scratch.length - 1]));
      }
      boolean direct =
          switch (name) {
            case "inc", "dec", "echo", "nothing", "wide", "spill", "asdouble" -> true;
            case "varword" -> descriptor[4] != 2;
            default -> false;
          };
      if (direct != (scratch.length == 0)) throw new AssertionError(name + " scratch size");
      Arrays.fill(scratch, -1);
      long result = plan.call(target, raw, scratch);
      if (result != expected)
        throw new AssertionError(name + " got " + result + " expected " + expected);
      // A successful C call only proves what the callee read. Check the unused
      // register words, narrow extensions and stack packing independently too.
      if (image && name.equals("mixed")) {
        int gp = descriptor[4] == 0 ? 6 : 8;
        long[] reference = new long[plan.scratchWords()];
        long[] integers = {-1, 255, -2, 65535, -3, 4294967295L};
        System.arraycopy(integers, 0, reference, 0, integers.length);
        reference[gp] = raw[6];
        reference[gp + 1] = raw[7];
        if (!Arrays.equals(reference, scratch)) throw new AssertionError("prepared registers");
      }
      if (image
          && descriptor[4] == 2
          && name.equals("packed")
          && scratch[16] != 0xfffffffdfffeffffL)
        throw new AssertionError("Apple arm64 packed stack");
      if (image && !direct && parts.length > 3 + count) {
        long[] reference =
            Arrays.stream(parts, 3 + count, parts.length).mapToLong(Long::parseLong).toArray();
        if (!Arrays.equals(reference, scratch)) throw new AssertionError(name + " frame mismatch");
      }
      if (descriptor[5] != 0) {
        reject(() -> DynCall.Plan.boundedLeaf(descriptor));
      } else if (descriptor[8] == -1) { // Exclude variadics, including empty tails.
        if (DynCall.Plan.boundedLeaf(descriptor).call(target, raw, scratch) != expected)
          throw new AssertionError(name + " leaf");
      }
    }
    if (image) {
      try (Context context =
          Context.newBuilder()
              .allowExperimentalOptions(true)
              .option("engine.CompileImmediately", "true")
              .option("engine.BackgroundCompilation", "false")
              .option("engine.MultiTier", "false")
              .option("engine.CompilationFailureAction", "Throw")
              .build()) {
        context.enter();
        try {
          Records.run(records, null, Sites::compiledRecord);
          reentry.run();
          allocated(DynCall.Plan.decode(mixed), address(2));
          allocated(DynCall.Plan.boundedLeaf(mixed), address(2));
          compiled(DynCall.Plan.decode(inc), address(0), address(1));
          compiled(DynCall.Plan.boundedLeaf(inc), address(0), address(1));
          compiledFloat(DynCall.Plan.decode(single), singleAddress);
          compiledFloat(DynCall.Plan.boundedLeaf(single), singleAddress);
        } finally {
          context.leave();
        }
      }
    }
    System.out.println(
        image ? "Native Image and compiled Truffle sites passed" : "JVM sites passed");
  }
}
