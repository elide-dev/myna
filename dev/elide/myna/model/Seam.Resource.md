---
title: "Seam.Resource"
description: "Explicit lifecycle contract for a unique native allocation."
kind: "record"
id: "dev.elide.myna.model.Seam$Resource"
module: "Myna"
---

# ▤ Seam.Resource

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Resource(
        String name,
        List<String> creates,
        String destroy,
        boolean shared,
        @Nullable String handle,
        List<Long> success,
        @Nullable String reuse,
        Map<String, String> createHandles)
```

Inheritance: `Object` > `Record` > `Resource`

Explicit lifecycle contract for a unique native allocation.

Without a `handle`, the create function returns the resource pointer and null means failure. With one, the create function reports through its result and writes the resource where the handle says: `PARAMETER.FIELD` names a pointer field of the struct that parameter points to, and a bare `PARAMETER` says the struct it points to is the resource itself, initialized in place. `success` lists the results that mean the resource exists. Only Truffle cells project the handle forms; the other ownership APIs leave those functions to their raw bindings.

A resource may have several constructors (`create=a,b`), each validated and projected as a single create is. The ownership APIs name each wrapper after its import, except for a resource with exactly one constructor, whose wrapper keeps the name `create`.

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `creates` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `destroy` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `shared` `boolean`: No description.
- `handle` `@Nullable String` (nullable): No description.
- `success` `List<Long>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `reuse` `@Nullable String` (nullable): No description.
- `createHandles` `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Resource(String, List, …)
<a id="&lt;init&gt;(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String)"></a>`public Resource( String name, List<String> creates, String destroy, boolean shared, @Nullable String handle, List<Long> success, @Nullable String reuse)`. `Myna · dev.elide.myna.model.Seam$Resource#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `creates · @NullMarked on package dev.elide.myna.model` `destroy · @NullMarked on package dev.elide.myna.model` `success · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String)`
`creates` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`destroy` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`success` `List<Long>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Resource(String, List, …)
<a id="&lt;init&gt;(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List)"></a>`public Resource( String name, List<String> creates, String destroy, boolean shared, @Nullable String handle, List<Long> success)`. `Myna · dev.elide.myna.model.Seam$Resource#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `creates · @NullMarked on package dev.elide.myna.model` `destroy · @NullMarked on package dev.elide.myna.model` `success · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List)`
`creates` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`destroy` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`success` `List<Long>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Resource(String, List, …)
<a id="&lt;init&gt;(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String,java.util.Map)"></a>`public Resource( String name, List<String> creates, String destroy, boolean shared, @Nullable String handle, List<Long> success, @Nullable String reuse, Map<String, String> createHandles)`. `Myna · dev.elide.myna.model.Seam$Resource#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String,java.util.Map)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `creates · @NullMarked on package dev.elide.myna.model` `destroy · @NullMarked on package dev.elide.myna.model` `success · @NullMarked on package dev.elide.myna.model` `createHandles · @NullMarked on package dev.elide.myna.model` Creates a new Resource instance. Cite: `dev/elide/myna/model/Seam.Resource.html#<init>(java.lang.String,java.util.List,java.lang.String,boolean,java.lang.String,java.util.List,java.lang.String,java.util.Map)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`creates` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`destroy` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`success` `List<Long>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`createHandles` `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### createdBy(String)
<a id="createdBy(java.lang.String)"></a>`public boolean createdBy(String function)`. `Myna · dev.elide.myna.model.Seam$Resource#createdBy(java.lang.String)` `function · @NullMarked on package dev.elide.myna.model` Whether `function` is one of this resource's constructors. Cite: `dev/elide/myna/model/Seam.Resource.html#createdBy(java.lang.String)`
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### wrapperName(String)
<a id="wrapperName(java.lang.String)"></a>`public String wrapperName(String create)`. `Myna · dev.elide.myna.model.Seam$Resource#wrapperName(java.lang.String)` `create · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The name of the ownership wrapper of constructor `create`: `create` for a resource's only constructor, and the import's own name when there are several. Cite: `dev/elide/myna/model/Seam.Resource.html#wrapperName(java.lang.String)`
Parameters: `create` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustFailureType()
<a id="rustFailureType()"></a>`public String rustFailureType()`. `Myna · dev.elide.myna.model.Seam$Resource#rustFailureType()` `Returns · @NullMarked on package dev.elide.myna.model` The Rust type of a failed constructor's status, with `rust_implementation=const` and a handle written through an out-pointer: the resource's name, then `Failure`. Cite: `dev/elide/myna/model/Seam.Resource.html#rustFailureType()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### handleParameter(String)
<a id="handleParameter(java.lang.String)"></a>`public @Nullable String handleParameter(String function)`. `Myna · dev.elide.myna.model.Seam$Resource#handleParameter(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `function · @NullMarked on package dev.elide.myna.model` A constructor may name its own output. Cite: `dev/elide/myna/model/Seam.Resource.html#handleParameter(java.lang.String)`
Reuse keeps the resource default.
Parameters: `function` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### handleParameter()
<a id="handleParameter()"></a>`public @Nullable String handleParameter()`. `Myna · dev.elide.myna.model.Seam$Resource#handleParameter()` `@Nullable · org.jspecify.annotations.Nullable` The parameter the create function writes through, or null for a returned pointer. Cite: `dev/elide/myna/model/Seam.Resource.html#handleParameter()`

### handleField()
<a id="handleField()"></a>`public @Nullable String handleField()`. `Myna · dev.elide.myna.model.Seam$Resource#handleField()` `@Nullable · org.jspecify.annotations.Nullable` The field holding the resource pointer, or null when the pointed-to struct is the resource. Cite: `dev/elide/myna/model/Seam.Resource.html#handleField()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Resource#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Resource.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Resource.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Resource#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Resource.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Resource#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#name()`

### creates()
<a id="creates()"></a>`public List<String> creates()`. `Myna · dev.elide.myna.model.Seam$Resource#creates()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#creates()`

### destroy()
<a id="destroy()"></a>`public String destroy()`. `Myna · dev.elide.myna.model.Seam$Resource#destroy()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#destroy()`

### shared()
<a id="shared()"></a>`public boolean shared()`. Cite: `dev/elide/myna/model/Seam.Resource.html#shared()`

### handle()
<a id="handle()"></a>`public @Nullable String handle()`. `Myna · dev.elide.myna.model.Seam$Resource#handle()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Resource.html#handle()`

### success()
<a id="success()"></a>`public List<Long> success()`. `Myna · dev.elide.myna.model.Seam$Resource#success()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Long>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#success()`

### reuse()
<a id="reuse()"></a>`public @Nullable String reuse()`. `Myna · dev.elide.myna.model.Seam$Resource#reuse()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Resource.html#reuse()`

### createHandles()
<a id="createHandles()"></a>`public Map<String, String> createHandles()`. `Myna · dev.elide.myna.model.Seam$Resource#createHandles()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Resource.html#createHandles()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
