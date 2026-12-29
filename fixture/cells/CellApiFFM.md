---
title: "CellApiFFM"
description: "Java 25 FFM bindings for seam truffle_demo."
kind: "class"
id: "fixture.cells.CellApiFFM"
module: "Myna"
---

# ◆ CellApiFFM

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApiFFM
```

Inheritance: `Object` > `CellApiFFM`

Java 25 FFM bindings for seam `truffle_demo`.

## Nested types

- [`CellApiFFM.Counter`](CellApiFFM.Counter.md) (class): Lifecycle factories for owned resource Counter.
- [`CellApiFFM.CriticalLibraryBinding`](CellApiFFM.CriticalLibraryBinding.md) (class): Explicit library binding.
- [`CellApiFFM.LibraryBinding`](CellApiFFM.LibraryBinding.md) (class): Explicit library binding.
- [`CellApiFFM.LoaderHandles`](CellApiFFM.LoaderHandles.md) (class): Constant handles to typed loader entries.
- [`CellApiFFM.NativeDestructor`](CellApiFFM.NativeDestructor.md) (interface): Releases a native resource allocation at address.
- [`CellApiFFM.ResourceFactory`](CellApiFFM.ResourceFactory.md) (interface): On successful return, takes sole ownership and returns a non-null consumer owner.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/cells/CellApiFFM.html#ABI_FINGERPRINT`
Constant value: `"a4a098a6652714ddc1025833d8bb0a7a8d425e03aacb572783ec7311caeb4e00"`.

### Pair_LAYOUT
<a id="Pair_LAYOUT"></a>`public static final StructLayout Pair_LAYOUT`. Memory layout of struct `Pair`. Cite: `fixture/cells/CellApiFFM.html#Pair_LAYOUT`

### Pair_left_OFFSET
<a id="Pair_left_OFFSET"></a>`public static final long Pair_left_OFFSET`. Byte offset of `Pair.left`. Cite: `fixture/cells/CellApiFFM.html#Pair_left_OFFSET`
Constant value: `0L`.

### Pair_right_OFFSET
<a id="Pair_right_OFFSET"></a>`public static final long Pair_right_OFFSET`. Byte offset of `Pair.right`. Cite: `fixture/cells/CellApiFFM.html#Pair_right_OFFSET`
Constant value: `8L`.

### add_DESCRIPTOR
<a id="add_DESCRIPTOR"></a>`public static final FunctionDescriptor add_DESCRIPTOR`. FFM function descriptor of `add`. Cite: `fixture/cells/CellApiFFM.html#add_DESCRIPTOR`

### checksum_DESCRIPTOR
<a id="checksum_DESCRIPTOR"></a>`public static final FunctionDescriptor checksum_DESCRIPTOR`. FFM function descriptor of `checksum`. Cite: `fixture/cells/CellApiFFM.html#checksum_DESCRIPTOR`

### counterCreate_DESCRIPTOR
<a id="counterCreate_DESCRIPTOR"></a>`public static final FunctionDescriptor counterCreate_DESCRIPTOR`. FFM function descriptor of `counterCreate`. Cite: `fixture/cells/CellApiFFM.html#counterCreate_DESCRIPTOR`

### counterDestroy_DESCRIPTOR
<a id="counterDestroy_DESCRIPTOR"></a>`public static final FunctionDescriptor counterDestroy_DESCRIPTOR`. FFM function descriptor of `counterDestroy`. Cite: `fixture/cells/CellApiFFM.html#counterDestroy_DESCRIPTOR`

### counterNext_DESCRIPTOR
<a id="counterNext_DESCRIPTOR"></a>`public static final FunctionDescriptor counterNext_DESCRIPTOR`. FFM function descriptor of `counterNext`. Cite: `fixture/cells/CellApiFFM.html#counterNext_DESCRIPTOR`

### fill_DESCRIPTOR
<a id="fill_DESCRIPTOR"></a>`public static final FunctionDescriptor fill_DESCRIPTOR`. FFM function descriptor of `fill`. Cite: `fixture/cells/CellApiFFM.html#fill_DESCRIPTOR`

### lowByte_DESCRIPTOR
<a id="lowByte_DESCRIPTOR"></a>`public static final FunctionDescriptor lowByte_DESCRIPTOR`. FFM function descriptor of `lowByte`. Cite: `fixture/cells/CellApiFFM.html#lowByte_DESCRIPTOR`

### peek_DESCRIPTOR
<a id="peek_DESCRIPTOR"></a>`public static final FunctionDescriptor peek_DESCRIPTOR`. FFM function descriptor of `peek`. Cite: `fixture/cells/CellApiFFM.html#peek_DESCRIPTOR`

### poke_DESCRIPTOR
<a id="poke_DESCRIPTOR"></a>`public static final FunctionDescriptor poke_DESCRIPTOR`. FFM function descriptor of `poke`. Cite: `fixture/cells/CellApiFFM.html#poke_DESCRIPTOR`

### rawLength_DESCRIPTOR
<a id="rawLength_DESCRIPTOR"></a>`public static final FunctionDescriptor rawLength_DESCRIPTOR`. FFM function descriptor of `rawLength`. Cite: `fixture/cells/CellApiFFM.html#rawLength_DESCRIPTOR`

### scale_DESCRIPTOR
<a id="scale_DESCRIPTOR"></a>`public static final FunctionDescriptor scale_DESCRIPTOR`. FFM function descriptor of `scale`. Cite: `fixture/cells/CellApiFFM.html#scale_DESCRIPTOR`

### sleepyAdd_DESCRIPTOR
<a id="sleepyAdd_DESCRIPTOR"></a>`public static final FunctionDescriptor sleepyAdd_DESCRIPTOR`. FFM function descriptor of `sleepyAdd`. Cite: `fixture/cells/CellApiFFM.html#sleepyAdd_DESCRIPTOR`

### strlen_DESCRIPTOR
<a id="strlen_DESCRIPTOR"></a>`public static final FunctionDescriptor strlen_DESCRIPTOR`. FFM function descriptor of `strlen`. Cite: `fixture/cells/CellApiFFM.html#strlen_DESCRIPTOR`

### swap_DESCRIPTOR
<a id="swap_DESCRIPTOR"></a>`public static final FunctionDescriptor swap_DESCRIPTOR`. FFM function descriptor of `swap`. Cite: `fixture/cells/CellApiFFM.html#swap_DESCRIPTOR`

### widen_DESCRIPTOR
<a id="widen_DESCRIPTOR"></a>`public static final FunctionDescriptor widen_DESCRIPTOR`. FFM function descriptor of `widen`. Cite: `fixture/cells/CellApiFFM.html#widen_DESCRIPTOR`

## Methods

### add(SymbolLookup)
<a id="add(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle add(SymbolLookup lookup)`. Links a downcall handle for `add`. Cite: `fixture/cells/CellApiFFM.html#add(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### add(SymbolLookup, boolean)
<a id="add(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle add(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#add(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### add(int, int)
<a id="add(int,int)"></a>`public static int add(int left, int right) throws Throwable`. Invokes `add` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#add(int,int)`
Parameters: `left` `int`: the call argument.
`right` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### checksum(SymbolLookup)
<a id="checksum(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle checksum(SymbolLookup lookup)`. Links a downcall handle for `checksum`. Cite: `fixture/cells/CellApiFFM.html#checksum(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### checksum(SymbolLookup, boolean)
<a id="checksum(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle checksum(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#checksum(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### checksum(MemorySegment, long)
<a id="checksum(java.lang.foreign.MemorySegment,long)"></a>`public static long checksum(MemorySegment bytes, long count) throws Throwable`. Invokes `checksum` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#checksum(java.lang.foreign.MemorySegment,long)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### counterCreate(SymbolLookup)
<a id="counterCreate(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle counterCreate(SymbolLookup lookup)`. Links a downcall handle for `counterCreate`. Cite: `fixture/cells/CellApiFFM.html#counterCreate(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### counterCreate(SymbolLookup, boolean)
<a id="counterCreate(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle counterCreate(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#counterCreate(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### counterCreate(long)
<a id="counterCreate(long)"></a>`public static MemorySegment counterCreate(long start) throws Throwable`. Invokes `counterCreate` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#counterCreate(long)`
Parameters: `start` `long`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### counterDestroy(SymbolLookup)
<a id="counterDestroy(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle counterDestroy(SymbolLookup lookup)`. Links a downcall handle for `counterDestroy`. Cite: `fixture/cells/CellApiFFM.html#counterDestroy(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### counterDestroy(SymbolLookup, boolean)
<a id="counterDestroy(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle counterDestroy(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#counterDestroy(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### counterDestroy(MemorySegment)
<a id="counterDestroy(java.lang.foreign.MemorySegment)"></a>`public static void counterDestroy(MemorySegment counter) throws Throwable`. Invokes `counterDestroy` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#counterDestroy(java.lang.foreign.MemorySegment)`
Parameters: `counter` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### counterNext(SymbolLookup)
<a id="counterNext(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle counterNext(SymbolLookup lookup)`. Links a downcall handle for `counterNext`. Cite: `fixture/cells/CellApiFFM.html#counterNext(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### counterNext(SymbolLookup, boolean)
<a id="counterNext(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle counterNext(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#counterNext(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### counterNext(MemorySegment)
<a id="counterNext(java.lang.foreign.MemorySegment)"></a>`public static long counterNext(MemorySegment counter) throws Throwable`. Invokes `counterNext` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#counterNext(java.lang.foreign.MemorySegment)`
Parameters: `counter` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### fill(SymbolLookup)
<a id="fill(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle fill(SymbolLookup lookup)`. Links a downcall handle for `fill`. Cite: `fixture/cells/CellApiFFM.html#fill(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### fill(SymbolLookup, boolean)
<a id="fill(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle fill(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#fill(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### fill(MemorySegment, int, byte)
<a id="fill(java.lang.foreign.MemorySegment,int,byte)"></a>`public static void fill(MemorySegment bytes, int count, byte value) throws Throwable`. Invokes `fill` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#fill(java.lang.foreign.MemorySegment,int,byte)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `int`: the call argument.
`value` `byte`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### lowByte(SymbolLookup)
<a id="lowByte(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle lowByte(SymbolLookup lookup)`. Links a downcall handle for `lowByte`. Cite: `fixture/cells/CellApiFFM.html#lowByte(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### lowByte(SymbolLookup, boolean)
<a id="lowByte(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle lowByte(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#lowByte(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### lowByte(long)
<a id="lowByte(long)"></a>`public static byte lowByte(long value) throws Throwable`. Invokes `lowByte` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#lowByte(long)`
Parameters: `value` `long`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### peek(SymbolLookup)
<a id="peek(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle peek(SymbolLookup lookup)`. Links a downcall handle for `peek`. Cite: `fixture/cells/CellApiFFM.html#peek(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### peek(SymbolLookup, boolean)
<a id="peek(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle peek(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#peek(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### peek(MemorySegment)
<a id="peek(java.lang.foreign.MemorySegment)"></a>`public static long peek(MemorySegment cell) throws Throwable`. Invokes `peek` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#peek(java.lang.foreign.MemorySegment)`
Parameters: `cell` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### poke(SymbolLookup)
<a id="poke(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle poke(SymbolLookup lookup)`. Links a downcall handle for `poke`. Cite: `fixture/cells/CellApiFFM.html#poke(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### poke(SymbolLookup, boolean)
<a id="poke(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle poke(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#poke(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### poke(MemorySegment, long)
<a id="poke(java.lang.foreign.MemorySegment,long)"></a>`public static void poke(MemorySegment cell, long value) throws Throwable`. Invokes `poke` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#poke(java.lang.foreign.MemorySegment,long)`
Parameters: `cell` `MemorySegment`: the call argument.
`value` `long`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### rawLength(SymbolLookup)
<a id="rawLength(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle rawLength(SymbolLookup lookup)`. Links a downcall handle for `rawLength`. Cite: `fixture/cells/CellApiFFM.html#rawLength(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### rawLength(SymbolLookup, boolean)
<a id="rawLength(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle rawLength(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#rawLength(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### rawLength(MemorySegment)
<a id="rawLength(java.lang.foreign.MemorySegment)"></a>`public static long rawLength(MemorySegment text) throws Throwable`. Invokes `rawLength` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#rawLength(java.lang.foreign.MemorySegment)`
Parameters: `text` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### scale(SymbolLookup)
<a id="scale(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle scale(SymbolLookup lookup)`. Links a downcall handle for `scale`. Cite: `fixture/cells/CellApiFFM.html#scale(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### scale(SymbolLookup, boolean)
<a id="scale(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle scale(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#scale(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### scale(float, double)
<a id="scale(float,double)"></a>`public static double scale(float value, double factor) throws Throwable`. Invokes `scale` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#scale(float,double)`
Parameters: `value` `float`: the call argument.
`factor` `double`: the call argument.
Returns `double`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### sleepyAdd(SymbolLookup)
<a id="sleepyAdd(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle sleepyAdd(SymbolLookup lookup)`. Links a downcall handle for `sleepyAdd`. Cite: `fixture/cells/CellApiFFM.html#sleepyAdd(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### sleepyAdd(SymbolLookup, boolean)
<a id="sleepyAdd(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle sleepyAdd(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#sleepyAdd(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### sleepyAdd(long, long)
<a id="sleepyAdd(long,long)"></a>`public static long sleepyAdd(long left, long right) throws Throwable`. Invokes `sleepyAdd` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#sleepyAdd(long,long)`
Parameters: `left` `long`: the call argument.
`right` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### strlen(SymbolLookup)
<a id="strlen(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle strlen(SymbolLookup lookup)`. Links a downcall handle for `strlen`. Cite: `fixture/cells/CellApiFFM.html#strlen(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### strlen(SymbolLookup, boolean)
<a id="strlen(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle strlen(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#strlen(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### strlen(MemorySegment)
<a id="strlen(java.lang.foreign.MemorySegment)"></a>`public static long strlen(MemorySegment text) throws Throwable`. Invokes `strlen` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#strlen(java.lang.foreign.MemorySegment)`
Parameters: `text` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### swap(SymbolLookup)
<a id="swap(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle swap(SymbolLookup lookup)`. Links a downcall handle for `swap`. Cite: `fixture/cells/CellApiFFM.html#swap(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### swap(SymbolLookup, boolean)
<a id="swap(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle swap(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#swap(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### swap(SegmentAllocator, MemorySegment)
<a id="swap(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)"></a>`public static MemorySegment swap(SegmentAllocator allocator, MemorySegment value) throws Throwable`. Invokes `swap` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#swap(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### widen(SymbolLookup)
<a id="widen(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle widen(SymbolLookup lookup)`. Links a downcall handle for `widen`. Cite: `fixture/cells/CellApiFFM.html#widen(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### widen(SymbolLookup, boolean)
<a id="widen(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle widen(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/cells/CellApiFFM.html#widen(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### widen(byte, short, …)
<a id="widen(byte,short,int,boolean)"></a>`public static long widen(byte small, short medium, int wide, boolean flag) throws Throwable`. Invokes `widen` through the loader symbol lookup. Cite: `fixture/cells/CellApiFFM.html#widen(byte,short,int,boolean)`
Parameters: `small` `byte`: the call argument.
`medium` `short`: the call argument.
`wide` `int`: the call argument.
`flag` `boolean`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
