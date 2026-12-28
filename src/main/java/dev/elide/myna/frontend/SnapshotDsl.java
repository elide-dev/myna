// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.frontend;

import static dev.elide.myna.frontend.Dsl.bool;
import static dev.elide.myna.frontend.Dsl.empty;
import static dev.elide.myna.frontend.Dsl.group;
import static dev.elide.myna.frontend.Dsl.options;
import static dev.elide.myna.frontend.Dsl.require;
import static dev.elide.myna.frontend.Dsl.take;
import static dev.elide.myna.frontend.Dsl.takeRequired;

import dev.elide.myna.model.Seam.Scalar;
import dev.elide.myna.model.Snapshots;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Snapshot and discriminated sum-table directives of {@link Dsl}, allocated lazily on the first
 * {@code snapshot} or {@code table} block so modules without snapshots run unchanged.
 */
final class SnapshotDsl {
  /** Directives valid inside a {@code snapshot} or {@code table} block. */
  static final Set<String> DIRECTIVES =
      Set.of("limit", "header", "root", "variant", "field", "string", "row", "rows", "list");

  private static final List<String> LIMITS = List.of("max_bytes", "max_rows", "max_strings");

  private final List<Snapshots.Snapshot> snapshots = new ArrayList<>();
  private final List<Snapshots.Table> tables = new ArrayList<>();
  private final Map<String, Integer> lines = new HashMap<>();

  private Map<String, Long> limits = new LinkedHashMap<>();
  private List<String> roots = new ArrayList<>();
  private @Nullable String headerWord;

  private List<Snapshots.Column> common = new ArrayList<>();
  private List<Snapshots.Variant> variants = new ArrayList<>();
  private @Nullable String currentVariant;
  private int currentVariantTag;
  private List<Snapshots.Column> variantColumns = new ArrayList<>();

  void open(String[] header, int line) {
    lines.putIfAbsent(header[0] + " " + header[1], line);
    if (header[0].equals("snapshot")) {
      limits = new LinkedHashMap<>();
      roots = new ArrayList<>();
      headerWord = null;
    } else {
      common = new ArrayList<>();
      variants = new ArrayList<>();
      currentVariant = null;
      variantColumns = new ArrayList<>();
    }
  }

  void line(String[] words, String[] header, int line) {
    switch (words[0]) {
      case "limit" -> {
        require(header[0].equals("snapshot"), "limit requires a snapshot block");
        require(words.length == 2, "expected: limit KEY=VALUE");
        var opts = options(words, 1);
        var entry = opts.entrySet().iterator().next();
        require(
            limits.putIfAbsent(entry.getKey(), PersistedDsl.unsigned(entry.getValue())) == null,
            "duplicate limit: " + entry.getKey());
      }
      case "header" -> {
        require(header[0].equals("snapshot"), "header requires a snapshot block");
        require(words.length == 2, "expected: header NAME");
        require(headerWord == null, "a snapshot declares at most one header word");
        headerWord = words[1];
      }
      case "root" -> {
        require(header[0].equals("snapshot"), "root requires a snapshot block");
        require(words.length == 2, "expected: root TABLE[,TABLE...]");
        require(roots.isEmpty(), "a snapshot declares its roots once");
        roots.addAll(PersistedDsl.names(words[1]));
      }
      case "variant" -> {
        require(header[0].equals("table"), "variant requires a table block");
        require(words.length >= 2, "expected: variant NAME tag=INTEGER");
        flushVariant();
        var opts = options(words, 2);
        currentVariant = words[1];
        currentVariantTag = PersistedDsl.tag(takeRequired(opts, "tag"));
        variantColumns = new ArrayList<>();
        empty(opts);
        lines.putIfAbsent("table " + header[1] + " variant " + currentVariant, line);
      }
      default -> {
        require(header[0].equals("table"), words[0] + " requires a table block");
        require(words.length >= 2, "expected: " + words[0] + " NAME");
        Snapshots.Column col = column(words);
        if (currentVariant == null) {
          lines.putIfAbsent("table " + header[1] + " column " + col.name(), line);
          common.add(col);
        } else {
          lines.putIfAbsent(
              "table " + header[1] + " variant " + currentVariant + " column " + col.name(), line);
          variantColumns.add(col);
        }
      }
    }
  }

  void end(String[] header, Map<String, String> options) {
    if (header[0].equals("snapshot")) {
      long version = PersistedDsl.unsigned(takeRequired(options, "version"));
      long magic = PersistedDsl.unsigned(takeRequired(options, "magic"));
      String pinned = options.remove("pinned");
      boolean draft = bool(take(options, "draft", "false"));
      String svmText = options.remove("svm");
      Boolean svm = svmText == null ? null : bool(svmText);
      empty(options);
      for (String key : limits.keySet()) require(LIMITS.contains(key), "unknown limit: " + key);
      for (String key : LIMITS) require(limits.containsKey(key), "missing limit " + key);
      require(!roots.isEmpty(), "snapshot " + header[1] + " requires a root line");
      snapshots.add(
          new Snapshots.Snapshot(
              header[1],
              version,
              magic,
              pinned,
              draft,
              svm,
              new Snapshots.Limits(
                  Objects.requireNonNull(limits.get("max_bytes")),
                  Objects.requireNonNull(limits.get("max_rows")),
                  Objects.requireNonNull(limits.get("max_strings"))),
              headerWord,
              roots));
    } else {
      flushVariant();
      String snap = takeRequired(options, "snapshot");
      empty(options);
      tables.add(new Snapshots.Table(header[1], snap, common, variants));
    }
  }

  private void flushVariant() {
    if (currentVariant != null) {
      variants.add(new Snapshots.Variant(currentVariant, currentVariantTag, variantColumns));
      currentVariant = null;
      variantColumns = new ArrayList<>();
    }
  }

  static Snapshots.Column column(String[] words) {
    var opts = options(words, 2);
    String name = words[1];
    Snapshots.Column result =
        switch (words[0]) {
          case "field" -> {
            String type = takeRequired(opts, "type");
            require(!opts.containsKey("offset"), "offset= is assigned by Myna in a table");
            yield type.equals("bytes")
                ? new Snapshots.Column(
                    name,
                    Snapshots.ColumnKind.BYTES,
                    null,
                    null,
                    null,
                    false,
                    PersistedDsl.max(opts))
                : new Snapshots.Column(
                    name,
                    Snapshots.ColumnKind.FIELD,
                    PersistedDsl.scalar(type),
                    group(opts),
                    null,
                    false,
                    null);
          }
          case "string" -> {
            boolean optional = bool(take(opts, "optional", "false"));
            yield new Snapshots.Column(
                name, Snapshots.ColumnKind.STRING, null, null, null, optional, null);
          }
          case "row" -> {
            String target = takeRequired(opts, "table");
            boolean optional = bool(take(opts, "optional", "false"));
            yield new Snapshots.Column(
                name, Snapshots.ColumnKind.ROW, null, null, target, optional, null);
          }
          case "rows" -> {
            String target = takeRequired(opts, "table");
            yield new Snapshots.Column(
                name, Snapshots.ColumnKind.ROWS, null, null, target, false, PersistedDsl.max(opts));
          }
          default -> {
            Scalar scalar = PersistedDsl.scalar(takeRequired(opts, "type"));
            yield new Snapshots.Column(
                name,
                Snapshots.ColumnKind.SCALAR_LIST,
                scalar,
                null,
                null,
                false,
                PersistedDsl.max(opts));
          }
        };
    empty(opts);
    return result;
  }

  Snapshots.Declarations declarations() {
    return new Snapshots.Declarations(snapshots, tables, lines);
  }
}
