---
title: "OwnedOwnership.NativeDestructor"
description: "Called exactly once by the consumer when its resource is no longer accessible."
kind: "interface"
id: "fixture.constants.owned.OwnedOwnership$NativeDestructor"
module: "Myna"
---

# ◇ OwnedOwnership.NativeDestructor

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Interface in [`fixture.constants.owned`](index.md). Nested in [`OwnedOwnership`](OwnedOwnership.md).

```java
@FunctionalInterface
public interface OwnedOwnership.NativeDestructor
```

Called exactly once by the consumer when its resource is no longer accessible.

## Methods

### destroy(long)
<a id="destroy(long)"></a>`void destroy(long address)`. Destroys the native resource at `address`. Cite: `fixture/constants/owned/OwnedOwnership.NativeDestructor.html#destroy(long)`
Parameters: `address` `long`: the native resource address.
