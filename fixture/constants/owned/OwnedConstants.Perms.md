---
title: "OwnedConstants.Perms"
description: "flags Perms: u32."
kind: "class"
id: "fixture.constants.owned.OwnedConstants$Perms"
module: "Myna"
---

# ◆ OwnedConstants.Perms

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md). Nested in [`OwnedConstants`](OwnedConstants.md).

```java
public static final class OwnedConstants.Perms
```

Inheritance: `Object` > `Perms`

flags Perms: u32.

## Fields

### READ
<a id="READ"></a>`public static final int READ`. Bit mask for flag read (bit 0). Cite: `fixture/constants/owned/OwnedConstants.Perms.html#READ`
Constant value: `1`.

### WRITE
<a id="WRITE"></a>`public static final int WRITE`. Bit mask for flag write (bit 1). Cite: `fixture/constants/owned/OwnedConstants.Perms.html#WRITE`
Constant value: `2`.

### ALL
<a id="ALL"></a>`public static final int ALL`. Mask of all declared bits and ranges of Perms. Cite: `fixture/constants/owned/OwnedConstants.Perms.html#ALL`
Constant value: `3`.

## Methods

### read(int)
<a id="read(int)"></a>`public static boolean read(int flags)`. True when flag read is set in `flags`. Cite: `fixture/constants/owned/OwnedConstants.Perms.html#read(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### write(int)
<a id="write(int)"></a>`public static boolean write(int flags)`. True when flag write is set in `flags`. Cite: `fixture/constants/owned/OwnedConstants.Perms.html#write(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### hasUnknown(int)
<a id="hasUnknown(int)"></a>`public static boolean hasUnknown(int flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/owned/OwnedConstants.Perms.html#hasUnknown(int)`
Parameters: `flags` `int`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
