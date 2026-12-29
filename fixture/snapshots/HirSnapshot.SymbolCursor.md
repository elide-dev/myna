---
title: "HirSnapshot.SymbolCursor"
description: "Flyweight row cursor over table Symbol."
kind: "class"
id: "fixture.snapshots.HirSnapshot$SymbolCursor"
module: "Myna"
---

# ◆ HirSnapshot.SymbolCursor

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirSnapshot`](HirSnapshot.md).

```java
public final class HirSnapshot.SymbolCursor
```

Inheritance: `Object` > `SymbolCursor`

Flyweight row cursor over table `Symbol`.

## Methods

### count()
<a id="count()"></a>`public int count()`. Returns the total number of rows in `Symbol`. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#count()`
Returns `int`: the row count.

### row()
<a id="row()"></a>`public int row()`. Returns the current zero-based row index. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#row()`
Returns `int`: the current row index.

### next()
<a id="next()"></a>`public boolean next()`. Advances to the next row if one exists. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#next()`
Returns `boolean`: `true` when positioned on a valid row.

### seek(int)
<a id="seek(int)"></a>`public HirSnapshot.SymbolCursor seek(int targetRow)`. Positions this cursor at `targetRow`. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#seek(int)`
Parameters: `targetRow` `int`: the zero-based row index.
Returns `HirSnapshot.SymbolCursor`: this cursor.

### nameId()
<a id="nameId()"></a>`public int nameId()`. Returns the string ID of `name` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#nameId()`
Returns `int`: the string ID, or `NO_REF`.

### name()
<a id="name()"></a>`public String name()`. Reads string column `name` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#name()`
Returns `String`: the decoded string.

### docId()
<a id="docId()"></a>`public int docId()`. Returns the string ID of `doc` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#docId()`
Returns `int`: the string ID, or `NO_REF`.

### doc()
<a id="doc()"></a>`public String doc()`. Reads string column `doc` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#doc()`
Returns `String`: the decoded string, or `null`.

### modifiers()
<a id="modifiers()"></a>`public short modifiers()`. Reads column `modifiers` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#modifiers()`
Returns `short`: the column value.

### body()
<a id="body()"></a>`public int body()`. Returns the referenced `Expr` row index of `body`. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#body()`
Returns `int`: the target row index, or `NO_REF`.

### overloadsCount()
<a id="overloadsCount()"></a>`public int overloadsCount()`. Returns the element count of `overloads` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#overloadsCount()`
Returns `int`: the element count.

### overloadsAt(int)
<a id="overloadsAt(int)"></a>`public int overloadsAt(int index)`. Returns element `index` of `overloads` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#overloadsAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### lineTableCount()
<a id="lineTableCount()"></a>`public int lineTableCount()`. Returns the element count of `line_table` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#lineTableCount()`
Returns `int`: the element count.

### lineTableAt(int)
<a id="lineTableAt(int)"></a>`public int lineTableAt(int index)`. Returns element `index` of `line_table` on the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#lineTableAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the scalar element.

### metadata()
<a id="metadata()"></a>`public byte[] metadata()`. Copies byte-slice column `metadata` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#metadata()`
Returns `byte[]`: a copy of the byte slice.

### polarity()
<a id="polarity()"></a>`public byte polarity()`. Reads column `polarity` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#polarity()`
Returns `byte`: the column value.

### sentinel()
<a id="sentinel()"></a>`public long sentinel()`. Reads column `sentinel` of the current row. Cite: `fixture/snapshots/HirSnapshot.SymbolCursor.html#sentinel()`
Returns `long`: the column value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
