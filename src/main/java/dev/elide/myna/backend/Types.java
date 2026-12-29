// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Names;
import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import java.math.BigInteger;
import org.jspecify.annotations.Nullable;

final class Types {
  private Types() {}

  // Standalone generated sources have no annotation dependency. Keep the declaration marker
  // in a reserved namespace so even a user-defined enum called Nullable remains usable.
  static final String NULLABILITY =
"""
    private static final class Myna$Annotations {
        /** A missing symbol or unlisted enum value is represented by Java null. */
        @java.lang.annotation.Target({java.lang.annotation.ElementType.FIELD, java.lang.annotation.ElementType.METHOD})
        @interface Nullable {}
    }
""";

  static String c(Type type) {
    if (type instanceof FunctionPointer f) return f.signature();
    if (type == Isolate.THREAD) return "void *";
    if (type instanceof Pointer p) return c(p.pointee()) + " *";
    if (type instanceof Named n) return "struct " + n.name();
    Scalar s = (Scalar) type;
    return switch (s) {
      case VOID -> "void";
      case BOOL -> "bool";
      case CHAR -> "char";
      case USIZE -> "size_t";
      case ISIZE -> "ptrdiff_t";
      case F32 -> "float";
      case F64 -> "double";
      default -> (s.text().startsWith("u") ? "uint" : "int") + s.bytes * 8 + "_t";
    };
  }

  /** The C type, spelled with the group's typedef when the value belongs to an enum or flags. */
  static String c(Module m, Type type, @Nullable GroupRef group) {
    return group == null ? c(type) : Names.cTypedef(m, group.name());
  }

  static String c(Module m, Parameter p) {
    return p.group() == null ? c(p) : Names.cTypedef(m, p.group().name());
  }

  static String c(Parameter p) {
    if (p.type() instanceof Pointer ptr && p.constPointer()) return c(ptr.pointee()) + " const *";
    return c(p.type());
  }

  static String rust(Type type) {
    if (type instanceof FunctionPointer f) return f.signature();
    if (type == Isolate.THREAD) return "*mut core::ffi::c_void";
    if (type instanceof Pointer p) return "*mut " + rust(p.pointee());
    if (type instanceof Named n) return n.name();
    if (type == Scalar.VOID) return "core::ffi::c_void";
    if (type == Scalar.CHAR) return "core::ffi::c_char";
    return type.text();
  }

  /** Rust type with declared names qualified by {@code q}, for macros expanded elsewhere. */
  static String rust(Type type, String q) {
    if (type instanceof FunctionPointer f) return q + f.signature();
    if (type instanceof Named n) return q + n.name();
    if (type instanceof Pointer p) return "*mut " + rust(p.pointee(), q);
    return rust(type);
  }

  /** The Rust type, spelled as the group's newtype when the value belongs to an enum or flags. */
  static String rust(Type type, @Nullable GroupRef group) {
    return group == null ? rust(type) : group.name();
  }

  static String rust(Type type, @Nullable GroupRef group, String q) {
    return group == null ? rust(type, q) : q + group.name();
  }

  static String rust(Parameter p, String q) {
    if (p.group() != null) return q + p.group().name();
    if (p.type() instanceof Pointer ptr)
      return (p.constPointer() ? "*const " : "*mut ") + rust(ptr.pointee(), q);
    return rust(p.type(), q);
  }

  static String rust(Parameter p) {
    if (p.group() != null) return p.group().name();
    if (p.type() instanceof Pointer ptr)
      return (p.constPointer() ? "*const " : "*mut ") + rust(ptr.pointee());
    return rust(p.type());
  }

  /**
   * The Native Image carrier: a pointer to a declared struct or opaque type is that type's typed
   * pointer interface, nested in the Native Image class; every other type is {@link #java(Type)}.
   */
  static String nativeImage(Type type) {
    return type instanceof Pointer p && p.pointee() instanceof Named n ? n.name() : java(type);
  }

  /**
   * Word carriers; typed C pointers where the pointee has one. A pointer to a pointer is a plain
   * word ({@code CCharPointerPointer} for C strings), and so is a pointer to a declared type here:
   * {@link #nativeImage(Type)} gives that one its interface.
   */
  static String java(Type type) {
    if (type instanceof FunctionPointer f) return f.signature();
    if (type == Isolate.THREAD) return "IsolateThread";
    if (type instanceof Pointer p) {
      if (p.pointee() instanceof Pointer inner && inner.pointee() instanceof Scalar s)
        if (s == Scalar.I8 || s == Scalar.U8 || s == Scalar.CHAR) return "CCharPointerPointer";
      if (!(p.pointee() instanceof Scalar s)) return "PointerBase";
      return switch (s) {
        case VOID -> "VoidPointer";
        case BOOL, CHAR, I8, U8 -> "CCharPointer";
        case USIZE, ISIZE -> "WordPointer";
        case I16, U16 -> "CShortPointer";
        case I32, U32 -> "CIntPointer";
        case I64, U64 -> "CLongPointer";
        case F32 -> "CFloatPointer";
        case F64 -> "CDoublePointer";
      };
    }
    return switch ((Scalar) type) {
      case VOID -> "void";
      case BOOL -> "boolean";
      case CHAR, I8, U8 -> "byte";
      case I16, U16 -> "short";
      case I32, U32 -> "int";
      case I64, U64, USIZE, ISIZE -> "long";
      case F32 -> "float";
      case F64 -> "double";
    };
  }

  /**
   * A status in its Java carrier compared against a declared {@code success=} value: unsigned
   * results widen unsigned (a {@code u8} status of 200 is 200, not -56), in the carrier the literal
   * then takes ({@code L} when the comparison is on longs).
   */
  static String statusMatches(Scalar type, boolean charUnsigned, String status, long value) {
    String widened =
        switch (type) {
          case U8 -> "Byte.toUnsignedInt(" + status + ")";
          case CHAR -> charUnsigned ? "Byte.toUnsignedInt(" + status + ")" : status;
          case U16 -> "Short.toUnsignedInt(" + status + ")";
          case U32 -> "Integer.toUnsignedLong(" + status + ")";
          default -> status;
        };
    boolean longs =
        type == Scalar.U32
            || type == Scalar.I64
            || type == Scalar.U64
            || type == Scalar.USIZE
            || type == Scalar.ISIZE;
    return widened + " == " + value + (longs ? "L" : "");
  }

  static String ffmCarrier(Type type) {
    return type instanceof Scalar ? java(type) : "MemorySegment";
  }

  static String layout(Type type) {
    if (type instanceof Named n) return n.name() + "_LAYOUT"; // by value; declared in the FFM class
    if (!(type instanceof Scalar)) return "ValueLayout.ADDRESS";
    return switch ((Scalar) type) {
      case BOOL -> "ValueLayout.JAVA_BOOLEAN";
      case CHAR, I8, U8 -> "ValueLayout.JAVA_BYTE";
      case I16, U16 -> "ValueLayout.JAVA_SHORT";
      case I32, U32 -> "ValueLayout.JAVA_INT";
      case I64, U64, USIZE, ISIZE -> "ValueLayout.JAVA_LONG";
      case F32 -> "ValueLayout.JAVA_FLOAT";
      case F64 -> "ValueLayout.JAVA_DOUBLE";
      case VOID -> throw new IllegalArgumentException("void has no FFM layout");
    };
  }

  static String llvm(Type type) {
    if (!(type instanceof Scalar)) return "ptr";
    return switch ((Scalar) type) {
      case VOID -> "void";
      case BOOL -> "i1";
      case F32 -> "float";
      case F64 -> "double";
      default -> "i" + ((Scalar) type).bytes * 8;
    };
  }

  /**
   * C ABI extension of a sub-32-bit parameter, as clang and rustc both emit it: extended on x86-64
   * and Apple arm64, left to the callee on AAPCS64 Linux. Returns are not described: the producers
   * disagree on x86-64 Linux (clang extends, rustc does not).
   */
  static String extension(Type type, @Nullable String target) {
    if (!(type instanceof Scalar s) || s.bytes >= 4 || s == Scalar.VOID) return "";
    if ("aarch64-unknown-linux-gnu".equals(target)) return "";
    if ("x86_64-pc-windows-msvc".equals(target) && s != Scalar.BOOL) return "";
    return switch (s) {
      case CHAR, I8, I16 -> "signext";
      default -> "zeroext";
    };
  }

  /**
   * A Java compile-time constant of an integer scalar in its same-width signed carrier ({@link
   * #java(Type)}): hex of the raw bits when {@code hex} (unsigned consts, flag masks) or when a
   * decimal would not fit the signed carrier, decimal otherwise. {@code byte} and {@code short}
   * values are a cast of an {@code int} literal, which is still a constant expression usable as a
   * {@code case} label.
   */
  static String javaLiteral(Scalar type, BigInteger value, boolean hex) {
    int bits = type == Scalar.USIZE || type == Scalar.ISIZE ? 64 : type.bytes * 8;
    BigInteger raw = value.signum() < 0 ? value.add(BigInteger.ONE.shiftLeft(bits)) : value;
    // A narrow value is a cast of an int literal, which holds every u8/u16 value in decimal.
    boolean fits = bits < 32 || value.bitLength() < bits;
    String text = hex || !fits ? "0x" + raw.toString(16) : value.toString();
    return switch (java(type)) {
      case "long" -> text + "L";
      case "byte", "short" -> "(" + java(type) + ") " + text;
      default -> text;
    };
  }
}
