---
title: "CellApi.lowByte_Leaf"
description: "Direct function-pointer type for native leaf cells_low_byte."
kind: "interface"
id: "fixture.cells.CellApi$lowByte_Leaf"
module: "Myna"
---

# ◇ CellApi.lowByte_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.lowByte_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_low_byte`.

## Methods

### invoke(long)
<a id="invoke(long)"></a>`byte invoke(long value)`. Invokes native leaf `cells_low_byte` without a thread-state transition. Cite: `fixture/cells/CellApi.lowByte_Leaf.html#invoke(long)`
Parameters: `value` `long`: the leaf argument.
Returns `byte`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
