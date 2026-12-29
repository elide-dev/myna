---
title: "OwnedFFM.LibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.constants.owned.OwnedFFM$LibraryBinding"
module: "Myna"
---

# ◆ OwnedFFM.LibraryBinding

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md). Nested in [`OwnedFFM`](OwnedFFM.md).

```java
public static final class OwnedFFM.LibraryBinding
```

Inheritance: `Object` > `LibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### LibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public LibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### LibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public LibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### check_address()
<a id="check_address()"></a>`public MemorySegment check_address()`. The resolved address of owned_check, valid while the library arena is open. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#check_address()`
Returns `MemorySegment`: the resolved symbol segment.

### permissions_address()
<a id="permissions_address()"></a>`public MemorySegment permissions_address()`. The resolved address of owned_permissions, valid while the library arena is open. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#permissions_address()`
Returns `MemorySegment`: the resolved symbol segment.

### ticketCreate_address()
<a id="ticketCreate_address()"></a>`public MemorySegment ticketCreate_address()`. The resolved address of owned_ticket_create, valid while the library arena is open. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#ticketCreate_address()`
Returns `MemorySegment`: the resolved symbol segment.

### ticketDestroy_address()
<a id="ticketDestroy_address()"></a>`public MemorySegment ticketDestroy_address()`. The resolved address of owned_ticket_destroy, valid while the library arena is open. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#ticketDestroy_address()`
Returns `MemorySegment`: the resolved symbol segment.

### check(MemorySegment, long, int)
<a id="check(java.lang.foreign.MemorySegment,long,int)"></a>`public int check(MemorySegment bytes, long count, int mode) throws Throwable`. Invokes `check` against this library binding. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#check(java.lang.foreign.MemorySegment,long,int)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
`mode` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### check(MemorySegment, int)
<a id="check(java.lang.foreign.MemorySegment,int)"></a>`public int check(MemorySegment arg0, int arg2) throws Throwable`. Borrows the entire native segment for this call; length is in bytes. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#check(java.lang.foreign.MemorySegment,int)`
Parameters: `arg0` `MemorySegment`: the call or buffer argument.
`arg2` `int`: the call or buffer argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the call fails.

### permissions(MemorySegment, long, int)
<a id="permissions(java.lang.foreign.MemorySegment,long,int)"></a>`public int permissions(MemorySegment bytes, long count, int wanted) throws Throwable`. Invokes `permissions` against this library binding. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#permissions(java.lang.foreign.MemorySegment,long,int)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
`wanted` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### permissions(MemorySegment, int)
<a id="permissions(java.lang.foreign.MemorySegment,int)"></a>`public int permissions(MemorySegment arg0, int arg2) throws Throwable`. Borrows the entire native segment for this call; length is in bytes. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#permissions(java.lang.foreign.MemorySegment,int)`
Parameters: `arg0` `MemorySegment`: the call or buffer argument.
`arg2` `int`: the call or buffer argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the call fails.

### ticketCreate()
<a id="ticketCreate()"></a>`public MemorySegment ticketCreate() throws Throwable`. Invokes `ticketCreate` against this library binding. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#ticketCreate()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### ticketDestroy(MemorySegment)
<a id="ticketDestroy(java.lang.foreign.MemorySegment)"></a>`public void ticketDestroy(MemorySegment ticket) throws Throwable`. Invokes `ticketDestroy` against this library binding. Cite: `fixture/constants/owned/OwnedFFM.LibraryBinding.html#ticketDestroy(java.lang.foreign.MemorySegment)`
Parameters: `ticket` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
