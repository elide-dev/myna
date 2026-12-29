---
title: "MynaNativeConstants.StyleFlags"
description: "flags StyleFlags: u32."
kind: "class"
id: "fixture.formats.MynaNativeConstants$StyleFlags"
module: "Myna"
---

# ◆ MynaNativeConstants.StyleFlags

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.formats`](index.md). Nested in [`MynaNativeConstants`](MynaNativeConstants.md).

```java
public static final class MynaNativeConstants.StyleFlags
```

Inheritance: `Object` > `StyleFlags`

flags StyleFlags: u32.

## Fields

### BOLD
<a id="BOLD"></a>`public static final int BOLD`. Bit mask for flag bold (bit 0). Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#BOLD`
Constant value: `1`.

### ITALIC
<a id="ITALIC"></a>`public static final int ITALIC`. Bit mask for flag italic (bit 1). Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#ITALIC`
Constant value: `2`.

### WEIGHT_WIDTH
<a id="WEIGHT_WIDTH"></a>`public static final int WEIGHT_WIDTH`. Bit width of range weight. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#WEIGHT_WIDTH`
Constant value: `4`.

### WEIGHT_SHIFT
<a id="WEIGHT_SHIFT"></a>`public static final int WEIGHT_SHIFT`. Low bit shift of range weight. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#WEIGHT_SHIFT`
Constant value: `4`.

### WEIGHT_MASK
<a id="WEIGHT_MASK"></a>`public static final int WEIGHT_MASK`. In-place bit mask of range weight. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#WEIGHT_MASK`
Constant value: `240`.

### ALL
<a id="ALL"></a>`public static final int ALL`. Mask of all declared bits and ranges of StyleFlags. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#ALL`
Constant value: `243`.

## Methods

### bold(int)
<a id="bold(int)"></a>`public static boolean bold(int flags)`. True when flag bold is set in `flags`. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#bold(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### italic(int)
<a id="italic(int)"></a>`public static boolean italic(int flags)`. True when flag italic is set in `flags`. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#italic(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### weight(int)
<a id="weight(int)"></a>`public static int weight(int flags)`. Range weight (bits 4..7) of `flags`. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#weight(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `int`: the extracted range value.

### withWeight(int, int)
<a id="withWeight(int,int)"></a>`public static int withWeight(int flags, int value)`. `flags` with range weight set to the low 4 bits of `value`. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#withWeight(int,int)`
Parameters: `flags` `int`: the raw flags carrier.
`value` `int`: the range value to store.
Returns `int`: `flags` with the updated range.

### hasUnknown(int)
<a id="hasUnknown(int)"></a>`public static boolean hasUnknown(int flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/formats/MynaNativeConstants.StyleFlags.html#hasUnknown(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
