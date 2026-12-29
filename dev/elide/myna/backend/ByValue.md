---
title: "ByValue"
description: "Native Image's C interface carries only primitives and words, so a by-value record crosses it in reference form: \u003csymbol\u003e_myna_ref, with records as const T * and a record return through a trailing T *result."
kind: "class"
id: "dev.elide.myna.backend.ByValue"
module: "Myna"
---

# ◆ ByValue

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class ByValue
```

Inheritance: `Object` > `ByValue`

Native Image's C interface carries only primitives and words, so a by-value record crosses it in reference form: `<symbol>_myna_ref`, with records as `const T *` and a record return through a trailing `T *result`. C, Rust and FFM keep the real by-value ABI; generated shims and inline wrappers translate, and ThinLTO can inline them away.

## Fields

### SUFFIX
<a id="SUFFIX"></a>`public static final String SUFFIX`. `Myna · dev.elide.myna.backend.ByValue#SUFFIX` `@NullMarked on package dev.elide.myna.backend` Constant value: `"_myna_ref"`. Cite: `dev/elide/myna/backend/ByValue.html#SUFFIX`
Value (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### RESULT
<a id="RESULT"></a>`public static final String RESULT`. `Myna · dev.elide.myna.backend.ByValue#RESULT` `@NullMarked on package dev.elide.myna.backend` Constant value: `"result"`. Cite: `dev/elide/myna/backend/ByValue.html#RESULT`
Value (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Methods

### applies(Seam.Function)
<a id="applies(dev.elide.myna.model.Seam.Function)"></a>`public static boolean applies(Seam.Function f)`. `Myna · dev.elide.myna.backend.ByValue#applies(dev.elide.myna.model.Seam.Function)` `f · @NullMarked on package dev.elide.myna.backend` Parameters: `f` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/ByValue.html#applies(dev.elide.myna.model.Seam.Function)`

### symbol(Seam.Function)
<a id="symbol(dev.elide.myna.model.Seam.Function)"></a>`public static String symbol(Seam.Function f)`. `Myna · dev.elide.myna.backend.ByValue#symbol(dev.elide.myna.model.Seam.Function)` `f · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `f` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/ByValue.html#symbol(dev.elide.myna.model.Seam.Function)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### struct(Seam.Module, Seam.Type)
<a id="struct(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Type)"></a>`public static Seam.Struct struct(Seam.Module m, Seam.Type type)`. `Myna · dev.elide.myna.backend.ByValue#struct(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Type)` `m · @NullMarked on package dev.elide.myna.backend` `type · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/ByValue.html#struct(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Type)`
`type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `Seam.Struct` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### lower(Seam.Module, Seam.Function)
<a id="lower(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)"></a>`public static Seam.Function lower(Seam.Module m, Seam.Function f)`. `Myna · dev.elide.myna.backend.ByValue#lower(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)` `m · @NullMarked on package dev.elide.myna.backend` `f · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` The reference form; identity for functions without by-value records. Cite: `dev/elide/myna/backend/ByValue.html#lower(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`f` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
