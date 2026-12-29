---
title: "Persisted.Family"
kind: "record"
id: "dev.elide.myna.model.Persisted$Family"
module: "Myna"
---

# ▤ Persisted.Family

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Family(String name)
```

Inheritance: `Object` > `Record` > `Family`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Family(String)
<a id="&lt;init&gt;(java.lang.String)"></a>`public Family(String name)`. Declared by the compiler. `Myna · dev.elide.myna.model.Persisted$Family#<init>(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` Creates a new Family instance. Cite: `dev/elide/myna/model/Persisted.Family.html#<init>(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Family#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Family.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Family.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Family#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Family.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Family#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Family.html#name()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
