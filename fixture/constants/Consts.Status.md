---
title: "Consts.Status"
description: "enum Status: i32."
kind: "enum class"
id: "fixture.constants.Consts$Status"
module: "Myna"
---

# ≡ Consts.Status

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public enum Consts.Status
```

Inheritance: `Object` > `Enum` > `Status`

enum Status: i32. The raw carrier keeps unlisted values; `of` maps them to null.

## Enum constants

### NULL_RESULT
<a id="NULL_RESULT"></a>`NULL_RESULT`. Enum constant `null_result`. Cite: `fixture/constants/Consts.Status.html#NULL_RESULT`

### OK
<a id="OK"></a>`OK`. Enum constant `ok`. Cite: `fixture/constants/Consts.Status.html#OK`

### INTERNAL_ERROR
<a id="INTERNAL_ERROR"></a>`INTERNAL_ERROR`. Enum constant `internal_error`. Cite: `fixture/constants/Consts.Status.html#INTERNAL_ERROR`

### SYNTAX_ERROR
<a id="SYNTAX_ERROR"></a>`SYNTAX_ERROR`. Enum constant `syntax_error`. Cite: `fixture/constants/Consts.Status.html#SYNTAX_ERROR`

## Fields

### value
<a id="value"></a>`public final int value`. The literal value: a constant enum folds to an immediate, a variable one is one field load. Cite: `fixture/constants/Consts.Status.html#value`

## Methods

### values()
<a id="values()"></a>`public static Consts.Status[] values()`. Returns the enum constants in declaration order. Cite: `fixture/constants/Consts.Status.html#values()`
Returns `Consts.Status[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Consts.Status valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/constants/Consts.Status.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `Consts.Status`: Returns the enum constant with the given name.

### cValue()
<a id="cValue()"></a>`public int cValue()`. SVM's conversion, for consumer-written C-interface signatures. Cite: `fixture/constants/Consts.Status.html#cValue()`
Returns `int`: the raw C enum value.

### lookup(int)
<a id="lookup(int)"></a>`public static Consts.Status lookup(int value)`. Looks up a constant through SVM's C-enum table. Cite: `fixture/constants/Consts.Status.html#lookup(int)`
Parameters: `value` `int`: the raw C enum value.
Returns `Consts.Status`: the matching constant, or `null`.

### of(int)
<a id="of(int)"></a>`public static Consts.Status of(int value)`. A switch: no image-heap table, no virtual call. Cite: `fixture/constants/Consts.Status.html#of(int)`
Null for an unlisted value.
Parameters: `value` `int`: the raw carrier value.
Returns `Consts.Status`: the matching constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
