---
title: "BytesCoercion"
description: "Coerces a guest value to borrowed bytes for a byte-pointer parameter: a ptr\u003cu8\u003e, ptr\u003ci8\u003e or ptr\u003cchar\u003e import parameter, or the buffer of a borrow declaration."
kind: "class"
id: "dev.elide.myna.truffle.BytesCoercion"
module: "Myna"
---

# ◆ BytesCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class BytesCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `BytesCoercion`

Coerces a guest value to borrowed bytes for a byte-pointer parameter: a `ptr<u8>`, `
ptr<i8>` or `ptr<char>` import parameter, or the buffer of a `borrow` declaration. Strings are accepted only for read access, since the native side may not write into them: Java strings, guest strings that are `TruffleString`s (read through `GuestText`, with no Java string made of them), and any other interop string through `asString`.

## Constructors

### BytesCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,boolean)"></a>`public BytesCoercion( String function, String parameter, boolean nullable, boolean writable, boolean buffer)`. `Myna · dev.elide.myna.truffle.BytesCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/BytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`nullable` `boolean`: whether interop `null` lends the null address.
`writable` `boolean`: whether the native side may write, which forbids strings and read-only buffers and copies heap bytes back after the call.
`buffer` `boolean`: whether the cell derives the byte count from the borrowed bytes (a `borrow` declaration): then a pointer must carry a size, and strings are not NUL-terminated.
C string parameters get a terminating NUL and accept bare pointers.

### BytesCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean)"></a>`public BytesCoercion( String function, String parameter, boolean nullable, boolean writable, boolean buffer, boolean terminated)`. `Myna · dev.elide.myna.truffle.BytesCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/BytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`terminated` `boolean`: whether copies get a terminating NUL, as a C string parameter needs.
A parameter declared `truffle_buffer` is neither a borrow nor terminated: it accepts bare pointers, and heap arrays are pinned when large instead of copied with a terminator.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public Borrow execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.BytesCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends `value` for one call. Cite: `dev/elide/myna/truffle/BytesCoercion.html#execute(java.lang.Object)`
The borrow is created here and filled in place, and nothing on this path hands it to code that partial evaluation does not inline, so a compiled cell that releases it keeps it out of the heap.
A kind this call site has not seen yet is recorded and the dispatch repeated with the same borrow.
In runtime-compiled code that branch is a deoptimization.
A host JIT (cells called from Java on HotSpot) compiles it, because this method is shared by every call site and each new site takes it once; were it to produce a second borrow, or pass this one on, the JIT could no longer scalar-replace the borrow on any path.
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### segment(Object)
<a id="segment(java.lang.Object)"></a>`public @Nullable MemorySegment segment(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.BytesCoercion#segment(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The segment whose scope a call must check for the memory `execute` lent in place for `value`, or `null` when there is nothing to check: anything but native memory lent in place (a copy, a pin, a bare pointer, the empty buffer), or native memory of the global scope. Cite: `dev/elide/myna/truffle/BytesCoercion.html#segment(java.lang.Object)`
Only FFM cells ask, to pass the guest's own segment to their downcall, which then checks its confinement and liveness and keeps its arena open for the call.
A `NativeBytes` views native memory only, so the segment is never a heap segment, which a critical downcall would refuse.
Until this call site has lent a segment with a scope to check, compiled code tests for one and returns `null`; the first such segment deoptimizes and is checked from then on.

### scoped(Object)
<a id="scoped(java.lang.Object)"></a>`public @Nullable NativeBytes scoped(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.BytesCoercion#scoped(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The guest's buffer when a call can pass its own segment and so needs no borrow of it: ` value` when `segment` has a segment for it, after the one check `execute` makes of native memory lent in place, and `null` for everything else. Cite: `dev/elide/myna/truffle/BytesCoercion.html#scoped(java.lang.Object)`
An FFM cell asks before it borrows; a call whose every buffer comes back from here holds nothing across the call.

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
