---
title: "Snapshots.Declarations"
description: "All snapshot declarations of a module, sorted canonically by name."
kind: "record"
id: "dev.elide.myna.model.Snapshots$Declarations"
module: "Myna"
---

# ▤ Snapshots.Declarations

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Snapshots`](Snapshots.md).

```java
public record Snapshots.Declarations(
        List<Snapshots.Snapshot> snapshots,
        List<Snapshots.Table> tables,
        Map<String, Integer> lines)
```

Inheritance: `Object` > `Record` > `Declarations`

All snapshot declarations of a module, sorted canonically by name.

**Record components**

- `snapshots` `List<`[`Snapshots.Snapshot`](Snapshots.Snapshot.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `tables` `List<`[`Snapshots.Table`](Snapshots.Table.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `lines` `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Fields

### EMPTY
<a id="EMPTY"></a>`public static final Snapshots.Declarations EMPTY`. `Myna · dev.elide.myna.model.Snapshots$Declarations#EMPTY` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Declarations.html#EMPTY`

## Constructors

### Declarations(List, List)
<a id="&lt;init&gt;(java.util.List,java.util.List)"></a>`public Declarations(List<Snapshots.Snapshot> snapshots, List<Snapshots.Table> tables)`. `Myna · dev.elide.myna.model.Snapshots$Declarations#<init>(java.util.List,java.util.List)` `snapshots · @NullMarked on package dev.elide.myna.model` `tables · @NullMarked on package dev.elide.myna.model` Declarations without source line numbers. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#<init>(java.util.List,java.util.List)`
Parameters: `snapshots` `List<Snapshots.Snapshot>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`tables` `List<Snapshots.Table>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Declarations(List, List, Map)
<a id="&lt;init&gt;(java.util.List,java.util.List,java.util.Map)"></a>`public Declarations( List<Snapshots.Snapshot> snapshots, List<Snapshots.Table> tables, Map<String, Integer> lines)`. `Myna · dev.elide.myna.model.Snapshots$Declarations#<init>(java.util.List,java.util.List,java.util.Map)` `snapshots · @NullMarked on package dev.elide.myna.model` `tables · @NullMarked on package dev.elide.myna.model` `lines · @NullMarked on package dev.elide.myna.model` Creates a new Declarations instance. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#<init>(java.util.List,java.util.List,java.util.Map)`
Parameters: `snapshots` `List<Snapshots.Snapshot>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`tables` `List<Snapshots.Table>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`lines` `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### line(String)
<a id="line(java.lang.String)"></a>`public int line(String key)`. `Myna · dev.elide.myna.model.Snapshots$Declarations#line(java.lang.String)` `key · @NullMarked on package dev.elide.myna.model` Returns the 1-based source line of `key`, or 0 when unrecorded. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#line(java.lang.String)`
Parameters: `key` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### isEmpty()
<a id="isEmpty()"></a>`public boolean isEmpty()`. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#isEmpty()`

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public boolean equals(@Nullable Object o)`. `Myna · dev.elide.myna.model.Snapshots$Declarations#equals(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Overrides `equals(java.lang.Object)`. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#equals(java.lang.Object)`

### hashCode()
<a id="hashCode()"></a>`public int hashCode()`. Overrides `hashCode()`. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#hashCode()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Snapshots$Declarations#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Snapshots.Declarations.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### snapshots()
<a id="snapshots()"></a>`public List<Snapshots.Snapshot> snapshots()`. `Myna · dev.elide.myna.model.Snapshots$Declarations#snapshots()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Snapshots.Snapshot>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Declarations.html#snapshots()`

### tables()
<a id="tables()"></a>`public List<Snapshots.Table> tables()`. `Myna · dev.elide.myna.model.Snapshots$Declarations#tables()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Snapshots.Table>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Declarations.html#tables()`

### lines()
<a id="lines()"></a>`public Map<String, Integer> lines()`. `Myna · dev.elide.myna.model.Snapshots$Declarations#lines()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Snapshots.Declarations.html#lines()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
