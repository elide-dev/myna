---
title: "Owned.Status"
description: "enum Status: i32."
kind: "enum class"
id: "fixture.constants.owned.Owned$Status"
module: "Myna"
---

# ≡ Owned.Status

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Enum class in [`fixture.constants.owned`](index.md). Nested in [`Owned`](Owned.md).

```java
public enum Owned.Status
```

Inheritance: `Object` > `Enum` > `Status`

enum Status: i32. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### BAD
<a id="BAD"></a>`BAD`. Enum constant `bad`. Cite: `fixture/constants/owned/Owned.Status.html#BAD`

### OK
<a id="OK"></a>`OK`. Enum constant `ok`. Cite: `fixture/constants/owned/Owned.Status.html#OK`

## Fields

### value
<a id="value"></a>`public final int value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/owned/Owned.Status.html#value`

## Methods

### values()
<a id="values()"></a>`public static Owned.Status[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/owned/Owned.Status.html#values()`
Returns `Owned.Status[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Owned.Status valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/owned/Owned.Status.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Owned.Status`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public int cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/owned/Owned.Status.html#cValue()`
Returns `int`: the raw C enum value.

### lookup(int)
<a id="lookup(int)"></a>`public static Owned.Status lookup(int value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/owned/Owned.Status.html#lookup(int)`
Parameters: `value` `int`: the raw C enum value.
Returns `Owned.Status`: the matching constant, or `null`.

### of(int)
<a id="of(int)"></a>`public static Owned.Status of(int value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/owned/Owned.Status.html#of(int)`
Null for an unlisted value.
Parameters: `value` `int`: the raw carrier value.
Returns `Owned.Status`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
