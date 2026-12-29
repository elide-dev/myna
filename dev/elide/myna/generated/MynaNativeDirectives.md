---
title: "MynaNativeDirectives"
description: "The C context of MynaNative: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read."
kind: "class"
id: "dev.elide.myna.generated.MynaNativeDirectives"
module: "Myna"
---

# ◆ MynaNativeDirectives

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md).

```java
public final class MynaNativeDirectives implements CContext.Directives
```

Inheritance: `Object` > `MynaNativeDirectives`

Implements: `CContext.Directives`

The C context of [`MynaNative`](MynaNative.md): the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.

## Constructors

### MynaNativeDirectives()
<a id="&lt;init&gt;()"></a>`public MynaNativeDirectives()`. Creates the C directives for `MynaNative`. Cite: `dev/elide/myna/generated/MynaNativeDirectives.html#<init>()`

## Methods

### getHeaderFiles()
<a id="getHeaderFiles()"></a>`public List<String> getHeaderFiles()`. Returns the temporary `seam.h` header path. Cite: `dev/elide/myna/generated/MynaNativeDirectives.html#getHeaderFiles()`
Returns `List<String>`: the header file list.
Overrides `getHeaderFiles()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `CContext.Directives`: `getLibraries`, `getLibraryPaths`, `getMacroDefinitions`, `getOptions`, `isInConfiguration`
