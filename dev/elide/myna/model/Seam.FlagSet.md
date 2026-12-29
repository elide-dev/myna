---
title: "Seam.FlagSet"
description: "A set of named bit indices over an integer carrier; bits are sorted by index and ranges by their low bit."
kind: "record"
id: "dev.elide.myna.model.Seam$FlagSet"
module: "Myna"
---

# ▤ Seam.FlagSet

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.FlagSet(
        String name,
        Seam.Scalar type,
        List<Seam.FlagBit> bits,
        boolean cBitfields,
        List<Seam.FlagRange> ranges)
```

Inheritance: `Object` > `Record` > `FlagSet`

A set of named bit indices over an integer carrier; bits are sorted by index and ranges by their low bit. `cBitfields` opts the set into a generated `@CBitfield` accessor struct.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `type` [`Seam.Scalar`](Seam.Scalar.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `bits` `List<`[`Seam.FlagBit`](Seam.FlagBit.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `cBitfields` `boolean`: No description.
- `ranges` `List<`[`Seam.FlagRange`](Seam.FlagRange.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### FlagSet(String, Seam.Scalar, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean,java.util.List)"></a>`public FlagSet( String name, Seam.Scalar type, List<Seam.FlagBit> bits, boolean cBitfields, List<Seam.FlagRange> ranges)`. `Myna · dev.elide.myna.model.Seam$FlagSet#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `bits · @NullMarked on package dev.elide.myna.model` `ranges · @NullMarked on package dev.elide.myna.model` Creates a new FlagSet instance. Cite: `dev/elide/myna/model/Seam.FlagSet.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`type` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`bits` `List<Seam.FlagBit>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`ranges` `List<Seam.FlagRange>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### FlagSet(String, Seam.Scalar, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean)"></a>`public FlagSet(String name, Seam.Scalar type, List<Seam.FlagBit> bits, boolean cBitfields)`. `Myna · dev.elide.myna.model.Seam$FlagSet#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `bits · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List,boolean)`
`type` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`bits` `List<Seam.FlagBit>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### FlagSet(String, Seam.Scalar, List)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)"></a>`public FlagSet(String name, Seam.Scalar type, List<Seam.FlagBit> bits)`. `Myna · dev.elide.myna.model.Seam$FlagSet#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `bits · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Scalar,java.util.List)`
`type` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`bits` `List<Seam.FlagBit>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### all()
<a id="all()"></a>`public BigInteger all()`. `Myna · dev.elide.myna.model.Seam$FlagSet#all()` `Returns · @NullMarked on package dev.elide.myna.model` Every declared bit: the bits' masks and the ranges' masks. Cite: `dev/elide/myna/model/Seam.FlagSet.html#all()`
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$FlagSet#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.FlagSet.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.FlagSet.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$FlagSet#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.FlagSet.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$FlagSet#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#name()`

### type()
<a id="type()"></a>`public Seam.Scalar type()`. `Myna · dev.elide.myna.model.Seam$FlagSet#type()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#type()`

### bits()
<a id="bits()"></a>`public List<Seam.FlagBit> bits()`. `Myna · dev.elide.myna.model.Seam$FlagSet#bits()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.FlagBit>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#bits()`

### cBitfields()
<a id="cBitfields()"></a>`public boolean cBitfields()`. Cite: `dev/elide/myna/model/Seam.FlagSet.html#cBitfields()`

### ranges()
<a id="ranges()"></a>`public List<Seam.FlagRange> ranges()`. `Myna · dev.elide.myna.model.Seam$FlagSet#ranges()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.FlagRange>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FlagSet.html#ranges()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
