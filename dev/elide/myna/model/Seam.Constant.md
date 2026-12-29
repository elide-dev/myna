---
title: "Seam.Constant"
description: "A named integer constant: const NAME type=u32 value=0x10."
kind: "record"
id: "dev.elide.myna.model.Seam$Constant"
module: "Myna"
---

# ▤ Seam.Constant

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Constant(String name, Seam.Scalar type, BigInteger value)
```

Inheritance: `Object` > `Record` > `Constant`

A named integer constant: `const NAME type=u32 value=0x10`.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `type` [`Seam.Scalar`](Seam.Scalar.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `value` `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Constant(String, Seam.Scalar, BigInteger)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.math.BigInteger)"></a>`public Constant(String name, Seam.Scalar type, BigInteger value)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$Constant#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.math.BigInteger)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `value · @NullMarked on package dev.elide.myna.model` Creates a new Constant instance. Cite: `dev/elide/myna/model/Seam.Constant.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.math.BigInteger)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`type` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`value` `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Constant#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Constant.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Constant.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Constant#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Constant.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Constant#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Constant.html#name()`

### type()
<a id="type()"></a>`public Seam.Scalar type()`. `Myna · dev.elide.myna.model.Seam$Constant#type()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Constant.html#type()`

### value()
<a id="value()"></a>`public BigInteger value()`. `Myna · dev.elide.myna.model.Seam$Constant#value()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Constant.html#value()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
