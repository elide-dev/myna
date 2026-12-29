---
title: "ConstsConstants.Octet"
description: "flags Octet: u8."
kind: "class"
id: "fixture.constants.ConstsConstants$Octet"
module: "Myna"
---

# ◆ ConstsConstants.Octet

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.Octet
```

Inheritance: `Object` > `Octet`

flags Octet: u8.

## Fields

### CODE_WIDTH
<a id="CODE_WIDTH"></a>`public static final byte CODE_WIDTH`. Bit width of range code. Cite: `fixture/constants/ConstsConstants.Octet.html#CODE_WIDTH`
Constant value: `(byte)0x08`.

### CODE_SHIFT
<a id="CODE_SHIFT"></a>`public static final byte CODE_SHIFT`. Low bit shift of range code. Cite: `fixture/constants/ConstsConstants.Octet.html#CODE_SHIFT`
Constant value: `(byte)0x00`.

### CODE_MASK
<a id="CODE_MASK"></a>`public static final byte CODE_MASK`. In-place bit mask of range code. Cite: `fixture/constants/ConstsConstants.Octet.html#CODE_MASK`
Constant value: `(byte)0xff`.

### ALL
<a id="ALL"></a>`public static final byte ALL`. Mask of all declared bits and ranges of Octet. Cite: `fixture/constants/ConstsConstants.Octet.html#ALL`
Constant value: `(byte)0xff`.

## Methods

### code(byte)
<a id="code(byte)"></a>`public static byte code(byte flags)`. Range code (bits 0..7) of `flags`. Cite: `fixture/constants/ConstsConstants.Octet.html#code(byte)`
Parameters: `flags` `byte`: the raw flags carrier.
Returns `byte`: the extracted range value.

### withCode(byte, byte)
<a id="withCode(byte,byte)"></a>`public static byte withCode(byte flags, byte value)`. `flags` with range code set to the low 8 bits of `value`. Cite: `fixture/constants/ConstsConstants.Octet.html#withCode(byte,byte)`
Parameters: `flags` `byte`: the raw flags carrier.
`value` `byte`: the range value to store.
Returns `byte`: `flags` with the updated range.

### hasUnknown(byte)
<a id="hasUnknown(byte)"></a>`public static boolean hasUnknown(byte flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/ConstsConstants.Octet.html#hasUnknown(byte)`
Parameters: `flags` `byte`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
