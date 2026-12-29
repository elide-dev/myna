---
title: "Snapshots.Column"
description: "One column of a table's common header or of a discriminated variant."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Column"
module: "Myna"
---

# ▤ Snapshots.Column

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Column(
        String name,
        Snapshots.ColumnKind kind,
        Seam.@Nullable Scalar scalar,
        Seam.@Nullable GroupRef group,
        @Nullable String target,
        boolean optional,
        @Nullable Long max)
```

Inheritance: `Object` > `Record` > `Column`

One column of a table's common header or of a discriminated variant.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `kind` [`Snapshots.ColumnKind`](Snapshots.ColumnKind.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `scalar` [`Seam`](Seam.md)`.@Nullable `[`Scalar`](Seam.Scalar.md) (nullable): No description.
- `group` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.
- `target` `@Nullable String` (nullable): No description.
- `optional` `boolean`: No description.
- `max` `@Nullable Long` (nullable): No description.

## Constructors

### Column(String, Snapshots.ColumnKind, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Snapshots.ColumnKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)"></a>`public Column( String name, Snapshots.ColumnKind kind, Seam.@Nullable Scalar scalar, Seam.@Nullable GroupRef group, @Nullable String target, boolean optional, @Nullable Long max)`. Declared by the compiler. `Myna · dev.elide.myna.model.Snapshots$Column#<init>(java.lang.String,dev.elide.myna.model.Snapshots.ColumnKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `kind · @NullMarked on package dev.elide.myna.model` Creates a new Column instance. Cite: `dev/elide/myna/model/Snapshots.Column.html#<init>(java.lang.String,dev.elide.myna.model.Snapshots.ColumnKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`kind` `Snapshots.ColumnKind` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### requireScalar()
<a id="requireScalar()"></a>`public Seam.Scalar requireScalar()`. `Myna · dev.elide.myna.model.Snapshots$Column#requireScalar()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the scalar of a `ColumnKind.FIELD` or `ColumnKind.SCALAR_LIST` column. Cite: `dev/elide/myna/model/Snapshots.Column.html#requireScalar()`
Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### requireTarget()
<a id="requireTarget()"></a>`public String requireTarget()`. `Myna · dev.elide.myna.model.Snapshots$Column#requireTarget()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the target table name of a `ColumnKind.ROW` or `ColumnKind.ROWS`. Cite: `dev/elide/myna/model/Snapshots.Column.html#requireTarget()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Column#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Column.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Snapshots.Column.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Snapshots$Column#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Snapshots.Column.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Snapshots$Column#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Column.html#name()`

### kind()
<a id="kind()"></a>`public Snapshots.ColumnKind kind()`. `Myna · dev.elide.myna.model.Snapshots$Column#kind()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Snapshots.ColumnKind` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Column.html#kind()`

### scalar()
<a id="scalar()"></a>`public Seam.@Nullable Scalar scalar()`. `Myna · dev.elide.myna.model.Snapshots$Column#scalar()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Column.html#scalar()`

### group()
<a id="group()"></a>`public Seam.@Nullable GroupRef group()`. `Myna · dev.elide.myna.model.Snapshots$Column#group()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Column.html#group()`

### target()
<a id="target()"></a>`public @Nullable String target()`. `Myna · dev.elide.myna.model.Snapshots$Column#target()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Column.html#target()`

### optional()
<a id="optional()"></a>`public boolean optional()`. Cite: `dev/elide/myna/model/Snapshots.Column.html#optional()`

### max()
<a id="max()"></a>`public @Nullable Long max()`. `Myna · dev.elide.myna.model.Snapshots$Column#max()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Column.html#max()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
