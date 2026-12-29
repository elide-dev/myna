---
title: "NativeConstants"
description: "A seam's named constants as a guest-visible object: one member per const (its number) and one per enum or flag set (a nested NativeConstants whose members are the values, or the masks of the bits)."
kind: "class"
id: "dev.elide.myna.truffle.NativeConstants"
module: "Myna"
---

# ◆ NativeConstants

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeConstants implements TruffleObject
```

Inheritance: `Object` > `NativeConstants`

Implements: `TruffleObject`

A seam's named constants as a guest-visible object: one member per `const` (its number) and one per enum or flag set (a nested `NativeConstants` whose members are the values, or the masks of the bits). A generated `<Class>Truffle.constants()` returns one, built when its class initializes (at image build time in a Native Image).

Numbers are what a cell returning the carrier gives a guest, boxed once when the object is built: an `Integer` up to `i32`/`u16`, a `Long` holding the number for `u32` and the signed 64-bit carriers, and raw `long` bits for `u64`, so `
u64` values above `Long.MAX_VALUE` are negative exactly as cell results are. Names and values sit in `CompilationFinal` arrays, and `readMember` caches on the receiver's identity and the member string's equality (identity first, so a constant name skips the compare), so a compiled guest read of `constants.Status.ok` with a constant member name folds to the number; past the cache limit a `TruffleBoundary` lookup answers.

## Constructors

### NativeConstants(String[], Object[])
<a id="&lt;init&gt;(java.lang.String[],java.lang.Object[])"></a>`public NativeConstants(String[] names, Object[] values)`. `Myna · dev.elide.myna.truffle.NativeConstants#<init>(java.lang.String[],java.lang.Object[])` `names · @NullMarked on package dev.elide.myna.truffle` `values · @NullMarked on package dev.elide.myna.truffle` MemberNames in the given order; each value is a `Byte`, `Short`, `Integer`, `Long` or a nested `NativeConstants`. Cite: `dev/elide/myna/truffle/NativeConstants.html#<init>(java.lang.String[],java.lang.Object[])`
Parameters: `names` `String[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`values` `Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
