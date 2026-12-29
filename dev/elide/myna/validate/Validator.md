---
title: "Validator"
description: "Rejects unsupported ABI shapes before any output is written."
kind: "class"
id: "dev.elide.myna.validate.Validator"
module: "Myna"
---

# ◆ Validator

[Myna](../../../../index.md) › [dev.elide.myna.validate](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.validate`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Validator
```

Inheritance: `Object` > `Validator`

Rejects unsupported ABI shapes before any output is written.

## Fields

### TARGETS
<a id="TARGETS"></a>`public static final Set<String> TARGETS`. `Myna · dev.elide.myna.validate.Validator#TARGETS` `@NullMarked on package dev.elide.myna.validate` Value (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Validator.html#TARGETS`

## Methods

### validate(Seam.Module, boolean)
<a id="validate(dev.elide.myna.model.Seam.Module,boolean)"></a>`public static void validate(Seam.Module module, boolean strict)`. `Myna · dev.elide.myna.validate.Validator#validate(dev.elide.myna.model.Seam.Module,boolean)` `module · @NullMarked on package dev.elide.myna.validate` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Validator.html#validate(dev.elide.myna.model.Seam.Module,boolean)`

### validate(Seam.Module, boolean, Fingerprint)
<a id="validate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)"></a>`public static void validate(Seam.Module module, boolean strict, Fingerprint fingerprint)`. `Myna · dev.elide.myna.validate.Validator#validate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)` `module · @NullMarked on package dev.elide.myna.validate` `fingerprint · @NullMarked on package dev.elide.myna.validate` `validate(Module, boolean)` given the generation's fingerprint of exactly ` module`, which validation reads only when a name it checks derives from it. Cite: `dev/elide/myna/validate/Validator.html#validate(dev.elide.myna.model.Seam.Module,boolean,dev.elide.myna.serialize.Fingerprint)`
Throws if ` fingerprint` describes another module instance.
Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.validate).
`fingerprint` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

### enabled(Map, String)
<a id="enabled(java.util.Map,java.lang.String)"></a>`public static boolean enabled(Map<String, Seam.Fact> facts, String key)`. `Myna · dev.elide.myna.validate.Validator#enabled(java.util.Map,java.lang.String)` `facts · @NullMarked on package dev.elide.myna.validate` `key · @NullMarked on package dev.elide.myna.validate` Parameters: `facts` `Map<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Validator.html#enabled(java.util.Map,java.lang.String)`
`key` `String` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

### size(Seam.Type, Seam.TargetAbi)
<a id="size(dev.elide.myna.model.Seam.Type,dev.elide.myna.model.Seam.TargetAbi)"></a>`public static int size(Seam.Type type, Seam.TargetAbi abi)`. `Myna · dev.elide.myna.validate.Validator#size(dev.elide.myna.model.Seam.Type,dev.elide.myna.model.Seam.TargetAbi)` `type · @NullMarked on package dev.elide.myna.validate` `abi · @NullMarked on package dev.elide.myna.validate` The size of a field of `type` on a target of class `abi`, in bytes. Cite: `dev/elide/myna/validate/Validator.html#size(dev.elide.myna.model.Seam.Type,dev.elide.myna.model.Seam.TargetAbi)`
Parameters: `type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.validate).
`abi` `Seam.TargetAbi` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
