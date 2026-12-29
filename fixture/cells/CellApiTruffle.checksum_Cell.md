---
title: "CellApiTruffle.checksum_Cell"
description: "Leaf import cells_checksum through the Native Image binding."
kind: "class"
id: "fixture.cells.CellApiTruffle$checksum_Cell"
module: "Myna"
---

# ◆ CellApiTruffle.checksum_Cell

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiTruffle`](CellApiTruffle.md).

```java
public static final class CellApiTruffle.checksum_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `checksum_Cell`

Leaf import cells\_checksum through the Native Image binding.

## Constructors

### checksum_Cell()
<a id="&lt;init&gt;()"></a>`public checksum_Cell()`. Initializes coercion child nodes for `checksum`. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static CellApiTruffle.checksum_Cell create()`. Creates a fresh `checksum_Cell` node. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#create()`
Returns `CellApiTruffle.checksum_Cell`: the new cell node.

### invoke(long, long)
<a id="invoke(long,long)"></a>`public static long invoke(long bytes, long count)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#invoke(long,long)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `bytes` `long`: the raw call argument.
`count` `long`: the raw call argument.
Returns `long`: the converted result.

### invoke(byte[], int, int)
<a id="invoke(byte[],int,int)"></a>`public static long invoke(byte[] bytes, int bytes$offset, int bytes$length)`. Checked read-only ranges, valid only for this call. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#invoke(byte[],int,int)`
Parameters: `bytes` `byte[]`: the call or range argument.
`bytes$offset` `int`: the call or range argument.
`bytes$length` `int`: the call or range argument.
Returns `long`: the converted result.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

### executeLong(Object[])
<a id="executeLong(java.lang.Object[])"></a>`public long executeLong(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/cells/CellApiTruffle.checksum_Cell.html#executeLong(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `long`: the guest call result.
Overrides `executeLong()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeInt`](../../dev/elide/myna/truffle/NativeCell.md#executeInt%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
