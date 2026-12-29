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

Myna generates bindings between Java, Rust, and C/C++ from a single `.seam` file.
Describe a C ABI once, then generate the Java calls, C header, Rust declarations,
and LLVM contracts together. Myna targets **GraalVM Native Image (Substrate VM)**
first. Java 25 applications can call the same library through the Foreign Function
& Memory API (FFM), and Truffle languages can expose imports as guest-callable cells.

[Quick start](#quick-start) · [Examples](#examples-and-guides) · [Java API](https://elide-dev.github.io/myna/) · [Performance](#performance) · [Build from source](#build-from-source) · [Releases](https://github.com/elide-dev/myna/releases)

## Quick start

This example binds a C function that adds one to a signed 64-bit integer.
Use an empty directory for the Docker example, or work in the repository root
if you want to build the Native Image executable below.

### 1. Describe the function

Save this as `fast.seam`. The Java method is `FastApi.increment` and the C symbol is
`myna_fast_increment`.

```text
module fast target=x86_64-unknown-linux-gnu java_package=demo java_class=FastApi
import increment symbol=myna_fast_increment return=i64 error=no_failure
  param value type=i64
end
```

**Choose the target explicitly.** The example targets Linux x86-64. For Apple
silicon, change the target to `aarch64-apple-darwin`. For Linux arm64, use
`aarch64-unknown-linux-gnu`. Myna reads the target from the file or a `--target`
override. The machine running the generator can differ from the target.

**Check the native call contract.** Binding ABI 2 assumes imports are short,
bounded, nonblocking, and unable to reenter Java. Direct Native Image calls can
then skip the VM transition. For any import that cannot meet those conditions,
add `native_leaf=false@explicit_contract` to its `import` line.
[Audit imports before choosing a transition](docs/binding-abi-2.md#audit-imports).

### 2. Generate the bindings

Run the [published generator](https://github.com/elide-dev/myna/releases/tag/v0.26.0)
with Docker. The image runs on Linux amd64.

```sh
docker run --rm --platform linux/amd64 --user "$(id -u):$(id -g)" \
  -v "$PWD:/work" ghcr.io/elide-dev/myna:v0.26.0 \
  generate fast.seam --out generated
```

With a [local build](#build-from-source), the equivalent command is
`build/dist/myna generate fast.seam --out generated`. Add `--check` in CI
to fail when checked-in bindings differ from a fresh generation.

| In `generated/` | Purpose |
| --- | --- |
| `FastApi.java`, `FastApiDirectives.java`, `META-INF/native-image/` | Direct Native Image calls, C header checks, and image build settings |
| `FastApiFFM.java`, `FastApiForeignFeature.java` | Java 25 FFM calls and Native Image registration for FFM |
| `seam.h`, `seam.rs`, `seam_types.rs`, `seam_impl.rs` | C declarations, Rust FFI, shared Rust types, and implementation checks |
| `seam.json`, `seam.abi` | Canonical descriptor with contract provenance and its SHA-256 fingerprint |
| `seam.ll` | LLVM contracts for `myna apply` |

### 3. Call C from Java

Save the implementation as `fast.c`. The caller must supply a value below
`INT64_MAX` so the addition fits in `int64_t`.

```c
#include <stdint.h>

int64_t myna_fast_increment(int64_t value) {
    return value + 1;
}
```

For **Native Image**, save this as `Main.java`.

```java
import demo.FastApi;

class Main {
    public static void main(String[] args) {
        System.out.println(FastApi.increment(41));
    }
}
```

From the repository root, complete [setup](#build-from-source) and run these
commands on the target machine. The executable prints `42`.

```sh
cc -O2 -c fast.c -o fast.o
mise exec -- python3 scripts/compile-native-bindings.py \
  --out classes --generated generated Main.java
mise exec -- native-image -cp classes "-H:NativeLinkerOption=$PWD/fast.o" Main -o increment
./increment
```

The [compile helper](scripts/compile-native-bindings.py) uses the pinned GraalVM
SDK jars at compile time and copies the generated Native Image metadata.
Generated bindings and dynamic call sites request 64-byte code alignment
for the whole image. Regenerate existing bindings and retain their
`META-INF` tree to pick up [the new default](docs/performance-survey.md#typed-lookup-bounded-ranges-and-record-pairs).
For a static library, see the [linkage options](docs/dsl.md#native-image-c-context-library-linkage-and-handwritten-callbacks)
and [tested example](tests/fast/fast.seam).

<details>
<summary>Run the same example on the JVM with Java 25 FFM</summary>

Save this as `JvmMain.java`. The lookup resolves the symbol in the library you
supply. Keep the arena alive for as long as you use the method handle.

```java
import demo.FastApiFFM;
import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.nio.file.Path;

class JvmMain {
    public static void main(String[] args) throws Throwable {
        try (var arena = Arena.ofConfined()) {
            var lookup = SymbolLookup.libraryLookup(Path.of(args[0]), arena);
            var increment = FastApiFFM.increment(lookup);
            System.out.println((long) increment.invokeExact(41L));
        }
    }
}
```

Run with a C compiler and JDK 25. On macOS, use
`cc -dynamiclib fast.c -o libfast.dylib` and pass `"$PWD/libfast.dylib"` to Java.

```sh
cc -shared -fPIC fast.c -o libfast.so
javac -d classes generated/FastApiFFM.java JvmMain.java
java --enable-native-access=ALL-UNNAMED -cp classes JvmMain "$PWD/libfast.so"
```

This explicit `SymbolLookup` factory creates an ordinary FFM downcall.
See the [adapter guide](docs/jvm-roadmap.md) for critical downcalls, callbacks,
record layouts, and static JNI.

</details>

## Examples and guides

| Goal | Start here |
| --- | --- |
| Import C symbols or export Java methods | [Buffer example](examples/buffer.seam) · [DSL reference](docs/dsl.md) |
| Share constants, enums, and flag bits across seams | [Constants example](examples/constants.seam) · [`include`](docs/dsl.md#shared-constants) · [Standalone Java constants](docs/dsl.md#standalone-java-constants) |
| Pass records and counted arrays | [Views example](examples/views.seam) · [Types and layouts](docs/dsl.md#types-and-layouts) |
| Manage handles, destructors, and borrowed buffers | [Ownership example](examples/ownership.seam) · [Ownership contracts](docs/ownership.md) |
| Call native code from a Truffle language | [Truffle example](examples/truffle.seam) · [Guest integration](docs/truffle-guests.md) · [Cells and callbacks](docs/truffle-cells.md) |
| Read Rust Serde or C++ values directly in Native Image | [Value tape example](examples/values.seam) · [Value ABI and allocators](docs/values.md) |
| Generate versioned readers and writers for on-disk data | [Format example](tests/formats/doc.seam) · [Persisted formats](docs/formats.md) |
| Build arena snapshots and discriminated sum-tables | [Snapshot example](tests/snapshots/hir.seam) · [Arena snapshots](docs/snapshots.md) |
| Apply optimizer contracts or inspect object files | [ThinLTO integration](docs/thinlto.md) · [Hardening compatibility](docs/hardening.md) |

### Contracts and portability

- **Validation.** Strict mode rejects unapproved facts. `--relaxed` retains
  them in JSON and omits them from LLVM. The implementation is responsible
  for honoring its declared contracts.
- **Targets.** Run `myna validate INPUT.seam --targets TRIPLE,TRIPLE` to check
  whether two targets can share a fingerprint, header, and bindings JAR.
  Linux arm64 has unsigned C `char`, so its ABI class differs from x86-64 and
  Apple arm64. LLVM contracts are target-specific.
  [WebAssembly](docs/dsl.md#32-bit-targets) uses `--rust-only`.
- **LLVM.** Run `myna apply` on fresh compiler-produced bitcode objects or
  archives before linking with LLVM 23 and LLD. Linking `seam.ll` alone
  leaves the original objects unchanged. The `v0.26.0-llvm23` container
  includes the LLVM tools.
- **Hardening.** `myna verify-hardening` checks the requested marks on ELF
  objects, archive members, and bitcode. The [support matrix](docs/hardening.md#support-matrix)
  records which protections were enforced in tested executables.

### Ownership and data

Use `resource` to describe who creates and destroys a handle, and `borrow` to
declare how long native code can use a buffer. Several constructors can share a
destructor. For an in-place struct, `create=decode,copyResult:output handle=result`
lets `decode` initialize `result` and `copyResult` initialize `output`.
Truffle cells can accept a named owner for a byte handle or refuse live owners
on an output parameter with [`truffle_owner`](docs/truffle-cells.md).

For structured values, `myna-values` writes Rust `Serialize` data into a native
tape that `myna-values.jar` reads in place. Traversal requires neither a JSON
text round trip nor an intermediate object tree. ABI v3 is the producer default
and supports borrowed text, validated UTF-8, and exact number tokens. Opt-in
v4 adds object hash directories, aliases, and per-node metadata.

<a id="call-overhead"></a>

## Performance

In the [Linux x86-64 identity loop](benchmarks/comparison/baselines/default-leaf-2026-11-10-linux-x86_64.md),
the generated Native Image leaf took **0.792 ns/call** and handwritten
`@CFunction(transition = NO_TRANSITION)` took **1.482 ns/call**. Both paths
used the same image build and native kernel. The compiler emitted a call to
the linked symbol without a separate generated leaf stub.

![Identity loop on a Threadripper PRO 9965WX. Myna 0.792 ns, handwritten leaf 1.482 ns, C function pointer 0.740 ns per call.](docs/charts/default-leaf.svg)

These are historical measurements from November 10, 2026. Each bar shows
the median of five process medians. Whiskers span those medians. Each process
ran ten warmups and ten measured samples. Timings include loop and callee
costs. The C reference loop uses four-call unrolling. Compare paths on the
same host and keep normal transitions separate from native leaves.

[Raw samples](benchmarks/comparison/baselines/default-leaf-2026-11-10-linux-x86_64.json) · [Machine code and build details](benchmarks/comparison/evidence/readme-2026-11-10/README.md) · [Apple silicon results](benchmarks/comparison/baselines/default-leaf-2026-11-07-macos-arm64.md) · [Rerun the benchmark](benchmarks/floor/README.md)

<details>
<summary>Normal transitions, static JNI, and AOT FFM</summary>

Each pair uses the same native function and transition contract. In this
separate scalar workload, generated and handwritten normal transitions
both measured 4.81 ns/call.

![Generated and handwritten SVM calls, in ns per call. Normal transitions 4.81 vs 4.81, leaves 0.841 vs 1.590, static JNI 17.45 vs 17.45, AOT FFM 4.82 vs 5.56, critical FFM 0.964 vs 1.392.](docs/charts/svm-boundaries.svg)

[Analysis](benchmarks/comparison/baselines/scalar-2026-11-10-linux-x86_64.md) · [Raw samples](benchmarks/comparison/baselines/scalar-2026-11-10-linux-x86_64.json) · [Paired performance gates](docs/benchmarking.md#paired-performance-gates)

</details>

<details>
<summary>Truffle calls into native code</summary>

On the same host, the generated Truffle cell and the direct Java binding
both measured 1.579 ns/call for a leaf. Calls with a normal transition
took about 5 ns/call. Every measured sample ran in compiled code.

![Leaf call latency in ns. Myna cell 1.579, interop 1.580, FFM cell 1.599, direct binding 1.579, Truffle NFI 21.80.](docs/charts/truffle-cells.svg)

[Analysis](benchmarks/cells/baselines/unclemax-linux-x86_64-2026-11-10.md) · [Raw samples](benchmarks/cells/baselines/unclemax-linux-x86_64-2026-11-10.json) · [Harness](benchmarks/cells/README.md)

</details>

<details>
<summary>Native upcalls into Java and Truffle</summary>

These results are from a Ryzen 9 9950X3D2 on Linux x86-64, logical CPU 9,
using GraalVM 25.5.5-elide.32. Each value is the median of five SVM process
medians. Each worker serves a full round on one native thread.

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

The Truffle cases verify that callbacks run in compiled code. Batch entry
holds the context for a round and excludes its single entry and exit from
timing. The last three rows use the same guest reducer and return a result
to C on every call.

[Raw samples and build hashes](benchmarks/upcalls/baselines/readme.json) · [Rerun and refresh](docs/benchmarking.md#upcall-benchmark-cycle) · [Borrowed-record benchmark](benchmarks/upcall-records/README.md) · [Callback ownership](docs/truffle-cells.md#native-callbacks-into-a-guest)

</details>

## Java API reference

Browse the [HTML reference](https://elide-dev.github.io/myna/) or start with
[llms.txt](https://elide-dev.github.io/myna/llms.txt) for package links in
[Markdown](https://elide-dev.github.io/myna/index.md). The
[Javadoc JAR](https://elide-dev.github.io/myna/myna-javadoc.jar) includes both
formats, seven generated examples, the full page list in `llms-pages.txt`,
and the combined reference in `llms-full.txt`.

After setup, `mise run docs` builds `build/dist/myna-<version>-javadoc.jar`
and stages the site in `build/docs/`. Extract the JAR and open `index.html`
or read `llms.txt` at its root.

## Build from source

Install mise 2026.10.25 or later and your platform SDK. In a checkout of Myna,
run the following tasks in order. Elide tasks in one checkout share build
directories.

```sh
mise trust
mise install --locked
mise run setup
mise run build:llvm
build/dist/myna --version
```

The [pinned tools](mise.toml) include Elide 1.7.0-rc.4 and elide-dev/toolchain
2026.12.5. Setup verifies the [Elide GraalVM 25.7.0-elide.19 distribution](tools/graalvm.json).
Elide compiles Java and supplies Python. Native builds use the external
GraalVM driver. Use `mise run build` if you only need the CLI and JARs.

`build/dist/` contains the native CLI, JARs, and, with `build:llvm`, the
LLVM applicator. Builds extract symbol files before stripping. Linux builds
retain DWARF. macOS Native Image builds retain method symbols with matching
UUIDs. See [release verification](docs/releases.md) for signatures, provenance,
and symbol files.

<details>
<summary>Use the Native Image Feature</summary>

Generate and compile the bindings before building the image. Add
`myna-feature.jar` to the builder classpath and pass these options.

```text
--features=dev.elide.myna.nativeimage.MynaFeature
-Dmyna.input=/absolute/path/bindings.seam
-Dmyna.output=/absolute/path/build/seam
```

The Feature exports validated descriptors during `beforeAnalysis`. Java sources
emitted at that point require a separate compilation step.

</details>

## Tests and benchmarks

```sh
mise run lint
mise run test
python3 scripts/check-hygiene.py
```

For focused checks, run `mise run test:jvm`, `mise run test:native-image`,
`mise run test:truffle`, or `mise run test:hardening`. Test reports and
production coverage are in `build/reports/`. The JVM coverage browser starts
at `.dev/reports/coverage/jvm/jvm-test/html/index.html`.

Use `mise run bench:floor-build` followed by `mise run bench:floor` to
reproduce the direct-call comparison. The [benchmarking guide](docs/benchmarking.md)
covers the wider comparisons, retained evidence, and CodSpeed workloads.
Shared-runner wall times are advisory. Check hardware and build settings
before interpreting a change.

[Contributing](CONTRIBUTING.md) · [CI](docs/ci.md) · [Security policy](SECURITY.md) · [Third-party notices](THIRD_PARTY.md)

Myna is dual-licensed under [Apache 2.0](LICENSE-APACHE) or [MIT](LICENSE-MIT).
