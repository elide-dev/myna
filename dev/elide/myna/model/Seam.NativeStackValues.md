---
title: "Seam.NativeStackValues"
description: "How the Native Image ownership wrappers (native_stack_values) allocate the out slots, empty-buffer dummies and batch arrays they lend to a native call."
kind: "enum class"
id: "dev.elide.myna.model.Seam$NativeStackValues"
module: "Myna"
---

# ≡ Seam.NativeStackValues

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public enum Seam.NativeStackValues
```

Inheritance: `Object` > `Enum` > `NativeStackValues`

How the Native Image ownership wrappers (`native_stack_values`) allocate the out slots, empty-buffer dummies and batch arrays they lend to a native call.

## Enum constants

### CHECKED
<a id="CHECKED"></a>`CHECKED`. `org.graalvm.nativeimage.StackValue`, which throws on a virtual thread outside `@Uninterruptible` code. Cite: `dev/elide/myna/model/Seam.NativeStackValues.html#CHECKED`

### UNSAFE
<a id="UNSAFE"></a>`UNSAFE`. The Elide fork's `UnsafeStackValue`, which skips that check. Cite: `dev/elide/myna/model/Seam.NativeStackValues.html#UNSAFE`
Each stack address is taken immediately before the one native call that uses it, and is dead before any consumer code, callback or blocking call runs, so a virtual thread cannot migrate while it is live.

## Methods

### values()
<a id="values()"></a>`public static Seam.NativeStackValues[] values()`. `Myna · dev.elide.myna.model.Seam$NativeStackValues#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Seam.NativeStackValues.html#values()`
Returns `Seam.NativeStackValues[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Seam.NativeStackValues valueOf(String name)`. `Myna · dev.elide.myna.model.Seam$NativeStackValues#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Seam.NativeStackValues.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Seam.NativeStackValues` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
