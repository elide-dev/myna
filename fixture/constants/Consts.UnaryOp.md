---
title: "Consts.UnaryOp"
description: "enum UnaryOp: u32."
kind: "enum class"
id: "fixture.constants.Consts$UnaryOp"
module: "Myna"
---

# ≡ Consts.UnaryOp

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.UnaryOp
```

Inheritance: `Object` > `Enum` > `UnaryOp`

enum UnaryOp: u32. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### NEGATE
<a id="NEGATE"></a>`NEGATE`. Enum constant `negate`. Cite: `fixture/constants/Consts.UnaryOp.html#NEGATE`

### INVERT
<a id="INVERT"></a>`INVERT`. Enum constant `invert`. Cite: `fixture/constants/Consts.UnaryOp.html#INVERT`

## Fields

### value
<a id="value"></a>`public final int value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.UnaryOp.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.UnaryOp[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.UnaryOp.html#values()`
Returns `Consts.UnaryOp[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.UnaryOp valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.UnaryOp.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.UnaryOp`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public int cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.UnaryOp.html#cValue()`
Returns `int`: the raw C enum value.

### lookup(int)
<a id="lookup(int)"></a>`public static Consts.UnaryOp lookup(int value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.UnaryOp.html#lookup(int)`
Parameters: `value` `int`: the raw C enum value.
Returns `Consts.UnaryOp`: the matching constant, or `null`.

### of(int)
<a id="of(int)"></a>`public static Consts.UnaryOp of(int value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.UnaryOp.html#of(int)`
Null for an unlisted value.
Parameters: `value` `int`: the raw carrier value.
Returns `Consts.UnaryOp`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
