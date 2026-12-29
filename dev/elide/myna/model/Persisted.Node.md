---
title: "Persisted.Node"
kind: "record"
id: "dev.elide.myna.model.Persisted$Node"
module: "Myna"
---

# ▤ Persisted.Node

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Node(
        String name,
        String family,
        int tag,
        Persisted.Sharing sharing,
        List<Persisted.Member> members)
```

Inheritance: `Object` > `Record` > `Node`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `tag` `int`: No description.
- `sharing` [`Persisted.Sharing`](Persisted.Sharing.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `members` `List<`[`Persisted.Member`](Persisted.Member.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Node(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,int,dev.elide.myna.model.Persisted.Sharing,java.util.List)"></a>`public Node( String name, String family, int tag, Persisted.Sharing sharing, List<Persisted.Member> members)`. `Myna · dev.elide.myna.model.Persisted$Node#<init>(java.lang.String,java.lang.String,int,dev.elide.myna.model.Persisted.Sharing,java.util.List)` `name · @NullMarked on package dev.elide.myna.model` `family · @NullMarked on package dev.elide.myna.model` `sharing · @NullMarked on package dev.elide.myna.model` `members · @NullMarked on package dev.elide.myna.model` Creates a new Node instance. Cite: `dev/elide/myna/model/Persisted.Node.html#<init>(java.lang.String,java.lang.String,int,dev.elide.myna.model.Persisted.Sharing,java.util.List)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`sharing` `Persisted.Sharing` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`members` `List<Persisted.Member>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Node#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Node.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Node.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Node#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Node.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Node#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Node.html#name()`

### family()
<a id="family()"></a>`public String family()`. `Myna · dev.elide.myna.model.Persisted$Node#family()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Node.html#family()`

### tag()
<a id="tag()"></a>`public int tag()`. Cite: `dev/elide/myna/model/Persisted.Node.html#tag()`

### sharing()
<a id="sharing()"></a>`public Persisted.Sharing sharing()`. `Myna · dev.elide.myna.model.Persisted$Node#sharing()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Persisted.Sharing` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Node.html#sharing()`

### members()
<a id="members()"></a>`public List<Persisted.Member> members()`. `Myna · dev.elide.myna.model.Persisted$Node#members()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Member>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Node.html#members()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
