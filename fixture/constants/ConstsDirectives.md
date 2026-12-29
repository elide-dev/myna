---
title: "ConstsDirectives"
description: "The C context of Consts: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read."
kind: "class"
id: "fixture.constants.ConstsDirectives"
module: "Myna"
---

# ◆ ConstsDirectives

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md).

```java
public final class ConstsDirectives implements CContext.Directives
```

Inheritance: `Object` > `ConstsDirectives`

Implements: `CContext.Directives`

The C context of [`Consts`](Consts.md): the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.

## Constructors

### ConstsDirectives()
<a id="&lt;init&gt;()"></a>`public ConstsDirectives()`. Creates the C directives for `Consts`. Cite: `fixture/constants/ConstsDirectives.html#<init>()`

## Methods

### getHeaderFiles()
<a id="getHeaderFiles()"></a>`public List<String> getHeaderFiles()`. Returns the temporary `seam.h` header path. Cite: `fixture/constants/ConstsDirectives.html#getHeaderFiles()`
Returns `List<String>`: the header file list.
Overrides `getHeaderFiles()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `CContext.Directives`: `getLibraries`, `getLibraryPaths`, `getMacroDefinitions`, `getOptions`, `isInConfiguration`
