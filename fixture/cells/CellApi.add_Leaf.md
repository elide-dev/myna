---
title: "CellApi.add_Leaf"
description: "Direct function-pointer type for native leaf cells_add."
kind: "interface"
id: "fixture.cells.CellApi$add_Leaf"
module: "Myna"
---

# ◇ CellApi.add_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.add_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_add`.

## Methods

### invoke(int, int)
<a id="invoke(int,int)"></a>`int invoke(int left, int right)`. Invokes native leaf `cells_add` without a thread-state transition. Cite: `fixture/cells/CellApi.add_Leaf.html#invoke(int,int)`
Parameters: `left` `int`: the leaf argument.
`right` `int`: the leaf argument.
Returns `int`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
