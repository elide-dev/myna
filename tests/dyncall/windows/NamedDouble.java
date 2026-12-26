// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import java.lang.foreign.Arena;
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
