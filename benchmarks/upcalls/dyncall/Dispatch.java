// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture;

/** Both paths use the same C loop, normal transition and linked pool. */
final class Dispatch {
  static void measure(DynCall.Plan plan, long loop, String kind, int count, long bias) {
    long[] scratch = new long[plan.scratchWords()];
    long expected = (count - 1L + 2 * bias) * count / 2;
    try (var owner = new DynCall.CallbackContext(1)) {
      var binding =
          switch (kind) {
            case "typed" ->
                owner.register(arena ->
                    HandlersFFM.NestedUpcalls.createDirect((data, n) -> n + bias, -1, arena));
            case "raw" -> plan.callback(owner, words -> words[1] + bias, -1);
            default -> throw new IllegalArgumentException(kind);
          };
      long[] args = {binding.address(), count};
      for (int round = -3; round < 12; round++) {
        long start = System.nanoTime();
        long sum = plan.call(loop, args, scratch);
        long elapsed = System.nanoTime() - start;
        if (sum != expected) throw new AssertionError("callback checksum " + sum);
        if (round >= 0) System.out.println(elapsed);
      }
    }
  }
}
