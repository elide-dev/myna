---
title: "Seam.TruffleTransitions"
description: "How a cell over a transitioning Native Image binding reaches its AOT stub."
kind: "enum class"
id: "dev.elide.myna.model.Seam$TruffleTransitions"
module: "Myna"
---

# ≡ Seam.TruffleTransitions

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public enum Seam.TruffleTransitions
```

Inheritance: `Object` > `Enum` > `TruffleTransitions`

How a cell over a transitioning Native Image binding reaches its AOT stub.

## Enum constants

### DIRECT
<a id="DIRECT"></a>`DIRECT`. Compiled guest code calls the stub directly; needs elide-dev/graal#196 (25.5.5-elide.26). Cite: `dev/elide/myna/model/Seam.TruffleTransitions.html#DIRECT`

### BOUNDARY
<a id="BOUNDARY"></a>`BOUNDARY`. The call sits behind a Truffle boundary, which any fork compiles, at a boundary's cost. Cite: `dev/elide/myna/model/Seam.TruffleTransitions.html#BOUNDARY`

## Methods

### values()
<a id="values()"></a>`public static Seam.TruffleTransitions[] values()`. `Myna · dev.elide.myna.model.Seam$TruffleTransitions#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Seam.TruffleTransitions.html#values()`
Returns `Seam.TruffleTransitions[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Seam.TruffleTransitions valueOf(String name)`. `Myna · dev.elide.myna.model.Seam$TruffleTransitions#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Seam.TruffleTransitions.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Seam.TruffleTransitions` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
