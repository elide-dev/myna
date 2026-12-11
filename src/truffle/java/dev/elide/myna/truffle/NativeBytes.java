// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import com.oracle.truffle.api.HostCompilerDirectives;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.interop.InvalidBufferOffsetException;
import com.oracle.truffle.api.interop.TruffleObject;
import com.oracle.truffle.api.interop.UnsupportedMessageException;
import com.oracle.truffle.api.library.ExportLibrary;
import com.oracle.truffle.api.library.ExportMessage;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteOrder;

/**
 * A zero-copy guest buffer over native memory: an interop buffer and an interop pointer at once.
 * Cells lend its address directly. The caller keeps the memory alive for as long as the object is
 * reachable from guest code; this object does not own or free it.
 *
 * <p>Every buffer message checks the segment's scope before it touches the memory, in both
 * runtimes, and fails with a guest error, a {@link NativeCellException} that guest code can catch:
 * once the arena is closed, or on a thread other than a confined arena's owner. Its cause is the
 * exception the segment's own accessors throw for the same access ({@link IllegalStateException},
 * {@link WrongThreadException}). A Native Image reads and writes through word operations, which
 * check nothing themselves, so this check is what keeps a guest from touching the memory of a
 * closed confined arena there. It is a check, not a hold: it does not protect a shared arena closed
 * by another thread (in compiled code one check may cover a whole loop of reads), so the caller
 * keeps a shared arena open while guest code can reach the buffer. Memory viewed through {@link
 * #of(long, long, boolean)} and the global arena have no scope to check.
 */
@ExportLibrary(InteropLibrary.class)
public final class NativeBytes implements TruffleObject {
  static {
    if (ByteOrder.nativeOrder() != ByteOrder.LITTLE_ENDIAN)
      throw new ExceptionInInitializerError("Myna targets are little-endian");
  }

  private final MemorySegment segment;
  private final boolean writable;

  // Read once: compiled code lends these without a call through the segment interface.
  private final long address;
  private final long size;

  /**
   * The segment an FFM downcall holds for the call, or {@code null} when it holds nothing: an empty
   * buffer, which lends the dummy address, or the global scope, which is never closed and confined
   * to no thread. The borrow paths substitute the dummy address for an empty buffer, so this stays
   * {@code null} for one; {@link #scope} still carries a confined buffer's scope regardless of
   * size, so a lifetime check (as {@link PointerCoercion} makes) surfaces a closed or foreign arena
   * instead of leaking the buffer's real address.
   */
  final MemorySegment scoped;

  /**
   * The segment's scope, which buffer messages and {@link #checkScope()} check before every access,
   * or {@code null} for the global scope (and an address view), which has nothing to check. Held
   * here so compiled code reads its state without first loading it from the segment. Unlike {@link
   * #scoped} this is set for any non-global scope, including an empty buffer's, so an empty buffer
   * over a confined arena is still lifetime-checked when coerced as a pointer parameter.
   */
  private final MemorySegment.Scope scope;

  /** Whether {@link #scope} is confined to one thread, so a message checks the thread as well. */
  private final boolean confined;

  /**
   * A confined arena's owner when it made this buffer (the usual case), so a message compares
   * threads without loading the scope's owner; otherwise {@code null}, and a confined message asks
   * the segment. The scope already holds its owner, so this retains nothing new.
   */
  private final Thread owner;

  /** A thread that is never started, so no arena is confined to it; created on first use. */
  private static Thread unowned;

  private NativeBytes(MemorySegment segment, boolean writable) {
    this.segment = segment;
    this.writable = writable;
    this.address = segment.address();
    this.size = segment.byteSize();
    // A scope to check is any scope other than the global one, which is never closed and confined
    // to no thread. Empty buffers keep scoped null — their borrow paths lend the dummy address and
    // an FFM downcall holds nothing — but they still carry scope, confined and owner from the real
    // segment scope, so a lifetime check surfaces a closed or foreign arena instead of leaking the
    // buffer's real address.
    boolean checkable = !segment.scope().equals(Arena.global().scope());
    this.scoped = size != 0 && checkable ? segment : null;
    this.scope = checkable ? segment.scope() : null;
    this.confined = checkable && !segment.isAccessibleBy(unowned());
    Thread current = Thread.currentThread();
    this.owner = confined && segment.isAccessibleBy(current) ? current : null;
  }

  /** Only a confined segment is inaccessible to some thread: no other scope has an owner. */
  private static Thread unowned() {
    Thread thread = unowned;
    // A benign race: any thread that never starts will do.
    if (thread == null) unowned = thread = newUnowned();
    return thread;
  }

  /**
   * A new thread that is never started. It does not inherit inheritable thread-locals, so it keeps
   * no values of whichever thread first made a confined buffer. Created at run time, on first use,
   * so it is not part of an image heap unless a buffer is made at build time, where a thread that
   * has not started is allowed.
   */
  static Thread newUnowned() {
    Thread thread = Thread.ofPlatform().inheritInheritableThreadLocals(false).unstarted(() -> {});
    // Nor the creating thread's context class loader, which would otherwise stay reachable.
    thread.setContextClassLoader(null);
    return thread;
  }

  /**
   * Views {@code size} bytes at {@code address}; the caller vouches for the extent and for the
   * memory staying valid, so no call checks a scope for it.
   */
  public static NativeBytes of(long address, long size, boolean writable) {
    if (address == 0 && size != 0) throw new IllegalArgumentException("null buffer address");
    if (size < 0) throw new IllegalArgumentException("negative buffer size");
    return new NativeBytes(MemorySegment.ofAddress(address).reinterpret(size), writable);
  }

  /** Views a native segment; its scope governs validity. Heap segments are rejected. */
  public static NativeBytes of(MemorySegment segment, boolean writable) {
    if (!segment.isNative()) throw new IllegalArgumentException("native segment required");
    return new NativeBytes(segment, writable && !segment.isReadOnly());
  }

  public long address() {
    return address;
  }

  public long size() {
    return size;
  }

  public boolean isWritable() {
    return writable;
  }

  public MemorySegment segment() {
    return segment;
  }

  @ExportMessage
  boolean isPointer() {
    return true;
  }

  @ExportMessage
  long asPointer() {
    return address;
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
    return size;
  }

  private void check(long offset, int width) throws InvalidBufferOffsetException {
    if (offset < 0 || offset > size - width)
      throw InvalidBufferOffsetException.create(offset, width);
    checkScope();
  }

  /**
   * Fails unless the current thread may access the memory now: its arena is open, and a confined
   * arena's owner is this thread. A global or address view has nothing to check ({@link #scope} is
   * {@code null}); a shared or automatic one loads its scope's state and branches; a confined one
   * also compares its owner with the current thread. Compiled code makes no call and allocates
   * nothing unless the check fails, a branch it lays out as a slow path.
   */
  @HostCompilerDirectives.InliningCutoff
  void checkScope() {
    MemorySegment.Scope s = scope;
    if (s != null
        && CompilerDirectives.injectBranchProbability(
            CompilerDirectives.SLOWPATH_PROBABILITY, !(s.isAlive() && onOwner())))
      throw inaccessible(segment);
  }

  /** Whether the current thread may access a live scope: any thread unless it is confined. */
  private boolean onOwner() {
    if (!confined) return true;
    Thread known = owner;
    Thread current = Thread.currentThread();
    return known != null ? current == known : segment.isAccessibleBy(current);
  }

  /**
   * The guest error for an access the segment refuses, with the segment accessors' own exception
   * (the owner thread first, then liveness) as its cause.
   */
  @TruffleBoundary
  private static NativeCellException inaccessible(MemorySegment s) {
    if (!s.isAccessibleBy(Thread.currentThread()))
      return NativeCellException.memory(
          "native buffer is confined to another thread",
          new WrongThreadException("Attempted access outside owning thread"));
    return NativeCellException.memory(
        "native buffer's arena is closed", new IllegalStateException("Already closed"));
  }

  private void checkWrite(long offset, int width)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    if (!writable) throw UnsupportedMessageException.create();
    check(offset, width);
  }

  @ExportMessage
  byte readBufferByte(long offset) throws InvalidBufferOffsetException {
    check(offset, 1);
    return Memory.getByte(segment, offset);
  }

  @ExportMessage
  void writeBufferByte(long offset, byte value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 1);
    Memory.putByte(segment, offset, value);
  }

  @ExportMessage
  @TruffleBoundary
  void readBuffer(long offset, byte[] destination, int destinationOffset, int length)
      throws InvalidBufferOffsetException {
    if (length < 0) throw InvalidBufferOffsetException.create(offset, length);
    check(offset, 0);
    if (offset > size - length) throw InvalidBufferOffsetException.create(offset, length);
    MemorySegment.copy(
        segment, ValueLayout.JAVA_BYTE, offset, destination, destinationOffset, length);
  }

  @ExportMessage
  short readBufferShort(ByteOrder order, long offset) throws InvalidBufferOffsetException {
    check(offset, 2);
    return Memory.getShort(segment, order, offset);
  }

  @ExportMessage
  void writeBufferShort(ByteOrder order, long offset, short value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 2);
    Memory.putShort(segment, order, offset, value);
  }

  @ExportMessage
  int readBufferInt(ByteOrder order, long offset) throws InvalidBufferOffsetException {
    check(offset, 4);
    return Memory.getInt(segment, order, offset);
  }

  @ExportMessage
  void writeBufferInt(ByteOrder order, long offset, int value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 4);
    Memory.putInt(segment, order, offset, value);
  }

  @ExportMessage
  long readBufferLong(ByteOrder order, long offset) throws InvalidBufferOffsetException {
    check(offset, 8);
    return Memory.getLong(segment, order, offset);
  }

  @ExportMessage
  void writeBufferLong(ByteOrder order, long offset, long value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 8);
    Memory.putLong(segment, order, offset, value);
  }

  @ExportMessage
  float readBufferFloat(ByteOrder order, long offset) throws InvalidBufferOffsetException {
    check(offset, 4);
    return Memory.getFloat(segment, order, offset);
  }

  @ExportMessage
  void writeBufferFloat(ByteOrder order, long offset, float value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 4);
    Memory.putFloat(segment, order, offset, value);
  }

  @ExportMessage
  double readBufferDouble(ByteOrder order, long offset) throws InvalidBufferOffsetException {
    check(offset, 8);
    return Memory.getDouble(segment, order, offset);
  }

  @ExportMessage
  void writeBufferDouble(ByteOrder order, long offset, double value)
      throws InvalidBufferOffsetException, UnsupportedMessageException {
    checkWrite(offset, 8);
    Memory.putDouble(segment, order, offset, value);
  }

  @Override
  public String toString() {
    return "NativeBytes(0x" + Long.toHexString(segment.address()) + ", " + segment.byteSize() + ")";
  }
}
