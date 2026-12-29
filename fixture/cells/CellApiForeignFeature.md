---
title: "CellApiForeignFeature"
description: "Registers FFM descriptors and upcall targets of CellApiFFM with Native Image."
kind: "class"
id: "fixture.cells.CellApiForeignFeature"
module: "Myna"
---

# ◆ CellApiForeignFeature

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApiForeignFeature implements Feature
```

Inheritance: `Object` > `CellApiForeignFeature`

Implements: `Feature`

Registers FFM descriptors and upcall targets of [`CellApiFFM`](CellApiFFM.md) with Native Image.

## Constructors

### CellApiForeignFeature()
<a id="&lt;init&gt;()"></a>`public CellApiForeignFeature()`. Creates the Native Image feature. Cite: `fixture/cells/CellApiForeignFeature.html#<init>()`

## Methods

### duringSetup(Feature.DuringSetupAccess)
<a id="duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)"></a>`public void duringSetup(Feature.DuringSetupAccess access)`. Registers FFM downcalls, upcalls and initialization rules. Cite: `fixture/cells/CellApiForeignFeature.html#duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`
Parameters: `access` `Feature.DuringSetupAccess`: the hosted setup access.
Overrides `duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `Feature`: `afterAnalysis`, `afterCompilation`, `afterHeapLayout`, `afterImageWrite`, `afterRegistration`, `beforeAnalysis`, `beforeCompilation`, `beforeHeapLayout`, `beforeImageWrite`, `beforeUniverseBuilding`, `cleanup`, `duringAnalysis`, `getDescription`, `getRequiredFeatures`, `getURL`, `isInConfiguration`, `onAnalysisExit`, `onRegistration`
