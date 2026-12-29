---
title: "ConstsTruffle"
description: "Truffle cells for seam constants."
kind: "class"
id: "fixture.constants.ConstsTruffle"
module: "Myna"
---

# ◆ ConstsTruffle

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md).

```java
public final class ConstsTruffle
```

Inheritance: `Object` > `ConstsTruffle`

Truffle cells for seam `constants`.

## Nested types

- [`ConstsTruffle.BinaryOpNames`](ConstsTruffle.BinaryOpNames.md) (class): Names of enum BinaryOp: u64.
- [`ConstsTruffle.KindNames`](ConstsTruffle.KindNames.md) (class): Names of enum Kind: u8.
- [`ConstsTruffle.LevelNames`](ConstsTruffle.LevelNames.md) (class): Names of enum Level: u8.
- [`ConstsTruffle.NodeTagNames`](ConstsTruffle.NodeTagNames.md) (class): Names of enum NodeTag: u32.
- [`ConstsTruffle.StatusNames`](ConstsTruffle.StatusNames.md) (class): Names of enum Status: i32.
- [`ConstsTruffle.UnaryOpNames`](ConstsTruffle.UnaryOpNames.md) (class): Names of enum UnaryOp: u32.
- [`ConstsTruffle.blockingStatus_Cell`](ConstsTruffle.blockingStatus_Cell.md) (class): Transitioning import consts\_blocking\_status through the Native Image binding.
- [`ConstsTruffle.setLevel_Cell`](ConstsTruffle.setLevel_Cell.md) (class): Leaf import consts\_set\_level through the Native Image binding.
- [`ConstsTruffle.status_Cell`](ConstsTruffle.status_Cell.md) (class): Leaf import consts\_status through the Native Image binding.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/constants/ConstsTruffle.html#ABI_FINGERPRINT`
Constant value: `"129987b038ab996e7d77d11561d33b8da6ae87cfa6832a73aa150af94d4288bb"`.

### CELLS
<a id="CELLS"></a>`public static final List<String> CELLS`. Logical names of every generated cell, in symbol order. Cite: `fixture/constants/ConstsTruffle.html#CELLS`

## Methods

### function(String)
<a id="function(java.lang.String)"></a>`public static NativeFunction function(String name)`. A fresh executable per call: a cell holds call-site profiles and is adopted once. Cite: `fixture/constants/ConstsTruffle.html#function(java.lang.String)`
Parameters: `name` `String`: the logical cell name.
Returns `NativeFunction`: a fresh executable function.

### blockingStatus()
<a id="blockingStatus()"></a>`public static NativeFunction blockingStatus()`. Creates a fresh guest executable for `blockingStatus`. Cite: `fixture/constants/ConstsTruffle.html#blockingStatus()`
Returns `NativeFunction`: a fresh executable function.

### setLevel()
<a id="setLevel()"></a>`public static NativeFunction setLevel()`. Creates a fresh guest executable for `setLevel`. Cite: `fixture/constants/ConstsTruffle.html#setLevel()`
Returns `NativeFunction`: a fresh executable function.

### status()
<a id="status()"></a>`public static NativeFunction status()`. Creates a fresh guest executable for `status`. Cite: `fixture/constants/ConstsTruffle.html#status()`
Returns `NativeFunction`: a fresh executable function.

### constants()
<a id="constants()"></a>`public static NativeConstants constants()`. The seam's consts, enums and flag sets as one guest-visible object, built when this class initializes: `constants.Status.ok` reads a number that a compiled guest folds. Cite: `fixture/constants/ConstsTruffle.html#constants()`
Flag members are the masks of their bits.
Each value is what a cell returning its carrier gives a guest: unsigned values below 64 bits are their number.
Returns `NativeConstants`: the guest-visible constants object.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
