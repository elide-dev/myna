---
title: "CellApi.Pair"
description: "Native C struct interface for Pair."
kind: "interface"
id: "fixture.cells.CellApi$Pair"
module: "Myna"
---

# ◇ CellApi.Pair

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApi`](CellApi.md).

```java
public interface CellApi.Pair extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Pair`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Pair`. Cite: `fixture/cells/CellApi.Pair.html#SIZE`
Constant value: `16`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Pair`. Cite: `fixture/cells/CellApi.Pair.html#ALIGNMENT`
Constant value: `8`.

## Methods

### left()
<a id="left()"></a>`long left()`. Reads field `left`. Cite: `fixture/cells/CellApi.Pair.html#left()`
Returns `long`: the field value.

### left(long)
<a id="left(long)"></a>`void left(long value)`. Writes field `left`. Cite: `fixture/cells/CellApi.Pair.html#left(long)`
Parameters: `value` `long`: the value to store.

### addressOfLeft()
<a id="addressOfLeft()"></a>`CLongPointer addressOfLeft()`. Address of field `left`. Cite: `fixture/cells/CellApi.Pair.html#addressOfLeft()`
Returns `CLongPointer`: the field pointer.

### right()
<a id="right()"></a>`long right()`. Reads field `right`. Cite: `fixture/cells/CellApi.Pair.html#right()`
Returns `long`: the field value.

### right(long)
<a id="right(long)"></a>`void right(long value)`. Writes field `right`. Cite: `fixture/cells/CellApi.Pair.html#right(long)`
Parameters: `value` `long`: the value to store.

### addressOfRight()
<a id="addressOfRight()"></a>`CLongPointer addressOfRight()`. Address of field `right`. Cite: `fixture/cells/CellApi.Pair.html#addressOfRight()`
Returns `CLongPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
