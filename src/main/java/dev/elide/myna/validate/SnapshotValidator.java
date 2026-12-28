// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.validate;

import static java.util.Objects.requireNonNull;

import dev.elide.myna.model.PersistedLayout;
import dev.elide.myna.model.Seam.EnumGroup;
import dev.elide.myna.model.Seam.FlagSet;
import dev.elide.myna.model.Seam.GroupKind;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.model.Seam.Scalar;
import dev.elide.myna.model.SnapshotLayout;
import dev.elide.myna.model.Snapshots.Column;
import dev.elide.myna.model.Snapshots.Declarations;
import dev.elide.myna.model.Snapshots.Snapshot;
import dev.elide.myna.model.Snapshots.Table;
import dev.elide.myna.model.Snapshots.Variant;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Validates {@code snapshot} and {@code table} declarations before code generation. */
final class SnapshotValidator {
  private SnapshotValidator() {}

  private static final String TYPE_NAME = "[A-Z][A-Za-z0-9]*";
  private static final String MEMBER_NAME = "[a-z][a-z0-9_]*";

  private static final Set<String> RESERVED_TYPES =
      Set.of(
          "Raw",
          "Tag",
          "Kind",
          "Root",
          "StrId",
          "Remap",
          "Peek",
          "ErrorKind",
          "Class",
          "SnapshotError",
          "WriteError",
          "Bytes",
          "Segment",
          "Self",
          "Option",
          "Result",
          "Vec",
          "String",
          "Box",
          "Some",
          "None",
          "Ok",
          "Err",
          "Object",
          "Integer",
          "Long",
          "Short",
          "Byte",
          "Boolean",
          "Float",
          "Double",
          "Character",
          "Math",
          "Arrays",
          "System",
          "Override",
          "Iterator",
          "Writer",
          "Snapshot",
          "NativeSnapshot",
          "Exception",
          "RuntimeException",
          "IllegalArgumentException",
          "IllegalStateException",
          "MemorySegment",
          "Arena",
          "ValueLayout",
          "VarHandle",
          "MethodHandles",
          "ByteOrder",
          "StandardCharsets",
          "Pointer",
          "WordFactory");

  private static final Set<String> RESERVED_MEMBERS =
      Set.of(
          "id",
          "index",
          "row",
          "count",
          "tag",
          "raw_tag",
          "tag_enum",
          "kind",
          "cursor",
          "snapshot",
          "next",
          "seek",
          "bytes",
          "segment",
          "pointer");

  private static final Set<String> RESERVED_HEADER_WORDS =
      Set.of(
          "validate",
          "from_raw_parts",
          "peek",
          "bytes",
          "root",
          "root_table",
          "root_row",
          "string",
          "string_count",
          "byte_length",
          "pointer",
          "string_pointer",
          "pointer_at",
          "from_pointer",
          "check_pointer",
          "from_bytes",
          "check_bytes",
          "peek_bytes",
          "from_segment",
          "check_segment",
          "peek_segment",
          "error_class",
          "error_name");

  private static final Set<String> OBJECT_METHODS =
      Set.of(
          "getClass",
          "hashCode",
          "equals",
          "toString",
          "clone",
          "finalize",
          "wait",
          "notify",
          "notifyAll");

  private static final Set<Scalar> FIELD_SCALARS =
      EnumSet.of(
          Scalar.U8,
          Scalar.I8,
          Scalar.U16,
          Scalar.I16,
          Scalar.U32,
          Scalar.I32,
          Scalar.U64,
          Scalar.I64,
          Scalar.F32,
          Scalar.F64,
          Scalar.BOOL);

  private static final Set<Scalar> LIST_SCALARS =
      EnumSet.of(
          Scalar.U8,
          Scalar.I8,
          Scalar.U16,
          Scalar.I16,
          Scalar.U32,
          Scalar.I32,
          Scalar.U64,
          Scalar.I64,
          Scalar.F32,
          Scalar.F64);

  static void validate(Module module) {
    var d = module.snapshots();
    if (d.isEmpty()) return;
    var snapNames = new HashSet<String>();
    var snapSnakes = new HashSet<String>();
    var magics = new HashMap<Long, String>();
    for (var f : module.persisted().formats()) magics.put(f.magic(), "format " + f.name());
    var javaClasses = new HashMap<String, String>();
    for (var fam : module.persisted().families()) {
      javaClasses.put(fam.name() + "Nodes", fam.name());
      javaClasses.put(fam.name() + "Writer", fam.name());
      javaClasses.put(fam.name() + "Exception", fam.name());
    }
    for (var f : module.persisted().formats()) javaClasses.put(f.name() + "Reader", f.name());
    if (!module.formatsOnly()) {
      javaClasses.put(module.nativeClass(), module.name());
      javaClasses.put(module.ffmClass(), module.name());
      javaClasses.put(module.directivesClass(), module.name());
      javaClasses.put(module.foreignFeatureClass(), module.name());
    }

    for (Snapshot s : d.snapshots())
      at(
          d,
          "snapshot",
          s.name(),
          () -> {
            typeName(s.name(), "snapshot");
            require(snapNames.add(s.name()), "duplicate snapshot: " + s.name());
            require(
                snapSnakes.add(PersistedLayout.snake(s.name())),
                "snapshot names collide in Rust: " + s.name());
            String other = magics.putIfAbsent(s.magic(), "snapshot " + s.name());
            require(other == null, other + " and snapshot " + s.name() + " share a magic");
          });

    for (Table t : d.tables())
      at(
          d,
          "table",
          t.name(),
          () ->
              require(
                  snapNames.contains(t.snapshot()),
                  "table " + t.name() + ": unknown snapshot " + t.snapshot()));

    for (SnapshotLayout layout : SnapshotLayout.of(module)) {
      validateSnapshot(d, layout, javaClasses);
    }
  }

  private static void validateSnapshot(
      Declarations d, SnapshotLayout layout, Map<String, String> javaClasses) {
    Snapshot s = layout.snapshot;
    at(
        d,
        "snapshot",
        s.name(),
        () -> {
          javaClass(javaClasses, s.name() + "Snapshot", s.name());
          javaClass(javaClasses, s.name() + "Writer", s.name());
          javaClass(javaClasses, s.name() + "Exception", s.name());
          if (layout.svmEnabled()) javaClass(javaClasses, s.name() + "NativeSnapshot", s.name());
          require(s.version() >= 1 && s.version() <= 0xFFFF_FFFFL, "version must be 1..4294967295");
          require(s.magic() >= 0 && s.magic() <= 0xFFFF_FFFFL, "magic must be 0..4294967295");
          var l = s.limits();
          require(
              l.maxBytes() >= 48 && l.maxBytes() <= Integer.MAX_VALUE - 8,
              "max_bytes must be 48..2147483639");
          require(
              l.maxRows() >= 1 && l.maxRows() <= Integer.MAX_VALUE,
              "max_rows must be 1..2147483647");
          require(
              l.maxStrings() >= 0 && l.maxStrings() <= Integer.MAX_VALUE,
              "max_strings must be 0..2147483647");
          require(!layout.tables.isEmpty(), "snapshot declares no tables");
        });

    var tableNames = new HashSet<String>();
    var tableSnakes = new HashSet<String>();
    for (var tl : layout.tables) {
      Table t = tl.table();
      at(
          d,
          "table",
          t.name(),
          () -> {
            typeName(t.name(), "table");
            require(!t.name().equals(s.name()), "table name collides with snapshot " + s.name());
            require(tableNames.add(t.name()), "duplicate table in snapshot: " + t.name());
            require(
                tableSnakes.add(PersistedLayout.snake(t.name())),
                "table names collide in Rust: " + t.name());
            if (!t.isSumTable()) {
              require(!t.common().isEmpty(), "plain table requires at least one column");
            }
            var commonMembers = new HashSet<String>();
            var commonJava = new HashSet<String>();
            for (Column c : t.common()) {
              at(
                  d,
                  "table " + t.name() + " column",
                  c.name(),
                  () -> {
                    validateColumn(layout, "table " + t.name(), c, commonMembers);
                    for (String g : generatedNames(c)) {
                      String j = PersistedLayout.javaMemberName(g);
                      require(commonJava.add(j), "column " + c.name() + " collides in Java: " + j);
                    }
                  });
            }
            var vNames = new HashSet<String>();
            var vSnakes = new HashSet<String>();
            var vTags = new HashMap<Integer, String>();
            for (Variant v : t.variants()) {
              at(
                  d,
                  "table " + t.name() + " variant",
                  v.name(),
                  () -> {
                    typeName(v.name(), "variant");
                    require(vNames.add(v.name()), "duplicate variant: " + v.name());
                    require(
                        vSnakes.add(PersistedLayout.snake(v.name())),
                        "variant names collide in Rust: " + v.name());
                    require(v.tag() >= 0 && v.tag() <= 0xFFFF, "tag must be 0..65535");
                    String dup = vTags.putIfAbsent(v.tag(), v.name());
                    require(
                        dup == null,
                        "variants " + dup + " and " + v.name() + " share tag " + v.tag());
                    var vMembers = new HashSet<>(commonMembers);
                    var vJava = new HashSet<>(commonJava);
                    for (Column c : v.columns()) {
                      at(
                          d,
                          "table " + t.name() + " variant " + v.name() + " column",
                          c.name(),
                          () -> {
                            validateColumn(
                                layout, "table " + t.name() + " variant " + v.name(), c, vMembers);
                            for (String g : generatedNames(c)) {
                              String j = PersistedLayout.javaMemberName(g);
                              require(
                                  vJava.add(j), "column " + c.name() + " collides in Java: " + j);
                            }
                          });
                    }
                  });
            }
          });
    }

    at(
        d,
        "snapshot",
        s.name(),
        () -> {
          if (s.headerWord() != null) {
            String hw = s.headerWord();
            var reservedRust = new HashSet<>(RESERVED_HEADER_WORDS);
            var reservedJava = new HashSet<String>();
            for (String r : RESERVED_HEADER_WORDS) {
              reservedJava.add(PersistedLayout.javaMemberName(r));
            }
            for (var tl : layout.tables) {
              String tPrefix = PersistedLayout.javaWriterMethod(tl.table().name());
              String tSnake = PersistedLayout.snake(tl.table().name());
              reservedJava.add(tPrefix + "Count");
              reservedJava.add(tPrefix + "Cursor");
              reservedRust.add(tSnake + "_count");
              reservedRust.add(PersistedLayout.rustEscape(tSnake));
              reservedRust.add(PersistedLayout.rustEscape(tSnake + "s"));
            }
            require(
                hw.matches(MEMBER_NAME)
                    && !reservedRust.contains(hw)
                    && !reservedJava.contains(PersistedLayout.javaMemberName(hw)),
                "invalid or reserved header word name: " + hw);
            lowerName("header word", hw);
          }
          var seenRoots = new HashSet<String>();
          for (String r : s.roots()) {
            require(
                layout.table(r) != null, "root " + r + " is not a table of snapshot " + s.name());
            require(seenRoots.add(r), "root " + r + " is listed twice");
          }
          String computed = layout.fingerprint();
          if (s.pinned() != null) {
            require(s.pinned().matches("[0-9a-f]{16}"), "pinned= is 16 lowercase hex digits");
            require(
                s.pinned().equals(computed),
                "layout fingerprint is "
                    + computed
                    + " but pinned="
                    + s.pinned()
                    + "; the byte layout changed, so bump version= and update pinned=");
          } else {
            require(
                s.draft(),
                "layout fingerprint is "
                    + computed
                    + "; add pinned="
                    + computed
                    + " (or draft=true while the layout is still changing)");
          }
        });
  }

  private static void validateColumn(
      SnapshotLayout layout, String where, Column c, Set<String> seen) {
    String name = c.name();
    require(
        name.matches(MEMBER_NAME),
        where + ": a column name is lowercase letters, digits and underscores: " + name);
    require(!RESERVED_MEMBERS.contains(name), where + ": column name is reserved: " + name);
    lowerName(where + ": column", name);
    for (String g : generatedNames(c)) {
      require(seen.add(g), where + ": column " + name + " collides with " + g);
    }
    String at = where + " column " + name;
    switch (c.kind()) {
      case FIELD -> {
        Scalar sc = c.requireScalar();
        require(FIELD_SCALARS.contains(sc), at + ": unsupported field type " + sc.text());
        if (c.group() != null) {
          require(
              sc != Scalar.BOOL && sc != Scalar.F32 && sc != Scalar.F64,
              at + ": enum= and flags= need an integer field");
          if (c.group().kind() == GroupKind.ENUM) {
            EnumGroup e = layout.enumGroup(c.group().name());
            require(e != null, at + ": unknown enum " + c.group().name());
            require(
                requireNonNull(e).type() == sc,
                at + ": enum " + e.name() + " is carried as " + e.type().text());
          } else {
            FlagSet fs = layout.flagSet(c.group().name());
            require(fs != null, at + ": unknown flags " + c.group().name());
            require(
                requireNonNull(fs).type() == sc,
                at + ": flags " + fs.name() + " are carried as " + fs.type().text());
          }
        }
      }
      case ROW, ROWS ->
          require(
              layout.table(c.requireTarget()) != null,
              at
                  + ": table= names no table of snapshot "
                  + layout.snapshot.name()
                  + ": "
                  + c.requireTarget());
      case SCALAR_LIST ->
          require(
              LIST_SCALARS.contains(c.requireScalar()),
              at + ": list type must be a fixed-width scalar");
      default -> {}
    }
    if (c.max() != null) {
      require(c.max() >= 1 && c.max() <= Integer.MAX_VALUE, at + ": max must be 1..2147483647");
    }
  }

  private static List<String> generatedNames(Column c) {
    String n = c.name();
    return switch (c.kind()) {
      case FIELD -> List.of(n);
      case BYTES -> List.of(n, n + "_offset", n + "_length");
      case STRING -> List.of(n, n + "_id", n + "_segment", n + "_pointer");
      case ROW -> List.of(n, n + "_id");
      case ROWS -> List.of(n, n + "_count", n + "_at");
      case SCALAR_LIST -> List.of(n, n + "_count", n + "_at", n + "_segment");
    };
  }

  private static void typeName(String name, String what) {
    require(
        name.matches(TYPE_NAME)
            && !RESERVED_TYPES.contains(name)
            && !name.endsWith("Id")
            && !name.endsWith("Tag")
            && !name.endsWith("Cursor")
            && !name.endsWith("Kind"),
        "invalid or reserved " + what + " name: " + name);
  }

  private static void lowerName(String where, String name) {
    require(
        !PersistedLayout.RUST_KEYWORDS.contains(name), where + " " + name + " is a Rust keyword");
    String java = PersistedLayout.javaMemberName(name);
    require(
        !PersistedLayout.JAVA_KEYWORDS.contains(java),
        where + " " + name + " is the Java keyword " + java);
    require(
        !OBJECT_METHODS.contains(java),
        where + " " + name + " would override java.lang.Object." + java + "()");
  }

  private static void javaClass(Map<String, String> classes, String name, String owner) {
    String other = classes.putIfAbsent(name, owner);
    require(other == null, "generated Java class " + name + " is claimed twice");
  }

  private static void at(Declarations d, String what, String name, Runnable check) {
    try {
      check.run();
    } catch (IllegalArgumentException e) {
      String message = Objects.toString(e.getMessage(), what);
      if (message.startsWith("line ")) throw e;
      if (!message.contains(name)) message = what + " " + name + ": " + message;
      int line = d.line(what + " " + name);
      throw new IllegalArgumentException(line > 0 ? "line " + line + ": " + message : message, e);
    }
  }

  private static void require(boolean test, String message) {
    if (!test) throw new IllegalArgumentException(message);
  }
}
