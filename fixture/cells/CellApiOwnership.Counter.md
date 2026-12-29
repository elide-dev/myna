---
title: "CellApiOwnership.Counter"
description: "Lifecycle factories for owned resource Counter."
kind: "class"
id: "fixture.cells.CellApiOwnership$Counter"
module: "Myna"
---

# ◆ CellApiOwnership.Counter

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Class in [`fixture.cells`](index.md). Nested in [`CellApiOwnership`](CellApiOwnership.md).

```java
public static final class CellApiOwnership.Counter
```

Inheritance: `Object` > `Counter`

Lifecycle factories for owned resource `Counter`.

## Methods

### create(CellApiOwnership.ResourceFactory, long)
<a id="create(fixture.cells.CellApiOwnership.ResourceFactory,long)"></a>`public static <T> T create(CellApiOwnership.ResourceFactory<T> factory, long arg0)`. Null means native creation failed; the consumer is not called. Cite: `fixture/cells/CellApiOwnership.Counter.html#create(fixture.cells.CellApiOwnership.ResourceFactory,long)`
Type parameters: `<T>`: the consumer owner type.
Parameters: `factory` `CellApiOwnership.ResourceFactory<T>`: the consumer resource factory.
`arg0` `long`: the constructor argument.
Returns `T`: the adopted owner, or `null`.

### adoptUnsafe(long, CellApiOwnership.ResourceFactory)
<a id="adoptUnsafe(long,fixture.cells.CellApiOwnership.ResourceFactory)"></a>`public static <T> T adoptUnsafe(long address, CellApiOwnership.ResourceFactory<T> factory)`. Transfer sole ownership of a live allocation with no outstanding borrows. Cite: `fixture/cells/CellApiOwnership.Counter.html#adoptUnsafe(long,fixture.cells.CellApiOwnership.ResourceFactory)`
Type parameters: `<T>`: the consumer owner type.
Parameters: `address` `long`: the live native resource address.
`factory` `CellApiOwnership.ResourceFactory<T>`: the consumer resource factory.
Returns `T`: the adopted owner.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
