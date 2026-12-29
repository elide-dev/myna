---
title: "CellApi"
description: "Native Image C-interface bindings for seam truffle_demo."
kind: "class"
id: "fixture.cells.CellApi"
module: "Myna"
---

# ◆ CellApi

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApi
```

Inheritance: `Object` > `CellApi`

Native Image C-interface bindings for seam `truffle_demo`.

## Nested types

- [`CellApi.Counter`](CellApi.Counter.md) (interface): Opaque pointer handle for Counter.
- [`CellApi.Pair`](CellApi.Pair.md) (interface): Native C struct interface for Pair.
- [`CellApi.add_Leaf`](CellApi.add_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_add.
- [`CellApi.checksum_Leaf`](CellApi.checksum_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_checksum.
- [`CellApi.counterNext_Leaf`](CellApi.counterNext_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_counter\_next.
- [`CellApi.fill_Leaf`](CellApi.fill_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_fill.
- [`CellApi.lowByte_Leaf`](CellApi.lowByte_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_low\_byte.
- [`CellApi.peek_Leaf`](CellApi.peek_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_peek.
- [`CellApi.poke_Leaf`](CellApi.poke_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_poke.
- [`CellApi.rawLength_Leaf`](CellApi.rawLength_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_raw\_length.
- [`CellApi.scale_Leaf`](CellApi.scale_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_scale.
- [`CellApi.strlen_Leaf`](CellApi.strlen_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_strlen.
- [`CellApi.swap_Leaf`](CellApi.swap_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_swap\_myna\_ref.
- [`CellApi.widen_Leaf`](CellApi.widen_Leaf.md) (interface): Direct function-pointer type for native leaf cells\_widen.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/cells/CellApi.html#ABI_FINGERPRINT`
Constant value: `"a4a098a6652714ddc1025833d8bb0a7a8d425e03aacb572783ec7311caeb4e00"`.

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Binding ABI version of the generated Native Image wrappers. Cite: `fixture/cells/CellApi.html#BINDING_ABI_VERSION`
Constant value: `2`.

## Methods

### add_address()
<a id="add_address()"></a>`public static CFunctionPointer add_address()`. The linked address of cells_add, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#add_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### checksum_address()
<a id="checksum_address()"></a>`public static CFunctionPointer checksum_address()`. The linked address of cells_checksum, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#checksum_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### counterCreate_address()
<a id="counterCreate_address()"></a>`public static CFunctionPointer counterCreate_address()`. The linked address of cells_counter_create, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#counterCreate_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### counterDestroy_address()
<a id="counterDestroy_address()"></a>`public static CFunctionPointer counterDestroy_address()`. The linked address of cells_counter_destroy, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#counterDestroy_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### counterNext_address()
<a id="counterNext_address()"></a>`public static CFunctionPointer counterNext_address()`. The linked address of cells_counter_next, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#counterNext_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### fill_address()
<a id="fill_address()"></a>`public static CFunctionPointer fill_address()`. The linked address of cells_fill, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#fill_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### lowByte_address()
<a id="lowByte_address()"></a>`public static CFunctionPointer lowByte_address()`. The linked address of cells_low_byte, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#lowByte_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### peek_address()
<a id="peek_address()"></a>`public static CFunctionPointer peek_address()`. The linked address of cells_peek, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#peek_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### poke_address()
<a id="poke_address()"></a>`public static CFunctionPointer poke_address()`. The linked address of cells_poke, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#poke_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### rawLength_address()
<a id="rawLength_address()"></a>`public static CFunctionPointer rawLength_address()`. The linked address of cells_raw_length, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#rawLength_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### scale_address()
<a id="scale_address()"></a>`public static CFunctionPointer scale_address()`. The linked address of cells_scale, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#scale_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### sleepyAdd_address()
<a id="sleepyAdd_address()"></a>`public static CFunctionPointer sleepyAdd_address()`. The linked address of cells_sleepy_add, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#sleepyAdd_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### strlen_address()
<a id="strlen_address()"></a>`public static CFunctionPointer strlen_address()`. The linked address of cells_strlen, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#strlen_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### swap_address()
<a id="swap_address()"></a>`public static CFunctionPointer swap_address()`. The linked address of cells_swap, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#swap_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### widen_address()
<a id="widen_address()"></a>`public static CFunctionPointer widen_address()`. The linked address of cells_widen, for a symbol handed to native code rather than called. Cite: `fixture/cells/CellApi.html#widen_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### addLeafPointer()
<a id="addLeafPointer()"></a>`public static CellApi.add_Leaf addLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#addLeafPointer()`
Returns `CellApi.add_Leaf`: the resolved leaf function pointer.

### add(int, int)
<a id="add(int,int)"></a>`public static int add(int left, int right)`. Invokes native leaf `cells_add`. Cite: `fixture/cells/CellApi.html#add(int,int)`
Parameters: `left` `int`: the leaf argument.
`right` `int`: the leaf argument.
Returns `int`: the leaf return value.

### checksumLeafPointer()
<a id="checksumLeafPointer()"></a>`public static CellApi.checksum_Leaf checksumLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#checksumLeafPointer()`
Returns `CellApi.checksum_Leaf`: the resolved leaf function pointer.

### checksum(CCharPointer, long)
<a id="checksum(org.graalvm.nativeimage.c.type.CCharPointer,long)"></a>`public static long checksum(CCharPointer bytes, long count)`. Invokes native leaf `cells_checksum`. Cite: `fixture/cells/CellApi.html#checksum(org.graalvm.nativeimage.c.type.CCharPointer,long)`
Parameters: `bytes` `CCharPointer`: the leaf argument.
`count` `long`: the leaf argument.
Returns `long`: the leaf return value.

### counterCreate(long)
<a id="counterCreate(long)"></a>`public static CellApi.Counter counterCreate(long start)`. Invokes native import `cells_counter_create`. Cite: `fixture/cells/CellApi.html#counterCreate(long)`
Parameters: `start` `long`: the call argument.
Returns `CellApi.Counter`: the native return value.

### counterDestroy(CellApi.Counter)
<a id="counterDestroy(fixture.cells.CellApi.Counter)"></a>`public static void counterDestroy(CellApi.Counter counter)`. Invokes native import `cells_counter_destroy`. Cite: `fixture/cells/CellApi.html#counterDestroy(fixture.cells.CellApi.Counter)`
Parameters: `counter` `CellApi.Counter`: the call argument.

### counterNextLeafPointer()
<a id="counterNextLeafPointer()"></a>`public static CellApi.counterNext_Leaf counterNextLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#counterNextLeafPointer()`
Returns `CellApi.counterNext_Leaf`: the resolved leaf function pointer.

### counterNext(CellApi.Counter)
<a id="counterNext(fixture.cells.CellApi.Counter)"></a>`public static long counterNext(CellApi.Counter counter)`. Invokes native leaf `cells_counter_next`. Cite: `fixture/cells/CellApi.html#counterNext(fixture.cells.CellApi.Counter)`
Parameters: `counter` `CellApi.Counter`: the leaf argument.
Returns `long`: the leaf return value.

### fillLeafPointer()
<a id="fillLeafPointer()"></a>`public static CellApi.fill_Leaf fillLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#fillLeafPointer()`
Returns `CellApi.fill_Leaf`: the resolved leaf function pointer.

### fill(CCharPointer, int, byte)
<a id="fill(org.graalvm.nativeimage.c.type.CCharPointer,int,byte)"></a>`public static void fill(CCharPointer bytes, int count, byte value)`. Invokes native leaf `cells_fill`. Cite: `fixture/cells/CellApi.html#fill(org.graalvm.nativeimage.c.type.CCharPointer,int,byte)`
Parameters: `bytes` `CCharPointer`: the leaf argument.
`count` `int`: the leaf argument.
`value` `byte`: the leaf argument.

### lowByteLeafPointer()
<a id="lowByteLeafPointer()"></a>`public static CellApi.lowByte_Leaf lowByteLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#lowByteLeafPointer()`
Returns `CellApi.lowByte_Leaf`: the resolved leaf function pointer.

### lowByte(long)
<a id="lowByte(long)"></a>`public static byte lowByte(long value)`. Invokes native leaf `cells_low_byte`. Cite: `fixture/cells/CellApi.html#lowByte(long)`
Parameters: `value` `long`: the leaf argument.
Returns `byte`: the leaf return value.

### peekLeafPointer()
<a id="peekLeafPointer()"></a>`public static CellApi.peek_Leaf peekLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#peekLeafPointer()`
Returns `CellApi.peek_Leaf`: the resolved leaf function pointer.

### peek(CLongPointer)
<a id="peek(org.graalvm.nativeimage.c.type.CLongPointer)"></a>`public static long peek(CLongPointer cell)`. Invokes native leaf `cells_peek`. Cite: `fixture/cells/CellApi.html#peek(org.graalvm.nativeimage.c.type.CLongPointer)`
Parameters: `cell` `CLongPointer`: the leaf argument.
Returns `long`: the leaf return value.

### pokeLeafPointer()
<a id="pokeLeafPointer()"></a>`public static CellApi.poke_Leaf pokeLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#pokeLeafPointer()`
Returns `CellApi.poke_Leaf`: the resolved leaf function pointer.

### poke(CLongPointer, long)
<a id="poke(org.graalvm.nativeimage.c.type.CLongPointer,long)"></a>`public static void poke(CLongPointer cell, long value)`. Invokes native leaf `cells_poke`. Cite: `fixture/cells/CellApi.html#poke(org.graalvm.nativeimage.c.type.CLongPointer,long)`
Parameters: `cell` `CLongPointer`: the leaf argument.
`value` `long`: the leaf argument.

### rawLengthLeafPointer()
<a id="rawLengthLeafPointer()"></a>`public static CellApi.rawLength_Leaf rawLengthLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#rawLengthLeafPointer()`
Returns `CellApi.rawLength_Leaf`: the resolved leaf function pointer.

### rawLength(VoidPointer)
<a id="rawLength(org.graalvm.nativeimage.c.type.VoidPointer)"></a>`public static long rawLength(VoidPointer text)`. Invokes native leaf `cells_raw_length`. Cite: `fixture/cells/CellApi.html#rawLength(org.graalvm.nativeimage.c.type.VoidPointer)`
Parameters: `text` `VoidPointer`: the leaf argument.
Returns `long`: the leaf return value.

### scaleLeafPointer()
<a id="scaleLeafPointer()"></a>`public static CellApi.scale_Leaf scaleLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#scaleLeafPointer()`
Returns `CellApi.scale_Leaf`: the resolved leaf function pointer.

### scale(float, double)
<a id="scale(float,double)"></a>`public static double scale(float value, double factor)`. Invokes native leaf `cells_scale`. Cite: `fixture/cells/CellApi.html#scale(float,double)`
Parameters: `value` `float`: the leaf argument.
`factor` `double`: the leaf argument.
Returns `double`: the leaf return value.

### sleepyAdd(long, long)
<a id="sleepyAdd(long,long)"></a>`public static long sleepyAdd(long left, long right)`. Invokes native import `cells_sleepy_add`. Cite: `fixture/cells/CellApi.html#sleepyAdd(long,long)`
Parameters: `left` `long`: the call argument.
`right` `long`: the call argument.
Returns `long`: the native return value.

### strlenLeafPointer()
<a id="strlenLeafPointer()"></a>`public static CellApi.strlen_Leaf strlenLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#strlenLeafPointer()`
Returns `CellApi.strlen_Leaf`: the resolved leaf function pointer.

### strlen(CCharPointer)
<a id="strlen(org.graalvm.nativeimage.c.type.CCharPointer)"></a>`public static long strlen(CCharPointer text)`. Invokes native leaf `cells_strlen`. Cite: `fixture/cells/CellApi.html#strlen(org.graalvm.nativeimage.c.type.CCharPointer)`
Parameters: `text` `CCharPointer`: the leaf argument.
Returns `long`: the leaf return value.

### swapLeafPointer()
<a id="swapLeafPointer()"></a>`public static CellApi.swap_Leaf swapLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#swapLeafPointer()`
Returns `CellApi.swap_Leaf`: the resolved leaf function pointer.

### swap(CellApi.Pair, CellApi.Pair)
<a id="swap(fixture.cells.CellApi.Pair,fixture.cells.CellApi.Pair)"></a>`public static void swap(CellApi.Pair value, CellApi.Pair result)`. Invokes native leaf `cells_swap_myna_ref`. Cite: `fixture/cells/CellApi.html#swap(fixture.cells.CellApi.Pair,fixture.cells.CellApi.Pair)`
Parameters: `value` `CellApi.Pair`: the leaf argument.
`result` `CellApi.Pair`: the leaf argument.

### widenLeafPointer()
<a id="widenLeafPointer()"></a>`public static CellApi.widen_Leaf widenLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/cells/CellApi.html#widenLeafPointer()`
Returns `CellApi.widen_Leaf`: the resolved leaf function pointer.

### widen(byte, short, …)
<a id="widen(byte,short,int,boolean)"></a>`public static long widen(byte small, short medium, int wide, boolean flag)`. Invokes native leaf `cells_widen`. Cite: `fixture/cells/CellApi.html#widen(byte,short,int,boolean)`
Parameters: `small` `byte`: the leaf argument.
`medium` `short`: the leaf argument.
`wide` `int`: the leaf argument.
`flag` `boolean`: the leaf argument.
Returns `long`: the leaf return value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
