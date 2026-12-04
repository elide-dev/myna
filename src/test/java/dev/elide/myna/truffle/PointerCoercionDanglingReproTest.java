// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static org.junit.jupiter.api.Assertions.*;

import com.oracle.truffle.api.interop.InteropLibrary;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/**
 * Reproduces the dangling-pointer seam in {@link PointerCoercion}: a scoped {@link NativeBytes}
 * coerced as a plain pointer parameter must be scope-checked just as the bytes/borrow and buffer
 * message paths are, so a closed or wrong-thread arena surfaces as a guest-catchable {@link
 * NativeCellException} instead of a raw dangling address.
 */
class PointerCoercionDanglingReproTest {
  private static final InteropLibrary INTEROP = InteropLibrary.getUncached();

  private static NativeCellException coerceFailing(PointerCoercion coercion, Object value) {
    return assertThrows(NativeCellException.class, () -> coercion.execute(value));
  }

  /**
   * Asserts an exception's cause class and the NativeBytes message that {@code checkScope} builds.
   */
  private static void assertScopeFailure(
      NativeCellException thrown, Class<? extends Throwable> cause, String message) {
    assertInstanceOf(cause, thrown.getCause());
    assertEquals(message, thrown.getMessage());
  }

  /** A scoped {@link NativeBytes} over an open confined arena coerces to its real address. */
  @Test
  void scopedNativeBytesCoercesToItsAddressWhileOpen() {
    var coercion = new PointerCoercion("f", "p", false, false);
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(16);
      NativeBytes bytes = NativeBytes.of(segment, true);
      assertEquals(segment.address(), coercion.execute(bytes));
      // Parity with the bytes/borrow path, which also returns the address while open.
      Borrow borrow = new Borrow();
      borrow.lendNative(bytes, segment.address(), 16);
      assertEquals(segment.address(), borrow.address());
      borrow.release();
    }
  }

  /**
   * After the arena closes, coercion fails like the bytes/borrow path, not with a dangling address.
   */
  @Test
  void scopedNativeBytesCoercionFailsAfterArenaClose() {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena arena = Arena.ofConfined();
    MemorySegment segment = arena.allocate(16);
    NativeBytes bytes = NativeBytes.of(segment, true);
    long address = segment.address();
    // The borrow path already enforced the invariant; record its failure for parity.
    Borrow borrow = new Borrow();
    borrow.lendNative(bytes, address, 16);
    arena.close();
    NativeCellException borrowFailure = coerceFailing(coercion, bytes);
    assertScopeFailure(
        borrowFailure, IllegalStateException.class, "native buffer's arena is closed");
    NativeCellException coercionFailure = coerceFailing(coercion, bytes);
    assertScopeFailure(
        coercionFailure, IllegalStateException.class, "native buffer's arena is closed");
    // The same object's buffer messages fail identically.
    NativeCellException messageFailure =
        assertThrows(NativeCellException.class, () -> INTEROP.readBufferByte(bytes, 0));
    assertEquals("native buffer's arena is closed", messageFailure.getMessage());
    borrow.release();
  }

  /** A confined arena's buffer, coerced from another thread, fails like the bytes/borrow path. */
  @Test
  void scopedNativeBytesCoercionFailsFromTheWrongThread() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena arena = Arena.ofConfined();
    MemorySegment segment = arena.allocate(16);
    NativeBytes bytes = NativeBytes.of(segment, true);
    long address = segment.address();
    AtomicReference<NativeCellException> coercionFailure = new AtomicReference<>();
    AtomicReference<NativeCellException> borrowFailure = new AtomicReference<>();
    AtomicReference<NativeCellException> messageFailure = new AtomicReference<>();
    AtomicReference<Throwable> error = new AtomicReference<>();
    Thread other =
        new Thread(() -> {
          try {
            try {
              coercion.execute(bytes);
            } catch (NativeCellException e) {
              coercionFailure.set(e);
            }
            Borrow borrow = new Borrow();
            borrow.lendNative(bytes, address, 16);
            try {
              borrow.address();
            } catch (NativeCellException e) {
              borrowFailure.set(e);
            }
            try {
              INTEROP.readBufferByte(bytes, 0);
            } catch (NativeCellException e) {
              messageFailure.set(e);
            }
            borrow.release();
          } catch (Throwable t) {
            error.set(t);
          }
        });
    other.start();
    other.join();
    assertNull(error.get());
    arena.close();
    assertNotNull(coercionFailure.get());
    assertScopeFailure(
        coercionFailure.get(),
        WrongThreadException.class,
        "native buffer is confined to another thread");
    assertNotNull(borrowFailure.get());
    assertScopeFailure(
        borrowFailure.get(),
        WrongThreadException.class,
        "native buffer is confined to another thread");
    assertNotNull(messageFailure.get());
    assertEquals("native buffer is confined to another thread", messageFailure.get().getMessage());
  }

  /**
   * A shared arena is checkable from any thread while open, then fails after close on any thread.
   */
  @Test
  void scopedNativeBytesCoercionFailsForSharedArenaClosedOnAnotherThread() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena shared = Arena.ofShared();
    MemorySegment segment = shared.allocate(16);
    NativeBytes bytes = NativeBytes.of(segment, true);
    // A shared arena is accessible from any thread while open.
    assertEquals(segment.address(), coercion.execute(bytes));
    AtomicReference<NativeCellException> coercionFailure = new AtomicReference<>();
    AtomicReference<Throwable> error = new AtomicReference<>();
    Thread closer =
        new Thread(() -> {
          try {
            shared.close();
            try {
              coercion.execute(bytes);
            } catch (NativeCellException e) {
              coercionFailure.set(e);
            }
          } catch (Throwable t) {
            error.set(t);
          }
        });
    closer.start();
    closer.join();
    assertNull(error.get());
    assertNotNull(coercionFailure.get());
    assertScopeFailure(
        coercionFailure.get(), IllegalStateException.class, "native buffer's arena is closed");
  }

  /**
   * A {@code NativeBytes.of(address, size, ...)} view and a global-arena buffer have no scope to
   * check ({@code scoped == null}), so coercion still passes them through unchecked, and across
   * threads.
   */
  @Test
  void unscopedNativeBytesViewsAreUncheckedAcrossThreads() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    long address;
    try (Arena arena = Arena.ofConfined()) {
      address = arena.allocate(16).address();
    }
    NativeBytes view = NativeBytes.of(address, 16, true);
    assertEquals(address, coercion.execute(view));
    NativeBytes global = NativeBytes.of(Arena.global().allocate(16, 8), true);
    AtomicReference<Throwable> error = new AtomicReference<>();
    Thread other =
        new Thread(() -> {
          try {
            assertEquals(address, coercion.execute(view));
            assertEquals(global.address(), coercion.execute(global));
          } catch (Throwable t) {
            error.set(t);
          }
        });
    other.start();
    other.join();
    assertNull(error.get());
  }
}
