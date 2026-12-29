---
title: "HirTinySnapshot"
description: "Borrowed read-only view and cursors for arena snapshot HirTiny."
kind: "abstract class"
id: "fixture.snapshots.HirTinySnapshot"
module: "Myna"
---

# ◆ HirTinySnapshot

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Abstract class in [`fixture.snapshots`](index.md).

```java
public abstract class HirTinySnapshot
```

Inheritance: `Object` > `HirTinySnapshot`

Borrowed read-only view and cursors for arena snapshot `HirTiny`.

## Nested types

- [`HirTinySnapshot.Bytes`](HirTinySnapshot.Bytes.md) (class): Zero-copy byte\[\] slice reader for HirTinySnapshot.
- [`HirTinySnapshot.Peek`](HirTinySnapshot.Peek.md) (record): Header summary inspected before full frame validation.
- [`HirTinySnapshot.Segment`](HirTinySnapshot.Segment.md) (class): Zero-copy MemorySegment reader for HirTinySnapshot.
- [`HirTinySnapshot.TinyItemCursor`](HirTinySnapshot.TinyItemCursor.md) (class): Flyweight row cursor over table TinyItem.

## Fields

### WIRE_RULES
<a id="WIRE_RULES"></a>`public static final int WIRE_RULES`. Wire-rule version of the snapshot codec. Cite: `fixture/snapshots/HirTinySnapshot.html#WIRE_RULES`
Constant value: `1`.

### NO_REF
<a id="NO_REF"></a>`public static final int NO_REF`. Absent optional string or row reference sentinel. Cite: `fixture/snapshots/HirTinySnapshot.html#NO_REF`
Constant value: `-1`.

### MAGIC
<a id="MAGIC"></a>`public static final int MAGIC`. Declared 32-bit magic word of `HirTiny`. Cite: `fixture/snapshots/HirTinySnapshot.html#MAGIC`
Constant value: `844253512`.

### VERSION
<a id="VERSION"></a>`public static final int VERSION`. Declared format version of `HirTiny`. Cite: `fixture/snapshots/HirTinySnapshot.html#VERSION`
Constant value: `1`.

### FINGERPRINT
<a id="FINGERPRINT"></a>`public static final long FINGERPRINT`. Pinned 64-bit layout fingerprint of `HirTiny`. Cite: `fixture/snapshots/HirTinySnapshot.html#FINGERPRINT`
Constant value: `4221160348749279708L`.

### MAX_BYTES
<a id="MAX_BYTES"></a>`public static final int MAX_BYTES`. Maximum encoded frame size in bytes. Cite: `fixture/snapshots/HirTinySnapshot.html#MAX_BYTES`
Constant value: `256`.

### MAX_ROWS
<a id="MAX_ROWS"></a>`public static final int MAX_ROWS`. Maximum total rows across all tables. Cite: `fixture/snapshots/HirTinySnapshot.html#MAX_ROWS`
Constant value: `3`.

### MAX_STRINGS
<a id="MAX_STRINGS"></a>`public static final int MAX_STRINGS`. Maximum deduplicated strings in the string table. Cite: `fixture/snapshots/HirTinySnapshot.html#MAX_STRINGS`
Constant value: `2`.

### TABLE_TINY_ITEM
<a id="TABLE_TINY_ITEM"></a>`public static final int TABLE_TINY_ITEM`. Table index of `TinyItem` in the snapshot directory. Cite: `fixture/snapshots/HirTinySnapshot.html#TABLE_TINY_ITEM`
Constant value: `0`.

### CLASS_INCOMPATIBLE
<a id="CLASS_INCOMPATIBLE"></a>`public static final int CLASS_INCOMPATIBLE`. Error class for incompatible magic, version, fingerprint, or header word. Cite: `fixture/snapshots/HirTinySnapshot.html#CLASS_INCOMPATIBLE`
Constant value: `0`.

### CLASS_LIMIT
<a id="CLASS_LIMIT"></a>`public static final int CLASS_LIMIT`. Error class for exceeded resource limits. Cite: `fixture/snapshots/HirTinySnapshot.html#CLASS_LIMIT`
Constant value: `1`.

### CLASS_CORRUPT
<a id="CLASS_CORRUPT"></a>`public static final int CLASS_CORRUPT`. Error class for malformed or corrupt snapshot bytes. Cite: `fixture/snapshots/HirTinySnapshot.html#CLASS_CORRUPT`
Constant value: `2`.

### ERR_TRUNCATED
<a id="ERR_TRUNCATED"></a>`public static final int ERR_TRUNCATED`. Error kind: frame is shorter than the 48-byte snapshot header. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_TRUNCATED`
Constant value: `0`.

### ERR_TOO_LARGE
<a id="ERR_TOO_LARGE"></a>`public static final int ERR_TOO_LARGE`. Error kind: frame exceeds `MAX_BYTES`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_TOO_LARGE`
Constant value: `1`.

### ERR_BAD_MAGIC
<a id="ERR_BAD_MAGIC"></a>`public static final int ERR_BAD_MAGIC`. Error kind: header magic does not match `MAGIC`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_MAGIC`
Constant value: `2`.

### ERR_BAD_VERSION
<a id="ERR_BAD_VERSION"></a>`public static final int ERR_BAD_VERSION`. Error kind: header version does not match `VERSION`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_VERSION`
Constant value: `3`.

### ERR_BAD_FINGERPRINT
<a id="ERR_BAD_FINGERPRINT"></a>`public static final int ERR_BAD_FINGERPRINT`. Error kind: header layout fingerprint does not match `FINGERPRINT`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_FINGERPRINT`
Constant value: `4`.

### ERR_BAD_HEADER
<a id="ERR_BAD_HEADER"></a>`public static final int ERR_BAD_HEADER`. Error kind: malformed header or non-zero reserved directory word. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_HEADER`
Constant value: `5`.

### ERR_HEADER_REJECTED
<a id="ERR_HEADER_REJECTED"></a>`public static final int ERR_HEADER_REJECTED`. Error kind: caller predicate rejected the header word. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_HEADER_REJECTED`
Constant value: `6`.

### ERR_TOO_MANY_STRINGS
<a id="ERR_TOO_MANY_STRINGS"></a>`public static final int ERR_TOO_MANY_STRINGS`. Error kind: string count exceeds `MAX_STRINGS`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_TOO_MANY_STRINGS`
Constant value: `7`.

### ERR_TOO_MANY_ROWS
<a id="ERR_TOO_MANY_ROWS"></a>`public static final int ERR_TOO_MANY_ROWS`. Error kind: total row count exceeds `MAX_ROWS`. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_TOO_MANY_ROWS`
Constant value: `8`.

### ERR_BAD_LENGTH
<a id="ERR_BAD_LENGTH"></a>`public static final int ERR_BAD_LENGTH`. Error kind: frame byte length does not match section sizes. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_LENGTH`
Constant value: `9`.

### ERR_BAD_ROOT
<a id="ERR_BAD_ROOT"></a>`public static final int ERR_BAD_ROOT`. Error kind: root table or root row is invalid. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_ROOT`
Constant value: `10`.

### ERR_BAD_STRING_TABLE
<a id="ERR_BAD_STRING_TABLE"></a>`public static final int ERR_BAD_STRING_TABLE`. Error kind: malformed string-end table or non-zero string padding. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_STRING_TABLE`
Constant value: `11`.

### ERR_BAD_UTF8
<a id="ERR_BAD_UTF8"></a>`public static final int ERR_BAD_UTF8`. Error kind: invalid UTF-8 sequence in string table. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_UTF8`
Constant value: `12`.

### ERR_BAD_POOL
<a id="ERR_BAD_POOL"></a>`public static final int ERR_BAD_POOL`. Error kind: out-of-bounds, misaligned, or non-zero-padded pool region. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_POOL`
Constant value: `13`.

### ERR_BAD_TAG
<a id="ERR_BAD_TAG"></a>`public static final int ERR_BAD_TAG`. Error kind: unknown variant wire tag in a discriminated sum-table. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_TAG`
Constant value: `14`.

### ERR_BAD_ROW
<a id="ERR_BAD_ROW"></a>`public static final int ERR_BAD_ROW`. Error kind: non-zero reserved, alignment-gap, or trailing byte in a row. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_ROW`
Constant value: `15`.

### ERR_BAD_VALUE
<a id="ERR_BAD_VALUE"></a>`public static final int ERR_BAD_VALUE`. Error kind: invalid boolean, unlisted enum value, or unknown flag bit. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_VALUE`
Constant value: `16`.

### ERR_BAD_STRING
<a id="ERR_BAD_STRING"></a>`public static final int ERR_BAD_STRING`. Error kind: string ID is out of bounds. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_STRING`
Constant value: `17`.

### ERR_BAD_REF
<a id="ERR_BAD_REF"></a>`public static final int ERR_BAD_REF`. Error kind: row reference is out of bounds. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_BAD_REF`
Constant value: `18`.

### ERR_FIELD_TOO_LONG
<a id="ERR_FIELD_TOO_LONG"></a>`public static final int ERR_FIELD_TOO_LONG`. Error kind: variable column exceeds its declared `max=` limit. Cite: `fixture/snapshots/HirTinySnapshot.html#ERR_FIELD_TOO_LONG`
Constant value: `19`.

## Methods

### errorClass(int)
<a id="errorClass(int)"></a>`public static int errorClass(int kind)`. Returns the error class (`CLASS_*`) of `kind`. Cite: `fixture/snapshots/HirTinySnapshot.html#errorClass(int)`
Parameters: `kind` `int`: the `ERR_*` error code.
Returns `int`: the error class constant.

### errorName(int)
<a id="errorName(int)"></a>`public static String errorName(int kind)`. Returns the canonical error name of `kind`. Cite: `fixture/snapshots/HirTinySnapshot.html#errorName(int)`
Parameters: `kind` `int`: the `ERR_*` error code.
Returns `String`: the canonical error name.

### peekBytes(byte[])
<a id="peekBytes(byte[])"></a>`public static HirTinySnapshot.Peek peekBytes(byte[] bytes)`. Peeks header metadata from `bytes`. Cite: `fixture/snapshots/HirTinySnapshot.html#peekBytes(byte[])`
Parameters: `bytes` `byte[]`: the encoded snapshot bytes.
Returns `HirTinySnapshot.Peek`: the header summary.
Throws: `HirTinyException` (unchecked): if truncated or magic mismatches.

### peekBytes(byte[], int, int)
<a id="peekBytes(byte[],int,int)"></a>`public static HirTinySnapshot.Peek peekBytes(byte[] bytes, int offset, int length)`. Peeks header metadata from a slice of `bytes`. Cite: `fixture/snapshots/HirTinySnapshot.html#peekBytes(byte[],int,int)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset.
`length` `int`: the slice byte length.
Returns `HirTinySnapshot.Peek`: the header summary.
Throws: `HirTinyException` (unchecked): if truncated or magic mismatches.

### peekSegment(MemorySegment)
<a id="peekSegment(java.lang.foreign.MemorySegment)"></a>`public static HirTinySnapshot.Peek peekSegment(MemorySegment segment)`. Peeks header metadata from `segment`. Cite: `fixture/snapshots/HirTinySnapshot.html#peekSegment(java.lang.foreign.MemorySegment)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
Returns `HirTinySnapshot.Peek`: the header summary.
Throws: `HirTinyException` (unchecked): if truncated or magic mismatches.

### byteLength()
<a id="byteLength()"></a>`public final long byteLength()`. Returns the validated byte length of this snapshot frame. Cite: `fixture/snapshots/HirTinySnapshot.html#byteLength()`
Returns `long`: the byte length.

### rootTable()
<a id="rootTable()"></a>`public final int rootTable()`. Returns the root table index (`TABLE_*`). Cite: `fixture/snapshots/HirTinySnapshot.html#rootTable()`
Returns `int`: the root table index.

### rootRow()
<a id="rootRow()"></a>`public final int rootRow()`. Returns the zero-based root row index in `rootTable()`. Cite: `fixture/snapshots/HirTinySnapshot.html#rootRow()`
Returns `int`: the root row index.

### stringCount()
<a id="stringCount()"></a>`public final int stringCount()`. Returns the number of interned strings in the string table. Cite: `fixture/snapshots/HirTinySnapshot.html#stringCount()`
Returns `int`: the string count.

### string(int)
<a id="string(int)"></a>`public final String string(int id)`. Decodes interned string `id` from the string table. Cite: `fixture/snapshots/HirTinySnapshot.html#string(int)`
Parameters: `id` `int`: the zero-based string ID.
Returns `String`: the decoded string.

### fromBytes(byte[])
<a id="fromBytes(byte[])"></a>`public static HirTinySnapshot.Bytes fromBytes(byte[] bytes)`. Validates a byte array and returns a zero-copy `Bytes` snapshot view. Cite: `fixture/snapshots/HirTinySnapshot.html#fromBytes(byte[])`
Parameters: `bytes` `byte[]`: the encoded snapshot bytes.
Returns `HirTinySnapshot.Bytes`: the validated snapshot view.
Throws: `HirTinyException` (unchecked): if validation fails.

### fromBytes(byte[], int, int)
<a id="fromBytes(byte[],int,int)"></a>`public static HirTinySnapshot.Bytes fromBytes(byte[] bytes, int offset, int length)`. Validates a byte-array slice and returns a zero-copy `Bytes` snapshot view. Cite: `fixture/snapshots/HirTinySnapshot.html#fromBytes(byte[],int,int)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset in `bytes`.
`length` `int`: the slice byte length.
Returns `HirTinySnapshot.Bytes`: the validated snapshot view.
Throws: `HirTinyException` (unchecked): if validation fails.

### checkBytes(byte[], int, int)
<a id="checkBytes(byte[],int,int)"></a>`public static int[] checkBytes(byte[] bytes, int offset, int length)`. Checks a byte-array slice without throwing on format errors. Cite: `fixture/snapshots/HirTinySnapshot.html#checkBytes(byte[],int,int)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset.
`length` `int`: the slice byte length.
Returns `int[]`: `null` when valid, or `int[] {kind, offset, row}` on error.

### fromSegment(MemorySegment)
<a id="fromSegment(java.lang.foreign.MemorySegment)"></a>`public static HirTinySnapshot.Segment fromSegment(MemorySegment segment)`. Validates a `MemorySegment` and returns a read-only `Segment` snapshot view. Cite: `fixture/snapshots/HirTinySnapshot.html#fromSegment(java.lang.foreign.MemorySegment)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
Returns `HirTinySnapshot.Segment`: the validated snapshot view.
Throws: `HirTinyException` (unchecked): if validation fails.

### fromSegment(MemorySegment, long, Arena)
<a id="fromSegment(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)"></a>`public static HirTinySnapshot.Segment fromSegment( MemorySegment pointer, long byteLength, Arena scope)`. Scopes `pointer` to `byteLength` in `scope` and validates it. Cite: `fixture/snapshots/HirTinySnapshot.html#fromSegment(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena)`
Parameters: `pointer` `MemorySegment`: the native address segment.
`byteLength` `long`: the snapshot byte length.
`scope` `Arena`: the arena governing the returned view lifetime.
Returns `HirTinySnapshot.Segment`: the validated read-only segment view.
Throws: `HirTinyException` (unchecked): if validation fails.

### checkSegment(MemorySegment)
<a id="checkSegment(java.lang.foreign.MemorySegment)"></a>`public static int[] checkSegment(MemorySegment segment)`. Checks a `MemorySegment` without throwing on format errors. Cite: `fixture/snapshots/HirTinySnapshot.html#checkSegment(java.lang.foreign.MemorySegment)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
Returns `int[]`: `null` when valid, or `int[] {kind, offset, row}` on error.

### tinyItemCount()
<a id="tinyItemCount()"></a>`public final int tinyItemCount()`. Returns the row count of table `TinyItem`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItemCount()`
Returns `int`: the number of rows.

### tinyItem_labelId(int)
<a id="tinyItem_labelId(int)"></a>`public final int tinyItem_labelId(int row)`. Returns the string-table ID of `label` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_labelId(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the string ID, or `NO_REF` when absent.

### tinyItem_label(int)
<a id="tinyItem_label(int)"></a>`public final String tinyItem_label(int row)`. Reads string column `label` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_label(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `String`: the decoded string.

### tinyItem_payload(int)
<a id="tinyItem_payload(int)"></a>`public final byte[] tinyItem_payload(int row)`. Copies byte-slice column `payload` of `TinyItem` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_payload(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `byte[]`: a copy of the byte slice.

### tinyItem_payloadOffset(int)
<a id="tinyItem_payloadOffset(int)"></a>`public final long tinyItem_payloadOffset(int row)`. Returns the blob-pool byte offset of `payload` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_payloadOffset(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `long`: the absolute byte offset in the snapshot frame.

### tinyItem_payloadLength(int)
<a id="tinyItem_payloadLength(int)"></a>`public final int tinyItem_payloadLength(int row)`. Returns the byte length of `payload` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_payloadLength(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the byte length.

### tinyItem_numsCount(int)
<a id="tinyItem_numsCount(int)"></a>`public final int tinyItem_numsCount(int row)`. Returns the element count of scalar-list `nums` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_numsCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### tinyItem_numsAt(int, int)
<a id="tinyItem_numsAt(int,int)"></a>`public final int tinyItem_numsAt(int row, int index)`. Returns element `index` of scalar-list `nums` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_numsAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the scalar element.

### tinyItem_peersCount(int)
<a id="tinyItem_peersCount(int)"></a>`public final int tinyItem_peersCount(int row)`. Returns the element count of row-list `peers` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_peersCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### tinyItem_peersAt(int, int)
<a id="tinyItem_peersAt(int,int)"></a>`public final int tinyItem_peersAt(int row, int index)`. Returns element `index` of row-list `peers` at `row`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItem_peersAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### tinyItemCursor()
<a id="tinyItemCursor()"></a>`public final HirTinySnapshot.TinyItemCursor tinyItemCursor()`. Creates a cursor positioned before row `0` of `TinyItem`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItemCursor()`
Returns `HirTinySnapshot.TinyItemCursor`: a new flyweight cursor.

### tinyItemCursor(int)
<a id="tinyItemCursor(int)"></a>`public final HirTinySnapshot.TinyItemCursor tinyItemCursor(int row)`. Creates a cursor positioned at `row` of `TinyItem`. Cite: `fixture/snapshots/HirTinySnapshot.html#tinyItemCursor(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `HirTinySnapshot.TinyItemCursor`: a new flyweight cursor.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
