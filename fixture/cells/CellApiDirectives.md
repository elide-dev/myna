---
title: "CellApiDirectives"
description: "The C context of CellApi: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read."
kind: "class"
id: "fixture.cells.CellApiDirectives"
module: "Myna"
---

# ◆ CellApiDirectives

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApiDirectives implements CContext.Directives
```

Inheritance: `Object` > `CellApiDirectives`

Implements: `CContext.Directives`

The C context of [`CellApi`](CellApi.md): the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.

## Constructors

### CellApiDirectives()
<a id="&lt;init&gt;()"></a>`public CellApiDirectives()`. Creates the C directives for `CellApi`. Cite: `fixture/cells/CellApiDirectives.html#<init>()`

## Methods

### getHeaderFiles()
<a id="getHeaderFiles()"></a>`public List<String> getHeaderFiles()`. Returns the temporary `seam.h` header path. Cite: `fixture/cells/CellApiDirectives.html#getHeaderFiles()`
Returns `List<String>`: the header file list.
Overrides `getHeaderFiles()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `CContext.Directives`: `getLibraries`, `getLibraryPaths`, `getMacroDefinitions`, `getOptions`, `isInConfiguration`
