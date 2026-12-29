---
title: "Owned"
description: "Native Image C-interface bindings for seam constants_owned."
kind: "class"
id: "fixture.constants.owned.Owned"
module: "Myna"
---

# ◆ Owned

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md).

```java
public final class Owned
```

Inheritance: `Object` > `Owned`

Native Image C-interface bindings for seam `constants_owned`.

## Nested types

- [`Owned.Status`](Owned.Status.md) (enum class): enum Status: i32.
- [`Owned.Ticket`](Owned.Ticket.md) (interface): Opaque pointer handle for Ticket.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/constants/owned/Owned.html#ABI_FINGERPRINT`
Constant value: `"7a11cd173a0bd41f37bb3221a9c9203e83049836d5a89aa8b158ecfef924137b"`.

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Binding ABI version of the generated Native Image wrappers. Cite: `fixture/constants/owned/Owned.html#BINDING_ABI_VERSION`
Constant value: `2`.

## Methods

### check_address()
<a id="check_address()"></a>`public static CFunctionPointer check_address()`. The linked address of owned_check, for a symbol handed to native code rather than called. Cite: `fixture/constants/owned/Owned.html#check_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### permissions_address()
<a id="permissions_address()"></a>`public static CFunctionPointer permissions_address()`. The linked address of owned_permissions, for a symbol handed to native code rather than called. Cite: `fixture/constants/owned/Owned.html#permissions_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### ticketCreate_address()
<a id="ticketCreate_address()"></a>`public static CFunctionPointer ticketCreate_address()`. The linked address of owned_ticket_create, for a symbol handed to native code rather than called. Cite: `fixture/constants/owned/Owned.html#ticketCreate_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### ticketDestroy_address()
<a id="ticketDestroy_address()"></a>`public static CFunctionPointer ticketDestroy_address()`. The linked address of owned_ticket_destroy, for a symbol handed to native code rather than called. Cite: `fixture/constants/owned/Owned.html#ticketDestroy_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### checkEnum(CCharPointer, long, int)
<a id="checkEnum(org.graalvm.nativeimage.c.type.CCharPointer,long,int)"></a>`public static Owned.Status checkEnum(CCharPointer bytes, long count, int mode)`. `check` as enum Status: null for an unlisted value, which `check` returns as is. Cite: `fixture/constants/owned/Owned.html#checkEnum(org.graalvm.nativeimage.c.type.CCharPointer,long,int)`
Parameters: `bytes` `CCharPointer`: the call argument.
`count` `long`: the call argument.
`mode` `int`: the call argument.
Returns `Owned.Status`: the enum constant, or `null`.

### check(CCharPointer, long, Owned.Status)
<a id="check(org.graalvm.nativeimage.c.type.CCharPointer,long,fixture.constants.owned.Owned.Status)"></a>`public static int check(CCharPointer bytes, long count, Owned.Status mode)`. Invokes `check` with typed enum arguments. Cite: `fixture/constants/owned/Owned.html#check(org.graalvm.nativeimage.c.type.CCharPointer,long,fixture.constants.owned.Owned.Status)`
Parameters: `bytes` `CCharPointer`: the call argument.
`count` `long`: the call argument.
`mode` `Owned.Status`: the call argument.
Returns `int`: the native return value.

### check(CCharPointer, long, int)
<a id="check(org.graalvm.nativeimage.c.type.CCharPointer,long,int)"></a>`public static int check(CCharPointer bytes, long count, int mode)`. Invokes native import `owned_check`. Cite: `fixture/constants/owned/Owned.html#check(org.graalvm.nativeimage.c.type.CCharPointer,long,int)`
Parameters: `bytes` `CCharPointer`: the call argument.
`count` `long`: the call argument.
`mode` `int`: the call argument.
Returns `int`: the native return value.

### permissions(CCharPointer, long, int)
<a id="permissions(org.graalvm.nativeimage.c.type.CCharPointer,long,int)"></a>`public static int permissions(CCharPointer bytes, long count, int wanted)`. Invokes native import `owned_permissions`. Cite: `fixture/constants/owned/Owned.html#permissions(org.graalvm.nativeimage.c.type.CCharPointer,long,int)`
Parameters: `bytes` `CCharPointer`: the call argument.
`count` `long`: the call argument.
`wanted` `int`: the call argument.
Returns `int`: the native return value.

### ticketCreate()
<a id="ticketCreate()"></a>`public static Owned.Ticket ticketCreate()`. Invokes native import `owned_ticket_create`. Cite: `fixture/constants/owned/Owned.html#ticketCreate()`
Returns `Owned.Ticket`: the native return value.

### ticketDestroy(Owned.Ticket)
<a id="ticketDestroy(fixture.constants.owned.Owned.Ticket)"></a>`public static void ticketDestroy(Owned.Ticket ticket)`. Invokes native import `owned_ticket_destroy`. Cite: `fixture/constants/owned/Owned.html#ticketDestroy(fixture.constants.owned.Owned.Ticket)`
Parameters: `ticket` `Owned.Ticket`: the call argument.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
