---
title: "dev.elide.myna.model"
kind: "package"
id: "dev.elide.myna.model"
module: "Myna"
---

# ▣ dev.elide.myna.model

[Myna](../../../../index.md) · Every page: [llms.txt](../../../../llms.txt)

Package in Myna. Reference types generally default to non-null in this null-marked scope.

```java
@NullMarked

```

Annotation contracts include null-marked.

## Classes

- [`Names`](Names.md): Generated names for constants, enums and flag sets, shared by every backend.
- [`Persisted`](Persisted.md): Persisted formats (myna#167): versioned byte layouts of tagged nodes with backward references, declared as families of nodes and the formats over them.
- [`PersistedLayout`](PersistedLayout.md): The resolved byte layout of one family of a validated module: tags, offsets, sizes, reference targets and the per-format layout fingerprint.
- [`Seam`](Seam.md): Language-neutral, immutable ABI model.
- [`SnapshotLayout`](SnapshotLayout.md): Resolved byte layout of one Snapshot in a validated module: table indices, natural member offsets, fixed 8-byte-aligned row strides, variant layouts, and the deterministic 64-bit layout fingerprint shared by Rust and Java readers and writers.
- [`Snapshots`](Snapshots.md): Arena snapshots and discriminated sum-tables: 8-byte-aligned columnar/row-arena byte layouts with O(1) indexed row access, exhaustive variant tags, zero-copy borrowed views and worker-parallel shard merging.
