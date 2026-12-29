---
title: "MynaNative.BufferView"
description: "Native C struct interface for BufferView."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$BufferView"
module: "Myna"
---

# ◇ MynaNative.BufferView

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.BufferView extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `BufferView`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `BufferView`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#SIZE`
Constant value: `24`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `BufferView`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#ALIGNMENT`
Constant value: `8`.

## Methods

### data()
<a id="data()"></a>`CCharPointer data()`. Reads field `data`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#data()`
Returns `CCharPointer`: the field value.

### data(CCharPointer)
<a id="data(org.graalvm.nativeimage.c.type.CCharPointer)"></a>`void data(CCharPointer value)`. Writes field `data`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#data(org.graalvm.nativeimage.c.type.CCharPointer)`
Parameters: `value` `CCharPointer`: the value to store.

### addressOfData()
<a id="addressOfData()"></a>`CCharPointerPointer addressOfData()`. Address of field `data`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#addressOfData()`
Returns `CCharPointerPointer`: the field pointer.

### length()
<a id="length()"></a>`long length()`. Reads field `length`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#length()`
Returns `long`: the field value.

### length(long)
<a id="length(long)"></a>`void length(long value)`. Writes field `length`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#length(long)`
Parameters: `value` `long`: the value to store.

### addressOfLength()
<a id="addressOfLength()"></a>`CLongPointer addressOfLength()`. Address of field `length`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#addressOfLength()`
Returns `CLongPointer`: the field pointer.

### flags()
<a id="flags()"></a>`int flags()`. Reads field `flags`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#flags()`
Returns `int`: the field value.

### flags(int)
<a id="flags(int)"></a>`void flags(int value)`. Writes field `flags`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#flags(int)`
Parameters: `value` `int`: the value to store.

### addressOfFlags()
<a id="addressOfFlags()"></a>`CIntPointer addressOfFlags()`. Address of field `flags`. Cite: `dev/elide/myna/generated/MynaNative.BufferView.html#addressOfFlags()`
Returns `CIntPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
