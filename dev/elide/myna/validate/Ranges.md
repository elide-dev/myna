---
title: "Ranges"
description: "The value range of every integer carrier, shared by each rule that places a literal in a scalar."
kind: "class"
id: "dev.elide.myna.validate.Ranges"
module: "Myna"
---

# ◆ Ranges

[Myna](../../../../index.md) › [dev.elide.myna.validate](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.validate`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Ranges
```

Inheritance: `Object` > `Ranges`

The value range of every integer carrier, shared by each rule that places a literal in a scalar. `usize`/`isize` are 64-bit on every supported target; `char` follows the target's C signedness.

## Methods

### min(Seam.Scalar, Seam.TargetAbi)
<a id="min(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)"></a>`public static BigInteger min(Seam.Scalar s, Seam.TargetAbi abi)`. `Myna · dev.elide.myna.validate.Ranges#min(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)` `s · @NullMarked on package dev.elide.myna.validate` `abi · @NullMarked on package dev.elide.myna.validate` `Returns · @NullMarked on package dev.elide.myna.validate` Parameters: `s` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Ranges.html#min(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)`
`abi` `Seam.TargetAbi` (non-null, implied by @NullMarked on package dev.elide.myna.validate).
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

### max(Seam.Scalar, Seam.TargetAbi)
<a id="max(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)"></a>`public static BigInteger max(Seam.Scalar s, Seam.TargetAbi abi)`. `Myna · dev.elide.myna.validate.Ranges#max(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)` `s · @NullMarked on package dev.elide.myna.validate` `abi · @NullMarked on package dev.elide.myna.validate` `Returns · @NullMarked on package dev.elide.myna.validate` Parameters: `s` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Ranges.html#max(dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.TargetAbi)`
`abi` `Seam.TargetAbi` (non-null, implied by @NullMarked on package dev.elide.myna.validate).
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

### fits(Seam.Scalar, BigInteger, Seam.TargetAbi)
<a id="fits(dev.elide.myna.model.Seam.Scalar,java.math.BigInteger,dev.elide.myna.model.Seam.TargetAbi)"></a>`public static boolean fits(Seam.Scalar s, BigInteger value, Seam.TargetAbi abi)`. `Myna · dev.elide.myna.validate.Ranges#fits(dev.elide.myna.model.Seam.Scalar,java.math.BigInteger,dev.elide.myna.model.Seam.TargetAbi)` `s · @NullMarked on package dev.elide.myna.validate` `value · @NullMarked on package dev.elide.myna.validate` `abi · @NullMarked on package dev.elide.myna.validate` Parameters: `s` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.validate). Cite: `dev/elide/myna/validate/Ranges.html#fits(dev.elide.myna.model.Seam.Scalar,java.math.BigInteger,dev.elide.myna.model.Seam.TargetAbi)`
`value` `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.validate).
`abi` `Seam.TargetAbi` (non-null, implied by @NullMarked on package dev.elide.myna.validate).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
