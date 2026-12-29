---
title: "MynaNative.Visitor"
description: "Function-pointer type for callback Visitor."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$Visitor"
module: "Myna"
---

# ◇ MynaNative.Visitor

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.Visitor extends CFunctionPointer
```

Extends: `CFunctionPointer`

Function-pointer type for callback `Visitor`.

## Methods

### invoke(IsolateThread, long)
<a id="invoke(org.graalvm.nativeimage.IsolateThread,long)"></a>`int invoke(IsolateThread isolate, long value)`. Invokes callback `Visitor`. Cite: `dev/elide/myna/generated/MynaNative.Visitor.html#invoke(org.graalvm.nativeimage.IsolateThread,long)`
Parameters: `isolate` `IsolateThread`: the callback argument.
`value` `long`: the callback argument.
Returns `int`: the callback return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
