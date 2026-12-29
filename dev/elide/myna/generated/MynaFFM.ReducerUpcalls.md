---
title: "MynaFFM.ReducerUpcalls"
description: "Upcall stub factories for callback Reducer."
kind: "class"
id: "dev.elide.myna.generated.MynaFFM$ReducerUpcalls"
module: "Myna"
---

# ◆ MynaFFM.ReducerUpcalls

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md). Nested in [`MynaFFM`](MynaFFM.md).

```java
public static final class MynaFFM.ReducerUpcalls
```

Inheritance: `Object` > `ReducerUpcalls`

Upcall stub factories for callback `Reducer`.

## Methods

### create(MynaFFM.ReducerCallback, long, Arena)
<a id="create(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)"></a>`public static MemorySegment create( MynaFFM.ReducerCallback target, long sentinel, Arena arena)`. Caller owns arena; keep it alive until native code has stopped using the stub. Cite: `dev/elide/myna/generated/MynaFFM.ReducerUpcalls.html#create(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)`
Use a shared arena for native threads.
Exceptions return the supplied sentinel.
A void callback discards exceptions; catch inside the callback to report them.
Parameters: `target` `MynaFFM.ReducerCallback`: the Java callback target.
`sentinel` `long`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createGeneric(MynaFFM.ReducerCallback, long, Arena)
<a id="createGeneric(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)"></a>`public static MemorySegment createGeneric( MynaFFM.ReducerCallback target, long sentinel, Arena arena)`. Shared ABI stub for registration-heavy workloads. Cite: `dev/elide/myna/generated/MynaFFM.ReducerUpcalls.html#createGeneric(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)`
Same lifetime and exception policy as create.
Parameters: `target` `MynaFFM.ReducerCallback`: the Java callback target.
`sentinel` `long`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createDirect(MynaFFM.ReducerCallback, long, Arena)
<a id="createDirect(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)"></a>`public static MemorySegment createDirect( MynaFFM.ReducerCallback target, long sentinel, Arena arena)`. Specializes repeated Native Image calls to this receiver. Cite: `dev/elide/myna/generated/MynaFFM.ReducerUpcalls.html#createDirect(dev.elide.myna.generated.MynaFFM.ReducerCallback,long,java.lang.foreign.Arena)`
Uses the same arena and exception policy as create.
Parameters: `target` `MynaFFM.ReducerCallback`: the Java callback target.
`sentinel` `long`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
