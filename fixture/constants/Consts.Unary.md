---
title: "Consts.Unary"
description: "Native C struct interface for Unary."
kind: "interface"
id: "fixture.constants.Consts$Unary"
module: "Myna"
---

# ◇ Consts.Unary

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public interface Consts.Unary extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Unary`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Unary`. Cite: `fixture/constants/Consts.Unary.html#SIZE`
Constant value: `4`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Unary`. Cite: `fixture/constants/Consts.Unary.html#ALIGNMENT`
Constant value: `4`.

## Methods

### op()
<a id="op()"></a>`int op()`. Reads field `op`. Cite: `fixture/constants/Consts.Unary.html#op()`
Returns `int`: the field value.

### op(int)
<a id="op(int)"></a>`void op(int value)`. Writes field `op`. Cite: `fixture/constants/Consts.Unary.html#op(int)`
Parameters: `value` `int`: the value to store.

### addressOfOp()
<a id="addressOfOp()"></a>`CIntPointer addressOfOp()`. Address of field `op`. Cite: `fixture/constants/Consts.Unary.html#addressOfOp()`
Returns `CIntPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
