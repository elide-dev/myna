// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.model;

import java.math.BigInteger;
import java.util.*;
import org.jspecify.annotations.Nullable;

/** Language-neutral, immutable ABI model. Source diagnostics are excluded from identity. */
public final class Seam {
  private Seam() {}

  public static final String VERSION = "0.31.0";
  public static final int BINDING_ABI_VERSION = 2;

  /**
   * The target properties a seam's layouts and platform-neutral outputs depend on. Struct sizes,
   * alignments and offsets, scalar widths and Java carriers follow from these alone; the triple
   * itself only selects target-specific LLVM contracts (sub-word argument extension, by-value
   * lowering), which are not part of the fingerprint. {@code charUnsigned} is part of the ABI class
   * because the C {@code char} signedness is target-dependent (signed on x86-64 and Apple arm64,
   * unsigned on AAPCS64 Linux) and the Truffle cells' {@code char} coercion and result conversion
   * must observe it; the property is serialized into the canonical descriptor so equal classes
   * produce equal fingerprints and byte-identical platform-neutral outputs.
   */
  public record TargetAbi(String dataModel, String byteOrder, boolean charUnsigned) {
    public TargetAbi(String dataModel, String byteOrder) {
      this(dataModel, byteOrder, false);
    }

    /** The size of a pointer, a function pointer, {@code usize} and {@code isize}, in bytes. */
    public int pointerBytes() {
      return dataModel.equals("ILP32") ? 4 : 8;
    }

    /** The size of a value of {@code type} on this target, in bytes. */
    public int bytes(Type type) {
      if (type == Scalar.USIZE || type == Scalar.ISIZE) return pointerBytes();
      return type instanceof Scalar s ? s.bytes : pointerBytes();
    }

    /**
     * Whether the Java, Native Image, LLVM and C header backends support this class. They model
     * 64-bit targets only; a 32-bit target takes {@code generate --rust-only}.
     */
    public boolean rustOnly() {
      return pointerBytes() != 8;
    }

    @Override
    public String toString() {
      return dataModel + ", " + byteOrder + "-endian" + (charUnsigned ? ", unsigned char" : "");
    }
  }

  private static final TargetAbi LP64_LITTLE = new TargetAbi("LP64", "little");

  /** AAPCS64 Linux: LP64, little-endian, {@code char} is unsigned. */
  private static final TargetAbi LP64_LITTLE_AAPCS64 = new TargetAbi("LP64", "little", true);

  /**
   * 32-bit WebAssembly: pointers, {@code usize} and {@code isize} are 4 bytes, 64-bit scalars keep
   * 8-byte alignment, and {@code char} is signed.
   */
  private static final TargetAbi ILP32_LITTLE = new TargetAbi("ILP32", "little");

  /** Supported triples and their resolved ABI class. Equal classes share fingerprints. */
  public static final Map<String, TargetAbi> TARGETS =
      Map.of(
          "aarch64-apple-darwin", LP64_LITTLE,
          "x86_64-apple-darwin", LP64_LITTLE,
          "aarch64-unknown-linux-gnu", LP64_LITTLE_AAPCS64,
          "x86_64-unknown-linux-gnu", LP64_LITTLE,
          "x86_64-pc-windows-msvc", new TargetAbi("LLP64", "little"),
          "wasm32-unknown-unknown", ILP32_LITTLE);

  public static TargetAbi targetAbi(@Nullable String triple) {
    TargetAbi abi = triple == null ? null : TARGETS.get(triple);
    if (abi == null) throw new IllegalArgumentException("unsupported target: " + triple);
    return abi;
  }

  /** Binding ABI 2 makes bounded, nonblocking, non-reentrant native imports the default. */
  public static boolean nativeLeaf(Function function) {
    if (function.direction() != Direction.IMPORT) return false;
    Fact fact = function.facts().get("native_leaf");
    return fact == null || (fact.enabled() && fact.approved());
  }

  /**
   * A native leaf bound as a direct {@code @CFunction(transition = NO_TRANSITION)} call ({@code
   * direct_call=true@explicit_contract}) instead of through its linked symbol table. Slower than
   * the default leaf, but it reads nothing from the image heap, so it may run before the heap is
   * mapped: during isolate creation, from SVM's own allocation or startup code.
   */
  public static boolean directCall(Function function) {
    Fact fact = function.facts().get("direct_call");
    return nativeLeaf(function) && fact != null && fact.enabled() && fact.approved();
  }

  public enum Direction {
    IMPORT,
    EXPORT
  }

  public enum Ownership {
    BORROWED,
    OWNED_BY_CALLER,
    OWNED_BY_CALLEE,
    TRANSFERRED_TO_CALLEE,
    TRANSFERRED_TO_CALLER,
    UNSPECIFIED
  }

  public enum Access {
    NONE,
    READ,
    WRITE,
    READ_WRITE,
    UNSPECIFIED,
    /** A read-only NUL-terminated string with no length: read access, up to its terminator. */
    CSTRING
  }

  public enum Provenance {
    EXPLICIT_CONTRACT,
    ABI_DERIVED,
    LANGUAGE_DERIVED,
    COMPILER_PROVEN,
    HEURISTIC
  }

  public enum ErrorConvention {
    NO_FAILURE,
    ABORT,
    INTEGER_SENTINEL,
    NULL_SENTINEL
  }

  public record Fact(String value, Provenance provenance, String explanation) {
    public boolean approved() {
      return provenance == Provenance.EXPLICIT_CONTRACT || provenance == Provenance.COMPILER_PROVEN;
    }

    public boolean enabled() {
      return !value.equals("false");
    }
  }

  public sealed interface Type permits Scalar, Pointer, Named, FunctionPointer, Isolate {
    String text();
  }

  public enum Scalar implements Type {
    VOID("void", 0),
    BOOL("bool", 1),
    /** C {@code char}: signed on x86-64 and Apple arm64, unsigned on AAPCS64 Linux. */
    CHAR("char", 1),
    I8("i8", 1),
    U8("u8", 1),
    I16("i16", 2),
    U16("u16", 2),
    I32("i32", 4),
    U32("u32", 4),
    I64("i64", 8),
    U64("u64", 8),
    /** Pointer-sized: 8 bytes here, and {@link TargetAbi#bytes} gives the target's size. */
    USIZE("usize", 8),
    ISIZE("isize", 8),
    F32("f32", 4),
    F64("f64", 8);
    private final String text;
    public final int bytes;

    Scalar(String text, int bytes) {
      this.text = text;
      this.bytes = bytes;
    }

    public String text() {
      return text;
    }
  }

  public record Pointer(Type pointee) implements Type {
    public String text() {
      return "ptr<" + pointee.text() + ">";
    }
  }

  public record Named(String name) implements Type {
    public String text() {
      return name;
    }
  }

  /** A C function pointer whose signature is a declared {@link Signature}. */
  public record FunctionPointer(String signature) implements Type {
    public String text() {
      return "fn<" + signature + ">";
    }
  }

  /** The Native Image isolate thread, carried through native code as an opaque pointer. */
  public enum Isolate implements Type {
    THREAD;

    public String text() {
      return "isolate_thread";
    }
  }

  public static Type type(String text) {
    for (Scalar s : Scalar.values()) if (s.text().equals(text)) return s;
    if (text.equals(Isolate.THREAD.text())) return Isolate.THREAD;
    if (text.startsWith("fn<") && text.endsWith(">"))
      return new FunctionPointer(text.substring(3, text.length() - 1));
    if (text.startsWith("ptr<") && text.endsWith(">"))
      return new Pointer(type(text.substring(4, text.length() - 1)));
    if (!text.matches("[A-Za-z][A-Za-z0-9_]*"))
      throw new IllegalArgumentException("invalid type: " + text);
    return new Named(text);
  }

  public record Parameter(
      String name,
      Type type,
      boolean nullable,
      Ownership ownership,
      Access access,
      SortedMap<String, Fact> facts,
      @Nullable GroupRef group) {
    public Parameter(
        String name,
        Type type,
        boolean nullable,
        Ownership ownership,
        Access access,
        SortedMap<String, Fact> facts) {
      this(name, type, nullable, ownership, access, facts, null);
    }

    public boolean constPointer() {
      return type instanceof Pointer && (access == Access.READ || access == Access.CSTRING);
    }

    public Parameter {
      facts = Collections.unmodifiableSortedMap(new TreeMap<>(facts));
    }
  }

  public enum Isolation {
    NONE,
    THREAD,
    ATTACH
  }

  public record Function(
      String name,
      String symbol,
      Direction direction,
      Type returns,
      List<Parameter> parameters,
      ErrorConvention error,
      @Nullable String sentinel,
      @Nullable String javaTarget,
      @Nullable String include,
      @Nullable String callback,
      Isolation isolation,
      SortedMap<String, Fact> facts,
      @Nullable GroupRef returnsGroup,
      @Nullable String variadicAfter,
      @Nullable String capture) {
    public Function(
        String name,
        String symbol,
        Direction direction,
        Type returns,
        List<Parameter> parameters,
        ErrorConvention error,
        @Nullable String sentinel,
        @Nullable String javaTarget,
        @Nullable String include,
        @Nullable String callback,
        Isolation isolation,
        SortedMap<String, Fact> facts,
        @Nullable GroupRef returnsGroup,
        @Nullable String variadicAfter) {
      this(
          name,
          symbol,
          direction,
          returns,
          parameters,
          error,
          sentinel,
          javaTarget,
          include,
          callback,
          isolation,
          facts,
          returnsGroup,
          variadicAfter,
          null);
    }

    public boolean isolateThread() {
      return isolation == Isolation.THREAD;
    }

    public boolean attaches() {
      return isolation == Isolation.ATTACH;
    }

    public Function(
        String name,
        String symbol,
        Direction direction,
        Type returns,
        List<Parameter> parameters,
        ErrorConvention error,
        @Nullable String sentinel,
        @Nullable String javaTarget,
        @Nullable String include,
        @Nullable String callback,
        boolean isolateThread,
        SortedMap<String, Fact> facts,
        @Nullable GroupRef returnsGroup,
        @Nullable String variadicAfter) {
      this(
          name,
          symbol,
          direction,
          returns,
          parameters,
          error,
          sentinel,
          javaTarget,
          include,
          callback,
          isolateThread ? Isolation.THREAD : Isolation.NONE,
          facts,
          returnsGroup,
          variadicAfter);
    }

    public Function(
        String name,
        String symbol,
        Direction direction,
        Type returns,
        List<Parameter> parameters,
        ErrorConvention error,
        @Nullable String sentinel,
        @Nullable String javaTarget,
        @Nullable String include,
        @Nullable String callback,
        boolean isolateThread,
        SortedMap<String, Fact> facts) {
      this(
          name,
          symbol,
          direction,
          returns,
          parameters,
          error,
          sentinel,
          javaTarget,
          include,
          callback,
          isolateThread,
          facts,
          null,
          null);
    }

    public Function(
        String name,
        String symbol,
        Direction direction,
        Type returns,
        List<Parameter> parameters,
        ErrorConvention error,
        @Nullable String sentinel,
        @Nullable String javaTarget,
        @Nullable String include,
        @Nullable String callback,
        boolean isolateThread,
        SortedMap<String, Fact> facts,
        @Nullable GroupRef returnsGroup) {
      this(
          name,
          symbol,
          direction,
          returns,
          parameters,
          error,
          sentinel,
          javaTarget,
          include,
          callback,
          isolateThread,
          facts,
          returnsGroup,
          null);
    }

    public List<Parameter> fixedParameters() {
      if (variadicAfter == null) return abiParameters();
      var params = abiParameters();
      for (int i = 0; i < params.size(); i++)
        if (params.get(i).name().equals(variadicAfter)) return params.subList(0, i + 1);
      throw new IllegalArgumentException("unknown variadic_after parameter: " + variadicAfter);
    }

    public Function {
      Objects.requireNonNull(isolation);
      parameters = List.copyOf(parameters);
      facts = Collections.unmodifiableSortedMap(new TreeMap<>(facts));
    }

    /** Only an explicit thread argument appears in the public ABI. */
    public List<Parameter> abiParameters() {
      if (!isolateThread()) return parameters;
      var lowered = new ArrayList<Parameter>();
      lowered.add(
          new Parameter(
              "isolate_thread",
              Isolate.THREAD,
              false,
              Ownership.BORROWED,
              Access.UNSPECIFIED,
              new TreeMap<>()));
      lowered.addAll(parameters);
      return List.copyOf(lowered);
    }
  }

  /** A callback signature, referenced as {@code fn<name>}. */
  public record Signature(
      String name,
      Type returns,
      List<Parameter> parameters,
      @Nullable String javaType,
      @Nullable String ffmTarget,
      @Nullable String ffmSentinel,
      @Nullable GroupRef returnsGroup,
      boolean truffleUpcall) {
    public Signature(String name, Type returns, List<Parameter> parameters) {
      this(name, returns, parameters, null, null, null, null);
    }

    public Signature(
        String name, Type returns, List<Parameter> parameters, @Nullable String javaType) {
      this(name, returns, parameters, javaType, null, null, null);
    }

    public Signature(
        String name,
        Type returns,
        List<Parameter> parameters,
        @Nullable String javaType,
        @Nullable String ffmTarget,
        @Nullable String ffmSentinel) {
      this(name, returns, parameters, javaType, ffmTarget, ffmSentinel, null);
    }

    public Signature(
        String name,
        Type returns,
        List<Parameter> parameters,
        @Nullable String javaType,
        @Nullable String ffmTarget,
        @Nullable String ffmSentinel,
        @Nullable GroupRef returnsGroup) {
      this(name, returns, parameters, javaType, ffmTarget, ffmSentinel, returnsGroup, false);
    }

    public Signature {
      parameters = List.copyOf(parameters);
    }
  }

  /**
   * A struct field; {@code group} names the enum or flag set annotating it, or is null. {@code
   * count}, on a {@code ptr<T>} field, names the integer field of the same struct that counts the
   * elements it points to, or is null. {@code cases} name the group that applies for each value of
   * a tag field ({@code when tag=binary enum=BinaryOp}); a field has cases or a group, not both.
   */
  public record Field(
      String name,
      Type type,
      long offset,
      @Nullable GroupRef group,
      @Nullable String count,
      List<FieldCase> cases) {
    public Field {
      cases = List.copyOf(cases);
    }

    public Field(
        String name, Type type, long offset, @Nullable GroupRef group, @Nullable String count) {
      this(name, type, offset, group, count, List.of());
    }

    public Field(String name, Type type, long offset) {
      this(name, type, offset, null);
    }

    public Field(String name, Type type, long offset, @Nullable GroupRef group) {
      this(name, type, offset, group, null);
    }

    /** This field with {@code c} appended to its cases. */
    public Field withCase(FieldCase c) {
      var all = new ArrayList<>(cases);
      all.add(c);
      return withCases(all);
    }

    /** This field with {@code cases} in place of its own. */
    public Field withCases(List<FieldCase> cases) {
      return new Field(name, type, offset, group, count, cases);
    }
  }

  /** {@code when TAG=VALUE enum=E}: while field {@code tagField} holds {@code value}, read as E. */
  public record FieldCase(String tagField, String value, GroupRef group) {}

  /** A named integer constant: {@code const NAME type=u32 value=0x10}. */
  public record Constant(String name, Scalar type, BigInteger value) {}

  public record EnumValue(String name, BigInteger value) {}

  /** A closed list of named values over an integer carrier; values are sorted by number. */
  public record EnumGroup(String name, Scalar type, List<EnumValue> values) {
    public EnumGroup {
      values = values.stream().sorted(Comparator.comparing(EnumValue::value)).toList();
    }

    /**
     * Whether Java gets {@code int} switch keys for this enum: a 64-bit carrier, which Java cannot
     * switch on, whose every value an {@code int} holds ({@code 0..Integer.MAX_VALUE} when
     * unsigned; when signed, the {@code int} range without {@code Integer.MIN_VALUE}, the key of
     * values outside it).
     */
    public boolean intKeys() {
      return wide() && keyable();
    }

    /** Whether the carrier is 64 bits wide, too wide for a Java {@code switch}. */
    public boolean wide() {
      return type == Scalar.U64
          || type == Scalar.USIZE
          || type == Scalar.I64
          || type == Scalar.ISIZE;
    }

    /**
     * Whether every value is an {@code int} other than {@code Integer.MIN_VALUE}, the key of values
     * no label names: {@code 0..Integer.MAX_VALUE} for an unsigned carrier, the {@code int} range
     * without {@code Integer.MIN_VALUE} for a signed one.
     */
    public boolean keyable() {
      BigInteger min = BigInteger.valueOf(unsignedKeys() ? 0 : Integer.MIN_VALUE + 1L);
      BigInteger max = BigInteger.valueOf(Integer.MAX_VALUE);
      return values.stream()
          .allMatch(v -> v.value().compareTo(min) >= 0 && v.value().compareTo(max) <= 0);
    }

    /** Whether {@code key(long)} reads its value as unsigned: an unsigned carrier. */
    public boolean unsignedKeys() {
      return switch (type) {
        case U8, U16, U32, U64, USIZE -> true;
        default -> false;
      };
    }
  }

  public record FlagBit(String name, int bit) {}

  /**
   * A multi-bit field of a flag word, bits {@code low..high} inclusive: {@code range kind = 8..15}.
   * {@code enumName} names the enum its values belong to, or is null for a raw number.
   */
  public record FlagRange(String name, int low, int high, @Nullable String enumName) {
    public int width() {
      return high - low + 1;
    }

    /** The range's bits in place: {@code ((1 << width) - 1) << low}. */
    public BigInteger mask() {
      return valueMask().shiftLeft(low);
    }

    /** The range's bits shifted down to bit 0: {@code (1 << width) - 1}. */
    public BigInteger valueMask() {
      return BigInteger.ONE.shiftLeft(width()).subtract(BigInteger.ONE);
    }
  }

  /**
   * A set of named bit indices over an integer carrier; bits are sorted by index and ranges by
   * their low bit. {@code cBitfields} opts the set into a generated {@code @CBitfield} accessor
   * struct.
   */
  public record FlagSet(
      String name, Scalar type, List<FlagBit> bits, boolean cBitfields, List<FlagRange> ranges) {
    public FlagSet {
      bits = bits.stream().sorted(Comparator.comparingInt(FlagBit::bit)).toList();
      ranges = ranges.stream().sorted(Comparator.comparingInt(FlagRange::low)).toList();
    }

    public FlagSet(String name, Scalar type, List<FlagBit> bits, boolean cBitfields) {
      this(name, type, bits, cBitfields, List.of());
    }

    public FlagSet(String name, Scalar type, List<FlagBit> bits) {
      this(name, type, bits, false);
    }

    /** Every declared bit: the bits' masks and the ranges' masks. */
    public BigInteger all() {
      BigInteger all = BigInteger.ZERO;
      for (FlagBit b : bits) all = all.setBit(b.bit());
      for (FlagRange r : ranges) all = all.or(r.mask());
      return all;
    }
  }

  public enum GroupKind {
    ENUM,
    FLAGS
  }

  /** A reference from a field, parameter or return to a declared enum or flag set. */
  public record GroupRef(GroupKind kind, String name) {}

  public record Struct(String name, long size, int alignment, List<Field> fields) {
    public Struct {
      fields = List.copyOf(fields);
    }
  }

  /**
   * Explicit lifecycle contract for a unique native allocation.
   *
   * <p>Without a {@code handle}, the create function returns the resource pointer and null means
   * failure. With one, the create function reports through its result and writes the resource where
   * the handle says: {@code PARAMETER.FIELD} names a pointer field of the struct that parameter
   * points to, and a bare {@code PARAMETER} says the struct it points to is the resource itself,
   * initialized in place. {@code success} lists the results that mean the resource exists. Only
   * Truffle cells project the handle forms; the other ownership APIs leave those functions to their
   * raw bindings.
   *
   * <p>A resource may have several constructors ({@code create=a,b}), each validated and projected
   * as a single create is. The ownership APIs name each wrapper after its import, except for a
   * resource with exactly one constructor, whose wrapper keeps the name {@code create}.
   */
  public record Resource(
      String name,
      List<String> creates,
      String destroy,
      boolean shared,
      @Nullable String handle,
      List<Long> success,
      @Nullable String reuse,
      Map<String, String> createHandles) {
    public Resource(
        String name,
        List<String> creates,
        String destroy,
        boolean shared,
        @Nullable String handle,
        List<Long> success,
        @Nullable String reuse) {
      this(name, creates, destroy, shared, handle, success, reuse, Map.of());
    }

    public Resource(
        String name,
        List<String> creates,
        String destroy,
        boolean shared,
        @Nullable String handle,
        List<Long> success) {
      this(name, creates, destroy, shared, handle, success, null);
    }

    public Resource {
      creates = List.copyOf(creates);
      createHandles = Map.copyOf(createHandles);
      success = List.copyOf(success);
    }

    /** Whether {@code function} is one of this resource's constructors. */
    public boolean createdBy(String function) {
      return creates.contains(function);
    }

    /**
     * The name of the ownership wrapper of constructor {@code create}: {@code create} for a
     * resource's only constructor, and the import's own name when there are several.
     */
    public String wrapperName(String create) {
      return creates.size() == 1 ? "create" : create;
    }

    /**
     * The Rust type of a failed constructor's status, with {@code rust_implementation=const} and a
     * handle written through an out-pointer: the resource's name, then {@code Failure}.
     */
    public String rustFailureType() {
      return name + "Failure";
    }

    /** A constructor may name its own output. Reuse keeps the resource default. */
    public @Nullable String handleParameter(String function) {
      return createHandles.getOrDefault(function, handleParameter());
    }

    /** The parameter the create function writes through, or null for a returned pointer. */
    public @Nullable String handleParameter() {
      if (handle == null) return null;
      int dot = handle.indexOf('.');
      return dot < 0 ? handle : handle.substring(0, dot);
    }

    /**
     * The field holding the resource pointer, or null when the pointed-to struct is the resource.
     */
    public @Nullable String handleField() {
      if (handle == null) return null;
      int dot = handle.indexOf('.');
      return dot < 0 ? null : handle.substring(dot + 1);
    }
  }

  /**
   * A byte-buffer borrow. A function may declare several, each with a buffer and a length parameter
   * of its own.
   *
   * @param resource null for {@code lifetime=call}, a borrow valid only for the dynamic extent of
   *     one call; otherwise the resource whose create the function is, for {@code
   *     lifetime=resource:NAME}: the create keeps the buffer until that resource is destroyed
   */
  public record BufferBorrow(
      String function,
      String parameter,
      String length,
      @Nullable String resource,
      @Nullable String count,
      boolean elementsNullable) {
    public BufferBorrow(
        String function, String parameter, String length, @Nullable String resource) {
      this(function, parameter, length, resource, null, false);
    }

    /**
     * A batch of buffers: {@code parameter} is a {@code ptr<ptr<u8>>} array of buffers, {@code
     * length} an integer array of their byte lengths, and {@code count} the scalar number of
     * elements of both.
     */
    public static BufferBorrow batch(
        String function, String sources, String lengths, String count, boolean elementsNullable) {
      return new BufferBorrow(function, sources, lengths, null, count, elementsNullable);
    }

    /** Whether the borrow outlives the call, held by the resource the function creates. */
    public boolean held() {
      return resource != null;
    }

    /** Whether the borrow is a batch: an array of buffers with a parallel array of lengths. */
    public boolean batch() {
      return count != null;
    }
  }

  /**
   * Optional Native Image build integration, without dependencies on hosted SDK classes. {@code
   * stackValues} selects the stack allocation of the ownership wrappers.
   */
  public record NativeConfig(
      @Nullable String cContext,
      @Nullable String cLibrary,
      boolean requireStatic,
      NativeStackValues stackValues) {
    public NativeConfig {
      stackValues = Objects.requireNonNullElse(stackValues, NativeStackValues.CHECKED);
    }
  }

  /**
   * How the Native Image ownership wrappers ({@code native_stack_values}) allocate the out slots,
   * empty-buffer dummies and batch arrays they lend to a native call.
   */
  public enum NativeStackValues {
    /**
     * {@code org.graalvm.nativeimage.StackValue}, which throws on a virtual thread outside
     * {@code @Uninterruptible} code.
     */
    CHECKED,
    /**
     * The Elide fork's {@code UnsafeStackValue}, which skips that check. Each stack address is
     * taken immediately before the one native call that uses it, and is dead before any consumer
     * code, callback or blocking call runs, so a virtual thread cannot migrate while it is live.
     */
    UNSAFE
  }

  /** Whether the module's Native Image ownership wrappers use {@link NativeStackValues#UNSAFE}. */
  public static boolean unsafeStackValues(Module m) {
    return m.nativeConfig() != null && m.nativeConfig().stackValues() == NativeStackValues.UNSAFE;
  }

  /** Which generated binding a Truffle cell calls. */
  public enum TruffleBackend {
    /** The Native Image bindings: inlined leaves, or the transitioning stub. */
    NATIVE,
    /** The FFM bindings, for consumers that also run on HotSpot. */
    FFM
  }

  /** How cells treat integer arguments outside a carrier's range. */
  public enum TruffleCoercion {
    STRICT,
    WRAP
  }

  /** How a cell over a transitioning Native Image binding reaches its AOT stub. */
  public enum TruffleTransitions {
    /** Compiled guest code calls the stub directly; needs elide-dev/graal#196 (25.5.5-elide.26). */
    DIRECT,
    /** The call sits behind a Truffle boundary, which any fork compiles, at a boundary's cost. */
    BOUNDARY
  }

  /** How Rust code that implements a module's imports is bound to them. */
  public enum RustBinding {
    /** No implementer items. */
    NONE,
    /**
     * {@code rust_implementation=trait}: a safe trait, and a macro that defines the entry points.
     */
    TRAIT,
    /**
     * {@code rust_implementation=const}: the trait bound at compile time. Each entry point is a
     * function generic over the implementation, the contracts an implementation's types can break
     * are constant assertions, and the macro only exports the symbols.
     */
    CONST;

    /** The option's value, as the DSL and {@code seam.json} spell it. */
    public String text() {
      return name().toLowerCase(Locale.ROOT);
    }
  }

  /** Opt-in Truffle cell generation for a module's imports. */
  public record TruffleConfig(
      TruffleBackend backend, TruffleCoercion coercion, TruffleTransitions transitions) {}

  /**
   * Whether a Truffle cell lends bytes to this parameter (buffers, strings) rather than passing an
   * address: a byte pointer with a declared access.
   */
  public static boolean lendsBytes(Parameter parameter) {
    return !parameter.facts().containsKey("truffle_owner")
        && parameter.type() instanceof Pointer p
        && (p.pointee() == Scalar.U8 || p.pointee() == Scalar.I8 || p.pointee() == Scalar.CHAR)
        && (parameter.access() == Access.READ
            || parameter.access() == Access.CSTRING
            || parameter.access() == Access.READ_WRITE
            || parameter.access() == Access.WRITE);
  }

  /** Whether a module import gets a Truffle cell: every import does unless it opts out. */
  public static boolean truffleCell(Module module, Function function) {
    if (module.truffleConfig() == null || function.direction() != Direction.IMPORT) return false;
    Fact fact = function.facts().get("truffle_cell");
    return fact == null || fact.enabled();
  }

  public static final String DEFAULT_JAVA_PACKAGE = "dev.elide.myna.generated";

  /**
   * {@code javaPackage}/{@code javaClass} are null unless the descriptor names them. {@code
   * abiDeclared} is true when the module line names {@code abi=}: only then is {@code abiVersion}
   * emitted as the {@code ABI_VERSION} constant (the canonical JSON records the version either
   * way).
   */
  public record Module(
      String name,
      int abiVersion,
      @Nullable String targetTriple,
      @Nullable String javaPackage,
      @Nullable String javaClass,
      List<String> opaqueTypes,
      List<Struct> structs,
      List<Signature> callbacks,
      List<Function> functions,
      List<Resource> resources,
      List<BufferBorrow> borrows,
      @Nullable NativeConfig nativeConfig,
      @Nullable TruffleConfig truffleConfig,
      List<Constant> constants,
      List<EnumGroup> enums,
      List<FlagSet> flagSets,
      boolean abiDeclared,
      RustBinding rustBinding,
      Persisted.Declarations persisted,
      Snapshots.Declarations snapshots) {
    /** A module without arena snapshots. */
    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig,
        List<Constant> constants,
        List<EnumGroup> enums,
        List<FlagSet> flagSets,
        boolean abiDeclared,
        RustBinding rustBinding,
        Persisted.Declarations persisted) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          abiDeclared,
          rustBinding,
          persisted,
          Snapshots.Declarations.EMPTY);
    }

    /** A module whose Rust implementer items are the trait's, or none. */
    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig,
        List<Constant> constants,
        List<EnumGroup> enums,
        List<FlagSet> flagSets,
        boolean abiDeclared,
        boolean rustImplementation,
        Persisted.Declarations persisted) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          abiDeclared,
          rustImplementation ? RustBinding.TRAIT : RustBinding.NONE,
          persisted);
    }

    /** A module without persisted formats. */
    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig,
        List<Constant> constants,
        List<EnumGroup> enums,
        List<FlagSet> flagSets,
        boolean abiDeclared,
        boolean rustImplementation) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          abiDeclared,
          rustImplementation,
          Persisted.Declarations.EMPTY);
    }

    /** A module without the opt-in Rust implementer trait ({@code rust_implementation=trait}). */
    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig,
        List<Constant> constants,
        List<EnumGroup> enums,
        List<FlagSet> flagSets,
        boolean abiDeclared) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          abiDeclared,
          false);
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig,
        List<Constant> constants,
        List<EnumGroup> enums,
        List<FlagSet> flagSets) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          false);
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig,
        @Nullable TruffleConfig truffleConfig) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          List.of(),
          List.of(),
          List.of());
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows,
        @Nullable NativeConfig nativeConfig) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          null);
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions,
        List<Resource> resources,
        List<BufferBorrow> borrows) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          null,
          null);
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Function> functions) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          List.of(),
          functions,
          List.of(),
          List.of());
    }

    public Module(
        String name,
        int abiVersion,
        @Nullable String targetTriple,
        @Nullable String javaPackage,
        @Nullable String javaClass,
        List<String> opaqueTypes,
        List<Struct> structs,
        List<Signature> callbacks,
        List<Function> functions) {
      this(
          name,
          abiVersion,
          targetTriple,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          List.of(),
          List.of());
    }

    public Module {
      resources = resources.stream().sorted(Comparator.comparing(Resource::name)).toList();
      borrows =
          borrows.stream()
              .sorted(
                  Comparator.comparing(BufferBorrow::function)
                      .thenComparing(BufferBorrow::parameter))
              .toList();
      opaqueTypes = opaqueTypes.stream().sorted().toList();
      callbacks = callbacks.stream().sorted(Comparator.comparing(Signature::name)).toList();
      structs = structs.stream().sorted(Comparator.comparing(Struct::name)).toList();
      functions = functions.stream().sorted(Comparator.comparing(Function::symbol)).toList();
      constants = constants.stream().sorted(Comparator.comparing(Constant::name)).toList();
      enums = enums.stream().sorted(Comparator.comparing(EnumGroup::name)).toList();
      flagSets = flagSets.stream().sorted(Comparator.comparing(FlagSet::name)).toList();
      structs = canonicalCases(structs, enums);
      persisted = Objects.requireNonNullElse(persisted, Persisted.Declarations.EMPTY);
      snapshots = Objects.requireNonNullElse(snapshots, Snapshots.Declarations.EMPTY);
    }

    /**
     * Each tagged field's cases in canonical order: by tag field, then by the tag enum's value
     * number, so the order of {@code when} lines never changes the fingerprint. Values the enum
     * does not declare (rejected by validation) sort last, by name.
     */
    private static List<Struct> canonicalCases(List<Struct> structs, List<EnumGroup> enums) {
      if (structs.stream().flatMap(s -> s.fields().stream()).allMatch(f -> f.cases().size() < 2))
        return structs;
      var result = new ArrayList<Struct>();
      for (Struct s : structs) {
        var fields = new ArrayList<Field>();
        for (Field f : s.fields()) {
          Comparator<FieldCase> order =
              Comparator.comparing(FieldCase::tagField)
                  .thenComparing(
                      c -> caseValue(s, enums, c), Comparator.nullsLast(Comparator.naturalOrder()))
                  .thenComparing(FieldCase::value);
          fields.add(f.withCases(f.cases().stream().sorted(order).toList()));
        }
        result.add(new Struct(s.name(), s.size(), s.alignment(), fields));
      }
      return List.copyOf(result);
    }

    private static @Nullable BigInteger caseValue(Struct s, List<EnumGroup> enums, FieldCase c) {
      for (Field tag : s.fields())
        if (tag.name().equals(c.tagField())
            && tag.group() != null
            && tag.group().kind() == GroupKind.ENUM)
          for (EnumGroup e : enums)
            if (e.name().equals(tag.group().name()))
              for (EnumValue v : e.values()) if (v.name().equals(c.value())) return v.value();
      return null;
    }

    public Module withTarget(String target) {
      return new Module(
          name,
          abiVersion,
          target,
          javaPackage,
          javaClass,
          opaqueTypes,
          structs,
          callbacks,
          functions,
          resources,
          borrows,
          nativeConfig,
          truffleConfig,
          constants,
          enums,
          flagSets,
          abiDeclared,
          rustBinding,
          persisted,
          snapshots);
    }

    /** Whether the module generates Rust implementer items, in either binding. */
    public boolean rustImplementation() {
      return rustBinding != RustBinding.NONE;
    }

    /**
     * The Rust trait an implementation of this module's imports implements, with {@code
     * rust_implementation}: the module name in upper camel case, then {@code Implementation}.
     */
    public String rustImplementationTrait() {
      return rustName("Implementation");
    }

    /**
     * The Rust type that binds an implementation of this module's imports at compile time, with
     * {@code rust_implementation=const}: the module name in upper camel case, then {@code Binding}.
     */
    public String rustBindingType() {
      return rustName("Binding");
    }

    /** The Rust table of a binding's entry points: the module name, then {@code Entries}. */
    public String rustEntriesType() {
      return rustName("Entries");
    }

    private String rustName(String suffix) {
      var out = new StringBuilder();
      for (String part : name.split("[^A-Za-z0-9]+", -1))
        if (!part.isEmpty())
          out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
      return out.append(suffix).toString();
    }

    /**
     * Whether the module declares persisted formats and no call boundary: no opaque, struct,
     * callback, function, resource or borrow, and no Truffle cells. Such a module generates only
     * its records ({@code seam.rs}, the constants class), {@code seam.json}, {@code seam.abi} and
     * the format files, without the C header, LLVM contracts or Native Image and FFM bindings.
     */
    public boolean formatsOnly() {
      return (!persisted.families().isEmpty() || !snapshots.snapshots().isEmpty())
          && opaqueTypes.isEmpty()
          && structs.isEmpty()
          && callbacks.isEmpty()
          && functions.isEmpty()
          && resources.isEmpty()
          && borrows.isEmpty()
          && truffleConfig == null;
    }

    /** Whether the module emits named constants: consts, groups, or the declared ABI version. */
    public boolean declaresConstants() {
      return abiDeclared || !constants.isEmpty() || !enums.isEmpty() || !flagSets.isEmpty();
    }

    /** The declared enum named {@code name}, or null. */
    public @Nullable EnumGroup enumGroup(String name) {
      for (EnumGroup e : enums) if (e.name().equals(name)) return e;
      return null;
    }

    /**
     * The enum a struct field's {@code enum=} or {@code when ... enum=} names when its carrier is
     * narrower than the field's type (a narrowed reference), or null: the field keeps its raw
     * integer type, and readers check that the raw value fits the enum's carrier.
     */
    public @Nullable EnumGroup narrowed(@Nullable GroupRef ref, Type fieldType) {
      if (ref == null || ref.kind() != GroupKind.ENUM) return null;
      EnumGroup e = enumGroup(ref.name());
      return e == null || e.type() == fieldType ? null : e;
    }

    /** The group a field's own type spells: its reference unless that reference narrows. */
    public @Nullable GroupRef fieldTypeGroup(Field f) {
      return narrowed(f.group(), f.type()) == null ? f.group() : null;
    }

    /**
     * Whether Java gets {@code int} switch keys for {@code e}: its values are {@link
     * EnumGroup#keyable keyable}, and its carrier is 64 bits wide or a struct field references it
     * narrowed, so a {@code key(long)} reads the field's wide value.
     */
    public boolean intKeys(EnumGroup e) {
      if (!e.keyable()) return false;
      if (e.wide()) return true;
      for (Struct s : structs)
        for (Field f : s.fields()) {
          if (e.equals(narrowed(f.group(), f.type()))) return true;
          for (FieldCase c : f.cases()) if (e.equals(narrowed(c.group(), f.type()))) return true;
        }
      return false;
    }

    public List<Signature> callbacksInDependencyOrder() {
      var remaining = new ArrayList<>(callbacks);
      var ordered = new ArrayList<Signature>();
      var declared = new HashSet<String>();
      while (!remaining.isEmpty()) {
        int before = remaining.size();
        remaining.removeIf(callback -> {
          if (callback.returns() instanceof FunctionPointer ref
              && !declared.contains(ref.signature())) return false;
          for (Parameter parameter : callback.parameters())
            if (parameter.type() instanceof FunctionPointer ref
                && !declared.contains(ref.signature())) return false;
          declared.add(callback.name());
          ordered.add(callback);
          return true;
        });
        if (remaining.size() == before)
          throw new IllegalArgumentException(
              "cyclic callback dependency involving " + remaining.getFirst().name());
      }
      return ordered;
    }

    public String javaPackageName() {
      return javaPackage == null ? DEFAULT_JAVA_PACKAGE : javaPackage;
    }

    /** The Native Image class; FFM and Feature classes take it as a prefix when it is named. */
    public String nativeClass() {
      return javaClass == null ? "MynaNative" : javaClass;
    }

    /**
     * The resources every ownership API wraps: those whose create returns the pointer. The handle
     * forms are projected by Truffle cells only.
     */
    public List<Resource> returnedResources() {
      return resources.stream().filter(r -> r.handle() == null).toList();
    }

    /**
     * Whether a resource's constructors report a status and write its pointer through a {@code
     * ptr<ptr<R>>} out-parameter ({@code handle=PARAMETER}), rather than initializing a struct in
     * place: the usual C shape for "status plus handle".
     */
    public boolean outPointer(Resource r) {
      if (r.handle() == null || r.handleField() != null) return false;
      Type slot = new Pointer(new Pointer(new Named(r.name())));
      for (Function f : functions)
        if (r.createdBy(f.name()))
          for (Parameter p : f.parameters())
            if (p.name().equals(r.handleParameter(f.name()))) return p.type().equals(slot);
      return false;
    }

    /**
     * The resources the Rust, Native Image and FFM ownership APIs own: those whose constructors
     * return their pointer, and those that write it through an out-parameter.
     */
    public List<Resource> ownedResources() {
      return resources.stream().filter(r -> r.handle() == null || outPointer(r)).toList();
    }

    /**
     * The borrows that call-scoped wrappers project: every borrow of a function none of whose
     * buffers a resource holds. A held buffer outlives the call, which only a Truffle cell's owner
     * can express, so the other backends leave such a function to its raw binding.
     */
    public List<BufferBorrow> callBorrows() {
      var holding = new HashSet<String>();
      for (BufferBorrow b : borrows) if (b.held()) holding.add(b.function());
      return borrows.stream().filter(b -> !holding.contains(b.function())).toList();
    }

    public String ownershipClass() {
      return javaClass == null ? "MynaOwnership" : javaClass + "Ownership";
    }

    public String ffmClass() {
      return javaClass == null ? "MynaFFM" : javaClass + "FFM";
    }

    public String foreignFeatureClass() {
      return javaClass == null ? "MynaForeignFeature" : javaClass + "ForeignFeature";
    }

    /** The dependency-free class of literal constants, flag predicates and name functions. */
    public String constantsClass() {
      return nativeClass() + "Constants";
    }

    /** The {@code @CContext} directives class of the Native Image output. */
    public String directivesClass() {
      return nativeClass() + "Directives";
    }

    public String truffleClass() {
      return javaClass == null ? "MynaTruffle" : javaClass + "Truffle";
    }
  }
}
