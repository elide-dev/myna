---
title: "Snapshots.ColumnKind"
description: "Kinds of columns carried in a plain record table or discriminated sum-table."
kind: "enum class"
id: "dev.elide.myna.model.Snapshots$ColumnKind"
module: "Myna"
---

# ≡ Snapshots.ColumnKind

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public enum Snapshots.ColumnKind
```

Inheritance: `Object` > `Enum` > `ColumnKind`

Kinds of columns carried in a plain record table or discriminated sum-table.

## Enum constants

### FIELD
<a id="FIELD"></a>`FIELD`. Fixed-width scalar column. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#FIELD`

### BYTES
<a id="BYTES"></a>`BYTES`. Variable-length byte slice in the blob pool. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#BYTES`

### STRING
<a id="STRING"></a>`STRING`. Deduplicated UTF-8 string reference in the string table. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#STRING`

### ROW
<a id="ROW"></a>`ROW`. Single row index into a target table of the same snapshot. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#ROW`

### ROWS
<a id="ROWS"></a>`ROWS`. Slice of row indices in the row-reference pool. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#ROWS`

### SCALAR_LIST
<a id="SCALAR_LIST"></a>`SCALAR_LIST`. Naturally aligned slice of scalars in the blob pool. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#SCALAR_LIST`

## Methods

### values()
<a id="values()"></a>`public static Snapshots.ColumnKind[] values()`. `Myna · dev.elide.myna.model.Snapshots$ColumnKind#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#values()`
Returns `Snapshots.ColumnKind[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Snapshots.ColumnKind valueOf(String name)`. `Myna · dev.elide.myna.model.Snapshots$ColumnKind#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Snapshots.ColumnKind` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

### text()
<a id="text()"></a>`public String text()`. `Myna · dev.elide.myna.model.Snapshots$ColumnKind#text()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.ColumnKind.html#text()`

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
