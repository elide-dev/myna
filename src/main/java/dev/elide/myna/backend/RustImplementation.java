// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import java.util.*;
import org.jspecify.annotations.Nullable;

/**
 * The implementer side of a module's imports in Rust, with {@code rust_implementation=trait}: a
 * safe trait over the declared contracts and a macro that defines each {@code extern "C"} entry
 * point from a type implementing it. Call-borrowed buffers arrive as slices, a returned resource as
 * an associated type the implementation owns through {@code Box}, and everything else as the raw
 * binding declares it.
 *
 * <p>{@code rust_implementation=const} binds the same trait at compile time. The entry points are
 * functions of a type generic over the implementation, so they are compiled where they are named
 * and need no exported symbol; a constant holds them all as function pointers; and each contract
 * that an implementation's own types or values can break is decided by the compiler: a resource
 * type smaller or less aligned than its handles are declared is a failed constant assertion, a
 * {@code noreturn} import returns {@code !}, and a constructor's failure is a type no success
 * status has. The macro is left with exporting the symbols.
 */
final class RustImplementation {
  private RustImplementation() {}

  /** Name of the support module the entry points call; a hidden item of the including module. */
  static final String SUPPORT = "myna_implementation";

  /** How one ABI parameter reaches the trait. */
  private enum Kind {
    PLAIN,
    BUFFER,
    LENGTH,
    CSTRING,
    DESTROYED,
    RESOURCE,
    /** A constructor's ptr<ptr<R>> out-parameter: the entry point writes the box into it. */
    OUT,
    /** A batch's sources array: a BufferBatch view over it, its lengths and its count. */
    BATCH,
    /** A batch's count, which its view carries. */
    COUNT
  }

  /** One import's projection: what each parameter becomes, and the resource it constructs. */
  private record Shape(
      Function function,
      CallBorrows borrows,
      Map<String, Kind> kinds,
      @Nullable Resource creates,
      boolean outPointer) {
    Kind kind(Parameter p) {
      return requireNonNull(kinds.get(p.name()));
    }

    /** The returned resource a {@code ptr<R>} parameter names, or null. */
    String resource(Parameter p) {
      return ((Named) ((Pointer) p.type()).pointee()).name();
    }
  }

  private static Shape shape(Module m, Function f) {
    var returned = new HashMap<String, Resource>();
    m.ownedResources().forEach(r -> returned.put(r.name(), r));
    boolean callBorrows = m.callBorrows().stream().anyMatch(b -> b.function().equals(f.name()));
    CallBorrows borrows = callBorrows ? CallBorrows.of(m, f) : new CallBorrows(f, List.of());
    Resource destroys =
        m.ownedResources().stream()
            .filter(r -> r.destroy().equals(f.name()))
            .findFirst()
            .orElse(null);
    Resource creates =
        m.ownedResources().stream().filter(r -> r.createdBy(f.name())).findFirst().orElse(null);
    boolean outPointer = creates != null && m.outPointer(creates);
    var kinds = new HashMap<String, Kind>();
    for (Parameter p : f.abiParameters()) {
      Kind kind = Kind.PLAIN;
      BufferBorrow buffer = borrows.buffer(p);
      if (creates != null && outPointer && p.name().equals(creates.handleParameter()))
        kind = Kind.OUT;
      else if (buffer != null && buffer.batch()) kind = Kind.BATCH;
      else if (borrows.count(p) != null) kind = Kind.COUNT;
      else if (buffer != null) kind = Kind.BUFFER;
      else if (CallBorrows.cstring(p)) kind = Kind.CSTRING;
      else if (borrows.length(p) != null) kind = Kind.LENGTH;
      else if (p.type() instanceof Pointer pointer
          && pointer.pointee() instanceof Named named
          && returned.containsKey(named.name())) {
        if (destroys != null) kind = Kind.DESTROYED;
        else if (p.ownership() == Ownership.BORROWED) kind = Kind.RESOURCE;
      }
      kinds.put(p.name(), kind);
    }
    return new Shape(f, borrows, kinds, creates, outPointer);
  }

  private static List<Function> imports(Module m) {
    return m.functions().stream().filter(f -> f.direction() == Direction.IMPORT).toList();
  }

  /** Whether the module binds its implementation at compile time. */
  private static boolean bound(Module m) {
    return m.rustBinding() == RustBinding.CONST;
  }

  /** Whether an approved {@code noreturn} fact says the import never returns. */
  private static boolean diverges(Function f) {
    Fact fact = f.facts().get("noreturn");
    return fact != null && fact.enabled() && fact.approved();
  }

  /**
   * The out-pointer resources, whose constructors are imports: each has a failure type, which holds
   * any status of its constructors but a success one.
   */
  private static List<Resource> failing(Module m) {
    return m.ownedResources().stream().filter(m::outPointer).toList();
  }

  /** The trait and its support module: records, which the implementing crate names by path. */
  static String items(Module m) {
    var imports = imports(m);
    if (!m.rustImplementation() || imports.isEmpty()) return "";
    String trait = m.rustImplementationTrait();
    var out = new StringBuilder();
    out.append(
            "\n"
                + "/// Implements this module's imports over their declared contracts:"
                + " call-borrowed buffers are\n"
                + "/// slices, a returned resource is an associated type owned through `Box`, and"
                + " every other\n"
                + "/// parameter is as the raw binding declares it. ")
        .append(
            bound(m)
                ? "`"
                    + m.rustBindingType()
                    + "` binds an\n/// implementing type at compile time, and"
                    + " `define_implementations!` exports its entry points.\n"
                : "`define_implementations!` defines the\n"
                    + "/// `extern \"C\"` entry points from an implementing type.\n")
        .append("#[allow(non_snake_case)]\npub trait ")
        .append(trait)
        .append(" {\n");
    // A shared resource may be used and destroyed from any thread (threading=shared), which only
    // a Send + Sync type survives; a confined one stays on its creating thread.
    for (Resource r : m.ownedResources())
      out.append("    /// What a `")
          .append(r.name())
          .append("` handle points to: the implementation's own type, never read by callers.\n")
          .append("    type ")
          .append(r.name())
          .append(r.shared() ? ": Send + Sync" : "")
          .append(";\n");
    for (Function f : imports) {
      Shape shape = shape(m, f);
      var params = new ArrayList<String>();
      for (Parameter p : f.abiParameters()) {
        String type = traitType(shape, p);
        if (type != null) params.add(p.name() + ": " + type);
      }
      out.append("    fn ")
          .append(f.name())
          .append('(')
          .append(String.join(", ", params))
          .append(')');
      if (shape.outPointer())
        // A bound constructor's failure is a type of its own, which no success status has.
        out.append(" -> Result<Box<Self::")
            .append(requireNonNull(shape.creates()).name())
            .append(">, ")
            .append(
                bound(m)
                    ? shape.creates().rustFailureType()
                    : Types.rust(f.returns(), f.returnsGroup()))
            .append('>');
      else if (shape.creates() != null && shape.creates().handle() == null)
        out.append(" -> Option<Box<Self::")
            .append(requireNonNull(shape.creates()).name())
            .append(">>");
      else if (bound(m) && diverges(f)) out.append(" -> !");
      else if (f.returns() != Scalar.VOID)
        out.append(" -> ").append(Types.rust(f.returns(), f.returnsGroup()));
      out.append(";\n");
    }
    out.append("}\n");
    if (bound(m)) {
      for (Resource r : failing(m)) failure(m, r, out);
      entries(m, imports, out);
      binding(m, imports, out);
    }
    support(out);
    return out.toString();
  }

  /**
   * The failure type of an out-pointer resource's constructors: a status that is not one of the
   * resource's success statuses. The declared values of the status's enum that are failures are its
   * constants, which the generator decides; {@code new} decides any other status where it is made,
   * at compile time in a constant context. The entry point then returns the status without asking
   * whether it is a success.
   */
  private static void failure(Module m, Resource r, StringBuilder out) {
    Function create =
        imports(m).stream().filter(f -> r.createdBy(f.name())).findFirst().orElseThrow();
    String status = Types.rust(create.returns(), create.returnsGroup());
    String raw = create.returnsGroup() == null ? "status" : "status.0";
    var succeeded = new ArrayList<String>();
    var listed = new ArrayList<String>();
    for (long value : r.success()) {
      succeeded.add(raw + " == " + value);
      listed.add(String.valueOf(value));
    }
    String success = String.join(" || ", succeeded);
    String n = r.rustFailureType();
    out.append("\n/// A status of a `")
        .append(r.name())
        .append("` constructor that made no resource: any status but ")
        .append(String.join(", ", listed))
        .append(".\n#[derive(Clone, Copy, PartialEq, Eq, Hash, Debug)]\npub struct ")
        .append(n)
        .append('(')
        .append(status)
        .append(");\nimpl ")
        .append(n)
        .append(" {\n");
    EnumGroup group =
        create.returnsGroup() == null ? null : m.enumGroup(create.returnsGroup().name());
    if (group != null)
      for (EnumValue v : group.values())
        if (r.success().stream().noneMatch(s -> java.math.BigInteger.valueOf(s).equals(v.value())))
          out.append("    pub const ")
              .append(v.name().toUpperCase(Locale.ROOT))
              .append(": Self = Self(")
              .append(group.name())
              .append("::")
              .append(v.name().toUpperCase(Locale.ROOT))
              .append(");\n");
    out.append(
            "    /// `status` as a failure.\n"
                + "    ///\n"
                + "    /// # Panics\n"
                + "    /// When `status` is a success status. In a constant context, such as a"
                + " `const` item or a\n"
                + "    /// `const { }` block, that is a compilation error instead.\n"
                + "    #[inline(always)]\n"
                + "    #[track_caller]\n"
                + "    pub const fn new(status: ")
        .append(status)
        .append(") -> Self {\n        assert!(!(")
        .append(success)
        .append("), \"")
        .append(r.name())
        .append(": a success status is not a failure\");\n        Self(status)\n    }\n")
        .append(
            "    /// `status` as a failure, or `None` for a success status.\n"
                + "    #[inline(always)]\n"
                + "    pub const fn checked(status: ")
        .append(status)
        .append(") -> Option<Self> {\n        if ")
        .append(success)
        .append(" { None } else { Some(Self(status)) }\n    }\n")
        .append(
            "    /// The status the constructor returns.\n"
                + "    #[inline(always)]\n"
                + "    pub const fn status(self) -> ")
        .append(status)
        .append(" { self.0 }\n}\n");
  }

  /** The name of an import's function-pointer type, as {@code seam.rs} declares it. */
  private static String pointerType(Function f) {
    return Character.toUpperCase(f.name().charAt(0)) + f.name().substring(1) + "Fn";
  }

  /** The table of a binding's entry points: one function pointer of the ABI's type per import. */
  private static void entries(Module m, List<Function> imports, StringBuilder out) {
    out.append("\n/// Every import's entry point as a function pointer of the ABI's type:\n/// `")
        .append(m.rustBindingType())
        .append(
            "::<I>::ENTRIES` is an implementation's, built at compile time.\n"
                + "#[derive(Clone, Copy)]\n"
                + "#[allow(non_snake_case)]\n"
                + "pub struct ")
        .append(m.rustEntriesType())
        .append(" {\n");
    for (Function f : imports)
      out.append("    /// `")
          .append(f.symbol())
          .append("`.\n    pub ")
          .append(f.name())
          .append(": ")
          .append(pointerType(f))
          .append(",\n");
    out.append("}\n");
  }

  /**
   * The constant assertions of a binding: for each resource pointer an import takes, the layout its
   * declaration states. A handle is the implementation's {@code Box}, so its pointee's alignment
   * and size are the implementation's type's, and an approved {@code align} or {@code
   * dereferenceable} fact that type does not meet would be false at every caller.
   */
  private static List<String> contract(Module m, List<Function> imports) {
    var owned = new HashSet<String>();
    m.ownedResources().forEach(r -> owned.add(r.name()));
    var asserts = new ArrayList<String>();
    for (Function f : imports)
      for (Parameter p : f.parameters()) {
        if (!(p.type() instanceof Pointer pointer
            && pointer.pointee() instanceof Named named
            && owned.contains(named.name()))) continue;
        for (String[] layout :
            new String[][] {{"align", "align_of"}, {"dereferenceable", "size_of"}}) {
          Fact fact = p.facts().get(layout[0]);
          // As seam.ll states it: an approved fact only.
          if (fact == null || !fact.approved()) continue;
          asserts.add(
              "assert!(::core::mem::"
                  + layout[1]
                  + "::<I::"
                  + named.name()
                  + ">() >= "
                  + fact.value()
                  + ", \""
                  + f.name()
                  + "."
                  + p.name()
                  + " declares "
                  + layout[0]
                  + "="
                  + fact.value()
                  + ", which the implementation's "
                  + named.name()
                  + " does not meet\");");
        }
      }
    return asserts;
  }

  /**
   * The binding: a type generic over the implementation, never constructed, whose associated
   * functions are the entry points. They are generic, so a crate that names one compiles it against
   * the implementation, without a symbol in between.
   */
  private static void binding(Module m, List<Function> imports, StringBuilder out) {
    String trait = m.rustImplementationTrait();
    String binding = m.rustBindingType();
    var asserts = contract(m, imports);
    out.append(
            "\n"
                + "/// This module's imports bound to an implementation at compile time. Each"
                + " associated function\n"
                + "/// is an import's `extern \"C\"` entry point over `I`, with no exported"
                + " symbol: code that names one\n"
                + "/// is compiled against the implementation itself. `ENTRIES` holds them all as"
                + " function pointers,\n"
                + "/// and `define_implementations!` exports them under the imports' symbols.\n"
                + "pub struct ")
        .append(binding)
        .append("<I: ")
        .append(trait)
        .append(">(::core::marker::PhantomData<fn() -> I>);\n#[allow(non_snake_case)]\nimpl<I: ")
        .append(trait)
        .append("> ")
        .append(binding)
        .append("<I> {\n")
        .append(
            "    /// The contracts `I`'s types can break, decided when `I` is bound: a resource"
                + " type smaller or\n"
                + "    /// less aligned than its handles are declared fails compilation here."
                + " Every entry point and\n"
                + "    /// `ENTRIES` evaluate it.\n"
                + "    pub const CONTRACT: () = ");
    if (asserts.isEmpty()) out.append("();\n");
    else {
      out.append("{\n");
      for (String check : asserts) out.append("        ").append(check).append('\n');
      out.append("    };\n");
    }
    out.append("    /// Every entry point, bound to `I`.\n    pub const ENTRIES: ")
        .append(m.rustEntriesType())
        .append(" = {\n        let () = Self::CONTRACT;\n        ")
        .append(m.rustEntriesType())
        .append(" {\n");
    for (Function f : imports)
      out.append("            ").append(f.name()).append(": Self::").append(f.name()).append(",\n");
    out.append("        }\n    };\n");
    Site site = new Site("I", "", "    ", true, !asserts.isEmpty());
    for (Function f : imports) {
      out.append("    /// `")
          .append(f.symbol())
          .append(
              "`, bound to `I`.\n"
                  + "    ///\n"
                  + "    /// # Safety\n"
                  + "    /// The caller upholds the import's declared contract.\n"
                  + "    #[inline(always)]\n");
      entry(shape(m, f), f.name(), site, out);
    }
    out.append("}\n");
  }

  /** {@code define_implementations!}, or nothing without the trait. */
  static String macro(Module m, String fingerprint) {
    var imports = imports(m);
    if (!m.rustImplementation() || imports.isEmpty()) return "";
    String trait = m.rustImplementationTrait();
    var out = new StringBuilder();
    out.append(
            bound(m)
                ? "\n/// Exports every import's entry point, bound at compile time to a type"
                    + " implementing `"
                : "\n/// Defines every import's `extern \"C\"` entry point from a type"
                    + " implementing `")
        .append(trait)
        .append(
            "`.\n/// Pass this module's path after the type when its items are not in scope.\n"
                + "#[allow(unused_macros)]\nmacro_rules! define_implementations {\n"
                + "    ($implementation:ty) => {\n");
    arm(m, imports, "", out);
    out.append("    };\n    ($implementation:ty, $($seam:ident)::+) => {\n");
    RustFfi.sameAbi(fingerprint, "        ", out);
    arm(m, imports, "$($seam)::+::", out);
    out.append("    };\n}\n#[allow(unused_imports)]\npub(crate) use define_implementations;\n");
    return out.toString();
  }

  /**
   * One arm of the macro, naming the records through {@code q}. With the trait it defines each
   * entry point in full. Bound, it evaluates the binding's contract as a constant item, which a
   * build that generates no code checks too, and exports each entry point through a function of the
   * import's symbol that the binding's is inlined into.
   */
  private static void arm(Module m, List<Function> imports, String q, StringBuilder out) {
    if (!bound(m)) {
      Site site =
          new Site(
              "<$implementation as " + q + m.rustImplementationTrait() + ">",
              q,
              "        ",
              false,
              false);
      for (Function f : imports) {
        out.append("        #[unsafe(no_mangle)]\n        #[allow(non_snake_case)]\n");
        entry(shape(m, f), f.symbol(), site, out);
      }
      return;
    }
    String binding = q + m.rustBindingType() + "::<$implementation>::";
    out.append("        const _: () = ").append(binding).append("CONTRACT;\n");
    for (Function f : imports) {
      out.append(
              "        #[unsafe(no_mangle)]\n"
                  + "        #[allow(non_snake_case)]\n"
                  + "        pub unsafe extern \"C\" fn ")
          .append(f.symbol())
          .append('(')
          .append(
              String.join(
                  ", ",
                  f.abiParameters().stream().map(p -> p.name() + ": " + Types.rust(p, q)).toList()))
          .append(')');
      if (f.returns() != Scalar.VOID)
        out.append(" -> ").append(Types.rust(f.returns(), f.returnsGroup(), q));
      out.append(" {\n            unsafe { ")
          .append(binding)
          .append(f.name())
          .append('(')
          .append(String.join(", ", f.abiParameters().stream().map(Parameter::name).toList()))
          .append(") }\n        }\n");
    }
  }

  /**
   * Where an entry point is written and how it reaches the implementation: {@code implementation}
   * spells the implementing type, {@code q} the path of the records, and {@code indent} the
   * function's own indentation. A {@code bound} site is the binding's, generic over the
   * implementation; {@code checked} says its contract has assertions to evaluate.
   */
  private record Site(
      String implementation, String q, String indent, boolean bound, boolean checked) {}

  /** The trait's type for one parameter, or null for a length its buffer's slice carries. */
  private static @Nullable String traitType(Shape shape, Parameter p) {
    return switch (shape.kind(p)) {
      case LENGTH, OUT, COUNT -> null;
      case BATCH -> {
        BufferBorrow b = requireNonNull(shape.borrows().buffer(p));
        yield (b.elementsNullable() ? "OptionalBufferBatch<'_, " : "BufferBatch<'_, ")
            + Types.rust(shape.borrows().lengthElement(b))
            + ">";
      }
      case CSTRING -> p.nullable() ? "Option<&::core::ffi::CStr>" : "&::core::ffi::CStr";
      case BUFFER -> {
        String slice = p.access() == Access.READ ? "&[u8]" : "&mut [u8]";
        yield p.nullable() ? "Option<" + slice + ">" : slice;
      }
      case DESTROYED -> {
        String owned = "Box<Self::" + shape.resource(p) + ">";
        yield p.nullable() ? "Option<" + owned + ">" : owned;
      }
      case RESOURCE -> {
        String borrowed = "&Self::" + shape.resource(p);
        yield p.nullable() ? "Option<" + borrowed + ">" : borrowed;
      }
      case PLAIN -> Types.rust(p);
    };
  }

  /**
   * Slices from pointer and length, each checked once. A null pointer for a buffer declared {@code
   * nullable=false}, an absent buffer with a nonzero length, and a 64-bit length that is negative
   * or past {@code isize::MAX} break the caller's contract: debug builds assert, and release builds
   * read an empty slice rather than build one from null or past the address space.
   */
  private static void support(StringBuilder out) {
    out.append("\n#[doc(hidden)]\n#[allow(dead_code)]\npub mod ")
        .append(SUPPORT)
        .append(
            """
             {
                #[inline(always)]
                pub const fn signed(length: i64) -> usize {
                    // A u64 length past isize::MAX arrives here negative: both read as empty.
                    debug_assert!(length >= 0, "buffer length negative or past isize::MAX");
                    if length < 0 { 0 } else { length as usize }
                }
                #[inline(always)]
                pub const unsafe fn slice<'a>(pointer: *const u8, length: usize) -> &'a [u8] {
                    if pointer.is_null() {
                        debug_assert!(false, "null buffer declared nullable=false");
                        return &[];
                    }
                    debug_assert!(length <= isize::MAX as usize, "buffer length overflows isize");
                    // SAFETY: the caller lends `length` readable bytes at `pointer` for the call.
                    unsafe { ::core::slice::from_raw_parts(pointer, length) }
                }
                #[inline(always)]
                pub const unsafe fn slice_mut<'a>(pointer: *mut u8, length: usize) -> &'a mut [u8] {
                    if pointer.is_null() {
                        debug_assert!(false, "null buffer declared nullable=false");
                        return &mut [];
                    }
                    debug_assert!(length <= isize::MAX as usize, "buffer length overflows isize");
                    // SAFETY: the caller lends `length` exclusive bytes at `pointer` for the call.
                    unsafe { ::core::slice::from_raw_parts_mut(pointer, length) }
                }
                #[inline(always)]
                pub const unsafe fn optional<'a>(pointer: *const u8, length: usize) -> Option<&'a [u8]> {
                    if pointer.is_null() {
                        debug_assert!(length == 0, "absent buffer with a nonzero length");
                        return None;
                    }
                    Some(unsafe { slice(pointer, length) })
                }
                #[inline(always)]
                pub const unsafe fn optional_mut<'a>(pointer: *mut u8, length: usize) -> Option<&'a mut [u8]> {
                    if pointer.is_null() {
                        debug_assert!(length == 0, "absent buffer with a nonzero length");
                        return None;
                    }
                    Some(unsafe { slice_mut(pointer, length) })
                }
            }
            """);
  }

  /**
   * One entry point, named {@code name} at {@code site}: converts each argument once, calls the
   * implementation, converts back. Rust ignores {@code #[inline]} on an exported function (and
   * warns), so the entry point carries none of its own; the conversions it calls are {@code
   * #[inline(always)]} and the implementation is a static call. The caller writes the attributes.
   */
  private static void entry(Shape shape, String name, Site site, StringBuilder out) {
    Function f = shape.function();
    String implementation = site.implementation();
    String q = site.q();
    String pad = site.indent() + "    ";
    var body = new StringBuilder();
    var args = new ArrayList<String>();
    String early = null;
    for (Parameter p : f.abiParameters()) {
      switch (shape.kind(p)) {
        case LENGTH, OUT, COUNT -> {}
        case BATCH -> {
          // The view checks nothing more than a raw caller's contract allows: see from_raw.
          BufferBorrow b = requireNonNull(shape.borrows().buffer(p));
          body.append(pad)
              .append("let ")
              .append(p.name())
              .append(" = unsafe { ")
              .append(q)
              .append(b.elementsNullable() ? "OptionalBufferBatch" : "BufferBatch")
              .append("::from_raw(")
              .append(p.name())
              .append(", ")
              .append(b.length())
              .append(", ")
              .append(b.count())
              .append(") };\n");
          args.add(p.name());
        }
        case CSTRING -> {
          String text = "unsafe { ::core::ffi::CStr::from_ptr(" + p.name() + ".cast()) }";
          if (p.nullable())
            args.add("if " + p.name() + ".is_null() { None } else { Some(" + text + ") }");
          else {
            // A CStr from null is undefined, and no result is safe to make up.
            body.append(pad)
                .append("if ")
                .append(p.name())
                .append(".is_null() { ::core::panic!(\"")
                .append(f.name())
                .append(": null ")
                .append(p.name())
                .append("\") }\n");
            args.add(text);
          }
        }
        case PLAIN -> args.add(p.name());
        case BUFFER -> {
          BufferBorrow b = requireNonNull(shape.borrows().buffer(p));
          Parameter length =
              f.abiParameters().stream()
                  .filter(x -> x.name().equals(b.length()))
                  .findFirst()
                  .orElseThrow();
          // A 64-bit length past isize::MAX would be undefined in a slice: it is negative as an
          // i64, and reads as empty as a negative one does. A u32 always fits.
          String count =
              length.type() == Scalar.U32
                  ? length.name() + " as usize"
                  : q + SUPPORT + "::signed(" + length.name() + " as i64)";
          boolean writable = p.access() != Access.READ;
          String helper = (p.nullable() ? "optional" : "slice") + (writable ? "_mut" : "");
          body.append(pad)
              .append("let ")
              .append(p.name())
              .append(" = unsafe { ")
              .append(q)
              .append(SUPPORT)
              .append("::")
              .append(helper)
              .append('(')
              .append(p.name())
              .append(", ")
              .append(count)
              .append(") };\n");
          args.add(p.name());
        }
        case DESTROYED -> {
          String owned = "unsafe { Box::from_raw(" + p.name() + ".cast()) }";
          if (p.nullable())
            args.add("if " + p.name() + ".is_null() { None } else { Some(" + owned + ") }");
          else {
            // Box::from_raw(null) is undefined: a null the declaration rules out is a no-op.
            early =
                "if "
                    + p.name()
                    + ".is_null() {\n"
                    + pad
                    + "    ::core::debug_assert!(false, \""
                    + f.name()
                    + ": null "
                    + shape.resource(p)
                    + "\");\n"
                    + pad
                    + "    return;\n"
                    + pad
                    + "}\n";
            args.add(owned);
          }
        }
        case RESOURCE -> {
          String target = implementation + "::" + shape.resource(p);
          String reference = "unsafe { &*" + p.name() + ".cast::<" + target + ">() }";
          if (p.nullable())
            args.add("if " + p.name() + ".is_null() { None } else { Some(" + reference + ") }");
          else {
            // A reference from null is undefined, and no result is safe to make up: a panic in an
            // extern "C" function aborts, in every build.
            body.append(pad)
                .append("if ")
                .append(p.name())
                .append(".is_null() { ::core::panic!(\"")
                .append(f.name())
                .append(": null ")
                .append(shape.resource(p))
                .append("\") }\n");
            args.add(reference);
          }
        }
      }
    }
    out.append(site.indent())
        .append("pub unsafe extern \"C\" fn ")
        .append(name)
        .append('(')
        .append(
            String.join(
                ", ",
                f.abiParameters().stream().map(p -> p.name() + ": " + Types.rust(p, q)).toList()))
        .append(')');
    if (f.returns() != Scalar.VOID)
      out.append(" -> ").append(Types.rust(f.returns(), f.returnsGroup(), q));
    out.append(" {\n");
    // The binding's contract is evaluated wherever an entry point is instantiated.
    if (site.checked()) out.append(pad).append("let () = Self::CONTRACT;\n");
    if (early != null) out.append(pad).append(early);
    out.append(body);
    String call = implementation + "::" + f.name() + "(" + String.join(", ", args) + ")";
    if (shape.outPointer() && site.bound()) {
      // As below, but the failure's type has no success status: nothing is left to check.
      String slot = requireNonNull(shape.creates()).handleParameter();
      String group = f.returnsGroup() == null ? null : q + f.returnsGroup().name();
      long first = shape.creates().success().getFirst();
      out.append(pad)
          .append("match ")
          .append(call)
          .append(" {\n")
          .append(pad)
          .append("    Ok(myna_owned) => {\n")
          .append(pad)
          .append("        if ")
          .append(slot)
          .append(".is_null() {\n")
          .append(pad)
          .append("            drop(myna_owned);\n")
          .append(pad)
          .append("        } else {\n")
          .append(pad)
          .append("            unsafe { ")
          .append(slot)
          .append(".write(Box::into_raw(myna_owned).cast()) };\n")
          .append(pad)
          .append("        }\n")
          .append(pad)
          .append("        ")
          .append(group == null ? String.valueOf(first) : group + "(" + first + ")")
          .append('\n')
          .append(pad)
          .append("    }\n")
          .append(pad)
          .append("    Err(failure) => failure.status(),\n")
          .append(pad)
          .append("}\n");
    } else if (shape.outPointer()) {
      // Ok writes the box into the slot (or drops it when the slot is null, which only a nullable
      // parameter allows) and returns the first success status; Err returns its own status.
      String slot = requireNonNull(shape.creates()).handleParameter();
      String group = f.returnsGroup() == null ? null : q + f.returnsGroup().name();
      long first = shape.creates().success().getFirst();
      String success = group == null ? String.valueOf(first) : group + "(" + first + ")";
      var succeeded = new ArrayList<String>();
      for (long value : shape.creates().success())
        succeeded.add((group == null ? "status" : "status.0") + " == " + value);
      out.append(pad)
          .append("match ")
          .append(call)
          .append(" {\n")
          .append(pad)
          // A name no parameter takes: the slot is read inside the arm.
          .append("    Ok(myna_owned) => {\n")
          .append(pad)
          .append("        if ")
          .append(slot)
          .append(".is_null() {\n")
          .append(pad)
          .append("            drop(myna_owned);\n")
          .append(pad)
          .append("        } else {\n")
          .append(pad)
          .append("            unsafe { ")
          .append(slot)
          .append(".write(Box::into_raw(myna_owned).cast()) };\n")
          .append(pad)
          .append("        }\n")
          .append(pad)
          .append("        ")
          .append(success)
          .append('\n')
          .append(pad)
          .append("    }\n")
          .append(pad)
          .append("    Err(status) => {\n")
          .append(pad)
          // A success status without a handle in the slot cannot be represented safely: the caller
          // would own whatever the slot held. Abort in every build.
          .append("        if ")
          .append(String.join(" || ", succeeded))
          .append(" {\n")
          .append(pad)
          .append("            ::core::panic!(\"")
          .append(f.name())
          .append(": Err with a success status\");\n")
          .append(pad)
          .append("        }\n")
          .append(pad)
          .append("        status\n")
          .append(pad)
          .append("    }\n")
          .append(pad)
          .append("}\n");
    } else if (shape.creates() != null && shape.creates().handle() == null)
      out.append(pad)
          .append("match ")
          .append(call)
          .append(" {\n")
          .append(pad)
          .append("    Some(owned) => Box::into_raw(owned).cast(),\n")
          .append(pad)
          .append("    None => ::core::ptr::null_mut(),\n")
          .append(pad)
          .append("}\n");
    else out.append(pad).append(call).append('\n');
    out.append(site.indent()).append("}\n");
  }
}
