---
title: "CHeader"
kind: "class"
id: "dev.elide.myna.backend.CHeader"
module: "Myna"
---

# ◆ CHeader

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class CHeader implements Backend
```

Inheritance: `Object` > `CHeader`

Implements: [`Backend`](Backend.md)

## Nested types

- [`CHeader.Generated`](CHeader.Generated.md) (class): A generated seam.h and the module instance it was generated for.

## Constructors

### CHeader()
<a id="&lt;init&gt;()"></a>`public CHeader()`. Declared by the compiler. Creates a new CHeader instance. Cite: `dev/elide/myna/backend/CHeader.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.CHeader#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/CHeader.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.CHeader#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/CHeader.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### generate(Seam.Module, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public String generate(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.CHeader#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `generate(Module)` given the fingerprint the generator computed once, for exactly ` module`, and shares with all its backends. Cite: `dev/elide/myna/backend/CHeader.html#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
A backend that embeds the fingerprint overrides this and reads it with `Fingerprint.valueFor`; every form throws if `fingerprint` describes another module instance.
Description copied from `generate()`.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### header(Seam.Module, Fingerprint)
<a id="header(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public CHeader.Generated header(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.CHeader#header(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `seam.h` for `m`, which `abi` must describe. Cite: `dev/elide/myna/backend/CHeader.html#header(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `CHeader.Generated` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
