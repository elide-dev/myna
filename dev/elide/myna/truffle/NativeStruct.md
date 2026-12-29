---
title: "NativeStruct"
description: "The struct a resource create writes through, in memory the runtime owns."
kind: "class"
id: "dev.elide.myna.truffle.NativeStruct"
module: "Myna"
---

# ◆ NativeStruct

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeStruct
```

Inheritance: `Object` > `NativeStruct`

The struct a resource create writes through, in memory the runtime owns. The guest passes a buffer for that parameter, as its C caller would pass a struct, but the native side never sees the guest's memory: it writes here, the cell reads the resource from here, and the guest's buffer receives a copy.

That is what keeps guest code from breaking ownership. The handle cannot be replaced between the create writing it and the cell adopting it; a buffer too small for the struct is refused instead of overrun; and a resource initialized in place lives in this memory, not the guest's, so the guest can neither initialize one struct twice nor free or overwrite a live resource.

The memory is zeroed and freed explicitly, exactly once: by the cell once the create has returned for a struct that holds a handle field ([`allocate`](NativeStruct.md#allocate%28long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node%29)), and by the resource's destroy, or the cell when the create fails, for a resource initialized in place ([`allocateInPlace`](NativeStruct.md#allocateInPlace%28long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node%29)). Nothing registers it with a cleaner: a resource the guest forgets is never destroyed, and the native side may still reach the struct it lives in, so its memory is kept with it. In a Native Image it is `calloc`ed; on HotSpot it is an arena of its own, confined to the creating thread for a struct the cell frees and shared for one a resource frees, since a shared resource may be destroyed on any thread.

## Methods

### allocate(long, Object, …)
<a id="allocate(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeStruct allocate( long size, @Nullable Object guest, String function, String parameter, @Nullable Node node)`. `Myna · dev.elide.myna.truffle.NativeStruct#allocate(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Allocates `size` zeroed bytes for a struct the cell frees with `free()` once the create has returned, after checking that `guest` can take a copy of it: a writable buffer of at least that many bytes. Cite: `dev/elide/myna/truffle/NativeStruct.html#allocate(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeStruct` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Throws: `NativeCellException` (unchecked): if `guest` is anything else, including a resource's owner.

### allocateInPlace(long, Object, …)
<a id="allocateInPlace(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeStruct allocateInPlace( long size, @Nullable Object guest, String function, String parameter, @Nullable Node node)`. `Myna · dev.elide.myna.truffle.NativeStruct#allocateInPlace(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Allocates a struct that a resource is initialized in place in: the resource that keeps it frees it when it is destroyed, on whichever thread that happens, and the cell frees it if the create fails. Cite: `dev/elide/myna/truffle/NativeStruct.html#allocateInPlace(long,java.lang.Object,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeStruct` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### address()
<a id="address()"></a>`public long address()`. Where the native side writes the struct. Cite: `dev/elide/myna/truffle/NativeStruct.html#address()`

### pointerAt(long)
<a id="pointerAt(long)"></a>`public long pointerAt(long offset)`. The pointer the create wrote at `offset`: the resource's handle. Cite: `dev/elide/myna/truffle/NativeStruct.html#pointerAt(long)`

### free()
<a id="free()"></a>`public void free()`. Frees the struct; a second call does nothing. Cite: `dev/elide/myna/truffle/NativeStruct.html#free()`

### copyTo(Object)
<a id="copyTo(java.lang.Object)"></a>`public void copyTo(Object guest)`. `Myna · dev.elide.myna.truffle.NativeStruct#copyTo(java.lang.Object)` `guest · @NullMarked on package dev.elide.myna.truffle` Copies the struct to the guest's buffer, so the guest reads its fields as a C caller would. Cite: `dev/elide/myna/truffle/NativeStruct.html#copyTo(java.lang.Object)`
Parameters: `guest` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Throws: `NativeCellException` (unchecked): if the buffer no longer takes the bytes: guest code shrank or detached it during the call, or its arena is closed or confined to another thread.

### copyTo(Object, NativeResource)
<a id="copyTo(java.lang.Object,dev.elide.myna.truffle.NativeResource)"></a>`public void copyTo(Object guest, NativeResource created)`. `Myna · dev.elide.myna.truffle.NativeStruct#copyTo(java.lang.Object,dev.elide.myna.truffle.NativeResource)` `guest · @NullMarked on package dev.elide.myna.truffle` `created · @NullMarked on package dev.elide.myna.truffle` Copies the struct to the guest's buffer for a create that succeeded. Cite: `dev/elide/myna/truffle/NativeStruct.html#copyTo(java.lang.Object,dev.elide.myna.truffle.NativeResource)`
If the buffer no longer takes it, the new resource is released before the error is reported: nothing is left that the guest holds no owner for.
Parameters: `guest` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`created` `NativeResource` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### copyToAfterFailure(Object, NativeCellException)
<a id="copyToAfterFailure(java.lang.Object,dev.elide.myna.truffle.NativeCellException)"></a>`public NativeCellException copyToAfterFailure(Object guest, NativeCellException failure)`. `Myna · dev.elide.myna.truffle.NativeStruct#copyToAfterFailure(java.lang.Object,dev.elide.myna.truffle.NativeCellException)` `guest · @NullMarked on package dev.elide.myna.truffle` `failure · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Copies the struct to the guest's buffer for a create that failed, and returns `failure` for the caller to throw. Cite: `dev/elide/myna/truffle/NativeStruct.html#copyToAfterFailure(java.lang.Object,dev.elide.myna.truffle.NativeCellException)`
The copy is best effort: if the buffer no longer takes it, that error is added to `failure` as suppressed, so the create's own status is never lost.
Parameters: `guest` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`failure` `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
