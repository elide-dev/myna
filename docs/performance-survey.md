# Native Image call survey, December 2026

## Benchmark priorities

1. **FFM and callbacks.** Compare the generated lookup factory against the bound linker handle and typed entries. Measure callback setup separately from invocation, including worker threads, failure sentinels and closeable arenas.
2. **Short buffer borrows.** Compare one 32 or 64 byte input with dedicated scratch. Check nested borrows, exceptions and pin thresholds. For two inputs, measure the bounded range helpers and generic copies separately. Profile create/adopt cells for owner and struct allocations.
3. **Dynamic dispatch.** Compare word-only signatures against the same direct target. Include both register-only and spilled arguments. Keep record and variadic fixtures as controls.
4. **Direct scalar calls.** Keep the handwritten controls, inspect optimized code and preserve each transition contract.

## Initial evidence before optimization

The [boundary](https://github.com/elide-dev/myna/actions/runs/51992608978) and
[floor](https://github.com/elide-dev/myna/actions/runs/51992608967) workflows built PR merge
`d90d7e4` for branch head `abcd7fa`. These are optimized Linux ARM64 benchmark executables with
GraalVM 25.7.0-elide.16. Five fresh processes per case passed all eight comparison and two floor
pairs. Values below are medians of process medians in ns/op. The [AMD64 snapshot](../benchmarks/comparison/baselines/scalar-0.16.0-linux-x86_64.md)
is historical (`c8802c5`). Only compare paths within a column.

| Scalar path | Linux ARM64 | Linux AMD64, 0.16.0 |
|---|---:|---:|
| Generated / handwritten direct leaf | 0.763 / 1.530 | 0.844 / 1.545 |
| Generated / handwritten normal | 14.081 / 14.087 | 4.813 / 4.815 |
| Generated / handwritten static JNI | 35.529 / 35.005 | 17.455 / 17.444 |
| Normal AOT FFM static / library | 14.116 / 35.692 | 5.738 / 14.251 |
| Critical AOT FFM static / typed | 1.181 / 2.927 | — / 1.601 |
| Critical AOT FFM runtime-bound handle | 4923.524 | 1489.590 |

The ARM64 runtime-bound handle allocated 3464 Java heap bytes/op. Its handwritten counterpart
took 4950.859 ns/op with the same allocation. The generated typed and static cases measured zero.
In the retained `ffm-aot.asm`, `Jvm$GeneratedCriticalFfm_run` calls `MethodHandle_invokeBasic` at
`0x50ce0` and contains allocation slow paths. The static entry uses `blr` at `0x51a10`.
Allocation samples establish the steady-state cost. The floor inspection found no standalone
generated leaf wrapper. The floor's dynamic k0 leaf took 5.755 ns versus 0.762 for the generated
direct leaf. Normal k0 took 16.233 versus 13.277. All timings include the kernel and loop.

### Callbacks

Local Apple M5 Max ARM64, `abcd7fa`, optimized SVM executable. The [30-case CodSpeed run](https://app.codspeed.io/elide-dev/myna/runs/6b33ec073a188f625546ea1c)
covers one process per case. The loop column below instead uses the raw samples from a separate
five-process CodSpeed invocation whose combined upload failed processing. Process counters came
from five additional launches per row through CodSpeed exec and macOS time. Each process runs
three warmup and twelve timed rounds of 16,384 callbacks. Counters include startup and shutdown.

| Calling thread | Loop ns/call, median (range) | Median peak RSS MiB | Median instructions/process |
|---|---:|---:|---:|
| [Generic dynamic](https://app.codspeed.io/elide-dev/myna/runs/6b33ec40fb2f97db23b5a21d) | 4415 (4026–9297) | 65.27 | 19,802,710,506 |
| [Receiver-bound](https://app.codspeed.io/elide-dev/myna/runs/6b33ec4b20b7ced30b782abb) | 9.25 (8.42–10.80) | 14.64 | 98,049,418 |
| [Static](https://app.codspeed.io/elide-dev/myna/runs/6b33ec5220b7ced30b782abe) | 9.46 (7.60–10.89) | 15.11 | 92,968,650 |

Receiver-bound registration cost about 5.46 µs versus 3.04 µs for dynamic. The invocation
gap matters for reused callbacks. Static and receiver-bound ranges overlap. The [Linux ARM64
CodSpeed job](https://github.com/elide-dev/myna/actions/runs/51992608876) also showed a large gap
in one process (4413 versus 19.29 ns/call). CodSpeed flagged hardware changes, unreliable
wall time and two unmeasured benchmarks. Avoid interpreting the branch deltas as speedups.

### Truffle

The [Linux ARM64 smoke run](https://github.com/elide-dev/myna/actions/runs/51992608892)
used one process per case. A typed 32-byte sum took 19.30 ns versus 8.46 with dedicated scratch.
The typed 256-byte two-range comparison took 11.74 ns versus 85.87 and 48 Java heap bytes/op
for generic borrows. A native create/adopt cell measured 184 bytes/op. These are investigation
leads. Earlier filtered macOS ARM64 data at `1c1e752` (five processes, Darwin process counters)
recorded 391 versus 219 instructions/op for typed versus dedicated 32-byte sums and 248 versus
702 for typed versus generic 256-byte comparisons. Refresh on both architectures.

## First optimization pass

Apple M5 Max ARM64, pinned GraalVM 25.7.0-elide.16, optimized Native Image
executables. The comparison scripts ran inside CodSpeed exec. The linked
reports time whole sweeps. Values below come from the executable's internal
rounds and macOS process counters. Each pair used five fresh processes per side,
alternating order, with ten measured rounds per process. The host was heavily
loaded. Overlapping timing ranges do not establish a wall-time improvement.

### FFM and callbacks

In the [FFM sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33f09e5ef46ce6702cca9f),
the critical lookup factory's scalar case used 48 Java heap bytes per call,
down from 3,464. Median peak RSS went from 61.8 to 28.0 MiB. Median ns/call
went from 9,097 (4,308–19,366) to 30.7 (29.1–34.5), with 16,384 calls per round.
The typed static control stayed allocation-free. The new path returns a handle
to the existing typed entry only when the runtime address, global lifetime,
transition and carriers match. The benchmark preceded a cold-path change to
use scope equality for the lifetime check. The Native Image tests cover a
redirected global symbol, closed and confined scopes, and normal versus critical calls.

The [upcall run](https://app.codspeed.io/elide-dev/myna/runs/6b33edd03a188f625546ea5e)
kept the generic adapter as a control. In one process per case the raw median
was 7.4 ns for the new default and 2,930 ns for the shared adapter on the calling
thread. Creating and closing registrations took 3.32 versus 2.15 µs. Use
`createGeneric` to retain the shared path when registration dominates.

### Buffer borrows

The [buffer sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33ef568f1aef973736c870)
used the retained `1c1e752` cell image as the earlier control. The hot scratch
reservation now returns an existing block without updating the growth request.
At 1,048,576 calls per round the compiled 32-byte sum measured 392 versus 380
instructions/op and the 64-byte sum 420 versus 408. The 256-byte generic pair
still allocates 48 bytes/op for pins. Other source differences and noisy timing
limit attribution.

### Dynamic and direct calls

The [word dispatch sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33f0c95ef46ce6702ccaa9)
compared `abcd7fa` with separate dispatchers for register and stack arguments.
Each round ran 4,194,304 calls. Instructions are whole-process totals including
startup, ten warmup rounds and checksums. RSS stayed near 9 MiB.

| Dynamic case | Before ns/call (range) | After ns/call (range) | Median retired instructions/process before → after |
|---|---:|---:|---:|
| One word, leaf | 6.14 (5.38–9.99) | 3.68 (3.10–5.50) | 9.04B → 6.01B |
| One word, normal | 8.12 (6.66–14.70) | 6.97 (6.23–12.39) | 9.97B → 7.54B |
| Nine words, normal | 8.48 (7.69–10.78) | 6.77 (6.18–8.76) | 13.33B → 11.73B |

The specialized one-word leaf stub contains eight ARM64 instructions versus
16 for the padded stub. An intermediate combined switch left an out-of-line
dispatcher and increased normal register-only instruction totals. Splitting
the switches restored inlining. The generated direct normal loop matched the
handwritten loop after target normalization (69 instructions each, including
alignment). The direct leaf had no standalone generated adapter. The direct
binding implementation and transition policies are unchanged.

## Mac ARM64 follow-up

On the M5 Max with the same pinned Native Image toolchain, each comparison used
five fresh processes per side, alternating order, ten warmup and ten measured
rounds. Values below are medians of per-process medians. Parenthesized ranges
span the five process medians. RSS is peak process memory. Instruction totals
include startup, reference checks and warmups unless labeled per call.

### Constant loader handles

The [critical scalar sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33f238113665b13dd2079e) ran 524,288 calls per round against the same
function in one optimized executable. The loader handle is a new opt-in path.
The explicit lookup benchmark still exercises a handle stored at runtime.

| Critical call | ns/call (range) | Allocated B/call | Retired/process | Peak MiB |
|---|---:|---:|---:|---:|
| Runtime lookup handle | 32.75 (22.86–113.80) | 48 | 6.75B | 61.0 |
| `LoaderHandles.leaf().invokeExact` | 1.01 (0.95–2.44) | 0 | 303M | 12.5 |
| Typed static control, second slot | 1.02 (0.94–1.06) | 0 | 302M | 12.5 |

The loader and typed loops had identical normalized ARM64 code, including
cold paths (288 instructions each, 12 alignment NOPs). The comparison harness
checks zero measured allocation for both scalar AOT cases. The loader accessor
exposes a constant handle to the existing static method. The native address
still resolves at runtime. Use the [lookup factory](jvm-roadmap.md) for scoped
or alternative libraries. An accessor is generated only for matching carriers.

### Dynamic dispatch

In the [dynamic sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33f2d0113665b13dd207bb),
keeping the decoded arity on the plan avoids a dependent load from the move
table. Moving the conversion and padding loops into a separate method kept
register dispatch inline. Each round ran 4,194,304 calls. Peak RSS stayed
near 9 MiB. Only the leaf timing ranges separated in this repeat.

| Dynamic case | Previous ns/call (range) | Current ns/call (range) | Retired/process before → after |
|---|---:|---:|---:|
| One word, leaf | 2.31 (2.30–2.36) | 2.08 (2.00–2.10) | 5.99B → 5.58B |
| One word, normal | 4.53 (4.39–4.95) | 4.61 (4.47–4.65) | 7.51B → 7.09B |
| Nine words, normal | 4.70 (4.64–4.83) | 4.70 (4.57–4.98) | 11.70B → 11.45B |

A split by leaf policy with switches on array length forced an out-of-line
register dispatcher and raised normal one-word instructions about 12%. That
variant was discarded. A separate repeat under heavy build load also showed
lower instruction counts for the retained change, with wide timing ranges.

### Compiled byte ranges

For a validated constant length of up to eight whole words, compiled Truffle
code reserves the ordinary scratch region and copies directly with unaligned
byte-array loads and native word stores. Variable sizes and partial words keep
the bulk copy. The pinning threshold, thread ownership and release order stay
the same. An earlier variable-length word loop took 490 instructions for 64
bytes and was discarded.

The [compiled range sweep](https://app.codspeed.io/elide-dev/myna/runs/6b33f42e8f1aef973736c919)
used 1,048,576 calls per round. These retired instructions come from the loop
counters. Every sample ran compiled and passed its checksum. The improvement
is in instruction count. Timing ranges overlap and process RSS increased.

| Case | Previous ns/call (range) | Current ns/call (range) | Retired/call | Peak MiB |
|---|---:|---:|---:|---:|
| Typed 32-byte sum | 11.05 (10.16–14.62) | 9.45 (9.00–12.46) | 379 → 331 | 59.8 → 60.8 |
| Typed 64-byte sum | 11.34 (10.73–17.52) | 10.61 (10.31–15.32) | 407 → 378 | 59.7 → 61.3 |
| Generic pair of 32-byte ranges | 18.36 (17.56–18.86) | 17.54 (17.25–18.18) | 640 → 549 | 77.9 → 79.9 |

### Static calls in Native Image

The [counter run](https://app.codspeed.io/elide-dev/myna/runs/6b33f7bc483e7f8e4e5e889c)
used five processes per case, ten warmups and ten measured samples of 2,097,152
dependent calls. The report on CodSpeed times the outer command. These values
come from [inside each sample](benchmarking.md) on Mac ARM64.
Both sides call the same separately compiled function with the same transition.
Instructions and cycles include the loop and target. No control was subtracted.

| Path | Generated ns/call (range) | Handwritten ns/call (range) | Retired/call generated / handwritten | Cycles/call generated / handwritten |
|---|---:|---:|---:|---:|
| Direct leaf | 0.955 (0.942–0.961) | 0.999 (0.947–1.015) | 12.77 / 19.51 | 4.06 / 4.26 |
| Direct normal | 4.423 (4.034–4.830) | 4.175 (3.955–4.793) | 40.03 / 40.02 | 18.84 / 17.70 |
| Static critical FFM | 0.958 (0.940–0.996) | 1.984 (1.962–1.989) | 20.52 / 45.01 | 4.08 / 8.47 |
| Static normal FFM | 4.029 (3.934–4.820) | 4.881 (4.797–5.129) | 46.05 / 76.04 | 17.19 / 20.70 |
| Static JNI | 8.855 (8.765–10.709) | 8.990 (8.801–11.003) | 246.42 / 246.43 | 37.48 / 37.90 |

All 650 samples including controls and the constant loader handle measured zero
current-thread Java heap bytes. Peak RSS medians matched within each pair at
8.95 MiB for direct and JNI calls and 12.64 MiB for AOT FFM. These are separate
executables, so the difference cannot be attributed to a single adapter.
The [timing repeat without loop counters](https://app.codspeed.io/elide-dev/myna/runs/6b33f731483e7f8e4e5e8882)
also showed a clear advantage for static critical FFM. The other dependent
call timings overlap their controls.

The arithmetic target itself takes six ARM64 instructions. The direct generated
leaf eliminates the handwritten leaf's eight-instruction stub, reducing retired
instructions about 35%. The arithmetic loop is close to its Java control
(0.942 ns). In the [identity test](https://app.codspeed.io/elide-dev/myna/runs/6b33f768483e7f8e4e5e8892)
with 8,388,608 calls per round, the generated leaf took 0.475 ns (0.469–0.529),
the inline pointer 0.527 ns (0.468–0.535) and handwritten no-transition
`@CFunction` 0.997 ns (0.996–1.019). The two static cases both peaked at
8.94 MiB by median.

The normal path already inlines its transition. Forcing inlining in an
[experimental build](https://app.codspeed.io/elide-dev/myna/runs/6b33f75f483e7f8e4e5e888e)
kept the normalized code identical. Caching a global address segment instead
of constructing it from the runtime address raised critical FFM from 0.950
to 1.944 ns and normal FFM from 3.961 to 4.872 ns. Both experiments were
discarded. The remaining FFM address loads and null checks, SVM transition
bookkeeping and JNI exception checks have distinct purposes. Keep transition
and lifetime contracts intact when comparing future compiler changes.

## Repeat the survey

Dispatch [Native Image performance survey](../.github/workflows/benchmark.survey.yml) for five
processes per case on hosted Linux AMD64 and ARM64. Each suite builds and measures on the same
runner and retains raw results and a separate summary. Hosted timings are advisory. Keep the
[paired gates](benchmarking.md#paired-performance-gates) on controlled hardware. The workflow
uses standalone comparisons and leaves CodSpeed series separate.

After building and running a suite, use `python3 benchmarks/survey.py build/floor` or substitute
`comparison`, `cells` or `upcalls`. Rebuild after changing harness files. Standalone runs require
`/usr/bin/time` (GNU time on Linux). Each fork records `process.peak_rss_bytes`. Darwin records
available instructions and cycles. On controlled Linux hosts with PMU access, repeat separately
with `MYNA_BENCH_PERF=1` and perf installed. This counts the entire process tree including time.
Unsupported or multiplexed events invalidate that run. Keep ordinary timings separate.
CodSpeed upcalls launch directly for PID attribution and omit these resource totals.

Use timed ns/op and per-loop retired instructions/op first. For cells, use the existing
[loop counters](../benchmarks/cells/README.md) with matching scopes. The scalar comparison also supports loop
counters. Extend that coverage to callbacks next. Never divide whole-process totals by timed calls. Compare peak RSS
at matched iteration counts and heap settings. Track Java allocation separately. Use cycles,
branch misses and L1/last-level cache misses per operation to explain specific gaps, especially
for indirect dispatch and larger buffers. Check PMU event definitions per CPU. Keep cold start,
steady state and runtime-compiled code separate.
