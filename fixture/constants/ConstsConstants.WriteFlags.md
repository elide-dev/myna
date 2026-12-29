---
title: "ConstsConstants.WriteFlags"
description: "flags WriteFlags: u64."
kind: "class"
id: "fixture.constants.ConstsConstants$WriteFlags"
module: "Myna"
---

# ◆ ConstsConstants.WriteFlags

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.WriteFlags
```

Inheritance: `Object` > `WriteFlags`

flags WriteFlags: u64.

## Fields

### VOLATILE_STORE
<a id="VOLATILE_STORE"></a>`public static final long VOLATILE_STORE`. Bit mask for flag volatile_store (bit 0). Cite: `fixture/constants/ConstsConstants.WriteFlags.html#VOLATILE_STORE`
Constant value: `1L`.

### RELEASE
<a id="RELEASE"></a>`public static final long RELEASE`. Bit mask for flag release (bit 1). Cite: `fixture/constants/ConstsConstants.WriteFlags.html#RELEASE`
Constant value: `2L`.

### ALL
<a id="ALL"></a>`public static final long ALL`. Mask of all declared bits and ranges of WriteFlags. Cite: `fixture/constants/ConstsConstants.WriteFlags.html#ALL`
Constant value: `3L`.

## Methods

### volatileStore(long)
<a id="volatileStore(long)"></a>`public static boolean volatileStore(long flags)`. True when flag volatile_store is set in `flags`. Cite: `fixture/constants/ConstsConstants.WriteFlags.html#volatileStore(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### release(long)
<a id="release(long)"></a>`public static boolean release(long flags)`. True when flag release is set in `flags`. Cite: `fixture/constants/ConstsConstants.WriteFlags.html#release(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### hasUnknown(long)
<a id="hasUnknown(long)"></a>`public static boolean hasUnknown(long flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/ConstsConstants.WriteFlags.html#hasUnknown(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
