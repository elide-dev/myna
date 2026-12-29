---
title: "ConstsFFM"
description: "Java 25 FFM bindings for seam constants."
kind: "class"
id: "fixture.constants.ConstsFFM"
module: "Myna"
---

# ◆ ConstsFFM

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md).

```java
public final class ConstsFFM
```

Inheritance: `Object` > `ConstsFFM`

Java 25 FFM bindings for seam `constants`.

## Nested types

- [`ConstsFFM.CriticalLibraryBinding`](ConstsFFM.CriticalLibraryBinding.md) (class): Explicit library binding.
- [`ConstsFFM.LibraryBinding`](ConstsFFM.LibraryBinding.md) (class): Explicit library binding.
- [`ConstsFFM.ListenerCallback`](ConstsFFM.ListenerCallback.md) (interface): Functional target for callback Listener.
- [`ConstsFFM.ListenerUpcalls`](ConstsFFM.ListenerUpcalls.md) (class): Upcall stub factories for callback Listener.
- [`ConstsFFM.LoaderHandles`](ConstsFFM.LoaderHandles.md) (class): Constant handles to typed loader entries.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/constants/ConstsFFM.html#ABI_FINGERPRINT`
Constant value: `"129987b038ab996e7d77d11561d33b8da6ae87cfa6832a73aa150af94d4288bb"`.

### Node_LAYOUT
<a id="Node_LAYOUT"></a>`public static final StructLayout Node_LAYOUT`. Memory layout of struct `Node`. Cite: `fixture/constants/ConstsFFM.html#Node_LAYOUT`

### Node_tag_OFFSET
<a id="Node_tag_OFFSET"></a>`public static final long Node_tag_OFFSET`. Byte offset of `Node.tag`. Cite: `fixture/constants/ConstsFFM.html#Node_tag_OFFSET`
Constant value: `0L`.

### Node_packed_OFFSET
<a id="Node_packed_OFFSET"></a>`public static final long Node_packed_OFFSET`. Byte offset of `Node.packed`. Cite: `fixture/constants/ConstsFFM.html#Node_packed_OFFSET`
Constant value: `4L`.

### Node_operand_OFFSET
<a id="Node_operand_OFFSET"></a>`public static final long Node_operand_OFFSET`. Byte offset of `Node.operand`. Cite: `fixture/constants/ConstsFFM.html#Node_operand_OFFSET`
Constant value: `8L`.

### Record_LAYOUT
<a id="Record_LAYOUT"></a>`public static final StructLayout Record_LAYOUT`. Memory layout of struct `Record`. Cite: `fixture/constants/ConstsFFM.html#Record_LAYOUT`

### Record_POINTER
<a id="Record_POINTER"></a>`public static final AddressLayout Record_POINTER`. A pointer to one Record: a read or return through it is a 24-byte segment in the global scope, and so is a null one, at address 0: test address() == 0 before reading, since a read through it is unchecked native access. Cite: `fixture/constants/ConstsFFM.html#Record_POINTER`

### Record_status_OFFSET
<a id="Record_status_OFFSET"></a>`public static final long Record_status_OFFSET`. Byte offset of `Record.status`. Cite: `fixture/constants/ConstsFFM.html#Record_status_OFFSET`
Constant value: `0L`.

### Record_perms_OFFSET
<a id="Record_perms_OFFSET"></a>`public static final long Record_perms_OFFSET`. Byte offset of `Record.perms`. Cite: `fixture/constants/ConstsFFM.html#Record_perms_OFFSET`
Constant value: `4L`.

### Record_wide_OFFSET
<a id="Record_wide_OFFSET"></a>`public static final long Record_wide_OFFSET`. Byte offset of `Record.wide`. Cite: `fixture/constants/ConstsFFM.html#Record_wide_OFFSET`
Constant value: `8L`.

### Record_raw_OFFSET
<a id="Record_raw_OFFSET"></a>`public static final long Record_raw_OFFSET`. Byte offset of `Record.raw`. Cite: `fixture/constants/ConstsFFM.html#Record_raw_OFFSET`
Constant value: `16L`.

### Unary_LAYOUT
<a id="Unary_LAYOUT"></a>`public static final StructLayout Unary_LAYOUT`. Memory layout of struct `Unary`. Cite: `fixture/constants/ConstsFFM.html#Unary_LAYOUT`

### Unary_op_OFFSET
<a id="Unary_op_OFFSET"></a>`public static final long Unary_op_OFFSET`. Byte offset of `Unary.op`. Cite: `fixture/constants/ConstsFFM.html#Unary_op_OFFSET`
Constant value: `0L`.

### blockingStatus_DESCRIPTOR
<a id="blockingStatus_DESCRIPTOR"></a>`public static final FunctionDescriptor blockingStatus_DESCRIPTOR`. FFM function descriptor of `blockingStatus`. Cite: `fixture/constants/ConstsFFM.html#blockingStatus_DESCRIPTOR`

### setLevel_DESCRIPTOR
<a id="setLevel_DESCRIPTOR"></a>`public static final FunctionDescriptor setLevel_DESCRIPTOR`. FFM function descriptor of `setLevel`. Cite: `fixture/constants/ConstsFFM.html#setLevel_DESCRIPTOR`

### status_DESCRIPTOR
<a id="status_DESCRIPTOR"></a>`public static final FunctionDescriptor status_DESCRIPTOR`. FFM function descriptor of `status`. Cite: `fixture/constants/ConstsFFM.html#status_DESCRIPTOR`

### Listener_CALLBACK_DESCRIPTOR
<a id="Listener_CALLBACK_DESCRIPTOR"></a>`public static final FunctionDescriptor Listener_CALLBACK_DESCRIPTOR`. FFM function descriptor of callback `Listener`. Cite: `fixture/constants/ConstsFFM.html#Listener_CALLBACK_DESCRIPTOR`

## Methods

### blockingStatus(SymbolLookup)
<a id="blockingStatus(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle blockingStatus(SymbolLookup lookup)`. Links a downcall handle for `blockingStatus`. Cite: `fixture/constants/ConstsFFM.html#blockingStatus(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### blockingStatus(SymbolLookup, boolean)
<a id="blockingStatus(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle blockingStatus(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/ConstsFFM.html#blockingStatus(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### blockingStatus(MemorySegment)
<a id="blockingStatus(java.lang.foreign.MemorySegment)"></a>`public static int blockingStatus(MemorySegment session) throws Throwable`. Invokes `blockingStatus` through the loader symbol lookup. Cite: `fixture/constants/ConstsFFM.html#blockingStatus(java.lang.foreign.MemorySegment)`
Parameters: `session` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### setLevel(SymbolLookup)
<a id="setLevel(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle setLevel(SymbolLookup lookup)`. Links a downcall handle for `setLevel`. Cite: `fixture/constants/ConstsFFM.html#setLevel(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### setLevel(SymbolLookup, boolean)
<a id="setLevel(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle setLevel(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/ConstsFFM.html#setLevel(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### setLevel(byte, MemorySegment)
<a id="setLevel(byte,java.lang.foreign.MemorySegment)"></a>`public static void setLevel(byte level, MemorySegment session) throws Throwable`. Invokes `setLevel` through the loader symbol lookup. Cite: `fixture/constants/ConstsFFM.html#setLevel(byte,java.lang.foreign.MemorySegment)`
Parameters: `level` `byte`: the call argument.
`session` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

### status(SymbolLookup)
<a id="status(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle status(SymbolLookup lookup)`. Links a downcall handle for `status`. Cite: `fixture/constants/ConstsFFM.html#status(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### status(SymbolLookup, boolean)
<a id="status(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle status(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/ConstsFFM.html#status(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### status(MemorySegment)
<a id="status(java.lang.foreign.MemorySegment)"></a>`public static int status(MemorySegment view) throws Throwable`. Invokes `status` through the loader symbol lookup. Cite: `fixture/constants/ConstsFFM.html#status(java.lang.foreign.MemorySegment)`
Parameters: `view` `MemorySegment`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
