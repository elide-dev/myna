---
title: "Backend"
description: "A pure projection of validated, normalized IR."
kind: "interface"
id: "dev.elide.myna.backend.Backend"
module: "Myna"
---

# ◇ Backend

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public interface Backend
```

A pure projection of validated, normalized IR.

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.Backend#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/Backend.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`String generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.Backend#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/Backend.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### generate(Seam.Module, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`default String generate(Seam.Module module, Fingerprint fingerprint)`. `Myna · dev.elide.myna.backend.Backend#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `module · @NullMarked on package dev.elide.myna.backend` `fingerprint · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `generate(Module)` given the fingerprint the generator computed once, for exactly ` module`, and shares with all its backends. Cite: `dev/elide/myna/backend/Backend.html#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
A backend that embeds the fingerprint overrides this and reads it with `Fingerprint.valueFor`; every form throws if `fingerprint` describes another module instance.
Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`fingerprint` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
