---
title: "JniAbi.Carrier"
kind: "record"
id: "dev.elide.myna.backend.JniAbi$Carrier"
module: "Myna"
---

# ▤ JniAbi.Carrier

[Myna](../../../../index.md) › [dev.elide.myna.backend](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.backend`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`JniAbi`](JniAbi.md).

```java
public record JniAbi.Carrier(String java, String c, String llvm, String descriptor)
```

Inheritance: `Object` > `Record` > `Carrier`

**Record components**

- `java` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `c` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `llvm` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.
- `descriptor` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): No description.

## Constructors

### Carrier(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,java.lang.String,java.lang.String)"></a>`public Carrier(String java, String c, String llvm, String descriptor)`. Declared by the compiler. `Myna · dev.elide.myna.backend.JniAbi$Carrier#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String)` `java · @NullMarked on package dev.elide.myna.backend` `c · @NullMarked on package dev.elide.myna.backend` `llvm · @NullMarked on package dev.elide.myna.backend` `descriptor · @NullMarked on package dev.elide.myna.backend` Creates a new Carrier instance. Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#<init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String)`
Parameters: `java` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`c` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`llvm` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).
`descriptor` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

## Methods

### llvmArgument(String)
<a id="llvmArgument(java.lang.String)"></a>`public String llvmArgument(String target)`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#llvmArgument(java.lang.String)` `target · @NullMarked on package dev.elide.myna.backend` `Returns · @NullMarked on package dev.elide.myna.backend` Parameters: `target` `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#llvmArgument(java.lang.String)`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend).

### rust()
<a id="rust()"></a>`public String rust()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#rust()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#rust()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#toString()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### java()
<a id="java()"></a>`public String java()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#java()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#java()`

### c()
<a id="c()"></a>`public String c()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#c()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#c()`

### llvm()
<a id="llvm()"></a>`public String llvm()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#llvm()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#llvm()`

### descriptor()
<a id="descriptor()"></a>`public String descriptor()`. `Myna · dev.elide.myna.backend.JniAbi$Carrier#descriptor()` `Returns · @NullMarked on package dev.elide.myna.backend` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.backend). Cite: `dev/elide/myna/backend/JniAbi.Carrier.html#descriptor()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
