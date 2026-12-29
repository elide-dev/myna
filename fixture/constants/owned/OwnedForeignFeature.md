---
title: "OwnedForeignFeature"
description: "Registers FFM descriptors and upcall targets of OwnedFFM with Native Image."
kind: "class"
id: "fixture.constants.owned.OwnedForeignFeature"
module: "Myna"
---

# ◆ OwnedForeignFeature

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md).

```java
public final class OwnedForeignFeature implements Feature
```

Inheritance: `Object` > `OwnedForeignFeature`

Implements: `Feature`

Registers FFM descriptors and upcall targets of [`OwnedFFM`](OwnedFFM.md) with Native Image.

## Constructors

### OwnedForeignFeature()
<a id="&lt;init&gt;()"></a>`public OwnedForeignFeature()`. Creates the Native Image feature. Cite: `fixture/constants/owned/OwnedForeignFeature.html#<init>()`

## Methods

### duringSetup(Feature.DuringSetupAccess)
<a id="duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)"></a>`public void duringSetup(Feature.DuringSetupAccess access)`. Registers FFM downcalls, upcalls and initialization rules. Cite: `fixture/constants/owned/OwnedForeignFeature.html#duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`
Parameters: `access` `Feature.DuringSetupAccess`: the hosted setup access.
Overrides `duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `Feature`: `afterAnalysis`, `afterCompilation`, `afterHeapLayout`, `afterImageWrite`, `afterRegistration`, `beforeAnalysis`, `beforeCompilation`, `beforeHeapLayout`, `beforeImageWrite`, `beforeUniverseBuilding`, `cleanup`, `duringAnalysis`, `getDescription`, `getRequiredFeatures`, `getURL`, `isInConfiguration`, `onAnalysisExit`, `onRegistration`
