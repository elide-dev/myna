// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
import fixture.DynCall.Plan;
import fixture.DynCall.RecordPlan;
import fixture.DynCall.Scalar;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.SplittableRandom;

/** Mutate Rust's descriptors at the generated Java boundary. Never execute a decoded plan. */
public final class DescriptorFuzz {
  private enum Expect { ACCEPT, REJECT, EITHER }

  private static final HexFormat HEX = HexFormat.of();
  private static final SplittableRandom RNG = new SplittableRandom(264);
  private static final Scalar[] TYPES = Scalar.values();
  private int accepted, rejected;

  private static Plan decode(byte[] input, boolean leaf) {
    try {
      return leaf ? Plan.boundedLeaf(input) : Plan.decode(input);
    } catch (IllegalArgumentException invalid) {
      return null;
    }
  }

  private void check(byte[] input, Expect expected) {
    try {
      RecordPlan record;
      try {
        record = RecordPlan.decode(input, null, "errno");
      } catch (IllegalArgumentException invalid) {
        record = null;
      }
      if ((expected == Expect.ACCEPT && record == null) || (expected == Expect.REJECT && record != null))
        throw new AssertionError("expected " + expected);
      if (record == null) {
        rejected++;
      } else {
        accepted++;
        int registers = switch (input[4]) {
          case 0 -> 14;
          case 1 -> 24;
          case 2 -> 16;
          case 3 -> 4;
          default -> throw new AssertionError("ABI");
        };
        if (record.inputWords() != (input[9] & 255) || record.scratchWords() != registers + input[5])
          throw new AssertionError("record frame size");
      }
      if (input.length >= 3 && input[2] == 'A') return;
      Plan plan = decode(input, false);
      if ((plan == null) != (record == null))
        throw new AssertionError("MDC1 validation differs between Plan and RecordPlan");
      if ((decode(input, true) != null) != (plan != null && input[5] == 0))
        throw new AssertionError("bounded leaf eligibility");
      if (plan == null) return;
      Scalar[] args = new Scalar[plan.arity()];
      for (int i = 0; i < args.length; i++) args[i] = TYPES[input[12 + 4 * i]];
      Scalar result = TYPES[input[10]];
      byte[] canonical = input[8] == -1 ? Plan.encode(result, args)
          : Plan.encodeVariadic(result, input[8] & 255, args);
      if (!Arrays.equals(input, canonical)) throw new AssertionError("noncanonical MDC1 accepted");
    } catch (RuntimeException | AssertionError failure) {
      throw new AssertionError("descriptor " + HEX.formatHex(input), failure);
    }
  }

  private void mutate(byte[] seed) {
    check(seed, Expect.ACCEPT);
    for (int i = 0; i < seed.length; i++) {
      byte[] mutant = seed.clone();
      mutant[i] ^= (byte) (1 << RNG.nextInt(8));
      // Changes to the magic, version, ABI or reserved header byte are always invalid.
      check(mutant, i <= 4 || i == 11 ? Expect.REJECT : Expect.EITHER);
      // MDA1 stores its move count implicitly. A shorter whole list may still be valid.
      check(Arrays.copyOf(seed, i), seed[2] == 'A' && i >= 12 && i % 4 == 0
          ? Expect.EITHER : Expect.REJECT);
    }
    for (int i = 0; i < 32; i++) {
      byte[] mutant = Arrays.copyOf(seed, RNG.nextInt(seed.length + 17));
      for (int j = 0; j < 3 && mutant.length > 0; j++)
        mutant[RNG.nextInt(mutant.length)] = (byte) RNG.nextInt(256);
      check(mutant, Expect.EITHER);
    }
  }

  private void corpus(Path file, int column) throws Exception {
    try (var lines = Files.lines(file)) {
      var seeds = lines.limit(96).toList();
      if (seeds.isEmpty()) throw new AssertionError("empty corpus " + file);
      for (String row : seeds) mutate(HEX.parseHex(row.split(" ")[column]));
    }
  }

  static void run() throws Exception {
    var test = new DescriptorFuzz();
    test.corpus(Path.of("descriptors"), 2);
    test.corpus(Path.of("records"), 1);
    if (test.accepted == 0 || test.rejected == 0) throw new AssertionError("empty coverage");
    System.out.println("MDC1/MDA1 decoder checks: " + test.accepted + " accepted, "
        + test.rejected + " rejected");
  }
}
