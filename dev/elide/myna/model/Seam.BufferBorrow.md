---
title: "Seam.BufferBorrow"
description: "A byte-buffer borrow."
kind: "record"
id: "dev.elide.myna.model.Seam$BufferBorrow"
module: "Myna"
---

# ▤ Seam.BufferBorrow

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.BufferBorrow(
        String function,
        String parameter,
        String length,
        @Nullable String resource,
        @Nullable String count,
        boolean elementsNullable)
```

Inheritance: `Object` > `Record` > `BufferBorrow`

A byte-buffer borrow. A function may declare several, each with a buffer and a length parameter of its own.

**Record components**

- `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `length` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `resource` `@Nullable String` (nullable): null for `lifetime=call`, a borrow valid only for the dynamic extent of one call; otherwise the resource whose create the function is, for `
    lifetime=resource:NAME`: the create keeps the buffer until that resource is destroyed
- `count` `@Nullable String` (nullable): No description.
- `elementsNullable` `boolean`: No description.

## Constructors

### BufferBorrow(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.lang.String,java.lang.String)"></a>`public BufferBorrow( String function, String parameter, String length, @Nullable String resource)`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.model` `parameter · @NullMarked on package dev.elide.myna.model` `length · @NullMarked on package dev.elide.myna.model` Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String)`
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`length` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### BufferBorrow(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)"></a>`public BufferBorrow( String function, String parameter, String length, @Nullable String resource, @Nullable String count, boolean elementsNullable)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$BufferBorrow#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.model` `parameter · @NullMarked on package dev.elide.myna.model` `length · @NullMarked on package dev.elide.myna.model` Creates a new BufferBorrow instance. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameter` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`length` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resource` `@Nullable String` (nullable): null for `lifetime=call`, a borrow valid only for the dynamic extent of one call; otherwise the resource whose create the function is, for ` lifetime=resource:NAME`: the create keeps the buffer until that resource is destroyed.

## Methods

### batch(String, String, …)
<a id="batch(java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)"></a>`public static Seam.BufferBorrow batch( String function, String sources, String lengths, String count, boolean elementsNullable)`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#batch(java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)` `function · @NullMarked on package dev.elide.myna.model` `sources · @NullMarked on package dev.elide.myna.model` `lengths · @NullMarked on package dev.elide.myna.model` `count · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` A batch of buffers: `parameter` is a `ptr<ptr<u8>>` array of buffers, ` length` an integer array of their byte lengths, and `count` the scalar number of elements of both. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#batch(java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`sources` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`lengths` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`count` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `Seam.BufferBorrow` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### batch()
<a id="batch()"></a>`public boolean batch()`. Whether the borrow is a batch: an array of buffers with a parallel array of lengths. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#batch()`

### held()
<a id="held()"></a>`public boolean held()`. Whether the borrow outlives the call, held by the resource the function creates. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#held()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### function()
<a id="function()"></a>`public String function()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#function()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#function()`

### parameter()
<a id="parameter()"></a>`public String parameter()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#parameter()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#parameter()`

### length()
<a id="length()"></a>`public String length()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#length()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#length()`

### resource()
<a id="resource()"></a>`public @Nullable String resource()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#resource()` `@Nullable · org.jspecify.annotations.Nullable` null for `lifetime=call`, a borrow valid only for the dynamic extent of one call; otherwise the resource whose create the function is, for ` lifetime=resource:NAME`: the create keeps the buffer until that resource is destroyed. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#resource()`
Returns `@Nullable String` (nullable): null for `lifetime=call`, a borrow valid only for the dynamic extent of one call; otherwise the resource whose create the function is, for ` lifetime=resource:NAME`: the create keeps the buffer until that resource is destroyed.

### count()
<a id="count()"></a>`public @Nullable String count()`. `Myna · dev.elide.myna.model.Seam$BufferBorrow#count()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#count()`

### elementsNullable()
<a id="elementsNullable()"></a>`public boolean elementsNullable()`. Cite: `dev/elide/myna/model/Seam.BufferBorrow.html#elementsNullable()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
