---
title: "Generator"
kind: "class"
id: "dev.elide.myna.Generator"
module: "Myna"
---

# ◆ Generator

[Myna](../../../index.md) › [dev.elide.myna](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`dev.elide.myna`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Generator
```

Inheritance: `Object` > `Generator`

## Methods

### generate(Seam.Module, boolean)
<a id="generate(dev.elide.myna.model.Seam.Module,boolean)"></a>`public static SortedMap<String, String> generate(Seam.Module module, boolean strict)`. `Myna · dev.elide.myna.Generator#generate(dev.elide.myna.model.Seam.Module,boolean)` `module · @NullMarked on package dev.elide.myna` `Returns · @NullMarked on package dev.elide.myna` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna). Cite: `dev/elide/myna/Generator.html#generate(dev.elide.myna.model.Seam.Module,boolean)`
Returns `SortedMap<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna).

### generate(Seam.Module, boolean, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)"></a>`public static SortedMap<String, String> generate( Seam.Module module, boolean strict, Fingerprint abi)`. `Myna · dev.elide.myna.Generator#generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)` `module · @NullMarked on package dev.elide.myna` `abi · @NullMarked on package dev.elide.myna` `Returns · @NullMarked on package dev.elide.myna` Validates and generates `module`, serializing and hashing it at most once: validation and every backend share `abi`, which must have been computed for exactly `module`. Cite: `dev/elide/myna/Generator.html#generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)`
Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna).
Returns `SortedMap<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna).

### generate(Seam.Module, boolean, …)
<a id="generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint,boolean)"></a>`public static SortedMap<String, String> generate( Seam.Module module, boolean strict, Fingerprint abi, boolean rustOnly)`. `Myna · dev.elide.myna.Generator#generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint,boolean)` `module · @NullMarked on package dev.elide.myna` `abi · @NullMarked on package dev.elide.myna` `Returns · @NullMarked on package dev.elide.myna` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna). Cite: `dev/elide/myna/Generator.html#generate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint,boolean)`
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna).
Returns `SortedMap<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
