---
title: "Seam.TruffleConfig"
description: "Opt-in Truffle cell generation for a module's imports."
kind: "record"
id: "dev.elide.myna.model.Seam$TruffleConfig"
module: "Myna"
---

# ▤ Seam.TruffleConfig

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.TruffleConfig(
        Seam.TruffleBackend backend,
        Seam.TruffleCoercion coercion,
        Seam.TruffleTransitions transitions)
```

Inheritance: `Object` > `Record` > `TruffleConfig`

Opt-in Truffle cell generation for a module's imports.

**Record components**

- `backend` [`Seam.TruffleBackend`](Seam.TruffleBackend.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `coercion` [`Seam.TruffleCoercion`](Seam.TruffleCoercion.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `transitions` [`Seam.TruffleTransitions`](Seam.TruffleTransitions.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### TruffleConfig(Seam.TruffleBackend, Seam.TruffleCoercion, Seam.TruffleTransitions)
<a id="&lt;init&gt;(dev.elide.myna.model.Seam.TruffleBackend,dev.elide.myna.model.Seam.TruffleCoercion,dev.elide.myna.model.Seam.TruffleTransitions)"></a>`public TruffleConfig( Seam.TruffleBackend backend, Seam.TruffleCoercion coercion, Seam.TruffleTransitions transitions)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$TruffleConfig#<init>(dev.elide.myna.model.Seam.TruffleBackend,dev.elide.myna.model.Seam.TruffleCoercion,dev.elide.myna.model.Seam.TruffleTransitions)` `backend · @NullMarked on package dev.elide.myna.model` `coercion · @NullMarked on package dev.elide.myna.model` `transitions · @NullMarked on package dev.elide.myna.model` Creates a new TruffleConfig instance. Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#<init>(dev.elide.myna.model.Seam.TruffleBackend,dev.elide.myna.model.Seam.TruffleCoercion,dev.elide.myna.model.Seam.TruffleTransitions)`
Parameters: `backend` `Seam.TruffleBackend` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`coercion` `Seam.TruffleCoercion` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`transitions` `Seam.TruffleTransitions` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$TruffleConfig#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$TruffleConfig#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### backend()
<a id="backend()"></a>`public Seam.TruffleBackend backend()`. `Myna · dev.elide.myna.model.Seam$TruffleConfig#backend()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.TruffleBackend` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#backend()`

### coercion()
<a id="coercion()"></a>`public Seam.TruffleCoercion coercion()`. `Myna · dev.elide.myna.model.Seam$TruffleConfig#coercion()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.TruffleCoercion` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#coercion()`

### transitions()
<a id="transitions()"></a>`public Seam.TruffleTransitions transitions()`. `Myna · dev.elide.myna.model.Seam$TruffleConfig#transitions()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.TruffleTransitions` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TruffleConfig.html#transitions()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
