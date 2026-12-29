---
title: "ConstsConstants.UnaryOp"
description: "enum UnaryOp: u32."
kind: "class"
id: "fixture.constants.ConstsConstants$UnaryOp"
module: "Myna"
---

# ◆ ConstsConstants.UnaryOp

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.UnaryOp
```

Inheritance: `Object` > `UnaryOp`

enum UnaryOp: u32.

## Fields

### NEGATE
<a id="NEGATE"></a>`public static final int NEGATE`. Value negate of enum UnaryOp. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#NEGATE`
Constant value: `0`.

### INVERT
<a id="INVERT"></a>`public static final int INVERT`. Value invert of enum UnaryOp. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#INVERT`
Constant value: `1`.

### NEGATE_KEY
<a id="NEGATE_KEY"></a>`public static final int NEGATE_KEY`. Switch key for negate of enum UnaryOp. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#NEGATE_KEY`
Constant value: `0`.

### INVERT_KEY
<a id="INVERT_KEY"></a>`public static final int INVERT_KEY`. Switch key for invert of enum UnaryOp. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#INVERT_KEY`
Constant value: `1`.

## Methods

### name(int)
<a id="name(int)"></a>`public static String name(int value)`. The declared name of `value`, or null for an unlisted value. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#name(int)`
Parameters: `value` `int`: the raw enum carrier value.
Returns `String`: the declared member name, or `null`.

### key(long)
<a id="key(long)"></a>`public static int key(long value)`. A wider field's raw value as an `int` switch key: the value itself when the carrier u32 holds it, else `Integer.MIN_VALUE`, which no `_KEY` label equals, so upper bits never alias a code: `switch (key(raw)) { case NEGATE_KEY -> ... }`. Cite: `fixture/constants/ConstsConstants.UnaryOp.html#key(long)`
Parameters: `value` `long`: the raw carrier value.
Returns `int`: the `int` switch key, or `Integer.MIN_VALUE`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
