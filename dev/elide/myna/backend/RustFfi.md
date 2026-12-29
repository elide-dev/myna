---
title: "RustFfi"
kind: "class"
id: "dev.elide.myna.backend.RustFfi"
module: "Myna"
---

# ◆ RustFfi

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class RustFfi implements Backend
```

Inheritance: `Object` > `RustFfi`

Implements: [`Backend`](Backend.md)

## Nested types

- [`RustFfi.Parts`](RustFfi.Parts.md) (record): seam.rs in two parts.

## Fields

### RECORDS_FILENAME
<a id="RECORDS_FILENAME"></a>`public static final String RECORDS_FILENAME`. `Myna · dev.elide.myna.backend.RustFfi#RECORDS_FILENAME` `@NullMarked on package dev.elide.myna.backend` Name of the records-only file written beside `seam.rs` for a module with imports. Cite: `dev/elide/myna/backend/RustFfi.html#RECORDS_FILENAME`
Constant value: `"seam_types.rs"`.
Value (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### CHECKS_FILENAME
<a id="CHECKS_FILENAME"></a>`public static final String CHECKS_FILENAME`. `Myna · dev.elide.myna.backend.RustFfi#CHECKS_FILENAME` `@NullMarked on package dev.elide.myna.backend` Name of the checks-only file written beside `seam.rs` for a module with imports. Cite: `dev/elide/myna/backend/RustFfi.html#CHECKS_FILENAME`
Constant value: `"seam_impl.rs"`.
Value (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Constructors

### RustFfi()
<a id="&lt;init&gt;()"></a>`public RustFfi()`. Declared by the compiler. Creates a new RustFfi instance. Cite: `dev/elide/myna/backend/RustFfi.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.RustFfi#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustFfi.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.RustFfi#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustFfi.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### generate(Seam.Module, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public String generate(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.RustFfi#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `generate(Module)` given the fingerprint the generator computed once, for exactly ` module`, and shares with all its backends. Cite: `dev/elide/myna/backend/RustFfi.html#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
A backend that embeds the fingerprint overrides this and reads it with `Fingerprint.valueFor`; every form throws if `fingerprint` describes another module instance.
Description copied from `generate()`.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### parts(Seam.Module, Fingerprint)
<a id="parts(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public RustFfi.Parts parts(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.RustFfi#parts(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/RustFfi.html#parts(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `RustFfi.Parts` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
