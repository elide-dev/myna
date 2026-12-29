---
title: "OverAlignedBytesCoercion"
description: "AlignedBytesCoercion for an align=N@explicit_contract fact above 16, which no scratch copy satisfies: native memory at an address divisible by N is lent in place, memory that is not is copied through its own buffer messages (and written back by them when the parameter is writable), a bare pointer that is not aligned is refused, and every other value is copied into an arena of its own at that alignment, text through its UTF-8 array."
kind: "class"
id: "dev.elide.myna.truffle.OverAlignedBytesCoercion"
module: "Myna"
---

# ◆ OverAlignedBytesCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class OverAlignedBytesCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `OverAlignedBytesCoercion`

[`AlignedBytesCoercion`](AlignedBytesCoercion.md) for an `align=N@explicit_contract` fact above 16, which no scratch copy satisfies: native memory at an address divisible by `N` is lent in place, memory that is not is copied through its own buffer messages (and written back by them when the parameter is writable), a bare pointer that is not aligned is refused, and every other value is copied into an arena of its own at that alignment, text through its UTF-8 array. Heap arrays are never pinned.

Unlike a fact up to 16, this one costs: the copy allocates, and so does the borrow, which this class does not keep out of the heap. It is a class of its own so that the common case carries none of this.

## Constructors

### OverAlignedBytesCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)"></a>`public OverAlignedBytesCoercion( String function, String parameter, boolean nullable, boolean writable, boolean buffer, boolean terminated, long align)`. `Myna · dev.elide.myna.truffle.OverAlignedBytesCoercion#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/OverAlignedBytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean,boolean,boolean,boolean,long)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`align` `long`: the parameter's alignment requirement in bytes, a power of two.
See also: `BytesCoercion.BytesCoercion(String, String, boolean, boolean, boolean, boolean)`.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public Borrow execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.OverAlignedBytesCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends `value` for one call, at an address divisible by `align`. Cite: `dev/elide/myna/truffle/OverAlignedBytesCoercion.html#execute(java.lang.Object)`
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### segment(Object)
<a id="segment(java.lang.Object)"></a>`public @Nullable MemorySegment segment(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.OverAlignedBytesCoercion#segment(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The segment whose scope a call must check for the memory `execute` lent in place, as for `BytesCoercion.segment`; `null` for a copy, so memory that violates the fact is never passed to a downcall as the guest's own segment. Cite: `dev/elide/myna/truffle/OverAlignedBytesCoercion.html#segment(java.lang.Object)`

### scoped(Object)
<a id="scoped(java.lang.Object)"></a>`public @Nullable NativeBytes scoped(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.OverAlignedBytesCoercion#scoped(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` As `BytesCoercion.scoped`. Cite: `dev/elide/myna/truffle/OverAlignedBytesCoercion.html#scoped(java.lang.Object)`

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
