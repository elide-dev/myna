# Arena snapshots and discriminated sum-tables

A descriptor can declare `snapshot` and `table` blocks for frozen, indexed arenas shared across Rust, Java 25,
and GraalVM Native Image. Each table stores fixed-stride, 8-byte-aligned rows, so reading row `i` is a constant-time
offset calculation (`table_start + i * stride`) without scanning an offset directory. A table with `variant` clauses
is a discriminated sum-table: its rows share common header columns followed by a tagged union of variant columns,
with generated exhaustive tag enums and typed variant cursors. Writers support forward and cyclic row references
through `reserve` and `put`, and can merge independently built worker shards while relocating string and row IDs.

Choose the representation that matches how consumers build and traverse the data:

- **Arena snapshots (`snapshot` / `table`)**: random-access tables and discriminated sum-tables, forward or cyclic
  references (such as symbols and expressions referencing each other), worker-parallel shard merging, and zero-copy
  borrowed cursors over `byte[]`, `MemorySegment`, SubstrateVM `Pointer`, and Rust slices.
- **[Persisted formats](formats.md) (`family` / `format` / `node`)**: canonical, deduplicated DAGs of variable-length
  nodes in topological post-order, where equal `interned` subtrees collapse to one node.
- **[Value tape](values.md) (`myna-values`)**: schemaless Serde or JSON-like values passed across a single call.

## Example

From [`tests/snapshots/hir.seam`](../tests/snapshots/hir.seam), abbreviated:

```text
enum BinOp type=u8
  value add = 1
  value sub = 2
  value mul = 3
end

flags Modifiers type=u16
  bit exported = 0
  bit inline_fn = 1
  bit suspend_fn = 2
end

snapshot Hir version=1 magic=0x31524948 pinned=6f8b765ea7a81dc3 svm=true
  limit max_bytes=65536
  limit max_rows=256
  limit max_strings=64
  header api_level
  root ModuleUnit,Expr
end

table ModuleUnit snapshot=Hir
  string name
  rows symbols table=Symbol max=64
end

table Symbol snapshot=Hir
  string name
  string doc optional=true
  field modifiers type=u16 flags=Modifiers
  row body table=Expr optional=true
  rows overloads table=Symbol max=16
  list line_table type=u32 max=64
  field metadata type=bytes max=128
end

table Expr snapshot=Hir
  field span_start type=u32
  field span_end type=u32
  variant IntLit tag=0
    field value type=i64
    field hex_literal type=bool
  variant StrLit tag=1
    string text
  variant Binary tag=2
    field op type=u8 enum=BinOp
    row lhs table=Expr
    row rhs table=Expr
  variant Call tag=3
    row callee table=Symbol
    rows args table=Expr max=16
    list weights type=f64 max=8
end
```

## Declarations

Blocks are top-level declarations in the module:

- `snapshot NAME version=N magic=M [pinned=HEX16] [draft=true] [svm=true|false] … end`. `version` is a positive
  `u32`. `magic` is a `u32`, unique among the module's snapshots and persisted formats. Body lines:
  - `limit KEY=VALUE`, one per line. All three are required: `max_bytes` (48 to 2147483639), `max_rows`
    (1 to 2147483647), and `max_strings` (0 to 2147483647).
  - `header NAME`: optional (at most one). Names a `u32` header word checked by a caller predicate during validation.
  - `root TABLE[,TABLE…]`: required. Lists the tables of this snapshot allowed as the frame root.
  - `svm=true|false`: controls whether `<Name>NativeSnapshot.java` (`org.graalvm.word.Pointer` view) is generated.
    When omitted, `<Name>NativeSnapshot.java` is generated whenever the module also declares native call-boundary
    items, and omitted for standalone data-only modules so generated Java compiles on plain JDK 25 without GraalVM
    SDK jars.
- `table NAME snapshot=S … end`. Declares a table owned by snapshot `S`:
  - Without `variant` lines, the table is a **plain record table** and must declare at least one column.
  - With one or more `variant V tag=T` sections (`0 <= T <= 65535`, unique within the table), the table is a
    **discriminated sum-table**. Columns before the first `variant` are common columns present on every row of the
    table; columns after `variant V tag=T` belong only to variant `V` (which may have zero variant-specific columns).

Columns of a table or variant:

| Line | Row slot | Meaning |
|---|---|---|
| `field NAME type=T [enum=E \| flags=G]` | width of `T` | Fixed scalar: `u8 i8 u16 i16 u32 i32 u64 i64 f32 f64 bool`. |
| `string NAME [optional=true]` | `u32` (4 B) | Deduplicated UTF-8 string-table ID (`0xFFFFFFFF` when absent). |
| `row NAME table=T [optional=true]` | `u32` (4 B) | Zero-based row index in table `T` of the same snapshot (`0xFFFFFFFF` when absent). |
| `field NAME type=bytes [max=N]` | `(u32, u32)` (8 B) | `(byte_offset, byte_len)` slice in the blob pool. |
| `rows NAME table=T [max=N]` | `(u32, u32)` (8 B) | `(elem_offset, count)` slice of `u32` row indices in the row-reference pool. |
| `list NAME type=T [max=N]` | `(u32, u32)` (8 B) | `(byte_offset, count)` naturally aligned slice of non-`bool` scalars in the blob pool. |

Enums and flag sets are **closed** in snapshots, matching persisted formats: writers and readers reject unlisted
enum values, undeclared flag bits, and boolean bytes outside `{0, 1}`. `usize`, `isize`, `char`, and pointers are
rejected in snapshot tables so 32-bit (`wasm32-unknown-unknown`) and 64-bit targets share the exact same byte layout
and fingerprint.

## Wire format

All integers are little-endian. Every section and every encoded frame is padded to an **8-byte boundary** with zero
bytes (`WIRE_RULES = 1`). A frame consists of:

`header (48 B) | directory (8 * table_count B) | strings | row_refs | blobs | table_0 | … | table_{k-1}`

| Offset | Type | Field |
|---:|---|---|
| 0 | `u32` | `magic` |
| 4 | `u32` | `version` |
| 8 | `u64` | `fingerprint` (first 8 bytes of the layout SHA-256, little-endian) |
| 16 | `u32` | `header_word` (`0` when no `header` is declared) |
| 20 | `u32` | `root_table` (index into sorted tables) |
| 24 | `u32` | `root_row` (zero-based row index in `root_table`) |
| 28 | `u32` | `string_count` |
| 32 | `u32` | `string_bytes` |
| 36 | `u32` | `ref_count` (`u32` entries in `row_refs`) |
| 40 | `u32` | `blob_bytes` (unpadded byte length of `blobs`) |
| 44 | `u32` | `table_count` |

- **Table directory**: `table_count` entries sorted canonically by table name, each `u32 row_count` followed by
  `u32 reserved = 0`.
- **Strings**: `u32 ends[string_count]` (cumulative UTF-8 end offsets) followed by `u8 utf8[string_bytes]`,
  zero-padded to 8 bytes.
- **Row-reference pool**: `u32 refs[ref_count]`, zero-padded to 8 bytes. Non-empty `rows` slices occupy
  non-overlapping ranges in ascending table, row, and column order.
- **Blob pool**: `u8 blobs[blob_bytes]`, zero-padded to 8 bytes. Non-empty `list` slices start at a byte offset
  aligned to the element scalar width (`1`, `2`, `4`, or `8`).
- **Row tables**: for each table `t` in sorted order, `row_count[t] * stride[t]` bytes:
  - A plain table lays out its `common` columns starting at byte `0`.
  - A sum-table starts each row with `u16 tag` at byte `0` and `u16 reserved = 0` at byte `2`, followed by its
    `common` columns starting at byte `4`, and each variant's columns starting at `common_end`.
  - Within a column list, each column is aligned to its natural slot alignment (`1`, `2`, `4`, or `8` for scalars;
    `4` for `string`, `row`, `bytes`, `rows`, and `list` descriptors). Alignment gaps and trailing bytes between a
    variant's end and `stride` (which is at least 8 and a multiple of 8) must be zero.

## Validation

Validation runs in a single linear pass over the header, directory, string table, pool padding, and every table row
before handing out a view. No untrusted input can cause out-of-bounds reads, recursion, or unbounded allocation.
Validation failures report `(kind, offset, row)` where `row` is `None` in Rust and `-1` in Java outside a table row:

| Class | Kinds |
|---|---|
| `Incompatible` | `BadMagic`, `BadVersion`, `BadFingerprint`, `HeaderRejected` |
| `Limit` | `TooLarge`, `TooManyStrings`, `TooManyRows`, `FieldTooLong` |
| `Corrupt` | `Truncated`, `BadHeader`, `BadLength`, `BadRoot`, `BadStringTable`, `BadUtf8`, `BadPool`, `BadTag`, `BadRow`, `BadValue`, `BadString`, `BadRef` |

Writer validation reports `WriteErrorKind` (Java `WRITE_ERR_*`): `TooLarge`, `TooManyStrings`, `TooManyRows`,
`FieldTooLong`, `BadValue`, `BadString`, `BadRef`, `UnfilledReservation`, and `AlreadyPopulated`.

## Versioning and the layout fingerprint

Every snapshot frame carries a 64-bit layout fingerprint computed from canonical layout JSON:

- **Hashed**: `WIRE_RULES`, `magic`, `version`, whether `header` is declared, sorted root table indices, sorted
  table layouts (`sum`, `stride`, common column kinds/offsets/scalars/nullability/`max=`/target table indices,
  sorted variant `tag`/`end`/columns), and referenced enum value sets and flag masks.
- **Not hashed**: snapshot, table, variant, column, enum, flag, and header names; `max_bytes`, `max_rows`, and
  `max_strings`; `svm=`; target triple; and generator version.

Renaming a table, variant, or column, raising a resource limit, or generating for `wasm32-unknown-unknown` leaves
existing encoded frames valid. As with persisted formats, a snapshot must declare either `pinned=<hex16>` or
`draft=true`; `myna validate` and `myna generate` print `draft snapshot <Name> pinned=<hex16>` for draft schemas.

## Generated Rust

`snapshots.rs` emits one `no_std` + `alloc` module per snapshot (`hir` for `Hir`). It compiles unchanged on 64-bit
targets and on `wasm32-unknown-unknown` (`myna generate INPUT.seam --target wasm32-unknown-unknown --rust-only --out DIR`):

- `Frozen<Name>`: owned `Vec<u64>` buffer guaranteeing 8-byte alignment (`as_bytes()`, `as_ptr()`, `len()`,
  `view() -> <Name><'_>`).
- `<Name><'a>`: `Copy` zero-copy view over `&'a [u8]` with `validate`, `unsafe fn from_raw_parts`, `peek`,
  `bytes()`, `string_count()`, `string(StrId) -> &'a str`, the header word getter (when declared), `root() -> Root<'a>`,
  and per table `<table_snake>_count()`, `<table_snake>(<Table>Id) -> <Table>Cursor<'a>`, and
  `<table_snake>s() -> RowIter<'a, <Table>Cursor<'a>>` (`ExactSizeIterator + DoubleEndedIterator`).
- `<Table>Cursor<'a>`: `Copy` O(1) row cursor (`id()`, `index()`, `snapshot()`, and one getter per common column:
  scalars by value, `bytes` as `&'a [u8]`, `string` as `&'a str` or `Option<&'a str>`, `row` as target cursor or
  `Option<Cursor>`, `rows` as `RowRefIter`, and `list` as `ScalarSlice<'a, S>`).
- For sum-tables, `<Table>Tag` (`#[repr(u16)]`), `<Table>Kind<'a>` (exhaustive Rust enum wrapping per-variant
  `Copy` cursor structs `<Table><Variant><'a>`), `cursor.tag()`, `cursor.kind()`, and `cursor.as_<variant>()`.
- `write::<Name>Writer`:
  - `string(&mut self, &str) -> Result<StrId, WriteError>` deduplicates strings in insertion order;
  - `reserve_<table>(&mut self) -> Result<<Table>Id, WriteError>` reserves a slot for forward or cyclic references,
    populated later with `put_<table>` or `put_<table>_<variant>`;
  - `add_<table>` / `add_<table>_<variant>` appends and populates a row in one step;
  - `merge(&mut self, other: &Self) -> Result<Remap, WriteError>` appends another populated worker shard into `self`,
    deduplicating strings and relocating all string, row, row-list, and blob references (`remap.string(id)`,
    `remap.<table>(id)`);
  - `finish` (single root) or `finish_<root>` (multiple roots) validates that all reservations are filled and emits
    `Frozen<Name>`.

## Generated Java

For each snapshot `<Name>`, Myna generates pure JDK 25 classes in `java_package` with no reflection and no
`sun.misc.Unsafe`:

- `<Name>Snapshot`: abstract base class with two built-in zero-copy subclasses:
  - `<Name>Snapshot.Bytes` (`fromBytes`, `checkBytes`, `peekBytes`): reads directly from a `byte[]` slice via
    little-endian `VarHandle`s (`backingArray()`, `baseOffset()`, `toByteArray()`).
  - `<Name>Snapshot.Segment` (`fromSegment`, `checkSegment`, `peekSegment`): reads directly from a read-only
    `MemorySegment` (`segment()`, `stringSegment(id)`, `sliceSegment(offset, length)`), including an overload
    scoping a native address and length to an `Arena`.
  - Direct O(1) indexed accessors on `<Name>Snapshot` (`<table>Count()`, `<table>_<col>(row)`,
    `<table>_<Variant>_<col>(row)` with tag verification, `_Id`, `Count`/`At` for `rows` and `list`, and
    `Offset`/`Length` for `bytes`), plus `<Table>Tag` enums (`<table>Tag(row)`, `<table>TagEnum(row)`) and
    reusable flyweight cursors (`<table>Cursor()`, `<table>Cursor(row)`, `next()`, `seek(row)`).
- `<Name>NativeSnapshot` (when `svm=true` or in full native modules): extends `<Name>Snapshot` over
  `org.graalvm.word.Pointer` with `@AlwaysInline` primitive loads (`fromPointer`, `checkPointer`, `pointer()`,
  `stringPointer(id)`, `pointerAt(offset)`), avoiding FFM `MemorySegment` overhead inside SubstrateVM Native Image.
- `<Name>Writer` and `<Name>Exception`: mirrors the Rust writer (`string`, `reserve<Table>`, `add<Table>`,
  `put<Table>`, `add<Table>_<Variant>`, `put<Table>_<Variant>`, `merge` returning `Remap`, and `finish*` /
  `finish*Segment(Arena, ...)`).

## Tests

`mise run test:snapshots` runs [`tests/snapshots_integration.py`](../tests/snapshots_integration.py) over
[`tests/snapshots/hir.seam`](../tests/snapshots/hir.seam) using [`check.rs`](../tests/snapshots/check.rs),
[`SnapshotsMain.java`](../tests/snapshots/SnapshotsMain.java), and
[`NativeSnapshotsMain.java`](../tests/snapshots/NativeSnapshotsMain.java). It verifies:

- byte-for-byte identical encoded frames from the Rust and Java writers across cyclic reservations and merged
  worker shards;
- identical dumps across Rust `<Name><'a>`, Java `<Name>Snapshot.Bytes`, Java `<Name>Snapshot.Segment`, and
  SubstrateVM Native Image `<Name>NativeSnapshot` (`Pointer`);
- identical writer errors across all 9 `WriteErrorKind`s;
- identical `(kind, offset, row)` reader verdicts across crafted inputs covering all 20 `ErrorKind`s plus 300
  seeded random corruptions;
- `#![no_std]` and `--target wasm32-unknown-unknown --rust-only` compilation.
