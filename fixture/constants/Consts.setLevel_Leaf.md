---
title: "Consts.setLevel_Leaf"
description: "Direct function-pointer type for native leaf consts_set_level."
kind: "interface"
id: "fixture.constants.Consts$setLevel_Leaf"
module: "Myna"
---

# ◇ Consts.setLevel_Leaf

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public interface Consts.setLevel_Leaf extends CFunctionPointer
```

Extends: `CFunctionPointer`

Direct function-pointer type for native leaf `consts_set_level`.

## Methods

### invoke(int, Consts.Session)
<a id="invoke(int,fixture.constants.Consts.Session)"></a>`void invoke(int level, Consts.Session session)`. Invokes native leaf `consts_set_level` without a thread-state transition. Cite: `fixture/constants/Consts.setLevel_Leaf.html#invoke(int,fixture.constants.Consts.Session)`
Parameters: `level` `int`: the leaf argument.
`session` `Consts.Session`: the leaf argument.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
