---
title: "Persisted.Element"
description: "An inline element; tag is null for an element used untagged through element=."
kind: "record"
id: "dev.elide.myna.model.Persisted$Element"
module: "Myna"
---

# ▤ Persisted.Element

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Element(
        String name, String family, @Nullable Integer tag, List<Persisted.Member> members)
```

Inheritance: `Object` > `Record` > `Element`

An inline element; `tag` is null for an element used untagged through `element=`.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `tag` `@Nullable Integer` (nullable): No description.
- `members` `List<`[`Persisted.Member`](Persisted.Member.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Element(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.lang.Integer,java.util.List)"></a>`public Element( String name, String family, @Nullable Integer tag, List<Persisted.Member> members)`. `Myna · dev.elide.myna.model.Persisted$Element#<init>(java.lang.String,java.lang.String,java.lang.Integer,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `family · @NullMarked on package dev.elide.myna.model` `members · @NullMarked on package dev.elide.myna.model` Creates a new Element instance. Cite: `dev/elide/myna/model/Persisted.Element.html#<init>(java.lang.String,java.lang.String,java.lang.Integer,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`members` `List<Persisted.Member>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Element#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Element.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Element.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Element#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Element.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Element#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Element.html#name()`

### family()
<a id="family()"></a>`public String family()`. `Myna · dev.elide.myna.model.Persisted$Element#family()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Element.html#family()`

### tag()
<a id="tag()"></a>`public @Nullable Integer tag()`. `Myna · dev.elide.myna.model.Persisted$Element#tag()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Element.html#tag()`

### members()
<a id="members()"></a>`public List<Persisted.Member> members()`. `Myna · dev.elide.myna.model.Persisted$Element#members()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Member>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Element.html#members()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
