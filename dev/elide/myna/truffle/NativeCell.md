---
title: "NativeCell"
description: "One native function, callable from guest code."
kind: "abstract class"
id: "dev.elide.myna.truffle.NativeCell"
module: "Myna"
---

# ◆ NativeCell

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Abstract class in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public abstract class NativeCell extends Node
```

Inheritance: `Object` > `Node` > `NativeCell`

One native function, callable from guest code. Myna generates a subclass per binding: it owns the coercions for the declared signature as child nodes, calls the module's existing generated binding (a Native Image leaf, a transitioning `@CFunction` stub, or an FFM handle) and converts the result. The cell adds no native-call machinery of its own, and it never changes a binding's leaf status: how the call compiles is decided by the binding and the compiler.

A cell is a Truffle node: adopt it once, either in a language's own function object or through [`function()`](NativeCell.md#function%28%29). Each adoption needs a fresh instance, because the coercions hold call-site profiles.

## Constructors

### NativeCell(String, int)
<a id="&lt;init&gt;(java.lang.String,int)"></a>`protected NativeCell(String name, int arity)`. `Myna · dev.elide.myna.truffle.NativeCell#<init>(java.lang.String,int)` `name · @NullMarked on package dev.elide.myna.truffle` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCell.html#<init>(java.lang.String,int)`

## Methods

### name()
<a id="name()"></a>`public final String name()`. `Myna · dev.elide.myna.truffle.NativeCell#name()` `Returns · @NullMarked on package dev.elide.myna.truffle` The seam's logical function name. Cite: `dev/elide/myna/truffle/NativeCell.html#name()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### arity()
<a id="arity()"></a>`public final int arity()`. The number of guest arguments: the seam's parameters, less lengths derived from borrows. Cite: `dev/elide/myna/truffle/NativeCell.html#arity()`

### execute(Object[])
<a id="execute(java.lang.Object[])"></a>`public abstract Object execute(@Nullable Object[] arguments)`. `Myna · dev.elide.myna.truffle.NativeCell#execute(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` `Returns · @NullMarked on package dev.elide.myna.truffle` Coerces guest values per the signature, calls the binding, and converts the result. Cite: `dev/elide/myna/truffle/NativeCell.html#execute(java.lang.Object[])`
Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Returns `Object` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Throws: `NativeCellException` (unchecked): for wrong arity or an argument outside the declared carrier.

### executeLong(Object[])
<a id="executeLong(java.lang.Object[])"></a>`public long executeLong(@Nullable Object[] arguments) throws UnexpectedResultException`. `Myna · dev.elide.myna.truffle.NativeCell#executeLong(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` `execute` for a cell whose guest result is a `long`: `i64`, `u64`, `isize`, `usize` and `u32`. Cite: `dev/elide/myna/truffle/NativeCell.html#executeLong(java.lang.Object[])`
Generated cells with such a result override it without the checked exception, and their `execute` boxes its value, so a language node holding the concrete cell type gets the primitive with no box on any path.
This default unboxes `execute`.
Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).
Throws: `UnexpectedResultException`: carrying the result when it is not a `Long`.

### executeInt(Object[])
<a id="executeInt(java.lang.Object[])"></a>`public int executeInt(@Nullable Object[] arguments) throws UnexpectedResultException`. `Myna · dev.elide.myna.truffle.NativeCell#executeInt(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` `execute` for an `int` guest result: `i8`, `i16`, `i32`, ` u8`, `u16` and `char`. Cite: `dev/elide/myna/truffle/NativeCell.html#executeInt(java.lang.Object[])`
See `executeLong`.
Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### executeDouble(Object[])
<a id="executeDouble(java.lang.Object[])"></a>`public double executeDouble(@Nullable Object[] arguments) throws UnexpectedResultException`. `Myna · dev.elide.myna.truffle.NativeCell#executeDouble(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` `execute` for a `double` guest result: `f32` and `f64`. Cite: `dev/elide/myna/truffle/NativeCell.html#executeDouble(java.lang.Object[])`
Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### executeBoolean(Object[])
<a id="executeBoolean(java.lang.Object[])"></a>`public boolean executeBoolean(@Nullable Object[] arguments) throws UnexpectedResultException`. `Myna · dev.elide.myna.truffle.NativeCell#executeBoolean(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` `execute` for a `bool` guest result. Cite: `dev/elide/myna/truffle/NativeCell.html#executeBoolean(java.lang.Object[])`
Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

### checkArity(Object[])
<a id="checkArity(java.lang.Object[])"></a>`protected final void checkArity(@Nullable Object[] arguments)`. `Myna · dev.elide.myna.truffle.NativeCell#checkArity(java.lang.Object[])` `@Nullable · org.jspecify.annotations.Nullable` `arguments · @NullMarked on package dev.elide.myna.truffle` Parameters: `arguments` `@Nullable Object[]` (non-null, implied by @NullMarked on package dev.elide.myna.truffle). Cite: `dev/elide/myna/truffle/NativeCell.html#checkArity(java.lang.Object[])`

### function()
<a id="function()"></a>`public final NativeFunction function()`. `Myna · dev.elide.myna.truffle.NativeCell#function()` `Returns · @NullMarked on package dev.elide.myna.truffle` Wraps this cell as an interop-executable object with its own call target. Cite: `dev/elide/myna/truffle/NativeCell.html#function()`
Returns `NativeFunction` (non-null, implied by @NullMarked on package dev.elide.myna.truffle).

## Inherited members

- From class `Node`: `accept`, `adoptChildren`, `atomic`, `atomic`, `copy`, `deepCopy`, `getChildren`, `getCost`, `getDebugProperties`, `getDescription`, `getEncapsulatingSourceSection`, `getLock`, `getParent`, `getRootNode`, `getSourceSection`, `insert`, `insert`, `isAdoptable`, `isSafelyReplaceableBy`, `notifyInserted`, `onReplace`, `replace`, `replace`, `reportPolymorphicSpecialize`, `reportReplace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
