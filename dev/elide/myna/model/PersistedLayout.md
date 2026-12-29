---
title: "PersistedLayout"
description: "The resolved byte layout of one family of a validated module: tags, offsets, sizes, reference targets and the per-format layout fingerprint."
kind: "class"
id: "dev.elide.myna.model.PersistedLayout"
module: "Myna"
---

# ◆ PersistedLayout

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class PersistedLayout
```

Inheritance: `Object` > `PersistedLayout`

The resolved byte layout of one family of a validated module: tags, offsets, sizes, reference targets and the per-format layout fingerprint. Every backend and the validator read layouts from here, so they cannot disagree.

## Fields

### module
<a id="module"></a>`public final Seam.Module module`. `Myna · dev.elide.myna.model.PersistedLayout#module` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#module`

### family
<a id="family"></a>`public final Persisted.Family family`. `Myna · dev.elide.myna.model.PersistedLayout#family` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#family`

### nodes
<a id="nodes"></a>`public final List<Persisted.Node> nodes`. `Myna · dev.elide.myna.model.PersistedLayout#nodes` `@NullMarked on package dev.elide.myna.model` The family's nodes, sorted by tag. Cite: `dev/elide/myna/model/PersistedLayout.html#nodes`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### elements
<a id="elements"></a>`public final List<Persisted.Element> elements`. `Myna · dev.elide.myna.model.PersistedLayout#elements` `@NullMarked on package dev.elide.myna.model` The family's elements, sorted by name. Cite: `dev/elide/myna/model/PersistedLayout.html#elements`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### kinds
<a id="kinds"></a>`public final List<Persisted.Kind> kinds`. `Myna · dev.elide.myna.model.PersistedLayout#kinds` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#kinds`

### unions
<a id="unions"></a>`public final List<Persisted.Union> unions`. `Myna · dev.elide.myna.model.PersistedLayout#unions` `@NullMarked on package dev.elide.myna.model` Value (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#unions`

### formats
<a id="formats"></a>`public final List<Persisted.Format> formats`. `Myna · dev.elide.myna.model.PersistedLayout#formats` `@NullMarked on package dev.elide.myna.model` The family's formats, sorted by name. Cite: `dev/elide/myna/model/PersistedLayout.html#formats`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### RUST_KEYWORDS
<a id="RUST_KEYWORDS"></a>`public static final Set<String> RUST_KEYWORDS`. `Myna · dev.elide.myna.model.PersistedLayout#RUST_KEYWORDS` `@NullMarked on package dev.elide.myna.model` Rust keywords, strict and reserved, through edition 2024. Cite: `dev/elide/myna/model/PersistedLayout.html#RUST_KEYWORDS`
Formats emit only Rust and Java, so these and `JAVA_KEYWORDS` are the only keywords their names must avoid.
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

### JAVA_KEYWORDS
<a id="JAVA_KEYWORDS"></a>`public static final Set<String> JAVA_KEYWORDS`. `Myna · dev.elide.myna.model.PersistedLayout#JAVA_KEYWORDS` `@NullMarked on package dev.elide.myna.model` Java keywords, literals and the restricted identifiers a generated name could hit. Cite: `dev/elide/myna/model/PersistedLayout.html#JAVA_KEYWORDS`
Value (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Methods

### of(Seam.Module)
<a id="of(dev.elide.myna.model.Seam.Module)"></a>`public static List<PersistedLayout> of(Seam.Module module)`. `Myna · dev.elide.myna.model.PersistedLayout#of(dev.elide.myna.model.Seam.Module)` `module · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#of(dev.elide.myna.model.Seam.Module)`
Returns `List<PersistedLayout>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### of(Seam.Module, String)
<a id="of(dev.elide.myna.model.Seam.Module,java.lang.String)"></a>`public static PersistedLayout of(Seam.Module module, String family)`. `Myna · dev.elide.myna.model.PersistedLayout#of(dev.elide.myna.model.Seam.Module,java.lang.String)` `module · @NullMarked on package dev.elide.myna.model` `family · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Parameters: `module` `Seam.Module` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#of(dev.elide.myna.model.Seam.Module,java.lang.String)`
`family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `PersistedLayout` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### node(String)
<a id="node(java.lang.String)"></a>`public Persisted.@Nullable Node node(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#node(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#node(java.lang.String)`

### nodeByTag(int)
<a id="nodeByTag(int)"></a>`public Persisted.@Nullable Node nodeByTag(int tag)`. `Myna · dev.elide.myna.model.PersistedLayout#nodeByTag(int)` `@Nullable · org.jspecify.annotations.Nullable` Cite: `dev/elide/myna/model/PersistedLayout.html#nodeByTag(int)`

### element(String)
<a id="element(java.lang.String)"></a>`public Persisted.@Nullable Element element(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#element(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#element(java.lang.String)`

### kind(String)
<a id="kind(java.lang.String)"></a>`public Persisted.@Nullable Kind kind(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#kind(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#kind(java.lang.String)`

### union(String)
<a id="union(java.lang.String)"></a>`public Persisted.@Nullable Union union(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#union(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#union(java.lang.String)`

### unionElements(Persisted.Union)
<a id="unionElements(dev.elide.myna.model.Persisted.Union)"></a>`public List<Persisted.Element> unionElements(Persisted.Union u)`. `Myna · dev.elide.myna.model.PersistedLayout#unionElements(dev.elide.myna.model.Persisted.Union)` `u · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` A union's elements, sorted by tag. Cite: `dev/elide/myna/model/PersistedLayout.html#unionElements(dev.elide.myna.model.Persisted.Union)`
Parameters: `u` `Persisted.Union` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `List<Persisted.Element>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### width(Persisted.Member)
<a id="width(dev.elide.myna.model.Persisted.Member)"></a>`public static int width(Persisted.Member m)`. `Myna · dev.elide.myna.model.PersistedLayout#width(dev.elide.myna.model.Persisted.Member)` `m · @NullMarked on package dev.elide.myna.model` The bytes a member occupies in the fixed part. Cite: `dev/elide/myna/model/PersistedLayout.html#width(dev.elide.myna.model.Persisted.Member)`
Parameters: `m` `Persisted.Member` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### scalarWidth(Seam.Scalar)
<a id="scalarWidth(dev.elide.myna.model.Seam.Scalar)"></a>`public static int scalarWidth(Seam.Scalar s)`. `Myna · dev.elide.myna.model.PersistedLayout#scalarWidth(dev.elide.myna.model.Seam.Scalar)` `s · @NullMarked on package dev.elide.myna.model` Parameters: `s` `Seam.Scalar` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#scalarWidth(dev.elide.myna.model.Seam.Scalar)`

### pad4(long)
<a id="pad4(long)"></a>`public static long pad4(long n)`. Cite: `dev/elide/myna/model/PersistedLayout.html#pad4(long)`

### offsets(List, int)
<a id="offsets(java.util.List,int)"></a>`public static int[] offsets(List<Persisted.Member> members, int start)`. `Myna · dev.elide.myna.model.PersistedLayout#offsets(java.util.List,int)` `members · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The offset of each member's fixed slot from the start of its node or element. Cite: `dev/elide/myna/model/PersistedLayout.html#offsets(java.util.List,int)`
Parameters: `members` `List<Persisted.Member>` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `int[]` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fixedEnd(Persisted.Node)
<a id="fixedEnd(dev.elide.myna.model.Persisted.Node)"></a>`public static int fixedEnd(Persisted.Node n)`. `Myna · dev.elide.myna.model.PersistedLayout#fixedEnd(dev.elide.myna.model.Persisted.Node)` `n · @NullMarked on package dev.elide.myna.model` The node's tag word plus its fixed part, before the padding to 4. Cite: `dev/elide/myna/model/PersistedLayout.html#fixedEnd(dev.elide.myna.model.Persisted.Node)`
Parameters: `n` `Persisted.Node` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### elementSize(Persisted.Element)
<a id="elementSize(dev.elide.myna.model.Persisted.Element)"></a>`public static int elementSize(Persisted.Element e)`. `Myna · dev.elide.myna.model.PersistedLayout#elementSize(dev.elide.myna.model.Persisted.Element)` `e · @NullMarked on package dev.elide.myna.model` An element's size: its tag word when tagged, its members, padded to 4. Cite: `dev/elide/myna/model/PersistedLayout.html#elementSize(dev.elide.myna.model.Persisted.Element)`
Parameters: `e` `Persisted.Element` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### targets(String)
<a id="targets(java.lang.String)"></a>`public SortedSet<Integer> targets(String target)`. `Myna · dev.elide.myna.model.PersistedLayout#targets(java.lang.String)` `target · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The node tags a `node=` target admits, sorted. Cite: `dev/elide/myna/model/PersistedLayout.html#targets(java.lang.String)`
Parameters: `target` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `SortedSet<Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### roots(Persisted.Format)
<a id="roots(dev.elide.myna.model.Persisted.Format)"></a>`public SortedSet<Integer> roots(Persisted.Format f)`. `Myna · dev.elide.myna.model.PersistedLayout#roots(dev.elide.myna.model.Persisted.Format)` `f · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The node tags a format's root line admits, sorted. Cite: `dev/elide/myna/model/PersistedLayout.html#roots(dev.elide.myna.model.Persisted.Format)`
Parameters: `f` `Persisted.Format` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `SortedSet<Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### accepted(Persisted.Format)
<a id="accepted(dev.elide.myna.model.Persisted.Format)"></a>`public SortedSet<Integer> accepted(Persisted.Format f)`. `Myna · dev.elide.myna.model.PersistedLayout#accepted(dev.elide.myna.model.Persisted.Format)` `f · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The node tags a format accepts: everything reachable from its roots through declared targets. Cite: `dev/elide/myna/model/PersistedLayout.html#accepted(dev.elide.myna.model.Persisted.Format)`
Parameters: `f` `Persisted.Format` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `SortedSet<Integer>` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### enumGroup(String)
<a id="enumGroup(java.lang.String)"></a>`public Seam.@Nullable EnumGroup enumGroup(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#enumGroup(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#enumGroup(java.lang.String)`

### flagSet(String)
<a id="flagSet(java.lang.String)"></a>`public Seam.@Nullable FlagSet flagSet(String name)`. `Myna · dev.elide.myna.model.PersistedLayout#flagSet(java.lang.String)` `@Nullable · org.jspecify.annotations.Nullable` `name · @NullMarked on package dev.elide.myna.model` Parameters: `name` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model). Cite: `dev/elide/myna/model/PersistedLayout.html#flagSet(java.lang.String)`

### layoutJson(Persisted.Format)
<a id="layoutJson(dev.elide.myna.model.Persisted.Format)"></a>`public String layoutJson(Persisted.Format f)`. `Myna · dev.elide.myna.model.PersistedLayout#layoutJson(dev.elide.myna.model.Persisted.Format)` `f · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The canonical JSON the layout fingerprint hashes: numbers and fixed keys only, no names. Cite: `dev/elide/myna/model/PersistedLayout.html#layoutJson(dev.elide.myna.model.Persisted.Format)`
Parameters: `f` `Persisted.Format` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fingerprint(Persisted.Format)
<a id="fingerprint(dev.elide.myna.model.Persisted.Format)"></a>`public String fingerprint(Persisted.Format f)`. `Myna · dev.elide.myna.model.PersistedLayout#fingerprint(dev.elide.myna.model.Persisted.Format)` `f · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The first 8 bytes of the SHA-256 of `layoutJson`, as 16 lowercase hex digits. Cite: `dev/elide/myna/model/PersistedLayout.html#fingerprint(dev.elide.myna.model.Persisted.Format)`
Parameters: `f` `Persisted.Format` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### fingerprintWord(Persisted.Format)
<a id="fingerprintWord(dev.elide.myna.model.Persisted.Format)"></a>`public long fingerprintWord(Persisted.Format f)`. `Myna · dev.elide.myna.model.PersistedLayout#fingerprintWord(dev.elide.myna.model.Persisted.Format)` `f · @NullMarked on package dev.elide.myna.model` `fingerprint` as the little-endian `u64` the file header carries. Cite: `dev/elide/myna/model/PersistedLayout.html#fingerprintWord(dev.elide.myna.model.Persisted.Format)`
Parameters: `f` `Persisted.Format` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### snake(String)
<a id="snake(java.lang.String)"></a>`public static String snake(String camel)`. `Myna · dev.elide.myna.model.PersistedLayout#snake(java.lang.String)` `camel · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Lower snake case of an upper camel case name. Cite: `dev/elide/myna/model/PersistedLayout.html#snake(java.lang.String)`
Parameters: `camel` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustEscape(String)
<a id="rustEscape(java.lang.String)"></a>`public static String rustEscape(String derived)`. `Myna · dev.elide.myna.model.PersistedLayout#rustEscape(java.lang.String)` `derived · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` A Rust name derived from a declared type name (a family module or a writer method): ` Return` becomes `return_` rather than the keyword. Cite: `dev/elide/myna/model/PersistedLayout.html#rustEscape(java.lang.String)`
Parameters: `derived` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaEscape(String)
<a id="javaEscape(java.lang.String)"></a>`public static String javaEscape(String derived)`. `Myna · dev.elide.myna.model.PersistedLayout#javaEscape(java.lang.String)` `derived · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` `rustEscape` for Java: a node `Return` has the writer method `return_`. Cite: `dev/elide/myna/model/PersistedLayout.html#javaEscape(java.lang.String)`
Parameters: `derived` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustWriterMethod(String)
<a id="rustWriterMethod(java.lang.String)"></a>`public static String rustWriterMethod(String node)`. `Myna · dev.elide.myna.model.PersistedLayout#rustWriterMethod(java.lang.String)` `node · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Rust writer method of a node. Cite: `dev/elide/myna/model/PersistedLayout.html#rustWriterMethod(java.lang.String)`
Parameters: `node` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaWriterMethod(String)
<a id="javaWriterMethod(java.lang.String)"></a>`public static String javaWriterMethod(String node)`. `Myna · dev.elide.myna.model.PersistedLayout#javaWriterMethod(java.lang.String)` `node · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Java writer method of a node: its name with a lowercase first letter. Cite: `dev/elide/myna/model/PersistedLayout.html#javaWriterMethod(java.lang.String)`
Parameters: `node` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### rustModule(String)
<a id="rustModule(java.lang.String)"></a>`public static String rustModule(String family)`. `Myna · dev.elide.myna.model.PersistedLayout#rustModule(java.lang.String)` `family · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` The Rust module of a family. Cite: `dev/elide/myna/model/PersistedLayout.html#rustModule(java.lang.String)`
Parameters: `family` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

### javaMemberName(String)
<a id="javaMemberName(java.lang.String)"></a>`public static String javaMemberName(String member)`. `Myna · dev.elide.myna.model.PersistedLayout#javaMemberName(java.lang.String)` `member · @NullMarked on package dev.elide.myna.model` `Returns · @NullMarked on package dev.elide.myna.model` Java writer parameter or record component for a persisted member. Cite: `dev/elide/myna/model/PersistedLayout.html#javaMemberName(java.lang.String)`
Parameters: `member` `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.model).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
