---
title: "Names"
description: "Generated names for constants, enums and flag sets, shared by every backend."
kind: "class"
id: "dev.elide.myna.model.Names"
module: "Myna"
---

# ◆ Names

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Names
```

Inheritance: `Object` > `Names`

Generated names for constants, enums and flag sets, shared by every backend.

## Methods

### upperSnake(String)
<a id="upperSnake(java.lang.String)"></a>`public static String upperSnake(String camel)`. `Myna · dev.elide.myna.model.Names#upperSnake(java.lang.String)` `camel · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` `FunctionFlags` becomes `FUNCTION_FLAGS`. Cite: `dev/elide/myna/model/Names.html#upperSnake(java.lang.String)`
Parameters: `camel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### lowerSnake(String)
<a id="lowerSnake(java.lang.String)"></a>`public static String lowerSnake(String camel)`. `Myna · dev.elide.myna.model.Names#lowerSnake(java.lang.String)` `camel · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` `FunctionFlags` becomes `function_flags`; acronym runs stay together. Cite: `dev/elide/myna/model/Names.html#lowerSnake(java.lang.String)`
Parameters: `camel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### lowerCamel(String)
<a id="lowerCamel(java.lang.String)"></a>`public static String lowerCamel(String upperSnake)`. `Myna · dev.elide.myna.model.Names#lowerCamel(java.lang.String)` `upperSnake · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` `ANALYSIS_MAGIC` becomes `analysisMagic`. Cite: `dev/elide/myna/model/Names.html#lowerCamel(java.lang.String)`
Parameters: `upperSnake` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### cMacro(Seam.Module, String, String)
<a id="cMacro(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)"></a>`public static String cMacro(Seam.Module m, @Nullable String group, String name)`. `Myna · dev.elide.myna.model.Names#cMacro(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `m · @NullMarked on package dev.elide.myna.model` `name · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The C macro of a constant (`group == null`) or of a group's value or bit. Cite: `dev/elide/myna/model/Names.html#cMacro(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### seamAbiCheck(Seam.Module, String)
<a id="seamAbiCheck(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static String seamAbiCheck(Seam.Module m, String fingerprint)`. `Myna · dev.elide.myna.model.Names#seamAbiCheck(dev.elide.myna.model.Seam.Module,java.lang.String)` `m · @NullMarked on package dev.elide.myna.model` `fingerprint · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The header check macro, `BUFFER_SEAM_ABI_<fingerprint>`: `seam.h` defines it as 1 and the Native Image class reads it as a C constant. Cite: `dev/elide/myna/model/Names.html#seamAbiCheck(dev.elide.myna.model.Seam.Module,java.lang.String)`
Bindings and a header from different generations name different macros, so the image build's C query fails.
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`fingerprint` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### abiVersionMacro(Seam.Module)
<a id="abiVersionMacro(dev.elide.myna.model.Seam.Module)"></a>`public static String abiVersionMacro(Seam.Module m)`. `Myna · dev.elide.myna.model.Names#abiVersionMacro(dev.elide.myna.model.Seam.Module)` `m · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The C macro of the module's declared `abi=` version: `KOMODO_ABI_VERSION`. Cite: `dev/elide/myna/model/Names.html#abiVersionMacro(dev.elide.myna.model.Seam.Module)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### cTypedef(Seam.Module, String)
<a id="cTypedef(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static String cTypedef(Seam.Module m, String group)`. `Myna · dev.elide.myna.model.Names#cTypedef(dev.elide.myna.model.Seam.Module,java.lang.String)` `m · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The C carrier typedef of a group: `komodo_frontend_status_t`. Cite: `dev/elide/myna/model/Names.html#cTypedef(dev.elide.myna.model.Seam.Module,java.lang.String)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### cNameFunction(Seam.Module, String)
<a id="cNameFunction(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static String cNameFunction(Seam.Module m, String group)`. `Myna · dev.elide.myna.model.Names#cNameFunction(dev.elide.myna.model.Seam.Module,java.lang.String)` `m · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The C name function of a group: `komodo_frontend_status_name`. Cite: `dev/elide/myna/model/Names.html#cNameFunction(dev.elide.myna.model.Seam.Module,java.lang.String)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### cFlagFunction(Seam.Module, String, String)
<a id="cFlagFunction(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)"></a>`public static String cFlagFunction(Seam.Module m, String group, String member)`. `Myna · dev.elide.myna.model.Names#cFlagFunction(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)` `m · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `member · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` A C helper function of a flag set's member: the range getter ` komodo_frontend_class_flags_kind` and setter `komodo_frontend_class_flags_with_kind`. Cite: `dev/elide/myna/model/Names.html#cFlagFunction(dev.elide.myna.model.Seam.Module,java.lang.String,java.lang.String)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`member` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaRangeGetter(String)
<a id="javaRangeGetter(java.lang.String)"></a>`public static String javaRangeGetter(String range)`. `Myna · dev.elide.myna.model.Names#javaRangeGetter(java.lang.String)` `range · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Java getter of a flag set's range: `kind`, `typeCode`. Cite: `dev/elide/myna/model/Names.html#javaRangeGetter(java.lang.String)`
Parameters: `range` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaRangeSetter(String)
<a id="javaRangeSetter(java.lang.String)"></a>`public static String javaRangeSetter(String range)`. `Myna · dev.elide.myna.model.Names#javaRangeSetter(java.lang.String)` `range · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Java `with` setter of a flag set's range: `withKind`, `withTypeCode`. Cite: `dev/elide/myna/model/Names.html#javaRangeSetter(java.lang.String)`
Parameters: `range` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustCaseAccessor(String, String)
<a id="rustCaseAccessor(java.lang.String,java.lang.String)"></a>`public static String rustCaseAccessor(String field, String group)`. `Myna · dev.elide.myna.model.Names#rustCaseAccessor(java.lang.String,java.lang.String)` `field · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Rust accessor of a tagged field's case: `operand_as_binary_op`. Cite: `dev/elide/myna/model/Names.html#rustCaseAccessor(java.lang.String,java.lang.String)`
Parameters: `field` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaCaseAccessor(String, String)
<a id="javaCaseAccessor(java.lang.String,java.lang.String)"></a>`public static String javaCaseAccessor(String field, String group)`. `Myna · dev.elide.myna.model.Names#javaCaseAccessor(java.lang.String,java.lang.String)` `field · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Native Image accessor of a tagged field's enum case: `operandAsBinaryOp`. Cite: `dev/elide/myna/model/Names.html#javaCaseAccessor(java.lang.String,java.lang.String)`
Parameters: `field` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### cBitsStruct(Seam.Module, String)
<a id="cBitsStruct(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static String cBitsStruct(Seam.Module m, String group)`. `Myna · dev.elide.myna.model.Names#cBitsStruct(dev.elide.myna.model.Seam.Module,java.lang.String)` `m · @NullMarked on package dev.elide.myna.model` `group · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The C bitfield struct of a flag set: `komodo_frontend_function_flags_bits`. Cite: `dev/elide/myna/model/Names.html#cBitsStruct(dev.elide.myna.model.Seam.Module,java.lang.String)`
Parameters: `m` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model).
`group` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
