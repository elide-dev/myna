---
title: "Dsl"
description: "Strict line-oriented frontend."
kind: "class"
id: "dev.elide.myna.frontend.Dsl"
module: "Myna"
---

# ◆ Dsl

[Myna](../../../../index.md) › [dev.elide.myna.frontend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.frontend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Dsl
```

Inheritance: `Object` > `Dsl`

Strict line-oriented frontend. Unknown options are errors, including misspelled contracts.

## Methods

### parse(String)
<a id="parse(java.lang.String)"></a>`public static Seam.Module parse(String source)`. `Myna · dev.elide.myna.frontend.Dsl#parse(java.lang.String)` `source · @NullMarked on package dev.elide.myna.frontend` `Returns · @NullMarked on package dev.elide.myna.frontend` Parses a seam held in memory. Cite: `dev/elide/myna/frontend/Dsl.html#parse(java.lang.String)`
It has no file to resolve an `include` against, so one is an error: parse such a seam with `parse(Path)`.
Parameters: `source` `String` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).
Returns `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).

### parse(Path)
<a id="parse(java.nio.file.Path)"></a>`public static Seam.Module parse(Path file) throws IOException`. `Myna · dev.elide.myna.frontend.Dsl#parse(java.nio.file.Path)` `file · @NullMarked on package dev.elide.myna.frontend` `Returns · @NullMarked on package dev.elide.myna.frontend` Parses the seam in `file`, resolving each `include` against its directory. Cite: `dev/elide/myna/frontend/Dsl.html#parse(java.nio.file.Path)`
Parameters: `file` `Path` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).
Returns `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).

### parse(Path, String)
<a id="parse(java.nio.file.Path,java.lang.String)"></a>`public static Seam.Module parse(Path file, String source)`. `Myna · dev.elide.myna.frontend.Dsl#parse(java.nio.file.Path,java.lang.String)` `file · @NullMarked on package dev.elide.myna.frontend` `source · @NullMarked on package dev.elide.myna.frontend` `Returns · @NullMarked on package dev.elide.myna.frontend` Parse an already read input with the same include base as parse(Path). Cite: `dev/elide/myna/frontend/Dsl.html#parse(java.nio.file.Path,java.lang.String)`
Parameters: `file` `Path` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).
`source` `String` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).
Returns `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).

### integer(String)
<a id="integer(java.lang.String)"></a>`public static BigInteger integer(String text)`. `Myna · dev.elide.myna.frontend.Dsl#integer(java.lang.String)` `text · @NullMarked on package dev.elide.myna.frontend` `Returns · @NullMarked on package dev.elide.myna.frontend` Decimal or `0x` hexadecimal; hex is a magnitude, so only decimal is negative. Cite: `dev/elide/myna/frontend/Dsl.html#integer(java.lang.String)`
Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).
Returns `BigInteger` (non-null, implied by @NullMarked on package dev.elide.myna.frontend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
