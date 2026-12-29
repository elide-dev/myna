---
title: "UpcallBytes"
description: "Read-only guest bytes valid only on the calling thread while the callback is running."
kind: "class"
id: "dev.elide.myna.truffle.UpcallBytes"
module: "Myna"
---

# ◆ UpcallBytes

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class UpcallBytes implements TruffleObject
```

Inheritance: `Object` > `UpcallBytes`

Implements: `TruffleObject`

Read-only guest bytes valid only on the calling thread while the callback is running.

## Methods

### copy()
<a id="copy()"></a>`public byte[] copy()`. `Myna · dev.elide.myna.truffle.UpcallBytes#copy()` `Returns · @NullMarked on package dev.elide.myna.truffle` Explicitly copy the data to keep beyond this call. Cite: `dev/elide/myna/truffle/UpcallBytes.html#copy()`
Returns `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
