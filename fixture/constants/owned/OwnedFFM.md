---
title: "OwnedFFM"
description: "Java 25 FFM bindings for seam constants_owned."
kind: "class"
id: "fixture.constants.owned.OwnedFFM"
module: "Myna"
---

# ◆ OwnedFFM

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md).

```java
public final class OwnedFFM
```

Inheritance: `Object` > `OwnedFFM`

Java 25 FFM bindings for seam `constants_owned`.

## Nested types

- [`OwnedFFM.CriticalLibraryBinding`](OwnedFFM.CriticalLibraryBinding.md) (class): Explicit library binding.
- [`OwnedFFM.LibraryBinding`](OwnedFFM.LibraryBinding.md) (class): Explicit library binding.
- [`OwnedFFM.LoaderHandles`](OwnedFFM.LoaderHandles.md) (class): Constant handles to typed loader entries.
- [`OwnedFFM.NativeDestructor`](OwnedFFM.NativeDestructor.md) (interface): Releases a native resource allocation at address.
- [`OwnedFFM.ResourceFactory`](OwnedFFM.ResourceFactory.md) (interface): On successful return, takes sole ownership and returns a non-null consumer owner.
- [`OwnedFFM.Ticket`](OwnedFFM.Ticket.md) (class): Lifecycle factories for owned resource Ticket.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/constants/owned/OwnedFFM.html#ABI_FINGERPRINT`
Constant value: `"7a11cd173a0bd41f37bb3221a9c9203e83049836d5a89aa8b158ecfef924137b"`.

### check_DESCRIPTOR
<a id="check_DESCRIPTOR"></a>`public static final FunctionDescriptor check_DESCRIPTOR`. FFM function descriptor of `check`. Cite: `fixture/constants/owned/OwnedFFM.html#check_DESCRIPTOR`

### permissions_DESCRIPTOR
<a id="permissions_DESCRIPTOR"></a>`public static final FunctionDescriptor permissions_DESCRIPTOR`. FFM function descriptor of `permissions`. Cite: `fixture/constants/owned/OwnedFFM.html#permissions_DESCRIPTOR`

### ticketCreate_DESCRIPTOR
<a id="ticketCreate_DESCRIPTOR"></a>`public static final FunctionDescriptor ticketCreate_DESCRIPTOR`. FFM function descriptor of `ticketCreate`. Cite: `fixture/constants/owned/OwnedFFM.html#ticketCreate_DESCRIPTOR`

### ticketDestroy_DESCRIPTOR
<a id="ticketDestroy_DESCRIPTOR"></a>`public static final FunctionDescriptor ticketDestroy_DESCRIPTOR`. FFM function descriptor of `ticketDestroy`. Cite: `fixture/constants/owned/OwnedFFM.html#ticketDestroy_DESCRIPTOR`

## Methods

### check(SymbolLookup)
<a id="check(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle check(SymbolLookup lookup)`. Links a downcall handle for `check`. Cite: `fixture/constants/owned/OwnedFFM.html#check(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### check(SymbolLookup, boolean)
<a id="check(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle check(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/owned/OwnedFFM.html#check(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### check(MemorySegment, long, int)
<a id="check(java.lang.foreign.MemorySegment,long,int)"></a>`public static int check(MemorySegment bytes, long count, int mode) throws Throwable`. Invokes `check` through the loader symbol lookup. Cite: `fixture/constants/owned/OwnedFFM.html#check(java.lang.foreign.MemorySegment,long,int)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
`mode` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### permissions(SymbolLookup)
<a id="permissions(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle permissions(SymbolLookup lookup)`. Links a downcall handle for `permissions`. Cite: `fixture/constants/owned/OwnedFFM.html#permissions(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### permissions(SymbolLookup, boolean)
<a id="permissions(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle permissions(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/owned/OwnedFFM.html#permissions(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### permissions(MemorySegment, long, int)
<a id="permissions(java.lang.foreign.MemorySegment,long,int)"></a>`public static int permissions(MemorySegment bytes, long count, int wanted) throws Throwable`. Invokes `permissions` through the loader symbol lookup. Cite: `fixture/constants/owned/OwnedFFM.html#permissions(java.lang.foreign.MemorySegment,long,int)`
Parameters: `bytes` `MemorySegment`: the call argument.
`count` `long`: the call argument.
`wanted` `int`: the call argument.
Returns `int`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### ticketCreate(SymbolLookup)
<a id="ticketCreate(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle ticketCreate(SymbolLookup lookup)`. Links a downcall handle for `ticketCreate`. Cite: `fixture/constants/owned/OwnedFFM.html#ticketCreate(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### ticketCreate(SymbolLookup, boolean)
<a id="ticketCreate(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle ticketCreate(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/owned/OwnedFFM.html#ticketCreate(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### ticketCreate()
<a id="ticketCreate()"></a>`public static MemorySegment ticketCreate() throws Throwable`. Invokes `ticketCreate` through the loader symbol lookup. Cite: `fixture/constants/owned/OwnedFFM.html#ticketCreate()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### ticketDestroy(SymbolLookup)
<a id="ticketDestroy(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle ticketDestroy(SymbolLookup lookup)`. Links a downcall handle for `ticketDestroy`. Cite: `fixture/constants/owned/OwnedFFM.html#ticketDestroy(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### ticketDestroy(SymbolLookup, boolean)
<a id="ticketDestroy(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle ticketDestroy(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/constants/owned/OwnedFFM.html#ticketDestroy(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### ticketDestroy(MemorySegment)
<a id="ticketDestroy(java.lang.foreign.MemorySegment)"></a>`public static void ticketDestroy(MemorySegment ticket) throws Throwable`. Invokes `ticketDestroy` through the loader symbol lookup. Cite: `fixture/constants/owned/OwnedFFM.html#ticketDestroy(java.lang.foreign.MemorySegment)`
Parameters: `ticket` `MemorySegment`: the call argument.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
