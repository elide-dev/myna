---
title: "MynaFFM.CriticalLibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "dev.elide.myna.generated.MynaFFM$CriticalLibraryBinding"
module: "Myna"
---

# ◆ MynaFFM.CriticalLibraryBinding

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md). Nested in [`MynaFFM`](MynaFFM.md).

```java
public static final class MynaFFM.CriticalLibraryBinding
```

Inheritance: `Object` > `CriticalLibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### CriticalLibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public CriticalLibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### CriticalLibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public CriticalLibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### inspect_address()
<a id="inspect_address()"></a>`public MemorySegment inspect_address()`. The resolved address of seam_inspect, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#inspect_address()`
Returns `MemorySegment`: the resolved symbol segment.

### lowSigned_address()
<a id="lowSigned_address()"></a>`public MemorySegment lowSigned_address()`. The resolved address of seam_low_signed, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#lowSigned_address()`
Returns `MemorySegment`: the resolved symbol segment.

### lowUnsigned_address()
<a id="lowUnsigned_address()"></a>`public MemorySegment lowUnsigned_address()`. The resolved address of seam_low_unsigned, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#lowUnsigned_address()`
Returns `MemorySegment`: the resolved symbol segment.

### reducer_address()
<a id="reducer_address()"></a>`public MemorySegment reducer_address()`. The resolved address of seam_reducer, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#reducer_address()`
Returns `MemorySegment`: the resolved symbol segment.

### rotate_address()
<a id="rotate_address()"></a>`public MemorySegment rotate_address()`. The resolved address of seam_rotate, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#rotate_address()`
Returns `MemorySegment`: the resolved symbol segment.

### swapPair_address()
<a id="swapPair_address()"></a>`public MemorySegment swapPair_address()`. The resolved address of seam_swap_pair, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#swapPair_address()`
Returns `MemorySegment`: the resolved symbol segment.

### widen_address()
<a id="widen_address()"></a>`public MemorySegment widen_address()`. The resolved address of seam_widen, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#widen_address()`
Returns `MemorySegment`: the resolved symbol segment.

### inspect(MemorySegment)
<a id="inspect(java.lang.foreign.MemorySegment)"></a>`public long inspect(MemorySegment value) throws Throwable`. Invokes `inspect` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#inspect(java.lang.foreign.MemorySegment)`
Parameters: `value` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowSigned(int)
<a id="lowSigned(int)"></a>`public byte lowSigned(int value) throws Throwable`. Invokes `lowSigned` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#lowSigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowUnsigned(int)
<a id="lowUnsigned(int)"></a>`public byte lowUnsigned(int value) throws Throwable`. Invokes `lowUnsigned` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#lowUnsigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### reducer()
<a id="reducer()"></a>`public MemorySegment reducer() throws Throwable`. Invokes `reducer` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#reducer()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### rotate(SegmentAllocator, MemorySegment, int)
<a id="rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)"></a>`public MemorySegment rotate(SegmentAllocator allocator, MemorySegment value, int times) throws Throwable`. Invokes `rotate` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
`times` `int`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### swapPair(SegmentAllocator, MemorySegment)
<a id="swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)"></a>`public MemorySegment swapPair(SegmentAllocator allocator, MemorySegment value) throws Throwable`. Invokes `swapPair` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### widen(byte, byte, …)
<a id="widen(byte,byte,short,short,boolean)"></a>`public int widen( byte signedByte, byte unsignedByte, short signedShort, short unsignedShort, boolean flag) throws Throwable`. Invokes `widen` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.CriticalLibraryBinding.html#widen(byte,byte,short,short,boolean)`
Parameters: `signedByte` `byte`: the call argument.
`unsignedByte` `byte`: the call argument.
`signedShort` `short`: the call argument.
`unsignedShort` `short`: the call argument.
`flag` `boolean`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
