# Static GraalPy C API upcalls

This opt-in experiment builds a GraalPy host with one linked C entry point
per builtin. It uses the GraalVM version from
[tools/graalvm.json](../graalvm.json). The pinned 25.7.0-elide.7 build
has 547 builtin IDs. Another 29 direct upcall targets in its metadata
are outside the registry and stay with GraalPy.

At build time, [RegistryProbe](RegistryProbe.java) resolves each ID through
GraalPy's own method-handle lookup. [The generator](generate.py) compares
the declaring class, method name and JVM descriptor against the language
JAR's direct-upcall metadata. It emits a Myna module of typed
`isolate=attach` exports and C code that maps each ID to its linked
function address. The probe is absent from the runtime class path.

The Myna substitution changes only the builtin pointer lookup.
GraalPy keeps its context-local reverse map, Java implementations, GIL,
conversions, reference counts and downcalls. Pointers are resolved at
runtime. The JVM uses the original FFM implementation. This depends on
GraalPy internals and needs revalidation after each update.

In 25.7.0-elide.7, GraalPy's `fcntl` implementation calls `Number.intValue()`.
Native Image analysis follows that call to `BigInteger` and `BigDecimal`,
which Truffle cannot compile at runtime. Both probe images use
[FcntlBoundary.java](FcntlBoundary.java) to mark those two `intValue()`
methods as Truffle boundaries. Their original implementations run as
ahead-of-time compiled code. The annotations apply throughout each probe
image. They are specific to this release and stay out of Myna artifacts.

## Build and compare

Use Maven, Python 3.11 or newer and Myna's pinned tools on Linux x86-64,
Linux arm64 or Apple arm64. Run these commands from the repository root.
The image builds use a 16 GiB heap limit and share `build/graalpy`.

```sh
mise run build
python3 -m unittest discover -s tools/graalpy
mise exec -- python3 tools/graalpy/verify.py
mise exec -- python3 tools/graalpy/verify.py --reference
mise exec -- python3 tools/graalpy/measure.py --pairs 12
```

The first verification builds the linked engine. The reference build
omits the Myna substitution, C objects and generated exports. Each runs the
same smoke checks on the JVM and in a Native Image. Use `--jvm-only` to
skip the image build. Set `MYNA_BIN` to select an existing CLI.

After C API startup, the smoke test checks both directions of the active
context's mapping for every builtin, resolves each ID twice, and checks
the linked symbol in the Native Image adapter. GraalPy shares the
registry objects. Each context must populate its own lookup tables even
when two lookups return the same object and address.
It also calls `fcntl` with ordinary and large integer arguments on a
temporary file descriptor for the null device.

Linux verification also runs `--isolated-contexts` on both runtimes with
`python.IsolateNativeModules=true`. The host closes the first context and
unbinds before it creates the second one. Both must have distinct C API
contexts and complete mappings. The pinned release cannot relocate
Mach-O native extensions, so macOS runs the single-context checks.

For startup timing each sample starts a fresh process, initializes Python,
enters its context and acquires the GIL. The timer surrounds
`CApiContext.ensureCapiWasLoaded`. The host verifies the state change from
`UNINITIALIZED` to `INITIALIZED`, then imports and exercises `_testcapi`
outside the timed interval. This includes loading the native library and
initializing types. It cannot isolate the cost of registering stubs.
The driver alternates which engine runs first and retains raw samples,
CPU information and hashes in `build/graalpy/startup.json`. Both images
use `-Ob`. These measurements are for development.

## Run upstream tests

Use a trusted checkout of the GraalPy source used for the distribution.
The pinned release uses revision `b8575bb7c43d1d328f62071042c06d5aa03891cc`.
Set `GRAALPY_SRC` to the root of that checkout. The host enables full
access for native extension tests. Each extension test invocation owns one process and
one bound isolate. Join every native worker and finish all calls before
context close. The host unbinds after successful close and cannot drain outstanding
callbacks. A script or close failure terminates the host without unbinding
or attempting a second context.

```sh
mise exec -- build/graalpy/engine tools/graalpy/upstream.py "$GRAALPY_SRC" cpyext bool float tuple list dict long thread
for workload in c-upcall c-upcall-builtin-function c-upcall-slot; do
  mise exec -- build/graalpy/engine tools/graalpy/upstream.py "$GRAALPY_SRC" "$workload"
done
```

The wrapper compiles upstream C fixtures in a temporary directory with
`$CC`, since the embedded host has no standalone Python executable for
setuptools. It leaves the test bodies unchanged. Each micro workload
gets its own process because the extension module names collide.
Use `build/graalpy/reference` to repeat a test on the FFM control.

## Linux profiling builds

Use `mise exec -- python3 tools/graalpy/verify.py --bolt` for a separate
`build/graalpy/engine-bolt` binary. Add `--reference` for `reference-bolt`.
These builds keep file and local symbols and linker relocations with
`-H:-StripDebugInfo -H:-DeleteLocalSymbols -H:NativeLinkerOption=-Wl,--emit-relocs`.
Keep the executable used for recording with its profile. CI checks for
ELF file symbols, linked builtin functions and text relocations. It
does not run a BOLT optimization or measure throughput.

## Downcall decision

Keep the current downcalls until Linux profiles of a native GraalPy
engine are available. Use `perf record` with call stacks on
`macro/c-pydantic-validate.py` and the `micro/numpy` workloads, retaining
matching symbols. Count samples in downcall and upcall stubs, transitions
and trampolines only once. Keep conversion, reference management and
Python execution separate. Cross-check call counts on the JVM with
`-Dpython.CAPITiming=1000`. [Issue #266](https://github.com/elide-dev/myna/issues/266)
requires at least 10% of macro cycles in the call mechanism before
replacing downcalls. Startup timings cannot answer that question.
