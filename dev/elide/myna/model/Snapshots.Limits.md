---
title: "Snapshots.Limits"
description: "Required snapshot resource limits."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Limits"
module: "Myna"
---

# ▤ Snapshots.Limits

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Limits(long maxBytes, long maxRows, long maxStrings)
```

Inheritance: `Object` > `Record` > `Limits`

Required snapshot resource limits.

**Record components**

- `maxBytes` `long`: No description.
- `maxRows` `long`: No description.
- `maxStrings` `long`: No description.

## Constructors

### Limits(long, long, long)
<a id="&lt;init&gt;(long,long,long)"></a>`public Limits(long maxBytes, long maxRows, long maxStrings)`. Declared by the compiler. Creates a new Limits instance. Cite: `dev/elide/myna/model/Snapshots.Limits.html#<init>(long,long,long)`

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Limits#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Limits.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Snapshots.Limits.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Snapshots$Limits#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Snapshots.Limits.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### maxBytes()
<a id="maxBytes()"></a>`public long maxBytes()`. Cite: `dev/elide/myna/model/Snapshots.Limits.html#maxBytes()`

### maxRows()
<a id="maxRows()"></a>`public long maxRows()`. Cite: `dev/elide/myna/model/Snapshots.Limits.html#maxRows()`

### maxStrings()
<a id="maxStrings()"></a>`public long maxStrings()`. Cite: `dev/elide/myna/model/Snapshots.Limits.html#maxStrings()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
