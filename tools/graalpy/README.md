# Linked GraalPy C API crossings

This opt-in experiment builds a GraalPy host with one linked C entry point
per builtin. It uses the GraalVM version from
[tools/graalvm.json](../graalvm.json). The 25.7.0-elide.19 reference build
has 548 builtin IDs. Another 29 direct upcall targets in its metadata
are outside the registry and stay with GraalPy.

At build time, [RegistryProbe](RegistryProbe.java) resolves each ID through
GraalPy's own method-handle lookup. [The generator](generate.py) compares
the declaring class, method name and JVM descriptor against the language
JAR's direct-upcall metadata. It emits a Myna module of typed
`isolate=attach` exports and C code that maps each ID to its linked
function address. The probe is absent from the runtime class path.

The upcall substitution changes only the builtin pointer lookup.
For downcalls, [DowncallProbe](DowncallProbe.java) reads the compiled
primitive invokers with the JDK class file API. It checks the handle
count, arguments, return carrier and each library lookup index and name.
The generator supplies a Native Image substitution for each validated
method. In the pinned build this covers 84 extension and C API invokers
and 228 POSIX and compression functions using 72 distinct
`@InvokeCFunctionPointer` interfaces. All calls use normal transitions.
The library substitutions reuse the original per-context lookup cache.
Handwritten loader operations and other FFM uses outside the generated
invokers are unchanged.
GraalPy keeps its context-local reverse map, Java implementations, GIL,
conversions, reference counts and exception handling. Pointers are resolved at
runtime. The JVM uses the original FFM implementation. This depends on
GraalPy internals and needs revalidation after each update.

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

[The native library check](native_libraries.py) runs in its own process with
`-Dpolyglot.python.CompressionModulesBackend=native` and
`-Dpolyglot.python.PosixModuleBackend=native`. It round-trips zlib, bzip2,
LZMA and a temporary file. Both .16 images need the native compression
setting for bzip2. With the default Java backend the embedded host throws
in `NativeBz2Support.createStream` before it reaches a native invoker.

### Virtual threads and native affinity

When the context supplies a native thread factory, the 84 extension invokers route
virtual callers through GraalPy's `PythonContext.callOnNativeThread`. The twin re-enters
the primitive bridge on its platform thread. This keeps Python thread state, native TLS,
GIL transfer and cancellation under GraalPy's control. Platform callers and contexts
without affinity keep the direct transition. The 228 library invokers keep their own
lookup and dispatch contracts.

The verification host compiles the checksum-pinned GraalPy test fixtures alongside the
adapter. On Linux the Native Image runs the upstream `ElideNativeAffinity` platform,
virtual, cancel and callback modes in separate processes with the linked table active.
These check native thread identity during reentrant callbacks, worker lifetime and
cancellation. The fixture uses Linux `gettid`. The test host stays outside Myna artifacts.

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
use `-Ob`. These measurements are for development. A manual run of the
GraalPy C API upcalls workflow also builds the matching FFM control and
publishes the 12 paired samples as `graalpy-capi-startup`. Both Linux
images in that run retain ELF symbols and relocations (`--bolt`).

## Run upstream tests

Use a trusted checkout of the GraalPy source used for the distribution.
The pinned release uses revision `493914c4c47b6f363ee61e043ef56a9396b06bc6`.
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

[Issue #266](https://github.com/elide-dev/myna/issues/266) requires at least
10% of Pydantic macro cycles in the call mechanism before replacing
downcalls. Startup timing and JVM call counts cannot establish this.
The [Linux measurement](profiling.md) cleared the threshold in three
Pydantic runs. This is a gate on combined crossing costs. It does not
predict the savings from replacing downcalls individually.

On Linux with access to user-mode cycle counters, use the same trusted
GraalPy source checkout as above and a matching GraalPy site-packages
directory containing NumPy and Pydantic 2.12.5 with their dependencies.
Use a new output directory for each run. The first command builds a
separate optimized FFM engine with symbol names retained. The second runs
the macro and each NumPy microbenchmark in a fresh process. Add
`--case c-pydantic-validate` to run just the macro.

```sh
mise exec -- python3 tools/graalpy/verify.py --reference --profile
mise exec -- python3 tools/graalpy/profile_calls.py "$GRAALPY_SRC" "$SITE_PACKAGES" build/graalpy/profile-1
```

The [driver](profile_calls.py) keeps the exact executable, build and host
metadata, source hashes and each raw `perf.data` recording. It uses
`perf record` with FIFO acknowledgements to enable sampling only around
the [guest workload](profile_workload.py) after setup and warmup.
The JVM runs the same script with `-Dpython.CAPITiming=1000`. Subtract
the count just after warmup from the full count in each `self.json`.
Both cumulative reports come from the same JVM before context teardown.
Consult the retained logs for the call mix.

Inspect the stacks in `perf report -i <case>/perf.data` and match the
sampled instructions against the executable. In `self.json` sum only
the periods for samples in transition code, trampolines or upcall and
downcall stubs, then divide by the total period including unknowns.
The file groups by symbol and binary and counts each sampled instruction
once. For symbols containing both bridge and application instructions,
inspect individual IPs in the original recording. Keep conversion,
reference management and Python execution separate. Repeat the profiles
before making the decision and keep the current backend if uncertainty
spans the threshold.
