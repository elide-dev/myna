---
title: "Snapshots.Variant"
description: "One discriminated variant of a sum-table."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Variant"
module: "Myna"
---

# ▤ Snapshots.Variant

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Variant(String name, int tag, List<Snapshots.Column> columns)
```

Inheritance: `Object` > `Record` > `Variant`

One discriminated variant of a sum-table.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `tag` `int`: No description.
- `columns` `List<`[`Snapshots.Column`](Snapshots.Column.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Variant(String, int, List)
<a id="&lt;init&gt;(java.lang.String,int,java.util.List)"></a>`public Variant(String name, int tag, List<Snapshots.Column> columns)`. `Myna · dev.elide.myna.model.Snapshots$Variant#<init>(java.lang.String,int,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `columns · @NullMarked on package dev.elide.myna.model` Creates a new Variant instance. Cite: `dev/elide/myna/model/Snapshots.Variant.html#<init>(java.lang.String,int,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`columns` `List<Snapshots.Column>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Variant#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Variant.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Snapshots.Variant.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Snapshots$Variant#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Snapshots.Variant.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Snapshots$Variant#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Variant.html#name()`

### tag()
<a id="tag()"></a>`public int tag()`. Cite: `dev/elide/myna/model/Snapshots.Variant.html#tag()`

### columns()
<a id="columns()"></a>`public List<Snapshots.Column> columns()`. `Myna · dev.elide.myna.model.Snapshots$Variant#columns()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Snapshots.Column>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Variant.html#columns()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
