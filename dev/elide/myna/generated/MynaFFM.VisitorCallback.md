---
title: "MynaFFM.VisitorCallback"
description: "Functional target for callback Visitor."
kind: "interface"
id: "dev.elide.myna.generated.MynaFFM$VisitorCallback"
module: "Myna"
---

# ◇ MynaFFM.VisitorCallback

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaFFM`](MynaFFM.md).

```java
@FunctionalInterface
public interface MynaFFM.VisitorCallback
```

Functional target for callback `Visitor`.

## Methods

### invoke(MemorySegment, long)
<a id="invoke(java.lang.foreign.MemorySegment,long)"></a>`int invoke(MemorySegment arg0, long arg1) throws Throwable`. Invokes callback `Visitor`. Cite: `dev/elide/myna/generated/MynaFFM.VisitorCallback.html#invoke(java.lang.foreign.MemorySegment,long)`
Parameters: `arg0` `MemorySegment`: the callback argument.
`arg1` `long`: the callback argument.
Returns `int`: the callback return value.
Throws: `Throwable`: if the callback fails.
