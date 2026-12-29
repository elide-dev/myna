---
title: "UpcallValues"
description: "Host adapters for explicitly declared callback pointers."
kind: "class"
id: "dev.elide.myna.truffle.UpcallValues"
module: "Myna"
---

# ◆ UpcallValues

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class UpcallValues
```

Inheritance: `Object` > `UpcallValues`

Host adapters for explicitly declared callback pointers. The native caller guarantees each extent. Only the called guest sees these conversions, never the ordinary ABI bindings.

## Methods

### text(long, long)
<a id="text(long,long)"></a>`public static TruffleString text(long address, long length)`. `Myna · dev.elide.myna.truffle.UpcallValues#text(long,long)` `Returns · @NullMarked on package dev.elide.myna.truffle` Text must be valid UTF-8. Cite: `dev/elide/myna/truffle/UpcallValues.html#text(long,long)`
The guest can retain the resulting immutable copy.
Returns `TruffleString` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### bytes(long, long, Arena)
<a id="bytes(long,long,java.lang.foreign.Arena)"></a>`public static UpcallBytes bytes(long address, long length, Arena scope)`. `Myna · dev.elide.myna.truffle.UpcallValues#bytes(long,long,java.lang.foreign.Arena)` `scope · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Parameters: `scope` `Arena` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/UpcallValues.html#bytes(long,long,java.lang.foreign.Arena)`
Returns `UpcallBytes` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### value(long, Arena)
<a id="value(long,java.lang.foreign.Arena)"></a>`public static Object value(long address, Arena scope)`. `Myna · dev.elide.myna.truffle.UpcallValues#value(long,java.lang.foreign.Arena)` `scope · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` One {tag, bits, data, length} record. Cite: `dev/elide/myna/truffle/UpcallValues.html#value(long,java.lang.foreign.Arena)`
Each word is 64 bits.
Parameters: `scope` `Arena` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### values(long, long, Arena)
<a id="values(long,long,java.lang.foreign.Arena)"></a>`public static Object[] values(long address, long count, Arena scope)`. `Myna · dev.elide.myna.truffle.UpcallValues#values(long,long,java.lang.foreign.Arena)` `scope · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Parameters: `scope` `Arena` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/UpcallValues.html#values(long,long,java.lang.foreign.Arena)`
Returns `Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### write(long, Object, Arena)
<a id="write(long,java.lang.Object,java.lang.foreign.Arena)"></a>`public static void write(long address, Object result, Arena owner)`. `Myna · dev.elide.myna.truffle.UpcallValues#write(long,java.lang.Object,java.lang.foreign.Arena)` `result · @NullMarked on package dev.elide.myna.truffle` `owner · @NullMarked on package dev.elide.myna.truffle` Copy the payload before publishing a result. Cite: `dev/elide/myna/truffle/UpcallValues.html#write(long,java.lang.Object,java.lang.foreign.Arena)`
The caller keeps owner open through native use.
Parameters: `result` `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`owner` `Arena` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
