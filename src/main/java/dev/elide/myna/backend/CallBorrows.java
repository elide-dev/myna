// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import java.util.*;
import org.jspecify.annotations.Nullable;

/**
 * The call borrows of one function: which parameters are byte buffers and which carry their
 * lengths. Every other parameter passes through a wrapper in the backend's ordinary carrier.
 */
record CallBorrows(Function function, List<BufferBorrow> borrows) {
  CallBorrows {
    borrows = List.copyOf(borrows);
  }

  /** Every function with call borrows only, in the module's borrow order (by function name). */
  static List<CallBorrows> of(Module m) {
    var names = new LinkedHashSet<String>();
    m.callBorrows().forEach(b -> names.add(b.function()));
    // An import with a C string parameter gets the same wrappers, unless a buffer of it is held.
    var held = new HashSet<String>();
    m.borrows()
        .forEach(b -> {
          if (b.held()) held.add(b.function());
        });
    for (Function f : m.functions())
      if (f.direction() == Direction.IMPORT
          && f.variadicAfter() == null
          && !held.contains(f.name())
          && f.parameters().stream().anyMatch(CallBorrows::cstring)) names.add(f.name());
    var result = new ArrayList<CallBorrows>();
    for (String name : names)
      result.add(
          of(
              m,
              m.functions().stream().filter(f -> f.name().equals(name)).findFirst().orElseThrow()));
    return result;
  }

  /** The borrows declared for {@code f}; none for a function without one. */
  static CallBorrows of(Module m, Function f) {
    return new CallBorrows(
        f, m.borrows().stream().filter(b -> b.function().equals(f.name())).toList());
  }

  /** The borrow whose buffer is {@code p}, or null. */
  @Nullable BufferBorrow buffer(Parameter p) {
    for (BufferBorrow b : borrows) if (b.parameter().equals(p.name())) return b;
    return null;
  }

  /** The borrow whose length is {@code p}, or null. */
  @Nullable BufferBorrow length(Parameter p) {
    for (BufferBorrow b : borrows) if (b.length().equals(p.name())) return b;
    return null;
  }

  /** The batch whose count is {@code p}, or null. */
  @Nullable BufferBorrow count(Parameter p) {
    for (BufferBorrow b : borrows) if (b.batch() && p.name().equals(b.count())) return b;
    return null;
  }

  /** Whether {@code p} is a length or count the wrapper derives instead of taking. */
  boolean derived(Parameter p) {
    return length(p) != null || count(p) != null;
  }

  /** Whether any borrow of the function is a batch. */
  boolean batched() {
    return borrows.stream().anyMatch(BufferBorrow::batch);
  }

  /** The element type of a batch's lengths array. */
  Scalar lengthElement(BufferBorrow b) {
    return (Scalar) ((Pointer) parameter(b.length()).type()).pointee();
  }

  /** The scalar type of a batch's count. */
  Scalar countType(BufferBorrow b) {
    return (Scalar) parameter(requireNonNull(b.count())).type();
  }

  /** The largest value a 32-bit integer type carries, as a Java {@code long} literal. */
  static String max32(Scalar type) {
    return type == Scalar.I32 ? "2147483647L" : "4294967295L";
  }

  private Parameter parameter(String name) {
    return function.parameters().stream()
        .filter(p -> p.name().equals(name))
        .findFirst()
        .orElseThrow();
  }

  /**
   * Whether the callee may write the buffer. Write-only access counts exactly like read/write: a
   * wrapper never assumes the callee does not read the bytes it is given.
   */
  boolean writable(BufferBorrow b) {
    return parameter(b.parameter()).access() != Access.READ;
  }

  /**
   * Whether the buffer may be absent. Every wrapper then takes its own spelling of "no buffer" and
   * passes the null pointer with length zero; a buffer that is present, empty or not, is lent
   * exactly as a non-nullable one is.
   */
  boolean nullable(BufferBorrow b) {
    return parameter(b.parameter()).nullable();
  }

  /**
   * The alignment the buffer's parameter promises its callee ({@code align=N@explicit_contract}),
   * or zero for none. A caller contract: cells copy a buffer that violates it, and the other
   * wrappers assert it in debug builds only.
   */
  long align(BufferBorrow b) {
    return align(parameter(b.parameter()));
  }

  static long align(Parameter p) {
    Fact fact = p.facts().get("align");
    return fact != null && fact.approved() ? Long.parseLong(fact.value()) : 0;
  }

  /**
   * A Java {@code assert} statement for a buffer at {@code address} of {@code length} bytes, or
   * nothing without an {@code align} fact. A single AND of the address: it costs nothing where
   * assertions are off, which is HotSpot without {@code -ea} and any Native Image built without
   * assertions. An empty buffer is exempt because every wrapper lends it an aligned dummy in its
   * place, whatever address it reports, which LLVM's {@code align} attribute requires: it does not
   * depend on the extent.
   */
  String alignmentAssertion(BufferBorrow b, String address, String length, String pad) {
    long align = align(b);
    if (align <= 1) return "";
    return pad
        + "assert "
        + length
        + " == 0 || ("
        + address
        + " & "
        + (align - 1)
        + "L) == 0 : \""
        + function.name()
        + "."
        + b.parameter()
        + " requires "
        + align
        + "-byte alignment\";\n";
  }

  /** Whether the length travels in a 32-bit carrier, so the byte count needs a range check. */
  boolean narrow(BufferBorrow b) {
    Type type = parameter(b.length()).type();
    return type == Scalar.I32 || type == Scalar.U32;
  }

  /** The largest byte count a 32-bit length carries, as a Java {@code long} literal. */
  String maxLength(BufferBorrow b) {
    return parameter(b.length()).type() == Scalar.I32 ? "2147483647L" : "4294967295L";
  }

  /**
   * Distinguishes one buffer's generated locals: nothing for a function's only buffer, which keeps
   * single-buffer wrappers as they were, and the buffer's parameter position otherwise.
   */
  String suffix(BufferBorrow b) {
    if (borrows.size() == 1) return "";
    return String.valueOf(function.parameters().indexOf(parameter(b.parameter())));
  }

  /** Whether a parameter other than a buffer is a pointer, which the wrapper cannot vouch for. */
  boolean passesPointers() {
    return function.parameters().stream()
        .anyMatch(p ->
            buffer(p) == null && length(p) == null && !cstring(p) && p.type() instanceof Pointer);
  }

  /** Whether the parameter is a NUL-terminated string ({@code access=cstring}). */
  static boolean cstring(Parameter p) {
    return p.access() == Access.CSTRING;
  }
}
