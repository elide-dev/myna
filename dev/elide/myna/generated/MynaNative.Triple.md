---
title: "MynaNative.Triple"
description: "Native C struct interface for Triple."
kind: "interface"
id: "dev.elide.myna.generated.MynaNative$Triple"
module: "Myna"
---

# ◇ MynaNative.Triple

[Myna](../../../../index.md) › [dev.elide.myna.generated](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.generated`](index.md). Nested in [`MynaNative`](MynaNative.md).

```java
public interface MynaNative.Triple extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Triple`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Triple`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#SIZE`
Constant value: `24`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Triple`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#ALIGNMENT`
Constant value: `8`.

## Methods

### a()
<a id="a()"></a>`long a()`. Reads field `a`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#a()`
Returns `long`: the field value.

### a(long)
<a id="a(long)"></a>`void a(long value)`. Writes field `a`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#a(long)`
Parameters: `value` `long`: the value to store.

### addressOfA()
<a id="addressOfA()"></a>`CLongPointer addressOfA()`. Address of field `a`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#addressOfA()`
Returns `CLongPointer`: the field pointer.

### b()
<a id="b()"></a>`long b()`. Reads field `b`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#b()`
Returns `long`: the field value.

### b(long)
<a id="b(long)"></a>`void b(long value)`. Writes field `b`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#b(long)`
Parameters: `value` `long`: the value to store.

### addressOfB()
<a id="addressOfB()"></a>`CLongPointer addressOfB()`. Address of field `b`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#addressOfB()`
Returns `CLongPointer`: the field pointer.

### c()
<a id="c()"></a>`long c()`. Reads field `c`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#c()`
Returns `long`: the field value.

### c(long)
<a id="c(long)"></a>`void c(long value)`. Writes field `c`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#c(long)`
Parameters: `value` `long`: the value to store.

### addressOfC()
<a id="addressOfC()"></a>`CLongPointer addressOfC()`. Address of field `c`. Cite: `dev/elide/myna/generated/MynaNative.Triple.html#addressOfC()`
Returns `CLongPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
