---
title: "Seam.FunctionPointer"
description: "A C function pointer whose signature is a declared Signature."
kind: "record"
id: "dev.elide.myna.model.Seam$FunctionPointer"
module: "Myna"
---

# ▤ Seam.FunctionPointer

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.FunctionPointer(String signature) implements Seam.Type
```

Inheritance: `Object` > `Record` > `FunctionPointer`

Implements: [`Seam.Type`](Seam.Type.md)

A C function pointer whose signature is a declared [`Signature`](Seam.Signature.md).

**Record components**

- `signature` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### FunctionPointer(String)
<a id="&lt;init&gt;(java.lang.String)"></a>`public FunctionPointer(String signature)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$FunctionPointer#<init>(java.lang.String)` `signature · @NullMarked on package dev.elide.myna.model` Creates a new FunctionPointer instance. Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#<init>(java.lang.String)`
Parameters: `signature` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### text()
<a id="text()"></a>`public String text()`. `Myna · dev.elide.myna.model.Seam$FunctionPointer#text()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#text()`
Overrides `text()`.

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$FunctionPointer#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$FunctionPointer#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### signature()
<a id="signature()"></a>`public String signature()`. `Myna · dev.elide.myna.model.Seam$FunctionPointer#signature()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.FunctionPointer.html#signature()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
