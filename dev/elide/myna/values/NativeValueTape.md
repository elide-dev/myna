---
title: "NativeValueTape"
description: "Direct SVM loads from a native-owned value tape, with no per-node native calls."
kind: "class"
id: "dev.elide.myna.values.NativeValueTape"
module: "Myna"
---

# ◆ NativeValueTape

[Myna](../../../../index.md) › [dev.elide.myna.values](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.values`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public class NativeValueTape extends ValueTape
```

Inheritance: `Object` > [`ValueTape`](ValueTape.md) > `NativeValueTape`

Direct SVM loads from a native-owned value tape, with no per-node native calls. A single reader object covers the whole tree and may be rebound between messages. This reader is thread-confined. The native owner must keep the descriptor (88 bytes for v4, 56 for v3, 40 for v2, aligned to 8), nodes, and bytes live and immutable while constructing this reader; nodes, bytes, region table, and referenced regions must remain so for its entire use. Extents must describe real allocations. This class does not retain the owner.

## Fields

### bytes
<a id="bytes"></a>`protected Pointer bytes`. `Myna · dev.elide.myna.values.NativeValueTape#bytes` `@NullMarked on package dev.elide.myna.values` Value (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/NativeValueTape.html#bytes`

## Constructors

### NativeValueTape(Pointer)
<a id="&lt;init&gt;(org.graalvm.word.Pointer)"></a>`public NativeValueTape(Pointer descriptor)`. `Myna · dev.elide.myna.values.NativeValueTape#<init>(org.graalvm.word.Pointer)` `descriptor · @NullMarked on package dev.elide.myna.values` Parameters: `descriptor` `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/NativeValueTape.html#<init>(org.graalvm.word.Pointer)`

## Methods

### rebind(Pointer)
<a id="rebind(org.graalvm.word.Pointer)"></a>`public final void rebind(Pointer descriptor)`. `Myna · dev.elide.myna.values.NativeValueTape#rebind(org.graalvm.word.Pointer)` `descriptor · @NullMarked on package dev.elide.myna.values` Reuse this thread-confined reader. Cite: `dev/elide/myna/values/NativeValueTape.html#rebind(org.graalvm.word.Pointer)`
The previous owner can be released after successful rebinding.
Invalid descriptor fields leave the previous binding intact.
The new allocations must already be live and have trustworthy extents.
This checks the descriptor, not every node; validate() is an explicit scan.
Parameters: `descriptor` `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### writeDescriptor(Pointer)
<a id="writeDescriptor(org.graalvm.word.Pointer)"></a>`protected final void writeDescriptor(Pointer target)`. `Myna · dev.elide.myna.values.NativeValueTape#writeDescriptor(org.graalvm.word.Pointer)` `target · @NullMarked on package dev.elide.myna.values` Write a temporary descriptor from the current binding; no owner descriptor is retained. Cite: `dev/elide/myna/values/NativeValueTape.html#writeDescriptor(org.graalvm.word.Pointer)`
Parameters: `target` `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### directoryCount()
<a id="directoryCount()"></a>`protected long directoryCount()`. Overrides `directoryCount()`. Cite: `dev/elide/myna/values/NativeValueTape.html#directoryCount()`

### directoryHash(long)
<a id="directoryHash(long)"></a>`protected int directoryHash(long index)`. Overrides `directoryHash()`. Cite: `dev/elide/myna/values/NativeValueTape.html#directoryHash(long)`

### directoryKeyOffset(long)
<a id="directoryKeyOffset(long)"></a>`protected long directoryKeyOffset(long index)`. Overrides `directoryKeyOffset()`. Cite: `dev/elide/myna/values/NativeValueTape.html#directoryKeyOffset(long)`

### readMetadata(long)
<a id="readMetadata(long)"></a>`protected int readMetadata(long node)`. Overrides `readMetadata()`. Cite: `dev/elide/myna/values/NativeValueTape.html#readMetadata(long)`

### regionLength(long)
<a id="regionLength(long)"></a>`protected long regionLength(long region)`. Overrides `regionLength()`. Cite: `dev/elide/myna/values/NativeValueTape.html#regionLength(long)`

### regionAddress(long)
<a id="regionAddress(long)"></a>`protected final Pointer regionAddress(long region)`. `Myna · dev.elide.myna.values.NativeValueTape#regionAddress(long)` `Returns · @NullMarked on package dev.elide.myna.values` Returns `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/NativeValueTape.html#regionAddress(long)`

### copyRegionBytes(long, long, …)
<a id="copyRegionBytes(long,long,byte[],int,int)"></a>`protected void copyRegionBytes(long region, long start, byte[] output, int offset, int len)`. `Myna · dev.elide.myna.values.NativeValueTape#copyRegionBytes(long,long,byte[],int,int)` `output · @NullMarked on package dev.elide.myna.values` Called only after source and destination extents have been checked. Cite: `dev/elide/myna/values/NativeValueTape.html#copyRegionBytes(long,long,byte[],int,int)`
Description copied from `copyRegionBytes()`.
Parameters: `output` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).
Overrides `copyRegionBytes()`.

### readRegionByte(long, long)
<a id="readRegionByte(long,long)"></a>`protected byte readRegionByte(long region, long offset)`. Overrides `readRegionByte()`. Cite: `dev/elide/myna/values/NativeValueTape.html#readRegionByte(long,long)`

### readInt(long)
<a id="readInt(long)"></a>`protected int readInt(long offset)`. Overrides `readInt()`. Cite: `dev/elide/myna/values/NativeValueTape.html#readInt(long)`

### readLong(long)
<a id="readLong(long)"></a>`protected long readLong(long offset)`. Overrides `readLong()`. Cite: `dev/elide/myna/values/NativeValueTape.html#readLong(long)`

### readByte(long)
<a id="readByte(long)"></a>`protected byte readByte(long offset)`. Overrides `readByte()`. Cite: `dev/elide/myna/values/NativeValueTape.html#readByte(long)`

## Inherited members

- From class [`ValueTape`](ValueTape.md): [`ABI_VERSION`](ValueTape.md#ABI_VERSION), [`ABI_VERSION_V4`](ValueTape.md#ABI_VERSION_V4), [`ALLOW_NON_FINITE`](ValueTape.md#ALLOW_NON_FINITE), [`ARRAY`](ValueTape.md#ARRAY), [`BOOL`](ValueTape.md#BOOL), [`DECIMAL`](ValueTape.md#DECIMAL), [`F64`](ValueTape.md#F64), [`I64`](ValueTape.md#I64), [`KIND_MASK`](ValueTape.md#KIND_MASK), [`NODE_SIZE`](ValueTape.md#NODE_SIZE), [`NULL`](ValueTape.md#NULL), [`OBJECT`](ValueTape.md#OBJECT), [`REF`](ValueTape.md#REF), [`REGION_TEXT`](ValueTape.md#REGION_TEXT), [`STRING`](ValueTape.md#STRING), [`U64`](ValueTape.md#U64), [`bits`](ValueTape.md#bits%28long%29), [`booleanValue`](ValueTape.md#booleanValue%28long%29), [`byteCount`](ValueTape.md#byteCount%28%29), [`copyStringUtf8`](ValueTape.md#copyStringUtf8%28long,byte[],int%29), [`decimalLongExact`](ValueTape.md#decimalLongExact%28long%29), [`decimalValue`](ValueTape.md#decimalValue%28long%29), [`decodeExternalUtf8`](ValueTape.md#decodeExternalUtf8%28long,long,int%29), [`doubleValue`](ValueTape.md#doubleValue%28long%29), [`find`](ValueTape.md#find%28long,byte[]%29), [`find`](ValueTape.md#find%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`first`](ValueTape.md#first%28long%29), [`flags`](ValueTape.md#flags%28%29), [`hashUtf8`](ValueTape.md#hashUtf8%28byte[]%29), [`isInlineText`](ValueTape.md#isInlineText%28long%29), [`keyMatches`](ValueTape.md#keyMatches%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`kindAt`](ValueTape.md#kindAt%28long%29), [`length`](ValueTape.md#length%28long%29), [`metadata`](ValueTape.md#metadata%28long%29), [`next`](ValueTape.md#next%28long%29), [`nodeCount`](ValueTape.md#nodeCount%28%29), [`numberText`](ValueTape.md#numberText%28long%29), [`referenceTarget`](ValueTape.md#referenceTarget%28long%29), [`resetDescriptor`](ValueTape.md#resetDescriptor%28long,long,int,int%29), [`signedValue`](ValueTape.md#signedValue%28long%29), [`stringByte`](ValueTape.md#stringByte%28long,long%29), [`stringEquals`](ValueTape.md#stringEquals%28long,byte[]%29), [`stringEquals`](ValueTape.md#stringEquals%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`stringValue`](ValueTape.md#stringValue%28long%29), [`tag`](ValueTape.md#tag%28long%29), [`unsignedBits`](ValueTape.md#unsignedBits%28long%29), [`validate`](ValueTape.md#validate%28%29), [`version`](ValueTape.md#version%28%29)
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
