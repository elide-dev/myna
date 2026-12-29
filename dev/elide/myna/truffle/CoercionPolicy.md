---
title: "CoercionPolicy"
description: "How integer arguments outside a carrier's range are treated."
kind: "enum class"
id: "dev.elide.myna.truffle.CoercionPolicy"
module: "Myna"
---

# ≡ CoercionPolicy

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public enum CoercionPolicy
```

Inheritance: `Object` > `Enum` > `CoercionPolicy`

How integer arguments outside a carrier's range are treated. [`STRICT`](CoercionPolicy.md#STRICT) raises a [`NativeCellException`](NativeCellException.md); [`WRAP`](CoercionPolicy.md#WRAP) truncates to the carrier width in two's complement, the way JavaScript `ToInt32` does, and maps non-finite doubles to zero.

## Enum constants

### STRICT
<a id="STRICT"></a>`STRICT`. Cite: `dev/elide/myna/truffle/CoercionPolicy.html#STRICT`

### WRAP
<a id="WRAP"></a>`WRAP`. Cite: `dev/elide/myna/truffle/CoercionPolicy.html#WRAP`

## Methods

### values()
<a id="values()"></a>`public static CoercionPolicy[] values()`. `Myna · dev.elide.myna.truffle.CoercionPolicy#values()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns the enum constants in declaration order. Cite: `dev/elide/myna/truffle/CoercionPolicy.html#values()`
Returns `CoercionPolicy[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static CoercionPolicy valueOf(String name)`. `Myna · dev.elide.myna.truffle.CoercionPolicy#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns the enum constant with the given name. Cite: `dev/elide/myna/truffle/CoercionPolicy.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): The exact name of the enum constant.
Returns `CoercionPolicy` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): Returns the enum constant with the given name.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
