---
title: "HirWriter"
description: "Canonical arena writer and worker-shard merger for snapshot Hir."
kind: "class"
id: "fixture.snapshots.HirWriter"
module: "Myna"
---

# ◆ HirWriter

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md).

```java
public final class HirWriter
```

Inheritance: `Object` > `HirWriter`

Canonical arena writer and worker-shard merger for snapshot `Hir`.

## Nested types

- [`HirWriter.Remap`](HirWriter.Remap.md) (class): Relocated string and table row IDs returned by merge(HirWriter).

## Fields

### NO_REF
<a id="NO_REF"></a>`public static final int NO_REF`. Absent optional string or row reference sentinel. Cite: `fixture/snapshots/HirWriter.html#NO_REF`
Constant value: `-1`.

### WRITE_ERR_TOO_LARGE
<a id="WRITE_ERR_TOO_LARGE"></a>`public static final int WRITE_ERR_TOO_LARGE`. Writer error code: encoded frame exceeds `MAX_BYTES`. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_TOO_LARGE`
Constant value: `0`.

### WRITE_ERR_TOO_MANY_STRINGS
<a id="WRITE_ERR_TOO_MANY_STRINGS"></a>`public static final int WRITE_ERR_TOO_MANY_STRINGS`. Writer error code: string count exceeds `MAX_STRINGS`. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_TOO_MANY_STRINGS`
Constant value: `1`.

### WRITE_ERR_TOO_MANY_ROWS
<a id="WRITE_ERR_TOO_MANY_ROWS"></a>`public static final int WRITE_ERR_TOO_MANY_ROWS`. Writer error code: total row count exceeds `MAX_ROWS`. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_TOO_MANY_ROWS`
Constant value: `2`.

### WRITE_ERR_FIELD_TOO_LONG
<a id="WRITE_ERR_FIELD_TOO_LONG"></a>`public static final int WRITE_ERR_FIELD_TOO_LONG`. Writer error code: variable column exceeds `max=`. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_FIELD_TOO_LONG`
Constant value: `3`.

### WRITE_ERR_BAD_VALUE
<a id="WRITE_ERR_BAD_VALUE"></a>`public static final int WRITE_ERR_BAD_VALUE`. Writer error code: unlisted enum value or unknown flag bit. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_BAD_VALUE`
Constant value: `4`.

### WRITE_ERR_BAD_STRING
<a id="WRITE_ERR_BAD_STRING"></a>`public static final int WRITE_ERR_BAD_STRING`. Writer error code: out-of-bounds string ID. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_BAD_STRING`
Constant value: `5`.

### WRITE_ERR_BAD_REF
<a id="WRITE_ERR_BAD_REF"></a>`public static final int WRITE_ERR_BAD_REF`. Writer error code: out-of-bounds row ID. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_BAD_REF`
Constant value: `6`.

### WRITE_ERR_UNFILLED_RESERVATION
<a id="WRITE_ERR_UNFILLED_RESERVATION"></a>`public static final int WRITE_ERR_UNFILLED_RESERVATION`. Writer error code: reserved row slot was never populated before finish or merge. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_UNFILLED_RESERVATION`
Constant value: `7`.

### WRITE_ERR_ALREADY_POPULATED
<a id="WRITE_ERR_ALREADY_POPULATED"></a>`public static final int WRITE_ERR_ALREADY_POPULATED`. Writer error code: reserved row slot was already populated. Cite: `fixture/snapshots/HirWriter.html#WRITE_ERR_ALREADY_POPULATED`
Constant value: `8`.

## Constructors

### HirWriter()
<a id="&lt;init&gt;()"></a>`public HirWriter()`. Creates an empty `HirWriter`. Cite: `fixture/snapshots/HirWriter.html#<init>()`

## Methods

### writeErrorName(int)
<a id="writeErrorName(int)"></a>`public static String writeErrorName(int kind)`. Returns the canonical writer error name for `kind`. Cite: `fixture/snapshots/HirWriter.html#writeErrorName(int)`
Parameters: `kind` `int`: the `WRITE_ERR_*` error code.
Returns `String`: the canonical error name.

### string(String)
<a id="string(java.lang.String)"></a>`public int string(String text)`. Interns `text` into the deduplicated UTF-8 string table. Cite: `fixture/snapshots/HirWriter.html#string(java.lang.String)`
Parameters: `text` `String`: the UTF-8 string to intern.
Returns `int`: the zero-based string ID.

### merge(HirWriter)
<a id="merge(fixture.snapshots.HirWriter)"></a>`public HirWriter.Remap merge(HirWriter other)`. Merges another populated worker shard into this writer, relocating all IDs. Cite: `fixture/snapshots/HirWriter.html#merge(fixture.snapshots.HirWriter)`
Parameters: `other` `HirWriter`: the shard writer to append.
Returns `HirWriter.Remap`: the ID relocation map for strings and rows from `other`.

### reserveExpr()
<a id="reserveExpr()"></a>`public int reserveExpr()`. Reserves an unpopulated row slot in table `Expr` for forward or cyclic references. Cite: `fixture/snapshots/HirWriter.html#reserveExpr()`
Returns `int`: the reserved zero-based row index.

### addExpr_IntLit(int, int, …)
<a id="addExpr_IntLit(int,int,long,boolean)"></a>`public int addExpr_IntLit(int spanStart, int spanEnd, long value, boolean hexLiteral)`. Appends a `Expr.IntLit` row. Cite: `fixture/snapshots/HirWriter.html#addExpr_IntLit(int,int,long,boolean)`
Parameters: `spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`value` `long`: the column value.
`hexLiteral` `boolean`: the column value.
Returns `int`: the zero-based row index.

### putExpr_IntLit(int, int, …)
<a id="putExpr_IntLit(int,int,int,long,boolean)"></a>`public void putExpr_IntLit( int id, int spanStart, int spanEnd, long value, boolean hexLiteral)`. Populates reserved row `id` as `Expr.IntLit`. Cite: `fixture/snapshots/HirWriter.html#putExpr_IntLit(int,int,int,long,boolean)`
Parameters: `id` `int`: the reserved zero-based row index.
`spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`value` `long`: the column value.
`hexLiteral` `boolean`: the column value.

### addExpr_StrLit(int, int, int)
<a id="addExpr_StrLit(int,int,int)"></a>`public int addExpr_StrLit(int spanStart, int spanEnd, int text)`. Appends a `Expr.StrLit` row. Cite: `fixture/snapshots/HirWriter.html#addExpr_StrLit(int,int,int)`
Parameters: `spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`text` `int`: the column value.
Returns `int`: the zero-based row index.

### putExpr_StrLit(int, int, …)
<a id="putExpr_StrLit(int,int,int,int)"></a>`public void putExpr_StrLit(int id, int spanStart, int spanEnd, int text)`. Populates reserved row `id` as `Expr.StrLit`. Cite: `fixture/snapshots/HirWriter.html#putExpr_StrLit(int,int,int,int)`
Parameters: `id` `int`: the reserved zero-based row index.
`spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`text` `int`: the column value.

### addExpr_Binary(int, int, …)
<a id="addExpr_Binary(int,int,byte,int,int)"></a>`public int addExpr_Binary(int spanStart, int spanEnd, byte op, int lhs, int rhs)`. Appends a `Expr.Binary` row. Cite: `fixture/snapshots/HirWriter.html#addExpr_Binary(int,int,byte,int,int)`
Parameters: `spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`op` `byte`: the column value.
`lhs` `int`: the column value.
`rhs` `int`: the column value.
Returns `int`: the zero-based row index.

### putExpr_Binary(int, int, …)
<a id="putExpr_Binary(int,int,int,byte,int,int)"></a>`public void putExpr_Binary(int id, int spanStart, int spanEnd, byte op, int lhs, int rhs)`. Populates reserved row `id` as `Expr.Binary`. Cite: `fixture/snapshots/HirWriter.html#putExpr_Binary(int,int,int,byte,int,int)`
Parameters: `id` `int`: the reserved zero-based row index.
`spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`op` `byte`: the column value.
`lhs` `int`: the column value.
`rhs` `int`: the column value.

### addExpr_Call(int, int, …)
<a id="addExpr_Call(int,int,int,int[],double[])"></a>`public int addExpr_Call(int spanStart, int spanEnd, int callee, int[] args, double[] weights)`. Appends a `Expr.Call` row. Cite: `fixture/snapshots/HirWriter.html#addExpr_Call(int,int,int,int[],double[])`
Parameters: `spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`callee` `int`: the column value.
`args` `int[]`: the column value.
`weights` `double[]`: the column value.
Returns `int`: the zero-based row index.

### putExpr_Call(int, int, …)
<a id="putExpr_Call(int,int,int,int,int[],double[])"></a>`public void putExpr_Call( int id, int spanStart, int spanEnd, int callee, int[] args, double[] weights)`. Populates reserved row `id` as `Expr.Call`. Cite: `fixture/snapshots/HirWriter.html#putExpr_Call(int,int,int,int,int[],double[])`
Parameters: `id` `int`: the reserved zero-based row index.
`spanStart` `int`: the column value.
`spanEnd` `int`: the column value.
`callee` `int`: the column value.
`args` `int[]`: the column value.
`weights` `double[]`: the column value.

### reserveModuleUnit()
<a id="reserveModuleUnit()"></a>`public int reserveModuleUnit()`. Reserves an unpopulated row slot in table `ModuleUnit` for forward or cyclic references. Cite: `fixture/snapshots/HirWriter.html#reserveModuleUnit()`
Returns `int`: the reserved zero-based row index.

### addModuleUnit(int, int[])
<a id="addModuleUnit(int,int[])"></a>`public int addModuleUnit(int name, int[] symbols)`. Appends a `ModuleUnit` row. Cite: `fixture/snapshots/HirWriter.html#addModuleUnit(int,int[])`
Parameters: `name` `int`: the column value.
`symbols` `int[]`: the column value.
Returns `int`: the zero-based row index.

### putModuleUnit(int, int, int[])
<a id="putModuleUnit(int,int,int[])"></a>`public void putModuleUnit(int id, int name, int[] symbols)`. Populates reserved row `id` as `ModuleUnit`. Cite: `fixture/snapshots/HirWriter.html#putModuleUnit(int,int,int[])`
Parameters: `id` `int`: the reserved zero-based row index.
`name` `int`: the column value.
`symbols` `int[]`: the column value.

### reserveSymbol()
<a id="reserveSymbol()"></a>`public int reserveSymbol()`. Reserves an unpopulated row slot in table `Symbol` for forward or cyclic references. Cite: `fixture/snapshots/HirWriter.html#reserveSymbol()`
Returns `int`: the reserved zero-based row index.

### addSymbol(int, int, …)
<a id="addSymbol(int,int,short,int,int[],int[],byte[],byte,long)"></a>`public int addSymbol( int name, int doc, short modifiers, int body, int[] overloads, int[] lineTable, byte[] metadata, byte polarity, long sentinel)`. Appends a `Symbol` row. Cite: `fixture/snapshots/HirWriter.html#addSymbol(int,int,short,int,int[],int[],byte[],byte,long)`
Parameters: `name` `int`: the column value.
`doc` `int`: the column value.
`modifiers` `short`: the column value.
`body` `int`: the column value.
`overloads` `int[]`: the column value.
`lineTable` `int[]`: the column value.
`metadata` `byte[]`: the column value.
`polarity` `byte`: the column value.
`sentinel` `long`: the column value.
Returns `int`: the zero-based row index.

### putSymbol(int, int, …)
<a id="putSymbol(int,int,int,short,int,int[],int[],byte[],byte,long)"></a>`public void putSymbol( int id, int name, int doc, short modifiers, int body, int[] overloads, int[] lineTable, byte[] metadata, byte polarity, long sentinel)`. Populates reserved row `id` as `Symbol`. Cite: `fixture/snapshots/HirWriter.html#putSymbol(int,int,int,short,int,int[],int[],byte[],byte,long)`
Parameters: `id` `int`: the reserved zero-based row index.
`name` `int`: the column value.
`doc` `int`: the column value.
`modifiers` `short`: the column value.
`body` `int`: the column value.
`overloads` `int[]`: the column value.
`lineTable` `int[]`: the column value.
`metadata` `byte[]`: the column value.
`polarity` `byte`: the column value.
`sentinel` `long`: the column value.

### finishModuleUnit(int, int)
<a id="finishModuleUnit(int,int)"></a>`public byte[] finishModuleUnit(int headerWord, int rootRow)`. Encodes the canonical 8-byte-aligned snapshot frame rooted at `ModuleUnit`. Cite: `fixture/snapshots/HirWriter.html#finishModuleUnit(int,int)`
Parameters: `headerWord` `int`: the 32-bit header word.
`rootRow` `int`: the zero-based root row index in `ModuleUnit`.
Returns `byte[]`: the encoded snapshot bytes.

### finishModuleUnitSegment(Arena, int, int)
<a id="finishModuleUnitSegment(java.lang.foreign.Arena,int,int)"></a>`public MemorySegment finishModuleUnitSegment(Arena arena, int headerWord, int rootRow)`. Encodes the snapshot into an 8-byte-aligned read-only segment in `arena`. Cite: `fixture/snapshots/HirWriter.html#finishModuleUnitSegment(java.lang.foreign.Arena,int,int)`
Parameters: `arena` `Arena`: the arena allocating the snapshot segment.
`headerWord` `int`: the 32-bit header word.
`rootRow` `int`: the zero-based root row index in `ModuleUnit`.
Returns `MemorySegment`: the read-only 8-byte-aligned memory segment.

### finishExpr(int, int)
<a id="finishExpr(int,int)"></a>`public byte[] finishExpr(int headerWord, int rootRow)`. Encodes the canonical 8-byte-aligned snapshot frame rooted at `Expr`. Cite: `fixture/snapshots/HirWriter.html#finishExpr(int,int)`
Parameters: `headerWord` `int`: the 32-bit header word.
`rootRow` `int`: the zero-based root row index in `Expr`.
Returns `byte[]`: the encoded snapshot bytes.

### finishExprSegment(Arena, int, int)
<a id="finishExprSegment(java.lang.foreign.Arena,int,int)"></a>`public MemorySegment finishExprSegment(Arena arena, int headerWord, int rootRow)`. Encodes the snapshot into an 8-byte-aligned read-only segment in `arena`. Cite: `fixture/snapshots/HirWriter.html#finishExprSegment(java.lang.foreign.Arena,int,int)`
Parameters: `arena` `Arena`: the arena allocating the snapshot segment.
`headerWord` `int`: the 32-bit header word.
`rootRow` `int`: the zero-based root row index in `Expr`.
Returns `MemorySegment`: the read-only 8-byte-aligned memory segment.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
