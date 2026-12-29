---
title: "RustSnapshots"
description: "snapshots.rs: one no_std + alloc module per declared Snapshot with 8-byte-aligned frozen buffers, O(1) borrowed arena cursors, exhaustive discriminated sum-table variant views, and worker-parallel shard merging (docs/snapshots.md)."
kind: "class"
id: "dev.elide.myna.backend.RustSnapshots"
module: "Myna"
---

# ◆ RustSnapshots

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class RustSnapshots
```

Inheritance: `Object` > `RustSnapshots`

`snapshots.rs`: one `no_std` + `alloc` module per declared [`Snapshot`](../model/Snapshots.Snapshot.md) with 8-byte-aligned frozen buffers, O(1) borrowed arena cursors, exhaustive discriminated sum-table variant views, and worker-parallel shard merging (`docs/snapshots.md`).

## Fields

### FILENAME
<a id="FILENAME"></a>`public static final String FILENAME`. `Myna · dev.elide.myna.backend.RustSnapshots#FILENAME` `@NullMarked on package dev.elide.myna.backend` Constant value: `"snapshots.rs"`. Cite: `dev/elide/myna/backend/RustSnapshots.html#FILENAME`
Value (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Constructors

### RustSnapshots()
<a id="&lt;init&gt;()"></a>`public RustSnapshots()`. Declared by the compiler. Creates a new RustSnapshots instance. Cite: `dev/elide/myna/backend/RustSnapshots.html#<init>()`

## Methods

### applies(Seam.Module)
<a id="applies(dev.elide.myna.model.Seam.Module)"></a>`public static boolean applies(Seam.Module module)`. `Myna · dev.elide.myna.backend.RustSnapshots#applies(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustSnapshots.html#applies(dev.elide.myna.model.Seam.Module)`

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.RustSnapshots#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustSnapshots.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
