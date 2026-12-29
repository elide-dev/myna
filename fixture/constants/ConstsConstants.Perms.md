---
title: "ConstsConstants.Perms"
description: "flags Perms: u32."
kind: "class"
id: "fixture.constants.ConstsConstants$Perms"
module: "Myna"
---

# ◆ ConstsConstants.Perms

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.Perms
```

Inheritance: `Object` > `Perms`

flags Perms: u32.

## Fields

### READ
<a id="READ"></a>`public static final int READ`. Bit mask for flag read (bit 0). Cite: `fixture/constants/ConstsConstants.Perms.html#READ`
Constant value: `1`.

### WRITE
<a id="WRITE"></a>`public static final int WRITE`. Bit mask for flag write (bit 1). Cite: `fixture/constants/ConstsConstants.Perms.html#WRITE`
Constant value: `2`.

### STICKY
<a id="STICKY"></a>`public static final int STICKY`. Bit mask for flag sticky (bit 31). Cite: `fixture/constants/ConstsConstants.Perms.html#STICKY`
Constant value: `-2147483648`.

### ALL
<a id="ALL"></a>`public static final int ALL`. Mask of all declared bits and ranges of Perms. Cite: `fixture/constants/ConstsConstants.Perms.html#ALL`
Constant value: `-2147483645`.

## Methods

### read(int)
<a id="read(int)"></a>`public static boolean read(int flags)`. True when flag read is set in `flags`. Cite: `fixture/constants/ConstsConstants.Perms.html#read(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### write(int)
<a id="write(int)"></a>`public static boolean write(int flags)`. True when flag write is set in `flags`. Cite: `fixture/constants/ConstsConstants.Perms.html#write(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### sticky(int)
<a id="sticky(int)"></a>`public static boolean sticky(int flags)`. True when flag sticky is set in `flags`. Cite: `fixture/constants/ConstsConstants.Perms.html#sticky(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### hasUnknown(int)
<a id="hasUnknown(int)"></a>`public static boolean hasUnknown(int flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/ConstsConstants.Perms.html#hasUnknown(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
