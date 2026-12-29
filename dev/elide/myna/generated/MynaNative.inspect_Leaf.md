---
title: "MynaNative.inspect_Leaf"
description: "Direct function-pointer type for native leaf seam_inspect."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$inspect_Leaf"
module: "Myna"
---

# ◇ MynaNative.inspect_Leaf

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.inspect_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `seam_inspect`.

## Methods

### invoke(CLongPointer)
<a id="invoke(org.graalvm.nativeimage.c.type.CLongPointer)"></a>`long invoke(CLongPointer value)`. Invokes native leaf `seam_inspect` without a thread-state transition. Cite: `dev/elide/myna/generated/MynaNative.inspect_Leaf.html#invoke(org.graalvm.nativeimage.c.type.CLongPointer)`
Parameters: `value` `CLongPointer`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
