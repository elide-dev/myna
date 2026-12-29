---
title: "MynaNativeConstants.Modifiers"
description: "flags Modifiers: u16."
kind: "class"
id: "fixture.snapshots.MynaNativeConstants$Modifiers"
module: "Myna"
---

# ◆ MynaNativeConstants.Modifiers

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.snapshots`](index.md). Nested in [`MynaNativeConstants`](MynaNativeConstants.md).

```java
public static final class MynaNativeConstants.Modifiers
```

Inheritance: `Object` > `Modifiers`

flags Modifiers: u16.

## Fields

### EXPORTED
<a id="EXPORTED"></a>`public static final short EXPORTED`. Bit mask for flag exported (bit 0). Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#EXPORTED`
Constant value: `(short)1`.

### INLINE_FN
<a id="INLINE_FN"></a>`public static final short INLINE_FN`. Bit mask for flag inline_fn (bit 1). Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#INLINE_FN`
Constant value: `(short)2`.

### SUSPEND_FN
<a id="SUSPEND_FN"></a>`public static final short SUSPEND_FN`. Bit mask for flag suspend_fn (bit 2). Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#SUSPEND_FN`
Constant value: `(short)4`.

### ALL
<a id="ALL"></a>`public static final short ALL`. Mask of all declared bits and ranges of Modifiers. Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#ALL`
Constant value: `(short)7`.

## Methods

### exported(short)
<a id="exported(short)"></a>`public static boolean exported(short flags)`. True when flag exported is set in `flags`. Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#exported(short)`
Parameters: `flags` `short`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### inlineFn(short)
<a id="inlineFn(short)"></a>`public static boolean inlineFn(short flags)`. True when flag inline_fn is set in `flags`. Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#inlineFn(short)`
Parameters: `flags` `short`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### suspendFn(short)
<a id="suspendFn(short)"></a>`public static boolean suspendFn(short flags)`. True when flag suspend_fn is set in `flags`. Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#suspendFn(short)`
Parameters: `flags` `short`: the raw flags carrier.
Returns `boolean`: `true` when matched.

### hasUnknown(short)
<a id="hasUnknown(short)"></a>`public static boolean hasUnknown(short flags)`. True when `flags` has a bit no declared flag names. Cite: `fixture/snapshots/MynaNativeConstants.Modifiers.html#hasUnknown(short)`
Parameters: `flags` `short`: the raw flags carrier.
Returns `boolean`: `true` when matched.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
