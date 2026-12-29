---
title: "ConstsFFM.ListenerUpcalls"
description: "Upcall stub factories for callback Listener."
kind: "class"
id: "fixture.constants.ConstsFFM$ListenerUpcalls"
module: "Myna"
---

# ◆ ConstsFFM.ListenerUpcalls

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsFFM`](ConstsFFM.md).

```java
public static final class ConstsFFM.ListenerUpcalls
```

Inheritance: `Object` > `ListenerUpcalls`

Upcall stub factories for callback `Listener`.

## Methods

### create(ConstsFFM.ListenerCallback, int, Arena)
<a id="create(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment create( ConstsFFM.ListenerCallback target, int sentinel, Arena arena)`. Caller owns arena; keep it alive until native code has stopped using the stub. Cite: `fixture/constants/ConstsFFM.ListenerUpcalls.html#create(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)`
Use a shared arena for native threads.
Exceptions return the supplied sentinel.
A void callback discards exceptions; catch inside the callback to report them.
Parameters: `target` `ConstsFFM.ListenerCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createGeneric(ConstsFFM.ListenerCallback, int, Arena)
<a id="createGeneric(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment createGeneric( ConstsFFM.ListenerCallback target, int sentinel, Arena arena)`. Shared ABI stub for registration-heavy workloads. Cite: `fixture/constants/ConstsFFM.ListenerUpcalls.html#createGeneric(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)`
Same lifetime and exception policy as create.
Parameters: `target` `ConstsFFM.ListenerCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createDirect(ConstsFFM.ListenerCallback, int, Arena)
<a id="createDirect(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment createDirect( ConstsFFM.ListenerCallback target, int sentinel, Arena arena)`. Specializes repeated Native Image calls to this receiver. Cite: `fixture/constants/ConstsFFM.ListenerUpcalls.html#createDirect(fixture.constants.ConstsFFM.ListenerCallback,int,java.lang.foreign.Arena)`
Uses the same arena and exception policy as create.
Parameters: `target` `ConstsFFM.ListenerCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
