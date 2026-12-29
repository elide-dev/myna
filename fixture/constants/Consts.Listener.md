---
title: "Consts.Listener"
description: "Function-pointer type for callback Listener."
kind: "interface"
id: "fixture.constants.Consts$Listener"
module: "Myna"
---

# ◇ Consts.Listener

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public interface Consts.Listener extends CFunctionPointer
```

Extends: `CFunctionPointer`

Function-pointer type for callback `Listener`.

## Methods

### invoke(IsolateThread)
<a id="invoke(org.graalvm.nativeimage.IsolateThread)"></a>`int invoke(IsolateThread isolate)`. Invokes callback `Listener`. Cite: `fixture/constants/Consts.Listener.html#invoke(org.graalvm.nativeimage.IsolateThread)`
Parameters: `isolate` `IsolateThread`: the callback argument.
Returns `int`: the callback return value.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
