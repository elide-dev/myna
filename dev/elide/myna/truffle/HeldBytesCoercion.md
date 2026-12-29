---
title: "HeldBytesCoercion"
description: "Coerces a guest value to the read-only buffer of a lifetime=resource:NAME borrow, which a create keeps until the resource it makes is destroyed."
kind: "class"
id: "dev.elide.myna.truffle.HeldBytesCoercion"
module: "Myna"
---

# ◆ HeldBytesCoercion

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class HeldBytesCoercion extends Coercion
```

Inheritance: `Object` > `Node` > [`Coercion`](Coercion.md) > `HeldBytesCoercion`

Coerces a guest value to the read-only buffer of a `lifetime=resource:NAME` borrow, which a create keeps until the resource it makes is destroyed. The borrow outlives the call, so nothing is pinned or put on a scratch stack, both of which end with the call:

- [`NativeBytes`](NativeBytes.md) is lent in place, and the borrow keeps it reachable, which keeps an automatic arena's memory allocated until the borrow ends. An FFM cell also passes its segment to the create call (see [`segment`](HeldBytesCoercion.md#segment%28java.lang.Object%29)), so that call checks and holds its scope;
- heap arrays, strings (as UTF-8, unterminated) and other interop buffers are copied into native memory the borrow owns, so later guest writes to the source do not reach the native side;
- `null`, for a nullable buffer, lends the null address and length zero;
- a bare pointer has no size and is refused, as for any borrow.

The cell hands the borrow to the new resource with [`Borrow.keep()`](Borrow.md#keep%28%29), or releases it when the create fails. A create allocates (its owner, the runtime's struct), so this coercion does not profile kinds or avoid allocating the borrow; it is kept apart from [`BytesCoercion`](BytesCoercion.md) so that none of this reaches the call-scoped borrows' paths.

## Constructors

### HeldBytesCoercion(String, String, boolean)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean)"></a>`public HeldBytesCoercion(String function, String parameter, boolean nullable)`. `Myna · dev.elide.myna.truffle.HeldBytesCoercion#<init>(java.lang.String,java.lang.String,boolean)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/HeldBytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`nullable` `boolean`: whether `null` lends the null address with length zero.

### HeldBytesCoercion(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,long)"></a>`public HeldBytesCoercion(String function, String parameter, boolean nullable, long align)`. `Myna · dev.elide.myna.truffle.HeldBytesCoercion#<init>(java.lang.String,java.lang.String,boolean,long)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/HeldBytesCoercion.html#<init>(java.lang.String,java.lang.String,boolean,long)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`align` `long`: the parameter's `align=N@explicit_contract` fact, or zero for none: native memory that is not divisible by it is copied instead of lent in place.

## Methods

### execute(Object)
<a id="execute(java.lang.Object)"></a>`public Borrow execute(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.HeldBytesCoercion#execute(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends `value` until the borrow is released or, once kept, its resource ends it. Cite: `dev/elide/myna/truffle/HeldBytesCoercion.html#execute(java.lang.Object)`
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### segment(Object)
<a id="segment(java.lang.Object)"></a>`public @Nullable MemorySegment segment(@Nullable Object value)`. `Myna · dev.elide.myna.truffle.HeldBytesCoercion#segment(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` The segment whose scope the create call must check for the memory `execute` lent in place for `value`, or `null` when there is nothing to check: anything but native memory (a copy, null), an empty buffer, or native memory of the global scope or viewed from an address, as for `BytesCoercion.segment`. Cite: `dev/elide/myna/truffle/HeldBytesCoercion.html#segment(java.lang.Object)`
Only FFM cells ask, to pass the guest's own segment to the create's downcall, which then refuses a closed segment or one confined to another thread before native code runs, and keeps a shared arena open for the call.
After the call the borrow only keeps the buffer reachable; no scope is held for the resource's lifetime.
Unlike a call borrow's, this site does not profile whether it has seen such a segment: the test is a type check and a field read, and the cell's call already profiles which patterns of segments it has made.

## Inherited members

- From class [`Coercion`](Coercion.md): [`function`](Coercion.md#function), [`interop`](Coercion.md#interop%28%29), [`mismatch`](Coercion.md#mismatch%28java.lang.String,java.lang.Object%29), [`parameter`](Coercion.md#parameter), [`parameterName`](Coercion.md#parameterName%28%29), [`unexpectedOwner`](Coercion.md#unexpectedOwner%28dev.elide.myna.truffle.NativeResource%29)
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
