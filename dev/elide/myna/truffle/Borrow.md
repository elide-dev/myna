---
title: "Borrow"
description: "Native bytes lent to one call: the address and byte length a cell passes, plus whatever must be undone when the call returns."
kind: "class"
id: "dev.elide.myna.truffle.Borrow"
module: "Myna"
---

# ◆ Borrow

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Borrow implements AutoCloseable
```

Inheritance: `Object` > `Borrow`

Implements: `AutoCloseable`

Native bytes lent to one call: the address and byte length a cell passes, plus whatever must be undone when the call returns. The dynamic extent is exactly Myna's `lifetime=call` borrow.

- [`NativeBytes`](NativeBytes.md) and other interop pointers lend their address: no copy, no pin.
- Heap arrays ([`HeapBytes`](HeapBytes.md)) are pinned in a Native Image for the call when they reach [`pinThreshold()`](Borrow.md#pinThreshold%28%29) bytes, otherwise copied into temporary native memory and, for writable borrows, copied back on release. HotSpot always copies.
- Other interop buffers are read through `InteropLibrary` into a copy and written back element by element when writable.
- Strings are encoded as UTF-8, NUL-terminated when the parameter is a C string. Java strings and guest strings (`GuestText`) are encoded straight onto the scratch stack.

Copies of up to `Scratch.LARGEST` bytes come from the current thread's scratch stack (`Scratch`); larger copies, and copies that do not fit beside outstanding ones, get a confined arena of their own. A pinned array does not move, so its address stays valid across any safepoint between the pin and the call; an unpinned heap address is never handed to native code.

A borrow can also outlive its call: a `lifetime=resource:NAME` borrow lends a buffer to the create of a resource, which keeps it until that resource is destroyed. Such a borrow is never pinned and never on a scratch stack, both of which end with the call: native memory is lent in place and kept reachable, and everything else is copied into native memory of its own. A create that succeeds hands it to the new resource with [`keep()`](Borrow.md#keep%28%29), after which [`release()`](Borrow.md#release%28%29) leaves it alone and the resource ends it when it is destroyed.

A borrow that a compiled cell acquires and releases is not allocated: lending native memory and scratch copies cost no Java heap, and a pin costs only the `PinnedObject` itself. That holds because nothing on the lend and release paths needs a class-initialization check (which would keep the method out of runtime compilation) or passes the borrow to a method behind a Truffle boundary; `tests/truffle_integration.py` checks both.

## Methods

### pinThreshold()
<a id="pinThreshold()"></a>`public static int pinThreshold()`. Heap arrays at least this long are pinned rather than copied in a Native Image. Cite: `dev/elide/myna/truffle/Borrow.html#pinThreshold()`
` benchmarks/cells` measured pinning as a fixed cost (about 15 ns over lending native memory) while copying adds about 0.04 ns per byte on top of a similar fixed cost, so the two are within a few nanoseconds below 256 bytes and copying loses clearly above it; small arrays are copied so that short-lived garbage is not pinned in the collector's chunks.
` -Dmyna.truffle.pinThreshold` overrides it.
The value lives in a run-time-initialized holder so the build host's setting is never baked into an image while `Borrow` itself initializes at build time and stays inlineable by partial evaluation.
Reading it is a call out of compiled code for that reason; `BytesCoercion` reads it once per call site.

### none()
<a id="none()"></a>`public static Borrow none()`. `Myna · dev.elide.myna.truffle.Borrow#none()` `Returns · @NullMarked on package dev.elide.myna.truffle` The null borrow for a nullable parameter. Cite: `dev/elide/myna/truffle/Borrow.html#none()`
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### direct(long, long)
<a id="direct(long,long)"></a>`public static Borrow direct(long address, long length)`. `Myna · dev.elide.myna.truffle.Borrow#direct(long,long)` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends existing native memory for the call. Cite: `dev/elide/myna/truffle/Borrow.html#direct(long,long)`
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### ofArray(byte[], boolean, boolean)
<a id="ofArray(byte[],boolean,boolean)"></a>`public static Borrow ofArray(byte[] array, boolean writable, boolean nulTerminated)`. `Myna · dev.elide.myna.truffle.Borrow#ofArray(byte[],boolean,boolean)` `array · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends a heap array: pinned when large and in a Native Image, otherwise copied. Cite: `dev/elide/myna/truffle/Borrow.html#ofArray(byte[],boolean,boolean)`
Parameters: `array` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### ofRange(byte[], int, int)
<a id="ofRange(byte[],int,int)"></a>`public static Borrow ofRange(byte[] bytes, int offset, int length)`. `Myna · dev.elide.myna.truffle.Borrow#ofRange(byte[],int,int)` `bytes · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends only the specified read-only bytes. Cite: `dev/elide/myna/truffle/Borrow.html#ofRange(byte[],int,int)`
Release in reverse acquisition order.
Parameters: `bytes` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### ofString(String, boolean)
<a id="ofString(java.lang.String,boolean)"></a>`public static Borrow ofString(String text, boolean nulTerminated)`. `Myna · dev.elide.myna.truffle.Borrow#ofString(java.lang.String,boolean)` `text · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Lends UTF-8 text, NUL-terminated for C strings. Cite: `dev/elide/myna/truffle/Borrow.html#ofString(java.lang.String,boolean)`
Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### ofBuffer(InteropLibrary, Object, …)
<a id="ofBuffer(com.oracle.truffle.api.interop.InteropLibrary,java.lang.Object,boolean,boolean)"></a>`public static Borrow ofBuffer( InteropLibrary interop, Object buffer, boolean writable, boolean nulTerminated) throws UnsupportedMessageException`. `Myna · dev.elide.myna.truffle.Borrow#ofBuffer(com.oracle.truffle.api.interop.InteropLibrary,java.lang.Object,boolean,boolean)` `interop · @NullMarked on package dev.elide.myna.truffle` `buffer · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Copies any interop buffer, optionally NUL-terminated; writable borrows are written back through the same library. Cite: `dev/elide/myna/truffle/Borrow.html#ofBuffer(com.oracle.truffle.api.interop.InteropLibrary,java.lang.Object,boolean,boolean)`
The terminator reserves one extra byte and writes a `0` past the content; `length()` still excludes it, and `release()` only writes back ` length` bytes, so the terminator never reaches the source buffer.
Parameters: `interop` `InteropLibrary` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`buffer` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### address()
<a id="address()"></a>`public long address()`. Cite: `dev/elide/myna/truffle/Borrow.html#address()`

### length()
<a id="length()"></a>`public long length()`. The borrowed byte count, excluding any NUL terminator. Cite: `dev/elide/myna/truffle/Borrow.html#length()`

### keep()
<a id="keep()"></a>`public Borrow keep()`. `Myna · dev.elide.myna.truffle.Borrow#keep()` `Returns · @NullMarked on package dev.elide.myna.truffle` Hands this borrow to the resource a create made with it: `release()` no longer ends it, and the resource calls `end()` once it has been destroyed. Cite: `dev/elide/myna/truffle/Borrow.html#keep()`
Only a held borrow (one `HeldBytesCoercion` lent) may be kept; anything else ends with its call.
Returns `Borrow` (non-null, implied by @NullMarked on package dev.elide.myna.truffle): this borrow, for the resource to hold.

### release()
<a id="release()"></a>`public void release()`. Ends the borrow: writes copies back, unpins, frees. Cite: `dev/elide/myna/truffle/Borrow.html#release()`
Idempotent; never throws for direct.
A borrow that a resource keeps is already released as far as this method is concerned: the resource ends it.
Throws: `IllegalStateException` (unchecked): if a scratch copy is released out of order or on another thread than the one that acquired it; the borrow and the stack are left as they were, so releasing in order afterwards still works.

### close()
<a id="close()"></a>`public void close()`. Ends this borrow, preserving any primary failure under try-with-resources. Cite: `dev/elide/myna/truffle/Borrow.html#close()`
Overrides `close()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
