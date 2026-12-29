---
title: "Seam.EnumGroup"
description: "A closed list of named values over an integer carrier; values are sorted by number."
kind: "record"
id: "dev.elide.myna.model.Seam$EnumGroup"
module: "Myna"
---

# ▤ Seam.EnumGroup

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.EnumGroup(String name, Seam.Scalar type, List<Seam.EnumValue> values)
```

Inheritance: `Object` > `Record` > `EnumGroup`

A closed list of named values over an integer carrier; values are sorted by number.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `type` [`Seam.Scalar`](Seam.Scalar.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `values` `List<`[`Seam.EnumValue`](Seam.EnumValue.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### EnumGroup(String, Seam.Scalar, List)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)"></a>`public EnumGroup(String name, Seam.Scalar type, List<Seam.EnumValue> values)`. `Myna · dev.elide.myna.model.Seam$EnumGroup#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `values · @NullMarked on package dev.elide.myna.model` Creates a new EnumGroup instance. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`type` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`values` `List<Seam.EnumValue>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### intKeys()
<a id="intKeys()"></a>`public boolean intKeys()`. Whether Java gets `int` switch keys for this enum: a 64-bit carrier, which Java cannot switch on, whose every value an `int` holds (`0..Integer.MAX_VALUE` when unsigned; when signed, the `int` range without `Integer.MIN_VALUE`, the key of values outside it). Cite: `dev/elide/myna/model/Seam.EnumGroup.html#intKeys()`

### wide()
<a id="wide()"></a>`public boolean wide()`. Whether the carrier is 64 bits wide, too wide for a Java `switch`. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#wide()`

### keyable()
<a id="keyable()"></a>`public boolean keyable()`. Whether every value is an `int` other than `Integer.MIN_VALUE`, the key of values no label names: `0..Integer.MAX_VALUE` for an unsigned carrier, the `int` range without `Integer.MIN_VALUE` for a signed one. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#keyable()`

### unsignedKeys()
<a id="unsignedKeys()"></a>`public boolean unsignedKeys()`. Whether `key(long)` reads its value as unsigned: an unsigned carrier. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#unsignedKeys()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$EnumGroup#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$EnumGroup#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.EnumGroup.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$EnumGroup#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.EnumGroup.html#name()`

### type()
<a id="type()"></a>`public Seam.Scalar type()`. `Myna · dev.elide.myna.model.Seam$EnumGroup#type()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.EnumGroup.html#type()`

### values()
<a id="values()"></a>`public List<Seam.EnumValue> values()`. `Myna · dev.elide.myna.model.Seam$EnumGroup#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.EnumValue>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.EnumGroup.html#values()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
