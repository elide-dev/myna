---
title: "ConstsFFM.LibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.constants.ConstsFFM$LibraryBinding"
module: "Myna"
---

# ◆ ConstsFFM.LibraryBinding

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsFFM`](ConstsFFM.md).

```java
public static final class ConstsFFM.LibraryBinding
```

Inheritance: `Object` > `LibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### LibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public LibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### LibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public LibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### blockingStatus_address()
<a id="blockingStatus_address()"></a>`public MemorySegment blockingStatus_address()`. The resolved address of consts_blocking_status, valid while the library arena is open. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#blockingStatus_address()`
Returns `MemorySegment`: the resolved symbol segment.

### setLevel_address()
<a id="setLevel_address()"></a>`public MemorySegment setLevel_address()`. The resolved address of consts_set_level, valid while the library arena is open. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#setLevel_address()`
Returns `MemorySegment`: the resolved symbol segment.

### status_address()
<a id="status_address()"></a>`public MemorySegment status_address()`. The resolved address of consts_status, valid while the library arena is open. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#status_address()`
Returns `MemorySegment`: the resolved symbol segment.

### blockingStatus(MemorySegment)
<a id="blockingStatus(java.lang.foreign.MemorySegment)"></a>`public int blockingStatus(MemorySegment session) throws Throwable`. Invokes `blockingStatus` against this library binding. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#blockingStatus(java.lang.foreign.MemorySegment)`
Parameters: `session` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### setLevel(byte, MemorySegment)
<a id="setLevel(byte,java.lang.foreign.MemorySegment)"></a>`public void setLevel(byte level, MemorySegment session) throws Throwable`. Invokes `setLevel` against this library binding. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#setLevel(byte,java.lang.foreign.MemorySegment)`
Parameters: `level` `byte`: the call argument.
`session` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### status(MemorySegment)
<a id="status(java.lang.foreign.MemorySegment)"></a>`public int status(MemorySegment view) throws Throwable`. Invokes `status` against this library binding. Cite: `fixture/constants/ConstsFFM.LibraryBinding.html#status(java.lang.foreign.MemorySegment)`
Parameters: `view` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
