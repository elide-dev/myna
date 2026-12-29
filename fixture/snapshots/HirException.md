---
title: "HirException"
description: "Validation or encoding failure for arena snapshot Hir."
kind: "exception"
id: "fixture.snapshots.HirException"
module: "Myna"
---

# ⚡︎ HirException

[Myna](../../index.md) › [fixture.snapshots](index.md) · Every page: [llms.txt](../../llms.txt)

Exception in [`fixture.snapshots`](index.md).

```java
public final class HirException extends RuntimeException
```

Inheritance: `Object` > `Throwable` > `Exception` > `RuntimeException` > `HirException`

Validation or encoding failure for arena snapshot `Hir`.

## Constructors

### HirException(int, long, int)
<a id="&lt;init&gt;(int,long,int)"></a>`public HirException(int kind, long offset, int row)`. Creates a reader validation exception. Cite: `fixture/snapshots/HirException.html#<init>(int,long,int)`
Parameters: `kind` `int`: the `ERR_*` error code from `HirSnapshot`.
`offset` `long`: the byte offset where validation failed.
`row` `int`: the zero-based table row index, or `-1` when not inside a row.

### HirException(int)
<a id="&lt;init&gt;(int)"></a>`public HirException(int writeKind)`. Creates a writer validation exception. Cite: `fixture/snapshots/HirException.html#<init>(int)`
Parameters: `writeKind` `int`: the `WRITE_ERR_*` error code from `HirWriter`.

## Methods

### isWriteError()
<a id="isWriteError()"></a>`public boolean isWriteError()`. Returns whether this exception came from `HirWriter`. Cite: `fixture/snapshots/HirException.html#isWriteError()`
Returns `boolean`: `true` for writer errors, `false` for reader errors.

### kind()
<a id="kind()"></a>`public int kind()`. Returns the numeric error kind code. Cite: `fixture/snapshots/HirException.html#kind()`
Returns `int`: the reader `ERR_*` or writer `WRITE_ERR_*` code.

### errorClass()
<a id="errorClass()"></a>`public int errorClass()`. Returns the error class for reader failures, or `-1` for writer failures. Cite: `fixture/snapshots/HirException.html#errorClass()`
Returns `int`: the error class constant.

### offset()
<a id="offset()"></a>`public long offset()`. Returns the byte offset of a reader failure, or `-1` for writer failures. Cite: `fixture/snapshots/HirException.html#offset()`
Returns `long`: the byte offset.

### row()
<a id="row()"></a>`public int row()`. Returns the zero-based row index of a row failure, or `-1` otherwise. Cite: `fixture/snapshots/HirException.html#row()`
Returns `int`: the row index, or `-1`.

### kindName()
<a id="kindName()"></a>`public String kindName()`. Returns the canonical error kind name. Cite: `fixture/snapshots/HirException.html#kindName()`
Returns `String`: the error kind name.

## Inherited members

- From class `Throwable`: `addSuppressed`, `fillInStackTrace`, `getCause`, `getLocalizedMessage`, `getMessage`, `getStackTrace`, `getSuppressed`, `initCause`, `printStackTrace`, `printStackTrace`, `printStackTrace`, `setStackTrace`, `toString`
- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `wait`, `wait`, `wait`
