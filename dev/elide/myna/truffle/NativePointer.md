---
title: "NativePointer"
description: "A native address as an interop pointer."
kind: "class"
id: "dev.elide.myna.truffle.NativePointer"
module: "Myna"
---

# ◆ NativePointer

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativePointer implements TruffleObject
```

Inheritance: `Object` > `NativePointer`

Implements: `TruffleObject`

A native address as an interop pointer. Guest code never sees raw numbers as pointers unless a binding opts in; a cell returns this for every pointer-typed result and accepts it, or any other interop pointer, for pointer-typed parameters. The null address is also interop `null`.

## Fields

### NULL
<a id="NULL"></a>`public static final NativePointer NULL`. `Myna · dev.elide.myna.truffle.NativePointer#NULL` `@NullMarked on package dev.elide.myna.truffle` Value (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativePointer.html#NULL`

## Methods

### of(long)
<a id="of(long)"></a>`public static NativePointer of(long address)`. `Myna · dev.elide.myna.truffle.NativePointer#of(long)` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `NativePointer` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativePointer.html#of(long)`

### address()
<a id="address()"></a>`public long address()`. Cite: `dev/elide/myna/truffle/NativePointer.html#address()`

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public boolean equals(@Nullable Object other)`. `Myna · dev.elide.myna.truffle.NativePointer#equals(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Overrides `equals(java.lang.Object)`. Cite: `dev/elide/myna/truffle/NativePointer.html#equals(java.lang.Object)`

### hashCode()
<a id="hashCode()"></a>`public int hashCode()`. Overrides `hashCode()`. Cite: `dev/elide/myna/truffle/NativePointer.html#hashCode()`

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.NativePointer#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativePointer.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
