---
title: "OwnedFFM.CriticalLibraryBinding"
description: "Explicit library binding."
kind: "class"
id: "fixture.constants.owned.OwnedFFM$CriticalLibraryBinding"
module: "Myna"
---

# ◆ OwnedFFM.CriticalLibraryBinding

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md). Nested in [`OwnedFFM`](OwnedFFM.md).

```java
public static final class OwnedFFM.CriticalLibraryBinding
```

Inheritance: `Object` > `CriticalLibraryBinding`

Explicit library binding. The caller owns the lookup/library arena and must keep it alive for every call and any native values or callbacks that outlive a call. Closing that arena invalidates its symbol segments; FFM rejects subsequent calls. Missing symbols fail only when invoked, allowing import-only libraries.

## Constructors

### CriticalLibraryBinding(Path, Arena)
<a id="&lt;init&gt;(java.nio.file.Path,java.lang.foreign.Arena)"></a>`public CriticalLibraryBinding(Path path, Arena arena)`. Opens the native library at `path` inside `arena`. Cite: `fixture/constants/owned/OwnedFFM.CriticalLibraryBinding.html#<init>(java.nio.file.Path,java.lang.foreign.Arena)`
Parameters: `path` `Path`: the native library path.
`arena` `Arena`: the arena governing the loaded library.

### CriticalLibraryBinding(SymbolLookup)
<a id="&lt;init&gt;(java.lang.foreign.SymbolLookup)"></a>`public CriticalLibraryBinding(SymbolLookup lookup)`. Binds symbols from `lookup`. Cite: `fixture/constants/owned/OwnedFFM.CriticalLibraryBinding.html#<init>(java.lang.foreign.SymbolLookup)`
Parameters: `lookup` `SymbolLookup`: the symbol lookup resolving library functions.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
