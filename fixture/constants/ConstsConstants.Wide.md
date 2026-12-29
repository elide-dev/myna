---
title: "ConstsConstants.Wide"
description: "flags Wide: u64."
kind: "class"
id: "fixture.constants.ConstsConstants$Wide"
module: "Myna"
---

# ◆ ConstsConstants.Wide

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.Wide
```

Inheritance: `Object` > `Wide`

flags Wide: u64.

## Fields

### FIRST
<a id="FIRST"></a>`public static final long FIRST`. Bit mask for flag first (bit 0). Cite: `fixture/constants/ConstsConstants.Wide.html#FIRST`
Constant value: `1L`.

### LAST
<a id="LAST"></a>`public static final long LAST`. Bit mask for flag last (bit 63). Cite: `fixture/constants/ConstsConstants.Wide.html#LAST`
Constant value: `-9223372036854775808L`.

### ALL
<a id="ALL"></a>`public static final long ALL`. Mask of all declared bits and ranges of Wide. Cite: `fixture/constants/ConstsConstants.Wide.html#ALL`
Constant value: `-9223372036854775807L`.

## Methods

### first(long)
<a id="first(long)"></a>`public static boolean first(long flags)`. True when flag first is set in `flags`. Cite: `fixture/constants/ConstsConstants.Wide.html#first(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### last(long)
<a id="last(long)"></a>`public static boolean last(long flags)`. True when flag last is set in `flags`. Cite: `fixture/constants/ConstsConstants.Wide.html#last(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### hasUnknown(long)
<a id="hasUnknown(long)"></a>`public static boolean hasUnknown(long flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/constants/ConstsConstants.Wide.html#hasUnknown(long)`
Parameters: `flags` `long`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
