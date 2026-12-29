---
title: "OwnedFFM.ResourceFactory"
description: "On successful return, takes sole ownership and returns a non-null consumer owner."
kind: "interface"
id: "fixture.constants.owned.OwnedFFM$ResourceFactory"
module: "Myna"
---

# ◇ OwnedFFM.ResourceFactory

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Interface in [`fixture.constants.owned`](index.md). Nested in [`OwnedFFM`](OwnedFFM.md).

```java
@FunctionalInterface
public interface OwnedFFM.ResourceFactory<T>
```

On successful return, takes sole ownership and returns a non-null consumer owner. On failure, undo registrations without freeing; the generated factory destroys the value. The consumer must keep the library arena alive until destruction, guard all borrows, and enforce requiredThread for access and destruction (null permits shared ownership).

**Type parameters**

- `<T>`: the consumer owner type

## Methods

### adopt(MemorySegment, OwnedFFM.NativeDestructor, Thread)
<a id="adopt(java.lang.foreign.MemorySegment,fixture.constants.owned.OwnedFFM.NativeDestructor,java.lang.Thread)"></a>`T adopt(MemorySegment address, OwnedFFM.NativeDestructor destructor, Thread requiredThread) throws Throwable`. Adopts ownership of `address`. Cite: `fixture/constants/owned/OwnedFFM.ResourceFactory.html#adopt(java.lang.foreign.MemorySegment,fixture.constants.owned.OwnedFFM.NativeDestructor,java.lang.Thread)`
Parameters: `address` `MemorySegment`: the created resource handle segment.
`destructor` `OwnedFFM.NativeDestructor`: the destructor releasing `address`.
`requiredThread` `Thread`: the required access and destruction thread, or `null` when shared.
Returns `T`: the non-null consumer owner.
Throws: `Throwable`: if adoption fails.
