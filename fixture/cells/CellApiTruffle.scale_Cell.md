---
title: "CellApiTruffle.scale_Cell"
description: "Leaf import cells_scale through the Native Image binding."
kind: "class"
id: "fixture.cells.CellApiTruffle$scale_Cell"
module: "Myna"
---

# ◆ CellApiTruffle.scale_Cell

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiTruffle`](CellApiTruffle.md).

```java
public static final class CellApiTruffle.scale_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `scale_Cell`

Leaf import cells\_scale through the Native Image binding.

## Constructors

### scale_Cell()
<a id="&lt;init&gt;()"></a>`public scale_Cell()`. Initializes coercion child nodes for `scale`. Cite: `fixture/cells/CellApiTruffle.scale_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static CellApiTruffle.scale_Cell create()`. Creates a fresh `scale_Cell` node. Cite: `fixture/cells/CellApiTruffle.scale_Cell.html#create()`
Returns `CellApiTruffle.scale_Cell`: the new cell node.

### invoke(float, double)
<a id="invoke(float,double)"></a>`public static double invoke(float value, double factor)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/cells/CellApiTruffle.scale_Cell.html#invoke(float,double)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `value` `float`: the raw call argument.
`factor` `double`: the raw call argument.
Returns `double`: the converted result.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.scale_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

### executeDouble(Object[])
<a id="executeDouble(java.lang.Object[])"></a>`public double executeDouble(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.scale_Cell.html#executeDouble(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `double`: the guest call result.
Overrides `executeDouble()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeInt`](../../dev/elide/myna/truffle/NativeCell.md#executeInt%28java.lang.Object[]%29), [`executeLong`](../../dev/elide/myna/truffle/NativeCell.md#executeLong%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
