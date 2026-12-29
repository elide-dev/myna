---
title: "Carriers"
description: "Result and length conversions used by generated cells."
kind: "class"
id: "dev.elide.myna.truffle.Carriers"
module: "Myna"
---

# ◆ Carriers

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Carriers
```

Inheritance: `Object` > `Carriers`

Result and length conversions used by generated cells. Unsigned carriers leave Myna's bindings as raw bits; guest code receives their numeric value, except `u64`, which stays a raw `
long` because interop has no unsigned 64-bit primitive.

## Methods

### u8(byte)
<a id="u8(byte)"></a>`public static int u8(byte raw)`. Cite: `dev/elide/myna/truffle/Carriers.html#u8(byte)`

### u16(short)
<a id="u16(short)"></a>`public static int u16(short raw)`. Cite: `dev/elide/myna/truffle/Carriers.html#u16(short)`

### u32(int)
<a id="u32(int)"></a>`public static long u32(int raw)`. Cite: `dev/elide/myna/truffle/Carriers.html#u32(int)`

### pointer(long)
<a id="pointer(long)"></a>`public static Object pointer(long address)`. `Myna · dev.elide.myna.truffle.Carriers#pointer(long)` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Carriers.html#pointer(long)`

### none()
<a id="none()"></a>`public static Object none()`. `Myna · dev.elide.myna.truffle.Carriers#none()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/Carriers.html#none()`

### length32(long, boolean, Node)
<a id="length32(long,boolean,com.oracle.truffle.api.nodes.Node)"></a>`public static int length32(long length, boolean unsigned, Node node)`. `Myna · dev.elide.myna.truffle.Carriers#length32(long,boolean,com.oracle.truffle.api.nodes.Node)` `node · @NullMarked on package dev.elide.myna.truffle` A borrowed length for a 32-bit length parameter; the declared range is checked first. Cite: `dev/elide/myna/truffle/Carriers.html#length32(long,boolean,com.oracle.truffle.api.nodes.Node)`
Parameters: `node` `Node` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
