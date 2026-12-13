# Constants include Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let a seam `include` a constants-only seam so shared `const`/`enum`/`flags` are declared once.

**Architecture:** `Dsl` gains a path-aware parse. An `include PATH` line parses the named file in
"included" mode (which accepts only `module`, `const`, `enum`/`flags` blocks and their lines) and
appends its constants, enums and flag sets to the including seam's lists. Nothing downstream
changes: validation, canonical JSON, fingerprints and every backend see an ordinary `Module`.

**Tech Stack:** Java 25, JUnit 5, Elide build (`mise run test:jvm`).

**Spec:** `docs/superpowers/specs/2026-12-12-constants-include-design.md`

## Global Constraints

- `include PATH` is top-level, after `module`, outside any block.
- `PATH` is relative to the including file's directory; absolute paths are rejected.
- The same file may be included once per seam; includes do not nest.
- The included file is a full seam (`module` line) holding only `const`, `enum` and `flags`.
- `Dsl.parse(String)` keeps working and rejects `include`.
- No input path may reach any output; `seam.json`, fingerprints and generated files for an included
  seam equal those of the same declarations written inline.
- No `tests/golden` change. Run Elide builds sequentially in this checkout.
- Commits signed; no AI attribution in any commit, PR or comment.

## Review Focus

- An included file whose module `target=` differs from the including seam's: ignored (only
  declarations merge); pin with a test that includes a file targeting another triple.
- A path that resolves to the including file itself (`include self.seam`): rejected, as nesting,
  not a stack overflow; pin with a test.
- Two spellings of one file (`include tape.seam` and `include ./tape.seam`): one file, rejected as
  included twice; compare normalized absolute paths.
- An `include` before `module`: the existing "missing module" style error, with its line.
- CRLF line endings and comments in the included file parse as in any seam; covered by writing the
  shared file with `\r\n` in one test.

---

### Task 1: Parse `include` in `Dsl`

**Files:**
- Modify: `src/main/java/dev/elide/myna/frontend/Dsl.java`
- Test: `src/test/java/dev/elide/myna/IncludeTest.java` (create)

**Interfaces:**
- Produces: `public static Module Dsl.parse(java.nio.file.Path file) throws java.io.IOException`:
  reads the file (UTF-8) and resolves `include` against `file.getParent()`.
- Keeps: `public static Module Dsl.parse(String source)`, unchanged for callers, rejecting `include`.

- [ ] **Step 1: Write the failing tests** in `IncludeTest` (`@TempDir Path dir`). A helper writes
  `tape.seam`:

  ```
  module tape target=x86_64-unknown-linux-gnu
  const TAPE_VERSION type=u32 value=3
  enum Status type=u8
    value ok = 0
    value retry = 2
  end
  flags TapeFlags type=u32
    bit interned = 0
  end
  ```

  and a seam `json.seam` (`module json target=x86_64-unknown-linux-gnu`, `include tape.seam`, and a
  `struct Result size=4 align=4` with `field status type=u8 offset=0 enum=Status` declared
  **before** the `include` line). Tests:
  - `includedDeclarationsMatchInline`: `SeamJson.canonical(Dsl.parse(json))` equals the canonical
    JSON of the same seam with the three declarations pasted inline, and so do
    `SeamJson.fingerprint(m)` and `Generator.generate(m, true, new Fingerprint(m), false)` maps
    (`dev.elide.myna.Generator`, `dev.elide.myna.serialize.Fingerprint`).
  - `includedTargetAndNameAreIgnored`: the shared file declares `target=aarch64-apple-darwin` and
    another module name; the including seam's name and target are kept.
  - `crlfAndCommentsInIncludedFile`: the shared file written with `\r\n` and a `# comment` parses.
  - `rejections` (parameterized; assert the message contains the text):
    - missing file → `include tape2.seam: cannot read`
    - absolute path → `include path must be relative`
    - same file twice, also via `./tape.seam` → `tape.seam is already included`
    - nested include in the shared file → `includes do not nest`
    - self include → `includes do not nest`
    - `import`/`struct`/`opaque` in the shared file → `an included seam holds only const, enum and flags`
    - `include` inside a block → `expected include PATH outside a block`
    - `include` before `module` → `missing module`
    - `Dsl.parse(String)` with `include` → `include needs a file: parse the seam from its path`
    - a name declared in both → the validator's existing duplicate-name message, via
      `Validator.validate(Dsl.parse(json), true)`
  - Errors from inside the shared file name it and its line: the message contains
    `tape.seam: line 3:` for a bad line 3.

- [ ] **Step 2: Run to verify they fail**

  Run: `mise run test:jvm` — Expected: `IncludeTest` fails to compile (`Dsl.parse(Path)` missing).

- [ ] **Step 3: Implement.** Move the body of `parse(String)` into
  `private static Module parse(String source, Path base, boolean included)`; `parse(String)` calls
  it with `(source, null, false)`, `parse(Path)` with `(Files.readString(file), file.getParent()
  normalized to absolute, false)`. Add `case "include"`: require `name != null` (else
  `missing module`), `header == null && words.length == 2`, `base != null`, `!included`; resolve,
  reject absolute paths, track a `Set<Path>` of normalized absolute paths of files already included
  (a self include needs no entry: the including file contains an `include` line, so parsing it in
  included mode hits the nesting error); read with `cannot read` on
  `IOException`; parse with `(text, null, true)`, wrapping its exception as
  `<PATH as written>: <message>`; `addAll` its `constants()`, `enums()`, `flagSets()`. In included
  mode, any directive other than `module`, `const`, `enum`, `flags`, `value`, `bit`, `range`,
  `end` fails with the only-const message. The existing `line N:` wrapper adds the including line.

- [ ] **Step 4: Run to verify they pass**

  Run: `mise run test:jvm` — Expected: all tests pass and the coverage gates hold.

- [ ] **Step 5: Commit** `feat(dsl): include a constants-only seam` with `Refs #159`.

### Task 2: CLI parses from the path

**Files:**
- Modify: `src/main/java/dev/elide/myna/cli/Main.java:139` (`Module module = Dsl.parse(Files.readString(input));`)
- Test: `src/test/java/dev/elide/myna/CliTest.java`

**Interfaces:**
- Consumes: `Dsl.parse(Path)` from Task 1.

- [ ] **Step 1: Write the failing tests** in `CliTest`, writing `tape.seam` and `json.seam` (as in
  Task 1) under `temp`:
  - `includeThroughGenerateAndValidate`: `validate json.seam` exits 0; `generate json.seam --out
    out` exits 0 and `out/seam.json` contains `"TAPE_VERSION"` and no `tape.seam` text anywhere
    under `out`.
  - `checkFailsWhenTheSharedSeamChanges`: after `generate`, `generate ... --check` exits 0; change
    `value retry = 2` to `3` in `tape.seam`; `--check` exits non-zero.
  - `sharedSeamGeneratesStandaloneConstants`: `generate tape.seam --out c --constants-only
    shared.tape` exits 0 and the class compiles and runs with a plain JDK, as
    `standaloneConstantsCompileWithoutBindings` does (reuse its compile-and-run pattern; extract a
    private helper if both tests need it).

- [ ] **Step 2: Run to verify they fail** — `mise run test:jvm`; Expected: the include tests fail
  with `include needs a file`.

- [ ] **Step 3: Implement:** replace `Dsl.parse(Files.readString(input))` with `Dsl.parse(input)`.

- [ ] **Step 4: Run to verify they pass** — `mise run test:jvm`; Expected: pass, gates hold.

- [ ] **Step 5: Commit** `feat(cli): resolve includes from the seam's path` with `Refs #159`.

### Task 3: Document it

**Files:**
- Modify: `docs/dsl.md` (line 3, and a new `### Shared constants` after `### Standalone Java constants`)

- [ ] **Step 1:** Line 3: replace "There are no implicit includes, substitutions, or executable
  expressions." with "Includes are explicit only (`include`, below); there are no substitutions or
  executable expressions."
- [ ] **Step 2:** Add `### Shared constants` covering: syntax, the included file's rules, relative
  paths, no nesting, once per seam, that output and fingerprint equal the inline form, that a shared
  file change changes every including seam's fingerprint, and the pairing with `--constants-only`
  for pure-Java consumers. Show the `tape.seam`/`json.seam` example.
- [ ] **Step 3:** Run `python3 scripts/check-hygiene.py` and `mise run check:style`; Expected: both
  pass.
- [ ] **Step 4: Commit** `docs: shared constants through include` with `Refs #159`.

The release note is written at release time with the others.
