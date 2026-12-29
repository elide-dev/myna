---
title: "MynaFFM"
description: "Java 25 FFM bindings for seam buffer."
kind: "class"
id: "dev.elide.myna.generated.MynaFFM"
module: "Myna"
---

# ◆ MynaFFM

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md).

```java
public final class MynaFFM
```

Inheritance: `Object` > `MynaFFM`

Java 25 FFM bindings for seam `buffer`.

## Nested types

- [`MynaFFM.CriticalLibraryBinding`](MynaFFM.CriticalLibraryBinding.md) (class): Explicit library binding.
- [`MynaFFM.LibraryBinding`](MynaFFM.LibraryBinding.md) (class): Explicit library binding.
- [`MynaFFM.LoaderHandles`](MynaFFM.LoaderHandles.md) (class): Constant handles to typed loader entries.
- [`MynaFFM.ReducerCallback`](MynaFFM.ReducerCallback.md) (interface): Functional target for callback Reducer.
- [`MynaFFM.ReducerUpcalls`](MynaFFM.ReducerUpcalls.md) (class): Upcall stub factories for callback Reducer.
- [`MynaFFM.VisitorCallback`](MynaFFM.VisitorCallback.md) (interface): Functional target for callback Visitor.
- [`MynaFFM.VisitorUpcalls`](MynaFFM.VisitorUpcalls.md) (class): Upcall stub factories for callback Visitor.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `dev/elide/myna/generated/MynaFFM.html#ABI_FINGERPRINT`
Constant value: `"92089ab792c0a7b82a40b90c8db359f9856b087de35b9291cd8a6f131f7a510a"`.

### BufferView_LAYOUT
<a id="BufferView_LAYOUT"></a>`public static final StructLayout BufferView_LAYOUT`. Memory layout of struct `BufferView`. Cite: `dev/elide/myna/generated/MynaFFM.html#BufferView_LAYOUT`

### BufferView_data_OFFSET
<a id="BufferView_data_OFFSET"></a>`public static final long BufferView_data_OFFSET`. Byte offset of `BufferView.data`. Cite: `dev/elide/myna/generated/MynaFFM.html#BufferView_data_OFFSET`
Constant value: `0L`.

### BufferView_length_OFFSET
<a id="BufferView_length_OFFSET"></a>`public static final long BufferView_length_OFFSET`. Byte offset of `BufferView.length`. Cite: `dev/elide/myna/generated/MynaFFM.html#BufferView_length_OFFSET`
Constant value: `8L`.

### BufferView_flags_OFFSET
<a id="BufferView_flags_OFFSET"></a>`public static final long BufferView_flags_OFFSET`. Byte offset of `BufferView.flags`. Cite: `dev/elide/myna/generated/MynaFFM.html#BufferView_flags_OFFSET`
Constant value: `16L`.

### Pair_LAYOUT
<a id="Pair_LAYOUT"></a>`public static final StructLayout Pair_LAYOUT`. Memory layout of struct `Pair`. Cite: `dev/elide/myna/generated/MynaFFM.html#Pair_LAYOUT`

### Pair_left_OFFSET
<a id="Pair_left_OFFSET"></a>`public static final long Pair_left_OFFSET`. Byte offset of `Pair.left`. Cite: `dev/elide/myna/generated/MynaFFM.html#Pair_left_OFFSET`
Constant value: `0L`.

### Pair_right_OFFSET
<a id="Pair_right_OFFSET"></a>`public static final long Pair_right_OFFSET`. Byte offset of `Pair.right`. Cite: `dev/elide/myna/generated/MynaFFM.html#Pair_right_OFFSET`
Constant value: `8L`.

### Triple_LAYOUT
<a id="Triple_LAYOUT"></a>`public static final StructLayout Triple_LAYOUT`. Memory layout of struct `Triple`. Cite: `dev/elide/myna/generated/MynaFFM.html#Triple_LAYOUT`

### Triple_a_OFFSET
<a id="Triple_a_OFFSET"></a>`public static final long Triple_a_OFFSET`. Byte offset of `Triple.a`. Cite: `dev/elide/myna/generated/MynaFFM.html#Triple_a_OFFSET`
Constant value: `0L`.

### Triple_b_OFFSET
<a id="Triple_b_OFFSET"></a>`public static final long Triple_b_OFFSET`. Byte offset of `Triple.b`. Cite: `dev/elide/myna/generated/MynaFFM.html#Triple_b_OFFSET`
Constant value: `8L`.

### Triple_c_OFFSET
<a id="Triple_c_OFFSET"></a>`public static final long Triple_c_OFFSET`. Byte offset of `Triple.c`. Cite: `dev/elide/myna/generated/MynaFFM.html#Triple_c_OFFSET`
Constant value: `16L`.

### classify_DESCRIPTOR
<a id="classify_DESCRIPTOR"></a>`public static final FunctionDescriptor classify_DESCRIPTOR`. FFM function descriptor of `classify`. Cite: `dev/elide/myna/generated/MynaFFM.html#classify_DESCRIPTOR`

### echo_DESCRIPTOR
<a id="echo_DESCRIPTOR"></a>`public static final FunctionDescriptor echo_DESCRIPTOR`. FFM function descriptor of `echo`. Cite: `dev/elide/myna/generated/MynaFFM.html#echo_DESCRIPTOR`

### exercise_DESCRIPTOR
<a id="exercise_DESCRIPTOR"></a>`public static final FunctionDescriptor exercise_DESCRIPTOR`. FFM function descriptor of `exercise`. Cite: `dev/elide/myna/generated/MynaFFM.html#exercise_DESCRIPTOR`

### forEach_DESCRIPTOR
<a id="forEach_DESCRIPTOR"></a>`public static final FunctionDescriptor forEach_DESCRIPTOR`. FFM function descriptor of `forEach`. Cite: `dev/elide/myna/generated/MynaFFM.html#forEach_DESCRIPTOR`

### inspect_DESCRIPTOR
<a id="inspect_DESCRIPTOR"></a>`public static final FunctionDescriptor inspect_DESCRIPTOR`. FFM function descriptor of `inspect`. Cite: `dev/elide/myna/generated/MynaFFM.html#inspect_DESCRIPTOR`

### isHigh_DESCRIPTOR
<a id="isHigh_DESCRIPTOR"></a>`public static final FunctionDescriptor isHigh_DESCRIPTOR`. FFM function descriptor of `isHigh`. Cite: `dev/elide/myna/generated/MynaFFM.html#isHigh_DESCRIPTOR`

### lowSigned_DESCRIPTOR
<a id="lowSigned_DESCRIPTOR"></a>`public static final FunctionDescriptor lowSigned_DESCRIPTOR`. FFM function descriptor of `lowSigned`. Cite: `dev/elide/myna/generated/MynaFFM.html#lowSigned_DESCRIPTOR`

### lowUnsigned_DESCRIPTOR
<a id="lowUnsigned_DESCRIPTOR"></a>`public static final FunctionDescriptor lowUnsigned_DESCRIPTOR`. FFM function descriptor of `lowUnsigned`. Cite: `dev/elide/myna/generated/MynaFFM.html#lowUnsigned_DESCRIPTOR`

### reducer_DESCRIPTOR
<a id="reducer_DESCRIPTOR"></a>`public static final FunctionDescriptor reducer_DESCRIPTOR`. FFM function descriptor of `reducer`. Cite: `dev/elide/myna/generated/MynaFFM.html#reducer_DESCRIPTOR`

### rotate_DESCRIPTOR
<a id="rotate_DESCRIPTOR"></a>`public static final FunctionDescriptor rotate_DESCRIPTOR`. FFM function descriptor of `rotate`. Cite: `dev/elide/myna/generated/MynaFFM.html#rotate_DESCRIPTOR`

### scale_DESCRIPTOR
<a id="scale_DESCRIPTOR"></a>`public static final FunctionDescriptor scale_DESCRIPTOR`. FFM function descriptor of `scale`. Cite: `dev/elide/myna/generated/MynaFFM.html#scale_DESCRIPTOR`

### spread_DESCRIPTOR
<a id="spread_DESCRIPTOR"></a>`public static final FunctionDescriptor spread_DESCRIPTOR`. FFM function descriptor of `spread`. Cite: `dev/elide/myna/generated/MynaFFM.html#spread_DESCRIPTOR`

### structProbe_DESCRIPTOR
<a id="structProbe_DESCRIPTOR"></a>`public static final FunctionDescriptor structProbe_DESCRIPTOR`. FFM function descriptor of `structProbe`. Cite: `dev/elide/myna/generated/MynaFFM.html#structProbe_DESCRIPTOR`

### sum_DESCRIPTOR
<a id="sum_DESCRIPTOR"></a>`public static final FunctionDescriptor sum_DESCRIPTOR`. FFM function descriptor of `sum`. Cite: `dev/elide/myna/generated/MynaFFM.html#sum_DESCRIPTOR`

### swapPair_DESCRIPTOR
<a id="swapPair_DESCRIPTOR"></a>`public static final FunctionDescriptor swapPair_DESCRIPTOR`. FFM function descriptor of `swapPair`. Cite: `dev/elide/myna/generated/MynaFFM.html#swapPair_DESCRIPTOR`

### visit_DESCRIPTOR
<a id="visit_DESCRIPTOR"></a>`public static final FunctionDescriptor visit_DESCRIPTOR`. FFM function descriptor of `visit`. Cite: `dev/elide/myna/generated/MynaFFM.html#visit_DESCRIPTOR`

### widen_DESCRIPTOR
<a id="widen_DESCRIPTOR"></a>`public static final FunctionDescriptor widen_DESCRIPTOR`. FFM function descriptor of `widen`. Cite: `dev/elide/myna/generated/MynaFFM.html#widen_DESCRIPTOR`

### Reducer_CALLBACK_DESCRIPTOR
<a id="Reducer_CALLBACK_DESCRIPTOR"></a>`public static final FunctionDescriptor Reducer_CALLBACK_DESCRIPTOR`. FFM function descriptor of callback `Reducer`. Cite: `dev/elide/myna/generated/MynaFFM.html#Reducer_CALLBACK_DESCRIPTOR`

### Visitor_CALLBACK_DESCRIPTOR
<a id="Visitor_CALLBACK_DESCRIPTOR"></a>`public static final FunctionDescriptor Visitor_CALLBACK_DESCRIPTOR`. FFM function descriptor of callback `Visitor`. Cite: `dev/elide/myna/generated/MynaFFM.html#Visitor_CALLBACK_DESCRIPTOR`

## Methods

### classify(SymbolLookup)
<a id="classify(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle classify(SymbolLookup lookup)`. Links a downcall handle for `classify`. Cite: `dev/elide/myna/generated/MynaFFM.html#classify(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### classify(SymbolLookup, boolean)
<a id="classify(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle classify(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#classify(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### classify(MemorySegment, short, boolean)
<a id="classify(java.lang.foreign.MemorySegment,short,boolean)"></a>`public static byte classify(MemorySegment isolate_thread, short value, boolean strict) throws Throwable`. Invokes `classify` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#classify(java.lang.foreign.MemorySegment,short,boolean)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `short`: the call argument.
`strict` `boolean`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### echo(SymbolLookup)
<a id="echo(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle echo(SymbolLookup lookup)`. Links a downcall handle for `echo`. Cite: `dev/elide/myna/generated/MynaFFM.html#echo(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### echo(SymbolLookup, boolean)
<a id="echo(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle echo(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#echo(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### echo(MemorySegment, byte)
<a id="echo(java.lang.foreign.MemorySegment,byte)"></a>`public static byte echo(MemorySegment isolate_thread, byte value) throws Throwable`. Invokes `echo` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#echo(java.lang.foreign.MemorySegment,byte)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `byte`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### exercise(SymbolLookup)
<a id="exercise(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle exercise(SymbolLookup lookup)`. Links a downcall handle for `exercise`. Cite: `dev/elide/myna/generated/MynaFFM.html#exercise(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### exercise(SymbolLookup, boolean)
<a id="exercise(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle exercise(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#exercise(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### exercise(MemorySegment)
<a id="exercise(java.lang.foreign.MemorySegment)"></a>`public static long exercise(MemorySegment isolate_thread) throws Throwable`. Invokes `exercise` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#exercise(java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### forEach(SymbolLookup)
<a id="forEach(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle forEach(SymbolLookup lookup)`. Links a downcall handle for `forEach`. Cite: `dev/elide/myna/generated/MynaFFM.html#forEach(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### forEach(SymbolLookup, boolean)
<a id="forEach(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle forEach(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#forEach(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### forEach(MemorySegment, MemorySegment, long)
<a id="forEach(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)"></a>`public static int forEach(MemorySegment visitor, MemorySegment isolate, long count) throws Throwable`. Invokes `forEach` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#forEach(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)`
Parameters: `visitor` `MemorySegment`: the call argument.
`isolate` `MemorySegment`: the call argument.
`count` `long`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### inspect(SymbolLookup)
<a id="inspect(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle inspect(SymbolLookup lookup)`. Links a downcall handle for `inspect`. Cite: `dev/elide/myna/generated/MynaFFM.html#inspect(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### inspect(SymbolLookup, boolean)
<a id="inspect(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle inspect(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#inspect(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### inspect(MemorySegment)
<a id="inspect(java.lang.foreign.MemorySegment)"></a>`public static long inspect(MemorySegment value) throws Throwable`. Invokes `inspect` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#inspect(java.lang.foreign.MemorySegment)`
Parameters: `value` `MemorySegment`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### isHigh(SymbolLookup)
<a id="isHigh(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle isHigh(SymbolLookup lookup)`. Links a downcall handle for `isHigh`. Cite: `dev/elide/myna/generated/MynaFFM.html#isHigh(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### isHigh(SymbolLookup, boolean)
<a id="isHigh(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle isHigh(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#isHigh(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### isHigh(MemorySegment, byte)
<a id="isHigh(java.lang.foreign.MemorySegment,byte)"></a>`public static boolean isHigh(MemorySegment isolate_thread, byte value) throws Throwable`. Invokes `isHigh` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#isHigh(java.lang.foreign.MemorySegment,byte)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `byte`: the call argument.
Returns `boolean`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowSigned(SymbolLookup)
<a id="lowSigned(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle lowSigned(SymbolLookup lookup)`. Links a downcall handle for `lowSigned`. Cite: `dev/elide/myna/generated/MynaFFM.html#lowSigned(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### lowSigned(SymbolLookup, boolean)
<a id="lowSigned(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle lowSigned(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#lowSigned(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### lowSigned(int)
<a id="lowSigned(int)"></a>`public static byte lowSigned(int value) throws Throwable`. Invokes `lowSigned` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#lowSigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### lowUnsigned(SymbolLookup)
<a id="lowUnsigned(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle lowUnsigned(SymbolLookup lookup)`. Links a downcall handle for `lowUnsigned`. Cite: `dev/elide/myna/generated/MynaFFM.html#lowUnsigned(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### lowUnsigned(SymbolLookup, boolean)
<a id="lowUnsigned(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle lowUnsigned(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#lowUnsigned(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### lowUnsigned(int)
<a id="lowUnsigned(int)"></a>`public static byte lowUnsigned(int value) throws Throwable`. Invokes `lowUnsigned` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#lowUnsigned(int)`
Parameters: `value` `int`: the call argument.
Returns `byte`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### reducer(SymbolLookup)
<a id="reducer(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle reducer(SymbolLookup lookup)`. Links a downcall handle for `reducer`. Cite: `dev/elide/myna/generated/MynaFFM.html#reducer(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### reducer(SymbolLookup, boolean)
<a id="reducer(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle reducer(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#reducer(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### reducer()
<a id="reducer()"></a>`public static MemorySegment reducer() throws Throwable`. Invokes `reducer` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#reducer()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### rotate(SymbolLookup)
<a id="rotate(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle rotate(SymbolLookup lookup)`. Links a downcall handle for `rotate`. Cite: `dev/elide/myna/generated/MynaFFM.html#rotate(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### rotate(SymbolLookup, boolean)
<a id="rotate(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle rotate(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#rotate(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### rotate(SegmentAllocator, MemorySegment, int)
<a id="rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)"></a>`public static MemorySegment rotate(SegmentAllocator allocator, MemorySegment value, int times) throws Throwable`. Invokes `rotate` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#rotate(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment,int)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
`times` `int`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### scale(SymbolLookup)
<a id="scale(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle scale(SymbolLookup lookup)`. Links a downcall handle for `scale`. Cite: `dev/elide/myna/generated/MynaFFM.html#scale(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### scale(SymbolLookup, boolean)
<a id="scale(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle scale(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#scale(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### scale(MemorySegment, MemorySegment, …)
<a id="scale(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,int,java.lang.foreign.MemorySegment)"></a>`public static void scale( MemorySegment isolate_thread, MemorySegment value, int factor, MemorySegment result) throws Throwable`. Invokes `scale` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#scale(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,int,java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `MemorySegment`: the call argument.
`factor` `int`: the call argument.
`result` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### spread(SymbolLookup)
<a id="spread(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle spread(SymbolLookup lookup)`. Links a downcall handle for `spread`. Cite: `dev/elide/myna/generated/MynaFFM.html#spread(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### spread(SymbolLookup, boolean)
<a id="spread(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle spread(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#spread(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### spread(MemorySegment, MemorySegment, MemorySegment)
<a id="spread(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment)"></a>`public static void spread( MemorySegment isolate_thread, MemorySegment value, MemorySegment result) throws Throwable`. Invokes `spread` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#spread(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `MemorySegment`: the call argument.
`result` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### structProbe(SymbolLookup)
<a id="structProbe(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle structProbe(SymbolLookup lookup)`. Links a downcall handle for `structProbe`. Cite: `dev/elide/myna/generated/MynaFFM.html#structProbe(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### structProbe(SymbolLookup, boolean)
<a id="structProbe(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle structProbe(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#structProbe(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### structProbe(MemorySegment)
<a id="structProbe(java.lang.foreign.MemorySegment)"></a>`public static int structProbe(MemorySegment isolate_thread) throws Throwable`. Invokes `structProbe` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#structProbe(java.lang.foreign.MemorySegment)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### sum(SymbolLookup)
<a id="sum(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle sum(SymbolLookup lookup)`. Links a downcall handle for `sum`. Cite: `dev/elide/myna/generated/MynaFFM.html#sum(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### sum(SymbolLookup, boolean)
<a id="sum(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle sum(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#sum(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### sum(MemorySegment, MemorySegment, long)
<a id="sum(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)"></a>`public static long sum(MemorySegment isolate_thread, MemorySegment data, long length) throws Throwable`. Invokes `sum` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#sum(java.lang.foreign.MemorySegment,java.lang.foreign.MemorySegment,long)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`data` `MemorySegment`: the call argument.
`length` `long`: the call argument.
Returns `long`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### swapPair(SymbolLookup)
<a id="swapPair(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle swapPair(SymbolLookup lookup)`. Links a downcall handle for `swapPair`. Cite: `dev/elide/myna/generated/MynaFFM.html#swapPair(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### swapPair(SymbolLookup, boolean)
<a id="swapPair(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle swapPair(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#swapPair(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### swapPair(SegmentAllocator, MemorySegment)
<a id="swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)"></a>`public static MemorySegment swapPair(SegmentAllocator allocator, MemorySegment value) throws Throwable`. Invokes `swapPair` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#swapPair(java.lang.foreign.SegmentAllocator,java.lang.foreign.MemorySegment)`
Parameters: `allocator` `SegmentAllocator`: the call argument.
`value` `MemorySegment`: the call argument.
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### visit(SymbolLookup)
<a id="visit(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle visit(SymbolLookup lookup)`. Links a downcall handle for `visit`. Cite: `dev/elide/myna/generated/MynaFFM.html#visit(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### visit(SymbolLookup, boolean)
<a id="visit(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle visit(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#visit(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### visit(MemorySegment, long)
<a id="visit(java.lang.foreign.MemorySegment,long)"></a>`public static int visit(MemorySegment isolate_thread, long value) throws Throwable`. Invokes `visit` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#visit(java.lang.foreign.MemorySegment,long)`
Parameters: `isolate_thread` `MemorySegment`: the call argument.
`value` `long`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### widen(SymbolLookup)
<a id="widen(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle widen(SymbolLookup lookup)`. Links a downcall handle for `widen`. Cite: `dev/elide/myna/generated/MynaFFM.html#widen(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### widen(SymbolLookup, boolean)
<a id="widen(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle widen(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `dev/elide/myna/generated/MynaFFM.html#widen(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### widen(byte, byte, …)
<a id="widen(byte,byte,short,short,boolean)"></a>`public static int widen( byte signedByte, byte unsignedByte, short signedShort, short unsignedShort, boolean flag) throws Throwable`. Invokes `widen` through the loader symbol lookup. Cite: `dev/elide/myna/generated/MynaFFM.html#widen(byte,byte,short,short,boolean)`
Parameters: `signedByte` `byte`: the call argument.
`unsignedByte` `byte`: the call argument.
`signedShort` `short`: the call argument.
`unsignedShort` `short`: the call argument.
`flag` `boolean`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
