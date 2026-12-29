---
title: "CellApiFFM.ResourceFactory"
description: "On successful return, takes sole ownership and returns a non-null consumer owner."
kind: "interface"
id: "fixture.cells.CellApiFFM$ResourceFactory"
module: "Myna"
---

# ◇ CellApiFFM.ResourceFactory

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApiFFM`](CellApiFFM.md).

```java
@FunctionalInterface
public interface CellApiFFM.ResourceFactory<T>
```

On successful return, takes sole ownership and returns a non-null consumer owner. On failure, undo registrations without freeing; the generated factory destroys the value. The consumer must keep the library arena alive until destruction, guard all borrows, and enforce requiredThread for access and destruction (null permits shared ownership).

**Type parameters**

- `<T>`: the consumer owner type

## Methods

### adopt(MemorySegment, CellApiFFM.NativeDestructor, Thread)
<a id="adopt(java.lang.foreign.MemorySegment,fixture.cells.CellApiFFM.NativeDestructor,java.lang.Thread)"></a>`T adopt(MemorySegment address, CellApiFFM.NativeDestructor destructor, Thread requiredThread) throws Throwable`. Adopts ownership of `address`. Cite: `fixture/cells/CellApiFFM.ResourceFactory.html#adopt(java.lang.foreign.MemorySegment,fixture.cells.CellApiFFM.NativeDestructor,java.lang.Thread)`
Parameters: `address` `MemorySegment`: the created resource handle segment.
`destructor` `CellApiFFM.NativeDestructor`: the destructor releasing `address`.
`requiredThread` `Thread`: the required access and destruction thread, or `null` when shared.
Returns `T`: the non-null consumer owner.
Throws: `Throwable`: if adoption fails.
