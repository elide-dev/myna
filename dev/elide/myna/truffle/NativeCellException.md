---
title: "NativeCellException"
description: "A guest-visible error raised by a native cell: wrong arity, an argument that does not coerce to the declared carrier, or misuse of a borrowed buffer or owned resource."
kind: "exception"
id: "dev.elide.myna.truffle.NativeCellException"
module: "Myna"
---

# ⚡︎ NativeCellException

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Exception in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public sealed class NativeCellException extends AbstractTruffleException
        permits NativeStatusException
```

Inheritance: `Object` > `Throwable` > `Exception` > `RuntimeException` > `AbstractTruffleException` > `NativeCellException`

Permitted subtypes: [`NativeStatusException`](NativeStatusException.md)

A guest-visible error raised by a native cell: wrong arity, an argument that does not coerce to the declared carrier, or misuse of a borrowed buffer or owned resource. Guest languages observe it as an ordinary runtime error. The one native outcome a cell reports is a resource create that says no resource exists: that is a [`NativeStatusException`](NativeStatusException.md), which carries the result.

## Methods

### status(String, long, Node)
<a id="status(java.lang.String,long,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeStatusException status( String function, long status, @Nullable Node location)`. `Myna · dev.elide.myna.truffle.NativeCellException#status(java.lang.String,long,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` A resource create returned a result that its seam does not list as success. Cite: `dev/elide/myna/truffle/NativeCellException.html#status(java.lang.String,long,com.oracle.truffle.api.nodes.Node)`
Built behind a boundary and without leaving compiled code: a failed create is an ordinary outcome.
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeStatusException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### noResource(String, Node)
<a id="noResource(java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeCellException noResource(String function, @Nullable Node location)`. `Myna · dev.elide.myna.truffle.NativeCellException#noResource(java.lang.String,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` A resource create reported success and wrote no resource. Cite: `dev/elide/myna/truffle/NativeCellException.html#noResource(java.lang.String,com.oracle.truffle.api.nodes.Node)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### create(String, Node)
<a id="create(java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeCellException create(String message, @Nullable Node location)`. `Myna · dev.elide.myna.truffle.NativeCellException#create(java.lang.String,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `message · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Callers leave compiled code before reaching the boundary factories here, since a directive inside a boundary is a no-op: see `Coercion.mismatch` and `NativeCell.checkArity`. Cite: `dev/elide/myna/truffle/NativeCellException.html#create(java.lang.String,com.oracle.truffle.api.nodes.Node)`
Parameters: `message` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### of(Node, Object...)
<a id="of(com.oracle.truffle.api.nodes.Node,java.lang.Object...)"></a>`public static NativeCellException of(@Nullable Node location, @Nullable Object... parts)`. `Myna · dev.elide.myna.truffle.NativeCellException#of(com.oracle.truffle.api.nodes.Node,java.lang.Object...)` `@Nullable · org.jspecify.annotations.Nullable` `parts · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Builds the message behind a boundary, so no string work reaches compiled code. Cite: `dev/elide/myna/truffle/NativeCellException.html#of(com.oracle.truffle.api.nodes.Node,java.lang.Object...)`
Parameters: `parts` `@Nullable Object...` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### arity(String, int, …)
<a id="arity(java.lang.String,int,int,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeCellException arity( String function, int expected, int actual, @Nullable Node node)`. `Myna · dev.elide.myna.truffle.NativeCellException#arity(java.lang.String,int,int,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellException.html#arity(java.lang.String,int,int,com.oracle.truffle.api.nodes.Node)`
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### type(String, String, …)
<a id="type(java.lang.String,java.lang.String,java.lang.String,java.lang.Object,com.oracle.truffle.api.nodes.Node)"></a>`public static NativeCellException type( String function, String parameter, String expected, @Nullable Object actual, @Nullable Node node)`. `Myna · dev.elide.myna.truffle.NativeCellException#type(java.lang.String,java.lang.String,java.lang.String,java.lang.Object,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `expected · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCellException.html#type(java.lang.String,java.lang.String,java.lang.String,java.lang.Object,com.oracle.truffle.api.nodes.Node)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`expected` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `NativeCellException` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `AbstractTruffleException`: `UNLIMITED_STACK_TRACE`, `createGuestStackTrace`, `fillInStackTrace`, `getBytecodeIndex`, `getCause`, `getEncapsulatingSourceSection`, `getLocation`, `getStackTraceElementLimit`
- From class `Throwable`: `addSuppressed`, `getLocalizedMessage`, `getMessage`, `getStackTrace`, `getSuppressed`, `initCause`, `printStackTrace`, `printStackTrace`, `printStackTrace`, `setStackTrace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
