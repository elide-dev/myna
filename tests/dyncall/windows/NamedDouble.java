// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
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

  static void unsupported(Runnable decode) {
    try {
      decode.run();
    } catch (UnsupportedOperationException expected) {
      if (!expected.getMessage().contains("duplicate register adapter")) throw expected;
      return;
    }
    throw new AssertionError("Windows variadic FP plan accepted without the duplicate adapter");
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
      check(DynCall.Plan.decode(fixed), fixedAddress(), 2.25);
      check(DynCall.Plan.boundedLeaf(fixed), fixedAddress(), 2.25);
      unsupported(() -> DynCall.Plan.decode(variadic));
      unsupported(() -> DynCall.Plan.boundedLeaf(variadic));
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
