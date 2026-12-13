# Design: sharing constants across seams with `include`

Issue: elide-dev/myna#159, item 1 (the cross-seam half; the standalone half shipped in 0.21.0 as
`generate --constants-only PACKAGE`, #184).

## Why

Several seams of one consumer share constants. TruffleData's JSON and YAML seams both sit on one tape
layer with the same stream statuses, typed-plan kinds and tape flags. Today each seam declares them
again, and C++ `static_assert`s plus Java tests keep the copies aligned. The goal is one declaration,
used by every seam that needs it and by the pure-Java tape layer.

## Goals, non-goals, anti-goals

- Goal: declare shared `const`, `enum` and `flags` once, in their own seam, and use them from other
  seams without copying.
- Goal: the shared seam is an ordinary seam, so `--constants-only PACKAGE` generates the
  dependency-free Java class for pure-Java consumers from the same file.
- Non-goal: one shared generated type across seams. Each seam still emits its own copy
  (`JsonConstants.Status`, `YamlConstants.Status`), with identical values.
- Non-goal: sharing structs, imports, callbacks, resources or formats.
- Anti-goal: hidden inputs. Nothing is included implicitly, and output never records an input path.

## Approaches

- **A. Explicit `include` of a constants-only seam (chosen).** Its declarations join the including
  seam as if written there. One parser directive and path resolution; no generator or backend
  change; every seam stays self-contained for ABI and fingerprints.
- B. Cross-seam references (`tape.Status`) with a single shared generated class. Rejected: every
  backend would need cross-module imports, fingerprints would chain, and seams would gain a build
  order. The single shared type is the only gain, and consumers compare values, not Java types.
- C. A consistency check across seams with no DSL change. Rejected: removes the hand-written checks
  but keeps every declaration duplicated.

Sam picked A.

## Design

**Syntax.** `include PATH` is a top-level directive after `module`, outside any block. Declaration
order stays free: an included enum may be used by a field or parameter declared before or after the
`include` line.

**The included file** is a complete seam: a `module` line, then only `const`, `enum` and `flags`
declarations (comments and blank lines allowed). Its module name, target and options are not
merged; only its declarations are. Anything else in it (an import, a struct, another `include`) is a
parse error naming the included file and its line.

**Paths.** `PATH` is relative to the directory of the file that contains the `include` line.
Absolute paths are rejected, so descriptors stay relocatable. The same file may be included only
once per seam. Includes do not nest (v1).

**Merging.** The included file is parsed on its own, and its constants, enums and flag sets are
appended to the including seam's. Validation then runs on the result exactly as today, so a name
declared both in the seam and in the included file is the existing duplicate-name error.

**Errors** in the included file carry its path relative to the including file plus its own line
number (`tape.seam: line 7: ...`), so no line mapping is needed.

**Output and fingerprint.** Canonical `seam.json` already sorts constants, enums and flags by name
and records no input paths, so a seam that includes the shared file has the same `seam.json`, the
same fingerprint and the same generated sources as one that declares the same items inline. Drift
in the shared file changes every including seam's fingerprint, which is the alignment check the
hand-written asserts provide today.

**API and CLI.** `Dsl.parse(String)` stays and rejects `include` (it has no file to resolve against,
so it says to parse from a path). A new `Dsl.parse(Path)` reads the file and resolves includes. The
CLI's `generate` and `validate` (including `--check`, `--targets` and `--constants-only`) parse from
the path. `--check` regenerates from that parse, so a change to the shared file makes the check of
every including seam fail until it is regenerated.

## Tests

- A seam that includes the shared file and one that declares the same items inline produce equal
  `seam.json`, fingerprints and outputs.
- An included enum used by a field declared before the `include` line.
- Rejections, each with file and line: missing file, absolute path, the same file twice, nested
  `include`, an import or struct in the included file, `include` inside a block, `include` from
  `Dsl.parse(String)`, a duplicate name between the seam and the included file.
- CLI: `generate` and `validate` through an include, `--check` failing after the shared file
  changes, and `--constants-only` on the shared seam compiled with a plain JDK.

## Left to the builder

- Exact error message wording, following the parser's existing style.
- Where in `Dsl` the merge happens and how `Dsl.parse(Path)` shares code with `Dsl.parse(String)`.
- The documentation: a section in `docs/dsl.md` beside "Standalone Java constants", replacing the
  "There are no implicit includes" sentence with one that says includes are explicit only, and a
  release note.
