---
title: "ConstsConstants.Packed"
description: "flags Packed: u32."
kind: "class"
id: "fixture.constants.ConstsConstants$Packed"
module: "Myna"
---

# ◆ ConstsConstants.Packed

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.Packed
```

Inheritance: `Object` > `Packed`

flags Packed: u32.

## Fields

### OPEN
<a id="OPEN"></a>`public static final int OPEN`. Bit mask for flag open (bit 0). Cite: `fixture/constants/ConstsConstants.Packed.html#OPEN`
Constant value: `1`.

### EXTERNAL
<a id="EXTERNAL"></a>`public static final int EXTERNAL`. Bit mask for flag external (bit 2). Cite: `fixture/constants/ConstsConstants.Packed.html#EXTERNAL`
Constant value: `4`.

### KIND_WIDTH
<a id="KIND_WIDTH"></a>`public static final int KIND_WIDTH`. Bit width of range kind. Cite: `fixture/constants/ConstsConstants.Packed.html#KIND_WIDTH`
Constant value: `8`.

### KIND_SHIFT
<a id="KIND_SHIFT"></a>`public static final int KIND_SHIFT`. Low bit shift of range kind. Cite: `fixture/constants/ConstsConstants.Packed.html#KIND_SHIFT`
Constant value: `8`.

### KIND_MASK
<a id="KIND_MASK"></a>`public static final int KIND_MASK`. In-place bit mask of range kind. Cite: `fixture/constants/ConstsConstants.Packed.html#KIND_MASK`
Constant value: `65280`.

### DEPTH_WIDTH
<a id="DEPTH_WIDTH"></a>`public static final int DEPTH_WIDTH`. Bit width of range depth. Cite: `fixture/constants/ConstsConstants.Packed.html#DEPTH_WIDTH`
Constant value: `4`.

### DEPTH_SHIFT
<a id="DEPTH_SHIFT"></a>`public static final int DEPTH_SHIFT`. Low bit shift of range depth. Cite: `fixture/constants/ConstsConstants.Packed.html#DEPTH_SHIFT`
Constant value: `16`.

### DEPTH_MASK
<a id="DEPTH_MASK"></a>`public static final int DEPTH_MASK`. In-place bit mask of range depth. Cite: `fixture/constants/ConstsConstants.Packed.html#DEPTH_MASK`
Constant value: `983040`.

### ALL
<a id="ALL"></a>`public static final int ALL`. Mask of all declared bits and ranges of Packed. Cite: `fixture/constants/ConstsConstants.Packed.html#ALL`
Constant value: `1048325`.

## Methods

### open(int)
<a id="open(int)"></a>`public static boolean open(int flags)`. True when flag open is set in `flags`. Cite: `fixture/constants/ConstsConstants.Packed.html#open(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### external(int)
<a id="external(int)"></a>`public static boolean external(int flags)`. True when flag external is set in `flags`. Cite: `fixture/constants/ConstsConstants.Packed.html#external(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### kind(int)
<a id="kind(int)"></a>`public static byte kind(int flags)`. Range kind (bits 8..15, enum Kind) of `flags`. Cite: `fixture/constants/ConstsConstants.Packed.html#kind(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `byte`: the extracted range value.

### withKind(int, byte)
<a id="withKind(int,byte)"></a>`public static int withKind(int flags, byte value)`. `flags` with range kind set to the low 8 bits of `value`. Cite: `fixture/constants/ConstsConstants.Packed.html#withKind(int,byte)`
Parameters: `flags` `int`: the raw flags carrier.
`value` `byte`: the range value to store.
Returns `int`: `flags` with the updated range.

### depth(int)
<a id="depth(int)"></a>`public static int depth(int flags)`. Range depth (bits 16..19) of `flags`. Cite: `fixture/constants/ConstsConstants.Packed.html#depth(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `int`: the extracted range value.

### withDepth(int, int)
<a id="withDepth(int,int)"></a>`public static int withDepth(int flags, int value)`. `flags` with range depth set to the low 4 bits of `value`. Cite: `fixture/constants/ConstsConstants.Packed.html#withDepth(int,int)`
Parameters: `flags` `int`: the raw flags carrier.
`value` `int`: the range value to store.
Returns `int`: `flags` with the updated range.

### hasUnknown(int)
<a id="hasUnknown(int)"></a>`public static boolean hasUnknown(int flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/ConstsConstants.Packed.html#hasUnknown(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
