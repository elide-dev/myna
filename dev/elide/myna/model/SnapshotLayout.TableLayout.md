---
title: "SnapshotLayout.TableLayout"
description: "Resolved layout of one plain table or sum-table."
kind: "record"
id: "dev.elide.myna.model.SnapshotLayout$TableLayout"
module: "Myna"
---

# ▤ SnapshotLayout.TableLayout

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`SnapshotLayout`](SnapshotLayout.md).

```java
public record SnapshotLayout.TableLayout(
        Snapshots.Table table,
        int index,
        int[] commonOffsets,
        int commonEnd,
        List<SnapshotLayout.VariantLayout> variants,
        int stride)
```

Inheritance: `Object` > `Record` > `TableLayout`

Resolved layout of one plain table or sum-table.

**Record components**

- `table` [`Snapshots.Table`](Snapshots.Table.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `index` `int`: No description.
- `commonOffsets` `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `commonEnd` `int`: No description.
- `variants` `List<`[`SnapshotLayout.VariantLayout`](SnapshotLayout.VariantLayout.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `stride` `int`: No description.

## Constructors

### TableLayout(Snapshots.Table, int, …)
<a id="&lt;init&gt;(dev.elide.myna.model.Snapshots.Table,int,int[],int,java.util.List,int)"></a>`public TableLayout( Snapshots.Table table, int index, int[] commonOffsets, int commonEnd, List<SnapshotLayout.VariantLayout> variants, int stride)`. Declared by the compiler. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#<init>(dev.elide.myna.model.Snapshots.Table,int,int[],int,java.util.List,int)` `table · @NullMarked on package dev.elide.myna.model` `commonOffsets · @NullMarked on package dev.elide.myna.model` `variants · @NullMarked on package dev.elide.myna.model` Creates a new TableLayout instance. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#<init>(dev.elide.myna.model.Snapshots.Table,int,int[],int,java.util.List,int)`
Parameters: `table` `Snapshots.Table` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`commonOffsets` `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`variants` `List<SnapshotLayout.VariantLayout>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### variant(String)
<a id="variant(java.lang.String)"></a>`public SnapshotLayout.@Nullable VariantLayout variant(String name)`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#variant(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Finds a variant layout by its declared name, or null. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#variant(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### table()
<a id="table()"></a>`public Snapshots.Table table()`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#table()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Snapshots.Table` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#table()`

### index()
<a id="index()"></a>`public int index()`. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#index()`

### commonOffsets()
<a id="commonOffsets()"></a>`public int[] commonOffsets()`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#commonOffsets()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#commonOffsets()`

### commonEnd()
<a id="commonEnd()"></a>`public int commonEnd()`. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#commonEnd()`

### variants()
<a id="variants()"></a>`public List<SnapshotLayout.VariantLayout> variants()`. `Myna · dev.elide.myna.model.SnapshotLayout$TableLayout#variants()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<SnapshotLayout.VariantLayout>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#variants()`

### stride()
<a id="stride()"></a>`public int stride()`. Cite: `dev/elide/myna/model/SnapshotLayout.TableLayout.html#stride()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
