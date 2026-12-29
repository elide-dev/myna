---
title: "CellApi.peek_Leaf"
description: "Direct function-pointer type for native leaf cells_peek."
kind: "interface"
id: "fixture.cells.CellApi$peek_Leaf"
module: "Myna"
---

# ◇ CellApi.peek_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.peek_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_peek`.

## Methods

### invoke(CLongPointer)
<a id="invoke(org.graalvm.nativeimage.c.type.CLongPointer)"></a>`long invoke(CLongPointer cell)`. Invokes native leaf `cells_peek` without a thread-state transition. Cite: `fixture/cells/CellApi.peek_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CLongPointer)`
Parameters: `cell` `CLongPointer`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
