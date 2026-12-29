---
title: "Seam.Parameter"
kind: "record"
id: "dev.elide.myna.model.Seam$Parameter"
module: "Myna"
---

# ▤ Seam.Parameter

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Parameter(
        String name,
        Seam.Type type,
        boolean nullable,
        Seam.Ownership ownership,
        Seam.Access access,
        SortedMap<String, Seam.Fact> facts,
        Seam.@Nullable GroupRef group)
```

Inheritance: `Object` > `Record` > `Parameter`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `type` [`Seam.Type`](Seam.Type.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `nullable` `boolean`: No description.
- `ownership` [`Seam.Ownership`](Seam.Ownership.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `access` [`Seam.Access`](Seam.Access.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `facts` `SortedMap<String, `[`Seam.Fact`](Seam.Fact.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `group` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.

## Constructors

### Parameter(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap)"></a>`public Parameter( String name, Seam.Type type, boolean nullable, Seam.Ownership ownership, Seam.Access access, SortedMap<String, Seam.Fact> facts)`. `Myna · dev.elide.myna.model.Seam$Parameter#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `ownership · @NullMarked on package dev.elide.myna.model` `access · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap)`
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`ownership` `Seam.Ownership` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`access` `Seam.Access` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Parameter(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)"></a>`public Parameter( String name, Seam.Type type, boolean nullable, Seam.Ownership ownership, Seam.Access access, SortedMap<String, Seam.Fact> facts, Seam.@Nullable GroupRef group)`. `Myna · dev.elide.myna.model.Seam$Parameter#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `ownership · @NullMarked on package dev.elide.myna.model` `access · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Creates a new Parameter instance. Cite: `dev/elide/myna/model/Seam.Parameter.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,boolean,dev.elide.myna.model.Seam.Ownership,dev.elide.myna.model.Seam.Access,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`ownership` `Seam.Ownership` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`access` `Seam.Access` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### constPointer()
<a id="constPointer()"></a>`public boolean constPointer()`. Cite: `dev/elide/myna/model/Seam.Parameter.html#constPointer()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Parameter#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Parameter.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Parameter.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Parameter#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Parameter.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Parameter#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#name()`

### type()
<a id="type()"></a>`public Seam.Type type()`. `Myna · dev.elide.myna.model.Seam$Parameter#type()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#type()`

### nullable()
<a id="nullable()"></a>`public boolean nullable()`. Cite: `dev/elide/myna/model/Seam.Parameter.html#nullable()`

### ownership()
<a id="ownership()"></a>`public Seam.Ownership ownership()`. `Myna · dev.elide.myna.model.Seam$Parameter#ownership()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Ownership` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#ownership()`

### access()
<a id="access()"></a>`public Seam.Access access()`. `Myna · dev.elide.myna.model.Seam$Parameter#access()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Access` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#access()`

### facts()
<a id="facts()"></a>`public SortedMap<String, Seam.Fact> facts()`. `Myna · dev.elide.myna.model.Seam$Parameter#facts()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Parameter.html#facts()`

### group()
<a id="group()"></a>`public Seam.@Nullable GroupRef group()`. `Myna · dev.elide.myna.model.Seam$Parameter#group()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Parameter.html#group()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
