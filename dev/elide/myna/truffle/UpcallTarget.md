---
title: "UpcallTarget"
description: "A guest callback bound to one registration and one language calling convention."
kind: "class"
id: "dev.elide.myna.truffle.UpcallTarget"
module: "Myna"
---

# ◆ UpcallTarget

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class UpcallTarget
```

Inheritance: `Object` > `UpcallTarget`

A guest callback bound to one registration and one language calling convention.

## Methods

### entered(CallTarget)
<a id="entered(com.oracle.truffle.api.CallTarget)"></a>`public static UpcallTarget entered(CallTarget guest)`. `Myna · dev.elide.myna.truffle.UpcallTarget#entered(com.oracle.truffle.api.CallTarget)` `guest · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Binds a guest target while its context is entered. Cite: `dev/elide/myna/truffle/UpcallTarget.html#entered(com.oracle.truffle.api.CallTarget)`
The native producer must also arrange for that context to be entered on each calling thread until the callback returns.
Parameters: `guest` `CallTarget` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `UpcallTarget` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### entering(TruffleContext, CallTarget)
<a id="entering(com.oracle.truffle.api.TruffleContext,com.oracle.truffle.api.CallTarget)"></a>`public static UpcallTarget entering(TruffleContext context, CallTarget guest)`. `Myna · dev.elide.myna.truffle.UpcallTarget#entering(com.oracle.truffle.api.TruffleContext,com.oracle.truffle.api.CallTarget)` `context · @NullMarked on package dev.elide.myna.truffle` `guest · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Binds a guest target in its owning context and enters that context for each callback. Cite: `dev/elide/myna/truffle/UpcallTarget.html#entering(com.oracle.truffle.api.TruffleContext,com.oracle.truffle.api.CallTarget)`
The context's languages determine whether a producer may enter it concurrently from other threads.
Parameters: `context` `TruffleContext` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`guest` `CallTarget` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `UpcallTarget` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### callLong(Object...)
<a id="callLong(java.lang.Object...)"></a>`public long callLong(Object... arguments)`. `Myna · dev.elide.myna.truffle.UpcallTarget#callLong(java.lang.Object...)` `arguments · @NullMarked on package dev.elide.myna.truffle` Enters the adapter from the native callback with the guest's signed-i64 carriers. Cite: `dev/elide/myna/truffle/UpcallTarget.html#callLong(java.lang.Object...)`
The guest target must already bind any closure state its language requires and return a `Long`.
Parameters: `arguments` `Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### call(Object...)
<a id="call(java.lang.Object...)"></a>`public @Nullable Object call(Object... arguments)`. `Myna · dev.elide.myna.truffle.UpcallTarget#call(java.lang.Object...)` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` The typed adapter checks the result after dispatch. Cite: `dev/elide/myna/truffle/UpcallTarget.html#call(java.lang.Object...)`
A void guest may return null.
Parameters: `arguments` `Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
