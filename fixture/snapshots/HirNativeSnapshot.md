---
title: "HirNativeSnapshot"
description: "Zero-copy SubstrateVM Pointer view over arena snapshot Hir."
kind: "class"
id: "fixture.snapshots.HirNativeSnapshot"
module: "Myna"
---

# ◆ HirNativeSnapshot

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md).

```java
public final class HirNativeSnapshot extends HirSnapshot
```

Inheritance: `Object` > [`HirSnapshot`](HirSnapshot.md) > `HirNativeSnapshot`

Zero-copy SubstrateVM `Pointer` view over arena snapshot `Hir`.

## Methods

### fromPointer(Pointer, long, IntPredicate)
<a id="fromPointer(org.graalvm.word.Pointer,long,java.util.function.IntPredicate)"></a>`public static HirNativeSnapshot fromPointer( Pointer pointer, long byteLength, IntPredicate acceptHeader)`. Validates native memory at `pointer` and returns a zero-copy SVM view. Cite: `fixture/snapshots/HirNativeSnapshot.html#fromPointer(org.graalvm.word.Pointer,long,java.util.function.IntPredicate)`
Parameters: `pointer` `Pointer`: the native base pointer (must remain live while the view is used).
`byteLength` `long`: the frame byte length.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `HirNativeSnapshot`: the validated native snapshot view.
Throws: `HirException` (unchecked): if validation fails.

### checkPointer(Pointer, long, IntPredicate)
<a id="checkPointer(org.graalvm.word.Pointer,long,java.util.function.IntPredicate)"></a>`public static int[] checkPointer(Pointer pointer, long byteLength, IntPredicate acceptHeader)`. Checks native memory at `pointer` without throwing on format errors. Cite: `fixture/snapshots/HirNativeSnapshot.html#checkPointer(org.graalvm.word.Pointer,long,java.util.function.IntPredicate)`
Parameters: `pointer` `Pointer`: the native base pointer.
`byteLength` `long`: the frame byte length.
`acceptHeader` `IntPredicate`: predicate validating the declared header word.
Returns `int[]`: `null` when valid, or `int[] {kind, offset, row}` on error.

### pointer()
<a id="pointer()"></a>`public Pointer pointer()`. Returns the underlying native base pointer of this snapshot. Cite: `fixture/snapshots/HirNativeSnapshot.html#pointer()`
Returns `Pointer`: the native base pointer.

### stringPointer(int)
<a id="stringPointer(int)"></a>`public Pointer stringPointer(int id)`. Returns the native pointer to UTF-8 bytes of string `id`. Cite: `fixture/snapshots/HirNativeSnapshot.html#stringPointer(int)`
Parameters: `id` `int`: the string-table ID.
Returns `Pointer`: the native UTF-8 byte pointer.

### pointerAt(long)
<a id="pointerAt(long)"></a>`public Pointer pointerAt(long absoluteOffset)`. Returns the native pointer to `absoluteOffset` inside this snapshot. Cite: `fixture/snapshots/HirNativeSnapshot.html#pointerAt(long)`
Parameters: `absoluteOffset` `long`: the validated byte offset inside the snapshot frame.
Returns `Pointer`: the native pointer at `absoluteOffset`.

## Inherited members

- From class [`HirSnapshot`](HirSnapshot.md): [`CLASS_CORRUPT`](HirSnapshot.md#CLASS_CORRUPT), [`CLASS_INCOMPATIBLE`](HirSnapshot.md#CLASS_INCOMPATIBLE), [`CLASS_LIMIT`](HirSnapshot.md#CLASS_LIMIT), [`ERR_BAD_FINGERPRINT`](HirSnapshot.md#ERR_BAD_FINGERPRINT), [`ERR_BAD_HEADER`](HirSnapshot.md#ERR_BAD_HEADER), [`ERR_BAD_LENGTH`](HirSnapshot.md#ERR_BAD_LENGTH), [`ERR_BAD_MAGIC`](HirSnapshot.md#ERR_BAD_MAGIC), [`ERR_BAD_POOL`](HirSnapshot.md#ERR_BAD_POOL), [`ERR_BAD_REF`](HirSnapshot.md#ERR_BAD_REF), [`ERR_BAD_ROOT`](HirSnapshot.md#ERR_BAD_ROOT), [`ERR_BAD_ROW`](HirSnapshot.md#ERR_BAD_ROW), [`ERR_BAD_STRING`](HirSnapshot.md#ERR_BAD_STRING), [`ERR_BAD_STRING_TABLE`](HirSnapshot.md#ERR_BAD_STRING_TABLE), [`ERR_BAD_TAG`](HirSnapshot.md#ERR_BAD_TAG), [`ERR_BAD_UTF8`](HirSnapshot.md#ERR_BAD_UTF8), [`ERR_BAD_VALUE`](HirSnapshot.md#ERR_BAD_VALUE), [`ERR_BAD_VERSION`](HirSnapshot.md#ERR_BAD_VERSION), [`ERR_FIELD_TOO_LONG`](HirSnapshot.md#ERR_FIELD_TOO_LONG), [`ERR_HEADER_REJECTED`](HirSnapshot.md#ERR_HEADER_REJECTED), [`ERR_TOO_LARGE`](HirSnapshot.md#ERR_TOO_LARGE), [`ERR_TOO_MANY_ROWS`](HirSnapshot.md#ERR_TOO_MANY_ROWS), [`ERR_TOO_MANY_STRINGS`](HirSnapshot.md#ERR_TOO_MANY_STRINGS), [`ERR_TRUNCATED`](HirSnapshot.md#ERR_TRUNCATED), [`FINGERPRINT`](HirSnapshot.md#FINGERPRINT), [`MAGIC`](HirSnapshot.md#MAGIC), [`MAX_BYTES`](HirSnapshot.md#MAX_BYTES), [`MAX_ROWS`](HirSnapshot.md#MAX_ROWS), [`MAX_STRINGS`](HirSnapshot.md#MAX_STRINGS), [`NO_REF`](HirSnapshot.md#NO_REF), [`TABLE_EXPR`](HirSnapshot.md#TABLE_EXPR), [`TABLE_MODULE_UNIT`](HirSnapshot.md#TABLE_MODULE_UNIT), [`TABLE_SYMBOL`](HirSnapshot.md#TABLE_SYMBOL), [`TAG_EXPR_BINARY`](HirSnapshot.md#TAG_EXPR_BINARY), [`TAG_EXPR_CALL`](HirSnapshot.md#TAG_EXPR_CALL), [`TAG_EXPR_INT_LIT`](HirSnapshot.md#TAG_EXPR_INT_LIT), [`TAG_EXPR_STR_LIT`](HirSnapshot.md#TAG_EXPR_STR_LIT), [`VERSION`](HirSnapshot.md#VERSION), [`WIRE_RULES`](HirSnapshot.md#WIRE_RULES), [`apiLevel`](HirSnapshot.md#apiLevel%28%29), [`byteLength`](HirSnapshot.md#byteLength%28%29), [`checkBytes`](HirSnapshot.md#checkBytes%28byte[],int,int,java.util.function.IntPredicate%29), [`checkSegment`](HirSnapshot.md#checkSegment%28java.lang.foreign.MemorySegment,java.util.function.IntPredicate%29), [`errorClass`](HirSnapshot.md#errorClass%28int%29), [`errorName`](HirSnapshot.md#errorName%28int%29), [`exprCount`](HirSnapshot.md#exprCount%28%29), [`exprCursor`](HirSnapshot.md#exprCursor%28%29), [`exprCursor`](HirSnapshot.md#exprCursor%28int%29), [`exprTag`](HirSnapshot.md#exprTag%28int%29), [`exprTagEnum`](HirSnapshot.md#exprTagEnum%28int%29), [`expr_Binary_lhs`](HirSnapshot.md#expr_Binary_lhs%28int%29), [`expr_Binary_op`](HirSnapshot.md#expr_Binary_op%28int%29), [`expr_Binary_rhs`](HirSnapshot.md#expr_Binary_rhs%28int%29), [`expr_Call_argsAt`](HirSnapshot.md#expr_Call_argsAt%28int,int%29), [`expr_Call_argsCount`](HirSnapshot.md#expr_Call_argsCount%28int%29), [`expr_Call_callee`](HirSnapshot.md#expr_Call_callee%28int%29), [`expr_Call_weightsAt`](HirSnapshot.md#expr_Call_weightsAt%28int,int%29), [`expr_Call_weightsCount`](HirSnapshot.md#expr_Call_weightsCount%28int%29), [`expr_IntLit_hexLiteral`](HirSnapshot.md#expr_IntLit_hexLiteral%28int%29), [`expr_IntLit_value`](HirSnapshot.md#expr_IntLit_value%28int%29), [`expr_StrLit_text`](HirSnapshot.md#expr_StrLit_text%28int%29), [`expr_StrLit_textId`](HirSnapshot.md#expr_StrLit_textId%28int%29), [`expr_spanEnd`](HirSnapshot.md#expr_spanEnd%28int%29), [`expr_spanStart`](HirSnapshot.md#expr_spanStart%28int%29), [`fromBytes`](HirSnapshot.md#fromBytes%28byte[],int,int,java.util.function.IntPredicate%29), [`fromBytes`](HirSnapshot.md#fromBytes%28byte[],java.util.function.IntPredicate%29), [`fromSegment`](HirSnapshot.md#fromSegment%28java.lang.foreign.MemorySegment,java.util.function.IntPredicate%29), [`fromSegment`](HirSnapshot.md#fromSegment%28java.lang.foreign.MemorySegment,long,java.lang.foreign.Arena,java.util.function.IntPredicate%29), [`moduleUnitCount`](HirSnapshot.md#moduleUnitCount%28%29), [`moduleUnitCursor`](HirSnapshot.md#moduleUnitCursor%28%29), [`moduleUnitCursor`](HirSnapshot.md#moduleUnitCursor%28int%29), [`moduleUnit_name`](HirSnapshot.md#moduleUnit_name%28int%29), [`moduleUnit_nameId`](HirSnapshot.md#moduleUnit_nameId%28int%29), [`moduleUnit_symbolsAt`](HirSnapshot.md#moduleUnit_symbolsAt%28int,int%29), [`moduleUnit_symbolsCount`](HirSnapshot.md#moduleUnit_symbolsCount%28int%29), [`peekBytes`](HirSnapshot.md#peekBytes%28byte[]%29), [`peekBytes`](HirSnapshot.md#peekBytes%28byte[],int,int%29), [`peekSegment`](HirSnapshot.md#peekSegment%28java.lang.foreign.MemorySegment%29), [`rootRow`](HirSnapshot.md#rootRow%28%29), [`rootTable`](HirSnapshot.md#rootTable%28%29), [`string`](HirSnapshot.md#string%28int%29), [`stringCount`](HirSnapshot.md#stringCount%28%29), [`symbolCount`](HirSnapshot.md#symbolCount%28%29), [`symbolCursor`](HirSnapshot.md#symbolCursor%28%29), [`symbolCursor`](HirSnapshot.md#symbolCursor%28int%29), [`symbol_body`](HirSnapshot.md#symbol_body%28int%29), [`symbol_doc`](HirSnapshot.md#symbol_doc%28int%29), [`symbol_docId`](HirSnapshot.md#symbol_docId%28int%29), [`symbol_lineTableAt`](HirSnapshot.md#symbol_lineTableAt%28int,int%29), [`symbol_lineTableCount`](HirSnapshot.md#symbol_lineTableCount%28int%29), [`symbol_metadata`](HirSnapshot.md#symbol_metadata%28int%29), [`symbol_metadataLength`](HirSnapshot.md#symbol_metadataLength%28int%29), [`symbol_metadataOffset`](HirSnapshot.md#symbol_metadataOffset%28int%29), [`symbol_modifiers`](HirSnapshot.md#symbol_modifiers%28int%29), [`symbol_name`](HirSnapshot.md#symbol_name%28int%29), [`symbol_nameId`](HirSnapshot.md#symbol_nameId%28int%29), [`symbol_overloadsAt`](HirSnapshot.md#symbol_overloadsAt%28int,int%29), [`symbol_overloadsCount`](HirSnapshot.md#symbol_overloadsCount%28int%29), [`symbol_polarity`](HirSnapshot.md#symbol_polarity%28int%29), [`symbol_sentinel`](HirSnapshot.md#symbol_sentinel%28int%29)
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
