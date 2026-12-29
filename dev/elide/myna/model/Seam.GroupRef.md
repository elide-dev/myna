---
title: "Seam.GroupRef"
description: "A reference from a field, parameter or return to a declared enum or flag set."
kind: "record"
id: "dev.elide.myna.model.Seam$GroupRef"
module: "Myna"
---

# ▤ Seam.GroupRef

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.GroupRef(Seam.GroupKind kind, String name)
```

Inheritance: `Object` > `Record` > `GroupRef`

A reference from a field, parameter or return to a declared enum or flag set.

**Record components**

- `kind` [`Seam.GroupKind`](Seam.GroupKind.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### GroupRef(Seam.GroupKind, String)
<a id="&lt;init&gt;(dev.elide.myna.model.Seam.GroupKind,java.lang.String)"></a>`public GroupRef(Seam.GroupKind kind, String name)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$GroupRef#<init>(dev.elide.myna.model.Seam.GroupKind,java.lang.String)` `kind · @NullMarked on package dev.elide.myna.model` `name · @NullMarked on package dev.elide.myna.model` Creates a new GroupRef instance. Cite: `dev/elide/myna/model/Seam.GroupRef.html#<init>(dev.elide.myna.model.Seam.GroupKind,java.lang.String)`
Parameters: `kind` `Seam.GroupKind` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$GroupRef#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.GroupRef.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.GroupRef.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$GroupRef#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.GroupRef.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### kind()
<a id="kind()"></a>`public Seam.GroupKind kind()`. `Myna · dev.elide.myna.model.Seam$GroupRef#kind()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.GroupKind` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.GroupRef.html#kind()`

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$GroupRef#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.GroupRef.html#name()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
