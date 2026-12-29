---
title: "SnapshotLayout"
description: "Resolved byte layout of one Snapshot in a validated module: table indices, natural member offsets, fixed 8-byte-aligned row strides, variant layouts, and the deterministic 64-bit layout fingerprint shared by Rust and Java readers and writers."
kind: "class"
id: "dev.elide.myna.model.SnapshotLayout"
module: "Myna"
---

# ◆ SnapshotLayout

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class SnapshotLayout
```

Inheritance: `Object` > `SnapshotLayout`

Resolved byte layout of one [`Snapshot`](Snapshots.Snapshot.md) in a validated module: table indices, natural member offsets, fixed 8-byte-aligned row strides, variant layouts, and the deterministic 64-bit layout fingerprint shared by Rust and Java readers and writers.

## Nested types

- [`SnapshotLayout.TableLayout`](SnapshotLayout.TableLayout.md) (record): Resolved layout of one plain table or sum-table.
- [`SnapshotLayout.VariantLayout`](SnapshotLayout.VariantLayout.md) (record): Resolved layout of one variant inside a sum-table.

## Fields

### module
<a id="module"></a>`public final Seam.Module module`. `Myna · dev.elide.myna.model.SnapshotLayout#module` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#module`

### snapshot
<a id="snapshot"></a>`public final Snapshots.Snapshot snapshot`. `Myna · dev.elide.myna.model.SnapshotLayout#snapshot` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#snapshot`

### tables
<a id="tables"></a>`public final List<SnapshotLayout.TableLayout> tables`. `Myna · dev.elide.myna.model.SnapshotLayout#tables` `@NullMarked on package dev.elide.myna.model` Tables of this snapshot, sorted canonically by table name. Cite: `dev/elide/myna/model/SnapshotLayout.html#tables`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### of(Seam.Module)
<a id="of(dev.elide.myna.model.Seam.Module)"></a>`public static List<SnapshotLayout> of(Seam.Module module)`. `Myna · dev.elide.myna.model.SnapshotLayout#of(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#of(dev.elide.myna.model.Seam.Module)`
Returns `List<SnapshotLayout>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### of(Seam.Module, String)
<a id="of(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static SnapshotLayout of(Seam.Module module, String name)`. `Myna · dev.elide.myna.model.SnapshotLayout#of(dev.elide.myna.model.Seam.Module,java.lang.String)` `module · @NullMarked on package dev.elide.myna.model` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#of(dev.elide.myna.model.Seam.Module,java.lang.String)`
`name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `SnapshotLayout` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### svmEnabled()
<a id="svmEnabled()"></a>`public boolean svmEnabled()`. Whether `<Name>NativeSnapshot.java` (SVM `Pointer` view) is generated. Cite: `dev/elide/myna/model/SnapshotLayout.html#svmEnabled()`

### table(String)
<a id="table(java.lang.String)"></a>`public SnapshotLayout.@Nullable TableLayout table(String name)`. `Myna · dev.elide.myna.model.SnapshotLayout#table(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#table(java.lang.String)`

### tableIndex(String)
<a id="tableIndex(java.lang.String)"></a>`public int tableIndex(String name)`. `Myna · dev.elide.myna.model.SnapshotLayout#tableIndex(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#tableIndex(java.lang.String)`

### rootTableIndices()
<a id="rootTableIndices()"></a>`public List<Integer> rootTableIndices()`. `Myna · dev.elide.myna.model.SnapshotLayout#rootTableIndices()` `Returns · @NullMarked on package dev.elide.myna.model` Sorted table indices allowed as the snapshot root. Cite: `dev/elide/myna/model/SnapshotLayout.html#rootTableIndices()`
Returns `List<Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### enumGroup(String)
<a id="enumGroup(java.lang.String)"></a>`public Seam.@Nullable EnumGroup enumGroup(String name)`. `Myna · dev.elide.myna.model.SnapshotLayout#enumGroup(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#enumGroup(java.lang.String)`

### flagSet(String)
<a id="flagSet(java.lang.String)"></a>`public Seam.@Nullable FlagSet flagSet(String name)`. `Myna · dev.elide.myna.model.SnapshotLayout#flagSet(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#flagSet(java.lang.String)`

### width(Snapshots.Column)
<a id="width(dev.elide.myna.model.Snapshots.Column)"></a>`public static int width(Snapshots.Column c)`. `Myna · dev.elide.myna.model.SnapshotLayout#width(dev.elide.myna.model.Snapshots.Column)` `c · @NullMarked on package dev.elide.myna.model` Fixed-slot byte width of a column inside a row. Cite: `dev/elide/myna/model/SnapshotLayout.html#width(dev.elide.myna.model.Snapshots.Column)`
Parameters: `c` `Snapshots.Column` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### alignment(Snapshots.Column)
<a id="alignment(dev.elide.myna.model.Snapshots.Column)"></a>`public static int alignment(Snapshots.Column c)`. `Myna · dev.elide.myna.model.SnapshotLayout#alignment(dev.elide.myna.model.Snapshots.Column)` `c · @NullMarked on package dev.elide.myna.model` Natural byte alignment of a column's fixed slot inside a row. Cite: `dev/elide/myna/model/SnapshotLayout.html#alignment(dev.elide.myna.model.Snapshots.Column)`
Parameters: `c` `Snapshots.Column` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### scalarWidth(Seam.Scalar)
<a id="scalarWidth(dev.elide.myna.model.Seam.Scalar)"></a>`public static int scalarWidth(Seam.Scalar s)`. `Myna · dev.elide.myna.model.SnapshotLayout#scalarWidth(dev.elide.myna.model.Seam.Scalar)` `s · @NullMarked on package dev.elide.myna.model` Parameters: `s` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#scalarWidth(dev.elide.myna.model.Seam.Scalar)`

### pad8(long)
<a id="pad8(long)"></a>`public static long pad8(long n)`. Cite: `dev/elide/myna/model/SnapshotLayout.html#pad8(long)`

### alignUp(int, int)
<a id="alignUp(int,int)"></a>`public static int alignUp(int offset, int align)`. Cite: `dev/elide/myna/model/SnapshotLayout.html#alignUp(int,int)`

### offsets(List, int)
<a id="offsets(java.util.List,int)"></a>`public static int[] offsets(List<Snapshots.Column> columns, int start)`. `Myna · dev.elide.myna.model.SnapshotLayout#offsets(java.util.List,int)` `columns · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `columns` `List<Snapshots.Column>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/SnapshotLayout.html#offsets(java.util.List,int)`
Returns `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### layoutJson()
<a id="layoutJson()"></a>`public String layoutJson()`. `Myna · dev.elide.myna.model.SnapshotLayout#layoutJson()` `Returns · @NullMarked on package dev.elide.myna.model` Canonical name-independent layout JSON hashed into the 64-bit snapshot fingerprint. Cite: `dev/elide/myna/model/SnapshotLayout.html#layoutJson()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fingerprint()
<a id="fingerprint()"></a>`public String fingerprint()`. `Myna · dev.elide.myna.model.SnapshotLayout#fingerprint()` `Returns · @NullMarked on package dev.elide.myna.model` First 8 bytes of the SHA-256 of `layoutJson`, as 16 lowercase hex digits. Cite: `dev/elide/myna/model/SnapshotLayout.html#fingerprint()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fingerprintWord()
<a id="fingerprintWord()"></a>`public long fingerprintWord()`. `fingerprint` as the little-endian `u64` carried in the snapshot header. Cite: `dev/elide/myna/model/SnapshotLayout.html#fingerprintWord()`

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
