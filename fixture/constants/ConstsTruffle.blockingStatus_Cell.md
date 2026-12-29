---
title: "ConstsTruffle.blockingStatus_Cell"
description: "Transitioning import consts_blocking_status through the Native Image binding."
kind: "class"
id: "fixture.constants.ConstsTruffle$blockingStatus_Cell"
module: "Myna"
---

# ◆ ConstsTruffle.blockingStatus_Cell

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsTruffle`](ConstsTruffle.md).

```java
public static final class ConstsTruffle.blockingStatus_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `blockingStatus_Cell`

Transitioning import consts\_blocking\_status through the Native Image binding.

## Constructors

### blockingStatus_Cell()
<a id="&lt;init&gt;()"></a>`public blockingStatus_Cell()`. Initializes coercion child nodes for `blockingStatus`. Cite: `fixture/constants/ConstsTruffle.blockingStatus_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static ConstsTruffle.blockingStatus_Cell create()`. Creates a fresh `blockingStatus_Cell` node. Cite: `fixture/constants/ConstsTruffle.blockingStatus_Cell.html#create()`
Returns `ConstsTruffle.blockingStatus_Cell`: the new cell node.

### invoke(long)
<a id="invoke(long)"></a>`public static int invoke(long session)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/constants/ConstsTruffle.blockingStatus_Cell.html#invoke(long)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `session` `long`: the raw call argument.
Returns `int`: the converted result.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/constants/ConstsTruffle.blockingStatus_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

### executeInt(Object[])
<a id="executeInt(java.lang.Object[])"></a>`public int executeInt(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/constants/ConstsTruffle.blockingStatus_Cell.html#executeInt(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `int`: the guest call result.
Overrides `executeInt()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeLong`](../../dev/elide/myna/truffle/NativeCell.md#executeLong%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
