---
title: "CellApi.counterNext_Leaf"
description: "Direct function-pointer type for native leaf cells_counter_next."
kind: "interface"
id: "fixture.cells.CellApi$counterNext_Leaf"
module: "Myna"
---

# ◇ CellApi.counterNext_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.counterNext_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_counter_next`.

## Methods

### invoke(CellApi.Counter)
<a id="invoke(fixture.cells.CellApi.Counter)"></a>`long invoke(CellApi.Counter counter)`. Invokes native leaf `cells_counter_next` without a thread-state transition. Cite: `fixture/cells/CellApi.counterNext_Leaf.html#invoke(fixture.cells.CellApi.Counter)`
Parameters: `counter` `CellApi.Counter`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
