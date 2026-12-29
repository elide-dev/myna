---
title: "FloatingCoercion"
description: "Coerces any interop number to double; generated cells cast to float for f32."
kind: "class"
id: "dev.elide.myna.truffle.FloatingCoercion"
module: "Myna"
---

# ◆ FloatingCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class FloatingCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `FloatingCoercion`

Coerces any interop number to `double`; generated cells cast to `float` for `
f32`. Rounding a double into a float is the C semantics of the call, not a coercion failure.

## Constructors

### FloatingCoercion(String, String)
<a id="&lt;init&gt;(java.lang.String,java.lang.String)"></a>`public FloatingCoercion(String function, String parameter)`. `Myna · dev.elide.myna.truffle.FloatingCoercion#<init>(java.lang.String,java.lang.String)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/FloatingCoercion.html#<init>(java.lang.String,java.lang.String)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public double execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.FloatingCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/truffle/FloatingCoercion.html#execute(java.lang.Object)`

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
