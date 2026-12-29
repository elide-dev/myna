---
title: "ViewsFFM"
description: "Java 25 FFM bindings for seam views."
kind: "class"
id: "fixture.views.ViewsFFM"
module: "Myna"
---

# ◆ ViewsFFM

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.views`](index.md).

```java
public final class ViewsFFM
```

Inheritance: `Object` > `ViewsFFM`

Java 25 FFM bindings for seam `views`.

## Nested types

- [`ViewsFFM.CriticalLibraryBinding`](ViewsFFM.CriticalLibraryBinding.md) (class): Explicit library binding.
- [`ViewsFFM.LibraryBinding`](ViewsFFM.LibraryBinding.md) (class): Explicit library binding.
- [`ViewsFFM.LoaderHandles`](ViewsFFM.LoaderHandles.md) (class): Constant handles to typed loader entries.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/views/ViewsFFM.html#ABI_FINGERPRINT`
Constant value: `"086ac25c002164f4f49e684cb24ffbfb1a078fd9a4a942a6e996ba59f5cefd4e"`.

### Function_LAYOUT
<a id="Function_LAYOUT"></a>`public static final StructLayout Function_LAYOUT`. Memory layout of struct `Function`. Cite: `fixture/views/ViewsFFM.html#Function_LAYOUT`

### Function_id_OFFSET
<a id="Function_id_OFFSET"></a>`public static final long Function_id_OFFSET`. Byte offset of `Function.id`. Cite: `fixture/views/ViewsFFM.html#Function_id_OFFSET`
Constant value: `0L`.

### Function_arity_OFFSET
<a id="Function_arity_OFFSET"></a>`public static final long Function_arity_OFFSET`. Byte offset of `Function.arity`. Cite: `fixture/views/ViewsFFM.html#Function_arity_OFFSET`
Constant value: `4L`.

### Function_entry_OFFSET
<a id="Function_entry_OFFSET"></a>`public static final long Function_entry_OFFSET`. Byte offset of `Function.entry`. Cite: `fixture/views/ViewsFFM.html#Function_entry_OFFSET`
Constant value: `8L`.

### Program_LAYOUT
<a id="Program_LAYOUT"></a>`public static final StructLayout Program_LAYOUT`. Memory layout of struct `Program`. Cite: `fixture/views/ViewsFFM.html#Program_LAYOUT`

### Program_POINTER
<a id="Program_POINTER"></a>`public static final AddressLayout Program_POINTER`. A pointer to one Program: a read or return through it is a 48-byte segment in the global scope, and so is a null one, at address 0: test address() == 0 before reading, since a read through it is unchecked native access. Cite: `fixture/views/ViewsFFM.html#Program_POINTER`

### Program_functions_OFFSET
<a id="Program_functions_OFFSET"></a>`public static final long Program_functions_OFFSET`. Byte offset of `Program.functions`. Cite: `fixture/views/ViewsFFM.html#Program_functions_OFFSET`
Constant value: `0L`.

### Program_functionCount_OFFSET
<a id="Program_functionCount_OFFSET"></a>`public static final long Program_functionCount_OFFSET`. Byte offset of `Program.functionCount`. Cite: `fixture/views/ViewsFFM.html#Program_functionCount_OFFSET`
Constant value: `8L`.

### Program_text_OFFSET
<a id="Program_text_OFFSET"></a>`public static final long Program_text_OFFSET`. Byte offset of `Program.text`. Cite: `fixture/views/ViewsFFM.html#Program_text_OFFSET`
Constant value: `16L`.

### Program_textLength_OFFSET
<a id="Program_textLength_OFFSET"></a>`public static final long Program_textLength_OFFSET`. Byte offset of `Program.textLength`. Cite: `fixture/views/ViewsFFM.html#Program_textLength_OFFSET`
Constant value: `24L`.

### Program_version_OFFSET
<a id="Program_version_OFFSET"></a>`public static final long Program_version_OFFSET`. Byte offset of `Program.version`. Cite: `fixture/views/ViewsFFM.html#Program_version_OFFSET`
Constant value: `28L`.

### Program_roots_OFFSET
<a id="Program_roots_OFFSET"></a>`public static final long Program_roots_OFFSET`. Byte offset of `Program.roots`. Cite: `fixture/views/ViewsFFM.html#Program_roots_OFFSET`
Constant value: `32L`.

### Program_rootCount_OFFSET
<a id="Program_rootCount_OFFSET"></a>`public static final long Program_rootCount_OFFSET`. Byte offset of `Program.rootCount`. Cite: `fixture/views/ViewsFFM.html#Program_rootCount_OFFSET`
Constant value: `40L`.

### empty_DESCRIPTOR
<a id="empty_DESCRIPTOR"></a>`public static final FunctionDescriptor empty_DESCRIPTOR`. FFM function descriptor of `empty`. Cite: `fixture/views/ViewsFFM.html#empty_DESCRIPTOR`

### program_DESCRIPTOR
<a id="program_DESCRIPTOR"></a>`public static final FunctionDescriptor program_DESCRIPTOR`. FFM function descriptor of `program`. Cite: `fixture/views/ViewsFFM.html#program_DESCRIPTOR`

## Methods

### Program_functions_count(MemorySegment)
<a id="Program_functions_count(java.lang.foreign.MemorySegment)"></a>`public static long Program_functions_count(MemorySegment record)`. The count of Program.functions: functionCount, widened unsigned (above Long.MAX_VALUE it reads negative, which every view rejects: take the view before looping on this count). Cite: `fixture/views/ViewsFFM.html#Program_functions_count(java.lang.foreign.MemorySegment)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `long`: the unsigned element count.

### Program_functions(MemorySegment)
<a id="Program_functions(java.lang.foreign.MemorySegment)"></a>`public static MemorySegment Program_functions(MemorySegment record)`. The functionCount elements at functions, read-only; valid for as long as the record is, which the caller ensures. Cite: `fixture/views/ViewsFFM.html#Program_functions(java.lang.foreign.MemorySegment)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `MemorySegment`: the read-only view segment.

### Program_functions(MemorySegment, Arena)
<a id="Program_functions(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_functions(MemorySegment record, Arena owner)`. The functionCount elements at functions, read-only and alive while owner is (the record's own lifetime is the caller's contract; a confined owner confines the view to its thread). Cite: `fixture/views/ViewsFFM.html#Program_functions(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`owner` `Arena`: the arena scoping the returned view.
Returns `MemorySegment`: the read-only view segment.

### Program_functions(MemorySegment, long)
<a id="Program_functions(java.lang.foreign.MemorySegment,long)"></a>`public static MemorySegment Program_functions(MemorySegment record, long i)`. Element i of Program.functions through one view; IndexOutOfBoundsException unless `0 <= i < functionCount`. Cite: `fixture/views/ViewsFFM.html#Program_functions(java.lang.foreign.MemorySegment,long)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`i` `long`: the zero-based element index.
Returns `MemorySegment`: the element at `i`.

### Program_functions(MemorySegment, long, Arena)
<a id="Program_functions(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_functions(MemorySegment record, long i, Arena owner)`. Element i of Program.functions, read-only and alive while owner is (a confined owner confines it to its thread); IndexOutOfBoundsException unless `0 <= i < functionCount`. Cite: `fixture/views/ViewsFFM.html#Program_functions(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`i` `long`: the zero-based element index.
`owner` `Arena`: the arena scoping the element.
Returns `MemorySegment`: the scoped element segment at `i`.

### Program_functions_at(MemorySegment, long)
<a id="Program_functions_at(java.lang.foreign.MemorySegment,long)"></a>`public static MemorySegment Program_functions_at(MemorySegment view, long i)`. Element i of a view of Program.functions taken once; IndexOutOfBoundsException unless `0 <= i < view.byteSize() / 16L`, which is functionCount for a view from Program_functions. Cite: `fixture/views/ViewsFFM.html#Program_functions_at(java.lang.foreign.MemorySegment,long)`
Parameters: `view` `MemorySegment`: the counted view segment.
`i` `long`: the zero-based element index.
Returns `MemorySegment`: the element at `i`.

### Program_text_count(MemorySegment)
<a id="Program_text_count(java.lang.foreign.MemorySegment)"></a>`public static long Program_text_count(MemorySegment record)`. The count of Program.text: textLength, widened unsigned. Cite: `fixture/views/ViewsFFM.html#Program_text_count(java.lang.foreign.MemorySegment)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `long`: the unsigned element count.

### Program_text(MemorySegment)
<a id="Program_text(java.lang.foreign.MemorySegment)"></a>`public static MemorySegment Program_text(MemorySegment record)`. The textLength elements at text, read-only; valid for as long as the record is, which the caller ensures. Cite: `fixture/views/ViewsFFM.html#Program_text(java.lang.foreign.MemorySegment)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `MemorySegment`: the read-only view segment.

### Program_text(MemorySegment, Arena)
<a id="Program_text(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_text(MemorySegment record, Arena owner)`. The textLength elements at text, read-only and alive while owner is (the record's own lifetime is the caller's contract; a confined owner confines the view to its thread). Cite: `fixture/views/ViewsFFM.html#Program_text(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`owner` `Arena`: the arena scoping the returned view.
Returns `MemorySegment`: the read-only view segment.

### Program_text(MemorySegment, long)
<a id="Program_text(java.lang.foreign.MemorySegment,long)"></a>`public static short Program_text(MemorySegment record, long i)`. Element i of Program.text through one view; IndexOutOfBoundsException unless `0 <= i < textLength`. Cite: `fixture/views/ViewsFFM.html#Program_text(java.lang.foreign.MemorySegment,long)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`i` `long`: the zero-based element index.
Returns `short`: the element at `i`.

### Program_text_at(MemorySegment, long)
<a id="Program_text_at(java.lang.foreign.MemorySegment,long)"></a>`public static short Program_text_at(MemorySegment view, long i)`. Element i of a view of Program.text taken once; IndexOutOfBoundsException unless `0 <= i < view.byteSize() / 2L`, which is textLength for a view from Program_text. Cite: `fixture/views/ViewsFFM.html#Program_text_at(java.lang.foreign.MemorySegment,long)`
Parameters: `view` `MemorySegment`: the counted view segment.
`i` `long`: the zero-based element index.
Returns `short`: the element at `i`.

### Program_roots_count(MemorySegment)
<a id="Program_roots_count(java.lang.foreign.MemorySegment)"></a>`public static long Program_roots_count(MemorySegment record)`. The count of Program.roots: rootCount, widened unsigned (above Long.MAX_VALUE it reads negative, which every view rejects: take the view before looping on this count). Cite: `fixture/views/ViewsFFM.html#Program_roots_count(java.lang.foreign.MemorySegment)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `long`: the unsigned element count.

### Program_roots(MemorySegment)
<a id="Program_roots(java.lang.foreign.MemorySegment)"></a>`public static MemorySegment Program_roots(MemorySegment record)`. The rootCount elements at roots, read-only; valid for as long as the record is, which the caller ensures. Cite: `fixture/views/ViewsFFM.html#Program_roots(java.lang.foreign.MemorySegment)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
Returns `MemorySegment`: the read-only view segment.

### Program_roots(MemorySegment, Arena)
<a id="Program_roots(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_roots(MemorySegment record, Arena owner)`. The rootCount elements at roots, read-only and alive while owner is (the record's own lifetime is the caller's contract; a confined owner confines the view to its thread). Cite: `fixture/views/ViewsFFM.html#Program_roots(java.lang.foreign.MemorySegment,java.lang.foreign.Arena)`
IndexOutOfBoundsException for a count the pointer cannot hold or a misaligned pointer.
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`owner` `Arena`: the arena scoping the returned view.
Returns `MemorySegment`: the read-only view segment.

### Program_roots(MemorySegment, long)
<a id="Program_roots(java.lang.foreign.MemorySegment,long)"></a>`public static MemorySegment Program_roots(MemorySegment record, long i)`. Element i of Program.roots through one view; IndexOutOfBoundsException unless `0 <= i < rootCount`; a read-only, zero-length, global-scope element pointer. Cite: `fixture/views/ViewsFFM.html#Program_roots(java.lang.foreign.MemorySegment,long)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`i` `long`: the zero-based element index.
Returns `MemorySegment`: the element at `i`.

### Program_roots(MemorySegment, long, Arena)
<a id="Program_roots(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_roots(MemorySegment record, long i, Arena owner)`. Element i of Program.roots, the pointee read-only and bound to owner (see the owner form of \_at); IndexOutOfBoundsException unless `0 <= i < rootCount`. Cite: `fixture/views/ViewsFFM.html#Program_roots(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)`
A record an import returns, or one read through Program_POINTER, is sized already, even when null: test address() == 0 before reading it.
Reinterpret any other zero-length pointer to Program_LAYOUT first.
Parameters: `record` `MemorySegment`: the struct segment.
`i` `long`: the zero-based element index.
`owner` `Arena`: the arena scoping the element.
Returns `MemorySegment`: the scoped element segment at `i`.

### Program_roots_at(MemorySegment, long)
<a id="Program_roots_at(java.lang.foreign.MemorySegment,long)"></a>`public static MemorySegment Program_roots_at(MemorySegment view, long i)`. Element i of a view of Program.roots taken once; IndexOutOfBoundsException unless `0 <= i < view.byteSize() / 8L`, which is rootCount for a view from Program_roots. Cite: `fixture/views/ViewsFFM.html#Program_roots_at(java.lang.foreign.MemorySegment,long)`
The element pointer is a read-only, zero-length segment in the global scope; the owner overload scopes it.
Parameters: `view` `MemorySegment`: the counted view segment.
`i` `long`: the zero-based element index.
Returns `MemorySegment`: the element at `i`.

### Program_roots_at(MemorySegment, long, Arena)
<a id="Program_roots_at(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)"></a>`public static MemorySegment Program_roots_at(MemorySegment view, long i, Arena owner)`. Element i of a view of Program.roots taken once; IndexOutOfBoundsException unless `0 <= i < view.byteSize() / 8L`, which is rootCount for a view from Program_roots. Cite: `fixture/views/ViewsFFM.html#Program_roots_at(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)`
The pointee as a read-only segment of 16 bytes bound to owner, which asserts the pointee lives as long as owner does (a confined owner confines it to its thread); a null element stays null.
One restricted call per element, the price of scoping.
Parameters: `view` `MemorySegment`: the counted view segment.
`i` `long`: the zero-based element index.
`owner` `Arena`: the arena scoping the pointee.
Returns `MemorySegment`: the scoped pointee segment at `i`.

### empty(SymbolLookup)
<a id="empty(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle empty(SymbolLookup lookup)`. Links a downcall handle for `empty`. Cite: `fixture/views/ViewsFFM.html#empty(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### empty(SymbolLookup, boolean)
<a id="empty(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle empty(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/views/ViewsFFM.html#empty(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### empty()
<a id="empty()"></a>`public static MemorySegment empty() throws Throwable`. Invokes `empty` through the loader symbol lookup. Cite: `fixture/views/ViewsFFM.html#empty()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

### program(SymbolLookup)
<a id="program(java.lang.foreign.SymbolLookup)"></a>`public static MethodHandle program(SymbolLookup lookup)`. Links a downcall handle for `program`. Cite: `fixture/views/ViewsFFM.html#program(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
Returns `MethodHandle`: the linked downcall method handle.

### program(SymbolLookup, boolean)
<a id="program(java.lang.foreign.SymbolLookup,boolean)"></a>`public static MethodHandle program(SymbolLookup lookup, boolean critical)`. Critical calls require the declared bounded, nonblocking, non-reentrant leaf contract. Cite: `fixture/views/ViewsFFM.html#program(java.lang.foreign.SymbolLookup,boolean)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving the native symbol.
`critical` `boolean`: `true` to link a critical leaf downcall.
Returns `MethodHandle`: the linked downcall method handle.

### program()
<a id="program()"></a>`public static MemorySegment program() throws Throwable`. Invokes `program` through the loader symbol lookup. Cite: `fixture/views/ViewsFFM.html#program()`
Returns `MemorySegment`: the native return value.
Throws: `Throwable`: if the native downcall fails.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
