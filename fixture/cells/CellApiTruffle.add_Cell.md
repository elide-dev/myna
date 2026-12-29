---
title: "CellApiTruffle.add_Cell"
description: "Leaf import cells_add through the Native Image binding."
kind: "class"
id: "fixture.cells.CellApiTruffle$add_Cell"
module: "Myna"
---

# ◆ CellApiTruffle.add_Cell

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiTruffle`](CellApiTruffle.md).

```java
public static final class CellApiTruffle.add_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `add_Cell`

Leaf import cells\_add through the Native Image binding.

## Constructors

### add_Cell()
<a id="&lt;init&gt;()"></a>`public add_Cell()`. Initializes coercion child nodes for `add`. Cite: `fixture/cells/CellApiTruffle.add_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static CellApiTruffle.add_Cell create()`. Creates a fresh `add_Cell` node. Cite: `fixture/cells/CellApiTruffle.add_Cell.html#create()`
Returns `CellApiTruffle.add_Cell`: the new cell node.

### invoke(int, int)
<a id="invoke(int,int)"></a>`public static int invoke(int left, int right)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/cells/CellApiTruffle.add_Cell.html#invoke(int,int)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `left` `int`: the raw call argument.
`right` `int`: the raw call argument.
Returns `int`: the converted result.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.add_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

### executeInt(Object[])
<a id="executeInt(java.lang.Object[])"></a>`public int executeInt(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.add_Cell.html#executeInt(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `int`: the guest call result.
Overrides `executeInt()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeLong`](../../dev/elide/myna/truffle/NativeCell.md#executeLong%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
