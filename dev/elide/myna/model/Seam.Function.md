---
title: "Seam.Function"
kind: "record"
id: "dev.elide.myna.model.Seam$Function"
module: "Myna"
---

# ▤ Seam.Function

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Function(
        String name,
        String symbol,
        Seam.Direction direction,
        Seam.Type returns,
        List<Seam.Parameter> parameters,
        Seam.ErrorConvention error,
        @Nullable String sentinel,
        @Nullable String javaTarget,
        @Nullable String include,
        @Nullable String callback,
        Seam.Isolation isolation,
        SortedMap<String, Seam.Fact> facts,
        Seam.@Nullable GroupRef returnsGroup,
        @Nullable String variadicAfter,
        @Nullable String capture)
```

Inheritance: `Object` > `Record` > `Function`

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `direction` [`Seam.Direction`](Seam.Direction.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `returns` [`Seam.Type`](Seam.Type.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `parameters` `List<`[`Seam.Parameter`](Seam.Parameter.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `error` [`Seam.ErrorConvention`](Seam.ErrorConvention.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `sentinel` `@Nullable String` (nullable): No description.
- `javaTarget` `@Nullable String` (nullable): No description.
- `include` `@Nullable String` (nullable): No description.
- `callback` `@Nullable String` (nullable): No description.
- `isolation` [`Seam.Isolation`](Seam.Isolation.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `facts` `SortedMap<String, `[`Seam.Fact`](Seam.Fact.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `returnsGroup` [`Seam`](Seam.md)`.@Nullable `[`GroupRef`](Seam.GroupRef.md) (nullable): No description.
- `variadicAfter` `@Nullable String` (nullable): No description.
- `capture` `@Nullable String` (nullable): No description.

## Constructors

### Function(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)"></a>`public Function( String name, String symbol, Seam.Direction direction, Seam.Type returns, List<Seam.Parameter> parameters, Seam.ErrorConvention error, @Nullable String sentinel, @Nullable String javaTarget, @Nullable String include, @Nullable String callback, Seam.Isolation isolation, SortedMap<String, Seam.Fact> facts, Seam.@Nullable GroupRef returnsGroup, @Nullable String variadicAfter)`. `Myna · dev.elide.myna.model.Seam$Function#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `symbol · @NullMarked on package dev.elide.myna.model` `direction · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` `error · @NullMarked on package dev.elide.myna.model` `isolation · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)`
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`direction` `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`error` `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`isolation` `Seam.Isolation` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Function(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)"></a>`public Function( String name, String symbol, Seam.Direction direction, Seam.Type returns, List<Seam.Parameter> parameters, Seam.ErrorConvention error, @Nullable String sentinel, @Nullable String javaTarget, @Nullable String include, @Nullable String callback, boolean isolateThread, SortedMap<String, Seam.Fact> facts, Seam.@Nullable GroupRef returnsGroup, @Nullable String variadicAfter)`. `Myna · dev.elide.myna.model.Seam$Function#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `symbol · @NullMarked on package dev.elide.myna.model` `direction · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` `error · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String)`
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`direction` `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`error` `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Function(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap)"></a>`public Function( String name, String symbol, Seam.Direction direction, Seam.Type returns, List<Seam.Parameter> parameters, Seam.ErrorConvention error, @Nullable String sentinel, @Nullable String javaTarget, @Nullable String include, @Nullable String callback, boolean isolateThread, SortedMap<String, Seam.Fact> facts)`. `Myna · dev.elide.myna.model.Seam$Function#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `symbol · @NullMarked on package dev.elide.myna.model` `direction · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` `error · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap)`
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`direction` `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`error` `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Function(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)"></a>`public Function( String name, String symbol, Seam.Direction direction, Seam.Type returns, List<Seam.Parameter> parameters, Seam.ErrorConvention error, @Nullable String sentinel, @Nullable String javaTarget, @Nullable String include, @Nullable String callback, boolean isolateThread, SortedMap<String, Seam.Fact> facts, Seam.@Nullable GroupRef returnsGroup)`. `Myna · dev.elide.myna.model.Seam$Function#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `symbol · @NullMarked on package dev.elide.myna.model` `direction · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` `error · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,boolean,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef)`
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`direction` `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`error` `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Function(String, String, …)
<a id="&lt;init&gt;(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.lang.String)"></a>`public Function( String name, String symbol, Seam.Direction direction, Seam.Type returns, List<Seam.Parameter> parameters, Seam.ErrorConvention error, @Nullable String sentinel, @Nullable String javaTarget, @Nullable String include, @Nullable String callback, Seam.Isolation isolation, SortedMap<String, Seam.Fact> facts, Seam.@Nullable GroupRef returnsGroup, @Nullable String variadicAfter, @Nullable String capture)`. `Myna · dev.elide.myna.model.Seam$Function#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `symbol · @NullMarked on package dev.elide.myna.model` `direction · @NullMarked on package dev.elide.myna.model` `returns · @NullMarked on package dev.elide.myna.model` `parameters · @NullMarked on package dev.elide.myna.model` `error · @NullMarked on package dev.elide.myna.model` `isolation · @NullMarked on package dev.elide.myna.model` `facts · @NullMarked on package dev.elide.myna.model` Creates a new Function instance. Cite: `dev/elide/myna/model/Seam.Function.html#<init>(java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Direction,dev.elide.myna.model.Seam.Type,java.util.List,dev.elide.myna.model.Seam.ErrorConvention,java.lang.String,java.lang.String,java.lang.String,java.lang.String,dev.elide.myna.model.Seam.Isolation,java.util.SortedMap,dev.elide.myna.model.Seam.GroupRef,java.lang.String,java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`symbol` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`direction` `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`returns` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`parameters` `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`error` `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`isolation` `Seam.Isolation` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`facts` `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### isolateThread()
<a id="isolateThread()"></a>`public boolean isolateThread()`. Cite: `dev/elide/myna/model/Seam.Function.html#isolateThread()`

### attaches()
<a id="attaches()"></a>`public boolean attaches()`. Cite: `dev/elide/myna/model/Seam.Function.html#attaches()`

### fixedParameters()
<a id="fixedParameters()"></a>`public List<Seam.Parameter> fixedParameters()`. `Myna · dev.elide.myna.model.Seam$Function#fixedParameters()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#fixedParameters()`

### abiParameters()
<a id="abiParameters()"></a>`public List<Seam.Parameter> abiParameters()`. `Myna · dev.elide.myna.model.Seam$Function#abiParameters()` `Returns · @NullMarked on package dev.elide.myna.model` Only an explicit thread argument appears in the public ABI. Cite: `dev/elide/myna/model/Seam.Function.html#abiParameters()`
Returns `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Function#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Function.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Function.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Function#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Function.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Function#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#name()`

### symbol()
<a id="symbol()"></a>`public String symbol()`. `Myna · dev.elide.myna.model.Seam$Function#symbol()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#symbol()`

### direction()
<a id="direction()"></a>`public Seam.Direction direction()`. `Myna · dev.elide.myna.model.Seam$Function#direction()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Direction` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#direction()`

### returns()
<a id="returns()"></a>`public Seam.Type returns()`. `Myna · dev.elide.myna.model.Seam$Function#returns()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#returns()`

### parameters()
<a id="parameters()"></a>`public List<Seam.Parameter> parameters()`. `Myna · dev.elide.myna.model.Seam$Function#parameters()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Parameter>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#parameters()`

### error()
<a id="error()"></a>`public Seam.ErrorConvention error()`. `Myna · dev.elide.myna.model.Seam$Function#error()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.ErrorConvention` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#error()`

### sentinel()
<a id="sentinel()"></a>`public @Nullable String sentinel()`. `Myna · dev.elide.myna.model.Seam$Function#sentinel()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#sentinel()`

### javaTarget()
<a id="javaTarget()"></a>`public @Nullable String javaTarget()`. `Myna · dev.elide.myna.model.Seam$Function#javaTarget()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#javaTarget()`

### include()
<a id="include()"></a>`public @Nullable String include()`. `Myna · dev.elide.myna.model.Seam$Function#include()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#include()`

### callback()
<a id="callback()"></a>`public @Nullable String callback()`. `Myna · dev.elide.myna.model.Seam$Function#callback()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#callback()`

### isolation()
<a id="isolation()"></a>`public Seam.Isolation isolation()`. `Myna · dev.elide.myna.model.Seam$Function#isolation()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.Isolation` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#isolation()`

### facts()
<a id="facts()"></a>`public SortedMap<String, Seam.Fact> facts()`. `Myna · dev.elide.myna.model.Seam$Function#facts()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `SortedMap<String, Seam.Fact>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Function.html#facts()`

### returnsGroup()
<a id="returnsGroup()"></a>`public Seam.@Nullable GroupRef returnsGroup()`. `Myna · dev.elide.myna.model.Seam$Function#returnsGroup()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#returnsGroup()`

### variadicAfter()
<a id="variadicAfter()"></a>`public @Nullable String variadicAfter()`. `Myna · dev.elide.myna.model.Seam$Function#variadicAfter()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#variadicAfter()`

### capture()
<a id="capture()"></a>`public @Nullable String capture()`. `Myna · dev.elide.myna.model.Seam$Function#capture()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Function.html#capture()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
