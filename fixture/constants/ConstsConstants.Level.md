---
title: "ConstsConstants.Level"
description: "enum Level: u8."
kind: "class"
id: "fixture.constants.ConstsConstants$Level"
module: "Myna"
---

# ◆ ConstsConstants.Level

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.Level
```

Inheritance: `Object` > `Level`

enum Level: u8.

## Fields

### LOW
<a id="LOW"></a>`public static final byte LOW`. Value low of enum Level. Cite: `fixture/constants/ConstsConstants.Level.html#LOW`
Constant value: `(byte)0x00`.

### HIGH
<a id="HIGH"></a>`public static final byte HIGH`. Value high of enum Level. Cite: `fixture/constants/ConstsConstants.Level.html#HIGH`
Constant value: `(byte)0xff`.

### LOW_KEY
<a id="LOW_KEY"></a>`public static final int LOW_KEY`. Switch key for low of enum Level. Cite: `fixture/constants/ConstsConstants.Level.html#LOW_KEY`
Constant value: `0`.

### HIGH_KEY
<a id="HIGH_KEY"></a>`public static final int HIGH_KEY`. Switch key for high of enum Level. Cite: `fixture/constants/ConstsConstants.Level.html#HIGH_KEY`
Constant value: `255`.

## Methods

### name(byte)
<a id="name(byte)"></a>`public static String name(byte value)`. The declared name of `value`, or null for an unlisted value. Cite: `fixture/constants/ConstsConstants.Level.html#name(byte)`
Parameters: `value` `byte`: the raw enum carrier value.
Returns `String`: the declared member name, or `null`.

### key(long)
<a id="key(long)"></a>`public static int key(long value)`. A wider field's raw value as an `int` switch key: the value itself when the carrier u8 holds it, else `Integer.MIN_VALUE`, which no `_KEY` label equals, so upper bits never alias a code: `switch (key(raw)) { case LOW_KEY -> ... }`. Cite: `fixture/constants/ConstsConstants.Level.html#key(long)`
Parameters: `value` `long`: the raw carrier value.
Returns `int`: the `int` switch key, or `Integer.MIN_VALUE`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
