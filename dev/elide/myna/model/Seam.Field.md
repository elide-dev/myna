---
title: "Seam.Field"
description: "A struct field; group names the enum or flag set annotating it, or is null."
kind: "record"
id: "dev.elide.myna.model.Seam$Field"
module: "Myna"
---

# ▤ Seam.Field

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Field(
        String name,
        Seam.Type type,
        long offset,
        Seam.@Nullable GroupRef group,
        @Nullable String count,
        List<Seam.FieldCase> cases)
```

Inheritance: `Object` > `Record` > `Field`

A struct field; `group` names the enum or flag set annotating it, or is null. `
count`, on a `ptr<T>` field, names the integer field of the same struct that counts the elements it points to, or is null. `cases` name the group that applies for each value of a tag field (`when tag=binary enum=BinaryOp`); a field has cases or a group, not both.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `type` [`Seam.Type`](Seam.Type.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `offset` `long`: No description.
- `group` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.
- `count` `@Nullable String` (nullable): No description.
- `cases` `List<`[`Seam.FieldCase`](Seam.FieldCase.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Field(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.util.List)"></a>`public Field( String name, Seam.Type type, long offset, Seam.@Nullable GroupRef group, @Nullable String count, List<Seam.FieldCase> cases)`. `Myna · dev.elide.myna.model.Seam$Field#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` `cases · @NullMarked on package dev.elide.myna.model` Creates a new Field instance. Cite: `dev/elide/myna/model/Seam.Field.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`cases` `List<Seam.FieldCase>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Field(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String)"></a>`public Field( String name, Seam.Type type, long offset, Seam.@Nullable GroupRef group, @Nullable String count)`. `Myna · dev.elide.myna.model.Seam$Field#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef,java.lang.String)`
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Field(String, Seam.Type, long)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,long)"></a>`public Field(String name, Seam.Type type, long offset)`. `Myna · dev.elide.myna.model.Seam$Field#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long)` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long)`
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Field(String, Seam.Type, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef)"></a>`public Field(String name, Seam.Type type, long offset, Seam.@Nullable GroupRef group)`. `Myna · dev.elide.myna.model.Seam$Field#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `type · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#<init>(java.lang.String,dev.elide.myna.model.Seam.Type,long,dev.elide.myna.model.Seam.GroupRef)`
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### withCase(Seam.FieldCase)
<a id="withCase(dev.elide.myna.model.Seam.FieldCase)"></a>`public Seam.Field withCase(Seam.FieldCase c)`. `Myna · dev.elide.myna.model.Seam$Field#withCase(dev.elide.myna.model.Seam.FieldCase)` `c · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` This field with `c` appended to its cases. Cite: `dev/elide/myna/model/Seam.Field.html#withCase(dev.elide.myna.model.Seam.FieldCase)`
Parameters: `c` `Seam.FieldCase` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `Seam.Field` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### withCases(List)
<a id="withCases(java.util.List)"></a>`public Seam.Field withCases(List<Seam.FieldCase> cases)`. `Myna · dev.elide.myna.model.Seam$Field#withCases(java.util.List)` `cases · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` This field with `cases` in place of its own. Cite: `dev/elide/myna/model/Seam.Field.html#withCases(java.util.List)`
Parameters: `cases` `List<Seam.FieldCase>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `Seam.Field` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Field#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Field.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Field.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Field#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Field.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Field#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#name()`

### type()
<a id="type()"></a>`public Seam.Type type()`. `Myna · dev.elide.myna.model.Seam$Field#type()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#type()`

### offset()
<a id="offset()"></a>`public long offset()`. Cite: `dev/elide/myna/model/Seam.Field.html#offset()`

### group()
<a id="group()"></a>`public Seam.@Nullable GroupRef group()`. `Myna · dev.elide.myna.model.Seam$Field#group()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Field.html#group()`

### count()
<a id="count()"></a>`public @Nullable String count()`. `Myna · dev.elide.myna.model.Seam$Field#count()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Field.html#count()`

### cases()
<a id="cases()"></a>`public List<Seam.FieldCase> cases()`. `Myna · dev.elide.myna.model.Seam$Field#cases()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.FieldCase>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Field.html#cases()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
