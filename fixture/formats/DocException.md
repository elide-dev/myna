---
title: "DocException"
description: "A rejected input or an unencodable value: the error kind, byte offset and node index."
kind: "exception"
id: "fixture.formats.DocException"
module: "Myna"
---

# ⚡︎ DocException

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Exception in [`fixture.formats`](index.md).

```java
public final class DocException extends RuntimeException
```

Inheritance: `Object` > `Throwable` > `Exception` > `RuntimeException` > `DocException`

A rejected input or an unencodable value: the error kind, byte offset and node index.

## Fields

### kind
<a id="kind"></a>`public final int kind`. The numeric validation error kind. Cite: `fixture/formats/DocException.html#kind`

### offset
<a id="offset"></a>`public final int offset`. The failing byte offset relative to the file, or -1 when unavailable. Cite: `fixture/formats/DocException.html#offset`

### node
<a id="node"></a>`public final int node`. The failing node index, or -1 when unavailable. Cite: `fixture/formats/DocException.html#node`

## Constructors

### DocException(int, int, int)
<a id="&lt;init&gt;(int,int,int)"></a>`public DocException(int kind, int offset, int node)`. Records a validation failure. Cite: `fixture/formats/DocException.html#<init>(int,int,int)`
Parameters: `kind` `int`: the numeric validation error kind.
`offset` `int`: the relative byte offset, or -1.
`node` `int`: the node index, or -1.

## Methods

### errorClass()
<a id="errorClass()"></a>`public int errorClass()`. `UNSUPPORTED`, `LIMIT` or `MALFORMED` of `DocNodes`. Cite: `fixture/formats/DocException.html#errorClass()`
Returns `int`: the category of this error.

## Inherited members

- From class `Throwable`: `addSuppressed`, `fillInStackTrace`, `getCause`, `getLocalizedMessage`, `getMessage`, `getStackTrace`, `getSuppressed`, `initCause`, `printStackTrace`, `printStackTrace`, `printStackTrace`, `setStackTrace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
