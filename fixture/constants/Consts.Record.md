---
title: "Consts.Record"
description: "Native C struct interface for Record."
kind: "interface"
id: "fixture.constants.Consts$Record"
module: "Myna"
---

# ◇ Consts.Record

[Myna](../../index.md) › [fixture.constants](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.constants`](index.md). Nested in [`Consts`](Consts.md).

```java
public interface Consts.Record extends PointerBase
```

Extends: `PointerBase`

Native C struct interface for `Record`.

## Fields

### SIZE
<a id="SIZE"></a>`int SIZE`. Byte size of `Record`. Cite: `fixture/constants/Consts.Record.html#SIZE`
Constant value: `24`.

### ALIGNMENT
<a id="ALIGNMENT"></a>`int ALIGNMENT`. Byte alignment of `Record`. Cite: `fixture/constants/Consts.Record.html#ALIGNMENT`
Constant value: `8`.

## Methods

### status()
<a id="status()"></a>`int status()`. Reads field `status`. Cite: `fixture/constants/Consts.Record.html#status()`
Returns `int`: the field value.

### status(int)
<a id="status(int)"></a>`void status(int value)`. Writes field `status`. Cite: `fixture/constants/Consts.Record.html#status(int)`
Parameters: `value` `int`: the value to store.

### addressOfStatus()
<a id="addressOfStatus()"></a>`CIntPointer addressOfStatus()`. Address of field `status`. Cite: `fixture/constants/Consts.Record.html#addressOfStatus()`
Returns `CIntPointer`: the field pointer.

### perms()
<a id="perms()"></a>`int perms()`. flags Perms: test with ConstsConstants.Perms.read(perms()). Cite: `fixture/constants/Consts.Record.html#perms()`
Returns `int`: the field value.

### perms(int)
<a id="perms(int)"></a>`void perms(int value)`. Writes field `perms`. Cite: `fixture/constants/Consts.Record.html#perms(int)`
Parameters: `value` `int`: the value to store.

### addressOfPerms()
<a id="addressOfPerms()"></a>`CIntPointer addressOfPerms()`. Address of field `perms`. Cite: `fixture/constants/Consts.Record.html#addressOfPerms()`
Returns `CIntPointer`: the field pointer.

### wide()
<a id="wide()"></a>`long wide()`. flags Wide: test with ConstsConstants.Wide.first(wide()). Cite: `fixture/constants/Consts.Record.html#wide()`
Returns `long`: the field value.

### wide(long)
<a id="wide(long)"></a>`void wide(long value)`. Writes field `wide`. Cite: `fixture/constants/Consts.Record.html#wide(long)`
Parameters: `value` `long`: the value to store.

### addressOfWide()
<a id="addressOfWide()"></a>`CLongPointer addressOfWide()`. Address of field `wide`. Cite: `fixture/constants/Consts.Record.html#addressOfWide()`
Returns `CLongPointer`: the field pointer.

### wideFirst()
<a id="wideFirst()"></a>`boolean wideFirst()`. Reads bitfield `wide.first`. Cite: `fixture/constants/Consts.Record.html#wideFirst()`
Returns `boolean`: the bitfield value.

### wideFirst(boolean)
<a id="wideFirst(boolean)"></a>`void wideFirst(boolean value)`. Writes bitfield `wide.first`. Cite: `fixture/constants/Consts.Record.html#wideFirst(boolean)`
Parameters: `value` `boolean`: the bitfield value.

### wideLast()
<a id="wideLast()"></a>`boolean wideLast()`. Reads bitfield `wide.last`. Cite: `fixture/constants/Consts.Record.html#wideLast()`
Returns `boolean`: the bitfield value.

### wideLast(boolean)
<a id="wideLast(boolean)"></a>`void wideLast(boolean value)`. Writes bitfield `wide.last`. Cite: `fixture/constants/Consts.Record.html#wideLast(boolean)`
Parameters: `value` `boolean`: the bitfield value.

### raw()
<a id="raw()"></a>`long raw()`. Reads field `raw`. Cite: `fixture/constants/Consts.Record.html#raw()`
Returns `long`: the field value.

### raw(long)
<a id="raw(long)"></a>`void raw(long value)`. Writes field `raw`. Cite: `fixture/constants/Consts.Record.html#raw(long)`
Parameters: `value` `long`: the value to store.

### addressOfRaw()
<a id="addressOfRaw()"></a>`CLongPointer addressOfRaw()`. Address of field `raw`. Cite: `fixture/constants/Consts.Record.html#addressOfRaw()`
Returns `CLongPointer`: the field pointer.

## Inherited members

- From interface `PointerBase`: `isNonNull`, `isNull`
- From interface `ComparableWord`: `equal`, `notEqual`
- From interface `WordBase`: `equals`, `rawValue`
