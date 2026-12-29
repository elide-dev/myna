---
title: "NativeOwnership"
description: "Consumer-owned SVM lifecycle integration; no prescribed GC registration or disposal mechanism."
kind: "class"
id: "dev.elide.myna.backend.NativeOwnership"
module: "Myna"
---

# ◆ NativeOwnership

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeOwnership implements Backend
```

Inheritance: `Object` > `NativeOwnership`

Implements: [`Backend`](Backend.md)

Consumer-owned SVM lifecycle integration; no prescribed GC registration or disposal mechanism.

## Constructors

### NativeOwnership()
<a id="&lt;init&gt;()"></a>`public NativeOwnership()`. Declared by the compiler. Creates a new NativeOwnership instance. Cite: `dev/elide/myna/backend/NativeOwnership.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module m)`. `Myna · dev.elide.myna.backend.NativeOwnership#filename(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeOwnership.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.NativeOwnership#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeOwnership.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface [`Backend`](Backend.md): [`generate`](Backend.md#generate%28dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint%29)
