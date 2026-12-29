---
title: "NativeImageProperties"
description: "Automatically consumed when the generated META-INF tree accompanies compiled bindings."
kind: "class"
id: "dev.elide.myna.backend.NativeImageProperties"
module: "Myna"
---

# ◆ NativeImageProperties

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeImageProperties implements Backend
```

Inheritance: `Object` > `NativeImageProperties`

Implements: [`Backend`](Backend.md)

Automatically consumed when the generated META-INF tree accompanies compiled bindings.

## Constructors

### NativeImageProperties()
<a id="&lt;init&gt;()"></a>`public NativeImageProperties()`. Declared by the compiler. Creates a new NativeImageProperties instance. Cite: `dev/elide/myna/backend/NativeImageProperties.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.NativeImageProperties#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageProperties.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.NativeImageProperties#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageProperties.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface [`Backend`](Backend.md): [`generate`](Backend.md#generate%28dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint%29)
