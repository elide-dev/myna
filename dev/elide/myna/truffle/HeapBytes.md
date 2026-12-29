---
title: "HeapBytes"
description: "A guest buffer over a Java byte[], for languages without native memory."
kind: "class"
id: "dev.elide.myna.truffle.HeapBytes"
module: "Myna"
---

# ◆ HeapBytes

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class HeapBytes implements TruffleObject
```

Inheritance: `Object` > `HeapBytes`

Implements: `TruffleObject`

A guest buffer over a Java `byte[]`, for languages without native memory. Cells pin it for the call in a Native Image when it is large, and copy it otherwise; see [`Borrow`](Borrow.md). It is not an interop pointer: a heap address must never reach native code unpinned.

## Constructors

### HeapBytes(byte[], boolean)
<a id="&lt;init&gt;(byte[],boolean)"></a>`public HeapBytes(byte[] array, boolean writable)`. `Myna · dev.elide.myna.truffle.HeapBytes#<init>(byte[],boolean)` `array · @NullMarked on package dev.elide.myna.truffle` Parameters: `array` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/HeapBytes.html#<init>(byte[],boolean)`

## Methods

### array()
<a id="array()"></a>`public byte[] array()`. `Myna · dev.elide.myna.truffle.HeapBytes#array()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/HeapBytes.html#array()`

### isWritable()
<a id="isWritable()"></a>`public boolean isWritable()`. Cite: `dev/elide/myna/truffle/HeapBytes.html#isWritable()`

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.HeapBytes#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/HeapBytes.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
