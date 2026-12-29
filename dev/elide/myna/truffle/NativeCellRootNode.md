---
title: "NativeCellRootNode"
description: "A language-independent root around one cell, so any Truffle language can call it through a call target."
kind: "class"
id: "dev.elide.myna.truffle.NativeCellRootNode"
module: "Myna"
---

# ◆ NativeCellRootNode

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeCellRootNode extends RootNode
```

Inheritance: `Object` > `Node` > `ExecutableNode` > `RootNode` > `NativeCellRootNode`

A language-independent root around one cell, so any Truffle language can call it through a call target. A language that exposes the cell as one of its own functions inlines this root into its call node, like any guest function.

## Constructors

### NativeCellRootNode(NativeCell)
<a id="&lt;init&gt;(dev.elide.myna.truffle.NativeCell)"></a>`public NativeCellRootNode(NativeCell cell)`. `Myna · dev.elide.myna.truffle.NativeCellRootNode#<init>(dev.elide.myna.truffle.NativeCell)` `cell · @NullMarked on package dev.elide.myna.truffle` Parameters: `cell` `NativeCell` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#<init>(dev.elide.myna.truffle.NativeCell)`

## Methods

### cell()
<a id="cell()"></a>`public NativeCell cell()`. `Myna · dev.elide.myna.truffle.NativeCellRootNode#cell()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `NativeCell` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#cell()`

### execute(VirtualFrame)
<a id="execute(com.oracle.truffle.api.frame.VirtualFrame)"></a>`public Object execute(VirtualFrame frame)`. `Myna · dev.elide.myna.truffle.NativeCellRootNode#execute(com.oracle.truffle.api.frame.VirtualFrame)` `frame · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Parameters: `frame` `VirtualFrame` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#execute(com.oracle.truffle.api.frame.VirtualFrame)`
Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Overrides `execute(com.oracle.truffle.api.frame.VirtualFrame)`.

### getName()
<a id="getName()"></a>`public String getName()`. `Myna · dev.elide.myna.truffle.NativeCellRootNode#getName()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#getName()`
Overrides `getName()`.

### isInternal()
<a id="isInternal()"></a>`public boolean isInternal()`. Overrides `isInternal()`. Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#isInternal()`

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.truffle.NativeCellRootNode#toString()` `Returns · @NullMarked on package dev.elide.myna.truffle` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellRootNode.html#toString()`
Overrides `toString()`.

## Inherited members

- From class `RootNode`: `call`, `cloneUninitialized`, `computeSize`, `copy`, `countsTowardsStackTraceLimit`, `createConstantNode`, `findAsynchronousFrames`, `findBytecodeIndex`, `findInstrumentableCallNode`, `getCallTarget`, `getFrameDescriptor`, `getParentFrameDescriptor`, `getQualifiedName`, `initializeCallTarget`, `isCaptureFramesForTrace`, `isCaptureFramesForTrace`, `isCaptureFramesForTrace`, `isCloneUninitializedSupported`, `isCloningAllowed`, `isInstrumentable`, `isSameFrame`, `isTrivial`, `prepareForAOT`, `prepareForCall`, `prepareForCompilation`, `prepareForInstrumentation`, `translateStackTraceElement`, `visitCloneableNodes`
- From class `ExecutableNode`: `getLanguage`, `getLanguageInfo`
- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
