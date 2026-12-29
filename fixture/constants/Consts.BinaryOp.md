---
title: "Consts.BinaryOp"
description: "enum BinaryOp: u64."
kind: "enum class"
id: "fixture.constants.Consts$BinaryOp"
module: "Myna"
---

# ≡ Consts.BinaryOp

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.BinaryOp
```

Inheritance: `Object` > `Enum` > `BinaryOp`

enum BinaryOp: u64. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### ADD
<a id="ADD"></a>`ADD`. Enum constant `add`. Cite: `fixture/constants/Consts.BinaryOp.html#ADD`

### SUB
<a id="SUB"></a>`SUB`. Enum constant `sub`. Cite: `fixture/constants/Consts.BinaryOp.html#SUB`

## Fields

### value
<a id="value"></a>`public final long value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.BinaryOp.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.BinaryOp[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.BinaryOp.html#values()`
Returns `Consts.BinaryOp[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.BinaryOp valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.BinaryOp.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.BinaryOp`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public long cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.BinaryOp.html#cValue()`
Returns `long`: the raw C enum value.

### lookup(long)
<a id="lookup(long)"></a>`public static Consts.BinaryOp lookup(long value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.BinaryOp.html#lookup(long)`
Parameters: `value` `long`: the raw C enum value.
Returns `Consts.BinaryOp`: the matching constant, or `null`.

### of(long)
<a id="of(long)"></a>`public static Consts.BinaryOp of(long value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.BinaryOp.html#of(long)`
Null for an unlisted value.
Parameters: `value` `long`: the raw carrier value.
Returns `Consts.BinaryOp`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
