---
title: "Persisted.Format"
kind: "record"
id: "dev.elide.myna.model.Persisted$Format"
module: "Myna"
---

# ▤ Persisted.Format

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Format(
        String name,
        String family,
        long version,
        long magic,
        @Nullable String pinned,
        boolean draft,
        Persisted.Limits limits,
        @Nullable String headerWord,
        List<String> roots)
```

Inheritance: `Object` > `Record` > `Format`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `version` `long`: No description.
- `magic` `long`: No description.
- `pinned` `@Nullable String` (nullable): No description.
- `draft` `boolean`: No description.
- `limits` [`Persisted.Limits`](Persisted.Limits.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `headerWord` `@Nullable String` (nullable): No description.
- `roots` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Format(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,long,long,java.lang.String,boolean,dev.elide.myna.model.Persisted.Limits,java.lang.String,java.util.List)"></a>`public Format( String name, String family, long version, long magic, @Nullable String pinned, boolean draft, Persisted.Limits limits, @Nullable String headerWord, List<String> roots)`. `Myna · dev.elide.myna.model.Persisted$Format#<init>(java.lang.String,java.lang.String,long,long,java.lang.String,boolean,dev.elide.myna.model.Persisted.Limits,java.lang.String,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `family · @NullMarked on package dev.elide.myna.model` `limits · @NullMarked on package dev.elide.myna.model` `roots · @NullMarked on package dev.elide.myna.model` Creates a new Format instance. Cite: `dev/elide/myna/model/Persisted.Format.html#<init>(java.lang.String,java.lang.String,long,long,java.lang.String,boolean,dev.elide.myna.model.Persisted.Limits,java.lang.String,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`limits` `Persisted.Limits` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`roots` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Format#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Format.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Format.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Format#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Format.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Format#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Format.html#name()`

### family()
<a id="family()"></a>`public String family()`. `Myna · dev.elide.myna.model.Persisted$Format#family()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Format.html#family()`

### version()
<a id="version()"></a>`public long version()`. Cite: `dev/elide/myna/model/Persisted.Format.html#version()`

### magic()
<a id="magic()"></a>`public long magic()`. Cite: `dev/elide/myna/model/Persisted.Format.html#magic()`

### pinned()
<a id="pinned()"></a>`public @Nullable String pinned()`. `Myna · dev.elide.myna.model.Persisted$Format#pinned()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Format.html#pinned()`

### draft()
<a id="draft()"></a>`public boolean draft()`. Cite: `dev/elide/myna/model/Persisted.Format.html#draft()`

### limits()
<a id="limits()"></a>`public Persisted.Limits limits()`. `Myna · dev.elide.myna.model.Persisted$Format#limits()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Persisted.Limits` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Format.html#limits()`

### headerWord()
<a id="headerWord()"></a>`public @Nullable String headerWord()`. `Myna · dev.elide.myna.model.Persisted$Format#headerWord()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Format.html#headerWord()`

### roots()
<a id="roots()"></a>`public List<String> roots()`. `Myna · dev.elide.myna.model.Persisted$Format#roots()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Format.html#roots()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
