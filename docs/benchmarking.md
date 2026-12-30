# Performance maintenance and boundary comparisons

Myna maintains two separate benchmark systems. CodSpeed tracks regressions in
Myna's own workloads; comparison measurements evaluate equivalent interop paths
under explicit runtime and ownership contracts. Neither system treats results
from different hardware, execution tiers, or instrumentation modes as directly
comparable.

SVM is the performance acceptance target. Generated direct C calls should meet
or beat equivalent handwritten Native Image `@CFunction` calls with the same
transition contract, native target, compiler settings and workload. Evaluate
normal transitions and transition-free leaves independently. AOT FFM is an
additional SVM adapter; improving it does not substitute for direct C API parity.
JVM FFM and JNI measurements are secondary diagnostics.

Start each optimization with a CPU profile of the final binary running the
affected case. Sample the matched control separately. Use a CodSpeed flamegraph
when available, or collect a local profile with `perf record` on Linux and
`sample` on macOS. Attribute hot samples to the generated method and inspect
the nearby instructions. Hardware sampling can report a later instruction
than the one that stalled. Keep the binary hash, case, host and profile for both
versions. Repeat the profile after the change and collect the comparison
timings in separate runs with profiling disabled.

Do not declare parity from overlapping noisy intervals alone. Retain repeated
controlled measurements and inspect generated call sites for extra instructions,
indirection, allocations or transitions. Investigate a reproducible regression
against the handwritten C API before accepting a performance change. When both
paths compile to the same call sequence, parity is the expected result; beating
the baseline requires a real optimization available under the same contract.

See the [Native Image call survey](performance-survey.md) for the AMD64 and ARM64 workflow, process counters and investigation priorities.

## Toolchain and execution modes

Pin Elide 1.7.0-rc.4, the native toolchain 2026.12.5, and GraalVM
25.7.0-elide.19. The latter is an explicit external distribution: native builds
use it directly independently of the driver bundled with Elide. Retain archive checksums,
compiler versions, edition, target, JVM flags and native link flags with results.
Rust and LLVM must pass bitcode compatibility tests, beyond a version-major check.

Exercise the generated Native Image C API, FFM AOT registration, JVM FFM with
Graal JIT compilation, and a compiled Truffle guest consumer where applicable.
Warmup must establish the intended compilation tier before measurement; a JIT
failure must fail the experiment rather than silently become an interpreter result.

## Continuous Myna benchmarks

Trusted same-repository PRs and main pushes run final Native Image binaries on
`linux-amd64-hwbench` and `macos-arm64-hwbench`. Each label should identify one quiet physical
runner. Reserve its cores during measurement and avoid overlapping jobs on sibling runners.
There is no shared-host fallback. The series key includes the target and a digest of the
runner name, CPU model and core count. Use stable runner names and start a fresh baseline
after hardware changes. Compare only within the same series.

The allowlist in `benchmarks/hardware.py` covers generated direct, JNI and FFM bindings,
dynamic calls including scalar `errno` capture, batches, compiled Truffle cells and caller-thread upcalls. Generator JMH,
standalone C++ simulations, registration, worker scheduling and cross-library controls
stay outside automated regression reports. Use the standalone suites for those investigations.
For a local run with the pinned tools and hardware counter access, use

```sh
mise run build:jvm
for suite in comparison floor cells upcalls; do
  mise exec -- python3 "benchmarks/$suite/run.py" build
done
CODSPEED_PROFILER_ENABLED=false mise exec -- codspeed run -m walltime -- python3 benchmarks/hardware.py comparison floor cells upcalls
```

CodSpeed receives five independent process medians per case. The x256 suffix denotes time
for 256 operations to retain sub-nanosecond resolution with integer nanoseconds. The comparison
suite uses 4,194,304 iterations per round. Fast scalar upcalls use 1,048,576 calls per
round. CodSpeed displays the best process median in its CLI. GitHub summaries show ns/op,
process range and median absolute deviation relative to the median. The
`native-image-<runner label>` artifact retains raw rounds, hashes and host metadata.
Inspect the spread and repeat against the same base before acting on a small change.
Never trim rounds to achieve a target spread. The adapter mutes an entire wall-time
case when relative MAD exceeds 2%, the slowest process exceeds the fastest by over 10%,
or the highest median cycles/ns exceeds the lowest by over 10%. Those limits apply to
within-run noise. A consistent slowdown across all forks remains visible. Muted cases
keep their full GitHub evidence and a reason. If every case is muted the job fails.

Two builds on Linux AMD64 with identical loop instruction counts differed by 6–40% in
wall time on `generated-leaf`, `generated-typed-critical-ffm` and `words-k0-leaf`.
These three Linux timings stay in the report only. Recheck independent image builds
before re-enabling them. The Studio waits 90 seconds after compilation because an early
run showed a drop from 4.6 to 0.74 measured cycles/ns across multiple cases.

Peak RSS covers each process including startup and warmup. Loop instruction and cycle deltas
cover the process on macOS and the user thread on Linux. Upcalls have process totals only
(Darwin time or Linux perf stat including the time wrapper). Linux requires GNU time, perf
and access to the PMU. Missing counters or RSS fail the run. These metrics and available
Java heap allocation counts are in the GitHub report alongside CodSpeed wall time.

## Comparison matrix

The primary Native Image baseline is handwritten C API glue with the same target
function and transition contract. Compare generated and handwritten paths for:

- No-argument and scalar calls, pointer/length buffers, and callbacks.
- Normal transitions separately from explicitly contracted bounded native leaves.
- Generated FFM versus manually prepared FFM handles, both on JVM and in AOT
  images with the necessary downcall registrations.
- JNI as a JVM baseline with the same primitive workload and no extra conversion.
- Original versus Myna-annotated LLVM objects, linked with ThinLTO; retain the
  optimized IR and disassembly to prove which loads/checks/calls disappear.

BoltFFI is a separately pinned ecosystem comparison when it can expose the same
Java/JVM primitive operation. Do not compare a boxed, locking, allocating or
serialization-heavy path with a raw scalar path and attribute the difference to
call overhead. Record any unavoidable wrapper differences.

Native Image machine code is opaque to LLVM. ThinLTO may optimize participating
C/Rust callers using approved contracts; it cannot inline arbitrary Java machine
code as though it were LLVM IR. A successful executable alone is insufficient
proof of optimization: check optimized IR and machine instructions.

## Rerunnable measurement contract

Check in workloads, build/run/report commands, correctness checks and result
schemas. A full run uses multiple fresh processes, warmup and measurement samples,
balanced case ordering, input-dependent results and observable checksums to resist
dead-code elimination. Report the loop/control baseline rather than blindly
subtracting it from every timing.

Retain raw per-process samples, medians and variability, confidence intervals,
source revision and dirty state, source and binary hashes, input sizes, seed,
operating system, CPU, runtime/edition, all tool versions and exact commands.
A report can be regenerated from saved data without rebuilding or remeasuring.
Comparisons reject mismatched workload schemas or execution profiles.

Keep at least one checked-in baseline with its metadata. Continuous measurements
retain artifacts and provide an explicit baseline update procedure. A smoke run
checks correctness and the pipeline; it must not be presented as a stable timing
baseline. No universal optimum is inferred from a single machine or one ratio.

## Correctness and coverage gates

Measure production JVM, Rust and native C/C++ coverage separately. Tests themselves
must not inflate production coverage. Native-only Java readers require real SVM
execution; their absence from JVM coverage is not evidence they are untested.
Raise gates toward near-complete meaningful coverage as gaps are closed, documenting
any intrinsically platform-specific or unreachable paths.

Run reproducible property tests and bounded fuzz campaigns with checked-in seed
corpora and retained failures. Use ASan/UBSan for native producer, parser adaptation
and LLVM input handling. Use TSan for supported concurrent ownership/read scenarios,
with independent allocators where required. A sanitizer lane must prove its runtime
is active using a separate expected-failure canary. Do not claim that sanitizer
coverage of native libraries instruments the Native Image managed heap.

## Implemented commands

Run `mise install && mise run setup` first. Setup verifies the published GraalVM
archive against `tools/graalvm.json`; the native bundle is locked in `mise.lock`.
`mise run build:llvm` builds with the pinned compiler and external Native Image.
The direct driver keeps native builds on the checksum-verified pin rather than whatever Elide bundles.

```sh
mise run test:jvm             # production JVM: >=99% lines, >=93% branches
mise run test:rust-coverage   # production Rust: >=97.5% lines
mise run test:llvm-coverage   # actual object applicator execution, LCOV report
mise run test:cpp             # C++ simdjson adaptation under ASan/UBSan
mise run test:asan            # canary + deterministic libFuzzer campaign + C++ LCOV
mise run test:tsan            # race canary + immutable sharing/independent allocators
mise run bench:native-build   # own values workloads, normal execution correctness
mise run bench:comparison-build
mise run bench:comparison     # five fresh processes/case, 10 warmup + 10 measured samples
mise exec -- scripts/python.sh benchmarks/comparison/run.py report --output build/comparison/results.json
```

After `mise run bench:comparison-build`, isolate static Native Image calls and
their handwritten controls with the following commands. Use a separate output
directory so the full comparison and its paired gates keep their inputs.

```sh
mise exec -- python3 benchmarks/comparison/run.py run --static-only --counters \
  --forks 5 --iterations 2097152 --output build/static/results.json
python3 benchmarks/survey.py build/static
```

Use `--native-only` in place of `--static-only` to include runtime lookup and
library cases in Native Image. Omit `--counters` for timing alone. The optional
instruction and cycle snapshots bracket each sample outside the timer and heap
measurement. They include the loop and native function, plus fixed measurement
overhead. macOS counts the process and Linux counts user mode on the calling
thread with a pinned perf group. Unavailable counters fail the requested run.
The survey reports these per-operation values separately from process totals.
The flags affect measurement only. They do not change the compiled call paths.

The checked-in comparison measures dependent scalar call latency: generated/manual
Native Image normal and leaf calls, ordinary and critical FFM on JVM and SVM,
explicit FFM library bindings, generated/manual static JNI on SVM, JNI on JVM,
and a control loop. Each matched pair calls the same native function. Normal and
leaf declarations have separate symbols containing the same arithmetic. Static
JNI wrappers both check pending exceptions and delegate to the normal function.
Typed critical bindings use build-time unbound adapters. The generated critical
lookup factory can reuse a handle to the typed entry when the global target, ABI
and transition match. The manual bound control always uses a linker-bound handle.
Buffer/callback correctness and LTO optimization are checked by integration tests;
buffer, record, callback and resource timings remain gaps. BoltFFI is not required
for this primitive baseline and is not represented by invented estimates.

Every sample records current-thread Java heap allocation bytes using an active
allocation canary. The four direct SVM generated/manual normal/leaf cases and the generated static
critical and loader-handle AOT FFM cases enforce zero measured bytes after warmup.
Other adapters report allocation. Counters run outside the timed interval. This measures
the invoking thread's Java heap, not native malloc traffic or other threads.
The report includes the maximum sample B/op as well as the median, so rare
allocations are visible. Named loop classes make the retained SVM assembly easy
to map back to cases. The expanded workload is `scalar-recurrence-v3`; historical
v2 results cannot be used as a same-workload regression baseline.

JVM runs request synchronous Graal compilation with tiering disabled. They fail
unless compilation logs establish that the measured loop compiled before warmup
ended. Generated AOT FFM now initializes unbound downcall adapters at image build time,
while addresses bind at runtime. This lets Graal compile the MethodHandle adapter
chain without putting native addresses in the image heap. The handwritten FFM
baseline uses the same technique; a separate `manual-bound-ffm` case retains the
runtime-created bound-handle cost for comparison. The public SymbolLookup factory
remains available for callers that need independently bound handles.

Raw JSON, per-process JSONL, compilation logs, hashes and reports live under
`build/comparison/`. Preserve that directory when recording a baseline. The runner
rejects changed sources or binaries after its build. A smoke run uses one process
and 10,000 iterations and is explicitly marked as unsuitable for stable timing
claims. Medians, process ranges and bootstrap intervals describe the observed
runs, not universal hardware limits. Compare results only for matching workload,
compiler/runtime, transition policy and hardware profiles.

Comparison, floor and cell runs shuffle blocks separately for each fork. Each gated pair runs in adjacent processes, alternating which side starts. This limits exposure to host drift. The seed and the runner and gate hashes accompany the samples. The tolerance and separation tests are unchanged.

## Sanitizer and coverage boundaries

The sanitizer wrappers and Linux amd64 instrumented-library add-ons come from
`elide-dev/toolchain` 2026.12.5. ASan and TSan each must detect a deliberate bug in
a separate process before a clean workload can pass. The ASan lane also requires
undefined-behavior and leak canaries and enforces fail-fast UBSan and LSan without
leak suppressions. UBSan includes `-fsanitize=integer,implicit-conversion`, with
truncation and unsigned-overflow canaries; `tests/fuzz/ubsan.ignorelist` exempts
only unsigned overflow in `myna_value_hash`, whose FNV-1a multiplication wraps by
definition. A separate RSS canary verifies the runner's process-memory
watchdog. The value fuzzer feeds input bytes into strings, number tokens and
borrowed regions; the C++ producer treats UTF-8 and number lexing as caller
contracts, so it must publish such bytes exactly. Fuzzer seed is 1729; seed
corpora are checked in under `tests/fuzz/corpus`. CI fuzzes for ten minutes with
`--duration 600`, then exits normally so leak checks and coverage reports run.
Local `mise run test:asan` retains its 20,000-input development workload.
Extend a campaign with
`MYNA_PYTHON_TIMEOUT=35m mise exec -- scripts/python.sh tests/sanitizers.py asan --runs 1000000 --campaign-timeout 1800`; replay
failures with `build/sanitizers/asan/fuzz-values path/to/crash-file`.

Fuzzing bounds input length (1KiB), individual allocations (64MiB), each input's
execution (5 seconds), total campaign execution (300 seconds by default;
duration-based campaigns get at least 30 seconds of shutdown grace; use
`--campaign-timeout 1800` for the million-input campaign above), and observed
process RSS (512MiB). The RSS canary retains an independent 30-second limit.
`MYNA_PYTHON_TIMEOUT` sets Elide's outer runtime cap when supplied; the long
command allows 35 minutes around the fuzz process's 30-minute cap. Without it,
the wrapper preserves Elide's default. Process logs stream to disk, with periodic
resource snapshots and final status retained even for watchdog failures.
Longer campaigns run separately from CI; for example, an eight-hour run is
`MYNA_PYTHON_TIMEOUT=9h mise exec -- scripts/python.sh tests/sanitizers.py asan --duration 28800`.
Duration and input-count limits are mutually exclusive, and the watchdog must
exceed a requested duration so a successful campaign can finish its leak checks.

The Rust reader (`myna_tape_text_v1`) and UTF-8 bridge take untrusted node,
region and byte tables. `crates/myna-values/tests/support/tape_model.rs` decodes
arbitrary bytes into such tables and checks every result against a safe reference
model; `cargo test` runs it as proptests. `mise run test:rust-fuzz` runs the same
harness under cargo-fuzz with libFuzzer and ASan (`scripts/rust-fuzz.sh [seconds]`,
60 per target by default, five minutes in CI) after an expected-failure ASan canary,
and `mise run test:miri` runs the value tests under Miri. Both use the project's
test nightly `nightly-2026-10-09`; their binaries never enter Myna's LLVM
bitcode. `mise run test` runs both lanes: the first run adds the `miri` and
`rust-src` components and builds cargo-fuzz into `build/tools`, and together they
take a few minutes. Set `MYNA_SKIP_MIRI_FUZZ=1` to skip them locally; CI always
runs them. Miri cannot interpret simdutf's C++,
so tests that must reach it are ignored under `cfg(miri)`. Replay a Rust crash with
`mise exec -- build/tools/cargo-fuzz/bin/cargo-fuzz fuzz run --fuzz-dir crates/myna-values/fuzz TARGET FILE`.
The RSS watcher polls
the process; it is a test termination limit, not an exact allocator budget.
The value workload separately enforces actual live PMR allocation budgets and
injects failure after successful allocations, checks poisoned-builder recovery,
and requires balanced release. Rust tests fail each allocation in document and
builder construction in turn, then verify recovery and exactly balanced release.
Runtime flags, compiler-rt hashes, source hashes,
exact commands and RSS observations are retained under `build/sanitizers/`.
Pinned libFuzzer's own RSS watcher leaks its detached thread state on macOS;
the harness disables that watcher and supplies an external one, preserving exit
leak detection. Merely accepting an RSS option does not establish enforcement:
the pinned macOS runtime's `hard_rss_limit_mb` failed the allocation canary.

On macOS, LLVM 23.1.4's `ld64.lld` plus ASan fails a minimal C++ exception-catching
probe. Sanitizer builds therefore retain pinned Clang/compiler-rt and use
`/usr/bin/ld`; normal ThinLTO builds continue using LLD. Apple SDK headers are
selected explicitly. Native Image's Apple-only compiler-banner check is disabled;
real C API, FFM AOT, Rust and C++ integration builds validate compatibility.

Elide Graal's Native Image managed heap is not claimed as ASan/TSan instrumented.
The sanitizers exercise native allocation/ownership code. Native-only Java readers
are checked in SVM integration tests and excluded solely from the JVM denominator.
The production coverage selector fails if a production source disappears from the
report; test classes cannot inflate the percentage. Rust coverage runs the actual
integration-test binary after cleaning profiles: combining the unused unit-test
binary causes LLVM coverage to misattribute the unmangled C bridge's counters.
Remaining defensive limits include >4GiB text/region counts and impossible Serde
protocol states; these are not removed merely to raise the percentage.

Compare two full saved runs with
`mise exec -- scripts/python.sh benchmarks/comparison/compare.py baseline.json candidate.json`.
It rejects smoke runs and mismatched workload sources, hardware, runtime, compiler,
iteration counts or case sets. Changes are advisory percentages; timing thresholds
belong on controlled runners, not shared CI hosts.

### Paired performance gates

Comparisons between runs stay advisory, but within one run, every generated binding must keep
pace with its matched handwritten or direct call. Run `benchmarks/gate.py` on the controlled x86-64
benchmark host after each floor, comparison and cells run, before results are checked in:
`python3 benchmarks/gate.py comparison build/comparison/results.json` (or `floor`, `cells`). Each
pair calls the same native function under the same transition contract, in fresh processes
interleaved on one host, so host speed and drift cancel out. A pair fails when the generated case's
median of process medians exceeds its reference's by more than 2% (`--tolerance`), and the cases
also separate: with each side's fastest and slowest process set aside, every remaining generated
process is slower. A single outlier process can neither fail the gate nor hide a gap. The manual
CI benchmark workflows stay advisory and do not run the gate.

Each reference has the same structure as the generated code it gates. A generated library
binding is an object that owns its library's symbol segments, so its reference is a handwritten
object holding the segment in a final field (`manual-instance-library-ffm`,
`manual-instance-critical-ffm`); reaching an instance costs one dependent load more than a static
handle. The generated static entries are gated against static handwritten handles.

A pair with a known, explained gap carries its own allowance and reason in `gate.py`. The
allowance keeps that gap from growing; lower it when the gap is fixed. Only the two create-cell
pairs in the cells gate carry one: a create cell allocates an owner and the runtime's struct that
the direct call does not.

The gate exists because the generated typed critical AOT FFM call was 15% slower than the
handwritten one, and nothing failed. The generated library binding held each symbol address in an
`Optional`, and in Native Image every call paid for an extra dependent load and a type check. The
same investigation found the static AOT FFM entry 3.3% behind: every call checked two
run-time-initialized classes and dispatched on the lookup segment's scope. The generator now
initializes the descriptor-only outer class at build time and passes the `loaderLookup` address as
`MemorySegment.ofAddress`, whose global scope is known when compiling. The static entry now beats
the handwritten unbound handle (4.82 against 5.56 ns/call on Linux x86-64). Static entries for
native leaves are critical downcalls (0.964 against 1.392 ns/call for a handwritten critical
handle), and FFM Truffle cells over leaf imports, which call them, dropped from 5.83 to 1.60
ns/call, level with native cells.

ThinLTO and full LTO tests retain before/after optimized C and Rust IR, final
linker IR, disassembly and artifact/tool hashes under
`build/reports/thinlto/<target>/` and `build/reports/fulllto/<target>/`.
These tests prove load elimination across the opaque call without pretending that
LLVM can inline Java Native Image machine code.


The `Boundary comparisons` workflow runs the standalone harness without CodSpeed
instrumentation or performance-series uploads. It compiles the generator from
current Java sources with pinned `javac`. Build/run/report commands remain usable
locally. Historical local before/after data is checked in under
`benchmarks/comparison/baselines`; it is advisory because this shared workstation
experienced substantial concurrent load.

The [adapter scalar baseline](../benchmarks/comparison/baselines/adapters-macos-arm64.md)
records five fresh processes for direct, normal/critical FFM, explicit library
bindings and static JNI, including Java heap allocation counts. Matching
[assembly evidence](../benchmarks/comparison/evidence/README.md) records which
generated and handwritten paths are instruction-equivalent. These scalar results
do not establish buffer, record, callback or resource-lifecycle performance.

See `benchmarks/comparison/evidence/` for the scalar direct-call instruction
comparison and [operations](operations.md) for symbol-sidecar publication.


## Performance charts

The [README](../README.md#performance) compares [v0.31.0](https://github.com/elide-dev/myna/releases/tag/v0.31.0)
on a Threadripper PRO 9965WX running Linux and an Apple M5 Ultra running macOS.
The [results table](charts/measurements.md) covers the
[dedicated survey](https://github.com/elide-dev/myna/actions/runs/52644254142).
For Linux upcalls the tagged survey parser rejected the `perf` user-space
suffix. The charts and callback table use the [full upcall run](https://github.com/elide-dev/myna/actions/runs/52644282833)
at the same tag on the same host, including the two NFI cases.
Its [raw data](../benchmarks/upcalls/baselines/readme.json) records time and
peak RSS only. No counters from another run are substituted.
The [raw files](../benchmarks/charts/0.31.0/) include loop timings, process
measurements, source and binary hashes, build settings and host information.

Each comparison uses five fresh processes per path. The bar is the median
of their medians and the whiskers span them. Each process runs ten timed
rounds for downcalls or twelve for upcalls. The loop and callee are included.
Read each zero-based panel separately. Each ratio divides the last row's
median by the first row's median on the same host, with equal iterations.
A badge requires separated ranges and at least a 1.05× ratio in either
direction. A process spread above 10% (max/min) or median absolute deviation
above 2% of the median gets a variability label instead. The ratios describe
one build. Use paired runs to assess changes across revisions.

The two critical FFM panels distinguish the JDK adapter choices. The runtime-bound
control creates a handle once with the symbol address and reuses it. The
optimized control prepares an unbound adapter at image build time and passes
the address on each invocation. Both call the same symbol with
`Linker.Option.critical(false)`. Myna's loader handle targets a generated
static method. The process address resolves at runtime. The separate lookup
factory accepts a caller-supplied `SymbolLookup`. See the [measured loops](../benchmarks/comparison/Jvm.java).

The compressed disassembly excerpts cover the [AMD64](../benchmarks/charts/0.31.0/amd64-ffm.asm.gz)
and [ARM64](../benchmarks/charts/0.31.0/arm64-ffm.asm.gz) critical FFM
loops. In `GeneratedLoaderCriticalFfm_run`, the loop calls through a register
(`callq *%r10` on AMD64, `blr x30` on ARM64). In `ManualBoundCriticalFfm_run`,
it calls `MethodHandle_invokeBasic`. The prebuilt unbound control also calls
through a register. The collector verifies the full assembly hash before
extracting these functions. The two `*-callsite.asm.gz` files retain the
identity and scalar loops and their C controls. Their companion JSON files
identify the binaries and original disassembly.

### Reproduce the cards

Rendering uses the retained samples and vendored fonts. From the repository root, run

```sh
python3 -m venv build/cards-venv
build/cards-venv/bin/pip install --require-hashes -r benchmarks/charts/requirements.txt
build/cards-venv/bin/python benchmarks/charts/test_cards.py
build/cards-venv/bin/python benchmarks/charts/render.py --update-readme
python3 scripts/check-hygiene.py
```

To repeat collection, run the [survey workflow](../.github/workflows/benchmark.survey.yml)
against a tag. For this snapshot, download the survey and the
[full callback workflow](../.github/workflows/benchmark.upcalls.yml)
into separate artifact directories. The collector combines the individual
Mac upcall process files from one campaign. Other suites retain the original
JSON byte for byte after decompression.

```sh
gh run download 52644254142 --dir build/survey
gh run download 52644282833 --name svm-upcall-baseline --dir build/survey/svm-upcall-baseline
python3 benchmarks/charts/evidence.py build/survey
python3 benchmarks/upcalls/report.py update-readme
```

For a new release, check the tag, suite sizes, benchmark definitions, toolchain
and hardware in the artifacts before updating the pins in
[the collector](../benchmarks/charts/evidence.py). Keep each release's
evidence separate. Regenerate both themes and the measurements table in
the same PR. CI verifies the input and output hashes and independently
rerenders both themes. Refresh the plotting lock with
`uv pip compile --no-emit-index-url --generate-hashes --output-file benchmarks/charts/requirements.txt benchmarks/charts/requirements.in`.

### Historical plots

The [November 10, 2026 evidence record](../benchmarks/comparison/evidence/readme-2026-11-10/README.md)
lists the inputs, provenance and commands for the original Linux charts.
The historical Matplotlib renderers use their own hash-locked environment
from [benchmarks/comparison/requirements.txt](../benchmarks/comparison/requirements.txt).
Their SVGs, PNGs and manifests remain reproducible independently.

## Truffle cell costs

`mise run bench:cells-build` and `mise run bench:cells` measure generated Truffle cells from
runtime-compiled code on a Native Image: direct Java calls to the Native Image and AOT FFM bindings
against the same cells through consumer glue and through the generic interop wrapper, Truffle NFI
as the dynamic-FFI baseline, string borrows, and native, pinned and copied byte borrows by size.
Each case is a fresh process whose single compiled root must observe compiled code and print its
compilation trace; samples carry the current-thread allocation count. The
[harness contract](../benchmarks/cells/README.md) and the checked-in advisory
[Linux amd64 baseline](../benchmarks/cells/baselines/wsl2-linux-amd64-2026-11-07.md) describe the
cases; [Truffle native cells](truffle-cells.md#measurement) summarizes the results. Runtime-compiled
code is not in the image disassembly, so the inlining evidence is parity with the direct call plus
zero allocation, not assembly.

## Native call floor

Run `mise run bench:floor-build` and `mise run bench:floor` for matched native/SVM identity and arithmetic workloads. The [harness contract](../benchmarks/floor/README.md) specifies the exact calls, controls, unrolling, bounded batches, independent checksum oracle, and concurrent-GC test. The dedicated Native call floor workflow retains build commands, source/binary hashes, CPU identity, full assembly, sample logs and summaries. It is also manually dispatchable; the same controlled ARM runner variable applies.

For scalar `errno`, compare each of `dyncall-errno`, `words-errno`, `dyncall-errno-leaf` and
`words-errno-leaf` with its own `-control` series. All eight cases call the same C target
with a normal transition or an explicit bounded leaf. The captured cases restore the
previous error on each call and verify the final value outside the timing and counter
intervals. Both dedicated hosts track these cases. After the floor build, run just that
suite locally with

```sh
CODSPEED_PROFILER_ENABLED=false mise exec -- codspeed run -m walltime -- python3 benchmarks/hardware.py floor
```

The checked-in Linux and Mac default-leaf baselines are separate experiments, not cross-host speedup comparisons. Use five or more processes and the default 16,777,216 calls/sample when refreshing them. Keep the slower cases, including nonmonotonic batch sizes, in the full report.

The README compares binding ABI 2 defaults with handwritten SVM leaves.
The native C pointer reference unrolls four calls per loop. The
[full table](charts/measurements.md) includes custom pointers and explicitly
unrolled SVM variants. Use the [card renderer](#reproduce-the-cards) to refresh it.

`benchmarks/comparison/inspect-floor.py ARTIFACT_DIRECTORY OUTPUT_PREFIX` extracts the ordinary leaf stubs, native baselines and SVM loops from the full workflow assembly, preserving hashes and build metadata. It fails if a standalone custom pointer adapter remains or a binding ABI 2 build retains generated leaf wrappers/invoke stubs. Historical prototype data and its `floor-chart.py` renderer remain separate. All chart renderers are covered by input/output manifests and rerendered in the hygiene workflow. Do not silently replace an identity result with an arithmetic result or subtract independently timed controls to claim pure crossing cost.

### SVM upcalls

Run `mise run build:jvm`, then `mise exec -- python3 benchmarks/upcalls/run.py build` and
`mise exec -- python3 benchmarks/upcalls/run.py run --forks 5 --include-nfi`. Each process warms up three
rounds and records twelve. The native control, declared static target, generic dynamic target
and receiver-bound direct target perform the same dependent integer reduction. Matching void
hooks increment a volatile counter through each of the three generated FFM callback paths. Each worker round creates one native thread
and uses it for every callback in the round. Its timer excludes thread creation and joining
and includes any VM entry or attachment triggered by the callbacks. The explicit isolate-thread
entry point uses the current thread only. Both Komodo and TruffleData use this explicit-thread
shape for their benchmark hooks. These cases measure native-to-Java entry, while the Truffle
context entry in Komodo issue 125 is a separate operation.

Setup cases time creating a batch of stubs and closing the owning arena. Registration is outside
the timed loops in the invocation cases. CI publishes wall time to CodSpeed and retains the raw
elapsed times and binary hashes in the dedicated runner artifact.

In the [x86-64 baseline](../benchmarks/upcalls/baselines/linux-x86_64-before.json) and
[direct void callback run](../benchmarks/upcalls/baselines/linux-x86_64-after.json), measurements
used five processes per case on logical CPU 7. Within the latter executable, the median of process
medians for the no-argument notification was 799.49 ns/call with a dynamic target and 15.98 ns/call
with a declared static target on the calling thread. The corresponding native worker measurements
were 769.95 and 15.82 ns/call. Both target the same Java method, increment the same volatile counter,
and return through the same C loop. The direct x86-64 SVM high-level upcall stub inlined the
counter increment; the generic stub issued an indirect call. These measurements exclude registration
and guest context entry.

#### Dynamic calls with linked callback slots

After `mise run build`, run `mise exec -- python3 benchmarks/upcalls/dyncall/run.py`.
The [callback fixture](../tests/dyncall/README.md#native-callbacks) compares
a typed receiver and a generic MDC1 dispatcher in the same two-slot image.
Each batch makes one normal-transition dynamic call to the same C loop.
These timings exclude guest execution, registration and foreign thread entry.
The runner saves per-process samples and hashes in
`build/dyncall-sites/dispatch.json` and optimized instructions in
`build/dyncall-sites/dispatch.disassembly`. Copy the results before the next
fixture build, which replaces this directory.

#### Direct upcalls for a runtime-selected receiver

The `createDirect` factory binds a callback and its sentinel to one receiver. A matched
GraalVM `25.5.5-elide.32` experiment measured the existing dynamic adapter and the
receiver-bound adapter in separate Native Images. The benchmark sources, C executable
code, compiler options and logical CPU were identical. Each variant ran five fresh
processes per case, with alternating build order, on a shared Linux x86-64 host.

| Workload | Existing adapter | Receiver-bound adapter |
|---|---:|---:|
| Reducer, caller | 5,428.82 ns/call | 16.05 ns/call |
| Reducer, native worker | 5,973.10 ns/call | 17.05 ns/call |
| Void hook, caller | 1,645.97 ns/call | 18.99 ns/call |
| Void hook, native worker | 1,595.98 ns/call | 19.19 ns/call |
| Reducer registration and arena teardown | 8.63 µs/registration | 16.39 µs/registration |

The runtime-selected reducer spent 16% of baseline CPU samples in `LambdaForm.interpretName`.
In the receiver-bound build, 61% landed in the low-level direct upcall stub. The optimized
high-level stub loaded the receiver and target, checked their types, and reduced with one
integer add on the success path. The static reducer control measured 15.39 and 16.17 ns/call
on the caller, with overlapping ranges across processes. The factory is opt-in because
registration and arena teardown were more expensive in all five paired forks.

The [raw samples, revisions, binary hashes and profile summaries](../benchmarks/upcalls/baselines/linux-x86_64-receiver-bound.json)
identify the two experimental generator revisions. To reproduce, run `mise run bench:upcalls-build`
at each revision and alternate runs of `taskset -c 7 build/upcalls/measure build/upcalls/libbench.so CASE COUNT`.
Use 16,384 invocations or 256 registrations per round. Report the median of the five
process medians per case. The `after` revision routed its dynamic factory through the
receiver-bound adapter. The current `create` factory delegates to `createDirect`. The benchmark keeps the `dynamic` cases on `createGeneric` and exercises the default factory in the `bound` cases, preserving the historical adapter comparisons.

### Native callbacks into compiled Truffle code

The eight `guest-*` cases in the SVM upcall suite use a registered benchmark language.
The original `guest-each-*` and `guest-batch-*` cases load the context and call target
from static fields in their declared callback. Each `guest-bound-*` callback reads the
context and call target from its own registration. Both paths invoke the same guest AST
through a cached call target. A child node rotates a context-owned
integer and branches on its low bit. Each measured round checks the final value against
an independent recurrence and verifies that all 262,144 root executions observed
`CompilerDirectives.inCompiledCode()`. The volatile counters and state accesses are
included in the timings.

The [x86-64 debugger trace and instructions](../benchmarks/upcalls/baselines/linux-x86_64-truffle-receiver-paths.json)
show which direct stub the native loop entered for each target. The receiver-bound stub injects
the registration receiver. Both high-level stubs call the same Truffle compiled-target adapter.

In both `*-each-*` modes the callback enters its context and leaves it in a finally block on
every call. In both `*-batch-*` modes the native producer calls an entry hook once on the
delivery thread, delivers the entire round on that thread, and calls the exit hook before it
returns. The batch timer measures notifications between those hooks. Both modes still
cross the native boundary once per notification. A producer using batch entry must
own the delivery interval and balance entry and exit on the same thread, including
on errors. Independent notifications from framework-owned threads use per-call entry.

The `reducer-{bound,cell,nfi}-{caller,worker}` workloads return a signed 64-bit value on each
callback. One native loop feeds the previous result and a varying increment into the same
guest reducer. Its accumulator starts above 32 bits. The timer covers the C loop including
the return to C and excludes context entry and exit, thread creation and registration.
Each round verifies the final native result, guest result and event count. Each timed
round also checks that every guest invocation observed compiled execution. The NFI case
uses the native pointer from a libffi closure of signature `(SINT64,SINT64):SINT64`.
An untimed image smoke test exercises single-call context entry, restoration, signed results,
and return of the declared sentinel on guest exceptions and invalid result types.

On Linux x86-64, build the .32 benchmark and run
`mise exec -- python3 benchmarks/upcalls/stock.py --cpu 7 --blocks 12` on an available CPU.
This builds the same sources against stock GraalVM CE 25i5 GA using the pinned distribution
and Truffle jars. Each fresh process uses the identical native kernel. In the
[paired scalar results and machine traces](../benchmarks/upcalls/baselines/stock-25i5-scalar-upcalls-linux-x86_64.json),
the generated cell beat the NFI closure in all 12 blocks on each runtime. Both the Myna cell
entry and the NFI closure specialized a call in their Tier 2 compilations. The .32 cell and
handwritten receiver-bound bridge split their pairs six each way.

### Upcall benchmark cycle

CodSpeed tracks five processes per selected caller case. The full uninstrumented run adds the NFI closure control using `run.py run --forks 5 --include-nfi`. The full
[upcall workflow](../.github/workflows/benchmark.upcalls.yml) runs on demand.
Run `mise run bench:upcalls` locally for the same build, five processes per case,
raw JSON and Markdown summary. To publish a reviewed run, copy its `baseline.json` to
`benchmarks/upcalls/baselines/readme.json`, update
the README host description from the artifact metadata, then run
`python3 benchmarks/upcalls/report.py update-readme`.
