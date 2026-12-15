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
