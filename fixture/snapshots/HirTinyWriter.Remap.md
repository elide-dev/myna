---
title: "HirTinyWriter.Remap"
description: "Relocated string and table row IDs returned by merge(HirTinyWriter)."
kind: "class"
id: "fixture.snapshots.HirTinyWriter$Remap"
module: "Myna"
---

# ◆ HirTinyWriter.Remap

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirTinyWriter`](HirTinyWriter.md).

```java
public static final class HirTinyWriter.Remap
```

Inheritance: `Object` > `Remap`

Relocated string and table row IDs returned by [`merge(HirTinyWriter)`](HirTinyWriter.md#merge%28fixture.snapshots.HirTinyWriter%29).

## Methods

### string(int)
<a id="string(int)"></a>`public int string(int id)`. Maps an interned string ID from the merged shard. Cite: `fixture/snapshots/HirTinyWriter.Remap.html#string(int)`
Parameters: `id` `int`: the shard string ID.
Returns `int`: the relocated string ID.

### tinyItem(int)
<a id="tinyItem(int)"></a>`public int tinyItem(int row)`. Maps a `TinyItem` row index from the merged shard. Cite: `fixture/snapshots/HirTinyWriter.Remap.html#tinyItem(int)`
Parameters: `row` `int`: the shard row index.
Returns `int`: the relocated row index.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
