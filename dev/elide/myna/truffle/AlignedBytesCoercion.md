---
title: "AlignedBytesCoercion"
description: "BytesCoercion for a byte-pointer parameter with an align=N@explicit_contract fact of at most 16 (see OverAlignedBytesCoercion for more): no address that native code receives is lent at a lesser alignment."
kind: "class"
id: "dev.elide.myna.truffle.AlignedBytesCoercion"
module: "Myna"
---

# ◆ AlignedBytesCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class AlignedBytesCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `AlignedBytesCoercion`

[`BytesCoercion`](BytesCoercion.md) for a byte-pointer parameter with an `align=N@explicit_contract` fact of at most 16 (see [`OverAlignedBytesCoercion`](OverAlignedBytesCoercion.md) for more): no address that native code receives is lent at a lesser alignment. It costs nothing beyond checks that fold on the final `align` field.

Every copy starts on a 16-byte boundary, so copies, text pushed onto the scratch stack and held copies already satisfy the fact, and keep the paths and the allocation behavior of [`BytesCoercion`](BytesCoercion.md). What can violate it is memory the guest lends in place: native memory at a misaligned address is copied through its own buffer messages (written back by them when writable) and not handed to an FFM downcall as the guest's segment, and a bare pointer that is misaligned has no size to copy and is refused. A heap array is pinned in a Native Image only when the fact is at most 8, since a pinned array's data starts on an 8-byte boundary; for a fact of 16 it is copied.

It is a class of its own so that [`BytesCoercion.execute`](BytesCoercion.md#execute%28java.lang.Object%29), which a compiled call inlines to keep its borrow out of the heap, carries nothing for parameters without the fact.

## Constructors

### AlignedBytesCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)"></a>`public AlignedBytesCoercion( String function, String parameter, boolean nullable, boolean writable, boolean buffer, boolean terminated, long align)`. `Myna · dev.elide.myna.truffle.AlignedBytesCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/AlignedBytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`align` `long`: the parameter's `align` fact: a power of two from 2 to 16.
See also: `BytesCoercion.BytesCoercion(String, String, boolean, boolean, boolean, boolean)`.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public Borrow execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.AlignedBytesCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends `value` for one call. Cite: `dev/elide/myna/truffle/AlignedBytesCoercion.html#execute(java.lang.Object)`
The borrow is created here and filled in place, and nothing on this path hands it to code that partial evaluation does not inline, so a compiled cell that releases it keeps it out of the heap.
A kind this call site has not seen yet is recorded and the dispatch repeated with the same borrow.
In runtime-compiled code that branch is a deoptimization.
A host JIT (cells called from Java on HotSpot) compiles it, because this method is shared by every call site and each new site takes it once; were it to produce a second borrow, or pass this one on, the JIT could no longer scalar-replace the borrow on any path.
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### segment(Object)
<a id="segment(java.lang.Object)"></a>`public @Nullable MemorySegment segment(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.AlignedBytesCoercion#segment(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The segment whose scope a call must check for the memory `execute` lent in place for `value`, or `null` when there is nothing to check: anything but native memory lent in place (a copy, a pin, a bare pointer, the empty buffer), or native memory of the global scope. Cite: `dev/elide/myna/truffle/AlignedBytesCoercion.html#segment(java.lang.Object)`
Only FFM cells ask, to pass the guest's own segment to their downcall, which then checks its confinement and liveness and keeps its arena open for the call.
A `NativeBytes` views native memory only, so the segment is never a heap segment, which a critical downcall would refuse.
Until this call site has lent a segment with a scope to check, compiled code tests for one and returns `null`; the first such segment deoptimizes and is checked from then on.

### scoped(Object)
<a id="scoped(java.lang.Object)"></a>`public @Nullable NativeBytes scoped(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.AlignedBytesCoercion#scoped(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The guest's buffer when a call can pass its own segment and so needs no borrow of it: ` value` when `segment` has a segment for it, after the one check `execute` makes of native memory lent in place, and `null` for everything else. Cite: `dev/elide/myna/truffle/AlignedBytesCoercion.html#scoped(java.lang.Object)`
An FFM cell asks before it borrows; a call whose every buffer comes back from here holds nothing across the call.

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
