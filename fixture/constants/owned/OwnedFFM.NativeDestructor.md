---
title: "OwnedFFM.NativeDestructor"
description: "Releases a native resource allocation at address."
kind: "interface"
id: "fixture.constants.owned.OwnedFFM$NativeDestructor"
module: "Myna"
---

# ◇ OwnedFFM.NativeDestructor

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Interface in [`fixture.constants.owned`](index.md). Nested in [`OwnedFFM`](OwnedFFM.md).

```java
@FunctionalInterface
public interface OwnedFFM.NativeDestructor
```

Releases a native resource allocation at `address`.

## Methods

### destroy(MemorySegment)
<a id="destroy(java.lang.foreign.MemorySegment)"></a>`void destroy(MemorySegment address) throws Throwable`. Destroys the native resource at `address`. Cite: `fixture/constants/owned/OwnedFFM.NativeDestructor.html#destroy(java.lang.foreign.MemorySegment)`
Parameters: `address` `MemorySegment`: the resource handle segment.
Throws: `Throwable`: if native destruction fails.
