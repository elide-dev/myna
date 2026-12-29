---
title: "Persisted"
description: "Persisted formats (myna#167): versioned byte layouts of tagged nodes with backward references, declared as families of nodes and the formats over them."
kind: "class"
id: "dev.elide.myna.model.Persisted"
module: "Myna"
---

# ◆ Persisted

[Myna](../../../../index.md) › [dev.elide.myna.model](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.model`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Persisted
```

Inheritance: `Object` > `Persisted`

Persisted formats (myna#167): versioned byte layouts of tagged nodes with backward references, declared as families of nodes and the formats over them. See `docs/formats.md`.

## Nested types

- [`Persisted.Declarations`](Persisted.Declarations.md) (record): Every persisted-format declaration of a module, each list sorted by name.
- [`Persisted.Element`](Persisted.Element.md) (record): An inline element; tag is null for an element used untagged through element=.
- [`Persisted.Family`](Persisted.Family.md) (record): No description.
- [`Persisted.Format`](Persisted.Format.md) (record): No description.
- [`Persisted.Kind`](Persisted.Kind.md) (record): No description.
- [`Persisted.Limits`](Persisted.Limits.md) (record): The five required format limits.
- [`Persisted.Member`](Persisted.Member.md) (record): One member of a node or element, in wire order.
- [`Persisted.MemberKind`](Persisted.MemberKind.md) (enum class): No description.
- [`Persisted.Node`](Persisted.Node.md) (record): No description.
- [`Persisted.Sharing`](Persisted.Sharing.md) (enum class): No description.
- [`Persisted.Union`](Persisted.Union.md) (record): No description.

## Fields

### WIRE_RULES
<a id="WIRE_RULES"></a>`public static final int WIRE_RULES`. Bumped only when Myna changes how a descriptor maps to bytes; part of every layout hash. Cite: `dev/elide/myna/model/Persisted.html#WIRE_RULES`
Constant value: `1`.

### HEADER_BYTES
<a id="HEADER_BYTES"></a>`public static final int HEADER_BYTES`. The fixed header size in bytes. Cite: `dev/elide/myna/model/Persisted.html#HEADER_BYTES`
Constant value: `40`.

### NO_REF
<a id="NO_REF"></a>`public static final long NO_REF`. The encoded absent optional reference. Cite: `dev/elide/myna/model/Persisted.html#NO_REF`
Constant value: `4294967295L`.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
