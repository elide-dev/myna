---
title: "NativeBytes"
description: "A zero-copy guest buffer over native memory: an interop buffer and an interop pointer at once."
kind: "class"
id: "dev.elide.myna.truffle.NativeBytes"
module: "Myna"
---

# ◆ NativeBytes

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeBytes implements TruffleObject
```

Inheritance: `Object` > `NativeBytes`

Implements: `TruffleObject`

A zero-copy guest buffer over native memory: an interop buffer and an interop pointer at once. Cells lend its address directly. The caller keeps the memory alive for as long as the object is reachable from guest code; this object does not own or free it.

Every buffer message checks the segment's scope before it touches the memory, in both runtimes, and fails with a guest error, a [`NativeCellException`](NativeCellException.md) that guest code can catch: once the arena is closed, or on a thread other than a confined arena's owner. Its cause is the exception the segment's own accessors throw for the same access (`IllegalStateException`, `WrongThreadException`). A Native Image reads and writes through word operations, which check nothing themselves, so this check is what keeps a guest from touching the memory of a closed confined arena there. It is a check, not a hold: it does not protect a shared arena closed by another thread (in compiled code one check may cover a whole loop of reads), so the caller keeps a shared arena open while guest code can reach the buffer. Memory viewed through [`of(long, long, boolean)`](NativeBytes.md#of%28long,long,boolean%29) and the global arena have no scope to check.

## Methods

### of(long, long, boolean)
<a id="of(long,long,boolean)"></a>`public static NativeBytes of(long address, long size, boolean writable)`. `Myna · dev.elide.myna.truffle.NativeBytes#of(long,long,boolean)` `Returns · @NullMarked on package dev.elide.myna.truffle` Views `size` bytes at `address`; the caller vouches for the extent and for the memory staying valid, so no call checks a scope for it. Cite: `dev/elide/myna/truffle/NativeBytes.html#of(long,long,boolean)`
Returns `NativeBytes` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### of(MemorySegment, boolean)
<a id="of(java.lang.foreign.MemorySegment,boolean)"></a>`public static NativeBytes of(MemorySegment segment, boolean writable)`. `Myna · dev.elide.myna.truffle.NativeBytes#of(java.lang.foreign.MemorySegment,boolean)` `segment · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Views a native segment; its scope governs validity. Cite: `dev/elide/myna/truffle/NativeBytes.html#of(java.lang.foreign.MemorySegment,boolean)`
Heap segments are rejected.
Parameters: `segment` `MemorySegment` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeBytes` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### address()
<a id="address()"></a>`public long address()`. Cite: `dev/elide/myna/truffle/NativeBytes.html#address()`

### size()
<a id="size()"></a>`public long size()`. Cite: `dev/elide/myna/truffle/NativeBytes.html#size()`

### isWritable()
<a id="isWritable()"></a>`public boolean isWritable()`. Cite: `dev/elide/myna/truffle/NativeBytes.html#isWritable()`

### segment()
<a id="segment()"></a>`public MemorySegment segment()`. `Myna · dev.elide.myna.truffle.NativeBytes#segment()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `MemorySegment` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeBytes.html#segment()`

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.NativeBytes#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeBytes.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
