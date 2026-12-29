---
title: "StaticJni"
description: "Optional SVM JNI adapter: a real JNIEnv/jclass wrapper delegates to the raw C seam."
kind: "class"
id: "dev.elide.myna.backend.StaticJni"
module: "Myna"
---

# ◆ StaticJni

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class StaticJni
```

Inheritance: `Object` > `StaticJni`

Optional SVM JNI adapter: a real JNIEnv/jclass wrapper delegates to the raw C seam.

## Methods

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public static Map<String, String> generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.StaticJni#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/StaticJni.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### generate(Seam.Module, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public static Map<String, String> generate(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.StaticJni#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `generate(Module)` given the fingerprint a generation already computed for exactly `m`; throws if it describes another module instance. Cite: `dev/elide/myna/backend/StaticJni.html#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
