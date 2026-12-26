// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static com.oracle.truffle.api.strings.TruffleString.Encoding.UTF_8;
import static java.nio.ByteOrder.LITTLE_ENDIAN;

import com.oracle.truffle.api.strings.TruffleString;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

/**
 * Host adapters for explicitly declared callback pointers. The native caller guarantees each
 * extent. Only the called guest sees these conversions, never the ordinary ABI bindings.
 */
public final class UpcallValues {
  private UpcallValues() {}

  private static final int SIZE = 32;

  private static MemorySegment view(long address, long length) {
    if (length < 0 || (address == 0 && length != 0))
      throw new IllegalArgumentException("invalid callback pointer or length");
    return MemorySegment.ofAddress(address).reinterpret(length);
  }

  /** Text must be valid UTF-8. The guest can retain the resulting immutable copy. */
  public static TruffleString text(long address, long length) {
    var bytes = view(address, length).toArray(ValueLayout.JAVA_BYTE);
    var text = TruffleString.fromByteArrayUncached(bytes, 0, bytes.length, UTF_8, false);
    if (!text.isValidUncached(UTF_8))
      throw new IllegalArgumentException("invalid UTF-8 callback text");
    return text;
  }

  public static UpcallBytes bytes(long address, long length, Arena scope) {
    return new UpcallBytes(view(address, length).reinterpret(length, scope, null));
  }

  /** One {tag, bits, data, length} record. Each word is 64 bits. */
  public static Object value(long address, Arena scope) {
    var source = view(address, SIZE);
    long tag = Memory.getLong(source, LITTLE_ENDIAN, 0);
    long bits = Memory.getLong(source, LITTLE_ENDIAN, 8);
    if (tag == 0) return NativeVoid.INSTANCE;
    if (tag == 1) return bits;
    if (tag == 2) return Double.longBitsToDouble(bits);
    long data = Memory.getLong(source, LITTLE_ENDIAN, 16);
    long length = Memory.getLong(source, LITTLE_ENDIAN, 24);
    if (tag == 3) return text(data, length);
    if (tag == 4) return bytes(data, length, scope);
    throw new IllegalArgumentException("unknown callback value tag");
  }

  public static Object[] values(long address, long count, Arena scope) {
    int size = Math.toIntExact(count);
    view(address, (long) size * SIZE);
    Object[] values = new Object[size];
    for (int i = 0; i < size; i++) values[i] = value(address + (long) SIZE * i, scope);
    return values;
  }

  /**
   * Copy the payload before publishing a result. The caller keeps owner open through native use.
   */
  public static void write(long address, Object result, Arena owner) {
    var out = view(address, SIZE);
    long tag;
    long bits = 0;
    MemorySegment data = MemorySegment.NULL;
    if (result == NativeVoid.INSTANCE) tag = 0;
    else if (result instanceof Long integer) {
      tag = 1;
      bits = integer;
    } else if (result instanceof Double number) {
      tag = 2;
      bits = Double.doubleToRawLongBits(number);
    } else {
      byte[] bytes;
      if (result instanceof TruffleString text) {
        tag = 3;
        var utf8 = text.switchEncodingUncached(UTF_8);
        if (!utf8.isValidUncached(UTF_8))
          throw new IllegalArgumentException("invalid UTF-8 result");
        bytes = utf8.copyToByteArrayUncached(UTF_8);
      } else {
        tag = 4;
        bytes = result instanceof UpcallBytes blob ? blob.copy() : (byte[]) result;
      }
      data = owner.allocateFrom(ValueLayout.JAVA_BYTE, bytes);
    }
    Memory.putLong(address, out, 8, bits);
    Memory.putLong(address, out, 16, data.address());
    Memory.putLong(address, out, 24, data.byteSize());
    Memory.putLong(address, out, 0, tag);
  }
}
