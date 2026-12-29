// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.truffle;

import static java.util.Objects.requireNonNull;

import com.oracle.truffle.api.CompilerDirectives.TruffleBoundary;
import com.oracle.truffle.api.nodes.Node;
import java.lang.foreign.MemorySegment;
import org.jspecify.annotations.Nullable;

/**
 * A batch of buffers lent to one call ({@code borrow F SOURCES lengths=… count=…}): the pointer
 * array at {@link #address()}, followed by the length array, for {@link #length()} elements, and
 * whatever must be undone once the call returns. {@link BatchCoercion} fills it.
 *
 * <p>Both arrays take {@code 16 * count} bytes of the current thread's scratch stack, and the
 * elements' scratch copies stack above them, so {@link #release()} pops them all at once; arrays
 * too large for the stack take a confined arena of their own, as a large copy does. Pins and arena
 * copies of elements are kept in an array made only when the first such element arrives, the one
 * allocation lending needs beyond the pins and copies themselves, and are undone in reverse.
 *
 * <p>Like a {@link Borrow}, a batch that a compiled cell acquires and releases is not allocated:
 * nothing on its paths passes it to code that partial evaluation does not inline.
 */
public final class Batch implements AutoCloseable {
  /** The scratch stack, whose top the batch pops back to {@link #mark} on release. */
  private Borrow.@Nullable Scratch scratch;

  /** The memory the arrays are in: the scratch block, or {@link #arrays}' segment. */
  private @Nullable MemorySegment block;

  private long address;

  /** Where the arrays start in {@link #block}. */
  private long offset;

  private int count;
  private long mark;

  /** Where the stack's top must be on release: the end of the last element's scratch copy. */
  private long top;

  /** The arena of arrays too large for the scratch stack; {@code null} otherwise. */
  private Borrow.@Nullable Copy arrays;

  /** The pins and arena copies of elements, by index; {@code null} until the first one. */
  private @Nullable Object @Nullable [] owners;

  private boolean released;

  /**
   * The scoped segments a cell lent in place, which {@link #recheck} validates again once every
   * element has been coerced: the first in a field, any others in an array made only for a second
   * one.
   */
  private @Nullable MemorySegment inPlace;

  private MemorySegment @Nullable [] moreInPlace;
  private int moreCount;

  /** The empty batch until {@link #reserve} fills it: null arrays with count zero. */
  Batch() {}

  /** The address of the pointer array; {@code 0} for the empty batch. */
  public long address() {
    if (inPlace != null) recheck(null);
    return address;
  }

  /** The number of elements. */
  public long length() {
    return count;
  }

  /** The address of the length array: {@link #length()} lengths after the pointers. */
  public long lengths() {
    return count == 0 ? 0 : address + 8L * count;
  }

  /**
   * Reserves the arrays of {@code count} elements; see the class comment. The {@code int} fit and
   * budget bound ({@link BatchCoercion#MAX_COUNT}) are checked before this is called. The only
   * throwing step is the native allocation, so {@code count} (and every field) is set only after it
   * completes: a failed {@code reserve} leaves the batch empty, and {@link #release} is then a safe
   * no-op, which is why {@code execute} calls this inside its release-guarded {@code try}.
   */
  void reserve(int count) {
    long size = 16L * count;
    Borrow.Scratch scratch = Borrow.Scratch.region(size);
    if (scratch != null) {
      long start = scratch.top - Borrow.Scratch.reservation(size);
      this.count = count;
      this.scratch = scratch;
      this.block = scratch.block;
      this.offset = start;
      this.address = scratch.base + start;
      this.mark = start;
    } else {
      scratch = Borrow.Scratch.current();
      Borrow.Copy arrays = Borrow.Copy.region(size);
      this.count = count;
      this.scratch = scratch;
      this.arrays = arrays;
      this.block = arrays.segment;
      this.offset = 0;
      this.address = arrays.address;
      this.mark = scratch.top;
    }
    this.top = requireNonNull(scratch).top;
  }

  /** Writes element {@code index}: its address and its length, 8 bytes wide or 4. */
  private void put(int index, long elementAddress, long elementLength, boolean wide) {
    long base = address - offset;
    Memory.putLong(base, requireNonNull(block), offset + 8L * index, elementAddress);
    if (wide)
      Memory.putLong(base, requireNonNull(block), offset + 8L * count + 8L * index, elementLength);
    else
      Memory.putInt(
          base, requireNonNull(block), offset + 8L * count + 4L * index, (int) elementLength);
  }

  /**
   * Takes over element {@code index}, which {@code element} has just lent: a scratch copy pops with
   * the batch, and a pin or an arena copy is kept until release.
   */
  void absorb(int index, Borrow element, boolean wide) {
    put(index, element.address(), element.length(), wide);
    Object owner = element.handOver();
    if (owner != null) own(index, owner);
    top = requireNonNull(scratch).top;
  }

  /**
   * Takes over element {@code index}: {@code length} bytes the scratch stack holds at {@code at}.
   */
  void absorbScratch(int index, long at, long length, boolean wide) {
    put(index, at, length, wide);
    top = requireNonNull(scratch).top;
  }

  /** Takes over element {@code index}: an arena copy of its own. */
  void absorbCopy(int index, Borrow.Copy copy, long length, boolean wide) {
    put(index, copy.address, length, wide);
    own(index, copy);
  }

  /** Records a segment lent in place, for {@link #recheck}. */
  void lentInPlace(MemorySegment segment) {
    if (inPlace == null) {
      inPlace = segment;
      return;
    }
    MemorySegment[] more = moreInPlace;
    if (more == null) moreInPlace = more = new MemorySegment[count];
    more[moreCount++] = segment;
  }

  /**
   * Validates, right before the call and after every element has been coerced, that each segment
   * lent in place is still open and confined to this thread. Coercing a later element can run guest
   * code (an array's element reads, a string's or buffer's messages), which could close an earlier
   * element's arena on this very thread; once this check passes, nothing can until the call
   * returns, since the import is a native leaf, which cannot call back, and no other thread can
   * close a confined arena. A batch with nothing lent in place costs one branch.
   *
   * @throws NativeCellException if a segment was closed or is no longer confined to this thread;
   *     the cell's {@code finally} then releases the batch, and the call never happens
   */
  public void recheck(@Nullable Node location) {
    MemorySegment segment = inPlace;
    if (segment == null) return;
    if (!open(segment)) throw closed(location);
    MemorySegment[] more = moreInPlace;
    for (int i = 0; i < moreCount; i++) if (!open(requireNonNull(more)[i])) throw closed(location);
  }

  @TruffleBoundary
  private static boolean open(MemorySegment segment) {
    return segment.scope().isAlive() && segment.isAccessibleBy(Thread.currentThread());
  }

  @TruffleBoundary
  private static NativeCellException closed(@Nullable Node location) {
    return NativeCellException.of(
        location,
        "borrowed native buffer's arena was closed before the call: a batch element lent in"
            + " place was closed while later elements were coerced");
  }

  private void own(int index, Object owner) {
    var owners = this.owners;
    if (owners == null) this.owners = owners = new Object[count];
    owners[index] = owner;
  }

  /**
   * Ends the batch: unpins and frees its elements in reverse, then pops its scratch region and
   * frees any arena its arrays took. Idempotent.
   *
   * @throws IllegalStateException if the batch is released out of order or on another thread than
   *     the one that lent it; the batch and the stack are left as they were
   */
  public void release() {
    try {
      if (released || count == 0) return;
      Borrow.Scratch scratch = requireNonNull(this.scratch);
      scratch.check((int) mark, top);
      released = true;
      try {
        var owners = this.owners;
        if (owners != null)
          for (int i = owners.length - 1; i >= 0; i--) {
            Object owner = owners[i];
            if (owner instanceof Borrow.Copy copy) Borrow.Copy.release(copy, null, null);
            else if (owner != null) Borrow.Pins.unpin(owner);
          }
      } finally {
        scratch.top = mark;
        if (arrays != null) Borrow.Copy.release(arrays, null, null);
      }
    } finally {
      java.lang.ref.Reference.reachabilityFence(this);
    }
  }

  /** Ends this borrow, preserving any primary failure under try-with-resources. */
  @Override
  public void close() {
    release();
  }
}
