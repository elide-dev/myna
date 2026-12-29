---
title: "Consts.Kind"
description: "enum Kind: u8."
kind: "enum class"
id: "fixture.constants.Consts$Kind"
module: "Myna"
---

# ≡ Consts.Kind

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.Kind
```

Inheritance: `Object` > `Enum` > `Kind`

enum Kind: u8. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### PLAIN
<a id="PLAIN"></a>`PLAIN`. Enum constant `plain`. Cite: `fixture/constants/Consts.Kind.html#PLAIN`

### BOXED
<a id="BOXED"></a>`BOXED`. Enum constant `boxed`. Cite: `fixture/constants/Consts.Kind.html#BOXED`

### LAST
<a id="LAST"></a>`LAST`. Enum constant `last`. Cite: `fixture/constants/Consts.Kind.html#LAST`

## Fields

### value
<a id="value"></a>`public final byte value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.Kind.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.Kind[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.Kind.html#values()`
Returns `Consts.Kind[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.Kind valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.Kind.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.Kind`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public byte cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.Kind.html#cValue()`
Returns `byte`: the raw C enum value.

### lookup(byte)
<a id="lookup(byte)"></a>`public static Consts.Kind lookup(byte value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.Kind.html#lookup(byte)`
Parameters: `value` `byte`: the raw C enum value.
Returns `Consts.Kind`: the matching constant, or `null`.

### of(byte)
<a id="of(byte)"></a>`public static Consts.Kind of(byte value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.Kind.html#of(byte)`
Null for an unlisted value.
Parameters: `value` `byte`: the raw carrier value.
Returns `Consts.Kind`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
