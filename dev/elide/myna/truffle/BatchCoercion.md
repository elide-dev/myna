---
title: "BatchCoercion"
description: "Coerces a guest array of byte buffers or strings to a batch: the pointer and length arrays of a borrow F SOURCES lengths=LENGTHS count=COUNT declaration."
kind: "class"
id: "dev.elide.myna.truffle.BatchCoercion"
module: "Myna"
---

# ◆ BatchCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class BatchCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `BatchCoercion`

Coerces a guest array of byte buffers or strings to a batch: the pointer and length arrays of a `borrow F SOURCES lengths=LENGTHS count=COUNT` declaration. Every element is lent by the single-buffer coercion, under exactly its rules (pin, copy or lend in place, strings for read access), and the [`Batch`](Batch.md) takes over what each element must undo, so one [`Batch.release()`](Batch.md#release%28%29) ends them all, in reverse. Guest `null`, or an empty array, is the empty batch: null arrays with count zero.

The array's size is read once, and each element exactly once, as it is lent: what the call lends, and what its release undoes, is what was read, whatever the guest stores into the array meanwhile (and never re-read). An FFM cell validates the elements it lent in place again right before its call ([`Batch.recheck`](Batch.md#recheck%28com.oracle.truffle.api.nodes.Node%29)), since coercing later elements may run guest code. A failure to lend element `k` releases the `k` elements before it.

The arrays take `16 * count` bytes of the current thread's scratch stack, above which the elements' copies stack, so a batch of small buffers costs what as many single borrows do; a batch whose arrays do not fit there takes an arena of its own, as a large copy does.

FFM cells pass a single buffer's own segment to the downcall, which then holds its scope for the call. The addresses of a batch are in memory, where the linker holds nothing, so an FFM cell lends an element of scoped native memory in place only when nothing can close it during the call, as the host wrapper does: confined to the calling thread, under a native leaf. It copies any other (shared, automatic, or confined under an import that can call back) through its segment, a scope-checked read, straight onto the scratch stack.

## Constructors

### BatchCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,long,boolean,boolean)"></a>`public BatchCoercion( String function, String parameter, boolean elementsNullable, boolean wide, long maxLength, boolean ffm, boolean leaf)`. `Myna · dev.elide.myna.truffle.BatchCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,long,boolean,boolean)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/BatchCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,long,boolean,boolean)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`elementsNullable` `boolean`: whether an element may be absent: interop `null`, lent as the null pointer with length zero.
`wide` `boolean`: whether each length is 8 bytes; otherwise 4.
`maxLength` `long`: the largest byte length the lengths' type carries.
`ffm` `boolean`: whether the cell calls through FFM, which copies scoped native memory unless nothing can close it during the call.
`leaf` `boolean`: whether the import is a native leaf, which cannot call back into guest code: a segment confined to the calling thread then stays open for the call.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public Batch execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.BatchCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends every element of `value` for one call; see the class comment. Cite: `dev/elide/myna/truffle/BatchCoercion.html#execute(java.lang.Object)`
Returns `Batch` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
