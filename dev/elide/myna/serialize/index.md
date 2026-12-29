---
title: "dev.elide.myna.serialize"
kind: "package"
id: "dev.elide.myna.serialize"
module: "Myna"
---

# ▣ dev.elide.myna.serialize

[Myna](../../../../index.md) · Every page: [llms.txt](../../../../llms.txt)

Package in Myna. Reference types generally default to non-null in this null-marked scope.

```java
@NullMarked

```

Annotation contracts include null-marked.

## Classes

- [`Fingerprint`](Fingerprint.md): One generation's canonical seam.json and ABI fingerprint, each computed at most once and only when first asked for.
- [`SeamJson`](SeamJson.md): Canonical serialization with explicit provenance; no reflection or host-dependent values.
