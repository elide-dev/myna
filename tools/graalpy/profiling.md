# Reproducing the GraalPy downcall gate on Linux x86-64

Use the pinned SDK, an ordinary account that can record user-mode cycles
with `perf`, and a matching GraalPy source checkout in `GRAALPY_SRC`.
The [reference host](README.md#downcall-decision) needs Maven, Python
3.11 or newer, `patchelf`, and the native build tools. These instructions
build the two native extensions for the embedded GraalPy ABI. They assume
the Myna repository root as the working directory. Keep the build directory
on an executable filesystem.

## Build the FFM control and a matching Python launcher

The benchmark runs in the embedded host. The launcher below gives PyO3 and
Meson the same headers, extension suffix and Python ABI as the host.

```sh
mise exec -- python3 tools/graalpy/verify.py --reference --profile
export HOST="$PWD/build/graalpy"
export SDK="$PWD/.dev/toolchains/graalvm"
export WORK="$(mktemp -d)"
export SITE_PACKAGES="$WORK/packages"
mkdir "$SITE_PACKAGES"
version=$(python3 -c 'import json; print(json.load(open("tools/graalvm.json"))["version"])')
sed 's/python-community/python-launcher/; s|<type>pom</type>||' tools/graalpy/pom.xml > "$WORK/pom.xml"
mise exec -- mvn -B -ntp -f "$WORK/pom.xml" -Dgraal="$version" dependency:build-classpath -Dmdep.outputFile=launcher
cat > "$WORK/graalpy" <<'SH'
#!/bin/sh
exec "$SDK/bin/java" -Xmx2g --enable-native-access=ALL-UNNAMED \
  -cp "$(cat "$HOST/classpath"):$(cat "$WORK/launcher")" \
  com.oracle.graal.python.shell.GraalPythonMain --python.Executable="$WORK/graalpy" "$@"
SH
chmod +x "$WORK/graalpy"
"$WORK/graalpy" -c 'import sysconfig; print(sysconfig.get_config_var("EXT_SUFFIX"))'
```

## Prepare Pydantic and NumPy

Use the PyPI source archives for `pydantic_core-2.41.5` and `numpy-2.4.4`
in `$WORK`. Verify them and use the pinned Rust beta with the supplied
Cargo lockfile. On Linux the Rust extension can still have a thread-local
destructor after the JVM releases the library at context close. Linking
with `-z nodelete` keeps that code mapped for the process lifetime. The
same extension serves the native host and the JVM count check.

```sh
(
  cd "$WORK"
  sha256sum -c <<'HASHES'
08daa51ea16ad373ffd5e7606252cc32f07bc72b28284b6bc9c6df804816476e  pydantic_core-2.41.5.tar.gz
2d390634c5182175533585cc89f3608a4682ccb173cc9bb940b2881c8d6f8fa0  numpy-2.4.4.tar.gz
HASHES
  tar -xzf pydantic_core-2.41.5.tar.gz
  tar -xzf numpy-2.4.4.tar.gz
)
python3 -m pip install --no-deps --target "$SITE_PACKAGES" pydantic==2.12.5 \
  annotated-types==0.7.0 typing-extensions==4.15.0 typing-inspection==0.4.2
export PYO3_PYTHON="$WORK/graalpy"
CARGO_PROFILE_RELEASE_STRIP=false mise exec -- cargo rustc --release --locked \
  --manifest-path "$WORK/pydantic_core-2.41.5/Cargo.toml" --features pyo3/extension-module \
  --lib -- -C link-arg=-Wl,-z,nodelete
cp -R "$WORK/pydantic_core-2.41.5/python/pydantic_core" "$SITE_PACKAGES/"
suffix=$("$WORK/graalpy" -c 'import sysconfig; print(sysconfig.get_config_var("EXT_SUFFIX"))')
cp "$WORK/pydantic_core-2.41.5/target/release/lib_pydantic_core.so" \
  "$SITE_PACKAGES/pydantic_core/_pydantic_core$suffix"
```

Apply the pinned GraalPy C API rewrite **before** the distribution's
NumPy patch, as GraalPy's pip integration does. Build with Ninja, a C
and C++ compiler, and NumPy's bundled BLAS and LAPACK fallbacks.

```sh
python3 -m pip install --target "$WORK/support" Cython==3.2.5 packaging==25.0
lib="$GRAALPY_SRC/graalpython/lib-graalpython"
python3 "$lib/modules/autopatch_capi.py" "$WORK/numpy-2.4.4"
patch -d "$WORK/numpy-2.4.4" -p1 < "$lib/patches/numpy-2.4.4.patch"
printf "[binaries]\\npython = '%s/graalpy'\\n" "$WORK" > "$WORK/python.ini"
(
  export PATH="$WORK/support/bin:$PATH" PYTHONPATH="$WORK/support"
  cd "$WORK/numpy-2.4.4"
  meson=vendored-meson/meson/meson.py
  python3 "$meson" setup --native-file "$WORK/python.ini" --prefix="$WORK" \
    --buildtype=release -Dblas=none -Dlapack=none -Dpython.platlibdir=packages \
    -Dpython.purelibdir=packages "$WORK/numpy-build"
  ninja -C "$WORK/numpy-build"
  python3 "$meson" install --no-rebuild -C "$WORK/numpy-build"
)
```

## Capture the evidence

Each repetition below profiles six unchanged Pydantic workloads of
200,000 validations each, following four warmups. The final invocation
also profiles each NumPy case. Run on a quiet host and keep the output
directory and matching extensions together.

```sh
for sample in 1 2 3; do
  mise exec -- python3 tools/graalpy/profile_calls.py "$GRAALPY_SRC" "$SITE_PACKAGES" \
    "$WORK/macro-$sample" --case c-pydantic-validate --warmup 4 --rounds 6
done
mise exec -- python3 tools/graalpy/profile_calls.py "$GRAALPY_SRC" "$SITE_PACKAGES" \
  "$WORK/suite" --warmup 2 --rounds 4
```

For the pinned release, inspect the symbols starting with
`UpcallStubsHolder_direct_upcallLow_` in the retained executable. Each
sampled low stub enters Java, calls a separate high stub, then returns
to native code. Count only the low stub's own sampled periods. Include
unresolved samples in the denominator and check the disassembly with
`objdump -d --disassemble="$symbol" "$WORK/macro-1/reference-profile"`.
Cycle samples can land after the instruction that incurred the cost.
A sufficiently large share in this subset alone can establish the
combined 10% gate from [issue #266](https://github.com/elide-dev/myna/issues/266).
It cannot establish a downcall-only speedup.

## Local decision for 25.7.0-elide.16

On a Linux x86-64 Threadripper PRO 9965WX, the optimized FFM control
cleared the 10% gate in three fresh processes. Each ran four warmups and
six measured rounds of 200,000 Pydantic validations. The denominator
includes unresolved samples. The JVM checks used two cumulative snapshots
from the same process per trial.

| Trial | Samples | Low upcall stub share of cycle periods | Unresolved share | JVM C API calls |
|---|---:|---:|---:|---:|
| 1 | 11,534 | 42.23% | 12.84% | 32,400,000 |
| 2 | 11,772 | 40.43% | 13.63% | 32,400,000 |
| 3 | 12,198 | 42.97% | 12.25% | 32,400,000 |

Seven sampled low stubs contained a locked thread transition and a
separate call to the high stub. Samples concentrated on the locked
instruction or its successor. Sampling skid limits attribution to a
single instruction. No samples resolved to a standalone downcall stub.

All 57 NumPy workloads recorded positive JVM call count deltas. The
112,122 native samples ranged from 79 to 12,897 per case. Eight workers
ran on disjoint core sets, so these profiles provide workload coverage
only. Neither experiment measures an end-to-end speedup.
