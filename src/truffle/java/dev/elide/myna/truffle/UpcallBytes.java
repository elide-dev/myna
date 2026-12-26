// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.TruffleObject;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import com.oracle.truffle.api.library.ExportLibrary;
import com.oracle.truffle.api.library.ExportMessage;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

/** Read-only guest bytes valid only on the calling thread while the callback is running. */
@ExportLibrary(value = InteropLibrary.class, delegateTo = "buffer")
public final class UpcallBytes implements TruffleObject {
  final NativeBytes buffer;

  UpcallBytes(MemorySegment segment) {
    buffer = NativeBytes.of(segment.asReadOnly(), false);
  }

  /** Explicitly copy the data to keep beyond this call. */
  @TruffleBoundary
  public byte[] copy() {
    return buffer.segment().toArray(ValueLayout.JAVA_BYTE);
  }

  // Delegate the scoped buffer operations, never NativeBytes' address capability.
  @ExportMessage
  boolean isPointer() {
    return false;
  }

  // Interop requires an explicit rejection here. Delegation would expose the native address.
  @SuppressWarnings("DoNotCallSuggester")
  @ExportMessage
  long asPointer() throws UnsupportedMessageException {
    throw UnsupportedMessageException.create();
  }

  @ExportMessage
  void toNative() {}
}
