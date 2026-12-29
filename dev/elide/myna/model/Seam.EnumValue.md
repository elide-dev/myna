---
title: "Seam.EnumValue"
kind: "record"
id: "dev.elide.myna.model.Seam$EnumValue"
module: "Myna"
---

# ▤ Seam.EnumValue

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.EnumValue(String name, BigInteger value)
```

Inheritance: `Object` > `Record` > `EnumValue`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `value` `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### EnumValue(String, BigInteger)
<a id="&lt;init&gt;(java.lang.String,java.math.BigInteger)"></a>`public EnumValue(String name, BigInteger value)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$EnumValue#<init>(java.lang.String,java.math.BigInteger)` `name · @NullMarked on package dev.elide.myna.model` `value · @NullMarked on package dev.elide.myna.model` Creates a new EnumValue instance. Cite: `dev/elide/myna/model/Seam.EnumValue.html#<init>(java.lang.String,java.math.BigInteger)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`value` `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$EnumValue#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.EnumValue.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.EnumValue.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$EnumValue#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.EnumValue.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$EnumValue#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.EnumValue.html#name()`

### value()
<a id="value()"></a>`public BigInteger value()`. `Myna · dev.elide.myna.model.Seam$EnumValue#value()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.EnumValue.html#value()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
