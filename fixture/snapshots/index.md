---
title: "fixture.snapshots"
kind: "package"
id: "fixture.snapshots"
module: "Myna"
---

# ▣ fixture.snapshots

[Myna](../../index.md) · Every page: [llms.txt](../../llms.txt)

Package in Myna.

## Classes

- [`HirNativeSnapshot`](HirNativeSnapshot.md): Zero-copy SubstrateVM Pointer view over arena snapshot Hir.
- [`HirSnapshot`](HirSnapshot.md): Borrowed read-only view and cursors for arena snapshot Hir.
- [`HirTinySnapshot`](HirTinySnapshot.md): Borrowed read-only view and cursors for arena snapshot HirTiny.
- [`HirTinyWriter`](HirTinyWriter.md): Canonical arena writer and worker-shard merger for snapshot HirTiny.
- [`HirWriter`](HirWriter.md): Canonical arena writer and worker-shard merger for snapshot Hir.
- [`MynaNativeConstants`](MynaNativeConstants.md): Named constants of seam hir\_fixture: literal primitives, no imports, no static initializer.

## Exceptions

- [`HirException`](HirException.md): Validation or encoding failure for arena snapshot Hir.
- [`HirTinyException`](HirTinyException.md): Validation or encoding failure for arena snapshot HirTiny.
