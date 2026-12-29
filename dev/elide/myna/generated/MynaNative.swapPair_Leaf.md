---
title: "MynaNative.swapPair_Leaf"
description: "Direct function-pointer type for native leaf seam_swap_pair_myna_ref."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$swapPair_Leaf"
module: "Myna"
---

# ◇ MynaNative.swapPair_Leaf

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.swapPair_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `seam_swap_pair_myna_ref`.

## Methods

### invoke(MynaNative.Pair, MynaNative.Pair)
<a id="invoke(dev.elide.myna.generated.MynaNative.Pair,dev.elide.myna.generated.MynaNative.Pair)"></a>`void invoke(MynaNative.Pair value, MynaNative.Pair result)`. Invokes native leaf `seam_swap_pair_myna_ref` without a thread-state transition. Cite: `dev/elide/myna/generated/MynaNative.swapPair_Leaf.html#invoke(dev.elide.myna.generated.MynaNative.Pair,dev.elide.myna.generated.MynaNative.Pair)`
Parameters: `value` `MynaNative.Pair`: the leaf argument.
`result` `MynaNative.Pair`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
