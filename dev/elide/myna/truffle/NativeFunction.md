---
title: "NativeFunction"
description: "An interop-executable native function: a cell behind a call target, callable from any Truffle language through InteropLibrary.execute."
kind: "class"
id: "dev.elide.myna.truffle.NativeFunction"
module: "Myna"
---

# ◆ NativeFunction

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeFunction implements TruffleObject
```

Inheritance: `Object` > `NativeFunction`

Implements: `TruffleObject`

An interop-executable native function: a cell behind a call target, callable from any Truffle language through `InteropLibrary.execute`. The call costs one interop dispatch, which partial evaluation inlines for a monomorphic call site. Languages that want the cell as one of their own function objects use [`callTarget()`](NativeFunction.md#callTarget%28%29) or the cell directly.

## Methods

### of(NativeCell)
<a id="of(dev.elide.myna.truffle.NativeCell)"></a>`public static NativeFunction of(NativeCell cell)`. `Myna · dev.elide.myna.truffle.NativeFunction#of(dev.elide.myna.truffle.NativeCell)` `cell · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Adopts the cell under a fresh root. Cite: `dev/elide/myna/truffle/NativeFunction.html#of(dev.elide.myna.truffle.NativeCell)`
Parameters: `cell` `NativeCell` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeFunction` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### callTarget()
<a id="callTarget()"></a>`public RootCallTarget callTarget()`. `Myna · dev.elide.myna.truffle.NativeFunction#callTarget()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `RootCallTarget` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeFunction.html#callTarget()`

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.truffle.NativeFunction#name()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeFunction.html#name()`

### arity()
<a id="arity()"></a>`public int arity()`. Cite: `dev/elide/myna/truffle/NativeFunction.html#arity()`

### call(Object...)
<a id="call(java.lang.Object...)"></a>`public Object call(Object... arguments)`. `Myna · dev.elide.myna.truffle.NativeFunction#call(java.lang.Object...)` `arguments · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Calls from host code, outside any guest frame. Cite: `dev/elide/myna/truffle/NativeFunction.html#call(java.lang.Object...)`
Parameters: `arguments` `Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.NativeFunction#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeFunction.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
