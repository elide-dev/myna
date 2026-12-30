# Optional adapters: FFM and Static JNI

## Direction: November 2026 through November 2027

Keep Substrate VM direct bindings as the primary runtime and performance target. Maintain JVM Panama and SVM static JNI as optional adapters over the same producer-neutral seam. Preserve explicit ownership, ABI compatibility, bounded native-leaf contracts, and consumer-controlled allocation.

Over the next year, prioritize differential ABI fuzzing, generated-adapter sanitizer coverage, repeatable matched buffer/record/callback/resource benchmarks, and target-hardware conformance. Improve build reproducibility, dependency monitoring, diagnostic quality, and documented downstream migration. Schedule ABI extensions such as by-value record callbacks only with a versioned contract and executable acceptance tests; these are directions rather than promised delivery dates.

Do not turn Myna into a JSON parser, object materializer, native-code sandbox, or general object/array JNI bridge. Keep parser-specific integration in downstream adapters. Dynamic JNI on HotSpot, implicit cleaners, automatic ownership inference, and unsupported-platform performance claims are outside this roadmap. Runtime support and supported toolchain changes require evidence, not just successful code generation.

## Current architecture

The CLI parses seam text into the typed `Seam` model, validates ABI and optimizer facts, then feeds language backends and canonical descriptor serialization. Backends generate C/Rust interfaces, direct SVM bindings, FFM adapters, and optional static JNI glue from that shared model. The separate LLVM applicator verifies and attaches approved contracts to bitcode, archive members, and FatLTO payloads before linking. Native Image hosted features register ABI adapters at image build time; symbol addresses are resolved at runtime.

The value SDK is a separate producer-neutral tape ABI with Rust and C++ producers and Java readers. Allocator ownership and borrowed-region lifetimes cross the native boundary explicitly. Tests exercise each component and real end-to-end compiled bindings. The [security assurance](../SECURITY.md#security-requirements-and-assurance) describes the trust boundaries; the sections below specify the adapter interfaces.

Substrate VM remains the primary target. JVM support uses Java 25 FFM (Panama); static JNI targets Substrate VM. These adapters do not change the direct C API or its default native-leaf policy. See the [Native Image performance design](performance.md).

The canonical seam remains producer-neutral. FFM descriptors project the C ABI; `JniAbi` separately computes the concrete JNI carriers, implicit arguments, descriptors and mangled symbols. JNI handles never replace pointer types in the canonical seam. Generator 0.9.0 fingerprints include explicit static FFM callback policies.

## FFM

The generated Native Image feature registers ordinary and critical downcalls, generic
upcalls and declared static targets through the SDK's `ForeignAccess` in
`afterRegistration`, with an unconditional access condition. A hosted-only
capability check keeps generated source compatible with SDKs that lack
`getForeignAccess()`. Those SDKs use `RuntimeForeignAccess` in `duringSetup`.
On either SDK, receiver-bound direct stubs register only when analysis reaches the
corresponding `createDirect` method. The feature never retains the registration
access object for analysis.

Generated FFM APIs provide:

- Loader-scoped typed static calls and `SymbolLookup` method-handle factories. A static call to a native leaf (the binding ABI 2 default) is a critical downcall: like the direct Native Image leaf, it skips the thread-state transition. On HotSpot a critical call also holds off garbage collection until it returns, so the leaf contract (bounded, nonblocking, never re-entering Java) matters on both runtimes. Declare `native_leaf=false@explicit_contract` for any import that can block or call back. Static calls pass the `loaderLookup` address as a global-scope segment; that library stays loaded while the binding class's loader is reachable.
- `ApiFFM.LoaderHandles.NAME().invokeExact(...)` exposes the typed loader entry as a constant method handle where the typed and raw carriers match. Imports with widened small unsigned inputs are excluded. The declaration selects the transition. The address resolves on first call at run time. Keep the accessor visible at the call site so Native Image can fold the handle. Storing it in a runtime field can bring back boxing. Use the explicit lookup factory for a different library, scope or transition.
- `new ApiFFM.LibraryBinding(lookup)` or `new ApiFFM.LibraryBinding(path, arena)` for independent library bindings. The caller owns the arena. Missing symbols fail when called, so an import library need not provide Native Image exports. Closing the library arena invalidates its symbol segments. `binding.NAME_address()` returns the address the binding resolved for an import, for a symbol handed to native code rather than called (a callback given to another library): the same lookup result, never a second lookup, held by the binding at run time and never in the image heap; it throws `UnsatisfiedLinkError` for a missing symbol, as a call does. The Native Image class has the same accessor, `Api.NAME_address()`, returning a `CFunctionPointer`: the image links each import's symbol as a `CGlobalData` (the mechanism its native leaves already use) and reads the relocated address at run time, so no address is placed in the image heap. The same collision rule applies.
- For each function with `borrow` declarations, a typed overload taking a native `MemorySegment` for each borrowed buffer and deriving each byte length. It rejects heap memory, closed segments, wrong-thread access, incompatible read-only memory and lengths outside the ABI carrier, for every buffer and before the call. Empty buffers use non-null temporary storage, so a buffer that is present never has the null address. A nullable buffer may instead be absent (`null`, or a native segment of length zero at address zero such as `MemorySegment.NULL`): it is not validated and passes the null pointer with length zero. The call does not retain the buffers. Other pointer parameters pass through as the `MemorySegment`s of the raw binding, unchecked.
- For each resource, `ApiFFM.ResourceName.create(binding, factory, ...)`. The consumer factory receives the address, the declared destructor and any required thread. It assumes sole ownership on successful non-null return; failed adoption destroys the allocation. Null native creation bypasses the factory. The consumer must guard borrows, arrange exactly-once destruction, and keep the library arena alive through destruction. This API does not impose a cleaner or GC mechanism.
- By-value imports using the JDK's target-specific C ABI lowering, including caller-provided allocation for record results. Native Image exports retain their explicit reference lowering and isolate argument.
- Scoped callback factories and hosted registration for dynamic and declared static targets.
- `function(lookup, true)` for an explicitly requested critical downcall. It rejects functions outside the native-leaf contract. `false` selects the ordinary transition. Critical calls do not permit heap segments. Both configurations are registered for AOT use. When the transition and carriers match the typed entry and the resolved global symbol matches the loader symbol, the factory returns a handle to that entry. Scoped symbols, different addresses, widened unsigned arguments and other transition policies keep the linker-bound handle. Prefer typed calls for hot loops to avoid dynamic method-handle invocation.
- `new ApiFFM.CriticalLibraryBinding(lookup)` (also `Path, Arena`) exposes typed calls only for native leaves. Construct it once and reuse it for repeated critical calls in Native Image. At binding time, a global native symbol that matches both the loader and the cached static address can use the static adapter. This costs an extra loader lookup during setup. Scoped and redirected symbols continue through the original segment, retaining its lifetime checks. The address-free adapters initialize at image build time. The method-handle factories remain available for dynamic invocation.

```java
try (var library = Arena.ofConfined(); var memory = Arena.ofConfined()) {
    var api = new NativeApiFFM.LibraryBinding(Path.of("libownership.so"), library);
    var bytes = memory.allocateFrom(ValueLayout.JAVA_BYTE, (byte) 1, (byte) 2);
    long sum = api.checksum(bytes); // declared borrow derives length=2
}
```

Each callback signature emits `NameCallback`, `Name_CALLBACK_DESCRIPTOR` and `NameUpcalls`. `NameUpcalls.create(callback, sentinel, arena)` catches Java exceptions and returns the supplied sentinel. Void callbacks omit the sentinel and discard exceptions; callers needing diagnostics must catch and report inside their callback. Pointer sentinels must remain valid and satisfy the callback ABI. By-value record callback parameters and returns are rejected by the canonical seam validator; use explicit pointers to caller-owned storage. The arena owns the stub and retains its target. Native code must stop using the stub before that arena closes. Use a shared arena when native threads may invoke the callback; confined arenas impose the owning-thread restriction.

For a callback selected at runtime, `create(callback, sentinel, arena)` and `createDirect(callback, sentinel, arena)` bind the callback and sentinel to one receiver. The generated Native Image feature registers its invocation method when analysis reaches the direct factory. The pinned Elide GraalVM supports these receiver-bound upcalls. Use `createGeneric(callback, sentinel, arena)` for the shared ABI stub when registration cost dominates. Images using only that factory and fixed callbacks omit the specialized receiver stub. Each registration retains its callback for the arena's lifetime and preserves the original C signature, even without a user-data parameter. Void callbacks omit the sentinel.

A known static callback target can declare an integer status policy:

```text
callback Reducer return=i64 ffm_java=fixture.CallbackOps.reduce ffm_sentinel=-1
  param left type=i64
  param right type=i64
end
```

This emits `ReducerUpcalls.create(arena)` and registers its static exception-translating method handle as a direct upcall. Static targets support `i32` and `i64` status returns, or `void` with no sentinel. For a fixed notification hook, declare `ffm_java` and use `create(arena)` to select the direct stub. Adapter method handles initialize at image build time; library addresses and upcall segments are created at runtime. No process address enters the image heap.

An ordinary JVM downcall uses the raw C ABI. Calling a Native Image export still requires that export's isolate-thread argument. FFM does not create or erase isolate setup requirements. See the [JDK FFM upcall guide](https://docs.oracle.com/en/java/javase/25/core/upcalls-passing-java-code-function-pointer-foreign-function.html) and [Native Image FFM registration requirements](https://docs.oracle.com/en/graalvm/jdk/25/docs/reference-manual/native-image/native-code-interoperability/ffm-api/).

## Static JNI for Substrate VM

`myna generate INPUT.seam --out generated --jni` additionally emits:

- `ApiJNI.java`: static native declarations, runtime library loading, and checked direct-buffer overloads.
- `seam-jni.c`: real JNI wrappers delegating to raw C implementations, plus `JNI_OnLoad_<module>_jni`.
- `seam-jni.h` and `seam-jni.rs`: the actual JNI signatures, including `JNIEnv*`, `jclass`, JNI primitive carriers and local object handles.
- `seam-jni.ll`: raw seam contracts and separate JNI wrapper declarations. Raw optimizer effects are not copied onto JNI wrappers.
- `lib<module>_jni.a.symbols`: the generated JNI symbol manifest required by the pinned SVM linker.
- Native Image properties selecting optional static JNI linkage and runtime initialization of the JNI class.

Compile the wrapper with the pinned LLVM toolchain and JNI headers from `$GRAALVM_HOME/include` and its platform subdirectory. Apply `seam-jni.ll` to the wrapper bitcode before ThinLTO, combine it with the raw implementation into `lib<module>_jni.a` using `$AR` (the pinned `llvm-ar`), and place its generated `.symbols` file beside it. Supply the directory through `-H:CLibraryPath=...` and retain generated `META-INF` resources when compiling Java. The `test_static_jni_archive` integration test provides an executable build recipe and retains the annotated bitcode, IR and executable disassembly.

Java `long` carries explicitly unsafe off-heap addresses. A by-value record argument uses an address to its record storage; a record result uses an additional trailing destination address. C performs the actual by-value call. Address callers must preserve allocation ownership, alignment, extent and lifetime. Narrow unsigned values preserve their bit patterns in signed JNI Java carriers. JNI `boolean` uses `jboolean`/`u8`, not Rust `bool`.

Declared byte-buffer borrows additionally accept `ByteBuffer`: one overload per function, taking a buffer for each borrow while other pointers stay `long` addresses. These overloads require direct buffers, use only the remaining range, preserve the original position, and reject read-only memory for writable borrows. A `null` `ByteBuffer` for a nullable buffer is an absent one: nothing is checked, and the C adapter passes `NULL` with length zero where any other invalid buffer raises `IllegalArgumentException`. They check the backing segment's liveness and thread accessibility before JNI entry. These checks do not acquire or pin its arena: the caller must prevent concurrent or callback-driven arena closure until the call returns. Use FFM segment borrows when scope acquisition is required. JNI object references are local to the call; wrappers retain no global references. Generated error paths preserve pending exceptions and release temporary local references. No JNI array or string acquisition occurs: arbitrary objects, arrays, strings and persistent JNI references are outside this adapter's exposed type system. Native-thread callbacks use the scoped FFM stubs above, including attachment and exception handling supplied by the runtime.

The selected lifecycle is a library statically linked into SVM, discovered through a literal runtime `System.loadLibrary` and `JNI_OnLoad_<library>`. There is no unload-time global state or generated unload hook. Dynamic JNI loading/class-loader unloading on HotSpot is not part of this adapter; use Panama there. See the [JNI static-library lifecycle](https://docs.oracle.com/en/java/javase/25/docs/specs/jni/invocation.html#support-for-statically-linked-libraries).

## Acceptance and evidence

`mise run test` exercises the shared scalar-plus-buffer operations through Rust, the Native Image C API, JVM FFM and static JNI. Fixtures cover invalid inputs, null allocation, failed ownership adoption and cleanup (including suppressed cleanup errors), native-thread callbacks, exception-to-status conversion, arena closure and repeated FFM library lifetimes. Confined resource fixtures exercise the creator-thread obligation, rejected cross-thread access and destruction, repeated release, and adoption failure cleanup through JVM/SVM FFM and the direct SVM API. The consumer implements these access and destruction guards; the generator supplies the required thread. JVM and SVM execute the FFM narrow-carrier and by-value record fixture; SVM also executes the JNI lowering against the same Rust functions. Critical calls additionally exercise both record ABI classes, heap rejection, closed and wrong-thread scopes, and concurrent allocation with observed collections. Callback fixtures execute unsigned returns, floating-point, void and pointer success/failure policies; CLI regressions verify record callback rejection. CI is configured for host ABI checks on macOS ARM64 and Linux x86-64; other supported triples require execution on their own hardware before claiming conformance there.

Run `mise run lint` and `python3 scripts/check-hygiene.py` alongside the full test gate. Native Image machine code is not LLVM IR. Retained JNI wrapper bitcode and disassembly describe different compilation stages. The [comparison harness](benchmarking.md) separates normal, native-leaf, typed critical, runtime-bound critical and static JNI scalar paths. Production generator coverage is not generated-adapter runtime coverage, and scalar timing does not establish buffer, callback or resource performance.

Remaining acceptance work includes differential ABI fuzzing across generated signatures and target hardware, sanitizer execution of generated JNI adapters, and matched buffer/record/callback/resource performance workloads. By-value record callbacks require an ABI extension before runtime acceptance applies. Static JNI remains a compatibility adapter with normal JNI transitions; a native-leaf declaration does not turn a JNI wrapper that calls `JNIEnv` into a critical native method.
