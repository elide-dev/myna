// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A non-null address for empty borrows, so a buffer that is present never reaches a buffer
 * parameter as the null pointer: a {@code nullable=false} parameter never receives null, and a
 * nullable one receives it only for a buffer that is absent. It is page aligned, so a parameter
 * with an {@code align} fact up to 4096 receives a valid address for an empty buffer; above that a
 * length-delimited parameter is lent the dangling address of the fact itself (which nothing
 * dereferences), while a NUL-terminated parameter is lent a real zeroed dummy at the fact's
 * alignment ({@link #address(long)}), which a callee that scans for the terminator reads as the
 * empty string. Allocated on first use at run time: a Native Image must not bake the address into
 * its heap.
 */
final class EmptyBytes {
  /**
   * The dummy's alignment. An empty buffer under a stricter fact is lent either the dangling
   * address of the fact itself (a length-delimited parameter, never dereferenced) or a real zeroed
   * dummy at that alignment ({@link #address(long)}, for a NUL-terminated parameter).
   */
  static final long ALIGNMENT = 4096;

  private static final MemorySegment DUMMY = Arena.global().allocate(1, ALIGNMENT);

  /** A shared dummy per over-page alignment, reserved lazily; see {@link #address(long)}. */
  private static final Map<Long, Long> OVER_PAGE = new ConcurrentHashMap<>();

  private EmptyBytes() {}

  static long address() {
    return DUMMY.address();
  }

  /**
   * A non-null, zeroed, dereferenceable address divisible by {@code align}, which exceeds {@link
   * #ALIGNMENT}: a NUL-terminated callee that scans for the terminator reads the empty string. The
   * dummy is shared and reserved once per alignment, so no allocation happens per call.
   */
  static long address(long align) {
    return OVER_PAGE.computeIfAbsent(align, a -> Arena.global().allocate(1, a).address());
  }
}
