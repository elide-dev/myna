---
title: "JavaSnapshots"
description: "Java backend for arena snapshots and discriminated sum-tables: per snapshot \u003cName\u003eSnapshot (pure JDK 25 byte[] slice and MemorySegment readers, direct O(1) accessors, exhaustive variant tags and flyweight cursors), \u003cName\u003eWriter, \u003cName\u003eException, and optional \u003cName\u003eNativeSnapshot (SubstrateVM Pointer reader)."
kind: "class"
id: "dev.elide.myna.backend.JavaSnapshots"
module: "Myna"
---

# ◆ JavaSnapshots

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class JavaSnapshots
```

Inheritance: `Object` > `JavaSnapshots`

Java backend for arena snapshots and discriminated sum-tables: per snapshot `
<Name>Snapshot` (pure JDK 25 `byte[]` slice and `MemorySegment` readers, direct O(1) accessors, exhaustive variant tags and flyweight cursors), `<Name>Writer`, `
<Name>Exception`, and optional `<Name>NativeSnapshot` (SubstrateVM `Pointer` reader).

## Constructors

### JavaSnapshots()
<a id="&lt;init&gt;()"></a>`public JavaSnapshots()`. Declared by the compiler. Creates a new JavaSnapshots instance. Cite: `dev/elide/myna/backend/JavaSnapshots.html#<init>()`

## Methods

### applies(Seam.Module)
<a id="applies(dev.elide.myna.model.Seam.Module)"></a>`public static boolean applies(Seam.Module module)`. `Myna · dev.elide.myna.backend.JavaSnapshots#applies(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaSnapshots.html#applies(dev.elide.myna.model.Seam.Module)`

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public SortedMap<String, String> generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.JavaSnapshots#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaSnapshots.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `SortedMap<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
