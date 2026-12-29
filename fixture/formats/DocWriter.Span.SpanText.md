---
title: "DocWriter.Span.SpanText"
description: "Writes the inline SpanText element with tag 0 in a list of Span."
kind: "record"
id: "fixture.formats.DocWriter$Span$SpanText"
module: "Myna"
---

# ▤ DocWriter.Span.SpanText

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Record in [`fixture.formats`](index.md). Nested in [`DocWriter.Span`](DocWriter.Span.md).

```java
public record DocWriter.Span.SpanText(int text) implements DocWriter.Span
```

Inheritance: `Object` > `Record` > `SpanText`

Implements: [`DocWriter.Span`](DocWriter.Span.md)

Writes the inline `SpanText` element with tag 0 in a list of `Span`.

**Record components**

- `text` `int`: the interned string id for `text`

## Constructors

### SpanText(int)
<a id="&lt;init&gt;(int)"></a>`public SpanText(int text)`. Declared by the compiler. Creates a new SpanText instance. Cite: `fixture/formats/DocWriter.Span.SpanText.html#<init>(int)`
Parameters: `text` `int`: the interned string id for `text`.

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. Returns a string containing the record class name and its component names and values. Cite: `fixture/formats/DocWriter.Span.SpanText.html#toString()`
Returns `String`: Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `fixture/formats/DocWriter.Span.SpanText.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · fixture.formats.DocWriter$Span$SpanText#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `fixture/formats/DocWriter.Span.SpanText.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### text()
<a id="text()"></a>`public int text()`. the interned string id for `text`. Cite: `fixture/formats/DocWriter.Span.SpanText.html#text()`
Returns `int`: the interned string id for `text`.

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
