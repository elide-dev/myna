---
title: "CellApi.rawLength_Leaf"
description: "Direct function-pointer type for native leaf cells_raw_length."
kind: "interface"
id: "fixture.cells.CellApi$rawLength_Leaf"
module: "Myna"
---

# ◇ CellApi.rawLength_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.rawLength_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_raw_length`.

## Methods

### invoke(VoidPointer)
<a id="invoke(org.graalvm.nativeimage.c.type.VoidPointer)"></a>`long invoke(VoidPointer text)`. Invokes native leaf `cells_raw_length` without a thread-state transition. Cite: `fixture/cells/CellApi.rawLength_Leaf.html#invoke(org.graalvm.nativeimage.c.type.VoidPointer)`
Parameters: `text` `VoidPointer`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
