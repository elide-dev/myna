---
title: "CellApiOwnership.NativeDestructor"
description: "Called exactly once by the consumer when its resource is no longer accessible."
kind: "interface"
id: "fixture.cells.CellApiOwnership$NativeDestructor"
module: "Myna"
---

# ◇ CellApiOwnership.NativeDestructor

[Myna](../../index.md) › [fixture.cells](index.md) · Every page: [llms.txt](../../llms.txt)

Interface in [`fixture.cells`](index.md). Nested in [`CellApiOwnership`](CellApiOwnership.md).

```java
@FunctionalInterface
public interface CellApiOwnership.NativeDestructor
```

Called exactly once by the consumer when its resource is no longer accessible.

## Methods

### destroy(long)
<a id="destroy(long)"></a>`void destroy(long address)`. Destroys the native resource at `address`. Cite: `fixture/cells/CellApiOwnership.NativeDestructor.html#destroy(long)`
Parameters: `address` `long`: the native resource address.
