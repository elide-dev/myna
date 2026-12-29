---
title: "CellApiFFM.LibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.cells.CellApiFFM$LibraryBinding"
module: "Myna"
---

# ◆ CellApiFFM.LibraryBinding

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiFFM`](CellApiFFM.md).

```java
public static final class CellApiFFM.LibraryBinding
```

Inheritance: `Object` > `LibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### LibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public LibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### LibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public LibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### add_address()
<a id="add_address()"></a>`public MemorySegment add_address()`. The resolved address of cells_add, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#add_address()`
Returns `MemorySegment`: the resolved symbol segment.

### checksum_address()
<a id="checksum_address()"></a>`public MemorySegment checksum_address()`. The resolved address of cells_checksum, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#checksum_address()`
Returns `MemorySegment`: the resolved symbol segment.

### counterCreate_address()
<a id="counterCreate_address()"></a>`public MemorySegment counterCreate_address()`. The resolved address of cells_counter_create, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterCreate_address()`
Returns `MemorySegment`: the resolved symbol segment.

### counterDestroy_address()
<a id="counterDestroy_address()"></a>`public MemorySegment counterDestroy_address()`. The resolved address of cells_counter_destroy, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterDestroy_address()`
Returns `MemorySegment`: the resolved symbol segment.

### counterNext_address()
<a id="counterNext_address()"></a>`public MemorySegment counterNext_address()`. The resolved address of cells_counter_next, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterNext_address()`
Returns `MemorySegment`: the resolved symbol segment.

### fill_address()
<a id="fill_address()"></a>`public MemorySegment fill_address()`. The resolved address of cells_fill, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#fill_address()`
Returns `MemorySegment`: the resolved symbol segment.

### lowByte_address()
<a id="lowByte_address()"></a>`public MemorySegment lowByte_address()`. The resolved address of cells_low_byte, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#lowByte_address()`
Returns `MemorySegment`: the resolved symbol segment.

### peek_address()
<a id="peek_address()"></a>`public MemorySegment peek_address()`. The resolved address of cells_peek, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#peek_address()`
Returns `MemorySegment`: the resolved symbol segment.

### poke_address()
<a id="poke_address()"></a>`public MemorySegment poke_address()`. The resolved address of cells_poke, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#poke_address()`
Returns `MemorySegment`: the resolved symbol segment.

### rawLength_address()
<a id="rawLength_address()"></a>`public MemorySegment rawLength_address()`. The resolved address of cells_raw_length, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#rawLength_address()`
Returns `MemorySegment`: the resolved symbol segment.

### scale_address()
<a id="scale_address()"></a>`public MemorySegment scale_address()`. The resolved address of cells_scale, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#scale_address()`
Returns `MemorySegment`: the resolved symbol segment.

### sleepyAdd_address()
<a id="sleepyAdd_address()"></a>`public MemorySegment sleepyAdd_address()`. The resolved address of cells_sleepy_add, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#sleepyAdd_address()`
Returns `MemorySegment`: the resolved symbol segment.

### strlen_address()
<a id="strlen_address()"></a>`public MemorySegment strlen_address()`. The resolved address of cells_strlen, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#strlen_address()`
Returns `MemorySegment`: the resolved symbol segment.

### swap_address()
<a id="swap_address()"></a>`public MemorySegment swap_address()`. The resolved address of cells_swap, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#swap_address()`
Returns `MemorySegment`: the resolved symbol segment.

### widen_address()
<a id="widen_address()"></a>`public MemorySegment widen_address()`. The resolved address of cells_widen, valid while the library arena is open. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#widen_address()`
Returns `MemorySegment`: the resolved symbol segment.

### add(int, int)
<a id="add(int,int)"></a>`public int add(int left, int right) throws Throwable`. Invokes `add` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#add(int,int)`
Parameters: `left` `int`: the call argument.
`right` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### checksum(MemorySegment, long)
<a id="checksum(java.lang.foreign.MemorySegment,long)"></a>`public long checksum(MemorySegment bytes, long count) throws Throwable`. Invokes `checksum` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#checksum(java.lang.foreign.MemorySegment,long)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### checksum(MemorySegment)
<a id="checksum(java.lang.foreign.MemorySegment)"></a>`public long checksum(MemorySegment arg0) throws Throwable`. Borrows the entire native segment for this call; length is in bytes. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#checksum(java.lang.foreign.MemorySegment)`
Parameters: `arg0` `MemorySegment`: the call or buffer argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the call fails.

### counterCreate(long)
<a id="counterCreate(long)"></a>`public MemorySegment counterCreate(long start) throws Throwable`. Invokes `counterCreate` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterCreate(long)`
Parameters: `start` `long`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### counterDestroy(MemorySegment)
<a id="counterDestroy(java.lang.foreign.MemorySegment)"></a>`public void counterDestroy(MemorySegment counter) throws Throwable`. Invokes `counterDestroy` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterDestroy(java.lang.foreign.MemorySegment)`
Parameters: `counter` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### counterNext(MemorySegment)
<a id="counterNext(java.lang.foreign.MemorySegment)"></a>`public long counterNext(MemorySegment counter) throws Throwable`. Invokes `counterNext` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#counterNext(java.lang.foreign.MemorySegment)`
Parameters: `counter` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### fill(MemorySegment, int, byte)
<a id="fill(java.lang.foreign.MemorySegment,int,byte)"></a>`public void fill(MemorySegment bytes, int count, byte value) throws Throwable`. Invokes `fill` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#fill(java.lang.foreign.MemorySegment,int,byte)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `int`: the call argument.
`value` `byte`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### fill(MemorySegment, byte)
<a id="fill(java.lang.foreign.MemorySegment,byte)"></a>`public void fill(MemorySegment arg0, byte arg2) throws Throwable`. Borrows the entire native segment for this call; length is in bytes. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#fill(java.lang.foreign.MemorySegment,byte)`
Parameters: `arg0` `MemorySegment`: the call or buffer argument.
`arg2` `byte`: the call or buffer argument.
Throws: `Throwable`: if the call fails.

### lowByte(long)
<a id="lowByte(long)"></a>`public byte lowByte(long value) throws Throwable`. Invokes `lowByte` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#lowByte(long)`
Parameters: `value` `long`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### peek(MemorySegment)
<a id="peek(java.lang.foreign.MemorySegment)"></a>`public long peek(MemorySegment cell) throws Throwable`. Invokes `peek` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#peek(java.lang.foreign.MemorySegment)`
Parameters: `cell` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### poke(MemorySegment, long)
<a id="poke(java.lang.foreign.MemorySegment,long)"></a>`public void poke(MemorySegment cell, long value) throws Throwable`. Invokes `poke` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#poke(java.lang.foreign.MemorySegment,long)`
Parameters: `cell` `MemorySegment`: the call argument.
`value` `long`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### rawLength(MemorySegment)
<a id="rawLength(java.lang.foreign.MemorySegment)"></a>`public long rawLength(MemorySegment text) throws Throwable`. Invokes `rawLength` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#rawLength(java.lang.foreign.MemorySegment)`
Parameters: `text` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### scale(float, double)
<a id="scale(float,double)"></a>`public double scale(float value, double factor) throws Throwable`. Invokes `scale` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#scale(float,double)`
Parameters: `value` `float`: the call argument.
`factor` `double`: the call argument.
Returns `double`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### sleepyAdd(long, long)
<a id="sleepyAdd(long,long)"></a>`public long sleepyAdd(long left, long right) throws Throwable`. Invokes `sleepyAdd` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#sleepyAdd(long,long)`
Parameters: `left` `long`: the call argument.
`right` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### strlen(MemorySegment)
<a id="strlen(java.lang.foreign.MemorySegment)"></a>`public long strlen(MemorySegment text) throws Throwable`. Invokes `strlen` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#strlen(java.lang.foreign.MemorySegment)`
Parameters: `text` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### swap(SegmentAllocator, MemorySegment)
<a id="swap(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)"></a>`public MemorySegment swap(SegmentAllocator allocator, MemorySegment value) throws Throwable`. Invokes `swap` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#swap(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### widen(byte, short, …)
<a id="widen(byte,short,int,boolean)"></a>`public long widen(byte small, short medium, int wide, boolean flag) throws Throwable`. Invokes `widen` against this library binding. Cite: `fixture/cells/CellApiFFM.LibraryBinding.html#widen(byte,short,int,boolean)`
Parameters: `small` `byte`: the call argument.
`medium` `short`: the call argument.
`wide` `int`: the call argument.
`flag` `boolean`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
