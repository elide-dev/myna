---
title: "HirTinySnapshot.Bytes"
description: "Zero-copy byte[] slice reader for HirTinySnapshot."
kind: "class"
id: "fixture.snapshots.HirTinySnapshot$Bytes"
module: "Myna"
---

# ◆ HirTinySnapshot.Bytes

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`HirTinySnapshot`](HirTinySnapshot.md).

```java
public static final class HirTinySnapshot.Bytes extends HirTinySnapshot
```

Inheritance: `Object` > [`HirTinySnapshot`](HirTinySnapshot.md) > `Bytes`

Zero-copy `byte[]` slice reader for [`HirTinySnapshot`](HirTinySnapshot.md).

## Methods

### backingArray()
<a id="backingArray()"></a>`public byte[] backingArray()`. Returns the backing byte array. Cite: `fixture/snapshots/HirTinySnapshot.Bytes.html#backingArray()`
Returns `byte[]`: the backing byte array.

### baseOffset()
<a id="baseOffset()"></a>`public int baseOffset()`. Returns the start offset of this snapshot slice in `backingArray()`. Cite: `fixture/snapshots/HirTinySnapshot.Bytes.html#baseOffset()`
Returns `int`: the base byte offset.

### toByteArray()
<a id="toByteArray()"></a>`public byte[] toByteArray()`. Copies the snapshot slice into a standalone byte array. Cite: `fixture/snapshots/HirTinySnapshot.Bytes.html#toByteArray()`
Returns `byte[]`: a copy of the snapshot bytes.

## Inherited members

- From class [`HirTinySnapshot`](HirTinySnapshot.md): [`CLASS_CORRUPT`](HirTinySnapshot.md#CLASS_CORRUPT), [`CLASS_INCOMPATIBLE`](HirTinySnapshot.md#CLASS_INCOMPATIBLE), [`CLASS_LIMIT`](HirTinySnapshot.md#CLASS_LIMIT), [`ERR_BAD_FINGERPRINT`](HirTinySnapshot.md#ERR_BAD_FINGERPRINT), [`ERR_BAD_HEADER`](HirTinySnapshot.md#ERR_BAD_HEADER), [`ERR_BAD_LENGTH`](HirTinySnapshot.md#ERR_BAD_LENGTH), [`ERR_BAD_MAGIC`](HirTinySnapshot.md#ERR_BAD_MAGIC), [`ERR_BAD_POOL`](HirTinySnapshot.md#ERR_BAD_POOL), [`ERR_BAD_REF`](HirTinySnapshot.md#ERR_BAD_REF), [`ERR_BAD_ROOT`](HirTinySnapshot.md#ERR_BAD_ROOT), [`ERR_BAD_ROW`](HirTinySnapshot.md#ERR_BAD_ROW), [`ERR_BAD_STRING`](HirTinySnapshot.md#ERR_BAD_STRING), [`ERR_BAD_STRING_TABLE`](HirTinySnapshot.md#ERR_BAD_STRING_TABLE), [`ERR_BAD_TAG`](HirTinySnapshot.md#ERR_BAD_TAG), [`ERR_BAD_UTF8`](HirTinySnapshot.md#ERR_BAD_UTF8), [`ERR_BAD_VALUE`](HirTinySnapshot.md#ERR_BAD_VALUE), [`ERR_BAD_VERSION`](HirTinySnapshot.md#ERR_BAD_VERSION), [`ERR_FIELD_TOO_LONG`](HirTinySnapshot.md#ERR_FIELD_TOO_LONG), [`ERR_HEADER_REJECTED`](HirTinySnapshot.md#ERR_HEADER_REJECTED), [`ERR_TOO_LARGE`](HirTinySnapshot.md#ERR_TOO_LARGE), [`ERR_TOO_MANY_ROWS`](HirTinySnapshot.md#ERR_TOO_MANY_ROWS), [`ERR_TOO_MANY_STRINGS`](HirTinySnapshot.md#ERR_TOO_MANY_STRINGS), [`ERR_TRUNCATED`](HirTinySnapshot.md#ERR_TRUNCATED), [`FINGERPRINT`](HirTinySnapshot.md#FINGERPRINT), [`MAGIC`](HirTinySnapshot.md#MAGIC), [`MAX_BYTES`](HirTinySnapshot.md#MAX_BYTES), [`MAX_ROWS`](HirTinySnapshot.md#MAX_ROWS), [`MAX_STRINGS`](HirTinySnapshot.md#MAX_STRINGS), [`NO_REF`](HirTinySnapshot.md#NO_REF), [`TABLE_TINY_ITEM`](HirTinySnapshot.md#TABLE_TINY_ITEM), [`VERSION`](HirTinySnapshot.md#VERSION), [`WIRE_RULES`](HirTinySnapshot.md#WIRE_RULES), [`byteLength`](HirTinySnapshot.md#byteLength%28%29), [`checkBytes`](HirTinySnapshot.md#checkBytes%28byte[],int,int%29), [`checkSegment`](HirTinySnapshot.md#checkSegment%28java.lang.foreign.MemorySegment%29), [`errorClass`](HirTinySnapshot.md#errorClass%28int%29), [`errorName`](HirTinySnapshot.md#errorName%28int%29), [`fromBytes`](HirTinySnapshot.md#fromBytes%28byte[]%29), [`fromBytes`](HirTinySnapshot.md#fromBytes%28byte[],int,int%29), [`fromSegment`](HirTinySnapshot.md#fromSegment%28java.lang.foreign.MemorySegment%29), [`fromSegment`](HirTinySnapshot.md#fromSegment%28java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena%29), [`peekBytes`](HirTinySnapshot.md#peekBytes%28byte[]%29), [`peekBytes`](HirTinySnapshot.md#peekBytes%28byte[],int,int%29), [`peekSegment`](HirTinySnapshot.md#peekSegment%28java.lang.foreign.MemorySegment%29), [`rootRow`](HirTinySnapshot.md#rootRow%28%29), [`rootTable`](HirTinySnapshot.md#rootTable%28%29), [`string`](HirTinySnapshot.md#string%28int%29), [`stringCount`](HirTinySnapshot.md#stringCount%28%29), [`tinyItemCount`](HirTinySnapshot.md#tinyItemCount%28%29), [`tinyItemCursor`](HirTinySnapshot.md#tinyItemCursor%28%29), [`tinyItemCursor`](HirTinySnapshot.md#tinyItemCursor%28int%29), [`tinyItem_label`](HirTinySnapshot.md#tinyItem_label%28int%29), [`tinyItem_labelId`](HirTinySnapshot.md#tinyItem_labelId%28int%29), [`tinyItem_numsAt`](HirTinySnapshot.md#tinyItem_numsAt%28int,int%29), [`tinyItem_numsCount`](HirTinySnapshot.md#tinyItem_numsCount%28int%29), [`tinyItem_payload`](HirTinySnapshot.md#tinyItem_payload%28int%29), [`tinyItem_payloadLength`](HirTinySnapshot.md#tinyItem_payloadLength%28int%29), [`tinyItem_payloadOffset`](HirTinySnapshot.md#tinyItem_payloadOffset%28int%29), [`tinyItem_peersAt`](HirTinySnapshot.md#tinyItem_peersAt%28int,int%29), [`tinyItem_peersCount`](HirTinySnapshot.md#tinyItem_peersCount%28int%29)
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
