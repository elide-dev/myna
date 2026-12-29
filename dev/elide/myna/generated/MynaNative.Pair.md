---
title: "MynaNative.Pair"
description: "Native C struct interface for Pair."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$Pair"
module: "Myna"
---

# ◇ MynaNative.Pair

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.Pair extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Pair`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Pair`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#SIZE`
Constant value: `16`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Pair`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#ALIGNMENT`
Constant value: `8`.

## Methods

### left()
<a id="left()"></a>`long left()`. Reads field `left`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#left()`
Returns `long`: the field value.

### left(long)
<a id="left(long)"></a>`void left(long value)`. Writes field `left`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#left(long)`
Parameters: `value` `long`: the value to store.

### addressOfLeft()
<a id="addressOfLeft()"></a>`CLongPointer addressOfLeft()`. Address of field `left`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#addressOfLeft()`
Returns `CLongPointer`: the field pointer.

### right()
<a id="right()"></a>`int right()`. Reads field `right`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#right()`
Returns `int`: the field value.

### right(int)
<a id="right(int)"></a>`void right(int value)`. Writes field `right`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#right(int)`
Parameters: `value` `int`: the value to store.

### addressOfRight()
<a id="addressOfRight()"></a>`CIntPointer addressOfRight()`. Address of field `right`. Cite: `dev/elide/myna/generated/MynaNative.Pair.html#addressOfRight()`
Returns `CIntPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
