---
title: "JavaConstants"
description: "\u003cClass\u003eConstants.java: the descriptor's consts, enum values and flag masks as literal static final primitives, with flag predicates and name functions."
kind: "class"
id: "dev.elide.myna.backend.JavaConstants"
module: "Myna"
---

# ◆ JavaConstants

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class JavaConstants implements Backend
```

Inheritance: `Object` > `JavaConstants`

Implements: [`Backend`](Backend.md)

`<Class>Constants.java`: the descriptor's consts, enum values and flag masks as literal `static final` primitives, with flag predicates and name functions. Every field is a JLS compile-time constant, so javac inlines it into consumer bytecode and it works as a `case` label; the class has no imports, no static initializer and no objects, so it serves HotSpot FFM, Truffle and Native Image consumers alike and is never listed in `native-image.properties`.

## Constructors

### JavaConstants()
<a id="&lt;init&gt;()"></a>`public JavaConstants()`. Declared by the compiler. Creates a new JavaConstants instance. Cite: `dev/elide/myna/backend/JavaConstants.html#<init>()`

## Methods

### applies(Seam.Module)
<a id="applies(dev.elide.myna.model.Seam.Module)"></a>`public static boolean applies(Seam.Module m)`. `Myna · dev.elide.myna.backend.JavaConstants#applies(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` True when the module declares anything this class would carry. Cite: `dev/elide/myna/backend/JavaConstants.html#applies(dev.elide.myna.model.Seam.Module)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.JavaConstants#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaConstants.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.JavaConstants#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaConstants.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### generate(Seam.Module, String)
<a id="generate(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public String generate(Seam.Module m, String packageName)`. `Myna · dev.elide.myna.backend.JavaConstants#generate(dev.elide.myna.model.Seam.Module,java.lang.String)` `m · @NullMarked on package dev.elide.myna.backend` `packageName · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JavaConstants.html#generate(dev.elide.myna.model.Seam.Module,java.lang.String)`
`packageName` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface [`Backend`](Backend.md): [`generate`](Backend.md#generate%28dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint%29)
