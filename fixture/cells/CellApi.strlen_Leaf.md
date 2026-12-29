---
title: "CellApi.strlen_Leaf"
description: "Direct function-pointer type for native leaf cells_strlen."
kind: "interface"
id: "fixture.cells.CellApi$strlen_Leaf"
module: "Myna"
---

# ◇ CellApi.strlen_Leaf

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.strlen_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `cells_strlen`.

## Methods

### invoke(CCharPointer)
<a id="invoke(org.graalvm.nativeimage.c.type.CCharPointer)"></a>`long invoke(CCharPointer text)`. Invokes native leaf `cells_strlen` without a thread-state transition. Cite: `fixture/cells/CellApi.strlen_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CCharPointer)`
Parameters: `text` `CCharPointer`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
