---
title: "Batch"
description: "A batch of buffers lent to one call (borrow F SOURCES lengths=… count=…): the pointer array at address(), followed by the length array, for length() elements, and whatever must be undone once the call returns."
kind: "class"
id: "dev.elide.myna.truffle.Batch"
module: "Myna"
---

# ◆ Batch

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Batch implements AutoCloseable
```

Inheritance: `Object` > `Batch`

Implements: `AutoCloseable`

A batch of buffers lent to one call (`borrow F SOURCES lengths=… count=…`): the pointer array at [`address()`](Batch.md#address%28%29), followed by the length array, for [`length()`](Batch.md#length%28%29) elements, and whatever must be undone once the call returns. [`BatchCoercion`](BatchCoercion.md) fills it.

Both arrays take `16 * count` bytes of the current thread's scratch stack, and the elements' scratch copies stack above them, so [`release()`](Batch.md#release%28%29) pops them all at once; arrays too large for the stack take a confined arena of their own, as a large copy does. Pins and arena copies of elements are kept in an array made only when the first such element arrives, the one allocation lending needs beyond the pins and copies themselves, and are undone in reverse.

Like a [`Borrow`](Borrow.md), a batch that a compiled cell acquires and releases is not allocated: nothing on its paths passes it to code that partial evaluation does not inline.

## Methods

### address()
<a id="address()"></a>`public long address()`. The address of the pointer array; `0` for the empty batch. Cite: `dev/elide/myna/truffle/Batch.html#address()`

### length()
<a id="length()"></a>`public long length()`. The number of elements. Cite: `dev/elide/myna/truffle/Batch.html#length()`

### lengths()
<a id="lengths()"></a>`public long lengths()`. The address of the length array: `length()` lengths after the pointers. Cite: `dev/elide/myna/truffle/Batch.html#lengths()`

### recheck(Node)
<a id="recheck(com.oracle.truffle.api.nodes.Node)"></a>`public void recheck(@Nullable Node location)`. `Myna · dev.elide.myna.truffle.Batch#recheck(com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` Validates, right before the call and after every element has been coerced, that each segment lent in place is still open and confined to this thread. Cite: `dev/elide/myna/truffle/Batch.html#recheck(com.oracle.truffle.api.nodes.Node)`
Coercing a later element can run guest code (an array's element reads, a string's or buffer's messages), which could close an earlier element's arena on this very thread; once this check passes, nothing can until the call returns, since the import is a native leaf, which cannot call back, and no other thread can close a confined arena.
A batch with nothing lent in place costs one branch.
Throws: `NativeCellException` (unchecked): if a segment was closed or is no longer confined to this thread; the cell's `finally` then releases the batch, and the call never happens.

### release()
<a id="release()"></a>`public void release()`. Ends the batch: unpins and frees its elements in reverse, then pops its scratch region and frees any arena its arrays took. Cite: `dev/elide/myna/truffle/Batch.html#release()`
Idempotent.
Throws: `IllegalStateException` (unchecked): if the batch is released out of order or on another thread than the one that lent it; the batch and the stack are left as they were.

### close()
<a id="close()"></a>`public void close()`. Ends this borrow, preserving any primary failure under try-with-resources. Cite: `dev/elide/myna/truffle/Batch.html#close()`
Overrides `close()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
