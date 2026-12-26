// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import org.graalvm.nativeimage.ImageInfo;
import org.graalvm.nativeimage.c.function.CFunction;

public final class Records {
  @CFunction("dc_record_address")
  static native long address(int index);

  @CFunction("dc_record_reference")
  static native int reference(int index, long output);

  @SuppressWarnings("restricted")
  private static MethodHandle referenceHandle(SymbolLookup lookup) {
    return Linker.nativeLinker()
        .downcallHandle(
            lookup.find("dc_record_reference").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
  }

  private static int reference(MethodHandle handle, int index, MemorySegment output) {
    if (ImageInfo.inImageCode()) return reference(index, output.address());
    try {
      return (int) handle.invokeExact(index, output);
    } catch (Throwable ex) {
      throw new AssertionError(ex);
    }
  }

  interface Compiled {
    void check(DynCall.RecordPlan plan, long target, long[] raw, long[] scratch, long output);
  }

  static void reject(Runnable action) {
    try {
      action.run();
    } catch (IllegalArgumentException expected) {
      return;
    }
    throw new AssertionError("invalid record frame accepted");
  }

  public static void probe(Path cases) throws Exception {
    run(cases, null, null);
  }

  static void run(Path cases, SymbolLookup lookup, Compiled compiled) throws Exception {
    MethodHandle typed = ImageInfo.inImageCode() ? null : referenceHandle(lookup);
    int index = 0;
    for (String line : Files.readAllLines(cases)) {
      String[] parts = line.split(" ");
      String sig = parts[0];
      byte[] descriptor = HexFormat.of().parseHex(parts[1]);
      byte[] expected = HexFormat.of().parseHex(parts[2]);
      var plan = DynCall.RecordPlan.decode(descriptor, lookup);
      long[] raw = new long[plan.inputWords()];
      long[] scratch = new long[plan.scratchWords()];
      Arrays.fill(scratch, -1);
      boolean image = ImageInfo.inImageRuntimeCode();
      long target =
          image ? address(index) : lookup.find("dc_record" + index).orElseThrow().address();
      try (var arena = Arena.ofConfined()) {
        var output = arena.allocate(80, 16).fill((byte) 0xa5);
        if (raw.length != parts.length - 3 || plan.resultBytes() != expected.length)
          throw new AssertionError(sig);
        for (int j = 0; j < raw.length; j++) {
          String word = parts[j + 3];
          if (word.startsWith("@")) {
            byte[] bytes = HexFormat.of().parseHex(word.substring(1));
            raw[j] =
                arena.allocate(bytes.length, 16).copyFrom(MemorySegment.ofArray(bytes)).address();
          } else raw[j] = Long.parseUnsignedLong(word);
        }
        if (index == 0) {
          reject(() -> DynCall.RecordPlan.decode(descriptor, lookup, "invalid"));
          reject(() -> plan.call(target, raw, scratch, 0));
          reject(() -> plan.call(target, raw, raw, output.address()));
          for (int j : new int[] {0, 4, 5, 6, 7, 8, 10, 11, 12, 13, 15}) {
            byte[] bad = descriptor.clone();
            bad[j] = (byte) 255;
            reject(() -> DynCall.RecordPlan.decode(bad, lookup, "none"));
          }
          if (compiled != null) compiled.check(plan, target, raw, scratch, output.address());
        }
        if (index == 1) {
          byte[] scalar = {'M', 'D', 'C', 1, descriptor[4], 0, 0, 0, -1, 1, 8, 0, 8, 0, 0, 0};
          var capture = DynCall.RecordPlan.decode(scalar, lookup);
          if (capture.call(target, raw, scratch, output.address()) != 42
              || output.get(ValueLayout.JAVA_LONG, 0) != 111L)
            throw new AssertionError("MDC1 capture");
        }
        if (index == 2) {
          var uncaptured = DynCall.RecordPlan.decode(descriptor, lookup, "none");
          if (uncaptured.call(target, raw, new long[uncaptured.scratchWords()], output.address())
                  != 0
              || output.get(ValueLayout.JAVA_LONG, 0) != 111L
              || output.get(ValueLayout.JAVA_LONG, 8) != 112L)
            throw new AssertionError("MDA1 uncaptured");
          output.fill((byte) 0xa5);
        }
        var direct = arena.allocate(80, 16).fill((byte) 0xa5);
        int status = reference(typed, index, direct);
        if (status != 42)
          throw new AssertionError(sig + " case " + index + " typed C status " + status);
        int error = plan.call(target, raw, scratch, output.address());
        if (error != 42)
          throw new AssertionError(sig + " case " + index + " arguments or errno " + error);
        for (int j = 0; j < output.byteSize(); j++) {
          // Bytes 10..15 of the x87 value are padding.
          if (descriptor[4] == 0
              && "qI".indexOf(sig.charAt(0)) >= 0
              && j < expected.length
              && j % 16 >= 10) continue;
          byte want = j < expected.length ? expected[j] : (byte) 0xa5;
          if (direct.get(ValueLayout.JAVA_BYTE, j) != want)
            throw new AssertionError(sig + " case " + index + " typed C byte " + j);
          if (output.get(ValueLayout.JAVA_BYTE, j) != want)
            throw new AssertionError(sig + " case " + index + " output byte " + j);
        }
      }
      index++;
    }
    System.out.println(index + " aggregate calls passed");
  }
}
