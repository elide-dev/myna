---
title: "ConstsTruffle.setLevel_Cell"
description: "Leaf import consts_set_level through the Native Image binding."
kind: "class"
id: "fixture.constants.ConstsTruffle$setLevel_Cell"
module: "Myna"
---

# ◆ ConstsTruffle.setLevel_Cell

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsTruffle`](ConstsTruffle.md).

```java
public static final class ConstsTruffle.setLevel_Cell extends NativeCell
```

Inheritance: `Object` > `Node` > [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md) > `setLevel_Cell`

Leaf import consts\_set\_level through the Native Image binding.

## Constructors

### setLevel_Cell()
<a id="&lt;init&gt;()"></a>`public setLevel_Cell()`. Initializes coercion child nodes for `setLevel`. Cite: `fixture/constants/ConstsTruffle.setLevel_Cell.html#<init>()`

## Methods

### create()
<a id="create()"></a>`public static ConstsTruffle.setLevel_Cell create()`. Creates a fresh `setLevel_Cell` node. Cite: `fixture/constants/ConstsTruffle.setLevel_Cell.html#create()`
Returns `ConstsTruffle.setLevel_Cell`: the new cell node.

### invoke(byte, long)
<a id="invoke(byte,long)"></a>`public static void invoke(byte level, long session)`. The call with native carriers and raw addresses: no coercion, no borrow and no allocation. Cite: `fixture/constants/ConstsTruffle.setLevel_Cell.html#invoke(byte,long)`
The caller keeps every address valid for the call and passes any length itself.
Parameters: `level` `byte`: the raw call argument.
`session` `long`: the raw call argument.

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public Object execute(Object[] arguments)`. Executes the cell with guest `arguments`. Cite: `fixture/constants/ConstsTruffle.setLevel_Cell.html#execute(java.lang.Object[])`
Parameters: `arguments` `Object[]`: the guest call arguments.
Returns `Object`: the guest call result.
Overrides `execute()`.

## Inherited members

- From class [`NativeCell`](../../dev/elide/myna/truffle/NativeCell.md): [`arity`](../../dev/elide/myna/truffle/NativeCell.md#arity%28%29), [`checkArity`](../../dev/elide/myna/truffle/NativeCell.md#checkArity%28java.lang.Object[]%29), [`executeBoolean`](../../dev/elide/myna/truffle/NativeCell.md#executeBoolean%28java.lang.Object[]%29), [`executeDouble`](../../dev/elide/myna/truffle/NativeCell.md#executeDouble%28java.lang.Object[]%29), [`executeInt`](../../dev/elide/myna/truffle/NativeCell.md#executeInt%28java.lang.Object[]%29), [`executeLong`](../../dev/elide/myna/truffle/NativeCell.md#executeLong%28java.lang.Object[]%29), [`function`](../../dev/elide/myna/truffle/NativeCell.md#function%28%29), [`name`](../../dev/elide/myna/truffle/NativeCell.md#name%28%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
