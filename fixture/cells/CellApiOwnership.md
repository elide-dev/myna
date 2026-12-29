---
title: "CellApiOwnership"
description: "Consumer-owned Native Image lifecycle and buffer wrappers for seam truffle_demo."
kind: "class"
id: "fixture.cells.CellApiOwnership"
module: "Myna"
---

# ◆ CellApiOwnership

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md).

```java
public final class CellApiOwnership
```

Inheritance: `Object` > `CellApiOwnership`

Consumer-owned Native Image lifecycle and buffer wrappers for seam `truffle_demo`.

## Nested types

- [`CellApiOwnership.Counter`](CellApiOwnership.Counter.md) (class): Lifecycle factories for owned resource Counter.
- [`CellApiOwnership.NativeBuffer`](CellApiOwnership.NativeBuffer.md) (interface): Consumer-owned off-heap bytes.
- [`CellApiOwnership.NativeDestructor`](CellApiOwnership.NativeDestructor.md) (interface): Called exactly once by the consumer when its resource is no longer accessible.
- [`CellApiOwnership.ResourceFactory`](CellApiOwnership.ResourceFactory.md) (interface): Takes sole ownership on successful return.

## Methods

### checksum(CellApiOwnership.NativeBuffer)
<a id="checksum(fixture.cells.CellApiOwnership.NativeBuffer)"></a>`public static long checksum(CellApiOwnership.NativeBuffer arg0)`. Lends off-heap buffers and strings for `checksum`. Cite: `fixture/cells/CellApiOwnership.html#checksum(fixture.cells.CellApiOwnership.NativeBuffer)`
Parameters: `arg0` `CellApiOwnership.NativeBuffer`: the call or buffer argument.
Returns `long`: the native return value.

### checksum(byte[])
<a id="checksum(byte[])"></a>`public static long checksum(byte[] arg0)`. Array convenience path; caller prevents conflicting concurrent array access. Cite: `fixture/cells/CellApiOwnership.html#checksum(byte[])`
Parameters: `arg0` `byte[]`: the call or array argument.
Returns `long`: the native return value.

### fill(CellApiOwnership.NativeBuffer, byte)
<a id="fill(fixture.cells.CellApiOwnership.NativeBuffer,byte)"></a>`public static void fill(CellApiOwnership.NativeBuffer arg0, byte arg2)`. Lends off-heap buffers and strings for `fill`. Cite: `fixture/cells/CellApiOwnership.html#fill(fixture.cells.CellApiOwnership.NativeBuffer,byte)`
Parameters: `arg0` `CellApiOwnership.NativeBuffer`: the call or buffer argument.
`arg2` `byte`: the call or buffer argument.

### fill(byte[], byte)
<a id="fill(byte[],byte)"></a>`public static void fill(byte[] arg0, byte arg2)`. Array convenience path; caller prevents conflicting concurrent array access. Cite: `fixture/cells/CellApiOwnership.html#fill(byte[],byte)`
Parameters: `arg0` `byte[]`: the call or array argument.
`arg2` `byte`: the call or array argument.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
