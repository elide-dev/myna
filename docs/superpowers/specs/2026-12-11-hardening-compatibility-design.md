# Hardening compatibility: Myna must not block CFI and related protections

Date: 2026-12-11. Status: approved 2026-12-12.

Implementation status, 2026-12-12: plan Tasks 2 to 11 are done on branch `feat/hardening-compat`;
all results so far come from local runs on one Linux amd64 machine. Plan Task 1, the Linux aarch64
`-H:CFI=HW` spike, has not run: it needs the branch pushed and a workflow dispatched, which the user
has not yet approved. Until it runs, `cfi-hw` keeps its designed status `required`, but it has never
been built or run anywhere, and `check.hardening.yml` has never run. `docs/hardening.md` and the
`proven` field of `tests/hardening/modes.py` record what each mode has actually shown.

This is project 1 of 3. Project 2 (CFI enforced at the border from seam signatures) and project 3
(hardening Myna's own binaries, crate and documentation) get their own designs. They are out of scope
here except where named.

## Intent

Consumers of Myna (Elide, Komodo and others) must be able to switch on control-flow integrity and
related protections for a whole binary without Myna's generated bindings breaking the build, breaking
at run time, or silently weakening the protection. The headline case is `-H:CFI=HW` working
coherently from the toolchain, through Myna, down to consumers on platforms that support it.

Today Myna has no evidence either way: nothing in the generator, the tests or the documentation
exercises any of these modes.

## Goals

1. Integration tests that build and run Myna-generated bindings under each protection mode and prove
   two things: every call shape still works, and the protection still traps a bad edge.
2. `-H:CFI=HW` on Linux aarch64 is a required gate, with the native side built with matching return
   protection.
3. `-H:CFI=SW` is tracked. It cannot pass today (see Constraints); the suite records that and tells
   us when it starts working.
4. PAC and the other protections named in the mode table are shown not to be broken by Myna.
5. Fixes in Myna wherever a required mode breaks because of something Myna generates or does.
6. A support matrix in the documentation, produced from retained test evidence.
7. A build-time check, shipped to consumers, that a native library carries the protection marks a
   mode needs, with a manifest a consumer's build can assert on.
8. The rules that keep generated code compatible with these protections are written down and
   enforced by tests, so later generator work cannot quietly break them.

## Non-goals

- Enforcing CFI across the border using seam signatures (project 2).
- Hardening the `myna` and `myna-llvm` executables, `myna-values`, or the release pipeline (project 3).
- Fixing the Graal fork or the toolchain package. Defects found there are filed on
  `elide-dev/graal` or `elide-dev/toolchain` and tracked here as expected failures.
- Windows Control Flow Guard and macOS arm64e.
- Claiming forward-edge protection for `-H:CFI=HW`. That mode is return-address signing only.

## Anti-goals

- A mode reported as enforcing when only the build or a run was checked. The matrix has two claim
  levels and never blurs them: *compatible* (builds, and every call shape runs) and *enforcing*
  (compatible, and a canary proved the protection traps with Myna's code in the path).
- A canary that would also crash without the protection. That proves nothing.
- Any cost added to the default (unhardened) call path. Generated code for unhardened builds must be
  byte-identical to today unless a fix requires otherwise, and then it is measured.
- Weakening a protection to make a test pass (ignore lists, disabled checks, unmarked objects)
  without recording it in the matrix as a gap.

## Constraints

Measured on the pinned toolchain (GraalVM CE 25.6.0-elide.6, elide-dev/toolchain 2026.12.1, clang
23.1.6, Rust 1.101.0-beta.4), Linux amd64:

- `-H:CFI=NONE|HW|SW|SW_NONATIVE` exists. `HW` is aarch64 only and is return-address signing (PAC).
  `SW_NONATIVE` does not validate transitions to and from native code.
- `-H:CFI=SW`: every image, including a hello-world, traps at startup (SIGTRAP, exit 133).
  `SW_NONATIVE` runs the same program correctly. Filed as elide-dev/graal#336.
- A hello-world built with `-H:CFI=SW_NONATIVE` contains `endbr64` instructions, but the final
  executable carries no IBT or SHSTK property note (nor does the `NONE` image). So the kernel will
  not switch on hardware CET for that process today, whatever Myna's libraries carry. The suite
  therefore links with `-z cet-report=warning`, records which objects cost the output its marks,
  and treats the hardware-enforced forward-edge canary for the software modes as advisory. Myna's
  own obligation, that its generated libraries carry the marks, is still required.
- `-H:CFI=HW` is rejected on amd64 as documented. It has not been run on aarch64 yet.
- clang accepts `-fsanitize=kcfi`, `-fcf-protection=full`, `-fsanitize=safe-stack`, and for aarch64
  `-fsanitize=shadow-call-stack` and `-mbranch-protection=standard`.
- clang `-fsanitize=cfi` (type-based, ThinLTO) fails: the toolchain package lacks
  `share/cfi_ignorelist.txt`. Filed as elide-dev/toolchain#73.
- The pinned Rust is a beta. Its CFI, `cf-protection` and `branch-protection` flags were not listed
  and are expected to be nightly-only. Rust-side protection is recorded, not required.
- CI has Linux amd64 and macOS 15 arm64 jobs. There is no Linux aarch64 job. `tools/graalvm.json`
  already pins a Linux aarch64 GraalVM.
- Guidance from the Graal fork side, relayed by the user on 2026-12-11, which this design adopts:
  1. Generated C, C++ or assembly is built with the toolchain's flags. Any address-taken function,
     such as a callback handed to native code, needs `endbr64`. Generated `.S` stubs need the
     property note. Both already matter under `-H:CFI=SW`.
  2. No custom control flow in generated code: no hand-rolled trampolines that rewrite return
     addresses, no stack switching, no custom `longjmp`. glibc's `setjmp`/`longjmp` are fine. Errors
     cross the border through normal returns or the exception paths SVM already handles.
  3. FFM upcall and downcall stubs stay generated by SVM. Its CFI work covers them; Myna-made
     equivalents would not be covered.
  4. No source annotations are needed from the generator. What is wanted is a build-time check per
     generated native library that the shadow-stack and IBT properties are present, plus a manifest
     flag such as `cet: shstk+ibt` that Elide's build can assert, so a missing mark fails at that
     library, by name, instead of silently in the final link.
  5. Graal rejects `-H:CFI=HW` with its LLVM backend. `cf-protection` may later matter as a module
     flag on the bitcode seam, but nothing is planned around it yet.
- Where Myna stands against that guidance today (read from the generator sources, not yet tested):
  it generates no assembly and no `.S` files; it has no `setjmp`/`longjmp`, stack switching or
  return-address rewriting; FFM stubs come from `Linker.nativeLinker()` and
  `RuntimeForeignAccess` registration, so SVM generates them; ABI 2 already forbids unwinding
  through the border. Generated native code is `seam.h`, `seam-jni.c`, and Rust FFI and
  implementation scaffolds. Nothing checks property notes, and there is no hardening manifest.
- Rust needs a nightly compiler for rule 1. Measured on 2026-12-11:
  - The pinned `beta-2026-11-28` offers no `-Z` flags, so it cannot emit `endbr64`, CET marks,
    branch protection or kcfi.
  - `nightly-2026-10-09` (1.101.0-nightly, LLVM 23.1.3) accepts `-Zcf-protection`,
    `-Zbranch-protection`, `-Zsanitizer=kcfi` and `-Zstack-protector`. With `-Zcf-protection=full`
    an `extern "C"` callback starts with `endbr64` and its object carries IBT and SHSTK.
  - The same build as a static library has 337 members of which 2 are marked. The rest is the
    prebuilt standard library, which is not built with the flag. Full marking needs the standard
    library rebuilt with the same flags (`-Zbuild-std`, which needs `rust-src`).
  - The repositories are not aligned today: `elide-dev/toolchain` pins `beta-2026-11-28` (the source
    of Myna's pin), `elide-dev/runtime` pins `nightly-2026-10-09`, `elide-dev/komodo` pins stable
    `1.98.1`.
- Repo rules that apply: Elide builds run sequentially in one checkout; Native Image machine code is
  not LLVM IR; evidence (disassembly, ELF notes) is retained, as for ThinLTO; sanitizer-style
  workloads must run their expected-failure canaries.

## Approaches

- **A. Dedicated hardening suite (chosen).** One fixture covering every call shape, built once per
  mode, checked by running it and by a canary that must trap, with static evidence retained. Cost
  grows with the number of modes, not with the number of existing tests.
- **B. Run the whole Native Image integration suite under each mode.** Widest coverage, but about
  twenty image builds per mode, most of which do not touch control flow. Kept as an on-demand,
  advisory task.
- **C. Static inspection only.** Cheap and needs no aarch64 execution, but never proves a trap.
  Rejected as the only check; its inspection steps are kept inside A as evidence.

Chosen by the user: A, plus B as an advisory task.

## Design

### The fixture

A new fixture under `tests/hardening/` with one seam and a C implementation that together exercise
every way control crosses the border:

| Call shape | Direction |
| --- | --- |
| Default native leaf import (no transition) | Java to native |
| Transitioning import (`native_leaf=false`) | Java to native |
| Import that takes a `fn<Callback>` and invokes it | Java to native to Java |
| Export (`@CEntryPoint`) called from native through a function pointer | native to Java |
| Ownership wrapper with an out slot and a destructor | Java to native |
| Truffle cell over a leaf and over a transitioning import, from runtime-compiled code | guest to native |
| Truffle upcall (`truffle_upcall=true`) | native to guest |
| AOT FFM downcall and FFM upcall stub | Java to native and back |

Reusing or extending existing fixtures (`tests/fast`, `tests/callbacks`, `tests/truffle`) is
preferred where it gives the same coverage. The main program takes the call shape as an argument and
prints a fixed result per shape, so one image serves all checks.

### Modes

A mode is a named set of Native Image options, C compiler options, linker options and a target. Each
mode has a status: `required` (fails the gate), `advisory` (recorded, never fails the gate) or
`expected-failure` (must fail in the recorded way; an unexpected pass fails the gate so the status
gets updated).

| Mode | Platform | Native Image | Native side | Status |
| --- | --- | --- | --- | --- |
| `baseline` | all | `-H:CFI=NONE` | none | required (control for canaries) |
| `cfi-hw` | Linux aarch64 | `-H:CFI=HW` | `-mbranch-protection=pac-ret` | required |
| `cfi-hw-bti` | Linux aarch64 | `-H:CFI=HW` | `-mbranch-protection=standard` | advisory until measured |
| `cfi-sw-nonative` | Linux amd64 | `-H:CFI=SW_NONATIVE` | `-fcf-protection=full`, `-z cet-report=warning` | required |
| `cfi-sw` | Linux amd64 | `-H:CFI=SW` | `-fcf-protection=full`, `-z cet-report=warning` | expected-failure, graal#336 |
| `cfi-sw-nonative`, `cfi-sw` | Linux aarch64 | as above | `-mbranch-protection=standard` | advisory until the fork side confirms what `SW` needs on aarch64 |
| `kcfi` | Linux amd64, aarch64 | `-H:CFI=NONE` | `-fsanitize=kcfi` | advisory |
| `safe-stack` | Linux amd64 | `-H:CFI=NONE` | `-fsanitize=safe-stack` | advisory |
| `shadow-call-stack` | Linux aarch64 | `-H:CFI=NONE` | `-fsanitize=shadow-call-stack` | advisory |
| `stack-fortify-relro` | Linux | `-H:CFI=NONE` | `-fstack-protector-strong -D_FORTIFY_SOURCE=3`, `-z relro -z now` | required |
| `cfi-hw` on macOS arm64 | macOS | `-H:CFI=HW` | `-mbranch-protection=pac-ret` | advisory |

The software modes build the native side with CET marks because the fork side says they already
matter under `-H:CFI=SW` (guidance 1). A separate CET-only mode is therefore not needed.

Advisory modes exist because their outcome is not known yet and some are expected to expose real
incompatibilities. Two are worth naming so the builder is not surprised: `kcfi` native code calling a
Java entry point through a function pointer will look for a type hash that Native Image does not
emit, and `shadow-call-stack` reserves `x18`, which Native Image may use. Whatever happens is recorded
in the matrix with the evidence. Promoting an advisory mode to required is a later decision.

### Checks per mode

1. **Build.** The image builds with the mode's options. Options travel the same way a consumer's
   would: `CFLAGS`/`LDFLAGS` through the existing `scripts/native-image-build.py` mapping, and
   Native Image options on the command line.
2. **Run.** Each call shape returns its expected result.
3. **Canary.** For modes that claim to stop return-address corruption (`cfi-hw`, `cfi-hw-bti`,
   `shadow-call-stack`, and `cfi-sw` once it works), two canaries:
   - *Native frame:* a C function replaces its own return address with the address of a `hijacked`
     function that prints a marker and exits 0.
   - *Java frame across a Myna leaf call:* a native leaf, called through a generated binding,
     replaces the saved return address of its Java caller's frame with the address of `hijacked`.
     This is the one that shows the Java side still enforces with a Myna call in the path.

   Under `baseline` each canary must reach `hijacked` (the control). Under the protected mode it must
   die by signal without printing the marker. A canary that does not reach `hijacked` under
   `baseline` is a broken test, not a pass. Forward-edge modes (`kcfi`, `cfi-hw-bti`, and the software modes) get the
   analogous canary: an indirect call to an address that is not a valid target of that type.
   Canaries for advisory modes are advisory too.

   `stack-fortify-relro` gets cheap canaries of its own: a stack buffer overrun in the C
   implementation must abort with the stack-protector message, a fortified `memcpy` overrun must
   abort, and the final binary must carry `GNU_RELRO` and `BIND_NOW`. With those it is reported as
   enforcing.

   `cfi-sw-nonative` gets no canary. What the fork's software scheme checks inside Java code is not
   documented, and building an attack on it is out of scope. It is reported as compatible only.
4. **Static evidence.** Retained under `build/reports/hardening/<mode>/`: disassembly of the
   generated binding methods and stubs, of the C implementation, and of one Truffle-compiled path
   where available; the `.note.gnu.property` feature bits of the final binary and of each input
   object; the exact command lines. For `cfi-hw` the test asserts that the binding methods and the C
   functions contain return-address signing and authentication instructions.
5. **Marks.** `myna verify-hardening` (below) runs over every native library and object in the
   link. In a required mode the test fails if anything built from Myna-generated code lacks the
   mode's marks, and records the rest (libc, Native Image's own objects, Rust objects) in the
   results. Under the software modes on amd64 the test also disassembles every address-taken
   function in the generated native code, including each callback target, and asserts it starts
   with `endbr64`.

### `myna verify-hardening` and the manifest

A new subcommand for consumers' builds, which is guidance 4:

```sh
myna verify-hardening --require cet=shstk+ibt --manifest build/libfoo.hardening.json build/libfoo.a
myna verify-hardening --require pac-ret build/libfoo.a      # or bti, or pac-ret+bti
```

- Inputs are ELF objects, shared libraries, executables and regular archives, including archives
  with bitcode members. For machine code it reads the GNU property feature bits (x86 IBT and SHSTK,
  AArch64 BTI and PAC) only where the tools that act on them do: in a relocatable object, notes in
  `SHT_NOTE` sections named `.note.gnu.property` (on AArch64 also the build attributes, which lld
  prefers; a mark must be in both); in an executable or shared object, the single property note of
  the `PT_GNU_PROPERTY` segment, laid out as the kernel and glibc accept it. A property note anywhere
  else counts as no mark. For bitcode it reads the corresponding module flags. Mach-O inputs are
  reported as unsupported, not as passing.
- It fails if any member lacks a required mark, naming the library and the member. One unmarked
  member makes the linker drop the mark for the whole output, so the check is per member.
- With `--manifest` it writes a small JSON file per library: library name, SHA-256, the marks found
  (for example `"cet": "shstk+ibt"`), and the members that lack each mark. A consumer's build asserts
  on that file. With `--require` absent it only reports.
- The manifest is a new file, not a field of `seam.json`. The descriptor is fingerprinted and
  describes the seam; marks are a property of one build of one library.
- It is implemented in `myna-llvm`, which already reads objects, archives and bitcode with the
  pinned LLVM, and is dispatched from `myna` like `apply`.

It reports and refuses; it does not add marks or annotate sources (guidance 4).

### Opt-in nightly Rust

Decided by the user: Rust protection flags come from a nightly compiler that Myna, Elide's runtime,
Komodo and the toolchain agree on. Nightly is opt-in, and a consumer that opts in is expected to use
the same nightly.

- **Default unchanged.** Myna's build, gates, published artifacts and generated Rust keep working on
  the pinned beta. Nothing in the default path needs nightly, and generated Rust uses no
  nightly-only language features in either profile.
- **One pin.** The aligned nightly is recorded once in Myna, in `tools/rust-nightly.json`
  (channel, expected `rustc -vV` commit hash and LLVM version), next to the other tool pins. It
  mirrors the pin `elide-dev/toolchain` publishes; until the toolchain repository carries a nightly
  pin, the file names the repository and file it was copied from. `tests/test_build_policy.py`
  checks the file's shape and that the nightly's LLVM major version equals the pinned LLVM's, which
  the bitcode rule in `AGENTS.md` requires.
- **Opt-in switch.** `MYNA_RUST_HARDENED=1` selects the nightly for the hardening suite's Rust
  fixtures and for a consumer following `docs/hardening.md`. With it set, Rust is built with the
  mode's flags (`-Zcf-protection=full`, or `-Zbranch-protection=...`, or `-Zsanitizer=kcfi`) and the
  standard library is rebuilt with the same flags through `-Zbuild-std`. Without it, the Rust parts
  of each mode are skipped with a visible notice and recorded as "not built", never as passing.
- **Alignment is checked, not assumed.** In the opt-in profile the build fails before compiling if
  `rustc -vV` does not match the pin. `myna verify-hardening --manifest` records the producing
  `rustc` and LLVM versions it can read from each library, so a consumer's build can assert that
  the library it links was built by the nightly it uses. A mismatch names both versions.
- **Statuses.** Rust under the hardened profile is exercised in `cfi-sw-nonative` (amd64, CET
  marks and `endbr64` on callbacks), `cfi-hw` (aarch64, `pac-ret`) and `kcfi`. It is advisory in this
  project and becomes required when the three repositories have actually moved to the shared pin.
- **Not in this project.** Changing the pins in `elide-dev/toolchain`, `elide-dev/runtime` or
  `elide-dev/komodo`. Each needs its own change; this design supplies the proposed pin and the
  evidence.

First shared pin, confirmed by the user: `nightly-2026-10-09`. The runtime already uses it, its LLVM
(23.1.3) is readable by the pinned LLVM 23.1.6, and the flags were verified on it. The alignment
proposals are elide-dev/toolchain#74 and the matching Komodo issue.

### Rules for generated code

These become a section of `docs/hardening.md` and a paragraph in `AGENTS.md`, and each has a test:

| Rule | Enforced by |
| --- | --- |
| Generated C compiles unchanged under each mode's flags and does not override them (no `#pragma` or attribute that disables protection, no inline assembly, no `naked`) | the mode builds, plus a scan of every golden generated C and Rust output |
| The generator emits no assembly; if that ever changes, the `.S` output carries the property note | scan of the generator's output file set; `verify-hardening` in the software modes |
| Address-taken generated functions carry the landing instruction | the `endbr64` assertion in check 5 |
| No custom control flow: no return-address rewriting, stack switching or custom `longjmp`; errors cross by return value or SVM's own exception paths | scan of golden generated outputs for the known constructs; the canaries, which only pass if returns are ordinary |
| FFM upcall and downcall stubs are generated by SVM, never by Myna | scan asserting generated Java reaches native only through `Linker.nativeLinker()`, the Native Image C interface, and the generated bindings |

The scans are deliberately simple textual checks over the checked-in goldens. They are a tripwire
for a future generator change, not a proof.

### Order of work, and what happens if `cfi-hw` fails upstream

`cfi-hw` has never been run. The first piece of work is therefore a spike on Linux aarch64 hardware:
a hello-world and the smallest Myna binding under `-H:CFI=HW`, on the CI runner intended for the job,
confirming that the runner reports PAC. The spike decides nothing about scope; it decides the status:

- It works: `cfi-hw` is required, as designed.
- It fails for a reason in Myna: fixing it is part of this project.
- It fails in the Graal fork, or no available runner has PAC: the defect is filed on
  `elide-dev/graal`, `cfi-hw` ships as expected-failure with the issue number, the rest of the suite
  is built as designed, and the user is told. Goal 2 is then met when the fork fix lands and the
  status flips.

### `myna apply`

Rewriting bitcode must not drop protection. A test in `tests/llvm_integration.py` applies contracts
to bitcode compiled with `-mbranch-protection=standard`, `-fcf-protection=full` and `-fsanitize=kcfi`
and asserts that the function attributes, module flags and kcfi type metadata are unchanged, and that
call sites Myna annotates keep their kcfi operand bundles.

`seam.ll` itself gains nothing: no `cf-protection` module flags are emitted from contracts in this
project (guidance 5). Preserving what the compiler already put in the bitcode is the whole job.

### Tasks and CI

- `mise run test:hardening` runs every mode that applies to the host platform and enforces statuses.
  It is added to `mise run test`.
- `mise run test:hardening-full` (advisory, approach B) reruns `tests/native_image_integration.py`
  and `tests/truffle_integration.py` with a mode selected by `MYNA_HARDENING_MODE`. It is not part of
  any gate.
- CI gets a reusable workflow `check.hardening.yml`, called from the pull request, merge queue and
  push entrypoints like the existing checks, and filtered through `check.changes.yml` so it runs only
  when the generator, backends, runtime, the hardening fixture, or the toolchain pins change. It is
  not added to the required-check ruleset in this project; making it required is a separate reviewed
  PR once it has been stable. The budget is one image per mode.
- Its Linux aarch64 job runs `test:hardening` so `cfi-hw` is exercised on hardware with pointer
  authentication. The job first asserts that the runner's CPU reports PAC (`paca` in
  `/proc/cpuinfo`); if it does not, the job fails, because a PAC test on a CPU without PAC passes
  vacuously. Locally on amd64 the aarch64 modes are skipped with a visible notice: Native Image does
  not cross-compile, so a local run would mean the aarch64 image builder under emulation. On an
  aarch64 host they run natively.
- The suite follows the repo's CI rules: pinned actions, no new credentials, sequential Elide builds.

### Documentation

- `docs/hardening.md`: what each mode is, the support matrix (mode, platform, status, what was
  proven, known gaps with issue links), how a consumer switches each mode on, and what Myna does not
  protect. The matrix is generated from the mode table (mode, platform, status, claim level, issue
  links), which is the checked-in statement of what CI enforces. `scripts/check-hygiene.py` checks
  that the document matches the mode table. Per-run results and evidence are CI artifacts and local
  files under `build/reports/hardening/`; they are not committed, so the document never claims CI
  provenance for a local run.
- One paragraph each in `SECURITY.md` and `AGENTS.md` pointing at it.

## Left to the builder

- Fixture layout and how much existing fixture code to reuse.
- How a native leaf locates its Java caller's saved return address for the canary, per architecture.
- The form of the per-run results file and of the matrix generator.
- Whether the mode table lives in Python or in a data file.
- Runner label for the Linux aarch64 job.
- Any fix needed in the generator, found by running the modes. A fix that changes generated code for
  unhardened builds, or that needs a Graal change, comes back to the user first.

## Calls made by the author, not the user

- `cfi-sw-nonative` is included as required, because it already runs and costs one image build.
- `stack-fortify-relro` is required; the other native-side modes are advisory until measured.
- Two claim levels (compatible, enforcing); `cfi-sw-nonative` is claimed as compatible only.
- If `cfi-hw` fails upstream it ships as expected-failure and the rest proceeds.
- The CI workflow is change-filtered and not a required check yet.
- aarch64 modes are skipped locally on amd64; the matrix is generated from the mode table and
  results are not committed.
- The mark check is a shipped subcommand, `myna verify-hardening`, implemented in `myna-llvm`, with
  a per-library manifest separate from `seam.json`.
- The software modes build the native side with CET marks, replacing the separate CET mode.
  On aarch64 they are advisory until the fork side confirms what they need.
- The generated-code rules are enforced by textual scans of the goldens plus the mode tests.
- Nightly: the switch is `MYNA_RUST_HARDENED=1`, the pin lives in `tools/rust-nightly.json`, the
  standard library is rebuilt with `-Zbuild-std`, Rust under nightly is advisory until the other
  repositories move.
- macOS `cfi-hw` is advisory.
- The aarch64 CI job fails, not skips, when the CPU lacks PAC.
