---
title: "IntegerCoercion"
description: "Coerces a guest number to an 8-, 16-, 32- or 64-bit integer carrier."
kind: "class"
id: "dev.elide.myna.truffle.IntegerCoercion"
module: "Myna"
---

# ◆ IntegerCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class IntegerCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `IntegerCoercion`

Coerces a guest number to an 8-, 16-, 32- or 64-bit integer carrier. The result is a `long` whose low bits are the carrier value: signed carriers are sign-extended, unsigned carriers are zero-extended, and the generated cell narrows with a plain cast, which preserves the raw bits that Myna's unsigned carriers expect.

## Constructors

### IntegerCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,int,boolean,dev.elide.myna.truffle.CoercionPolicy)"></a>`public IntegerCoercion( String function, String parameter, int bits, boolean unsigned, CoercionPolicy policy)`. `Myna · dev.elide.myna.truffle.IntegerCoercion#<init>(java.lang.String,java.lang.String,int,boolean,dev.elide.myna.truffle.CoercionPolicy)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `policy · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/IntegerCoercion.html#<init>(java.lang.String,java.lang.String,int,boolean,dev.elide.myna.truffle.CoercionPolicy)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`policy` `CoercionPolicy` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Methods

### bits()
<a id="bits()"></a>`public int bits()`. Cite: `dev/elide/myna/truffle/IntegerCoercion.html#bits()`

### unsigned()
<a id="unsigned()"></a>`public boolean unsigned()`. Cite: `dev/elide/myna/truffle/IntegerCoercion.html#unsigned()`

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public long execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.IntegerCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/truffle/IntegerCoercion.html#execute(java.lang.Object)`

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
