# Dynamic call ABI probes

Run `mise exec -- python3 tests/dyncall/probe.py` on a supported host. The
[workflow](../../.github/workflows/dyncall.yml) also exercises MSVC and musl.
Artifacts in `build/dyncall` include the generated C callees, Java interfaces,
runtime frames and executable. Pass `--count 0` for just the fixed cases.

Each callee checks every argument and returns the negative one-based position
of the first mismatch. A typed C call supplies the reference. The
[Rust planner](../../crates/myna-dyncall/README.md) supplies the descriptor
and packs the input bits. The harness selects a maximal Native Image
prototype by register mask, stack capacity, result class and transition
policy. Zero-stack cases exercise both transitions and native leaves.

The corpus uses `b`, `h`, `i` and `l` for signed 8-, 16-, 32- and 64-bit
integers. Uppercase denotes unsigned. Floating types use `f` and `d`. A
colon starts the promoted variadic tail. The random seed is 264.

On Windows a raw positional prototype may omit required GP copies of
floating-point arguments. The test fixture uses a C adapter compiled for
each variadic signature with a duplicate mask. An assembly observer checks
XMM0 and RCX before and after a typed C call to a variadic function with a
named double. This verifies the compiler's register copies. A general
runtime adapter for these signatures remains open. The call probes cover
scalar arguments and integer and double returns.

## Generated scalar call sites

Use the CLI to generate a module for the host target. For example, the
[fixture](sites/sites.seam) requests all three stack capacities on Apple arm64.

```text
module dc kind=dyncall target=aarch64-apple-darwin java_package=fixture java_class=DynCall abi=1 truffle_cells=true
stack_words 0 8 32
end
```

Run `myna generate tests/dyncall/sites/sites.seam --out build/sites`. Use
`--target` for a different triple. Keep the generated Native Image properties
with the classes. The target, stack capacities, Truffle setting and format
version contribute to the module fingerprint. An increasing subset of
`0 8 32` limits the emitted interfaces. K is the smallest supported capacity
for the plan, even if the module omits that capacity.

Encode an immutable scalar plan with Rust's `Plan::encode()`. Decode it
once at runtime. Supply the native address at the point of use.

```java
var plan = DynCall.Plan.decode(bytes);
long[] scratch = new long[plan.scratchWords()];
long bits = plan.call(address, rawArguments, scratch);
```

Each input word holds one argument in declaration order. Use raw IEEE bits
for floats and doubles, the low bits for narrow integers, and native
addresses for pointers. Signed results are sign extended. Void returns zero.
The caller must keep the function, library and pointed-to memory alive,
supply the correct signature and use separate scratch storage per active
call. Plans with contiguous 64-bit integer or pointer arguments pass the
input words directly and report zero scratch words. Always allocate
according to the decoded plan and treat scratch contents as unspecified.
Descriptor validation cannot check the signature of an address.

Normal transitions permit blocking and re-entry. Use `Plan.boundedLeaf(bytes)`
only for K=0 callees guaranteed to be short, bounded and nonblocking, with
no re-entry or safepoints. Truffle callers can adopt a
`new DynCall.DynCallNode(plan)` child and call
`execute(address, rawArguments, scratch)`. The plan is constant for the
node. The address can change on every call.

On the JVM, each plan uses a cached FFM method handle. Very large Apple
signatures may exceed the JVM method-handle limit. Native Image uses
precompiled function-pointer calls. It rejects Windows variadic plans
requiring floating-point register duplication. The executable format
currently supports scalars and pointers only.

After `mise run build`, run `mise run test:dyncall` on Linux x86-64 or
arm64, or on Apple arm64. The integration fixture checks Rust descriptors
and frames, JVM FFM, Native Image and compiled Truffle. A packed call
re-enters Java on the same thread through a linked Native Image entry
point or a JVM FFM callback. It reuses the plan with fresh scratch and
checks that the outer frame survives. This case and the variadic fixtures,
including the empty tail after a named double, run with normal transitions
only. See the [call floor](../../benchmarks/floor/README.md) for matched timings.

On a Windows x64 developer command prompt, set `GRAALVM_HOME` to the
pinned SDK and run `python tests/dyncall/windows.py`. The test reads the
same [named-double descriptors](../../crates/myna-dyncall/tests/named-double.tsv)
as Rust and the Unix integration fixture. It invokes both prototypes on the
JVM and requires explicit rejection of the variadic FP plan in Native Image.

## Native callbacks

Use a fixed typed export for a fixed target. If C returns a user pointer
to the callback, a shared typed entry can use that pointer to select its
receiver. For APIs that need a distinct address per receiver, create one
`CallbackContext` per guest context and supply a positive quota.

The following example uses the [typed callback seam](sites/callbacks.seam)
alongside [the dynamic module](sites/sites.seam). The generated
`HandlersForeignFeature` registers signatures and reachable direct adapters.
Compile both sets of bindings and enable the feature with
`--features=fixture.HandlersForeignFeature`. To use only linked entries, pass
`-H:+UnlockExperimentalVMOptions -H:ForeignUpcallSlots=N -H:-UnlockExperimentalVMOptions`
with a positive integer in place of N. Size this process-wide Graal pool for
all simultaneous FFM upcalls. Omitting the option or setting it to zero
allows ordinary FFM runtime allocation. The fixture uses two to exercise
exhaustion. Myna sets no deployment default.

```java
try (var owner = new DynCall.CallbackContext(1)) {
  var handler = owner.register(arena ->
      HandlersFFM.NestedUpcalls.createDirect((data, value) -> value + bias, -1L, arena));
  long[] args = {handler.address(), count};
  return loop.call(address, args, new long[loop.scratchWords()]);
}
```

Here the native loop finishes all callbacks before returning. Always call
it through a normal transition. A factory creates exactly one stub in the
supplied shared arena. For asynchronous APIs, keep the registration alive,
deregister the address and wait for all in-flight native calls before closing
the registration or its context. Context close releases every live registration.
After release a slot may immediately belong to another receiver. No check on
a bare C pointer can distinguish its former owner. A foreign thread entering
Java still needs any guest-specific context entry required by the language.

For a cold signature, decode the **callback's** fixed MDC1 descriptor and
call `plan.callback(owner, words -> words[1] + bias, -1L)` for the same
`int64_t(void *, int64_t)` example. The generic adapter creates a fresh
argument array for each invocation and uses the same raw bits as `Plan.call`.
Borrowed pointers stay valid only for the native owner's lifetime. The
sentinel is a raw result word returned on guest failure. Void ignores it.
Leaf and variadic plans and unsigned 8- or 16-bit arguments are unsupported.
FFM method handle arity limits apply. In a closed-world image a missing
ABI registration can raise `MissingForeignRegistrationError`. Register
supported shapes ahead of time. The fixture deliberately leaves one out.

The [conformance fixture](sites/Conformance.java) keeps a `qsort` comparator
and a three-word struct producer live at the same time. The producer uses
a separately registered FFM descriptor. MDC1 remains scalar and pointer only.

Translate `DynCall.CallbackLimitException` to a guest resource error for
either a context quota or linked pool exhaustion. Neither path falls back
to a runtime trampoline. Unrelated allocation errors propagate. Release
registrations explicitly when native code has finished using them.

Run `mise exec -- python3 benchmarks/upcalls/dyncall/run.py` after building
the CLI to rebuild and measure both paths in the two-slot image. Five fresh
processes per path each run three warmups and twelve checked batches of
16,384 callbacks on the calling thread. The timer includes one dynamic
downcall per batch and excludes registration and teardown. Raw timings,
hashes and host details go to `build/dyncall-sites/dispatch.json`.
