---
title: "NativeImageForeign"
description: "Registers known FFM ABI shapes with Native Image before analysis; addresses stay runtime-bound."
kind: "class"
id: "dev.elide.myna.backend.NativeImageForeign"
module: "Myna"
---

# ◆ NativeImageForeign

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeImageForeign implements Backend
```

Inheritance: `Object` > `NativeImageForeign`

Implements: [`Backend`](Backend.md)

Registers known FFM ABI shapes with Native Image before analysis; addresses stay runtime-bound.

## Constructors

### NativeImageForeign()
<a id="&lt;init&gt;()"></a>`public NativeImageForeign()`. Declared by the compiler. Creates a new NativeImageForeign instance. Cite: `dev/elide/myna/backend/NativeImageForeign.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.NativeImageForeign#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageForeign.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.NativeImageForeign#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageForeign.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface [`Backend`](Backend.md): [`generate`](Backend.md#generate%28dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint%29)
