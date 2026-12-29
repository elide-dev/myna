---
title: "DocWriter.Span"
description: "An element of union Span."
kind: "sealed interface"
id: "fixture.formats.DocWriter$Span"
module: "Myna"
---

# ◇ DocWriter.Span

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Sealed interface in [`fixture.formats`](index.md). Nested in [`DocWriter`](DocWriter.md).

```java
public sealed interface DocWriter.Span
        permits DocWriter.Span.SpanText, DocWriter.Span.SpanBreak, DocWriter.Span.SpanStyled
```

Permitted subtypes: [`DocWriter.Span.SpanText`](DocWriter.Span.SpanText.md), [`DocWriter.Span.SpanBreak`](DocWriter.Span.SpanBreak.md), [`DocWriter.Span.SpanStyled`](DocWriter.Span.SpanStyled.md)

An element of union `Span`.

## Nested types

- [`DocWriter.Span.SpanBreak`](DocWriter.Span.SpanBreak.md) (record): Writes the inline SpanBreak element with tag 1 in a list of Span.
- [`DocWriter.Span.SpanStyled`](DocWriter.Span.SpanStyled.md) (record): Writes the inline SpanStyled element with tag 2 in a list of Span.
- [`DocWriter.Span.SpanText`](DocWriter.Span.SpanText.md) (record): Writes the inline SpanText element with tag 0 in a list of Span.
