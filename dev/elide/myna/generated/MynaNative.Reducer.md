---
title: "MynaNative.Reducer"
description: "Function-pointer type for callback Reducer."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$Reducer"
module: "Myna"
---

# ◇ MynaNative.Reducer

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.Reducer extends CFunctionPointer
```

Extends: `CFunctionPointer`

Function-pointer type for callback `Reducer`.

## Methods

### invoke(long, long)
<a id="invoke(long,long)"></a>`long invoke(long left, long right)`. Invokes callback `Reducer`. Cite: `dev/elide/myna/generated/MynaNative.Reducer.html#invoke(long,long)`
Parameters: `left` `long`: the callback argument.
`right` `long`: the callback argument.
Returns `long`: the callback return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
