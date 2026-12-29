---
title: "ConstsFFM.CriticalLibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.constants.ConstsFFM$CriticalLibraryBinding"
module: "Myna"
---

# ◆ ConstsFFM.CriticalLibraryBinding

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsFFM`](ConstsFFM.md).

```java
public static final class ConstsFFM.CriticalLibraryBinding
```

Inheritance: `Object` > `CriticalLibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### CriticalLibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public CriticalLibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### CriticalLibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public CriticalLibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### setLevel_address()
<a id="setLevel_address()"></a>`public MemorySegment setLevel_address()`. The resolved address of consts_set_level, valid while the library arena is open. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#setLevel_address()`
Returns `MemorySegment`: the resolved symbol segment.

### status_address()
<a id="status_address()"></a>`public MemorySegment status_address()`. The resolved address of consts_status, valid while the library arena is open. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#status_address()`
Returns `MemorySegment`: the resolved symbol segment.

### setLevel(byte, MemorySegment)
<a id="setLevel(byte,java.lang.foreign.MemorySegment)"></a>`public void setLevel(byte level, MemorySegment session) throws Throwable`. Invokes `setLevel` against this library binding. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#setLevel(byte,java.lang.foreign.MemorySegment)`
Parameters: `level` `byte`: the call argument.
`session` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### status(MemorySegment)
<a id="status(java.lang.foreign.MemorySegment)"></a>`public int status(MemorySegment view) throws Throwable`. Invokes `status` against this library binding. Cite: `fixture/constants/ConstsFFM.CriticalLibraryBinding.html#status(java.lang.foreign.MemorySegment)`
Parameters: `view` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
