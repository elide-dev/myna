---
title: "CellApiTruffle"
description: "Truffle cells for seam truffle_demo."
kind: "class"
id: "fixture.cells.CellApiTruffle"
module: "Myna"
---

# ◆ CellApiTruffle

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApiTruffle
```

Inheritance: `Object` > `CellApiTruffle`

Truffle cells for seam `truffle_demo`.

## Nested types

- [`CellApiTruffle.add_Cell`](CellApiTruffle.add_Cell.md) (class): Leaf import cells\_add through the Native Image binding.
- [`CellApiTruffle.checksum_Cell`](CellApiTruffle.checksum_Cell.md) (class): Leaf import cells\_checksum through the Native Image binding.
- [`CellApiTruffle.counterCreate_Cell`](CellApiTruffle.counterCreate_Cell.md) (class): Transitioning import cells\_counter\_create through the Native Image binding.
- [`CellApiTruffle.counterDestroy_Cell`](CellApiTruffle.counterDestroy_Cell.md) (class): Transitioning import cells\_counter\_destroy through the Native Image binding.
- [`CellApiTruffle.counterNext_Cell`](CellApiTruffle.counterNext_Cell.md) (class): Leaf import cells\_counter\_next through the Native Image binding.
- [`CellApiTruffle.fill_Cell`](CellApiTruffle.fill_Cell.md) (class): Leaf import cells\_fill through the Native Image binding.
- [`CellApiTruffle.lowByte_Cell`](CellApiTruffle.lowByte_Cell.md) (class): Leaf import cells\_low\_byte through the Native Image binding.
- [`CellApiTruffle.peek_Cell`](CellApiTruffle.peek_Cell.md) (class): Leaf import cells\_peek through the Native Image binding.
- [`CellApiTruffle.poke_Cell`](CellApiTruffle.poke_Cell.md) (class): Leaf import cells\_poke through the Native Image binding.
- [`CellApiTruffle.rawLength_Cell`](CellApiTruffle.rawLength_Cell.md) (class): Leaf import cells\_raw\_length through the Native Image binding.
- [`CellApiTruffle.scale_Cell`](CellApiTruffle.scale_Cell.md) (class): Leaf import cells\_scale through the Native Image binding.
- [`CellApiTruffle.sleepyAdd_Cell`](CellApiTruffle.sleepyAdd_Cell.md) (class): Transitioning import cells\_sleepy\_add through the Native Image binding.
- [`CellApiTruffle.strlen_Cell`](CellApiTruffle.strlen_Cell.md) (class): Leaf import cells\_strlen through the Native Image binding.
- [`CellApiTruffle.widen_Cell`](CellApiTruffle.widen_Cell.md) (class): Leaf import cells\_widen through the Native Image binding.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/cells/CellApiTruffle.html#ABI_FINGERPRINT`
Constant value: `"a4a098a6652714ddc1025833d8bb0a7a8d425e03aacb572783ec7311caeb4e00"`.

### CELLS
<a id="CELLS"></a>`public static final List<String> CELLS`. Logical names of every generated cell, in symbol order. Cite: `fixture/cells/CellApiTruffle.html#CELLS`

## Methods

### function(String)
<a id="function(java.lang.String)"></a>`public static NativeFunction function(String name)`. A fresh executable per call: a cell holds call-site profiles and is adopted once. Cite: `fixture/cells/CellApiTruffle.html#function(java.lang.String)`
Parameters: `name` `String`: the logical cell name.
Returns `NativeFunction`: a fresh executable function.

### add()
<a id="add()"></a>`public static NativeFunction add()`. Creates a fresh guest executable for `add`. Cite: `fixture/cells/CellApiTruffle.html#add()`
Returns `NativeFunction`: a fresh executable function.

### checksum()
<a id="checksum()"></a>`public static NativeFunction checksum()`. Creates a fresh guest executable for `checksum`. Cite: `fixture/cells/CellApiTruffle.html#checksum()`
Returns `NativeFunction`: a fresh executable function.

### counterCreate()
<a id="counterCreate()"></a>`public static NativeFunction counterCreate()`. Creates a fresh guest executable for `counterCreate`. Cite: `fixture/cells/CellApiTruffle.html#counterCreate()`
Returns `NativeFunction`: a fresh executable function.

### counterDestroy()
<a id="counterDestroy()"></a>`public static NativeFunction counterDestroy()`. Creates a fresh guest executable for `counterDestroy`. Cite: `fixture/cells/CellApiTruffle.html#counterDestroy()`
Returns `NativeFunction`: a fresh executable function.

### counterNext()
<a id="counterNext()"></a>`public static NativeFunction counterNext()`. Creates a fresh guest executable for `counterNext`. Cite: `fixture/cells/CellApiTruffle.html#counterNext()`
Returns `NativeFunction`: a fresh executable function.

### fill()
<a id="fill()"></a>`public static NativeFunction fill()`. Creates a fresh guest executable for `fill`. Cite: `fixture/cells/CellApiTruffle.html#fill()`
Returns `NativeFunction`: a fresh executable function.

### lowByte()
<a id="lowByte()"></a>`public static NativeFunction lowByte()`. Creates a fresh guest executable for `lowByte`. Cite: `fixture/cells/CellApiTruffle.html#lowByte()`
Returns `NativeFunction`: a fresh executable function.

### peek()
<a id="peek()"></a>`public static NativeFunction peek()`. Creates a fresh guest executable for `peek`. Cite: `fixture/cells/CellApiTruffle.html#peek()`
Returns `NativeFunction`: a fresh executable function.

### poke()
<a id="poke()"></a>`public static NativeFunction poke()`. Creates a fresh guest executable for `poke`. Cite: `fixture/cells/CellApiTruffle.html#poke()`
Returns `NativeFunction`: a fresh executable function.

### rawLength()
<a id="rawLength()"></a>`public static NativeFunction rawLength()`. Creates a fresh guest executable for `rawLength`. Cite: `fixture/cells/CellApiTruffle.html#rawLength()`
Returns `NativeFunction`: a fresh executable function.

### scale()
<a id="scale()"></a>`public static NativeFunction scale()`. Creates a fresh guest executable for `scale`. Cite: `fixture/cells/CellApiTruffle.html#scale()`
Returns `NativeFunction`: a fresh executable function.

### sleepyAdd()
<a id="sleepyAdd()"></a>`public static NativeFunction sleepyAdd()`. Creates a fresh guest executable for `sleepyAdd`. Cite: `fixture/cells/CellApiTruffle.html#sleepyAdd()`
Returns `NativeFunction`: a fresh executable function.

### strlen()
<a id="strlen()"></a>`public static NativeFunction strlen()`. Creates a fresh guest executable for `strlen`. Cite: `fixture/cells/CellApiTruffle.html#strlen()`
Returns `NativeFunction`: a fresh executable function.

### widen()
<a id="widen()"></a>`public static NativeFunction widen()`. Creates a fresh guest executable for `widen`. Cite: `fixture/cells/CellApiTruffle.html#widen()`
Returns `NativeFunction`: a fresh executable function.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
