---
title: "JniAbi.Method"
kind: "record"
id: "dev.elide.myna.backend.JniAbi$Method"
module: "Myna"
---

# ▤ JniAbi.Method

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`JniAbi`](JniAbi.md).

```java
public record JniAbi.Method(
        Seam.Function implementation,
        String name,
        String symbol,
        JniAbi.Carrier returns,
        List<JniAbi.Argument> arguments,
        List<Seam.BufferBorrow> borrows)
```

Inheritance: `Object` > `Record` > `Method`

**Record components**

- `implementation` [`Seam.Function`](../model/Seam.Function.md) (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `returns` [`JniAbi.Carrier`](JniAbi.Carrier.md) (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `arguments` `List<`[`JniAbi.Argument`](JniAbi.Argument.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `borrows` `List<`[`Seam.BufferBorrow`](../model/Seam.BufferBorrow.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.

## Constructors

### Method(Seam.Function, String, …)
<a id="&lt;init&gt;(dev.elide.myna.model.Seam.Function,java.lang.String,java.lang.String,dev.elide.myna.backend.JniAbi.Carrier,java.util.List,java.util.List)"></a>`public Method( Seam.Function implementation, String name, String symbol, JniAbi.Carrier returns, List<JniAbi.Argument> arguments, List<Seam.BufferBorrow> borrows)`. `Myna · dev.elide.myna.backend.JniAbi$Method#<init>(dev.elide.myna.model.Seam.Function,java.lang.String,java.lang.String,dev.elide.myna.backend.JniAbi.Carrier,java.util.List,java.util.List)` `implementation · @NullMarked on package dev.elide.myna.backend` `name · @NullMarked on package dev.elide.myna.backend` `symbol · @NullMarked on package dev.elide.myna.backend` `returns · @NullMarked on package dev.elide.myna.backend` `arguments · @NullMarked on package dev.elide.myna.backend` `borrows · @NullMarked on package dev.elide.myna.backend` Creates a new Method instance. Cite: `dev/elide/myna/backend/JniAbi.Method.html#<init>(dev.elide.myna.model.Seam.Function,java.lang.String,java.lang.String,dev.elide.myna.backend.JniAbi.Carrier,java.util.List,java.util.List)`
Parameters: `implementation` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`returns` `JniAbi.Carrier` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`arguments` `List<JniAbi.Argument>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Methods

### buffer(Seam.Parameter)
<a id="buffer(dev.elide.myna.model.Seam.Parameter)"></a>`public boolean buffer(Seam.Parameter p)`. `Myna · dev.elide.myna.backend.JniAbi$Method#buffer(dev.elide.myna.model.Seam.Parameter)` `p · @NullMarked on package dev.elide.myna.backend` Whether `p` is the buffer of one of this method's borrows. Cite: `dev/elide/myna/backend/JniAbi.Method.html#buffer(dev.elide.myna.model.Seam.Parameter)`
Parameters: `p` `Seam.Parameter` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### length(Seam.Parameter)
<a id="length(dev.elide.myna.model.Seam.Parameter)"></a>`public boolean length(Seam.Parameter p)`. `Myna · dev.elide.myna.backend.JniAbi$Method#length(dev.elide.myna.model.Seam.Parameter)` `p · @NullMarked on package dev.elide.myna.backend` Whether `p` is the length of one of this method's borrows. Cite: `dev/elide/myna/backend/JniAbi.Method.html#length(dev.elide.myna.model.Seam.Parameter)`
Parameters: `p` `Seam.Parameter` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### descriptor()
<a id="descriptor()"></a>`public String descriptor()`. `Myna · dev.elide.myna.backend.JniAbi$Method#descriptor()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#descriptor()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.backend.JniAbi$Method#toString()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/backend/JniAbi.Method.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/backend/JniAbi.Method.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.backend.JniAbi$Method#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/backend/JniAbi.Method.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### implementation()
<a id="implementation()"></a>`public Seam.Function implementation()`. `Myna · dev.elide.myna.backend.JniAbi$Method#implementation()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#implementation()`

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.backend.JniAbi$Method#name()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#name()`

### symbol()
<a id="symbol()"></a>`public String symbol()`. `Myna · dev.elide.myna.backend.JniAbi$Method#symbol()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#symbol()`

### returns()
<a id="returns()"></a>`public JniAbi.Carrier returns()`. `Myna · dev.elide.myna.backend.JniAbi$Method#returns()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `JniAbi.Carrier` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#returns()`

### arguments()
<a id="arguments()"></a>`public List<JniAbi.Argument> arguments()`. `Myna · dev.elide.myna.backend.JniAbi$Method#arguments()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `List<JniAbi.Argument>` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#arguments()`

### borrows()
<a id="borrows()"></a>`public List<Seam.BufferBorrow> borrows()`. `Myna · dev.elide.myna.backend.JniAbi$Method#borrows()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Method.html#borrows()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
