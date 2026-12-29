---
title: "dev.elide.myna.values"
kind: "package"
id: "dev.elide.myna.values"
module: "Myna"
---

# ▣ dev.elide.myna.values

[Myna](../../../../index.md) · Every page: [llms.txt](../../../../llms.txt)

Package in Myna. Reference types generally default to non-null in this null-marked scope.

```java
@NullMarked

```

Annotation contracts include null-marked.

## Classes

- [`NativeValueTape`](NativeValueTape.md): Direct SVM loads from a native-owned value tape, with no per-node native calls.
- [`SimdNativeValueTape`](SimdNativeValueTape.md): Optional simdutf transcoding for bulk string materialization.
- [`ValueTape`](ValueTape.md): Read-only access to Myna value ABI v2, v3, and v4.
