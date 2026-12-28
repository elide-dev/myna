// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.model;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.Seam.EnumGroup;
import dev.elide.myna.model.Seam.EnumValue;
import dev.elide.myna.model.Seam.FlagSet;
import dev.elide.myna.model.Seam.GroupKind;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.model.Seam.Scalar;
import dev.elide.myna.model.Snapshots.Column;
import dev.elide.myna.model.Snapshots.Snapshot;
import dev.elide.myna.model.Snapshots.Table;
import dev.elide.myna.model.Snapshots.Variant;
import dev.elide.myna.serialize.SeamJson;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.TreeSet;
import org.jspecify.annotations.Nullable;

/**
 * Resolved byte layout of one {@link Snapshot} in a validated module: table indices, natural member
 * offsets, fixed 8-byte-aligned row strides, variant layouts, and the deterministic 64-bit layout
 * fingerprint shared by Rust and Java readers and writers.
 */
public final class SnapshotLayout {
  public final Module module;
  public final Snapshot snapshot;

  /** Tables of this snapshot, sorted canonically by table name. */
  public final List<TableLayout> tables;

  /** Resolved layout of one variant inside a sum-table. */
  public record VariantLayout(Variant variant, int[] offsets, int end) {}

  /** Resolved layout of one plain table or sum-table. */
  public record TableLayout(
      Table table,
      int index,
      int[] commonOffsets,
      int commonEnd,
      List<VariantLayout> variants,
      int stride) {
    /** Finds a variant layout by its declared name, or null. */
    public @Nullable VariantLayout variant(String name) {
      for (VariantLayout v : variants) if (v.variant().name().equals(name)) return v;
      return null;
    }
  }

  private SnapshotLayout(Module module, Snapshot snapshot) {
    this.module = module;
    this.snapshot = snapshot;
    var matching =
        module.snapshots().tables().stream()
            .filter(t -> t.snapshot().equals(snapshot.name()))
            .toList();
    var resolved = new ArrayList<TableLayout>(matching.size());
    for (int i = 0; i < matching.size(); i++) {
      Table t = matching.get(i);
      int start = t.isSumTable() ? 4 : 0;
      int[] commonOffsets = offsets(t.common(), start);
      int commonEnd = endOffset(t.common(), commonOffsets, start);
      int maxEnd = commonEnd;
      var variants = new ArrayList<VariantLayout>(t.variants().size());
      var sortedVariants =
          t.variants().stream().sorted(Comparator.comparingInt(Variant::tag)).toList();
      for (Variant v : sortedVariants) {
        int[] vOffsets = offsets(v.columns(), commonEnd);
        int vEnd = endOffset(v.columns(), vOffsets, commonEnd);
        if (vEnd > maxEnd) maxEnd = vEnd;
        variants.add(new VariantLayout(v, vOffsets, vEnd));
      }
      int stride = (int) pad8(Math.max(8, maxEnd));
      resolved.add(new TableLayout(t, i, commonOffsets, commonEnd, List.copyOf(variants), stride));
    }
    this.tables = List.copyOf(resolved);
  }

  public static List<SnapshotLayout> of(Module module) {
    return module.snapshots().snapshots().stream().map(s -> new SnapshotLayout(module, s)).toList();
  }

  public static SnapshotLayout of(Module module, String name) {
    for (Snapshot s : module.snapshots().snapshots())
      if (s.name().equals(name)) return new SnapshotLayout(module, s);
    throw new IllegalArgumentException("unknown snapshot: " + name);
  }

  /** Whether {@code <Name>NativeSnapshot.java} (SVM {@code Pointer} view) is generated. */
  public boolean svmEnabled() {
    return snapshot.svm() != null ? snapshot.svm() : !module.formatsOnly();
  }

  public @Nullable TableLayout table(String name) {
    for (TableLayout t : tables) if (t.table().name().equals(name)) return t;
    return null;
  }

  public int tableIndex(String name) {
    return requireNonNull(table(name), () -> "unknown table: " + name).index();
  }

  /** Sorted table indices allowed as the snapshot root. */
  public List<Integer> rootTableIndices() {
    var indices = new TreeSet<Integer>();
    for (String r : snapshot.roots()) indices.add(tableIndex(r));
    return List.copyOf(indices);
  }

  public @Nullable EnumGroup enumGroup(String name) {
    return module.enumGroup(name);
  }

  public @Nullable FlagSet flagSet(String name) {
    for (FlagSet f : module.flagSets()) if (f.name().equals(name)) return f;
    return null;
  }

  /** Fixed-slot byte width of a column inside a row. */
  public static int width(Column c) {
    return switch (c.kind()) {
      case FIELD -> scalarWidth(c.requireScalar());
      case STRING, ROW -> 4;
      case BYTES, ROWS, SCALAR_LIST -> 8;
    };
  }

  /** Natural byte alignment of a column's fixed slot inside a row. */
  public static int alignment(Column c) {
    return switch (c.kind()) {
      case FIELD -> scalarWidth(c.requireScalar());
      case STRING, ROW, BYTES, ROWS, SCALAR_LIST -> 4;
    };
  }

  public static int scalarWidth(Scalar s) {
    return s == Scalar.BOOL ? 1 : s.bytes;
  }

  public static long pad8(long n) {
    return (n + 7L) & ~7L;
  }

  public static int alignUp(int offset, int align) {
    return (offset + align - 1) & -align;
  }

  public static int[] offsets(List<Column> columns, int start) {
    int[] out = new int[columns.size()];
    int at = start;
    for (int i = 0; i < columns.size(); i++) {
      Column c = columns.get(i);
      at = alignUp(at, alignment(c));
      out[i] = at;
      at += width(c);
    }
    return out;
  }

  private static int endOffset(List<Column> columns, int[] offsets, int start) {
    if (columns.isEmpty()) return start;
    int last = columns.size() - 1;
    return offsets[last] + width(columns.get(last));
  }

  /** Canonical name-independent layout JSON hashed into the 64-bit snapshot fingerprint. */
  public String layoutJson() {
    var out = new StringBuilder("{\"wire\":").append(Snapshots.WIRE_RULES);
    out.append(",\"magic\":").append(snapshot.magic());
    out.append(",\"version\":").append(snapshot.version());
    out.append(",\"header\":").append(snapshot.headerWord() != null);
    out.append(",\"roots\":[");
    var roots = rootTableIndices();
    for (int i = 0; i < roots.size(); i++) {
      if (i > 0) out.append(',');
      out.append(roots.get(i));
    }
    out.append("],\"tables\":[");
    for (int i = 0; i < tables.size(); i++) {
      if (i > 0) out.append(',');
      TableLayout t = tables.get(i);
      out.append("{\"sum\":").append(t.table().isSumTable());
      out.append(",\"stride\":").append(t.stride());
      out.append(",\"common\":").append(columnsJson(t.table().common(), t.commonOffsets()));
      out.append(",\"variants\":[");
      for (int v = 0; v < t.variants().size(); v++) {
        if (v > 0) out.append(',');
        VariantLayout vl = t.variants().get(v);
        out.append("{\"tag\":").append(vl.variant().tag());
        out.append(",\"end\":").append(vl.end());
        out.append(",\"columns\":").append(columnsJson(vl.variant().columns(), vl.offsets()));
        out.append('}');
      }
      out.append("]}");
    }
    return out.append("]}").toString();
  }

  private String columnsJson(List<Column> columns, int[] offsets) {
    var parts = new ArrayList<String>(columns.size());
    for (int i = 0; i < columns.size(); i++) {
      Column c = columns.get(i);
      var out = new StringBuilder("{\"kind\":\"").append(c.kind().text()).append('"');
      out.append(",\"offset\":").append(offsets[i]);
      if (c.scalar() != null)
        out.append(",\"scalar\":\"").append(c.requireScalar().text()).append('"');
      if (c.optional()) out.append(",\"optional\":true");
      if (c.max() != null) out.append(",\"max\":").append(c.max());
      if (c.target() != null) out.append(",\"target\":").append(tableIndex(c.requireTarget()));
      if (c.group() != null) {
        if (c.group().kind() == GroupKind.ENUM) {
          var values = new TreeSet<BigInteger>();
          for (EnumValue ev : requireNonNull(enumGroup(c.group().name())).values())
            values.add(ev.value());
          var text = new ArrayList<String>(values.size());
          for (BigInteger v : values) text.add(v.toString());
          out.append(",\"values\":[").append(String.join(",", text)).append(']');
        } else {
          out.append(",\"mask\":").append(requireNonNull(flagSet(c.group().name())).all());
        }
      }
      parts.add(out.append('}').toString());
    }
    return "[" + String.join(",", parts) + "]";
  }

  /** First 8 bytes of the SHA-256 of {@link #layoutJson}, as 16 lowercase hex digits. */
  public String fingerprint() {
    return SeamJson.fingerprintOf(layoutJson()).substring(0, 16);
  }

  /** {@link #fingerprint} as the little-endian {@code u64} carried in the snapshot header. */
  public long fingerprintWord() {
    byte[] bytes = HexFormat.of().parseHex(fingerprint());
    long value = 0;
    for (int i = 7; i >= 0; i--) value = (value << 8) | (bytes[i] & 0xffL);
    return value;
  }
}
