---
title: "Persisted.Declarations"
description: "Every persisted-format declaration of a module, each list sorted by name."
kind: "record"
id: "dev.elide.myna.model.Persisted$Declarations"
module: "Myna"
---

# ▤ Persisted.Declarations

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Declarations(
        List<Persisted.Family> families,
        List<Persisted.Format> formats,
        List<Persisted.Node> nodes,
        List<Persisted.Element> elements,
        List<Persisted.Kind> kinds,
        List<Persisted.Union> unions,
        Map<String, Integer> lines)
```

Inheritance: `Object` > `Record` > `Declarations`

Every persisted-format declaration of a module, each list sorted by name. `lines` maps a declaration (`"node Name"`, `"kind Name"`, ...) or a member (`"node Name
member name"`) to its 1-based descriptor line, for diagnostics only: it is not part of equality, the canonical JSON or any fingerprint, and is empty for a module not parsed from a descriptor.

**Record components**

- `families` `List<`[`Persisted.Family`](Persisted.Family.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `formats` `List<`[`Persisted.Format`](Persisted.Format.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `nodes` `List<`[`Persisted.Node`](Persisted.Node.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `elements` `List<`[`Persisted.Element`](Persisted.Element.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `kinds` `List<`[`Persisted.Kind`](Persisted.Kind.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `unions` `List<`[`Persisted.Union`](Persisted.Union.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `lines` `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Fields

### EMPTY
<a id="EMPTY"></a>`public static final Persisted.Declarations EMPTY`. `Myna · dev.elide.myna.model.Persisted$Declarations#EMPTY` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#EMPTY`

## Constructors

### Declarations(List, List, …)
<a id="&lt;init&gt;(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)"></a>`public Declarations( List<Persisted.Family> families, List<Persisted.Format> formats, List<Persisted.Node> nodes, List<Persisted.Element> elements, List<Persisted.Kind> kinds, List<Persisted.Union> unions)`. `Myna · dev.elide.myna.model.Persisted$Declarations#<init>(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)` `families · @NullMarked on package dev.elide.myna.model` `formats · @NullMarked on package dev.elide.myna.model` `nodes · @NullMarked on package dev.elide.myna.model` `elements · @NullMarked on package dev.elide.myna.model` `kinds · @NullMarked on package dev.elide.myna.model` `unions · @NullMarked on package dev.elide.myna.model` Declarations without source lines. Cite: `dev/elide/myna/model/Persisted.Declarations.html#<init>(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)`
Parameters: `families` `List<Persisted.Family>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`formats` `List<Persisted.Format>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`nodes` `List<Persisted.Node>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`elements` `List<Persisted.Element>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`kinds` `List<Persisted.Kind>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`unions` `List<Persisted.Union>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Declarations(List, List, …)
<a id="&lt;init&gt;(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.Map)"></a>`public Declarations( List<Persisted.Family> families, List<Persisted.Format> formats, List<Persisted.Node> nodes, List<Persisted.Element> elements, List<Persisted.Kind> kinds, List<Persisted.Union> unions, Map<String, Integer> lines)`. `Myna · dev.elide.myna.model.Persisted$Declarations#<init>(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.Map)` `families · @NullMarked on package dev.elide.myna.model` `formats · @NullMarked on package dev.elide.myna.model` `nodes · @NullMarked on package dev.elide.myna.model` `elements · @NullMarked on package dev.elide.myna.model` `kinds · @NullMarked on package dev.elide.myna.model` `unions · @NullMarked on package dev.elide.myna.model` `lines · @NullMarked on package dev.elide.myna.model` Creates a new Declarations instance. Cite: `dev/elide/myna/model/Persisted.Declarations.html#<init>(java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.Map)`
Parameters: `families` `List<Persisted.Family>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`formats` `List<Persisted.Format>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`nodes` `List<Persisted.Node>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`elements` `List<Persisted.Element>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`kinds` `List<Persisted.Kind>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`unions` `List<Persisted.Union>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`lines` `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### line(String)
<a id="line(java.lang.String)"></a>`public int line(String declaration)`. `Myna · dev.elide.myna.model.Persisted$Declarations#line(java.lang.String)` `declaration · @NullMarked on package dev.elide.myna.model` The descriptor line of `declaration`, or 0 when unknown. Cite: `dev/elide/myna/model/Persisted.Declarations.html#line(java.lang.String)`
Parameters: `declaration` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public boolean equals(@Nullable Object o)`. `Myna · dev.elide.myna.model.Persisted$Declarations#equals(java.lang.Object)` `@Nullable · org.jspecify.annotations.Nullable` Overrides `equals(java.lang.Object)`. Cite: `dev/elide/myna/model/Persisted.Declarations.html#equals(java.lang.Object)`

### hashCode()
<a id="hashCode()"></a>`public int hashCode()`. Overrides `hashCode()`. Cite: `dev/elide/myna/model/Persisted.Declarations.html#hashCode()`

### isEmpty()
<a id="isEmpty()"></a>`public boolean isEmpty()`. Cite: `dev/elide/myna/model/Persisted.Declarations.html#isEmpty()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Declarations#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Declarations.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### families()
<a id="families()"></a>`public List<Persisted.Family> families()`. `Myna · dev.elide.myna.model.Persisted$Declarations#families()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Family>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#families()`

### formats()
<a id="formats()"></a>`public List<Persisted.Format> formats()`. `Myna · dev.elide.myna.model.Persisted$Declarations#formats()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Format>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#formats()`

### nodes()
<a id="nodes()"></a>`public List<Persisted.Node> nodes()`. `Myna · dev.elide.myna.model.Persisted$Declarations#nodes()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Node>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#nodes()`

### elements()
<a id="elements()"></a>`public List<Persisted.Element> elements()`. `Myna · dev.elide.myna.model.Persisted$Declarations#elements()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Element>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#elements()`

### kinds()
<a id="kinds()"></a>`public List<Persisted.Kind> kinds()`. `Myna · dev.elide.myna.model.Persisted$Declarations#kinds()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Kind>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#kinds()`

### unions()
<a id="unions()"></a>`public List<Persisted.Union> unions()`. `Myna · dev.elide.myna.model.Persisted$Declarations#unions()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Persisted.Union>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#unions()`

### lines()
<a id="lines()"></a>`public Map<String, Integer> lines()`. `Myna · dev.elide.myna.model.Persisted$Declarations#lines()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Map<String, Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Declarations.html#lines()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
