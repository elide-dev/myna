---
title: "HirSnapshot.ModuleUnitCursor"
description: "Flyweight row cursor over table ModuleUnit."
kind: "class"
id: "fixture.snapshots.HirSnapshot$ModuleUnitCursor"
module: "Myna"
---

# ◆ HirSnapshot.ModuleUnitCursor

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirSnapshot`](HirSnapshot.md).

```java
public final class HirSnapshot.ModuleUnitCursor
```

Inheritance: `Object` > `ModuleUnitCursor`

Flyweight row cursor over table `ModuleUnit`.

## Methods

### count()
<a id="count()"></a>`public int count()`. Returns the total number of rows in `ModuleUnit`. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#count()`
Returns `int`: the row count.

### row()
<a id="row()"></a>`public int row()`. Returns the current zero-based row index. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#row()`
Returns `int`: the current row index.

### next()
<a id="next()"></a>`public boolean next()`. Advances to the next row if one exists. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#next()`
Returns `boolean`: `true` when positioned on a valid row.

### seek(int)
<a id="seek(int)"></a>`public HirSnapshot.ModuleUnitCursor seek(int targetRow)`. Positions this cursor at `targetRow`. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#seek(int)`
Parameters: `targetRow` `int`: the zero-based row index.
Returns `HirSnapshot.ModuleUnitCursor`: this cursor.

### nameId()
<a id="nameId()"></a>`public int nameId()`. Returns the string ID of `name` on the current row. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#nameId()`
Returns `int`: the string ID, or `NO_REF`.

### name()
<a id="name()"></a>`public String name()`. Reads string column `name` of the current row. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#name()`
Returns `String`: the decoded string.

### symbolsCount()
<a id="symbolsCount()"></a>`public int symbolsCount()`. Returns the element count of `symbols` on the current row. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#symbolsCount()`
Returns `int`: the element count.

### symbolsAt(int)
<a id="symbolsAt(int)"></a>`public int symbolsAt(int index)`. Returns element `index` of `symbols` on the current row. Cite: `fixture/snapshots/HirSnapshot.ModuleUnitCursor.html#symbolsAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
