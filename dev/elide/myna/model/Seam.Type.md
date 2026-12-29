---
title: "Seam.Type"
kind: "sealed interface"
id: "dev.elide.myna.model.Seam$Type"
module: "Myna"
---

# ◇ Seam.Type

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Sealed interface in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public sealed interface Seam.Type
        permits Seam.Scalar, Seam.Pointer, Seam.Named, Seam.FunctionPointer, Seam.Isolate
```

Permitted subtypes: [`Seam.Scalar`](Seam.Scalar.md), [`Seam.Pointer`](Seam.Pointer.md), [`Seam.Named`](Seam.Named.md), [`Seam.FunctionPointer`](Seam.FunctionPointer.md), [`Seam.Isolate`](Seam.Isolate.md)

## Methods

### text()
<a id="text()"></a>`String text()`. `Myna · dev.elide.myna.model.Seam$Type#text()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Type.html#text()`
