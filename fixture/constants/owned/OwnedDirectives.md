---
title: "OwnedDirectives"
description: "The C context of Owned: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read."
kind: "class"
id: "fixture.constants.owned.OwnedDirectives"
module: "Myna"
---

# ◆ OwnedDirectives

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md).

```java
public final class OwnedDirectives implements CContext.Directives
```

Inheritance: `Object` > `OwnedDirectives`

Implements: `CContext.Directives`

The C context of [`Owned`](Owned.md): the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.

## Constructors

### OwnedDirectives()
<a id="&lt;init&gt;()"></a>`public OwnedDirectives()`. Creates the C directives for `Owned`. Cite: `fixture/constants/owned/OwnedDirectives.html#<init>()`

## Methods

### getHeaderFiles()
<a id="getHeaderFiles()"></a>`public List<String> getHeaderFiles()`. Returns the temporary `seam.h` header path. Cite: `fixture/constants/owned/OwnedDirectives.html#getHeaderFiles()`
Returns `List<String>`: the header file list.
Overrides `getHeaderFiles()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `CContext.Directives`: `getLibraries`, `getLibraryPaths`, `getMacroDefinitions`, `getOptions`, `isInConfiguration`
