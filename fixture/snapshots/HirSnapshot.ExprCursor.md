---
title: "HirSnapshot.ExprCursor"
description: "Flyweight row cursor over table Expr."
kind: "class"
id: "fixture.snapshots.HirSnapshot$ExprCursor"
module: "Myna"
---

# ◆ HirSnapshot.ExprCursor

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirSnapshot`](HirSnapshot.md).

```java
public final class HirSnapshot.ExprCursor
```

Inheritance: `Object` > `ExprCursor`

Flyweight row cursor over table `Expr`.

## Methods

### count()
<a id="count()"></a>`public int count()`. Returns the total number of rows in `Expr`. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#count()`
Returns `int`: the row count.

### row()
<a id="row()"></a>`public int row()`. Returns the current zero-based row index. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#row()`
Returns `int`: the current row index.

### next()
<a id="next()"></a>`public boolean next()`. Advances to the next row if one exists. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#next()`
Returns `boolean`: `true` when positioned on a valid row.

### seek(int)
<a id="seek(int)"></a>`public HirSnapshot.ExprCursor seek(int targetRow)`. Positions this cursor at `targetRow`. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#seek(int)`
Parameters: `targetRow` `int`: the zero-based row index.
Returns `HirSnapshot.ExprCursor`: this cursor.

### tag()
<a id="tag()"></a>`public int tag()`. Returns the raw 16-bit variant tag of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#tag()`
Returns `int`: the variant wire tag.

### tagEnum()
<a id="tagEnum()"></a>`public HirSnapshot.ExprTag tagEnum()`. Returns the typed variant tag of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#tagEnum()`
Returns `HirSnapshot.ExprTag`: the variant tag constant.

### spanStart()
<a id="spanStart()"></a>`public int spanStart()`. Reads column `span_start` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#spanStart()`
Returns `int`: the column value.

### spanEnd()
<a id="spanEnd()"></a>`public int spanEnd()`. Reads column `span_end` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#spanEnd()`
Returns `int`: the column value.

### intLit_value()
<a id="intLit_value()"></a>`public long intLit_value()`. Reads column `value` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#intLit_value()`
Returns `long`: the column value.

### intLit_hexLiteral()
<a id="intLit_hexLiteral()"></a>`public boolean intLit_hexLiteral()`. Reads column `hex_literal` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#intLit_hexLiteral()`
Returns `boolean`: the column value.

### strLit_textId()
<a id="strLit_textId()"></a>`public int strLit_textId()`. Returns the string ID of `text` on the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#strLit_textId()`
Returns `int`: the string ID, or `NO_REF`.

### strLit_text()
<a id="strLit_text()"></a>`public String strLit_text()`. Reads string column `text` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#strLit_text()`
Returns `String`: the decoded string.

### binary_op()
<a id="binary_op()"></a>`public byte binary_op()`. Reads column `op` of the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#binary_op()`
Returns `byte`: the column value.

### binary_lhs()
<a id="binary_lhs()"></a>`public int binary_lhs()`. Returns the referenced `Expr` row index of `lhs`. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#binary_lhs()`
Returns `int`: the target row index, or `NO_REF`.

### binary_rhs()
<a id="binary_rhs()"></a>`public int binary_rhs()`. Returns the referenced `Expr` row index of `rhs`. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#binary_rhs()`
Returns `int`: the target row index, or `NO_REF`.

### call_callee()
<a id="call_callee()"></a>`public int call_callee()`. Returns the referenced `Symbol` row index of `callee`. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#call_callee()`
Returns `int`: the target row index, or `NO_REF`.

### call_argsCount()
<a id="call_argsCount()"></a>`public int call_argsCount()`. Returns the element count of `args` on the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#call_argsCount()`
Returns `int`: the element count.

### call_argsAt(int)
<a id="call_argsAt(int)"></a>`public int call_argsAt(int index)`. Returns element `index` of `args` on the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#call_argsAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### call_weightsCount()
<a id="call_weightsCount()"></a>`public int call_weightsCount()`. Returns the element count of `weights` on the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#call_weightsCount()`
Returns `int`: the element count.

### call_weightsAt(int)
<a id="call_weightsAt(int)"></a>`public double call_weightsAt(int index)`. Returns element `index` of `weights` on the current row. Cite: `fixture/snapshots/HirSnapshot.ExprCursor.html#call_weightsAt(int)`
Parameters: `index` `int`: the zero-based element index.
Returns `double`: the scalar element.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
