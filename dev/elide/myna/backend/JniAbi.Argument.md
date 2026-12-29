---
title: "JniAbi.Argument"
kind: "record"
id: "dev.elide.myna.backend.JniAbi$Argument"
module: "Myna"
---

# ▤ JniAbi.Argument

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`JniAbi`](JniAbi.md).

```java
public record JniAbi.Argument(String name, JniAbi.Carrier carrier)
```

Inheritance: `Object` > `Record` > `Argument`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `carrier` [`JniAbi.Carrier`](JniAbi.Carrier.md) (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.

## Constructors

### Argument(String, JniAbi.Carrier)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.backend.JniAbi.Carrier)"></a>`public Argument(String name, JniAbi.Carrier carrier)`. Declared by the compiler. `Myna · dev.elide.myna.backend.JniAbi$Argument#<init>(java.lang.String,dev.elide.myna.backend.JniAbi.Carrier)` `name · @NullMarked on package dev.elide.myna.backend` `carrier · @NullMarked on package dev.elide.myna.backend` Creates a new Argument instance. Cite: `dev/elide/myna/backend/JniAbi.Argument.html#<init>(java.lang.String,dev.elide.myna.backend.JniAbi.Carrier)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`carrier` `JniAbi.Carrier` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.backend.JniAbi$Argument#toString()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/backend/JniAbi.Argument.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/backend/JniAbi.Argument.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.backend.JniAbi$Argument#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/backend/JniAbi.Argument.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.backend.JniAbi$Argument#name()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Argument.html#name()`

### carrier()
<a id="carrier()"></a>`public JniAbi.Carrier carrier()`. `Myna · dev.elide.myna.backend.JniAbi$Argument#carrier()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `JniAbi.Carrier` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Argument.html#carrier()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
