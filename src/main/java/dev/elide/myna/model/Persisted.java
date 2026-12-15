// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.model;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam.GroupRef;
import dev.elide.myna.model.Seam.Scalar;
import java.util.*;
import org.jspecify.annotations.Nullable;

/**
 * Persisted formats (myna#167): versioned byte layouts of tagged nodes with backward references,
 * declared as families of nodes and the formats over them. See {@code docs/formats.md}.
 */
public final class Persisted {
  private Persisted() {}

  /** Bumped only when Myna changes how a descriptor maps to bytes; part of every layout hash. */
  public static final int WIRE_RULES = 1;

  /** The fixed header size in bytes. */
  public static final int HEADER_BYTES = 40;

  /** The encoded absent optional reference. */
  public static final long NO_REF = 0xFFFF_FFFFL;

  public record Family(String name) {}

  /** The five required format limits. */
  public record Limits(
      long maxBytes, long maxNodes, long maxStrings, long maxDepth, long maxWork) {}

  public record Format(
      String name,
      String family,
      long version,
      long magic,
      @Nullable String pinned,
      boolean draft,
      Limits limits,
      @Nullable String headerWord,
      List<String> roots) {
    public Format {
      roots = List.copyOf(roots);
    }
  }

  public enum Sharing {
    INTERNED,
    UNIQUE;

    public String text() {
      return name().toLowerCase(Locale.ROOT);
    }
  }

  public enum MemberKind {
    /** A scalar in the fixed part. */
    FIELD("field"),
    /** A length-prefixed byte payload. */
    BYTES("bytes"),
    /** A string-table id. */
    STRING("string"),
    /** One backward node reference. */
    REF("ref"),
    /** A counted list of backward node references. */
    REFS("refs"),
    /** A counted list of scalars. */
    SCALAR_LIST("list"),
    /** A counted list of untagged inline elements. */
    ELEMENT_LIST("elements"),
    /** A counted list of tagged inline elements. */
    UNION_LIST("union");

    private final String text;

    MemberKind(String text) {
      this.text = text;
    }

    public String text() {
      return text;
    }

    /** Whether the member has a variable payload after the fixed part. */
    public boolean variable() {
      return this == BYTES
          || this == REFS
          || this == SCALAR_LIST
          || this == ELEMENT_LIST
          || this == UNION_LIST;
    }
  }

  /**
   * One member of a node or element, in wire order. {@code scalar} is the field or list scalar;
   * {@code target} names the {@code node=} target (a node, a kind or {@code any}), the element of
   * {@code element=} or the union of {@code union=}; {@code max} bounds a count or byte length.
   */
  public record Member(
      String name,
      MemberKind kind,
      @Nullable Scalar scalar,
      @Nullable GroupRef group,
      @Nullable String target,
      boolean optional,
      @Nullable Long max) {
    /** The declared scalar for a field or scalar list. */
    public Scalar requireScalar() {
      return requireNonNull(scalar, "expected a scalar member");
    }

    /** The referenced declaration for a reference or inline element list. */
    public String requireTarget() {
      return requireNonNull(target, "expected a member with a target");
    }
  }

  public record Node(String name, String family, int tag, Sharing sharing, List<Member> members) {
    public Node {
      members = List.copyOf(members);
    }
  }

  /**
   * An inline element; {@code tag} is null for an element used untagged through {@code element=}.
   */
  public record Element(String name, String family, @Nullable Integer tag, List<Member> members) {
    public Element {
      members = List.copyOf(members);
    }
  }

  public record Kind(String name, String family, List<String> nodes) {
    public Kind {
      nodes = List.copyOf(nodes);
    }
  }

  public record Union(String name, String family, List<String> elements) {
    public Union {
      elements = List.copyOf(elements);
    }
  }

  /**
   * Every persisted-format declaration of a module, each list sorted by name. {@code lines} maps a
   * declaration ({@code "node Name"}, {@code "kind Name"}, ...) or a member ({@code "node Name
   * member name"}) to its 1-based descriptor line, for diagnostics only: it is not part of
   * equality, the canonical JSON or any fingerprint, and is empty for a module not parsed from a
   * descriptor.
   */
  public record Declarations(
      List<Family> families,
      List<Format> formats,
      List<Node> nodes,
      List<Element> elements,
      List<Kind> kinds,
      List<Union> unions,
      Map<String, Integer> lines) {
    public static final Declarations EMPTY =
        new Declarations(List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

    /** Declarations without source lines. */
    public Declarations(
        List<Family> families,
        List<Format> formats,
        List<Node> nodes,
        List<Element> elements,
        List<Kind> kinds,
        List<Union> unions) {
      this(families, formats, nodes, elements, kinds, unions, Map.of());
    }

    /** The descriptor line of {@code declaration}, or 0 when unknown. */
    public int line(String declaration) {
      return lines.getOrDefault(declaration, 0);
    }

    @Override
    public boolean equals(@Nullable Object o) {
      return o instanceof Declarations d
          && families.equals(d.families)
          && formats.equals(d.formats)
          && nodes.equals(d.nodes)
          && elements.equals(d.elements)
          && kinds.equals(d.kinds)
          && unions.equals(d.unions);
    }

    @Override
    public int hashCode() {
      return Objects.hash(families, formats, nodes, elements, kinds, unions);
    }

    public Declarations {
      lines = lines.isEmpty() ? Map.of() : Map.copyOf(lines);
      families = sorted(families, Comparator.comparing(Family::name));
      formats = sorted(formats, Comparator.comparing(Format::name));
      nodes = sorted(nodes, Comparator.comparing(Node::name));
      elements = sorted(elements, Comparator.comparing(Element::name));
      kinds = sorted(kinds, Comparator.comparing(Kind::name));
      unions = sorted(unions, Comparator.comparing(Union::name));
    }

    /**
     * {@code items} sorted and unmodifiable; most modules declare none, so that path allocates
     * nothing.
     */
    private static <T> List<T> sorted(List<T> items, Comparator<T> order) {
      if (items.isEmpty()) return List.of();
      var copy = new ArrayList<>(items);
      copy.sort(order);
      return List.copyOf(copy);
    }

    public boolean isEmpty() {
      return families.isEmpty()
          && formats.isEmpty()
          && nodes.isEmpty()
          && elements.isEmpty()
          && kinds.isEmpty()
          && unions.isEmpty();
    }
  }
}
