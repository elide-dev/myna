# Truffle native cells

A **cell** is a Truffle node that calls one Myna import from guest code. Myna generates a cell per
import when a module opts in, and ships the language-neutral pieces (coercions, pointer and buffer
objects, resource owners, an interop-executable wrapper) in a small `myna-truffle` JAR. Every Truffle
guest language in the Elide ecosystem gets the same fast, safe path to native code without
hand-written native-call nodes.

The design principle is Myna's: **one contract, many backends.** A seam already knows each function's
signature, leaf status, ownership and borrow rules. A cell is one more projection of that contract,
and it never adds native-call machinery of its own: it calls the module's existing generated binding,
and the compiler decides how that call compiles.

## Opting in

```text
module cells target=x86_64-unknown-linux-gnu java_package=my.cells java_class=CellApi truffle_cells=true
import add return=i32 error=no_failure
  param left type=i32
  param right type=i32
end
```

`truffle_cells=true` adds `<NativeClass>Truffle.java` (`MynaTruffle.java` with default naming) to the
generated outputs. Three further module options require it:

| Option | Values | Meaning |
| --- | --- | --- |
| `truffle_backend` | `native` (default), `ffm` | Cells call the Native Image bindings, or the FFM bindings for consumers that also run on HotSpot. |
| `truffle_coercion` | `strict` (default), `wrap` | Integer arguments outside a carrier's range raise an error, or truncate to the carrier width in two's complement (JavaScript `ToInt32` style; non-finite doubles become zero). |
| `truffle_transitions` | `direct` (default), `boundary` | How a cell over a transitioning import reaches its AOT stub; see [Transitions](#transitions). |

Two per-import facts refine the module choice:

- `truffle_cell=false@explicit_contract` opts one import out. Imports with by-value records or
  callback parameters must opt out: those shapes need language glue.
- `truffle_raw_pointers=true@explicit_contract` lets guest numbers stand in for pointer arguments
  of that import (`bun:ffi` compatibility). By default a pointer argument must be an interop pointer
  or, where the parameter is nullable, interop `null`.

Two parameter facts refine pointer arguments on imports:

- `truffle_owner=Layout@explicit_contract` declares that a borrowed byte pointer
  (`ptr<u8>`, `ptr<i8>` or `ptr<char>`) is a handle for the declared resource `Layout`.
  Use read or unspecified access. The cell accepts a live Layout owner or an ordinary
  pointer and skips string and buffer conversion. A closed owner or a different
  resource type fails before native entry. The C signature stays unchanged.
- `truffle_owner=false@explicit_contract` on a borrowed `ptr<Result>` refuses
  owners even when Result is a declared resource. Use it for an output that
  overwrites storage without releasing the previous contents. The guest must pass
  a raw pointer to suitable storage. Both forms are fingerprinted and exclude
  buffer borrows, `truffle_buffer`, and lifecycle handles.

- `truffle_buffer=true@explicit_contract` on a `ptr<u8>`, `ptr<i8>` or `ptr<char>` parameter with a
  declared access says it is a byte buffer, not a C string. A `borrow` says that too and derives
  the length as well, beside any other pointer parameters, so prefer it for a buffer with a length
  parameter of its own, whatever its access and whether or not it may be null. This fact is for
  the buffers a `borrow` cannot describe (an extent that is not one length parameter) and for
  counts the guest should keep passing. Without either, such an input is treated as a C string: a heap
  buffer is copied whole with a terminating NUL on every call and never pinned. With the
  fact, the cell lends the bytes as they are: native memory in place, a heap array pinned when it
  reaches the pin threshold and copied without a terminator otherwise, and a string as its UTF-8
  bytes. The length stays an ordinary guest argument, so the guest, not the cell, vouches that it
  does not exceed the buffer. The fact is fingerprinted and is not an LLVM attribute.

Exports are never cells. The option, backend, coercion policy and transition mode are serialized in
`seam.json` under `"truffle"` and change the fingerprint; a descriptor without the option keeps its
existing fingerprint.

## Native callbacks into a guest

A callback can opt in to a generated upcall cell in a module with `truffle_cells=true`.
It can take `i32`, `u32`, `i64`, `f64` and `bool` parameters, context pointers and borrowed
values. Return types include `i32`, `i64`, `f64` and `void`. Any native import that can call back
must declare `native_leaf=false@explicit_contract`.

```text
module hooks target=x86_64-unknown-linux-gnu java_package=my.hooks java_class=Hooks truffle_cells=true
callback Reducer return=i64 truffle_upcall=true
  param previous type=i64
  param increment type=i64
end
```

```java
// target is the guest language's CallTarget for (long, long) -> Long.
// The language obtains the owning TruffleContext from its Env.
try (Arena registrations = Arena.ofShared()) {
    MemorySegment reducer = HooksTruffle.ReducerUpcall.bind(context, target, -1L, registrations);
    producer.runAndJoin(reducer); // all native invocations finish before the arena closes
}
```

`bind` enters the specified context on the delivery thread and restores its previous context
when the call returns or throws. Keep the owning polyglot context open through the last call
and observe the language's thread-access policy. A producer that already owns the context
can use `bindEntered(target, sentinel, arena)` during registration and hold the context
entered on the delivery thread across the whole batch. Each callback still runs synchronously.
Use a language adapter target that captures the receiver and any closure environment it needs.

The receiver-bound FFM stub has the declared C signature. Include the FFM binding and its hosted
foreign feature in a Native Image together with the Truffle binding and `myna-truffle.jar`.
The opt-in and pointer conversion contracts change the seam fingerprint.

### Typed targets and failures

Use the constructor with a generated functional interface to keep primitive arguments unboxed
through Myna's adapter. The interface carries `@HostAccess.Optimized` so a host can request a
typed adapter with `value.as(HooksTruffle.ReducerUpcall.Target.class)`. Host access policy still
applies. Guest language conversion may allocate. The `CallTarget` path uses a `DirectCallNode`
and Java's boxed `Object[]` convention. Both paths widen `u32` to a nonnegative `long`.
An unconverted `ptr<void>` or pointer to a declared layout arrives as a raw `long` address.
Only trusted host adapters should receive these addresses.

```java
try (Arena arena = Arena.ofConfined()) {
    var registration = new HooksTruffle.ReducerUpcall(Long::sum, -1L, arena);
    long result = producer.reduce(registration.stub());
    Throwable failure = registration.takeFailure();
    if (failure != null) throw failure;
    return result;
}
```

For a `CallTarget`, `entering(context, target, sentinel, arena)` and `entered(target, sentinel, arena)`
also return a registration. A numeric result must match the boxed carrier exactly. Exceptions,
null and wrong types return the chosen sentinel. A `void` callback omits the sentinel and reports
failures through the registration alone. `takeFailure()` returns and clears the first failure
since the previous take. Use a separate registration per operation if independent concurrent or
nested failures need attribution. Recursive deliveries have independent input scopes.

For Native Image producers with user data, `ReducerUpcall.Direct.ENTRY.getFunctionPointer()`
resolves an AOT entry at run time. Its ABI prepends the calling thread's current `IsolateThread`
and the `ObjectHandle` returned by `ObjectHandles.getGlobal().create(registration)` to the declared
arguments. Pass the live handle for that exact registration type in the same isolate. Destroy it
with `ObjectHandles.getGlobal().destroy(handle)` after the last call in a `finally` block.
The thread must already be attached, and `entered` requires the owning guest context to be entered.

### Borrowed values

See the [query fixture](../tests/truffle/upcalls.seam) and [native checks](../tests/truffle/upcalls.c).
Each conversion requires `ownership=borrowed`, `access=read` and `@explicit_contract`, except for
the output slot, which requires `access=write nullable=false`. Lengths and counts each name a
distinct `i32`, `u32` or `i64` parameter. The guest receives each converted argument in pointer
order with those length and count arguments removed. The native producer guarantees all indicated
extents through the callback. A null data pointer requires zero length.

| Contract on the pointer | Guest argument |
| --- | --- |
| `truffle_text=n@explicit_contract` on `ptr<u8>` | `n` UTF-8 bytes validated and copied to a `TruffleString` |
| `truffle_bytes=n@explicit_contract` on `ptr<u8>` | Read-only `UpcallBytes` view of `n` bytes, valid on the delivery thread until return |
| `truffle_value=true@explicit_contract` | One decoded tagged record |
| `truffle_values=n@explicit_contract` | An `Object[]` of `n` decoded records |
| `truffle_result=true@explicit_contract` | The adapter writes the guest result into this slot on a `void` callback |

Tagged pointers refer to a declared 32-byte struct with fields `tag: u64`, `bits: u64`,
`data: ptr<u8>` and `length: u64`, in that order. Tags 0, 1, 2, 3 and 4 stand for
`NativeVoid.INSTANCE` (SQL null), signed `Long`, `Double`, `TruffleString` and `UpcallBytes`.
Numbers use the raw bits word. Text and blobs use the data pointer and byte length. A guest
can also return a `byte[]` blob. Returned text and bytes are copied into the registration arena.
Keep it open until native code has copied the result. Initialize the output slot before calling
and check the registration for failure before consuming it.

## The generated class

```java
public final class CellApiTruffle {
    public static final String ABI_FINGERPRINT = "...";
    public static final java.util.List<String> CELLS = java.util.List.of("add", ...);
    public static NativeFunction function(String name);   // a fresh executable for any cell
    public static NativeFunction add();                   // one factory per cell
    public static final class add_Cell extends NativeCell {
        public static int invoke(int left, int right);    // native carriers, raw addresses
        ...
    }
}
```

When upgrading from generated classes with a public `String[] CELLS` field, regenerate the
bindings and recompile callers together. The field now exposes an immutable `List<String>`.
Replace `CELLS.length` with `CELLS.size()` and `CELLS[i]` with `CELLS.get(i)`. Enhanced
for loops work unchanged.

Each `*_Cell` is a `NativeCell` (a Truffle `Node`) whose `execute(Object[])` checks arity, coerces
every argument through a child coercion node, calls `CellApi.add(...)` and converts the result. A
cell holds call-site profiles and is adopted once: create one per function object. `function()` wraps
a cell in `NativeFunction`, an interop-executable object with its own call target, so any Truffle
language calls it through `InteropLibrary.execute` with no language-specific code. That costs one
interop dispatch, which partial evaluation inlines for a monomorphic call site. A language that wants
the fastest path exposes the cell as one of its own function objects (for GraalJS, `JSFunctionData`
around `NativeFunction.callTarget()`); that glue lives in the consumer.

A cell with a scalar result also overrides the matching typed method, `executeLong`, `executeInt`,
`executeDouble` or `executeBoolean` (the guest carrier: `long` for 64-bit, `usize` and `u32` results,
`int` for narrower integers and `char`, `double` for floats), and its `execute` boxes that value.
Language glue holding the concrete `*_Cell` type calls the typed method with no box and no exception
handler; through `NativeCell`, the typed methods default to unboxing `execute` and throw
`UnexpectedResultException` for any other result.

Every cell except a resource's `destroy` also has a static `invoke` with the binding's own
parameters: scalars in their Java carriers (unsigned ones as raw bits), every pointer, byte buffers
included, as a raw `long` address, and any borrowed length passed explicitly. It returns the guest
carrier of a scalar result and the raw address of a pointer or created resource. `invoke` coerces
nothing, borrows nothing and allocates nothing, so the caller keeps each address valid for the
call. It is the entry for host code that already holds native values: host code is compiled ahead
of time, where the argument array, boxed carriers, `NativePointer` and `Borrow` objects of
`execute` are not scalar-replaced. The cell's own `execute` methods coerce and then call it.

The DSL processor can adopt a fresh cell with `@Cached(neverDefault = true) CellApiTruffle.add_Cell cell`.
Every cell has a static `create()` factory. Use `@Cached.Shared("add")` on corresponding parameters
to share one child across specializations of the same node. Each node still owns its own child.
See [the consumer fixture](../tests/truffle/CachedAdd.java).

### Typed byte ranges on Native Image

The raw overload stays available. For one or two read-only call borrows with no extra
alignment requirement, the overload replaces each input pointer with a `byte[]`, an `int`
offset and an `int` length and omits the associated length carrier. Other carriers, including
native output addresses, stay in ABI order. For example, `checksum_Cell.invoke(bytes, 3, 32)`
reads 32 bytes starting at byte 3. Empty ranges are allowed at the end of an array. Arrays
must be present. Use the raw path for absent nullable inputs. Constructors and batches
keep their existing APIs.

The ordinary overload chooses scratch space or a scoped pin using the requested length.
It releases borrows in reverse order on every exit. The leaf or transition policy is unchanged.
An explicitly bounded static leaf with one or two input ranges can opt into
`truffle_heap_max=256@explicit_contract`. This promises synchronous, bounded, nonblocking,
non-reentrant work, even on overlap. Each input must be read-only and non-capturing, without
alignment facts. A single buffer and length pair can be accompanied by scalar arguments of
type `i32`, `i64`, `u64` or `f64`, such as a running checksum. Two pairs take no other
arguments. The result must be `i32`, `i64`, `u64` or `f64`. The leaf must never retain,
return or publish a heap address.

The checked entry runs behind a Truffle boundary, verifies each window and the per-input
maximum, then resolves any linked leaf pointer before entering an uninterruptible AOT helper.
Only that helper derives heap addresses and it calls the leaf once. It uses the pinned SDK's
array layout and word intrinsics. Use `scripts/compile-native-bindings.py` or add
`--add-exports=org.graalvm.word/org.graalvm.word.impl=ALL-UNNAMED` to javac and keep the
generated Native Image metadata. The maximum governs this overload only. Ordinary guest calls
use the existing borrow machinery. See [the seeded and sameBytes declarations](../tests/truffle/cells.seam).

Partial evaluation inlines only methods of build-time-initialized classes, so every class that
takes part in a compiled guest call must initialize at image build time: `myna-truffle.jar` carries
a `native-image.properties` for its own classes (keeping the empty-buffer dummy and the pin
threshold at run time, so no address or build-host setting reaches the image heap), and the
generated `native-image.properties` next to the bindings lists the cell classes. The bindings a cell
calls keep their run-time address classes. A consumer's own node classes around cells need the same
`--initialize-at-build-time` treatment, as for any Truffle language.

The rule is per method, and it is silent when broken. A method that needs a class-initialization
check (a static call into, or a static field read of, a class that initializes at run time) is left
out of runtime compilation altogether: the image builds, the cell runs, and compiled code calls that
method as an opaque function. Whatever it returns then cannot be scalar-replaced, and if the method
is a cell body, the argument array and the boxed carriers are allocated for the call. `myna-truffle`
therefore reaches its run-time holders (the empty-buffer address, the pin threshold, the scratch
stacks) only from methods behind a `@TruffleBoundary`, and FFM cells call their bindings the same
way. `tests/truffle_integration.py` builds its image with `-H:+PrintRuntimeCompileMethods` and
fails if a cell or a coercion is missing from that listing; consumer glue can be checked the same
way.

Generated cells use no Truffle DSL. Consumers compile them against `myna-truffle.jar` and the public
Truffle API only; the DSL processor is needed to build `myna-truffle` itself, not to use it.

## Coercions

Coercions use `InteropLibrary` only, so they are correct for every Truffle language. The interop
library is inserted lazily, so a call site that only passes Java boxed primitives never dispatches
through it, and partial evaluation reduces a monomorphic site to a type check or two.

| Carrier | Accepts | Result to guest |
| --- | --- | --- |
| `i8`…`i64`, `u8`…`u64`, `usize`, `isize`, `char` | interop numbers that fit (integral doubles included); `u64`/`usize` also take a raw-bits `long` (a negative value denoting `[2^63, 2^64)`, the representation their own results and constants use) and big integers up to 2^64 | signed as is; `u8`/`u16`/`u32` as their numeric value; `u64` as raw bits (interop has no unsigned 64-bit primitive); `char` follows the target ABI — signed on x86-64 and Apple arm64 (sign-extended like `i8`), unsigned on AAPCS64 Linux (`aarch64-unknown-linux-gnu`, masked as `u8`) |
| `bool` | interop booleans only; numbers are not truthy | boolean |
| `f32`, `f64` | any interop number; rounding into `f32` is the call's C semantics | double |
| `ptr<T>` (non-byte pointee), `ptr<void>`, `fn<…>` return | `NativePointer`, `NativeBytes`, any interop pointer; `null` only when nullable. An open `NativeResource` only where `T` is that declared resource | `NativePointer` |
| `ptr<u8>`, `ptr<i8>`, `ptr<char>` with `access=read` | strings (UTF-8, NUL-terminated), buffers, pointers | — |
| `ptr<u8>`, `ptr<i8>`, `ptr<char>` with `access=write` or `read_write` | buffers and pointers; strings are rejected | — |
| byte pointers declared `truffle_buffer` | strings (UTF-8, read access only), buffers, pointers; nothing is NUL-terminated and the count is a guest argument | — |
| byte pointers with unspecified access | pointers only, like any other pointer | — |
| `borrow` buffers (the count is derived) | strings for read access, `NativeBytes`, `HeapBytes`, any interop buffer; a bare pointer has no size and is rejected; `null` only when nullable, as an absent buffer of length zero | — |
| `borrow … lifetime=resource:NAME` buffers | the same values; read access only, and kept until the resource is destroyed (see [below](#borrows-held-by-a-resource)) | — |
| `void` | — | `NativeVoid.INSTANCE` (interop `null`) |

By default a parameter accepts an owner only for its declared resource type.
The `truffle_owner` contract above can refuse owners or name the resource behind
a byte handle. Unrelated and closed owners raise `NativeCellException` before
native entry. A `NativePointer` carries no type. Static `invoke` takes raw addresses
and is unaffected.

Failures raise `NativeCellException`, an `AbstractTruffleException` that guest languages see as an
ordinary runtime error, with the function, parameter and expected carrier in the message. A failing
coercion always leaves compiled code first.

A language that wants its own semantics (JavaScript `ToInt32`, Python `__index__`) plugs in a
coercion node of its own in the consumer; it is not the default.

## Pointers and buffers

`NativePointer` is an interop pointer over a raw address; the null address is also interop `null`.
Guest code never sees raw numbers as pointers unless the import opted in.

Two guest buffer objects ship in `myna-truffle`:

- `NativeBytes` views native memory (an address and size, or a native `MemorySegment`). It is an
  interop buffer and an interop pointer at once, so cells lend its address with no copy and no pin.
  `toArrayBuffer(ptr, len)` in `bun:ffi` terms is a consumer API over it. It does not own the memory:
  the embedder keeps it alive while guest code can reach the object. Its buffer messages check the
  segment's scope before every access, in both runtimes, and fail with a `NativeCellException`, a
  guest error that guest `try`/`catch` handles: once the arena is closed, or on a thread other than
  a confined arena's owner. Its cause is what the segment's own accessors throw for the access
  (`IllegalStateException`, `WrongThreadException`). In a Native Image the scalar messages compile
  to word reads and writes, so this check is what keeps a guest from touching the memory of a
  closed confined arena there. In compiled code it loads the scope's state and branches, and for a
  confined arena also compares its owner with the current thread, with no call or allocation; the
  global arena and `NativeBytes.of(address, size, writable)` views have no scope, and test one
  field. It is a check, not a hold: it does not protect a shared arena closed by another thread
  (in compiled code one check may cover a whole loop of reads), so an embedder that closes shared
  arenas keeps them open while guest code can reach their `NativeBytes`.
- `HeapBytes` wraps a Java `byte[]`, for languages without native memory. It is not an interop
  pointer: a heap address never reaches native code unpinned.

Any other interop buffer (anything answering `hasBufferElements`) is also accepted; it is read into a
copy through the library and, when the parameter is writable, written back element by element.

## Borrows

A `borrow FUNCTION PARAMETER length=PARAMETER lifetime=call` declaration drops the length from the
guest-visible signature: the guest passes the buffer and the cell derives the byte count, checking
32-bit length ranges before the call. A function may declare several, each with a length of its
own, beside other pointer parameters:

```text
borrow transfer input length=count lifetime=call
borrow transfer output length=capacity lifetime=call
import transfer symbol=cells_transfer return=u64 error=no_failure nounwind=true@explicit_contract
  param input type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
  param count type=u64
  param output type=ptr<u8> nullable=false ownership=borrowed access=write nocapture=true@explicit_contract
  param capacity type=u32
  param copied type=ptr<i64> nullable=true ownership=borrowed access=write
end
```

The guest calls `transfer(input, output, copied)`: both lengths are derived, and the cell's arity
is three. A `write` buffer is a writable borrow like a `read_write` one: read-only buffers and
strings are rejected, and a copy starts from the guest's bytes and is written back on release. The other pointer keeps the coercion it would have without any borrow (an address here; a
C string or `truffle_buffer` bytes for a byte pointer with a declared access) and stays a guest
argument under its own contract. `invoke` keeps all five binding parameters. The cell does not
check that two buffers of a call are disjoint: lent native memory aliases and copies do not, and a
read buffer that overlaps a writable one breaks the guest's side of the contract either way.

A buffer declared `nullable=true` may be absent, as an optional output buffer is:

```text
borrow decode data length=length lifetime=call
borrow decode text length=capacity lifetime=call
import decode symbol=cells_decode return=u64 error=no_failure nounwind=true@explicit_contract
  param data type=ptr<u8> nullable=false ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
  param length type=u64
  param text type=ptr<u8> nullable=true ownership=borrowed access=write nocapture=true@explicit_contract
  param capacity type=u32
end
```

The guest calls `decode(data, text)` or `decode(data, null)`. For interop `null`, an interop
pointer to address zero (`NativePointer.NULL`) or host `null`, the cell lends the null address and
derives length zero, so the native function receives `NULL` and `0`; there is nothing to release.
Any other value is a buffer that is present and is lent as every borrow is, with a non-null address
even when it is empty, so the function can tell the two apart. Only null is absent: a pointer to
any other address still has no size to derive and is rejected, and a buffer declared
`nullable=false` rejects null as before. Pointers default to `nullable=true`, so a buffer declared
without `nullable` takes null. See [nullable buffers](ownership.md#nullable-buffers) for the same
declaration in the other wrappers.

Scalars and addresses coerce first. Every borrow of the call (declared buffers, C strings and
`truffle_buffer` bytes alike) is then acquired in parameter order, and a later one that fails
releases the earlier ones. Each borrow lasts exactly the dynamic extent of the call, as the contract
states (a create's [held borrows](#borrows-held-by-a-resource) are the exception), and is released
in a `finally` of its own, in reverse acquisition order:

- native memory (`NativeBytes`, interop pointers) is lent in place;
- heap arrays are pinned for the call in a Native Image when they reach `Borrow.pinThreshold()`
  bytes, and copied into temporary native memory otherwise; HotSpot always copies;
- copies of writable borrows are written back on release;
- copies (heap arrays, strings, other interop buffers) of up to 16 KiB go on a per-thread scratch
  stack: one native block per thread, bumped on acquisition and popped on release, so a small copy
  costs no allocation. Larger copies, and copies that do not fit beside outstanding ones, get an
  arena of their own. Because cells release in reverse order, nested borrows and calls back into
  guest code are last-in, first-out; releasing out of order or on another thread throws
  `IllegalStateException` and leaves the stack unchanged;
- every copy a borrow lends starts on a 16-byte boundary (`Borrow.Scratch.ALIGNMENT`): scratch,
  arena, text and held copies alike, whatever was pushed before. A guest's UTF-16 or wider
  elements therefore never meet an odd address through a copy, which heap arrays on HotSpot
  (object-header dependent base offsets) could not promise in place;
- a parameter with `align=N@explicit_contract` is never lent at an address not divisible by `N`.
  Copies start on a boundary of at least `N` (an arena or a rounded `malloc` for `N` above 16); a
  heap array is never pinned for `N` above 8 (a pinned array's data starts on 8 bytes), so it is
  copied; native memory lent in place
  at a lesser alignment (a misaligned `asSlice`) is copied, written back for writable parameters,
  and not passed to an FFM downcall as the guest's own segment, so the callee never sees it; a
  bare pointer, which has no size to copy, is refused with a `NativeCellException`. An empty
  buffer lends a page-aligned dummy address under a fact up to 4096; under a stricter fact (a
  16 KiB page, 64 KiB, 2 MiB) a length-delimited parameter (`truffle_buffer` or a `borrow`) is
  lent a dangling pointer aligned to the fact, the address `N` itself (Rust's `NonNull::dangling`
  convention): non-null, aligned, never dereferenced (its callee honors length 0), and neither
  allocated nor copied — while a NUL-terminated parameter (a C string) is lent a real, zeroed,
  one-byte dummy at the fact's alignment, reserved once and shared, so a callee that scans for the
  terminator reads the empty string rather than dereferencing the dangling address. A non-empty
  buffer at the fact's alignment is still lent in place. A writable copy
  is written back through the guest segment's scope after the call: if guest code closed the arena
  meanwhile (from a callback or another thread), nothing is written and the cell fails with a
  `NativeCellException`, as it does when the guest's memory is confined to another thread.
  The fact is accepted on any byte-pointer parameter: a C string, a `truffle_buffer`, a call `borrow`
  or a held one (a held copy and a held native buffer follow the same rules). On a `borrow` it is
  also a caller contract for the other wrappers, which assert it in debug builds only; a cell is
  the one caller that cannot be trusted, so it copies. A parameter with the fact takes
  `AlignedBytesCoercion`: for a fact up to 16 it is `BytesCoercion` with checks that fold on the
  fact, the borrow stays out of the heap in compiled code, and text keeps its scratch-stack paths; a
  stricter fact encodes text into an array and copies it into an arena of its own.

A borrow that a compiled cell acquires and releases costs no Java heap: the `Borrow` is
scalar-replaced whichever kinds of value the call site has seen, lent native memory and scratch
copies allocate nothing, and a pin allocates only its `PinnedObject` (24 bytes), exactly as a
hand-written pin does. A parameter with an `align` fact keeps that for native memory, scratch copies and text: the mask folds on the final field and what remains is one AND of the address at run time, which allocates nothing. Two things allocate: a large heap array under `align` above 8, which a Native Image copies instead of pinning, and a fact above 16, which copies into an arena of its own. Each byte parameter profiles the kinds of value it has been given (native
buffer, heap buffer, Java string, raw pointer, anything else through interop) and compiles only
those paths. Several borrows on one call cost what each costs alone:
`tests/truffle_integration.py` measures 0 bytes per compiled `transfer` call between native
buffers and between copied heap arrays, and the two pins (48 bytes) between two pinned arrays.
An absent nullable buffer costs nothing either: 0 bytes per compiled `decode` call for interop
`null`, the null pointer and host `null` alike, and a call site that sees absent and present
buffers in turn stays in compiled code.

Text is encoded as UTF-8 straight onto the scratch stack, so a string argument allocates nothing
either, ASCII or not. The bytes are exactly those of `String.getBytes(UTF_8)`, an unpaired
surrogate included (it becomes `?`). A guest string that is a `TruffleString` (as JavaScript and
Python pass theirs) is read through the public TruffleString API without a Java `String` being
made of it: its UTF-16 code units, which `InteropLibrary.asString` would have produced, are taken
from the string's own array (Latin-1 strings one byte per character) and encoded the same way, so it
lends the same bytes as its Java string. Room is reserved for the worst case, three bytes per
UTF-16 unit (two for Latin-1) and the terminator; text whose worst case exceeds the 16 KiB a stack
copy may take, or that does not fit beside outstanding copies, is encoded into an array first, a
guest string through its Java string.

Native Image cells check the liveness and thread confinement of a scoped `NativeBytes` before
lending its address. For a transitioning import, the caller must keep a shared arena open until the
call returns. A resource that retains the address needs its arena open throughout the resource's
lifetime.

FFM cells lend through the same borrows but pass the downcall more than an address. Where a borrow
lent a guest's `NativeBytes` in place and its segment has a scope to check, the cell passes that
segment: the linker acquires the scope for the call, so a closed segment and one confined to
another thread are refused before native code runs, and a shared arena cannot be closed while
native code still reads its memory. The global scope has nothing to check, being never closed and
confined to no thread, so global memory, and a `NativeBytes.of(address, size, writable)` view,
whose caller vouches for the memory, pass their address like copies, pins, bare pointers and the
empty buffer. A `NativeBytes` never views heap memory, which a critical downcall over a native leaf
would refuse.

The check costs nothing where there is nothing to check. Each byte parameter profiles whether it
has seen a segment with a scope; until it has, compiled code loads one field, tests it and calls
`invoke` exactly as before. Once it has, the cell switches on which lent buffers came with such a
segment and calls a boundary method of its own for that pattern, with one binding call that passes
each such segment itself and every other pointer as its address, so nothing is allocated and the
call is the static FFM entry's own. The cell also profiles which patterns it has called, and
compiles only those: a pattern it has not called deoptimizes. Every call compiled into a guest's
loop is one the register allocator keeps values live across whether it runs or not, which would put
the loop's own values in memory; for the same reason a byte parameter deoptimizes on its first empty
native buffer rather than compiling in the call that fetches the empty buffer's address. With more than three lent
buffers, one boundary method passes a slice of each such segment (which shares its scope) or the
address; a slice is the same kind of object as an address's segment, so escape analysis merges
the two.

Borrows held across the call cost the same way without being allocated. Compiled code can
deoptimize when the call returns, and what it would rebuild then, each borrow's address and length
included, stays in the frame for the whole call; with two borrows there, the register allocator
keeps the calling loop's own result in memory too. A call whose every lent buffer is a segment
passed in place has nothing to release, so a cell that lends more than one buffer makes that call
before borrowing anything, once its call site has made it: each coercion hands back the guest's
buffer itself (after the one check its borrow would make, that a buffer the native side writes is
writable), and the cell passes its segment and takes any derived length from it. Nothing is live
across the call but the caller's own values, as in a hand-written node. Any other value leaves
through the borrows as before, and a call site compiles that path only once it has lent something
other than segments in place; call sites that never lend every buffer that way compile exactly
what they did. A cell that lends one buffer keeps its borrow: its loop's result stays in a
register either way, and the call measured no faster without it (see
[Measurement](#measurement)).

The same holds for a cell's `execute` called from host code in a Native Image, which is compiled
ahead of time without partial evaluation: `tests/truffle_integration.py` measures 0 bytes per call
there for native memory, raw pointers, scratch copies, Java strings (ASCII or not) and absent
nullable buffers, one borrow or several, and the pin alone for a pinned array. A guest string costs
24 bytes there, the view of its array that the TruffleString node returns: ahead-of-time code also
reaches that node's specializing call, so the view cannot be scalar-replaced, where partial
evaluation removes that call. The coercion's own slow paths are kept out of `execute` with
`@InliningCutoff`, so the host inliner still inlines `execute` into the cell, as it must for the
borrow to stay out of the heap. On HotSpot the host JIT decides: scalar replacement depends on its inlining and on
type profiles shared by every call site in the process. With the Graal JIT the borrow is
scalar-replaced as long as no call site lends through the generic interop path; C2 allocates it
(56 bytes per byte parameter) once the coercion has been compiled on its own. Host code that must
not allocate on any runtime calls `invoke`.

The scratch stack's lifetimes have three caveats:

- every thread that copies, virtual threads included, gets its own block of 4 KiB, growing to at
  most 64 KiB. The block comes from an automatic arena, so it is freed only after the thread and
  its `ThreadLocal` entry become unreachable, when the arena's `Cleaner` runs. Many short-lived
  virtual threads that each borrow can therefore hold up to 64 KiB of native memory apiece until
  the collector reclaims them;
- a borrow that is never released keeps its bytes reserved on that thread's stack for the
  thread's lifetime. Later copies stack above it, and once the block is full they fall back to
  arenas of their own;
- generated cells release in a `finally`, so if `release()` ever throws its misuse
  `IllegalStateException` while an exception is already propagating, the new exception replaces
  the original one. Generated code always releases in order on the acquiring thread, so this means
  an invariant was violated (for example, a consumer released a cell's borrow by hand). It is not
  expected behaviour.

A pinned array does not move, so its address stays valid across any safepoint between the pin and
the call. The pin/copy threshold defaults to 256 bytes (`-Dmyna.truffle.pinThreshold`); see
[Measurement](#measurement).

### Batches of buffers

A [batch](ownership.md#batches-of-buffers) (`borrow F SOURCES lengths=LENGTHS count=COUNT`) drops
its lengths and count from the guest signature: the guest passes an interop array
(`hasArrayElements`) of byte buffers or strings, or `null` (interop `null`, host `null`, or an
empty array) for the empty batch, which reaches native code as null arrays with count zero. Host
code can pass a `BufferArray.of(..)`.

- Each element is lent by the single-buffer coercion, under exactly its rules: native memory in
  place, heap arrays pinned or copied by the pin threshold, strings and other interop buffers
  copied, a present empty buffer at a non-null address. An element may be interop `null` (the null
  pointer with length zero) only under `elements_nullable=true`.
- The array's size is read once and checked (a negative size, or more than 65,536 elements,
  is a guest error before anything is lent): `16 * count` still fits an `int`, but the bound that
  is enforced is a memory and CPU budget (1 MiB of arrays) independent of `int` fit, since a sparse
  `Array(N)` or `range(N)` reports a huge `N` at no cost to itself. Each element is read once, as it
  is lent; what the call lends and its release undoes is what was read, never re-read, whatever the
  guest stores into the array meanwhile.
- The pointer and length arrays take `16 * count` bytes of the thread's scratch stack, and the
  elements' copies stack above them, so the whole batch pops in one step. Arrays too large for the
  stack (above 1024 elements, or not fitting beside outstanding copies) take a confined arena of
  their own, as a large copy does, and so does each element copy past the end of the scratch block.
- A failure to lend element `k` releases the elements before it, in reverse, and the call never
  reaches native code.
- An FFM cell passes a single buffer's own segment to its downcall, which holds its scope for the
  call; a batch's addresses are in memory, where the linker holds nothing. So an FFM cell lends an
  element of scoped native memory in place only when nothing can close it during the call, as the
  host wrapper does: a segment confined to the calling thread (accessible from it but not from a
  sentinel thread that never starts, kept in a run-time-initialized holder) under a native leaf.
  Any other (shared, automatic, or confined under an import that can call back) is copied through
  its segment, a scope-checked read that refuses a closed or foreign-thread arena, straight onto
  the scratch stack. Coercing a later element can run guest code (an array's element reads, a
  string's or buffer's messages), which could close an element already lent in place, so once
  every argument is coerced, right before the downcall, the cell checks again that each element it
  lent in place is open and confined to this thread, and otherwise fails the call as a closed
  single buffer's does, releasing the batch. From there nothing can close it: no other thread can
  close a confined arena, and a leaf cannot call back. A batch with nothing lent in place pays one
  branch. Native Image cells lend native memory in place, as for a single buffer.
- A batch is a `Batch`, not a `Borrow`, so single borrows keep their layout. A compiled batch call
  allocates only what lending its elements needs: nothing for native memory, scratch copies and
  scoped copies, a `PinnedObject` per pinned element, an arena per element copied past the scratch
  block, and one array of those owners per call that has any. `tests/truffle/CellsMain.java` and
  `FfmCellsMain.java` measure three small heap arrays, native and scoped segments, and a string
  batch beside a nullable batch at zero bytes per compiled call in both backends.

## Ownership

A `resource` declaration makes each `create` import's cell (every one, for [several constructors](ownership.md#several-constructors)) return a `NativeResource`: a guest-visible
owner that is an interop pointer while open, exposes a `close` member, closes exactly once, and
refuses access from any thread other than its required thread when the resource is confined. The
`destroy` import's cell takes that owner and closes it; a pointer or a foreign owner is rejected, and
a second destroy is a no-op. A failed creation returns `NativeVoid`. `registerCleanup(Cleaner)`
adds an optional cleaner for shared resources; a cleaner thread cannot honor confinement, so confined
owners refuse it. These are the same rules as the existing Native Image ownership API. A create with a writable call buffer writes
that buffer back after the call; if the write-back fails (the guest's buffer shrank, stopped
accepting writes, or its arena closed during the call), the cell destroys the resource the call made,
releasing any parent it held, and throws the write-back failure with any destroy failure attached as
suppressed. The guest never receives an owner it would have to close.

A create declared with a `handle` keeps its C shape for the guest: the guest passes a buffer for
the struct the create writes through, and reads that struct's fields from it afterwards. The
native side never sees that buffer. The cell allocates the struct in memory the runtime owns
(zeroed, of the declared size), passes that, and copies it to the guest's buffer after the call,
on failure too, since the struct may say why. It compares the result with the statuses the
resource lists as `success`, reads the resource pointer from the handle field of its own struct
(or takes that struct's address, for a result initialized in place) and returns the owner.

The struct is freed explicitly, exactly once, with no cleaner: by the cell once the create has
returned for a handle written into a field, and for a resource initialized in place by the
resource's destroy, after the native destroy has returned, on whichever thread destroys it (or by
the cell, if the create fails). In a Native Image it is `calloc`ed and `free`d; on HotSpot it is an
arena of its own, confined for a struct the cell frees and shared for one a resource frees. A
resource the guest forgets is never destroyed, and the native side may still reach the struct it
lives in, so that struct is kept with it rather than freed by the collector.

Keeping the struct out of the guest's reach is what keeps ownership sound. The handle cannot be
replaced between the create writing it and the cell adopting it. A buffer too small for the
struct, a read-only one, a bare pointer, or another resource's owner is refused before the create
is called. A resource initialized in place lives in the runtime's struct until its destroy, so
guest code cannot initialize one struct twice, overwrite a live resource, or free the memory
under it; passing the same buffer again simply makes a second resource. What the guest's buffer
holds is a copy as the create left it.

Any result not listed raises `NativeStatusException`, a `NativeCellException` that carries the
result: `status()` for host code, a readable `status` member for guest code, on an ordinary
runtime error. Success with a null handle is a plain `NativeCellException`. The cell's static
`invoke` is unchanged by any of this: it returns the status and takes the struct's address,
exactly as the C function does, and the caller owns that memory.

A create may take pointers as well as scalars, coerced like any other cell's: a pointer to plain
memory, a byte buffer, or another resource's owner passed where its handle is expected. The native
side may keep any pointer it is given, so a resource created from another one holds it open:
closing the parent while a child is open raises `NativeCellException` and leaves it open, and it
closes normally once its children have. A shared parent that becomes unreachable while a child is
still open is freed when the last child is. A pointer parameter declared
`nocapture=true@explicit_contract` is not retained by the callee, so a resource passed for it is
not held. Plain memory passed to a create (a `NativePointer`, a `NativeBytes`) has no owner the
cell can hold; keeping it valid for as long as the created resource uses it stays with whoever
handed it to the guest.

### Borrows held by a resource

A create declared with `borrow FUNCTION PARAMETER length=PARAMETER lifetime=resource:NAME` keeps
that buffer until the resource it makes is destroyed (see
[ownership](ownership.md#borrows-held-by-a-resource) for the declaration). The
cell lends it through a `HeldBytesCoercion` instead of a `BytesCoercion`, because nothing that ends
with the call can be used for it: no pin and no scratch-stack copy.

| Guest value | What the native side gets | What the borrow keeps until it ends |
| --- | --- | --- |
| `NativeBytes` | its memory, in place (an empty one: the empty-buffer dummy) | a reference to the `NativeBytes`, so an automatic arena's memory stays allocated |
| `HeapBytes`, any other interop buffer | a copy | the copy: `malloc`ed in a Native Image, a shared arena of its own on HotSpot |
| Java string, `TruffleString`, any other interop string | a copy of its UTF-8 bytes, unterminated | the copy |
| interop `null`, `NativePointer.NULL`, host `null` (nullable buffer only) | the null address, length zero | nothing |

A bare pointer has no size and is refused, as for any borrow. The guest sees the create as it
always does: on a listed status the cell hands the borrow to the new owner, which ends it exactly
once, **after** the resource's destroy has returned, however the resource is destroyed (the
destroy cell, its `close` member, the cleaner of a shared resource, or the last child of a parent
held open). A second close or destroy is a no-op and ends nothing again. On any other outcome (a
status not listed, success without a handle, a guest buffer that stops taking the struct, a
coercion or linkage failure) the borrow ends at once with the call, so nothing is held for a
resource that does not exist. Call borrows on the same create still end with the call.

Why each choice:

- **Heap arrays are copied, never pinned.** A pin held until the guest closes the resource would
  keep the collector from moving or freeing the array for as long as the guest chooses, forever for
  a forgotten confined owner, which has no cleaner. The copy also means later guest writes to the
  array do not reach the native side, which the read-only contract requires. It costs one copy of
  the input per create; a create that adopts its input reads all of it at least once anyway.
- **Copies are freed explicitly, on any thread.** A shared resource may be closed, or cleaned, on
  another thread than the one that created it, so the copy cannot live in a confined arena or on
  the creating thread's scratch stack. In a Native Image it is `UnmanagedMemory.malloc`ed and freed
  when the borrow ends; a shared arena would need the image's shared-arena support, which is off
  when the Vector API is enabled. HotSpot uses a shared arena per copy.
- **Native memory is lent in place, and only kept reachable.** Adopting a native input without a
  copy is the point of an adopting create. Keeping the `NativeBytes` reachable keeps an automatic
  arena's memory allocated; memory its owner frees explicitly (a closed arena, a raw address passed
  to `NativeBytes.of`) is the owner's to keep alive while the resource is open, exactly as
  `NativeBytes` already requires for as long as guest code can reach it. An FFM cell passes the
  segment to the create call itself, as it does a call borrow's (see [Borrows](#borrows)), so that
  call refuses a closed segment or one confined to another thread before native code runs, and
  holds a shared arena open while it runs. No scope is held after the call: the FFM API exposes no
  acquire outside a downcall, and one held for as long as a guest keeps a resource open would keep
  its arena from ever closing.
- **Thread confinement is the resource's.** A confined resource closes only on its thread, so its
  borrow ends there; a shared one ends wherever it is closed, which the copies above allow.

The static `invoke` is unchanged: it takes the buffer's address and length and the struct's address
and returns the status, exactly as the C function does, and its caller keeps the buffer alive until
the release.

A create allocates in any case (its owner and the runtime's struct); a held borrow adds the borrow
itself, which escapes into the owner, and a one-element array holding it. Measured from compiled
code in `tests/truffle_integration.py` on `aarch64-apple-darwin`, per create and close: 120 bytes
for a create with a call borrow (the owner, its release state and the struct's holder), 184 bytes
with a held borrow over native memory, and 272 bytes with a held copy of a heap array (the copy's
holder and segment view; the copy itself is native memory of the buffer's length). See [Measurement](#creates) for the time.

Generated array convenience methods pin with a plain `try`/`finally`, not try-with-resources:
javac compiles try-with-resources to `Throwable.addSuppressed`, which Truffle's runtime-compilation
blocklist (`-H:+TruffleCheckBlockListMethods`) rejects on partially evaluated paths. Hand-written
code that runs around a cell on a compiled path should do the same.

## Constants and names

A module that declares constants, enums or flag sets also gets, in `<NativeClass>Truffle`:

- `constants()`, a `NativeConstants` interop object whose members are the constants by name and one object per enum or flag set
  (`constants.Status.ok`; a flag member is its bit's mask). Values use the guest carriers cells return: `u8` and `u16` are
  `int`, `u32` is `long`, and `u64` is the raw bits as a `long`. A member read with a constant name
  folds to the value in compiled code (the lookup cache keys on string equality, with four entries
  per call site; further sites fall back to a `@TruffleBoundary` lookup).
- `<Enum>Names.name(value)` per enum, returning a `TruffleString` or `null` for an unlisted value, with
  overloads for the guest carriers.

`constants` and the `<Enum>Names` classes are reserved, so a cell named `constants` is rejected in such a
module. Cells stay primitive: results are carriers, never enum objects, and a reference changes no cell
signature or leaf status. A Truffle class with no cells still compiles; its `function(String)` always
throws `IllegalArgumentException`.

## Transitions

The hard constraints come from the compiler, not from Myna:

- **No C call that changes the thread state can be compiled into runtime-compiled code.** Since
  elide-dev/graal#196 (25.5.5-elide.26) compiled guest code calls a transitioning binding's AOT stub
  instead, at about 5 ns. Older forks fail the image build with a blocklist violation.
- **Leaves stay leaves.** A `native_leaf` import has no transition, so its cell inlines into compiled
  guest code (0.8–0.9 ns measured) on every fork version. A leaf must not block, call back into
  Java, throw or run long; the seam contract enforces that, and cells never change a binding's leaf
  status.

`truffle_transitions=direct` (the default) emits the direct stub call and needs elide.26 (the
pinned fork) to build a Native Image. `truffle_transitions=boundary` puts each transitioning call behind a
`@TruffleBoundary` static method instead: every fork compiles it, at the cost of a boundary call and
no inlining. Leaves are unaffected by the option. Myna's own fixture uses the default; the generator
tests cover `boundary`.

A cell cannot make a transitioning call cheaper than the transition. Measured from compiled code,
the direct stub call, a generated `boundary` cell and a hand-written `@TruffleBoundary` around the
same `@CFunction` cost the same, with one array pinned or with ten arguments, because the stub call
is itself a call into ahead-of-time code (see [Measurement](#measurement)). What a cell adds over a
hand-written boundary is the contract (coercions, borrow lifetimes, ownership), at the cost of the
type checks on its guest values. The lever for a short call is the import's leaf status: a
`native_leaf` import (the binding ABI 2 default) has no transition and inlines, where
`native_leaf=false` pays the transition on every route.

FFM-backend cells call the module's `MynaFFM` static bindings (`_CriticalDowncall.HANDLE` for a
native leaf, `_Downcall.HANDLE` otherwise, over the `loaderLookup` address) from a static method behind a `@TruffleBoundary`, since those bindings
initialize at run time and invoke a method handle, and report linkage failures as guest errors,
while guest exceptions and fatal VM errors pass through. They need the generated foreign Feature on a Native Image, exactly
like any other FFM consumer; see [Measurement](#measurement) for their cost.

## Safety model

- Leaves: bounded, nonblocking, non-reentrant, enforced by the `native_leaf` contract.
- Transitioning calls may block, call back and take any time.
- Borrows end with the call, except those a create keeps until its resource is destroyed, which
  end exactly once after that destroy. A borrow used after it ends is a consumer bug the runtime
  cannot observe; heap copies are written back and freed on release, pins are released, so nothing
  dangles on the Java side.
- Resources: exactly-once release, thread confinement, no retained referents from cleaners.
- Isolates: every native target is resolved per isolate at run time; the runtime allocates its
  empty-buffer dummy lazily and bakes no address into an image heap.

## Testing

`mise run test` includes the JVM unit tests of `myna-truffle` and `tests/truffle_integration.py`,
which builds `tests/truffle/cells.seam` against a static C fixture and runs the same guest-level
checks (`tests/truffle/CellChecks.java`) twice: FFM cells on HotSpot, and Native Image cells from
runtime-compiled Truffle code (`--macro:truffle-svm`, with a polyglot context that compiles immediately in the foreground, as the
fork's `CFunctionRuntimeCompilationTest` does; the test fails unless each probed root observes
`CompilerDirectives.inCompiledCode()` and stays there). The image keeps the default compile
isolates, which elide-dev/graal#197 made work on the pinned fork. The pinned Truffle jars come from the Elide
GraalVM Maven repository and are verified against `tools/truffle.json`.

## Measurement

[`benchmarks/cells`](../benchmarks/cells/README.md) measures cells from runtime-compiled Truffle
code on a Native Image: `mise run bench:cells-build` then `mise run bench:cells`, or the `Truffle
cell costs` workflow on the dedicated Linux AMD64 machine. Every case is one process running one compiled root
that must observe compiled code; it compares the generated cells (consumer glue and the generic
interop wrapper) with plain Java calls to the same bindings, Truffle NFI as the dynamic-FFI
baseline, and the three borrow strategies by size, retaining raw samples, hashes, commands and
compilation traces as [benchmarking](benchmarking.md) requires.

The checked-in [Linux amd64 baseline](../benchmarks/cells/baselines/wsl2-linux-amd64-2026-11-07.md)
(five processes per case, a shared WSL2 workstation, so advisory) was measured at source revision
`83229a2`, before the per-thread scratch stack, the typed `execute*` methods and the
runtime-compilation fix described [below](#after-the-runtime-compilation-fix). Its copy and string
figures therefore show the earlier per-call confined arena, its borrow and FFM figures include
allocations that no longer happen, and it has none of the `typed-*`, slab or hand-pinned cases. It
has not been regenerated since; the figures below are that baseline's, in ns per call:

| Path | Direct Java call | Cell via glue | Cell via interop wrapper |
|---|---:|---:|---:|
| Native Image leaf | 1.52 | 1.51 | 1.52 |
| Native Image transition (direct stub, elide.26) | 4.87 | 4.87 | 4.87 |
| AOT FFM leaf | 5.49 | 7.54 | — |
| Truffle NFI (libffi), same leaf symbol | — | — | 21.0 |

Leaf and transitioning cells cost exactly their direct calls and allocate nothing, so the
coercions, the `Object[]` argument and the boxed result are all scalar-replaced; the executable
wrapper's `DirectCallNode` hop is inlined too, so the generic interop path needs no language glue
for scalar calls. FFM cells paid about 2 ns and 48 B per call over the direct FFM call in this
baseline. A Java string lent to a C string
parameter costs about 27 ns and 208 B (UTF-8 copy into a confined arena), against NFI's 37 ns for
the same conversion.

Borrows, in this baseline: lending `NativeBytes` cost about 2 ns and one 48-byte `Borrow` over the
raw pointer.
Pinning a heap array is a fixed cost of about 15 ns more, independent of size, while copying adds
about 0.04 ns per byte on top of a similar fixed cost: at 16 bytes pin and copy are within 2.4 ns,
at 256 bytes copying is 12 ns slower, at 4 KiB 180 ns slower. The default pin threshold is
therefore 256 bytes: small arrays are copied so short-lived garbage never pins collector chunks,
and the cost of that choice is bounded by the figures above. The threshold remains overridable and
should be revisited with the hosted ARM data and under GC pressure, which this harness does not
measure. For what each binding kind costs from guest code without cells, see
[calling Myna bindings from Truffle guest code](truffle-guests.md).

### After the runtime-compilation fix

The baseline above predates a fix to what compiled code could inline: `BytesCoercion.execute` and
every FFM cell body needed a class-initialization check, so they were left out of runtime
compilation and called as opaque functions. That accounted for the 48 bytes per borrow, the FFM
cells' allocation and most of their time. Measured before and after on a shared Apple M5 Max
(`aarch64-apple-darwin`, same build settings, three processes per case, guest values held as
non-constants; advisory, and not a checked-in baseline), in ns per call and Java heap bytes per
call:

| Case | Before | After | Direct call |
|---|---:|---:|---:|
| Ten-argument leaf, native buffers (`glue-slab-native`) | 8.41, 96 B | 2.96, 0 B | 3.59 |
| Same through the interop wrapper | 8.51, 96 B | 2.98, 0 B | 3.59 |
| Ten-argument transition (`glue-slab-step-native`) | 12.05, 96 B | 5.56, 0 B | 4.26 |
| Same, heap buffers copied (`glue-slab-heap`, leaf) | 28.66, 96 B | 21.95, 0 B | — |
| Sum of 256 native bytes (`glue-sum-native-256`) | 12.36, 48 B | 12.12, 0 B | 12.2 |
| Sum of 16 copied heap bytes | 14.29, 48 B | 10.48, 0 B | 4.6 |
| Sum of 256 pinned heap bytes, leaf | 20.76, 72 B | 16.84, 24 B | 16.65 by hand |
| Sum of 256 pinned heap bytes, transition | 24.27, 72 B | 20.38, 24 B | 19.29 by hand |
| Native and pinned alternating at one call site | 16.96, 60 B | 14.30, 12 B | — |
| Java string to a C string (`glue-text`) | 20.64, 72 B | 17.63, 24 B | 1.75 |
| FFM leaf cell (`glue-ffm-leaf`) | 9.29, 32 B | 4.63, 0 B | 4.21 |
| FFM transitioning cell | 9.23, 32 B | 4.55, 0 B | 4.26 |

"By hand" is a hand-written `PinnedObject` pin around the same binding; behind a
`@TruffleBoundary` and visible to partial evaluation it costs the same (16.65 and 16.99 ns for the
leaf, 19.29 and 19.51 ns across the transition). A bare transition costs the same on every route:
3.78 ns direct, 3.70 ns through the cell, 3.75 ns behind a hand-written boundary and 3.79 ns
through a `boundary` cell, against 1.03 ns for the leaf. The static `invoke` entry costs the direct
call (3.66 ns for the ten-argument leaf, 4.47 ns for its transition) and allocates nothing from
host code. What remains over the direct call in the ten-argument transition is the type checks on
ten guest values.

### FFM cells lending segments

Measured on the controlled x86-64 host (unclemax, Linux, AMD Ryzen Threadripper PRO 9965WX) at
`535f4d9`, five processes per case, through the typed `executeLong` against the static FFM entry
given the same kind of segment; these are the pairs `benchmarks/gate.py cells` holds to 2%. Every
case allocates 0 B per call. In ns per call:

| Lent to the cell | Cell (`typed-ffm-*`) | Direct call | Difference |
|---|---:|---:|---:|
| 256 bytes, global segment (`sum-native-256`) | 23.695 | 23.696 | -0.0% |
| 256 bytes, confined segment (`sum-confined-256`) | 23.924 | 23.705 | +0.9% |
| 256 bytes, shared segment (`sum-shared-256`) | 29.071 | 28.707 | +1.3% |
| Two global segments, ten arguments (`slab-native`) | 3.232 | 4.331 | -25.4% |
| Two shared segments (`slab-shared`) | 12.037 | 12.034 | +0.0% |
| A global segment and a copied heap array (`slab-mixed`) | 13.112 | 14.190 | -7.6% |

Two shared segments cost 12.60 ns against 12.04 while the cell held both borrows across the call:
the x86-64 loop then kept its result in a stack slot. Calling before borrowing (see
[Borrows](#borrows)) removed that. For one lent buffer the same change measured no gain at this
size (a confined 256-byte buffer: 24.24 to 24.27 ns in three builds, against 23.92 to 24.05 with
the borrow held), so those cells keep their borrow. What a cell pays over the direct call for a
scoped segment is the reads of the guest's buffer and its segment after each call, where the
direct call's segment is a constant.

### Creates

`benchmarks/cells` runs `create` cases: a create and its release per iteration, initializing a
16-byte struct in place from a 256-byte pattern buffer, all leaves. `adopt` keeps its input until the
release, which sums it (a held borrow); `scan` sums it during the call and keeps the sum (a call
borrow). `direct-*` calls the bindings with raw addresses and the caller's own struct; `glue-*` runs
the create cell with native memory lent in place or a heap array (copied: below the pin threshold
for `scan`, always for a held borrow) and closes the owner it returns. Measured on a shared Apple M5
Max (`aarch64-apple-darwin`, five processes per case; advisory, not a checked-in baseline), in ns per
iteration and Java heap bytes per iteration:

| Case | Direct call | Cell, native memory | Cell, heap array |
|---|---:|---:|---:|
| `scan` (call borrow) | 12.4, 0 B | 26.7, 120 B | 37.3, 120 B |
| `adopt` (held borrow) | 12.3, 0 B | 33.1, 184 B | 49.0, 240 B |

These are the figures with the runtime's struct freed explicitly (times from a quiet run, heap
bytes from the final build, which no longer makes a view of the struct in an image); while it came
from an automatic arena the same cases cost 291–427 ns and 258–377 B, almost all of the time the
cleaner registration, phantom-reference processing and collector work behind that arena. What remains over the direct call, by sampling: `calloc` and
`free` of the struct (and `malloc` and `free` of a held copy), the boundary calls that allocate,
copy to the guest and destroy, and the owner and its release state; the heap-array cases add the
copy itself. `benchmarks/gate.py` pairs `glue-create-scan-native-256` and
`glue-create-adopt-native-256` with their direct calls, with allowances that keep this gap from
growing. On the controlled x86-64 host (unclemax, five processes per case, at `e9f004a`, before
the rebase onto #116, which changed only FFM cells) the cells cost 41.3 and 45.3 ns against 21.5
and 21.2 ns for the direct calls (+92.3% and +113.2%); the allowances are +100% and +125%.

### Follow-ups

Findings that are tracked, not blocking:

- An ASCII Java string lent to a C string parameter is written straight onto the scratch stack:
  `glue-text` went from 17.6 ns and 24 B to 15.4 ns and 0 B (same host and method as the table
  above). Other text and guest `TruffleString`s now take the same route; see [Borrows](#borrows)
  and [Measurement](#measurement).
- A byte-pointer parameter without a `borrow` declaration is a C string parameter unless it is
  declared `truffle_buffer`. Pinning is not a win at small sizes: the ten-argument entry with a
  256-byte and a 16-byte heap buffer costs 21.9 ns and 0 B as two terminated copies and 24.4 ns
  and 24 B with the larger one pinned. The fact is for buffers large enough that copying them on
  every call is the cost, and for callees that must not see a terminator.
- A `borrow` now sits beside other pointer parameters, a function may declare several, and a
  buffer may be write-only or nullable (see [Borrows](#borrows)); a resource create may take
  pointers. Still rejected: a pointer result beside a borrow, one length shared by two buffers,
  and length-less buffers, for which `truffle_buffer` is the cells-side answer.
- Not expressible yet: length-less buffers. Borrows that outlive the call are expressible for a
  create's read-only input (`lifetime=resource:NAME`); writable held buffers are not.
- A create cell still costs about 2–3 times its direct call (see [Creates](#creates)). A struct
  that holds a handle field lives only for the call, so it could take the per-thread scratch stack
  instead of `calloc`, which would leave a resource initialized in place as the only create that
  allocates native memory.
- Heap arrays below the pin threshold are copied where a hand-written call would pin in place; at
  16 bytes the copy is faster than the pin (10.5 against 17.3 ns), at 256 bytes they are within
  2 ns. `-Dmyna.truffle.pinThreshold` moves the threshold.
- FFM cells pass the scope of a guest's own segment to the downcall when they lend its memory in
  place (see [Borrows](#borrows)), a held borrow's included, for its create call only (see
  [Borrows held by a resource](#borrows-held-by-a-resource)). Host code calling `invoke` still
  passes raw addresses, whose validity is its own to keep.
- FFM cells over leaf imports are critical: they call the module's static FFM entry, which for a
  native leaf is a critical downcall over the build-time typed adapter. See
  [Measurement](#measurement) for their cost against the direct and handwritten calls.
- Truffle NFI is an internal language: host code cannot `eval("nfi", ...)`, so the benchmark
  carries a two-method language that binds symbols through NFI signature objects
  (`signature.invokeMember("bind", symbol)`). Consumers embedding NFI need the same.
- The pinned toolchain's sysroot predates glibc 2.27, while the distribution's static libffi
  (linked by NFI) references `memfd_create`; images that link NFI need the weak syscall shim from
  `benchmarks/cells/native.c` until the toolchain's sysroot moves.

## Scope and consumers

In `myna-truffle` and the generator: cells, coercions, pointers, buffers, borrows, ownership, the
executable wrapper. In each consumer: exposing a cell as a real JS function or Python callable,
`bun:ffi`-style modules, `toArrayBuffer`, and dynamic (`dlopen` + signature) FFI over Truffle NFI.

Host Java `null` arguments follow the same nullable pointer and byte-buffer rules as interop null values. Non-nullable pointers, byte buffers, and scalar coercions reject them with `NativeCellException`.

## Virtual threads and generational Shenandoah

On Linux AMD64 and macOS ARM64 the Elide 25.7.0-elide.19 image runs compiled cells on continuation-backed
virtual threads with generational Shenandoah. The driver's experimental option help still
mentions serial GC. Test the exact driver and target before deploying. After building the
CLI and JARs, run the combined integration profile with

```sh
MYNA_TRUFFLE_PROFILE=combined mise run test:truffle
```

The profile uses `--gc=shenandoah`, `-H:ShenandoahGCMode=generational`, `-H:+VMContinuations`
and `-H:+VMContinuationsWithRuntimeCompilation`. It checks the collector, rejects platform-backed
virtual threads and exercises scratch isolation with a single carrier. The allocation canary runs
on a platform thread in a separate process because the thread allocation bean does not track
virtual threads. Use `MYNA_TRUFFLE_PROFILE=virtual` to check continuations with serial GC.

Keep scratch ownership on the logical thread. Never cache carrier-local addresses across a park.
Bound concurrent native calls and release buffers promptly. Each virtual thread that uses scratch
can retain a native block until reclamation. Use the checked [ownership wrappers](ownership.md#stack-values-on-virtual-threads)
and keep blocking and reentrant calls on transitioning imports.
