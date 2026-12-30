// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import org.graalvm.nativeimage.ImageInfo;
import org.graalvm.nativeimage.c.function.CFunction;

public final class NamedDouble {
  @CFunction("dc_fixed_address")
  static native long fixedAddress();

  static void check(DynCall.Plan plan, long address, double expected) {
    long[] raw = {Double.doubleToRawLongBits(1.25)};
    long result = plan.call(address, raw, new long[plan.scratchWords()]);
    if (result != Double.doubleToRawLongBits(expected))
      throw new AssertionError("Unexpected result " + Double.longBitsToDouble(result));
  }

  @CFunction("dc_variadic_address")
  static native long variadicAddress();

  @CFunction("dc_probe_address")
  static native long probeAddress();

  @CFunction("dc_signal_address")
  static native long signalAddress();

  @CFunction("dc_errno_address")
  static native long errnoAddress();

  @CFunction("dc_socket_address")
  static native long socketAddress();

  @CFunction("dc_words_address")
  static native long wordsAddress();

  // The high four bytes guard the end of the little-endian Windows error cell.
  private static final long GUARD = 0x1234567800000000L;

  static long seed(MemorySegment cell, int previous) {
    cell.set(ValueLayout.JAVA_LONG, 0, GUARD | Integer.toUnsignedLong(previous));
    return cell.address();
  }

  static void verify(MemorySegment cell, long result, long expected, int error) {
    if (result != expected
        || cell.get(ValueLayout.JAVA_LONG, 0) != (GUARD | Integer.toUnsignedLong(error)))
      throw new AssertionError("scalar result, error or guard changed");
  }

  static void scalarCapture(byte[] variadic) {
    try (var arena = Arena.ofConfined()) {
      var cell = arena.allocate(ValueLayout.JAVA_LONG);
      var errno = ErrnoCall.Plan.boundedLeaf(ErrnoCall.Plan.encode(ErrnoCall.Scalar.U64));
      verify(cell, errno.callWordsCaptured(errnoAddress(), seed(cell, 22), true), 22, 34);
      var socket = SocketCall.Plan.decode(SocketCall.Plan.encode(SocketCall.Scalar.U64));
      verify(
          cell,
          socket.callCaptured(
              socketAddress(),
              seed(cell, 10004),
              true,
              new long[0],
              new long[socket.scratchWords()]),
          10004,
          10054);

      long code = 0x81234567deadbeefL;
      var u64 = DynCall.Scalar.U64;
      var unary = DynCall.Plan.boundedLeaf(DynCall.Plan.encode(u64, u64));
      verify(
          cell,
          unary.callWordsCaptured(signalAddress(), seed(cell, 17), false, code),
          code + 1,
          0xdeadbeef);
      for (var plan :
          new DynCall.Plan[] {DynCall.Plan.decode(variadic), DynCall.Plan.boundedLeaf(variadic)}) {
        long[] raw = {Double.doubleToRawLongBits(1.25)};
        verify(
            cell,
            plan.callCaptured(
                variadicAddress(), seed(cell, 0), false, raw, new long[plan.scratchWords()]),
            Double.doubleToRawLongBits(3.25),
            321);
      }

      // Exercise partial and full register and stack frames, including zero-padded raw arrays.
      for (int n : new int[] {1, 4, 5, 12, 13, 36}) {
        var types = new DynCall.Scalar[n];
        java.util.Arrays.fill(types, u64);
        var plan = DynCall.Plan.decode(DynCall.Plan.encode(u64, types));
        long[] raw = new long[n];
        raw[0] = n;
        long expected = 0x98765432L;
        for (int i = 1; i < n; i++) {
          raw[i] = i;
          expected = expected * 31 + i;
        }
        verify(
            cell,
            plan.callCaptured(
                wordsAddress(), seed(cell, 0x98765432), true, raw, new long[plan.scratchWords()]),
            expected,
            0xdeadbeef);
        if (n == 5)
          verify(
              cell,
              plan.callWordsCaptured(wordsAddress(), seed(cell, 0x98765432), true, 5, 1, 2, 3, 4),
              expected,
              0xdeadbeef);
      }
    }
  }

  static void capture(String source, long code) {
    byte[] signature = {'M', 'D', 'C', 1, 3, 0, 0, 0, -1, 1, 8, 0, 8, 0, 0, 0};
    var plan = DynCall.RecordPlan.decode(signature, null, source);
    try (var arena = Arena.ofConfined()) {
      var result = arena.allocate(ValueLayout.JAVA_LONG);
      long error =
          plan.call(
              signalAddress(), new long[] {code}, new long[plan.scratchWords()], result.address());
      if (error != code || result.get(ValueLayout.JAVA_LONG, 0) != code + 1)
        throw new AssertionError(source + " error or result changed");
    }
  }

  @SuppressWarnings("restricted")
  public static void main(String[] args) throws Exception {
    var row =
        Files.readAllLines(Path.of(args[0])).stream()
            .filter(line -> line.startsWith("3\t"))
            .findFirst()
            .orElseThrow()
            .split("\t");
    var fixed = HexFormat.of().parseHex(row[1]);
    var variadic = HexFormat.of().parseHex(row[2]);
    if (ImageInfo.inImageRuntimeCode()) {
      scalarCapture(variadic);
      capture("last_error", 1234L);
      capture("wsa", 10004L); // WSAEINTR
      check(DynCall.Plan.decode(fixed), fixedAddress(), 2.25);
      check(DynCall.Plan.boundedLeaf(fixed), fixedAddress(), 2.25);
      check(DynCall.Plan.decode(variadic), variadicAddress(), 3.25);
      check(DynCall.Plan.boundedLeaf(variadic), variadicAddress(), 3.25);
      // Observe RCX and XMM0 before the callee homes arguments.
      byte[] probe = variadic.clone();
      probe[10] = 5;
      for (var plan :
          new DynCall.Plan[] {DynCall.Plan.decode(probe), DynCall.Plan.boundedLeaf(probe)}) {
        long[] raw = {Double.doubleToRawLongBits(1.25)};
        if (plan.call(probeAddress(), raw, new long[plan.scratchWords()]) != 1)
          throw new AssertionError("missing duplicated FP register");
        try (var arena = Arena.ofConfined()) {
          var cell = arena.allocate(ValueLayout.JAVA_LONG);
          verify(
              cell,
              plan.callCaptured(
                  probeAddress(), seed(cell, 779), true, raw, new long[plan.scratchWords()]),
              1,
              779);
        }
      }
    } else {
      try (var arena = Arena.ofConfined()) {
        var library = SymbolLookup.libraryLookup(Path.of(args[1]), arena);
        check(DynCall.Plan.decode(fixed), library.find("dc_fixed").orElseThrow().address(), 2.25);
        check(
            DynCall.Plan.decode(variadic),
            library.find("dc_variadic").orElseThrow().address(),
            3.25);
      }
    }
    System.out.println("Windows named double passed");
  }
}
