---
title: "dev.elide.myna.truffle"
kind: "package"
id: "dev.elide.myna.truffle"
module: "Myna"
---

# ▣ dev.elide.myna.truffle

[Myna](../../../../index.md) · Every page: [llms.txt](../../../../llms.txt)

Package in Myna. Reference types generally default to non-null in this null-marked scope.

```java
@NullMarked

```

Annotation contracts include null-marked.

## Classes

- [`AlignedBytesCoercion`](AlignedBytesCoercion.md): BytesCoercion for a byte-pointer parameter with an align=N@explicit\_contract fact of at most 16 (see OverAlignedBytesCoercion for more): no address that native code receives is lent at a lesser alignment.
- [`Batch`](Batch.md): A batch of buffers lent to one call (borrow F SOURCES lengths=… count=…): the pointer array at address(), followed by the length array, for length() elements, and whatever must be undone once the call returns.
- [`BatchCoercion`](BatchCoercion.md): Coerces a guest array of byte buffers or strings to a batch: the pointer and length arrays of a borrow F SOURCES lengths=LENGTHS count=COUNT declaration.
- [`BooleanCoercion`](BooleanCoercion.md): Coerces an interop boolean to the C bool carrier.
- [`Borrow`](Borrow.md): Native bytes lent to one call: the address and byte length a cell passes, plus whatever must be undone when the call returns.
- [`BufferArray`](BufferArray.md): A read-only interop array of guest values, for host code that calls a cell with a batch of buffers (borrow F SOURCES lengths=… count=…): any value a single buffer accepts, a HeapBytes, NativeBytes or string, or null where elements may be absent.
- [`BytesCoercion`](BytesCoercion.md): Coerces a guest value to borrowed bytes for a byte-pointer parameter: a ptr\<u8\>, ptr\<i8\> or ptr\<char\> import parameter, or the buffer of a borrow declaration.
- [`CStrings`](CStrings.md): What an access=cstring parameter's cell does around its borrow.
- [`Carriers`](Carriers.md): Result and length conversions used by generated cells.
- [`Coercion`](Coercion.md): Converts one guest argument to one Myna carrier.
- [`FloatingCoercion`](FloatingCoercion.md): Coerces any interop number to double; generated cells cast to float for f32.
- [`HeapBytes`](HeapBytes.md): A guest buffer over a Java byte\[\], for languages without native memory.
- [`HeldBytesCoercion`](HeldBytesCoercion.md): Coerces a guest value to the read-only buffer of a lifetime=resource:NAME borrow, which a create keeps until the resource it makes is destroyed.
- [`IntegerCoercion`](IntegerCoercion.md): Coerces a guest number to an 8-, 16-, 32- or 64-bit integer carrier.
- [`NativeBytes`](NativeBytes.md): A zero-copy guest buffer over native memory: an interop buffer and an interop pointer at once.
- [`NativeCell`](NativeCell.md): One native function, callable from guest code.
- [`NativeCellRootNode`](NativeCellRootNode.md): A language-independent root around one cell, so any Truffle language can call it through a call target.
- [`NativeConstants`](NativeConstants.md): A seam's named constants as a guest-visible object: one member per const (its number) and one per enum or flag set (a nested NativeConstants whose members are the values, or the masks of the bits).
- [`NativeFunction`](NativeFunction.md): An interop-executable native function: a cell behind a call target, callable from any Truffle language through InteropLibrary.execute.
- [`NativePointer`](NativePointer.md): A native address as an interop pointer.
- [`NativeResource`](NativeResource.md): A guest-visible owner of one unique native allocation declared with Myna's resource contract.
- [`NativeStruct`](NativeStruct.md): The struct a resource create writes through, in memory the runtime owns.
- [`NativeVoid`](NativeVoid.md): The result of a void call, and the null result of a failed resource creation.
- [`OverAlignedBytesCoercion`](OverAlignedBytesCoercion.md): AlignedBytesCoercion for an align=N@explicit\_contract fact above 16, which no scratch copy satisfies: native memory at an address divisible by N is lent in place, memory that is not is copied through its own buffer messages (and written back by them when the parameter is writable), a bare pointer that is not aligned is refused, and every other value is copied into an arena of its own at that alignment, text through its UTF-8 array.
- [`PointerCoercion`](PointerCoercion.md): Coerces an interop pointer (NativePointer, NativeBytes, or any other object answering isPointer) to a raw address.
- [`UpcallBytes`](UpcallBytes.md): Read-only guest bytes valid only on the calling thread while the callback is running.
- [`UpcallTarget`](UpcallTarget.md): A guest callback bound to one registration and one language calling convention.
- [`UpcallValues`](UpcallValues.md): Host adapters for explicitly declared callback pointers.

## Enums

- [`CoercionPolicy`](CoercionPolicy.md): How integer arguments outside a carrier's range are treated.

## Exceptions

- [`NativeCellException`](NativeCellException.md): A guest-visible error raised by a native cell: wrong arity, an argument that does not coerce to the declared carrier, or misuse of a borrowed buffer or owned resource.
- [`NativeStatusException`](NativeStatusException.md): A resource create reported, through a result its seam does not list as success, that no resource exists.
