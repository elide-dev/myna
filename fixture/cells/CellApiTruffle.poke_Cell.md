---
title: "CellApiTruffle.poke_Cell"
description: "Leaf import cells_poke through the Native Image binding."
kind: "class"
id: "fixture.cells.CellApiTruffle$poke_Cell"
module: "Myna"
---

# ◆ CellApiTruffle.poke_Cell

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiTruffle`](CellApiTruffle.md).

```java
public static final class CellApiTruffle.poke_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `poke_Cell`

Leaf import cells\_poke through the Native Image binding.

## Constructors

### poke_Cell()
<a id="&lt;init&gt;()"></a>`public poke_Cell()`. Initializes coercion child nodes for `poke`. Cite: `fixture/cells/CellApiTruffle.poke_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static CellApiTruffle.poke_Cell create()`. Creates a fresh `poke_Cell` node. Cite: `fixture/cells/CellApiTruffle.poke_Cell.html#create()`
Returns `CellApiTruffle.poke_Cell`: the new cell node.

### invoke(long, long)
<a id="invoke(long,long)"></a>`public static void invoke(long cell, long value)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/cells/CellApiTruffle.poke_Cell.html#invoke(long,long)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `cell` `long`: the raw call argument.
`value` `long`: the raw call argument.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.poke_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeInt`](../../dev/elide/myna/truffle/NativeCell.md#executeInt%28java.lang.Object[]%29), [`executeLong`](../../dev/elide/myna/truffle/NativeCell.md#executeLong%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
