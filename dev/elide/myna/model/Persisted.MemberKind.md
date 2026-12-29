---
title: "Persisted.MemberKind"
kind: "enum class"
id: "dev.elide.myna.model.Persisted$MemberKind"
module: "Myna"
---

# ≡ Persisted.MemberKind

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public enum Persisted.MemberKind
```

Inheritance: `Object` > `Enum` > `MemberKind`

## Enum constants

### FIELD
<a id="FIELD"></a>`FIELD`. A scalar in the fixed part. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#FIELD`

### BYTES
<a id="BYTES"></a>`BYTES`. A length-prefixed byte payload. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#BYTES`

### STRING
<a id="STRING"></a>`STRING`. A string-table id. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#STRING`

### REF
<a id="REF"></a>`REF`. One backward node reference. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#REF`

### REFS
<a id="REFS"></a>`REFS`. A counted list of backward node references. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#REFS`

### SCALAR_LIST
<a id="SCALAR_LIST"></a>`SCALAR_LIST`. A counted list of scalars. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#SCALAR_LIST`

### ELEMENT_LIST
<a id="ELEMENT_LIST"></a>`ELEMENT_LIST`. A counted list of untagged inline elements. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#ELEMENT_LIST`

### UNION_LIST
<a id="UNION_LIST"></a>`UNION_LIST`. A counted list of tagged inline elements. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#UNION_LIST`

## Methods

### values()
<a id="values()"></a>`public static Persisted.MemberKind[] values()`. `Myna · dev.elide.myna.model.Persisted$MemberKind#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#values()`
Returns `Persisted.MemberKind[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Persisted.MemberKind valueOf(String name)`. `Myna · dev.elide.myna.model.Persisted$MemberKind#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Persisted.MemberKind` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

### text()
<a id="text()"></a>`public String text()`. `Myna · dev.elide.myna.model.Persisted$MemberKind#text()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.MemberKind.html#text()`

### variable()
<a id="variable()"></a>`public boolean variable()`. Whether the member has a variable payload after the fixed part. Cite: `dev/elide/myna/model/Persisted.MemberKind.html#variable()`

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
