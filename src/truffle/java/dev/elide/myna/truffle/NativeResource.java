// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static java.util.Objects.requireNonNull;

import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.InvalidArrayIndexException;
import com.oracle.truffle.api.interop.TruffleObject;
import com.oracle.truffle.api.interop.UnknownIdentifierException;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import com.oracle.truffle.api.library.ExportLibrary;
import com.oracle.truffle.api.library.ExportMessage;
import java.lang.ref.Cleaner;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;

/**
 * A guest-visible owner of one unique native allocation declared with Myna's {@code resource}
 * contract. It is an interop pointer while open, closes exactly once (explicitly, through its
 * {@code close} member, or through an optional {@link Cleaner}), and refuses access from any thread
 * other than its required thread when the resource is confined.
 *
 * <p>Release never runs while a borrow of the resource is active on another thread only if the
 * consumer keeps to the confinement rule; shared resources rely on the native implementation's own
 * thread safety, exactly as the Native Image ownership API does.
 */
@ExportLibrary(InteropLibrary.class)
public final class NativeResource implements TruffleObject, AutoCloseable {
  /** Frees one allocation; called at most once per resource, never with the null address. */
  @FunctionalInterface
  public interface Destructor {
    void destroy(long address);
  }

  /**
   * Release state kept apart from the owner so a cleaner does not retain the referent.
   *
   * <p>{@link #holds} is {@link #RELEASED} once the allocation is freed. Until then its low bits
   * count the open resources created from this one, which keep it from closing, and {@link
   * #PENDING} records that a cleaner wanted to free it while it was still held: the last dependent
   * to go frees it then.
   */
  private static final class State implements Runnable {
    static final int RELEASED = -1;
    static final int REUSING = -2;
    static final int PENDING = 1 << 30;
    private static final State[] NONE = {};

    final long address;
    final Destructor destructor;
    final State[] parents;
    final AtomicInteger holds = new AtomicInteger();

    /** What must stay reachable while the allocation lives; dropped when it is freed. */
    volatile @Nullable Object kept;

    /** Borrows the create made this resource with and the native side keeps; ended once freed. */
    volatile @Nullable Borrow @Nullable [] borrows;

    State(
        long address,
        Destructor destructor,
        State[] parents,
        @Nullable Object kept,
        @Nullable Borrow @Nullable [] borrows) {
      this.address = address;
      this.destructor = destructor;
      this.parents = parents;
      this.kept = kept;
      this.borrows = borrows;
    }

    boolean released() {
      return holds.get() < 0;
    }

    /** Keeps this resource open for a dependent; fails once it is released or abandoned. */
    boolean hold() {
      while (true) {
        int value = holds.get();
        if (value < 0 || (value & PENDING) != 0) return false;
        if (holds.compareAndSet(value, value + 1)) return true;
      }
    }

    /** Ends one dependent's hold, freeing a resource whose cleaner was waiting for it. */
    void unhold() {
      while (true) {
        int value = holds.get();
        if (value == (PENDING | 1)) {
          if (holds.compareAndSet(value, RELEASED)) {
            destroy();
            return;
          }
        } else if (holds.compareAndSet(value, value - 1)) {
          return;
        }
      }
    }

    /** An explicit close: frees unless held, and returns how many dependents hold it open. */
    int close() {
      while (true) {
        int value = holds.get();
        if (value == RELEASED) return 0;
        int dependents = value & ~PENDING;
        if (dependents > 0) return dependents;
        if (holds.compareAndSet(value, RELEASED)) {
          destroy();
          return 0;
        }
      }
    }

    /** The cleaner's release: frees now, or leaves it to the last dependent. */
    @Override
    public void run() {
      while (true) {
        int value = holds.get();
        if (value == RELEASED) return;
        if ((value & ~PENDING) > 0) {
          if (holds.compareAndSet(value, value | PENDING)) return;
        } else if (holds.compareAndSet(value, RELEASED)) {
          destroy();
          return;
        }
      }
    }

    static void end(@Nullable Borrow @Nullable [] borrows) {
      if (borrows != null) for (@Nullable Borrow borrow : borrows) if (borrow != null) borrow.end();
    }

    /**
     * Runs once, whichever of close, the cleaner or the last dependent gets here: the native side
     * may use what it holds until its destroy returns, so the held borrows end only afterwards.
     * Behind a boundary: releasing parents recurses through this method, which partial evaluation
     * of a compiled close (a destroy cell, a guest {@code close}) would otherwise inline without
     * end.
     */
    @TruffleBoundary
    private void destroy() {
      try {
        destructor.destroy(address);
      } finally {
        releaseStorage();
      }
    }

    @TruffleBoundary
    private void releaseStorage() {
      // A struct the resource lived in is freed with it; anything else kept is just dropped.
      Object memory = kept;
      kept = null;
      if (memory instanceof NativeStruct struct) struct.free();
      @Nullable Borrow @Nullable [] held = borrows;
      borrows = null;
      RuntimeException failure = null;
      try {
        end(held);
      } catch (RuntimeException e) {
        failure = e;
      } finally {
        for (State parent : parents) {
          try {
            parent.unhold();
          } catch (RuntimeException e) {
            if (failure == null) failure = e;
            else failure.addSuppressed(e);
          }
        }
      }
      if (failure != null) throw failure;
    }
  }

  private static final String CLOSE = "close";

  private final String type;
  private final State state;
  private final @Nullable Thread requiredThread;

  /**
   * @param type the resource's declared name, for diagnostics
   * @param address the live allocation; zero is rejected
   * @param destructor the seam's destroy function
   * @param requiredThread the only thread that may access or close a confined resource; null for a
   *     shared resource
   */
  public NativeResource(
      String type, long address, Destructor destructor, @Nullable Thread requiredThread) {
    this(type, address, destructor, requiredThread, null);
  }

  /**
   * A resource created from other resources, which it keeps open until it is closed itself.
   *
   * @param hold what {@link #hold} returned for the resources this one was created from; the new
   *     resource takes it over and gives it up when it is released
   */
  public NativeResource(
      String type,
      long address,
      Destructor destructor,
      @Nullable Thread requiredThread,
      @Nullable Object hold) {
    this(type, address, destructor, requiredThread, hold, null);
  }

  /**
   * A resource that lives in memory the runtime owns: a struct initialized in place.
   *
   * @param kept what must stay reachable until the resource is released: the {@link NativeStruct}
   *     the resource lives in, which the resource frees once its destroy has returned
   */
  public NativeResource(
      String type,
      long address,
      Destructor destructor,
      @Nullable Thread requiredThread,
      @Nullable Object hold,
      @Nullable Object kept) {
    this(type, address, destructor, requiredThread, hold, kept, (Borrow[]) null);
  }

  /**
   * A resource whose create keeps buffers it was lent ({@code lifetime=resource:NAME} borrows).
   *
   * @param borrows the {@linkplain Borrow#keep() kept} borrows, which this resource ends exactly
   *     once, after its destroy has returned; null or absent elements are allowed
   */
  // Unannotated callers can violate the destructor contract. End their borrows before rejecting it.
  @SuppressWarnings("RedundantNullCheck")
  public NativeResource(
      String type,
      long address,
      Destructor destructor,
      @Nullable Thread requiredThread,
      @Nullable Object hold,
      @Nullable Object kept,
      @Nullable Borrow @Nullable ... borrows) {
    if (address == 0 || destructor == null) {
      // Nothing was adopted, so nothing keeps the borrows: they end here.
      State.end(borrows);
      throw new IllegalArgumentException(address == 0 ? "null " + type : "missing destructor");
    }
    this.type = type;
    this.state =
        new State(address, destructor, hold == null ? State.NONE : (State[]) hold, kept, borrows);
    this.requiredThread = requiredThread;
  }

  /**
   * Keeps every open resource among {@code candidates} from closing, for a native call that may
   * retain their handles in what it creates. Values that are not resources are ignored. The result
   * goes to the created resource's constructor, or to {@link #release} when nothing was created.
   *
   * @throws NativeCellException if one of the resources is already closed; nothing stays held
   */
  @TruffleBoundary
  public static Object hold(@Nullable Object... candidates) {
    int count = 0;
    for (Object candidate : candidates) if (candidate instanceof NativeResource) count++;
    State[] held = new State[count];
    int next = 0;
    for (Object candidate : candidates) {
      if (!(candidate instanceof NativeResource resource)) continue;
      if (!resource.state.hold()) {
        NativeCellException closed = NativeCellException.of(null, resource.type, " is closed");
        for (int i = 0; i < next; i++) {
          try {
            held[i].unhold();
          } catch (RuntimeException e) {
            closed.addSuppressed(e);
          }
        }
        throw closed;
      }
      held[next++] = resource.state;
    }
    return held;
  }

  /**
   * Destroys a resource a create cell made when ending one of the call's borrows then failed (a
   * writable copy that could not be written back), and returns {@code failure} for the cell to
   * throw: the guest never receives the owner, so nothing else would release it. Closing releases
   * its parent holds and anything it keeps, as a failed create leaves nothing held. A failure of
   * the destroy itself is added to {@code failure} as suppressed. {@code created} is null when the
   * call made nothing, or failed before it did.
   */
  @TruffleBoundary
  public static RuntimeException closeAfterFailure(
      @Nullable NativeResource created, RuntimeException failure) {
    closeOnFailure(created, failure);
    return failure;
  }

  /** Keep the original guest exception or control transfer even if destruction also fails. */
  @TruffleBoundary
  @SuppressWarnings("ReferenceEquality") // Throwable.addSuppressed checks identity.
  public static void closeOnFailure(@Nullable AutoCloseable created, Throwable failure) {
    if (created != null)
      try {
        created.close();
      } catch (Exception | Error destroy) {
        // Throwable forbids self-suppression even when equals is overridden.
        if (destroy != failure) failure.addSuppressed(destroy);
      }
  }

  /** Gives up a {@link #hold} that no created resource took over. */
  @TruffleBoundary
  public static void release(Object hold) {
    RuntimeException failure = null;
    for (State state : (State[]) hold) {
      try {
        state.unhold();
      } catch (RuntimeException e) {
        if (failure == null) failure = e;
        else failure.addSuppressed(e);
      }
    }
    if (failure != null) throw failure;
  }

  public String type() {
    return type;
  }

  public @Nullable Thread requiredThread() {
    return requiredThread;
  }

  public boolean isClosed() {
    return state.released();
  }

  private boolean accessible() {
    return requiredThread == null || requiredThread == Thread.currentThread();
  }

  void checkThread() {
    if (!accessible()) throw wrongThread();
  }

  /** Reserve a confined owner after argument coercion, immediately before native replacement. */
  public void beginReuse() {
    checkThread();
    if (requiredThread == null || !state.holds.compareAndSet(0, State.REUSING))
      throw unavailableForReuse();
  }

  @TruffleBoundary
  private NativeCellException unavailableForReuse() {
    return NativeCellException.of(
        null, type, " must be open, confined, and exclusively owned for reuse");
  }

  /** Complete a replacement. The provider already consumed the old allocation on failure. */
  public void endReuse(boolean live) {
    checkThread();
    if (!state.holds.compareAndSet(State.REUSING, live ? 0 : State.RELEASED))
      throw unavailableForReuse();
    if (!live) state.releaseStorage();
  }

  /** The live address; fails after close or from a foreign thread. */
  public long address() {
    checkThread();
    if (isClosed()) {
      CompilerDirectives.transferToInterpreter();
      throw NativeCellException.of(null, type, " is closed");
    }
    return state.address;
  }

  /**
   * Releases the allocation exactly once. A second close is a no-op.
   *
   * @throws NativeCellException if resources created from this one are still open: the native side
   *     may still use it through them, so they are closed first
   */
  @Override
  public void close() {
    checkThread();
    if (state.holds.get() == State.REUSING) throw unavailableForReuse();
    int dependents = state.close();
    if (dependents > 0) throw held(dependents);
  }

  @TruffleBoundary
  private NativeCellException held(int dependents) {
    return NativeCellException.of(
        null,
        type,
        " is held open by ",
        dependents,
        " resource(s) created from it; close them first");
  }

  /**
   * Registers release with a cleaner, for shared resources only: a cleaner thread cannot honor a
   * confined resource's thread. Explicit close still wins; the cleaner then finds nothing to do.
   */
  public Cleaner.Cleanable registerCleanup(Cleaner cleaner) {
    if (requiredThread != null)
      throw new IllegalStateException("confined " + type + " cannot be released by a cleaner");
    return cleaner.register(this, state);
  }

  @TruffleBoundary
  private NativeCellException wrongThread() {
    return NativeCellException.of(
        null,
        type,
        " is confined to ",
        requireNonNull(requiredThread).getName(),
        "; accessed from ",
        Thread.currentThread().getName());
  }

  @ExportMessage
  boolean isPointer() {
    return accessible() && !isClosed();
  }

  @ExportMessage
  long asPointer() throws UnsupportedMessageException {
    if (!isPointer()) throw UnsupportedMessageException.create();
    return state.address;
  }

  @ExportMessage
  boolean hasMembers() {
    return true;
  }

  @ExportMessage
  Object getMembers(@SuppressWarnings("unused") boolean includeInternal) {
    return Members.INSTANCE;
  }

  @ExportMessage
  boolean isMemberInvocable(String member) {
    return CLOSE.equals(member);
  }

  @ExportMessage
  Object invokeMember(String member, Object[] arguments) throws UnknownIdentifierException {
    if (!CLOSE.equals(member)) throw UnknownIdentifierException.create(member);
    if (arguments.length != 0) throw NativeCellException.arity(CLOSE, 0, arguments.length, null);
    close();
    return NativeVoid.INSTANCE;
  }

  @Override
  public String toString() {
    return type + (isClosed() ? "(closed)" : "(0x" + Long.toHexString(state.address) + ")");
  }

  /** The member names of every resource. */
  @ExportLibrary(InteropLibrary.class)
  static final class Members implements TruffleObject {
    static final Members INSTANCE = new Members();

    @ExportMessage
    boolean hasArrayElements() {
      return true;
    }

    @ExportMessage
    long getArraySize() {
      return 1;
    }

    @ExportMessage
    boolean isArrayElementReadable(long index) {
      return index == 0;
    }

    @ExportMessage
    Object readArrayElement(long index) throws InvalidArrayIndexException {
      if (index != 0) throw InvalidArrayIndexException.create(index);
      return CLOSE;
    }
  }
}
