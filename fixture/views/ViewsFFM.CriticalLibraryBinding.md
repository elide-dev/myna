---
title: "ViewsFFM.CriticalLibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.views.ViewsFFM$CriticalLibraryBinding"
module: "Myna"
---

# ◆ ViewsFFM.CriticalLibraryBinding

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.views`](index.md). Nested in [`ViewsFFM`](ViewsFFM.md).

```java
public static final class ViewsFFM.CriticalLibraryBinding
```

Inheritance: `Object` > `CriticalLibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### CriticalLibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public CriticalLibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### CriticalLibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public CriticalLibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### empty_address()
<a id="empty_address()"></a>`public MemorySegment empty_address()`. The resolved address of views_empty, valid while the library arena is open. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#empty_address()`
Returns `MemorySegment`: the resolved symbol segment.

### program_address()
<a id="program_address()"></a>`public MemorySegment program_address()`. The resolved address of views_program, valid while the library arena is open. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#program_address()`
Returns `MemorySegment`: the resolved symbol segment.

### empty()
<a id="empty()"></a>`public MemorySegment empty() throws Throwable`. Invokes `empty` against this library binding. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#empty()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### program()
<a id="program()"></a>`public MemorySegment program() throws Throwable`. Invokes `program` against this library binding. Cite: `fixture/views/ViewsFFM.CriticalLibraryBinding.html#program()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
