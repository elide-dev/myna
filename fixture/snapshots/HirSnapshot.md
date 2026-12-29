---
title: "HirSnapshot"
description: "Borrowed read-only view and cursors for arena snapshot Hir."
kind: "abstract class"
id: "fixture.snapshots.HirSnapshot"
module: "Myna"
---

# ◆ HirSnapshot

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Abstract class in [`fixture.snapshots`](index.md).

```java
public abstract class HirSnapshot
```

Inheritance: `Object` > `HirSnapshot`

Borrowed read-only view and cursors for arena snapshot `Hir`.

## Nested types

- [`HirSnapshot.Bytes`](HirSnapshot.Bytes.md) (class): Zero-copy byte\[\] slice reader for HirSnapshot.
- [`HirSnapshot.ExprCursor`](HirSnapshot.ExprCursor.md) (class): Flyweight row cursor over table Expr.
- [`HirSnapshot.ExprTag`](HirSnapshot.ExprTag.md) (enum class): Discriminated variant tags of sum-table Expr.
- [`HirSnapshot.ModuleUnitCursor`](HirSnapshot.ModuleUnitCursor.md) (class): Flyweight row cursor over table ModuleUnit.
- [`HirSnapshot.Peek`](HirSnapshot.Peek.md) (record): Header summary inspected before full frame validation.
- [`HirSnapshot.Segment`](HirSnapshot.Segment.md) (class): Zero-copy MemorySegment reader for HirSnapshot.
- [`HirSnapshot.SymbolCursor`](HirSnapshot.SymbolCursor.md) (class): Flyweight row cursor over table Symbol.

## Fields

### WIRE_RULES
<a id="WIRE_RULES"></a>`public static final int WIRE_RULES`. Wire-rule version of the snapshot codec. Cite: `fixture/snapshots/HirSnapshot.html#WIRE_RULES`
Constant value: `1`.

### NO_REF
<a id="NO_REF"></a>`public static final int NO_REF`. Absent optional string or row reference sentinel. Cite: `fixture/snapshots/HirSnapshot.html#NO_REF`
Constant value: `-1`.

### MAGIC
<a id="MAGIC"></a>`public static final int MAGIC`. Declared 32-bit magic word of `Hir`. Cite: `fixture/snapshots/HirSnapshot.html#MAGIC`
Constant value: `827476296`.

### VERSION
<a id="VERSION"></a>`public static final int VERSION`. Declared format version of `Hir`. Cite: `fixture/snapshots/HirSnapshot.html#VERSION`
Constant value: `1`.

### FINGERPRINT
<a id="FINGERPRINT"></a>`public static final long FINGERPRINT`. Pinned 64-bit layout fingerprint of `Hir`. Cite: `fixture/snapshots/HirSnapshot.html#FINGERPRINT`
Constant value: `-5141342384748656690L`.

### MAX_BYTES
<a id="MAX_BYTES"></a>`public static final int MAX_BYTES`. Maximum encoded frame size in bytes. Cite: `fixture/snapshots/HirSnapshot.html#MAX_BYTES`
Constant value: `65536`.

### MAX_ROWS
<a id="MAX_ROWS"></a>`public static final int MAX_ROWS`. Maximum total rows across all tables. Cite: `fixture/snapshots/HirSnapshot.html#MAX_ROWS`
Constant value: `256`.

### MAX_STRINGS
<a id="MAX_STRINGS"></a>`public static final int MAX_STRINGS`. Maximum deduplicated strings in the string table. Cite: `fixture/snapshots/HirSnapshot.html#MAX_STRINGS`
Constant value: `64`.

### TABLE_EXPR
<a id="TABLE_EXPR"></a>`public static final int TABLE_EXPR`. Table index of `Expr` in the snapshot directory. Cite: `fixture/snapshots/HirSnapshot.html#TABLE_EXPR`
Constant value: `0`.

### TAG_EXPR_INT_LIT
<a id="TAG_EXPR_INT_LIT"></a>`public static final int TAG_EXPR_INT_LIT`. Variant tag of `Expr.IntLit`. Cite: `fixture/snapshots/HirSnapshot.html#TAG_EXPR_INT_LIT`
Constant value: `0`.

### TAG_EXPR_STR_LIT
<a id="TAG_EXPR_STR_LIT"></a>`public static final int TAG_EXPR_STR_LIT`. Variant tag of `Expr.StrLit`. Cite: `fixture/snapshots/HirSnapshot.html#TAG_EXPR_STR_LIT`
Constant value: `1`.

### TAG_EXPR_BINARY
<a id="TAG_EXPR_BINARY"></a>`public static final int TAG_EXPR_BINARY`. Variant tag of `Expr.Binary`. Cite: `fixture/snapshots/HirSnapshot.html#TAG_EXPR_BINARY`
Constant value: `2`.

### TAG_EXPR_CALL
<a id="TAG_EXPR_CALL"></a>`public static final int TAG_EXPR_CALL`. Variant tag of `Expr.Call`. Cite: `fixture/snapshots/HirSnapshot.html#TAG_EXPR_CALL`
Constant value: `3`.

### TABLE_MODULE_UNIT
<a id="TABLE_MODULE_UNIT"></a>`public static final int TABLE_MODULE_UNIT`. Table index of `ModuleUnit` in the snapshot directory. Cite: `fixture/snapshots/HirSnapshot.html#TABLE_MODULE_UNIT`
Constant value: `1`.

### TABLE_SYMBOL
<a id="TABLE_SYMBOL"></a>`public static final int TABLE_SYMBOL`. Table index of `Symbol` in the snapshot directory. Cite: `fixture/snapshots/HirSnapshot.html#TABLE_SYMBOL`
Constant value: `2`.

### CLASS_INCOMPATIBLE
<a id="CLASS_INCOMPATIBLE"></a>`public static final int CLASS_INCOMPATIBLE`. Error class for incompatible magic, version, fingerprint, or header word. Cite: `fixture/snapshots/HirSnapshot.html#CLASS_INCOMPATIBLE`
Constant value: `0`.

### CLASS_LIMIT
<a id="CLASS_LIMIT"></a>`public static final int CLASS_LIMIT`. Error class for exceeded resource limits. Cite: `fixture/snapshots/HirSnapshot.html#CLASS_LIMIT`
Constant value: `1`.

### CLASS_CORRUPT
<a id="CLASS_CORRUPT"></a>`public static final int CLASS_CORRUPT`. Error class for malformed or corrupt snapshot bytes. Cite: `fixture/snapshots/HirSnapshot.html#CLASS_CORRUPT`
Constant value: `2`.

### ERR_TRUNCATED
<a id="ERR_TRUNCATED"></a>`public static final int ERR_TRUNCATED`. Error kind: frame is shorter than the 48-byte snapshot header. Cite: `fixture/snapshots/HirSnapshot.html#ERR_TRUNCATED`
Constant value: `0`.

### ERR_TOO_LARGE
<a id="ERR_TOO_LARGE"></a>`public static final int ERR_TOO_LARGE`. Error kind: frame exceeds `MAX_BYTES`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_TOO_LARGE`
Constant value: `1`.

### ERR_BAD_MAGIC
<a id="ERR_BAD_MAGIC"></a>`public static final int ERR_BAD_MAGIC`. Error kind: header magic does not match `MAGIC`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_MAGIC`
Constant value: `2`.

### ERR_BAD_VERSION
<a id="ERR_BAD_VERSION"></a>`public static final int ERR_BAD_VERSION`. Error kind: header version does not match `VERSION`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_VERSION`
Constant value: `3`.

### ERR_BAD_FINGERPRINT
<a id="ERR_BAD_FINGERPRINT"></a>`public static final int ERR_BAD_FINGERPRINT`. Error kind: header layout fingerprint does not match `FINGERPRINT`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_FINGERPRINT`
Constant value: `4`.

### ERR_BAD_HEADER
<a id="ERR_BAD_HEADER"></a>`public static final int ERR_BAD_HEADER`. Error kind: malformed header or non-zero reserved directory word. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_HEADER`
Constant value: `5`.

### ERR_HEADER_REJECTED
<a id="ERR_HEADER_REJECTED"></a>`public static final int ERR_HEADER_REJECTED`. Error kind: caller predicate rejected the header word. Cite: `fixture/snapshots/HirSnapshot.html#ERR_HEADER_REJECTED`
Constant value: `6`.

### ERR_TOO_MANY_STRINGS
<a id="ERR_TOO_MANY_STRINGS"></a>`public static final int ERR_TOO_MANY_STRINGS`. Error kind: string count exceeds `MAX_STRINGS`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_TOO_MANY_STRINGS`
Constant value: `7`.

### ERR_TOO_MANY_ROWS
<a id="ERR_TOO_MANY_ROWS"></a>`public static final int ERR_TOO_MANY_ROWS`. Error kind: total row count exceeds `MAX_ROWS`. Cite: `fixture/snapshots/HirSnapshot.html#ERR_TOO_MANY_ROWS`
Constant value: `8`.

### ERR_BAD_LENGTH
<a id="ERR_BAD_LENGTH"></a>`public static final int ERR_BAD_LENGTH`. Error kind: frame byte length does not match section sizes. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_LENGTH`
Constant value: `9`.

### ERR_BAD_ROOT
<a id="ERR_BAD_ROOT"></a>`public static final int ERR_BAD_ROOT`. Error kind: root table or root row is invalid. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_ROOT`
Constant value: `10`.

### ERR_BAD_STRING_TABLE
<a id="ERR_BAD_STRING_TABLE"></a>`public static final int ERR_BAD_STRING_TABLE`. Error kind: malformed string-end table or non-zero string padding. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_STRING_TABLE`
Constant value: `11`.

### ERR_BAD_UTF8
<a id="ERR_BAD_UTF8"></a>`public static final int ERR_BAD_UTF8`. Error kind: invalid UTF-8 sequence in string table. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_UTF8`
Constant value: `12`.

### ERR_BAD_POOL
<a id="ERR_BAD_POOL"></a>`public static final int ERR_BAD_POOL`. Error kind: out-of-bounds, misaligned, or non-zero-padded pool region. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_POOL`
Constant value: `13`.

### ERR_BAD_TAG
<a id="ERR_BAD_TAG"></a>`public static final int ERR_BAD_TAG`. Error kind: unknown variant wire tag in a discriminated sum-table. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_TAG`
Constant value: `14`.

### ERR_BAD_ROW
<a id="ERR_BAD_ROW"></a>`public static final int ERR_BAD_ROW`. Error kind: non-zero reserved, alignment-gap, or trailing byte in a row. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_ROW`
Constant value: `15`.

### ERR_BAD_VALUE
<a id="ERR_BAD_VALUE"></a>`public static final int ERR_BAD_VALUE`. Error kind: invalid boolean, unlisted enum value, or unknown flag bit. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_VALUE`
Constant value: `16`.

### ERR_BAD_STRING
<a id="ERR_BAD_STRING"></a>`public static final int ERR_BAD_STRING`. Error kind: string ID is out of bounds. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_STRING`
Constant value: `17`.

### ERR_BAD_REF
<a id="ERR_BAD_REF"></a>`public static final int ERR_BAD_REF`. Error kind: row reference is out of bounds. Cite: `fixture/snapshots/HirSnapshot.html#ERR_BAD_REF`
Constant value: `18`.

### ERR_FIELD_TOO_LONG
<a id="ERR_FIELD_TOO_LONG"></a>`public static final int ERR_FIELD_TOO_LONG`. Error kind: variable column exceeds its declared `max=` limit. Cite: `fixture/snapshots/HirSnapshot.html#ERR_FIELD_TOO_LONG`
Constant value: `19`.

## Methods

### errorClass(int)
<a id="errorClass(int)"></a>`public static int errorClass(int kind)`. Returns the error class (`CLASS_*`) of `kind`. Cite: `fixture/snapshots/HirSnapshot.html#errorClass(int)`
Parameters: `kind` `int`: the `ERR_*` error code.
Returns `int`: the error class constant.

### errorName(int)
<a id="errorName(int)"></a>`public static String errorName(int kind)`. Returns the canonical error name of `kind`. Cite: `fixture/snapshots/HirSnapshot.html#errorName(int)`
Parameters: `kind` `int`: the `ERR_*` error code.
Returns `String`: the canonical error name.

### peekBytes(byte[])
<a id="peekBytes(byte[])"></a>`public static HirSnapshot.Peek peekBytes(byte[] bytes)`. Peeks header metadata from `bytes`. Cite: `fixture/snapshots/HirSnapshot.html#peekBytes(byte[])`
Parameters: `bytes` `byte[]`: the encoded snapshot bytes.
Returns `HirSnapshot.Peek`: the header summary.
Throws: `HirException` (unchecked): if truncated or magic mismatches.

### peekBytes(byte[], int, int)
<a id="peekBytes(byte[],int,int)"></a>`public static HirSnapshot.Peek peekBytes(byte[] bytes, int offset, int length)`. Peeks header metadata from a slice of `bytes`. Cite: `fixture/snapshots/HirSnapshot.html#peekBytes(byte[],int,int)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset.
`length` `int`: the slice byte length.
Returns `HirSnapshot.Peek`: the header summary.
Throws: `HirException` (unchecked): if truncated or magic mismatches.

### peekSegment(MemorySegment)
<a id="peekSegment(java.lang.foreign.MemorySegment)"></a>`public static HirSnapshot.Peek peekSegment(MemorySegment segment)`. Peeks header metadata from `segment`. Cite: `fixture/snapshots/HirSnapshot.html#peekSegment(java.lang.foreign.MemorySegment)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
Returns `HirSnapshot.Peek`: the header summary.
Throws: `HirException` (unchecked): if truncated or magic mismatches.

### byteLength()
<a id="byteLength()"></a>`public final long byteLength()`. Returns the validated byte length of this snapshot frame. Cite: `fixture/snapshots/HirSnapshot.html#byteLength()`
Returns `long`: the byte length.

### rootTable()
<a id="rootTable()"></a>`public final int rootTable()`. Returns the root table index (`TABLE_*`). Cite: `fixture/snapshots/HirSnapshot.html#rootTable()`
Returns `int`: the root table index.

### rootRow()
<a id="rootRow()"></a>`public final int rootRow()`. Returns the zero-based root row index in `rootTable()`. Cite: `fixture/snapshots/HirSnapshot.html#rootRow()`
Returns `int`: the root row index.

### stringCount()
<a id="stringCount()"></a>`public final int stringCount()`. Returns the number of interned strings in the string table. Cite: `fixture/snapshots/HirSnapshot.html#stringCount()`
Returns `int`: the string count.

### string(int)
<a id="string(int)"></a>`public final String string(int id)`. Decodes interned string `id` from the string table. Cite: `fixture/snapshots/HirSnapshot.html#string(int)`
Parameters: `id` `int`: the zero-based string ID.
Returns `String`: the decoded string.

### fromBytes(byte[], IntPredicate)
<a id="fromBytes(byte[],java.util.function.IntPredicate)"></a>`public static HirSnapshot.Bytes fromBytes(byte[] bytes, IntPredicate acceptHeader)`. Validates a byte array and returns a zero-copy `Bytes` snapshot view. Cite: `fixture/snapshots/HirSnapshot.html#fromBytes(byte[],java.util.function.IntPredicate)`
Parameters: `bytes` `byte[]`: the encoded snapshot bytes.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `HirSnapshot.Bytes`: the validated snapshot view.
Throws: `HirException` (unchecked): if validation fails.

### fromBytes(byte[], int, …)
<a id="fromBytes(byte[],int,int,java.util.function.IntPredicate)"></a>`public static HirSnapshot.Bytes fromBytes( byte[] bytes, int offset, int length, IntPredicate acceptHeader)`. Validates a byte-array slice and returns a zero-copy `Bytes` snapshot view. Cite: `fixture/snapshots/HirSnapshot.html#fromBytes(byte[],int,int,java.util.function.IntPredicate)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset in `bytes`.
`length` `int`: the slice byte length.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `HirSnapshot.Bytes`: the validated snapshot view.
Throws: `HirException` (unchecked): if validation fails.

### checkBytes(byte[], int, …)
<a id="checkBytes(byte[],int,int,java.util.function.IntPredicate)"></a>`public static int[] checkBytes( byte[] bytes, int offset, int length, IntPredicate acceptHeader)`. Checks a byte-array slice without throwing on format errors. Cite: `fixture/snapshots/HirSnapshot.html#checkBytes(byte[],int,int,java.util.function.IntPredicate)`
Parameters: `bytes` `byte[]`: the backing byte array.
`offset` `int`: the slice start offset.
`length` `int`: the slice byte length.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `int[]`: `null` when valid, or `int[] {kind, offset, row}` on error.

### fromSegment(MemorySegment, IntPredicate)
<a id="fromSegment(java.lang.foreign.MemorySegment,java.util.function.IntPredicate)"></a>`public static HirSnapshot.Segment fromSegment( MemorySegment segment, IntPredicate acceptHeader)`. Validates a `MemorySegment` and returns a read-only `Segment` snapshot view. Cite: `fixture/snapshots/HirSnapshot.html#fromSegment(java.lang.foreign.MemorySegment,java.util.function.IntPredicate)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `HirSnapshot.Segment`: the validated snapshot view.
Throws: `HirException` (unchecked): if validation fails.

### fromSegment(MemorySegment, long, …)
<a id="fromSegment(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena,java.util.function.IntPredicate)"></a>`public static HirSnapshot.Segment fromSegment( MemorySegment pointer, long byteLength, Arena scope, IntPredicate acceptHeader)`. Scopes `pointer` to `byteLength` in `scope` and validates it. Cite: `fixture/snapshots/HirSnapshot.html#fromSegment(java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena,java.util.function.IntPredicate)`
Parameters: `pointer` `MemorySegment`: the native address segment.
`byteLength` `long`: the snapshot byte length.
`scope` `Arena`: the arena governing the returned view lifetime.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `HirSnapshot.Segment`: the validated read-only segment view.
Throws: `HirException` (unchecked): if validation fails.

### checkSegment(MemorySegment, IntPredicate)
<a id="checkSegment(java.lang.foreign.MemorySegment,java.util.function.IntPredicate)"></a>`public static int[] checkSegment(MemorySegment segment, IntPredicate acceptHeader)`. Checks a `MemorySegment` without throwing on format errors. Cite: `fixture/snapshots/HirSnapshot.html#checkSegment(java.lang.foreign.MemorySegment,java.util.function.IntPredicate)`
Parameters: `segment` `MemorySegment`: the backing memory segment.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `int[]`: `null` when valid, or `int[] {kind, offset, row}` on error.

### apiLevel()
<a id="apiLevel()"></a>`public final int apiLevel()`. Returns header word `api_level`. Cite: `fixture/snapshots/HirSnapshot.html#apiLevel()`
Returns `int`: the 32-bit header word.

### exprCount()
<a id="exprCount()"></a>`public final int exprCount()`. Returns the row count of table `Expr`. Cite: `fixture/snapshots/HirSnapshot.html#exprCount()`
Returns `int`: the number of rows.

### exprTag(int)
<a id="exprTag(int)"></a>`public final int exprTag(int row)`. Returns the raw 16-bit variant tag of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#exprTag(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the variant wire tag.

### exprTagEnum(int)
<a id="exprTagEnum(int)"></a>`public final HirSnapshot.ExprTag exprTagEnum(int row)`. Returns the typed variant tag of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#exprTagEnum(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `HirSnapshot.ExprTag`: the variant tag constant.

### expr_spanStart(int)
<a id="expr_spanStart(int)"></a>`public final int expr_spanStart(int row)`. Reads column `span_start` of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_spanStart(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the column value.

### expr_spanEnd(int)
<a id="expr_spanEnd(int)"></a>`public final int expr_spanEnd(int row)`. Reads column `span_end` of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_spanEnd(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the column value.

### expr_IntLit_value(int)
<a id="expr_IntLit_value(int)"></a>`public final long expr_IntLit_value(int row)`. Reads column `value` of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_IntLit_value(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `long`: the column value.

### expr_IntLit_hexLiteral(int)
<a id="expr_IntLit_hexLiteral(int)"></a>`public final boolean expr_IntLit_hexLiteral(int row)`. Reads column `hex_literal` of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_IntLit_hexLiteral(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `boolean`: the column value.

### expr_StrLit_textId(int)
<a id="expr_StrLit_textId(int)"></a>`public final int expr_StrLit_textId(int row)`. Returns the string-table ID of `text` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_StrLit_textId(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the string ID, or `NO_REF` when absent.

### expr_StrLit_text(int)
<a id="expr_StrLit_text(int)"></a>`public final String expr_StrLit_text(int row)`. Reads string column `text` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_StrLit_text(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `String`: the decoded string.

### expr_Binary_op(int)
<a id="expr_Binary_op(int)"></a>`public final byte expr_Binary_op(int row)`. Reads column `op` of `Expr` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Binary_op(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `byte`: the column value.

### expr_Binary_lhs(int)
<a id="expr_Binary_lhs(int)"></a>`public final int expr_Binary_lhs(int row)`. Returns the referenced `Expr` row index for `lhs` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Binary_lhs(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the target row index, or `NO_REF` when absent.

### expr_Binary_rhs(int)
<a id="expr_Binary_rhs(int)"></a>`public final int expr_Binary_rhs(int row)`. Returns the referenced `Expr` row index for `rhs` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Binary_rhs(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the target row index, or `NO_REF` when absent.

### expr_Call_callee(int)
<a id="expr_Call_callee(int)"></a>`public final int expr_Call_callee(int row)`. Returns the referenced `Symbol` row index for `callee` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Call_callee(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the target row index, or `NO_REF` when absent.

### expr_Call_argsCount(int)
<a id="expr_Call_argsCount(int)"></a>`public final int expr_Call_argsCount(int row)`. Returns the element count of row-list `args` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Call_argsCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### expr_Call_argsAt(int, int)
<a id="expr_Call_argsAt(int,int)"></a>`public final int expr_Call_argsAt(int row, int index)`. Returns element `index` of row-list `args` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Call_argsAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### expr_Call_weightsCount(int)
<a id="expr_Call_weightsCount(int)"></a>`public final int expr_Call_weightsCount(int row)`. Returns the element count of scalar-list `weights` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Call_weightsCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### expr_Call_weightsAt(int, int)
<a id="expr_Call_weightsAt(int,int)"></a>`public final double expr_Call_weightsAt(int row, int index)`. Returns element `index` of scalar-list `weights` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#expr_Call_weightsAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `double`: the scalar element.

### exprCursor()
<a id="exprCursor()"></a>`public final HirSnapshot.ExprCursor exprCursor()`. Creates a cursor positioned before row `0` of `Expr`. Cite: `fixture/snapshots/HirSnapshot.html#exprCursor()`
Returns `HirSnapshot.ExprCursor`: a new flyweight cursor.

### exprCursor(int)
<a id="exprCursor(int)"></a>`public final HirSnapshot.ExprCursor exprCursor(int row)`. Creates a cursor positioned at `row` of `Expr`. Cite: `fixture/snapshots/HirSnapshot.html#exprCursor(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `HirSnapshot.ExprCursor`: a new flyweight cursor.

### moduleUnitCount()
<a id="moduleUnitCount()"></a>`public final int moduleUnitCount()`. Returns the row count of table `ModuleUnit`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnitCount()`
Returns `int`: the number of rows.

### moduleUnit_nameId(int)
<a id="moduleUnit_nameId(int)"></a>`public final int moduleUnit_nameId(int row)`. Returns the string-table ID of `name` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnit_nameId(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the string ID, or `NO_REF` when absent.

### moduleUnit_name(int)
<a id="moduleUnit_name(int)"></a>`public final String moduleUnit_name(int row)`. Reads string column `name` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnit_name(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `String`: the decoded string.

### moduleUnit_symbolsCount(int)
<a id="moduleUnit_symbolsCount(int)"></a>`public final int moduleUnit_symbolsCount(int row)`. Returns the element count of row-list `symbols` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnit_symbolsCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### moduleUnit_symbolsAt(int, int)
<a id="moduleUnit_symbolsAt(int,int)"></a>`public final int moduleUnit_symbolsAt(int row, int index)`. Returns element `index` of row-list `symbols` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnit_symbolsAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### moduleUnitCursor()
<a id="moduleUnitCursor()"></a>`public final HirSnapshot.ModuleUnitCursor moduleUnitCursor()`. Creates a cursor positioned before row `0` of `ModuleUnit`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnitCursor()`
Returns `HirSnapshot.ModuleUnitCursor`: a new flyweight cursor.

### moduleUnitCursor(int)
<a id="moduleUnitCursor(int)"></a>`public final HirSnapshot.ModuleUnitCursor moduleUnitCursor(int row)`. Creates a cursor positioned at `row` of `ModuleUnit`. Cite: `fixture/snapshots/HirSnapshot.html#moduleUnitCursor(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `HirSnapshot.ModuleUnitCursor`: a new flyweight cursor.

### symbolCount()
<a id="symbolCount()"></a>`public final int symbolCount()`. Returns the row count of table `Symbol`. Cite: `fixture/snapshots/HirSnapshot.html#symbolCount()`
Returns `int`: the number of rows.

### symbol_nameId(int)
<a id="symbol_nameId(int)"></a>`public final int symbol_nameId(int row)`. Returns the string-table ID of `name` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_nameId(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the string ID, or `NO_REF` when absent.

### symbol_name(int)
<a id="symbol_name(int)"></a>`public final String symbol_name(int row)`. Reads string column `name` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_name(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `String`: the decoded string.

### symbol_docId(int)
<a id="symbol_docId(int)"></a>`public final int symbol_docId(int row)`. Returns the string-table ID of `doc` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_docId(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the string ID, or `NO_REF` when absent.

### symbol_doc(int)
<a id="symbol_doc(int)"></a>`public final String symbol_doc(int row)`. Reads string column `doc` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_doc(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `String`: the decoded string, or `null` when absent.

### symbol_modifiers(int)
<a id="symbol_modifiers(int)"></a>`public final short symbol_modifiers(int row)`. Reads column `modifiers` of `Symbol` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_modifiers(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `short`: the column value.

### symbol_body(int)
<a id="symbol_body(int)"></a>`public final int symbol_body(int row)`. Returns the referenced `Expr` row index for `body` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_body(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the target row index, or `NO_REF` when absent.

### symbol_overloadsCount(int)
<a id="symbol_overloadsCount(int)"></a>`public final int symbol_overloadsCount(int row)`. Returns the element count of row-list `overloads` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_overloadsCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### symbol_overloadsAt(int, int)
<a id="symbol_overloadsAt(int,int)"></a>`public final int symbol_overloadsAt(int row, int index)`. Returns element `index` of row-list `overloads` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_overloadsAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the referenced row index.

### symbol_lineTableCount(int)
<a id="symbol_lineTableCount(int)"></a>`public final int symbol_lineTableCount(int row)`. Returns the element count of scalar-list `line_table` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_lineTableCount(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the element count.

### symbol_lineTableAt(int, int)
<a id="symbol_lineTableAt(int,int)"></a>`public final int symbol_lineTableAt(int row, int index)`. Returns element `index` of scalar-list `line_table` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_lineTableAt(int,int)`
Parameters: `row` `int`: the zero-based row index.
`index` `int`: the zero-based element index.
Returns `int`: the scalar element.

### symbol_metadata(int)
<a id="symbol_metadata(int)"></a>`public final byte[] symbol_metadata(int row)`. Copies byte-slice column `metadata` of `Symbol` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_metadata(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `byte[]`: a copy of the byte slice.

### symbol_metadataOffset(int)
<a id="symbol_metadataOffset(int)"></a>`public final long symbol_metadataOffset(int row)`. Returns the blob-pool byte offset of `metadata` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_metadataOffset(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `long`: the absolute byte offset in the snapshot frame.

### symbol_metadataLength(int)
<a id="symbol_metadataLength(int)"></a>`public final int symbol_metadataLength(int row)`. Returns the byte length of `metadata` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_metadataLength(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `int`: the byte length.

### symbol_polarity(int)
<a id="symbol_polarity(int)"></a>`public final byte symbol_polarity(int row)`. Reads column `polarity` of `Symbol` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_polarity(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `byte`: the column value.

### symbol_sentinel(int)
<a id="symbol_sentinel(int)"></a>`public final long symbol_sentinel(int row)`. Reads column `sentinel` of `Symbol` at `row`. Cite: `fixture/snapshots/HirSnapshot.html#symbol_sentinel(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `long`: the column value.

### symbolCursor()
<a id="symbolCursor()"></a>`public final HirSnapshot.SymbolCursor symbolCursor()`. Creates a cursor positioned before row `0` of `Symbol`. Cite: `fixture/snapshots/HirSnapshot.html#symbolCursor()`
Returns `HirSnapshot.SymbolCursor`: a new flyweight cursor.

### symbolCursor(int)
<a id="symbolCursor(int)"></a>`public final HirSnapshot.SymbolCursor symbolCursor(int row)`. Creates a cursor positioned at `row` of `Symbol`. Cite: `fixture/snapshots/HirSnapshot.html#symbolCursor(int)`
Parameters: `row` `int`: the zero-based row index.
Returns `HirSnapshot.SymbolCursor`: a new flyweight cursor.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
