# Native leaf floor

Run `mise run bench:floor-build`, then `mise run bench:floor`. The dedicated Native call floor workflow runs the same experiment on compatible ARM hardware. Results, complete disassembly, input/binary hashes, commands, toolchain identities, and per-process samples are retained under `build/floor/` and in CI artifacts. Use the same machine and build for comparisons; absolute times from the existing Linux scalar baseline are not interchangeable with local macOS results.

To measure retired instructions and cycles on the Native Image loops, use a
separate run after the same build.

```sh
mise exec -- python3 benchmarks/floor/run.py run --counters --forks 5 --iterations 1048576 --output build/floor/pmu/results.json
python3 benchmarks/survey.py build/floor/pmu
```

The counters bracket the full sample outside the timer. Linux uses a pinned
user-mode perf group on the measuring thread. macOS measures the process.
If the requested counters are unavailable, the run fails. The native C
controls retain their ordinary timings and have no per-loop counters.
Process totals and peak RSS include startup and warmup. Use a separate run
without counters for wall-clock comparisons.

Each runtime executes the **same separately compiled kernel object**, without LTO. The scalar native function is noinline, and each result is checked against both the implementation's reference loop and an independent Python affine-exponentiation oracle. Recurrence cases include the scalar arithmetic dependency chain; identity cases return their input and expose call/loop costs without that arithmetic. One operation is one call, including the callee and loop. Controls are not subtracted. Five fresh processes per case, ten retained samples per process, ten warmups, and seeded case order with adjacent matched pairs and alternating first side match the comparison harness.

- `native/direct`: ordinary C caller to the linked native leaf; the practical call floor for this workload.
- `native/indirect`: runtime-loaded function pointer, separating indirection from SVM costs.
- `svm/generated-leaf` and `svm/manual-leaf`: binding ABI 2 default generated leaves and handwritten Native Image no-transition imports, respectively.
- `svm/inline-pointer` and `svm/identity-inline-pointer`: the custom [typed leaf-pointer example](../../examples/leaf-pointer/README.md), resolved at runtime through Myna-generated bindings.
- `native/identity-*-unrolled4`: explicit four-call loop unrolling, to distinguish call overhead from differences in compiler loop policy.
- `svm/generated-normal`: retained transition reference.
- `svm/dyncall-k0` and `svm/dyncall-k0-leaf` use a runtime scalar plan for the same kernel as `svm/manual-normal` and `svm/manual-leaf`, respectively. Compare within each transition policy.
- `svm/dyncall-k8` and `svm/manual-spill` call the same nine-argument function with a normal transition. The dependent value travels on the stack. K counts reserved words, including padding. Scalar dynamic rows use the contiguous word path with reused argument arrays and no scratch copy. Plan decoding and address lookup occur before timing.
- `svm/words-k0`, `svm/words-k0-leaf` and `svm/words-k8` use the same runtime plans and addresses as the corresponding `dyncall-` cases. They call [`Plan.callWords`](../../tests/dyncall/README.md) with fixed-arity Java arguments. The nine-word case passes eight zeros followed by the dependent value, as in `manual-spill`. Compare each with its matching transition and arity.
- `svm/dyncall-errno` and `svm/words-errno` restore and capture `errno` on every scalar call via `Plan.callCaptured` and `Plan.callWordsCaptured`. Both use normal transitions. The `-leaf` variants use explicit bounded leaves. Append `-control` to each case for the ordinary call to the identical C function, with the same transition and argument convention.
- `svm/dyncall-struct16` and `svm/manual-struct16` pass and return the same pair of 64-bit words through the same function pointer with a normal transition. Both adapters write into caller-owned native storage. The input and checksum depend on both returned words.
- `svm/words-struct16` uses the same plan, target, result storage and checksum as `dyncall-struct16`, passing the two words directly to `RecordPlan.callPair`.
- `batch-N`: one crossing into a fixed native batch of N scalar calls. The native caller invokes exactly the same batch function as SVM. Every scalar call remains; this is not an algebraically fused recurrence.
- `svm/java-batch-N`: a fixed Java batch annotated with Graal's internal `@Uninterruptible`. It receives a pre-resolved generated pointer and only calls short native leaves on primitive carriers, has no allocation or callbacks, and contains at most 256 iterations. The outer measurement loop remains interruptible. This is an opt-in compiler experiment, not a change to generated bindings or their dependencies.

The errno target advances the scalar recurrence and increments the incoming error modulo
2³¹. Each captured sample seeds a caller-owned, aligned native `int` before reading the
counters and checks the final error after both counters stop. This exercises propagation
across the whole chain while keeping allocation, plan preparation and validation outside
the timed loop. Each control also pays for the target's thread-local access. The pairs
alternate process order and report separate timings without a parity gate.

The pinned Graal compiler rejects `@AlwaysInline` on a no-transition native method because its implicit uninterruptible annotation disallows inlining into interruptible callers. Explicit `@Uninterruptible(mayBeInlined=true)` on that native declaration is also rejected. Those checks must remain enabled. Bounded uninterruptible callers allow investigation of safe stub inlining without modifying the compiler or disabling checks.

The binding compiler uses the Graal SDK and builder jars only for javac. Keep them out of the application and off the image-build classpath. Graal resolves its own hosted annotations. Any downstream use must pin and test the Graal version and enforce the **whole batch's** bounded latency, including all native callees. An ordinary nonblocking API name alone is not enough to establish that contract.

The default is 16,777,216 calls per sample to reduce timer and CPU-ramp effects. The build also runs allocation/GC stress and requires observed collections; the calling loop remains active until the collector thread finishes. No safety checks are disabled.
