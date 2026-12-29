---
title: "Consts.NodeTag"
description: "enum NodeTag: u32."
kind: "enum class"
id: "fixture.constants.Consts$NodeTag"
module: "Myna"
---

# ≡ Consts.NodeTag

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.NodeTag
```

Inheritance: `Object` > `Enum` > `NodeTag`

enum NodeTag: u32. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### READ
<a id="READ"></a>`READ`. Enum constant `read`. Cite: `fixture/constants/Consts.NodeTag.html#READ`

### BINARY
<a id="BINARY"></a>`BINARY`. Enum constant `binary`. Cite: `fixture/constants/Consts.NodeTag.html#BINARY`

### UNARY
<a id="UNARY"></a>`UNARY`. Enum constant `unary`. Cite: `fixture/constants/Consts.NodeTag.html#UNARY`

### WRITE
<a id="WRITE"></a>`WRITE`. Enum constant `write`. Cite: `fixture/constants/Consts.NodeTag.html#WRITE`

## Fields

### value
<a id="value"></a>`public final int value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.NodeTag.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.NodeTag[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.NodeTag.html#values()`
Returns `Consts.NodeTag[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.NodeTag valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.NodeTag.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.NodeTag`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public int cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.NodeTag.html#cValue()`
Returns `int`: the raw C enum value.

### lookup(int)
<a id="lookup(int)"></a>`public static Consts.NodeTag lookup(int value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.NodeTag.html#lookup(int)`
Parameters: `value` `int`: the raw C enum value.
Returns `Consts.NodeTag`: the matching constant, or `null`.

### of(int)
<a id="of(int)"></a>`public static Consts.NodeTag of(int value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.NodeTag.html#of(int)`
Null for an unlisted value.
Parameters: `value` `int`: the raw carrier value.
Returns `Consts.NodeTag`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
