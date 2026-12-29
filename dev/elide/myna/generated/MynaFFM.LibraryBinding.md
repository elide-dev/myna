---
title: "MynaFFM.LibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "dev.elide.myna.generated.MynaFFM$LibraryBinding"
module: "Myna"
---

# ◆ MynaFFM.LibraryBinding

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md). Nested in [`MynaFFM`](MynaFFM.md).

```java
public static final class MynaFFM.LibraryBinding
```

Inheritance: `Object` > `LibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### LibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public LibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### LibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public LibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Methods

### classify_address()
<a id="classify_address()"></a>`public MemorySegment classify_address()`. The resolved address of seam_classify, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#classify_address()`
Returns `MemorySegment`: the resolved symbol segment.

### echo_address()
<a id="echo_address()"></a>`public MemorySegment echo_address()`. The resolved address of seam_echo, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#echo_address()`
Returns `MemorySegment`: the resolved symbol segment.

### exercise_address()
<a id="exercise_address()"></a>`public MemorySegment exercise_address()`. The resolved address of seam_exercise, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#exercise_address()`
Returns `MemorySegment`: the resolved symbol segment.

### forEach_address()
<a id="forEach_address()"></a>`public MemorySegment forEach_address()`. The resolved address of seam_for_each, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#forEach_address()`
Returns `MemorySegment`: the resolved symbol segment.

### inspect_address()
<a id="inspect_address()"></a>`public MemorySegment inspect_address()`. The resolved address of seam_inspect, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#inspect_address()`
Returns `MemorySegment`: the resolved symbol segment.

### isHigh_address()
<a id="isHigh_address()"></a>`public MemorySegment isHigh_address()`. The resolved address of seam_is_high, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#isHigh_address()`
Returns `MemorySegment`: the resolved symbol segment.

### lowSigned_address()
<a id="lowSigned_address()"></a>`public MemorySegment lowSigned_address()`. The resolved address of seam_low_signed, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#lowSigned_address()`
Returns `MemorySegment`: the resolved symbol segment.

### lowUnsigned_address()
<a id="lowUnsigned_address()"></a>`public MemorySegment lowUnsigned_address()`. The resolved address of seam_low_unsigned, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#lowUnsigned_address()`
Returns `MemorySegment`: the resolved symbol segment.

### reducer_address()
<a id="reducer_address()"></a>`public MemorySegment reducer_address()`. The resolved address of seam_reducer, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#reducer_address()`
Returns `MemorySegment`: the resolved symbol segment.

### rotate_address()
<a id="rotate_address()"></a>`public MemorySegment rotate_address()`. The resolved address of seam_rotate, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#rotate_address()`
Returns `MemorySegment`: the resolved symbol segment.

### scale_address()
<a id="scale_address()"></a>`public MemorySegment scale_address()`. The resolved address of seam_scale_myna_ref, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#scale_address()`
Returns `MemorySegment`: the resolved symbol segment.

### spread_address()
<a id="spread_address()"></a>`public MemorySegment spread_address()`. The resolved address of seam_spread_myna_ref, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#spread_address()`
Returns `MemorySegment`: the resolved symbol segment.

### structProbe_address()
<a id="structProbe_address()"></a>`public MemorySegment structProbe_address()`. The resolved address of seam_struct_probe, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#structProbe_address()`
Returns `MemorySegment`: the resolved symbol segment.

### sum_address()
<a id="sum_address()"></a>`public MemorySegment sum_address()`. The resolved address of seam_sum, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#sum_address()`
Returns `MemorySegment`: the resolved symbol segment.

### swapPair_address()
<a id="swapPair_address()"></a>`public MemorySegment swapPair_address()`. The resolved address of seam_swap_pair, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#swapPair_address()`
Returns `MemorySegment`: the resolved symbol segment.

### visit_address()
<a id="visit_address()"></a>`public MemorySegment visit_address()`. The resolved address of seam_visit, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#visit_address()`
Returns `MemorySegment`: the resolved symbol segment.

### widen_address()
<a id="widen_address()"></a>`public MemorySegment widen_address()`. The resolved address of seam_widen, valid while the library arena is open. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#widen_address()`
Returns `MemorySegment`: the resolved symbol segment.

### classify(MemorySegment, short, boolean)
<a id="classify(java.lang.foreign.MemorySegment,short,boolean)"></a>`public byte classify(MemorySegment isolate_thread, short value, boolean strict) throws Throwable`. Invokes `classify` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#classify(java.lang.foreign.MemorySegment,short,boolean)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `short`: the call argument.
`strict` `boolean`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### echo(MemorySegment, byte)
<a id="echo(java.lang.foreign.MemorySegment,byte)"></a>`public byte echo(MemorySegment isolate_thread, byte value) throws Throwable`. Invokes `echo` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#echo(java.lang.foreign.MemorySegment,byte)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `byte`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### exercise(MemorySegment)
<a id="exercise(java.lang.foreign.MemorySegment)"></a>`public long exercise(MemorySegment isolate_thread) throws Throwable`. Invokes `exercise` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#exercise(java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### forEach(MemorySegment, MemorySegment, long)
<a id="forEach(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)"></a>`public int forEach(MemorySegment visitor, MemorySegment isolate, long count) throws Throwable`. Invokes `forEach` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#forEach(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)`
Parameters: `visitor` `MemorySegment`: the call argument.
`isolate` `MemorySegment`: the call argument.
`count` `long`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### inspect(MemorySegment)
<a id="inspect(java.lang.foreign.MemorySegment)"></a>`public long inspect(MemorySegment value) throws Throwable`. Invokes `inspect` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#inspect(java.lang.foreign.MemorySegment)`
Parameters: `value` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### isHigh(MemorySegment, byte)
<a id="isHigh(java.lang.foreign.MemorySegment,byte)"></a>`public boolean isHigh(MemorySegment isolate_thread, byte value) throws Throwable`. Invokes `isHigh` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#isHigh(java.lang.foreign.MemorySegment,byte)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `byte`: the call argument.
Returns `boolean`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowSigned(int)
<a id="lowSigned(int)"></a>`public byte lowSigned(int value) throws Throwable`. Invokes `lowSigned` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#lowSigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowUnsigned(int)
<a id="lowUnsigned(int)"></a>`public byte lowUnsigned(int value) throws Throwable`. Invokes `lowUnsigned` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#lowUnsigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### reducer()
<a id="reducer()"></a>`public MemorySegment reducer() throws Throwable`. Invokes `reducer` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#reducer()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### rotate(SegmentAllocator, MemorySegment, int)
<a id="rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)"></a>`public MemorySegment rotate(SegmentAllocator allocator, MemorySegment value, int times) throws Throwable`. Invokes `rotate` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
`times` `int`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### scale(MemorySegment, MemorySegment, …)
<a id="scale(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,int,java.lang.foreign.MemorySegment)"></a>`public void scale( MemorySegment isolate_thread, MemorySegment value, int factor, MemorySegment result) throws Throwable`. Invokes `scale` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#scale(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,int,java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `MemorySegment`: the call argument.
`factor` `int`: the call argument.
`result` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### spread(MemorySegment, MemorySegment, MemorySegment)
<a id="spread(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment)"></a>`public void spread(MemorySegment isolate_thread, MemorySegment value, MemorySegment result) throws Throwable`. Invokes `spread` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#spread(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `MemorySegment`: the call argument.
`result` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### structProbe(MemorySegment)
<a id="structProbe(java.lang.foreign.MemorySegment)"></a>`public int structProbe(MemorySegment isolate_thread) throws Throwable`. Invokes `structProbe` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#structProbe(java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### sum(MemorySegment, MemorySegment, long)
<a id="sum(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)"></a>`public long sum(MemorySegment isolate_thread, MemorySegment data, long length) throws Throwable`. Invokes `sum` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#sum(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`data` `MemorySegment`: the call argument.
`length` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### swapPair(SegmentAllocator, MemorySegment)
<a id="swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)"></a>`public MemorySegment swapPair(SegmentAllocator allocator, MemorySegment value) throws Throwable`. Invokes `swapPair` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### visit(MemorySegment, long)
<a id="visit(java.lang.foreign.MemorySegment,long)"></a>`public int visit(MemorySegment isolate_thread, long value) throws Throwable`. Invokes `visit` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#visit(java.lang.foreign.MemorySegment,long)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `long`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### widen(byte, byte, …)
<a id="widen(byte,byte,short,short,boolean)"></a>`public int widen( byte signedByte, byte unsignedByte, short signedShort, short unsignedShort, boolean flag) throws Throwable`. Invokes `widen` against this library binding. Cite: `dev/elide/myna/generated/MynaFFM.LibraryBinding.html#widen(byte,byte,short,short,boolean)`
Parameters: `signedByte` `byte`: the call argument.
`unsignedByte` `byte`: the call argument.
`signedShort` `short`: the call argument.
`unsignedShort` `short`: the call argument.
`flag` `boolean`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
