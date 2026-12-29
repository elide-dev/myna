---
title: "CellApiFFM.NativeDestructor"
description: "Releases a native resource allocation at address."
kind: "interface"
id: "fixture.cells.CellApiFFM$NativeDestructor"
module: "Myna"
---

# ◇ CellApiFFM.NativeDestructor

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApiFFM`](CellApiFFM.md).

```java
@FunctionalInterface
public interface CellApiFFM.NativeDestructor
```

Releases a native resource allocation at `address`.

## Methods

### destroy(MemorySegment)
<a id="destroy(java.lang.foreign.MemorySegment)"></a>`void destroy(MemorySegment address) throws Throwable`. Destroys the native resource at `address`. Cite: `fixture/cells/CellApiFFM.NativeDestructor.html#destroy(java.lang.foreign.MemorySegment)`
Parameters: `address` `MemorySegment`: the resource handle segment.
Throws: `Throwable`: if native destruction fails.
