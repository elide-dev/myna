---
title: "Seam.Module"
description: "javaPackage/javaClass are null unless the descriptor names them."
kind: "record"
id: "dev.elide.myna.model.Seam$Module"
module: "Myna"
---

# ▤ Seam.Module

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Record in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Seam`](Seam.md).

```java
public record Seam.Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Seam.Struct> structs,
        List<Seam.Signature> callbacks,
        List<Seam.Function> functions,
        List<Seam.Resource> resources,
        List<Seam.BufferBorrow> borrows,
        Seam.@Nullable NativeConfig nativeConfig,
        Seam.@Nullable TruffleConfig truffleConfig,
        List<Seam.Constant> constants,
        List<Seam.EnumGroup> enums,
        List<Seam.FlagSet> flagSets,
        boolean abiDeclared,
        Seam.RustBinding rustBinding,
        Persisted.Declarations persisted,
        Snapshots.Declarations snapshots)
```

Inheritance: `Object` > `Record` > `Module`

`javaPackage`/`javaClass` are null unless the descriptor names them. `
abiDeclared` is true when the module line names `abi=`: only then is `abiVersion` emitted as the `ABI_VERSION` constant (the canonical JSON records the version either way).

**Record components**

- `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `abiVersion` `int`: No description.
- `targetTriple` `@Nullable String` (nullable): No description.
- `javaPackage` `@Nullable String` (nullable): No description.
- `javaClass` `@Nullable String` (nullable): No description.
- `opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `structs` `List<`[`Seam.Struct`](Seam.Struct.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `callbacks` `List<`[`Seam.Signature`](Seam.Signature.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `functions` `List<`[`Seam.Function`](Seam.Function.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `resources` `List<`[`Seam.Resource`](Seam.Resource.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `borrows` `List<`[`Seam.BufferBorrow`](Seam.BufferBorrow.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `nativeConfig` [`Seam`](Seam.md)`.@Nullable `[`NativeConfig`](Seam.NativeConfig.md) (nullable): No description.
- `truffleConfig` [`Seam`](Seam.md)`.@Nullable `[`TruffleConfig`](Seam.TruffleConfig.md) (nullable): No description.
- `constants` `List<`[`Seam.Constant`](Seam.Constant.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `enums` `List<`[`Seam.EnumGroup`](Seam.EnumGroup.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `flagSets` `List<`[`Seam.FlagSet`](Seam.FlagSet.md)`>` (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `abiDeclared` `boolean`: No description.
- `rustBinding` [`Seam.RustBinding`](Seam.RustBinding.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `persisted` [`Persisted.Declarations`](Persisted.Declarations.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.
- `snapshots` [`Snapshots.Declarations`](Snapshots.Declarations.md) (non-null, implied by @NullMarked on package dev.elide.myna.model): No description.

## Constructors

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets, boolean abiDeclared, Seam.RustBinding rustBinding, Persisted.Declarations persisted)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` `rustBinding · @NullMarked on package dev.elide.myna.model` `persisted · @NullMarked on package dev.elide.myna.model` A module without arena snapshots. Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`rustBinding` `Seam.RustBinding` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`persisted` `Persisted.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean,dev.elide.myna.model.Persisted.Declarations)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets, boolean abiDeclared, boolean rustImplementation, Persisted.Declarations persisted)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean,dev.elide.myna.model.Persisted.Declarations)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` `persisted · @NullMarked on package dev.elide.myna.model` A module whose Rust implementer items are the trait's, or none. Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean,dev.elide.myna.model.Persisted.Declarations)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`persisted` `Persisted.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets, boolean abiDeclared, boolean rustImplementation)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` A module without persisted formats. Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,boolean)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets, boolean abiDeclared)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` A module without the opt-in Rust implementer trait (`rust_implementation=trait`). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Function> functions)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List)`
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### Module(String, int, …)
<a id="&lt;init&gt;(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations,dev.elide.myna.model.Snapshots.Declarations)"></a>`public Module( String name, int abiVersion, @Nullable String targetTriple, @Nullable String javaPackage, @Nullable String javaClass, List<String> opaqueTypes, List<Seam.Struct> structs, List<Seam.Signature> callbacks, List<Seam.Function> functions, List<Seam.Resource> resources, List<Seam.BufferBorrow> borrows, Seam.@Nullable NativeConfig nativeConfig, Seam.@Nullable TruffleConfig truffleConfig, List<Seam.Constant> constants, List<Seam.EnumGroup> enums, List<Seam.FlagSet> flagSets, boolean abiDeclared, Seam.RustBinding rustBinding, Persisted.Declarations persisted, Snapshots.Declarations snapshots)`. `Myna · dev.elide.myna.model.Seam$Module#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations,dev.elide.myna.model.Snapshots.Declarations)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` `opaqueTypes · @NullMarked on package dev.elide.myna.model` `structs · @NullMarked on package dev.elide.myna.model` `callbacks · @NullMarked on package dev.elide.myna.model` `functions · @NullMarked on package dev.elide.myna.model` `resources · @NullMarked on package dev.elide.myna.model` `borrows · @NullMarked on package dev.elide.myna.model` `constants · @NullMarked on package dev.elide.myna.model` `enums · @NullMarked on package dev.elide.myna.model` `flagSets · @NullMarked on package dev.elide.myna.model` `rustBinding · @NullMarked on package dev.elide.myna.model` `persisted · @NullMarked on package dev.elide.myna.model` `snapshots · @NullMarked on package dev.elide.myna.model` Creates a new Module instance. Cite: `dev/elide/myna/model/Seam.Module.html#<init>(java.lang.String,int,java.lang.String,java.lang.String,java.lang.String,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,java.util.List,dev.elide.myna.model.Seam.NativeConfig,dev.elide.myna.model.Seam.TruffleConfig,java.util.List,java.util.List,java.util.List,boolean,dev.elide.myna.model.Seam.RustBinding,dev.elide.myna.model.Persisted.Declarations,dev.elide.myna.model.Snapshots.Declarations)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`opaqueTypes` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`structs` `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`callbacks` `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`functions` `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`resources` `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`borrows` `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`constants` `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`enums` `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`flagSets` `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`rustBinding` `Seam.RustBinding` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`persisted` `Persisted.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`snapshots` `Snapshots.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### withTarget(String)
<a id="withTarget(java.lang.String)"></a>`public Seam.Module withTarget(String target)`. `Myna · dev.elide.myna.model.Seam$Module#withTarget(java.lang.String)` `target · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `target` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#withTarget(java.lang.String)`
Returns `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustImplementation()
<a id="rustImplementation()"></a>`public boolean rustImplementation()`. Whether the module generates Rust implementer items, in either binding. Cite: `dev/elide/myna/model/Seam.Module.html#rustImplementation()`

### rustImplementationTrait()
<a id="rustImplementationTrait()"></a>`public String rustImplementationTrait()`. `Myna · dev.elide.myna.model.Seam$Module#rustImplementationTrait()` `Returns · @NullMarked on package dev.elide.myna.model` The Rust trait an implementation of this module's imports implements, with ` rust_implementation`: the module name in upper camel case, then `Implementation`. Cite: `dev/elide/myna/model/Seam.Module.html#rustImplementationTrait()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustBindingType()
<a id="rustBindingType()"></a>`public String rustBindingType()`. `Myna · dev.elide.myna.model.Seam$Module#rustBindingType()` `Returns · @NullMarked on package dev.elide.myna.model` The Rust type that binds an implementation of this module's imports at compile time, with `rust_implementation=const`: the module name in upper camel case, then `Binding`. Cite: `dev/elide/myna/model/Seam.Module.html#rustBindingType()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustEntriesType()
<a id="rustEntriesType()"></a>`public String rustEntriesType()`. `Myna · dev.elide.myna.model.Seam$Module#rustEntriesType()` `Returns · @NullMarked on package dev.elide.myna.model` The Rust table of a binding's entry points: the module name, then `Entries`. Cite: `dev/elide/myna/model/Seam.Module.html#rustEntriesType()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### formatsOnly()
<a id="formatsOnly()"></a>`public boolean formatsOnly()`. Whether the module declares persisted formats and no call boundary: no opaque, struct, callback, function, resource or borrow, and no Truffle cells. Cite: `dev/elide/myna/model/Seam.Module.html#formatsOnly()`
Such a module generates only its records (`seam.rs`, the constants class), `seam.json`, `seam.abi` and the format files, without the C header, LLVM contracts or Native Image and FFM bindings.

### declaresConstants()
<a id="declaresConstants()"></a>`public boolean declaresConstants()`. Whether the module emits named constants: consts, groups, or the declared ABI version. Cite: `dev/elide/myna/model/Seam.Module.html#declaresConstants()`

### enumGroup(String)
<a id="enumGroup(java.lang.String)"></a>`public Seam.@Nullable EnumGroup enumGroup(String name)`. `Myna · dev.elide.myna.model.Seam$Module#enumGroup(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` The declared enum named `name`, or null. Cite: `dev/elide/myna/model/Seam.Module.html#enumGroup(java.lang.String)`
Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### narrowed(Seam.GroupRef, Seam.Type)
<a id="narrowed(dev.elide.myna.model.Seam.GroupRef,dev.elide.myna.model.Seam.Type)"></a>`public Seam.@Nullable EnumGroup narrowed(Seam.@Nullable GroupRef ref, Seam.Type fieldType)`. `Myna · dev.elide.myna.model.Seam$Module#narrowed(dev.elide.myna.model.Seam.GroupRef,dev.elide.myna.model.Seam.Type)` `@Nullable · org.jspecify.annotations.Nullable` `fieldType · @NullMarked on package dev.elide.myna.model` The enum a struct field's `enum=` or `when ... enum=` names when its carrier is narrower than the field's type (a narrowed reference), or null: the field keeps its raw integer type, and readers check that the raw value fits the enum's carrier. Cite: `dev/elide/myna/model/Seam.Module.html#narrowed(dev.elide.myna.model.Seam.GroupRef,dev.elide.myna.model.Seam.Type)`
Parameters: `fieldType` `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fieldTypeGroup(Seam.Field)
<a id="fieldTypeGroup(dev.elide.myna.model.Seam.Field)"></a>`public Seam.@Nullable GroupRef fieldTypeGroup(Seam.Field f)`. `Myna · dev.elide.myna.model.Seam$Module#fieldTypeGroup(dev.elide.myna.model.Seam.Field)` `@Nullable · org.jspecify.annotations.Nullable` `f · @NullMarked on package dev.elide.myna.model` The group a field's own type spells: its reference unless that reference narrows. Cite: `dev/elide/myna/model/Seam.Module.html#fieldTypeGroup(dev.elide.myna.model.Seam.Field)`
Parameters: `f` `Seam.Field` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### intKeys(Seam.EnumGroup)
<a id="intKeys(dev.elide.myna.model.Seam.EnumGroup)"></a>`public boolean intKeys(Seam.EnumGroup e)`. `Myna · dev.elide.myna.model.Seam$Module#intKeys(dev.elide.myna.model.Seam.EnumGroup)` `e · @NullMarked on package dev.elide.myna.model` Whether Java gets `int` switch keys for `e`: its values are `keyable`, and its carrier is 64 bits wide or a struct field references it narrowed, so a `key(long)` reads the field's wide value. Cite: `dev/elide/myna/model/Seam.Module.html#intKeys(dev.elide.myna.model.Seam.EnumGroup)`
Parameters: `e` `Seam.EnumGroup` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### callbacksInDependencyOrder()
<a id="callbacksInDependencyOrder()"></a>`public List<Seam.Signature> callbacksInDependencyOrder()`. `Myna · dev.elide.myna.model.Seam$Module#callbacksInDependencyOrder()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#callbacksInDependencyOrder()`

### javaPackageName()
<a id="javaPackageName()"></a>`public String javaPackageName()`. `Myna · dev.elide.myna.model.Seam$Module#javaPackageName()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#javaPackageName()`

### nativeClass()
<a id="nativeClass()"></a>`public String nativeClass()`. `Myna · dev.elide.myna.model.Seam$Module#nativeClass()` `Returns · @NullMarked on package dev.elide.myna.model` The Native Image class; FFM and Feature classes take it as a prefix when it is named. Cite: `dev/elide/myna/model/Seam.Module.html#nativeClass()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### returnedResources()
<a id="returnedResources()"></a>`public List<Seam.Resource> returnedResources()`. `Myna · dev.elide.myna.model.Seam$Module#returnedResources()` `Returns · @NullMarked on package dev.elide.myna.model` The resources every ownership API wraps: those whose create returns the pointer. Cite: `dev/elide/myna/model/Seam.Module.html#returnedResources()`
The handle forms are projected by Truffle cells only.
Returns `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### outPointer(Seam.Resource)
<a id="outPointer(dev.elide.myna.model.Seam.Resource)"></a>`public boolean outPointer(Seam.Resource r)`. `Myna · dev.elide.myna.model.Seam$Module#outPointer(dev.elide.myna.model.Seam.Resource)` `r · @NullMarked on package dev.elide.myna.model` Whether a resource's constructors report a status and write its pointer through a ` ptr<ptr<R>>` out-parameter (`handle=PARAMETER`), rather than initializing a struct in place: the usual C shape for "status plus handle". Cite: `dev/elide/myna/model/Seam.Module.html#outPointer(dev.elide.myna.model.Seam.Resource)`
Parameters: `r` `Seam.Resource` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### ownedResources()
<a id="ownedResources()"></a>`public List<Seam.Resource> ownedResources()`. `Myna · dev.elide.myna.model.Seam$Module#ownedResources()` `Returns · @NullMarked on package dev.elide.myna.model` The resources the Rust, Native Image and FFM ownership APIs own: those whose constructors return their pointer, and those that write it through an out-parameter. Cite: `dev/elide/myna/model/Seam.Module.html#ownedResources()`
Returns `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### callBorrows()
<a id="callBorrows()"></a>`public List<Seam.BufferBorrow> callBorrows()`. `Myna · dev.elide.myna.model.Seam$Module#callBorrows()` `Returns · @NullMarked on package dev.elide.myna.model` The borrows that call-scoped wrappers project: every borrow of a function none of whose buffers a resource holds. Cite: `dev/elide/myna/model/Seam.Module.html#callBorrows()`
A held buffer outlives the call, which only a Truffle cell's owner can express, so the other backends leave such a function to its raw binding.
Returns `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### ownershipClass()
<a id="ownershipClass()"></a>`public String ownershipClass()`. `Myna · dev.elide.myna.model.Seam$Module#ownershipClass()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#ownershipClass()`

### ffmClass()
<a id="ffmClass()"></a>`public String ffmClass()`. `Myna · dev.elide.myna.model.Seam$Module#ffmClass()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#ffmClass()`

### foreignFeatureClass()
<a id="foreignFeatureClass()"></a>`public String foreignFeatureClass()`. `Myna · dev.elide.myna.model.Seam$Module#foreignFeatureClass()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#foreignFeatureClass()`

### constantsClass()
<a id="constantsClass()"></a>`public String constantsClass()`. `Myna · dev.elide.myna.model.Seam$Module#constantsClass()` `Returns · @NullMarked on package dev.elide.myna.model` The dependency-free class of literal constants, flag predicates and name functions. Cite: `dev/elide/myna/model/Seam.Module.html#constantsClass()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### directivesClass()
<a id="directivesClass()"></a>`public String directivesClass()`. `Myna · dev.elide.myna.model.Seam$Module#directivesClass()` `Returns · @NullMarked on package dev.elide.myna.model` The `@CContext` directives class of the Native Image output. Cite: `dev/elide/myna/model/Seam.Module.html#directivesClass()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### truffleClass()
<a id="truffleClass()"></a>`public String truffleClass()`. `Myna · dev.elide.myna.model.Seam$Module#truffleClass()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#truffleClass()`

### toString()
<a id="toString()"></a>`public final String toString()`. `Myna · dev.elide.myna.model.Seam$Module#toString()` `Returns · @NullMarked on package dev.elide.myna.model` Returns a string containing the record class name and its component names and values. Cite: `dev/elide/myna/model/Seam.Module.html#toString()`
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model): Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `dev/elide/myna/model/Seam.Module.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · dev.elide.myna.model.Seam$Module#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `dev/elide/myna/model/Seam.Module.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### name()
<a id="name()"></a>`public String name()`. `Myna · dev.elide.myna.model.Seam$Module#name()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#name()`

### abiVersion()
<a id="abiVersion()"></a>`public int abiVersion()`. Cite: `dev/elide/myna/model/Seam.Module.html#abiVersion()`

### targetTriple()
<a id="targetTriple()"></a>`public @Nullable String targetTriple()`. `Myna · dev.elide.myna.model.Seam$Module#targetTriple()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Module.html#targetTriple()`

### javaPackage()
<a id="javaPackage()"></a>`public @Nullable String javaPackage()`. `Myna · dev.elide.myna.model.Seam$Module#javaPackage()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Module.html#javaPackage()`

### javaClass()
<a id="javaClass()"></a>`public @Nullable String javaClass()`. `Myna · dev.elide.myna.model.Seam$Module#javaClass()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Module.html#javaClass()`

### opaqueTypes()
<a id="opaqueTypes()"></a>`public List<String> opaqueTypes()`. `Myna · dev.elide.myna.model.Seam$Module#opaqueTypes()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#opaqueTypes()`

### structs()
<a id="structs()"></a>`public List<Seam.Struct> structs()`. `Myna · dev.elide.myna.model.Seam$Module#structs()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Struct>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#structs()`

### callbacks()
<a id="callbacks()"></a>`public List<Seam.Signature> callbacks()`. `Myna · dev.elide.myna.model.Seam$Module#callbacks()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Signature>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#callbacks()`

### functions()
<a id="functions()"></a>`public List<Seam.Function> functions()`. `Myna · dev.elide.myna.model.Seam$Module#functions()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Function>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#functions()`

### resources()
<a id="resources()"></a>`public List<Seam.Resource> resources()`. `Myna · dev.elide.myna.model.Seam$Module#resources()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Resource>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#resources()`

### borrows()
<a id="borrows()"></a>`public List<Seam.BufferBorrow> borrows()`. `Myna · dev.elide.myna.model.Seam$Module#borrows()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.BufferBorrow>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#borrows()`

### nativeConfig()
<a id="nativeConfig()"></a>`public Seam.@Nullable NativeConfig nativeConfig()`. `Myna · dev.elide.myna.model.Seam$Module#nativeConfig()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Module.html#nativeConfig()`

### truffleConfig()
<a id="truffleConfig()"></a>`public Seam.@Nullable TruffleConfig truffleConfig()`. `Myna · dev.elide.myna.model.Seam$Module#truffleConfig()` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/Seam.Module.html#truffleConfig()`

### constants()
<a id="constants()"></a>`public List<Seam.Constant> constants()`. `Myna · dev.elide.myna.model.Seam$Module#constants()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.Constant>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#constants()`

### enums()
<a id="enums()"></a>`public List<Seam.EnumGroup> enums()`. `Myna · dev.elide.myna.model.Seam$Module#enums()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.EnumGroup>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#enums()`

### flagSets()
<a id="flagSets()"></a>`public List<Seam.FlagSet> flagSets()`. `Myna · dev.elide.myna.model.Seam$Module#flagSets()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `List<Seam.FlagSet>` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#flagSets()`

### abiDeclared()
<a id="abiDeclared()"></a>`public boolean abiDeclared()`. Cite: `dev/elide/myna/model/Seam.Module.html#abiDeclared()`

### rustBinding()
<a id="rustBinding()"></a>`public Seam.RustBinding rustBinding()`. `Myna · dev.elide.myna.model.Seam$Module#rustBinding()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.RustBinding` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#rustBinding()`

### persisted()
<a id="persisted()"></a>`public Persisted.Declarations persisted()`. `Myna · dev.elide.myna.model.Seam$Module#persisted()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Persisted.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#persisted()`

### snapshots()
<a id="snapshots()"></a>`public Snapshots.Declarations snapshots()`. `Myna · dev.elide.myna.model.Seam$Module#snapshots()` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Snapshots.Declarations` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.Module.html#snapshots()`

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
