# Dynamic call ABI probes

Run `mise exec -- python3 tests/dyncall/probe.py` on a supported host. The
[workflow](../../.github/workflows/dyncall.yml) also exercises MSVC and musl.
Artifacts in `build/dyncall` include the generated C callees, Java interfaces,
runtime frames and executable. Pass `--count 0` for just the fixed cases.

Each callee checks every argument and returns the negative one-based position
of the first mismatch. A typed C call supplies the reference. The Java side
selects a maximal prototype by register mask, stack capacity, return class and
transition policy. Only zero-stack cases also exercise native leaves. The corpus
uses `i` for int32, `l` for int64, `f` for float and `d` for double. A colon
starts the promoted variadic tail. The random seed is 264.

This test covers scalar argument placement and integer and double returns.
On Windows a separate assembly probe compares XMM0 with RCX before and after
a fixed-double adapter. It cannot certify aggregate classification, long double
or callbacks. In particular, a successful call to a variadic C
function with a named double can establish that the callee sees the correct
value without proving both physical copies were present.
