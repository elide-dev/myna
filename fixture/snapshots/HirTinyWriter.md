---
title: "HirTinyWriter"
description: "Canonical arena writer and worker-shard merger for snapshot HirTiny."
kind: "class"
id: "fixture.snapshots.HirTinyWriter"
module: "Myna"
---

# ◆ HirTinyWriter

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md).

```java
public final class HirTinyWriter
```

Inheritance: `Object` > `HirTinyWriter`

Canonical arena writer and worker-shard merger for snapshot `HirTiny`.

## Nested types

- [`HirTinyWriter.Remap`](HirTinyWriter.Remap.md) (class): Relocated string and table row IDs returned by merge(HirTinyWriter).

## Fields

### NO_REF
<a id="NO_REF"></a>`public static final int NO_REF`. Absent optional string or row reference sentinel. Cite: `fixture/snapshots/HirTinyWriter.html#NO_REF`
Constant value: `-1`.

### WRITE_ERR_TOO_LARGE
<a id="WRITE_ERR_TOO_LARGE"></a>`public static final int WRITE_ERR_TOO_LARGE`. Writer error code: encoded frame exceeds `MAX_BYTES`. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_TOO_LARGE`
Constant value: `0`.

### WRITE_ERR_TOO_MANY_STRINGS
<a id="WRITE_ERR_TOO_MANY_STRINGS"></a>`public static final int WRITE_ERR_TOO_MANY_STRINGS`. Writer error code: string count exceeds `MAX_STRINGS`. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_TOO_MANY_STRINGS`
Constant value: `1`.

### WRITE_ERR_TOO_MANY_ROWS
<a id="WRITE_ERR_TOO_MANY_ROWS"></a>`public static final int WRITE_ERR_TOO_MANY_ROWS`. Writer error code: total row count exceeds `MAX_ROWS`. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_TOO_MANY_ROWS`
Constant value: `2`.

### WRITE_ERR_FIELD_TOO_LONG
<a id="WRITE_ERR_FIELD_TOO_LONG"></a>`public static final int WRITE_ERR_FIELD_TOO_LONG`. Writer error code: variable column exceeds `max=`. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_FIELD_TOO_LONG`
Constant value: `3`.

### WRITE_ERR_BAD_VALUE
<a id="WRITE_ERR_BAD_VALUE"></a>`public static final int WRITE_ERR_BAD_VALUE`. Writer error code: unlisted enum value or unknown flag bit. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_BAD_VALUE`
Constant value: `4`.

### WRITE_ERR_BAD_STRING
<a id="WRITE_ERR_BAD_STRING"></a>`public static final int WRITE_ERR_BAD_STRING`. Writer error code: out-of-bounds string ID. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_BAD_STRING`
Constant value: `5`.

### WRITE_ERR_BAD_REF
<a id="WRITE_ERR_BAD_REF"></a>`public static final int WRITE_ERR_BAD_REF`. Writer error code: out-of-bounds row ID. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_BAD_REF`
Constant value: `6`.

### WRITE_ERR_UNFILLED_RESERVATION
<a id="WRITE_ERR_UNFILLED_RESERVATION"></a>`public static final int WRITE_ERR_UNFILLED_RESERVATION`. Writer error code: reserved row slot was never populated before finish or merge. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_UNFILLED_RESERVATION`
Constant value: `7`.

### WRITE_ERR_ALREADY_POPULATED
<a id="WRITE_ERR_ALREADY_POPULATED"></a>`public static final int WRITE_ERR_ALREADY_POPULATED`. Writer error code: reserved row slot was already populated. Cite: `fixture/snapshots/HirTinyWriter.html#WRITE_ERR_ALREADY_POPULATED`
Constant value: `8`.

## Constructors

### HirTinyWriter()
<a id="&lt;init&gt;()"></a>`public HirTinyWriter()`. Creates an empty `HirTinyWriter`. Cite: `fixture/snapshots/HirTinyWriter.html#<init>()`

## Methods

### writeErrorName(int)
<a id="writeErrorName(int)"></a>`public static String writeErrorName(int kind)`. Returns the canonical writer error name for `kind`. Cite: `fixture/snapshots/HirTinyWriter.html#writeErrorName(int)`
Parameters: `kind` `int`: the `WRITE_ERR_*` error code.
Returns `String`: the canonical error name.

### string(String)
<a id="string(java.lang.String)"></a>`public int string(String text)`. Interns `text` into the deduplicated UTF-8 string table. Cite: `fixture/snapshots/HirTinyWriter.html#string(java.lang.String)`
Parameters: `text` `String`: the UTF-8 string to intern.
Returns `int`: the zero-based string ID.

### merge(HirTinyWriter)
<a id="merge(fixture.snapshots.HirTinyWriter)"></a>`public HirTinyWriter.Remap merge(HirTinyWriter other)`. Merges another populated worker shard into this writer, relocating all IDs. Cite: `fixture/snapshots/HirTinyWriter.html#merge(fixture.snapshots.HirTinyWriter)`
Parameters: `other` `HirTinyWriter`: the shard writer to append.
Returns `HirTinyWriter.Remap`: the ID relocation map for strings and rows from `other`.

### reserveTinyItem()
<a id="reserveTinyItem()"></a>`public int reserveTinyItem()`. Reserves an unpopulated row slot in table `TinyItem` for forward or cyclic references. Cite: `fixture/snapshots/HirTinyWriter.html#reserveTinyItem()`
Returns `int`: the reserved zero-based row index.

### addTinyItem(int, byte[], …)
<a id="addTinyItem(int,byte[],int[],int[])"></a>`public int addTinyItem(int label, byte[] payload, int[] nums, int[] peers)`. Appends a `TinyItem` row. Cite: `fixture/snapshots/HirTinyWriter.html#addTinyItem(int,byte[],int[],int[])`
Parameters: `label` `int`: the column value.
`payload` `byte[]`: the column value.
`nums` `int[]`: the column value.
`peers` `int[]`: the column value.
Returns `int`: the zero-based row index.

### putTinyItem(int, int, …)
<a id="putTinyItem(int,int,byte[],int[],int[])"></a>`public void putTinyItem(int id, int label, byte[] payload, int[] nums, int[] peers)`. Populates reserved row `id` as `TinyItem`. Cite: `fixture/snapshots/HirTinyWriter.html#putTinyItem(int,int,byte[],int[],int[])`
Parameters: `id` `int`: the reserved zero-based row index.
`label` `int`: the column value.
`payload` `byte[]`: the column value.
`nums` `int[]`: the column value.
`peers` `int[]`: the column value.

### finish(int)
<a id="finish(int)"></a>`public byte[] finish(int rootRow)`. Encodes the canonical 8-byte-aligned snapshot frame rooted at `TinyItem`. Cite: `fixture/snapshots/HirTinyWriter.html#finish(int)`
Parameters: `rootRow` `int`: the zero-based root row index in `TinyItem`.
Returns `byte[]`: the encoded snapshot bytes.

### finishSegment(Arena, int)
<a id="finishSegment(java.lang.foreign.Arena,int)"></a>`public MemorySegment finishSegment(Arena arena, int rootRow)`. Encodes the snapshot into an 8-byte-aligned read-only segment in `arena`. Cite: `fixture/snapshots/HirTinyWriter.html#finishSegment(java.lang.foreign.Arena,int)`
Parameters: `arena` `Arena`: the arena allocating the snapshot segment.
`rootRow` `int`: the zero-based root row index in `TinyItem`.
Returns `MemorySegment`: the read-only 8-byte-aligned memory segment.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
