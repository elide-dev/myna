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
