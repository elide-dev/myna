---
title: "Persisted.Member"
description: "One member of a node or element, in wire order."
kind: "record"
id: "dev.elide.myna.model.Persisted$Member"
module: "Myna"
---

# ▤ Persisted.Member

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Persisted`](Persisted.md).

```java
public record Persisted.Member(
        String name,
        Persisted.MemberKind kind,
        Seam.@Nullable Scalar scalar,
        Seam.@Nullable GroupRef group,
        @Nullable String target,
        boolean optional,
        @Nullable Long max)
```

Inheritance: `Object` > `Record` > `Member`

One member of a node or element, in wire order. `scalar` is the field or list scalar; `target` names the `node=` target (a node, a kind or `any`), the element of `element=` or the union of `union=`; `max` bounds a count or byte length.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `kind` [`Persisted.MemberKind`](Persisted.MemberKind.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `scalar` [`Seam`](Seam.md)`.@Nullable `[`Scalar`](Seam.Scalar.md) (nullable): No description.
- `group` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.
- `target` `@Nullable String` (nullable): No description.
- `optional` `boolean`: No description.
- `max` `@Nullable Long` (nullable): No description.

## Constructors

### Member(String, Persisted.MemberKind, …)
<a id="&lt;init&gt;(java.lang.String,dev.elide.myna.model.Persisted.MemberKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)"></a>`public Member( String name, Persisted.MemberKind kind, Seam.@Nullable Scalar scalar, Seam.@Nullable GroupRef group, @Nullable String target, boolean optional, @Nullable Long max)`. Declared by the compiler. `Myna · dev.elide.myna.model.Persisted$Member#<init>(java.lang.String,dev.elide.myna.model.Persisted.MemberKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `kind · @NullMarked on package dev.elide.myna.model` Creates a new Member instance. Cite: `dev/elide/myna/model/Persisted.Member.html#<init>(java.lang.String,dev.elide.myna.model.Persisted.MemberKind,dev.elide.myna.model.Seam.Scalar,dev.elide.myna.model.Seam.GroupRef,java.lang.String,boolean,java.lang.Long)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`kind` `Persisted.MemberKind` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### requireScalar()
<a id="requireScalar()"></a>`public Seam.Scalar requireScalar()`. `Myna · dev.elide.myna.model.Persisted$Member#requireScalar()` `Returns · @NullMarked on package dev.elide.myna.model` The declared scalar for a field or scalar list. Cite: `dev/elide/myna/model/Persisted.Member.html#requireScalar()`
Returns `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### requireTarget()
<a id="requireTarget()"></a>`public String requireTarget()`. `Myna · dev.elide.myna.model.Persisted$Member#requireTarget()` `Returns · @NullMarked on package dev.elide.myna.model` The referenced declaration for a reference or inline element list. Cite: `dev/elide/myna/model/Persisted.Member.html#requireTarget()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Persisted$Member#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Persisted.Member.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Persisted.Member.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Persisted$Member#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Persisted.Member.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Persisted$Member#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Member.html#name()`

### kind()
<a id="kind()"></a>`public Persisted.MemberKind kind()`. `Myna · dev.elide.myna.model.Persisted$Member#kind()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Persisted.MemberKind` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Persisted.Member.html#kind()`

### scalar()
<a id="scalar()"></a>`public Seam.@Nullable Scalar scalar()`. `Myna · dev.elide.myna.model.Persisted$Member#scalar()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Member.html#scalar()`

### group()
<a id="group()"></a>`public Seam.@Nullable GroupRef group()`. `Myna · dev.elide.myna.model.Persisted$Member#group()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Member.html#group()`

### target()
<a id="target()"></a>`public @Nullable String target()`. `Myna · dev.elide.myna.model.Persisted$Member#target()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Member.html#target()`

### optional()
<a id="optional()"></a>`public boolean optional()`. Cite: `dev/elide/myna/model/Persisted.Member.html#optional()`

### max()
<a id="max()"></a>`public @Nullable Long max()`. `Myna · dev.elide.myna.model.Persisted$Member#max()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Persisted.Member.html#max()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
