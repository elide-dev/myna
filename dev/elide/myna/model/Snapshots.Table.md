---
title: "Snapshots.Table"
description: "A table of fixed-stride rows within a snapshot: a plain record table when variants is empty, or a discriminated sum-table with shared common columns and tagged variants."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Table"
module: "Myna"
---

# ▤ Snapshots.Table

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Table(
        String name,
        String snapshot,
        List<Snapshots.Column> common,
        List<Snapshots.Variant> variants)
```

Inheritance: `Object` > `Record` > `Table`

A table of fixed-stride rows within a snapshot: a plain record table when `variants` is empty, or a discriminated sum-table with shared `common` columns and tagged `
variants`.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `snapshot` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `common` `List<`[`Snapshots.Column`](Snapshots.Column.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `variants` `List<`[`Snapshots.Variant`](Snapshots.Variant.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Table(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.util.List,java.util.List)"></a>`public Table( String name, String snapshot, List<Snapshots.Column> common, List<Snapshots.Variant> variants)`. `Myna · dev.elide.myna.model.Snapshots$Table#<init>(java.lang.String,java.lang.String,java.util.List,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `snapshot · @NullMarked on package dev.elide.myna.model` `common · @NullMarked on package dev.elide.myna.model` `variants · @NullMarked on package dev.elide.myna.model` Creates a new Table instance. Cite: `dev/elide/myna/model/Snapshots.Table.html#<init>(java.lang.String,java.lang.String,java.util.List,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`snapshot` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`common` `List<Snapshots.Column>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`variants` `List<Snapshots.Variant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### isSumTable()
<a id="isSumTable()"></a>`public boolean isSumTable()`. True when this table declares discriminated variants. Cite: `dev/elide/myna/model/Snapshots.Table.html#isSumTable()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Table#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Table.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Snapshots.Table.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Snapshots$Table#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Snapshots.Table.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Snapshots$Table#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Table.html#name()`

### snapshot()
<a id="snapshot()"></a>`public String snapshot()`. `Myna · dev.elide.myna.model.Snapshots$Table#snapshot()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Table.html#snapshot()`

### common()
<a id="common()"></a>`public List<Snapshots.Column> common()`. `Myna · dev.elide.myna.model.Snapshots$Table#common()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Snapshots.Column>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Table.html#common()`

### variants()
<a id="variants()"></a>`public List<Snapshots.Variant> variants()`. `Myna · dev.elide.myna.model.Snapshots$Table#variants()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Snapshots.Variant>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Table.html#variants()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
