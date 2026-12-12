# Hardening compatibility

This page is for a project that links Myna-generated bindings into a Native Image executable and wants to switch on control-flow integrity or a related protection for that executable. It says which protections have been shown to work with Myna's generated code, how strongly, how to switch each on, how to check that a native library carries the marks a protection needs, and what Myna does not do.

Every result below was measured locally on one Linux amd64 machine on 2026-12-11 and 2026-12-12, with GraalVM CE 25.6.0-elide.6, elide-dev/toolchain 2026.12.1 (clang 23.1.6), and the opt-in nightly Rust described below. Nothing here has run in CI yet, and nothing has run on Linux aarch64 or macOS.

## Terms

- **Mode**: a named set of Native Image options, C compiler options, linker options and Rust options for one or more platforms. The modes are listed in [`tests/hardening/modes.py`](../tests/hardening/modes.py).
- **Call shape**: one way control crosses between Java and native code. The suite checks ten: a default native leaf import (`leaf`), a transitioning import (`transition`), an import that calls a Java callback (`callback`), a Java `@CEntryPoint` export called from native code through a function pointer (`export`), an ownership wrapper with an out slot and a destructor (`ownership`), a Truffle cell over a leaf and over a transitioning import, run from runtime-compiled code (`cell-leaf`, `cell-transition`), a native callback into a Truffle guest (`truffle-upcall`), and an AOT FFM downcall and FFM upcall stub (`ffm-downcall`, `ffm-upcall`).
- **Status**: what the suite does with a mode's outcome. `required` fails the suite; `advisory` is recorded and never fails it; `expected-failure` must fail in the recorded way, and an unexpected pass fails the suite so the row gets updated. A status states intent, not a result.
- **Claim level**: *compatible* means the image builds and every call shape returns its expected result. *Enforcing* means compatible, and a canary proved the protection traps with Myna's code in the path. A mode whose fixture objects lack the marks it requires earns no claim, since they were not built for it; under `-H:CFI=HW`, code that saves a return address without signing it caps the claim at compatible.
- **Canary**: a deliberate attack the fixture makes on itself. Each one jumps to a function `hijacked` that prints `HIJACKED` and exits 0. The *native-frame* canary overwrites a C function's own return address; the *Java-frame* canary, a native leaf called through a generated binding, overwrites the saved return address of its compiled Java caller; the *forward-edge* canary makes an indirect call into the middle of a function. Under `baseline` every canary must reach `hijacked`; a canary that does not is a broken test, not a pass. Under a protected mode it must die by signal without printing the marker.
- **Mark**: an ELF GNU property bit saying an object was built for a protection. On x86-64: IBT (indirect branch tracking, the forward edge of Intel CET, which needs an `endbr64` landing instruction at every indirect-call target) and SHSTK (shadow stack, the return edge). On AArch64: BTI (branch target identification, forward edge) and PAC (pointer authentication of return addresses, written `pac-ret`). A linker keeps a mark in its output only if every input object carries it, and the kernel switches the hardware feature on for a process only if the executable carries it.
- **kcfi**: clang's `-fsanitize=kcfi`. Each indirect call checks a type hash stored in the four bytes before its target.

## Summary

- `stack-fortify-relro` is enforcing: stack protector, `_FORTIFY_SOURCE=3`, full RELRO and immediate binding work with every call shape, and the overrun canaries abort.
- `-H:CFI=SW_NONATIVE` with `-fcf-protection=full` is compatible: everything runs, and everything built from Myna's generated code carries the CET marks. It does not yet protect the process, because the final executable carries no CET mark (see [`cfi-sw-nonative`](#cfi-sw-nonative)).
- `-H:CFI=SW` does not work for any image, with or without Myna ([elide-dev/graal#336](https://github.com/elide-dev/graal/issues/336)).
- `-H:CFI=HW` on Linux aarch64 is enforcing (CI, PR #250): every call shape runs, every return Myna's code saves is signed, and both return canaries, native and Java frame, die on pointer authentication. On macOS arm64 it is only compatible: returns are signed but not enforced for a plain arm64 process.
- kcfi breaks every native-to-Java call shape: a kcfi-hardened native library cannot call back into Java through Myna today.
- Use `myna verify-hardening` in your build to fail at the library that lacks a mark, instead of losing the mark silently in the final link.

## Support matrix

Each row is one mode on the platforms it applies to. *Status* and *Strongest claim it can earn* come from the mode table and state what the suite is meant to enforce. *Established so far* is a checked-in, human-maintained record of what local and CI runs have actually shown, with platform and date; the suite does not write it. Per-run results and evidence are not committed: they are CI artifacts (`hardening-<runner>` and `hardening-rust-nightly`) and, locally, files under `build/reports/hardening/<mode>/`. The table is generated from [`tests/hardening/modes.py`](../tests/hardening/modes.py) by [`scripts/hardening-matrix.py`](../scripts/hardening-matrix.py), and `scripts/check-hygiene.py` fails when it is stale.

<!-- matrix:begin -->
<!-- Generated by scripts/hardening-matrix.py from tests/hardening/modes.py; do not edit. -->

| Mode | Platform | Status | Strongest claim it can earn | Established so far | Issue |
| --- | --- | --- | --- | --- | --- |
| `baseline` | Linux amd64, Linux aarch64, macOS arm64 | required | compatible | Linux amd64, Linux aarch64 and macOS arm64, CI, PR #250 (2026-12-12): compatible; every shape runs and every canary and overrun control reaches `hijacked` or returns normally (the control). On macOS this needs the explicit flags: Darwin's default stack protector stopped the first run's control. |  |
| `cfi-hw` | Linux aarch64 | required | enforcing | Linux aarch64, CI, PR #250 (2026-12-12): enforcing. Every call shape runs, no function saves a return address without signing it, the fixture objects carry `pac-ret`, and both return canaries (native and Java frame) die with SIGILL on authentication. The opt-in nightly Rust archive, cross-compiled on amd64, has `pac-ret` on 67 of 67 members. |  |
| `cfi-hw-bti` | Linux aarch64 | advisory | enforcing | Linux aarch64, CI, PR #250 (2026-12-12): compatible. Every shape runs and both return canaries trap, but the forward-edge canary is not stopped: the executable carries no BTI property, because objects not built by Myna lack it, so the kernel does not guard its pages. |  |
| `cfi-sw-nonative` | Linux amd64 | required | compatible | Linux amd64, CI, PR #250 (2026-12-12) and local: compatible. The forward-edge canary is not stopped: the executable carries no CET property note. The opt-in nightly Rust callback links and runs. |  |
| `cfi-sw` | Linux amd64 | expected-failure | enforcing | Linux amd64, CI, PR #250 (2026-12-12) and local: fails as recorded; every image traps with SIGTRAP at startup. | [elide-dev/graal#336](https://github.com/elide-dev/graal/issues/336) |
| `cfi-sw-nonative` | Linux aarch64 | advisory | compatible | Linux aarch64, CI, PR #250 (2026-12-12): the image does not build; Native Image rejects `SW_NONATIVE` on aarch64. |  |
| `cfi-sw` | Linux aarch64 | advisory | enforcing | Linux aarch64, CI, PR #250 (2026-12-12): the image does not build; Native Image rejects `SW` on aarch64. |  |
| `kcfi` | Linux amd64, Linux aarch64 | advisory | enforcing | Linux amd64 and Linux aarch64, CI, PR #250 (2026-12-12): no claim. Java-to-native shapes run and the forward-edge canary traps; all four native-to-Java shapes fail (elide-dev/graal#347). The opt-in nightly Rust callback links and runs on amd64. |  |
| `safe-stack` | Linux amd64 | advisory | compatible | Linux amd64, CI, PR #250 (2026-12-12) and local: the image does not build; the toolchain package has no `libclang_rt.safestack.a` (elide-dev/toolchain#77). |  |
| `shadow-call-stack` | Linux aarch64 | advisory | enforcing | Linux aarch64, CI, PR #250 (2026-12-12): the image does not build. Native Image compiles its query programs with these CFLAGS and runs them; they report nothing (`Missing CAP cache value`), consistent with no shadow call stack being set up in Linux userspace. |  |
| `stack-fortify-relro` | Linux amd64, Linux aarch64 | required | enforcing | Linux amd64 and Linux aarch64, CI, PR #250 (2026-12-12): enforcing; both overrun canaries, called through the generated bindings, abort and the executable has `GNU_RELRO` and `BIND_NOW`. |  |
| `cfi-hw` | macOS arm64 | advisory | enforcing | macOS arm64, CI, PR #250 (2026-12-12): compatible. Every shape runs and every return is signed, but neither return canary is stopped, so authentication is not enforced for this plain arm64 (not arm64e) process. |  |

The options each mode passes. Linker options are compiler-driver arguments, as they appear in `LDFLAGS`. `--require` is the `myna verify-hardening` argument the suite checks the fixture's native objects with.

| Mode | Platform | Native Image | C (`CFLAGS`) | Link (`LDFLAGS`) | Rust (`RUSTFLAGS`, opt-in nightly) | `--require` |
| --- | --- | --- | --- | --- | --- | --- |
| `baseline` | Linux amd64, Linux aarch64, macOS arm64 | `-H:CFI=NONE` | `-fno-stack-protector` `-U_FORTIFY_SOURCE` `-D_FORTIFY_SOURCE=0` | none | none | none |
| `cfi-hw` | Linux aarch64 | `-H:CFI=HW` | `-mbranch-protection=pac-ret` | none | `-Zbranch-protection=pac-ret` | `pac-ret` |
| `cfi-hw-bti` | Linux aarch64 | `-H:CFI=HW` | `-mbranch-protection=standard` | none | `-Zbranch-protection=bti,pac-ret` | `pac-ret+bti` |
| `cfi-sw-nonative` | Linux amd64 | `-H:CFI=SW_NONATIVE` | `-fcf-protection=full` | `-Wl,-z,cet-report=warning` | `-Zcf-protection=full` | `cet=shstk+ibt` |
| `cfi-sw` | Linux amd64 | `-H:CFI=SW` | `-fcf-protection=full` | `-Wl,-z,cet-report=warning` | `-Zcf-protection=full` | `cet=shstk+ibt` |
| `cfi-sw-nonative` | Linux aarch64 | `-H:CFI=SW_NONATIVE` | `-mbranch-protection=standard` | none | `-Zbranch-protection=bti,pac-ret` | `pac-ret+bti` |
| `cfi-sw` | Linux aarch64 | `-H:CFI=SW` | `-mbranch-protection=standard` | none | `-Zbranch-protection=bti,pac-ret` | `pac-ret+bti` |
| `kcfi` | Linux amd64, Linux aarch64 | `-H:CFI=NONE` | `-fsanitize=kcfi` `-fsanitize-cfi-icall-experimental-normalize-integers` | none | `-Zsanitizer=kcfi` `-Zsanitizer-cfi-normalize-integers` | none |
| `safe-stack` | Linux amd64 | `-H:CFI=NONE` | `-fsanitize=safe-stack` | `-fsanitize=safe-stack` | none | none |
| `shadow-call-stack` | Linux aarch64 | `-H:CFI=NONE` | `-ffixed-x18` `-fsanitize=shadow-call-stack` | none | none | none |
| `stack-fortify-relro` | Linux amd64, Linux aarch64 | `-H:CFI=NONE` | `-O2` `-fstack-protector-strong` `-D_FORTIFY_SOURCE=3` | `-Wl,-z,relro` `-Wl,-z,now` | none | none |
| `cfi-hw` | macOS arm64 | `-H:CFI=HW` | `-mbranch-protection=pac-ret` | none | none | none |
<!-- matrix:end -->

## Modes

### `baseline`

`-H:CFI=NONE` and no native protection flags. It is the control for every canary: on Linux amd64 every call shape runs and all three canaries reach `hijacked`.

### `stack-fortify-relro`

Native side `-O2 -fstack-protector-strong -D_FORTIFY_SOURCE=3`; link with `-Wl,-z,relro -Wl,-z,now`. Enforcing on Linux amd64: every call shape runs; a stack buffer overrun in native code called through a generated leaf binding aborts with `stack smashing detected`; a fortified `memcpy` overrun called through a generated transitioning binding aborts with `buffer overflow detected`; the executable has `GNU_RELRO` and `BIND_NOW`. Both overruns are imports of the fixture's seam, implemented in [`tests/hardening/smoke.c`](../tests/hardening/smoke.c), and both return normally under `baseline` (the control).

Pass `-O2` (or higher) in the same `CFLAGS` as `-D_FORTIFY_SOURCE`. Native Image compiles its own small query programs with the `CFLAGS` you give it (as `-H:CCompilerOption`), without optimization and with `-Werror`, and `_FORTIFY_SOURCE` without optimization is a warning, so the image build fails at its first query.

### `cfi-sw-nonative`

`-H:CFI=SW_NONATIVE` (the Graal fork's software CFI, which does not validate transitions to and from native code), native side `-fcf-protection=full`, link with `-Wl,-z,cet-report=warning`. Required on Linux amd64, and compatible there:

- every call shape runs;
- every object built from the fixture and Myna's generated code carries IBT and SHSTK marks (checked with `myna verify-hardening --require cet=shstk+ibt`);
- every address-taken function in those objects, including each callback target, starts with `endbr64`.

It is not claimed as enforcing. The final executable carries no CET property note, so the kernel does not switch on hardware CET for the process, and the forward-edge canary reaches `hijacked`. The linker's `-z cet-report=warning` output names 126 unmarked inputs, none built by Myna: Native Image's own image object (`hardening-app.o`), the GraalVM static libraries (`libjava.a`, `libnio.a`, `libnet.a`, `libzip.a`, `libjvm.a`, `libsvm_container.a`, `liblibchelper.a`, `libzstd.a` and others), and the toolchain's startup objects (`Scrt1.o`, `crti.o`, `crtn.o`, `clang_rt.crtbegin.o`, `clang_rt.crtend.o`) and its `libc_nonshared.a` and `libz.a`. A shared library linked with the same toolchain also loses its marks, to the four startup objects alone. No change in Myna can restore the mark; it needs marked builds of those objects. Each group is in progress upstream: Graal's own native libraries in elide-dev/graal#338, the JDK static libraries in elide-dev/graal#340, the toolchain's runtimes in elide-dev/toolchain#72 (merged, not yet released), and glibc's startup objects in [elide-dev/toolchain#78](https://github.com/elide-dev/toolchain/issues/78). Even then an `SW` image itself stays unmarked by design, since its returns do not keep a shadow stack (elide-dev/graal#337); CET marks on the final executable come with `-H:CFI=HW` on the 25.7 line.

The suite runs no return-edge canary here: what the fork's software scheme checks inside Java code is not documented, and attacking it is out of scope.

### `cfi-sw`

`-H:CFI=SW` with the same native side. Expected failure on Linux amd64: every image, including a hello-world with no Myna code, traps with SIGTRAP at startup. Tracked as [elide-dev/graal#336](https://github.com/elide-dev/graal/issues/336). When it stops failing the suite fails, so that the row is updated and the canaries are evaluated.

### `cfi-hw`

`-H:CFI=HW` on Linux aarch64, native side `-mbranch-protection=pac-ret`. This mode is return-address signing (PAC) only; it does not protect forward edges. On amd64 the pinned 25.6 fork rejects the option. The 25.7 fork line adds `-H:CFI=HW` on linux-amd64 as CET shadow stacks (elide-dev/graal#337, #338); this suite has no row for it until Myna pins a 25.7 distribution.

The tests are written: every call shape, both return canaries, an assertion that the binding methods and the C functions contain return-address signing and authentication instructions, and `--require pac-ret` over the native objects. The first run, on GitHub's `ubuntu-24.04-arm` runner for PR #250 (2026-12-12), passed all of them: the image builds, all ten call shapes and the smoke check run, no function saves a return address without signing it, the fixture objects carry `pac-ret`, and the native and Java-frame canaries both die with SIGILL where the baseline control returns. The status is `required`, so a regression fails the suite. Nothing has been run on aarch64 locally.

On macOS arm64 the same mode is advisory. In CI every shape runs and every return is signed, but neither return canary is stopped, so pointer authentication is not enforced for this plain arm64 (not arm64e) process: the row is compatible, not enforcing. `myna verify-hardening` reports Mach-O as unsupported, so that row checks no marks.

### `kcfi`

`-H:CFI=NONE`, native side `-fsanitize=kcfi -fsanitize-cfi-icall-experimental-normalize-integers`. Advisory, and no claim. On Linux amd64, locally and in CI, and on Linux aarch64 in CI (where a failed check is `brk`, SIGTRAP, rather than `ud2`):

- every Java-to-native shape runs (`leaf`, `transition`, `ownership`, `cell-leaf`, `cell-transition`, `ffm-downcall`), and the forward-edge canary traps (SIGILL);
- every native-to-Java shape fails. Native code compiled with kcfi checks for a type hash in the bytes before any function it calls through a pointer, and Native Image emits none before its entry points. `callback` and `export` die at the check (`ud2`, SIGILL); `truffle-upcall` and `ffm-upcall` fault reading the bytes before the upcall stub, whose preceding page is not mapped, and the process aborts.

So a native library built with kcfi cannot call back into Java through Myna today. The fix belongs in Native Image: [elide-dev/graal#347](https://github.com/elide-dev/graal/issues/347).

C and Rust compute the same kcfi type hash for an `extern "C"` function only when both normalize integer types: `-fsanitize-cfi-icall-experimental-normalize-integers` for clang and `-Zsanitizer-cfi-normalize-integers` for Rust. Without both, a C caller traps calling a Rust callback.

### `safe-stack`

`-fsanitize=safe-stack` on the native side and the link. Advisory: on Linux amd64 the image does not build, because the toolchain package ships no `libclang_rt.safestack.a` ([elide-dev/toolchain#77](https://github.com/elide-dev/toolchain/issues/77)).

### `cfi-hw-bti`, `shadow-call-stack`, and the aarch64 software modes

These are advisory. Their first CI run (PR #250, `ubuntu-24.04-arm`) showed:

- `cfi-hw-bti` (`-H:CFI=HW` with `-mbranch-protection=standard`) is compatible. Return signing holds as in `cfi-hw`, but the forward-edge canary is not stopped: the executable carries no BTI property, because objects not built by Myna lack it, so the kernel does not guard its pages.
- `cfi-sw-nonative` and `cfi-sw` do not build: Native Image rejects both CFI modes on aarch64.
- `shadow-call-stack` (`-ffixed-x18 -fsanitize=shadow-call-stack`; clang requires `x18` reserved) does not build an image. Native Image compiles its query programs with the consumer's CFLAGS and runs them to read C constants, and built this way they report nothing (`Missing CAP cache value for: ...CLOCK_MONOTONIC`). That is consistent with Linux userspace having no runtime that allocates a shadow call stack and sets `x18` (Android, Fuchsia and the kernel do). It is not a Myna limit.

### LLVM type-based CFI

Clang's `-fsanitize=cfi` is not usable with the pinned toolchain: the package lacks `share/cfi_ignorelist.txt` ([elide-dev/toolchain#73](https://github.com/elide-dev/toolchain/issues/73)). It is not a mode in the suite.

## Switching a mode on

Pass the mode's Native Image options on the `native-image` command line, and build your native code with its C, link and Rust options; the [options table](#support-matrix) lists them. The suite passes Native Image options after `-H:+UnlockExperimentalVMOptions`, as [`scripts/native-image-build.py`](../scripts/native-image-build.py) does.

Native Image also needs the C and link options. `scripts/native-image-build.py` maps `CPPFLAGS` and `CFLAGS` to `-H:CCompilerOption=...` and `LDFLAGS` to `-H:NativeLinkerOption=...`, one per word; the suite uses the same mapping, which is the path a consumer's build takes. Those options also reach Native Image's own query compilation, which is why `stack-fortify-relro` needs `-O2`.

For the CET modes, add `-Wl,-z,cet-report=warning` to the link. The linker then names every input that costs the output its marks.

The Truffle shapes check at run time, with `CompilerDirectives.inCompiledCode()`, that the cell ran in runtime-compiled code. Unlike `tests/truffle_integration.py`, they do not also assert from the image build log that the cell is runtime-compilable.

## Checking marks: `myna verify-hardening`

One unmarked member of one archive is enough for the linker to drop a mark from the whole executable, without an error. `myna verify-hardening` checks each library you link, member by member, so a missing mark fails at that library, by name.

```text
myna verify-hardening [--require MARKS] [--manifest PATH] [--bitcode-timeout MS] [--llvm-tool PATH] INPUT...
```

- `MARKS` is one of `cet=shstk+ibt`, `cet=ibt`, `cet=shstk`, `pac-ret`, `bti`, `pac-ret+bti`.
- Inputs are ELF relocatable objects, executables and shared libraries, LLVM bitcode, and regular archives of those. A FatLTO object must carry the mark in both its machine code and its embedded bitcode.
- It reads marks only where the linker and loader do. In a relocatable object: `SHT_NOTE` sections named `.note.gnu.property`; on AArch64, when the object also has build attributes, which lld prefers, the mark must be in both. In an executable or shared library: the single property note of the `PT_GNU_PROPERTY` segment, laid out as the kernel and glibc accept it, and only when one `PT_LOAD` segment maps the segment's file bytes (`p_offset`), from that load segment's file data, to the segment's address (`p_vaddr`): the kernel reads the note from the file and glibc from memory, so both must see the same bytes. A property note anywhere else counts as no mark. In bitcode: the module flags `cf-protection-branch` and `cf-protection-return` when the module's target triple is x86, and `branch-target-enforcement` and `sign-return-address` when it is AArch64, the only flags code generation for that architecture turns into a mark. A module with any other triple, or none, carries no mark.
- Exit status: 0 when every member carries the required marks, or when `--require` is absent (report only); 1 when a member lacks a required mark; 2 on unsupported or malformed input, including Mach-O, thin archives, nested archives and archives with no object members. Malformed input includes a protection module flag whose value is not an integer, and bitcode that crashes LLVM's bitcode reader: the helper recovers from the crash and reports the input and member (`malformed bitcode: the bitcode reader crashed (signal N)`). Should the helper still die by a signal, or end with any status other than 0, 1 or 2, `myna` prints that status and exits 2. Every input is read before anything is reported.
- Standard output has one line per input with the marks common to all its members. Standard error has one line per offending member: `myna: <input>(<member>): missing <marks>`.
- `--manifest PATH` writes a JSON file (`"schema": 1`) with, per input: `name`, `sha256`, `format`, `marks` (`cet`: `shstk+ibt`, `ibt`, `shstk` or `none`; `aarch64`: `pac-ret+bti`, `pac-ret`, `bti` or `none`), `members`, `unmarked` (each member lacking a mark its architecture defines or `--require` asked for, with the marks it lacks), and `producers` (the compiler identification strings read from `.comment` sections and bitcode `llvm.ident`). Your build can assert on this file, including on the `rustc` that produced a Rust library. The manifest is a separate file, not part of `seam.json`: marks are a property of one build of one library.
- `myna` runs the `myna-llvm` helper from `PATH`, or the one named by `--llvm-tool`.

It reports and refuses. It never adds marks or changes its inputs.

What it is for: catching an unmarked object that slipped into a link by mistake, at the library that
contains it. It is not a defence against a library crafted to deceive it. Reviews of this tool have
found and fixed several inputs that were reported as marked when the linker or loader would not
have treated them so, and more may exist. Two limits are known:

- Malformed bitcode can make the pinned LLVM reader run for a very long time. Each bitcode module
  gets `--bitcode-timeout` milliseconds (default 120000); past that the tool names the module and
  exits 2, as for any malformed input, before reporting or writing anything. It never reports such
  an input as marked. Raise the limit for very large LTO members on a slow builder.
- As [SECURITY.md](../SECURITY.md) says of all LLVM input, parsing an untrusted object is not a
  resource-exhaustion guarantee. Run it on untrusted inputs in an isolated, resource-limited
  build environment.

### Worked example

An archive of one object built with `-fcf-protection=full` and one built without, using the pinned clang:

```console
$ clang -O2 -fcf-protection=full -c callbacks.c -o build/callbacks.o
$ clang -O2 -c plain.c -o build/plain.o
$ llvm-ar rcs build/libfoo.a build/callbacks.o build/plain.o
$ myna verify-hardening --require cet=shstk+ibt --manifest build/libfoo.hardening.json build/libfoo.a
build/libfoo.a: cet=none aarch64=none members=2 unmarked=1
myna: build/libfoo.a(plain.o): missing ibt, shstk
$ echo $?
1
$ cat build/libfoo.hardening.json
{
  "schema": 1,
  "libraries": [
    {
      "name": "build/libfoo.a",
      "sha256": "2022256c158f7f9b1afbe064c926cf3edeb19801db773c02200f1d73caee2cbf",
      "format": "archive",
      "marks": {
        "cet": "none",
        "aarch64": "none"
      },
      "members": 2,
      "unmarked": [
        {
          "member": "plain.o",
          "missing": [
            "ibt",
            "shstk"
          ]
        }
      ],
      "producers": [
        "clang version 23.1.6 (https://github.com/llvm/llvm-project.git)"
      ]
    }
  ]
}
```

After rebuilding `plain.o` with `-fcf-protection=full` and recreating the archive:

```console
$ myna verify-hardening --require cet=shstk+ibt build/libfoo.a
build/libfoo.a: cet=shstk+ibt aarch64=none members=2 unmarked=0
$ echo $?
0
```

A Mach-O input exits 2 with `unsupported Mach-O input; only ELF and LLVM bitcode carry checkable protection marks`.

## Rust: the opt-in nightly

Myna's pinned Rust, `beta-2026-11-28`, has no protection flags: it cannot emit `endbr64`, CET marks, branch protection or kcfi. Rust protection needs the nightly pinned in [`tools/rust-nightly.json`](../tools/rust-nightly.json), `nightly-2026-10-09` (rustc 1.101.0-nightly, commit `a30aa9064df6a504b6a323c6884a2f4cfbfff666`, LLVM 23.1.3, readable by the pinned LLVM 23). It is the nightly Elide's runtime already uses; aligning elide-dev/toolchain and Komodo on it is proposed in [elide-dev/toolchain#74](https://github.com/elide-dev/toolchain/issues/74) and [elide-dev/komodo#854](https://github.com/elide-dev/komodo/issues/854).

Nightly is opt-in. Myna's default build, gates, published artifacts and generated Rust stay on the pinned beta, and generated Rust uses no nightly-only language features. Set `MYNA_RUST_HARDENED=1` to select the nightly; [`scripts/rust-hardened.sh`](../scripts/rust-hardened.sh) then runs `rustc` or `cargo` on it, and fails before compiling, naming both commits, if `rustc -vV` does not report the pinned commit. Without the variable the suite records the Rust parts of every mode as `not built`, never as passing.

A consumer that opts in must use the same nightly. The manifest's `producers` lists the `rustc` that built each library, so your build can assert it.

Build the standard library with the same flags. The prebuilt standard library is not built with them: a static library built with `-Zcf-protection=full` against it had 2 of 337 members marked. The suite rebuilds it with `-Zbuild-std=std,panic_abort` (which needs the `rust-src` component) and `-Cpanic=abort`; then 67 of 67 archive members carry the marks, for CET (`-Zcf-protection=full`) on Linux amd64, and for `pac-ret` (`-Zbranch-protection=pac-ret`) on Linux aarch64, cross-compiled and not run. On amd64 the Rust callback functions in that archive start with `endbr64`. With the switch set, the suite also links the Rust callback into the image and calls it across the border; this page records no result for that run. Rust results are advisory.

## `myna apply` keeps protection

`myna apply` rewrites compiler-produced bitcode (see [ThinLTO integration](thinlto.md)). It preserves the function attributes, module flags and kcfi type metadata that control-flow protection depends on, and the kcfi operand bundles on call sites it annotates. Tests in `tests/llvm_integration.py` cover `-mbranch-protection=standard`, `-fcf-protection=full` and `-fsanitize=kcfi`, and check that `verify-hardening` reports the same marks before and after. `seam.ll` itself adds no protection flags.

## Rules for generated code

Myna's generated code must not stand in the way of a protection. These rules hold for every generator change:

| Rule | Checked by |
| --- | --- |
| No assembly: no `.s`/`.S`/`.asm` outputs, no inline or module-level assembly, no `naked` functions. If that ever changes, the assembly must carry the property note. | `test_no_assembly_outputs` |
| No protection overrides: no `#pragma` or attribute that switches protection off (`nocf_check`, `no_sanitize`, `no_stack_protector`, `"sign-return-address"="none"` and similar). Generated code compiles unchanged under each mode's flags. | `test_no_protection_overrides`, and the mode builds |
| No custom control flow: no `setjmp`/`longjmp`, context switching, `sigaltstack`, return- or frame-address builtins, or `catch_unwind`. Errors cross the border by return value or SVM's own exception paths. | `test_no_custom_control_flow`, and the canaries, which pass only if returns are ordinary |
| FFM upcall and downcall stubs come only from SVM, through `Linker.nativeLinker()` with `RuntimeForeignAccess` registration, and reach only symbols a lookup resolved. | `test_ffm_stubs_come_from_svm` |
| Address-taken native functions start with the landing instruction. | the `endbr64` check in `cfi-sw-nonative` |

The tests are in [`tests/test_generated_code_rules.py`](../tests/test_generated_code_rules.py). They are deliberately simple textual scans of the checked-in goldens under `tests/golden`: a tripwire for a future generator change, not a proof. No golden contains a JNI `native` method, so that route is neither covered nor forbidden by them.

## What Myna does not do

- It does not enforce CFI at the border from seam signatures. That is a later project.
- It does not add marks to anyone's objects. `verify-hardening` reports and refuses.
- It cannot make a binary protected when other objects in the link are unmarked. Today that includes Native Image's own objects and the GraalVM and toolchain libraries (see [`cfi-sw-nonative`](#cfi-sw-nonative)).
- `-H:CFI=HW` is return-address signing only; it is not forward-edge protection.
- It does not make kcfi-hardened native code able to call into Java (see [`kcfi`](#kcfi)).

## Running the suite

- `mise run test:hardening` builds the fixture once per mode that applies to the host, runs every call shape and canary, enforces the statuses, and writes `results.json`, command lines, ELF notes, linker CET reports and disassembly under `build/reports/hardening/<mode>/`. It is part of `mise run test`. Modes for another platform print `NOT RUN` with the reason; Native Image does not cross-compile.
- `MYNA_RUST_HARDENED=1 mise run test:hardening` adds the Rust callback on the pinned nightly.
- `MYNA_HARDENING_MODE=<mode> mise run test:hardening-full` reruns the Native Image and Truffle integration suites with that mode's options added to every image. Advisory, not part of any gate.

In CI, [`check.hardening.yml`](../.github/workflows/check.hardening.yml) runs the suite on Linux amd64, Linux aarch64 and macOS arm64, plus an advisory nightly-Rust job, and uploads `build/reports/hardening` as artifacts. It is not a required check, and it has not run yet. See [CI](ci.md#hardening).
