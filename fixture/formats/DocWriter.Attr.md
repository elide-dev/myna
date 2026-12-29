---
title: "DocWriter.Attr"
description: "An inline Attr element."
kind: "record"
id: "fixture.formats.DocWriter$Attr"
module: "Myna"
---

# ▤ DocWriter.Attr

[Myna](../../index.md) › [fixture.formats](index.md) · Every page: [llms.txt](../../llms.txt)

Record in [`fixture.formats`](index.md). Nested in [`DocWriter`](DocWriter.md).

```java
public record DocWriter.Attr(int key, int value, boolean important)
```

Inheritance: `Object` > `Record` > `Attr`

An inline `Attr` element.

**Record components**

- `key` `int`: the interned string id for `key`
- `value` `int`: the provisional node id for `value`, or -1 when absent
- `important` `boolean`: the bool value for `important`

## Constructors

### Attr(int, int, boolean)
<a id="&lt;init&gt;(int,int,boolean)"></a>`public Attr(int key, int value, boolean important)`. Declared by the compiler. Creates a new Attr instance. Cite: `fixture/formats/DocWriter.Attr.html#<init>(int,int,boolean)`
Parameters: `key` `int`: the interned string id for `key`.
`value` `int`: the provisional node id for `value`, or -1 when absent.
`important` `boolean`: the bool value for `important`.

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. Returns a string containing the record class name and its component names and values. Cite: `fixture/formats/DocWriter.Attr.html#toString()`
Returns `String`: Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `fixture/formats/DocWriter.Attr.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · fixture.formats.DocWriter$Attr#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `fixture/formats/DocWriter.Attr.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### key()
<a id="key()"></a>`public int key()`. the interned string id for `key`. Cite: `fixture/formats/DocWriter.Attr.html#key()`
Returns `int`: the interned string id for `key`.

### value()
<a id="value()"></a>`public int value()`. the provisional node id for `value`, or -1 when absent. Cite: `fixture/formats/DocWriter.Attr.html#value()`
Returns `int`: the provisional node id for `value`, or -1 when absent.

### important()
<a id="important()"></a>`public boolean important()`. the bool value for `important`. Cite: `fixture/formats/DocWriter.Attr.html#important()`
Returns `boolean`: the bool value for `important`.

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
