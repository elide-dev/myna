---
title: "JniAbi"
description: "Concrete JNI signatures, separate from the producer-neutral C ABI and its optimizer facts."
kind: "class"
id: "dev.elide.myna.backend.JniAbi"
module: "Myna"
---

# ◆ JniAbi

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class JniAbi
```

Inheritance: `Object` > `JniAbi`

Concrete JNI signatures, separate from the producer-neutral C ABI and its optimizer facts.

## Nested types

- [`JniAbi.Argument`](JniAbi.Argument.md) (record): No description.
- [`JniAbi.Carrier`](JniAbi.Carrier.md) (record): No description.
- [`JniAbi.Method`](JniAbi.Method.md) (record): No description.

## Methods

### className(Seam.Module)
<a id="className(dev.elide.myna.model.Seam.Module)"></a>`public static String className(Seam.Module m)`. `Myna · dev.elide.myna.backend.JniAbi#className(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.html#className(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### library(Seam.Module)
<a id="library(dev.elide.myna.model.Seam.Module)"></a>`public static String library(Seam.Module m)`. `Myna · dev.elide.myna.backend.JniAbi#library(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.html#library(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### carrier(Seam.Type)
<a id="carrier(dev.elide.myna.model.Seam.Type)"></a>`public static JniAbi.Carrier carrier(Seam.Type type)`. `Myna · dev.elide.myna.backend.JniAbi#carrier(dev.elide.myna.model.Seam.Type)` `type · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.html#carrier(dev.elide.myna.model.Seam.Type)`
Returns `JniAbi.Carrier` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### methods(Seam.Module)
<a id="methods(dev.elide.myna.model.Seam.Module)"></a>`public static List<JniAbi.Method> methods(Seam.Module m)`. `Myna · dev.elide.myna.backend.JniAbi#methods(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.html#methods(dev.elide.myna.model.Seam.Module)`
Returns `List<JniAbi.Method>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
