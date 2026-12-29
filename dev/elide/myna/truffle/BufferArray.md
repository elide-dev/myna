---
title: "BufferArray"
description: "A read-only interop array of guest values, for host code that calls a cell with a batch of buffers (borrow F SOURCES lengths=… count=…): any value a single buffer accepts, a HeapBytes, NativeBytes or string, or null where elements may be absent."
kind: "class"
id: "dev.elide.myna.truffle.BufferArray"
module: "Myna"
---

# ◆ BufferArray

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class BufferArray implements TruffleObject
```

Inheritance: `Object` > `BufferArray`

Implements: `TruffleObject`

A read-only interop array of guest values, for host code that calls a cell with a batch of buffers (`borrow F SOURCES lengths=… count=…`): any value a single buffer accepts, a [`HeapBytes`](HeapBytes.md), [`NativeBytes`](NativeBytes.md) or string, or `null` where elements may be absent. Guest languages pass their own arrays.

## Methods

### of(Object...)
<a id="of(java.lang.Object...)"></a>`public static BufferArray of(Object... elements)`. `Myna · dev.elide.myna.truffle.BufferArray#of(java.lang.Object...)` `elements · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` An array of `elements`, which it copies. Cite: `dev/elide/myna/truffle/BufferArray.html#of(java.lang.Object...)`
Parameters: `elements` `Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `BufferArray` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.BufferArray#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/BufferArray.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
