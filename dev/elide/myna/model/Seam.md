---
title: "Seam"
description: "Language-neutral, immutable ABI model."
kind: "class"
id: "dev.elide.myna.model.Seam"
module: "Myna"
---

# ◆ Seam

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Seam
```

Inheritance: `Object` > `Seam`

Language-neutral, immutable ABI model. Source diagnostics are excluded from identity.

## Nested types

- [`Seam.Access`](Seam.Access.md) (enum class): No description.
- [`Seam.BufferBorrow`](Seam.BufferBorrow.md) (record): A byte-buffer borrow.
- [`Seam.Constant`](Seam.Constant.md) (record): A named integer constant: const NAME type=u32 value=0x10.
- [`Seam.Direction`](Seam.Direction.md) (enum class): No description.
- [`Seam.EnumGroup`](Seam.EnumGroup.md) (record): A closed list of named values over an integer carrier; values are sorted by number.
- [`Seam.EnumValue`](Seam.EnumValue.md) (record): No description.
- [`Seam.ErrorConvention`](Seam.ErrorConvention.md) (enum class): No description.
- [`Seam.Fact`](Seam.Fact.md) (record): No description.
- [`Seam.Field`](Seam.Field.md) (record): A struct field; group names the enum or flag set annotating it, or is null.
- [`Seam.FieldCase`](Seam.FieldCase.md) (record): when TAG=VALUE enum=E: while field tagField holds value, read as E.
- [`Seam.FlagBit`](Seam.FlagBit.md) (record): No description.
- [`Seam.FlagRange`](Seam.FlagRange.md) (record): A multi-bit field of a flag word, bits low..high inclusive: range kind = 8..15.
- [`Seam.FlagSet`](Seam.FlagSet.md) (record): A set of named bit indices over an integer carrier; bits are sorted by index and ranges by their low bit.
- [`Seam.Function`](Seam.Function.md) (record): No description.
- [`Seam.FunctionPointer`](Seam.FunctionPointer.md) (record): A C function pointer whose signature is a declared Signature.
- [`Seam.GroupKind`](Seam.GroupKind.md) (enum class): No description.
- [`Seam.GroupRef`](Seam.GroupRef.md) (record): A reference from a field, parameter or return to a declared enum or flag set.
- [`Seam.Isolate`](Seam.Isolate.md) (enum class): The Native Image isolate thread, carried through native code as an opaque pointer.
- [`Seam.Isolation`](Seam.Isolation.md) (enum class): No description.
- [`Seam.Module`](Seam.Module.md) (record): javaPackage/javaClass are null unless the descriptor names them.
- [`Seam.Named`](Seam.Named.md) (record): No description.
- [`Seam.NativeConfig`](Seam.NativeConfig.md) (record): Optional Native Image build integration, without dependencies on hosted SDK classes.
- [`Seam.NativeStackValues`](Seam.NativeStackValues.md) (enum class): How the Native Image ownership wrappers (native\_stack\_values) allocate the out slots, empty-buffer dummies and batch arrays they lend to a native call.
- [`Seam.Ownership`](Seam.Ownership.md) (enum class): No description.
- [`Seam.Parameter`](Seam.Parameter.md) (record): No description.
- [`Seam.Pointer`](Seam.Pointer.md) (record): No description.
- [`Seam.Provenance`](Seam.Provenance.md) (enum class): No description.
- [`Seam.Resource`](Seam.Resource.md) (record): Explicit lifecycle contract for a unique native allocation.
- [`Seam.RustBinding`](Seam.RustBinding.md) (enum class): How Rust code that implements a module's imports is bound to them.
- [`Seam.Scalar`](Seam.Scalar.md) (enum class): No description.
- [`Seam.Signature`](Seam.Signature.md) (record): A callback signature, referenced as fn\<name\>.
- [`Seam.Struct`](Seam.Struct.md) (record): No description.
- [`Seam.TargetAbi`](Seam.TargetAbi.md) (record): The target properties a seam's layouts and platform-neutral outputs depend on.
- [`Seam.TruffleBackend`](Seam.TruffleBackend.md) (enum class): Which generated binding a Truffle cell calls.
- [`Seam.TruffleCoercion`](Seam.TruffleCoercion.md) (enum class): How cells treat integer arguments outside a carrier's range.
- [`Seam.TruffleConfig`](Seam.TruffleConfig.md) (record): Opt-in Truffle cell generation for a module's imports.
- [`Seam.TruffleTransitions`](Seam.TruffleTransitions.md) (enum class): How a cell over a transitioning Native Image binding reaches its AOT stub.
- [`Seam.Type`](Seam.Type.md) (sealed interface): No description.

## Fields

### VERSION
<a id="VERSION"></a>`public static final String VERSION`. `Myna · dev.elide.myna.model.Seam#VERSION` `@NullMarked on package dev.elide.myna.model` Constant value: `"0.30.0"`. Cite: `dev/elide/myna/model/Seam.html#VERSION`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Constant value: `2`. Cite: `dev/elide/myna/model/Seam.html#BINDING_ABI_VERSION`

### TARGETS
<a id="TARGETS"></a>`public static final Map<String, Seam.TargetAbi> TARGETS`. `Myna · dev.elide.myna.model.Seam#TARGETS` `@NullMarked on package dev.elide.myna.model` Supported triples and their resolved ABI class. Cite: `dev/elide/myna/model/Seam.html#TARGETS`
Equal classes share fingerprints.
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### DEFAULT_JAVA_PACKAGE
<a id="DEFAULT_JAVA_PACKAGE"></a>`public static final String DEFAULT_JAVA_PACKAGE`. `Myna · dev.elide.myna.model.Seam#DEFAULT_JAVA_PACKAGE` `@NullMarked on package dev.elide.myna.model` Constant value: `"dev.elide.myna.generated"`. Cite: `dev/elide/myna/model/Seam.html#DEFAULT_JAVA_PACKAGE`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### targetAbi(String)
<a id="targetAbi(java.lang.String)"></a>`public static Seam.TargetAbi targetAbi(@Nullable String triple)`. `Myna · dev.elide.myna.model.Seam#targetAbi(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `Returns · @NullMarked on package dev.elide.myna.model` Returns `Seam.TargetAbi` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.html#targetAbi(java.lang.String)`

### nativeLeaf(Seam.Function)
<a id="nativeLeaf(dev.elide.myna.model.Seam.Function)"></a>`public static boolean nativeLeaf(Seam.Function function)`. `Myna · dev.elide.myna.model.Seam#nativeLeaf(dev.elide.myna.model.Seam.Function)` `function · @NullMarked on package dev.elide.myna.model` Binding ABI 2 makes bounded, nonblocking, non-reentrant native imports the default. Cite: `dev/elide/myna/model/Seam.html#nativeLeaf(dev.elide.myna.model.Seam.Function)`
Parameters: `function` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### directCall(Seam.Function)
<a id="directCall(dev.elide.myna.model.Seam.Function)"></a>`public static boolean directCall(Seam.Function function)`. `Myna · dev.elide.myna.model.Seam#directCall(dev.elide.myna.model.Seam.Function)` `function · @NullMarked on package dev.elide.myna.model` A native leaf bound as a direct `@CFunction(transition = NO_TRANSITION)` call (` direct_call=true@explicit_contract`) instead of through its linked symbol table. Cite: `dev/elide/myna/model/Seam.html#directCall(dev.elide.myna.model.Seam.Function)`
Slower than the default leaf, but it reads nothing from the image heap, so it may run before the heap is mapped: during isolate creation, from SVM's own allocation or startup code.
Parameters: `function` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### type(String)
<a id="type(java.lang.String)"></a>`public static Seam.Type type(String text)`. `Myna · dev.elide.myna.model.Seam#type(java.lang.String)` `text · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/Seam.html#type(java.lang.String)`
Returns `Seam.Type` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### unsafeStackValues(Seam.Module)
<a id="unsafeStackValues(dev.elide.myna.model.Seam.Module)"></a>`public static boolean unsafeStackValues(Seam.Module m)`. `Myna · dev.elide.myna.model.Seam#unsafeStackValues(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.model` Whether the module's Native Image ownership wrappers use `NativeStackValues.UNSAFE`. Cite: `dev/elide/myna/model/Seam.html#unsafeStackValues(dev.elide.myna.model.Seam.Module)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### lendsBytes(Seam.Parameter)
<a id="lendsBytes(dev.elide.myna.model.Seam.Parameter)"></a>`public static boolean lendsBytes(Seam.Parameter parameter)`. `Myna · dev.elide.myna.model.Seam#lendsBytes(dev.elide.myna.model.Seam.Parameter)` `parameter · @NullMarked on package dev.elide.myna.model` Whether a Truffle cell lends bytes to this parameter (buffers, strings) rather than passing an address: a byte pointer with a declared access. Cite: `dev/elide/myna/model/Seam.html#lendsBytes(dev.elide.myna.model.Seam.Parameter)`
Parameters: `parameter` `Seam.Parameter` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### truffleCell(Seam.Module, Seam.Function)
<a id="truffleCell(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)"></a>`public static boolean truffleCell(Seam.Module module, Seam.Function function)`. `Myna · dev.elide.myna.model.Seam#truffleCell(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)` `module · @NullMarked on package dev.elide.myna.model` `function · @NullMarked on package dev.elide.myna.model` Whether a module import gets a Truffle cell: every import does unless it opts out. Cite: `dev/elide/myna/model/Seam.html#truffleCell(dev.elide.myna.model.Seam.Module,dev.elide.myna.model.Seam.Function)`
Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`function` `Seam.Function` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
