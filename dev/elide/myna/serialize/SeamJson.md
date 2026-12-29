---
title: "SeamJson"
description: "Canonical serialization with explicit provenance; no reflection or host-dependent values."
kind: "class"
id: "dev.elide.myna.serialize.SeamJson"
module: "Myna"
---

# ◆ SeamJson

[Myna](../../../../index.md) › [dev.elide.myna.serialize](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.serialize`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class SeamJson
```

Inheritance: `Object` > `SeamJson`

Canonical serialization with explicit provenance; no reflection or host-dependent values.

## Methods

### canonical(Seam.Module)
<a id="canonical(dev.elide.myna.model.Seam.Module)"></a>`public static String canonical(Seam.Module m)`. `Myna · dev.elide.myna.serialize.SeamJson#canonical(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.serialize` `Returns · @NullMarked on package dev.elide.myna.serialize` The target is recorded as its resolved ABI class, not its triple, so targets with identical layouts produce identical descriptors, fingerprints and platform-neutral outputs. Cite: `dev/elide/myna/serialize/SeamJson.html#canonical(dev.elide.myna.model.Seam.Module)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### fingerprint(Seam.Module)
<a id="fingerprint(dev.elide.myna.model.Seam.Module)"></a>`public static String fingerprint(Seam.Module module)`. `Myna · dev.elide.myna.serialize.SeamJson#fingerprint(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.serialize` `Returns · @NullMarked on package dev.elide.myna.serialize` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.serialize). Cite: `dev/elide/myna/serialize/SeamJson.html#fingerprint(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### fingerprintOf(String)
<a id="fingerprintOf(java.lang.String)"></a>`public static String fingerprintOf(String canonical)`. `Myna · dev.elide.myna.serialize.SeamJson#fingerprintOf(java.lang.String)` `canonical · @NullMarked on package dev.elide.myna.serialize` `Returns · @NullMarked on package dev.elide.myna.serialize` The fingerprint of an already serialized `canonical` descriptor. Cite: `dev/elide/myna/serialize/SeamJson.html#fingerprintOf(java.lang.String)`
Parameters: `canonical` `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize).

### quote(String)
<a id="quote(java.lang.String)"></a>`public static String quote(@Nullable String value)`. `Myna · dev.elide.myna.serialize.SeamJson#quote(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.serialize` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.serialize). Cite: `dev/elide/myna/serialize/SeamJson.html#quote(java.lang.String)`

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
