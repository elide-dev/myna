---
title: "NativeImageDirectives"
description: "The C context of the Native Image class, \u003cClass\u003eDirectives."
kind: "class"
id: "dev.elide.myna.backend.NativeImageDirectives"
module: "Myna"
---

# ◆ NativeImageDirectives

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeImageDirectives implements Backend
```

Inheritance: `Object` > `NativeImageDirectives`

Implements: [`Backend`](Backend.md)

The C context of the Native Image class, `<Class>Directives`. It embeds this generation's `seam.h`, writes it to a temporary directory when the image builder first asks for headers and delegates everything else to the consumer's `c_context`, if one is named. It is not a `Feature`: the header check is the Native Image class's `seamHeaderCheck()`, a `@CConstant` naming a macro only this generation's header defines.

Only the image builder uses the class, and only when the Native Image class is in the image: that class's `@CContext` is the sole reference. Run-time code never reaches it, so no header text reaches an image. The class names everything qualified, so neither a declared type nor a consumer class in the package can shadow an import.

## Fields

### PIECE
<a id="PIECE"></a>`public static final int PIECE`. The largest piece of `seam.h` held by one string constant, in UTF-8 bytes. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#PIECE`
A class file holds at most 65535 bytes per constant; a quarter of that leaves room for any encoding.
Constant value: `16384`.

## Constructors

### NativeImageDirectives()
<a id="&lt;init&gt;()"></a>`public NativeImageDirectives()`. Declared by the compiler. Creates a new NativeImageDirectives instance. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#<init>()`

## Methods

### filename(Seam.Module)
<a id="filename(dev.elide.myna.model.Seam.Module)"></a>`public String filename(Seam.Module module)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#filename(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageDirectives.html#filename(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `filename()`.

### generate(Seam.Module)
<a id="generate(dev.elide.myna.model.Seam.Module)"></a>`public String generate(Seam.Module m)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#generate(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/NativeImageDirectives.html#generate(dev.elide.myna.model.Seam.Module)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### generate(Seam.Module, Fingerprint)
<a id="generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)"></a>`public String generate(Seam.Module m, Fingerprint abi)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)` `m · @NullMarked on package dev.elide.myna.backend` `abi · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` `generate(Module)` given the fingerprint the generator computed once, for exactly ` module`, and shares with all its backends. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#generate(dev.elide.myna.model.Seam.Module,dev.elide.myna.serialize.Fingerprint)`
A backend that embeds the fingerprint overrides this and reads it with `Fingerprint.valueFor`; every form throws if `fingerprint` describes another module instance.
Description copied from `generate()`.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`abi` `Fingerprint` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Overrides `generate()`.

### withHeader(Seam.Module, CHeader.Generated)
<a id="withHeader(dev.elide.myna.model.Seam.Module,dev.elide.myna.backend.CHeader.Generated)"></a>`public String withHeader(Seam.Module m, CHeader.Generated header)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#withHeader(dev.elide.myna.model.Seam.Module,dev.elide.myna.backend.CHeader.Generated)` `m · @NullMarked on package dev.elide.myna.backend` `header · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` The directives class embedding `header`, the `seam.h` that `CHeader` generated for exactly `m`: a generation passes the header it already wrote rather than building it a second time. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#withHeader(dev.elide.myna.model.Seam.Module,dev.elide.myna.backend.CHeader.Generated)`
Throws if `header` was generated for another module instance.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`header` `CHeader.Generated` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### pieces(String, int)
<a id="pieces(java.lang.String,int)"></a>`public static List<String> pieces(String text, int limit)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#pieces(java.lang.String,int)` `text · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Splits text into pieces of at most `limit` UTF-8 bytes, at line ends where a line fits and never inside a character. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#pieces(java.lang.String,int)`
Joined, the pieces are the text; there is always one.
Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### literal(String)
<a id="literal(java.lang.String)"></a>`public static String literal(String text)`. `Myna · dev.elide.myna.backend.NativeImageDirectives#literal(java.lang.String)` `text · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` A Java string literal of text, in ASCII. Cite: `dev/elide/myna/backend/NativeImageDirectives.html#literal(java.lang.String)`
Unicode escapes are used only above ASCII: javac translates them before lexing, so one may never spell a quote, a backslash or a line end.
Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
