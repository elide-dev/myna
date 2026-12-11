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
 * Extends {@link PointerCoercionDanglingReproTest} to the empty-buffer case: a zero-length {@link
 * NativeBytes} over a confined arena still has a real, closeable scope, so coercing it as a plain
 * pointer parameter must be lifetime-checked just as a non-empty buffer is, surfacing a closed or
 * foreign arena as a guest-catchable {@link NativeCellException} instead of leaking the buffer's
 * real (dangling) address.
 *
 * <p>Before the fix, {@link NativeBytes#scoped} was {@code null} for any empty buffer, so {@link
 * PointerCoercion} — which gated its lifetime check on {@code bytes.scoped != null} — skipped the
 * check for an empty confined buffer, and {@code asPointer()} then returned the buffer's real
 * address, even after the arena was closed or from a non-owning thread.
 */
class PointerCoercionEmptyDanglingTest {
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

  /** A non-empty buffer fails the same way: the sanity check that the empty cases must match. */
  @Test
  void sanityNonEmptyThrowsAfterClose() {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena arena = Arena.ofConfined();
    MemorySegment segment = arena.allocate(16);
    NativeBytes bytes = NativeBytes.of(segment, true);
    arena.close();
    assertScopeFailure(
        coerceFailing(coercion, bytes),
        IllegalStateException.class,
        "native buffer's arena is closed");
  }

  /** An empty buffer coerced while its confined arena is open hands back its real address. */
  @Test
  void emptyScopedNativeBytesCoercesToItsAddressWhileOpen() {
    var coercion = new PointerCoercion("f", "p", false, false);
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = arena.allocate(0);
      // A confined arena returns a non-null address even for zero bytes; the coercion lends it.
      assertNotEquals(0, segment.address());
      NativeBytes bytes = NativeBytes.of(segment, true);
      assertEquals(segment.address(), coercion.execute(bytes));
    }
  }

  /** After the arena closes, an empty buffer coerces to a failure, not a dangling address. */
  @Test
  void emptyScopedNativeBytesCoercionFailsAfterArenaClose() {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena arena = Arena.ofConfined();
    MemorySegment segment = arena.allocate(0);
    NativeBytes bytes = NativeBytes.of(segment, true);
    arena.close();
    assertScopeFailure(
        coerceFailing(coercion, bytes),
        IllegalStateException.class,
        "native buffer's arena is closed");
    // The same object's buffer messages fail identically: a readBuffer of zero bytes at offset 0
    // still reaches the scope check, which an empty confined buffer now carries.
    NativeCellException messageFailure =
        assertThrows(
            NativeCellException.class, () -> INTEROP.readBuffer(bytes, 0, new byte[0], 0, 0));
    assertEquals("native buffer's arena is closed", messageFailure.getMessage());
  }

  /**
   * A confined arena's empty buffer, coerced from another thread, fails like the bytes/borrow path.
   */
  @Test
  void emptyScopedNativeBytesCoercionFailsFromTheWrongThread() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena arena = Arena.ofConfined();
    MemorySegment segment = arena.allocate(0);
    NativeBytes bytes = NativeBytes.of(segment, true);
    AtomicReference<NativeCellException> coercionFailure = new AtomicReference<>();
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
            try {
              INTEROP.readBuffer(bytes, 0, new byte[0], 0, 0);
            } catch (NativeCellException e) {
              messageFailure.set(e);
            }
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
    assertNotNull(messageFailure.get());
    assertEquals("native buffer is confined to another thread", messageFailure.get().getMessage());
  }

  /**
   * A shared arena's empty buffer is checkable from any thread while open, then fails after close
   * on any thread.
   */
  @Test
  void emptySharedArenaCoercionFailsAfterCloseOnAnotherThread() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    Arena shared = Arena.ofShared();
    MemorySegment segment = shared.allocate(0);
    assertNotEquals(0, segment.address());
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
    assertScopeFailure(
        coercionFailure.get(), IllegalStateException.class, "native buffer's arena is closed");
  }

  /**
   * An empty address view and an empty global-arena buffer have no scope to check, so coercion
   * still passes them through unchecked, and across threads — no regression for unscoped views.
   */
  @Test
  void emptyUnscopedNativeBytesViewsAreUncheckedAcrossThreads() throws Exception {
    var coercion = new PointerCoercion("f", "p", false, false);
    long address;
    try (Arena arena = Arena.ofConfined()) {
      address = arena.allocate(16).address();
    }
    NativeBytes view = NativeBytes.of(address, 0, true);
    assertEquals(address, coercion.execute(view));
    NativeBytes global = NativeBytes.of(Arena.global().allocate(0), true);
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
