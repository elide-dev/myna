---
title: "Snapshots"
description: "Arena snapshots and discriminated sum-tables: 8-byte-aligned columnar/row-arena byte layouts with O(1) indexed row access, exhaustive variant tags, zero-copy borrowed views and worker-parallel shard merging."
kind: "class"
id: "dev.elide.myna.model.Snapshots"
module: "Myna"
---

# ◆ Snapshots

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Snapshots
```

Inheritance: `Object` > `Snapshots`

Arena snapshots and discriminated sum-tables: 8-byte-aligned columnar/row-arena byte layouts with O(1) indexed row access, exhaustive variant tags, zero-copy borrowed views and worker-parallel shard merging. See `docs/snapshots.md`.

## Nested types

- [`Snapshots.Column`](Snapshots.Column.md) (record): One column of a table's common header or of a discriminated variant.
- [`Snapshots.ColumnKind`](Snapshots.ColumnKind.md) (enum class): Kinds of columns carried in a plain record table or discriminated sum-table.
- [`Snapshots.Declarations`](Snapshots.Declarations.md) (record): All snapshot declarations of a module, sorted canonically by name.
- [`Snapshots.Limits`](Snapshots.Limits.md) (record): Required snapshot resource limits.
- [`Snapshots.Snapshot`](Snapshots.Snapshot.md) (record): One declared arena snapshot format.
- [`Snapshots.Table`](Snapshots.Table.md) (record): A table of fixed-stride rows within a snapshot: a plain record table when variants is empty, or a discriminated sum-table with shared common columns and tagged variants.
- [`Snapshots.Variant`](Snapshots.Variant.md) (record): One discriminated variant of a sum-table.

## Fields

### WIRE_RULES
<a id="WIRE_RULES"></a>`public static final int WIRE_RULES`. Bumped only when Myna changes how a snapshot descriptor maps to bytes; part of every hash. Cite: `dev/elide/myna/model/Snapshots.html#WIRE_RULES`
Constant value: `1`.

### HEADER_BYTES
<a id="HEADER_BYTES"></a>`public static final int HEADER_BYTES`. Fixed snapshot frame header size in bytes. Cite: `dev/elide/myna/model/Snapshots.html#HEADER_BYTES`
Constant value: `48`.

### NO_REF
<a id="NO_REF"></a>`public static final long NO_REF`. Encoded sentinel for an absent optional string or row reference. Cite: `dev/elide/myna/model/Snapshots.html#NO_REF`
Constant value: `4294967295L`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
