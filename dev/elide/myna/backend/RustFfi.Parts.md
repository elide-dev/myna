---
title: "RustFfi.Parts"
description: "seam.rs in two parts."
kind: "record"
id: "dev.elide.myna.backend.RustFfi$Parts"
module: "Myna"
---

# ▤ RustFfi.Parts

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`RustFfi`](RustFfi.md).

```java
public record RustFfi.Parts(String records, String checks)
```

Inheritance: `Object` > `Record` > `Parts`

`seam.rs` in two parts. `records` holds every type, constant, declaration and wrapper; `checks` holds only the implementer macros (`assert_implementations!`, `native_image_shims!`, `define_implementations!`), empty for a module without imports. The macros name the records through a path argument, so they can run in a crate other than the one that defines the records.

**Record components**

- `records` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `checks` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.

## Constructors

### Parts(String, String)
<a id="&lt;init&gt;(java.lang.String,java.lang.String)"></a>`public Parts(String records, String checks)`. Declared by the compiler. `Myna · dev.elide.myna.backend.RustFfi$Parts#<init>(java.lang.String,java.lang.String)` `records · @NullMarked on package dev.elide.myna.backend` `checks · @NullMarked on package dev.elide.myna.backend` Creates a new Parts instance. Cite: `dev/elide/myna/backend/RustFfi.Parts.html#<init>(java.lang.String,java.lang.String)`
Parameters: `records` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`checks` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Methods

### files()
<a id="files()"></a>`public Map<String, String> files()`. `Myna · dev.elide.myna.backend.RustFfi$Parts#files()` `Returns · @NullMarked on package dev.elide.myna.backend` `seam_types.rs` and `seam_impl.rs`, or nothing for a module without imports. Cite: `dev/elide/myna/backend/RustFfi.Parts.html#files()`
Returns `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.backend.RustFfi$Parts#toString()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/backend/RustFfi.Parts.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/backend/RustFfi.Parts.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.backend.RustFfi$Parts#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/backend/RustFfi.Parts.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### records()
<a id="records()"></a>`public String records()`. `Myna · dev.elide.myna.backend.RustFfi$Parts#records()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustFfi.Parts.html#records()`

### checks()
<a id="checks()"></a>`public String checks()`. `Myna · dev.elide.myna.backend.RustFfi$Parts#checks()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustFfi.Parts.html#checks()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
