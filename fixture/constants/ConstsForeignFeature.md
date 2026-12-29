---
title: "ConstsForeignFeature"
description: "Registers FFM descriptors and upcall targets of ConstsFFM with Native Image."
kind: "class"
id: "fixture.constants.ConstsForeignFeature"
module: "Myna"
---

# ◆ ConstsForeignFeature

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md).

```java
public final class ConstsForeignFeature implements Feature
```

Inheritance: `Object` > `ConstsForeignFeature`

Implements: `Feature`

Registers FFM descriptors and upcall targets of [`ConstsFFM`](ConstsFFM.md) with Native Image.

## Constructors

### ConstsForeignFeature()
<a id="&lt;init&gt;()"></a>`public ConstsForeignFeature()`. Creates the Native Image feature. Cite: `fixture/constants/ConstsForeignFeature.html#<init>()`

## Methods

### duringSetup(Feature.DuringSetupAccess)
<a id="duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)"></a>`public void duringSetup(Feature.DuringSetupAccess access)`. Registers FFM downcalls, upcalls and initialization rules. Cite: `fixture/constants/ConstsForeignFeature.html#duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`
Parameters: `access` `Feature.DuringSetupAccess`: the hosted setup access.
Overrides `duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`.

### beforeAnalysis(Feature.BeforeAnalysisAccess)
<a id="beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)"></a>`public void beforeAnalysis(Feature.BeforeAnalysisAccess access)`. Registers reachability handlers for receiver-bound direct upcalls. Cite: `fixture/constants/ConstsForeignFeature.html#beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`
Parameters: `access` `Feature.BeforeAnalysisAccess`: the hosted analysis access.
Overrides `beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `Feature`: `afterAnalysis`, `afterCompilation`, `afterHeapLayout`, `afterImageWrite`, `afterRegistration`, `beforeCompilation`, `beforeHeapLayout`, `beforeImageWrite`, `beforeUniverseBuilding`, `cleanup`, `duringAnalysis`, `getDescription`, `getRequiredFeatures`, `getURL`, `isInConfiguration`, `onAnalysisExit`, `onRegistration`
