// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.jspecify.annotations.Nullable;

/**
 * Coerces any interop number to {@code double}; generated cells cast to {@code float} for {@code
 * f32}. Rounding a double into a float is the C semantics of the call, not a coercion failure.
 */
public final class FloatingCoercion extends Coercion {
  public FloatingCoercion(String function, String parameter) {
    super(function, parameter);
  }

  public double execute(@Nullable Object value) {
    if (value instanceof Double d) return d;
    if (value instanceof Integer i) return i;
    if (value instanceof Long l) return l;
    if (value instanceof Float f) return f;
    if (value == null) throw mismatch("number", value);
    // Truffle interop answers false to every number probe for a raw java.math.BigInteger, which
    // host code passes for magnitudes a long cannot hold, so it takes the same route as in
    // IntegerCoercion instead of falling through to "expects number".
    if (value instanceof BigInteger b) return big(b, value);
    InteropLibrary interop = interop();
    try {
      if (interop.fitsInDouble(value)) return interop.asDouble(value);
      if (interop.fitsInLong(value)) return interop.asLong(value);
    } catch (UnsupportedMessageException e) {
      throw CompilerDirectives.shouldNotReachHere(e);
    }
    throw mismatch("number", value);
  }

  /**
   * A raw BigInteger coerces as an interop number of the same magnitude does: within the long range
   * it converts as {@code asLong} would; beyond it, it is accepted only when a double holds it
   * exactly ({@code fitsInDouble}), and rejected otherwise. Big-integer arithmetic stays out of
   * compiled code.
   */
  @CompilerDirectives.TruffleBoundary(transferToInterpreterOnException = false)
  private double big(BigInteger big, Object value) {
    if (big.bitLength() < 64) return big.longValue();
    double d = big.doubleValue();
    if (Double.isFinite(d) && new BigDecimal(d).toBigInteger().equals(big)) return d;
    throw mismatch("number", value);
  }
}
