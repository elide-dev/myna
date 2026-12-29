---
title: "Seam.FlagRange"
description: "A multi-bit field of a flag word, bits low..high inclusive: range kind = 8..15."
kind: "record"
id: "dev.elide.myna.model.Seam$FlagRange"
module: "Myna"
---

# ▤ Seam.FlagRange

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.FlagRange(String name, int low, int high, @Nullable String enumName)
```

Inheritance: `Object` > `Record` > `FlagRange`

A multi-bit field of a flag word, bits `low..high` inclusive: `range kind = 8..15`. `enumName` names the enum its values belong to, or is null for a raw number.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `low` `int`: No description.
- `high` `int`: No description.
- `enumName` `@Nullable String` (nullable): No description.

## Constructors

### FlagRange(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,int,java.lang.String)"></a>`public FlagRange(String name, int low, int high, @Nullable String enumName)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$FlagRange#<init>(java.lang.String,int,int,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Creates a new FlagRange instance. Cite: `dev/elide/myna/model/Seam.FlagRange.html#<init>(java.lang.String,int,int,java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### width()
<a id="width()"></a>`public int width()`. Cite: `dev/elide/myna/model/Seam.FlagRange.html#width()`

### mask()
<a id="mask()"></a>`public BigInteger mask()`. `Myna · dev.elide.myna.model.Seam$FlagRange#mask()` `Returns · @NullMarked on package dev.elide.myna.model` The range's bits in place: `((1 << width) - 1) << low`. Cite: `dev/elide/myna/model/Seam.FlagRange.html#mask()`
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### valueMask()
<a id="valueMask()"></a>`public BigInteger valueMask()`. `Myna · dev.elide.myna.model.Seam$FlagRange#valueMask()` `Returns · @NullMarked on package dev.elide.myna.model` The range's bits shifted down to bit 0: `(1 << width) - 1`. Cite: `dev/elide/myna/model/Seam.FlagRange.html#valueMask()`
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$FlagRange#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.FlagRange.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.FlagRange.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$FlagRange#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.FlagRange.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$FlagRange#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagRange.html#name()`

### low()
<a id="low()"></a>`public int low()`. Cite: `dev/elide/myna/model/Seam.FlagRange.html#low()`

### high()
<a id="high()"></a>`public int high()`. Cite: `dev/elide/myna/model/Seam.FlagRange.html#high()`

### enumName()
<a id="enumName()"></a>`public @Nullable String enumName()`. `Myna · dev.elide.myna.model.Seam$FlagRange#enumName()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.FlagRange.html#enumName()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
