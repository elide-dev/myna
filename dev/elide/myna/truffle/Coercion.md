---
title: "Coercion"
description: "Converts one guest argument to one Myna carrier."
kind: "abstract class"
id: "dev.elide.myna.truffle.Coercion"
module: "Myna"
---

# ◆ Coercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Abstract class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public abstract class Coercion extends Node
```

Inheritance: `Object` > `Node` > `Coercion`

Converts one guest argument to one Myna carrier. Coercions use `InteropLibrary` only, so they are correct for every Truffle language; the interop library is inserted lazily, so a monomorphic call site that only ever passes Java boxed primitives never dispatches through it.

## Fields

### function
<a id="function"></a>`protected final String function`. `Myna · dev.elide.myna.truffle.Coercion#function` `@NullMarked on package dev.elide.myna.truffle` Value (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Coercion.html#function`

### parameter
<a id="parameter"></a>`protected final String parameter`. `Myna · dev.elide.myna.truffle.Coercion#parameter` `@NullMarked on package dev.elide.myna.truffle` Value (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Coercion.html#parameter`

## Constructors

### Coercion(String, String)
<a id="&lt;init&gt;(java.lang.String,java.lang.String)"></a>`protected Coercion(String function, String parameter)`. `Myna · dev.elide.myna.truffle.Coercion#<init>(java.lang.String,java.lang.String)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Coercion.html#<init>(java.lang.String,java.lang.String)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Methods

### interop()
<a id="interop()"></a>`protected final InteropLibrary interop()`. `Myna · dev.elide.myna.truffle.Coercion#interop()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `InteropLibrary` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Coercion.html#interop()`

### mismatch(String, Object)
<a id="mismatch(java.lang.String,java.lang.Object)"></a>`protected final NativeCellException mismatch(String expected, @Nullable Object actual)`. `Myna · dev.elide.myna.truffle.Coercion#mismatch(java.lang.String,java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `expected · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` A failing coercion is never a fast path: leave compiled code, then build the message. Cite: `dev/elide/myna/truffle/Coercion.html#mismatch(java.lang.String,java.lang.Object)`
Parameters: `expected` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### unexpectedOwner(NativeResource)
<a id="unexpectedOwner(dev.elide.myna.truffle.NativeResource)"></a>`protected final NativeCellException unexpectedOwner(NativeResource owner)`. `Myna · dev.elide.myna.truffle.Coercion#unexpectedOwner(dev.elide.myna.truffle.NativeResource)` `owner · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` An owner passed where no resource is declared. Cite: `dev/elide/myna/truffle/Coercion.html#unexpectedOwner(dev.elide.myna.truffle.NativeResource)`
Its address is a live resource's internal state, which only a parameter typed as a pointer to that resource may receive.
Parameters: `owner` `NativeResource` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### parameterName()
<a id="parameterName()"></a>`public final String parameterName()`. `Myna · dev.elide.myna.truffle.Coercion#parameterName()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Coercion.html#parameterName()`

## Inherited members

- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
