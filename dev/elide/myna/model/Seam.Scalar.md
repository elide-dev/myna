---
title: "Seam.Scalar"
kind: "enum class"
id: "dev.elide.myna.model.Seam$Scalar"
module: "Myna"
---

# ≡ Seam.Scalar

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Enum class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public enum Seam.Scalar implements Seam.Type
```

Inheritance: `Object` > `Enum` > `Scalar`

Implements: [`Seam.Type`](Seam.Type.md)

## Enum constants

### VOID
<a id="VOID"></a>`VOID`. Cite: `dev/elide/myna/model/Seam.Scalar.html#VOID`

### BOOL
<a id="BOOL"></a>`BOOL`. Cite: `dev/elide/myna/model/Seam.Scalar.html#BOOL`

### CHAR
<a id="CHAR"></a>`CHAR`. C `char`: signed on x86-64 and Apple arm64, unsigned on AAPCS64 Linux. Cite: `dev/elide/myna/model/Seam.Scalar.html#CHAR`

### I8
<a id="I8"></a>`I8`. Cite: `dev/elide/myna/model/Seam.Scalar.html#I8`

### U8
<a id="U8"></a>`U8`. Cite: `dev/elide/myna/model/Seam.Scalar.html#U8`

### I16
<a id="I16"></a>`I16`. Cite: `dev/elide/myna/model/Seam.Scalar.html#I16`

### U16
<a id="U16"></a>`U16`. Cite: `dev/elide/myna/model/Seam.Scalar.html#U16`

### I32
<a id="I32"></a>`I32`. Cite: `dev/elide/myna/model/Seam.Scalar.html#I32`

### U32
<a id="U32"></a>`U32`. Cite: `dev/elide/myna/model/Seam.Scalar.html#U32`

### I64
<a id="I64"></a>`I64`. Cite: `dev/elide/myna/model/Seam.Scalar.html#I64`

### U64
<a id="U64"></a>`U64`. Cite: `dev/elide/myna/model/Seam.Scalar.html#U64`

### USIZE
<a id="USIZE"></a>`USIZE`. Pointer-sized: 8 bytes here, and `TargetAbi.bytes` gives the target's size. Cite: `dev/elide/myna/model/Seam.Scalar.html#USIZE`

### ISIZE
<a id="ISIZE"></a>`ISIZE`. Cite: `dev/elide/myna/model/Seam.Scalar.html#ISIZE`

### F32
<a id="F32"></a>`F32`. Cite: `dev/elide/myna/model/Seam.Scalar.html#F32`

### F64
<a id="F64"></a>`F64`. Cite: `dev/elide/myna/model/Seam.Scalar.html#F64`

## Fields

### bytes
<a id="bytes"></a>`public final int bytes`. Cite: `dev/elide/myna/model/Seam.Scalar.html#bytes`

## Methods

### values()
<a id="values()"></a>`public static Seam.Scalar[] values()`. `Myna · dev.elide.myna.model.Seam$Scalar#values()` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constants in declaration order. Cite: `dev/elide/myna/model/Seam.Scalar.html#values()`
Returns `Seam.Scalar[]` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static Seam.Scalar valueOf(String name)`. `Myna · dev.elide.myna.model.Seam$Scalar#valueOf(java.lang.String)` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Returns the enum constant with the given name. Cite: `dev/elide/myna/model/Seam.Scalar.html#valueOf(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): The exact name of the enum constant.
Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns the enum constant with the given name.

### text()
<a id="text()"></a>`public String text()`. `Myna · dev.elide.myna.model.Seam$Scalar#text()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Scalar.html#text()`
Overrides `text()`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
