---
title: "DocTinyReader"
description: "Format DocTiny (version 2) of family Doc."
kind: "class"
id: "fixture.formats.DocTinyReader"
module: "Myna"
---

# ◆ DocTinyReader

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.formats`](index.md).

```java
public final class DocTinyReader
```

Inheritance: `Object` > `DocTinyReader`

Format `DocTiny` (version 2) of family `Doc`.

## Fields

### MAGIC
<a id="MAGIC"></a>`public static final int MAGIC`. Magic word identifying this file format. Cite: `fixture/formats/DocTinyReader.html#MAGIC`
Constant value: `1498302804`.

### VERSION
<a id="VERSION"></a>`public static final int VERSION`. Format version accepted by this reader. Cite: `fixture/formats/DocTinyReader.html#VERSION`
Constant value: `2`.

### FINGERPRINT
<a id="FINGERPRINT"></a>`public static final long FINGERPRINT`. Fingerprint of the expected wire layout. Cite: `fixture/formats/DocTinyReader.html#FINGERPRINT`
Constant value: `-3157115986519253785L`.

### MAX_BYTES
<a id="MAX_BYTES"></a>`public static final int MAX_BYTES`. Largest accepted file in bytes. Cite: `fixture/formats/DocTinyReader.html#MAX_BYTES`
Constant value: `512`.

### MAX_NODES
<a id="MAX_NODES"></a>`public static final int MAX_NODES`. Maximum number of nodes in one file. Cite: `fixture/formats/DocTinyReader.html#MAX_NODES`
Constant value: `4`.

### MAX_STRINGS
<a id="MAX_STRINGS"></a>`public static final int MAX_STRINGS`. Maximum number of string-table entries. Cite: `fixture/formats/DocTinyReader.html#MAX_STRINGS`
Constant value: `3`.

### MAX_DEPTH
<a id="MAX_DEPTH"></a>`public static final int MAX_DEPTH`. Maximum supported nesting depth. Cite: `fixture/formats/DocTinyReader.html#MAX_DEPTH`
Constant value: `3`.

### MAX_WORK
<a id="MAX_WORK"></a>`public static final int MAX_WORK`. Maximum work budget for validation. Cite: `fixture/formats/DocTinyReader.html#MAX_WORK`
Constant value: `6`.

## Methods

### check(byte[], int, …)
<a id="check(byte[],int,int,int[])"></a>`public static int[] check(byte[] b, int off, int len, int[] accept)`. Validates structure, limits and canonical form of `b[off, off + len)`: null when valid, otherwise `{kind, offset, node}`. Cite: `fixture/formats/DocTinyReader.html#check(byte[],int,int,int[])`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
`len` `int`: the number of available bytes.
`accept` `int[]`: the accepted header words.
Returns `int[]`: null for valid input, otherwise the error kind, offset and node.

### checkStructural(byte[], int, …)
<a id="checkStructural(byte[],int,int,int[])"></a>`public static int[] checkStructural(byte[] b, int off, int len, int[] accept)`. `check` without the canonical-form stage. Cite: `fixture/formats/DocTinyReader.html#checkStructural(byte[],int,int,int[])`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
`len` `int`: the number of available bytes.
`accept` `int[]`: the accepted header words.
Returns `int[]`: null for structurally valid input, otherwise the error kind, offset and node.

### require(byte[], int, …)
<a id="require(byte[],int,int,int[])"></a>`public static void require(byte[] b, int off, int len, int[] accept)`. `check`, throwing on failure. Cite: `fixture/formats/DocTinyReader.html#require(byte[],int,int,int[])`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
`len` `int`: the number of available bytes.
`accept` `int[]`: the accepted header words.
Throws: `DocException` (unchecked): when the file fails validation.

### headerWord(byte[], int)
<a id="headerWord(byte[],int)"></a>`public static int headerWord(byte[] b, int off)`. The header word of a validated file. Cite: `fixture/formats/DocTinyReader.html#headerWord(byte[],int)`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
Returns `int`: the format-specific header word.

### peek(byte[], int, int)
<a id="peek(byte[],int,int)"></a>`public static long peek(byte[] b, int off, int len)`. `(version << 32) | headerWord` when the input starts with this magic, else -1. Cite: `fixture/formats/DocTinyReader.html#peek(byte[],int,int)`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
`len` `int`: the number of available bytes.
Returns `long`: the packed version and header word, or -1.

### root(byte[], int)
<a id="root(byte[],int)"></a>`public static int root(byte[] b, int off)`. The root node's index in a validated file. Cite: `fixture/formats/DocTinyReader.html#root(byte[],int)`
Parameters: `b` `byte[]`: the array containing the file.
`off` `int`: the file offset within the byte array.
Returns `int`: the root node index.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
