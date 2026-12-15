![Myna](./docs/banner.png)

[![CI](https://github.com/elide-dev/myna/actions/workflows/on.push.yml/badge.svg)](https://github.com/elide-dev/myna/actions/workflows/on.push.yml)
[![CodSpeed](https://img.shields.io/endpoint?url=https://codspeed.io/badge.json)](https://app.codspeed.io/elide-dev/myna?utm_source=badge)
[![codecov](https://codecov.io/gh/elide-dev/myna/graph/badge.svg?token=LynXFKjtbf)](https://codecov.io/gh/elide-dev/myna)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/elide-dev/myna/badge)](https://scorecard.dev/viewer/?uri=github.com/elide-dev/myna)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/16413/badge)](https://www.bestpractices.dev/en/projects/16413)
[![License: Apache-2.0 OR MIT](https://img.shields.io/badge/license-Apache--2.0%20OR%20MIT-blue)](LICENSE)
[![Discord](https://img.shields.io/discord/1119121740161884252?b2&logo=discord&logoColor=white&label=Discord)](https://elide.dev/discord)
![Java 25+](https://img.shields.io/badge/-Java%2025%2B-blue.svg?logo=openjdk&logoColor=white)
![Rust 2024](https://img.shields.io/badge/-Rust%202024-orange.svg?logo=rust&logoColor=white)

# Myna

Generate typed C-ABI bindings between Java, Rust, and C/C++ from one `.seam` file. Myna targets **GraalVM Native Image / Substrate VM first**, with Java 25 FFM bindings for JVM callers. It also emits C headers, Rust FFI, ABI descriptors, and LLVM 23 optimizer contracts.

## One binding, from Seam to native code

This example follows a signed 64-bit increment through the generated API to its C implementation. The function meets the default native-leaf contract: short, bounded, nonblocking, and unable to reenter Java. Its arithmetic precondition is `value < INT64_MAX`.

**1. Describe the native function.** The following excerpt from the [tested Seam fixture](tests/fast/fast.seam) declares its symbol, argument, return type, and static library:

```text
module fast_fixture target=aarch64-apple-darwin java_package=fixture.fast java_class=FastApi c_context=fixture.fast.Directives c_library=fastfixture c_library_static=true
import increment symbol=myna_fast_increment return=i64 error=no_failure
  param value type=i64
end
```

Generate the bindings after [building Myna](#build-and-use):

```sh
build/dist/myna generate tests/fast/fast.seam --out build/fast-example
# For Linux x86-64, add: --target x86_64-unknown-linux-gnu
```

**2. Myna generates the Java declarations.** The direct SVM backend uses internal APIs from the pinned Elide GraalVM distribution. These selected members of `FastApi` show the typed pointer and inlineable wrapper; imports, class annotations, and symbol-initialization helpers are omitted:

```java
// FastApi.java — generated for Native Image
public interface increment_Leaf extends CFunctionPointer {
    @AlwaysInline("Myna binding ABI 2 native leaf")
    @Uninterruptible(reason = "Bounded primitive/word native leaf; no Java reentry",
                     mayBeInlined = true)
    @InvokeCFunctionPointer(transition = CFunction.Transition.NO_TRANSITION)
    long invoke(long value);
}
@AlwaysInline("Myna native leaf call")
public static long increment(long value) {
    return MynaSymbols.increment.get().invoke(value);
}
```

The generated JVM adapter describes the same signature with Java 25 FFM. This factory creates an ordinary FFM downcall; the direct SVM microbenchmark below measures a different call path:

```java
// FastApiFFM.java — generated for the JVM
public static final FunctionDescriptor increment_DESCRIPTOR =
    FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG);
public static MethodHandle increment(SymbolLookup lookup) {
    return Linker.nativeLinker().downcallHandle(
        lookup.find("myna_fast_increment").orElseThrow(
            () -> new UnsatisfiedLinkError("myna_fast_increment")), increment_DESCRIPTOR);
}
```

**3. Call the native function.** In an SVM application, the statically linked call is simply:

```java
long answer = FastApi.increment(41); // 42
```

On the JVM, resolve the shared library explicitly and keep its arena alive for the call:

```java
try (var arena = Arena.ofConfined()) {
    var lookup = SymbolLookup.libraryLookup(libraryPath, arena);
    var increment = FastApiFFM.increment(lookup);
    long answer = (long) increment.invokeExact(41L); // 42
}
```

Here `libraryPath` is a `Path` to your platform's shared library; enable JVM native access with `--enable-native-access=ALL-UNNAMED`. The caller handles `Throwable` from `invokeExact`. Both APIs reach the same C implementation:

```c
#include <stdint.h>

// Precondition: value < INT64_MAX.
int64_t myna_fast_increment(int64_t value) {
    return value + 1;
}
```

For SVM, compile the C implementation into `libfastfixture.a` and compile the [library-path directives](tests/fast/Directives.java) alongside the bindings. Pass `-Dmyna.fast.libraryPath=/absolute/path/to/library-directory` to the Native Image builder, and include the generated `META-INF/native-image/` resources with the compiled classes. The [Native Image integration test](tests/native_image_integration.py) builds and runs this path, including default calls under concurrent GC. See [the adapter guide](docs/jvm-roadmap.md) for shared-library and FFM setup.

Direct leaf bindings can also be called from Truffle-compiled code. The [Truffle guest guide](docs/truffle-guests.md) lists the compiler-version requirements for transitioning and FFM calls. With `truffle_cells=true` the generator also emits [Truffle native cells](docs/truffle-cells.md): one guest-callable cell per import, measured at the direct call's cost for leaves and transitions.

Calls that cannot meet the bounded, nonblocking, non-reentrant leaf contract must declare `native_leaf=false@explicit_contract`. Myna checks declared contracts for consistency; the native implementation must obey them.

## Native-call microbenchmark

In the November 10, 2026 rerun on Linux x86-64 (Threadripper PRO 9965WX), generated SVM identity loops take **0.792 ns/call**. Handwritten Native Image `@CFunction(transition = NO_TRANSITION)` bindings to the same native function take **1.482 ns/call**. These are elapsed loop time divided by call count, summarized as the median of five process medians.

![Time per call in an identity loop on a Threadripper PRO 9965WX: Myna generated binding 0.792 ns, handwritten @CFunction leaf 1.482 ns, native C function pointer 0.740 ns; bars show medians and whiskers span five process medians](docs/charts/default-leaf.svg)

Each case uses five fresh processes, each with ten warmup and ten retained samples. Generated and handwritten SVM paths use the same image build; all three series call the same native kernel object. Timings include the callee and loop, with no control subtraction. The C function-pointer series is a reference floor with explicit four-call unrolling, so loop structure also differs. Whiskers show the min–max of the five process medians, not confidence intervals. Myna's median is 0.052 ns above the native pointer floor; these runs do not establish a win over native C. The November 7 Apple M5 Max run (0.516 vs. 0.997 ns/call) is retained in the [Mac analysis](benchmarks/comparison/baselines/default-leaf-2026-11-07-macos-arm64.md). Compare implementations **within each host**.

The inspected generated SVM paths call the linked symbol without a standalone generated leaf stub. Separate pointer and bounded-batch workloads pass the benchmark's concurrent-GC stress check. See [the performance design](docs/performance.md) and [ABI 2 contracts](docs/binding-abi-2.md).

[Measurements](benchmarks/comparison/baselines/default-leaf-2026-11-10-linux-x86_64.json) · [Analysis](benchmarks/comparison/baselines/default-leaf-2026-11-10-linux-x86_64.md) · [Rerun](benchmarks/floor/README.md) · [Machine code and rerun provenance](benchmarks/comparison/evidence/readme-2026-11-10/README.md)

<details>
<summary>Normal transitions, JNI and AOT FFM comparisons</summary>

The same host's scalar comparison pairs each generated binding with a handwritten equivalent under the same transition contract. Normal transitions (**4.81 ns/call**) and static JNI (**17.45 ns/call**) are at parity. Generated native leaves take **0.841 ns/call** against **1.590 ns/call** handwritten. Generated AOT FFM calls beat handwritten unbound downcall handles. Static calls take **4.82** against **5.56 ns/call**. Static calls to a native leaf, which are critical downcalls by default, take **0.964** against **1.392 ns/call** for the handwritten critical handle. Explicit library bindings match handwritten objects holding the same symbol segments (1.39 against 1.41 ns/call for critical leaves). [Paired performance gates](docs/benchmarking.md#paired-performance-gates) reject a benchmark run in which a generated binding falls behind its matched handwritten pair; release 0.16.0's typed critical calls (1.60 against 1.39 ns/call) would have failed them.

![Myna generated versus handwritten Native Image scalar call latency: normal transitions 4.81 vs 4.81 ns, native leaves 0.841 vs 1.590 ns, static JNI 17.45 vs 17.45 ns, AOT FFM 4.82 vs 5.56 ns, AOT FFM native leaf 0.964 vs 1.392 ns](docs/charts/svm-boundaries.svg)

Latencies include the callee and loop; the control is not subtracted. Transition contracts differ across pairs. These measurements are not universal latency guarantees.

[Measurements and statistics](benchmarks/comparison/baselines/scalar-2026-11-10-linux-x86_64.md) · [Raw samples](benchmarks/comparison/baselines/scalar-2026-11-10-linux-x86_64.json) · [Benchmark commands](docs/benchmarking.md)

</details>

<details>
<summary>Truffle native cell costs</summary>

From runtime-compiled Truffle code on the same host, a generated cell over a leaf import takes **1.579 ns/call**, matching a plain Java call to the binding (1.579 ns/call). A cell on the FFM backend, which calls the leaf as a critical downcall, takes **1.599 ns/call** (5.83 at release 0.16.0). Truffle NFI calls the same symbol in **21.8 ns/call**. Over a transitioning import, the cell, the direct call and a handwritten `@TruffleBoundary` each take about **5.0 ns/call**.

![Truffle cell call latency: for a leaf import, Myna cells 1.579 ns, through interop 1.580 ns, on the FFM backend 1.599 ns, the direct binding call 1.579 ns and Truffle NFI 21.80 ns; for a transitioning import, the Myna cell, direct call and handwritten boundary about 5.0 ns](docs/charts/truffle-cells.svg)

Every measured sample ran in compiled code. Buffer, text and borrow cases are in the full report.

[Measurements and statistics](benchmarks/cells/baselines/unclemax-linux-x86_64-2026-11-10.md) · [Raw samples](benchmarks/cells/baselines/unclemax-linux-x86_64-2026-11-10.json) · [Harness](benchmarks/cells/README.md)

</details>

### Native upcalls into Java and Truffle

Five fresh SVM processes per case on a Ryzen 9 9950X3D2 (Linux x86-64, logical CPU 9) using GraalVM 25.5.5-elide.32. The table reports the median of the five process medians. Each worker serves a full round on one native thread. The explicit isolate-thread case uses the calling thread only.

<!-- upcall-results:start -->

| Upcall path | Calling thread (ns/call) | Native worker (ns/call) |
|---|---:|---:|
| Native C control | 1.15 | 1.15 |
| Static FFM reducer | 12.42 | 13.26 |
| Generic dynamic FFM reducer | 2,723.59 | 2,454.29 |
| Receiver-bound FFM reducer | 12.81 | 13.09 |
| Explicit isolate-thread reducer | 10.26 | — |
| Static void hook | 16.35 | 16.13 |
| Generic dynamic void hook | 862.69 | 909.27 |
| Receiver-bound void hook | 16.88 | 17.16 |
| Static Truffle callback, enter per call | 78.78 | 73.96 |
| Receiver-bound Truffle callback, enter per call | 77.33 | 80.98 |
| Static Truffle callback, enter per batch | 35.97 | 31.60 |
| Receiver-bound Truffle callback, enter per batch | 35.93 | 35.88 |
| Receiver-bound Truffle i64 reducer | 30.19 | 30.35 |
| Generated Truffle i64 upcall cell | 33.78 | 33.34 |
| Truffle NFI i64 closure | 47.44 | 44.89 |

Creating stubs and closing their arena cost 7,982 ns per static registration, 6,139 ns per generic dynamic registration, and 10,633 ns per receiver-bound registration.

<!-- upcall-results:end -->

Static and receiver-bound Truffle callbacks invoke the same compiled call target. The receiver-bound callbacks carry their context and call target in the registration. Each case checks the guest result and verifies that every measured callback ran in compiled code. Batch entry holds the context on the delivery thread for the round and excludes its one entry and exit from timing. Each Truffle notification crosses the native boundary once. The three Truffle i64 reducer rows use the same compiled guest and return a result to C on every call. The generated cell binds a guest target to the native callback. The NFI control uses a libffi closure and runs in the uninstrumented comparison. See [upcall cell registration and context ownership](docs/truffle-cells.md#native-callbacks-into-a-guest).

[Raw samples and build hashes](benchmarks/upcalls/baselines/readme.json) · [Rerun and refresh](docs/benchmarking.md#upcall-benchmark-cycle)

For a borrowed TruffleData JSON tape on the owning thread, native delivery of 32 records per
upcall took **28.85 ns/record**, compared with **27.97 ns/record** for one compiled guest
walk over the whole tape. Delivering a single record per callback took **64.49 ns/record**.
Both paths projected the same two fields and checked their order-sensitive checksum. Parsing
and registration were outside the timer. [Borrowed-record benchmark and raw samples](benchmarks/upcall-records/README.md)


## Build and use

Requirements: mise 2026.10.25+ and the platform SDK. mise installs pinned Elide 1.6.4, elide-dev/toolchain 2026.12.3 (including LLVM/LLD), Rust, CMake, and workflow linters. Setup installs the checksum-pinned elide-dev/graal 25.7.0-elide.5 distribution. Elide supplies Java compilation and Python; native builds use the pinned external GraalVM driver.

```sh
mise trust
mise install --locked
mise run setup                      # Elide Python component and dependencies
mise run build:llvm                 # native CLI, JARs, and LLVM applicator

build/dist/myna generate examples/buffer.seam --out build/seam
build/dist/myna validate examples/buffer.seam
build/dist/myna generate examples/buffer.seam --out build/seam --check
```

Outputs live in `build/dist/`. `elide.pkl` is the primary application build. `pom.xml` remains an optional Maven compatibility build. The Java generator has no runtime dependencies.

Native builds preserve `CC`, `CXX`, `CPPFLAGS`, `CFLAGS`, `CXXFLAGS`, and `LDFLAGS`; compiler overrides must remain compatible with the pinned LLVM 23 toolchain and sysroot. Native Image receives C/preprocessor flags for its C compilation and linker flags for its native link; the C++ applicator uses CMake's standard flag handling. Symbol sidecars are extracted before stripping: Linux retains DWARF, while macOS Native Image supplies method symbols rather than full source debugging information. CMake installation supports `cmake --install build/llvm --prefix PREFIX` and the standard `DESTDIR` staging variable.

The descriptor target is explicit. Use `--target x86_64-unknown-linux-gnu` to override the example's macOS ARM64 target. The CLI never guesses an ABI from its own host. The fingerprint records the target's ABI class, not its triple, so targets in one class share one fingerprint and one set of platform-neutral outputs (everything except `seam.ll` and `seam-jni.ll`). x86-64 and Apple arm64 share a class; `aarch64-unknown-linux-gnu` is its own class because its C `char` is unsigned. `wasm32-unknown-unknown` is a 32-bit class with Rust outputs only ([32-bit targets](docs/dsl.md#32-bit-targets)). Publish one bindings JAR and header per class beside per-target native libraries, and run `myna validate INPUT.seam --targets TRIPLE,...` in CI to fail if targets you publish together diverge.

For LLVM optimization, use `myna apply` to attach the generated `seam.ll` contracts to compiler-produced bitcode objects or archives before the LLVM 23 / LLD link. A contract-only `.ll` file is an interchange artifact; simply adding it to a link is insufficient. Keep the original object: changed contracts must be applied to fresh compiler output. See [the ThinLTO integration guide](docs/thinlto.md) for the C/C++ and Rust build pipelines.

## Binding descriptions

The initial frontend is a strict, line-oriented text DSL with `#` comments. See [the DSL reference](docs/dsl.md), [the owned end-to-end fixture](examples/buffer.seam), and [the inventoried Elide LZMA ABI](examples/elide_lzma.seam).

Generation produces:

- `seam.h` and `seam.rs` for C and Rust consumers. With imports, `seam.rs` is also split into `seam_types.rs` (records) and `seam_impl.rs` (implementer checks), for workspaces that keep the records in their own crate.
- A direct Native Image API, its image-build C context, a JVM FFM API, and a Native Image FFM registration feature. With `java_class=FastApi`, these are `FastApi.java`, `FastApiConstants.java` (when the descriptor declares a `const`, `enum` or `flags`, or names `abi=` on the module line; see [constants](docs/dsl.md#constants-enums-and-flag-sets)), `FastApiDirectives.java` (supplies `seam.h` to the image build, where `FastApi`'s fingerprinted `@CConstant` checks it automatically; see [the C context](docs/dsl.md#native-image-c-context-library-linkage-and-handwritten-callbacks)), `FastApiFFM.java`, and `FastApiForeignFeature.java`; `truffle_cells=true` adds `FastApiTruffle.java`, one Truffle cell per import (see [Truffle native cells](docs/truffle-cells.md)).
- `seam.json` with optimizer-fact provenance and `seam.abi` with the descriptor's SHA-256 fingerprint.
- `META-INF/native-image/` initialization metadata to package with the compiled Java bindings.
- `seam.ll`, consumed by `myna apply` to annotate compiled LLVM objects and archives.
- For declared [persisted formats](docs/formats.md): `formats.rs` and `<Family>Nodes`, `<Family>Writer`, `<Family>Exception` and `<Format>Reader` Java classes, a canonical writer and a validating reader for versioned on-disk node streams in each language.

Strict mode rejects unapproved facts. `--relaxed` preserves them in JSON and omits them from LLVM. Unsupported shapes and contradictory contracts always fail. Explicit contracts are obligations of the implementation; validation cannot prove an arbitrary native implementation obeys them.

Native Image import classes can opt into `c_context`, `c_library`, and `c_library_static`. Callback signatures can reference consumer-maintained function-pointer interfaces with `java_type`. See [the DSL integration options](docs/dsl.md#native-image-c-context-library-linkage-and-handwritten-callbacks).

## Ownership and off-heap buffers

Explicit `resource` and `borrow` declarations generate Rust owners/lifetimes and an optional Native Image ownership API. Native Image consumers implement their own lifecycle and GC integration; the generator supplies reusable destructor callbacks. Off-heap buffers expose consumer-controlled acquire/release hooks around zero-copy direct calls. See [ownership contracts and adoption](docs/ownership.md) and [the executable example](examples/ownership.seam).

## Rust Serde and JSON-shaped values

The `myna-values` Rust crate maps `Serialize` structs and dynamic values directly into a native value tape for SVM consumption. It supports nested JSON types without JSON text or an intermediate object tree. `bumpalo` is the default arena; caller-supplied `allocator-api2` allocators control both backing buffers. Documents reuse capacity; strings up to 16 UTF-8 bytes stay inline. SVM traverses nodes directly with prepared field keys and lazy string materialization. Byte-sourced UTF-8 validation and optional bulk SVM transcoding use `simdutf`. ABI v3 adds direct Rust/C++ builders, borrowed text regions, and exact JSON-number tokens. The C++ builder accepts PMR allocators and is tested with C++ simdjson; SVM readers ship in a separate `myna-values.jar`. Opt-in ABI v4 adds object hash directories, explicit aliases, and per-node metadata while retaining v3 as the producer default. Readers can rebind between messages and batch-export text to caller-owned Latin-1/UTF-16LE storage.

See [the API, ABI, allocator contracts, and performance notes](docs/values.md), [the seam example](examples/values.seam), and [the Rust/SVM integration fixture](tests/values). Run `mise run test:rust` and `mise run bench:values` for the crate's checks and benchmarks. This is the generic Rust → SVM path; schema-derived typed mapping and reverse deserialization remain future work.

## Tests and reports

```sh
mise run test:jvm              # Elide JVM tests, coverage reports, and thresholds
mise run test                  # also builds and tests native CLI, LLVM, and Native Image ABI
```

The full suite uses Elide's Python component, Rust beta-2026-11-28 (pinned in `mise.toml` to elide-dev/toolchain's recommended `rustversion`, using LLVM 23; `check:style` fails if they diverge), and LLD 23. Set `LLVM_BIN` to that toolchain's `bin` directory and `LLVM_CONFIG` to its `llvm-config`. The LLVM helper must be built against the same LLVM toolchain used for linking; generic system LLVM is not a hermetic substitute for Elide's toolchain in production.

Individual integration tests can run against existing builds:

```sh
MYNA_BIN=build/dist/myna mise run test:e2e
MYNA_BIN=build/dist/myna mise run test:formats
mise run test:llvm
mise run test:native-image
```

| Report | Location |
| --- | --- |
| JVM test XML | `.dev/reports/tests/jvm/**/*.xml` |
| Production JVM coverage XML | `build/reports/jvm-production.xml` |
| JaCoCo coverage XML | `.dev/reports/coverage/jvm/jvm-test/jvm-test.xml` |
| JaCoCo HTML | `.dev/reports/coverage/jvm/jvm-test/html/index.html` |
| Native CLI / LLVM / Native Image test XML | `build/reports/*.xml` |

Production JVM coverage gates are 99% lines and 93% branches. Rust integration coverage requires 97.5% lines; native C/C++ and LLVM coverage require 98% lines. Native-only Java readers are exercised in SVM integration tests. Golden outputs are checked in under `tests/golden/`. The LLVM suite proves load elimination in both C and Rust, checks attributes in LLD's saved ThinLTO output, preserves archive metadata/native members, and rejects stale contracts and incompatible ABIs. The Native Image suite runs Rust → Native Image → Rust and tests exception translation and a leaf call with no VM transition. It also builds and runs the generated FFM bindings as a Native Image executable. A separate suite builds a fixture covering every border call shape under control-flow integrity and related protection modes; see [hardening compatibility](docs/hardening.md) for what each mode has shown and what it has not.

Code and build changes run JVM tests plus native integration on Linux and macOS, retaining XML reports and built artifacts. Markdown-only changes retain the required Gate and hygiene checks while skipping those builds. Codecov receives JaCoCo coverage plus JVM and native JUnit test results, authenticated with GitHub OIDC. Upload errors fail CI. It uses the same mise tasks and lockfile as local development and requires LLVM major 23; update Rust and LLVM together. See [CI maintenance and Elide compatibility notes](docs/ci.md).

## Benchmarks

The direct-call chart above comes from the uninstrumented native/SVM floor harness:

```sh
mise run bench:floor-build
mise run bench:floor
```

It retains raw samples, build metadata, source and binary hashes, and disassembly. See [the harness contract](benchmarks/floor/README.md) and [the chart's measurement record](benchmarks/comparison/evidence/readme-2026-11-10/README.md).

The broader interop comparison has separate build and run tasks:

```sh
mise run bench:comparison-build
mise run bench:comparison
```

Generator performance is tracked separately by JMH under [CodSpeed](https://codspeed.io). Its workloads cover parsing, validation, serialization, backend emission, and end-to-end generation. The [CodSpeed workflow](.github/workflows/codspeed.yml) builds the pinned `third-party/codspeed-jvm` submodule and benchmark JAR. Configure `MYNA_ARM_BENCH_RUNNER` for compatible controlled ARM hardware; shared-host wall-time changes remain advisory. See [benchmarking](docs/benchmarking.md) for commands and interpretation limits.

## Downstream distribution

Two Docker targets are provided:

```sh
docker build --target generator -t myna:local .
docker build --target llvm23 -t myna:local-llvm23 .
docker run --rm --user "$(id -u):$(id -g)" -v "$PWD:/work" myna:local \
  generate bindings.seam --out generated --target x86_64-unknown-linux-gnu
```

The `llvm23` variant also supports `apply` and includes the LLVM tools. The default image contains the native generator and its JAR. The Feature JAR is available from `build/dist/` and CI build artifacts. Both container builds use the checksum-pinned `elide-dev/toolchain` bundle, including its LLVM libraries and compiler runtime.

The container workflow builds and smoke-tests both variants on pull requests that include non-Markdown changes. Pushing a `v*` tag builds, tests, and publishes `ghcr.io/<owner>/<repo>:<tag>` and `<tag>-llvm23` using the repository's `GITHUB_TOKEN`. Images are Linux amd64 initially. Publication status is visible in the release workflow. Downstream builds should pin an image digest. See [release verification](docs/releases.md) for SBOM scope, provenance checks, symbols, and the draft-release process.

## Native Image Feature

Pre-generate and compile the Java glue before building the image. Add `myna-feature.jar` to the image builder's classpath and pass:

```text
--features=dev.elide.myna.nativeimage.MynaFeature
-Dmyna.input=/absolute/path/bindings.seam
-Dmyna.output=/absolute/path/build/seam
```

The Feature exports the validated descriptors during `beforeAnalysis`; it does not compile newly emitted Java during image analysis. It currently consumes explicit DSL facts. Annotation scanning and Graal-proven enrichment are future frontend work.

## Optional FFM and JNI adapters

Java 25 FFM supports explicit library arenas, typed buffer borrows, consumer-owned resource cleanup, scoped callbacks, by-value records, and policy-checked critical downcalls on the JVM and Native Image. `myna generate ... --jni` adds static JNI wrappers for Substrate VM, concrete C/Rust/LLVM JNI signatures, and the pinned linker's symbol manifest. See the [adapter guide](docs/jvm-roadmap.md) for lifetime contracts, static-link instructions, tested targets and supported JNI types. The direct Substrate VM path remains primary.

## Current scope

The tested subset is C calling convention, `bool`, `char`, 8- to 64-bit and pointer-sized integers with per-target extension, floats, typed pointers, callbacks in both directions, isolate threads as values, opaque handles, naturally aligned records with explicit offsets passed by pointer or by value, and isolate-thread exports with include predicates and abort/integer/null exception translation.

Fixed-size C array fields, nested by-value records, general allocator optimizer attributes, automatic ownership inference, additional address spaces, and YAML remain future work. The original [architecture briefing](myna-architecture-briefing.md) describes the broader design; the [current roadmap](docs/jvm-roadmap.md) distinguishes implemented features from planned work.

Performance maintenance uses pinned Elide 1.6.4, native toolchain 2026.12.3,
and Elide GraalVM 25.7.0-elide.5. See [benchmarking and native validation](docs/benchmarking.md)
for rerunnable comparisons, CodSpeed workloads, coverage, fuzzing and sanitizer commands.

Build repeatability can be checked with `mise run check:repeatable`, which rebuilds distributables twice and retains per-artifact hashes and logs under `build/repeatability/`.
