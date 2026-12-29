---
title: "Consts"
description: "Native Image C-interface bindings for seam constants."
kind: "class"
id: "fixture.constants.Consts"
module: "Myna"
---

# ◆ Consts

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.constants`](index.md).

```java
public final class Consts
```

Inheritance: `Object` > `Consts`

Native Image C-interface bindings for seam `constants`.

## Nested types

- [`Consts.BinaryOp`](Consts.BinaryOp.md) (enum class): enum BinaryOp: u64.
- [`Consts.Kind`](Consts.Kind.md) (enum class): enum Kind: u8.
- [`Consts.Level`](Consts.Level.md) (enum class): enum Level: u8.
- [`Consts.Listener`](Consts.Listener.md) (interface): Function-pointer type for callback Listener.
- [`Consts.Node`](Consts.Node.md) (interface): Native C struct interface for Node.
- [`Consts.NodeTag`](Consts.NodeTag.md) (enum class): enum NodeTag: u32.
- [`Consts.Record`](Consts.Record.md) (interface): Native C struct interface for Record.
- [`Consts.Session`](Consts.Session.md) (interface): Opaque pointer handle for Session.
- [`Consts.Status`](Consts.Status.md) (enum class): enum Status: i32.
- [`Consts.Unary`](Consts.Unary.md) (interface): Native C struct interface for Unary.
- [`Consts.UnaryOp`](Consts.UnaryOp.md) (enum class): enum UnaryOp: u32.
- [`Consts.setLevel_Leaf`](Consts.setLevel_Leaf.md) (interface): Direct function-pointer type for native leaf consts\_set\_level.
- [`Consts.status_Leaf`](Consts.status_Leaf.md) (interface): Direct function-pointer type for native leaf consts\_status.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/constants/Consts.html#ABI_FINGERPRINT`
Constant value: `"129987b038ab996e7d77d11561d33b8da6ae87cfa6832a73aa150af94d4288bb"`.

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Binding ABI version of the generated Native Image wrappers. Cite: `fixture/constants/Consts.html#BINDING_ABI_VERSION`
Constant value: `2`.

## Methods

### floor()
<a id="floor()"></a>`public static long floor()`. const FLOOR: i64, from seam.h. Cite: `fixture/constants/Consts.html#floor()`
Returns `long`: the constant value.

### limit()
<a id="limit()"></a>`public static long limit()`. const LIMIT: u64, from seam.h. Cite: `fixture/constants/Consts.html#limit()`
Returns `long`: the constant value.

### magic()
<a id="magic()"></a>`public static int magic()`. const MAGIC: u32, from seam.h. Cite: `fixture/constants/Consts.html#magic()`
Returns `int`: the constant value.

### blockingStatus_address()
<a id="blockingStatus_address()"></a>`public static CFunctionPointer blockingStatus_address()`. The linked address of consts_blocking_status, for a symbol handed to native code rather than called. Cite: `fixture/constants/Consts.html#blockingStatus_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### setLevel_address()
<a id="setLevel_address()"></a>`public static CFunctionPointer setLevel_address()`. The linked address of consts_set_level, for a symbol handed to native code rather than called. Cite: `fixture/constants/Consts.html#setLevel_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### status_address()
<a id="status_address()"></a>`public static CFunctionPointer status_address()`. The linked address of consts_status, for a symbol handed to native code rather than called. Cite: `fixture/constants/Consts.html#status_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### operandAsBinaryOp(Consts.Node)
<a id="operandAsBinaryOp(fixture.constants.Consts.Node)"></a>`public static Consts.BinaryOp operandAsBinaryOp(Consts.Node record)`. `Node.operand` as enum BinaryOp, its meaning when tag is binary: null for an unlisted value. Cite: `fixture/constants/Consts.html#operandAsBinaryOp(fixture.constants.Consts.Node)`
Parameters: `record` `Consts.Node`: the struct pointer.
Returns `Consts.BinaryOp`: the enum constant, or `null`.

### operandAsUnaryOp(Consts.Node)
<a id="operandAsUnaryOp(fixture.constants.Consts.Node)"></a>`public static Consts.UnaryOp operandAsUnaryOp(Consts.Node record)`. `Node.operand` as enum UnaryOp, its meaning when tag is unary: null for an unlisted value. Cite: `fixture/constants/Consts.html#operandAsUnaryOp(fixture.constants.Consts.Node)`
Parameters: `record` `Consts.Node`: the struct pointer.
Returns `Consts.UnaryOp`: the enum constant, or `null`.

### blockingStatusEnum(Consts.Session)
<a id="blockingStatusEnum(fixture.constants.Consts.Session)"></a>`public static Consts.Status blockingStatusEnum(Consts.Session session)`. `blockingStatus` as enum Status: null for an unlisted value, which `blockingStatus` returns as is. Cite: `fixture/constants/Consts.html#blockingStatusEnum(fixture.constants.Consts.Session)`
Parameters: `session` `Consts.Session`: the call argument.
Returns `Consts.Status`: the enum constant, or `null`.

### blockingStatus(Consts.Session)
<a id="blockingStatus(fixture.constants.Consts.Session)"></a>`public static int blockingStatus(Consts.Session session)`. Invokes native import `consts_blocking_status`. Cite: `fixture/constants/Consts.html#blockingStatus(fixture.constants.Consts.Session)`
Parameters: `session` `Consts.Session`: the call argument.
Returns `int`: the native return value.

### setLevel(Consts.Level, Consts.Session)
<a id="setLevel(fixture.constants.Consts.Level,fixture.constants.Consts.Session)"></a>`public static void setLevel(Consts.Level level, Consts.Session session)`. Invokes `setLevel` with typed enum arguments. Cite: `fixture/constants/Consts.html#setLevel(fixture.constants.Consts.Level,fixture.constants.Consts.Session)`
Parameters: `level` `Consts.Level`: the call argument.
`session` `Consts.Session`: the call argument.

### setLevel(byte, Consts.Session)
<a id="setLevel(byte,fixture.constants.Consts.Session)"></a>`public static void setLevel(byte level, Consts.Session session)`. Invokes native leaf `consts_set_level`. Cite: `fixture/constants/Consts.html#setLevel(byte,fixture.constants.Consts.Session)`
Parameters: `level` `byte`: the leaf argument.
`session` `Consts.Session`: the leaf argument.

### setLevelLeafPointer()
<a id="setLevelLeafPointer()"></a>`public static Consts.setLevel_Leaf setLevelLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/constants/Consts.html#setLevelLeafPointer()`
Returns `Consts.setLevel_Leaf`: the resolved leaf function pointer.

### statusEnum(Consts.Record)
<a id="statusEnum(fixture.constants.Consts.Record)"></a>`public static Consts.Status statusEnum(Consts.Record view)`. `status` as enum Status: null for an unlisted value, which `status` returns as is. Cite: `fixture/constants/Consts.html#statusEnum(fixture.constants.Consts.Record)`
Parameters: `view` `Consts.Record`: the call argument.
Returns `Consts.Status`: the enum constant, or `null`.

### statusLeafPointer()
<a id="statusLeafPointer()"></a>`public static Consts.status_Leaf statusLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/constants/Consts.html#statusLeafPointer()`
Returns `Consts.status_Leaf`: the resolved leaf function pointer.

### status(Consts.Record)
<a id="status(fixture.constants.Consts.Record)"></a>`public static int status(Consts.Record view)`. Invokes native leaf `consts_status`. Cite: `fixture/constants/Consts.html#status(fixture.constants.Consts.Record)`
Parameters: `view` `Consts.Record`: the leaf argument.
Returns `int`: the leaf return value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
