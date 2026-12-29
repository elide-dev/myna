---
title: "NativeStatusException"
description: "A resource create reported, through a result its seam does not list as success, that no resource exists."
kind: "exception"
id: "dev.elide.myna.truffle.NativeStatusException"
module: "Myna"
---

# ⚡︎ NativeStatusException

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Exception in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class NativeStatusException extends NativeCellException
```

Inheritance: `Object` > `Throwable` > `Exception` > `RuntimeException` > `AbstractTruffleException` > [`NativeCellException`](NativeCellException.md) > `NativeStatusException`

A resource create reported, through a result its seam does not list as success, that no resource exists. Host code reads the result with [`status()`](NativeStatusException.md#status%28%29); guest code catches an ordinary runtime error whose `status` member is that number.

Exporting the member means exporting the exception messages too: an explicit export replaces the defaults every other [`NativeCellException`](NativeCellException.md) keeps.

## Methods

### status()
<a id="status()"></a>`public long status()`. The native result of the failed create. Cite: `dev/elide/myna/truffle/NativeStatusException.html#status()`

## Inherited members

- From class [`NativeCellException`](NativeCellException.md): [`arity`](NativeCellException.md#arity%28java.lang.String,int,int,com.oracle.truffle.api.nodes.Node%29), [`create`](NativeCellException.md#create%28java.lang.String,com.oracle.truffle.api.nodes.Node%29), [`noResource`](NativeCellException.md#noResource%28java.lang.String,com.oracle.truffle.api.nodes.Node%29), [`of`](NativeCellException.md#of%28com.oracle.truffle.api.nodes.Node,java.lang.Object...%29), [`status`](NativeCellException.md#status%28java.lang.String,long,com.oracle.truffle.api.nodes.Node%29), [`type`](NativeCellException.md#type%28java.lang.String,java.lang.String,java.lang.String,java.lang.Object,com.oracle.truffle.api.nodes.Node%29)
- From class `AbstractTruffleException`: `UNLIMITED_STACK_TRACE`, `createGuestStackTrace`, `fillInStackTrace`, `getBytecodeIndex`, `getCause`, `getEncapsulatingSourceSection`, `getLocation`, `getStackTraceElementLimit`
- From class `Throwable`: `addSuppressed`, `getLocalizedMessage`, `getMessage`, `getStackTrace`, `getSuppressed`, `initCause`, `printStackTrace`, `printStackTrace`, `printStackTrace`, `setStackTrace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
