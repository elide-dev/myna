---
title: "Seam.NativeConfig"
description: "Optional Native Image build integration, without dependencies on hosted SDK classes."
kind: "record"
id: "dev.elide.myna.model.Seam$NativeConfig"
module: "Myna"
---

# ▤ Seam.NativeConfig

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.NativeConfig(
        @Nullable String cContext,
        @Nullable String cLibrary,
        boolean requireStatic,
        Seam.NativeStackValues stackValues)
```

Inheritance: `Object` > `Record` > `NativeConfig`

Optional Native Image build integration, without dependencies on hosted SDK classes. `
stackValues` selects the stack allocation of the ownership wrappers.

**Record components**

- `cContext` `@Nullable String` (nullable): No description.
- `cLibrary` `@Nullable String` (nullable): No description.
- `requireStatic` `boolean`: No description.
- `stackValues` [`Seam.NativeStackValues`](Seam.NativeStackValues.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### NativeConfig(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean,dev.elide.myna.model.Seam.NativeStackValues)"></a>`public NativeConfig( @Nullable String cContext, @Nullable String cLibrary, boolean requireStatic, Seam.NativeStackValues stackValues)`. `Myna · dev.elide.myna.model.Seam$NativeConfig#<init>(java.lang.String,java.lang.String,boolean,dev.elide.myna.model.Seam.NativeStackValues)` `@Nullable · org.jspecify.annotations.Nullable` `stackValues · @NullMarked on package dev.elide.myna.model` Creates a new NativeConfig instance. Cite: `dev/elide/myna/model/Seam.NativeConfig.html#<init>(java.lang.String,java.lang.String,boolean,dev.elide.myna.model.Seam.NativeStackValues)`
Parameters: `stackValues` `Seam.NativeStackValues` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$NativeConfig#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.NativeConfig.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.NativeConfig.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$NativeConfig#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.NativeConfig.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### cContext()
<a id="cContext()"></a>`public @Nullable String cContext()`. `Myna · dev.elide.myna.model.Seam$NativeConfig#cContext()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.NativeConfig.html#cContext()`

### cLibrary()
<a id="cLibrary()"></a>`public @Nullable String cLibrary()`. `Myna · dev.elide.myna.model.Seam$NativeConfig#cLibrary()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.NativeConfig.html#cLibrary()`

### requireStatic()
<a id="requireStatic()"></a>`public boolean requireStatic()`. Cite: `dev/elide/myna/model/Seam.NativeConfig.html#requireStatic()`

### stackValues()
<a id="stackValues()"></a>`public Seam.NativeStackValues stackValues()`. `Myna · dev.elide.myna.model.Seam$NativeConfig#stackValues()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.NativeStackValues` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.NativeConfig.html#stackValues()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
