---
title: "SimdNativeValueTape"
description: "Optional simdutf transcoding for bulk string materialization."
kind: "class"
id: "dev.elide.myna.values.SimdNativeValueTape"
module: "Myna"
---

# ◆ SimdNativeValueTape

[Myna](../../../../index.md) › [dev.elide.myna.values](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.values`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class SimdNativeValueTape extends NativeValueTape
```

Inheritance: `Object` > [`ValueTape`](ValueTape.md) > [`NativeValueTape`](NativeValueTape.md) > `SimdNativeValueTape`

Optional simdutf transcoding for bulk string materialization. Link the Rust myna-values bridge and the C++ runtime when using this class. Plain NativeValueTape remains usable without native helper symbols.

## Fields

### SIMD_THRESHOLD
<a id="SIMD_THRESHOLD"></a>`public static final int SIMD_THRESHOLD`. Conservative crossover; tune with the native fixture on deployment hardware. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#SIMD_THRESHOLD`
Constant value: `256`.

## Constructors

### SimdNativeValueTape(Pointer)
<a id="&lt;init&gt;(org.graalvm.word.Pointer)"></a>`public SimdNativeValueTape(Pointer descriptor)`. `Myna · dev.elide.myna.values.SimdNativeValueTape#<init>(org.graalvm.word.Pointer)` `descriptor · @NullMarked on package dev.elide.myna.values` Parameters: `descriptor` `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/SimdNativeValueTape.html#<init>(org.graalvm.word.Pointer)`

### SimdNativeValueTape(Pointer, int)
<a id="&lt;init&gt;(org.graalvm.word.Pointer,int)"></a>`public SimdNativeValueTape(Pointer descriptor, int threshold)`. `Myna · dev.elide.myna.values.SimdNativeValueTape#<init>(org.graalvm.word.Pointer,int)` `descriptor · @NullMarked on package dev.elide.myna.values` Select a crossover in UTF-8 bytes; zero uses SIMD for every nonempty external string. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#<init>(org.graalvm.word.Pointer,int)`
Parameters: `descriptor` `Pointer` (non-null, implied by @NullMarked on package dev.elide.myna.values).

## Methods

### simdThreshold()
<a id="simdThreshold()"></a>`public int simdThreshold()`. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#simdThreshold()`

### batchTextBytes()
<a id="batchTextBytes()"></a>`public long batchTextBytes()`. Required caller-buffer size for batch text conversion. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#batchTextBytes()`
ABI 3 and 4 only.

### copyBatchText(byte[], long[])
<a id="copyBatchText(byte[],long[])"></a>`public long copyBatchText(byte[] output, long[] table)`. `Myna · dev.elide.myna.values.SimdNativeValueTape#copyBatchText(byte[],long[])` `output · @NullMarked on package dev.elide.myna.values` `table · @NullMarked on package dev.elide.myna.values` Convert every string/key and decimal token into caller-owned packed storage. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#copyBatchText(byte[],long[])`
Each node uses three longs in table: byte offset, code-unit length, and packed native-endian encoding/reserved fields.
Use batchEncoding to read the latter.
Encoding 0 is non-text, 1 Latin-1, 2 UTF-16LE.
References are not expanded.
Errors leave both arrays unchanged.
No output buffer allocation occurs here.
Parameters: `output` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).
`table` `long[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### batchEncoding(long)
<a id="batchEncoding(long)"></a>`public static int batchEncoding(long packed)`. Cite: `dev/elide/myna/values/SimdNativeValueTape.html#batchEncoding(long)`

### decodeExternalUtf8(long, long, int)
<a id="decodeExternalUtf8(long,long,int)"></a>`protected String decodeExternalUtf8(long region, long start, int len)`. `Myna · dev.elide.myna.values.SimdNativeValueTape#decodeExternalUtf8(long,long,int)` `Returns · @NullMarked on package dev.elide.myna.values` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/SimdNativeValueTape.html#decodeExternalUtf8(long,long,int)`
Overrides `decodeExternalUtf8()`.

## Inherited members

- From class [`NativeValueTape`](NativeValueTape.md): [`bytes`](NativeValueTape.md#bytes), [`copyRegionBytes`](NativeValueTape.md#copyRegionBytes%28long,long,byte[],int,int%29), [`directoryCount`](NativeValueTape.md#directoryCount%28%29), [`directoryHash`](NativeValueTape.md#directoryHash%28long%29), [`directoryKeyOffset`](NativeValueTape.md#directoryKeyOffset%28long%29), [`readByte`](NativeValueTape.md#readByte%28long%29), [`readInt`](NativeValueTape.md#readInt%28long%29), [`readLong`](NativeValueTape.md#readLong%28long%29), [`readMetadata`](NativeValueTape.md#readMetadata%28long%29), [`readRegionByte`](NativeValueTape.md#readRegionByte%28long,long%29), [`rebind`](NativeValueTape.md#rebind%28org.graalvm.word.Pointer%29), [`regionAddress`](NativeValueTape.md#regionAddress%28long%29), [`regionLength`](NativeValueTape.md#regionLength%28long%29), [`writeDescriptor`](NativeValueTape.md#writeDescriptor%28org.graalvm.word.Pointer%29)
- From class [`ValueTape`](ValueTape.md): [`ABI_VERSION`](ValueTape.md#ABI_VERSION), [`ABI_VERSION_V4`](ValueTape.md#ABI_VERSION_V4), [`ALLOW_NON_FINITE`](ValueTape.md#ALLOW_NON_FINITE), [`ARRAY`](ValueTape.md#ARRAY), [`BOOL`](ValueTape.md#BOOL), [`DECIMAL`](ValueTape.md#DECIMAL), [`F64`](ValueTape.md#F64), [`I64`](ValueTape.md#I64), [`KIND_MASK`](ValueTape.md#KIND_MASK), [`NODE_SIZE`](ValueTape.md#NODE_SIZE), [`NULL`](ValueTape.md#NULL), [`OBJECT`](ValueTape.md#OBJECT), [`REF`](ValueTape.md#REF), [`REGION_TEXT`](ValueTape.md#REGION_TEXT), [`STRING`](ValueTape.md#STRING), [`U64`](ValueTape.md#U64), [`bits`](ValueTape.md#bits%28long%29), [`booleanValue`](ValueTape.md#booleanValue%28long%29), [`byteCount`](ValueTape.md#byteCount%28%29), [`copyStringUtf8`](ValueTape.md#copyStringUtf8%28long,byte[],int%29), [`decimalLongExact`](ValueTape.md#decimalLongExact%28long%29), [`decimalValue`](ValueTape.md#decimalValue%28long%29), [`doubleValue`](ValueTape.md#doubleValue%28long%29), [`find`](ValueTape.md#find%28long,byte[]%29), [`find`](ValueTape.md#find%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`first`](ValueTape.md#first%28long%29), [`flags`](ValueTape.md#flags%28%29), [`hashUtf8`](ValueTape.md#hashUtf8%28byte[]%29), [`isInlineText`](ValueTape.md#isInlineText%28long%29), [`keyMatches`](ValueTape.md#keyMatches%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`kindAt`](ValueTape.md#kindAt%28long%29), [`length`](ValueTape.md#length%28long%29), [`metadata`](ValueTape.md#metadata%28long%29), [`next`](ValueTape.md#next%28long%29), [`nodeCount`](ValueTape.md#nodeCount%28%29), [`numberText`](ValueTape.md#numberText%28long%29), [`referenceTarget`](ValueTape.md#referenceTarget%28long%29), [`resetDescriptor`](ValueTape.md#resetDescriptor%28long,long,int,int%29), [`signedValue`](ValueTape.md#signedValue%28long%29), [`stringByte`](ValueTape.md#stringByte%28long,long%29), [`stringEquals`](ValueTape.md#stringEquals%28long,byte[]%29), [`stringEquals`](ValueTape.md#stringEquals%28long,dev.elide.myna.values.ValueTape.Utf8Key%29), [`stringValue`](ValueTape.md#stringValue%28long%29), [`tag`](ValueTape.md#tag%28long%29), [`unsignedBits`](ValueTape.md#unsignedBits%28long%29), [`validate`](ValueTape.md#validate%28%29), [`version`](ValueTape.md#version%28%29)
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
