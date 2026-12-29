---
title: "Seam.FieldCase"
description: "when TAG=VALUE enum=E: while field tagField holds value, read as E."
kind: "record"
id: "dev.elide.myna.model.Seam$FieldCase"
module: "Myna"
---

# ▤ Seam.FieldCase

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.FieldCase(String tagField, String value, Seam.GroupRef group)
```

Inheritance: `Object` > `Record` > `FieldCase`

`when TAG=VALUE enum=E`: while field `tagField` holds `value`, read as E.

**Record components**

- `tagField` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `value` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `group` [`Seam.GroupRef`](Seam.GroupRef.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### FieldCase(String, String, Seam.GroupRef)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)"></a>`public FieldCase(String tagField, String value, Seam.GroupRef group)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$FieldCase#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)` `tagField · @NullMarked on package dev.elide.myna.model` `value · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` Creates a new FieldCase instance. Cite: `dev/elide/myna/model/Seam.FieldCase.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)`
Parameters: `tagField` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`value` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `Seam.GroupRef` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$FieldCase#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.FieldCase.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.FieldCase.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$FieldCase#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.FieldCase.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### tagField()
<a id="tagField()"></a>`public String tagField()`. `Myna · dev.elide.myna.model.Seam$FieldCase#tagField()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FieldCase.html#tagField()`

### value()
<a id="value()"></a>`public String value()`. `Myna · dev.elide.myna.model.Seam$FieldCase#value()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FieldCase.html#value()`

### group()
<a id="group()"></a>`public Seam.GroupRef group()`. `Myna · dev.elide.myna.model.Seam$FieldCase#group()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.GroupRef` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FieldCase.html#group()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
