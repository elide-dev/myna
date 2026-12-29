---
title: "CellApi.checksum_Leaf"
description: "Direct function-pointer type for native leaf cells_checksum."
kind: "interface"
id: "fixture.cells.CellApi$checksum_Leaf"
module: "Myna"
---

# ◇ CellApi.checksum_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.checksum_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_checksum`.

## Methods

### invoke(CCharPointer, long)
<a id="invoke(org.graalvm.nativeimage.c.type.CCharPointer,long)"></a>`long invoke(CCharPointer bytes, long count)`. Invokes native leaf `cells_checksum` without a thread-state transition. Cite: `fixture/cells/CellApi.checksum_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CCharPointer,long)`
Parameters: `bytes` `CCharPointer`: the leaf argument.
`count` `long`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
