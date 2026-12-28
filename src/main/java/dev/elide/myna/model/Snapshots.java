// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.model;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam.GroupRef;
import dev.elide.myna.model.Seam.Scalar;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Arena snapshots and discriminated sum-tables: 8-byte-aligned columnar/row-arena byte layouts with
 * O(1) indexed row access, exhaustive variant tags, zero-copy borrowed views and worker-parallel
 * shard merging. See {@code docs/snapshots.md}.
 */
public final class Snapshots {
  private Snapshots() {}

  /** Bumped only when Myna changes how a snapshot descriptor maps to bytes; part of every hash. */
  public static final int WIRE_RULES = 1;

  /** Fixed snapshot frame header size in bytes. */
  public static final int HEADER_BYTES = 48;

  /** Encoded sentinel for an absent optional string or row reference. */
  public static final long NO_REF = 0xFFFF_FFFFL;

  /** Required snapshot resource limits. */
  public record Limits(long maxBytes, long maxRows, long maxStrings) {}

  /** One declared arena snapshot format. */
  public record Snapshot(
      String name,
      long version,
      long magic,
      @Nullable String pinned,
      boolean draft,
      @Nullable Boolean svm,
      Limits limits,
      @Nullable String headerWord,
      List<String> roots) {
    public Snapshot {
      roots = List.copyOf(roots);
    }
  }

  /** Kinds of columns carried in a plain record table or discriminated sum-table. */
  public enum ColumnKind {
    /** Fixed-width scalar column. */
    FIELD("field"),
    /** Variable-length byte slice in the blob pool. */
    BYTES("bytes"),
    /** Deduplicated UTF-8 string reference in the string table. */
    STRING("string"),
    /** Single row index into a target table of the same snapshot. */
    ROW("row"),
    /** Slice of row indices in the row-reference pool. */
    ROWS("rows"),
    /** Naturally aligned slice of scalars in the blob pool. */
    SCALAR_LIST("list");

    private final String text;

    ColumnKind(String text) {
      this.text = text;
    }

    public String text() {
      return text;
    }
  }

  /** One column of a table's common header or of a discriminated variant. */
  public record Column(
      String name,
      ColumnKind kind,
      @Nullable Scalar scalar,
      @Nullable GroupRef group,
      @Nullable String target,
      boolean optional,
      @Nullable Long max) {
    /**
     * Returns the scalar of a {@link ColumnKind#FIELD} or {@link ColumnKind#SCALAR_LIST} column.
     */
    public Scalar requireScalar() {
      return requireNonNull(scalar, "expected a scalar column");
    }

    /** Returns the target table name of a {@link ColumnKind#ROW} or {@link ColumnKind#ROWS}. */
    public String requireTarget() {
      return requireNonNull(target, "expected a table-reference column");
    }
  }

  /** One discriminated variant of a sum-table. */
  public record Variant(String name, int tag, List<Column> columns) {
    public Variant {
      columns = List.copyOf(columns);
    }
  }

  /**
   * A table of fixed-stride rows within a snapshot: a plain record table when {@code variants} is
   * empty, or a discriminated sum-table with shared {@code common} columns and tagged {@code
   * variants}.
   */
  public record Table(String name, String snapshot, List<Column> common, List<Variant> variants) {
    public Table {
      common = List.copyOf(common);
      variants = List.copyOf(variants);
    }

    /** True when this table declares discriminated variants. */
    public boolean isSumTable() {
      return !variants.isEmpty();
    }
  }

  /** All snapshot declarations of a module, sorted canonically by name. */
  public record Declarations(
      List<Snapshot> snapshots, List<Table> tables, Map<String, Integer> lines) {
    public static final Declarations EMPTY = new Declarations(List.of(), List.of());

    /** Declarations without source line numbers. */
    public Declarations(List<Snapshot> snapshots, List<Table> tables) {
      this(snapshots, tables, Map.of());
    }

    public Declarations {
      lines = lines.isEmpty() ? Map.of() : Map.copyOf(lines);
      snapshots = sorted(snapshots, Comparator.comparing(Snapshot::name));
      tables = sorted(tables, Comparator.comparing(Table::name));
    }

    private static <T> List<T> sorted(List<T> items, Comparator<T> order) {
      if (items.isEmpty()) return List.of();
      var copy = new ArrayList<>(items);
      copy.sort(order);
      return List.copyOf(copy);
    }

    /** Returns the 1-based source line of {@code key}, or 0 when unrecorded. */
    public int line(String key) {
      return lines.getOrDefault(key, 0);
    }

    public boolean isEmpty() {
      return snapshots.isEmpty() && tables.isEmpty();
    }

    @Override
    public boolean equals(@Nullable Object o) {
      return o instanceof Declarations d
          && snapshots.equals(d.snapshots)
          && tables.equals(d.tables);
    }

    @Override
    public int hashCode() {
      return Objects.hash(snapshots, tables);
    }
  }
}
