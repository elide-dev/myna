---
title: "MynaFFM.VisitorUpcalls"
description: "Upcall stub factories for callback Visitor."
kind: "class"
id: "dev.elide.myna.generated.MynaFFM$VisitorUpcalls"
module: "Myna"
---

# ◆ MynaFFM.VisitorUpcalls

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md). Nested in [`MynaFFM`](MynaFFM.md).

```java
public static final class MynaFFM.VisitorUpcalls
```

Inheritance: `Object` > `VisitorUpcalls`

Upcall stub factories for callback `Visitor`.

## Methods

### create(MynaFFM.VisitorCallback, int, Arena)
<a id="create(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment create(MynaFFM.VisitorCallback target, int sentinel, Arena arena)`. Caller owns arena; keep it alive until native code has stopped using the stub. Cite: `dev/elide/myna/generated/MynaFFM.VisitorUpcalls.html#create(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)`
Use a shared arena for native threads.
Exceptions return the supplied sentinel.
A void callback discards exceptions; catch inside the callback to report them.
Parameters: `target` `MynaFFM.VisitorCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createGeneric(MynaFFM.VisitorCallback, int, Arena)
<a id="createGeneric(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment createGeneric( MynaFFM.VisitorCallback target, int sentinel, Arena arena)`. Shared ABI stub for registration-heavy workloads. Cite: `dev/elide/myna/generated/MynaFFM.VisitorUpcalls.html#createGeneric(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)`
Same lifetime and exception policy as create.
Parameters: `target` `MynaFFM.VisitorCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

### createDirect(MynaFFM.VisitorCallback, int, Arena)
<a id="createDirect(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)"></a>`public static MemorySegment createDirect( MynaFFM.VisitorCallback target, int sentinel, Arena arena)`. Specializes repeated Native Image calls to this receiver. Cite: `dev/elide/myna/generated/MynaFFM.VisitorUpcalls.html#createDirect(dev.elide.myna.generated.MynaFFM.VisitorCallback,int,java.lang.foreign.Arena)`
Uses the same arena and exception policy as create.
Parameters: `target` `MynaFFM.VisitorCallback`: the Java callback target.
`sentinel` `int`: the value returned when `target` throws.
`arena` `Arena`: the arena owning the upcall stub.
Returns `MemorySegment`: the upcall stub segment.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
