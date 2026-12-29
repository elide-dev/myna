---
title: "Views"
description: "Native Image C-interface bindings for seam views."
kind: "class"
id: "fixture.views.Views"
module: "Myna"
---

# ◆ Views

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.views`](index.md).

```java
public final class Views
```

Inheritance: `Object` > `Views`

Native Image C-interface bindings for seam `views`.

## Nested types

- [`Views.Function`](Views.Function.md) (interface): Native C struct interface for Function.
- [`Views.Program`](Views.Program.md) (interface): Native C struct interface for Program.
- [`Views.empty_Leaf`](Views.empty_Leaf.md) (interface): Direct function-pointer type for native leaf views\_empty.
- [`Views.program_Leaf`](Views.program_Leaf.md) (interface): Direct function-pointer type for native leaf views\_program.

## Fields

### ABI_FINGERPRINT
<a id="ABI_FINGERPRINT"></a>`public static final String ABI_FINGERPRINT`. Canonical ABI fingerprint of the seam descriptor. Cite: `fixture/views/Views.html#ABI_FINGERPRINT`
Constant value: `"086ac25c002164f4f49e684cb24ffbfb1a078fd9a4a942a6e996ba59f5cefd4e"`.

### BINDING_ABI_VERSION
<a id="BINDING_ABI_VERSION"></a>`public static final int BINDING_ABI_VERSION`. Binding ABI version of the generated Native Image wrappers. Cite: `fixture/views/Views.html#BINDING_ABI_VERSION`
Constant value: `2`.

## Methods

### empty_address()
<a id="empty_address()"></a>`public static CFunctionPointer empty_address()`. The linked address of views_empty, for a symbol handed to native code rather than called. Cite: `fixture/views/Views.html#empty_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### program_address()
<a id="program_address()"></a>`public static CFunctionPointer program_address()`. The linked address of views_program, for a symbol handed to native code rather than called. Cite: `fixture/views/Views.html#program_address()`
Returns `CFunctionPointer`: the linked symbol pointer.

### Program_functionsAt(Views.Program, long)
<a id="Program_functionsAt(fixture.views.Views.Program,long)"></a>`public static Views.Function Program_functionsAt(Views.Program record, long i)`. Element i of Program.functions; asserts `0 <= i < functionCount`. Cite: `fixture/views/Views.html#Program_functionsAt(fixture.views.Views.Program,long)`
Not for `@Uninterruptible` code; use `record.functions().addressOf(i)` there.
Parameters: `record` `Views.Program`: the struct pointer.
`i` `long`: the zero-based element index.
Returns `Views.Function`: the element at `i`.

### Program_textAt(Views.Program, long)
<a id="Program_textAt(fixture.views.Views.Program,long)"></a>`public static short Program_textAt(Views.Program record, long i)`. Element i of Program.text; asserts `0 <= i < textLength`. Cite: `fixture/views/Views.html#Program_textAt(fixture.views.Views.Program,long)`
Not for `@Uninterruptible` code; use `record.text().read(WordFactory.signed(i))` there.
Parameters: `record` `Views.Program`: the struct pointer.
`i` `long`: the zero-based element index.
Returns `short`: the element at `i`.

### Program_rootsAt(Views.Program, long)
<a id="Program_rootsAt(fixture.views.Views.Program,long)"></a>`public static Views.Function Program_rootsAt(Views.Program record, long i)`. Element i of Program.roots; asserts `0 <= i < rootCount`. Cite: `fixture/views/Views.html#Program_rootsAt(fixture.views.Views.Program,long)`
Not for `@Uninterruptible` code; use `((WordPointer) record.roots()).read(WordFactory.signed(i))` there.
Parameters: `record` `Views.Program`: the struct pointer.
`i` `long`: the zero-based element index.
Returns `Views.Function`: the element at `i`.

### emptyLeafPointer()
<a id="emptyLeafPointer()"></a>`public static Views.empty_Leaf emptyLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/views/Views.html#emptyLeafPointer()`
Returns `Views.empty_Leaf`: the resolved leaf function pointer.

### empty()
<a id="empty()"></a>`public static Views.Program empty()`. Invokes native leaf `views_empty`. Cite: `fixture/views/Views.html#empty()`
Returns `Views.Program`: the leaf return value.

### programLeafPointer()
<a id="programLeafPointer()"></a>`public static Views.program_Leaf programLeafPointer()`. Resolve before entering an uninterruptible caller; retain the linked library. Cite: `fixture/views/Views.html#programLeafPointer()`
Returns `Views.program_Leaf`: the resolved leaf function pointer.

### program()
<a id="program()"></a>`public static Views.Program program()`. Invokes native leaf `views_program`. Cite: `fixture/views/Views.html#program()`
Returns `Views.Program`: the leaf return value.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
