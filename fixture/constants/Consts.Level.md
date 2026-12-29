---
title: "Consts.Level"
description: "enum Level: u8."
kind: "enum class"
id: "fixture.constants.Consts$Level"
module: "Myna"
---

# ≡ Consts.Level

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.Level
```

Inheritance: `Object` > `Enum` > `Level`

enum Level: u8. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### LOW
<a id="LOW"></a>`LOW`. Enum constant `low`. Cite: `fixture/constants/Consts.Level.html#LOW`

### HIGH
<a id="HIGH"></a>`HIGH`. Enum constant `high`. Cite: `fixture/constants/Consts.Level.html#HIGH`

## Fields

### value
<a id="value"></a>`public final byte value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.Level.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.Level[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.Level.html#values()`
Returns `Consts.Level[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.Level valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.Level.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.Level`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public byte cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.Level.html#cValue()`
Returns `byte`: the raw C enum value.

### lookup(byte)
<a id="lookup(byte)"></a>`public static Consts.Level lookup(byte value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.Level.html#lookup(byte)`
Parameters: `value` `byte`: the raw C enum value.
Returns `Consts.Level`: the matching constant, or `null`.

### of(byte)
<a id="of(byte)"></a>`public static Consts.Level of(byte value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.Level.html#of(byte)`
Null for an unlisted value.
Parameters: `value` `byte`: the raw carrier value.
Returns `Consts.Level`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
