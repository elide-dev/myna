# Dynamic call ABI probes

Run `mise exec -- python3 tests/dyncall/probe.py` on a supported host. The
[workflow](../../.github/workflows/dyncall.yml) also exercises MSVC and musl.
Artifacts in `build/dyncall` include the generated C callees, Java interfaces,
runtime frames and executable. Pass `--count 0` for just the fixed cases.

Run `mise run test:dyncall-hardened` on macOS or glibc Linux for the full
probe plus ASan and UBSan. The probe also runs deterministic descriptor
mutations inside the image. It compares scalar and record acceptance,
canonical re-encoding and leaf eligibility. Only the original typed corpus
reaches native code. The sanitizer job checks its expected-failure canaries
then replays that corpus through the instrumented record helpers, typed
reference callers and exact-size result buffers. Windows and musl run the
ABI and descriptor tests without this sanitizer replay.

Each scalar callee checks every argument and returns the negative one-based position
of the first mismatch. A typed C call supplies the reference. The
[Rust planner](../../crates/myna-dyncall/README.md) supplies the descriptor
and packs the input bits. The generated Java encoder must reproduce every
Rust descriptor byte for byte on the JVM and in Native Image. The image
decodes each Java descriptor and also invokes a four-argument C function
through a module with only the eight-word stack capacity. On POSIX this
second module also captures errno without a C companion, in the same
image as the full module. The harness
selects a maximal Native Image
prototype by register mask, stack capacity, result class and transition
policy. Zero-stack cases exercise both transitions and native leaves.
Each original signature also runs through `Plan.callCaptured` with a distinct
error code and the same reference result.

The corpus uses `b`, `h`, `i` and `l` for signed 8-, 16-, 32- and 64-bit
integers. Uppercase denotes unsigned. Floating types use `f` and `d`. A
colon starts the promoted variadic tail. The random seed is 264.

On Windows a raw positional prototype may omit required GP copies of
floating-point arguments. The test fixture uses a C adapter compiled for
each variadic signature with a duplicate mask. An assembly observer checks
XMM0 and RCX before and after a typed C call to a variadic function with a
named double. This verifies the compiler's register copies. The generated Windows
helper uses one C variadic prototype per positional mask and return class.

The [aggregate corpus](records.py) checks the generated helpers against
compiled C callees for mixed records, packed fields, homogeneous floating-point
aggregates, indirect arguments and results, and long doubles. Both fixed
and variadic signatures include records. A second translation unit generates
a direct, fully typed C call for each signature. The harness compares that
reference and the generated helper against expected result bytes, excluding
x87 padding. It also checks a guard after the result and the error code
that the callee sets according to the argument checks.

## Generated scalar call sites

Use the CLI to generate a module for the host target. For example, the
[fixture](sites/sites.seam) requests all three stack capacities on Apple arm64.

```text
module dc kind=dyncall target=aarch64-apple-darwin java_package=fixture java_class=DynCall abi=1 truffle_cells=true truffle_coercion=strict capture=errno
stack_words 0 8 32
helpers struct16 long_double
end
```

Run `myna generate tests/dyncall/sites/sites.seam --out build/sites`. Use
`--target` for a different triple. Keep the generated Native Image properties
with the classes. The target, stack capacities, helper set, capture mode,
slot count, Truffle setting and format version contribute to the module fingerprint. An increasing subset of
`0 8 32` limits the emitted interfaces. A Java descriptor uses the
smallest declared capacity K that fits its arguments. For example, a
module declaring only `8` uses K=8 even for register-only signatures.
Encoding throws `IllegalArgumentException` if no capacity fits. The decoder
checks K against the same rule. Rust's `Plan::encode()` always chooses from
all three capacities. Include its selected K when consuming Rust descriptors.

### Building a signature in Java

The generated `Scalar` enum and `Plan` factories work on both HotSpot and
Native Image without a Rust dependency. Encode and decode once per
signature, then supply the native address at the point of use.

```java
import fixture.DynCall.Plan;
import static fixture.DynCall.Scalar.*;

// int64_t f(void *p, int32_t n)
byte[] bytes = Plan.encode(I64, POINTER, I32);
var plan = Plan.decode(bytes);
long[] scratch = new long[plan.scratchWords()];
long bits = plan.call(address, rawArguments, scratch);

// void log(const char *format, ...) with a double and int in the tail
var log = Plan.decode(Plan.encodeVariadic(VOID, 1, POINTER, F64, I32));
```

The result type comes first. `VOID` is valid only there. For variadic
calls pass the number of named parameters (1 through 254), then all
argument types in declaration order. Keep the named count for an empty
tail. Apply C default promotions before encoding. The encoder rejects
narrow integers and `F32` in the tail, and rejects more than 255
arguments. Encoding an MDC1 plan never selects a leaf transition.

Each input word holds one argument in declaration order. Use raw IEEE bits
for floats and doubles, the low bits for narrow integers, and native
addresses for pointers. Signed results are sign extended. Void returns zero.
The caller must keep the function, library and pointed-to memory alive,
supply the correct signature and use separate scratch storage per active
call. Plans with contiguous 64-bit integer or pointer arguments pass the
input words directly and report zero scratch words. Always allocate
according to the decoded plan and treat scratch contents as unspecified.
For fixed word-only inputs and a word or pointer result, K=0 and K=8 plans
select a call site with exactly the declared argument count. This avoids filling
unused registers and stack slots. Only K=0 supports bounded leaves.
Descriptor validation cannot check the signature of an address.

When the Java caller knows the arity, use the fixed-arity overloads to avoid
the argument array and scratch checks in Native Image. For example, a plan
for one 64-bit integer argument and a 64-bit integer result supports
`long result = plan.callWords(address, value);`. The address can change
on every call. Keep the same native lifetimes as for `call`.

The generator emits overloads for the selected K=0 and K=8 capacities.
They accept only nonvariadic plans whose arguments and result are 64-bit
integers or pointers. A zero function address, incompatible plan or wrong
arity throws `IllegalArgumentException` before native entry. The decoded
plan determines the transition. Use `call` for other signatures.
For K=0, put the pinned GraalVM's `lib/svm/svm-shared.jar` on the
compile-only classpath for the leaf annotations. The repository's
`scripts/compile-native-bindings.py` includes it.

Normal transitions permit blocking and re-entry. Use `Plan.boundedLeaf(bytes)`
only for K=0 callees guaranteed to be short, bounded and nonblocking, with
no re-entry or safepoints. Truffle callers can adopt a
`new DynCall.DynCallNode(plan)` child and call
`execute(address, rawArguments, scratch)`. The plan is constant for the
node. The address can change on every call.

Add `truffle_coercion=strict` (or `wrap` for integer truncation) and include
`myna-truffle.jar` to use `executeGuest(address, arguments, raw, scratch)`.
The node adopts an integer, floating-point or pointer coercion for each
argument. Pass an existing guest argument array, a `long[plan.arity()]`
and separate `long[plan.scratchWords()]` per active invocation. A nested
callback must supply its own arrays. The result follows the raw-word
convention of `Plan.call`. A pointer argument must be a non-null interop
pointer to live native storage. Callers retain its owner for the full call.
A scalar plan lacks the lifetime and length contracts needed to borrow a
guest buffer safely. The fixture checks compiled guest coercions under
both transition policies with a thread-allocation counter and a canary.

On the JVM, each plan uses a cached FFM method handle. Very large Apple
signatures may exceed the JVM method-handle limit. Native Image uses
precompiled function-pointer calls. On Windows, include `helpers struct16`
and link the generated C object to support variadic floating-point arguments.
Modules without the helper reject those plans on Native Image.

### Scalar error capture

Set `capture=errno` on the module to enable these methods on the same
decoded plan. For a fixed one-word function with a word result, use

```java
try (var arena = Arena.ofConfined()) {
    var cell = arena.allocateFrom(ValueLayout.JAVA_INT, initialErrno);
    long result = plan.callWordsCaptured(address, cell.address(), true, input);
    int saved = cell.get(ValueLayout.JAVA_INT, 0);
}
```

The array form is `plan.callCaptured(address, cell.address(), restore, raw, scratch)`.
Both methods write exactly four bytes. Use `true` to seed the callee's error
state from the same cell, or `false` to capture only. Supply an aligned,
writable native int and keep it live for the whole call. Use separate cells for
simultaneous calls. A null or unaligned cell, wrong arity or invalid frame
fails before native entry. Plain `call` and `callWords` skip capture, even on
the same plan.

On Linux and macOS no C helper is required for scalar capture. Compile
with [the binding compiler](../../scripts/compile-native-bindings.py) and
retain the generated Native Image properties. With the pinned GraalVM,
the compiler adds the builder jar and compiler node types at compile time.
The image uses SVM's NFI transition intrinsics. The errno location is
resolved at runtime and cached in one word per native carrier thread.
Virtual threads use their current carrier's slot. The error value belongs
to the caller's cell. Restoration, call and copy-out run without a safepoint
inside one normal transition or an explicit bounded leaf.
On Windows link the generated helper for `errno`, `last_error` or `wsa`.
Use the same CRT as the target for `errno`.

HotSpot saves error state with FFM's `captureCallState`. A method-handle
filter restores the value just before the downcall. HotSpot offers no
atomic set-and-call primitive, so only Native Image guarantees that a VM
transition cannot intervene between restoration and the call.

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
JVM and Native Image and verifies both register copies for the generated adapter.
It also checks capture of Win32 and Winsock errors in the image.

## Aggregate calls and error capture

Use `helpers struct16` for register pairs, homogeneous aggregates, hidden
result pointers and Windows positional adapters. Add `long_double` for x87
and binary128 returns. Compile `DynCall-helpers.c` as C11 for the same target,
as a separate translation unit without LTO. Link the object into Native Image.
For JVM FFM load the shared library and supply its `SymbolLookup`. The helper
uses the target ABI's register and stack conventions with maximal prototypes.
These are ABI-specific indirect calls. A toolchain enforcing exact C function
types can reject them. Keep all protections enabled and use typed bindings
on such targets.

MDA1 encoding remains Rust-only. Use Rust's [MDA1 encoder](../../crates/myna-dyncall/README.md#mda-version-1)
for fixed prototypes and `aggregate::encode_with_fixed(abi, args, result,
Some(named_count))` for variadic ones. Apply C default promotions to scalar
tail arguments. For scalar signatures, including variadic tails,
`RecordPlan` accepts the same MDC1 descriptors as `Plan`.

```java
var plan = DynCall.RecordPlan.decode(bytes, lookup); // null lookup on SVM
long[] scratch = new long[plan.scratchWords()];
try (var arena = Arena.ofConfined()) {
  var result = arena.allocate(Math.max(1, plan.resultBytes()), 16);
  int error = plan.call(address, rawArguments, scratch, result.address());
  // Read the C result from result before leaving the arena.
}
```

For a contiguous pair of full-width general-purpose input words and a
16-byte integer-register result, a K=0 plan with capture set to `"none"`
can use `plan.callPair(address, first, second, result.address())` on SysV
AMD64 and ARM64. The caller owns the live, writable 16-byte result buffer.
The normal transition remains in place. Incompatible plans and zero addresses
are rejected before native entry. Rebuild the C helper and Java sources together.

Pack `inputWords()` words in declaration order as described by MDA1.
The caller supplies fresh private copies for indirect arguments and retains
all memory through the call. Never share mutable scratch, copies or output
between active calls. Use a `RecordCallNode` child from compiled Truffle.
Record calls always use normal transitions. The generated C code captures
the selected error immediately after the call, before returning to Java.
Set the module default with `capture=errno` or, on Windows,
`capture=last_error` or `capture=wsa`. With no capture the error is zero.
Override the default by passing a third string to `RecordPlan.decode`.
The scalar `Plan.call` API returns only the result word and never captures
errors.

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
To request a process-wide pool in generated Native Image properties, add
`slots count=16384` (or another positive count) after `stack_words` and
before `helpers`. Coordinate the setting across modules in a single image.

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
