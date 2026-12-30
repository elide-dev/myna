// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
import fixture.DynCall.Plan;
import fixture.DynCall.Scalar;
import fixture.Sparse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import org.graalvm.nativeimage.ImageInfo;

/** Cross-check the generated Java encoder against Rust on the host ABI. */
public final class Encoder {
  private static final String CODES = "vbBhHiIlLpfd";
  private static final Scalar[] TYPES = {
    Scalar.VOID, Scalar.I8, Scalar.U8, Scalar.I16, Scalar.U16, Scalar.I32,
    Scalar.U32, Scalar.I64, Scalar.U64, Scalar.POINTER, Scalar.F32, Scalar.F64
  };

  private static Scalar type(char code) {
    return TYPES[CODES.indexOf(code)];
  }

  private static void reject(Runnable operation) {
    try {
      operation.run();
    } catch (IllegalArgumentException expected) {
      return;
    }
    throw new AssertionError("invalid signature accepted");
  }

  public static void main(String[] args) throws Exception {
    int checked = 0;
    for (String line : Files.readAllLines(Path.of("descriptors"))) {
      String[] fields = line.split(" ");
      Scalar result = type(fields[0].charAt(0));
      int named = fields[1].indexOf(':');
      String sig = fields[1].replace(":", "");
      Scalar[] parameters = new Scalar[sig.length()];
      for (int i = 0; i < sig.length(); ++i) parameters[i] = type(sig.charAt(i));
      byte[] bytes = named < 0 ? Plan.encode(result, parameters)
          : Plan.encodeVariadic(result, named, parameters);
      if (!Arrays.equals(bytes, HexFormat.of().parseHex(fields[2])))
        throw new AssertionError("MDC1 mismatch " + line + " got " + HexFormat.of().formatHex(bytes));
      // Exercise every decoder path in the image. Avoid creating thousands of JVM linker handles.
      if ((ImageInfo.inImageCode() || checked < 8) && Plan.decode(bytes).arity() != sig.length())
        throw new AssertionError("arity " + line);
      checked++;
    }

    if (Plan.decode(Plan.encode(Scalar.VOID, Scalar.POINTER)).arity() != 1
        || Plan.decode(Plan.encodeVariadic(Scalar.I32, 1, Scalar.I32, Scalar.F64)).arity() != 2
        || Plan.encodeVariadic(Scalar.F64, 1, Scalar.F64)[8] != 1)
      throw new AssertionError("pointer or variadic plan");
    reject(() -> Plan.encode(Scalar.I64, Scalar.VOID));
    reject(() -> Plan.encodeVariadic(Scalar.I64, 0, Scalar.I64));
    reject(() -> Plan.encodeVariadic(Scalar.I64, 2, Scalar.I64));
    reject(() -> Plan.encodeVariadic(Scalar.I64, 255, new Scalar[255]));
    reject(() -> Plan.encodeVariadic(Scalar.I64, 1, Scalar.I64, Scalar.F32));
    reject(() -> Plan.encodeVariadic(Scalar.I64, 1, Scalar.I64, Scalar.U16));
    reject(() -> Plan.encode(Scalar.I64, new Scalar[256]));
    Scalar[] large = new Scalar[41];
    Arrays.fill(large, Scalar.I64);
    reject(() -> Plan.encode(Scalar.I64, large));

    // This module emits K=8 only. A four-register signature must use the general
    // K=8 site instead of an exact-arity K=0 site that does not exist.
    var word = Sparse.Scalar.I64;
    byte[] descriptor = Sparse.Plan.encode(word, word, word, word, word);
    if (descriptor[5] != 8) throw new AssertionError("missing K=8 fallback");
    var plan = Sparse.Plan.decode(descriptor);
    reject(() -> Sparse.Plan.boundedLeaf(descriptor));
    reject(() -> Plan.decode(descriptor));
    var tooMany = new Sparse.Scalar[17];
    Arrays.fill(tooMany, word);
    reject(() -> Sparse.Plan.encode(word, tooMany));
    if (ImageInfo.inImageCode()) {
      long[] raw = {-1, -2, -3, -4};
      if (plan.call(Probe.target(0), raw, new long[plan.scratchWords()]) != 4294967337L)
        throw new AssertionError("K=8 fallback call");
    }
    System.out.println(checked + " MDC1 descriptors match Rust");
  }
}
