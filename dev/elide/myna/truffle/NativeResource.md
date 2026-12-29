---
title: "NativeResource"
description: "A guest-visible owner of one unique native allocation declared with Myna's resource contract."
kind: "class"
id: "dev.elide.myna.truffle.NativeResource"
module: "Myna"
---

# ◆ NativeResource

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeResource implements TruffleObject, AutoCloseable
```

Inheritance: `Object` > `NativeResource`

Implements: `TruffleObject`, `AutoCloseable`

A guest-visible owner of one unique native allocation declared with Myna's `resource` contract. It is an interop pointer while open, closes exactly once (explicitly, through its `close` member, or through an optional `Cleaner`), and refuses access from any thread other than its required thread when the resource is confined.

Release never runs while a borrow of the resource is active on another thread only if the consumer keeps to the confinement rule; shared resources rely on the native implementation's own thread safety, exactly as the Native Image ownership API does.

## Nested types

- [`NativeResource.Destructor`](NativeResource.Destructor.md) (interface): Frees one allocation; called at most once per resource, never with the null address.

## Constructors

### NativeResource(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread)"></a>`public NativeResource( String type, long address, NativeResource.Destructor destructor, @Nullable Thread requiredThread)`. `Myna · dev.elide.myna.truffle.NativeResource#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread)` `@Nullable · org.jspecify.annotations.Nullable` `type · @NullMarked on package dev.elide.myna.truffle` `destructor · @NullMarked on package dev.elide.myna.truffle` Parameters: `type` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): the resource's declared name, for diagnostics. Cite: `dev/elide/myna/truffle/NativeResource.html#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread)`
`address` `long`: the live allocation; zero is rejected.
`destructor` `NativeResource.Destructor` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): the seam's destroy function.
`requiredThread` `@Nullable Thread` (nullable): the only thread that may access or close a confined resource; null for a shared resource.

### NativeResource(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object)"></a>`public NativeResource( String type, long address, NativeResource.Destructor destructor, @Nullable Thread requiredThread, @Nullable Object hold)`. `Myna · dev.elide.myna.truffle.NativeResource#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `type · @NullMarked on package dev.elide.myna.truffle` `destructor · @NullMarked on package dev.elide.myna.truffle` A resource created from other resources, which it keeps open until it is closed itself. Cite: `dev/elide/myna/truffle/NativeResource.html#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object)`
Parameters: `type` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`destructor` `NativeResource.Destructor` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`hold` `@Nullable Object` (nullable): what `hold` returned for the resources this one was created from; the new resource takes it over and gives it up when it is released.

### NativeResource(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object)"></a>`public NativeResource( String type, long address, NativeResource.Destructor destructor, @Nullable Thread requiredThread, @Nullable Object hold, @Nullable Object kept)`. `Myna · dev.elide.myna.truffle.NativeResource#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` `type · @NullMarked on package dev.elide.myna.truffle` `destructor · @NullMarked on package dev.elide.myna.truffle` A resource that lives in memory the runtime owns: a struct initialized in place. Cite: `dev/elide/myna/truffle/NativeResource.html#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object)`
Parameters: `type` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`destructor` `NativeResource.Destructor` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`kept` `@Nullable Object` (nullable): what must stay reachable until the resource is released: the `NativeStruct` the resource lives in, which the resource frees once its destroy has returned.

### NativeResource(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object,dev.elide.myna.truffle.Borrow...)"></a>`public NativeResource( String type, long address, NativeResource.Destructor destructor, @Nullable Thread requiredThread, @Nullable Object hold, @Nullable Object kept, @Nullable Borrow @Nullable ... borrows)`. `Myna · dev.elide.myna.truffle.NativeResource#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object,dev.elide.myna.truffle.Borrow...)` `@Nullable · org.jspecify.annotations.Nullable` `type · @NullMarked on package dev.elide.myna.truffle` `destructor · @NullMarked on package dev.elide.myna.truffle` A resource whose create keeps buffers it was lent (`lifetime=resource:NAME` borrows). Cite: `dev/elide/myna/truffle/NativeResource.html#<init>(java.lang.String,long,dev.elide.myna.truffle.NativeResource.Destructor,java.lang.Thread,java.lang.Object,java.lang.Object,dev.elide.myna.truffle.Borrow...)`
Parameters: `type` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`destructor` `NativeResource.Destructor` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`borrows` `@Nullable Borrow @Nullable ...` (nullable): the kept borrows, which this resource ends exactly once, after its destroy has returned; null or absent elements are allowed.

## Methods

### hold(Object...)
<a id="hold(java.lang.Object...)"></a>`public static Object hold(@Nullable Object... candidates)`. `Myna · dev.elide.myna.truffle.NativeResource#hold(java.lang.Object...)` `@Nullable · org.jspecify.annotations.Nullable` `candidates · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Keeps every open resource among `candidates` from closing, for a native call that may retain their handles in what it creates. Cite: `dev/elide/myna/truffle/NativeResource.html#hold(java.lang.Object...)`
Values that are not resources are ignored.
The result goes to the created resource's constructor, or to `release` when nothing was created.
Parameters: `candidates` `@Nullable Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Throws: `NativeCellException` (unchecked): if one of the resources is already closed; nothing stays held.

### closeAfterFailure(NativeResource, RuntimeException)
<a id="closeAfterFailure(dev.elide.myna.truffle.NativeResource,java.lang.RuntimeException)"></a>`public static RuntimeException closeAfterFailure( @Nullable NativeResource created, RuntimeException failure)`. `Myna · dev.elide.myna.truffle.NativeResource#closeAfterFailure(dev.elide.myna.truffle.NativeResource,java.lang.RuntimeException)` `@Nullable · org.jspecify.annotations.Nullable` `failure · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Destroys a resource a create cell made when ending one of the call's borrows then failed (a writable copy that could not be written back), and returns `failure` for the cell to throw: the guest never receives the owner, so nothing else would release it. Cite: `dev/elide/myna/truffle/NativeResource.html#closeAfterFailure(dev.elide.myna.truffle.NativeResource,java.lang.RuntimeException)`
Closing releases its parent holds and anything it keeps, as a failed create leaves nothing held.
A failure of the destroy itself is added to `failure` as suppressed.
`created` is null when the call made nothing, or failed before it did.
Parameters: `failure` `RuntimeException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `RuntimeException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### closeOnFailure(AutoCloseable, Throwable)
<a id="closeOnFailure(java.lang.AutoCloseable,java.lang.Throwable)"></a>`public static void closeOnFailure(@Nullable AutoCloseable created, Throwable failure)`. `Myna · dev.elide.myna.truffle.NativeResource#closeOnFailure(java.lang.AutoCloseable,java.lang.Throwable)` `@Nullable · org.jspecify.annotations.Nullable` `failure · @NullMarked on package dev.elide.myna.truffle` Keep the original guest exception or control transfer even if destruction also fails. Cite: `dev/elide/myna/truffle/NativeResource.html#closeOnFailure(java.lang.AutoCloseable,java.lang.Throwable)`
Parameters: `failure` `Throwable` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### release(Object)
<a id="release(java.lang.Object)"></a>`public static void release(Object hold)`. `Myna · dev.elide.myna.truffle.NativeResource#release(java.lang.Object)` `hold · @NullMarked on package dev.elide.myna.truffle` Gives up a `hold` that no created resource took over. Cite: `dev/elide/myna/truffle/NativeResource.html#release(java.lang.Object)`
Parameters: `hold` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### type()
<a id="type()"></a>`public String type()`. `Myna · dev.elide.myna.truffle.NativeResource#type()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeResource.html#type()`

### requiredThread()
<a id="requiredThread()"></a>`public @Nullable Thread requiredThread()`. `Myna · dev.elide.myna.truffle.NativeResource#requiredThread()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/truffle/NativeResource.html#requiredThread()`

### isClosed()
<a id="isClosed()"></a>`public boolean isClosed()`. Cite: `dev/elide/myna/truffle/NativeResource.html#isClosed()`

### beginReuse()
<a id="beginReuse()"></a>`public void beginReuse()`. Reserve a confined owner after argument coercion, immediately before native replacement. Cite: `dev/elide/myna/truffle/NativeResource.html#beginReuse()`

### endReuse(boolean)
<a id="endReuse(boolean)"></a>`public void endReuse(boolean live)`. Complete a replacement. Cite: `dev/elide/myna/truffle/NativeResource.html#endReuse(boolean)`
The provider already consumed the old allocation on failure.

### address()
<a id="address()"></a>`public long address()`. The live address; fails after close or from a foreign thread. Cite: `dev/elide/myna/truffle/NativeResource.html#address()`

### close()
<a id="close()"></a>`public void close()`. Releases the allocation exactly once. Cite: `dev/elide/myna/truffle/NativeResource.html#close()`
A second close is a no-op.
Throws: `NativeCellException` (unchecked): if resources created from this one are still open: the native side may still use it through them, so they are closed first.
Overrides `close()`.

### registerCleanup(Cleaner)
<a id="registerCleanup(java.lang.ref.Cleaner)"></a>`public Cleaner.Cleanable registerCleanup(Cleaner cleaner)`. `Myna · dev.elide.myna.truffle.NativeResource#registerCleanup(java.lang.ref.Cleaner)` `cleaner · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Registers release with a cleaner, for shared resources only: a cleaner thread cannot honor a confined resource's thread. Cite: `dev/elide/myna/truffle/NativeResource.html#registerCleanup(java.lang.ref.Cleaner)`
Explicit close still wins; the cleaner then finds nothing to do.
Parameters: `cleaner` `Cleaner` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Cleaner.Cleanable` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.NativeResource#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeResource.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
