// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.serialize.Fingerprint;
import dev.elide.myna.serialize.SeamJson;
import java.math.BigInteger;
import java.util.*;
import org.jspecify.annotations.Nullable;

/**
 * Typed Truffle cells over the module's existing bindings: one {@code NativeCell} per import, with
 * language-neutral coercions from {@code myna-truffle}. A cell adds no native-call machinery; the
 * binding it calls (a Native Image leaf or transition, or an FFM handle) decides how the call
 * compiles. Generated cells use no Truffle DSL, so consumers compile them against {@code
 * myna-truffle} and the public Truffle API only.
 */
public final class TruffleCells implements Backend {
  private static final String RUNTIME = "dev.elide.myna.truffle.";

  public String filename(Module module) {
    return module.truffleClass() + ".java";
  }

  /** Byte-pointee pointers lend bytes (buffers, strings); every other pointer is an address. */
  static boolean bytePointer(Type type) {
    return type instanceof Pointer p
        && (p.pointee() == Scalar.U8 || p.pointee() == Scalar.I8 || p.pointee() == Scalar.CHAR);
  }

  /**
   * Whether an integer scalar narrows as unsigned. The fixed unsigned scalars are always zero;
   * {@code char} is target-dependent and follows {@code charUnsigned} (AAPCS64 Linux treats it as
   * unsigned, x86-64 and Apple arm64 as signed).
   */
  private static boolean unsigned(Type type, boolean charUnsigned) {
    return type == Scalar.U8
        || type == Scalar.U16
        || type == Scalar.U32
        || type == Scalar.U64
        || type == Scalar.USIZE
        || (charUnsigned && type == Scalar.CHAR);
  }

  /** The resource a pointer type points to, or null when its pointee is not a declared resource. */
  private static @Nullable String resourceType(Module m, Parameter p) {
    Fact owner = p.facts().get("truffle_owner");
    if (owner != null) return owner.enabled() ? owner.value() : null;
    Type type = p.type();
    if (!(type instanceof Pointer pointer) || !(pointer.pointee() instanceof Named named))
      return null;
    return m.resources().stream().anyMatch(r -> r.name().equals(named.name()))
        ? named.name()
        : null;
  }

  /** Whether the parameter opted out of C string treatment with {@code truffle_buffer}. */
  private static boolean rawBytes(Parameter p) {
    Fact fact = p.facts().get("truffle_buffer");
    return fact != null && fact.enabled();
  }

  /**
   * The guest-facing shape of one cell. Every borrowed length drops out of the guest signature: the
   * guest passes each buffer and the cell derives its byte count.
   */
  private record Cell(
      Function function,
      CallBorrows borrows,
      @Nullable Resource creates,
      @Nullable Resource destroys,
      @Nullable Resource reuse) {
    boolean isLength(Parameter p) {
      // A batch's lengths array and count drop out too: the cell derives both from its elements.
      return borrows.derived(p);
    }

    boolean isBuffer(Parameter p) {
      return borrows.buffer(p) != null;
    }

    /** Whether the buffer outlives the call, kept by the resource the create makes. */
    boolean isHeld(Parameter p) {
      BufferBorrow b = borrows.buffer(p);
      return b != null && b.held();
    }

    int arity() {
      if (destroys != null) return 1;
      return (int) function.parameters().stream().filter(p -> !isLength(p)).count();
    }
  }

  private static Cell cell(Module m, Function f) {
    return new Cell(
        f,
        CallBorrows.of(m, f),
        m.resources().stream().filter(r -> r.createdBy(f.name())).findFirst().orElse(null),
        m.resources().stream().filter(r -> r.destroy().equals(f.name())).findFirst().orElse(null),
        m.resources().stream().filter(r -> f.name().equals(r.reuse())).findFirst().orElse(null));
  }

  public String generate(Module m) {
    return generate(m, new Fingerprint(m));
  }

  public String generate(Module m, Fingerprint abi) {
    String fingerprint = abi.valueFor(m);
    TruffleConfig config = requireNonNull(m.truffleConfig());
    boolean ffm = config.backend() == TruffleBackend.FFM;
    String bindings = ffm ? m.ffmClass() : m.nativeClass();
    boolean charUnsigned = Seam.targetAbi(m.targetTriple()).charUnsigned();
    var cells = new ArrayList<Cell>();
    for (Function f : m.functions()) if (Seam.truffleCell(m, f)) cells.add(cell(m, f));
    var imports = new TreeSet<String>();
    imports.add(RUNTIME + "NativeCell");
    imports.add(RUNTIME + "NativeFunction");
    var body = new StringBuilder();
    for (Cell cell : cells) emit(m, cell, config, ffm, bindings, charUnsigned, imports, body);
    for (Signature callback : m.callbacks())
      if (callback.truffleUpcall()) TruffleUpcalls.generate(m, callback, imports, body);
    if (ffm && !cells.isEmpty()) helpers(imports, body);
    if (declaresConstants(m)) imports.add(RUNTIME + "NativeConstants");
    if (!m.enums().isEmpty()) imports.add("com.oracle.truffle.api.strings.TruffleString");
    var out =
        new StringBuilder(
            "// Generated by myna. Truffle cells over the "
                + (ffm ? "FFM" : "Native Image")
                + " bindings; every cell calls "
                + bindings
                + ".\n"
                + "package "
                + m.javaPackageName()
                + ";\n\n");
    for (String i : imports) out.append("import ").append(i).append(";\n");
    out.append("\n/** Truffle cells for seam {@code ")
        .append(m.name())
        .append("}. */\npublic final class ")
        .append(m.truffleClass())
        .append(" {\n    private ")
        .append(m.truffleClass())
        .append("() {}\n")
        .append(
            "    /** Canonical ABI fingerprint of the seam descriptor. */\n"
                + "    public static final String ABI_FINGERPRINT = ")
        .append(SeamJson.quote(fingerprint))
        .append(";\n")
        .append("    /** Logical names of every generated cell, in symbol order. */\n")
        .append("    public static final java.util.List<String> CELLS = java.util.List.of(")
        .append(
            String.join(
                ", ", cells.stream().map(c -> SeamJson.quote(c.function().name())).toList()))
        .append(");\n")
        .append(
            "    /** A fresh executable per call: a cell holds call-site profiles and is adopted"
                + " once.\n"
                + "     * @param name the logical cell name\n"
                + "     * @return a fresh executable function\n"
                + "     */\n")
        .append("    public static NativeFunction function(String name) {\n");
    if (cells.isEmpty())
      // A switch expression needs a result: a module of only constants has no cell to return.
      out.append("        throw new IllegalArgumentException(\"no Truffle cell: \" + name);\n")
          .append("    }\n");
    else {
      out.append("        return switch (name) {\n");
      for (Cell cell : cells)
        out.append("            case ")
            .append(SeamJson.quote(cell.function().name()))
            .append(" -> ")
            .append(cell.function().name())
            .append("();\n");
      out.append(
              "            default -> throw new IllegalArgumentException(\"no Truffle cell: \" +"
                  + " name);\n")
          .append("        };\n    }\n");
    }
    for (Cell cell : cells)
      out.append("    /** Creates a fresh guest executable for {@code ")
          .append(cell.function().name())
          .append(
              "}.\n"
                  + "     * @return a fresh executable function\n"
                  + "     */\n"
                  + "    public static NativeFunction ")
          .append(cell.function().name())
          .append("() {\n        return new ")
          .append(cell.function().name())
          .append("_Cell().function();\n    }\n");
    constants(m, out);
    return out.append(body).append("}\n").toString();
  }

  /** Whether the module declares anything {@link #constants} emits. */
  static boolean declaresConstants(Module m) {
    return !m.constants().isEmpty() || !m.enums().isEmpty() || !m.flagSets().isEmpty();
  }

  /**
   * The guest-visible {@code constants()} object and one {@code <Enum>Names} class per enum. Both
   * are built when the class initializes (at image build time in a Native Image): members and names
   * are constants a compiled guest folds, and cells are unchanged.
   */
  private static void constants(Module m, StringBuilder out) {
    if (!declaresConstants(m)) return;
    var names = new ArrayList<String>();
    var values = new ArrayList<String>();
    for (Constant c : m.constants()) {
      names.add(c.name());
      values.add(guestLiteral(c.type(), c.value()));
    }
    for (EnumGroup e : m.enums()) {
      names.add(e.name());
      values.add(
          group(
              e.values().stream().map(EnumValue::name).toList(),
              e.values().stream().map(v -> guestLiteral(e.type(), v.value())).toList(),
              "                    "));
    }
    for (FlagSet f : m.flagSets()) {
      names.add(f.name());
      var members = new ArrayList<String>();
      var masks = new ArrayList<String>();
      for (FlagBit b : f.bits()) {
        members.add(b.name());
        masks.add(guestLiteral(f.type(), flagMask(f.type(), b.bit())));
      }
      // A range is its shift and its in-place mask, as the other backends name them.
      for (FlagRange r : f.ranges()) {
        members.add(r.name() + "_width");
        masks.add(guestLiteral(f.type(), BigInteger.valueOf(r.width())));
        members.add(r.name() + "_shift");
        masks.add(guestLiteral(f.type(), BigInteger.valueOf(r.low())));
        members.add(r.name() + "_mask");
        masks.add(guestLiteral(f.type(), carrierBits(f.type(), r.mask())));
      }
      values.add(group(members, masks, "                    "));
    }
    out.append("    private static final NativeConstants CONSTANTS =\n")
        .append("            ")
        .append(group(names, values, "        "))
        .append(";\n")
        .append(
            "    /**\n"
                + "     * The seam's consts, enums and flag sets as one guest-visible object, built"
                + " when this\n"
                + "     * class initializes: {@code constants.Status.ok} reads a number that a"
                + " compiled guest\n"
                + "     * folds. Flag members are the masks of their bits. Each value is what a"
                + " cell returning\n"
                + "     * its carrier gives a guest: unsigned values below 64 bits are their"
                + " number.\n"
                + "     *\n"
                + "     * @return the guest-visible constants object\n"
                + "     */\n")
        .append("    public static NativeConstants constants() {\n")
        .append("        return CONSTANTS;\n    }\n");
    if (!m.enums().isEmpty()) out.append(Types.NULLABILITY);
    for (EnumGroup e : m.enums()) {
      String carrier = Types.java(e.type());
      out.append("    /** Names of enum ")
          .append(e.name())
          .append(": ")
          .append(e.type().text())
          .append(". */\n    public static final class ")
          .append(e.name())
          .append("Names {\n        private ")
          .append(e.name())
          .append("Names() {}\n");
      for (EnumValue v : e.values())
        out.append("        private static final TruffleString ")
            .append(v.name().toUpperCase(Locale.ROOT))
            .append(" =\n                TruffleString.fromConstant(")
            .append(SeamJson.quote(v.name()))
            .append(", TruffleString.Encoding.UTF_8);\n");
      out.append(
              "        /**\n"
                  + "         * The declared name of a value, or null when the enum does not list"
                  + " it. Folds to a\n"
                  + "         * constant for a constant value; no boundary.\n"
                  + "         *\n"
                  + "         * @param value the raw carrier value\n"
                  + "         * @return the declared member name, or {@code null}\n"
                  + "         */\n")
          .append("        @Myna$Annotations.Nullable public static TruffleString name(")
          .append(carrier)
          .append(" value) {\n");
      nameBody(e, carrier, v -> literal(e.type(), v.value()), out);
      String guest = typed(e.type())[0];
      if (!guest.equals(carrier)) {
        out.append("        }\n")
            .append(
                "        /**\n"
                    + "         * The same, for the value as a cell returns it: no narrowing"
                    + " needed.\n"
                    + "         *\n"
                    + "         * @param value the guest cell carrier value\n"
                    + "         * @return the declared member name, or {@code null}\n"
                    + "         */\n")
            .append("        @Myna$Annotations.Nullable public static TruffleString name(")
            .append(guest)
            .append(" value) {\n");
        nameBody(e, guest, v -> guestLiteral(e.type(), v.value()), out);
      }
      out.append("        }\n    }\n");
    }
  }

  /** A switch over {@code value} (an if chain for {@code long}, which Java cannot switch on). */
  private static void nameBody(
      EnumGroup e,
      String carrier,
      java.util.function.Function<EnumValue, String> literal,
      StringBuilder out) {
    if (carrier.equals("long")) {
      for (EnumValue v : e.values())
        out.append("            if (value == ")
            .append(literal.apply(v))
            .append(") return ")
            .append(v.name().toUpperCase(Locale.ROOT))
            .append(";\n");
      out.append("            return null;\n");
      return;
    }
    out.append("            switch (value) {\n");
    for (EnumValue v : e.values())
      out.append("                case ")
          .append(literal.apply(v))
          .append(": return ")
          .append(v.name().toUpperCase(Locale.ROOT))
          .append(";\n");
    out.append("                default: return null;\n            }\n");
  }

  /** {@code new NativeConstants(names, values)} for one level of members, one per line. */
  private static String group(List<String> names, List<String> values, String indent) {
    String inner = indent + "        ";
    return "new NativeConstants(\n"
        + inner
        + "new String[] {"
        + String.join(", ", names.stream().map(SeamJson::quote).toList())
        + "},\n"
        + inner
        + "new Object[] {\n"
        + inner
        + "    "
        + String.join(",\n" + inner + "    ", values)
        + "\n"
        + inner
        + "})";
  }

  /**
   * A value as a literal of the carrier's same-width signed Java type: raw bits, so {@code u64}
   * above {@code Long.MAX_VALUE} is negative, like a cell result.
   */
  private static String literal(Scalar type, BigInteger value) {
    long bits = value.longValue();
    return switch (Types.java(type)) {
      case "byte" -> Byte.toString((byte) bits);
      case "short" -> Short.toString((short) bits);
      case "int" -> Integer.toString((int) bits);
      default -> Long.toString(bits) + "L";
    };
  }

  /**
   * The mask of {@code bit} as a value of {@code type}: on a signed carrier the sign bit is the
   * carrier's most negative value, which is what a cell returning that mask gives a guest (i8 and
   * i16 results are sign-extended, i32 and i64 stay signed). Unsigned carriers keep the power of
   * two.
   */
  private static BigInteger flagMask(Scalar type, int bit) {
    return carrierBits(type, BigInteger.ONE.shiftLeft(bit));
  }

  /** A mask as a value of {@code type}: with the sign bit set, a signed carrier's negative. */
  private static BigInteger carrierBits(Scalar type, BigInteger mask) {
    int width = type.bytes * 8;
    boolean signed =
        switch (type) {
          case I8, I16, I32, I64, ISIZE -> true;
          default -> false;
        };
    return signed && mask.testBit(width - 1)
        ? mask.subtract(BigInteger.ONE.shiftLeft(width))
        : mask;
  }

  /**
   * A value as the cell that returns it carries it to a guest ({@link #typed}): an {@code int}
   * holding the number for carriers up to {@code i32} and {@code u16}, a {@code long} holding the
   * number for {@code u32} and the signed 64-bit carriers, and raw {@code long} bits for {@code
   * u64}/{@code usize}, so a guest comparing a cell result with a constant compares equal numbers.
   */
  private static String guestLiteral(Scalar type, BigInteger value) {
    return typed(type)[0].equals("int")
        ? Integer.toString(value.intValueExact())
        : Long.toString(value.longValue()) + "L";
  }

  /** One cell class: coercion children, the call, result conversion, borrow release. */
  private static void emit(
      Module m,
      Cell cell,
      TruffleConfig config,
      boolean ffm,
      String bindings,
      boolean charUnsigned,
      Set<String> imports,
      StringBuilder out) {
    Function f = cell.function();
    String quotedName = SeamJson.quote(f.name());
    imports.add(RUNTIME + "Carriers");
    boolean rawPointers = enabled(f, "truffle_raw_pointers");
    var fields = new StringBuilder();
    var init = new StringBuilder();
    var locals = new StringBuilder();
    var arguments = new ArrayList<String>();
    var borrows = new ArrayList<String>();
    // The borrows that are batches, whose locals are a Batch rather than a Borrow.
    var batchLocals = new HashSet<String>();
    // The call borrows whose release writes a copy back, which can fail after the call returned.
    var writableBorrows = new HashSet<String>();
    // The NUL check of each C string's borrow, by borrow local.
    var stringChecks = new HashMap<String, String>();
    // The borrows a successful create hands to its resource, which ends them once destroyed.
    var held = new ArrayList<String>();
    // The guest argument each parameter is coerced from, by parameter name. A borrowed length
    // has none, so guest positions are not parameter positions.
    var guest = new HashMap<String, String>();
    // The parameters whose argument is a borrow's address. An FFM cell passes such a parameter
    // the guest's own segment when the borrow lent its memory in place, so the downcall checks and
    // holds that segment's scope.
    var lent = new HashSet<String>();
    var prelude = new StringBuilder();
    // The same without a borrow, for an FFM cell's call when the guest lent every buffer as a
    // segment to pass in place: each derived length by parameter position, from the guest's
    // buffer itself, and the prelude that narrows them.
    var unborrowedLengths = new HashMap<Integer, String>();
    var unborrowedPrelude = new StringBuilder();
    if (cell.destroys() == null) {
      int index = 0;
      for (Parameter p : f.parameters()) {
        if (cell.isLength(p)) {
          arguments.add(null);
          continue;
        }
        String field = "coerce_" + p.name();
        String argument = "arguments[" + index++ + "]";
        guest.put(p.name(), argument);
        if (cell.creates() != null && p.name().equals(cell.creates().handleParameter(f.name()))) {
          // The create writes through this parameter into a struct the runtime owns; the guest's
          // buffer is checked when that struct is allocated and receives a copy afterwards.
          arguments.add(address(ffm, imports, "out.address()"));
          continue;
        }
        String declared = SeamJson.quote(p.name());
        Type t = p.type();
        BufferBorrow batch = cell.borrows().buffer(p);
        if (batch != null && batch.batch()) {
          // A guest array of buffers or strings, each lent by the single-buffer coercion; the
          // borrow's address is the pointer array, the lengths follow it, and its length is the
          // count.
          imports.add(RUNTIME + "BatchCoercion");
          imports.add(RUNTIME + "Batch");
          fields.append("        @Node.Child private BatchCoercion ").append(field).append(";\n");
          Scalar element = cell.borrows().lengthElement(batch);
          boolean wide = element.bytes == 8;
          init.append("            this.")
              .append(field)
              .append(" = new BatchCoercion(")
              .append(quotedName)
              .append(", ")
              .append(declared)
              .append(", ")
              .append(batch.elementsNullable())
              .append(", ")
              .append(wide)
              .append(", ")
              .append(wide ? "Long.MAX_VALUE" : CallBorrows.max32(element))
              .append(", ")
              .append(ffm)
              .append(", ")
              .append(Seam.nativeLeaf(f))
              .append(");\n");
          String local = "borrow_" + p.name();
          batchLocals.add(local);
          borrows.add(local + " = " + field + ".execute(" + argument + ")");
          arguments.add(address(ffm, imports, local + ".address()"));
          continue;
        }
        if (t instanceof Pointer || t instanceof FunctionPointer) {
          boolean bytes = cell.isBuffer(p) || Seam.lendsBytes(p);
          if (bytes) {
            boolean writable = p.access() != Access.READ && p.access() != Access.CSTRING;
            // A parameter with an align fact takes the coercion that honors it, one that costs more
            // above 16, where no scratch copy satisfies it. The others keep the smaller one, which
            // a compiled call inlines to keep its borrow out of the heap.
            String coercion =
                cell.isHeld(p)
                    ? "HeldBytesCoercion"
                    : align(p) > 16
                        ? "OverAlignedBytesCoercion"
                        : align(p) > 1 ? "AlignedBytesCoercion" : "BytesCoercion";
            imports.add(RUNTIME + coercion);
            imports.add(RUNTIME + "Borrow");
            fields
                .append("        @Node.Child private ")
                .append(coercion)
                .append(' ')
                .append(field)
                .append(";\n");
            String local = "borrow_" + p.name();
            // An access=cstring parameter refuses a string with an embedded NUL before lending it.
            String lentArgument = argument;
            if (p.access() == Access.CSTRING) {
              // Strings only; the lent bytes are then scanned for an embedded NUL.
              imports.add(RUNTIME + "CStrings");
              lentArgument =
                  "CStrings.strings("
                      + argument
                      + ", "
                      + p.nullable()
                      + ", "
                      + quotedName
                      + ", "
                      + declared
                      + ", this)";
              stringChecks.put(
                  local,
                  "CStrings.checkLent("
                      + local
                      + ".address(), "
                      + local
                      + ".length(), "
                      + quotedName
                      + ", "
                      + declared
                      + ", this);");
            }
            borrows.add(local + " = " + field + ".execute(" + lentArgument + ")");
            if (writable && !cell.isHeld(p)) writableBorrows.add(local);
            arguments.add(address(ffm, imports, local + ".address()"));
            // Every borrow, held or not, lends the guest's own segment to the downcall: a held
            // borrow's create call checks and holds its scope as a call borrow's does, and the
            // resource then keeps the buffer itself.
            lent.add(p.name());
            if (cell.isHeld(p)) {
              // Lent until the resource is destroyed: never pinned or on a scratch stack.
              held.add(local);
              init.append("            this.")
                  .append(field)
                  .append(" = new HeldBytesCoercion(")
                  .append(quotedName)
                  .append(", ")
                  .append(declared)
                  .append(", ")
                  .append(p.nullable())
                  .append(align(p) > 1 ? ", " + align(p) : "")
                  .append(");\n");
              continue;
            }
            init.append("            this.")
                .append(field)
                .append(" = new ")
                .append(coercion)
                .append("(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(", ")
                // Null lends the null address; a nullable borrow then derives length zero.
                .append(p.nullable())
                .append(", ")
                .append(writable)
                .append(", ")
                .append(cell.isBuffer(p))
                // A truffle_buffer parameter is raw bytes: no borrow, and no terminator either. An
                // align fact follows the terminated flag, which then has to be spelled out.
                .append(
                    align(p) > 1
                        ? ", "
                            + (rawBytes(p) ? "false" : String.valueOf(!cell.isBuffer(p)))
                            + ", "
                            + align(p)
                        : rawBytes(p) ? ", false" : "")
                .append(");\n");
          } else if (cell.reuse() != null && p.name().equals(cell.reuse().handleParameter())) {
            imports.add(RUNTIME + "NativeResource");
            imports.add(RUNTIME + "NativeCellException");
            locals
                .append("            if (!(")
                .append(argument)
                .append(" instanceof NativeResource reuse$) || !reuse$.type().equals(")
                .append(SeamJson.quote(cell.reuse().name()))
                .append("))\n")
                .append("                throw NativeCellException.type(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(", ")
                .append(SeamJson.quote(cell.reuse().name() + " resource"))
                .append(", ")
                .append(argument)
                .append(", this);\n")
                .append("            long address_")
                .append(p.name())
                .append(" = reuse$.address();\n");
            arguments.add(address(ffm, imports, "address_" + p.name()));
          } else {
            String resource = resourceType(m, p);
            imports.add(RUNTIME + "PointerCoercion");
            fields
                .append("        @Node.Child private PointerCoercion ")
                .append(field)
                .append(";\n");
            init.append("            this.")
                .append(field)
                .append(" = new PointerCoercion(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(", ")
                .append(p.nullable())
                .append(", ")
                .append(rawPointers)
                // A pointer to a declared resource takes only an owner of that resource.
                .append(resource == null ? "" : ", " + SeamJson.quote(resource))
                .append(");\n");
            String local = "address_" + p.name();
            locals
                .append("            long ")
                .append(local)
                .append(" = ")
                .append(field)
                .append(".execute(")
                .append(argument)
                .append(");\n");
            arguments.add(address(ffm, imports, local));
          }
          continue;
        }
        Scalar s = (Scalar) t;
        String local = "value_" + p.name();
        String carrier = Types.java(s);
        switch (s) {
          case BOOL -> {
            imports.add(RUNTIME + "BooleanCoercion");
            fields
                .append("        @Node.Child private BooleanCoercion ")
                .append(field)
                .append(";\n");
            init.append("            this.")
                .append(field)
                .append(" = new BooleanCoercion(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(");\n");
            locals
                .append("            boolean ")
                .append(local)
                .append(" = ")
                .append(field)
                .append(".execute(")
                .append(argument)
                .append(");\n");
          }
          case F32, F64 -> {
            imports.add(RUNTIME + "FloatingCoercion");
            fields
                .append("        @Node.Child private FloatingCoercion ")
                .append(field)
                .append(";\n");
            init.append("            this.")
                .append(field)
                .append(" = new FloatingCoercion(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(");\n");
            locals
                .append("            ")
                .append(carrier)
                .append(' ')
                .append(local)
                .append(" = ")
                .append(s == Scalar.F32 ? "(float) " : "")
                .append(field)
                .append(".execute(")
                .append(argument)
                .append(");\n");
          }
          default -> {
            imports.add(RUNTIME + "IntegerCoercion");
            imports.add(RUNTIME + "CoercionPolicy");
            fields
                .append("        @Node.Child private IntegerCoercion ")
                .append(field)
                .append(";\n");
            init.append("            this.")
                .append(field)
                .append(" = new IntegerCoercion(")
                .append(quotedName)
                .append(", ")
                .append(declared)
                .append(", ")
                .append(s.bytes * 8)
                .append(", ")
                .append(unsigned(s, charUnsigned))
                .append(", CoercionPolicy.")
                .append(config.coercion().name())
                .append(");\n");
            locals
                .append("            ")
                .append(carrier)
                .append(' ')
                .append(local)
                .append(" = ")
                .append(carrier.equals("long") ? "" : "(" + carrier + ") ")
                .append(field)
                .append(".execute(")
                .append(argument)
                .append(");\n");
          }
        }
        arguments.add(local);
      }
      // Each borrowed length takes its place among the binding's arguments, derived from its
      // buffer once every borrow is held.
      for (int n = 0; n < f.parameters().size(); n++) {
        Parameter p = f.parameters().get(n);
        BufferBorrow count = cell.borrows().count(p);
        if (count != null) {
          // A batch's count is its borrow's length, at most BatchCoercion.MAX_COUNT.
          String elements = "borrow_" + count.parameter() + ".length()";
          arguments.set(
              n, cell.borrows().countType(count).bytes == 8 ? elements : "(int) " + elements);
          continue;
        }
        BufferBorrow borrow = cell.borrows().length(p);
        if (borrow == null) continue;
        if (borrow.batch()) {
          String local = "borrow_" + borrow.parameter();
          arguments.set(n, address(ffm, imports, local + ".lengths()"));
          continue;
        }
        String length = "borrow_" + borrow.parameter() + ".length()";
        String unborrowed = "lent_" + borrow.parameter() + ".size()";
        if (cell.borrows().narrow(borrow)) {
          // Range-checked before the call, outside any FFM failure handler.
          String local = "length_" + borrow.parameter();
          boolean u32 = p.type() == Scalar.U32;
          prelude.append(narrowed(local, length, u32));
          unborrowedPrelude.append(narrowed(local, unborrowed, u32));
          length = unborrowed = local;
        }
        arguments.set(n, length);
        unborrowedLengths.put(n, unborrowed);
      }
    }
    // Every cell but a destroy has a static invoke: the binding call with native carriers and raw
    // addresses, which the cell body calls after coercing and which host code may call directly.
    // An FFM cell that lends bytes calls a private scoped twin instead, which takes the guest's own
    // segment beside each lent address.
    // A transitioning call in boundary mode, and every FFM call, puts it behind a Truffle
    // boundary. FFM bindings initialize at run time and invoke a method handle, which runtime
    // compilation cannot inline: called from the cell body, they would keep the whole cell out of
    // compiled code, coercions included.
    boolean boundary =
        cell.destroys() == null
            && (ffm
                || (!Seam.nativeLeaf(f) && config.transitions() == TruffleTransitions.BOUNDARY));
    String call = null;
    // An FFM cell's call without a borrow, and the buffers it takes in place; see inPlace.
    String unborrowedCall = null;
    var inPlace = new ArrayList<String>();
    var invokeMethod = new StringBuilder();
    if (cell.destroys() == null) {
      // Pointers cross as addresses; invoke rebuilds the words or segments.
      String wrapper = ffm ? "MemorySegment.ofAddress(" : "WordFactory.pointer(";
      var parameters = new ArrayList<String>();
      var forwarded = new ArrayList<String>();
      var inner = new ArrayList<String>();
      // The same three for the scoped call of an FFM cell: each lent parameter is preceded by
      // the guest's segment when the borrow lent its memory in place and its scope has something
      // to check, and null otherwise; see patterns and sliced.
      boolean scoped = ffm && !lent.isEmpty();
      var scopedParameters = new ArrayList<String>();
      var scopedForwarded = new ArrayList<String>();
      var scopedInner = new ArrayList<String>();
      var segments = new ArrayList<String>();
      var names = new ArrayList<String>();
      var unborrowed = new ArrayList<String>();
      for (int n = 0; n < arguments.size(); n++) {
        String argument = arguments.get(n);
        String name = f.parameters().get(n).name();
        boolean word = argument.startsWith(wrapper);
        parameters.add((word ? "long" : carrierOf(f, n)) + " " + name);
        forwarded.add(
            word ? argument.substring(wrapper.length(), argument.length() - 1) : argument);
        inner.add(word ? wrapper + name + ")" : name);
        names.add(name);
        if (scoped && lent.contains(name)) {
          // Seam identifiers have no '$', so the segment's name cannot collide with a parameter.
          String segment = name + "$segment";
          segments.add(segment);
          scopedParameters.add("MemorySegment " + segment);
          scopedForwarded.add("coerce_" + name + ".segment(" + guest.get(name) + ")");
          // For sliced: a slice shares the segment's scope, which the downcall acquires for the
          // call. It is also the same kind of object as the address's segment, unlike the
          // guest's segment itself: escape analysis then merges the two arms instead of
          // allocating the address's segment whenever the guest lent anything else.
          scopedInner.add(segment + " != null ? " + segment + ".asSlice(0) : " + inner.getLast());
          unborrowed.add("lent_" + name + ".segment()");
          inPlace.add(name);
        } else {
          scopedInner.add(inner.getLast());
          unborrowed.add(unborrowedLengths.getOrDefault(n, forwarded.getLast()));
        }
        scopedParameters.add(parameters.getLast());
        scopedForwarded.add(forwarded.getLast());
      }
      boolean address =
          (cell.creates() != null && cell.creates().handle() == null)
              || f.returns() instanceof Pointer
              || f.returns() instanceof FunctionPointer;
      String returns =
          address ? "long" : f.returns() == Scalar.VOID ? "void" : typed((Scalar) f.returns())[0];
      invokeMethod
          .append(
              "        /**\n"
                  + "         * The call with native carriers and raw addresses: no coercion, no"
                  + " borrow and no\n"
                  + "         * allocation. The caller keeps every address valid for the call and"
                  + " passes any length\n"
                  + "         * itself.")
          .append(
              ffm
                  ? " The FFM downcall sits behind a Truffle boundary; linkage failures become\n"
                      + "         * guest errors.\n"
                  : boundary
                      ? " The transitioning call sits behind a Truffle boundary: compiled on\n"
                          + "         * every fork, never inlined.\n"
                      : "\n");
      for (String name : names)
        invokeMethod.append("         * @param ").append(name).append(" the raw call argument\n");
      if (!returns.equals("void")) invokeMethod.append("         * @return the converted result\n");
      invokeMethod.append("         */\n");
      if (boundary) {
        imports.add("com.oracle.truffle.api.CompilerDirectives");
        invokeMethod.append("        @CompilerDirectives.TruffleBoundary\n");
      }
      invokeMethod
          .append("        public static ")
          .append(returns)
          .append(" invoke(")
          .append(String.join(", ", parameters))
          .append(") {\n");
      String statement = statement(bindings, f, inner, address, ffm, charUnsigned);
      if (ffm) invokeMethod.append(guarded(statement));
      else invokeMethod.append("            ").append(statement);
      invokeMethod.append("        }\n");
      if (!ffm && !address && cell.creates() == null)
        TruffleRanges.generate(cell.borrows(), bindings, parameters, returns, invokeMethod);
      call = "invoke(" + String.join(", ", forwarded) + ")";
      if (scoped) {
        // The cell's own call. invoke takes addresses only, so a segment lent by the guest would
        // reach the downcall as a bare address: neither its confinement nor its liveness would be
        // checked, and a shared arena could be closed while native code still reads its memory.
        boolean value = !returns.equals("void");
        if (segments.size() <= MAX_PATTERN_BUFFERS)
          patterns(
              bindings,
              f,
              lent,
              names,
              parameters,
              inner,
              scopedParameters,
              returns,
              value,
              address,
              charUnsigned,
              invokeMethod);
        else
          sliced(
              bindings,
              f,
              names,
              segments,
              scopedParameters,
              scopedInner,
              returns,
              value,
              address,
              charUnsigned,
              invokeMethod);
        call = "scoped(" + String.join(", ", scopedForwarded) + ")";
        // With one borrow held the compiled loop still keeps its result in a register, and at the
        // sizes measured the call is no faster for dropping it; from two borrows on it is. A held
        // borrow outlives the call, so the resource must keep a borrow of it and the call cannot
        // go without one: skip the fast path whenever the create has any. Its segment still
        // reaches the downcall through scoped.
        // A C string is checked on the borrowed path only: no fast path skips it.
        // A batch is always borrowed: its elements' addresses are in memory, not segments.
        if (held.isEmpty()
            && !cell.borrows().batched()
            && f.parameters().stream().noneMatch(x -> x.access() == Access.CSTRING)
            && segments.size() > 1
            && segments.size() <= MAX_PATTERN_BUFFERS)
          unborrowedCall =
              "scoped$" + "1".repeat(segments.size()) + "(" + String.join(", ", unborrowed) + ")";
      }
    }
    var result = new StringBuilder(prelude);
    if (cell.destroys() != null) {
      imports.add(RUNTIME + "NativeResource");
      imports.add(RUNTIME + "NativeCellException");
      result
          .append(
              "            if (!(arguments[0] instanceof NativeResource resource) ||"
                  + " !resource.type().equals(")
          .append(SeamJson.quote(cell.destroys().name()))
          .append("))\n                throw NativeCellException.type(")
          .append(quotedName)
          .append(", ")
          .append(SeamJson.quote(f.parameters().getFirst().name()))
          .append(", ")
          .append(SeamJson.quote(cell.destroys().name() + " resource"))
          .append(", arguments[0], this);\n")
          .append("            resource.close();\n")
          .append("            return Carriers.none();\n");
    } else if (cell.reuse() != null) {
      String succeeded =
          String.join(
              " || ", cell.reuse().success().stream().map(s -> "status$ == " + s + "L").toList());
      result
          .append("            reuse$.beginReuse();\n")
          .append("            boolean live$ = true;\n")
          .append("            try {\n                ")
          .append(typed((Scalar) f.returns())[0])
          .append(" status$ = ")
          .append(call)
          .append(";\n")
          .append("                live$ = ")
          .append(succeeded)
          .append(";\n")
          .append("                return status$;\n")
          .append(
              "            } finally {\n                reuse$.endReuse(live$);\n            }\n");
    } else if (cell.creates() != null) {
      imports.add(RUNTIME + "NativeResource");
      String type = SeamJson.quote(cell.creates().name());
      String thread = cell.creates().shared() ? "null" : "Thread.currentThread()";
      // The native side may keep any pointer it is not declared to drop. Where the guest passed
      // another resource for one, the new resource holds it open: closing a session under its
      // stream would otherwise be a use-after-free that guest code could trigger.
      var retained = new ArrayList<String>();
      for (Parameter p : f.parameters()) {
        Fact dropped = p.facts().get("nocapture");
        // The very expression the parameter was coerced from, never a recomputed position.
        // A held buffer is kept by its borrow, not by holding a resource open.
        if (p.type() instanceof Pointer
            && !p.name().equals(cell.creates().handleParameter(f.name()))
            && !cell.isHeld(p)
            && !(dropped != null && dropped.enabled() && dropped.approved()))
          retained.add(guest.get(p.name()));
      }
      String hold = retained.isEmpty() ? "" : ", hold";
      String handle = cell.creates().handle();
      var before = new StringBuilder();
      var body = new StringBuilder();
      var after = new StringBuilder();
      if (handle == null) {
        body.append("long created = ")
            .append(call)
            .append(";\n")
            .append("if (created == 0) return Carriers.none();\n");
      } else {
        // The create reports through its result and writes the resource through a parameter.
        // It writes into a struct the runtime owns, never into the guest's memory: the guest
        // cannot then swap the handle before it is adopted, pass a buffer too small for the
        // struct, initialize one struct twice, or free or overwrite a resource that lives in it.
        // The guest's buffer receives a copy, on failure too, since the struct may say why.
        imports.add(RUNTIME + "NativeStruct");
        imports.add(RUNTIME + "NativeCellException");
        Parameter parameter =
            f.parameters().stream()
                .filter(p -> p.name().equals(cell.creates().handleParameter(f.name())))
                .findFirst()
                .orElseThrow();
        // A ptr<ptr<R>> out-parameter is a one-word struct with the handle at offset 0.
        boolean outPointer = m.outPointer(cell.creates());
        Struct struct =
            outPointer
                ? null
                : m.structs().stream()
                    .filter(x ->
                        x.name().equals(((Named) ((Pointer) parameter.type()).pointee()).name()))
                    .findFirst()
                    .orElseThrow();
        boolean inPlaceStruct = cell.creates().handleField() == null && !outPointer;
        String guestArgument = guest.get(parameter.name());
        String copy = "out.copyTo(" + guestArgument;
        // A struct the resource lives in is freed by the resource; any other struct, once the
        // cell is done with it.
        before
            .append("NativeStruct out = NativeStruct.")
            .append(inPlaceStruct ? "allocateInPlace(" : "allocate(")
            .append(outPointer ? 8 : requireNonNull(struct).size())
            .append("L, ")
            .append(guest.get(parameter.name()))
            .append(", ")
            .append(quotedName)
            .append(", ")
            .append(SeamJson.quote(parameter.name()))
            .append(", this);\n");
        if (f.returns() == Scalar.VOID) {
          body.append(call).append(";\n");
        } else {
          var succeeded = new ArrayList<String>();
          for (long status : cell.creates().success()) succeeded.add("status == " + status + "L");
          body.append(typed((Scalar) f.returns())[0])
              .append(" status = ")
              .append(call)
              .append(";\n")
              .append("if (!(")
              .append(String.join(" || ", succeeded))
              .append(")) {\n    ")
              .append("throw out.copyToAfterFailure(")
              .append(guestArgument)
              .append(", NativeCellException.status(")
              .append(quotedName)
              .append(", status, this));\n}\n");
        }
        String field = cell.creates().handleField();
        if (inPlaceStruct) {
          // The struct is the resource: it lives in the runtime's memory until its destroy.
          body.append("long created = out.address();\n");
          hold = (retained.isEmpty() ? ", null" : ", hold") + ", out";
        } else {
          long offset =
              outPointer
                  ? 0
                  : requireNonNull(struct).fields().stream()
                      .filter(x -> x.name().equals(field))
                      .findFirst()
                      .orElseThrow()
                      .offset();
          body.append("long created = out.pointerAt(")
              .append(offset)
              .append("L);\n")
              .append("if (created == 0) {\n    ")
              .append("throw out.copyToAfterFailure(")
              .append(guestArgument)
              .append(", NativeCellException.noResource(")
              .append(quotedName)
              .append(", this));\n}\n");
        }
        after.append(copy).append(", resource);\n");
      }
      if (!held.isEmpty()) {
        // Spelled out in full: the parents held open, what must stay reachable, and the borrows.
        String parents = retained.isEmpty() ? "null" : "hold";
        // A held borrow needs handle= (OwnershipValidator), so the runtime's struct exists.
        String kept =
            cell.creates().handleField() == null && !m.outPointer(cell.creates()) ? "out" : "null";
        hold =
            ", "
                + parents
                + ", "
                + kept
                + held.stream().map(b -> ", " + b + ".keep()").reduce("", String::concat);
      }
      String owner = "new NativeResource(" + type + ", created, DESTRUCTOR, " + thread + hold + ")";
      for (String line : before.toString().lines().toList())
        if (!line.isEmpty()) result.append("            ").append(line).append('\n');
      if (handle != null) {
        // The runtime's struct is freed explicitly: after the call for a handle field, on failure
        // or by the resource's destroy for a resource initialized in place. Parents are held
        // inside the try, so a closed parent frees the struct too.
        boolean resourceInPlace =
            cell.creates().handleField() == null && !m.outPointer(cell.creates());
        String inner = "                ";
        if (!retained.isEmpty()) result.append("            Object hold = null;\n");
        boolean trackAdoption = resourceInPlace || !retained.isEmpty();
        if (trackAdoption) result.append("            boolean adopted = false;\n");
        result.append("            try {\n");
        if (!retained.isEmpty())
          result
              .append(inner)
              .append("hold = NativeResource.hold(")
              .append(String.join(", ", retained))
              .append(");\n");
        for (String line : body.toString().lines().toList())
          result.append(inner).append(line).append('\n');
        result.append(inner).append("NativeResource resource = ").append(owner).append(";\n");
        if (trackAdoption) result.append(inner).append("adopted = true;\n");
        for (String line : after.toString().lines().toList())
          if (!line.isEmpty()) result.append(inner).append(line).append('\n');
        result.append(inner).append("return resource;\n").append("            } finally {\n");
        if (!resourceInPlace) result.append(inner).append("out.free();\n");
        if (trackAdoption) {
          result.append(inner).append("if (!adopted) {\n");
          if (resourceInPlace) result.append(inner).append("    out.free();\n");
          if (!retained.isEmpty())
            result.append(inner).append("    if (hold != null) NativeResource.release(hold);\n");
          result.append(inner).append("}\n");
        }
        result.append("            }\n");
      } else {
        String indent = retained.isEmpty() ? "            " : "                ";
        if (!retained.isEmpty())
          result
              .append("            Object hold = NativeResource.hold(")
              .append(String.join(", ", retained))
              .append(");\n")
              .append("            boolean adopted = false;\n")
              .append("            try {\n");
        for (String line : body.toString().lines().toList())
          result.append(indent).append(line).append('\n');
        if (retained.isEmpty()) {
          result.append(indent).append("return ").append(owner).append(";\n");
        } else {
          result.append(indent).append("NativeResource resource = ").append(owner).append(";\n");
          result.append(indent).append("adopted = true;\n");
          result.append(indent).append("return resource;\n");
        }
        if (!retained.isEmpty())
          result
              .append("            } finally {\n")
              .append("                if (!adopted) NativeResource.release(hold);\n")
              .append("            }\n");
      }
    } else {
      Type r = f.returns();
      if (r == Scalar.VOID) {
        result
            .append("            ")
            .append(call)
            .append(";\n            return Carriers.none();\n");
      } else {
        if (r instanceof Pointer || r instanceof FunctionPointer)
          result.append("            return Carriers.pointer(").append(call).append(");\n");
        else result.append("            return ").append(call).append(";\n");
      }
    }
    // Scalars coerce first; each borrow then opens its own try, so a later failure releases every
    // earlier borrow, and borrows end when the call returns, in reverse acquisition order.
    var callBlock = new StringBuilder();
    if (unborrowedCall != null) {
      imports.add(RUNTIME + "NativeBytes");
      String body =
          unborrowedPrelude + result.substring(prelude.length()).replace(call, unborrowedCall);
      callBlock.append(inPlace(inPlace, guest, body));
    }
    String indent = "            ";
    // A create whose call succeeded owns a fresh resource by the time its borrows end. Should a
    // write-back then fail, the guest never receives the owner, so the cell destroys it: on the
    // exception path only, through a boundary, while the compiled path just stores the owner.
    boolean destroyOnRelease = cell.creates() != null && !writableBorrows.isEmpty();
    String borrowed = result.toString();
    if (destroyOnRelease) {
      imports.add(RUNTIME + "NativeResource");
      // Seam identifiers have no '$', so the local cannot collide with a parameter's.
      callBlock.append(indent).append("NativeResource owner$ = null;\n");
      callBlock.append(indent).append("Throwable primary$ = null;\n");
      callBlock.append(indent).append("try {\n");
      indent += "    ";
      borrowed =
          borrowed
              .replace("return new NativeResource(", "return owner$ = new NativeResource(")
              .replace(
                  "NativeResource resource = new NativeResource(",
                  "NativeResource resource = owner$ = new NativeResource(");
    }
    for (String borrow : borrows) {
      String declared = borrow.substring(0, borrow.indexOf(' '));
      callBlock
          .append(indent)
          .append(batchLocals.contains(declared) ? "Batch " : "Borrow ")
          .append(borrow)
          .append(";\n");
      callBlock.append(indent).append("try {\n");
      indent += "    ";
      String check = stringChecks.get(borrow.substring(0, borrow.indexOf(' ')));
      if (check != null) callBlock.append(indent).append(check).append('\n');
    }
    // Once every argument is coerced, and so no guest code can run before the call, each batch
    // validates the scopes of the elements it lent in place (FFM cells under a native leaf).
    if (ffm && Seam.nativeLeaf(f))
      for (String borrow : borrows) {
        String declared = borrow.substring(0, borrow.indexOf(' '));
        if (batchLocals.contains(declared))
          callBlock.append(indent).append(declared).append(".recheck(this);\n");
      }
    for (String line : borrowed.lines().toList())
      callBlock.append(indent, 12, indent.length()).append(line).append('\n');
    for (int i = borrows.size() - 1; i >= 0; i--) {
      indent = indent.substring(4);
      String local = borrows.get(i).substring(0, borrows.get(i).indexOf(' '));
      if (destroyOnRelease) {
        // javac's try-with-resources calls Throwable.addSuppressed in compiled code, which
        // Substrate forbids. Keep suppression on the exceptional path behind a boundary.
        callBlock
            .append(indent)
            .append("} catch (RuntimeException | Error failure) {\n")
            .append(indent)
            .append("    primary$ = failure;\n")
            .append(indent)
            .append("    throw failure;\n")
            .append(indent)
            .append("} finally {\n")
            .append(indent)
            .append("    if (primary$ == null) ")
            .append(local)
            .append(".release();\n")
            .append(indent)
            .append("    else NativeResource.closeOnFailure(")
            .append(local)
            .append(", primary$);\n");
      } else {
        callBlock.append(indent).append("} finally {\n");
        callBlock.append(indent).append("    ").append(local).append(".release();\n");
      }
      callBlock.append(indent).append("}\n");
    }
    if (destroyOnRelease) {
      indent = indent.substring(4);
      callBlock
          .append(indent)
          .append("} catch (RuntimeException | Error failure) {\n")
          .append(indent)
          .append("    NativeResource.closeOnFailure(owner$, failure);\n")
          .append(indent)
          .append("    throw failure;\n")
          .append(indent)
          .append("}\n");
    }
    if (!fields.isEmpty()) imports.add("com.oracle.truffle.api.nodes.Node");
    out.append("    /** ")
        .append(Seam.nativeLeaf(f) ? "Leaf" : "Transitioning")
        .append(" import ")
        .append(f.symbol())
        .append(ffm ? " through the FFM binding." : " through the Native Image binding.")
        .append(" */\n")
        .append("    public static final class ")
        .append(f.name())
        .append("_Cell extends NativeCell {\n")
        .append("        /** Creates a fresh {@code ")
        .append(f.name())
        .append("_Cell} node.\n         * @return the new cell node\n         */\n")
        .append("        public static ")
        .append(f.name())
        .append("_Cell create() { return new ")
        .append(f.name())
        .append("_Cell(); }\n")
        .append(fields);
    if (cell.creates() != null) {
      Function destroy =
          m.functions().stream()
              .filter(x -> x.name().equals(cell.creates().destroy()))
              .findFirst()
              .orElseThrow();
      String release =
          bindings + "." + destroy.name() + "(" + address(ffm, imports, "address") + ")";
      out.append("        private static final NativeResource.Destructor DESTRUCTOR = ")
          .append(
              ffm
                  ? "address -> { try { "
                      + release
                      + "; } catch (Throwable failure) { throw failed(failure); } }"
                  : config.transitions() == TruffleTransitions.BOUNDARY
                      ? f.name() + "_Cell::destroy"
                      : "address -> " + release)
          .append(";\n");
      if (!ffm && config.transitions() == TruffleTransitions.BOUNDARY) {
        imports.add("com.oracle.truffle.api.CompilerDirectives");
        out.append("        @CompilerDirectives.TruffleBoundary\n")
            .append("        private static void destroy(long address) {\n            ")
            .append(release)
            .append(";\n        }\n");
      }
    }
    out.append(invokeMethod)
        .append("        /** Initializes coercion child nodes for {@code ")
        .append(f.name())
        .append("}. */\n        public ")
        .append(f.name())
        .append("_Cell() {\n            super(")
        .append(quotedName)
        .append(", ")
        .append(cell.arity())
        .append(");\n")
        .append(init)
        .append("        }\n");
    String[] typed =
        cell.creates() == null
                && cell.destroys() == null
                && f.returns() instanceof Scalar s
                && s != Scalar.VOID
            ? typed(s)
            : null;
    String execDoc =
        "        /** Executes the cell with guest {@code arguments}.\n"
            + "         * @param arguments the guest call arguments\n"
            + "         * @return the guest call result\n"
            + "         */\n";
    if (typed != null)
      // Scalar results get a primitive entry point; execute boxes it for the generic path.
      out.append(execDoc)
          .append("        @Override\n        public Object execute(Object[] arguments) {\n")
          .append("            return ")
          .append(typed[1])
          .append("(arguments);\n        }\n")
          .append(execDoc)
          .append("        @Override\n        public ")
          .append(typed[0])
          .append(' ')
          .append(typed[1])
          .append("(Object[] arguments) {\n");
    else
      out.append(execDoc)
          .append("        @Override\n        public Object execute(Object[] arguments) {\n");
    out.append("            checkArity(arguments);\n")
        .append(locals)
        .append(callBlock)
        .append("        }\n    }\n");
  }

  /**
   * FFM bindings throw {@code Throwable}; cells report linkage failures as guest errors while guest
   * exceptions and fatal VM errors pass through unchanged.
   */
  private static void helpers(Set<String> imports, StringBuilder out) {
    imports.add(RUNTIME + "NativeCellException");
    imports.add("com.oracle.truffle.api.exception.AbstractTruffleException");
    out.append(
        """
            private static RuntimeException failed(Throwable failure) {
                if (failure instanceof AbstractTruffleException guest) return guest;
                if (failure instanceof VirtualMachineError fatal) throw fatal;
                return NativeCellException.of(null, "native call failed: ", failure);
            }
        """);
  }

  /** Lent buffers up to which an FFM cell has a call of its own for each pattern of segments. */
  static final int MAX_PATTERN_BUFFERS = 3;

  /**
   * The scoped calls of an FFM cell with up to {@link #MAX_PATTERN_BUFFERS} lent buffers: {@code
   * scoped}, which partial evaluation inlines into the cell, switches on which lent buffers came
   * with a segment whose scope the call must check; no segment is {@code invoke}, and every other
   * pattern has a boundary method of its own with one binding call, which passes each such segment
   * itself and every other pointer as its address. Until a call site has seen such a segment, each
   * segment is a constant null and the switch folds to {@code invoke}.
   *
   * <p>The cell profiles the patterns it has called, and a pattern it has not deoptimizes: compiled
   * code holds the binding calls this call site makes and no others. Every call compiled in is a
   * call the register allocator must keep values live across, whether or not it runs.
   */
  private static void patterns(
      String bindings,
      Function f,
      Set<String> lent,
      List<String> names,
      List<String> parameters,
      List<String> inner,
      List<String> scopedParameters,
      String returns,
      boolean value,
      boolean address,
      boolean charUnsigned,
      StringBuilder out) {
    var order = names.stream().filter(lent::contains).toList();
    out.append(
            "        /**\n"
                + "         * The call execute makes: a buffer lent in place from a guest's"
                + " segment that has a\n"
                + "         * scope to check passes that segment, so the downcall checks its"
                + " confinement and\n"
                + "         * liveness and keeps its arena open for the call; with none, the"
                + " call is invoke. Only\n"
                + "         * the patterns this cell has called are compiled.\n"
                + "         */\n"
                + "        private ")
        .append(returns)
        .append(" scoped(")
        .append(String.join(", ", scopedParameters))
        .append(") {\n");
    branch(order, 0, "", names, lent, value, "            ", out);
    out.append("        }\n")
        .append(
            "        /** The patterns of lent segments this cell has called, one bit each. */\n")
        .append("        @CompilerDirectives.CompilationFinal private int scoped$called;\n")
        .append("        private void scoped$learn(int pattern) {\n")
        .append("            CompilerDirectives.transferToInterpreterAndInvalidate();\n")
        .append("            scoped$called |= pattern;\n")
        .append("        }\n");
    for (int pattern = 1; pattern < 1 << order.size(); pattern++) {
      String bits = bits(pattern, order.size());
      var patternParameters = new ArrayList<String>();
      var patternInner = new ArrayList<String>();
      for (int n = 0; n < names.size(); n++) {
        String name = names.get(n);
        boolean segment = lent.contains(name) && bits.charAt(order.indexOf(name)) == '1';
        patternParameters.add(segment ? "MemorySegment " + name : parameters.get(n));
        patternInner.add(segment ? name : inner.get(n));
      }
      out.append("        @CompilerDirectives.TruffleBoundary\n        private static ")
          .append(returns)
          .append(" scoped$")
          .append(bits)
          .append('(')
          .append(String.join(", ", patternParameters))
          .append(") {\n")
          .append(guarded(statement(bindings, f, patternInner, address, true, charUnsigned)))
          .append("        }\n");
    }
  }

  /**
   * The call an FFM cell that lends several buffers makes before it borrows anything, once it has
   * made the call whose every lent buffer is a segment passed in place: the same call, and what
   * follows it, from the guest's buffers themselves. A borrow held across the call is state that
   * compiled code keeps for the call's deoptimization: its address and length stay in the frame for
   * the whole call, and with several of them the loop that makes the call keeps its own result in
   * memory too. This call holds nothing: the guest's values are read again after it. Anything else
   * the guest lends leaves through {@code scoped}; a call site that has only ever lent segments in
   * place does not compile that path.
   */
  private static String inPlace(List<String> lent, Map<String, String> guest, String body) {
    int every = 1 << ((1 << lent.size()) - 1);
    int borrowed = every << 1;
    var out = new StringBuilder("            if ((scoped$called & " + every + ") != 0) {\n");
    String indent = "                ";
    for (String name : lent) {
      out.append(indent)
          .append("NativeBytes lent_")
          .append(name)
          .append(" = coerce_")
          .append(name)
          .append(".scoped(")
          .append(guest.get(name))
          .append(");\n")
          .append(indent)
          .append("if (lent_")
          .append(name)
          .append(" != null) {\n");
      indent += "    ";
    }
    for (String line : body.lines().toList())
      out.append(indent, 12, indent.length()).append(line).append('\n');
    for (int n = 0; n < lent.size(); n++) {
      indent = indent.substring(4);
      out.append(indent).append("}\n");
    }
    return out.append(indent)
        .append("if ((scoped$called & ")
        .append(borrowed)
        .append(") == 0) scoped$learn(")
        .append(borrowed)
        .append(");\n            }\n")
        .toString();
  }

  /** The switch of {@code scoped} from the lent buffer at {@code index} on. */
  private static void branch(
      List<String> order,
      int index,
      String bits,
      List<String> names,
      Set<String> lent,
      boolean value,
      String indent,
      StringBuilder out) {
    if (index == order.size()) {
      var arguments = new ArrayList<String>();
      for (String name : names) {
        boolean segment = lent.contains(name) && bits.charAt(order.indexOf(name)) == '1';
        arguments.add(segment ? name + "$segment" : name);
      }
      String target = bits.contains("1") ? "scoped$" + bits : "invoke";
      String call = target + "(" + String.join(", ", arguments) + ")";
      int bit = 1 << Integer.parseInt(bits, 2);
      out.append(indent)
          .append("if ((scoped$called & ")
          .append(bit)
          .append(") == 0) scoped$learn(")
          .append(bit)
          .append(");\n");
      out.append(indent).append(value ? "return " + call + ";\n" : call + ";\n");
      if (!value && index > 0 && bits.chars().anyMatch(c -> c == '0'))
        out.append(indent).append("return;\n");
      return;
    }
    out.append(indent).append("if (").append(order.get(index)).append("$segment == null) {\n");
    branch(order, index + 1, bits + "0", names, lent, value, indent + "    ", out);
    out.append(indent).append("}\n");
    branch(order, index + 1, bits + "1", names, lent, value, indent, out);
  }

  private static String bits(int pattern, int width) {
    var bits = new StringBuilder();
    for (int i = width - 1; i >= 0; i--) bits.append((pattern >> i & 1) == 1 ? '1' : '0');
    return bits.toString();
  }

  /**
   * The scoped call of an FFM cell with more lent buffers than have a call per pattern: one
   * boundary method, invoke's call when no buffer has a segment, and otherwise a slice of each
   * segment (which shares its scope) or the address. A slice is the same kind of object as an
   * address's segment, so escape analysis merges the two instead of allocating either, as long as
   * the binding call is the method's only one.
   */
  private static void sliced(
      String bindings,
      Function f,
      List<String> names,
      List<String> segments,
      List<String> scopedParameters,
      List<String> scopedInner,
      String returns,
      boolean value,
      boolean address,
      boolean charUnsigned,
      StringBuilder out) {
    String invokeCall = "invoke(" + String.join(", ", names) + ")";
    out.append(
            "        /**\n"
                + "         * The call execute makes: a buffer lent in place from a guest's"
                + " segment that has a\n"
                + "         * scope to check passes a slice of it, so the downcall checks its"
                + " confinement and\n"
                + "         * liveness and keeps its arena open for the call. Every other"
                + " pointer is its address,\n"
                + "         * as in invoke.\n"
                + "         */\n"
                + "        @CompilerDirectives.TruffleBoundary\n"
                + "        private static ")
        .append(returns)
        .append(" scoped(")
        .append(String.join(", ", scopedParameters))
        .append(") {\n            if (")
        .append(String.join(" && ", segments.stream().map(x -> x + " == null").toList()))
        .append(") ")
        .append(
            value
                ? "return " + invokeCall + ";\n"
                : "{\n                "
                    + invokeCall
                    + ";\n                return;\n            }\n")
        .append(guarded(statement(bindings, f, scopedInner, address, true, charUnsigned)))
        .append("        }\n");
  }

  /** A borrowed length narrowed to the binding's 32-bit carrier, range-checked. */
  private static String narrowed(String local, String length, boolean unsigned) {
    return "            int "
        + local
        + " = Carriers.length32("
        + length
        + ", "
        + unsigned
        + ", this);\n";
  }

  /** The binding call of {@code f} over {@code arguments}, as the statement of a static entry. */
  private static String statement(
      String bindings,
      Function f,
      List<String> arguments,
      boolean address,
      boolean ffm,
      boolean charUnsigned) {
    String raw =
        bindings
            + "."
            + f.name()
            + "("
            + String.join(", ", arguments)
            + ")"
            + (address ? (ffm ? ".address()" : ".rawValue()") : "");
    if (address) return "return " + raw + ";\n";
    if (f.returns() == Scalar.VOID) return raw + ";\n";
    return "return " + converted((Scalar) f.returns(), raw, charUnsigned) + ";\n";
  }

  /** FFM bindings throw {@code Throwable}; the handler wraps only the call. */
  private static String guarded(String statement) {
    return "            try {\n                "
        + statement
        + "            } catch (Throwable $failure) {\n"
        + "                throw failed($failure);\n"
        + "            }\n";
  }

  /** The Java carrier of the native parameter at {@code position}, for boundary signatures. */
  private static String carrierOf(Function f, int position) {
    Type type = f.parameters().get(position).type();
    return type instanceof Scalar s ? Types.java(s) : "long";
  }

  private static String address(boolean ffm, Set<String> imports, String expression) {
    if (ffm) {
      imports.add("java.lang.foreign.MemorySegment");
      return "MemorySegment.ofAddress(" + expression + ")";
    }
    imports.add("org.graalvm.word.WordFactory");
    return "WordFactory.pointer(" + expression + ")";
  }

  /**
   * Guest-visible results: unsigned carriers become their numeric value, except raw u64. {@code
   * char} follows the target ABI: signed on x86-64 and Apple arm64 (sign-extended like {@code i8}),
   * unsigned on AAPCS64 Linux (masked with {@code Carriers.u8} like {@code u8}).
   */
  private static String converted(Scalar r, String invoke, boolean charUnsigned) {
    return switch (r) {
      case BOOL, I32, I64, U64, USIZE, ISIZE, F64 -> invoke;
      case CHAR -> charUnsigned ? "Carriers.u8(" + invoke + ")" : "(int) " + invoke;
      case I8, I16 -> "(int) " + invoke;
      case U8 -> "Carriers.u8(" + invoke + ")";
      case U16 -> "Carriers.u16(" + invoke + ")";
      case U32 -> "Carriers.u32(" + invoke + ")";
      case F32 -> "(double) " + invoke;
      case VOID -> throw new IllegalStateException("void is handled by the caller");
    };
  }

  /**
   * The guest carrier and typed {@code NativeCell} method of a scalar result, matching {@link
   * #converted}, for non-void results.
   */
  private static String[] typed(Scalar r) {
    return switch (r) {
      case VOID -> throw new IllegalArgumentException("void has no typed entry point");
      case BOOL -> new String[] {"boolean", "executeBoolean"};
      case CHAR, I8, I16, I32, U8, U16 -> new String[] {"int", "executeInt"};
      case I64, U64, USIZE, ISIZE, U32 -> new String[] {"long", "executeLong"};
      case F32, F64 -> new String[] {"double", "executeDouble"};
    };
  }

  /**
   * The {@code align} fact a byte parameter's coercion honors, or zero: only an approved ({@code
   * explicit_contract} or compiler-proven) fact is a requirement.
   */
  private static long align(Parameter p) {
    Fact fact = p.facts().get("align");
    return fact != null && fact.approved() ? Long.parseLong(fact.value()) : 0;
  }

  private static boolean enabled(Function f, String key) {
    Fact fact = f.facts().get(key);
    return fact != null && fact.enabled();
  }
}
