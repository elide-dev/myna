---
title: "OwnedOwnership.Ticket"
description: "Lifecycle factories for owned resource Ticket."
kind: "class"
id: "fixture.constants.owned.OwnedOwnership$Ticket"
module: "Myna"
---

# ◆ OwnedOwnership.Ticket

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Class in [`fixture.constants.owned`](index.md). Nested in [`OwnedOwnership`](OwnedOwnership.md).

```java
public static final class OwnedOwnership.Ticket
```

Inheritance: `Object` > `Ticket`

Lifecycle factories for owned resource `Ticket`.

## Methods

### create(OwnedOwnership.ResourceFactory)
<a id="create(fixture.constants.owned.OwnedOwnership.ResourceFactory)"></a>`public static <T> T create(OwnedOwnership.ResourceFactory<T> factory)`. Null means native creation failed; the consumer is not called. Cite: `fixture/constants/owned/OwnedOwnership.Ticket.html#create(fixture.constants.owned.OwnedOwnership.ResourceFactory)`
Type parameters: `<T>`: the consumer owner type.
Parameters: `factory` `OwnedOwnership.ResourceFactory<T>`: the consumer resource factory.
Returns `T`: the adopted owner, or `null`.

### adoptUnsafe(long, OwnedOwnership.ResourceFactory)
<a id="adoptUnsafe(long,fixture.constants.owned.OwnedOwnership.ResourceFactory)"></a>`public static <T> T adoptUnsafe(long address, OwnedOwnership.ResourceFactory<T> factory)`. Transfer sole ownership of a live allocation with no outstanding borrows. Cite: `fixture/constants/owned/OwnedOwnership.Ticket.html#adoptUnsafe(long,fixture.constants.owned.OwnedOwnership.ResourceFactory)`
Type parameters: `<T>`: the consumer owner type.
Parameters: `address` `long`: the live native resource address.
`factory` `OwnedOwnership.ResourceFactory<T>`: the consumer resource factory.
Returns `T`: the adopted owner.

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
