# myna-dyncall

This workspace crate provides scalar call plans and C object layout for
64-bit little-endian targets. The caller classifies each signature once,
then calls `Plan::marshal` with raw argument bits and a reusable `Frame`.
The low bits of each input carry its value. Floating-point inputs and
results use their IEEE bit patterns. A host must select a compatible
precompiled call site and enforce its own transition contract.

`Layout` computes size, alignment and bit offsets for structs, unions,
arrays, scalars and long double. It supports natural alignment, pragma
pack limits and ABI-specific bitfield placement. Bitfields are layout
information only.

## Aggregate classification

`aggregate::Signature::classify` describes fixed C prototypes. Build
`aggregate::Type` values from the inside out. Its `record` constructor
takes the ABI, struct or union kind, member types and optional pack value.
Use `array` for a field of fixed length. At a C parameter boundary an
array decays to a pointer.

The result identifies register pieces, stack offsets, indirect copies,
hidden result pointers and x87 returns. System V tries both register
banks together and rolls back if either one runs out. AArch64 uses
separate homogeneous floating-point aggregate rules and reserves x8 for
indirect results. Windows x64 uses positional slots and caller-owned
copies for records outside the 1, 2, 4 and 8-byte classes.

This classification API has no wire encoding or executable aggregate
call path yet. Supplying initialized object storage, copying indirect
arguments and collecting multi-register results remain work for the
caller. With the pinned toolchain, `cargo test -p myna-dyncall` checks
front-end carrier choices against Clang LLVM IR on five target triples.
Separate tests cover register exhaustion and stack offsets.

## MDC version 1

`Plan::encode()` writes a 12-byte header and a four-byte move for each
argument in declaration order. Each field below occupies one unsigned byte.
The descriptor contains no host addresses.

| Byte | Meaning |
| --- | --- |
| 0–3 | ASCII `MDC` followed by binary version 1 |
| 4 | ABI. 0 System V x86-64, 1 Linux AAPCS64, 2 Apple arm64, 3 Windows x64 |
| 5 | Stack capacity K in words. 0, 8 or 32 |
| 6 | Windows positional FP mask, bit 0 for the first slot |
| 7 | Windows FP slots that also need GP copies |
| 8 | Number of named arguments for a variadic prototype (1–254), or 255 for a fixed prototype |
| 9 | Argument count (0–255) |
| 10 | Result type |
| 11 | Reserved zero |

A named count equal to the argument count encodes a variadic call with
no trailing arguments. Keep that count even when the tail is empty.
Using 255 would change how Windows x64 passes a named floating-point
argument. The [named double fixture](tests/named-double.tsv) covers
both encodings for each ABI.

Each move consists of a type code, a bank, an index and a reserved zero.
Banks 0 and 1 select GP and FP registers. Bank 2 selects both registers of
a Windows positional slot. Bank 3 selects a byte offset from the first
stack argument, excluding Windows shadow space. Register indices start
at zero. Apple arm64 packs named stack arguments by natural width and
starts the variadic tail in a fresh eight-byte slot. Other ABIs use whole
words for stack arguments.

| Type | Code |
| --- | --- |
| Void result | 0 |
| Signed and unsigned 8-bit | 1, 2 |
| Signed and unsigned 16-bit | 3, 4 |
| Signed and unsigned 32-bit | 5, 6 |
| Signed and unsigned 64-bit | 7, 8 |
| Pointer | 9 |
| Binary32 and binary64 | 10, 11 |

Small integer register values use sign or zero extension according to
type. The result comes from FP register 0 for floating types or GP
register 0 for integers and pointers. Variadic arguments require default
C promotions first. On Windows any variadic FP argument in positions
zero through three requires both register copies, including named
arguments. A call site unable to perform these copies must reject plans
with a nonzero duplicate mask.

## Conformance

`mise run test:rust` exercises the planner, layout engine and Clang
layout oracle. The [ABI probes](../../tests/dyncall/README.md) run Rust
frames through Native Image and compare them to typed C calls.
