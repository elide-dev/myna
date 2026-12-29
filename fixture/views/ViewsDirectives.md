---
title: "ViewsDirectives"
description: "The C context of Views: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read."
kind: "class"
id: "fixture.views.ViewsDirectives"
module: "Myna"
---

# ◆ ViewsDirectives

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.views`](index.md).

```java
public final class ViewsDirectives implements CContext.Directives
```

Inheritance: `Object` > `ViewsDirectives`

Implements: `CContext.Directives`

The C context of [`Views`](Views.md): the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.

## Constructors

### ViewsDirectives()
<a id="&lt;init&gt;()"></a>`public ViewsDirectives()`. Creates the C directives for `Views`. Cite: `fixture/views/ViewsDirectives.html#<init>()`

## Methods

### getHeaderFiles()
<a id="getHeaderFiles()"></a>`public List<String> getHeaderFiles()`. Returns the temporary `seam.h` header path. Cite: `fixture/views/ViewsDirectives.html#getHeaderFiles()`
Returns `List<String>`: the header file list.
Overrides `getHeaderFiles()`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `CContext.Directives`: `getLibraries`, `getLibraryPaths`, `getMacroDefinitions`, `getOptions`, `isInConfiguration`
