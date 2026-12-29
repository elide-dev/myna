---
title: "OwnedOwnership"
description: "Consumer-owned Native Image lifecycle and buffer wrappers for seam constants_owned."
kind: "class"
id: "fixture.constants.owned.OwnedOwnership"
module: "Myna"
---

# ◆ OwnedOwnership

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md).

```java
public final class OwnedOwnership
```

Inheritance: `Object` > `OwnedOwnership`

Consumer-owned Native Image lifecycle and buffer wrappers for seam `constants_owned`.

## Nested types

- [`OwnedOwnership.NativeBuffer`](OwnedOwnership.NativeBuffer.md) (interface): Consumer-owned off-heap bytes.
- [`OwnedOwnership.NativeDestructor`](OwnedOwnership.NativeDestructor.md) (interface): Called exactly once by the consumer when its resource is no longer accessible.
- [`OwnedOwnership.ResourceFactory`](OwnedOwnership.ResourceFactory.md) (interface): Takes sole ownership on successful return.
- [`OwnedOwnership.Ticket`](OwnedOwnership.Ticket.md) (class): Lifecycle factories for owned resource Ticket.

## Methods

### check(OwnedOwnership.NativeBuffer, int)
<a id="check(fixture.constants.owned.OwnedOwnership.NativeBuffer,int)"></a>`public static int check(OwnedOwnership.NativeBuffer arg0, int arg2)`. Lends off-heap buffers and strings for `check`. Cite: `fixture/constants/owned/OwnedOwnership.html#check(fixture.constants.owned.OwnedOwnership.NativeBuffer,int)`
Parameters: `arg0` `OwnedOwnership.NativeBuffer`: the call or buffer argument.
`arg2` `int`: the call or buffer argument.
Returns `int`: the native return value.

### check(byte[], int)
<a id="check(byte[],int)"></a>`public static int check(byte[] arg0, int arg2)`. Array convenience path; caller prevents conflicting concurrent array access. Cite: `fixture/constants/owned/OwnedOwnership.html#check(byte[],int)`
Parameters: `arg0` `byte[]`: the call or array argument.
`arg2` `int`: the call or array argument.
Returns `int`: the native return value.

### permissions(OwnedOwnership.NativeBuffer, int)
<a id="permissions(fixture.constants.owned.OwnedOwnership.NativeBuffer,int)"></a>`public static int permissions(OwnedOwnership.NativeBuffer arg0, int arg2)`. Lends off-heap buffers and strings for `permissions`. Cite: `fixture/constants/owned/OwnedOwnership.html#permissions(fixture.constants.owned.OwnedOwnership.NativeBuffer,int)`
Parameters: `arg0` `OwnedOwnership.NativeBuffer`: the call or buffer argument.
`arg2` `int`: the call or buffer argument.
Returns `int`: the native return value.

### permissions(byte[], int)
<a id="permissions(byte[],int)"></a>`public static int permissions(byte[] arg0, int arg2)`. Array convenience path; caller prevents conflicting concurrent array access. Cite: `fixture/constants/owned/OwnedOwnership.html#permissions(byte[],int)`
Parameters: `arg0` `byte[]`: the call or array argument.
`arg2` `int`: the call or array argument.
Returns `int`: the native return value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
