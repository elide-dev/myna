---
title: "SnapshotLayout.VariantLayout"
description: "Resolved layout of one variant inside a sum-table."
kind: "record"
id: "dev.elide.myna.model.SnapshotLayout$VariantLayout"
module: "Myna"
---

# ▤ SnapshotLayout.VariantLayout

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`SnapshotLayout`](SnapshotLayout.md).

```java
public record SnapshotLayout.VariantLayout(Snapshots.Variant variant, int[] offsets, int end)
```

Inheritance: `Object` > `Record` > `VariantLayout`

Resolved layout of one variant inside a sum-table.

**Record components**

- `variant` [`Snapshots.Variant`](Snapshots.Variant.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `offsets` `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `end` `int`: No description.

## Constructors

### VariantLayout(Snapshots.Variant, int[], int)
<a id="&lt;init&gt;(dev.elide.myna.model.Snapshots.Variant,int[],int)"></a>`public VariantLayout(Snapshots.Variant variant, int[] offsets, int end)`. Declared by the compiler. `Myna · dev.elide.myna.model.SnapshotLayout$VariantLayout#<init>(dev.elide.myna.model.Snapshots.Variant,int[],int)` `variant · @NullMarked on package dev.elide.myna.model` `offsets · @NullMarked on package dev.elide.myna.model` Creates a new VariantLayout instance. Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#<init>(dev.elide.myna.model.Snapshots.Variant,int[],int)`
Parameters: `variant` `Snapshots.Variant` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`offsets` `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.SnapshotLayout$VariantLayout#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.SnapshotLayout$VariantLayout#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### variant()
<a id="variant()"></a>`public Snapshots.Variant variant()`. `Myna · dev.elide.myna.model.SnapshotLayout$VariantLayout#variant()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Snapshots.Variant` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#variant()`

### offsets()
<a id="offsets()"></a>`public int[] offsets()`. `Myna · dev.elide.myna.model.SnapshotLayout$VariantLayout#offsets()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#offsets()`

### end()
<a id="end()"></a>`public int end()`. Cite: `dev/elide/myna/model/SnapshotLayout.VariantLayout.html#end()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
