---
title: "CellApi.widen_Leaf"
description: "Direct function-pointer type for native leaf cells_widen."
kind: "interface"
id: "fixture.cells.CellApi$widen_Leaf"
module: "Myna"
---

# ◇ CellApi.widen_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.widen_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_widen`.

## Methods

### invoke(int, int, …)
<a id="invoke(int,int,int,boolean)"></a>`long invoke(int small, int medium, int wide, boolean flag)`. Invokes native leaf `cells_widen` without a thread-state transition. Cite: `fixture/cells/CellApi.widen_Leaf.html#invoke(int,int,int,boolean)`
Parameters: `small` `int`: the leaf argument.
`medium` `int`: the leaf argument.
`wide` `int`: the leaf argument.
`flag` `boolean`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
