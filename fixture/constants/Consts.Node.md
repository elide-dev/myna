---
title: "Consts.Node"
description: "Native C struct interface for Node."
kind: "interface"
id: "fixture.constants.Consts$Node"
module: "Myna"
---

# ◇ Consts.Node

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public interface Consts.Node extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Node`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Node`. Cite: `fixture/constants/Consts.Node.html#SIZE`
Constant value: `16`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Node`. Cite: `fixture/constants/Consts.Node.html#ALIGNMENT`
Constant value: `8`.

## Methods

### tag()
<a id="tag()"></a>`int tag()`. Reads field `tag`. Cite: `fixture/constants/Consts.Node.html#tag()`
Returns `int`: the field value.

### tag(int)
<a id="tag(int)"></a>`void tag(int value)`. Writes field `tag`. Cite: `fixture/constants/Consts.Node.html#tag(int)`
Parameters: `value` `int`: the value to store.

### addressOfTag()
<a id="addressOfTag()"></a>`CIntPointer addressOfTag()`. Address of field `tag`. Cite: `fixture/constants/Consts.Node.html#addressOfTag()`
Returns `CIntPointer`: the field pointer.

### packed()
<a id="packed()"></a>`int packed()`. flags Packed: test with ConstsConstants.Packed.open(packed()). Cite: `fixture/constants/Consts.Node.html#packed()`
Returns `int`: the field value.

### packed(int)
<a id="packed(int)"></a>`void packed(int value)`. Writes field `packed`. Cite: `fixture/constants/Consts.Node.html#packed(int)`
Parameters: `value` `int`: the value to store.

### addressOfPacked()
<a id="addressOfPacked()"></a>`CIntPointer addressOfPacked()`. Address of field `packed`. Cite: `fixture/constants/Consts.Node.html#addressOfPacked()`
Returns `CIntPointer`: the field pointer.

### packedOpen()
<a id="packedOpen()"></a>`boolean packedOpen()`. Reads bitfield `packed.open`. Cite: `fixture/constants/Consts.Node.html#packedOpen()`
Returns `boolean`: the bitfield value.

### packedOpen(boolean)
<a id="packedOpen(boolean)"></a>`void packedOpen(boolean value)`. Writes bitfield `packed.open`. Cite: `fixture/constants/Consts.Node.html#packedOpen(boolean)`
Parameters: `value` `boolean`: the bitfield value.

### packedExternal()
<a id="packedExternal()"></a>`boolean packedExternal()`. Reads bitfield `packed.external`. Cite: `fixture/constants/Consts.Node.html#packedExternal()`
Returns `boolean`: the bitfield value.

### packedExternal(boolean)
<a id="packedExternal(boolean)"></a>`void packedExternal(boolean value)`. Writes bitfield `packed.external`. Cite: `fixture/constants/Consts.Node.html#packedExternal(boolean)`
Parameters: `value` `boolean`: the bitfield value.

### packedKind()
<a id="packedKind()"></a>`byte packedKind()`. Reads bitfield `packed.kind`. Cite: `fixture/constants/Consts.Node.html#packedKind()`
Returns `byte`: the bitfield value.

### packedKind(byte)
<a id="packedKind(byte)"></a>`void packedKind(byte value)`. Writes bitfield `packed.kind`. Cite: `fixture/constants/Consts.Node.html#packedKind(byte)`
Parameters: `value` `byte`: the bitfield value.

### packedDepth()
<a id="packedDepth()"></a>`int packedDepth()`. Reads bitfield `packed.depth`. Cite: `fixture/constants/Consts.Node.html#packedDepth()`
Returns `int`: the bitfield value.

### packedDepth(int)
<a id="packedDepth(int)"></a>`void packedDepth(int value)`. Writes bitfield `packed.depth`. Cite: `fixture/constants/Consts.Node.html#packedDepth(int)`
Parameters: `value` `int`: the bitfield value.

### operand()
<a id="operand()"></a>`long operand()`. when tag=binary enum=BinaryOp; when tag=unary enum=UnaryOp; when tag=write flags=WriteFlags. Cite: `fixture/constants/Consts.Node.html#operand()`
Returns `long`: the field value.

### operand(long)
<a id="operand(long)"></a>`void operand(long value)`. Writes field `operand`. Cite: `fixture/constants/Consts.Node.html#operand(long)`
Parameters: `value` `long`: the value to store.

### addressOfOperand()
<a id="addressOfOperand()"></a>`CLongPointer addressOfOperand()`. Address of field `operand`. Cite: `fixture/constants/Consts.Node.html#addressOfOperand()`
Returns `CLongPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
