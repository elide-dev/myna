---
title: "Views.Function"
description: "Native C struct interface for Function."
kind: "interface"
id: "fixture.views.Views$Function"
module: "Myna"
---

# ◇ Views.Function

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.views`](index.md). Nested in [`Views`](Views.md).

```java
public interface Views.Function extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Function`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Function`. Cite: `fixture/views/Views.Function.html#SIZE`
Constant value: `16`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Function`. Cite: `fixture/views/Views.Function.html#ALIGNMENT`
Constant value: `8`.

## Methods

### id()
<a id="id()"></a>`int id()`. Reads field `id`. Cite: `fixture/views/Views.Function.html#id()`
Returns `int`: the field value.

### id(int)
<a id="id(int)"></a>`void id(int value)`. Writes field `id`. Cite: `fixture/views/Views.Function.html#id(int)`
Parameters: `value` `int`: the value to store.

### addressOfId()
<a id="addressOfId()"></a>`CIntPointer addressOfId()`. Address of field `id`. Cite: `fixture/views/Views.Function.html#addressOfId()`
Returns `CIntPointer`: the field pointer.

### arity()
<a id="arity()"></a>`short arity()`. Reads field `arity`. Cite: `fixture/views/Views.Function.html#arity()`
Returns `short`: the field value.

### arity(short)
<a id="arity(short)"></a>`void arity(short value)`. Writes field `arity`. Cite: `fixture/views/Views.Function.html#arity(short)`
Parameters: `value` `short`: the value to store.

### addressOfArity()
<a id="addressOfArity()"></a>`CShortPointer addressOfArity()`. Address of field `arity`. Cite: `fixture/views/Views.Function.html#addressOfArity()`
Returns `CShortPointer`: the field pointer.

### entry()
<a id="entry()"></a>`long entry()`. Reads field `entry`. Cite: `fixture/views/Views.Function.html#entry()`
Returns `long`: the field value.

### entry(long)
<a id="entry(long)"></a>`void entry(long value)`. Writes field `entry`. Cite: `fixture/views/Views.Function.html#entry(long)`
Parameters: `value` `long`: the value to store.

### addressOfEntry()
<a id="addressOfEntry()"></a>`CLongPointer addressOfEntry()`. Address of field `entry`. Cite: `fixture/views/Views.Function.html#addressOfEntry()`
Returns `CLongPointer`: the field pointer.

### addressOf(long)
<a id="addressOf(long)"></a>`Views.Function addressOf(long index)`. Element `index` of the C array this record starts. Cite: `fixture/views/Views.Function.html#addressOf(long)`
Parameters: `index` `long`: the element index.
Returns `Views.Function`: the element pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
