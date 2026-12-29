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

## Linux AMD64 follow-up

On December 29, 2026, the controlled Linux host `unclemax` (Ryzen Threadripper
PRO 9965WX, performance governor) ran the Native Image executables on CPU 7.
The pinned compiler was GraalVM 25.7.0-elide.16 with the external driver,
`-O3 -march=compatibility`. The measurements used five processes per case.
Timings are medians of per-process medians. Ranges span the process medians.
Peak RSS includes startup. Head `b033214` contains all six Mac commits.

### Static calls

Each round used 2,097,152 dependent calls. All 650 measured samples including
controls and the loader handle recorded zero current-thread Java heap bytes.
Timings and peak RSS come from uninstrumented runs. Separate runs used
a pinned hardware counter group on the measuring thread for retired user
instructions and cycles, with process-scoped perf access. Both counters
include the loop and native target. No control was subtracted.

| Path | Myna ns (range) | Handwritten ns (range) | Retired/call Myna / handwritten | Cycles/call Myna / handwritten | Peak MiB Myna / handwritten |
|---|---:|---:|---:|---:|---:|
| Direct leaf | 0.845 (0.845–0.845) | 1.589 (1.589–1.590) | 12.50 / 16.75 | 4.25 / 8.00 | 9.02 / 9.06 |
| Direct normal | 5.161 (5.159–5.163) | 5.162 (5.160–5.162) | 34 / 34 | 26.01 / 26.00 | 8.85 / 9.00 |
| Critical FFM | 0.896 (0.896–0.897) | 1.394 (1.393–1.394) | 18.51 / 43.01 | 4.51 / 7.01 | 13.24 / 13.24 |
| Normal FFM | 5.163 (5.159–5.164) | 5.958 (5.954–5.959) | 37 / 70 | 26.01 / 30.01 | 13.43 / 13.43 |
| Static JNI | 17.528 (17.523–17.530) | 17.531 (17.518–17.537) | 199.63 / 199.63 | 88.27 / 88.27 | 9.06 / 9.29 |

The constant loader handle measured 0.996 ns, with the same normalized code
and retired count as typed critical FFM, but 5.01 cycles per call. Its timing
difference remains unexplained. The normal direct loops differ only in a RIP-relative displacement
to the same address. The generated JNI C wrapper has two extra alignment
`int3` bytes after its final jump. Neither shows extra executed instructions.

### Changes since the pre-optimization revision

Alternating pairs used `abcd7fa` and `b033214` on the same core. The original
callback default is the old dynamic case. The new default is the bound case.
Each callback process took 12 samples, with 16,384 invocations per sample
or 256 registrations and teardowns. The scalar FFM comparison used 32,768
calls per round, dynamic calls 4,194,304 and compiled cells 1,048,576.

| Case | Previous ns | Current ns | Peak MiB before → after |
|---|---:|---:|---:|
| Critical runtime lookup | 1576.12 | 21.95 | 62.5 → 43.6 |
| Callback on caller | 2288.13 | 12.48 | 69.6 → 18.8 |
| Callback on worker | 2279.21 | 12.48 | 69.6 → 18.8 |
| Callback setup and teardown | 3220.15 | 4961.59 | 37.1 → 53.3 |
| Dynamic one-word leaf | 2.959 | 2.198 | 9.32 → 9.20 |
| Dynamic one-word normal | 6.751 | 5.955 | 9.32 → 9.27 |
| Dynamic nine-word normal | 8.144 | 7.149 | 9.33 → 9.19 |
| Typed 32-byte sum | 17.98 | 12.33 | 70.7 → 71.6 |
| Typed 64-byte sum | 19.28 | 14.91 | 70.7 → 71.9 |
| Generic pair of 32-byte ranges | 21.94 | 15.70 | 87.6 → 89.5 |

Runtime lookup allocation dropped from about 3,464 to 48 B/call. Typed static
FFM remained at 0.896 ns and zero allocation in both builds. Registration-heavy
workloads can still choose the generic callback. Record call timing ranges
overlapped. The 256-byte range pair still pinned two arrays at 48 B/call.

### AMD64 spill dispatch

The nine-word path on SysV AMD64 has six register arguments and three stack
arguments. Switching on the already validated array length lets Graal prove
the argument loads safe. The dispatcher's disassembly went from 76 unsigned
`jb` branches to zero. Register calls and other ABIs keep their original
switches. A trial on the Mac slowed the same case from 5.07 to 5.55 ns, so
the change is limited to SysV AMD64.

For the change in `282180c`, two alternating five-process comparisons went
from 7.148 to 6.949 ns and from 7.149 to 6.951 ns. The second run's ranges
were 7.146–7.150 and 6.950–6.952 ns. A third run built both sides with the
[hardware counter harness](../benchmarks/floor/README.md) and found **137 to
123 instructions and 36 to 35 cycles per call**. The one-word leaf, normal
and record cases held at 68, 80 and 150 instructions. Peak RSS moved in
opposite directions between runs. No memory saving is claimed.

The handwritten nine-word control still takes only 49 instructions and 27
cycles. A separate user-mode cycle profile attributed 91% of samples to
`Dynamic_invokeSpill`, including its transition. For the runtime lookup FFM
case, method-handle argument conversion and internal invocation accounted
for about 45% of samples together.

### Fixed-arity dynamic calls

At `2c24aaa`, callers that know the argument count can use
[`Plan.callWords`](../tests/dyncall/README.md). This keeps the address and
signature dynamic. The plan still selects the transition. The AMD64 binary
checks the address and compares the site with 4099 (leaf) and 4098 (normal)
for one argument. The leaf branch calls the pointer directly. The normal
branch retains the SVM transition and atomic state update.

Existing array callers also benefit from inlining the bounded leaf.
Alternating the previous and new executables across five processes each
at 4,194,304 calls per sample reduced the one-word leaf from 2.187 ns
(2.185–2.190) to 1.612 ns (1.605–1.674). The one-word normal, nine-word
normal and 16-byte record timing ranges overlapped across builds.

The same executable ran each row on CPU 7 with five fresh processes and
2,097,152 dependent calls per sample. Wall time and peak RSS come from
ordinary runs. Separate runs counted user instructions and cycles around
the timed loop. Each group calls the same native target.

| Path | ns/call (range) | Retired/call | Cycles/call | Peak MiB |
|---|---:|---:|---:|---:|
| One word, generated static leaf | 0.844 (0.844–0.845) | 12.50 | 4.25 | 9.58 |
| One word, handwritten leaf | 1.639 (1.637–1.639) | 16.75 | 8.25 | 9.31 |
| One word, array leaf | 1.594 (1.592–1.692) | 63 | 8.01 | 9.64 |
| One word, fixed-arity leaf | 0.993 (0.992–1.191) | 26 | 6.00 | 9.66 |
| One word, handwritten normal | 5.158 (5.155–5.159) | 34 | 26.00 | 9.36 |
| One word, array normal | 5.955 (5.954–5.956) | 80 | 30.00 | 9.66 |
| One word, fixed-arity normal | 5.358 (5.354–5.359) | 47 | 27.00 | 9.68 |
| Nine words, handwritten normal | 5.359 (5.358–5.361) | 49 | 27.00 | 9.32 |
| Nine words, array normal | 6.949 (6.943–6.952) | 123 | 35.01 | 10.02 |
| Nine words, fixed-arity normal | 5.556 (5.553–5.561) | 59 | 28.00 | 9.68 |

The one-word fixed-arity leaf took 1.191 ns in the counter run. Treat
sub-nanosecond timing as variable. The normal paths came within one cycle
of the matching handwritten calls. For nine arguments the first eight
are constant zeros in both the fixed-arity and handwritten loops. The
array path loads them from reused storage.

For an independent allocation check, a separate build replaced the
`FloorMeasure.run` call in `Floor.java` with `Measure.run` from the scalar
comparison harness. Five processes each ran the three array cases, three
fixed-arity cases and both generated static controls with
`-Dmyna.bench.zero-allocation=true` and 1,048,576 calls per sample.
All 400 measured samples reported zero current-thread Java heap bytes.
The allocation canary recorded at least 4,104 bytes. This excludes plan
setup and native allocation. Peak RSS showed no consistent saving.

On Mac ARM64, five processes per case at 1,048,576 calls per sample gave
different results. The nine-word array path took 4.250 ns (4.231–4.375)
versus 4.852 ns (4.611–5.358) for fixed arity, despite 132 versus 68
instructions. The one-word array leaf took 1.665 ns versus 1.697 ns for
fixed arity. Keep the array API available on both platforms.

### Buffer tradeoff

In a separate paired test of two generic read-only 256-byte ranges,
`-Dmyna.truffle.pinThreshold=257` forced scratch copies. The counter run
reduced allocation from 48 to effectively zero B/call, median peak RSS from
134 to 86 MiB and cycles from 180 to 136. Retired instructions rose from 537
to 746. The earlier uninstrumented timing ranges overlapped. This setting
affects other arrays too, so the default remains unchanged. The existing
typed pair took 4.73 ns, 150 instructions and no per-call allocation on this
workload.

## Typed lookup, bounded ranges and record pairs

The next pass used five fresh Native Image processes per case on each
machine. Entries below are median nanoseconds per call from ordinary runs
and retired instructions per call from separate counter runs. These are
comparisons of invocation paths within each executable. Setup, plan
decoding and symbol resolution occur before the loop. The Mac was under
variable load. Compare the two paths on each host separately.

| Invocation paths | Mac ARM64 ns | Mac instructions | Linux AMD64 ns | Linux instructions |
|---|---:|---:|---:|---:|
| Runtime handle → typed critical binding | 33.29 → 2.22 | 660 → 30 | 15.91 → 0.99 | 502 → 29 |
| Ordinary → bounded 32-byte sum | 12.23 → 6.66 | 330 → 158 | 12.30 → 4.30 | 304 → 150 |
| Ordinary → bounded 64-byte sum | 13.69 → 7.27 | 379 → 186 | 14.78 → 6.64 | 392 → 226 |
| Generic → existing bounded 256-byte pair | 31.22 → 9.85 | 701 → 248 | 35.82 → 4.75 | 537 → 150 |
| Two-word record, array → fixed inputs | 5.61 → 4.98 | 122 → 75 | 7.51 → 5.75 | 119 → 66 |

**Runtime FFM.** For 524,288 calls per sample, a reused
[`CriticalLibraryBinding`](jvm-roadmap.md) eliminated the runtime handle's
48 Java heap bytes per call. Peak RSS fell from 61.1 to 12.6 MiB on Mac
and 70.5 to 13.6 MiB on Linux. Matching loader symbols use the same
critical adapter as the static method. On Linux the typed call took 5.01
cycles, matching the static control. On Mac the typed and handwritten
instance timing ranges overlapped. A raw handle stored in a runtime field
still pays for dynamic invocation.

An alternating AMD64 repeat with 2,097,152 calls per sample isolated
the improvement to the existing typed binding in `f8f985c`. It went from
1.429 to 0.995 ns, 47 to 29 instructions and 7.19 to 5.01 cycles. Both
versions already allocated zero bytes per call.

**AMD64 code alignment.** The same repeat exposed a layout effect. The
static FFM control went from 0.896 to 0.995 ns. In the counter run the
constant loader handle moved in the opposite direction. Both loops
retired 18.51 instructions per call, with matching instruction and register
sequences. Whichever loop started on a 64-byte boundary took 4.51 cycles.
The other started 32 bytes into a cache line and took 5.01 cycles.

Rebuilding both FFM executables with the pinned Native Image driver's
`-H:+UnlockExperimentalVMOptions -H:CodeAlignment=64 -H:-UnlockExperimentalVMOptions`
gave 0.896 ns and 4.51 cycles for both loops in both builds. The new typed
binding stayed at 0.995 ns. This setting applies to the whole image. It
added 197,160 bytes to the new benchmark binary.

Generated bindings and dynamic call sites now request **64-byte code
alignment by default** in `native-image.properties`. The setting travels
with the shared bindings JAR across platforms. Keep the generated
`META-INF` tree when compiling and packaging the classes. To compare
against the driver's automatic layout, put
`-H:+UnlockExperimentalVMOptions -H:CodeAlignment=0 -H:-UnlockExperimentalVMOptions`
after the class path. It changes compiled code placement only. Native
data layouts, transitions and ABI fingerprints stay the same.

The default in `062c684` reproduced the explicit flag's result without a
command-line alignment option. On Linux AMD64, five alternating processes
per build ran 2,097,152 dependent calls per sample. Static critical FFM
went from 0.996 ns (0.995–0.997) to 0.896 ns (0.896–0.897). The loader
handle held at 0.896 ns and the typed binding at 0.995 ns. Static FFM
peak RSS rose from 13.57 to 13.90 MiB. The separate floor benchmark
retained 26 cycles for direct normal calls and 29 for record pairs.
The paired Mac ARM64 runs showed overlapping timing ranges for all six
cases, including static critical FFM at 1.166 ns (0.989–1.214) before
and 1.140 ns (1.094–1.212) after. No Mac speedup is established.

**Read-only ranges.** The [bounded overload](truffle-cells.md#typed-byte-ranges-on-native-image)
now accepts one input and scalar arguments. At 1,048,576 calls per sample,
both sum sizes had disjoint timing ranges on both hosts. Every measured
sample ran in compiled code. Peak RSS for the 32-byte sum went from 61.1
to 52.2 MiB on Mac and 69.9 to 61.0 MiB on Linux. The existing bounded
two-input call also avoids the generic pair's 48 bytes of pins per call.
Forcing scratch copies and unrolling up to 256 bytes in an AMD64 trial
cut the generic pair's peak RSS to 96 MiB but raised instructions from
537 to 659. That experiment was discarded. Use the bounded overload only
when the native contract permits it.

**Record pairs.** The [two-word helper](../tests/dyncall/README.md) in
`d4f268a` removes padding for existing array calls. On AMD64 those calls
dropped from 150 to 119 instructions. With 4,194,304 calls per sample,
`callPair` and the handwritten helper both took 29 cycles and had the same
5.751–5.758 ns timing range. Mac ranges overlapped for the array
(5.474–6.770 ns), fixed inputs (4.615–5.936 ns) and handwritten helper
(4.990–6.226 ns). A separate Linux allocation build
used the scalar allocation harness with 1,048,576 calls per round.
All 150 measured samples across the three record cases reported zero
current-thread Java heap bytes. The allocation canary recorded 4,104 bytes.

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
