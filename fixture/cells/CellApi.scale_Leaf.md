---
title: "CellApi.scale_Leaf"
description: "Direct function-pointer type for native leaf cells_scale."
kind: "interface"
id: "fixture.cells.CellApi$scale_Leaf"
module: "Myna"
---

# ◇ CellApi.scale_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.scale_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_scale`.

## Methods

### invoke(float, double)
<a id="invoke(float,double)"></a>`double invoke(float value, double factor)`. Invokes native leaf `cells_scale` without a thread-state transition. Cite: `fixture/cells/CellApi.scale_Leaf.html#invoke(float,double)`
Parameters: `value` `float`: the leaf argument.
`factor` `double`: the leaf argument.
Returns `double`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
