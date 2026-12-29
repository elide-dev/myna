---
title: "dev.elide.myna.backend"
kind: "package"
id: "dev.elide.myna.backend"
module: "Myna"
---

# ▣ dev.elide.myna.backend

[Myna](../../../../index.md) · Every page: [llms.txt](../../../../llms.txt)

Package in Myna. Reference types generally default to non-null in this null-marked scope.

```java
@NullMarked

```

Annotation contracts include null-marked.

## Interfaces

- [`Backend`](Backend.md): A pure projection of validated, normalized IR.

## Classes

- [`AttachExports`](AttachExports.md): Typed C entry shims for callers without a Graal isolate thread argument.
- [`ByValue`](ByValue.md): Native Image's C interface carries only primitives and words, so a by-value record crosses it in reference form: \<symbol\>\_myna\_ref, with records as const T \* and a record return through a trailing T \*result.
- [`CHeader`](CHeader.md): No description.
- [`CapturedImports`](CapturedImports.md): Preserve the native result and read thread-local error state before returning to Java.
- [`DynamicCalls`](DynamicCalls.md): Build-time call sites for MDC1 and MDA1 plans.
- [`JavaConstants`](JavaConstants.md): \<Class\>Constants.java: the descriptor's consts, enum values and flag masks as literal static final primitives, with flag predicates and name functions.
- [`JavaFfm`](JavaFfm.md): No description.
- [`JavaFormats`](JavaFormats.md): Java for persisted formats (myna#167): per family \<Family\>Nodes (constants, tables, the validating core and static accessors over byte\[\]), \<Family\>Writer and \<Family\>Exception; per format \<Format\>Reader.
- [`JavaSnapshots`](JavaSnapshots.md): Java backend for arena snapshots and discriminated sum-tables: per snapshot \<Name\>Snapshot (pure JDK 25 byte\[\] slice and MemorySegment readers, direct O(1) accessors, exhaustive variant tags and flyweight cursors), \<Name\>Writer, \<Name\>Exception, and optional \<Name\>NativeSnapshot (SubstrateVM Pointer reader).
- [`JniAbi`](JniAbi.md): Concrete JNI signatures, separate from the producer-neutral C ABI and its optimizer facts.
- [`Llvm`](Llvm.md): LLVM 23 declaration contracts.
- [`NativeImage`](NativeImage.md): No description.
- [`NativeImageDirectives`](NativeImageDirectives.md): The C context of the Native Image class, \<Class\>Directives.
- [`NativeImageForeign`](NativeImageForeign.md): Registers known FFM ABI shapes with Native Image before analysis; addresses stay runtime-bound.
- [`NativeImageProperties`](NativeImageProperties.md): Automatically consumed when the generated META-INF tree accompanies compiled bindings.
- [`NativeOwnership`](NativeOwnership.md): Consumer-owned SVM lifecycle integration; no prescribed GC registration or disposal mechanism.
- [`RustFfi`](RustFfi.md): No description.
- [`RustFormats`](RustFormats.md): formats.rs: one no\_std + alloc module per persisted-format family with a validating reader, typed views and a canonical writer (myna#167, docs/formats.md).
- [`RustSnapshots`](RustSnapshots.md): snapshots.rs: one no\_std + alloc module per declared Snapshot with 8-byte-aligned frozen buffers, O(1) borrowed arena cursors, exhaustive discriminated sum-table variant views, and worker-parallel shard merging (docs/snapshots.md).
- [`StaticJni`](StaticJni.md): Optional SVM JNI adapter: a real JNIEnv/jclass wrapper delegates to the raw C seam.
- [`TruffleCells`](TruffleCells.md): Typed Truffle cells over the module's existing bindings: one NativeCell per import, with language-neutral coercions from myna-truffle.
