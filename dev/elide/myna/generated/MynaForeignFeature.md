---
title: "MynaForeignFeature"
description: "Registers FFM descriptors and upcall targets of MynaFFM with Native Image."
kind: "class"
id: "dev.elide.myna.generated.MynaForeignFeature"
module: "Myna"
---

# ◆ MynaForeignFeature

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md).

```java
public final class MynaForeignFeature implements Feature
```

Inheritance: `Object` > `MynaForeignFeature`

Implements: `Feature`

Registers FFM descriptors and upcall targets of [`MynaFFM`](MynaFFM.md) with Native Image.

## Constructors

### MynaForeignFeature()
<a id="&lt;init&gt;()"></a>`public MynaForeignFeature()`. Creates the Native Image feature. Cite: `dev/elide/myna/generated/MynaForeignFeature.html#<init>()`

## Methods

### duringSetup(Feature.DuringSetupAccess)
<a id="duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)"></a>`public void duringSetup(Feature.DuringSetupAccess access)`. Registers FFM downcalls, upcalls and initialization rules. Cite: `dev/elide/myna/generated/MynaForeignFeature.html#duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`
Parameters: `access` `Feature.DuringSetupAccess`: the hosted setup access.
Overrides `duringSetup(org.graalvm.nativeimage.hosted.Feature.DuringSetupAccess)`.

### beforeAnalysis(Feature.BeforeAnalysisAccess)
<a id="beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)"></a>`public void beforeAnalysis(Feature.BeforeAnalysisAccess access)`. Registers reachability handlers for receiver-bound direct upcalls. Cite: `dev/elide/myna/generated/MynaForeignFeature.html#beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`
Parameters: `access` `Feature.BeforeAnalysisAccess`: the hosted analysis access.
Overrides `beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `Feature`: `afterAnalysis`, `afterCompilation`, `afterHeapLayout`, `afterImageWrite`, `afterRegistration`, `beforeCompilation`, `beforeHeapLayout`, `beforeImageWrite`, `beforeUniverseBuilding`, `cleanup`, `duringAnalysis`, `getDescription`, `getRequiredFeatures`, `getURL`, `isInConfiguration`, `onAnalysisExit`, `onRegistration`
