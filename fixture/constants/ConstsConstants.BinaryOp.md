---
title: "ConstsConstants.BinaryOp"
description: "enum BinaryOp: u64."
kind: "class"
id: "fixture.constants.ConstsConstants$BinaryOp"
module: "Myna"
---

# ◆ ConstsConstants.BinaryOp

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md). Nested in [`ConstsConstants`](ConstsConstants.md).

```java
public static final class ConstsConstants.BinaryOp
```

Inheritance: `Object` > `BinaryOp`

enum BinaryOp: u64.

## Fields

### ADD
<a id="ADD"></a>`public static final long ADD`. Value add of enum BinaryOp. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#ADD`
Constant value: `0L`.

### SUB
<a id="SUB"></a>`public static final long SUB`. Value sub of enum BinaryOp. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#SUB`
Constant value: `1L`.

### ADD_KEY
<a id="ADD_KEY"></a>`public static final int ADD_KEY`. Switch key for add of enum BinaryOp. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#ADD_KEY`
Constant value: `0`.

### SUB_KEY
<a id="SUB_KEY"></a>`public static final int SUB_KEY`. Switch key for sub of enum BinaryOp. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#SUB_KEY`
Constant value: `1`.

## Methods

### name(long)
<a id="name(long)"></a>`public static String name(long value)`. The declared name of `value`, or null for an unlisted value. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#name(long)`
Parameters: `value` `long`: the raw enum carrier value.
Returns `String`: the declared member name, or `null`.

### key(long)
<a id="key(long)"></a>`public static int key(long value)`. `value` as an `int` switch key: the value itself when an `int` holds it, else `Integer.MIN_VALUE`, which no `_KEY` label equals. Cite: `fixture/constants/ConstsConstants.BinaryOp.html#key(long)`
Java cannot switch on a `long`: `switch (key(raw)) { case ADD_KEY -> ... }`.
Parameters: `value` `long`: the raw carrier value.
Returns `int`: the `int` switch key, or `Integer.MIN_VALUE`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
