---
title: "Seam.TargetAbi"
description: "The target properties a seam's layouts and platform-neutral outputs depend on."
kind: "record"
id: "dev.elide.myna.model.Seam$TargetAbi"
module: "Myna"
---

# ▤ Seam.TargetAbi

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.TargetAbi(String dataModel, String byteOrder, boolean charUnsigned)
```

Inheritance: `Object` > `Record` > `TargetAbi`

The target properties a seam's layouts and platform-neutral outputs depend on. Struct sizes, alignments and offsets, scalar widths and Java carriers follow from these alone; the triple itself only selects target-specific LLVM contracts (sub-word argument extension, by-value lowering), which are not part of the fingerprint. `charUnsigned` is part of the ABI class because the C `char` signedness is target-dependent (signed on x86-64 and Apple arm64, unsigned on AAPCS64 Linux) and the Truffle cells' `char` coercion and result conversion must observe it; the property is serialized into the canonical descriptor so equal classes produce equal fingerprints and byte-identical platform-neutral outputs.

**Record components**

- `dataModel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `byteOrder` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `charUnsigned` `boolean`: No description.

## Constructors

### TargetAbi(String, String)
<a id="&lt;init&gt;(java.lang.String,java.lang.String)"></a>`public TargetAbi(String dataModel, String byteOrder)`. `Myna · dev.elide.myna.model.Seam$TargetAbi#<init>(java.lang.String,java.lang.String)` `dataModel · @NullMarked on package dev.elide.myna.model` `byteOrder · @NullMarked on package dev.elide.myna.model` Parameters: `dataModel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TargetAbi.html#<init>(java.lang.String,java.lang.String)`
`byteOrder` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### TargetAbi(String, String, boolean)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,boolean)"></a>`public TargetAbi(String dataModel, String byteOrder, boolean charUnsigned)`. Declared by the compiler. `Myna · dev.elide.myna.model.Seam$TargetAbi#<init>(java.lang.String,java.lang.String,boolean)` `dataModel · @NullMarked on package dev.elide.myna.model` `byteOrder · @NullMarked on package dev.elide.myna.model` Creates a new TargetAbi instance. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#<init>(java.lang.String,java.lang.String,boolean)`
Parameters: `dataModel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`byteOrder` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### pointerBytes()
<a id="pointerBytes()"></a>`public int pointerBytes()`. The size of a pointer, a function pointer, `usize` and `isize`, in bytes. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#pointerBytes()`

### bytes(Seam.Type)
<a id="bytes(dev.elide.myna.model.Seam.Type)"></a>`public int bytes(Seam.Type type)`. `Myna · dev.elide.myna.model.Seam$TargetAbi#bytes(dev.elide.myna.model.Seam.Type)` `type · @NullMarked on package dev.elide.myna.model` The size of a value of `type` on this target, in bytes. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#bytes(dev.elide.myna.model.Seam.Type)`
Parameters: `type` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustOnly()
<a id="rustOnly()"></a>`public boolean rustOnly()`. Whether the Java, Native Image, LLVM and C header backends support this class. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#rustOnly()`
They model 64-bit targets only; a 32-bit target takes `generate --rust-only`.

### toString()
<a id="toString()"></a>`public String toString()`. `Myna · dev.elide.myna.model.Seam$TargetAbi#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TargetAbi.html#toString()`
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$TargetAbi#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### dataModel()
<a id="dataModel()"></a>`public String dataModel()`. `Myna · dev.elide.myna.model.Seam$TargetAbi#dataModel()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TargetAbi.html#dataModel()`

### byteOrder()
<a id="byteOrder()"></a>`public String byteOrder()`. `Myna · dev.elide.myna.model.Seam$TargetAbi#byteOrder()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.TargetAbi.html#byteOrder()`

### charUnsigned()
<a id="charUnsigned()"></a>`public boolean charUnsigned()`. Cite: `dev/elide/myna/model/Seam.TargetAbi.html#charUnsigned()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
