---
title: "CellApi.fill_Leaf"
description: "Direct function-pointer type for native leaf cells_fill."
kind: "interface"
id: "fixture.cells.CellApi$fill_Leaf"
module: "Myna"
---

# ◇ CellApi.fill_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.fill_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_fill`.

## Methods

### invoke(CCharPointer, int, int)
<a id="invoke(org.graalvm.nativeimage.c.type.CCharPointer,int,int)"></a>`void invoke(CCharPointer bytes, int count, int value)`. Invokes native leaf `cells_fill` without a thread-state transition. Cite: `fixture/cells/CellApi.fill_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CCharPointer,int,int)`
Parameters: `bytes` `CCharPointer`: the leaf argument.
`count` `int`: the leaf argument.
`value` `int`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
