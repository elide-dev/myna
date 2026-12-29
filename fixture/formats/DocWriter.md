---
title: "DocWriter"
description: "Builds Doc nodes in any order that puts children first; finish* writes canonical bytes."
kind: "class"
id: "fixture.formats.DocWriter"
module: "Myna"
---

# ◆ DocWriter

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.formats`](index.md).

```java
public final class DocWriter
```

Inheritance: `Object` > `DocWriter`

Builds `Doc` nodes in any order that puts children first; `finish*` writes canonical bytes. Ids are provisional `int`s; a `unique` node may be referenced once.

## Nested types

- [`DocWriter.Attr`](DocWriter.Attr.md) (record): An inline Attr element.
- [`DocWriter.Span`](DocWriter.Span.md) (sealed interface): An element of union Span.

## Constructors

### DocWriter()
<a id="&lt;init&gt;()"></a>`public DocWriter()`. Creates an empty `Doc` writer. Cite: `fixture/formats/DocWriter.html#<init>()`

## Methods

### string(String)
<a id="string(java.lang.String)"></a>`public int string(String text)`. Interns `text`; equal strings get the same id. Cite: `fixture/formats/DocWriter.html#string(java.lang.String)`
Unpaired surrogates are rejected.
Parameters: `text` `String`: the text to intern.
Returns `int`: the provisional string id.

### style(int, int, …)
<a id="style(int,int,byte,long,int)"></a>`public int style(int face, int flags, byte align, long sizeBits, int parent)`. Adds a `Style` node, or returns the equal one already added. Cite: `fixture/formats/DocWriter.html#style(int,int,byte,long,int)`
Parameters: `face` `int`: the interned string id for `face`.
`flags` `int`: the u32 value for `flags`.
`align` `byte`: the u8 value for `align`.
`sizeBits` `long`: the u64 value for `size_bits`.
`parent` `int`: the provisional node id for `parent`, or -1 when absent.
Returns `int`: the provisional node id.

### paragraph(int, List, List)
<a id="paragraph(int,java.util.List,java.util.List)"></a>`public int paragraph( int style, List<? extends DocWriter.Span> spans, List<DocWriter.Attr> attrs)`. Adds a `Paragraph` node. Cite: `fixture/formats/DocWriter.html#paragraph(int,java.util.List,java.util.List)`
Parameters: `style` `int`: the provisional node id for `style`.
`spans` `List<? extends DocWriter.Span>`: the ordered inline elements for `spans`.
`attrs` `List<DocWriter.Attr>`: the ordered inline elements for `attrs`.
Returns `int`: the provisional node id.

### rawText(short[])
<a id="rawText(short[])"></a>`public int rawText(short[] units)`. Adds a `RawText` node. Cite: `fixture/formats/DocWriter.html#rawText(short[])`
Parameters: `units` `short[]`: the ordered scalar values for `units`.
Returns `int`: the provisional node id.

### section(int, int[])
<a id="section(int,int[])"></a>`public int section(int title, int[] blocks)`. Adds a `Section` node. Cite: `fixture/formats/DocWriter.html#section(int,int[])`
Parameters: `title` `int`: the interned string id for `title`.
`blocks` `int[]`: the ordered node ids for `blocks`.
Returns `int`: the provisional node id.

### document(int[], byte[], int)
<a id="document(int[],byte[],int)"></a>`public int document(int[] sections, byte[] source, int meta)`. Adds a `Document` node. Cite: `fixture/formats/DocWriter.html#document(int[],byte[],int)`
Parameters: `sections` `int[]`: the ordered node ids for `sections`.
`source` `byte[]`: the bytes of `source`.
`meta` `int`: the provisional node id for `meta`, or -1 when absent.
Returns `int`: the provisional node id.

### meta(byte, short, …)
<a id="meta(byte,short,short,int,long,double,boolean,long[],byte[],int)"></a>`public int meta( byte a, short b, short c, int d, long e, double f, boolean g, long[] samples, byte[] blob, int marker)`. Adds a `Meta` node, or returns the equal one already added. Cite: `fixture/formats/DocWriter.html#meta(byte,short,short,int,long,double,boolean,long[],byte[],int)`
Parameters: `a` `byte`: the i8 value for `a`.
`b` `short`: the u16 value for `b`.
`c` `short`: the i16 value for `c`.
`d` `int`: the i32 value for `d`.
`e` `long`: the i64 value for `e`.
`f` `double`: the f64 value for `f`.
`g` `boolean`: the bool value for `g`.
`samples` `long[]`: the ordered scalar values for `samples`.
`blob` `byte[]`: the ordered scalar values for `blob`.
`marker` `int`: the provisional node id for `marker`, or -1 when absent.
Returns `int`: the provisional node id.

### marker()
<a id="marker()"></a>`public int marker()`. Adds a `Marker` node, or returns the equal one already added. Cite: `fixture/formats/DocWriter.html#marker()`
Returns `int`: the provisional node id.

### finishDocFile(int, int)
<a id="finishDocFile(int,int)"></a>`public byte[] finishDocFile(int root, int capability)`. Writes `DocFile` bytes rooted at `root`. Cite: `fixture/formats/DocWriter.html#finishDocFile(int,int)`
Parameters: `root` `int`: the provisional root node id.
`capability` `int`: the format-specific header word.
Returns `byte[]`: the canonical encoded file.

### finishDocFragment(int)
<a id="finishDocFragment(int)"></a>`public byte[] finishDocFragment(int root)`. Writes `DocFragment` bytes rooted at `root`. Cite: `fixture/formats/DocWriter.html#finishDocFragment(int)`
Parameters: `root` `int`: the provisional root node id.
Returns `byte[]`: the canonical encoded file.

### finishDocTiny(int, int)
<a id="finishDocTiny(int,int)"></a>`public byte[] finishDocTiny(int root, int mode)`. Writes `DocTiny` bytes rooted at `root`. Cite: `fixture/formats/DocWriter.html#finishDocTiny(int,int)`
Parameters: `root` `int`: the provisional root node id.
`mode` `int`: the format-specific header word.
Returns `byte[]`: the canonical encoded file.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
