---
title: "Persisted.Kind"
kind: "record"
id: "dev.elide.myna.model.Persisted$Kind"
module: "Myna"
---

# ▤ Persisted.Kind

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Kind(String name, String family, List<String> nodes)
```

Inheritance: `Object` > `Record` > `Kind`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `nodes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Kind(String, String, List)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.util.List)"></a>`public Kind(String name, String family, List<String> nodes)`. `Myna · dev.elide.myna.model.Persisted$Kind#<init>(java.lang.String,java.lang.String,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `family · @NullMarked on package dev.elide.myna.model` `nodes · @NullMarked on package dev.elide.myna.model` Creates a new Kind instance. Cite: `dev/elide/myna/model/Persisted.Kind.html#<init>(java.lang.String,java.lang.String,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`nodes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Kind#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Kind.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Kind.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Kind#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Kind.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Kind#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Kind.html#name()`

### family()
<a id="family()"></a>`public String family()`. `Myna · dev.elide.myna.model.Persisted$Kind#family()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Kind.html#family()`

### nodes()
<a id="nodes()"></a>`public List<String> nodes()`. `Myna · dev.elide.myna.model.Persisted$Kind#nodes()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Kind.html#nodes()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
