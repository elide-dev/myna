---
title: "Seam.Access"
kind: "enum class"
id: "dev.elide.myna.model.Seam$Access"
module: "Myna"
---

# ≡ Seam.Access

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public enum Seam.Access
```

Inheritance: `Object` > `Enum` > `Access`

## Enum constants

### NONE
<a id="NONE"></a>`NONE`. Cite: `dev/elide/myna/model/Seam.Access.html#NONE`

### READ
<a id="READ"></a>`READ`. Cite: `dev/elide/myna/model/Seam.Access.html#READ`

### WRITE
<a id="WRITE"></a>`WRITE`. Cite: `dev/elide/myna/model/Seam.Access.html#WRITE`

### READ_WRITE
<a id="READ_WRITE"></a>`READ_WRITE`. Cite: `dev/elide/myna/model/Seam.Access.html#READ_WRITE`

### UNSPECIFIED
<a id="UNSPECIFIED"></a>`UNSPECIFIED`. Cite: `dev/elide/myna/model/Seam.Access.html#UNSPECIFIED`

### CSTRING
<a id="CSTRING"></a>`CSTRING`. A read-only NUL-terminated string with no length: read access, up to its terminator. Cite: `dev/elide/myna/model/Seam.Access.html#CSTRING`

## Methods

### values()
<a id="values()"></a>`public static Seam.Access[] values()`. `Myna · dev.elide.myna.model.Seam$Access#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Seam.Access.html#values()`
Returns `Seam.Access[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Seam.Access valueOf(String name)`. `Myna · dev.elide.myna.model.Seam$Access#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Seam.Access.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Seam.Access` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
