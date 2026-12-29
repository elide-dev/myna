---
title: "NativeResource.Destructor"
description: "Frees one allocation; called at most once per resource, never with the null address."
kind: "interface"
id: "dev.elide.myna.truffle.NativeResource$Destructor"
module: "Myna"
---

# ◇ NativeResource.Destructor

[Myna](../../../../index.md) › [dev.elide.myna.truffle](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.truffle`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`NativeResource`](NativeResource.md).

```java
@FunctionalInterface
public interface NativeResource.Destructor
```

Frees one allocation; called at most once per resource, never with the null address.

## Methods

### destroy(long)
<a id="destroy(long)"></a>`void destroy(long address)`. Cite: `dev/elide/myna/truffle/NativeResource.Destructor.html#destroy(long)`
