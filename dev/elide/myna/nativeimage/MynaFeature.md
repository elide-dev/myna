---
title: "MynaFeature"
description: "Explicit descriptor export during image building; no inferred compiler facts in v1."
kind: "class"
id: "dev.elide.myna.nativeimage.MynaFeature"
module: "Myna"
---

# ◆ MynaFeature

[Myna](../../../../index.md) › [dev.elide.myna.nativeimage](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.nativeimage`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class MynaFeature implements Feature
```

Inheritance: `Object` > `MynaFeature`

Implements: `Feature`

Explicit descriptor export during image building; no inferred compiler facts in v1.

## Constructors

### MynaFeature()
<a id="&lt;init&gt;()"></a>`public MynaFeature()`. Declared by the compiler. Creates a new MynaFeature instance. Cite: `dev/elide/myna/nativeimage/MynaFeature.html#<init>()`

## Methods

### beforeAnalysis(Feature.BeforeAnalysisAccess)
<a id="beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)"></a>`public void beforeAnalysis(Feature.BeforeAnalysisAccess access)`. `Myna · dev.elide.myna.nativeimage.MynaFeature#beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)` `access · @NullMarked on package dev.elide.myna.nativeimage` Parameters: `access` `Feature.BeforeAnalysisAccess` (non-null, implied by @NullMarked on package dev.elide.myna.nativeimage). Cite: `dev/elide/myna/nativeimage/MynaFeature.html#beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`
Overrides `beforeAnalysis(org.graalvm.nativeimage.hosted.Feature.BeforeAnalysisAccess)`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
- From interface `Feature`: `afterAnalysis`, `afterCompilation`, `afterHeapLayout`, `afterImageWrite`, `afterRegistration`, `beforeCompilation`, `beforeHeapLayout`, `beforeImageWrite`, `beforeUniverseBuilding`, `cleanup`, `duringAnalysis`, `duringSetup`, `getDescription`, `getRequiredFeatures`, `getURL`, `isInConfiguration`, `onAnalysisExit`, `onRegistration`
