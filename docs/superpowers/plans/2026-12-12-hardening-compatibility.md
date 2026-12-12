# Hardening Compatibility Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prove with integration tests that Myna-generated bindings do not block or weaken `-H:CFI=HW`, `-H:CFI=SW*`, PAC and related protections, and ship the mark check consumers need.

**Architecture:** A Python integration suite (`tests/hardening_integration.py`) builds one call-shape fixture once per mode from a checked-in mode table, runs it, runs canaries against a `baseline` control, and retains evidence. A new `myna verify-hardening` subcommand, implemented in `myna-llvm`, checks protection marks per archive member and writes a manifest. Rust protection is an opt-in nightly profile.

**Tech Stack:** Python 3 `unittest` (repo convention), Java 25 (CLI dispatch), C++ with LLVM 23 Object/Bitcode (`llvm/`), C fixtures, GraalVM CE 25.6.0-elide.6 Native Image, clang 23.1.6, Rust `beta-2026-11-28` (default) and `nightly-2026-10-09` (opt-in), GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-11-hardening-compatibility-design.md`. Read it first; this plan does not repeat its reasoning.

## Global Constraints

- Work in `/build/worktrees/myna/hardening-compat`, branch `feat/hardening-compat`. Do not push, open PRs or file issues; report back instead.
- Never add a `Co-Authored-By` trailer or any AI attribution to commits, PRs, issues or comments.
- Use the pinned tools through `mise`. Run Elide and Native Image builds sequentially within the checkout.
- Generated code for unhardened builds stays byte-identical. Golden outputs under `tests/golden` must not change. A fix that needs otherwise, or needs a Graal change, stops the task and goes back to the user.
- Never weaken a protection to make a test pass. Record the gap in the mode's results instead.
- A mode is reported `enforcing` only if a canary reached `hijacked` under `baseline` and died by signal under the mode. Otherwise `compatible` at most.
- Statuses are exactly `required`, `advisory`, `expected-failure`. An `expected-failure` mode that passes fails the suite.
- Retain evidence under `build/reports/hardening/<mode>/`. Do not commit results.
- Scratch goes in a `mktemp -d` directory; build caches under `/build/caches`.
- Each task ends with `mise run lint` clean for the files it touched and one commit.

## Review Focus

1. **A PAC test on a CPU without PAC passes vacuously.** Expected: the aarch64 run fails loudly when `/proc/cpuinfo` lacks `paca`. Pinned in Task 6.
2. **A canary that crashes for the wrong reason counts as a trap.** Expected: a canary that does not print the marker under `baseline` fails the suite as a broken test. Pinned in Task 6.
3. **`verify-hardening` given Mach-O, a thin archive, or an archive with zero object members.** Expected: reported as unsupported or empty with a non-zero exit, never as passing. Pinned in Task 4.
4. **One unmarked member inside a large archive.** Expected: failure names the archive and that member; the manifest lists it. Pinned in Task 4.
5. **Opt-in nightly set but the wrong `rustc` on `PATH`.** Expected: failure before compiling, naming both versions. Pinned in Task 9.

---

### Task 1: Linux aarch64 `-H:CFI=HW` spike

Decides the status of `cfi-hw` (spec, "Order of work"). Throwaway: nothing from the spike is kept except its findings.

This task needs a pushed branch and a dispatched workflow, so it waits for the user's go-ahead. Tasks 2 to 5 and 7 to 9 do not depend on it and proceed meanwhile; Task 6 needs its result for `cfi-hw`'s status.

**Files:**
- Create (temporary, removed at task end): `.github/workflows/spike.hardening.yml`
- Modify: the spec's Constraints section, with the measured results

- [ ] **Step 1:** Write a `workflow_dispatch` workflow on `ubuntu-24.04-arm` that prints `grep -m1 Features /proc/cpuinfo`, installs the pinned GraalVM with `scripts/setup-graalvm.py`, and for each of `NONE`, `HW`, `SW_NONATIVE`, `SW` builds and runs a hello-world and the `tests/fast` binding image, uploading exit codes, stderr and `llvm-objdump` of `main` as an artifact. Pin actions by SHA as the other workflows do.
- [ ] **Step 2:** Stop and report: running it needs the branch pushed and a workflow dispatched, which needs the user's go-ahead. After the go-ahead and the run, record in the spec: whether the runner reports `paca`, each mode's build and run outcome, and whether `HW` output contains `paciasp`/`autiasp` or `retaa`.
- [ ] **Step 3:** Set `cfi-hw`'s status per the spec's three outcomes. If the failure is in the fork, draft the `elide-dev/graal` issue text for the user and mark the mode `expected-failure`.
- [ ] **Step 4:** Delete the spike workflow. Commit: `docs(hardening): record aarch64 CFI=HW spike results`.

### Task 2: Mode table, harness and the two always-on modes

**Files:**
- Create: `tests/hardening/modes.py`, `tests/hardening_integration.py`, `tests/hardening/smoke.c`
- Modify: `mise.toml` (task `test:hardening`), `scripts/test.sh` (run it after `truffle_integration.py`)

**Interfaces — Produces:**
- `modes.Mode`: frozen dataclass with `name: str`, `platforms: tuple[str, ...]` (values of `support.TARGET`), `native_image: tuple[str, ...]`, `cflags: tuple[str, ...]`, `ldflags: tuple[str, ...]`, `rustflags: tuple[str, ...]`, `status: str`, `claim: str` (`"compatible"` or `"enforcing"`), `issue: str | None`, `marks: str | None` (a `--require` value for Task 4, such as `"cet=shstk+ibt"` or `"pac-ret"`).
- `modes.MODES: tuple[Mode, ...]` holding every row of the spec's mode table, and `modes.for_host() -> list[Mode]`.
- `hardening_integration.build(mode: Mode, work: Path) -> Path` returning the image path, `hardening_integration.record(mode: Mode, key: str, value) -> None` writing `build/reports/hardening/<mode>/results.json`, and `hardening_integration.enforce(mode, passed: bool, detail: str)` applying status rules.

- [ ] **Step 1:** Write failing tests: `test_mode_table_matches_spec` (names equal `{"baseline","cfi-hw","cfi-hw-bti","cfi-sw-nonative","cfi-sw","kcfi","safe-stack","shadow-call-stack","stack-fortify-relro"}`; `cfi-sw.status == "expected-failure"` and `cfi-sw.issue == "elide-dev/graal#336"`; `cfi-sw-nonative.cflags == ("-fcf-protection=full",)` on amd64), `test_expected_failure_that_passes_fails_the_suite`, `test_advisory_failure_is_recorded_not_raised`.
- [ ] **Step 2:** Run `scripts/python.sh tests/hardening_integration.py`; expect import failure.
- [ ] **Step 3:** Implement `modes.py` and the harness. Flags reach Native Image through `native_image.native_flags` in `scripts/native-image-build.py`, the path a consumer's `CFLAGS`/`LDFLAGS` take.
- [ ] **Step 4:** Add `baseline` and `stack-fortify-relro` end to end using `smoke.c` behind a hand-written `@CFunction`: build, run, and for `stack-fortify-relro` three checks: a stack overrun aborts with `stack smashing detected`, a fortified `memcpy` overrun aborts with `buffer overflow detected`, and `llvm-readelf -ld` shows `GNU_RELRO` and `BIND_NOW`. Each overrun must exit 0 under `baseline` built without the flags (the control).
- [ ] **Step 5:** Run the suite; expect PASS on the host. Commit: `test(hardening): mode table, harness, baseline and stack/fortify/relro modes`.

### Task 3: Call-shape fixture

**Files:**
- Create: `tests/hardening/hardening.seam`, `tests/hardening/impl.c`, `tests/hardening/HardeningMain.java`, `tests/hardening/HardeningGuest.java`
- Modify: `tests/hardening_integration.py`

**Interfaces — Produces:** the image accepts one argument naming a shape and prints `<shape>=<value>` then exits 0. Shapes and expected output: `leaf=42`, `transition=42`, `callback=42`, `export=42`, `ownership=42`, `cell-leaf=42`, `cell-transition=42`, `truffle-upcall=42`, `ffm-downcall=42`, `ffm-upcall=42`. `hardening_integration.SHAPES` lists them; `run_shapes(mode, image)` asserts all.

- [ ] **Step 1:** Write the failing test `test_every_shape_runs_under_baseline` asserting each line above.
- [ ] **Step 2:** Write the seam with one declaration per row of the spec's call-shape table, reusing declarations from `tests/fast/fast.seam`, `tests/callbacks`, `tests/truffle` where they give the same shape. Truffle shapes follow `tests/truffle_integration.py`'s way of forcing runtime compilation.
- [ ] **Step 3:** Run; expect PASS for `baseline` and `stack-fortify-relro`. Commit: `test(hardening): fixture covering every border call shape`.

### Task 4: `myna verify-hardening`

**Files:**
- Create: `llvm/hardening.cpp`, `llvm/hardening.h`, `tests/hardening_verify.py`
- Modify: `llvm/main.cpp` (subcommand dispatch; `apply` behavior unchanged), `llvm/CMakeLists.txt`, `src/main/java/dev/elide/myna/cli/Main.java` (dispatch next to `apply` at line 96, same `--llvm-tool` handling), `mise.toml` (`test:llvm` also runs `tests/hardening_verify.py`)

**Interfaces — Produces:**
- CLI: `myna verify-hardening [--require <marks>] [--manifest <path>] [--llvm-tool <path>] <input>...`. `<marks>` is `cet=shstk+ibt`, `cet=ibt`, `cet=shstk`, `pac-ret`, `bti`, or `pac-ret+bti`. Exit 0 when every member of every input carries the required marks (or no `--require`), 1 on a missing mark, 2 on unsupported or malformed input.
- Failure line format, one per offending member: `myna: <input>(<member>): missing <mark>`.
- Manifest JSON: `{"schema": 1, "libraries": [{"name", "sha256", "format", "marks": {"cet": "shstk+ibt"|"ibt"|"shstk"|"none", "aarch64": "pac-ret+bti"|"pac-ret"|"bti"|"none"}, "members": <count>, "unmarked": [{"member", "missing": [..]}], "producers": [..]}]}`. `producers` holds the distinct compiler identification strings read from `.comment` sections and bitcode `llvm.ident`.

- [ ] **Step 1:** Write failing tests in `tests/hardening_verify.py`, building inputs with the pinned clang: `test_marked_object_passes`, `test_unmarked_member_is_named` (archive of one `-fcf-protection=full` object and one without; assert exit 1 and stderr contains `(plain.o): missing ibt`), `test_manifest_lists_marks_and_unmarked_members`, `test_bitcode_member_reads_module_flags`, `test_report_only_without_require_exits_zero`, `test_macho_thin_archive_and_empty_archive_exit_two`, `test_aarch64_pac_and_bti_bits` (cross-compiled with `--target=aarch64-linux-gnu -mbranch-protection=standard`).
- [ ] **Step 2:** Run `scripts/python.sh tests/hardening_verify.py`; expect failure: unknown subcommand.
- [ ] **Step 3:** Implement in `llvm/hardening.cpp`: `Error verifyHardening(ArrayRef<std::string> Inputs, StringRef Require, StringRef ManifestPath)`. ELF marks come from `GNU_PROPERTY_X86_FEATURE_1_AND` (IBT, SHSTK) and `GNU_PROPERTY_AARCH64_FEATURE_1_AND` (BTI, PAC) in `.note.gnu.property`; bitcode marks from module flags `cf-protection-branch`, `cf-protection-return`, `branch-target-enforcement`, `sign-return-address`. An archive or executable's mark is the intersection over members.
- [ ] **Step 4:** Add Java dispatch and a CLI unit test beside the existing `apply` tests asserting argument forwarding and exit-code passthrough.
- [ ] **Step 5:** Run `mise run test:llvm` and the JVM tests; expect PASS. Commit: `feat(cli): verify-hardening checks protection marks and writes a manifest`.

### Task 5: Software CFI modes

**Files:** Modify `tests/hardening_integration.py`.

**Interfaces — Consumes:** `Mode.marks`, `run_shapes`, `verify-hardening`. **Produces:** `check_marks(mode, link_inputs) -> None`, `address_taken_functions(obj: Path) -> list[str]`.

- [ ] **Step 1:** Write failing tests: `test_cfi_sw_nonative_runs_every_shape`; `test_generated_native_code_carries_cet_marks` (`verify-hardening --require cet=shstk+ibt` over the objects built from `impl.c` and generated `seam-jni.c` exits 0); `test_address_taken_functions_start_with_endbr64` (every function whose address is taken in those objects, including each callback target, disassembles to `endbr64` first); `test_cfi_sw_fails_as_recorded` (exit 133 at startup; if it instead passes, the suite fails with a message to update `modes.py` and graal#336).
- [ ] **Step 2:** Implement. Link with `-z cet-report=warning`, save the linker's warnings to `build/reports/hardening/<mode>/cet-report.txt`, and record which non-Myna objects lack marks.
- [ ] **Step 3:** Run on amd64; expect PASS. If a Myna-generated object lacks a mark or a landing instruction, that is a goal-5 fix: find the cause, fix it without changing unhardened output, and add the regression test here. Commit: `test(hardening): software CFI modes with CET marks`.

### Task 6: Canaries, `cfi-hw`, advisory modes and evidence

**Files:**
- Create: `tests/hardening/canary.c`
- Modify: `tests/hardening/hardening.seam` (two leaf imports: `canary_native_frame`, `canary_java_frame`), `tests/hardening/HardeningMain.java`, `tests/hardening_integration.py`

**Interfaces — Produces:** image arguments `canary-native` and `canary-java`; `hijacked()` prints `HIJACKED` and calls `_exit(0)`. `check_canary(mode, image, name)` returns `"enforcing"` or raises.

- [ ] **Step 1:** Write failing tests: `test_canaries_reach_hijacked_under_baseline` (stdout `HIJACKED`, exit 0, for both); `test_canary_broken_control_fails_the_suite` (a canary stubbed to not reach the marker raises `AssertionError("broken canary")`, not a pass); `test_pac_requires_cpu_support` (on aarch64 with no `paca` in `/proc/cpuinfo`, the suite fails with `CPU lacks pointer authentication`); `test_cfi_hw_traps_both_canaries` (death by signal, no `HIJACKED`); `test_cfi_hw_code_signs_returns` (binding methods and `impl.c` functions contain `paciasp`+`autiasp` or `retaa`, using `disassembly()` from `tests/native_image_integration.py`).
- [ ] **Step 2:** Implement `canary.c`. `canary_native_frame` overwrites its own saved return address with `&hijacked`. `canary_java_frame` walks to its caller's frame and overwrites that frame's saved return address. Locating the Java frame's slot is architecture-specific and left to you: establish it from the disassembly of the calling binding method under `baseline`, and assert the slot's old value lies inside the image's text before overwriting, so a wrong guess fails as a broken canary.
- [ ] **Step 3:** Add `cfi-hw` (status from Task 1), `cfi-hw-bti`, `shadow-call-stack`, `kcfi`, `safe-stack`, and macOS `cfi-hw`, each building, running shapes, running canaries where the spec assigns them, and calling `check_marks`. Forward-edge canary for `kcfi`, `cfi-hw-bti` and the software modes: an indirect call through a pointer to mid-function code. Advisory outcomes are recorded with stderr and disassembly.
- [ ] **Step 4:** Write per-mode evidence: disassembly of binding methods, `impl.c` functions and one Truffle-compiled path; `.note.gnu.property` of the binary and inputs; exact command lines.
- [ ] **Step 5:** Run on amd64 (aarch64 modes print a skip notice). Commit: `test(hardening): canaries, hardware CFI mode and advisory modes`.

### Task 7: `myna apply` preserves protection

**Files:** Modify `tests/llvm_integration.py`.

- [ ] **Step 1:** Add `test_apply_preserves_branch_protection`, `test_apply_preserves_cf_protection`, `test_apply_preserves_kcfi`: compile a caller with `-mbranch-protection=standard` (aarch64 target), `-fcf-protection=full`, `-fsanitize=kcfi`; apply contracts; assert with `llvm-dis` that function attributes (`branch-target-enforcement`, `sign-return-address`), module flags (`cf-protection-branch`, `cf-protection-return`, `kcfi`), `!kcfi_type` metadata and `"kcfi"` operand bundles on annotated call sites are identical before and after, and that `verify-hardening` reports the same marks for input and output.
- [ ] **Step 2:** Run `mise run test:llvm`. If a test fails, fix `llvm/main.cpp` so the rewrite keeps them. Commit: `test(llvm): apply keeps control-flow protection attributes and flags`.

### Task 8: Generated-code rules

**Files:** Create `tests/test_generated_code_rules.py`. Modify `scripts/test.sh` (run it with the other `unittest discover` tests).

- [ ] **Step 1:** Write tests over every file under `tests/golden`: `test_no_assembly_outputs` (no `.S`/`.s`/`.asm`; no `asm!`, `global_asm!`, `__asm__`, `naked`); `test_no_protection_overrides` (no `#pragma` touching `cf-protection`/`branch-protection`, no `nocf_check`, `no_sanitize`, `#![no_sanitize`); `test_no_custom_control_flow` (no `setjmp`, `longjmp`, `sigaltstack`, `makecontext`, `swapcontext`, `__builtin_return_address`, `__builtin_frame_address`, `catch_unwind`); `test_ffm_stubs_come_from_svm` (generated Java obtains downcalls and upcalls only via `Linker.nativeLinker()`).
- [ ] **Step 2:** Add `test_scan_detects_a_violation`: each scan fails on a synthetic file containing its construct.
- [ ] **Step 3:** Run; expect PASS. Commit: `test: tripwires for generated-code hardening rules`.

### Task 9: Opt-in nightly Rust

**Files:**
- Create: `tools/rust-nightly.json`, `scripts/rust-hardened.sh`, `tests/hardening/callback.rs`
- Modify: `tests/test_build_policy.py`, `tests/hardening_integration.py`

**Interfaces — Produces:**
- `tools/rust-nightly.json`: `{"channel": "nightly-2026-10-09", "release": "1.101.0-nightly", "commit": "<hash from rustc -vV>", "llvm": "23.1.3", "source": "elide-dev/runtime rust-toolchain.toml; proposed in elide-dev/toolchain#74"}`.
- `scripts/rust-hardened.sh <rustc|cargo> args...`: with `MYNA_RUST_HARDENED=1`, verifies `rustc -vV` against the pin and runs the tool on the pinned nightly; mismatch exits 1 printing `expected <pin commit>, found <actual commit>`. Without the variable it exits 3 printing `Rust hardening not enabled (set MYNA_RUST_HARDENED=1)`.

- [ ] **Step 1:** Failing policy tests: `test_rust_nightly_pin_shape` (keys above), `test_rust_nightly_llvm_major_matches_pinned_llvm`, `test_rust_hardened_rejects_mismatched_rustc` (a fake `rustc` on `PATH` reporting another commit; assert exit 1 and both hashes in stderr), `test_rust_hardened_is_opt_in` (exit 3 without the variable).
- [ ] **Step 2:** Implement the pin file and script.
- [ ] **Step 3:** In the suite, when `MYNA_RUST_HARDENED=1`: build `callback.rs` (an `extern "C"` callback passed to the fixture's callback import) with the mode's `rustflags` and `-Zbuild-std` under `cfi-sw-nonative` (`-Zcf-protection=full`), `cfi-hw` (`-Zbranch-protection=pac-ret`) and `kcfi`; run the `callback` shape through it; run `check_marks` over the Rust archive including the rebuilt standard library; assert the callback starts with `endbr64` on amd64. Record `rust: "not built"` otherwise. Rust results are advisory.
- [ ] **Step 4:** Run with and without the variable. Commit: `test(hardening): opt-in nightly Rust profile pinned to nightly-2026-10-09`.

### Task 10: CI and the advisory full-suite switch

**Files:**
- Create: `.github/workflows/check.hardening.yml`
- Modify: `.github/workflows/on.pr.yml`, `on.queue.yml`, `on.push.yml` (call it when `full` is true, like `check.native.yml`); `tests/support.py` (`native_image()` appends the selected mode's options when `MYNA_HARDENING_MODE` is set); `mise.toml` (task `test:hardening-full`); `tests/test_ci_changes.py` if it enumerates workflows

- [ ] **Step 1:** Failing test `test_hardening_mode_env_adds_native_image_options` in `tests/test_build_policy.py`: with `MYNA_HARDENING_MODE=cfi-sw-nonative`, the argument list built by `support.native_image` contains `-H:CFI=SW_NONATIVE`; unset, it is unchanged; an unknown name raises.
- [ ] **Step 2:** Implement the switch and `test:hardening-full` (runs `tests/native_image_integration.py` and `tests/truffle_integration.py`; description says advisory).
- [ ] **Step 3:** Write the workflow: jobs on `ubuntu-24.04`, `ubuntu-24.04-arm` and `macos-15`, each running `mise run test:hardening` and uploading `build/reports/hardening` as an artifact. Follow `check.native.yml` for pins, `harden-runner`, permissions (`contents: read`) and timeouts. Do not touch rulesets.
- [ ] **Step 4:** `mise exec -- actionlint`; expect clean. Commit: `ci: change-filtered hardening workflow with a Linux aarch64 job`.

### Task 11: Documentation

**Files:**
- Create: `docs/hardening.md`, `scripts/hardening-matrix.py`
- Modify: `scripts/check-hygiene.py`, `SECURITY.md`, `AGENTS.md`, `README.md` (one link), `docs/superpowers/specs/2026-12-11-hardening-compatibility-design.md` (final statuses)

- [ ] **Step 1:** Failing test in the hygiene tests: `docs/hardening.md` between `<!-- matrix:begin -->` and `<!-- matrix:end -->` must equal `scripts/hardening-matrix.py`'s output from `tests/hardening/modes.py` (columns: mode, platform, status, claim, known gaps with issue links).
- [ ] **Step 2:** Write the generator and the document: what each mode is; the matrix; how a consumer switches each mode on; `verify-hardening` and the manifest with one worked example; the opt-in nightly and its alignment requirement; the generated-code rules; what Myna does not protect, including that `-H:CFI=HW` is return-address signing only and that the `SW_NONATIVE` executable carries no CET property note today.
- [ ] **Step 3:** One paragraph each in `SECURITY.md` and `AGENTS.md` pointing at the document and stating the rules from Task 8.
- [ ] **Step 4:** `python3 scripts/check-hygiene.py` and `mise run lint`; expect clean. Commit: `docs: hardening support matrix and consumer guide`.
