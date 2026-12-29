# Truffle cell call costs

The `bounded-sum-range-{0,32,64}` cases use the same native sum, offset
and dependent salt as `typed-sum-range`. The benchmark's `BoundaryCells`
variant adds an explicit 64-byte heap maximum to this leaf. The ordinary
variant keeps its scratch and pinning policy. Compare the two only for
inputs that meet the bound. Both loops run in compiled Truffle code.

Run `mise run build:jvm`, `mise run bench:cells-build`, then `mise run bench:cells`. Results, the
Native Image build log, per-process samples with each process's Truffle compilation trace, input
and binary hashes, commands and toolchain identities are retained under `build/cells/`. The
`Truffle cell costs` workflow runs the same experiment on the hosted ARM machine with one process
per case (`--forks 1`), a smoke run that keeps every compiled-path, allocation and checksum check
within a short job; publishable numbers use the default five. Use the same machine and build for
comparisons.

Every case is one fresh process running one language-less Truffle root (a `NativeCell` driven
through its `NativeFunction` wrapper from the host) that contains the whole measured loop. The
polyglot context compiles immediately, in the foreground, single tier, and fails on compilation
failure; every measured sample must observe `CompilerDirectives.inCompiledCode()` and the process
must print an `opt done` trace, otherwise the run fails. Ten warmup and ten retained samples per
process, five processes per case, seeded case order with adjacent matched pairs and alternating first side, a current-thread Java heap allocation
counter with its own canary, and an independent Python oracle for every checksum match the other
harnesses. Controls are not subtracted.

Scalar cases run the dependent recurrence `x = x * 1664525 + 1013904223` through
`myna_bench_leaf` (binding ABI 2 leaf) or `myna_bench_step` (`native_leaf=false` transition) from
the shared comparison kernel, each call depending on the previous result:

- `control`: the recurrence in Java inside the compiled root.
- `direct-leaf`, `direct-step`: plain Java calls to the generated Native Image bindings, the floor
  a cell should match.
- `direct-ffm-leaf`, `direct-ffm-step`: one AOT call per iteration to the generated static FFM binding. The loop is runtime-compiled. The call crosses a Truffle boundary because the binding resolves a process-local symbol. The direct FFM buffer and slab cases use the same boundary.
- `glue-*`: language-specific glue, a consumer node that adopts the generated cell as a child and
  calls `execute` directly, for the Native Image and FFM backends.
- `typed-*`: the same glue holding the concrete generated cell type and calling its primitive
  `executeLong`, so the result is never boxed and no `UnexpectedResultException` handler is needed.
- `interop-*`: the generic path, the cell's executable wrapper called through a dispatched
  `InteropLibrary`.
- `nfi-leaf`: Truffle NFI (libffi backend) bound to the same leaf symbol, the dynamic-FFI
  baseline. NFI is an internal language, so a two-method benchmark language (`BenchLanguage`)
  binds the symbol and hands the function to the host; it is the only DSL-processed source here.

- `hand-step`: `Cells.step` behind a hand-written `@TruffleBoundary`, the shape cells are compared
  with for transitioning imports; `glue-boundary-step` is the generated cell with
  `truffle_transitions=boundary`.

Buffer cases measure `NativeBytes`' own scalar buffer messages, the path a guest's reads and writes
take, through a dispatched `InteropLibrary`: each step writes the recurrence's value with
`writeBufferLong` and reads it back with `readBufferLong`. `buffer-native` uses a segment of the
global arena (no scope to check), `buffer-shared` one of a shared arena and `buffer-confined` one
of an arena confined to the measuring thread, so the three show what the messages' scope check
costs (#128).

Slab cases call a ten-argument entry (two byte buffers, two opaque pointers, five integers),
exported as a leaf (`slab`) and as a transition (`slab-step`): `direct-*` passes raw addresses,
`invoke-*` calls the cell's static `invoke` with the same raw addresses,
`hand-slab-step` does so behind a hand-written boundary, `glue-*-native` passes `NativeBytes` and
`NativePointer` values through the cell, `glue-slab-heap` passes `HeapBytes` (both copied, since a
byte pointer without a `borrow` declaration is NUL-terminated), `glue-slab-bytes-heap` passes the same `HeapBytes` to an import whose byte buffers are declared
`truffle_buffer` (the 256-byte one is pinned, the 16-byte one copied, neither terminated),
`glue-boundary-*` uses the
`boundary` cell and `interop-*` the executable wrapper.

Guest values (buffers, pointers, arrays) live in non-final fields of the measuring node, so partial
evaluation sees them as values, not constants, as it would for arguments arriving from guest code.

Borrow cases call `myna_bench_sum(bytes, count, salt)`, a leaf that adds the bytes of a pattern
buffer to the previous result, lending the same buffer on every call. Sizes are 16, 256, 1024,
4096 and 65536 bytes; call counts scale down with size so each sample sums a similar volume.

- `direct-sum-N`: a raw pointer from Java, the floor including the summing work.
- `glue-sum-native-N`: `NativeBytes` lent in place.
- `glue-sum-pin-N`: `HeapBytes` with `-Dmyna.truffle.pinThreshold=1`, so the array is pinned.
- `glue-sum-copy-N`: `HeapBytes` with the threshold above any size, so the array is copied.

At 256 bytes the same sum also runs with one array pinned by hand, behind a boundary (`hand-sum-pin`)
and visible to partial evaluation (`inline-sum-pin`), against the cell; `*-sum-step-*` repeats that
across a transitioning import, and `glue-sum-mixed` alternates native memory and a pinned heap
array at one call site.

Create cases run a create and its release per iteration over a 256-byte pattern buffer, each
initializing a 16-byte struct in place (all leaves): `adopt` keeps its input until the release,
which sums it (`borrow … lifetime=resource:Adopted`), and `scan` sums it during the call and keeps
the sum (`lifetime=call`). Each release adds its sum to a total the body reads once per sample.

- `direct-create-adopt-256`, `direct-create-scan-256`: the bindings with raw addresses and the
  caller's own struct.
- `glue-create-*-native-256`: the create cell lending `NativeBytes` in place, then `close()` on the
  owner it returns.
- `glue-create-*-copy-256`: the same with `HeapBytes`, which `scan` copies onto the scratch stack and
  `adopt` copies into native memory its resource holds until the release.

`--cases REGEX` runs a subset; a partial run is marked as a smoke run.

String cases call `myna_bench_text(text, salt)`: `direct-text` passes a native C string,
`glue-text` lends an 11-character ASCII Java string, `nfi-text` passes the same string through
NFI's `STRING` conversion. The other cases vary the text and how it is held:

- `glue-text-utf8` and `glue-text-wide` lend Java strings with two two-byte characters (13 UTF-8
  bytes) and seven three-byte characters (21 bytes).
- `glue-text-truffle`, `-truffle-utf8` and `-truffle-wide` lend the same three texts as UTF-16
  `TruffleString`s, as JavaScript passes its strings, read through the TruffleString API.
- `glue-text-truffle-fresh` builds a new ASCII `TruffleString` from bytes on every call, so nothing
  cached on an earlier call can be reused.
- `glue-ffm-text` lends the ASCII Java string to the FFM cell.

FFM cases lend bytes to `myna_bench_sum` (256 bytes) and the slab entry through the FFM cells.
`direct-ffm-sum-256`, `-sum-shared-256` and `-sum-confined-256` call the static FFM entry with a
segment of the global arena, of a shared arena and of an arena confined to the measuring thread;
`glue-ffm-sum-native-256`, `-shared-256` and `-confined-256` lend `NativeBytes` over the same three
kinds of segment, and `glue-ffm-sum-copy-256` a copied heap array, which has no segment;
`typed-ffm-sum-*` repeat the native, shared and confined cases through the cell's `executeLong`.
`direct-ffm-slab` calls the static slab entry with two global segments, `direct-ffm-slab-shared`
with two segments of one shared arena, and `direct-ffm-slab-mixed` with a global segment and a
heap array copied for each call through `Borrow.ofArray`, as the cell copies it;
`glue-ffm-slab-native`, `-shared`, `-heap` and `-mixed` lend both byte buffers as global segments,
as segments of one shared arena, as copied heap arrays, and one global segment and one heap array,
and `typed-ffm-slab-native`, `-shared` and `-mixed` repeat three of them through `executeLong`.

### Checked heap windows

Run `mise exec -- python3 benchmarks/cells/run.py run --cases range --counters --output build/cells/windows.json`
after the build. The single-input cases sum 0, 32, 64, 4096 or 8192 bytes starting at offset 3
in a 64 KiB slab. The manual control uses dedicated scratch space below 256 bytes and a scoped
pin above it. The typed version uses the regular thread-local scratch stack and pin threshold.
The two-input cases compare equal 16, 32, 64 and 256 byte regions at offsets 3 and 387 in
one slab. The generated and manual bounded helpers use no pins or copies. The generic control
takes two call borrows, so each call copies twice below the threshold and pins twice at 256.
The two-input groups rotate across forks. These comparisons are advisory.

The optional counters surround each complete measured loop. macOS reports process-wide
instructions and cycles via `proc_pid_rusage`. Linux requires perf event headers and
permission to read pinned user-space counters on the benchmark thread. A missing or stalled
counter fails a requested counter run. Omit `--counters` for ordinary timing. Compare only
matching scopes. Filtered runs are marked as smoke tests, even with five forks.
