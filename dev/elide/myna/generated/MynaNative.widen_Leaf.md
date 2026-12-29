---
title: "MynaNative.widen_Leaf"
description: "Direct function-pointer type for native leaf seam_widen."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$widen_Leaf"
module: "Myna"
---

# ◇ MynaNative.widen_Leaf

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.widen_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `seam_widen`.

## Methods

### invoke(byte, int, …)
<a id="invoke(byte,int,short,int,boolean)"></a>`int invoke( byte signedByte, int unsignedByte, short signedShort, int unsignedShort, boolean flag)`. Invokes native leaf `seam_widen` without a thread-state transition. Cite: `dev/elide/myna/generated/MynaNative.widen_Leaf.html#invoke(byte,int,short,int,boolean)`
Parameters: `signedByte` `byte`: the leaf argument.
`unsignedByte` `int`: the leaf argument.
`signedShort` `short`: the leaf argument.
`unsignedShort` `int`: the leaf argument.
`flag` `boolean`: the leaf argument.
Returns `int`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
