---
title: "MynaNative"
description: "Native Image C-interface bindings for seam buffer."
kind: "class"
id: "dev.elide.myna.generated.MynaNative"
module: "Myna"
---

# ◆ MynaNative

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.generated`](index.md).

```java
public final class MynaNative
```

Inheritance: `Object` > `MynaNative`

Native Image C-interface bindings for seam `buffer`.

## Nested types

- [`MynaNative.Buffer`](MynaNative.Buffer.md) (interface): Opaque pointer handle for Buffer.
- [`MynaNative.BufferView`](MynaNative.BufferView.md) (interface): Native C struct interface for BufferView.
- [`MynaNative.Literals`](MynaNative.Literals.md) (class): Entry-point addresses; CEntryPointLiteral.create is hosted-only, so initialize this class at image build time.
- [`MynaNative.Pair`](MynaNative.Pair.md) (interface): Native C struct interface for Pair.
- [`MynaNative.Reducer`](MynaNative.Reducer.md) (interface): Function-pointer type for callback Reducer.
- [`MynaNative.Triple`](MynaNative.Triple.md) (interface): Native C struct interface for Triple.
- [`MynaNative.Visitor`](MynaNative.Visitor.md) (interface): Function-pointer type for callback Visitor.
- [`MynaNative.inspect_Leaf`](MynaNative.inspect_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_inspect.
- [`MynaNative.lowSigned_Leaf`](MynaNative.lowSigned_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_low\_signed.
- [`MynaNative.lowUnsigned_Leaf`](MynaNative.lowUnsigned_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_low\_unsigned.
- [`MynaNative.reducer_Leaf`](MynaNative.reducer_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_reducer.
- [`MynaNative.rotate_Leaf`](MynaNative.rotate_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_rotate\_myna\_ref.
- [`MynaNative.swapPair_Leaf`](MynaNative.swapPair_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_swap\_pair\_myna\_ref.
- [`MynaNative.widen_Leaf`](MynaNative.widen_Leaf.md) (interface): Direct function-pointer type for native leaf seam\_widen.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `dev/elide/myna/generated/MynaNative.html#ABI_FINGERPRINT`
Constant value: `"92089ab792c0a7b82a40b90c8db359f9856b087de35b9291cd8a6f131f7a510a"`.

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Binding ABI version of the generated Native Image wrappers. Cite: `dev/elide/myna/generated/MynaNative.html#BINDING_ABI_VERSION`
Constant value: `2`.

## Methods

### forEach_address()
<a id="forEach_address()"></a>`public static CFunctionPointer forEach_address()`. The linked address of seam_for_each, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#forEach_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### inspect_address()
<a id="inspect_address()"></a>`public static CFunctionPointer inspect_address()`. The linked address of seam_inspect, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#inspect_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### lowSigned_address()
<a id="lowSigned_address()"></a>`public static CFunctionPointer lowSigned_address()`. The linked address of seam_low_signed, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#lowSigned_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### lowUnsigned_address()
<a id="lowUnsigned_address()"></a>`public static CFunctionPointer lowUnsigned_address()`. The linked address of seam_low_unsigned, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#lowUnsigned_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### reducer_address()
<a id="reducer_address()"></a>`public static CFunctionPointer reducer_address()`. The linked address of seam_reducer, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#reducer_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### rotate_address()
<a id="rotate_address()"></a>`public static CFunctionPointer rotate_address()`. The linked address of seam_rotate, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#rotate_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### swapPair_address()
<a id="swapPair_address()"></a>`public static CFunctionPointer swapPair_address()`. The linked address of seam_swap_pair, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#swapPair_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### widen_address()
<a id="widen_address()"></a>`public static CFunctionPointer widen_address()`. The linked address of seam_widen, for a symbol handed to native code rather than called. Cite: `dev/elide/myna/generated/MynaNative.html#widen_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### classify(IsolateThread, short, boolean)
<a id="classify(org.graalvm.nativeimage.IsolateThread,short,boolean)"></a>`public static int classify(IsolateThread isolate_thread, short value, boolean strict)`. Exported C entry point `seam_classify`. Cite: `dev/elide/myna/generated/MynaNative.html#classify(org.graalvm.nativeimage.IsolateThread,short,boolean)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `short`: the call argument.
`strict` `boolean`: the call argument.
Returns `int`: the native return value.

### echo(IsolateThread, byte)
<a id="echo(org.graalvm.nativeimage.IsolateThread,byte)"></a>`public static int echo(IsolateThread isolate_thread, byte value)`. Exported C entry point `seam_echo`. Cite: `dev/elide/myna/generated/MynaNative.html#echo(org.graalvm.nativeimage.IsolateThread,byte)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `byte`: the call argument.
Returns `int`: the native return value.

### exercise(IsolateThread)
<a id="exercise(org.graalvm.nativeimage.IsolateThread)"></a>`public static long exercise(IsolateThread isolate_thread)`. Exported C entry point `seam_exercise`. Cite: `dev/elide/myna/generated/MynaNative.html#exercise(org.graalvm.nativeimage.IsolateThread)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
Returns `long`: the native return value.

### forEach(MynaNative.Visitor, IsolateThread, long)
<a id="forEach(dev.elide.myna.generated.MynaNative.Visitor,org.graalvm.nativeimage.IsolateThread,long)"></a>`public static int forEach(MynaNative.Visitor visitor, IsolateThread isolate, long count)`. Invokes native import `seam_for_each`. Cite: `dev/elide/myna/generated/MynaNative.html#forEach(dev.elide.myna.generated.MynaNative.Visitor,org.graalvm.nativeimage.IsolateThread,long)`
Parameters: `visitor` `MynaNative.Visitor`: the call argument.
`isolate` `IsolateThread`: the call argument.
`count` `long`: the call argument.
Returns `int`: the native return value.

### inspectLeafPointer()
<a id="inspectLeafPointer()"></a>`public static MynaNative.inspect_Leaf inspectLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#inspectLeafPointer()`
Returns `MynaNative.inspect_Leaf`: the resolved leaf function pointer.

### inspect(CLongPointer)
<a id="inspect(org.graalvm.nativeimage.c.type.CLongPointer)"></a>`public static long inspect(CLongPointer value)`. Invokes native leaf `seam_inspect`. Cite: `dev/elide/myna/generated/MynaNative.html#inspect(org.graalvm.nativeimage.c.type.CLongPointer)`
Parameters: `value` `CLongPointer`: the leaf argument.
Returns `long`: the leaf return value.

### isHigh(IsolateThread, byte)
<a id="isHigh(org.graalvm.nativeimage.IsolateThread,byte)"></a>`public static int isHigh(IsolateThread isolate_thread, byte value)`. Exported C entry point `seam_is_high`. Cite: `dev/elide/myna/generated/MynaNative.html#isHigh(org.graalvm.nativeimage.IsolateThread,byte)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `byte`: the call argument.
Returns `int`: the native return value.

### lowSignedLeafPointer()
<a id="lowSignedLeafPointer()"></a>`public static MynaNative.lowSigned_Leaf lowSignedLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#lowSignedLeafPointer()`
Returns `MynaNative.lowSigned_Leaf`: the resolved leaf function pointer.

### lowSigned(int)
<a id="lowSigned(int)"></a>`public static byte lowSigned(int value)`. Invokes native leaf `seam_low_signed`. Cite: `dev/elide/myna/generated/MynaNative.html#lowSigned(int)`
Parameters: `value` `int`: the leaf argument.
Returns `byte`: the leaf return value.

### lowUnsignedLeafPointer()
<a id="lowUnsignedLeafPointer()"></a>`public static MynaNative.lowUnsigned_Leaf lowUnsignedLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#lowUnsignedLeafPointer()`
Returns `MynaNative.lowUnsigned_Leaf`: the resolved leaf function pointer.

### lowUnsigned(int)
<a id="lowUnsigned(int)"></a>`public static byte lowUnsigned(int value)`. Invokes native leaf `seam_low_unsigned`. Cite: `dev/elide/myna/generated/MynaNative.html#lowUnsigned(int)`
Parameters: `value` `int`: the leaf argument.
Returns `byte`: the leaf return value.

### reducerLeafPointer()
<a id="reducerLeafPointer()"></a>`public static MynaNative.reducer_Leaf reducerLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#reducerLeafPointer()`
Returns `MynaNative.reducer_Leaf`: the resolved leaf function pointer.

### reducer()
<a id="reducer()"></a>`public static MynaNative.Reducer reducer()`. Invokes native leaf `seam_reducer`. Cite: `dev/elide/myna/generated/MynaNative.html#reducer()`
Returns `MynaNative.Reducer`: the leaf return value.

### rotateLeafPointer()
<a id="rotateLeafPointer()"></a>`public static MynaNative.rotate_Leaf rotateLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#rotateLeafPointer()`
Returns `MynaNative.rotate_Leaf`: the resolved leaf function pointer.

### rotate(MynaNative.Triple, int, MynaNative.Triple)
<a id="rotate(dev.elide.myna.generated.MynaNative.Triple,int,dev.elide.myna.generated.MynaNative.Triple)"></a>`public static void rotate(MynaNative.Triple value, int times, MynaNative.Triple result)`. Invokes native leaf `seam_rotate_myna_ref`. Cite: `dev/elide/myna/generated/MynaNative.html#rotate(dev.elide.myna.generated.MynaNative.Triple,int,dev.elide.myna.generated.MynaNative.Triple)`
Parameters: `value` `MynaNative.Triple`: the leaf argument.
`times` `int`: the leaf argument.
`result` `MynaNative.Triple`: the leaf argument.

### scale(IsolateThread, MynaNative.Pair, …)
<a id="scale(org.graalvm.nativeimage.IsolateThread,dev.elide.myna.generated.MynaNative.Pair,int,dev.elide.myna.generated.MynaNative.Pair)"></a>`public static void scale( IsolateThread isolate_thread, MynaNative.Pair value, int factor, MynaNative.Pair result)`. Exported C entry point `seam_scale_myna_ref`. Cite: `dev/elide/myna/generated/MynaNative.html#scale(org.graalvm.nativeimage.IsolateThread,dev.elide.myna.generated.MynaNative.Pair,int,dev.elide.myna.generated.MynaNative.Pair)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `MynaNative.Pair`: the call argument.
`factor` `int`: the call argument.
`result` `MynaNative.Pair`: the call argument.

### spread(IsolateThread, MynaNative.Triple, MynaNative.Triple)
<a id="spread(org.graalvm.nativeimage.IsolateThread,dev.elide.myna.generated.MynaNative.Triple,dev.elide.myna.generated.MynaNative.Triple)"></a>`public static void spread( IsolateThread isolate_thread, MynaNative.Triple value, MynaNative.Triple result)`. Exported C entry point `seam_spread_myna_ref`. Cite: `dev/elide/myna/generated/MynaNative.html#spread(org.graalvm.nativeimage.IsolateThread,dev.elide.myna.generated.MynaNative.Triple,dev.elide.myna.generated.MynaNative.Triple)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `MynaNative.Triple`: the call argument.
`result` `MynaNative.Triple`: the call argument.

### structProbe(IsolateThread)
<a id="structProbe(org.graalvm.nativeimage.IsolateThread)"></a>`public static int structProbe(IsolateThread isolate_thread)`. Exported C entry point `seam_struct_probe`. Cite: `dev/elide/myna/generated/MynaNative.html#structProbe(org.graalvm.nativeimage.IsolateThread)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
Returns `int`: the native return value.

### sum(IsolateThread, CCharPointer, long)
<a id="sum(org.graalvm.nativeimage.IsolateThread,org.graalvm.nativeimage.c.type.CCharPointer,long)"></a>`public static long sum(IsolateThread isolate_thread, CCharPointer data, long length)`. Exported C entry point `seam_sum`. Cite: `dev/elide/myna/generated/MynaNative.html#sum(org.graalvm.nativeimage.IsolateThread,org.graalvm.nativeimage.c.type.CCharPointer,long)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`data` `CCharPointer`: the call argument.
`length` `long`: the call argument.
Returns `long`: the native return value.

### swapPairLeafPointer()
<a id="swapPairLeafPointer()"></a>`public static MynaNative.swapPair_Leaf swapPairLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#swapPairLeafPointer()`
Returns `MynaNative.swapPair_Leaf`: the resolved leaf function pointer.

### swapPair(MynaNative.Pair, MynaNative.Pair)
<a id="swapPair(dev.elide.myna.generated.MynaNative.Pair,dev.elide.myna.generated.MynaNative.Pair)"></a>`public static void swapPair(MynaNative.Pair value, MynaNative.Pair result)`. Invokes native leaf `seam_swap_pair_myna_ref`. Cite: `dev/elide/myna/generated/MynaNative.html#swapPair(dev.elide.myna.generated.MynaNative.Pair,dev.elide.myna.generated.MynaNative.Pair)`
Parameters: `value` `MynaNative.Pair`: the leaf argument.
`result` `MynaNative.Pair`: the leaf argument.

### visit(IsolateThread, long)
<a id="visit(org.graalvm.nativeimage.IsolateThread,long)"></a>`public static int visit(IsolateThread isolate_thread, long value)`. Exported C entry point `seam_visit`. Cite: `dev/elide/myna/generated/MynaNative.html#visit(org.graalvm.nativeimage.IsolateThread,long)`
Parameters: `isolate_thread` `IsolateThread`: the call argument.
`value` `long`: the call argument.
Returns `int`: the native return value.

### widenLeafPointer()
<a id="widenLeafPointer()"></a>`public static MynaNative.widen_Leaf widenLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `dev/elide/myna/generated/MynaNative.html#widenLeafPointer()`
Returns `MynaNative.widen_Leaf`: the resolved leaf function pointer.

### widen(byte, byte, …)
<a id="widen(byte,byte,short,short,boolean)"></a>`public static int widen( byte signedByte, byte unsignedByte, short signedShort, short unsignedShort, boolean flag)`. Invokes native leaf `seam_widen`. Cite: `dev/elide/myna/generated/MynaNative.html#widen(byte,byte,short,short,boolean)`
Parameters: `signedByte` `byte`: the leaf argument.
`unsignedByte` `byte`: the leaf argument.
`signedShort` `short`: the leaf argument.
`unsignedShort` `short`: the leaf argument.
`flag` `boolean`: the leaf argument.
Returns `int`: the leaf return value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
