---
title: "JavaFormats"
description: "Java for persisted formats (myna#167): per family \u003cFamily\u003eNodes (constants, tables, the validating core and static accessors over byte[]), \u003cFamily\u003eWriter and \u003cFamily\u003eException; per format \u003cFormat\u003eReader."
kind: "class"
id: "dev.elide.myna.backend.JavaFormats"
module: "Myna"
---

# ◆ JavaFormats

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class JavaFormats
```

Inheritance: `Object` > `JavaFormats`

Java for persisted formats (myna#167): per family `<Family>Nodes` (constants, tables, the validating core and static accessors over `byte[]`), `<Family>Writer` and `
<Family>Exception`; per format `<Format>Reader`. Pure Java: no FFM, no reflection.

## Constructors

### JavaFormats()
<a id="&lt;init&gt;()"></a>`public JavaFormats()`. Declared by the compiler. Creates a new JavaFormats instance. Cite: `dev/elide/myna/backend/JavaFormats.html#<init>()`

## Methods

### applies(Seam.Module)
<a id="applies(dev.elide.myna.model.Seam.Module)"></a>`public static boolean applies(Seam.Module module)`. `Myna · dev.elide.myna.backend.JavaFormats#applies(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaFormats.html#applies(dev.elide.myna.model.Seam.Module)`

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public SortedMap<String, String> generate(Seam.Module module)`. `Myna · dev.elide.myna.backend.JavaFormats#generate(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Every generated file, by name. Cite: `dev/elide/myna/backend/JavaFormats.html#generate(dev.elide.myna.model.Seam.Module)`
Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `SortedMap<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
