---
title: "Fingerprint"
description: "One generation's canonical seam.json and ABI fingerprint, each computed at most once and only when first asked for."
kind: "class"
id: "dev.elide.myna.serialize.Fingerprint"
module: "Myna"
---

# ◆ Fingerprint

[Myna](../../../../index.md) › [dev.elide.myna.serialize](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.serialize`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Fingerprint
```

Inheritance: `Object` > `Fingerprint`

One generation's canonical `seam.json` and ABI fingerprint, each computed at most once and only when first asked for. A generation creates one, lends it to validation and hands it to every backend, so the canonical JSON is serialized and hashed once per generation.

It records the exact [`Module`](../model/Seam.Module.md) instance it was computed for, and everything that accepts one checks that instance with [`valueFor`](Fingerprint.md#valueFor%28dev.elide.myna.model.Seam.Module%29) or [`requireFor`](Fingerprint.md#requireFor%28dev.elide.myna.model.Seam.Module%29): a fingerprint is never applied to another module, including the same module [`retargeted`](../model/Seam.Module.md#withTarget%28java.lang.String%29). It belongs to one generation: it is not thread-safe and must not be shared between modules.

## Constructors

### Fingerprint(Seam.Module)
<a id="&lt;init&gt;(dev.elide.myna.model.Seam.Module)"></a>`public Fingerprint(Seam.Module module)`. `Myna · dev.elide.myna.serialize.Fingerprint#<init>(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.serialize` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize). Cite: `dev/elide/myna/serialize/Fingerprint.html#<init>(dev.elide.myna.model.Seam.Module)`

## Methods

### module()
<a id="module()"></a>`public Seam.Module module()`. `Myna · dev.elide.myna.serialize.Fingerprint#module()` `Returns · @NullMarked on package dev.elide.myna.serialize` The module instance this fingerprint describes. Cite: `dev/elide/myna/serialize/Fingerprint.html#module()`
Returns `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### json()
<a id="json()"></a>`public String json()`. `Myna · dev.elide.myna.serialize.Fingerprint#json()` `Returns · @NullMarked on package dev.elide.myna.serialize` The module's canonical `seam.json`. Cite: `dev/elide/myna/serialize/Fingerprint.html#json()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### value()
<a id="value()"></a>`public String value()`. `Myna · dev.elide.myna.serialize.Fingerprint#value()` `Returns · @NullMarked on package dev.elide.myna.serialize` The SHA-256 of `json()`, in lowercase hex. Cite: `dev/elide/myna/serialize/Fingerprint.html#value()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### valueFor(Seam.Module)
<a id="valueFor(dev.elide.myna.model.Seam.Module)"></a>`public String valueFor(Seam.Module m)`. `Myna · dev.elide.myna.serialize.Fingerprint#valueFor(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.serialize` `Returns · @NullMarked on package dev.elide.myna.serialize` `value()`, after `checking` that it describes `m`. Cite: `dev/elide/myna/serialize/Fingerprint.html#valueFor(dev.elide.myna.model.Seam.Module)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### requireFor(Seam.Module)
<a id="requireFor(dev.elide.myna.model.Seam.Module)"></a>`public void requireFor(Seam.Module m)`. `Myna · dev.elide.myna.serialize.Fingerprint#requireFor(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.serialize` Throws unless this fingerprint was computed for exactly `m`. Cite: `dev/elide/myna/serialize/Fingerprint.html#requireFor(dev.elide.myna.model.Seam.Module)`
The check compares references, so it costs nothing; any other instance needs a fingerprint of its own.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
