// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static com.oracle.truffle.api.strings.TruffleString.Encoding.UTF_8;
import static java.lang.foreign.ValueLayout.*;
import static org.junit.jupiter.api.Assertions.*;

import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import com.oracle.truffle.api.strings.TruffleString;
import java.lang.foreign.Arena;
import org.junit.jupiter.api.Test;

class UpcallValuesTest {
  @Test
  void scopeEndsEvenWhenTheGuestRetainsTheBuffer() throws Exception {
    InteropLibrary interop = InteropLibrary.getUncached();
    try (var owner = Arena.ofConfined()) {
      var data = owner.allocateFrom(JAVA_BYTE, new byte[] {1, 2});
      UpcallBytes bytes;
      try (var scope = Arena.ofConfined()) {
        bytes = UpcallValues.bytes(data.address(), 2, scope);
        assertFalse(interop.isPointer(bytes));
        assertThrows(UnsupportedMessageException.class, () -> interop.asPointer(bytes));
        interop.toNative(bytes);
        assertFalse(interop.isPointer(bytes));
        assertFalse(interop.isBufferWritable(bytes));
        assertEquals(2, interop.readBufferByte(bytes, 1));
        assertArrayEquals(new byte[] {1, 2}, bytes.copy());
        data.set(JAVA_BYTE, 1, (byte) 3);
        assertEquals(3, interop.readBufferByte(bytes, 1));
      }
      assertThrows(NativeCellException.class, () -> interop.readBufferByte(bytes, 0));
      assertThrows(IllegalStateException.class, bytes::copy);
    }
  }

  @Test
  void taggedRoundTripAndPayloadOwnership() {
    try (var owner = Arena.ofConfined()) {
      long address = owner.allocate(160, 8).address();
      var text = TruffleString.fromJavaStringUncached("a\0é", UTF_8);
      byte[] bytes = new byte[] {-1, 10};
      UpcallValues.write(address, NativeVoid.INSTANCE, owner);
      UpcallValues.write(address + 32, Long.MIN_VALUE, owner);
      UpcallValues.write(address + 64, -0.0d, owner);
      UpcallValues.write(address + 96, text, owner);
      UpcallValues.write(address + 128, bytes, owner);
      try (var scope = Arena.ofConfined()) {
        Object[] values = UpcallValues.values(address, 5, scope);
        assertSame(NativeVoid.INSTANCE, values[0]);
        assertEquals(Long.MIN_VALUE, values[1]);
        assertEquals(-0.0d, values[2]);
        assertEquals("a\0é", ((TruffleString) values[3]).toJavaStringUncached());
        UpcallValues.write(address, values[4], owner);
      }
      assertArrayEquals(bytes, ((UpcallBytes) UpcallValues.value(address, owner)).copy());
    }
  }

  @Test
  void invalidRecordsAndExtents() {
    try (var scope = Arena.ofConfined()) {
      var record = scope.allocate(32, 8);
      record.set(JAVA_LONG, 0, 0x100000001L);
      assertThrows(
          IllegalArgumentException.class, () -> UpcallValues.value(record.address(), scope));
      assertThrows(IllegalArgumentException.class, () -> UpcallValues.text(0, 1));
      assertThrows(
          IllegalArgumentException.class, () -> UpcallValues.values(record.address(), -1, scope));
      assertThrows(ArithmeticException.class, () -> UpcallValues.values(0, Long.MAX_VALUE, scope));
      assertEquals(0, UpcallValues.values(0, 0, scope).length);
      assertEquals("", UpcallValues.text(0, 0).toJavaStringUncached());
      record.set(JAVA_BYTE, 0, (byte) 0xff);
      assertThrows(IllegalArgumentException.class, () -> UpcallValues.text(record.address(), 1));
      var invalid = TruffleString.fromByteArrayUncached(new byte[] {-1}, 0, 1, UTF_8, true);
      assertThrows(
          IllegalArgumentException.class,
          () -> UpcallValues.write(record.address(), invalid, scope));
      assertThrows(
          ClassCastException.class, () -> UpcallValues.write(record.address(), 123, scope));
    }
  }
}
