---
title: "HirTinySnapshot.Peek"
description: "Header summary inspected before full frame validation."
kind: "record"
id: "fixture.snapshots.HirTinySnapshot$Peek"
module: "Myna"
---

# ▤ HirTinySnapshot.Peek

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Record in [`fixture.snapshots`](index.md). Nested in [`HirTinySnapshot`](HirTinySnapshot.md).

```java
public record HirTinySnapshot.Peek(
        int magic, int version, long fingerprint, int headerWord, int totalRows)
```

Inheritance: `Object` > `Record` > `Peek`

Header summary inspected before full frame validation.

**Record components**

- `magic` `int`: the 32-bit magic word
- `version` `int`: the format version
- `fingerprint` `long`: the 64-bit layout fingerprint
- `headerWord` `int`: the 32-bit header word
- `totalRows` `int`: the clamped total row count across tables

## Constructors

### Peek(int, int, …)
<a id="&lt;init&gt;(int,int,long,int,int)"></a>`public Peek(int magic, int version, long fingerprint, int headerWord, int totalRows)`. Declared by the compiler. Creates a new Peek instance. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#<init>(int,int,long,int,int)`
Parameters: `magic` `int`: the 32-bit magic word.
`version` `int`: the format version.
`fingerprint` `long`: the 64-bit layout fingerprint.
`headerWord` `int`: the 32-bit header word.
`totalRows` `int`: the clamped total row count across tables.

## Methods

### toString()
<a id="toString()"></a>`public final String toString()`. Returns a string containing the record class name and its component names and values. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#toString()`
Returns `String`: Returns a string containing the record class name and its component names and values.
Overrides `toString()`.

### hashCode()
<a id="hashCode()"></a>`public final int hashCode()`. Returns a hash code computed from the record components. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#hashCode()`
Returns `int`: Returns a hash code computed from the record components.
Overrides `hashCode()`.

### equals(Object)
<a id="equals(java.lang.Object)"></a>`public final boolean equals(Object o)`. `Myna · fixture.snapshots.HirTinySnapshot$Peek#equals(java.lang.Object)` `o · JSpecify’s rule for record equals(Object)` Returns whether the other object is a record of the same class with equal components. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#equals(java.lang.Object)`
Parameters: `o` `Object` (nullable, implied by JSpecify’s rule for record equals(Object)): The object to compare with this record.
Returns `boolean`: Returns whether the other object is a record of the same class with equal components.
Overrides `equals(java.lang.Object)`.

### magic()
<a id="magic()"></a>`public int magic()`. the 32-bit magic word. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#magic()`
Returns `int`: the 32-bit magic word.

### version()
<a id="version()"></a>`public int version()`. the format version. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#version()`
Returns `int`: the format version.

### fingerprint()
<a id="fingerprint()"></a>`public long fingerprint()`. the 64-bit layout fingerprint. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#fingerprint()`
Returns `long`: the 64-bit layout fingerprint.

### headerWord()
<a id="headerWord()"></a>`public int headerWord()`. the 32-bit header word. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#headerWord()`
Returns `int`: the 32-bit header word.

### totalRows()
<a id="totalRows()"></a>`public int totalRows()`. the clamped total row count across tables. Cite: `fixture/snapshots/HirTinySnapshot.Peek.html#totalRows()`
Returns `int`: the clamped total row count across tables.

## Inherited members

- From class `Object`: `clone`, `finalize`, `getClass`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
