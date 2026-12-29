---
title: "CStrings"
description: "What an access=cstring parameter's cell does around its borrow."
kind: "class"
id: "dev.elide.myna.truffle.CStrings"
module: "Myna"
---

# ◆ CStrings

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class CStrings
```

Inheritance: `Object` > `CStrings`

What an `access=cstring` parameter's cell does around its borrow. It takes strings only: a Java `String`, a `TruffleString`, or any interop string, converted with `
asTruffleString`. Once the string is lent NUL-terminated, the encoded bytes are scanned for an embedded NUL, which would end the string early on the C side: no Java string is made, and the scan reads the bytes the borrow just wrote.

## Methods

### strings(Object, boolean, …)
<a id="strings(java.lang.Object,boolean,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static @Nullable Object strings( @Nullable Object value, boolean nullable, String function, String parameter, Node node)`. `Myna · dev.elide.myna.truffle.CStrings#strings(java.lang.Object,boolean,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `node · @NullMarked on package dev.elide.myna.truffle` Returns `value` as a string the coercion lends, or throws a guest error for anything that is not a string. Cite: `dev/elide/myna/truffle/CStrings.html#strings(java.lang.Object,boolean,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)`
A nullable parameter also takes interop `null`.
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`node` `Node` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### checkLent(long, long, …)
<a id="checkLent(long,long,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)"></a>`public static void checkLent( long address, long length, String function, String parameter, Node node)`. `Myna · dev.elide.myna.truffle.CStrings#checkLent(long,long,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)` `function · @NullMarked on package dev.elide.myna.truffle` `parameter · @NullMarked on package dev.elide.myna.truffle` `node · @NullMarked on package dev.elide.myna.truffle` Refuses a lent string whose encoded bytes hold a NUL before its terminator. Cite: `dev/elide/myna/truffle/CStrings.html#checkLent(long,long,java.lang.String,java.lang.String,com.oracle.truffle.api.nodes.Node)`
It takes the borrow's address and length, never the borrow itself, so the borrow does not escape into this call and stays scalar-replaced whether or not the host compiler inlines it.
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
`node` `Node` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
