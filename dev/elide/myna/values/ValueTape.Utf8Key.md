---
title: "ValueTape.Utf8Key"
description: "A prepared key avoids repacking short field names on every lookup."
kind: "class"
id: "dev.elide.myna.values.ValueTape$Utf8Key"
module: "Myna"
---

# ◆ ValueTape.Utf8Key

[Myna](../../../../index.md) › [dev.elide.myna.values](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.values`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`ValueTape`](ValueTape.md).

```java
public static final class ValueTape.Utf8Key
```

Inheritance: `Object` > `Utf8Key`

A prepared key avoids repacking short field names on every lookup.

## Methods

### byteLength()
<a id="byteLength()"></a>`public int byteLength()`. Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#byteLength()`

### lowWord()
<a id="lowWord()"></a>`public long lowWord()`. Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#lowWord()`

### highWord()
<a id="highWord()"></a>`public long highWord()`. Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#highWord()`

### hash()
<a id="hash()"></a>`public int hash()`. Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#hash()`

### byteAt(int)
<a id="byteAt(int)"></a>`public byte byteAt(int index)`. Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#byteAt(int)`

### of(String)
<a id="of(java.lang.String)"></a>`public static ValueTape.Utf8Key of(String text)`. `Myna · dev.elide.myna.values.ValueTape$Utf8Key#of(java.lang.String)` `text · @NullMarked on package dev.elide.myna.values` `Returns · @NullMarked on package dev.elide.myna.values` Parameters: `text` `String` (non-null, implied by @NullMarked on package dev.elide.myna.values). Cite: `dev/elide/myna/values/ValueTape.Utf8Key.html#of(java.lang.String)`
Returns `ValueTape.Utf8Key` (non-null, implied by @NullMarked on package dev.elide.myna.values).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
