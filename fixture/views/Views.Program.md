---
title: "Views.Program"
description: "Native C struct interface for Program."
kind: "interface"
id: "fixture.views.Views$Program"
module: "Myna"
---

# ◇ Views.Program

[Myna](../../index.md) › [fixture.views](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.views`](index.md). Nested in [`Views`](Views.md).

```java
public interface Views.Program extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Program`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Program`. Cite: `fixture/views/Views.Program.html#SIZE`
Constant value: `48`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Program`. Cite: `fixture/views/Views.Program.html#ALIGNMENT`
Constant value: `8`.

## Methods

### functions()
<a id="functions()"></a>`Views.Function functions()`. Reads field `functions`. Cite: `fixture/views/Views.Program.html#functions()`
Returns `Views.Function`: the field value.

### functions(Views.Function)
<a id="functions(fixture.views.Views.Function)"></a>`void functions(Views.Function value)`. Writes field `functions`. Cite: `fixture/views/Views.Program.html#functions(fixture.views.Views.Function)`
Parameters: `value` `Views.Function`: the value to store.

### addressOfFunctions()
<a id="addressOfFunctions()"></a>`WordPointer addressOfFunctions()`. Address of field `functions`. Cite: `fixture/views/Views.Program.html#addressOfFunctions()`
Returns `WordPointer`: the field pointer.

### functionCount()
<a id="functionCount()"></a>`long functionCount()`. Reads field `functionCount`. Cite: `fixture/views/Views.Program.html#functionCount()`
Returns `long`: the field value.

### functionCount(long)
<a id="functionCount(long)"></a>`void functionCount(long value)`. Writes field `functionCount`. Cite: `fixture/views/Views.Program.html#functionCount(long)`
Parameters: `value` `long`: the value to store.

### addressOfFunctionCount()
<a id="addressOfFunctionCount()"></a>`CLongPointer addressOfFunctionCount()`. Address of field `functionCount`. Cite: `fixture/views/Views.Program.html#addressOfFunctionCount()`
Returns `CLongPointer`: the field pointer.

### text()
<a id="text()"></a>`CShortPointer text()`. Reads field `text`. Cite: `fixture/views/Views.Program.html#text()`
Returns `CShortPointer`: the field value.

### text(CShortPointer)
<a id="text(org.graalvm.nativeimage.c.type.CShortPointer)"></a>`void text(CShortPointer value)`. Writes field `text`. Cite: `fixture/views/Views.Program.html#text(org.graalvm.nativeimage.c.type.CShortPointer)`
Parameters: `value` `CShortPointer`: the value to store.

### addressOfText()
<a id="addressOfText()"></a>`WordPointer addressOfText()`. Address of field `text`. Cite: `fixture/views/Views.Program.html#addressOfText()`
Returns `WordPointer`: the field pointer.

### textLength()
<a id="textLength()"></a>`int textLength()`. Reads field `textLength`. Cite: `fixture/views/Views.Program.html#textLength()`
Returns `int`: the field value.

### textLength(int)
<a id="textLength(int)"></a>`void textLength(int value)`. Writes field `textLength`. Cite: `fixture/views/Views.Program.html#textLength(int)`
Parameters: `value` `int`: the value to store.

### addressOfTextLength()
<a id="addressOfTextLength()"></a>`CIntPointer addressOfTextLength()`. Address of field `textLength`. Cite: `fixture/views/Views.Program.html#addressOfTextLength()`
Returns `CIntPointer`: the field pointer.

### version()
<a id="version()"></a>`int version()`. Reads field `version`. Cite: `fixture/views/Views.Program.html#version()`
Returns `int`: the field value.

### version(int)
<a id="version(int)"></a>`void version(int value)`. Writes field `version`. Cite: `fixture/views/Views.Program.html#version(int)`
Parameters: `value` `int`: the value to store.

### addressOfVersion()
<a id="addressOfVersion()"></a>`CIntPointer addressOfVersion()`. Address of field `version`. Cite: `fixture/views/Views.Program.html#addressOfVersion()`
Returns `CIntPointer`: the field pointer.

### roots()
<a id="roots()"></a>`PointerBase roots()`. Reads field `roots`. Cite: `fixture/views/Views.Program.html#roots()`
Returns `PointerBase`: the field value.

### roots(PointerBase)
<a id="roots(org.graalvm.word.PointerBase)"></a>`void roots(PointerBase value)`. Writes field `roots`. Cite: `fixture/views/Views.Program.html#roots(org.graalvm.word.PointerBase)`
Parameters: `value` `PointerBase`: the value to store.

### addressOfRoots()
<a id="addressOfRoots()"></a>`WordPointer addressOfRoots()`. Address of field `roots`. Cite: `fixture/views/Views.Program.html#addressOfRoots()`
Returns `WordPointer`: the field pointer.

### rootCount()
<a id="rootCount()"></a>`long rootCount()`. Reads field `rootCount`. Cite: `fixture/views/Views.Program.html#rootCount()`
Returns `long`: the field value.

### rootCount(long)
<a id="rootCount(long)"></a>`void rootCount(long value)`. Writes field `rootCount`. Cite: `fixture/views/Views.Program.html#rootCount(long)`
Parameters: `value` `long`: the value to store.

### addressOfRootCount()
<a id="addressOfRootCount()"></a>`WordPointer addressOfRootCount()`. Address of field `rootCount`. Cite: `fixture/views/Views.Program.html#addressOfRootCount()`
Returns `WordPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
