---
title: "CellApi.swap_Leaf"
description: "Direct function-pointer type for native leaf cells_swap_myna_ref."
kind: "interface"
id: "fixture.cells.CellApi$swap_Leaf"
module: "Myna"
---

# ◇ CellApi.swap_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.swap_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_swap_myna_ref`.

## Methods

### invoke(CellApi.Pair, CellApi.Pair)
<a id="invoke(fixture.cells.CellApi.Pair,fixture.cells.CellApi.Pair)"></a>`void invoke(CellApi.Pair value, CellApi.Pair result)`. Invokes native leaf `cells_swap_myna_ref` without a thread-state transition. Cite: `fixture/cells/CellApi.swap_Leaf.html#invoke(fixture.cells.CellApi.Pair,fixture.cells.CellApi.Pair)`
Parameters: `value` `CellApi.Pair`: the leaf argument.
`result` `CellApi.Pair`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
