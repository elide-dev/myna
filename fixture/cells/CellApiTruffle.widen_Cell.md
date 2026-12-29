---
title: "CellApiTruffle.widen_Cell"
description: "Leaf import cells_widen through the Native Image binding."
kind: "class"
id: "fixture.cells.CellApiTruffle$widen_Cell"
module: "Myna"
---

# ◆ CellApiTruffle.widen_Cell

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiTruffle`](CellApiTruffle.md).

```java
public static final class CellApiTruffle.widen_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `widen_Cell`

Leaf import cells\_widen through the Native Image binding.

## Constructors

### widen_Cell()
<a id="&lt;init&gt;()"></a>`public widen_Cell()`. Initializes coercion child nodes for `widen`. Cite: `fixture/cells/CellApiTruffle.widen_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static CellApiTruffle.widen_Cell create()`. Creates a fresh `widen_Cell` node. Cite: `fixture/cells/CellApiTruffle.widen_Cell.html#create()`
Returns `CellApiTruffle.widen_Cell`: the new cell node.

### invoke(byte, short, …)
<a id="invoke(byte,short,int,boolean)"></a>`public static long invoke(byte small, short medium, int wide, boolean flag)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/cells/CellApiTruffle.widen_Cell.html#invoke(byte,short,int,boolean)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `small` `byte`: the raw call argument.
`medium` `short`: the raw call argument.
`wide` `int`: the raw call argument.
`flag` `boolean`: the raw call argument.
Returns `long`: the converted result.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.widen_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

### executeLong(Object[])
<a id="executeLong(java.lang.Object[])"></a>`public long executeLong(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.widen_Cell.html#executeLong(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `long`: the guest call result.
Overrides `executeLong()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeInt`](../../dev/elide/myna/truffle/NativeCell.md#executeInt%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
