---
title: "HirTinySnapshot.TinyItemCursor"
description: "Flyweight row cursor over table TinyItem."
kind: "class"
id: "fixture.snapshots.HirTinySnapshot$TinyItemCursor"
module: "Myna"
---

# ◆ HirTinySnapshot.TinyItemCursor

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirTinySnapshot`](HirTinySnapshot.md).

```java
public final class HirTinySnapshot.TinyItemCursor
```

Inheritance: `Object` > `TinyItemCursor`

Flyweight row cursor over table `TinyItem`.

## Methods

### count()
<a id="count()"></a>`public int count()`. Returns the total number of rows in `TinyItem`. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#count()`
Returns `int`: the row count.

### row()
<a id="row()"></a>`public int row()`. Returns the current zero-based row index. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#row()`
Returns `int`: the current row index.

### next()
<a id="next()"></a>`public boolean next()`. Advances to the next row if one exists. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#next()`
Returns `boolean`: `true` when positioned on a valid row.

### seek(int)
<a id="seek(int)"></a>`public HirTinySnapshot.TinyItemCursor seek(int targetRow)`. Positions this cursor at `targetRow`. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#seek(int)`
Parameters: `targetRow` `int`: the zero-based row index.
Returns `HirTinySnapshot.TinyItemCursor`: this cursor.

### labelId()
<a id="labelId()"></a>`public int labelId()`. Returns the string ID of `label` on the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#labelId()`
Returns `int`: the string ID, or `NO_REF`.

### label()
<a id="label()"></a>`public String label()`. Reads string column `label` of the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#label()`
Returns `String`: the decoded string.

### payload()
<a id="payload()"></a>`public byte[] payload()`. Copies byte-slice column `payload` of the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#payload()`
Returns `byte[]`: a copy of the byte slice.

### numsCount()
<a id="numsCount()"></a>`public int numsCount()`. Returns the element count of `nums` on the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#numsCount()`
Returns `int`: the element count.

### numsAt(int)
<a id="numsAt(int)"></a>`public int numsAt(int index)`. Returns element `index` of `nums` on the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#numsAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the scalar element.

### peersCount()
<a id="peersCount()"></a>`public int peersCount()`. Returns the element count of `peers` on the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#peersCount()`
Returns `int`: the element count.

### peersAt(int)
<a id="peersAt(int)"></a>`public int peersAt(int index)`. Returns element `index` of `peers` on the current row. Cite: `fixture/snapshots/HirTinySnapshot.TinyItemCursor.html#peersAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
