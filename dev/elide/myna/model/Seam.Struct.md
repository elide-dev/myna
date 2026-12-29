---
title: "Seam.Struct"
kind: "record"
id: "dev.elide.myna.model.Seam$Struct"
module: "Myna"
---

# ▤ Seam.Struct

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Struct(String name, long size, int alignment, List<Seam.Field> fields)
```

Inheritance: `Object` > `Record` > `Struct`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `size` `long`: No description.
- `alignment` `int`: No description.
- `fields` `List<`[`Seam.Field`](Seam.Field.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Struct(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,int,java.util.List)"></a>`public Struct(String name, long size, int alignment, List<Seam.Field> fields)`. `Myna · dev.elide.myna.model.Seam$Struct#<init>(java.lang.String,long,int,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `fields · @NullMarked on package dev.elide.myna.model` Creates a new Struct instance. Cite: `dev/elide/myna/model/Seam.Struct.html#<init>(java.lang.String,long,int,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`fields` `List<Seam.Field>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Struct#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Struct.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Struct.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Struct#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Struct.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Struct#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Struct.html#name()`

### size()
<a id="size()"></a>`public long size()`. Cite: `dev/elide/myna/model/Seam.Struct.html#size()`

### alignment()
<a id="alignment()"></a>`public int alignment()`. Cite: `dev/elide/myna/model/Seam.Struct.html#alignment()`

### fields()
<a id="fields()"></a>`public List<Seam.Field> fields()`. `Myna · dev.elide.myna.model.Seam$Struct#fields()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Field>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Struct.html#fields()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
