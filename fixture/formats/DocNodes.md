---
title: "DocNodes"
description: "Family Doc: tags, error codes, the validating core and static accessors over validated bytes."
kind: "class"
id: "fixture.formats.DocNodes"
module: "Myna"
---

# ◆ DocNodes

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.formats`](index.md).

```java
public final class DocNodes
```

Inheritance: `Object` > `DocNodes`

Family `Doc`: tags, error codes, the validating core and static accessors over validated bytes.

## Fields

### WIRE_RULES
<a id="WIRE_RULES"></a>`public static final int WIRE_RULES`. The wire-rule version used by the generated codec. Cite: `fixture/formats/DocNodes.html#WIRE_RULES`
Constant value: `1`.

### NO_REF
<a id="NO_REF"></a>`public static final int NO_REF`. An absent optional reference. Cite: `fixture/formats/DocNodes.html#NO_REF`
Constant value: `-1`.

### TAG_STYLE
<a id="TAG_STYLE"></a>`public static final int TAG_STYLE`. Wire tag for a `Style` node. Cite: `fixture/formats/DocNodes.html#TAG_STYLE`
Constant value: `1`.

### TAG_PARAGRAPH
<a id="TAG_PARAGRAPH"></a>`public static final int TAG_PARAGRAPH`. Wire tag for a `Paragraph` node. Cite: `fixture/formats/DocNodes.html#TAG_PARAGRAPH`
Constant value: `2`.

### TAG_RAW_TEXT
<a id="TAG_RAW_TEXT"></a>`public static final int TAG_RAW_TEXT`. Wire tag for a `RawText` node. Cite: `fixture/formats/DocNodes.html#TAG_RAW_TEXT`
Constant value: `3`.

### TAG_SECTION
<a id="TAG_SECTION"></a>`public static final int TAG_SECTION`. Wire tag for a `Section` node. Cite: `fixture/formats/DocNodes.html#TAG_SECTION`
Constant value: `4`.

### TAG_DOCUMENT
<a id="TAG_DOCUMENT"></a>`public static final int TAG_DOCUMENT`. Wire tag for a `Document` node. Cite: `fixture/formats/DocNodes.html#TAG_DOCUMENT`
Constant value: `5`.

### TAG_META
<a id="TAG_META"></a>`public static final int TAG_META`. Wire tag for a `Meta` node. Cite: `fixture/formats/DocNodes.html#TAG_META`
Constant value: `6`.

### TAG_MARKER
<a id="TAG_MARKER"></a>`public static final int TAG_MARKER`. Wire tag for a `Marker` node. Cite: `fixture/formats/DocNodes.html#TAG_MARKER`
Constant value: `7`.

### BAD_MAGIC
<a id="BAD_MAGIC"></a>`public static final int BAD_MAGIC`. The magic word identifies a different format. Cite: `fixture/formats/DocNodes.html#BAD_MAGIC`
Constant value: `1`.

### BAD_VERSION
<a id="BAD_VERSION"></a>`public static final int BAD_VERSION`. The encoded format version is unsupported. Cite: `fixture/formats/DocNodes.html#BAD_VERSION`
Constant value: `2`.

### BAD_FINGERPRINT
<a id="BAD_FINGERPRINT"></a>`public static final int BAD_FINGERPRINT`. The encoded layout fingerprint differs from the expected layout. Cite: `fixture/formats/DocNodes.html#BAD_FINGERPRINT`
Constant value: `3`.

### HEADER_REJECTED
<a id="HEADER_REJECTED"></a>`public static final int HEADER_REJECTED`. The caller did not accept the header word. Cite: `fixture/formats/DocNodes.html#HEADER_REJECTED`
Constant value: `4`.

### TOO_LARGE
<a id="TOO_LARGE"></a>`public static final int TOO_LARGE`. The file exceeds its byte limit. Cite: `fixture/formats/DocNodes.html#TOO_LARGE`
Constant value: `16`.

### TOO_MANY_STRINGS
<a id="TOO_MANY_STRINGS"></a>`public static final int TOO_MANY_STRINGS`. The string table exceeds its entry limit. Cite: `fixture/formats/DocNodes.html#TOO_MANY_STRINGS`
Constant value: `17`.

### TOO_MANY_NODES
<a id="TOO_MANY_NODES"></a>`public static final int TOO_MANY_NODES`. The node count exceeds its limit. Cite: `fixture/formats/DocNodes.html#TOO_MANY_NODES`
Constant value: `18`.

### FIELD_TOO_LONG
<a id="FIELD_TOO_LONG"></a>`public static final int FIELD_TOO_LONG`. A variable-length field exceeds its schema limit. Cite: `fixture/formats/DocNodes.html#FIELD_TOO_LONG`
Constant value: `19`.

### TOO_DEEP
<a id="TOO_DEEP"></a>`public static final int TOO_DEEP`. Nesting exceeds the depth limit. Cite: `fixture/formats/DocNodes.html#TOO_DEEP`
Constant value: `20`.

### TOO_MUCH_WORK
<a id="TOO_MUCH_WORK"></a>`public static final int TOO_MUCH_WORK`. Validation exhausted its work budget. Cite: `fixture/formats/DocNodes.html#TOO_MUCH_WORK`
Constant value: `21`.

### OUT_OF_MEMORY
<a id="OUT_OF_MEMORY"></a>`public static final int OUT_OF_MEMORY`. The codec could not allocate working storage. Cite: `fixture/formats/DocNodes.html#OUT_OF_MEMORY`
Constant value: `22`.

### TRUNCATED
<a id="TRUNCATED"></a>`public static final int TRUNCATED`. The input ends before a required field. Cite: `fixture/formats/DocNodes.html#TRUNCATED`
Constant value: `32`.

### BAD_HEADER
<a id="BAD_HEADER"></a>`public static final int BAD_HEADER`. The file header contains an invalid value. Cite: `fixture/formats/DocNodes.html#BAD_HEADER`
Constant value: `33`.

### BAD_LENGTH
<a id="BAD_LENGTH"></a>`public static final int BAD_LENGTH`. An encoded length is inconsistent with the input. Cite: `fixture/formats/DocNodes.html#BAD_LENGTH`
Constant value: `34`.

### BAD_STRING_TABLE
<a id="BAD_STRING_TABLE"></a>`public static final int BAD_STRING_TABLE`. The string table has invalid offsets or padding. Cite: `fixture/formats/DocNodes.html#BAD_STRING_TABLE`
Constant value: `35`.

### BAD_UTF8
<a id="BAD_UTF8"></a>`public static final int BAD_UTF8`. A string contains invalid UTF-8. Cite: `fixture/formats/DocNodes.html#BAD_UTF8`
Constant value: `36`.

### BAD_INDEX
<a id="BAD_INDEX"></a>`public static final int BAD_INDEX`. The node index contains an invalid offset. Cite: `fixture/formats/DocNodes.html#BAD_INDEX`
Constant value: `37`.

### BAD_TAG
<a id="BAD_TAG"></a>`public static final int BAD_TAG`. The node tag is unknown or disallowed. Cite: `fixture/formats/DocNodes.html#BAD_TAG`
Constant value: `38`.

### BAD_NODE
<a id="BAD_NODE"></a>`public static final int BAD_NODE`. A node has an invalid encoding. Cite: `fixture/formats/DocNodes.html#BAD_NODE`
Constant value: `39`.

### BAD_VALUE
<a id="BAD_VALUE"></a>`public static final int BAD_VALUE`. A scalar field is outside its permitted range. Cite: `fixture/formats/DocNodes.html#BAD_VALUE`
Constant value: `40`.

### BAD_ELEMENT
<a id="BAD_ELEMENT"></a>`public static final int BAD_ELEMENT`. An inline element has an invalid encoding. Cite: `fixture/formats/DocNodes.html#BAD_ELEMENT`
Constant value: `41`.

### BAD_STRING
<a id="BAD_STRING"></a>`public static final int BAD_STRING`. A string reference does not identify a valid entry. Cite: `fixture/formats/DocNodes.html#BAD_STRING`
Constant value: `42`.

### STRING_ORDER
<a id="STRING_ORDER"></a>`public static final int STRING_ORDER`. Strings appear outside canonical order. Cite: `fixture/formats/DocNodes.html#STRING_ORDER`
Constant value: `43`.

### BAD_REF
<a id="BAD_REF"></a>`public static final int BAD_REF`. A node reference is invalid. Cite: `fixture/formats/DocNodes.html#BAD_REF`
Constant value: `44`.

### BAD_REF_KIND
<a id="BAD_REF_KIND"></a>`public static final int BAD_REF_KIND`. The referenced node has the wrong kind. Cite: `fixture/formats/DocNodes.html#BAD_REF_KIND`
Constant value: `45`.

### SHARED_UNIQUE
<a id="SHARED_UNIQUE"></a>`public static final int SHARED_UNIQUE`. A unique node has multiple references. Cite: `fixture/formats/DocNodes.html#SHARED_UNIQUE`
Constant value: `46`.

### UNREFERENCED
<a id="UNREFERENCED"></a>`public static final int UNREFERENCED`. A node is unreachable from the root. Cite: `fixture/formats/DocNodes.html#UNREFERENCED`
Constant value: `47`.

### UNUSED_STRING
<a id="UNUSED_STRING"></a>`public static final int UNUSED_STRING`. A string-table entry is unused. Cite: `fixture/formats/DocNodes.html#UNUSED_STRING`
Constant value: `48`.

### BAD_ROOT
<a id="BAD_ROOT"></a>`public static final int BAD_ROOT`. The last node is not a permitted root. Cite: `fixture/formats/DocNodes.html#BAD_ROOT`
Constant value: `49`.

### NODE_ORDER
<a id="NODE_ORDER"></a>`public static final int NODE_ORDER`. The nodes appear outside canonical order. Cite: `fixture/formats/DocNodes.html#NODE_ORDER`
Constant value: `50`.

### DUPLICATE_NODE
<a id="DUPLICATE_NODE"></a>`public static final int DUPLICATE_NODE`. An interned node occurs more than once. Cite: `fixture/formats/DocNodes.html#DUPLICATE_NODE`
Constant value: `51`.

### DUPLICATE_STRING
<a id="DUPLICATE_STRING"></a>`public static final int DUPLICATE_STRING`. A string appears more than once. Cite: `fixture/formats/DocNodes.html#DUPLICATE_STRING`
Constant value: `52`.

### UNSUPPORTED
<a id="UNSUPPORTED"></a>`public static final int UNSUPPORTED`. Error class for incompatible format or header values. Cite: `fixture/formats/DocNodes.html#UNSUPPORTED`
Constant value: `0`.

### LIMIT
<a id="LIMIT"></a>`public static final int LIMIT`. Error class for resource limits. Cite: `fixture/formats/DocNodes.html#LIMIT`
Constant value: `1`.

### MALFORMED
<a id="MALFORMED"></a>`public static final int MALFORMED`. Error class for invalid file contents. Cite: `fixture/formats/DocNodes.html#MALFORMED`
Constant value: `2`.

## Methods

### errorClass(int)
<a id="errorClass(int)"></a>`public static int errorClass(int kind)`. `UNSUPPORTED`, `LIMIT` or `MALFORMED`. Cite: `fixture/formats/DocNodes.html#errorClass(int)`
Parameters: `kind` `int`: the numeric validation error kind.
Returns `int`: the broad category for this error kind.

### errorName(int)
<a id="errorName(int)"></a>`public static String errorName(int kind)`. The kind's name, as the Rust `ErrorKind` variant. Cite: `fixture/formats/DocNodes.html#errorName(int)`
Parameters: `kind` `int`: the numeric validation error kind.
Returns `String`: the validation error name.

### nodeCount(byte[], int)
<a id="nodeCount(byte[],int)"></a>`public static int nodeCount(byte[] b, int base)`. The number of nodes of the validated file at `base`; the root is the last. Cite: `fixture/formats/DocNodes.html#nodeCount(byte[],int)`
Parameters: `b` `byte[]`: the array containing the file.
`base` `int`: the file offset within the byte array.
Returns `int`: the number of encoded nodes.

### tag(byte[], int, int)
<a id="tag(byte[],int,int)"></a>`public static int tag(byte[] b, int base, int node)`. The tag of node `node`. Cite: `fixture/formats/DocNodes.html#tag(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the file.
`base` `int`: the file offset within the byte array.
`node` `int`: the zero-based node index.
Returns `int`: the wire tag for the node.

### stringOffset(byte[], int, int)
<a id="stringOffset(byte[],int,int)"></a>`public static int stringOffset(byte[] b, int base, int id)`. The array offset of string `id`'s UTF-8 bytes. Cite: `fixture/formats/DocNodes.html#stringOffset(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the file.
`base` `int`: the file offset within the byte array.
`id` `int`: the string-table index.
Returns `int`: the absolute byte offset of the string.

### stringLength(byte[], int, int)
<a id="stringLength(byte[],int,int)"></a>`public static int stringLength(byte[] b, int base, int id)`. The length in bytes of string `id`. Cite: `fixture/formats/DocNodes.html#stringLength(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the file.
`base` `int`: the file offset within the byte array.
`id` `int`: the string-table index.
Returns `int`: the UTF-8 byte length of the string.

### string(byte[], int, int)
<a id="string(byte[],int,int)"></a>`public static String string(byte[] b, int base, int id)`. Decodes a validated UTF-8 string-table entry. Cite: `fixture/formats/DocNodes.html#string(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the file.
`base` `int`: the file offset within the byte array.
`id` `int`: the string-table index.
Returns `String`: the decoded string.

### Style_face_id(byte[], int, int)
<a id="Style_face_id(byte[],int,int)"></a>`public static int Style_face_id(byte[] b, int base, int node)`. Reads the string-table id of `Style.face`. Cite: `fixture/formats/DocNodes.html#Style_face_id(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the string-table id of `Style.face`.

### Style_face(byte[], int, int)
<a id="Style_face(byte[],int,int)"></a>`public static String Style_face(byte[] b, int base, int node)`. Reads the decoded string for `Style.face`. Cite: `fixture/formats/DocNodes.html#Style_face(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `String`: the decoded string for `Style.face`.

### Style_flags(byte[], int, int)
<a id="Style_flags(byte[],int,int)"></a>`public static int Style_flags(byte[] b, int base, int node)`. Reads the value of `Style.flags`. Cite: `fixture/formats/DocNodes.html#Style_flags(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the value of `Style.flags`.

### Style_align(byte[], int, int)
<a id="Style_align(byte[],int,int)"></a>`public static byte Style_align(byte[] b, int base, int node)`. Reads the value of `Style.align`. Cite: `fixture/formats/DocNodes.html#Style_align(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `byte`: the value of `Style.align`.

### Style_size_bits(byte[], int, int)
<a id="Style_size_bits(byte[],int,int)"></a>`public static long Style_size_bits(byte[] b, int base, int node)`. Reads the value of `Style.size_bits`. Cite: `fixture/formats/DocNodes.html#Style_size_bits(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `long`: the value of `Style.size_bits`.

### Style_parent(byte[], int, int)
<a id="Style_parent(byte[],int,int)"></a>`public static int Style_parent(byte[] b, int base, int node)`. Reads the index of a `Style` for `Style.parent`, or `NO_REF`. Cite: `fixture/formats/DocNodes.html#Style_parent(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the index of a `Style` for `Style.parent`, or `NO_REF`.

### Paragraph_style(byte[], int, int)
<a id="Paragraph_style(byte[],int,int)"></a>`public static int Paragraph_style(byte[] b, int base, int node)`. Reads the index of a `Style` for `Paragraph.style`. Cite: `fixture/formats/DocNodes.html#Paragraph_style(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the index of a `Style` for `Paragraph.style`.

### Paragraph_spans_count(byte[], int, int)
<a id="Paragraph_spans_count(byte[],int,int)"></a>`public static int Paragraph_spans_count(byte[] b, int base, int node)`. Reads the number of items in `Paragraph.spans`. Cite: `fixture/formats/DocNodes.html#Paragraph_spans_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Paragraph.spans`.

### Paragraph_spans_first(byte[], int, int)
<a id="Paragraph_spans_first(byte[],int,int)"></a>`public static int Paragraph_spans_first(byte[] b, int base, int node)`. Reads the absolute offset of the first element of `Paragraph.spans`, advanced with `Span_next`. Cite: `fixture/formats/DocNodes.html#Paragraph_spans_first(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the absolute offset of the first element of `Paragraph.spans`, advanced with `Span_next`.

### Paragraph_attrs_count(byte[], int, int)
<a id="Paragraph_attrs_count(byte[],int,int)"></a>`public static int Paragraph_attrs_count(byte[] b, int base, int node)`. Reads the number of items in `Paragraph.attrs`. Cite: `fixture/formats/DocNodes.html#Paragraph_attrs_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Paragraph.attrs`.

### Paragraph_attrs_first(byte[], int, int)
<a id="Paragraph_attrs_first(byte[],int,int)"></a>`public static int Paragraph_attrs_first(byte[] b, int base, int node)`. Reads the absolute offset of the first element of `Paragraph.attrs`, advanced with `Attr_next`. Cite: `fixture/formats/DocNodes.html#Paragraph_attrs_first(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the absolute offset of the first element of `Paragraph.attrs`, advanced with `Attr_next`.

### RawText_units_count(byte[], int, int)
<a id="RawText_units_count(byte[],int,int)"></a>`public static int RawText_units_count(byte[] b, int base, int node)`. Reads the number of items in `RawText.units`. Cite: `fixture/formats/DocNodes.html#RawText_units_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `RawText.units`.

### RawText_units_offset(byte[], int, int)
<a id="RawText_units_offset(byte[],int,int)"></a>`public static int RawText_units_offset(byte[] b, int base, int node)`. Reads the absolute offset of the first item of `RawText.units`. Cite: `fixture/formats/DocNodes.html#RawText_units_offset(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the absolute offset of the first item of `RawText.units`.

### RawText_units_at(byte[], int, …)
<a id="RawText_units_at(byte[],int,int,int)"></a>`public static short RawText_units_at(byte[] b, int base, int node, int i)`. Reads the selected item of `RawText.units`. Cite: `fixture/formats/DocNodes.html#RawText_units_at(byte[],int,int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
`i` `int`: the zero-based item index.
Returns `short`: the selected item of `RawText.units`.

### Section_title_id(byte[], int, int)
<a id="Section_title_id(byte[],int,int)"></a>`public static int Section_title_id(byte[] b, int base, int node)`. Reads the string-table id of `Section.title`. Cite: `fixture/formats/DocNodes.html#Section_title_id(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the string-table id of `Section.title`.

### Section_title(byte[], int, int)
<a id="Section_title(byte[],int,int)"></a>`public static String Section_title(byte[] b, int base, int node)`. Reads the decoded string for `Section.title`. Cite: `fixture/formats/DocNodes.html#Section_title(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `String`: the decoded string for `Section.title`.

### Section_blocks_count(byte[], int, int)
<a id="Section_blocks_count(byte[],int,int)"></a>`public static int Section_blocks_count(byte[] b, int base, int node)`. Reads the number of items in `Section.blocks`. Cite: `fixture/formats/DocNodes.html#Section_blocks_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Section.blocks`.

### Section_blocks_at(byte[], int, …)
<a id="Section_blocks_at(byte[],int,int,int)"></a>`public static int Section_blocks_at(byte[] b, int base, int node, int i)`. Reads the index of a `Block` at the selected position in `Section.blocks`. Cite: `fixture/formats/DocNodes.html#Section_blocks_at(byte[],int,int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
`i` `int`: the zero-based item index.
Returns `int`: the index of a `Block` at the selected position in `Section.blocks`.

### Document_meta(byte[], int, int)
<a id="Document_meta(byte[],int,int)"></a>`public static int Document_meta(byte[] b, int base, int node)`. Reads the index of a `Meta` for `Document.meta`, or `NO_REF`. Cite: `fixture/formats/DocNodes.html#Document_meta(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the index of a `Meta` for `Document.meta`, or `NO_REF`.

### Document_sections_count(byte[], int, int)
<a id="Document_sections_count(byte[],int,int)"></a>`public static int Document_sections_count(byte[] b, int base, int node)`. Reads the number of items in `Document.sections`. Cite: `fixture/formats/DocNodes.html#Document_sections_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Document.sections`.

### Document_sections_at(byte[], int, …)
<a id="Document_sections_at(byte[],int,int,int)"></a>`public static int Document_sections_at(byte[] b, int base, int node, int i)`. Reads the index of a `Section` at the selected position in `Document.sections`. Cite: `fixture/formats/DocNodes.html#Document_sections_at(byte[],int,int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
`i` `int`: the zero-based item index.
Returns `int`: the index of a `Section` at the selected position in `Document.sections`.

### Document_source(byte[], int, int)
<a id="Document_source(byte[],int,int)"></a>`public static byte[] Document_source(byte[] b, int base, int node)`. Reads a copy of the bytes in `Document.source`. Cite: `fixture/formats/DocNodes.html#Document_source(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `byte[]`: a copy of the bytes in `Document.source`.

### Meta_a(byte[], int, int)
<a id="Meta_a(byte[],int,int)"></a>`public static byte Meta_a(byte[] b, int base, int node)`. Reads the value of `Meta.a`. Cite: `fixture/formats/DocNodes.html#Meta_a(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `byte`: the value of `Meta.a`.

### Meta_b(byte[], int, int)
<a id="Meta_b(byte[],int,int)"></a>`public static short Meta_b(byte[] b, int base, int node)`. Reads the value of `Meta.b`. Cite: `fixture/formats/DocNodes.html#Meta_b(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `short`: the value of `Meta.b`.

### Meta_c(byte[], int, int)
<a id="Meta_c(byte[],int,int)"></a>`public static short Meta_c(byte[] b, int base, int node)`. Reads the value of `Meta.c`. Cite: `fixture/formats/DocNodes.html#Meta_c(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `short`: the value of `Meta.c`.

### Meta_d(byte[], int, int)
<a id="Meta_d(byte[],int,int)"></a>`public static int Meta_d(byte[] b, int base, int node)`. Reads the value of `Meta.d`. Cite: `fixture/formats/DocNodes.html#Meta_d(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the value of `Meta.d`.

### Meta_e(byte[], int, int)
<a id="Meta_e(byte[],int,int)"></a>`public static long Meta_e(byte[] b, int base, int node)`. Reads the value of `Meta.e`. Cite: `fixture/formats/DocNodes.html#Meta_e(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `long`: the value of `Meta.e`.

### Meta_f(byte[], int, int)
<a id="Meta_f(byte[],int,int)"></a>`public static double Meta_f(byte[] b, int base, int node)`. Reads the value of `Meta.f`. Cite: `fixture/formats/DocNodes.html#Meta_f(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `double`: the value of `Meta.f`.

### Meta_g(byte[], int, int)
<a id="Meta_g(byte[],int,int)"></a>`public static boolean Meta_g(byte[] b, int base, int node)`. Reads the value of `Meta.g`. Cite: `fixture/formats/DocNodes.html#Meta_g(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `boolean`: the value of `Meta.g`.

### Meta_marker(byte[], int, int)
<a id="Meta_marker(byte[],int,int)"></a>`public static int Meta_marker(byte[] b, int base, int node)`. Reads the index of any node for `Meta.marker`, or `NO_REF`. Cite: `fixture/formats/DocNodes.html#Meta_marker(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the index of any node for `Meta.marker`, or `NO_REF`.

### Meta_samples_count(byte[], int, int)
<a id="Meta_samples_count(byte[],int,int)"></a>`public static int Meta_samples_count(byte[] b, int base, int node)`. Reads the number of items in `Meta.samples`. Cite: `fixture/formats/DocNodes.html#Meta_samples_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Meta.samples`.

### Meta_samples_offset(byte[], int, int)
<a id="Meta_samples_offset(byte[],int,int)"></a>`public static int Meta_samples_offset(byte[] b, int base, int node)`. Reads the absolute offset of the first item of `Meta.samples`. Cite: `fixture/formats/DocNodes.html#Meta_samples_offset(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the absolute offset of the first item of `Meta.samples`.

### Meta_samples_at(byte[], int, …)
<a id="Meta_samples_at(byte[],int,int,int)"></a>`public static long Meta_samples_at(byte[] b, int base, int node, int i)`. Reads the selected item of `Meta.samples`. Cite: `fixture/formats/DocNodes.html#Meta_samples_at(byte[],int,int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
`i` `int`: the zero-based item index.
Returns `long`: the selected item of `Meta.samples`.

### Meta_blob_count(byte[], int, int)
<a id="Meta_blob_count(byte[],int,int)"></a>`public static int Meta_blob_count(byte[] b, int base, int node)`. Reads the number of items in `Meta.blob`. Cite: `fixture/formats/DocNodes.html#Meta_blob_count(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the number of items in `Meta.blob`.

### Meta_blob_offset(byte[], int, int)
<a id="Meta_blob_offset(byte[],int,int)"></a>`public static int Meta_blob_offset(byte[] b, int base, int node)`. Reads the absolute offset of the first item of `Meta.blob`. Cite: `fixture/formats/DocNodes.html#Meta_blob_offset(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
Returns `int`: the absolute offset of the first item of `Meta.blob`.

### Meta_blob_at(byte[], int, …)
<a id="Meta_blob_at(byte[],int,int,int)"></a>`public static byte Meta_blob_at(byte[] b, int base, int node, int i)`. Reads the selected item of `Meta.blob`. Cite: `fixture/formats/DocNodes.html#Meta_blob_at(byte[],int,int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`node` `int`: the index of the containing node.
`i` `int`: the zero-based item index.
Returns `byte`: the selected item of `Meta.blob`.

### Attr_key_id(byte[], int, int)
<a id="Attr_key_id(byte[],int,int)"></a>`public static int Attr_key_id(byte[] b, int base, int at)`. Reads the string-table id of `Attr.key`. Cite: `fixture/formats/DocNodes.html#Attr_key_id(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `int`: the string-table id of `Attr.key`.

### Attr_key(byte[], int, int)
<a id="Attr_key(byte[],int,int)"></a>`public static String Attr_key(byte[] b, int base, int at)`. Reads the decoded string for `Attr.key`. Cite: `fixture/formats/DocNodes.html#Attr_key(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `String`: the decoded string for `Attr.key`.

### Attr_value(byte[], int, int)
<a id="Attr_value(byte[],int,int)"></a>`public static int Attr_value(byte[] b, int base, int at)`. Reads the index of a `Style` for `Attr.value`, or `NO_REF`. Cite: `fixture/formats/DocNodes.html#Attr_value(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `int`: the index of a `Style` for `Attr.value`, or `NO_REF`.

### Attr_important(byte[], int, int)
<a id="Attr_important(byte[],int,int)"></a>`public static boolean Attr_important(byte[] b, int base, int at)`. Reads the value of `Attr.important`. Cite: `fixture/formats/DocNodes.html#Attr_important(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `boolean`: the value of `Attr.important`.

### Attr_next(int)
<a id="Attr_next(int)"></a>`public static int Attr_next(int at)`. The `Attr` element after the one at `at`. Cite: `fixture/formats/DocNodes.html#Attr_next(int)`
Parameters: `at` `int`: the absolute offset of the current element.
Returns `int`: the absolute offset of the following element.

### SpanStyled_style(byte[], int, int)
<a id="SpanStyled_style(byte[],int,int)"></a>`public static int SpanStyled_style(byte[] b, int base, int at)`. Reads the index of a `Style` for `SpanStyled.style`. Cite: `fixture/formats/DocNodes.html#SpanStyled_style(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `int`: the index of a `Style` for `SpanStyled.style`.

### SpanStyled_text_id(byte[], int, int)
<a id="SpanStyled_text_id(byte[],int,int)"></a>`public static int SpanStyled_text_id(byte[] b, int base, int at)`. Reads the string-table id of `SpanStyled.text`. Cite: `fixture/formats/DocNodes.html#SpanStyled_text_id(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `int`: the string-table id of `SpanStyled.text`.

### SpanStyled_text(byte[], int, int)
<a id="SpanStyled_text(byte[],int,int)"></a>`public static String SpanStyled_text(byte[] b, int base, int at)`. Reads the decoded string for `SpanStyled.text`. Cite: `fixture/formats/DocNodes.html#SpanStyled_text(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `String`: the decoded string for `SpanStyled.text`.

### SpanStyled_scale(byte[], int, int)
<a id="SpanStyled_scale(byte[],int,int)"></a>`public static float SpanStyled_scale(byte[] b, int base, int at)`. Reads the value of `SpanStyled.scale`. Cite: `fixture/formats/DocNodes.html#SpanStyled_scale(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `float`: the value of `SpanStyled.scale`.

### SpanText_text_id(byte[], int, int)
<a id="SpanText_text_id(byte[],int,int)"></a>`public static int SpanText_text_id(byte[] b, int base, int at)`. Reads the string-table id of `SpanText.text`. Cite: `fixture/formats/DocNodes.html#SpanText_text_id(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `int`: the string-table id of `SpanText.text`.

### SpanText_text(byte[], int, int)
<a id="SpanText_text(byte[],int,int)"></a>`public static String SpanText_text(byte[] b, int base, int at)`. Reads the decoded string for `SpanText.text`. Cite: `fixture/formats/DocNodes.html#SpanText_text(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the validated file.
`base` `int`: the offset of the file in the array.
`at` `int`: the absolute offset of the inline element.
Returns `String`: the decoded string for `SpanText.text`.

### Span_tag(byte[], int)
<a id="Span_tag(byte[],int)"></a>`public static int Span_tag(byte[] b, int at)`. The tag of the `Span` element at `at`. Cite: `fixture/formats/DocNodes.html#Span_tag(byte[],int)`
Parameters: `b` `byte[]`: the array containing the file.
`at` `int`: the absolute offset of the current element.
Returns `int`: the union variant tag.

### Span_next(byte[], int)
<a id="Span_next(byte[],int)"></a>`public static int Span_next(byte[] b, int at)`. The `Span` element after the one at `at`. Cite: `fixture/formats/DocNodes.html#Span_next(byte[],int)`
Parameters: `b` `byte[]`: the array containing the file.
`at` `int`: the absolute offset of the current element.
Returns `int`: the absolute offset of the following element.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
