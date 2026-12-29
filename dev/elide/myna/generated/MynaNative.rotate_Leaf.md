---
title: "MynaNative.rotate_Leaf"
description: "Direct function-pointer type for native leaf seam_rotate_myna_ref."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$rotate_Leaf"
module: "Myna"
---

# ◇ MynaNative.rotate_Leaf

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.rotate_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `seam_rotate_myna_ref`.

## Methods

### invoke(MynaNative.Triple, int, MynaNative.Triple)
<a id="invoke(dev.elide.myna.generated.MynaNative.Triple,int,dev.elide.myna.generated.MynaNative.Triple)"></a>`void invoke(MynaNative.Triple value, int times, MynaNative.Triple result)`. Invokes native leaf `seam_rotate_myna_ref` without a thread-state transition. Cite: `dev/elide/myna/generated/MynaNative.rotate_Leaf.html#invoke(dev.elide.myna.generated.MynaNative.Triple,int,dev.elide.myna.generated.MynaNative.Triple)`
Parameters: `value` `MynaNative.Triple`: the leaf argument.
`times` `int`: the leaf argument.
`result` `MynaNative.Triple`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
