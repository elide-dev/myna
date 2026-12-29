---
title: "HirSnapshot.ExprTag"
description: "Discriminated variant tags of sum-table Expr."
kind: "enum class"
id: "fixture.snapshots.HirSnapshot$ExprTag"
module: "Myna"
---

# ≡ HirSnapshot.ExprTag

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Enum class in [`fixture.snapshots`](index.md). Nested in [`HirSnapshot`](HirSnapshot.md).

```java
public enum HirSnapshot.ExprTag
```

Inheritance: `Object` > `Enum` > `ExprTag`

Discriminated variant tags of sum-table `Expr`.

## Enum constants

### INT_LIT
<a id="INT_LIT"></a>`INT_LIT`. Variant `IntLit` (tag 0). Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#INT_LIT`

### STR_LIT
<a id="STR_LIT"></a>`STR_LIT`. Variant `StrLit` (tag 1). Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#STR_LIT`

### BINARY
<a id="BINARY"></a>`BINARY`. Variant `Binary` (tag 2). Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#BINARY`

### CALL
<a id="CALL"></a>`CALL`. Variant `Call` (tag 3). Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#CALL`

## Methods

### values()
<a id="values()"></a>`public static HirSnapshot.ExprTag[] values()`. Returns the enum constants in declaration order. Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#values()`
Returns `HirSnapshot.ExprTag[]`: Returns the enum constants in declaration order.

### valueOf(String)
<a id="valueOf(java.lang.String)"></a>`public static HirSnapshot.ExprTag valueOf(String name)`. Returns the enum constant with the given name. Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#valueOf(java.lang.String)`
Parameters: `name` `String`: The exact name of the enum constant.
Returns `HirSnapshot.ExprTag`: Returns the enum constant with the given name.

### tag()
<a id="tag()"></a>`public int tag()`. Returns the numeric 16-bit wire tag. Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#tag()`
Returns `int`: the wire tag.

### fromTag(int)
<a id="fromTag(int)"></a>`public static HirSnapshot.ExprTag fromTag(int raw)`. Resolves a wire tag to its enum constant, or `null`. Cite: `fixture/snapshots/HirSnapshot.ExprTag.html#fromTag(int)`
Parameters: `raw` `int`: the 16-bit wire tag.
Returns `HirSnapshot.ExprTag`: the matching tag constant, or `null`.

## Inherited members

- From class `Enum`: `clone`, `compareTo`, `describeConstable`, `equals`, `finalize`, `getDeclaringClass`, `hashCode`, `name`, `ordinal`, `toString`, `valueOf`
- From class `Object`: `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
