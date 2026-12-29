---
title: "CellApi.poke_Leaf"
description: "Direct function-pointer type for native leaf cells_poke."
kind: "interface"
id: "fixture.cells.CellApi$poke_Leaf"
module: "Myna"
---

# ◇ CellApi.poke_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.poke_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_poke`.

## Methods

### invoke(CLongPointer, long)
<a id="invoke(org.graalvm.nativeimage.c.type.CLongPointer,long)"></a>`void invoke(CLongPointer cell, long value)`. Invokes native leaf `cells_poke` without a thread-state transition. Cite: `fixture/cells/CellApi.poke_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CLongPointer,long)`
Parameters: `cell` `CLongPointer`: the leaf argument.
`value` `long`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
