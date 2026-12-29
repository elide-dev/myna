---
title: "Snapshots.Snapshot"
description: "One declared arena snapshot format."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Snapshot"
module: "Myna"
---

# ▤ Snapshots.Snapshot

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Snapshot(
        String name,
        long version,
        long magic,
        @Nullable String pinned,
        boolean draft,
        @Nullable Boolean svm,
        Snapshots.Limits limits,
        @Nullable String headerWord,
        List<String> roots)
```

Inheritance: `Object` > `Record` > `Snapshot`

One declared arena snapshot format.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `version` `long`: No description.
- `magic` `long`: No description.
- `pinned` `@Nullable String` (nullable): No description.
- `draft` `boolean`: No description.
- `svm` `@Nullable Boolean` (nullable): No description.
- `limits` [`Snapshots.Limits`](Snapshots.Limits.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `headerWord` `@Nullable String` (nullable): No description.
- `roots` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Snapshot(String, long, …)
<a id="&lt;init&gt;(java.lang.String,long,long,java.lang.String,boolean,java.lang.Boolean,dev.elide.myna.model.Snapshots.Limits,java.lang.String,java.util.List)"></a>`public Snapshot( String name, long version, long magic, @Nullable String pinned, boolean draft, @Nullable Boolean svm, Snapshots.Limits limits, @Nullable String headerWord, List<String> roots)`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#<init>(java.lang.String,long,long,java.lang.String,boolean,java.lang.Boolean,dev.elide.myna.model.Snapshots.Limits,java.lang.String,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `limits · @NullMarked on package dev.elide.myna.model` `roots · @NullMarked on package dev.elide.myna.model` Creates a new Snapshot instance. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#<init>(java.lang.String,long,long,java.lang.String,boolean,java.lang.Boolean,dev.elide.myna.model.Snapshots.Limits,java.lang.String,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`limits` `Snapshots.Limits` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`roots` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#name()`

### version()
<a id="version()"></a>`public long version()`. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#version()`

### magic()
<a id="magic()"></a>`public long magic()`. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#magic()`

### pinned()
<a id="pinned()"></a>`public @Nullable String pinned()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#pinned()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#pinned()`

### draft()
<a id="draft()"></a>`public boolean draft()`. Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#draft()`

### svm()
<a id="svm()"></a>`public @Nullable Boolean svm()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#svm()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#svm()`

### limits()
<a id="limits()"></a>`public Snapshots.Limits limits()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#limits()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Snapshots.Limits` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#limits()`

### headerWord()
<a id="headerWord()"></a>`public @Nullable String headerWord()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#headerWord()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#headerWord()`

### roots()
<a id="roots()"></a>`public List<String> roots()`. `Myna · dev.elide.myna.model.Snapshots$Snapshot#roots()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Snapshot.html#roots()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
