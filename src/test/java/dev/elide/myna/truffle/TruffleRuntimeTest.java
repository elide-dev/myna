// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static org.junit.jupiter.api.Assertions.*;

import com.oracle.truffle.api.interop.ExceptionType;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.InvalidArrayIndexException;
import com.oracle.truffle.api.interop.InvalidBufferOffsetException;
import com.oracle.truffle.api.interop.TruffleObject;
import com.oracle.truffle.api.interop.UnknownIdentifierException;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import com.oracle.truffle.api.library.ExportLibrary;
import com.oracle.truffle.api.library.ExportMessage;
import com.oracle.truffle.api.nodes.Node;
import com.oracle.truffle.api.nodes.UnexpectedResultException;
import com.oracle.truffle.api.strings.AbstractTruffleString;
import com.oracle.truffle.api.strings.MutableTruffleString;
import com.oracle.truffle.api.strings.TruffleString;
import com.oracle.truffle.api.strings.TruffleString.Encoding;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.ref.Cleaner;
import java.math.BigInteger;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.graalvm.polyglot.Context;
import org.junit.jupiter.api.Test;

/** The language-neutral runtime on HotSpot with Truffle's default runtime. */
class TruffleRuntimeTest {
  private static final InteropLibrary INTEROP = InteropLibrary.getUncached();

  /** A hand-written cell shaped like a generated one: coerces, calls, converts. */
  static final class SumCell extends NativeCell {
    @Node.Child private IntegerCoercion left;
    @Node.Child private IntegerCoercion right;

    SumCell(CoercionPolicy policy) {
      super("sum", 2);
      left = new IntegerCoercion("sum", "left", 32, false, policy);
      right = new IntegerCoercion("sum", "right", 32, false, policy);
    }

    @Override
    public Object execute(Object[] arguments) {
      checkArity(arguments);
      return (int) left.execute(arguments[0]) + (int) right.execute(arguments[1]);
    }
  }

  /** A cell shaped like a generated scalar-result one: the typed method, and execute boxing it. */
  static final class TypedSumCell extends NativeCell {
    @Node.Child
    private IntegerCoercion left =
        new IntegerCoercion("sum", "left", 64, false, CoercionPolicy.STRICT);

    @Node.Child
    private IntegerCoercion right =
        new IntegerCoercion("sum", "right", 64, false, CoercionPolicy.STRICT);

    TypedSumCell() {
      super("sum", 2);
    }

    @Override
    public Object execute(Object[] arguments) {
      return executeLong(arguments);
    }

    @Override
    public long executeLong(Object[] arguments) {
      checkArity(arguments);
      return left.execute(arguments[0]) + right.execute(arguments[1]);
    }
  }

  /** A cell returning whatever it is given, for the default typed methods. */
  static final class EchoCell extends NativeCell {
    EchoCell() {
      super("echo", 1);
    }

    @Override
    public Object execute(Object[] arguments) {
      checkArity(arguments);
      return arguments[0];
    }
  }

  @Test
  void exclusiveReuseGuardsLifetimeAndDependentOwners() {
    AtomicLong destroyed = new AtomicLong();
    var resource = new NativeResource("View", 42L, destroyed::set, Thread.currentThread());
    Object hold = NativeResource.hold(resource);
    assertThrows(NativeCellException.class, resource::beginReuse);
    NativeResource.release(hold);
    resource.beginReuse();
    assertThrows(NativeCellException.class, resource::address);
    assertThrows(NativeCellException.class, resource::close);
    assertThrows(NativeCellException.class, resource::beginReuse);
    assertThrows(NativeCellException.class, () -> NativeResource.hold(resource));
    resource.endReuse(true);
    assertEquals(42L, resource.address());
    resource.beginReuse();
    resource.endReuse(false);
    resource.close();
    assertEquals(0L, destroyed.get());
    assertThrows(NativeCellException.class, () -> resource.endReuse(true));
  }

  @Test
  void typedExecuteMatchesExecute() throws Exception {
    var typed = new TypedSumCell();
    for (long[] pair : new long[][] {{40, 2}, {-7, 3}, {Long.MAX_VALUE, 0}, {0, Long.MIN_VALUE}}) {
      Object[] arguments = {pair[0], pair[1]};
      assertEquals(typed.execute(arguments), typed.executeLong(arguments));
      assertEquals(pair[0] + pair[1], typed.executeLong(arguments));
    }
    assertEquals(42L, typed.function().call(40, 2));
    assertThrows(NativeCellException.class, () -> typed.executeLong(new Object[] {1L}));
    // The defaults unbox execute, and report any other result instead of converting it.
    var echo = new EchoCell();
    assertEquals(5L, echo.executeLong(new Object[] {5L}));
    assertEquals(6, echo.executeInt(new Object[] {6}));
    assertEquals(1.5, echo.executeDouble(new Object[] {1.5}));
    assertTrue(echo.executeBoolean(new Object[] {true}));
    for (Object other : new Object[] {7, "x", NativeVoid.INSTANCE}) {
      var e =
          assertThrows(
              UnexpectedResultException.class, () -> echo.executeLong(new Object[] {other}));
      assertSame(other, e.getResult());
    }
    assertThrows(UnexpectedResultException.class, () -> echo.executeInt(new Object[] {7L}));
    assertThrows(UnexpectedResultException.class, () -> echo.executeDouble(new Object[] {1f}));
    assertThrows(UnexpectedResultException.class, () -> echo.executeBoolean(new Object[] {1}));
  }

  /** A one-argument cell shaped like a generated {@code ptr<T>} binding, for coercion tests. */
  static final class PointerCell extends NativeCell {
    @Node.Child private PointerCoercion pointer;

    PointerCell(boolean nullable, boolean rawNumbers) {
      this(nullable, rawNumbers, null);
    }

    PointerCell(boolean nullable, boolean rawNumbers, String resource) {
      super("f", 1);
      pointer = new PointerCoercion("f", "p", nullable, rawNumbers, resource);
    }

    void useInterop(InteropLibrary library) throws ReflectiveOperationException {
      var field = Coercion.class.getDeclaredField("interop");
      field.setAccessible(true);
      field.set(pointer, library);
    }

    @Override
    public Object execute(Object[] arguments) {
      checkArity(arguments);
      return pointer.execute(arguments[0]);
    }
  }

  /** A buffer that is neither {@link NativeBytes} nor {@link HeapBytes}: the generic copy path. */
  @ExportLibrary(InteropLibrary.class)
  static final class ForeignBuffer implements TruffleObject {
    final byte[] data;
    final boolean writable;

    ForeignBuffer(byte[] data, boolean writable) {
      this.data = data;
      this.writable = writable;
    }

    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return writable;
    }

    @ExportMessage
    long getBufferSize() {
      return data.length;
    }

    @ExportMessage
    byte readBufferByte(long offset) throws InvalidBufferOffsetException {
      if (offset < 0 || offset >= data.length) throw InvalidBufferOffsetException.create(offset, 1);
      return data[(int) offset];
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length)
        throws InvalidBufferOffsetException {
      if (offset < 0 || offset + length > data.length)
        throw InvalidBufferOffsetException.create(offset, length);
      System.arraycopy(data, (int) offset, destination, destinationOffset, length);
    }

    @ExportMessage
    void writeBufferByte(long offset, byte value)
        throws InvalidBufferOffsetException, UnsupportedMessageException {
      if (!writable) throw UnsupportedMessageException.create();
      if (offset < 0 || offset >= data.length) throw InvalidBufferOffsetException.create(offset, 1);
      data[(int) offset] = value;
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  /** An interop pointer from another source, like an NFI value. */
  @ExportLibrary(InteropLibrary.class)
  static final class ForeignPointer implements TruffleObject {
    final long address;

    ForeignPointer(long address) {
      this.address = address;
    }

    @ExportMessage
    boolean isPointer() {
      return true;
    }

    @ExportMessage
    long asPointer() {
      return address;
    }
  }

  /**
   * A clean pointer that answers isPointer but refuses asPointer, for the coercion's catch path.
   */
  @ExportLibrary(InteropLibrary.class)
  static final class LyingPointer implements TruffleObject {
    @ExportMessage
    boolean isPointer() {
      return true;
    }

    @ExportMessage
    long asPointer() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  @ExportLibrary(InteropLibrary.class)
  static final class ForeignNull implements TruffleObject {
    @ExportMessage
    boolean isNull() {
      return true;
    }
  }

  @ExportLibrary(InteropLibrary.class)
  static final class ForeignString implements TruffleObject {
    @ExportMessage
    boolean isString() {
      return true;
    }

    @ExportMessage
    String asString() {
      return "héllo";
    }
  }

  @ExportLibrary(InteropLibrary.class)
  static final class ForeignBoolean implements TruffleObject {
    @ExportMessage
    boolean isBoolean() {
      return true;
    }

    @ExportMessage
    boolean asBoolean() {
      return true;
    }
  }

  private static String bytesAt(long address, int length) {
    byte[] bytes = new byte[length];
    MemorySegment.copy(
        MemorySegment.ofAddress(address).reinterpret(length),
        ValueLayout.JAVA_BYTE,
        0,
        bytes,
        0,
        length);
    return new String(bytes, StandardCharsets.UTF_8);
  }

  @Test
  void cellsRunThroughInteropAndHostCalls() throws Exception {
    NativeFunction sum = new SumCell(CoercionPolicy.STRICT).function();
    assertTrue(INTEROP.isExecutable(sum));
    assertTrue(INTEROP.hasExecutableName(sum));
    assertEquals("sum", INTEROP.getExecutableName(sum));
    assertEquals(42, INTEROP.execute(sum, 40, 2));
    assertEquals(42, INTEROP.execute(sum, 40L, 2.0));
    assertEquals(42, sum.call(41, 1));
    assertEquals("sum", sum.name());
    assertEquals(2, sum.arity());
    assertEquals("NativeFunction sum/2", sum.toString());
    assertEquals("sum", sum.callTarget().getRootNode().getName());
    assertTrue(sum.callTarget().getRootNode().isInternal());
    assertEquals("NativeCell sum", sum.callTarget().getRootNode().toString());
    assertEquals("sum", ((NativeCellRootNode) sum.callTarget().getRootNode()).cell().name());
    var arity = assertThrows(NativeCellException.class, () -> INTEROP.execute(sum, 1));
    assertEquals("sum expects 2 arguments, got 1", arity.getMessage());
    var type = assertThrows(NativeCellException.class, () -> sum.call(1, "two"));
    assertEquals(
        "sum: parameter right expects i32 in [-2147483648, 2147483647], got string \"two\"",
        type.getMessage());
    // A second function over a fresh cell, through the same cached interop node shape.
    NativeFunction other = new SumCell(CoercionPolicy.WRAP).function();
    assertEquals(3, INTEROP.execute(other, 1, 2));
    assertEquals(-2147483648, INTEROP.execute(other, 2147483647, 1));
  }

  @Test
  void integerCoercionsHonorWidthSignAndPolicy() {
    var i8 = new IntegerCoercion("f", "p", 8, false, CoercionPolicy.STRICT);
    var u8 = new IntegerCoercion("f", "p", 8, true, CoercionPolicy.STRICT);
    var u16 = new IntegerCoercion("f", "p", 16, true, CoercionPolicy.WRAP);
    var i32 = new IntegerCoercion("f", "p", 32, false, CoercionPolicy.WRAP);
    var u32 = new IntegerCoercion("f", "p", 32, true, CoercionPolicy.STRICT);
    var i64 = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.STRICT);
    var u64 = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.STRICT);
    var u64wrap = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.WRAP);
    // Doubles beyond the long range wrap modulo 2^64 rather than saturating.
    assertEquals(0, i32.execute(0x1p64));
    assertEquals(4096, u16.execute(0x1p63 + 4096.0));
    assertEquals(-8446744073709551616L, u64wrap.execute(1e19));
    assertEquals(-1, i32.execute(-1.0));
    assertEquals(8, i8.bits());
    assertTrue(u8.unsigned());
    assertFalse(i8.unsigned());
    assertEquals(-1, i8.execute(-1));
    assertEquals(127, i8.execute(127L));
    assertEquals(255, u8.execute(255));
    assertEquals((byte) -1, (byte) u8.execute(255));
    assertThrows(NativeCellException.class, () -> i8.execute(128));
    assertThrows(NativeCellException.class, () -> u8.execute(-1));
    assertThrows(NativeCellException.class, () -> u8.execute(256L));
    assertEquals(0, u16.execute(65536));
    assertEquals(65535, u16.execute(-1));
    assertEquals(-2147483648L, i32.execute(2147483648L));
    assertEquals(5, i32.execute(4294967301L));
    assertEquals(4294967295L, u32.execute(4294967295L));
    assertThrows(NativeCellException.class, () -> u32.execute(4294967296L));
    assertEquals(Long.MIN_VALUE, i64.execute(Long.MIN_VALUE));
    assertEquals(Long.MAX_VALUE, u64.execute(Long.MAX_VALUE));
    // A u64/usize result or constant is handed to a guest as raw long bits, so a negative long is
    // the bits of a value in [2^63, 2^64) and round-trips into a STRICT u64 parameter.
    assertEquals(-1L, u64.execute(-1));
    assertEquals(Long.MIN_VALUE, u64.execute(Long.MIN_VALUE));
    // Doubles: integral values are accepted everywhere; fractions and non-finite depend on policy.
    assertEquals(3, i64.execute(3.0));
    assertThrows(NativeCellException.class, () -> i64.execute(3.5));
    assertEquals(3, i32.execute(3.75));
    assertEquals(-3, i32.execute(-3.75));
    assertEquals(0, i32.execute(Double.NaN));
    assertEquals(0, i32.execute(Double.POSITIVE_INFINITY));
    assertEquals(0x80, u16.execute(65536.0 + 128));
    // Big integers: u64 takes the full unsigned range strictly, anything else needs wrap.
    assertEquals(-1L, u64.execute(big("18446744073709551615")));
    assertThrows(NativeCellException.class, () -> u64.execute(big("18446744073709551616")));
    assertThrows(
        NativeCellException.class,
        () -> u64.execute(new ForeignNumber(BigInteger.ONE.negate().shiftLeft(70))));
    assertEquals(0L, u64wrap.execute(big("18446744073709551616")));
    assertThrows(NativeCellException.class, () -> i64.execute(big("18446744073709551615")));
    assertEquals(3, i64.execute(big("3")));
    assertEquals(3, u64.execute(big("3")));
    // Big integers that fit neither a long nor an exact double: STRICT rejects them on every
    // carrier except u64 (the full unsigned 64-bit range), and WRAP truncates them to the
    // carrier width in two's complement on every carrier.
    var i8wrap = new IntegerCoercion("f", "p", 8, false, CoercionPolicy.WRAP);
    var u8wrap = new IntegerCoercion("f", "p", 8, true, CoercionPolicy.WRAP);
    var i16wrap = new IntegerCoercion("f", "p", 16, false, CoercionPolicy.WRAP);
    var u32wrap = new IntegerCoercion("f", "p", 32, true, CoercionPolicy.WRAP);
    var i64wrap = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.WRAP);
    var p2_63p1 = big("9223372036854775809");
    var p2_64p1 = big("18446744073709551617");
    var p2_1024 = new ForeignNumber(BigInteger.ONE.shiftLeft(1024));
    var n2_63p1 = big("-9223372036854775809");
    // STRICT: u64 accepts 2^63+1 (within [0, 2^64)); every other carrier rejects out-of-range bigs.
    assertEquals(-9223372036854775807L, u64.execute(p2_63p1));
    assertThrows(NativeCellException.class, () -> i64.execute(p2_63p1));
    assertThrows(NativeCellException.class, () -> u64.execute(p2_64p1));
    var bigReject = assertThrows(NativeCellException.class, () -> u32.execute(p2_63p1));
    assertEquals(
        "f: parameter p expects u32 in [0, 4294967295], got ForeignNumber", bigReject.getMessage());
    // WRAP: 2^63+1 truncates to the carrier width; the low 64 bits are 0x8000000000000001, so
    // the 64-bit carriers keep -9223372036854775807 and every narrower carrier narrows to 1.
    assertEquals(-9223372036854775807L, i64wrap.execute(p2_63p1));
    assertEquals(-9223372036854775807L, u64wrap.execute(p2_63p1));
    assertEquals(1, i8wrap.execute(p2_63p1));
    assertEquals(1, u8wrap.execute(p2_63p1));
    assertEquals(1, i16wrap.execute(p2_63p1));
    assertEquals(1, u16.execute(p2_63p1));
    assertEquals(1, i32.execute(p2_63p1));
    assertEquals(1, u32wrap.execute(p2_63p1));
    // WRAP: 2^64+1 and 2^1024 truncate to the low 64 bits (1 and 0 respectively).
    assertEquals(1, i64wrap.execute(p2_64p1));
    assertEquals(0L, i64wrap.execute(p2_1024));
    // WRAP: a negative big integer truncates to its low 64 bits too.
    assertEquals(9223372036854775807L, i64wrap.execute(n2_63p1));
    assertEquals(-1, i8wrap.execute(n2_63p1));
    assertEquals(255, u8wrap.execute(n2_63p1));
    // Doubles beyond the long range that are NOT big integers still truncate through modular():
    // fitsInBigInteger is false, so they skip big() and reach the double path, whose magnitude
    // is >= 2^63 and therefore routes through modular() rather than the (long) cast. Fresh
    // coercion nodes keep the LargeDouble type under the interop dispatch limit.
    var modI32 = new IntegerCoercion("f", "p", 32, false, CoercionPolicy.WRAP);
    var modU16 = new IntegerCoercion("f", "p", 16, true, CoercionPolicy.WRAP);
    assertEquals(0, modI32.execute(new LargeDouble(0x1p64)));
    assertEquals(4096, modU16.execute(new LargeDouble(0x1p63 + 4096.0)));
    var message = assertThrows(NativeCellException.class, () -> u64.execute("x"));
    assertEquals("f: parameter p expects u64 in [0, 2^64), got string \"x\"", message.getMessage());
    assertThrows(NativeCellException.class, () -> i32.execute(new ForeignNull()));
    assertEquals("p", i32.parameterName());
    assertThrows(
        IllegalArgumentException.class, () -> new IntegerCoercion("f", "p", 12, false, null));
  }

  /**
   * A u64/usize result or constant is handed to a guest as raw two's-complement {@code long} bits
   * (a value in [2^63, 2^64) appears negative), so a STRICT u64/usize parameter must accept every
   * negative long as those raw bits. Otherwise a value obtained from a cell result or the constants
   * object could not be passed back into any u64/usize parameter through the interop coercion path,
   * even though the round trip is the workflow the constants design is built on.
   */
  @Test
  void u64ParametersAcceptRawBitsFromResultsAndConstants() {
    var u64 = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.STRICT);
    var usize = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.STRICT);
    var u64wrap = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.WRAP);
    var u32 = new IntegerCoercion("f", "p", 32, true, CoercionPolicy.STRICT);
    var i64 = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.STRICT);
    // The half of the u64 range with bit 63 set, as a guest receives it from a result/constant:
    // every negative long is a legal raw-bits carrier and round-trips through STRICT, in every
    // accepted input form. WRAP was already an identity at 64 bits; STRICT now matches it.
    for (long bits : new long[] {-1L, -2L, Long.MIN_VALUE, Long.MIN_VALUE + 1}) {
      assertEquals(bits, u64.execute(bits), "Long " + bits);
      assertEquals(bits, usize.execute(bits), "usize Long " + bits);
      assertEquals(bits, u64.execute(Long.valueOf(bits)), "boxed Long " + bits);
      assertEquals(bits, u64.execute(BigInteger.valueOf(bits)), "BigInteger " + bits);
      assertEquals(bits, u64.execute(big(Long.toString(bits))), "ForeignNumber " + bits);
      assertEquals(bits, u64wrap.execute(bits), "WRAP Long " + bits);
    }
    // The boxed Integer fast path sign-extends to the same raw bits for an all-ones word.
    assertEquals(-1L, u64.execute(-1));
    assertEquals(-1L, u64.execute(Integer.valueOf(-1)));
    // Non-negative values still pass straight through under STRICT, unchanged.
    assertEquals(0L, u64.execute(0L));
    assertEquals(Long.MAX_VALUE, u64.execute(Long.MAX_VALUE));
    // The raw-bits escape hatch is u64/usize only: narrower unsigned carriers expose their numeric
    // value, which is always non-negative, so a negative long is still out of range for a u32.
    assertEquals(0xffffffffL, u32.execute(0xffffffffL));
    assertThrows(NativeCellException.class, () -> u32.execute(-1L));
    assertThrows(NativeCellException.class, () -> u32.execute(BigInteger.valueOf(-1)));
    // A signed i64 parameter accepts every long (its range is the whole long range), so the
    // raw-bits interpretation never applies to it: a magnitude beyond its range (2^63) is rejected
    // where u64 accepts those same bits as Long.MIN_VALUE.
    assertThrows(NativeCellException.class, () -> i64.execute(BigInteger.ONE.shiftLeft(63)));
    assertEquals(Long.MIN_VALUE, u64.execute(BigInteger.ONE.shiftLeft(63)));
    assertThrows(
        NativeCellException.class, () -> u64.execute(new BigInteger("18446744073709551616")));
    assertThrows(NativeCellException.class, () -> u64.execute(new BigInteger("-1").shiftLeft(70)));
    // Every accepted u64 form returns the same raw bits as a result/constant would carry, so a
    // guest comparing a value read from a result against one fed back as a parameter sees equal
    // numbers, including for the half of the range with the high bit set.
    assertEquals(u64.execute(-1L), u64.execute(BigInteger.valueOf(-1)));
    assertEquals(u64.execute(Long.MIN_VALUE), u64.execute(big(Long.toString(Long.MIN_VALUE))));
  }

  /**
   * A raw {@link BigInteger} argument from host code — the only lossless boxed Java type for
   * u64/usize magnitudes in [2^63, 2^64) — is not recognized by Truffle interop: {@code fitsInLong}
   * and {@code fitsInBigInteger} both answer {@code false} for a plain {@code BigInteger} in both
   * the vendored {@code 25.5.5-elide.28} and upstream Truffle, so before the {@code instanceof
   * BigInteger} fast path it fell through every interop probe in {@code slow()} and was always
   * rejected. This drives the coercion with bare {@link BigInteger} receivers (not the {@link
   * ForeignNumber} interop fakes every other big-integer test uses) and asserts they now behave
   * exactly as a {@link ForeignNumber} of the same magnitude does, in both policies and on every
   * carrier.
   */
  /** A raw {@link BigInteger} reaches a floating parameter as an interop number would (#217). */
  @Test
  void rawBigIntegerArgumentsCoerceToFloatingParameters() {
    var x = new FloatingCoercion("f", "x");
    assertEquals(27.0, x.execute(BigInteger.valueOf(27)));
    assertEquals(-27.0, x.execute(BigInteger.valueOf(-27)));
    // Within the long range a raw BigInteger matches a ForeignNumber of the same magnitude, both
    // where a double holds it exactly and where asLong's value rounds (2^53 + 1).
    for (String v :
        new String[] {
          "0", "1", "9007199254740993", "-9223372036854775808", "9223372036854775807"
        }) {
      assertEquals(x.execute(big(v)), x.execute(new BigInteger(v)), v);
    }
    // Beyond the long range only values a double holds exactly are numbers, as fitsInDouble says.
    assertEquals(0x1p64, x.execute(BigInteger.ONE.shiftLeft(64)));
    assertEquals(-0x1p100, x.execute(BigInteger.ONE.shiftLeft(100).negate()));
    var inexact = BigInteger.ONE.shiftLeft(64).add(BigInteger.ONE);
    assertEquals(
        "f: parameter x expects number, got BigInteger " + inexact,
        assertThrows(NativeCellException.class, () -> x.execute(inexact)).getMessage());
    var huge = BigInteger.ONE.shiftLeft(1024);
    assertThrows(NativeCellException.class, () -> x.execute(huge));
  }

  @Test
  void rawBigIntegerArgumentsRouteThroughBigLikeInteropNumbers() {
    var i8 = new IntegerCoercion("f", "p", 8, false, CoercionPolicy.STRICT);
    var u8 = new IntegerCoercion("f", "p", 8, true, CoercionPolicy.STRICT);
    var u16 = new IntegerCoercion("f", "p", 16, true, CoercionPolicy.WRAP);
    var i32 = new IntegerCoercion("f", "p", 32, false, CoercionPolicy.WRAP);
    var u32 = new IntegerCoercion("f", "p", 32, true, CoercionPolicy.STRICT);
    var i64 = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.STRICT);
    var u64 = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.STRICT);
    var u64wrap = new IntegerCoercion("f", "p", 64, true, CoercionPolicy.WRAP);
    var i8wrap = new IntegerCoercion("f", "p", 8, false, CoercionPolicy.WRAP);
    var u8wrap = new IntegerCoercion("f", "p", 8, true, CoercionPolicy.WRAP);
    var i16wrap = new IntegerCoercion("f", "p", 16, false, CoercionPolicy.WRAP);
    var u32wrap = new IntegerCoercion("f", "p", 32, true, CoercionPolicy.WRAP);
    var i64wrap = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.WRAP);
    // The headline regressions: a raw BigInteger is accepted in both policies instead of being
    // thrown out as "got BigInteger <n>". WRAP wraps it; STRICT accepts it where it fits.
    assertEquals(3, i32.execute(BigInteger.valueOf(3)));
    assertEquals(3L, i64wrap.execute(BigInteger.valueOf(3)));
    assertEquals(3L, u64wrap.execute(BigInteger.valueOf(3)));
    assertEquals(3L, i64.execute(BigInteger.valueOf(3)));
    assertEquals(3L, u64.execute(BigInteger.valueOf(3)));
    // SMALL BigInteger (fits a long): STRICT narrows it like a boxed Long, accepting in-range
    // values and rejecting out-of-range ones on every signed and narrower-unsigned carrier;
    // a u64/usize parameter instead accepts a negative BigInteger as raw bits.
    assertEquals(-1, i8.execute(BigInteger.valueOf(-1)));
    assertEquals(127, i8.execute(BigInteger.valueOf(127)));
    assertEquals(255, u8.execute(BigInteger.valueOf(255)));
    assertEquals(Long.MIN_VALUE, i64.execute(BigInteger.valueOf(Long.MIN_VALUE)));
    assertEquals(Long.MAX_VALUE, i64.execute(BigInteger.valueOf(Long.MAX_VALUE)));
    var i8oob = assertThrows(NativeCellException.class, () -> i8.execute(BigInteger.valueOf(128)));
    assertEquals(
        "f: parameter p expects i8 in [-128, 127], got BigInteger 128", i8oob.getMessage());
    assertThrows(NativeCellException.class, () -> u8.execute(BigInteger.valueOf(256)));
    assertThrows(NativeCellException.class, () -> u8.execute(BigInteger.valueOf(-1)));
    assertThrows(NativeCellException.class, () -> u32.execute(BigInteger.valueOf(4294967296L)));
    assertThrows(NativeCellException.class, () -> i64.execute(BigInteger.ONE.shiftLeft(63)));
    assertEquals(-1L, u64.execute(BigInteger.valueOf(-1)));
    assertEquals(Long.MIN_VALUE, u64.execute(BigInteger.valueOf(Long.MIN_VALUE)));
    // BIG BigInteger (beyond the long range): the big() contract the ForeignNumber fakes pin.
    // STRICT u64 takes the full unsigned [0, 2^64) range; every other STRICT carrier rejects;
    // WRAP truncates to the carrier width in two's complement, on every carrier.
    var p2_63p1 = new BigInteger("9223372036854775809"); // 2^63 + 1
    var p2_64m1 = new BigInteger("18446744073709551615"); // 2^64 - 1
    var p2_64 = new BigInteger("18446744073709551616"); // 2^64
    var p2_64p1 = new BigInteger("18446744073709551617"); // 2^64 + 1
    var p2_1024 = BigInteger.ONE.shiftLeft(1024);
    var n2_63p1 = new BigInteger("-9223372036854775809"); // -2^63 - 1
    assertEquals(-9223372036854775807L, u64.execute(p2_63p1));
    assertEquals(-1L, u64.execute(p2_64m1));
    assertEquals(Long.MIN_VALUE, u64.execute(BigInteger.ONE.shiftLeft(63)));
    assertThrows(NativeCellException.class, () -> i64.execute(p2_63p1));
    assertThrows(NativeCellException.class, () -> u64.execute(p2_64));
    assertThrows(NativeCellException.class, () -> u64.execute(p2_64p1));
    var bigReject = assertThrows(NativeCellException.class, () -> u32.execute(p2_63p1));
    assertEquals(
        "f: parameter p expects u32 in [0, 4294967295], got BigInteger 9223372036854775809",
        bigReject.getMessage());
    assertEquals(-9223372036854775807L, i64wrap.execute(p2_63p1));
    assertEquals(-9223372036854775807L, u64wrap.execute(p2_63p1));
    assertEquals(1, i8wrap.execute(p2_63p1));
    assertEquals(1, u8wrap.execute(p2_63p1));
    assertEquals(1, i16wrap.execute(p2_63p1));
    assertEquals(1, u16.execute(p2_63p1));
    assertEquals(1, i32.execute(p2_63p1));
    assertEquals(1, u32wrap.execute(p2_63p1));
    assertEquals(1, i64wrap.execute(p2_64p1));
    assertEquals(0L, i64wrap.execute(p2_1024));
    assertEquals(9223372036854775807L, i64wrap.execute(n2_63p1));
    assertEquals(-1, i8wrap.execute(n2_63p1));
    assertEquals(255, u8wrap.execute(n2_63p1));
    // Parity: a raw BigInteger and a ForeignNumber of the same magnitude coerce identically —
    // either both return the same long, or both throw — across every carrier/policy and every
    // magnitude on both sides of the long boundary. This is the gap that let the bug hide: every
    // other big-integer test wraps its values in ForeignNumber, so interop answered true where a
    // raw BigInteger answered false in production.
    IntegerCoercion[] coercions = {
      i8, u8, u16, i32, u32, i64, u64, u64wrap, i8wrap, u8wrap, i16wrap, u32wrap, i64wrap
    };
    BigInteger[] magnitudes = {
      BigInteger.valueOf(3),
      BigInteger.valueOf(-1),
      BigInteger.valueOf(127),
      BigInteger.valueOf(128),
      BigInteger.valueOf(255),
      BigInteger.valueOf(Long.MAX_VALUE),
      BigInteger.valueOf(Long.MIN_VALUE),
      BigInteger.ONE.shiftLeft(63),
      p2_63p1,
      p2_64m1,
      p2_64,
      p2_64p1,
      p2_1024,
      n2_63p1,
      BigInteger.ONE.negate().shiftLeft(70)
    };
    for (var coercion : coercions) {
      for (var magnitude : magnitudes) {
        Long rawResult = null;
        NativeCellException rawError = null;
        try {
          rawResult = coercion.execute(magnitude);
        } catch (NativeCellException expected) {
          rawError = expected;
        }
        Long fakeResult = null;
        NativeCellException fakeError = null;
        try {
          fakeResult = coercion.execute(new ForeignNumber(magnitude));
        } catch (NativeCellException expected) {
          fakeError = expected;
        }
        assertEquals(
            fakeError != null,
            rawError != null,
            "throw/return mismatch on "
                + magnitude
                + ": raw="
                + (rawError != null ? "threw" : rawResult)
                + " fake="
                + (fakeError != null ? "threw" : fakeResult));
        if (rawError == null) {
          assertEquals(
              fakeResult,
              rawResult,
              "value mismatch on " + magnitude + ": raw=" + rawResult + " fake=" + fakeResult);
        }
      }
    }
    // A monomorphic site that only ever passes a raw BigInteger never dispatches through the
    // interop library, so it stays free of the InteropLibrary child node — the property
    // Coercion documents: "a monomorphic call site that only ever passes Java boxed primitives
    // never dispatches through it".
    var mono = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.STRICT);
    var beforeList = new ArrayList<Node>();
    mono.getChildren().forEach(beforeList::add);
    assertTrue(beforeList.isEmpty());
    assertEquals(5L, mono.execute(BigInteger.valueOf(5)));
    assertEquals(5L, mono.execute(BigInteger.valueOf(5)));
    assertThrows(NativeCellException.class, () -> mono.execute(p2_63p1));
    var afterList = new ArrayList<Node>();
    mono.getChildren().forEach(afterList::add);
    assertTrue(afterList.isEmpty());
    // Mixed: a site that has inserted the interop library for a ForeignNumber still routes a
    // raw BigInteger through big() (and the slow path still serves a ForeignNumber afterwards),
    // so both receiver kinds coexist on one call site.
    var mixed = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.WRAP);
    assertEquals(3L, mixed.execute(big("3"))); // ForeignNumber inserts the interop library
    assertEquals(3L, mixed.execute(BigInteger.valueOf(3))); // then a raw BigInteger
    assertEquals(-9223372036854775807L, mixed.execute(p2_63p1));
    assertEquals(-9223372036854775807L, mixed.execute(big("9223372036854775809")));
    var mixedAfter = new ArrayList<Node>();
    mixed.getChildren().forEach(mixedAfter::add);
    assertEquals(1, mixedAfter.size());
  }

  @Test
  void booleanAndFloatingCoercions() {
    var flag = new BooleanCoercion("f", "flag");
    assertTrue(flag.execute(true));
    assertFalse(flag.execute(false));
    assertTrue(flag.execute(new ForeignBoolean()));
    assertThrows(NativeCellException.class, () -> flag.execute(1));
    var number = new FloatingCoercion("f", "x");
    assertEquals(1.5, number.execute(1.5));
    assertEquals(2.0, number.execute(2));
    assertEquals(3.0, number.execute(3L));
    assertEquals(0.5, number.execute(0.5f));
    assertEquals(0.5, number.execute((Object) Float.valueOf(0.5f)));
    assertEquals(9007199254740993.0, number.execute(big("9007199254740993")));
    assertEquals(1.0, number.execute((Object) Short.valueOf((short) 1)));
    assertThrows(NativeCellException.class, () -> number.execute("1"));
    assertThrows(
        NativeCellException.class,
        () -> number.execute(new ForeignNumber(BigInteger.ONE.shiftLeft(100))));
  }

  @Test
  void pointerCoercionsAcceptInteropPointersAndGuardNullsAndNumbers() {
    var strict = new PointerCoercion("f", "p", false, false);
    var nullable = new PointerCoercion("f", "p", true, false);
    var raw = new PointerCoercion("f", "p", true, true);
    assertEquals(0x1000, strict.execute(NativePointer.of(0x1000)));
    assertEquals(0x2000, strict.execute(new ForeignPointer(0x2000)));
    assertThrows(NativeCellException.class, () -> strict.execute(NativePointer.NULL));
    assertThrows(NativeCellException.class, () -> strict.execute(new ForeignNull()));
    assertThrows(NativeCellException.class, () -> strict.execute(new ForeignPointer(0)));
    assertEquals(0, nullable.execute(NativePointer.of(0)));
    assertEquals(0, nullable.execute(new ForeignNull()));
    var numbers = assertThrows(NativeCellException.class, () -> nullable.execute(0x3000L));
    assertEquals("f: parameter p expects pointer or null, got Long 12288", numbers.getMessage());
    assertEquals(
        "f: parameter p expects pointer, got Integer 1",
        assertThrows(NativeCellException.class, () -> strict.execute(1)).getMessage());
    assertEquals(0x3000, raw.execute(0x3000L));
    assertEquals(0x3000, raw.execute(0x3000));
    assertThrows(NativeCellException.class, () -> raw.execute("0x3000"));
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(16);
      NativeBytes bytes = NativeBytes.of(segment, true);
      assertEquals(segment.address(), strict.execute(bytes));
    }
    var resource = new NativeResource("Ticket", 0x4000, address -> {}, null);
    var ticket = new PointerCoercion("f", "p", false, false, "Ticket");
    assertEquals(0x4000, ticket.execute(resource));
    resource.close();
    var closed = assertThrows(NativeCellException.class, () -> ticket.execute(resource));
    assertEquals("f: parameter p received a closed Ticket", closed.getMessage());
  }

  @Test
  void hostNullUsesCoercionErrorsAndNullablePointerSemantics() {
    var sum = new SumCell(CoercionPolicy.STRICT).function();
    assertEquals(
        "sum: parameter right expects i32 in [-2147483648, 2147483647], got null",
        assertThrows(NativeCellException.class, () -> sum.call(1, null)).getMessage());
    assertEquals(
        "f: parameter p expects bool, got null",
        assertThrows(NativeCellException.class, () -> new BooleanCoercion("f", "p").execute(null))
            .getMessage());
    assertEquals(
        "f: parameter p expects number, got null",
        assertThrows(NativeCellException.class, () -> new FloatingCoercion("f", "p").execute(null))
            .getMessage());
    for (boolean raw : new boolean[] {false, true}) {
      assertEquals(0L, new PointerCell(true, raw).function().call((Object) null));
      assertEquals(
          "f: parameter p expects non-null pointer, got null",
          assertThrows(
                  NativeCellException.class,
                  () -> new PointerCell(false, raw).function().call((Object) null))
              .getMessage());
    }
    for (boolean writable : new boolean[] {false, true}) {
      for (boolean buffer : new boolean[] {false, true}) {
        Borrow borrow = new BytesCoercion("f", "p", true, writable, buffer).execute(null);
        assertEquals(0, borrow.address());
        assertEquals(0, borrow.length());
        borrow.release();
        assertTrue(
            assertThrows(
                    NativeCellException.class,
                    () -> new BytesCoercion("f", "p", false, writable, buffer).execute(null))
                .getMessage()
                .endsWith("got null"));
      }
    }
  }

  @Test
  void cStringsTakeStringsOnlyAndRefuseAnEmbeddedNul() {
    assertEquals("ok", CStrings.strings("ok", false, "f", "text", null));
    var guest =
        com.oracle.truffle.api.strings.TruffleString.fromJavaStringUncached(
            "fine", com.oracle.truffle.api.strings.TruffleString.Encoding.UTF_8);
    assertSame(guest, CStrings.strings(guest, false, "f", "text", null));
    // Any other interop string is converted; anything else is refused, bytes included.
    Object foreign =
        CStrings.strings(new GuestLanguageString("evil.so\0.txt"), false, "f", "text", null);
    assertTrue(foreign instanceof com.oracle.truffle.api.strings.TruffleString);
    assertNull(CStrings.strings(null, true, "f", "text", null));
    assertThrows(NativeCellException.class, () -> CStrings.strings(null, false, "f", "text", null));
    assertTrue(
        assertThrows(
                NativeCellException.class,
                () ->
                    CStrings.strings(
                        new HeapBytes(new byte[] {1}, false), false, "f", "text", null))
            .getMessage()
            .contains("text"));
    // The lent bytes are scanned: an embedded NUL is refused, the terminator is not.
    Borrow fine = Borrow.ofString("fine", true);
    CStrings.checkLent(fine.address(), fine.length(), "f", "text", null);
    fine.release();
    Borrow evil = Borrow.ofString("evil.so\0.txt", true);
    assertTrue(
        assertThrows(
                NativeCellException.class,
                () -> CStrings.checkLent(evil.address(), evil.length(), "f", "text", null))
            .getMessage()
            .equals("f text: embedded NUL in a C string"));
    evil.release();
  }

  /** An interop string that is not a TruffleString, as a guest language's own string type is. */
  @ExportLibrary(InteropLibrary.class)
  static final class GuestLanguageString implements TruffleObject {
    final String text;

    GuestLanguageString(String text) {
      this.text = text;
    }

    @ExportMessage
    boolean isString() {
      return true;
    }

    @ExportMessage
    String asString() {
      return text;
    }
  }

  @Test
  void cleanupPreservesPrimaryAndSkipsSelfSuppression() {
    var primary = new AssertionError("invoke");
    var release = new IllegalStateException("release");
    NativeResource.closeOnFailure(
        () -> {
          throw release;
        },
        primary);
    NativeResource.closeOnFailure(
        () -> {
          throw primary;
        },
        primary);
    assertArrayEquals(new Throwable[] {release}, primary.getSuppressed());
  }

  @Test
  void closeAfterFailureDestroysWhatACreateMadeAndKeepsItsFailure() {
    var failure = NativeCellException.of(null, "write-back failed");
    // Nothing made: the failure passes through untouched.
    assertSame(failure, NativeResource.closeAfterFailure(null, failure));
    assertEquals(0, failure.getSuppressed().length);
    // A parent held by the new resource is released along with it.
    var parent = new NativeResource("Ticket", 0x6000L, address -> {}, null);
    var freed = new java.util.ArrayList<Long>();
    var made = new NativeResource("Ticket", 0x6100L, freed::add, null, NativeResource.hold(parent));
    assertSame(failure, NativeResource.closeAfterFailure(made, failure));
    assertTrue(made.isClosed());
    assertEquals(List.of(0x6100L), freed);
    parent.close();
    assertTrue(parent.isClosed());
    // A destroy that fails is attached to the write-back failure, which stays the one thrown.
    var destroy = NativeCellException.of(null, "destroy failed");
    var failing =
        new NativeResource(
            "Ticket",
            0x6200L,
            address -> {
              throw destroy;
            },
            null);
    var second = NativeCellException.of(null, "write-back failed again");
    assertSame(second, NativeResource.closeAfterFailure(failing, second));
    assertArrayEquals(new Throwable[] {destroy}, second.getSuppressed());
  }

  @Test
  void pointerCoercionSurvivesConcurrentCloseOfSharedResource() throws Exception {
    var resource = new NativeResource("Ticket", 0x5000L, address -> {}, null);
    var cell = new PointerCell(false, false, "Ticket");
    // Force a close after the real isPointer probe and before the real asPointer dispatch.
    // Inject only the scheduling library, keeping production free of test hooks.
    var interop =
        new InteropLibrary() {
          @Override
          public boolean accepts(Object receiver) {
            return receiver == resource;
          }

          @Override
          public boolean isPointer(Object receiver) {
            boolean pointer = INTEROP.isPointer(receiver);
            Thread closer = new Thread(resource::close, "close-between-pointer-messages");
            closer.start();
            try {
              closer.join(5000);
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
              throw new AssertionError(e);
            }
            assertFalse(closer.isAlive());
            assertTrue(pointer);
            assertTrue(resource.isClosed());
            return pointer;
          }

          @Override
          public long asPointer(Object receiver) throws UnsupportedMessageException {
            return INTEROP.asPointer(receiver);
          }
        };
    cell.useInterop(interop);
    var function = cell.function();
    assertEquals(
        "f: parameter p received a closed Ticket",
        assertThrows(NativeCellException.class, () -> function.call(resource)).getMessage());
  }

  @Test
  void pointerCoercionFailsSafelyOnMisbehavingInterop() throws Exception {
    var value = new LyingPointer();
    var cell = new PointerCell(true, true);
    // Dispatch the messages directly: Truffle's assertion wrapper otherwise rejects the liar
    // before the coercion sees UnsupportedMessageException, hiding the assertions-off behavior.
    cell.useInterop(
        new InteropLibrary() {
          @Override
          public boolean accepts(Object receiver) {
            return receiver == value;
          }

          @Override
          public boolean isPointer(Object receiver) {
            return value.isPointer();
          }

          @Override
          public long asPointer(Object receiver) throws UnsupportedMessageException {
            return value.asPointer();
          }
        });
    var function = cell.function();
    var error = assertThrows(AssertionError.class, () -> function.call(value));
    assertInstanceOf(UnsupportedMessageException.class, error.getCause());
  }

  @Test
  void nativePointersAndVoidAreInteropValues() throws Exception {
    NativePointer p = NativePointer.of(0x10);
    assertTrue(INTEROP.isPointer(p));
    assertEquals(0x10, INTEROP.asPointer(p));
    assertFalse(INTEROP.isNull(p));
    assertTrue(INTEROP.isNull(NativePointer.of(0)));
    assertSame(NativePointer.NULL, NativePointer.of(0));
    assertEquals(0x10, p.address());
    assertEquals(NativePointer.of(0x10), p);
    assertEquals(NativePointer.of(0x10).hashCode(), p.hashCode());
    assertNotEquals(p, NativePointer.of(0x11));
    assertNotEquals(p, "0x10");
    assertEquals("NativePointer(0x10)", p.toString());
    assertTrue(INTEROP.isNull(NativeVoid.INSTANCE));
    assertEquals("NativeVoid", NativeVoid.INSTANCE.toString());
    assertSame(NativeVoid.INSTANCE, Carriers.none());
    assertEquals(NativePointer.of(7), Carriers.pointer(7));
    assertEquals(255, Carriers.u8((byte) -1));
    assertEquals(65535, Carriers.u16((short) -1));
    assertEquals(4294967295L, Carriers.u32(-1));
    assertEquals(7, Carriers.length32(7, false, null));
    assertEquals(-1, Carriers.length32(4294967295L, true, null));
    assertThrows(NativeCellException.class, () -> Carriers.length32(2147483648L, false, null));
    assertThrows(NativeCellException.class, () -> Carriers.length32(4294967296L, true, null));
    assertEquals("null", NativeCellException.describe(null));
    assertEquals("Character a", NativeCellException.describe('a'));
    assertEquals("Boolean true", NativeCellException.describe(true));
    assertEquals("NativeVoid", NativeCellException.describe(NativeVoid.INSTANCE));
  }

  @Test
  void nativeBytesReadAndWriteThroughInteropWithBounds() throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(16);
      NativeBytes bytes = NativeBytes.of(segment.address(), 16, true);
      assertEquals(segment.address(), bytes.address());
      assertEquals(16, bytes.size());
      assertTrue(bytes.isWritable());
      assertEquals(16, bytes.segment().byteSize());
      assertTrue(INTEROP.hasBufferElements(bytes));
      assertTrue(INTEROP.isBufferWritable(bytes));
      assertEquals(16, INTEROP.getBufferSize(bytes));
      assertTrue(INTEROP.isPointer(bytes));
      assertEquals(segment.address(), INTEROP.asPointer(bytes));
      INTEROP.writeBufferByte(bytes, 0, (byte) 1);
      INTEROP.writeBufferShort(bytes, ByteOrder.LITTLE_ENDIAN, 2, (short) 2);
      INTEROP.writeBufferInt(bytes, ByteOrder.BIG_ENDIAN, 4, 3);
      INTEROP.writeBufferLong(bytes, ByteOrder.LITTLE_ENDIAN, 8, 4);
      assertEquals(1, INTEROP.readBufferByte(bytes, 0));
      assertEquals(2, INTEROP.readBufferShort(bytes, ByteOrder.LITTLE_ENDIAN, 2));
      assertEquals(512, INTEROP.readBufferShort(bytes, ByteOrder.BIG_ENDIAN, 2));
      assertEquals(3, INTEROP.readBufferInt(bytes, ByteOrder.BIG_ENDIAN, 4));
      assertEquals(0x03000000, INTEROP.readBufferInt(bytes, ByteOrder.LITTLE_ENDIAN, 4));
      assertEquals(4, INTEROP.readBufferLong(bytes, ByteOrder.LITTLE_ENDIAN, 8));
      assertEquals(0x0400000000000000L, INTEROP.readBufferLong(bytes, ByteOrder.BIG_ENDIAN, 8));
      INTEROP.writeBufferFloat(bytes, ByteOrder.LITTLE_ENDIAN, 0, 1.5f);
      assertEquals(1.5f, INTEROP.readBufferFloat(bytes, ByteOrder.LITTLE_ENDIAN, 0));
      INTEROP.writeBufferFloat(bytes, ByteOrder.BIG_ENDIAN, 0, 2.5f);
      assertEquals(2.5f, INTEROP.readBufferFloat(bytes, ByteOrder.BIG_ENDIAN, 0));
      INTEROP.writeBufferDouble(bytes, ByteOrder.LITTLE_ENDIAN, 8, 3.5);
      assertEquals(3.5, INTEROP.readBufferDouble(bytes, ByteOrder.LITTLE_ENDIAN, 8));
      INTEROP.writeBufferDouble(bytes, ByteOrder.BIG_ENDIAN, 8, 4.5);
      assertEquals(4.5, INTEROP.readBufferDouble(bytes, ByteOrder.BIG_ENDIAN, 8));
      byte[] copy = new byte[4];
      INTEROP.readBuffer(bytes, 0, copy, 0, 4);
      assertEquals(copy[3], INTEROP.readBufferByte(bytes, 3));
      assertThrows(InvalidBufferOffsetException.class, () -> INTEROP.readBufferByte(bytes, 16));
      assertThrows(InvalidBufferOffsetException.class, () -> INTEROP.readBufferByte(bytes, -1));
      assertThrows(
          InvalidBufferOffsetException.class,
          () -> INTEROP.readBufferLong(bytes, ByteOrder.LITTLE_ENDIAN, 9));
      assertThrows(
          InvalidBufferOffsetException.class, () -> INTEROP.readBuffer(bytes, 14, copy, 0, 4));
      assertThrows(
          InvalidBufferOffsetException.class, () -> INTEROP.readBuffer(bytes, 0, copy, 0, -1));
      NativeBytes readOnly = NativeBytes.of(segment.asReadOnly(), true);
      assertFalse(readOnly.isWritable());
      assertFalse(INTEROP.isBufferWritable(readOnly));
      assertThrows(
          UnsupportedMessageException.class, () -> INTEROP.writeBufferByte(readOnly, 0, (byte) 1));
      assertThrows(
          UnsupportedMessageException.class,
          () -> INTEROP.writeBufferInt(readOnly, ByteOrder.LITTLE_ENDIAN, 0, 1));
      assertEquals(
          "NativeBytes(0x" + Long.toHexString(segment.address()) + ", 16)", bytes.toString());
    }
    assertThrows(IllegalArgumentException.class, () -> NativeBytes.of(0, 4, true));
    assertThrows(IllegalArgumentException.class, () -> NativeBytes.of(16, -1, true));
    assertThrows(
        IllegalArgumentException.class,
        () -> NativeBytes.of(MemorySegment.ofArray(new byte[4]), true));
    assertEquals(0, NativeBytes.of(0, 0, false).size());
  }

  /** A buffer message that may fail with the segment accessors' runtime exceptions. */
  interface BufferMessage {
    void run(NativeBytes bytes) throws Exception;
  }

  /** Every scalar read and write message, plus the bulk read, over a 16-byte buffer. */
  private static final List<BufferMessage> BUFFER_MESSAGES =
      List.of(
          b -> INTEROP.readBufferByte(b, 0),
          b -> INTEROP.writeBufferByte(b, 0, (byte) 1),
          b -> INTEROP.readBufferShort(b, ByteOrder.LITTLE_ENDIAN, 2),
          b -> INTEROP.writeBufferShort(b, ByteOrder.BIG_ENDIAN, 2, (short) 1),
          b -> INTEROP.readBufferInt(b, ByteOrder.BIG_ENDIAN, 4),
          b -> INTEROP.writeBufferInt(b, ByteOrder.LITTLE_ENDIAN, 4, 1),
          b -> INTEROP.readBufferLong(b, ByteOrder.LITTLE_ENDIAN, 8),
          b -> INTEROP.writeBufferLong(b, ByteOrder.BIG_ENDIAN, 8, 1),
          b -> INTEROP.readBufferFloat(b, ByteOrder.LITTLE_ENDIAN, 0),
          b -> INTEROP.writeBufferFloat(b, ByteOrder.BIG_ENDIAN, 0, 1f),
          b -> INTEROP.readBufferDouble(b, ByteOrder.BIG_ENDIAN, 8),
          b -> INTEROP.writeBufferDouble(b, ByteOrder.LITTLE_ENDIAN, 8, 1d),
          b -> INTEROP.readBuffer(b, 0, new byte[4], 0, 4));

  /** Asserts that every message fails as the segment's own accessor does, with its message. */
  /**
   * Asserts that every message fails with a guest error whose cause is what the segment's own
   * accessor throws for the same access, class and message.
   */
  private static void assertMessagesFailLikeSegment(NativeBytes bytes) {
    RuntimeException expected =
        assertThrows(RuntimeException.class, () -> bytes.segment().get(ValueLayout.JAVA_BYTE, 0));
    for (BufferMessage message : BUFFER_MESSAGES) {
      NativeCellException thrown =
          assertThrows(NativeCellException.class, () -> message.run(bytes));
      assertTrue(INTEROP.isException(thrown));
      assertSame(expected.getClass(), thrown.getCause().getClass());
      assertEquals(expected.getMessage(), thrown.getCause().getMessage());
      assertEquals(
          expected instanceof WrongThreadException
              ? "native buffer is confined to another thread"
              : "native buffer's arena is closed",
          thrown.getMessage());
    }
  }

  /**
   * The thread NativeBytes uses to tell confined scopes apart never starts and must not keep the
   * inheritable thread-locals of the thread that first made a confined buffer.
   */
  @Test
  void nativeBytesSentinelThreadInheritsNoThreadLocals() throws Exception {
    AtomicLong inherited = new AtomicLong();
    InheritableThreadLocal<Object> local =
        new InheritableThreadLocal<>() {
          @Override
          protected Object childValue(Object parent) {
            inherited.incrementAndGet();
            return parent;
          }
        };
    local.set(new Object());
    try {
      Thread sentinel = NativeBytes.newUnowned();
      assertEquals(Thread.State.NEW, sentinel.getState());
      assertNull(sentinel.getContextClassLoader());
      try (Arena arena = Arena.ofConfined()) {
        // Making a confined buffer creates the shared sentinel if no test has yet.
        assertFalse(NativeBytes.of(arena.allocate(16), true).segment().isAccessibleBy(sentinel));
      }
      assertEquals(0, inherited.get());
    } finally {
      local.remove();
    }
  }

  @Test
  void nativeBytesMessagesCheckTheArenaScope() throws Exception {
    // A closed confined arena: every message fails, before any access, as the segment does.
    Arena confined = Arena.ofConfined();
    NativeBytes bytes = NativeBytes.of(confined.allocate(16, 8), true);
    for (BufferMessage message : BUFFER_MESSAGES) message.run(bytes);
    AtomicReference<Throwable> failure = new AtomicReference<>();
    AtomicReference<NativeBytes> madeElsewhere = new AtomicReference<>();
    Thread other =
        new Thread(() -> {
          try {
            assertMessagesFailLikeSegment(bytes);
            // Made off the owner thread: the owner is not known, so messages ask the segment.
            madeElsewhere.set(NativeBytes.of(bytes.segment(), true));
            assertMessagesFailLikeSegment(madeElsewhere.get());
            assertInstanceOf(
                WrongThreadException.class,
                assertThrows(NativeCellException.class, () -> INTEROP.readBufferByte(bytes, 0))
                    .getCause());
          } catch (Throwable t) {
            failure.set(t);
          }
        });
    other.start();
    other.join();
    assertNull(failure.get());
    for (BufferMessage message : BUFFER_MESSAGES) message.run(madeElsewhere.get());
    confined.close();
    assertMessagesFailLikeSegment(madeElsewhere.get());
    assertMessagesFailLikeSegment(bytes);
    assertInstanceOf(
        IllegalStateException.class,
        assertThrows(NativeCellException.class, () -> INTEROP.readBufferLong(bytes, LE, 8))
            .getCause());
    // Bounds come first, as for any buffer: an offset outside it is still an offset error.
    assertThrows(InvalidBufferOffsetException.class, () -> INTEROP.readBufferByte(bytes, 16));

    // A closed shared arena: any thread sees it closed.
    Arena shared = Arena.ofShared();
    NativeBytes sharedBytes = NativeBytes.of(shared.allocate(16, 8), true);
    INTEROP.writeBufferLong(sharedBytes, LE, 8, 7);
    Thread reader =
        new Thread(() -> {
          try {
            assertEquals(7, INTEROP.readBufferLong(sharedBytes, LE, 8));
          } catch (Throwable t) {
            failure.set(t);
          }
        });
    reader.start();
    reader.join();
    assertNull(failure.get());
    shared.close();
    assertMessagesFailLikeSegment(sharedBytes);
    assertInstanceOf(
        IllegalStateException.class,
        assertThrows(NativeCellException.class, () -> INTEROP.readBufferByte(sharedBytes, 0))
            .getCause());

    // The global arena and address views have no scope to check, on any thread.
    NativeBytes global = NativeBytes.of(Arena.global().allocate(16, 8), true);
    try (Arena arena = Arena.ofConfined()) {
      NativeBytes view = NativeBytes.of(arena.allocate(16, 8).address(), 16, true);
      Thread anywhere =
          new Thread(() -> {
            try {
              for (BufferMessage message : BUFFER_MESSAGES) {
                message.run(global);
                message.run(view);
              }
            } catch (Throwable t) {
              failure.set(t);
            }
          });
      anywhere.start();
      anywhere.join();
      assertNull(failure.get());
    }
  }

  private static final ByteOrder LE = ByteOrder.LITTLE_ENDIAN;

  @Test
  void heapBytesReadAndWriteThroughInteropWithBounds() throws Exception {
    byte[] array = new byte[16];
    HeapBytes bytes = new HeapBytes(array, true);
    assertSame(array, bytes.array());
    assertTrue(bytes.isWritable());
    assertTrue(INTEROP.hasBufferElements(bytes));
    assertTrue(INTEROP.isBufferWritable(bytes));
    assertEquals(16, INTEROP.getBufferSize(bytes));
    assertFalse(INTEROP.isPointer(bytes));
    INTEROP.writeBufferByte(bytes, 0, (byte) 1);
    INTEROP.writeBufferShort(bytes, ByteOrder.LITTLE_ENDIAN, 2, (short) 2);
    INTEROP.writeBufferInt(bytes, ByteOrder.BIG_ENDIAN, 4, 3);
    INTEROP.writeBufferLong(bytes, ByteOrder.LITTLE_ENDIAN, 8, 4);
    assertEquals(1, array[0]);
    assertEquals(2, array[2]);
    assertEquals(3, array[7]);
    assertEquals(4, array[8]);
    assertEquals(1, INTEROP.readBufferByte(bytes, 0));
    assertEquals(2, INTEROP.readBufferShort(bytes, ByteOrder.LITTLE_ENDIAN, 2));
    assertEquals(3, INTEROP.readBufferInt(bytes, ByteOrder.BIG_ENDIAN, 4));
    assertEquals(4, INTEROP.readBufferLong(bytes, ByteOrder.LITTLE_ENDIAN, 8));
    INTEROP.writeBufferFloat(bytes, ByteOrder.BIG_ENDIAN, 0, 1.5f);
    assertEquals(1.5f, INTEROP.readBufferFloat(bytes, ByteOrder.BIG_ENDIAN, 0));
    INTEROP.writeBufferDouble(bytes, ByteOrder.LITTLE_ENDIAN, 8, 2.5);
    assertEquals(2.5, INTEROP.readBufferDouble(bytes, ByteOrder.LITTLE_ENDIAN, 8));
    byte[] copy = new byte[8];
    INTEROP.readBuffer(bytes, 8, copy, 0, 8);
    assertEquals(
        2.5,
        ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN
            ? Double.longBitsToDouble(
                java.nio.ByteBuffer.wrap(copy).order(ByteOrder.LITTLE_ENDIAN).getLong())
            : 2.5);
    assertThrows(InvalidBufferOffsetException.class, () -> INTEROP.readBufferByte(bytes, 16));
    assertThrows(
        InvalidBufferOffsetException.class, () -> INTEROP.readBuffer(bytes, 12, copy, 0, 8));
    assertThrows(
        InvalidBufferOffsetException.class, () -> INTEROP.readBuffer(bytes, 0, copy, 0, -1));
    HeapBytes readOnly = new HeapBytes(array, false);
    assertThrows(
        UnsupportedMessageException.class, () -> INTEROP.writeBufferByte(readOnly, 0, (byte) 1));
    assertThrows(
        UnsupportedMessageException.class,
        () -> INTEROP.writeBufferDouble(readOnly, ByteOrder.LITTLE_ENDIAN, 0, 1));
    assertEquals("HeapBytes(16)", bytes.toString());
  }

  @Test
  void bytesCoercionLendsNativeMemoryCopiesHeapBytesAndEncodesStrings() throws Exception {
    var cString = new BytesCoercion("f", "text", false, false, false);
    var readBuffer = new BytesCoercion("f", "bytes", false, false, true);
    var writeBuffer = new BytesCoercion("f", "bytes", false, true, true);
    var nullable = new BytesCoercion("f", "text", true, false, false);
    // Strings: UTF-8, NUL-terminated for C strings, bare bytes for borrows.
    Borrow text = cString.execute("héllo");
    assertEquals(6, text.length());
    assertEquals("héllo\0", bytesAt(text.address(), 7));
    text.release();
    text.release();
    Borrow foreign = readBuffer.execute(new ForeignString());
    assertEquals(6, foreign.length());
    assertEquals("héllo", bytesAt(foreign.address(), 6));
    foreign.release();
    assertThrows(NativeCellException.class, () -> writeBuffer.execute("immutable"));
    // Native memory is lent in place.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(8);
      NativeBytes bytes = NativeBytes.of(segment, true);
      Borrow direct = writeBuffer.execute(bytes);
      assertEquals(segment.address(), direct.address());
      assertEquals(8, direct.length());
      direct.release();
      NativeBytes readOnly = NativeBytes.of(segment.asReadOnly(), true);
      assertThrows(NativeCellException.class, () -> writeBuffer.execute(readOnly));
      assertEquals(segment.address(), readBuffer.execute(readOnly).address());
      Borrow empty = readBuffer.execute(NativeBytes.of(0, 0, false));
      assertNotEquals(0, empty.address());
      assertEquals(0, empty.length());
      // A C string parameter takes a bare pointer; a borrow needs a size for its derived count.
      Borrow pointer = cString.execute(new ForeignPointer(segment.address()));
      assertEquals(segment.address(), pointer.address());
      assertEquals(0, pointer.length());
      assertEquals(
          segment.address(), cString.execute(NativePointer.of(segment.address())).address());
      assertEquals(
          "f: parameter bytes expects string, sized buffer, got NativePointer",
          assertThrows(
                  NativeCellException.class,
                  () -> readBuffer.execute(NativePointer.of(segment.address())))
              .getMessage());
      assertThrows(
          NativeCellException.class,
          () -> writeBuffer.execute(new ForeignPointer(segment.address())));
    }
    // Heap bytes are copied on HotSpot and written back when writable.
    byte[] array = {1, 2, 3, 4};
    Borrow copy = writeBuffer.execute(new HeapBytes(array, true));
    assertEquals(4, copy.length());
    MemorySegment view = MemorySegment.ofAddress(copy.address()).reinterpret(4);
    assertEquals(3, view.get(ValueLayout.JAVA_BYTE, 2));
    view.set(ValueLayout.JAVA_BYTE, 0, (byte) 9);
    copy.release();
    assertEquals(9, array[0]);
    assertThrows(NativeCellException.class, () -> writeBuffer.execute(new HeapBytes(array, false)));
    Borrow readCopy = readBuffer.execute(new HeapBytes(array, false));
    MemorySegment.ofAddress(readCopy.address())
        .reinterpret(4)
        .set(ValueLayout.JAVA_BYTE, 0, (byte) 7);
    readCopy.release();
    assertEquals(9, array[0]);
    Borrow emptyCopy = readBuffer.execute(new HeapBytes(new byte[0], false));
    assertNotEquals(0, emptyCopy.address());
    emptyCopy.release();
    // Any other interop buffer goes through the library, element by element on the way back.
    byte[] data = {5, 6, 7};
    Borrow generic = writeBuffer.execute(new ForeignBuffer(data, true));
    assertEquals(3, generic.length());
    MemorySegment.ofAddress(generic.address())
        .reinterpret(3)
        .set(ValueLayout.JAVA_BYTE, 1, (byte) 8);
    generic.release();
    assertArrayEquals(new byte[] {5, 8, 7}, data);
    var readOnlyForeign =
        assertThrows(
            NativeCellException.class, () -> writeBuffer.execute(new ForeignBuffer(data, false)));
    assertEquals(
        "f: parameter bytes: read-only buffer for a writable borrow", readOnlyForeign.getMessage());
    Borrow readGeneric = readBuffer.execute(new ForeignBuffer(data, false));
    assertEquals(3, readGeneric.length());
    readGeneric.release();
    // Nulls and mismatches.
    assertEquals(0, nullable.execute(new ForeignNull()).address());
    assertEquals(0, nullable.execute(NativePointer.NULL).address());
    Borrow lentNull = nullable.execute(new ForeignNull());
    assertEquals(0, lentNull.address());
    assertEquals(0, lentNull.length());
    assertEquals(
        "f: parameter text expects string, buffer or pointer, got Integer 1",
        assertThrows(NativeCellException.class, () -> cString.execute(1)).getMessage());
    assertEquals(
        "f: parameter text expects string, buffer or pointer, got NativePointer",
        assertThrows(NativeCellException.class, () -> cString.execute(NativePointer.NULL))
            .getMessage());
    assertEquals(
        "f: parameter bytes expects sized buffer, got Boolean true",
        assertThrows(NativeCellException.class, () -> writeBuffer.execute(true)).getMessage());
    assertEquals(
        "f: parameter text expects string, buffer or pointer or null, got Long 3",
        assertThrows(NativeCellException.class, () -> nullable.execute(3L)).getMessage());
    assertTrue(Borrow.pinThreshold() > 0);
  }

  @Test
  void foreignBufferBorrowedAsCStringIsNulTerminated() {
    var cString = new BytesCoercion("f", "text", false, false, false);
    // Copies reuse the thread's scratch block without zeroing it, so a missing terminator would
    // read stale non-zero data (the OOB read the bug report describes), not allocator luck.
    byte[] junk = new byte[64];
    java.util.Arrays.fill(junk, (byte) 'Z');
    Borrow.ofArray(junk, false, false).release();
    byte[] data = new byte[24];
    java.util.Arrays.fill(data, (byte) 'A');
    Borrow borrow = cString.execute(new ForeignBuffer(data, false));
    assertEquals(24, borrow.length());
    MemorySegment view = MemorySegment.ofAddress(borrow.address()).reinterpret(25);
    for (int i = 0; i < 24; i++) assertEquals(data[i], view.get(ValueLayout.JAVA_BYTE, i));
    assertEquals(0, view.get(ValueLayout.JAVA_BYTE, 24));
    borrow.release();
    assertArrayEquals(data, data);
    var writableCString = new BytesCoercion("f", "text", false, true, false);
    byte[] out = new byte[24];
    java.util.Arrays.fill(out, (byte) 'A');
    Borrow writableBorrow = writableCString.execute(new ForeignBuffer(out, true));
    assertEquals(24, writableBorrow.length());
    MemorySegment writableSeg = MemorySegment.ofAddress(writableBorrow.address()).reinterpret(25);
    writableSeg.set(ValueLayout.JAVA_BYTE, 1, (byte) 'b');
    writableSeg.set(ValueLayout.JAVA_BYTE, 24, (byte) 0x7f);
    writableBorrow.release();
    byte[] expected = new byte[24];
    java.util.Arrays.fill(expected, (byte) 'A');
    expected[1] = 'b';
    assertArrayEquals(expected, out);
  }

  @Test
  void inputRangesCopyOnlyTheirWindowAndUnwind() {
    byte[] data = new byte[65536];
    for (int n : new int[] {0, 32, 64, 4096, 8192, 32768}) {
      int start = n == 0 ? data.length : 3;
      java.util.Arrays.fill(data, (byte) 42);
      java.util.Arrays.fill(data, start, start + n, (byte) 7);
      Borrow b = Borrow.ofRange(data, start, n);
      try {
        assertEquals(n, b.length());
        assertNotEquals(0, b.address());
        if (n != 0) {
          var view = MemorySegment.ofAddress(b.address()).reinterpret(n);
          assertEquals(7, view.get(ValueLayout.JAVA_BYTE, 0));
          assertEquals(7, view.get(ValueLayout.JAVA_BYTE, n - 1));
        }
        assertThrows(
            IndexOutOfBoundsException.class, () -> Borrow.ofRange(data, 3, Integer.MAX_VALUE));
      } finally {
        b.release();
      }
    }
    assertThrows(IndexOutOfBoundsException.class, () -> Borrow.ofRange(data, -1, 1));
    assertThrows(IndexOutOfBoundsException.class, () -> Borrow.ofRange(data, 0, -1));
  }

  @Test
  void borrowsOfLargeArraysCopyOnHotSpot() throws Exception {
    byte[] large = new byte[Borrow.pinThreshold() + 1];
    large[Borrow.pinThreshold()] = 42;
    Borrow borrow = Borrow.ofArray(large, true, false);
    MemorySegment view = MemorySegment.ofAddress(borrow.address()).reinterpret(large.length);
    assertEquals(42, view.get(ValueLayout.JAVA_BYTE, Borrow.pinThreshold()));
    view.set(ValueLayout.JAVA_BYTE, 0, (byte) 1);
    borrow.release();
    assertEquals(1, large[0]);
    Borrow direct = Borrow.direct(0x10, 3);
    assertEquals(0x10, direct.address());
    assertEquals(3, direct.length());
    direct.release();
    // The null borrow lends the null address and has nothing to undo.
    assertEquals(0, Borrow.none().address());
    assertEquals(0, Borrow.none().length());
    Borrow.none().release();
    // The factories fill a fresh borrow exactly as a coercion does.
    byte[] source = {1, 2, 3};
    Borrow buffer =
        Borrow.ofBuffer(InteropLibrary.getUncached(), new ForeignBuffer(source, true), true, false);
    assertEquals(3, buffer.length());
    MemorySegment.ofAddress(buffer.address())
        .reinterpret(3)
        .set(ValueLayout.JAVA_BYTE, 1, (byte) 9);
    buffer.release();
    assertEquals(9, source[1]);
    buffer.release();
  }

  /** The members of a status error are an array of one: the interop messages say so. */
  @Test
  void statusMembersAnswerAsAnArray() throws Exception {
    InteropLibrary interop = InteropLibrary.getUncached();
    Object members = interop.getMembers(NativeCellException.status("compile", -7, null));
    assertTrue(interop.hasArrayElements(members));
    assertEquals(1, interop.getArraySize(members));
  }

  /**
   * A failed resource create is a guest error that carries the native result: a number for host
   * code and a {@code status} member for guests, on an otherwise ordinary exception.
   */
  @Test
  void statusErrorsCarryTheNativeResult() throws Exception {
    NativeStatusException failed = NativeCellException.status("compile", -7, null);
    assertEquals(-7, failed.status());
    assertEquals("compile created no resource: status -7", failed.getMessage());
    InteropLibrary interop = InteropLibrary.getUncached();
    assertTrue(interop.isException(failed));
    assertSame(
        failed, assertThrows(NativeStatusException.class, () -> interop.throwException(failed)));
    assertEquals(ExceptionType.RUNTIME_ERROR, interop.getExceptionType(failed));
    assertTrue(interop.hasExceptionMessage(failed));
    assertEquals(failed.getMessage(), interop.getExceptionMessage(failed));
    assertTrue(interop.hasMembers(failed));
    Object members = interop.getMembers(failed);
    assertEquals(1, interop.getArraySize(members));
    assertTrue(interop.isArrayElementReadable(members, 0));
    assertFalse(interop.isArrayElementReadable(members, 1));
    assertEquals("status", interop.readArrayElement(members, 0));
    assertThrows(InvalidArrayIndexException.class, () -> interop.readArrayElement(members, 1));
    assertTrue(interop.isMemberReadable(failed, "status"));
    assertFalse(interop.isMemberReadable(failed, "other"));
    assertEquals(-7L, interop.readMember(failed, "status"));
    assertThrows(UnknownIdentifierException.class, () -> interop.readMember(failed, "other"));
    // Success without a resource has no status to carry: it is a plain cell error.
    NativeCellException missing = NativeCellException.noResource("compile", null);
    assertFalse(missing instanceof NativeStatusException);
    assertEquals("compile reported success but wrote no resource", missing.getMessage());
  }

  @Test
  void failedAllocationsAndCopiesReleaseTheirArenas() {
    for (Arena arena : List.of(Arena.ofConfined(), Arena.ofShared())) {
      assertThrows(IllegalArgumentException.class, () -> Borrow.Copy.allocate(arena, 1, 3));
      assertFalse(arena.scope().isAlive());
    }
    // The payload fits but its terminator does not. A partially filled copy must be freed.
    Borrow.Copy copy = Borrow.Copy.region(1);
    assertThrows(
        IndexOutOfBoundsException.class, () -> Borrow.Copy.fill(copy, new byte[] {42}, true));
    assertFalse(copy.segment.scope().isAlive());
    var buffer = new HeapBytes(new byte[1], true);
    assertThrows(
        IllegalArgumentException.class,
        () -> NativeStruct.allocate(-1, buffer, "compile", "result", null));
    assertThrows(
        IllegalArgumentException.class,
        () -> NativeStruct.allocateInPlace(-1, buffer, "compile", "result", null));
  }

  /**
   * The struct a create writes through is the runtime's: zeroed, sized by the seam, allocated only
   * when the guest's value can take a copy of it, and never the guest's own memory.
   */
  @Test
  void createStructsLiveInRuntimeMemoryAndCopyToTheGuest() throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment guest = arena.allocate(24);
      guest.fill((byte) 0x7f);
      NativeBytes buffer = NativeBytes.of(guest, true);
      NativeStruct out = NativeStruct.allocate(24, buffer, "compile", "result", null);
      assertNotEquals(guest.address(), out.address());
      MemorySegment struct = MemorySegment.ofAddress(out.address()).reinterpret(24);
      for (long i = 0; i < 24; i++) assertEquals(0, struct.get(ValueLayout.JAVA_BYTE, i));
      // What the create writes is read from the runtime's memory, whatever the guest's holds.
      struct.set(ValueLayout.JAVA_LONG, 8, 0x1234_5678_9abcL);
      struct.set(ValueLayout.JAVA_LONG, 16, 42);
      assertEquals(0x1234_5678_9abcL, out.pointerAt(8));
      assertEquals(0x7f, guest.get(ValueLayout.JAVA_BYTE, 8));
      out.copyTo(buffer);
      assertEquals(0x1234_5678_9abcL, guest.get(ValueLayout.JAVA_LONG, 8));
      assertEquals(42, guest.get(ValueLayout.JAVA_LONG, 16));
      // Any writable interop buffer of the right size takes the copy, a heap one included.
      byte[] heap = new byte[32];
      NativeStruct.allocate(24, new HeapBytes(heap, true), "compile", "result", null);
      out.copyTo(new HeapBytes(heap, true));
      assertEquals(42, heap[16]);
      assertEquals(0, heap[24]);
      // Everything else is refused before anything is allocated or called.
      for (Object refused :
          new Object[] {
            NativeBytes.of(guest, false),
            NativeBytes.of(guest.asSlice(0, 23), true),
            new HeapBytes(new byte[24], false),
            new HeapBytes(new byte[23], true),
            NativePointer.of(guest.address()),
            new NativeResource("Layout", 0x10, a -> {}, null),
            new ForeignNull(),
            new Liar(),
            new SizelessBuffer(),
            "text",
            null
          })
        assertTrue(
            assertThrows(
                    NativeCellException.class,
                    () -> NativeStruct.allocate(24, refused, "compile", "result", null))
                .getMessage()
                .startsWith(
                    "compile: parameter result expects writable buffer of at least 24 bytes"));
      // A buffer that stops taking the bytes after a successful create costs the new resource.
      List<String> freed = new ArrayList<>();
      NativeResource created = new NativeResource("Layout", 0x20, a -> freed.add("layout"), null);
      ShrinkingBuffer shrinking = new ShrinkingBuffer(24);
      NativeStruct checked = NativeStruct.allocate(24, shrinking, "compile", "result", null);
      assertEquals(
          "buffer stopped taking the struct a create wrote",
          assertThrows(NativeCellException.class, () -> checked.copyTo(shrinking, created))
              .getMessage());
      assertTrue(created.isClosed());
      assertEquals(List.of("layout"), freed);
      NativeResource kept = new NativeResource("Layout", 0x30, a -> freed.add("kept"), null);
      out.copyTo(buffer, kept);
      assertFalse(kept.isClosed());
    }
  }

  /**
   * A failed create reports its own status or missing resource even when the buffer stops taking
   * the struct it wrote: the copy error rides along as suppressed.
   */
  @Test
  void failedCreateKeepsStatusWhenCopyBackFails() {
    ShrinkingBuffer shrinking = new ShrinkingBuffer(24);
    NativeStruct out = NativeStruct.allocate(24, shrinking, "compile", "result", null);
    NativeStatusException status =
        (NativeStatusException)
            assertThrows(
                NativeStatusException.class,
                () -> {
                  throw out.copyToAfterFailure(
                      shrinking, NativeCellException.status("compile", 7, null));
                });
    assertEquals(7, status.status());
    assertEquals(1, status.getSuppressed().length);
    assertEquals(NativeCellException.class, status.getSuppressed()[0].getClass());
    assertEquals(
        "buffer stopped taking the struct a create wrote", status.getSuppressed()[0].getMessage());
    out.free();
  }

  @Test
  void failedCreateWithNoResourceKeepsNoResourceWhenCopyBackFails() {
    ShrinkingBuffer shrinking = new ShrinkingBuffer(24);
    NativeStruct out = NativeStruct.allocate(24, shrinking, "compile", "result", null);
    NativeCellException missing =
        assertThrows(
            NativeCellException.class,
            () -> {
              throw out.copyToAfterFailure(
                  shrinking, NativeCellException.noResource("compile", null));
            });
    assertEquals("compile reported success but wrote no resource", missing.getMessage());
    assertEquals(1, missing.getSuppressed().length);
    assertEquals(
        "buffer stopped taking the struct a create wrote", missing.getSuppressed()[0].getMessage());
    out.free();
  }

  /** Whether a struct's memory is still allocated: its arena is alive on HotSpot. */
  private static boolean structAlive(NativeStruct struct) throws ReflectiveOperationException {
    var field = NativeStruct.class.getDeclaredField("arena");
    field.setAccessible(true);
    return ((Arena) field.get(struct)).scope().isAlive();
  }

  /**
   * A create's struct is freed explicitly and exactly once, with no cleaner: by the cell for a
   * handle field, and by the resource's destroy, on any thread, for a resource in place.
   */
  @Test
  void createStructsAreFreedExplicitlyOnce() throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      NativeBytes guest = NativeBytes.of(arena.allocate(16), true);
      NativeStruct call = NativeStruct.allocate(16, guest, "compile", "result", null);
      assertTrue(structAlive(call));
      call.free();
      assertFalse(structAlive(call));
      call.free();
      // A resource in place frees its struct after its destroy, which still sees it.
      NativeStruct inPlace = NativeStruct.allocateInPlace(16, guest, "init", "view", null);
      MemorySegment.ofAddress(inPlace.address()).reinterpret(16).set(ValueLayout.JAVA_LONG, 0, 5);
      List<Long> seen = new ArrayList<>();
      NativeResource view =
          new NativeResource(
              "View",
              inPlace.address(),
              a ->
                  seen.add(MemorySegment.ofAddress(a).reinterpret(8).get(ValueLayout.JAVA_LONG, 0)),
              null,
              null,
              inPlace);
      // Shared: another thread may destroy it, and the struct is freed there.
      Thread other = new Thread(view::close);
      other.start();
      other.join();
      assertEquals(List.of(5L), seen);
      assertFalse(structAlive(inPlace));
      view.close();
      assertEquals(1, seen.size());
    }
    // A size that is not a whole number of words is copied to the last byte.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment target = arena.allocate(12);
      NativeStruct odd = NativeStruct.allocate(12, NativeBytes.of(target, true), "f", "out", null);
      MemorySegment.ofAddress(odd.address()).reinterpret(12).fill((byte) 3);
      odd.copyTo(NativeBytes.of(target, true));
      assertEquals(3, target.get(ValueLayout.JAVA_BYTE, 11));
      odd.free();
    }
    // A guest buffer whose memory is gone cannot take the copy.
    Arena closed = Arena.ofConfined();
    NativeBytes gone = NativeBytes.of(closed.allocate(16), true);
    NativeStruct struct = NativeStruct.allocate(16, gone, "compile", "result", null);
    closed.close();
    assertEquals(
        "buffer stopped taking the struct a create wrote",
        assertThrows(NativeCellException.class, () -> struct.copyTo(gone)).getMessage());
    struct.free();
  }

  /**
   * A create's out-parameter may be backed by a confined arena owned by another thread: the cell is
   * an interop executable callable from any thread, and {@link NativeBytes} is thread-agnostic. The
   * copy must fail as a guest-catchable {@link NativeCellException} with the runtime's {@link
   * WrongThreadException} as its cause — as every buffer message and the write-back path do — not
   * as a raw {@link WrongThreadException} that escapes the cell. The struct lives in a shared
   * arena, as {@link NativeStruct#allocateInPlace} makes it, so only the guest's buffer is
   * confined, and the copy stores nothing before it fails.
   */
  @Test
  void copyToAConfinedBufferOnAnotherThreadIsAGuestError() throws Exception {
    try (Arena owner = Arena.ofConfined()) {
      MemorySegment guest = owner.allocate(24);
      guest.fill((byte) 0x7f);
      NativeBytes buffer = NativeBytes.of(guest, true);
      NativeStruct out = NativeStruct.allocateInPlace(24, buffer, "compile", "result", null);
      MemorySegment.ofAddress(out.address()).reinterpret(24).set(ValueLayout.JAVA_LONG, 8, 99);
      onFreshThread(() -> {
        NativeCellException failure =
            assertThrows(NativeCellException.class, () -> out.copyTo(buffer));
        assertEquals("buffer stopped taking the struct a create wrote", failure.getMessage());
        assertInstanceOf(WrongThreadException.class, failure.getCause());
      });
      // The copy failed before any byte was stored: the guest's buffer is untouched.
      for (long i = 0; i < 24; i++)
        assertEquals((byte) 0x7f, guest.get(ValueLayout.JAVA_BYTE, i), "byte " + i + " stored");
      out.free();
    }
  }

  /**
   * Guest code can close a shared out-parameter arena — from a callback or another thread — before
   * the create's copy runs. The copy goes through the guest segment, a scope-checked access, so a
   * closed arena fails as a guest-catchable {@link NativeCellException} with the runtime's {@link
   * IllegalStateException} as its cause, never a raw {@link IllegalStateException} that escapes the
   * cell (HotSpot) or a silent store into freed memory (Native Image). Closing a shared arena
   * handshakes every thread, so the copy stores nothing before it fails.
   */
  @Test
  void copyToABufferWhoseSharedArenaAnotherThreadClosedIsAGuestError() throws Exception {
    Arena guest = Arena.ofShared();
    MemorySegment buffer = guest.allocate(24);
    NativeBytes taken = NativeBytes.of(buffer, true);
    NativeStruct out = NativeStruct.allocate(24, taken, "compile", "result", null);
    MemorySegment.ofAddress(out.address()).reinterpret(24).set(ValueLayout.JAVA_LONG, 8, 99);
    // Another thread closes the shared arena, exercising the cross-thread handshake, then the
    // cell copies into memory that is no longer alive.
    var closed = new java.util.concurrent.CountDownLatch(1);
    Thread closer =
        new Thread(() -> {
          guest.close();
          closed.countDown();
        });
    closer.start();
    closed.await();
    closer.join();
    NativeCellException failure = assertThrows(NativeCellException.class, () -> out.copyTo(taken));
    assertEquals("buffer stopped taking the struct a create wrote", failure.getMessage());
    assertInstanceOf(IllegalStateException.class, failure.getCause());
    out.free();
  }

  /**
   * A shared out-parameter arena is a supported configuration: a buffer backed by one is reachable
   * from any thread, so a create run on another thread copies the struct into it as it would on the
   * owning thread. The scope-checked copy succeeds across threads where a confined buffer would
   * fail, so the supported configurations are not narrowed by the fix.
   */
  @Test
  void copyToASharedBufferOnAnotherThreadCopiesTheStruct() throws Exception {
    try (Arena guest = Arena.ofShared()) {
      MemorySegment buffer = guest.allocate(24);
      buffer.fill((byte) 0);
      NativeBytes taken = NativeBytes.of(buffer, true);
      NativeStruct out = NativeStruct.allocateInPlace(24, taken, "compile", "result", null);
      MemorySegment.ofAddress(out.address()).reinterpret(24).set(ValueLayout.JAVA_LONG, 8, 0x1234L);
      onFreshThread(() -> out.copyTo(taken));
      assertEquals(0x1234L, buffer.get(ValueLayout.JAVA_LONG, 8));
      out.free();
    }
  }

  /**
   * When the copy fails, a create that succeeded releases the resource it made before the error
   * surfaces — for a {@link NativeBytes} out-parameter confined to another thread as for any other
   * failure, so nothing is left that the guest holds no owner for.
   */
  @Test
  void copyToFailureOnAnotherThreadReleasesTheCreatedResource() throws Exception {
    try (Arena owner = Arena.ofConfined()) {
      MemorySegment guest = owner.allocate(24);
      NativeBytes buffer = NativeBytes.of(guest, true);
      NativeStruct out = NativeStruct.allocateInPlace(24, buffer, "compile", "result", null);
      List<String> freed = new ArrayList<>();
      NativeResource created = new NativeResource("Layout", 0x20, a -> freed.add("layout"), null);
      onFreshThread(() -> {
        NativeCellException failure =
            assertThrows(NativeCellException.class, () -> out.copyTo(buffer, created));
        assertEquals("buffer stopped taking the struct a create wrote", failure.getMessage());
        assertInstanceOf(WrongThreadException.class, failure.getCause());
      });
      assertTrue(created.isClosed());
      assertEquals(List.of("layout"), freed);
      out.free();
    }
  }

  @Test
  void wrongThreadCopyKeepsTheOriginalCreateFailure() throws Exception {
    // A failed create's own status rides along when the cross-thread copy-back fails: the
    // copy-back's NativeCellException is added as suppressed, with its WrongThreadException cause.
    Arena racing = Arena.ofConfined();
    NativeBytes racingBuffer = NativeBytes.of(racing.allocate(16), true);
    AtomicReference<NativeStatusException> statusRef = new AtomicReference<>();
    onFreshThread(() -> {
      NativeStruct raced = NativeStruct.allocate(16, racingBuffer, "compile", "result", null);
      statusRef.set(
          (NativeStatusException)
              raced.copyToAfterFailure(
                  racingBuffer, NativeCellException.status("compile", 7, null)));
      raced.free();
    });
    NativeStatusException status = statusRef.get();
    assertNotNull(status);
    assertEquals(7, status.status());
    assertEquals(1, status.getSuppressed().length);
    assertInstanceOf(NativeCellException.class, status.getSuppressed()[0]);
    assertInstanceOf(WrongThreadException.class, status.getSuppressed()[0].getCause());
    racing.close();
  }

  /** A resource initialized in place keeps the struct it lives in until it is released. */
  @Test
  void inPlaceResourcesKeepTheirMemoryReachableUntilReleased() throws Exception {
    Object memory = new Object();
    NativeResource view = new NativeResource("View", 0x10, a -> {}, null, null, memory);
    var kept = stateOf(view).getClass().getDeclaredField("kept");
    kept.setAccessible(true);
    assertSame(memory, kept.get(stateOf(view)));
    view.close();
    assertNull(kept.get(stateOf(view)));
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeResource("View", 0, a -> {}, null, null, memory));
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeResource("View", 0x10, null, null, null, memory));
  }

  /**
   * A pointer to a declared resource takes an owner of that resource only: another resource's
   * address is a different native object, which the callee would read as this one. A pointer to
   * anything else takes no owner at all.
   */
  @Test
  void resourcePointersRejectOwnersOfAnotherResource() {
    NativeResource session = new NativeResource("Session", 0x10, a -> {}, null);
    NativeResource stream = new NativeResource("Stream", 0x20, a -> {}, null);
    var typed = new PointerCoercion("next", "stream", false, false, "Stream");
    var nullable = new PointerCoercion("next", "stream", true, false, "Stream");
    var untyped = new PointerCoercion("peek", "cell", false, false);
    for (int round = 0; round < 2; round++) {
      assertEquals(0x20, typed.execute(stream));
      assertEquals(
          "next: parameter stream expects a Stream resource, got a Session",
          assertThrows(NativeCellException.class, () -> typed.execute(session)).getMessage());
      assertEquals(
          "next: parameter stream expects a Stream resource, got a Session",
          assertThrows(NativeCellException.class, () -> nullable.execute(session)).getMessage());
      // A raw pointer carries no type to check.
      assertEquals(0x30, typed.execute(NativePointer.of(0x30)));
      assertEquals(0x30, untyped.execute(NativePointer.of(0x30)));
      assertEquals(0, nullable.execute(NativePointer.NULL));
    }
    // A live resource's address reaches only a parameter declared to take that resource.
    for (int round = 0; round < 2; round++) {
      assertEquals(
          "peek: parameter cell takes no resource, got a Session",
          assertThrows(NativeCellException.class, () -> untyped.execute(session)).getMessage());
      assertEquals(
          "peek: parameter cell takes no resource, got a Stream",
          assertThrows(
                  NativeCellException.class,
                  () -> new PointerCoercion("peek", "cell", true, true).execute(stream))
              .getMessage());
    }
    // The wrong type is reported before a close is; the right type reports its close.
    session.close();
    assertTrue(
        assertThrows(NativeCellException.class, () -> typed.execute(session))
            .getMessage()
            .contains("expects a Stream resource, got a Session"));
    assertEquals(
        "peek: parameter cell takes no resource, got a Session",
        assertThrows(NativeCellException.class, () -> untyped.execute(session)).getMessage());
    stream.close();
    assertEquals(
        "next: parameter stream received a closed Stream",
        assertThrows(NativeCellException.class, () -> typed.execute(stream)).getMessage());
  }

  /**
   * A resource created from another keeps it open: the native side may still use the parent through
   * the child, so closing the parent first is a guest error, not a use-after-free.
   */
  @Test
  void resourcesHoldTheResourcesTheyWereCreatedFrom() {
    List<String> freed = new ArrayList<>();
    NativeResource session = new NativeResource("Session", 0x10, a -> freed.add("session"), null);
    NativeResource other = new NativeResource("Session", 0x20, a -> freed.add("other"), null);
    // Values that are not resources are ignored; every resource among them is held.
    Object hold = NativeResource.hold(session, "text", NativePointer.of(8), other, null);
    NativeResource stream =
        new NativeResource("Stream", 0x30, a -> freed.add("stream"), null, hold);
    NativeResource second =
        new NativeResource(
            "Stream", 0x40, a -> freed.add("second"), null, NativeResource.hold(session));
    assertEquals(
        "Session is held open by 2 resource(s) created from it; close them first",
        assertThrows(NativeCellException.class, session::close).getMessage());
    assertFalse(session.isClosed());
    assertEquals(0x10, session.address());
    stream.close();
    assertEquals(
        "Session is held open by 1 resource(s) created from it; close them first",
        assertThrows(NativeCellException.class, session::close).getMessage());
    other.close();
    second.close();
    stream.close();
    session.close();
    session.close();
    assertEquals(List.of("stream", "other", "second", "session"), freed);
    // A closed resource cannot be held, and a failed hold keeps nothing held.
    NativeResource open = new NativeResource("Session", 0x50, a -> freed.add("open"), null);
    assertEquals(
        "Session is closed",
        assertThrows(NativeCellException.class, () -> NativeResource.hold(open, session))
            .getMessage());
    // A hold that no resource took over is given back.
    NativeResource.release(NativeResource.hold(open));
    open.close();
    assertTrue(open.isClosed());
    // A destructor that fails still gives its parents back.
    NativeResource parent = new NativeResource("Session", 0x60, a -> freed.add("parent"), null);
    NativeResource failing =
        new NativeResource(
            "Stream",
            0x70,
            a -> {
              throw new IllegalStateException("destroy failed");
            },
            null,
            NativeResource.hold(parent));
    assertThrows(IllegalStateException.class, failing::close);
    parent.close();
    assertTrue(parent.isClosed());
  }

  /**
   * A shared parent that a cleaner reaches while a child still holds it is freed by the last child
   * to go, never under it.
   */
  @Test
  void abandonedParentsAreFreedByTheirLastDependent() {
    List<String> freed = new ArrayList<>();
    NativeResource session = new NativeResource("Session", 0x10, a -> freed.add("session"), null);
    NativeResource first =
        new NativeResource(
            "Stream", 0x20, a -> freed.add("first"), null, NativeResource.hold(session));
    NativeResource second =
        new NativeResource(
            "Stream", 0x30, a -> freed.add("second"), null, NativeResource.hold(session));
    // What a registered cleaner runs once the session is unreachable.
    Runnable abandon = stateOf(session);
    abandon.run();
    assertEquals(List.of(), freed);
    // An abandoned parent takes no new dependents.
    assertThrows(NativeCellException.class, () -> NativeResource.hold(session));
    abandon.run();
    first.close();
    assertEquals(List.of("first"), freed);
    second.close();
    assertEquals(List.of("first", "second", "session"), freed);
    abandon.run();
    assertEquals(3, freed.size());
  }

  /**
   * A child created from several parents releases every parent even when one parent's destructor
   * throws from inside the child's release: a failing parent no longer strands its siblings.
   */
  @Test
  void releasingAParentThatThrowsStillReleasesItsSiblings() {
    List<String> freed = new ArrayList<>();
    NativeResource p1 =
        new NativeResource(
            "P1",
            0x10L,
            a -> {
              throw new IllegalStateException("p1 destroyed");
            },
            null);
    NativeResource p2 = new NativeResource("P2", 0x20L, a -> freed.add("p2"), null);
    NativeResource child =
        new NativeResource(
            "Child", 0x30L, a -> freed.add("child"), null, NativeResource.hold(p1, p2));
    // The cleaner pends p1 while the child still holds it, so the child's release runs p1's
    // destructor inline.
    stateOf(p1).run();
    assertEquals(List.of(), freed);
    var failure = assertThrows(IllegalStateException.class, child::close);
    assertEquals("p1 destroyed", failure.getMessage());
    // The child freed itself; p1 freed itself despite throwing; p2 was released, not stranded.
    assertEquals(List.of("child"), freed);
    assertTrue(p1.isClosed());
    assertFalse(freed.contains("p2"));
    p2.close();
    assertEquals(List.of("child", "p2"), freed);
    assertTrue(p2.isClosed());
  }

  /**
   * When several parents' destructors throw from a child's release, every parent is still freed:
   * the first failure surfaces and the rest attach to it as suppressed, but none is stranded.
   */
  @Test
  void multipleThrowingParentsAggregateAsSuppressed() {
    List<String> freed = new ArrayList<>();
    NativeResource p1 =
        new NativeResource(
            "P1",
            0x10L,
            a -> {
              throw new IllegalStateException("p1 destroyed");
            },
            null);
    NativeResource p2 =
        new NativeResource(
            "P2",
            0x20L,
            a -> {
              throw NativeCellException.of(null, "p2 destroyed");
            },
            null);
    NativeResource child =
        new NativeResource(
            "Child", 0x30L, a -> freed.add("child"), null, NativeResource.hold(p1, p2));
    stateOf(p1).run();
    stateOf(p2).run();
    var failure = assertThrows(RuntimeException.class, child::close);
    assertEquals("p1 destroyed", failure.getMessage());
    assertEquals(1, failure.getSuppressed().length);
    assertEquals("p2 destroyed", failure.getSuppressed()[0].getMessage());
    // Every parent freed itself despite its destructor throwing.
    assertEquals(List.of("child"), freed);
    assertTrue(p1.isClosed());
    assertTrue(p2.isClosed());
  }

  /**
   * A {@link NativeResource#release} of a hold taken over several parents frees every parent even
   * when one parent's destructor (run inline from a prior cleaner pend) throws.
   */
  @Test
  void releaseOfHoldsIsolatesAThrowingParent() {
    List<String> freed = new ArrayList<>();
    NativeResource p1 =
        new NativeResource(
            "P1",
            0x10L,
            a -> {
              throw new IllegalStateException("p1 destroyed");
            },
            null);
    NativeResource p2 = new NativeResource("P2", 0x20L, a -> freed.add("p2"), null);
    Object hold = NativeResource.hold(p1, p2);
    stateOf(p1).run();
    var failure = assertThrows(IllegalStateException.class, () -> NativeResource.release(hold));
    assertEquals("p1 destroyed", failure.getMessage());
    // p1 freed itself despite throwing; p2 was released rather than stranded at holds == 1.
    assertTrue(p1.isClosed());
    assertFalse(freed.contains("p2"));
    p2.close();
    assertEquals(List.of("p2"), freed);
    assertTrue(p2.isClosed());
  }

  /**
   * A {@link NativeResource#hold} that fails partway rolls back every hold it already took, and a
   * closed candidate in the first position holds back nothing to roll back.
   */
  @Test
  void holdThatFailsReleasesEveryParentItAlreadyTook() {
    List<String> freed = new ArrayList<>();
    NativeResource first = new NativeResource("First", 0x10L, a -> freed.add("first"), null);
    NativeResource second = new NativeResource("Second", 0x20L, a -> freed.add("second"), null);
    NativeResource closed = new NativeResource("Closed", 0x30L, a -> freed.add("closed"), null);
    closed.close();
    // A closed candidate rolls back every hold taken before it, keeping nothing held.
    assertEquals(
        "Closed is closed",
        assertThrows(NativeCellException.class, () -> NativeResource.hold(first, second, closed))
            .getMessage());
    first.close();
    second.close();
    assertEquals(List.of("closed", "first", "second"), freed);
    // A closed candidate in the first position holds back nothing: the rollback is empty.
    NativeResource fresh = new NativeResource("Fresh", 0x40L, a -> freed.add("fresh"), null);
    assertEquals(
        "Closed is closed",
        assertThrows(NativeCellException.class, () -> NativeResource.hold(closed, fresh))
            .getMessage());
    fresh.close();
    assertEquals(List.of("closed", "first", "second", "fresh"), freed);
  }

  /**
   * When the cleaner thread itself releases a child whose parents' destructors run inline, every
   * parent is still released: the JDK {@link java.lang.ref.Cleaner} would swallow the failure, but
   * no sibling is left held open by a dependent that no longer exists.
   */
  @Test
  void cleanerReleaseIsolatesAThrowingParent() {
    List<String> freed = new ArrayList<>();
    NativeResource p1 =
        new NativeResource(
            "P1",
            0x10L,
            a -> {
              throw new IllegalStateException("p1 destroyed");
            },
            null);
    NativeResource p2 = new NativeResource("P2", 0x20L, a -> freed.add("p2"), null);
    NativeResource child =
        new NativeResource(
            "Child", 0x30L, a -> freed.add("child"), null, NativeResource.hold(p1, p2));
    stateOf(p1).run();
    // The cleaner releases the child itself rather than an explicit close.
    assertThrows(RuntimeException.class, () -> stateOf(child).run());
    assertEquals(List.of("child"), freed);
    assertTrue(p1.isClosed());
    assertFalse(freed.contains("p2"));
    p2.close();
    assertEquals(List.of("child", "p2"), freed);
    assertTrue(p2.isClosed());
  }

  /** What a borrow keeps: its copy's arena on HotSpot, or the native memory it lends in place. */
  private static Object ownerOf(Borrow borrow) {
    try {
      var field = Borrow.class.getDeclaredField("owner");
      field.setAccessible(true);
      return field.get(borrow);
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }

  /** Whether the copy a held borrow lends is still allocated. */
  private static boolean copyAlive(Object copy) {
    try {
      var field = copy.getClass().getDeclaredField("arena");
      field.setAccessible(true);
      return ((Arena) field.get(copy)).scope().isAlive();
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }

  /**
   * A held borrow lends native memory in place and keeps it reachable, and copies everything else
   * into memory of its own, never the scratch stack or a pin: the copy outlives the call and does
   * not see the guest's later writes. Released before it is kept (a failed create), it ends at
   * once; kept, release leaves it to its resource.
   */
  @Test
  void heldBorrowsCopyIntoMemoryOfTheirOwnAndLendNativeMemoryInPlace() throws Exception {
    var held = new HeldBytesCoercion("adopt", "data", false);
    var nullable = new HeldBytesCoercion("adopt", "data", true);
    byte[] array = {1, 2, 3};
    Borrow heap = held.execute(new HeapBytes(array, false));
    assertEquals(3, heap.length());
    array[0] = 9;
    assertEquals("\1\2\3", bytesAt(heap.address(), 3));
    // Not the scratch stack: a call borrow copied now lands elsewhere, and both can end in any
    // order.
    Borrow scratch = new BytesCoercion("f", "bytes", false, false, true).execute("abc");
    assertNotEquals(heap.address(), scratch.address());
    Object copy = ownerOf(heap);
    assertTrue(copyAlive(copy));
    heap.release();
    assertFalse(copyAlive(copy));
    heap.release();
    scratch.release();
    // A scratch copy or a pin ends with its call; only a held borrow can be kept.
    Borrow call = new BytesCoercion("f", "bytes", false, false, true).execute("abc");
    assertThrows(IllegalStateException.class, call::keep);
    call.release();
    assertThrows(IllegalStateException.class, () -> Borrow.none().keep());
    // Strings and other interop values are copied as UTF-8, without a terminator.
    for (Object text :
        new Object[] {
          "h\u00e9llo",
          TruffleString.fromJavaStringUncached("h\u00e9llo", Encoding.UTF_16),
          new ForeignString()
        }) {
      Borrow borrow = held.execute(text);
      assertEquals(6, borrow.length());
      assertEquals("h\u00e9llo", bytesAt(borrow.address(), 6));
      borrow.release();
    }
    byte[] foreign = {4, 5};
    Borrow buffer = held.execute(new ForeignBuffer(foreign, false));
    foreign[0] = 0;
    assertEquals("\4\5", bytesAt(buffer.address(), 2));
    buffer.release();
    // Empty buffers lend the dummy address and copy nothing.
    Borrow empty = held.execute(new HeapBytes(new byte[0], false));
    assertNotEquals(0, empty.address());
    assertEquals(0, empty.length());
    assertNull(ownerOf(empty));
    empty.release();
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(4);
      NativeBytes bytes = NativeBytes.of(segment, false);
      Borrow lent = held.execute(bytes);
      assertEquals(segment.address(), lent.address());
      assertEquals(4, lent.length());
      assertSame(bytes, ownerOf(lent));
      lent.release();
      // A writable buffer is lent too; the borrow only reads it.
      assertEquals(segment.address(), held.execute(NativeBytes.of(segment, true)).address());
      assertNotEquals(0, held.execute(NativeBytes.of(0, 0, false)).address());
      // Null is absent for a nullable buffer only; a bare pointer has no size.
      for (Object absent :
          new Object[] {null, NativeVoid.INSTANCE, NativePointer.NULL, new ForeignNull()}) {
        Borrow none = nullable.execute(absent);
        assertEquals(0, none.address());
        assertEquals(0, none.length());
        none.release();
        assertTrue(
            assertThrows(NativeCellException.class, () -> held.execute(absent))
                .getMessage()
                .contains("expects string, sized buffer"));
      }
      // An owner is not a buffer, open or closed.
      NativeResource owner = new NativeResource("Layout", 0x10, a -> {}, null);
      assertEquals(
          "adopt: parameter data takes no resource, got a Layout",
          assertThrows(NativeCellException.class, () -> nullable.execute(owner)).getMessage());
      owner.close();
      assertThrows(NativeCellException.class, () -> nullable.execute(owner));
      for (Object refused : new Object[] {NativePointer.of(segment.address()), 7})
        assertTrue(
            assertThrows(NativeCellException.class, () -> nullable.execute(refused))
                .getMessage()
                .contains("expects string, sized buffer or null"),
            String.valueOf(refused));
    }
    // A buffer that shrinks while it is read, or claims a size it cannot have, is a guest error.
    assertThrows(NativeCellException.class, () -> held.execute(new ShrinkingBuffer(4)));
    assertThrows(NativeCellException.class, () -> held.execute(new ShrinkingBuffer(1L << 40)));
    assertThrows(NativeCellException.class, () -> held.execute(new SizelessBuffer()));
  }

  /**
   * A held borrow gives back the segment whose scope its create call must check, exactly where a
   * call borrow's coercion does: native memory lent in place whose scope has something to check.
   * Never global memory, a view made from an address, an empty buffer, a copy or null.
   */
  @Test
  void heldBorrowsGiveBackTheSegmentWhoseScopeTheCreateMustCheck() throws Exception {
    var held = new HeldBytesCoercion("adopt", "data", true);
    try (Arena confined = Arena.ofConfined();
        Arena shared = Arena.ofShared()) {
      MemorySegment mine = confined.allocate(8);
      MemorySegment common = shared.allocate(8);
      NativeBytes bytes = NativeBytes.of(mine, false);
      assertSame(mine, held.segment(bytes));
      assertSame(common, held.segment(NativeBytes.of(common, false)));
      // A writable buffer is lent the same way; the borrow only reads it.
      assertSame(mine, held.segment(NativeBytes.of(mine, true)));
      // Lent in place, the borrow's address is the segment's.
      Borrow lent = held.execute(bytes);
      assertEquals(mine.address(), lent.address());
      lent.release();
      for (Object nothing :
          new Object[] {
            NativeBytes.of(Arena.global().allocate(8), false),
            NativeBytes.of(common.address(), 8, false),
            NativeBytes.of(confined.allocate(0), false),
            new HeapBytes(new byte[] {1}, false),
            "text",
            TruffleString.fromJavaStringUncached("text", Encoding.UTF_8),
            new ForeignBuffer(new byte[] {1}, false),
            NativePointer.NULL,
            null
          }) assertNull(held.segment(nothing), String.valueOf(nothing));
    }
  }

  /** Calls that reached {@link #adopted}, the native side of the held-borrow refusal tests. */
  private static final AtomicLong ADOPTIONS = new AtomicLong();

  /** The native function a held borrow is lent to: an upcall stub, so it can count its calls. */
  @SuppressWarnings("unused") // the upcall target
  private static int adopted(MemorySegment data, long length) {
    ADOPTIONS.incrementAndGet();
    return 0;
  }

  /** A downcall to {@link #adopted} through a real native entry point, built once. */
  private static final class Adopt {
    static final java.lang.invoke.MethodHandle HANDLE;

    static {
      var descriptor =
          java.lang.foreign.FunctionDescriptor.of(
              ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG);
      try {
        var target =
            java.lang.invoke.MethodHandles.lookup()
                .findStatic(
                    TruffleRuntimeTest.class,
                    "adopted",
                    java.lang.invoke.MethodType.methodType(
                        int.class, MemorySegment.class, long.class));
        var linker = java.lang.foreign.Linker.nativeLinker();
        HANDLE =
            linker.downcallHandle(
                linker.upcallStub(target, descriptor, Arena.global()), descriptor);
      } catch (ReflectiveOperationException e) {
        throw new ExceptionInInitializerError(e);
      }
    }
  }

  /**
   * The create call an FFM cell makes for a held borrow: the borrow lends the address and is kept
   * afterwards, and the call passes the segment the coercion gives back, or the address when it
   * gives back none.
   */
  private static int adopt(HeldBytesCoercion held, Object value) throws Throwable {
    Borrow borrow = held.execute(value);
    try {
      MemorySegment segment = held.segment(value);
      // A local: a conditional argument would type the exact invocation as Object.
      MemorySegment data = segment != null ? segment : MemorySegment.ofAddress(borrow.address());
      return (int) Adopt.HANDLE.invokeExact(data, borrow.length());
    } finally {
      borrow.release();
    }
  }

  /**
   * A held borrow of a closed segment is refused by the create call itself, before native code
   * runs, as a call borrow is (#120); its bare address would have reached native code.
   */
  @Test
  void heldBorrowRefusesClosedSegment() throws Throwable {
    var held = new HeldBytesCoercion("adopt", "data", false);
    Arena arena = Arena.ofShared();
    NativeBytes bytes = NativeBytes.of(arena.allocate(8), false);
    long before = ADOPTIONS.get();
    assertEquals(0, adopt(held, bytes));
    assertEquals(before + 1, ADOPTIONS.get());
    arena.close();
    IllegalStateException refused =
        assertThrows(IllegalStateException.class, () -> adopt(held, bytes));
    assertEquals("Already closed", refused.getMessage());
    assertEquals(before + 1, ADOPTIONS.get(), "the native function ran on a closed segment");
  }

  /** A held borrow of a segment confined to another thread is refused by the create call. */
  @Test
  void heldBorrowRefusesForeignThreadConfinedSegment() throws Throwable {
    var held = new HeldBytesCoercion("adopt", "data", false);
    try (Arena arena = Arena.ofConfined()) {
      NativeBytes bytes = NativeBytes.of(arena.allocate(8), false);
      long before = ADOPTIONS.get();
      onFreshThread(() -> {
        RuntimeException refused = assertThrows(RuntimeException.class, () -> adopt(held, bytes));
        assertInstanceOf(WrongThreadException.class, refused);
      });
      assertEquals(before, ADOPTIONS.get(), "the native function ran on another thread's segment");
      // The owner thread still lends it.
      assertEquals(0, adopt(held, bytes));
      assertEquals(before + 1, ADOPTIONS.get());
    }
  }

  /**
   * A kept borrow ends exactly once, after its resource's destroy has returned: on close, from the
   * cleaner, and not again on a second close. A resource that cannot be adopted ends it at once.
   */
  @Test
  void resourcesEndTheBorrowsTheyKeepAfterTheirDestroy() throws Exception {
    var held = new HeldBytesCoercion("adopt", "data", false);
    List<String> events = new ArrayList<>();
    Borrow borrow = held.execute(new HeapBytes(new byte[] {7, 8}, false));
    long address = borrow.address();
    Object copy = ownerOf(borrow);
    NativeResource resource =
        new NativeResource(
            "Adopted",
            0x10,
            a ->
                events.add(
                    "destroy reads "
                        + bytesAt(address, 2).charAt(1)
                        + ", alive "
                        + copyAlive(copy)),
            Thread.currentThread(),
            null,
            null,
            borrow.keep());
    // The call's finally releases every borrow; a kept one is left to its resource.
    borrow.release();
    assertTrue(copyAlive(copy));
    resource.close();
    assertEquals(List.of("destroy reads \b, alive true"), events);
    assertFalse(copyAlive(copy));
    resource.close();
    assertEquals(1, events.size());
    // The cleaner of a shared resource ends it the same way, once.
    Borrow shared = held.execute("text");
    Object sharedCopy = ownerOf(shared);
    NativeResource cleaned =
        new NativeResource(
            "Adopted", 0x20, a -> events.add("cleaned"), null, null, null, shared.keep());
    stateOf(cleaned).run();
    assertFalse(copyAlive(sharedCopy));
    stateOf(cleaned).run();
    cleaned.close();
    assertEquals(List.of("destroy reads \b, alive true", "cleaned"), events);
    // A resource that holds a parent ends its borrow before giving the parent up.
    NativeResource parent = new NativeResource("Layout", 0x30, a -> events.add("parent"), null);
    Borrow child = held.execute(new HeapBytes(new byte[] {1}, false));
    Object childCopy = ownerOf(child);
    NativeResource dependent =
        new NativeResource(
            "Adopted",
            0x40,
            a -> events.add("child"),
            null,
            NativeResource.hold(parent),
            null,
            child.keep());
    assertThrows(NativeCellException.class, parent::close);
    assertTrue(copyAlive(childCopy));
    dependent.close();
    assertFalse(copyAlive(childCopy));
    parent.close();
    assertEquals(List.of("child", "parent"), events.subList(2, 4));
    // In-place native memory is dropped, not freed.
    try (Arena arena = Arena.ofConfined()) {
      NativeBytes bytes = NativeBytes.of(arena.allocate(2), false);
      Borrow lent = held.execute(bytes);
      NativeResource inPlace =
          new NativeResource("Adopted", 0x50, a -> {}, null, null, null, lent.keep());
      assertSame(bytes, ownerOf(lent));
      inPlace.close();
      assertNull(ownerOf(lent));
    }
    // Nothing to adopt: the kept borrows end at once.
    Borrow orphan = held.execute(new HeapBytes(new byte[] {1}, false));
    Object orphanCopy = ownerOf(orphan);
    Borrow kept = orphan.keep();
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeResource("Adopted", 0, a -> {}, null, null, null, kept));
    assertFalse(copyAlive(orphanCopy));
    Borrow undestroyed = held.execute(new HeapBytes(new byte[] {1}, false));
    Object undestroyedCopy = ownerOf(undestroyed);
    Borrow keptToo = undestroyed.keep();
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeResource("Adopted", 0x60, null, null, null, null, keptToo, null));
    assertFalse(copyAlive(undestroyedCopy));
  }

  /** The release action a cleaner would run for {@code resource}. */
  private static Runnable stateOf(NativeResource resource) {
    try {
      var field = NativeResource.class.getDeclaredField("state");
      field.setAccessible(true);
      return (Runnable) field.get(resource);
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }

  /** A raw byte parameter lends what a C string parameter would, without the terminator. */
  @Test
  void rawByteParametersAreNotTerminatedAndAcceptBarePointers() throws Exception {
    assertThrows(
        IllegalArgumentException.class,
        () -> new BytesCoercion("f", "p", false, false, true, true));
    onFreshThread(() -> {
      BytesCoercion raw = new BytesCoercion("f", "data", false, false, false, false);
      BytesCoercion text = new BytesCoercion("f", "text", false, false, false);
      // Sixteen bytes fill one scratch slot exactly; the terminator of a C string needs a
      // second, so the copy after a raw one starts one slot later than after a terminated one.
      byte[] sixteen = new byte[16];
      Borrow first = raw.execute(new HeapBytes(sixteen, false));
      Borrow second = raw.execute(new HeapBytes(sixteen, false));
      assertEquals(16, first.length());
      assertEquals(first.address() + 16, second.address());
      second.release();
      first.release();
      Borrow terminated = text.execute(new HeapBytes(sixteen, false));
      Borrow after = text.execute(new HeapBytes(sixteen, false));
      assertEquals(terminated.address() + 32, after.address());
      after.release();
      terminated.release();
      // A bare pointer has no size, which only a borrow needs.
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment memory = arena.allocate(8);
        assertEquals(memory.address(), raw.execute(NativePointer.of(memory.address())).address());
      }
    });
  }

  /**
   * Text goes straight onto the scratch stack, ASCII or not. Text too long for the stack, and text
   * that does not fit beside outstanding copies, is encoded into an array first, and all of them
   * read back the same bytes.
   */
  @Test
  void textIsPushedDirectlyAndEncodedIntoAnArrayOnlyWhenItDoesNotFit() throws Exception {
    onFreshThread(() -> {
      Borrow ascii = Borrow.ofString("plain", true);
      MemorySegment view = MemorySegment.ofAddress(ascii.address()).reinterpret(6);
      assertEquals("plain", view.getString(0));
      assertEquals(5, ascii.length());
      long base = ascii.address();
      // A buffer parameter gets the same bytes; the terminator after them is simply unread.
      Borrow unterminated = Borrow.ofString("sixteen bytes ok", false);
      assertEquals(16, unterminated.length());
      assertEquals(base + 16, unterminated.address());
      Borrow next = Borrow.ofString("x", true);
      assertEquals(base + 16 + 32, next.address());
      next.release();
      unterminated.release();
      Borrow accented = Borrow.ofString("héllo", true);
      assertEquals(6, accented.length());
      assertEquals(base + 16, accented.address());
      assertEquals(
          "héllo", MemorySegment.ofAddress(accented.address()).reinterpret(7).getString(0));
      accented.release();
      Borrow empty = Borrow.ofString("", true);
      assertEquals(0, empty.length());
      assertEquals(
          0, MemorySegment.ofAddress(empty.address()).reinterpret(1).get(ValueLayout.JAVA_BYTE, 0));
      empty.release();
      // Longer text takes the bulk copy; a late non-ASCII character starts over as UTF-8.
      String longer = "c".repeat(200);
      Borrow bulk = Borrow.ofString(longer, true);
      assertEquals(200, bulk.length());
      assertEquals(longer, MemorySegment.ofAddress(bulk.address()).reinterpret(201).getString(0));
      bulk.release();
      // Words and a tail: nineteen characters are two words and three bytes.
      String words = "0123456789abcdefghi";
      Borrow worded = Borrow.ofString(words, true);
      assertEquals(words, MemorySegment.ofAddress(worded.address()).reinterpret(20).getString(0));
      worded.release();
      for (String late : new String[] {"abcé", "0123456789abcdeŁ", "Łukasz", longer + "é"}) {
        Borrow fallback = Borrow.ofString(late, true);
        assertEquals(late.getBytes(StandardCharsets.UTF_8).length, fallback.length());
        assertEquals(base + 16, fallback.address());
        fallback.release();
      }
      // Too long for the stack: an arena of its own, outside the block.
      String huge = "a".repeat((int) Borrow.Scratch.LARGEST);
      Borrow outside = Borrow.ofString(huge, true);
      assertEquals(huge.length(), outside.length());
      // Where an arena lands is the allocator's business; what matters is that the stack did
      // not move: the next push starts where it would have without the oversize text.
      Borrow beside = Borrow.ofString("p", true);
      assertEquals(base + 16, beside.address());
      beside.release();
      outside.release();
      ascii.release();
      // A stack with no room left: the text still lends, from an arena.
      String large = "b".repeat((int) Borrow.Scratch.LARGEST - 16);
      List<Borrow> held = new ArrayList<>();
      for (int i = 0; i < 6; i++) held.add(Borrow.ofString(large, true));
      for (Borrow borrow : held) {
        assertEquals(large.length(), borrow.length());
        assertEquals(
            'b',
            MemorySegment.ofAddress(borrow.address()).reinterpret(1).get(ValueLayout.JAVA_BYTE, 0));
      }
      for (int i = held.size() - 1; i >= 0; i--) held.get(i).release();
      Borrow again = Borrow.ofString("again", true);
      assertEquals(5, again.length());
      again.release();
    });
  }

  /**
   * A nullable borrow: every spelling of null is an absent buffer, lent as the null address with
   * the length zero a cell derives from it. Anything present keeps a borrow's rules, and a buffer
   * that is present and empty keeps its non-null address.
   */
  @Test
  void nullableBorrowsLendTheNullAddressForNullOnly() {
    for (boolean writable : new boolean[] {false, true}) {
      var buffer = new BytesCoercion("f", "bytes", true, writable, true);
      Object[] absent = {
        null, new ForeignNull(), NativeVoid.INSTANCE, NativePointer.NULL, new ForeignPointer(0)
      };
      // Twice over: the first pass records each kind at this call site, the second reuses it.
      for (int round = 0; round < 2; round++) {
        for (Object value : absent) {
          Borrow borrow = buffer.execute(value);
          assertEquals(0, borrow.address());
          assertEquals(0, borrow.length());
          borrow.release();
        }
      }
      Borrow empty = buffer.execute(NativeBytes.of(0, 0, writable));
      assertNotEquals(0, empty.address());
      assertEquals(0, empty.length());
      empty.release();
      Borrow emptyCopy = buffer.execute(new HeapBytes(new byte[0], writable));
      assertNotEquals(0, emptyCopy.address());
      assertEquals(0, emptyCopy.length());
      emptyCopy.release();
      byte[] array = {1, 2, 3};
      Borrow copy = buffer.execute(new HeapBytes(array, writable));
      assertEquals(3, copy.length());
      assertEquals(
          2, MemorySegment.ofAddress(copy.address()).reinterpret(3).get(ValueLayout.JAVA_BYTE, 1));
      copy.release();
      // A pointer that is not null still has no size to derive, and the diagnostic names null.
      String expected = (writable ? "" : "string, ") + "sized buffer or null";
      assertEquals(
          "f: parameter bytes expects " + expected + ", got NativePointer",
          assertThrows(NativeCellException.class, () -> buffer.execute(NativePointer.of(0x1000)))
              .getMessage());
      assertEquals(
          "f: parameter bytes expects " + expected + ", got Integer 1",
          assertThrows(NativeCellException.class, () -> buffer.execute(1)).getMessage());
    }
  }

  /** The bytes a terminated borrow lends, terminator included, as native code reads them. */
  private static byte[] lent(Borrow borrow) {
    return MemorySegment.ofAddress(borrow.address())
        .reinterpret(borrow.length() + 1)
        .toArray(ValueLayout.JAVA_BYTE);
  }

  /** What {@code String.getBytes} makes of {@code text}, and the terminator. */
  private static byte[] utf8z(String text) {
    byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
    return java.util.Arrays.copyOf(bytes, bytes.length + 1);
  }

  private static String hex(String text) {
    var out = new StringBuilder();
    for (char c : text.toCharArray()) out.append(String.format("%04x ", (int) c));
    return out.toString();
  }

  /** Text that exercises every UTF-8 length, both surrogate halves, and the chunk boundaries. */
  private static List<String> awkwardText() {
    String chunk = "x".repeat(Borrow.Scratch.SHORT_TEXT - 1);
    return List.of(
        "",
        "é",
        "héllo wörld",
        "こんにちは世界",
        // The first and last character of each encoded length.
        "\u007f\u0080߿ࠀ퟿￿",
        "a😀b",
        "􏿿𐀀",
        // Unpaired halves: alone, at either end, reversed, doubled, before a pair.
        "\ud83d",
        "\ude00",
        "\ud83dx",
        "x\ude00",
        "\ude00\ud83d",
        "\ud83d\ud83d",
        "\ud83d😀",
        // One chunk exactly, with and without ASCII; then a second chunk, and several.
        "é".repeat(Borrow.Scratch.SHORT_TEXT),
        "é".repeat(Borrow.Scratch.SHORT_TEXT + 1),
        "x".repeat(Borrow.Scratch.SHORT_TEXT) + "é",
        "€".repeat(200),
        // A pair across the chunk boundary must stay a pair; a high half there that is not
        // followed by a low one is unpaired, whether or not anything follows it.
        chunk + "😀tail",
        chunk + "\ud83dx",
        chunk + "\ud83d",
        chunk + "é" + chunk + "\ud83d",
        chunk + "é" + chunk + "😀");
  }

  /**
   * Text is encoded straight onto the scratch stack exactly as {@code String.getBytes} encodes it:
   * an unpaired surrogate becomes {@code ?}, and a pair is one four-byte character even when a
   * chunk boundary falls between its halves. Only the bytes written are pushed, so the next copy
   * starts right behind them however much was reserved.
   */
  @Test
  void textIsEncodedExactlyAsJavaEncodesIt() throws Exception {
    onFreshThread(() -> {
      Borrow anchor = Borrow.ofString("anchor", true);
      long base = anchor.address();
      anchor.release();
      var samples = new ArrayList<>(awkwardText());
      // Arbitrary UTF-16, weighted towards surrogates and the boundaries between lengths.
      Random random = new Random(103);
      char[] alphabet = {'a', 'z', '\u007f', '\u0080', 'é', '߿', 'ࠀ', '€', '￿'};
      for (int round = 0; round < 2000; round++) {
        char[] text = new char[random.nextInt(150)];
        for (int i = 0; i < text.length; i++) {
          int pick = random.nextInt(16);
          text[i] =
              pick < 9
                  ? alphabet[pick]
                  : pick < 12
                      ? (char) (0xd800 + random.nextInt(0x400))
                      : pick < 15
                          ? (char) (0xdc00 + random.nextInt(0x400))
                          : (char) random.nextInt(0x10000);
        }
        samples.add(new String(text));
      }
      for (String text : samples) {
        byte[] expected = utf8z(text);
        Borrow borrow = Borrow.ofString(text, true);
        assertEquals(expected.length - 1, borrow.length(), () -> hex(text));
        assertArrayEquals(expected, lent(borrow), () -> hex(text));
        assertEquals(base, borrow.address());
        // What a release pops is what was pushed: the next copy starts behind these bytes.
        Borrow next = Borrow.ofString("next", true);
        assertEquals(base + Borrow.Scratch.reservation(expected.length), next.address());
        next.release();
        borrow.release();
        // A buffer parameter lends the same bytes and simply leaves the terminator unread.
        Borrow buffer = Borrow.ofString(text, false);
        assertEquals(expected.length - 1, buffer.length());
        assertArrayEquals(expected, lent(buffer));
        buffer.release();
      }
    });
  }

  /**
   * The encoder reserves its worst case, so text whose worst case does not fit takes the array
   * path, which reserves what the bytes need: too long for any scratch copy, or too long for what
   * is left of the block. Either way the bytes are the same and the stack stays balanced.
   */
  @Test
  void textWhoseWorstCaseDoesNotFitIsEncodedIntoAnArray() throws Exception {
    onFreshThread(() -> {
      int largest = (int) Borrow.Scratch.LARGEST;
      // Three bytes a character would exceed the largest copy; the two it needs do not.
      String wide = "é".repeat(largest / 3 + 1);
      Borrow fits = Borrow.ofString(wide, true);
      assertArrayEquals(utf8z(wide), lent(fits));
      fits.release();
      // The largest text the encoder takes directly: its worst case is the largest copy.
      String widest = "€".repeat((largest - 1) / 3);
      Borrow direct = Borrow.ofString(widest, true);
      assertEquals(largest - 1, direct.length());
      assertArrayEquals(utf8z(widest), lent(direct));
      direct.release();
      // Too long for the stack as bytes, though not as characters: an arena of its own.
      String huge = "é".repeat(largest - 1);
      Borrow outside = Borrow.ofString(huge, true);
      assertArrayEquals(utf8z(huge), lent(outside));
      outside.release();
      // Whichever way each went, the stack is where it was: copies keep landing at its start.
      Borrow one = Borrow.ofString("one", true);
      long start = one.address();
      one.release();
      Borrow two = Borrow.ofString("two", true);
      assertEquals(start, two.address());
      two.release();
    });
    onFreshThread(() -> {
      // A first block with 64 bytes left: thirty accented characters fit as bytes (61 with the
      // terminator) but not as the worst case the encoder would reserve (91).
      int room = 64;
      Borrow filler = Borrow.ofArray(new byte[(int) Borrow.Scratch.INITIAL - room], false, false);
      String text = "é".repeat(30);
      Borrow tight = Borrow.ofString(text, true);
      assertEquals(filler.address() + Borrow.Scratch.INITIAL - room, tight.address());
      assertArrayEquals(utf8z(text), lent(tight));
      // The block is full now: the same text lends from an arena, off the stack.
      Borrow beside = Borrow.ofString(text, true);
      assertArrayEquals(utf8z(text), lent(beside));
      beside.release();
      tight.release();
      // Guest text of one byte per character reserves two bytes each: it fits where the
      // three-byte worst case of a Java string did not.
      Borrow narrow = new Borrow();
      narrow.lendPushed(
          Borrow.Scratch.pushUnits(
              text.getBytes(StandardCharsets.ISO_8859_1), 0, 30, Borrow.LATIN_1));
      assertEquals(tight.address(), narrow.address());
      assertArrayEquals(utf8z(text), lent(narrow));
      narrow.release();
      // Neither form fits once less than its worst case is left, and nothing is pushed then.
      Borrow more = Borrow.ofArray(new byte[16], false, false);
      assertNull(
          Borrow.Scratch.pushUnits(
              text.getBytes(StandardCharsets.ISO_8859_1), 0, 30, Borrow.LATIN_1));
      assertNull(
          Borrow.Scratch.pushUnits(text.getBytes(StandardCharsets.UTF_16LE), 0, 60, Borrow.UTF_16));
      assertNull(Borrow.Scratch.pushUnits(new byte[48], 0, 48, Borrow.LATIN_1));
      Borrow last = Borrow.ofArray(new byte[1], false, false);
      assertEquals(more.address() + 16, last.address());
      last.release();
      more.release();
      filler.release();
    });
  }

  /** Every way a guest string stores its text, as a {@code TruffleString} of that encoding. */
  private static List<AbstractTruffleString> guestStrings() {
    var strings = new ArrayList<AbstractTruffleString>();
    var text = new ArrayList<>(awkwardText());
    text.add("plain ASCII");
    text.add("x".repeat(200));
    for (String sample : text) {
      // Encodings that cannot hold a character replace it; the Java string of the result is
      // what the test compares against, so that is part of what is checked.
      for (Encoding encoding :
          new Encoding[] {
            Encoding.UTF_16, Encoding.UTF_32, Encoding.UTF_8, Encoding.ISO_8859_1,
            Encoding.US_ASCII, Encoding.BYTES, Encoding.UTF_16BE, Encoding.UTF_32BE
          }) strings.add(TruffleString.fromJavaStringUncached(sample, encoding));
      // UTF-16 as it is: unpaired surrogates stay in the string.
      strings.add(TruffleString.fromCharArrayUTF16Uncached(sample.toCharArray()));
      strings.add(
          MutableTruffleString.fromByteArrayUncached(
              sample.getBytes(StandardCharsets.UTF_16LE),
              0,
              sample.length() * 2,
              Encoding.UTF_16,
              true));
    }
    // Text that is broken in its own encoding, or not text at all.
    byte[] raw = {'a', (byte) 0xff, (byte) 0xc3, 'b', (byte) 0xe2, (byte) 0x82, (byte) 0xac};
    for (Encoding encoding :
        new Encoding[] {Encoding.UTF_8, Encoding.US_ASCII, Encoding.BYTES, Encoding.ISO_8859_1}) {
      strings.add(TruffleString.fromByteArrayUncached(raw, encoding));
      strings.add(MutableTruffleString.fromByteArrayUncached(raw, 0, raw.length, encoding, true));
    }
    strings.add(
        TruffleString.fromIntArrayUTF32Uncached(
            new int[] {'a', 0xd83d, 0xde00, 0x110000, 'b', 0x1f600}));
    // Strings that are not one array from its start: a lazy concatenation, and substrings.
    TruffleString left = TruffleString.fromJavaStringUncached("left é ", Encoding.UTF_16);
    TruffleString right = TruffleString.fromJavaStringUncached("right €", Encoding.UTF_16);
    TruffleString joined = left.concatUncached(right, Encoding.UTF_16, true);
    strings.add(joined);
    strings.add(joined.substringByteIndexUncached(2, 20, Encoding.UTF_16, true));
    strings.add(left.substringByteIndexUncached(2, 6, Encoding.UTF_16, true));
    TruffleString ascii = TruffleString.fromJavaStringUncached("0123456789", Encoding.UTF_16);
    strings.add(ascii.substringByteIndexUncached(6, 8, Encoding.UTF_16, true));
    strings.add(TruffleString.fromLongUncached(-1234567890123L, Encoding.UTF_16, true));
    return strings;
  }

  /**
   * A guest string lends exactly the bytes its Java string would, whatever its encoding and however
   * it stores them, without the Java string being made: valid text, text broken in its own
   * encoding, mutable strings, lazy and offset ones.
   */
  @Test
  void guestStringsLendTheBytesOfTheirJavaStrings() throws Exception {
    onFreshThread(() -> {
      var cString = new BytesCoercion("f", "text", false, false, false);
      var buffer = new BytesCoercion("f", "bytes", false, false, true);
      Borrow anchor = Borrow.ofString("anchor", true);
      long base = anchor.address();
      anchor.release();
      for (AbstractTruffleString string : guestStrings()) {
        String java = string.toJavaStringUncached();
        byte[] expected = utf8z(java);
        for (BytesCoercion site : new BytesCoercion[] {cString, buffer}) {
          Borrow borrow = site.execute(string);
          assertEquals(expected.length - 1, borrow.length(), () -> hex(java));
          assertArrayEquals(expected, lent(borrow), () -> hex(java));
          assertEquals(base, borrow.address());
          assertNull(site.segment(string));
          borrow.release();
        }
      }
      // A mutable string lends what it holds at the call, not what it held before.
      byte[] bytes = "mutable".getBytes(StandardCharsets.UTF_8);
      MutableTruffleString mutable =
          MutableTruffleString.fromByteArrayUncached(bytes, 0, bytes.length, Encoding.UTF_8, false);
      Borrow before = cString.execute(mutable);
      assertArrayEquals(utf8z("mutable"), lent(before));
      before.release();
      mutable.writeByteUncached(0, (byte) 'M', Encoding.UTF_8);
      Borrow after = cString.execute(mutable);
      assertArrayEquals(utf8z("Mutable"), lent(after));
      after.release();
      // Strings are for reading: a writable parameter takes neither kind of guest string.
      var writable = new BytesCoercion("f", "bytes", false, true, true);
      TruffleString guest = TruffleString.fromJavaStringUncached("guest", Encoding.UTF_16);
      assertEquals(
          "f: parameter bytes expects sized buffer, got TruffleString",
          assertThrows(NativeCellException.class, () -> writable.execute(guest)).getMessage());
    });
  }

  /**
   * A fact up to a scratch copy's 16 bytes keeps the zero-copy text paths: guest strings and Java
   * strings are pushed onto the scratch stack, at the address a parameter without the fact gets.
   */
  @Test
  void alignedCoercionsKeepTheScratchTextPaths() throws Exception {
    onFreshThread(() -> {
      var aligned = new AlignedBytesCoercion("f", "text", false, false, false, true, 8);
      Borrow anchor = Borrow.ofString("anchor", true);
      long base = anchor.address();
      anchor.release();
      for (AbstractTruffleString string : guestStrings()) {
        byte[] expected = utf8z(string.toJavaStringUncached());
        Borrow borrow = aligned.execute(string);
        assertArrayEquals(expected, lent(borrow));
        assertEquals(base, borrow.address());
        borrow.release();
      }
      Borrow text = aligned.execute("plain text");
      assertEquals(base, text.address());
      assertEquals("plain text", cString(text.address()));
      text.release();
      // Text too long for the stack lends through a copy, still aligned.
      String longText = "x".repeat(20_000);
      Borrow copied =
          aligned.execute(TruffleString.fromJavaStringUncached(longText, Encoding.UTF_16));
      assertEquals(20_000, copied.length());
      assertEquals(0, copied.address() % 16);
      copied.release();
    });
  }

  /** Guest text too long for the scratch stack lends through its Java string, as before. */
  @Test
  void guestStringsTooLongForTheStackLendFromAnArena() throws Exception {
    onFreshThread(() -> {
      var cString = new BytesCoercion("f", "text", false, false, false);
      int largest = (int) Borrow.Scratch.LARGEST;
      // One more unit than each kind of text may have: ASCII, other Latin-1, UTF-16.
      for (String java :
          new String[] {
            "a".repeat(largest), "é".repeat(largest / 2), "€".repeat(largest / 3 + 1)
          }) {
        Borrow outside =
            cString.execute(TruffleString.fromJavaStringUncached(java, Encoding.UTF_16));
        assertArrayEquals(utf8z(java), lent(outside));
        // The text is off the stack: a copy made meanwhile starts where one does once the
        // text is released.
        Borrow beside = Borrow.ofString("beside", true);
        long start = beside.address();
        beside.release();
        outside.release();
        Borrow after = Borrow.ofString("after", true);
        assertEquals(start, after.address());
        after.release();
      }
      // The longest of each form that still goes onto the stack, where the next copy lands
      // once it is released.
      for (String java :
          new String[] {
            "a".repeat(largest - 1), "é".repeat((largest - 1) / 2), "€".repeat((largest - 1) / 3)
          }) {
        Borrow inside =
            cString.execute(TruffleString.fromJavaStringUncached(java, Encoding.UTF_16));
        assertArrayEquals(utf8z(java), lent(inside));
        long start = inside.address();
        inside.release();
        Borrow next = Borrow.ofString("next", true);
        assertEquals(start, next.address());
        next.release();
      }
    });
  }

  /**
   * A guest string backed by native memory is read through the same API: its bytes are copied to
   * the Java heap first, compacted when the native string stores two bytes for each Latin-1
   * character. Creating such a string needs a context with native access; lending it does not.
   */
  @Test
  void nativeGuestStringsLendTheirBytes() throws Exception {
    onFreshThread(() -> {
      var cString = new BytesCoercion("f", "text", false, false, false);
      try (Arena arena = Arena.ofConfined();
          Context context =
              Context.newBuilder()
                  .allowNativeAccess(true)
                  .option("engine.WarnInterpreterOnly", "false")
                  .build()) {
        var strings = new ArrayList<AbstractTruffleString>();
        context.enter();
        try {
          for (String java : new String[] {"native", "nativé", "nativ€", "nativ\ud83d"}) {
            for (Encoding encoding : new Encoding[] {Encoding.UTF_16, Encoding.UTF_8}) {
              byte[] bytes =
                  java.getBytes(
                      encoding == Encoding.UTF_16
                          ? StandardCharsets.UTF_16LE
                          : StandardCharsets.UTF_8);
              MemorySegment memory = arena.allocate(bytes.length);
              MemorySegment.copy(bytes, 0, memory, ValueLayout.JAVA_BYTE, 0, bytes.length);
              NativePointer pointer = NativePointer.of(memory.address());
              strings.add(
                  TruffleString.fromNativePointerUncached(
                      pointer, 0, bytes.length, encoding, false));
              strings.add(
                  MutableTruffleString.fromNativePointerUncached(
                      pointer, 0, bytes.length, encoding, false));
            }
          }
        } finally {
          context.leave();
        }
        for (AbstractTruffleString string : strings) {
          assertTrue(string.isNative());
          String java = string.toJavaStringUncached();
          Borrow borrow = cString.execute(string);
          assertArrayEquals(utf8z(java), lent(borrow), () -> hex(java));
          borrow.release();
        }
      }
    });
  }

  /**
   * A coercion that lent native memory in place gives back the segment it came from when its scope
   * has something to check, so an FFM cell can pass that scope to its downcall: never for the
   * global scope, an empty buffer, or anything else a borrow lends, and the borrow itself never
   * holds one. A call site gives back nothing until it has seen such a segment, and checks every
   * value from then on.
   */
  @Test
  void coercionsGiveBackTheSegmentsWhoseScopeACallMustCheck() throws Exception {
    onFreshThread(() -> {
      var buffer = new BytesCoercion("f", "bytes", false, false, true);
      var cString = new BytesCoercion("f", "text", true, false, false);
      try (Arena confined = Arena.ofConfined();
          Arena shared = Arena.ofShared()) {
        NativeBytes global = NativeBytes.of(Arena.global().allocate(8), false);
        NativeBytes raw = NativeBytes.of(shared.allocate(8).address(), 8, false);
        NativeBytes owned = NativeBytes.of(shared.allocate(8), false);
        MemorySegment segment = confined.allocate(8);
        NativeBytes bytes = NativeBytes.of(segment, false);
        for (BytesCoercion site : new BytesCoercion[] {buffer, cString}) {
          // Before the site has lent native memory it has nothing to give back.
          assertNull(site.segment(bytes));
          assertNull(site.scoped(bytes));
          // Global memory, and a view made from an address (whose caller vouches for it), have no
          // scope to check.
          site.execute(global).release();
          assertNull(site.segment(global));
          site.execute(raw).release();
          assertNull(site.segment(raw));
          assertNull(site.scoped(raw));
          // The first segment with a scope flips the site; global memory still has none.
          Borrow lent = site.execute(owned);
          assertSame(owned.segment(), site.segment(owned));
          lent.release();
          lent = site.execute(bytes);
          assertSame(segment, site.segment(bytes));
          assertEquals(segment.address(), lent.address());
          assertEquals(8, lent.length());
          lent.release();
          site.execute(global).release();
          assertNull(site.segment(global));
          // A buffer with a segment to pass is the call's argument itself, with no borrow.
          assertSame(owned, site.scoped(owned));
          assertSame(bytes, site.scoped(bytes));
          assertNull(site.scoped(global));
        }
        // The empty buffer lends the dummy address, which no scope governs.
        NativeBytes none = NativeBytes.of(confined.allocate(0), false);
        assertEquals(0, buffer.execute(none).length());
        assertNull(buffer.segment(none));
        // A bare pointer, a copy and null have no segment.
        NativePointer pointer = NativePointer.of(segment.address());
        cString.execute(pointer).release();
        assertNull(cString.segment(pointer));
        cString.execute(NativePointer.NULL).release();
        assertNull(cString.segment(NativePointer.NULL));
        assertNull(cString.segment(null));
        HeapBytes heap = new HeapBytes(new byte[] {1, 2}, false);
        buffer.execute(heap).release();
        assertNull(buffer.segment(heap));
        buffer.execute("text").release();
        assertNull(buffer.segment("text"));
        for (Object other : new Object[] {none, pointer, NativePointer.NULL, heap, "text"})
          assertNull(buffer.scoped(other));
        assertNull(cString.scoped(null));
        // A read-only buffer is refused where the native side writes, as its borrow is.
        var written = new BytesCoercion("f", "out", false, true, true);
        NativeBytes writable = NativeBytes.of(confined.allocate(8), true);
        written.execute(writable).release();
        assertSame(writable, written.scoped(writable));
        NativeCellException borrowed =
            assertThrows(NativeCellException.class, () -> written.execute(bytes));
        NativeCellException unborrowed =
            assertThrows(NativeCellException.class, () -> written.scoped(bytes));
        assertEquals(borrowed.getMessage(), unborrowed.getMessage());
      }
    });
  }

  /** A mapped file's segment has its arena's scope, which a call must check like any other. */
  @Test
  void mappedSegmentsHaveAScopeToCheck() throws Exception {
    java.nio.file.Path file = java.nio.file.Files.createTempFile("myna-mapped", ".bin");
    try (var channel =
            java.nio.channels.FileChannel.open(
                file,
                java.nio.file.StandardOpenOption.READ,
                java.nio.file.StandardOpenOption.WRITE);
        Arena arena = Arena.ofConfined()) {
      channel.write(java.nio.ByteBuffer.wrap(new byte[] {1, 2, 3, 4}));
      MemorySegment mapped =
          channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, 0, 4, arena);
      var site = new BytesCoercion("f", "bytes", false, false, true);
      NativeBytes bytes = NativeBytes.of(mapped, false);
      Borrow lent = site.execute(bytes);
      assertEquals(mapped.address(), lent.address());
      assertSame(mapped, site.segment(bytes));
      lent.release();
    } finally {
      java.nio.file.Files.delete(file);
    }
  }

  /** One call site lends every kind of value in turn and keeps lending each correctly. */
  @Test
  void bytesCoercionProfilesTheKindsItHasSeen() {
    BytesCoercion site = new BytesCoercion("f", "bytes", true, false, true);
    MemorySegment memory = Arena.global().allocate(4);
    Object[] values = {
      NativeBytes.of(memory, false),
      new HeapBytes(new byte[] {1, 2}, false),
      "abc",
      new ForeignNull(),
      TruffleString.fromJavaStringUncached("guést", Encoding.UTF_16)
    };
    long[] lengths = {4, 2, 3, 0, 6};
    for (int round = 0; round < 3; round++) {
      for (int i = 0; i < values.length; i++) {
        Borrow borrow = site.execute(values[i]);
        assertEquals(lengths[i], borrow.length());
        assertEquals(i == 3, borrow.address() == 0);
        if (i == 0) assertEquals(memory.address(), borrow.address());
        borrow.release();
      }
    }
    // A C string parameter terminates what it copies, whether a heap buffer or an interop string.
    BytesCoercion text = new BytesCoercion("f", "text", false, false, false);
    for (Object value :
        new Object[] {new HeapBytes(new byte[] {7, 8}, false), new ForeignString()}) {
      Borrow borrow = text.execute(value);
      MemorySegment view =
          MemorySegment.ofAddress(borrow.address()).reinterpret(borrow.length() + 1);
      assertEquals(0, view.get(ValueLayout.JAVA_BYTE, borrow.length()));
      borrow.release();
    }
  }

  interface ThreadBody {
    void run() throws Exception;
  }

  /**
   * Runs on a thread of its own, so the thread's scratch stack starts empty and at its first size.
   */
  private static void onFreshThread(ThreadBody body) throws Exception {
    var failure = new AtomicReference<Throwable>();
    Thread thread =
        new Thread(() -> {
          try {
            body.run();
          } catch (Throwable e) {
            failure.set(e);
          }
        });
    thread.start();
    thread.join();
    Throwable thrown = failure.get();
    if (thrown instanceof Exception e) throw e;
    if (thrown instanceof Error e) throw e;
    if (thrown != null) throw new AssertionError("worker thread failed", thrown);
  }

  /**
   * Two C strings, coerced and released exactly as a generated cell does: each borrow opens its own
   * try, so a failure releases the earlier ones, and release runs in reverse order. The call
   * concatenates both strings as native code would read them, through their NUL terminators, and
   * may first run a nested call, as native code calling back into guest code would.
   */
  static final class PairCell extends NativeCell {
    @Node.Child private BytesCoercion coerce_first;
    @Node.Child private BytesCoercion coerce_second;
    final List<Long> addresses = java.util.Collections.synchronizedList(new ArrayList<>());
    Runnable callback = () -> {};

    PairCell() {
      super("pair", 2);
      coerce_first = new BytesCoercion("pair", "first", false, false, false);
      coerce_second = new BytesCoercion("pair", "second", false, false, false);
    }

    @Override
    public Object execute(Object[] arguments) {
      checkArity(arguments);
      Borrow borrow_first = coerce_first.execute(arguments[0]);
      try {
        Borrow borrow_second = coerce_second.execute(arguments[1]);
        try {
          addresses.add(borrow_first.address());
          addresses.add(borrow_second.address());
          callback.run();
          return cString(borrow_first.address()) + cString(borrow_second.address());
        } finally {
          borrow_second.release();
        }
      } finally {
        borrow_first.release();
      }
    }
  }

  /** Reads a C string up to its terminator, as native code would. */
  private static String cString(long address) {
    return MemorySegment.ofAddress(address).reinterpret(Long.MAX_VALUE).getString(0);
  }

  /**
   * Every copy a borrow lends starts on a 16-byte boundary: scratch, arena and held copies, text
   * and units pushes, whatever was pushed before (#120).
   */
  @Test
  void lentCopiesAreSixteenByteAligned() throws Exception {
    onFreshThread(() -> {
      int[] lengths = {0, 1, 3, 255, 256, 4097, 20_000};
      for (boolean odd : new boolean[] {false, true}) {
        Borrow first = odd ? Borrow.ofString("odd", true) : null;
        for (int length : lengths) {
          byte[] bytes = new byte[length];
          for (boolean terminated : new boolean[] {false, true}) {
            Borrow call = Borrow.ofArray(bytes, true, terminated);
            assertEquals(0, call.address() % 16, "call copy of " + length);
            call.release();
          }
          Borrow text = Borrow.ofString("x".repeat(length), true);
          assertEquals(0, text.address() % 16, "text of " + length);
          text.release();
          Borrow wide = Borrow.ofString("\u00e9".repeat(length), true);
          assertEquals(0, wide.address() % 16, "non-ASCII text of " + length);
          wide.release();
          var held = new HeldBytesCoercion("f", "data", false);
          Borrow kept = held.execute(new HeapBytes(bytes, false));
          assertEquals(0, kept.address() % 16, "held copy of " + length);
          kept.release();
          Borrow heldText = held.execute("y".repeat(length + 1));
          assertEquals(0, heldText.address() % 16, "held text of " + length);
          heldText.release();
        }
        if (first != null) first.release();
      }
    });
  }

  /**
   * The coercion for a parameter with an align fact takes every kind of value as {@link
   * BytesCoercion} does, and hands back the segments of native memory it lent in place.
   */
  @Test
  void alignedCoercionsLendEveryKindOfValueAndGiveBackSegments() throws Exception {
    // Up to 16 the coercion is BytesCoercion with checks; above it, one that copies into arenas.
    for (long align : new long[] {4, 16, 64}) lendEveryKind(align);
  }

  /** What every align coercion offers, whichever class takes the fact. */
  private record Lender(
      Coercion coercion,
      java.util.function.Function<Object, Borrow> lend,
      java.util.function.Function<Object, MemorySegment> segment,
      java.util.function.Function<Object, NativeBytes> scoped) {
    Borrow execute(Object value) {
      return lend.apply(value);
    }

    MemorySegment segment(Object value) {
      return segment.apply(value);
    }

    NativeBytes scoped(Object value) {
      return scoped.apply(value);
    }
  }

  private static Lender lender(
      boolean nullable, boolean writable, boolean buffer, boolean terminated, long align) {
    if (align > 16) {
      var c = new OverAlignedBytesCoercion("f", "p", nullable, writable, buffer, terminated, align);
      return new Lender(c, c::execute, c::segment, c::scoped);
    }
    var c = new AlignedBytesCoercion("f", "p", nullable, writable, buffer, terminated, align);
    return new Lender(c, c::execute, c::segment, c::scoped);
  }

  private static void lendEveryKind(long align) throws Exception {
    try (Arena confined = Arena.ofConfined()) {
      MemorySegment mine = confined.allocate(256, 64);
      var cString = lender(true, false, false, true, align);
      var sized = lender(false, true, true, false, align);
      // Native memory: its segment is the scope to check, once; global memory has none.
      NativeBytes inPlace = NativeBytes.of(mine.asSlice(64, 8), true);
      assertNull(sized.segment(inPlace));
      sized.execute(inPlace).release();
      assertSame(inPlace.segment(), sized.segment(inPlace));
      assertSame(inPlace, sized.scoped(inPlace));
      assertNull(sized.segment("text"));
      NativeBytes global = NativeBytes.of(Arena.global().allocate(8, 64), false);
      var reader = lender(false, false, true, false, align);
      reader.execute(global).release();
      assertNull(reader.segment(global));
      reader.execute(inPlace).release();
      assertSame(inPlace.segment(), reader.segment(inPlace));
      assertNull(reader.segment(global));
      assertThrows(
          NativeCellException.class,
          () -> sized.execute(NativeBytes.of(mine.asSlice(64, 8).asReadOnly(), true)));
      assertThrows(
          NativeCellException.class,
          () -> sized.scoped(NativeBytes.of(mine.asSlice(64, 8).asReadOnly(), false)));
      assertEquals(NativeBytes.of(0, 0, false).size(), 0);
      Borrow empty = reader.execute(NativeBytes.of(0, 0, false));
      assertNotEquals(0, empty.address());
      assertEquals(0, empty.address() % align);
      // Pointers: null where allowed, the address when aligned, a mismatch for a sized buffer.
      assertEquals(0, cString.execute(null).address());
      assertEquals(0, cString.execute(new ForeignNull()).address());
      assertEquals(0, cString.execute(NativePointer.NULL).address());
      assertEquals(mine.address(), cString.execute(new ForeignPointer(mine.address())).address());
      assertThrows(NativeCellException.class, () -> reader.execute(null));
      assertThrows(
          NativeCellException.class, () -> reader.execute(NativePointer.of(mine.address())));
      assertThrows(
          NativeCellException.class, () -> cString.execute(new ForeignPointer(mine.address() + 2)));
      assertThrows(NativeCellException.class, () -> cString.execute(new ForeignBoolean()));
      var lyingPointer = lender(false, false, false, true, align);
      var liar = new LyingPointer();
      inject(
          lyingPointer.coercion(),
          new InteropLibrary() {
            @Override
            public boolean accepts(Object receiver) {
              return receiver == liar;
            }

            @Override
            public boolean isPointer(Object receiver) {
              return true;
            }

            @Override
            public long asPointer(Object receiver) throws UnsupportedMessageException {
              throw UnsupportedMessageException.create();
            }
          });
      assertThrows(Error.class, () -> lyingPointer.execute(liar));
      var owner = new NativeResource("Ticket", 0x6000L, address -> {}, null);
      assertThrows(NativeCellException.class, () -> cString.execute(owner));
      owner.close();
      // A writable heap array is lent at the alignment, and written back.
      var writer = lender(false, true, true, false, align);
      byte[] array = {1, 2, 3};
      Borrow lent = writer.execute(new HeapBytes(array, true));
      assertEquals(0, lent.address() % align);
      MemorySegment.ofAddress(lent.address())
          .reinterpret(3)
          .set(ValueLayout.JAVA_BYTE, 1, (byte) 7);
      lent.release();
      assertArrayEquals(new byte[] {1, 7, 3}, array);
      for (Object value :
          new Object[] {
            new HeapBytes(array, false),
            "text",
            new ForeignBuffer(new byte[2], false),
            new ForeignString()
          }) {
        Borrow copy = cString.execute(value);
        assertEquals(0, copy.address() % align);
        copy.release();
      }
      // A guest buffer that lies about its size is a guest error, as for BytesCoercion.
      var lie = new ShrinkingBuffer(-1);
      var lying = lender(false, false, true, false, align);
      inject(lying.coercion(), direct(lie));
      assertThrows(NativeCellException.class, () -> lying.execute(lie));
      // A buffer that claims elements it cannot size is a guest error too, not the internal
      // Error the blanket pointer probe catch once made it. Dispatches straight through a
      // direct interop library, as the ShrinkingBuffer case above does, since throwing from
      // getBufferSize is a valid contract signal no assertion wrapper rejects.
      var sizeless = new SizelessBuffer();
      var sizelessLender = lender(false, false, true, false, align);
      inject(sizelessLender.coercion(), direct(sizeless));
      var without = assertThrows(NativeCellException.class, () -> sizelessLender.execute(sizeless));
      assertTrue(without.getMessage().contains("SizelessBuffer"), without.getMessage());
      assertInstanceOf(UnsupportedMessageException.class, without.getCause());
      // A terminated C string through every path that copies it.
      Borrow terminated = cString.execute("abc");
      assertEquals("abc", cString(terminated.address()));
      terminated.release();
    }
  }

  /** The two align coercions split at a scratch copy's 16 bytes, and want a power of two. */
  @Test
  void alignCoercionsTakeTheirOwnRanges() {
    for (long bad : new long[] {0, 1, 3, 17, 32})
      assertThrows(
          IllegalArgumentException.class,
          () -> new AlignedBytesCoercion("f", "d", false, false, false, true, bad));
    new AlignedBytesCoercion("f", "d", false, false, false, true, 2);
    new AlignedBytesCoercion("f", "d", false, false, false, true, 16);
    for (long bad : new long[] {0, 8, 16, 48})
      assertThrows(
          IllegalArgumentException.class,
          () -> new OverAlignedBytesCoercion("f", "d", false, false, false, true, bad));
    new OverAlignedBytesCoercion("f", "d", false, false, false, true, 32);
    assertThrows(
        IllegalArgumentException.class,
        () -> new AlignedBytesCoercion("f", "d", false, false, true, true, 4));
    assertThrows(
        IllegalArgumentException.class,
        () -> new OverAlignedBytesCoercion("f", "d", false, false, true, true, 64));
    assertEquals(16, Borrow.Scratch.roundUp(9, 16));
    assertEquals(16, Borrow.Scratch.roundUp(16, 16));
    assertEquals(64, Borrow.Scratch.roundUp(1, 64));
  }

  /**
   * A misaligned writable slice is lent as a copy and written back after the call. Guest code can
   * close the slice's arena while the call runs, from another thread or from a callback on this
   * one; the write-back then fails with a {@link NativeCellException} and writes nothing. The
   * slice's scope is an arena of its own over memory that stays allocated, so the test can see that
   * nothing reached it after the scope closed.
   */
  @Test
  void writeBackOfMisalignedCopyFailsOnceItsArenaIsClosed() throws Exception {
    onFreshThread(() -> {
      try (Arena backing = Arena.ofConfined()) {
        MemorySegment memory = backing.allocate(64, 64);
        var aligned = new AlignedBytesCoercion("f", "data", false, true, true, false, 8);
        var wide = new OverAlignedBytesCoercion("f", "data", false, true, true, false, 64);
        for (boolean otherThread : new boolean[] {true, false}) {
          for (Coercion coercion : new Coercion[] {aligned, wide}) {
            memory.fill((byte) 0);
            Arena guest = otherThread ? Arena.ofShared() : Arena.ofConfined();
            NativeBytes target =
                NativeBytes.of(memory.reinterpret(64, guest, null).asSlice(3, 8), true);
            Borrow out = coercion == aligned ? aligned.execute(target) : wide.execute(target);
            assertNotEquals(target.address(), out.address(), "the slice is copied");
            // The call writes its copy, and the guest closes the slice's arena meanwhile.
            MemorySegment.ofAddress(out.address()).reinterpret(8).fill((byte) 99);
            if (otherThread) {
              var closing = new java.util.concurrent.CountDownLatch(1);
              Thread closer =
                  new Thread(() -> {
                    guest.close();
                    closing.countDown();
                  });
              closer.start();
              closing.await();
              closer.join();
            } else {
              guest.close();
            }
            var failure = assertThrows(NativeCellException.class, out::release);
            assertTrue(
                failure.getMessage().contains("closed before write-back"), failure.getMessage());
            assertInstanceOf(IllegalStateException.class, failure.getCause());
            for (int i = 0; i < 64; i++)
              assertEquals(0, memory.get(ValueLayout.JAVA_BYTE, i), "byte " + i + " written");
            // The borrow is released all the same: a second release does nothing.
            out.release();
          }
        }
        // While the arena is open, the copy is written back as before.
        try (Arena guest = Arena.ofShared()) {
          memory.fill((byte) 0);
          NativeBytes target =
              NativeBytes.of(memory.reinterpret(64, guest, null).asSlice(3, 8), true);
          Borrow out = wide.execute(target);
          MemorySegment.ofAddress(out.address()).reinterpret(8).fill((byte) 7);
          out.release();
          assertEquals(7, memory.get(ValueLayout.JAVA_BYTE, 3));
          assertEquals(7, memory.get(ValueLayout.JAVA_BYTE, 10));
          assertEquals(0, memory.get(ValueLayout.JAVA_BYTE, 11));
        }
      }
    });
  }

  /**
   * Native memory confined to another thread is copied in through its segment, which refuses this
   * thread: a {@link NativeCellException} with the runtime's exception as its cause, as at
   * write-back, never a raw {@link WrongThreadException}.
   */
  @Test
  void copyInOfMisalignedMemoryOfAnotherThreadIsACellError() throws Exception {
    try (Arena owner = Arena.ofConfined()) {
      NativeBytes slice = NativeBytes.of(owner.allocate(64, 64).asSlice(3, 8), true);
      onFreshThread(() -> {
        for (Coercion coercion :
            new Coercion[] {
              new AlignedBytesCoercion("f", "data", false, true, true, false, 8),
              new OverAlignedBytesCoercion("f", "data", false, true, true, false, 64),
              new HeldBytesCoercion("f", "data", false, 8)
            }) {
          var failure =
              assertThrows(
                  NativeCellException.class,
                  () -> {
                    if (coercion instanceof AlignedBytesCoercion a) a.execute(slice);
                    else if (coercion instanceof OverAlignedBytesCoercion o) o.execute(slice);
                    else ((HeldBytesCoercion) coercion).execute(slice);
                  });
          assertTrue(
              failure.getMessage().contains("confined to another thread at copy-in"),
              failure.getMessage());
          assertInstanceOf(WrongThreadException.class, failure.getCause());
        }
      });
    }
  }

  /**
   * The shared empty dummy is page aligned. Under a fact above a page (16 KiB, 64 KiB, 2 MiB) an
   * empty buffer is lent the dangling address of the fact itself for a length-delimited parameter
   * (terminated=false): aligned, non-null, nothing allocated or copied — its callee honors length 0
   * and never dereferences. A NUL-terminated parameter is lent a real dummy instead; see {@link
   * #emptyCStringBufferUnderAnOverPageFactIsLentARealZeroedDummy}. A non-empty buffer at that
   * alignment is still lent in place.
   */
  @Test
  void emptyBufferUnderAFactAboveAPageIsLentADanglingAlignedAddress() throws Exception {
    onFreshThread(() -> {
      try (Arena arena = Arena.ofConfined()) {
        NativeBytes empty = NativeBytes.of(arena.allocate(0, 1), true);
        for (long align : new long[] {8192, 16384, 65536, 1L << 21}) {
          for (boolean writable : new boolean[] {false, true}) {
            var c = new OverAlignedBytesCoercion("f", "data", false, writable, true, false, align);
            Borrow lent = c.execute(empty);
            assertEquals(align, lent.address(), "the dangling address of align " + align);
            assertEquals(0, lent.length());
            assertNull(c.segment(empty), "no guest segment for an empty buffer");
            lent.release();
          }
        }
        // Up to a page the shared dummy serves.
        Borrow page =
            new OverAlignedBytesCoercion("f", "data", false, true, true, false, 4096)
                .execute(empty);
        assertEquals(Borrow.emptyAddress(), page.address());
        page.release();
        // A non-empty buffer at the fact's alignment is lent in place, its address unchanged.
        MemorySegment aligned = arena.allocate(32, 16384);
        NativeBytes bytes = NativeBytes.of(aligned, true);
        var c = new OverAlignedBytesCoercion("f", "data", false, true, true, false, 16384);
        Borrow inPlace = c.execute(bytes);
        assertEquals(aligned.address(), inPlace.address());
        assertEquals(32, inPlace.length());
        inPlace.release();
      }
    });
  }

  /**
   * A NUL-terminated (C string) parameter under a fact above a page is lent a real, zeroed,
   * dereferenceable dummy at the fact's alignment for an empty buffer — not the dangling address of
   * the fact itself, which a callee that scans for the terminator would dereference and crash on. A
   * length-delimited parameter (terminated=false) keeps the dangling address; a parameter under a
   * fact up to a page keeps the shared page dummy.
   */
  @Test
  void emptyCStringBufferUnderAnOverPageFactIsLentARealZeroedDummy() throws Exception {
    onFreshThread(() -> {
      try (Arena arena = Arena.ofConfined()) {
        NativeBytes empty = NativeBytes.of(arena.allocate(0, 1), true);
        for (long align : new long[] {8192, 16384, 65536}) {
          for (boolean writable : new boolean[] {false, true}) {
            var c = new OverAlignedBytesCoercion("f", "data", false, writable, false, true, align);
            Borrow lent = c.execute(empty);
            assertNotEquals(
                0, lent.address(), "non-null for align " + align + " writable " + writable);
            assertNotEquals(align, lent.address(), "not the dangling address for align " + align);
            assertEquals(0, lent.address() % align, "aligned to " + align);
            assertEquals(
                Borrow.emptyAddress(align), lent.address(), "the shared dummy for align " + align);
            assertEquals(0, lent.length(), "length zero for align " + align);
            // The callee scans for the terminator: a real zeroed dummy reads the empty string.
            assertEquals("", cString(lent.address()), "an empty C string for align " + align);
            assertNull(c.segment(empty), "no guest segment for an empty buffer");
            // The dummy is shared: a second call lends the same address, no fresh allocation.
            Borrow again = c.execute(empty);
            assertEquals(lent.address(), again.address(), "the same dummy on a second call");
            again.release();
            lent.release();
          }
          // A length-delimited parameter keeps the dangling address: its callee honors length 0.
          var sized = new OverAlignedBytesCoercion("f", "data", false, false, true, false, align);
          Borrow dangling = sized.execute(empty);
          assertEquals(align, dangling.address(), "the dangling address for align " + align);
          assertEquals(0, dangling.length());
          assertNull(sized.segment(empty));
          dangling.release();
        }
        // Up to a page the shared page-aligned dummy serves a terminated parameter too.
        Borrow page =
            new OverAlignedBytesCoercion("f", "data", false, false, false, true, 4096)
                .execute(empty);
        assertEquals(Borrow.emptyAddress(), page.address());
        assertEquals("", cString(page.address()));
        page.release();
      }
    });
  }

  /**
   * An {@code align} fact is a requirement on the address native code receives: copies honor it
   * beyond the default 16, and memory that is lent in place at a lesser alignment is copied.
   */
  @Test
  void alignFactForcesCopyOfMisalignedSegment() throws Exception {
    onFreshThread(() -> {
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment base = arena.allocate(64, 64);
        for (int i = 0; i < 64; i++) base.set(ValueLayout.JAVA_BYTE, i, (byte) i);
        var aligned = new AlignedBytesCoercion("f", "data", false, false, true, false, 8);
        // Aligned memory is still lent in place.
        Borrow inPlace = aligned.execute(NativeBytes.of(base.asSlice(8, 16), false));
        assertEquals(base.address() + 8, inPlace.address());
        inPlace.release();
        // A misaligned slice is copied: aligned, equal, and no segment is passed in its place.
        NativeBytes slice = NativeBytes.of(base.asSlice(1, 16), false);
        Borrow copy = aligned.execute(slice);
        assertEquals(0, copy.address() % 8);
        assertNotEquals(slice.address(), copy.address());
        assertEquals(16, copy.length());
        assertEquals(bytesAt(slice.address(), 16), bytesAt(copy.address(), 16));
        assertNull(aligned.segment(slice));
        assertNull(aligned.scoped(slice));
        copy.release();
        // A writable misaligned slice is written back.
        var writable = new AlignedBytesCoercion("f", "data", false, true, true, false, 8);
        NativeBytes target = NativeBytes.of(base.asSlice(3, 8), true);
        Borrow out = writable.execute(target);
        assertEquals(0, out.address() % 8);
        MemorySegment.ofAddress(out.address())
            .reinterpret(8)
            .set(ValueLayout.JAVA_BYTE, 0, (byte) 99);
        out.release();
        assertEquals(99, base.get(ValueLayout.JAVA_BYTE, 3));
        // A bare pointer carries no size to copy: a misaligned one is refused.
        var pointer = new AlignedBytesCoercion("f", "data", false, false, false, false, 8);
        assertThrows(
            NativeCellException.class, () -> pointer.execute(NativePointer.of(base.address() + 1)));
        assertEquals(base.address(), pointer.execute(NativePointer.of(base.address())).address());
        // Alignment beyond a copy's default is honored for every kind of value.
        var wide = new OverAlignedBytesCoercion("f", "data", false, false, false, true, 64);
        for (Object value :
            new Object[] {new HeapBytes(new byte[5], false), "text", "\u00e9t\u00e9"}) {
          Borrow lent = wide.execute(value);
          assertEquals(0, lent.address() % 64, String.valueOf(value));
          lent.release();
        }
        for (AbstractTruffleString guest : guestStrings()) {
          Borrow lent = wide.execute(guest);
          assertEquals(0, lent.address() % 64);
          lent.release();
        }
        Borrow interopText = wide.execute(new ForeignString());
        assertEquals(0, interopText.address() % 64);
        interopText.release();
        var narrow = new AlignedBytesCoercion("f", "data", false, false, false, true, 8);
        Borrow interopNarrow = narrow.execute(new ForeignString());
        assertEquals(0, interopNarrow.address() % 8);
        interopNarrow.release();
        Borrow foreign = wide.execute(new ForeignBuffer(new byte[] {1, 2, 3}, false));
        assertEquals(0, foreign.address() % 64);
        foreign.release();
        var wideWritable = new OverAlignedBytesCoercion("f", "data", false, true, true, false, 64);
        assertThrows(
            NativeCellException.class,
            () -> wideWritable.execute(new HeapBytes(new byte[1], false)));
        assertThrows(
            IllegalArgumentException.class,
            () -> new OverAlignedBytesCoercion("f", "d", false, false, false, true, 3));
        assertThrows(
            IllegalArgumentException.class, () -> new HeldBytesCoercion("f", "d", false, -2));
        // Malloc-backed arenas hand out 16-aligned memory whatever is asked, so the request itself
        // is exercised at many sizes: a copy that dropped the alignment would miss 64 by chance
        // only one time in four.
        for (int size = 1; size <= 64; size++) {
          Borrow sized = wide.execute(new HeapBytes(new byte[size], false));
          assertEquals(0, sized.address() % 64, "copy of " + size);
          sized.release();
        }
        var held = new HeldBytesCoercion("f", "data", false, 64);
        Borrow heldText = held.execute("text");
        assertEquals(0, heldText.address() % 64);
        heldText.release();
        Borrow heldGuest = held.execute(guestStrings().get(0));
        assertEquals(0, heldGuest.address() % 64);
        heldGuest.release();
        Borrow heldInterop = held.execute(new ForeignString());
        assertEquals(0, heldInterop.address() % 64);
        heldInterop.release();
        Borrow heldForeign = held.execute(new ForeignBuffer(new byte[] {1, 2, 3}, false));
        assertEquals(0, heldForeign.address() % 64);
        heldForeign.release();
        Borrow kept = held.execute(new HeapBytes(new byte[5], false));
        assertEquals(0, kept.address() % 64);
        kept.release();
        Borrow heldSlice = held.execute(slice);
        assertEquals(0, heldSlice.address() % 64);
        assertEquals(bytesAt(slice.address(), 16), bytesAt(heldSlice.address(), 16));
        assertNull(held.segment(slice));
        heldSlice.release();
      }
    });
  }

  @Test
  void scratchCopiesNestAndReleaseLastInFirstOut() throws Exception {
    onFreshThread(() -> {
      Borrow first = Borrow.ofString("first", true);
      Borrow second = Borrow.ofString("second", true);
      // Bump allocation: the second copy sits on the next 16-byte boundary.
      assertEquals(first.address() + 16, second.address());
      assertEquals("first", cString(first.address()));
      assertEquals("second", cString(second.address()));
      // Out of order fails loudly and changes nothing; in order afterwards still works.
      var misuse = assertThrows(IllegalStateException.class, first::release);
      assertEquals(
          "borrow released out of order: the copy at offset 0 is not the innermost (top 32)",
          misuse.getMessage());
      assertEquals("second", cString(second.address()));
      Borrow third = Borrow.ofString("third", true);
      assertEquals(second.address() + 16, third.address());
      third.release();
      second.release();
      first.release();
      first.release();
      // An empty stack reuses the block from its start; an empty copy still gets an address.
      Borrow empty = Borrow.ofArray(new byte[0], false, false);
      assertEquals(first.address(), empty.address());
      Borrow next = Borrow.ofString("x", true);
      assertEquals(first.address() + 16, next.address());
      next.release();
      empty.release();
      // A borrow cannot be released by another thread, which would race the owner's stack.
      Borrow owned = Borrow.ofString("owned", true);
      var other = new AtomicReference<Throwable>();
      Thread thief =
          new Thread(() -> other.set(assertThrows(RuntimeException.class, owned::release)));
      thief.start();
      thief.join();
      assertTrue(other.get().getMessage().startsWith("borrow released on thread "));
      owned.release();
      assertEquals(first.address(), Borrow.ofString("y", true).address());
    });
  }

  @Test
  void scratchCopiesWriteBackAndTerminateCStrings() throws Exception {
    onFreshThread(() -> {
      // Dirty the block so a missing terminator would read stale bytes.
      byte[] junk = new byte[64];
      java.util.Arrays.fill(junk, (byte) 'Z');
      Borrow dirty = Borrow.ofArray(junk, false, false);
      long base = dirty.address();
      dirty.release();
      Borrow text = Borrow.ofString("abc", true);
      assertEquals(base, text.address());
      assertEquals(3, text.length());
      assertEquals("abc", cString(text.address()));
      text.release();
      var cString = new BytesCoercion("f", "text", false, false, false);
      Borrow foreign = cString.execute(new ForeignBuffer(new byte[] {'h', 'i'}, false));
      assertEquals(base, foreign.address());
      assertEquals("hi", cString(foreign.address()));
      foreign.release();
      // Writable heap bytes and generic buffers are written back from the scratch copy, and only
      // their own length: the terminator never reaches the source.
      byte[] array = {1, 2, 3};
      Borrow outer = Borrow.ofString("outer", true);
      Borrow heap = Borrow.ofArray(array, true, true);
      assertEquals(outer.address() + 16, heap.address());
      MemorySegment view = MemorySegment.ofAddress(heap.address()).reinterpret(4);
      assertEquals(0, view.get(ValueLayout.JAVA_BYTE, 3));
      view.set(ValueLayout.JAVA_BYTE, 0, (byte) 9);
      view.set(ValueLayout.JAVA_BYTE, 3, (byte) 8);
      heap.release();
      assertArrayEquals(new byte[] {9, 2, 3}, array);
      byte[] data = {5, 6, 7};
      var writable = new BytesCoercion("f", "bytes", false, true, true);
      Borrow generic = writable.execute(new ForeignBuffer(data, true));
      assertEquals(outer.address() + 16, generic.address());
      MemorySegment.ofAddress(generic.address())
          .reinterpret(3)
          .set(ValueLayout.JAVA_BYTE, 2, (byte) 4);
      generic.release();
      assertArrayEquals(new byte[] {5, 6, 4}, data);
      assertEquals("outer", cString(outer.address()));
      outer.release();
      // A write-back that fails is a guest error, and still pops the copy.
      var refusing = new BytesCoercion("f", "bytes", false, true, true);
      Borrow refused = refusing.execute(new LateRefusingBuffer());
      assertThrows(NativeCellException.class, refused::release);
      assertEquals(base, Borrow.ofString("after", true).address());
    });
  }

  /** Writable when borrowed, then refuses the write-back: release must still pop its copy. */
  @ExportLibrary(InteropLibrary.class)
  static final class LateRefusingBuffer implements TruffleObject {
    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return true;
    }

    @ExportMessage
    long getBufferSize() {
      return 2;
    }

    @ExportMessage
    byte readBufferByte(long offset) {
      return 0;
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length) {}

    @ExportMessage
    void writeBufferByte(long offset, byte value) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) {
      return 0;
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value) {}

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) {
      return 0;
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value) {}

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) {
      return 0;
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value) {}

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) {
      return 0;
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value) {}

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) {
      return 0;
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value) {}
  }

  @Test
  void blockGrowthStopsAtTheLimitAndIsNotReallocatedThere() throws Exception {
    onFreshThread(() -> {
      int copy = (int) Borrow.Scratch.LARGEST - 16; // a terminated copy reserves LARGEST bytes
      long limit = Borrow.Scratch.LIMIT;
      // Nest one more copy each round: every overflow raises the mark by one copy, and the next
      // empty-stack acquisition grows the block to it, up to the limit (four copies).
      long base = 0;
      for (int depth = 1; depth <= 5; depth++) {
        List<Borrow> held = new ArrayList<>();
        for (int i = 0; i < depth; i++) held.add(Borrow.ofArray(new byte[copy], false, true));
        base = held.get(0).address();
        for (int i = held.size() - 1; i >= 0; i--) held.get(i).release();
      }
      // The fifth copy wanted more than the limit, but the block stays at the limit: four fit.
      List<Borrow> fit = new ArrayList<>();
      for (int i = 0; i < 4; i++) {
        Borrow next = Borrow.ofArray(new byte[copy], false, true);
        assertEquals(base + i * Borrow.Scratch.LARGEST, next.address());
        fit.add(next);
      }
      assertEquals(limit, 4 * Borrow.Scratch.LARGEST);
      for (int i = fit.size() - 1; i >= 0; i--) fit.get(i).release();
    });
  }

  @Test
  void oversizeCopiesTakeTheArenaPathAndTheBlockGrows() throws Exception {
    onFreshThread(() -> {
      int largest = (int) Borrow.Scratch.LARGEST;
      Borrow anchor = Borrow.ofString("a", true);
      long base = anchor.address();
      anchor.release();
      // Larger than any scratch copy: an arena of its own, written back all the same.
      byte[] huge = new byte[largest + 1];
      huge[largest] = 3;
      Borrow outside = Borrow.ofArray(huge, true, false);
      assertNotEquals(base, outside.address());
      assertEquals(
          3,
          MemorySegment.ofAddress(outside.address())
              .reinterpret(largest + 1)
              .get(ValueLayout.JAVA_BYTE, largest));
      MemorySegment.ofAddress(outside.address())
          .reinterpret(1)
          .set(ValueLayout.JAVA_BYTE, 0, (byte) 6);
      Borrow above = Borrow.ofString("above", true);
      assertEquals(base, above.address());
      above.release();
      outside.release();
      assertEquals(6, huge[0]);
      // The largest scratch copy fits once the empty stack grows the block (terminator included).
      Borrow big = Borrow.ofArray(new byte[largest - 17], false, true);
      long grown = big.address();
      Borrow small = Borrow.ofString("s", true);
      assertEquals(grown + largest - 16, small.address());
      // A copy that does not fit beside outstanding ones takes an arena, and raises the mark.
      byte[] second = new byte[largest - 1];
      second[0] = 1;
      Borrow overflow = Borrow.ofArray(second, false, true);
      long overflowAddress = overflow.address();
      assertEquals(
          1, MemorySegment.ofAddress(overflowAddress).reinterpret(1).get(ValueLayout.JAVA_BYTE, 0));
      // Off the stack: small is still the innermost copy, and the arena copy releases in any order.
      small.release();
      overflow.release();
      big.release();
      // The next empty-stack acquisition grows to the high-water mark: both now fit together.
      Borrow again = Borrow.ofArray(new byte[largest - 17], false, true);
      Borrow beside = Borrow.ofArray(new byte[largest - 1], false, true);
      assertEquals(again.address() + largest - 16, beside.address());
      beside.release();
      again.release();
    });
  }

  @Test
  void cellBorrowsReleaseInReverseOrderAcrossFailuresAndReentry() throws Exception {
    onFreshThread(() -> {
      var cell = new PairCell();
      NativeFunction pair = cell.function();
      assertEquals("héllo, world", pair.call("héllo", ", world"));
      long base = cell.addresses.get(0);
      assertEquals(base + 16, (long) cell.addresses.get(1));
      // The second coercion fails after the first borrow: the first is released.
      assertThrows(NativeCellException.class, () -> pair.call("kept", 1));
      assertEquals("ab", pair.call("a", "b"));
      assertEquals(base, (long) cell.addresses.get(2));
      // A nested call (native code calling back into guest code) borrows above the outer call
      // and releases before it returns, leaving the outer copies intact.
      var inner = new PairCell();
      NativeFunction innerPair = inner.function();
      var nested = new AtomicReference<Object>();
      cell.callback = () -> nested.set(innerPair.call("in", "ner"));
      assertEquals("outer", pair.call("out", "er"));
      assertEquals("inner", nested.get());
      assertEquals(base + 32, (long) inner.addresses.get(0));
      assertEquals(base + 48, (long) inner.addresses.get(1));
      cell.callback = () -> {};
      assertEquals("xy", pair.call("x", "y"));
      assertEquals(base, (long) cell.addresses.get(cell.addresses.size() - 2));
    });
  }

  @Test
  void scratchStacksArePerThreadUnderConcurrentUse() throws Exception {
    // One cell (as for a threading=shared resource) runs on many threads at once; each thread
    // copies into its own stack, so no thread sees another's bytes.
    int threads = 8;
    var cell = new PairCell();
    NativeFunction pair = cell.function();
    var failures = new java.util.concurrent.ConcurrentLinkedQueue<Throwable>();
    var start = new java.util.concurrent.CountDownLatch(1);
    var workers = new ArrayList<Thread>();
    for (int t = 0; t < threads; t++) {
      int id = t;
      Thread worker =
          new Thread(() -> {
            try {
              start.await();
              for (int i = 0; i < 2000; i++) {
                String left = "t" + id + ":" + i;
                String right = "-".repeat(i % 40);
                Object joined = pair.call(left, right);
                if (!(left + right).equals(joined))
                  throw new AssertionError(joined + " != " + left + right);
              }
            } catch (Throwable e) {
              failures.add(e);
            }
          });
      workers.add(worker);
      worker.start();
    }
    start.countDown();
    for (Thread worker : workers) worker.join();
    assertTrue(failures.isEmpty(), () -> failures.toString());
    assertEquals(threads * 2000 * 2, cell.addresses.size());
  }

  @Test
  void resourcesCloseOnceAndRespectConfinement() throws Exception {
    AtomicLong destroyed = new AtomicLong();
    var shared = new NativeResource("Ticket", 0x20, destroyed::set, null);
    assertEquals("Ticket", shared.type());
    assertNull(shared.requiredThread());
    assertEquals(0x20, shared.address());
    assertTrue(INTEROP.isPointer(shared));
    assertEquals(0x20, INTEROP.asPointer(shared));
    assertTrue(INTEROP.hasMembers(shared));
    assertTrue(INTEROP.isMemberInvocable(shared, "close"));
    assertFalse(INTEROP.isMemberInvocable(shared, "address"));
    Object members = INTEROP.getMembers(shared);
    assertEquals(1, INTEROP.getArraySize(members));
    assertEquals("close", INTEROP.readArrayElement(members, 0));
    assertTrue(INTEROP.isArrayElementReadable(members, 0));
    assertFalse(INTEROP.isArrayElementReadable(members, 1));
    assertThrows(
        com.oracle.truffle.api.interop.InvalidArrayIndexException.class,
        () -> INTEROP.readArrayElement(members, 1));
    assertEquals("Ticket(0x20)", shared.toString());
    assertThrows(
        com.oracle.truffle.api.interop.UnknownIdentifierException.class,
        () -> INTEROP.invokeMember(shared, "open"));
    assertThrows(NativeCellException.class, () -> INTEROP.invokeMember(shared, "close", 1));
    assertSame(NativeVoid.INSTANCE, INTEROP.invokeMember(shared, "close"));
    assertEquals(0x20, destroyed.get());
    assertTrue(shared.isClosed());
    assertFalse(INTEROP.isPointer(shared));
    assertThrows(UnsupportedMessageException.class, () -> INTEROP.asPointer(shared));
    assertEquals(
        "Ticket is closed", assertThrows(NativeCellException.class, shared::address).getMessage());
    destroyed.set(0);
    shared.close();
    assertEquals(0, destroyed.get(), "second close is a no-op");
    assertEquals("Ticket(closed)", shared.toString());
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeResource("Ticket", 0, destroyed::set, null));
    assertThrows(IllegalArgumentException.class, () -> new NativeResource("Ticket", 1, null, null));

    var confined = new NativeResource("Ticket", 0x30, destroyed::set, Thread.currentThread());
    assertSame(Thread.currentThread(), confined.requiredThread());
    assertEquals(0x30, confined.address());
    var failure = new AtomicReference<Throwable>();
    var seen = new AtomicReference<Boolean>();
    var coercionFailure = new AtomicReference<NativeCellException>();
    Thread other =
        new Thread(
            () -> {
              seen.set(INTEROP.isPointer(confined));
              try {
                new PointerCoercion("next", "ticket", false, false, "Ticket").execute(confined);
              } catch (NativeCellException expected) {
                coercionFailure.set(expected);
              }
              try {
                confined.address();
              } catch (NativeCellException expected) {
                failure.set(expected);
              }
              try {
                confined.close();
              } catch (NativeCellException expected) {
                failure.set(expected);
              }
            },
            "foreign");
    other.start();
    other.join();
    assertEquals(Boolean.FALSE, seen.get());
    assertTrue(failure.get().getMessage().startsWith("Ticket is confined to "));
    assertTrue(failure.get().getMessage().endsWith("; accessed from foreign"));
    assertEquals(failure.get().getMessage(), coercionFailure.get().getMessage());
    assertFalse(confined.isClosed());
    assertThrows(IllegalStateException.class, () -> confined.registerCleanup(Cleaner.create()));
    confined.close();
    assertEquals(0x30, destroyed.get());

    var cleaned = new NativeResource("Ticket", 0x40, destroyed::set, null);
    Cleaner.Cleanable cleanable = cleaned.registerCleanup(Cleaner.create());
    cleanable.clean();
    assertEquals(0x40, destroyed.get());
    assertTrue(cleaned.isClosed());
  }

  @Test
  void coercionsInsertOneInteropLibraryAndReuseIt() {
    var coercion = new IntegerCoercion("f", "p", 64, false, CoercionPolicy.STRICT);
    List<Node> before = new ArrayList<>();
    coercion.getChildren().forEach(before::add);
    assertTrue(before.isEmpty());
    assertEquals(3, coercion.execute(big("3")));
    assertEquals(3, coercion.execute(big("3")));
    List<Node> after = new ArrayList<>();
    coercion.getChildren().forEach(after::add);
    assertEquals(1, after.size());
  }

  /** An object whose messages contradict each other: every coercion must still fail safely. */
  @ExportLibrary(InteropLibrary.class)
  static final class Liar implements TruffleObject {
    @ExportMessage
    boolean isNumber() {
      return true;
    }

    @ExportMessage
    boolean fitsInByte() {
      return false;
    }

    @ExportMessage
    boolean fitsInShort() {
      return false;
    }

    @ExportMessage
    boolean fitsInInt() {
      return false;
    }

    @ExportMessage
    boolean fitsInLong() {
      return true;
    }

    @ExportMessage
    boolean fitsInBigInteger() {
      return false;
    }

    @ExportMessage
    boolean fitsInFloat() {
      return false;
    }

    @ExportMessage
    boolean fitsInDouble() {
      return true;
    }

    @ExportMessage
    byte asByte() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    short asShort() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int asInt() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long asLong() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    BigInteger asBigInteger() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float asFloat() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double asDouble() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    boolean isBoolean() {
      return true;
    }

    @ExportMessage
    boolean asBoolean() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    boolean isPointer() {
      return true;
    }

    @ExportMessage
    long asPointer() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    boolean isString() {
      return true;
    }

    @ExportMessage
    String asString() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  /** Claims to be a writable buffer and then cannot say how large it is. */
  @ExportLibrary(InteropLibrary.class)
  static final class SizelessBuffer implements TruffleObject {
    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return true;
    }

    @ExportMessage
    long getBufferSize() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    byte readBufferByte(long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferByte(long offset, byte value) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  /** A buffer whose size and contents disagree. */
  @ExportLibrary(InteropLibrary.class)
  static final class ShrinkingBuffer implements TruffleObject {
    final long size;

    ShrinkingBuffer(long size) {
      this.size = size;
    }

    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return true;
    }

    @ExportMessage
    long getBufferSize() {
      return size;
    }

    @ExportMessage
    byte readBufferByte(long offset) throws InvalidBufferOffsetException {
      throw InvalidBufferOffsetException.create(offset, 1);
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length)
        throws InvalidBufferOffsetException {
      throw InvalidBufferOffsetException.create(offset, length);
    }

    @ExportMessage
    void writeBufferByte(long offset, byte value) throws InvalidBufferOffsetException {
      throw InvalidBufferOffsetException.create(offset, 1);
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  @Test
  void misbehavingInteropObjectsFailSafely() throws ReflectiveOperationException {
    Liar liar = new Liar();
    assertThrows(
        Throwable.class,
        () -> new IntegerCoercion("f", "p", 32, false, CoercionPolicy.STRICT).execute(liar));
    assertThrows(Throwable.class, () -> new FloatingCoercion("f", "p").execute(liar));
    assertThrows(Throwable.class, () -> new BooleanCoercion("f", "p").execute(liar));
    assertThrows(Throwable.class, () -> new PointerCoercion("f", "p", true, true).execute(liar));
    assertThrows(
        Throwable.class, () -> new BytesCoercion("f", "p", true, false, false).execute(liar));
    var read = new BytesCoercion("f", "p", false, false, true);
    var shrank =
        assertThrows(NativeCellException.class, () -> read.execute(new ShrinkingBuffer(4)));
    assertEquals("f: parameter p: buffer shrank while being borrowed", shrank.getMessage());
    var huge =
        assertThrows(NativeCellException.class, () -> read.execute(new ShrinkingBuffer(1L << 40)));
    assertTrue(huge.getMessage().contains("too large to copy"));
    // A buffer that claims elements it cannot size is a guest error, as for HeldBytesCoercion,
    // not the internal Error the blanket pointer probe catch once made it.
    var sizeless =
        assertThrows(NativeCellException.class, () -> read.execute(new SizelessBuffer()));
    assertTrue(sizeless.getMessage().contains("expects"), sizeless.getMessage());
    assertTrue(sizeless.getMessage().contains("SizelessBuffer"), sizeless.getMessage());
    assertInstanceOf(UnsupportedMessageException.class, sizeless.getCause());
    // The same sizeless buffer is a guest error through the aligned coercions too, not the
    // AssertionError their blanket pointer catch once made it.
    {
      var sb = new SizelessBuffer();
      var c = new AlignedBytesCoercion("f", "p", false, false, true, false, 4);
      inject(c, direct(sb));
      var al = assertThrows(NativeCellException.class, () -> c.execute(sb));
      assertTrue(al.getMessage().contains("SizelessBuffer"), al.getMessage());
      assertInstanceOf(UnsupportedMessageException.class, al.getCause());
    }
    {
      var sb = new SizelessBuffer();
      var c = new OverAlignedBytesCoercion("f", "p", false, false, true, false, 32);
      inject(c, direct(sb));
      var al = assertThrows(NativeCellException.class, () -> c.execute(sb));
      assertTrue(al.getMessage().contains("SizelessBuffer"), al.getMessage());
      assertInstanceOf(UnsupportedMessageException.class, al.getCause());
    }
    // A buffer that rejects the write-back after lending writable bytes.
    Borrow borrow = new BytesCoercion("f", "p", false, true, true).execute(new RefusingBuffer());
    assertThrows(Throwable.class, borrow::release);
  }

  /** Lends writable bytes, then refuses the write-back. */
  @ExportLibrary(InteropLibrary.class)
  static final class RefusingBuffer implements TruffleObject {
    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return true;
    }

    @ExportMessage
    long getBufferSize() {
      return 2;
    }

    @ExportMessage
    byte readBufferByte(long offset) {
      return 0;
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length) {}

    @ExportMessage
    void writeBufferByte(long offset, byte value) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  @Test
  void executableWrapperDispatchesCachedAndMegamorphic() throws Exception {
    NativeFunction sum = new SumCell(CoercionPolicy.STRICT).function();
    InteropLibrary cached = InteropLibrary.getFactory().create(sum);
    assertEquals(3, cached.execute(sum, 1, 2));
    assertEquals(4, cached.execute(sum, 2, 2));
    InteropLibrary dispatched = InteropLibrary.getFactory().createDispatched(3);
    for (int i = 0; i < 5; i++) {
      NativeFunction fresh = new SumCell(CoercionPolicy.STRICT).function();
      assertEquals(i + 1, dispatched.execute(fresh, i, 1));
      assertEquals(i + 2, dispatched.execute(fresh, i, 2));
    }
  }

  static ForeignNumber big(String value) {
    return new ForeignNumber(new BigInteger(value));
  }

  /** An interop number of any magnitude, like a guest big integer. */
  @ExportLibrary(InteropLibrary.class)
  static final class ForeignNumber implements TruffleObject {
    final BigInteger value;

    ForeignNumber(BigInteger value) {
      this.value = value;
    }

    @ExportMessage
    boolean isNumber() {
      return true;
    }

    @ExportMessage
    boolean fitsInByte() {
      return value.bitLength() < 8;
    }

    @ExportMessage
    boolean fitsInShort() {
      return value.bitLength() < 16;
    }

    @ExportMessage
    boolean fitsInInt() {
      return value.bitLength() < 32;
    }

    @ExportMessage
    boolean fitsInLong() {
      return value.bitLength() < 64;
    }

    @ExportMessage
    boolean fitsInBigInteger() {
      return true;
    }

    @ExportMessage
    boolean fitsInFloat() {
      return value.bitLength() < 24;
    }

    @ExportMessage
    boolean fitsInDouble() {
      return value.bitLength() < 53;
    }

    @ExportMessage
    byte asByte() throws UnsupportedMessageException {
      if (!fitsInByte()) throw UnsupportedMessageException.create();
      return value.byteValue();
    }

    @ExportMessage
    short asShort() throws UnsupportedMessageException {
      if (!fitsInShort()) throw UnsupportedMessageException.create();
      return value.shortValue();
    }

    @ExportMessage
    int asInt() throws UnsupportedMessageException {
      if (!fitsInInt()) throw UnsupportedMessageException.create();
      return value.intValue();
    }

    @ExportMessage
    long asLong() throws UnsupportedMessageException {
      if (!fitsInLong()) throw UnsupportedMessageException.create();
      return value.longValue();
    }

    @ExportMessage
    BigInteger asBigInteger() {
      return value;
    }

    @ExportMessage
    float asFloat() throws UnsupportedMessageException {
      if (!fitsInFloat()) throw UnsupportedMessageException.create();
      return value.floatValue();
    }

    @ExportMessage
    double asDouble() throws UnsupportedMessageException {
      if (!fitsInDouble()) throw UnsupportedMessageException.create();
      return value.doubleValue();
    }
  }

  /**
   * An interop number that fits in neither {@code long} nor {@code BigInteger} but does fit in
   * {@code double}; a magnitude at or beyond {@code 2^63} drives it through {@code modular()}
   * instead of {@code big()}. Exercises the double-beyond-long-range truncation path.
   */
  @ExportLibrary(InteropLibrary.class)
  static final class LargeDouble implements TruffleObject {
    final double value;

    LargeDouble(double value) {
      this.value = value;
    }

    @ExportMessage
    boolean isNumber() {
      return true;
    }

    @ExportMessage
    boolean fitsInByte() {
      return false;
    }

    @ExportMessage
    boolean fitsInShort() {
      return false;
    }

    @ExportMessage
    boolean fitsInInt() {
      return false;
    }

    @ExportMessage
    boolean fitsInLong() {
      return false;
    }

    @ExportMessage
    boolean fitsInBigInteger() {
      return false;
    }

    @ExportMessage
    boolean fitsInFloat() {
      return false;
    }

    @ExportMessage
    boolean fitsInDouble() {
      return true;
    }

    @ExportMessage
    byte asByte() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    short asShort() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int asInt() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long asLong() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    BigInteger asBigInteger() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float asFloat() throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double asDouble() {
      return value;
    }
  }

  private static void inject(Coercion coercion, InteropLibrary library)
      throws ReflectiveOperationException {
    var field = Coercion.class.getDeclaredField("interop");
    field.setAccessible(true);
    field.set(coercion, library);
  }

  private static Object readWidth(Object buffer, int width, long offset) throws Exception {
    return switch (width) {
      case 1 -> INTEROP.readBufferByte(buffer, offset);
      case 2 -> INTEROP.readBufferShort(buffer, ByteOrder.LITTLE_ENDIAN, offset);
      case 4 -> INTEROP.readBufferInt(buffer, ByteOrder.BIG_ENDIAN, offset);
      default -> INTEROP.readBufferLong(buffer, ByteOrder.LITTLE_ENDIAN, offset);
    };
  }

  private static void writeWidth(Object buffer, int width, long offset) throws Exception {
    switch (width) {
      case 1 -> INTEROP.writeBufferByte(buffer, offset, (byte) 1);
      case 2 -> INTEROP.writeBufferShort(buffer, ByteOrder.BIG_ENDIAN, offset, (short) 1);
      case 4 -> INTEROP.writeBufferFloat(buffer, ByteOrder.LITTLE_ENDIAN, offset, 1);
      default -> INTEROP.writeBufferDouble(buffer, ByteOrder.BIG_ENDIAN, offset, 1);
    }
  }

  @Test
  void interopBufferOffsetsRejectEveryOutOfRangeExtent() throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(16);
      for (Object buffer :
          new Object[] {NativeBytes.of(segment, true), new HeapBytes(new byte[16], true)}) {
        long size = INTEROP.getBufferSize(buffer);
        for (int width : new int[] {1, 2, 4, 8}) {
          writeWidth(buffer, width, size - width);
          readWidth(buffer, width, size - width);
          for (long offset :
              new long[] {
                -1,
                -width,
                Long.MIN_VALUE,
                Long.MAX_VALUE,
                Long.MAX_VALUE - width + 1,
                size - width + 1,
                size,
                Integer.MAX_VALUE + 1L,
                Integer.MIN_VALUE
              }) {
            String where = buffer + " width " + width + " offset " + offset;
            assertThrows(
                InvalidBufferOffsetException.class, () -> readWidth(buffer, width, offset), where);
            assertThrows(
                InvalidBufferOffsetException.class, () -> writeWidth(buffer, width, offset), where);
          }
        }
        byte[] destination = new byte[16];
        INTEROP.readBuffer(buffer, size, destination, 0, 0);
        for (long[] extent :
            new long[][] {
              {size + 1, 0},
              {-1, 0},
              {Long.MIN_VALUE, 1},
              {Long.MAX_VALUE, 1},
              {1, 16},
              {0, -1},
              {0, Integer.MIN_VALUE},
              {size, 1}
            }) {
          assertThrows(
              InvalidBufferOffsetException.class,
              () -> INTEROP.readBuffer(buffer, extent[0], destination, 0, (int) extent[1]),
              buffer + " extent " + extent[0] + "+" + extent[1]);
        }
        // The destination array's bounds are Java's: never a native or heap overrun.
        assertThrows(
            IndexOutOfBoundsException.class,
            () -> INTEROP.readBuffer(buffer, 0, destination, 15, 2));
        assertThrows(
            IndexOutOfBoundsException.class,
            () -> INTEROP.readBuffer(buffer, 0, destination, -1, 1));
      }
    }
    NativeBytes empty = NativeBytes.of(0, 0, true);
    assertThrows(InvalidBufferOffsetException.class, () -> INTEROP.readBufferByte(empty, 0));
    assertThrows(
        InvalidBufferOffsetException.class, () -> INTEROP.writeBufferByte(empty, 0, (byte) 0));
    INTEROP.readBuffer(empty, 0, new byte[0], 0, 0);
  }

  @Test
  void untrustedInteropBufferSizesAreGuestErrors() throws Exception {
    // Bypass Truffle's assertion wrapper: it would reject the lie before the coercion sees it,
    // hiding the assertions-off behavior a production image has.
    for (long size : new long[] {-1, Integer.MIN_VALUE, Long.MIN_VALUE, -(1L << 32) + 4}) {
      var buffer = new ShrinkingBuffer(size);
      var coercion = new BytesCoercion("f", "p", false, false, true);
      inject(coercion, direct(buffer));
      var error = assertThrows(NativeCellException.class, () -> coercion.execute(buffer));
      assertEquals("f: parameter p: negative interop buffer size: " + size, error.getMessage());
    }
  }

  /** Dispatches buffer messages straight to an exported object, without assertion checks. */
  private static InteropLibrary direct(ShrinkingBuffer buffer) {
    return new InteropLibrary() {
      @Override
      public boolean accepts(Object receiver) {
        return receiver == buffer;
      }

      @Override
      public boolean hasBufferElements(Object receiver) {
        return buffer.hasBufferElements();
      }

      @Override
      public boolean isBufferWritable(Object receiver) {
        return buffer.isBufferWritable();
      }

      @Override
      public long getBufferSize(Object receiver) {
        return buffer.getBufferSize();
      }
    };
  }

  /**
   * Dispatches buffer messages straight to a {@link SizelessBuffer}, without assertion checks: a
   * sizeless buffer throws {@link UnsupportedMessageException} from {@code getBufferSize}, which is
   * the contract signal the coercion must classify as a guest error.
   */
  private static InteropLibrary direct(SizelessBuffer buffer) {
    return new InteropLibrary() {
      @Override
      public boolean accepts(Object receiver) {
        return receiver == buffer;
      }

      @Override
      public boolean hasBufferElements(Object receiver) {
        return buffer.hasBufferElements();
      }

      @Override
      public boolean isBufferWritable(Object receiver) {
        return buffer.isBufferWritable();
      }

      @Override
      public long getBufferSize(Object receiver) throws UnsupportedMessageException {
        return buffer.getBufferSize();
      }
    };
  }

  /** A writable guest buffer that guest code shrinks while a native call has it borrowed. */
  @ExportLibrary(InteropLibrary.class)
  static final class ResizableBuffer implements TruffleObject {
    final byte[] data;
    int size;
    boolean detached;

    ResizableBuffer(int size) {
      this.data = new byte[size];
      this.size = size;
    }

    @ExportMessage
    boolean hasBufferElements() {
      return true;
    }

    @ExportMessage
    boolean isBufferWritable() {
      return !detached;
    }

    @ExportMessage
    long getBufferSize() {
      return size;
    }

    @ExportMessage
    byte readBufferByte(long offset) throws InvalidBufferOffsetException {
      if (offset < 0 || offset >= size) throw InvalidBufferOffsetException.create(offset, 1);
      return data[(int) offset];
    }

    @ExportMessage
    void readBuffer(long offset, byte[] destination, int destinationOffset, int length)
        throws InvalidBufferOffsetException {
      if (offset < 0 || length < 0 || offset > size - length)
        throw InvalidBufferOffsetException.create(offset, length);
      System.arraycopy(data, (int) offset, destination, destinationOffset, length);
    }

    @ExportMessage
    void writeBufferByte(long offset, byte value)
        throws InvalidBufferOffsetException, UnsupportedMessageException {
      if (detached) throw UnsupportedMessageException.create();
      if (offset < 0 || offset >= size) throw InvalidBufferOffsetException.create(offset, 1);
      data[(int) offset] = value;
    }

    @ExportMessage
    short readBufferShort(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferShort(ByteOrder order, long offset, short value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    int readBufferInt(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferInt(ByteOrder order, long offset, int value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    long readBufferLong(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferLong(ByteOrder order, long offset, long value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    float readBufferFloat(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferFloat(ByteOrder order, long offset, float value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    double readBufferDouble(ByteOrder order, long offset) throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }

    @ExportMessage
    void writeBufferDouble(ByteOrder order, long offset, double value)
        throws UnsupportedMessageException {
      throw UnsupportedMessageException.create();
    }
  }

  @Test
  void writeBackToABufferShrunkDuringTheCallIsAGuestError() {
    var buffer = new ResizableBuffer(4);
    Borrow borrow = new BytesCoercion("f", "p", false, true, true).execute(buffer);
    assertEquals(4, borrow.length());
    // The native side fills its copy; a guest callback then shrinks the source buffer.
    MemorySegment.ofAddress(borrow.address()).reinterpret(4).fill((byte) 7);
    buffer.size = 2;
    var error = assertThrows(NativeCellException.class, borrow::release);
    assertEquals("borrowed buffer shrank before write-back of byte 2", error.getMessage());
    assertArrayEquals(new byte[] {7, 7, 0, 0}, buffer.data, "surviving bytes are written back");
    borrow.release();
  }

  @Test
  void writeBackToABufferDetachedDuringTheCallIsAGuestError() {
    var buffer = new ResizableBuffer(4);
    Borrow borrow = new BytesCoercion("f", "p", false, true, true).execute(buffer);
    MemorySegment.ofAddress(borrow.address()).reinterpret(4).fill((byte) 7);
    // A guest callback detaches the source buffer: it stops accepting writes altogether.
    buffer.detached = true;
    var error = assertThrows(NativeCellException.class, borrow::release);
    assertEquals("borrowed buffer stopped accepting writes before write-back", error.getMessage());
    assertArrayEquals(new byte[4], buffer.data, "nothing is written to a detached buffer");
    borrow.release();
  }

  /** Closes the resource during the coercion's isPointer() probe, then answers as told. */
  private static InteropLibrary closingDuringIsPointer(NativeResource resource, boolean answer) {
    return new InteropLibrary() {
      @Override
      public boolean accepts(Object receiver) {
        return receiver == resource;
      }

      @Override
      public boolean isPointer(Object receiver) {
        Thread closer = new Thread(resource::close, "closer");
        closer.start();
        try {
          closer.join(5000);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          throw new AssertionError(e);
        }
        assertTrue(resource.isClosed());
        return answer;
      }

      @Override
      public long asPointer(Object receiver) throws UnsupportedMessageException {
        return INTEROP.asPointer(receiver);
      }
    };
  }

  /**
   * No byte pointer is a declared resource, so an owner is refused before its address is read, open
   * or closed, whatever the parameter's access or shape.
   */
  @Test
  void bytePointersRejectOwners() {
    var owner = new NativeResource("Ticket", 0x6000L, address -> {}, null);
    for (int round = 0; round < 2; round++) {
      for (boolean writable : new boolean[] {false, true}) {
        for (boolean buffer : new boolean[] {false, true}) {
          var bytes = new BytesCoercion("f", "p", true, writable, buffer);
          assertEquals(
              "f: parameter p takes no resource, got a Ticket",
              assertThrows(NativeCellException.class, () -> bytes.execute(owner)).getMessage());
        }
      }
      var raw = new BytesCoercion("f", "p", false, false, false, false);
      assertThrows(NativeCellException.class, () -> raw.execute(owner));
      owner.close();
    }
  }

  @Test
  void concurrentCloseOfAResourcePassedAsAPointerIsAGuestError() throws Exception {
    // isPointer() true then close: asPointer() fails. isPointer() false after close: no type error.
    for (boolean answer : new boolean[] {true, false}) {
      var pointerResource = new NativeResource("Ticket", 0x7000L, address -> {}, null);
      var pointer = new PointerCoercion("f", "p", false, false, "Ticket");
      inject(pointer, closingDuringIsPointer(pointerResource, answer));
      assertEquals(
          "f: parameter p received a closed Ticket",
          assertThrows(NativeCellException.class, () -> pointer.execute(pointerResource))
              .getMessage());
    }
  }

  @Test
  void closeRacingCellCallsYieldsTheAddressOrAGuestErrorAndDestroysOnce() throws Exception {
    for (int round = 0; round < 100; round++) {
      long address = 0x8000L + round * 16;
      var destroyed = new java.util.concurrent.atomic.AtomicInteger();
      var resource = new NativeResource("Ticket", address, a -> destroyed.incrementAndGet(), null);
      var function = new PointerCell(false, false, "Ticket").function();
      var start = new java.util.concurrent.CountDownLatch(1);
      var unexpected = new AtomicReference<Throwable>();
      var threads = new ArrayList<Thread>();
      for (int t = 0; t < 4; t++) {
        boolean closer = t >= 2;
        threads.add(
            new Thread(
                () -> {
                  try {
                    start.await();
                    if (closer) {
                      resource.close();
                      return;
                    }
                    for (int i = 0; i < 200; i++) {
                      try {
                        Object result = function.call(resource);
                        if (!Long.valueOf(address).equals(result))
                          unexpected.compareAndSet(null, new AssertionError("got " + result));
                      } catch (NativeCellException e) {
                        if (!e.getMessage().equals("f: parameter p received a closed Ticket"))
                          unexpected.compareAndSet(null, e);
                      }
                    }
                  } catch (Throwable t2) {
                    unexpected.compareAndSet(null, t2);
                  }
                },
                (closer ? "closer-" : "caller-") + t));
      }
      threads.forEach(Thread::start);
      start.countDown();
      for (Thread thread : threads) thread.join(10_000);
      if (unexpected.get() != null) throw new AssertionError("round " + round, unexpected.get());
      assertEquals(1, destroyed.get(), "concurrent closes destroy exactly once");
      assertEquals(
          "f: parameter p received a closed Ticket",
          assertThrows(NativeCellException.class, () -> function.call(resource)).getMessage());
    }
  }

  /** The shape a generated constants() returns for Status, FunctionFlags and ANALYSIS_MAGIC. */
  private static NativeConstants komodoConstants() {
    return new NativeConstants(
        new String[] {"ANALYSIS_MAGIC", "Status", "FunctionFlags"},
        new Object[] {
          0x3141514b,
          new NativeConstants(
              new String[] {"null_result", "ok", "syntax_error", "internal_error"},
              new Object[] {-1, 0, 1, 3}),
          new NativeConstants(
              new String[] {"exported", "suspending", "external"}, new Object[] {1, 2, 4})
        });
  }

  @Test
  void nativeConstantsReadMembers() throws Exception {
    NativeConstants constants = komodoConstants();
    assertTrue(INTEROP.hasMembers(constants));
    assertEquals(0x3141514b, INTEROP.readMember(constants, "ANALYSIS_MAGIC"));
    Object status = INTEROP.readMember(constants, "Status");
    assertInstanceOf(NativeConstants.class, status);
    assertEquals(0, INTEROP.readMember(status, "ok"));
    assertEquals(-1, INTEROP.readMember(status, "null_result"));
    assertEquals(4, INTEROP.readMember(INTEROP.readMember(constants, "FunctionFlags"), "external"));
    assertTrue(INTEROP.isMemberReadable(status, "ok"));
    assertFalse(INTEROP.isMemberReadable(status, "missing"));
    assertEquals(
        "missing",
        assertThrows(UnknownIdentifierException.class, () -> INTEROP.readMember(status, "missing"))
            .getUnknownIdentifier());
    Object members = INTEROP.getMembers(status);
    assertEquals(4, INTEROP.getArraySize(members));
    assertEquals("internal_error", INTEROP.readArrayElement(members, 3));
    assertThrows(InvalidArrayIndexException.class, () -> INTEROP.readArrayElement(members, 4));

    // The cached library: the same member string hits its specialization; equal strings of other
    // identities and unknown names past the limit take the uncached lookup with the same answers.
    InteropLibrary cached = InteropLibrary.getFactory().create(status);
    String ok = "ok";
    for (int i = 0; i < 3; i++) assertEquals(0, cached.readMember(status, ok));
    assertThrows(UnknownIdentifierException.class, () -> cached.readMember(status, "missing"));
    for (int i = 0; i < 8; i++) {
      String fresh = new String("syntax_error".toCharArray());
      assertEquals(1, cached.readMember(status, fresh));
      assertTrue(cached.isMemberReadable(status, fresh));
    }
    assertEquals(0, cached.readMember(status, ok));
    assertThrows(UnknownIdentifierException.class, () -> cached.readMember(status, "absent"));
  }

  @Test
  void nativeConstantsRejectNonConstants() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeConstants(new String[] {"a"}, new Object[] {"text"}));
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeConstants(new String[] {"a", "a"}, new Object[] {1, 2}));
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeConstants(new String[] {"a"}, new Object[] {}));
  }

  /** Which kinds of value a coercion names in its mismatch message depends on its parameter. */
  @Test
  void alignedCoercionsNameTheValuesTheyTakeInMismatches() throws Exception {
    for (long align : new long[] {4, 64}) {
      var text = lender(true, false, false, true, align);
      var sized = lender(false, false, true, false, align);
      var writable = lender(false, true, false, false, align);
      String why =
          assertThrows(NativeCellException.class, () -> text.execute(new ForeignBoolean()))
              .getMessage();
      assertTrue(why.contains("string, buffer or pointer or null"), why);
      why =
          assertThrows(NativeCellException.class, () -> sized.execute(new ForeignBoolean()))
              .getMessage();
      assertTrue(why.contains("string, sized buffer"), why);
      assertFalse(why.contains("or null"), why);
      // A writable parameter takes no text: a string is a mismatch, not a lent copy.
      for (Object value : new Object[] {"text", guestStrings().get(0), new ForeignString()}) {
        String refused =
            assertThrows(NativeCellException.class, () -> writable.execute(value)).getMessage();
        assertTrue(refused.contains("buffer or pointer"), refused);
        assertFalse(refused.contains("string,"), refused);
      }
    }
  }

  /** Memory of no size lends no address to check; heap arrays and empties are learned once. */
  @Test
  void alignedCoercionsSeeEmptyMemoryAndRepeatedArrays() throws Exception {
    for (long align : new long[] {4, 64}) {
      var reader = lender(false, false, true, false, align);
      NativeBytes empty = NativeBytes.of(0, 0, false);
      reader.execute(empty).release();
      assertNull(reader.segment(empty));
      assertNull(reader.scoped(empty));
      Borrow again = reader.execute(empty);
      assertEquals(0, again.address() % align);
      assertNotEquals(0, again.address());
      again.release();
      for (int i = 0; i < 2; i++) {
        Borrow array = reader.execute(new HeapBytes(new byte[] {1, 2, 3}, false));
        assertEquals(3, array.length());
        array.release();
      }
      try (Arena confined = Arena.ofConfined()) {
        NativeBytes inPlace = NativeBytes.of(confined.allocate(32, 64), false);
        reader.execute(inPlace).release();
        assertSame(inPlace, reader.scoped(inPlace));
      }
    }
  }

  /** A held coercion's align fact is a power of two, and empty memory is never misaligned. */
  @Test
  void heldCoercionChecksItsAlignFactAndEmptyMemory() throws Exception {
    assertThrows(IllegalArgumentException.class, () -> new HeldBytesCoercion("f", "d", false, 3));
    var plain = new HeldBytesCoercion("f", "d", false);
    var wide = new HeldBytesCoercion("f", "d", false, 64);
    try (Arena confined = Arena.ofConfined()) {
      MemorySegment mine = confined.allocate(128, 64);
      NativeBytes aligned = NativeBytes.of(mine.asSlice(64, 8), true);
      NativeBytes misaligned = NativeBytes.of(mine.asSlice(65, 8), true);
      NativeBytes empty = NativeBytes.of(0, 0, false);
      assertSame(aligned.segment(), plain.segment(aligned));
      assertSame(misaligned.segment(), plain.segment(misaligned));
      assertSame(aligned.segment(), wide.segment(aligned));
      assertNull(wide.segment(misaligned));
      assertNull(wide.segment(empty));
      assertNull(wide.segment("text"));
      Borrow lentEmpty = wide.execute(empty);
      assertNotEquals(0, lentEmpty.address());
      assertEquals(0, lentEmpty.length());
      lentEmpty.release();
      Borrow lentAligned = wide.execute(aligned);
      assertEquals(aligned.address(), lentAligned.address());
      lentAligned.release();
      Borrow lentOdd = wide.execute(misaligned);
      assertEquals(0, lentOdd.address() % 64);
      assertNotEquals(misaligned.address(), lentOdd.address());
      lentOdd.release();
      Borrow lentPlain = plain.execute(misaligned);
      assertEquals(misaligned.address(), lentPlain.address());
      lentPlain.release();
    }
  }

  @Test
  void nativeConstantsRejectNullNamesAndTakeEveryIntegerWidth() throws Exception {
    assertThrows(
        IllegalArgumentException.class,
        () -> new NativeConstants(new String[] {null}, new Object[] {1}));
    var inner = new NativeConstants(new String[] {"x"}, new Object[] {1});
    var constants =
        new NativeConstants(
            new String[] {"b", "s", "l", "n"}, new Object[] {(byte) 1, (short) 2, 3L, inner});
    assertEquals((byte) 1, INTEROP.readMember(constants, "b"));
    assertEquals((short) 2, INTEROP.readMember(constants, "s"));
    assertEquals(3L, INTEROP.readMember(constants, "l"));
    assertSame(inner, INTEROP.readMember(constants, "n"));
    Object members = INTEROP.getMembers(constants);
    assertTrue(INTEROP.hasArrayElements(members));
    assertTrue(INTEROP.isArrayElementReadable(members, 0));
    assertTrue(INTEROP.isArrayElementReadable(members, 3));
    assertFalse(INTEROP.isArrayElementReadable(members, 4));
    assertFalse(INTEROP.isArrayElementReadable(members, -1));
    assertThrows(InvalidArrayIndexException.class, () -> INTEROP.readArrayElement(members, -1));
    assertEquals("l", INTEROP.readArrayElement(members, 2));
  }

  /** When the buffer still takes the struct, a failed create's own error comes back untouched. */
  @Test
  void failedCreateStillCopiesTheStructWhenTheBufferTakesIt() {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment guest = arena.allocate(24);
      NativeBytes buffer = NativeBytes.of(guest, true);
      NativeStruct out = NativeStruct.allocate(24, buffer, "compile", "result", null);
      MemorySegment.ofAddress(out.address()).reinterpret(24).set(ValueLayout.JAVA_LONG, 16, 42);
      NativeCellException failure = NativeCellException.status("compile", 7, null);
      assertSame(failure, out.copyToAfterFailure(buffer, failure));
      assertEquals(0, failure.getSuppressed().length);
      assertEquals(42, guest.get(ValueLayout.JAVA_LONG, 16));
      out.free();
    }
  }

  /** Read-only heap arrays are refused for writable parameters once the kind is known. */
  @Test
  void alignedCoercionsRefuseReadOnlyHeapArraysForWritableParameters() throws Exception {
    for (long align : new long[] {4, 64}) {
      var writable = lender(false, true, true, false, align);
      Borrow ok = writable.execute(new HeapBytes(new byte[4], true));
      ok.release();
      assertThrows(
          NativeCellException.class, () -> writable.execute(new HeapBytes(new byte[4], false)));
    }
  }

  /** Misaligned native memory is copied for any align fact, and offers no segment. */
  @Test
  void alignedCoercionsCopyMisalignedNativeMemoryAfterSeeingAlignedMemory() throws Exception {
    for (long align : new long[] {8, 64}) {
      var reader = lender(false, false, true, false, align);
      try (Arena confined = Arena.ofConfined()) {
        MemorySegment base = confined.allocate(256, 64);
        for (int i = 0; i < 256; i++) base.set(ValueLayout.JAVA_BYTE, i, (byte) i);
        NativeBytes aligned = NativeBytes.of(base.asSlice(64, 16), false);
        NativeBytes odd = NativeBytes.of(base.asSlice(65, 16), false);
        reader.execute(aligned).release();
        assertNotNull(reader.segment(aligned));
        assertNull(reader.segment(odd));
        assertNull(reader.scoped(odd));
        Borrow copy = reader.execute(odd);
        assertNotEquals(odd.address(), copy.address());
        assertEquals(0, copy.address() % align);
        assertEquals(bytesAt(odd.address(), 16), bytesAt(copy.address(), 16));
        copy.release();
      }
    }
  }
}
