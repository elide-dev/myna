---
title: "Seam.Fact"
kind: "record"
id: "dev.elide.myna.model.Seam$Fact"
module: "Myna"
---

# ▤ Seam.Fact

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Fact(String value, Seam.Provenance provenance, String explanation)
```

Inheritance: `Object` > `Record` > `Fact`

**Record components**

- `value` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `provenance` [`Seam.Provenance`](Seam.Provenance.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `explanation` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Fact(String, Seam.Provenance, String)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Provenance,java.lang.String)"></a>`public Fact(String value, Seam.Provenance provenance, String explanation)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$Fact#<init>(java.lang.String,dev.elide.myna.model.Seam.Provenance,java.lang.String)` `value · @NullMarked on package dev.elide.myna.model` `provenance · @NullMarked on package dev.elide.myna.model` `explanation · @NullMarked on package dev.elide.myna.model` Creates a new Fact instance. Cite: `dev/elide/myna/model/Seam.Fact.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Provenance,java.lang.String)`
Parameters: `value` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`provenance` `Seam.Provenance` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`explanation` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### approved()
<a id="approved()"></a>`public boolean approved()`. Cite: `dev/elide/myna/model/Seam.Fact.html#approved()`

### enabled()
<a id="enabled()"></a>`public boolean enabled()`. Cite: `dev/elide/myna/model/Seam.Fact.html#enabled()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Fact#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Fact.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Fact.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Fact#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Fact.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### value()
<a id="value()"></a>`public String value()`. `Myna · dev.elide.myna.model.Seam$Fact#value()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Fact.html#value()`

### provenance()
<a id="provenance()"></a>`public Seam.Provenance provenance()`. `Myna · dev.elide.myna.model.Seam$Fact#provenance()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Provenance` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Fact.html#provenance()`

### explanation()
<a id="explanation()"></a>`public String explanation()`. `Myna · dev.elide.myna.model.Seam$Fact#explanation()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Fact.html#explanation()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
