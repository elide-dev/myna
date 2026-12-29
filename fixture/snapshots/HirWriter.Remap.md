---
title: "HirWriter.Remap"
description: "Relocated string and table row IDs returned by merge(HirWriter)."
kind: "class"
id: "fixture.snapshots.HirWriter$Remap"
module: "Myna"
---

# ◆ HirWriter.Remap

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirWriter`](HirWriter.md).

```java
public static final class HirWriter.Remap
```

Inheritance: `Object` > `Remap`

Relocated string and table row IDs returned by [`merge(HirWriter)`](HirWriter.md#merge%28fixture.snapshots.HirWriter%29).

## Methods

### string(int)
<a id="string(int)"></a>`public int string(int id)`. Maps an interned string ID from the merged shard. Cite: `fixture/snapshots/HirWriter.Remap.html#string(int)`
Parameters: `id` `int`: the shard string ID.
Returns `int`: the relocated string ID.

### expr(int)
<a id="expr(int)"></a>`public int expr(int row)`. Maps a `Expr` row index from the merged shard. Cite: `fixture/snapshots/HirWriter.Remap.html#expr(int)`
Parameters: `row` `int`: the shard row index.
Returns `int`: the relocated row index.

### moduleUnit(int)
<a id="moduleUnit(int)"></a>`public int moduleUnit(int row)`. Maps a `ModuleUnit` row index from the merged shard. Cite: `fixture/snapshots/HirWriter.Remap.html#moduleUnit(int)`
Parameters: `row` `int`: the shard row index.
Returns `int`: the relocated row index.

### symbol(int)
<a id="symbol(int)"></a>`public int symbol(int row)`. Maps a `Symbol` row index from the merged shard. Cite: `fixture/snapshots/HirWriter.Remap.html#symbol(int)`
Parameters: `row` `int`: the shard row index.
Returns `int`: the relocated row index.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
