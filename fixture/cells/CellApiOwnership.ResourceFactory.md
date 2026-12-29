---
title: "CellApiOwnership.ResourceFactory"
description: "Takes sole ownership on successful return."
kind: "interface"
id: "fixture.cells.CellApiOwnership$ResourceFactory"
module: "Myna"
---

# ◇ CellApiOwnership.ResourceFactory

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApiOwnership`](CellApiOwnership.md).

```java
@FunctionalInterface
public interface CellApiOwnership.ResourceFactory<T>
```

Takes sole ownership on successful return. On exception, ownership stays with the generator. Must return a non-null owner. Failed adoption must undo registrations without freeing address. The consumer manages GC registration, access guards, and exactly-once destruction. requiredThread is null for shared resources; otherwise access AND destruction require it.

**Type parameters**

- `<T>`: the consumer owner type

## Methods

### adopt(long, CellApiOwnership.NativeDestructor, Thread)
<a id="adopt(long,fixture.cells.CellApiOwnership.NativeDestructor,java.lang.Thread)"></a>`T adopt(long address, CellApiOwnership.NativeDestructor destructor, Thread requiredThread)`. Adopts ownership of `address`. Cite: `fixture/cells/CellApiOwnership.ResourceFactory.html#adopt(long,fixture.cells.CellApiOwnership.NativeDestructor,java.lang.Thread)`
Parameters: `address` `long`: the created native resource address.
`destructor` `CellApiOwnership.NativeDestructor`: the destructor releasing `address`.
`requiredThread` `Thread`: the required access and destruction thread, or `null` when shared.
Returns `T`: the non-null consumer owner.
