---
title: "ValueTape"
description: "Read-only access to Myna value ABI v2, v3, and v4."
kind: "abstract class"
id: "dev.elide.myna.values.ValueTape"
module: "Myna"
---

# ◆ ValueTape

[Myna](../../../../index.md) › [dev.elide.myna.values](index.md) · Every page: [llms.txt](../../../../llms.txt)

Abstract class in [`dev.elide.myna.values`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public abstract class ValueTape
```

Inheritance: `Object` > `ValueTape`

Read-only access to Myna value ABI v2, v3, and v4. Node indexes replace per-value wrappers. The caller must keep the backing storage alive and immutable for every read. Implementations must bounds-check their backing allocation at construction.

## Nested types

- [`ValueTape.Utf8Key`](ValueTape.Utf8Key.md) (class): A prepared key avoids repacking short field names on every lookup.

## Fields

### ABI_VERSION
<a id="ABI_VERSION"></a>`public static final int ABI_VERSION`. Constant value: `3`. Cite: `dev/elide/myna/values/ValueTape.html#ABI_VERSION`

### ABI_VERSION_V4
<a id="ABI_VERSION_V4"></a>`public static final int ABI_VERSION_V4`. Constant value: `4`. Cite: `dev/elide/myna/values/ValueTape.html#ABI_VERSION_V4`

### ALLOW_NON_FINITE
<a id="ALLOW_NON_FINITE"></a>`public static final int ALLOW_NON_FINITE`. Descriptor flag permitting non-finite binary F64 values, not decimal tokens. Cite: `dev/elide/myna/values/ValueTape.html#ALLOW_NON_FINITE`
Constant value: `1`.

### NULL
<a id="NULL"></a>`public static final int NULL`. Constant value: `0`. Cite: `dev/elide/myna/values/ValueTape.html#NULL`

### BOOL
<a id="BOOL"></a>`public static final int BOOL`. Constant value: `1`. Cite: `dev/elide/myna/values/ValueTape.html#BOOL`

### I64
<a id="I64"></a>`public static final int I64`. Constant value: `2`. Cite: `dev/elide/myna/values/ValueTape.html#I64`

### U64
<a id="U64"></a>`public static final int U64`. Constant value: `3`. Cite: `dev/elide/myna/values/ValueTape.html#U64`

### F64
<a id="F64"></a>`public static final int F64`. Constant value: `4`. Cite: `dev/elide/myna/values/ValueTape.html#F64`

### STRING
<a id="STRING"></a>`public static final int STRING`. Constant value: `5`. Cite: `dev/elide/myna/values/ValueTape.html#STRING`

### ARRAY
<a id="ARRAY"></a>`public static final int ARRAY`. Constant value: `6`. Cite: `dev/elide/myna/values/ValueTape.html#ARRAY`

### OBJECT
<a id="OBJECT"></a>`public static final int OBJECT`. Constant value: `7`. Cite: `dev/elide/myna/values/ValueTape.html#OBJECT`

### DECIMAL
<a id="DECIMAL"></a>`public static final int DECIMAL`. Constant value: `8`. Cite: `dev/elide/myna/values/ValueTape.html#DECIMAL`

### REF
<a id="REF"></a>`public static final int REF`. Constant value: `9`. Cite: `dev/elide/myna/values/ValueTape.html#REF`

### REGION_TEXT
<a id="REGION_TEXT"></a>`public static final int REGION_TEXT`. Constant value: `256`. Cite: `dev/elide/myna/values/ValueTape.html#REGION_TEXT`

### KIND_MASK
<a id="KIND_MASK"></a>`public static final int KIND_MASK`. Constant value: `255`. Cite: `dev/elide/myna/values/ValueTape.html#KIND_MASK`

### NODE_SIZE
<a id="NODE_SIZE"></a>`public static final int NODE_SIZE`. Constant value: `24`. Cite: `dev/elide/myna/values/ValueTape.html#NODE_SIZE`

## Constructors

### ValueTape(long, long)
<a id="&lt;init&gt;(long,long)"></a>`protected ValueTape(long nodeCount, long byteCount)`. Cite: `dev/elide/myna/values/ValueTape.html#<init>(long,long)`

### ValueTape(long, long, int)
<a id="&lt;init&gt;(long,long,int)"></a>`protected ValueTape(long nodeCount, long byteCount, int version)`. Cite: `dev/elide/myna/values/ValueTape.html#<init>(long,long,int)`

### ValueTape(long, long, …)
<a id="&lt;init&gt;(long,long,int,int)"></a>`protected ValueTape(long nodeCount, long byteCount, int version, int flags)`. Cite: `dev/elide/myna/values/ValueTape.html#<init>(long,long,int,int)`

## Methods

### resetDescriptor(long, long, …)
<a id="resetDescriptor(long,long,int,int)"></a>`protected final void resetDescriptor(long nodeCount, long byteCount, int version, int flags)`. Thread-confined rebinding: validate all descriptor fields before committing. Cite: `dev/elide/myna/values/ValueTape.html#resetDescriptor(long,long,int,int)`

### readInt(long)
<a id="readInt(long)"></a>`protected abstract int readInt(long nodeByteOffset)`. Cite: `dev/elide/myna/values/ValueTape.html#readInt(long)`

### readLong(long)
<a id="readLong(long)"></a>`protected abstract long readLong(long nodeByteOffset)`. Cite: `dev/elide/myna/values/ValueTape.html#readLong(long)`

### readByte(long)
<a id="readByte(long)"></a>`protected abstract byte readByte(long byteOffset)`. Cite: `dev/elide/myna/values/ValueTape.html#readByte(long)`

### nodeCount()
<a id="nodeCount()"></a>`public final long nodeCount()`. Cite: `dev/elide/myna/values/ValueTape.html#nodeCount()`

### byteCount()
<a id="byteCount()"></a>`public final long byteCount()`. Cite: `dev/elide/myna/values/ValueTape.html#byteCount()`

### flags()
<a id="flags()"></a>`public final int flags()`. Cite: `dev/elide/myna/values/ValueTape.html#flags()`

### version()
<a id="version()"></a>`public final int version()`. Cite: `dev/elide/myna/values/ValueTape.html#version()`

### kindAt(long)
<a id="kindAt(long)"></a>`public final int kindAt(long node)`. Checked kind accessor with its own bounds and tag validation. Cite: `dev/elide/myna/values/ValueTape.html#kindAt(long)`

### referenceTarget(long)
<a id="referenceTarget(long)"></a>`public final long referenceTarget(long node)`. Explicit reference access; never expands aliases or allocates a value tree. Cite: `dev/elide/myna/values/ValueTape.html#referenceTarget(long)`

### directoryCount()
<a id="directoryCount()"></a>`protected long directoryCount()`. Cite: `dev/elide/myna/values/ValueTape.html#directoryCount()`

### directoryHash(long)
<a id="directoryHash(long)"></a>`protected int directoryHash(long index)`. Cite: `dev/elide/myna/values/ValueTape.html#directoryHash(long)`

### directoryKeyOffset(long)
<a id="directoryKeyOffset(long)"></a>`protected long directoryKeyOffset(long index)`. Cite: `dev/elide/myna/values/ValueTape.html#directoryKeyOffset(long)`

### readMetadata(long)
<a id="readMetadata(long)"></a>`protected int readMetadata(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#readMetadata(long)`

### metadata(long)
<a id="metadata(long)"></a>`public final int metadata(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#metadata(long)`

### tag(long)
<a id="tag(long)"></a>`public final int tag(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#tag(long)`

### isInlineText(long)
<a id="isInlineText(long)"></a>`public final boolean isInlineText(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#isInlineText(long)`

### regionLength(long)
<a id="regionLength(long)"></a>`protected long regionLength(long region)`. Cite: `dev/elide/myna/values/ValueTape.html#regionLength(long)`

### readRegionByte(long, long)
<a id="readRegionByte(long,long)"></a>`protected byte readRegionByte(long region, long offset)`. Cite: `dev/elide/myna/values/ValueTape.html#readRegionByte(long,long)`

### length(long)
<a id="length(long)"></a>`public final long length(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#length(long)`

### bits(long)
<a id="bits(long)"></a>`public final long bits(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#bits(long)`

### next(long)
<a id="next(long)"></a>`public final long next(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#next(long)`

### booleanValue(long)
<a id="booleanValue(long)"></a>`public final boolean booleanValue(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#booleanValue(long)`

### signedValue(long)
<a id="signedValue(long)"></a>`public final long signedValue(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#signedValue(long)`

### unsignedBits(long)
<a id="unsignedBits(long)"></a>`public final long unsignedBits(long node)`. Preserves all 64 bits; use Long.compareUnsigned/toUnsignedString as appropriate. Cite: `dev/elide/myna/values/ValueTape.html#unsignedBits(long)`

### doubleValue(long)
<a id="doubleValue(long)"></a>`public final double doubleValue(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#doubleValue(long)`

### stringByte(long, long)
<a id="stringByte(long,long)"></a>`public final byte stringByte(long node, long index)`. Cite: `dev/elide/myna/values/ValueTape.html#stringByte(long,long)`

### copyStringUtf8(long, byte[], int)
<a id="copyStringUtf8(long,byte[],int)"></a>`public final int copyStringUtf8(long node, byte[] output, int outputOffset)`. `Myna · dev.elide.myna.values.ValueTape#copyStringUtf8(long,byte[],int)` `output · @NullMarked on package dev.elide.myna.values` Copy into caller-owned reusable UTF-8 storage, without allocating. Cite: `dev/elide/myna/values/ValueTape.html#copyStringUtf8(long,byte[],int)`
Parameters: `output` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### stringValue(long)
<a id="stringValue(long)"></a>`public final String stringValue(long node)`. `Myna · dev.elide.myna.values.ValueTape#stringValue(long)` `Returns · @NullMarked on package dev.elide.myna.values` Allocates only when the caller explicitly asks for a Java String. Cite: `dev/elide/myna/values/ValueTape.html#stringValue(long)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### decodeExternalUtf8(long, long, int)
<a id="decodeExternalUtf8(long,long,int)"></a>`protected String decodeExternalUtf8(long region, long start, int len)`. `Myna · dev.elide.myna.values.ValueTape#decodeExternalUtf8(long,long,int)` `Returns · @NullMarked on package dev.elide.myna.values` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/ValueTape.html#decodeExternalUtf8(long,long,int)`

### copyRegionBytes(long, long, …)
<a id="copyRegionBytes(long,long,byte[],int,int)"></a>`protected void copyRegionBytes(long region, long start, byte[] output, int offset, int len)`. `Myna · dev.elide.myna.values.ValueTape#copyRegionBytes(long,long,byte[],int,int)` `output · @NullMarked on package dev.elide.myna.values` Called only after source and destination extents have been checked. Cite: `dev/elide/myna/values/ValueTape.html#copyRegionBytes(long,long,byte[],int,int)`
Parameters: `output` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### stringEquals(long, byte[])
<a id="stringEquals(long,byte[])"></a>`public final boolean stringEquals(long node, byte[] utf8)`. `Myna · dev.elide.myna.values.ValueTape#stringEquals(long,byte[])` `utf8 · @NullMarked on package dev.elide.myna.values` Compare to a reusable UTF-8 key without allocating or decoding a String. Cite: `dev/elide/myna/values/ValueTape.html#stringEquals(long,byte[])`
Parameters: `utf8` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### stringEquals(long, ValueTape.Utf8Key)
<a id="stringEquals(long,dev.elide.myna.values.ValueTape.Utf8Key)"></a>`public final boolean stringEquals(long node, ValueTape.Utf8Key key)`. `Myna · dev.elide.myna.values.ValueTape#stringEquals(long,dev.elide.myna.values.ValueTape.Utf8Key)` `key · @NullMarked on package dev.elide.myna.values` Parameters: `key` `ValueTape.Utf8Key` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/ValueTape.html#stringEquals(long,dev.elide.myna.values.ValueTape.Utf8Key)`

### hashUtf8(byte[])
<a id="hashUtf8(byte[])"></a>`public static int hashUtf8(byte[] bytes)`. `Myna · dev.elide.myna.values.ValueTape#hashUtf8(byte[])` `bytes · @NullMarked on package dev.elide.myna.values` Parameters: `bytes` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/ValueTape.html#hashUtf8(byte[])`

### keyMatches(long, ValueTape.Utf8Key)
<a id="keyMatches(long,dev.elide.myna.values.ValueTape.Utf8Key)"></a>`public final boolean keyMatches(long node, ValueTape.Utf8Key key)`. `Myna · dev.elide.myna.values.ValueTape#keyMatches(long,dev.elide.myna.values.ValueTape.Utf8Key)` `key · @NullMarked on package dev.elide.myna.values` Prepared-key comparison including type/extent checks, without materialization. Cite: `dev/elide/myna/values/ValueTape.html#keyMatches(long,dev.elide.myna.values.ValueTape.Utf8Key)`
Parameters: `key` `ValueTape.Utf8Key` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### numberText(long)
<a id="numberText(long)"></a>`public final String numberText(long node)`. `Myna · dev.elide.myna.values.ValueTape#numberText(long)` `Returns · @NullMarked on package dev.elide.myna.values` Exact token text; huge exponents remain representable without decimal allocation. Cite: `dev/elide/myna/values/ValueTape.html#numberText(long)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### decimalValue(long)
<a id="decimalValue(long)"></a>`public final BigDecimal decimalValue(long node)`. `Myna · dev.elide.myna.values.ValueTape#decimalValue(long)` `Returns · @NullMarked on package dev.elide.myna.values` Explicit conversion; BigDecimal may reject exponents outside its own range. Cite: `dev/elide/myna/values/ValueTape.html#decimalValue(long)`
Returns `BigDecimal` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### decimalLongExact(long)
<a id="decimalLongExact(long)"></a>`public final long decimalLongExact(long node)`. Cite: `dev/elide/myna/values/ValueTape.html#decimalLongExact(long)`

### first(long)
<a id="first(long)"></a>`public final long first(long node)`. First child/key, or the container's end index if empty. Cite: `dev/elide/myna/values/ValueTape.html#first(long)`
Iterate with next().

### find(long, byte[])
<a id="find(long,byte[])"></a>`public final long find(long object, byte[] utf8)`. `Myna · dev.elide.myna.values.ValueTape#find(long,byte[])` `utf8 · @NullMarked on package dev.elide.myna.values` Linear lookup, preserving first-match semantics for duplicate keys. Cite: `dev/elide/myna/values/ValueTape.html#find(long,byte[])`
Parameters: `utf8` `byte[]` (non-null, implied by @NullMarked on package dev.elide.myna.values).

### find(long, ValueTape.Utf8Key)
<a id="find(long,dev.elide.myna.values.ValueTape.Utf8Key)"></a>`public final long find(long object, ValueTape.Utf8Key key)`. `Myna · dev.elide.myna.values.ValueTape#find(long,dev.elide.myna.values.ValueTape.Utf8Key)` `key · @NullMarked on package dev.elide.myna.values` Parameters: `key` `ValueTape.Utf8Key` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/ValueTape.html#find(long,dev.elide.myna.values.ValueTape.Utf8Key)`

### validate()
<a id="validate()"></a>`public final void validate()`. Cite: `dev/elide/myna/values/ValueTape.html#validate()`

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
