---
title: "MynaNative.lowSigned_Leaf"
description: "Direct function-pointer type for native leaf seam_low_signed."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$lowSigned_Leaf"
module: "Myna"
---

# ◇ MynaNative.lowSigned_Leaf

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.lowSigned_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `seam_low_signed`.

## Methods

### invoke(int)
<a id="invoke(int)"></a>`byte invoke(int value)`. Invokes native leaf `seam_low_signed` without a thread-state transition. Cite: `dev/elide/myna/generated/MynaNative.lowSigned_Leaf.html#invoke(int)`
Parameters: `value` `int`: the leaf argument.
Returns `byte`: the leaf return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
