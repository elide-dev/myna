---
title: "DocWriter.Span.SpanStyled"
description: "Writes the inline SpanStyled element with tag 2 in a list of Span."
kind: "record"
id: "fixture.formats.DocWriter$Span$SpanStyled"
module: "Myna"
---

# ▤ DocWriter.Span.SpanStyled

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Record in [`fixture.formats`](index.md). Nested in [`DocWriter.Span`](DocWriter.Span.md).

```java
public record DocWriter.Span.SpanStyled(int style, int text, float scale)
        implements DocWriter.Span
```

Inheritance: `Object` > `Record` > `SpanStyled`

Implements: [`DocWriter.Span`](DocWriter.Span.md)

Writes the inline `SpanStyled` element with tag 2 in a list of `Span`.

**Record components**

- `style` `int`: the provisional node id for `style`
- `text` `int`: the interned string id for `text`
- `scale` `float`: the f32 value for `scale`

## Constructors

### SpanStyled(int, int, float)
<a id="&lt;init&gt;(int,int,float)"></a>`public SpanStyled(int style, int text, float scale)`. Declared by the compiler. Creates a new SpanStyled instance. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#<init>(int,int,float)`
Parameters: `style` `int`: the provisional node id for `style`.
`text` `int`: the interned string id for `text`.
`scale` `float`: the f32 value for `scale`.

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. Returns a string containing the record class name and its component names and values. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#toString()`
Returns `String`: Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · fixture.formats.DocWriter$Span$SpanStyled#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### style()
<a id="style()"></a>`public int style()`. the provisional node id for `style`. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#style()`
Returns `int`: the provisional node id for `style`.

### text()
<a id="text()"></a>`public int text()`. the interned string id for `text`. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#text()`
Returns `int`: the interned string id for `text`.

### scale()
<a id="scale()"></a>`public float scale()`. the f32 value for `scale`. Cite: `fixture/formats/DocWriter.Span.SpanStyled.html#scale()`
Returns `float`: the f32 value for `scale`.

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
