---
title: "PointerCoercion"
description: "Coerces an interop pointer (NativePointer, NativeBytes, or any other object answering isPointer) to a raw address."
kind: "class"
id: "dev.elide.myna.truffle.PointerCoercion"
module: "Myna"
---

# ◆ PointerCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class PointerCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `PointerCoercion`

Coerces an interop pointer ([`NativePointer`](NativePointer.md), [`NativeBytes`](NativeBytes.md), or any other object answering `isPointer`) to a raw address. An open [`NativeResource`](NativeResource.md) is accepted only where the parameter points to that declared resource. Interop `null` is accepted only where the seam declares the parameter nullable; plain numbers only where the binding opted in with `truffle_raw_pointers`.

## Constructors

### PointerCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean)"></a>`public PointerCoercion( String function, String parameter, boolean nullable, boolean rawNumbers)`. `Myna · dev.elide.myna.truffle.PointerCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/PointerCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### PointerCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,java.lang.String)"></a>`public PointerCoercion( String function, String parameter, boolean nullable, boolean rawNumbers, @Nullable String resource)`. `Myna · dev.elide.myna.truffle.PointerCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/PointerCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,java.lang.String)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`resource` `@Nullable String` (nullable): the declared resource type the parameter points to, or `null` when it points to anything else.
A `NativeResource` of another type is rejected: its address is a different native object, and the callee would read it as this one.
Without a resource every owner is rejected, so a live resource's state never reaches an unrelated function.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public long execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.PointerCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/truffle/PointerCoercion.html#execute(java.lang.Object)`

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
