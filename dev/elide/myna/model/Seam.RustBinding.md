---
title: "Seam.RustBinding"
description: "How Rust code that implements a module's imports is bound to them."
kind: "enum class"
id: "dev.elide.myna.model.Seam$RustBinding"
module: "Myna"
---

# ≡ Seam.RustBinding

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public enum Seam.RustBinding
```

Inheritance: `Object` > `Enum` > `RustBinding`

How Rust code that implements a module's imports is bound to them.

## Enum constants

### NONE
<a id="NONE"></a>`NONE`. No implementer items. Cite: `dev/elide/myna/model/Seam.RustBinding.html#NONE`

### TRAIT
<a id="TRAIT"></a>`TRAIT`. `rust_implementation=trait`: a safe trait, and a macro that defines the entry points. Cite: `dev/elide/myna/model/Seam.RustBinding.html#TRAIT`

### CONST
<a id="CONST"></a>`CONST`. `rust_implementation=const`: the trait bound at compile time. Cite: `dev/elide/myna/model/Seam.RustBinding.html#CONST`
Each entry point is a function generic over the implementation, the contracts an implementation's types can break are constant assertions, and the macro only exports the symbols.

## Methods

### values()
<a id="values()"></a>`public static Seam.RustBinding[] values()`. `Myna · dev.elide.myna.model.Seam$RustBinding#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Seam.RustBinding.html#values()`
Returns `Seam.RustBinding[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Seam.RustBinding valueOf(String name)`. `Myna · dev.elide.myna.model.Seam$RustBinding#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Seam.RustBinding.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Seam.RustBinding` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

### text()
<a id="text()"></a>`public String text()`. `Myna · dev.elide.myna.model.Seam$RustBinding#text()` `Returns · @NullMarked on package dev.elide.myna.model` The option's value, as the DSL and `seam.json` spell it. Cite: `dev/elide/myna/model/Seam.RustBinding.html#text()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
