---
title: "OwnedOwnership.ResourceFactory"
description: "Takes sole ownership on successful return."
kind: "interface"
id: "fixture.constants.owned.OwnedOwnership$ResourceFactory"
module: "Myna"
---

# ◇ OwnedOwnership.ResourceFactory

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Interface in [`fixture.constants.owned`](index.md). Nested in [`OwnedOwnership`](OwnedOwnership.md).

```java
@FunctionalInterface
public interface OwnedOwnership.ResourceFactory<T>
```

Takes sole ownership on successful return. On exception, ownership stays with the generator. Must return a non-null owner. Failed adoption must undo registrations without freeing address. The consumer manages GC registration, access guards, and exactly-once destruction. requiredThread is null for shared resources; otherwise access AND destruction require it.

**Type parameters**

- `<T>`: the consumer owner type

## Methods

### adopt(long, OwnedOwnership.NativeDestructor, Thread)
<a id="adopt(long,fixture.constants.owned.OwnedOwnership.NativeDestructor,java.lang.Thread)"></a>`T adopt(long address, OwnedOwnership.NativeDestructor destructor, Thread requiredThread)`. Adopts ownership of `address`. Cite: `fixture/constants/owned/OwnedOwnership.ResourceFactory.html#adopt(long,fixture.constants.owned.OwnedOwnership.NativeDestructor,java.lang.Thread)`
Parameters: `address` `long`: the created native resource address.
`destructor` `OwnedOwnership.NativeDestructor`: the destructor releasing `address`.
`requiredThread` `Thread`: the required access and destruction thread, or `null` when shared.
Returns `T`: the non-null consumer owner.
