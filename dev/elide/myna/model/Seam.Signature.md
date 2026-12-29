---
title: "Seam.Signature"
description: "A callback signature, referenced as fn\u003cname\u003e."
kind: "record"
id: "dev.elide.myna.model.Seam$Signature"
module: "Myna"
---

# ▤ Seam.Signature

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Signature(
        String name,
        Seam.Type returns,
        List<Seam.Parameter> parameters,
        @Nullable String javaType,
        @Nullable String ffmTarget,
        @Nullable String ffmSentinel,
        Seam.@Nullable GroupRef returnsGroup,
        boolean truffleUpcall)
```

Inheritance: `Object` > `Record` > `Signature`

A callback signature, referenced as `fn<name>`.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `returns` [`Seam.Type`](Seam.Type.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `parameters` `List<`[`Seam.Parameter`](Seam.Parameter.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `javaType` `@Nullable String` (nullable): No description.
- `ffmTarget` `@Nullable String` (nullable): No description.
- `ffmSentinel` `@Nullable String` (nullable): No description.
- `returnsGroup` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.
- `truffleUpcall` `boolean`: No description.

## Constructors

### Signature(String, Seam.Type, List)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List)"></a>`public Signature(String name, Seam.Type returns, List<Seam.Parameter> parameters)`. `Myna · dev.elide.myna.model.Seam$Signature#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List)`
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Signature(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String)"></a>`public Signature( String name, Seam.Type returns, List<Seam.Parameter> parameters, @Nullable String javaType)`. `Myna · dev.elide.myna.model.Seam$Signature#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String)`
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Signature(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String)"></a>`public Signature( String name, Seam.Type returns, List<Seam.Parameter> parameters, @Nullable String javaType, @Nullable String ffmTarget, @Nullable String ffmSentinel)`. `Myna · dev.elide.myna.model.Seam$Signature#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String)`
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Signature(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)"></a>`public Signature( String name, Seam.Type returns, List<Seam.Parameter> parameters, @Nullable String javaType, @Nullable String ffmTarget, @Nullable String ffmSentinel, Seam.@Nullable GroupRef returnsGroup)`. `Myna · dev.elide.myna.model.Seam$Signature#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef)`
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Signature(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef,boolean)"></a>`public Signature( String name, Seam.Type returns, List<Seam.Parameter> parameters, @Nullable String javaType, @Nullable String ffmTarget, @Nullable String ffmSentinel, Seam.@Nullable GroupRef returnsGroup, boolean truffleUpcall)`. `Myna · dev.elide.myna.model.Seam$Signature#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef,boolean)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` Creates a new Signature instance. Cite: `dev/elide/myna/model/Seam.Signature.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,java.util.List,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.GroupRef,boolean)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Signature#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Signature.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Signature.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Signature#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Signature.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Signature#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#name()`

### returns()
<a id="returns()"></a>`public Seam.Type returns()`. `Myna · dev.elide.myna.model.Seam$Signature#returns()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#returns()`

### parameters()
<a id="parameters()"></a>`public List<Seam.Parameter> parameters()`. `Myna · dev.elide.myna.model.Seam$Signature#parameters()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Signature.html#parameters()`

### javaType()
<a id="javaType()"></a>`public @Nullable String javaType()`. `Myna · dev.elide.myna.model.Seam$Signature#javaType()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Signature.html#javaType()`

### ffmTarget()
<a id="ffmTarget()"></a>`public @Nullable String ffmTarget()`. `Myna · dev.elide.myna.model.Seam$Signature#ffmTarget()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Signature.html#ffmTarget()`

### ffmSentinel()
<a id="ffmSentinel()"></a>`public @Nullable String ffmSentinel()`. `Myna · dev.elide.myna.model.Seam$Signature#ffmSentinel()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Signature.html#ffmSentinel()`

### returnsGroup()
<a id="returnsGroup()"></a>`public Seam.@Nullable GroupRef returnsGroup()`. `Myna · dev.elide.myna.model.Seam$Signature#returnsGroup()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Signature.html#returnsGroup()`

### truffleUpcall()
<a id="truffleUpcall()"></a>`public boolean truffleUpcall()`. Cite: `dev/elide/myna/model/Seam.Signature.html#truffleUpcall()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
