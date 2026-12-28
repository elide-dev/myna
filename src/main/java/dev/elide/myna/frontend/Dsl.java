// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.frontend;

import dev.elide.myna.model.Persisted;
import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.*;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.model.Snapshots;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.jspecify.annotations.Nullable;

/** Strict line-oriented frontend. Unknown options are errors, including misspelled contracts. */
public final class Dsl {
  private Dsl() {}

  /** Directives an included seam may hold: its module line and constant declarations. */
  private static final Set<String> INCLUDED_DIRECTIVES =
      Set.of("module", "const", "enum", "flags", "value", "bit", "range", "end");

  /**
   * Parses a seam held in memory. It has no file to resolve an {@code include} against, so one is
   * an error: parse such a seam with {@link #parse(Path)}.
   */
  public static Module parse(String source) {
    return parse(source, null, false);
  }

  /** Parses the seam in {@code file}, resolving each {@code include} against its directory. */
  public static Module parse(Path file) throws IOException {
    // Read as given: lexical normalization would drop "link/.." without following the link.
    return parse(file, Files.readString(file));
  }

  /** Parse an already read input with the same include base as parse(Path). */
  public static Module parse(Path file, String source) {
    return parse(source, file.toAbsolutePath().getParent(), false);
  }

  /**
   * {@code base} is the directory includes resolve against (null: includes are refused); an {@code
   * included} seam may hold only its module line and constant declarations.
   */
  private static Module parse(String source, @Nullable Path base, boolean included) {
    String name = null, target = null, javaPackage = null, javaClass = null;
    int abi = 1;
    boolean abiDeclared = false;
    RustBinding rustBinding = RustBinding.NONE;
    NativeConfig nativeConfig = null;
    TruffleConfig truffleConfig = null;
    var opaque = new ArrayList<String>();
    var structs = new ArrayList<Struct>();
    var functions = new ArrayList<Function>();
    var callbacks = new ArrayList<Signature>();
    var resources = new ArrayList<Resource>();
    var borrows = new ArrayList<BufferBorrow>();
    var constants = new ArrayList<Constant>();
    var enums = new ArrayList<EnumGroup>();
    var flagSets = new ArrayList<FlagSet>();
    var enumValues = new ArrayList<EnumValue>();
    var flagBits = new ArrayList<FlagBit>();
    var flagRanges = new ArrayList<FlagRange>();
    String[] header = null;
    Map<String, String> options = null;
    var parameters = new ArrayList<Parameter>();
    int fixedCount = 0;
    var fields = new ArrayList<Field>();
    PersistedDsl persisted = null; // created by the first persisted-format directive
    SnapshotDsl snapshots = null; // created by the first snapshot or table block
    var lines = source.split("\\R", -1);
    String previous = null; // the directive of the previous non-blank line
    var includes = new HashSet<Path>(); // the real paths of the files already included

    for (int i = 0; i < lines.length; i++) {
      String line = lines[i].split("#", 2)[0].strip();
      if (line.isEmpty()) continue;
      try {
        String[] words = line.split("\\s+");
        String directive = previous;
        previous = words[0];
        if (included && !INCLUDED_DIRECTIVES.contains(words[0]))
          throw new IllegalArgumentException(
              words[0].equals("include")
                  ? "includes do not nest"
                  : "an included seam holds only const, enum and flags");
        switch (words[0]) {
          case "include" -> {
            if (name == null) throw new IllegalArgumentException("missing module");
            require(header == null && words.length == 2, "expected include PATH outside a block");
            if (base == null)
              throw new IllegalArgumentException(
                  "include needs a file: parse the seam from its path");
            include(words[1], base, includes, constants, enums, flagSets);
          }
          case "module" -> {
            if (name != null
                || header != null
                || !functions.isEmpty()
                || !callbacks.isEmpty()
                || !structs.isEmpty()
                || !opaque.isEmpty())
              throw new IllegalArgumentException("module must be declared once, first");
            require(words.length >= 2, "expected module name");
            name = words[1];
            var opts = options(words, 2);
            target = opts.remove("target");
            abiDeclared = opts.containsKey("abi");
            abi = Integer.parseInt(take(opts, "abi", "1"));
            javaPackage = opts.remove("java_package");
            javaClass = opts.remove("java_class");
            String context = opts.remove("c_context");
            String library = opts.remove("c_library");
            String requireStatic = opts.remove("c_library_static");
            require(
                requireStatic == null || library != null, "c_library_static requires c_library");
            var stackValues =
                option(
                    NativeStackValues.class,
                    "native_stack_values",
                    take(opts, "native_stack_values", "checked"));
            if (context != null || library != null || stackValues != NativeStackValues.CHECKED)
              nativeConfig =
                  new NativeConfig(
                      context, library, requireStatic != null && bool(requireStatic), stackValues);
            String implementation = opts.remove("rust_implementation");
            require(
                implementation == null
                    || implementation.equals("trait")
                    || implementation.equals("const"),
                "rust_implementation is trait or const: " + implementation);
            if (implementation != null)
              rustBinding = implementation.equals("const") ? RustBinding.CONST : RustBinding.TRAIT;
            String cells = opts.remove("truffle_cells");
            String backend = take(opts, "truffle_backend", "native");
            String coercion = take(opts, "truffle_coercion", "strict");
            String transitions = take(opts, "truffle_transitions", "direct");
            boolean enabled = cells != null && bool(cells);
            require(
                enabled
                    || (backend.equals("native")
                        && coercion.equals("strict")
                        && transitions.equals("direct")),
                "truffle_backend, truffle_coercion and truffle_transitions require"
                    + " truffle_cells=true");
            if (enabled)
              truffleConfig =
                  new TruffleConfig(
                      option(TruffleBackend.class, "truffle_backend", backend),
                      option(TruffleCoercion.class, "truffle_coercion", coercion),
                      option(TruffleTransitions.class, "truffle_transitions", transitions));
            empty(opts);
          }
          case "resource" -> {
            require(
                name != null && header == null && words.length >= 2,
                "resource requires a top-level name");
            var opts = options(words, 2);
            require(
                takeRequired(opts, "representation").equals("native"),
                "only representation=native is supported");
            String threading = takeRequired(opts, "threading");
            require(
                threading.equals("confined") || threading.equals("shared"),
                "threading must be confined or shared");
            var creates = new ArrayList<String>();
            var createHandles = new TreeMap<String, String>();
            for (String entry : takeRequired(opts, "create").split(",", -1)) {
              String[] parts = entry.split(":", 2);
              creates.add(parts[0]);
              if (parts.length == 2) createHandles.put(parts[0], parts[1]);
            }
            String destroy = takeRequired(opts, "destroy");
            String handle = opts.remove("handle");
            var success = new ArrayList<Long>();
            String statuses = opts.remove("success");
            if (statuses != null)
              for (String status : statuses.split(",", -1)) {
                try {
                  success.add(Long.parseLong(status));
                } catch (NumberFormatException e) {
                  throw new IllegalArgumentException(
                      "success lists integer results: " + statuses, e);
                }
              }
            resources.add(
                new Resource(
                    words[1],
                    // Several constructors are a comma-separated list, each an import's name.
                    creates,
                    destroy,
                    threading.equals("shared"),
                    handle,
                    success,
                    opts.remove("reuse"),
                    createHandles));
            empty(opts);
          }
          case "borrow" -> {
            require(
                name != null && header == null && words.length >= 3,
                "borrow requires FUNCTION PARAMETER");
            var opts = options(words, 3);
            // lifetime=call ends with the call; lifetime=resource:NAME lasts until the resource
            // the function creates is destroyed.
            String lifetime = takeRequired(opts, "lifetime");
            String holder = null;
            if (lifetime.startsWith("resource:")) holder = lifetime.substring("resource:".length());
            require(
                lifetime.equals("call") || (holder != null && !holder.isEmpty()),
                "lifetime is call or resource:RESOURCE: " + lifetime);
            // A batch names an array of lengths and a count; a single buffer names its length.
            if (opts.containsKey("lengths") || opts.containsKey("count")) {
              String elements = opts.remove("elements_nullable");
              require(
                  elements == null || elements.equals("true") || elements.equals("false"),
                  "elements_nullable is true or false: " + elements);
              require(
                  holder == null, "a batch borrow has lifetime=call: " + words[1] + " " + words[2]);
              borrows.add(
                  BufferBorrow.batch(
                      words[1],
                      words[2],
                      takeRequired(opts, "lengths"),
                      takeRequired(opts, "count"),
                      "true".equals(elements)));
            } else
              borrows.add(
                  new BufferBorrow(words[1], words[2], takeRequired(opts, "length"), holder));
            empty(opts);
          }
          case "opaque" -> {
            require(
                name != null && header == null && words.length == 2,
                "expected opaque NAME outside a block");
            opaque.add(words[1]);
          }
          case "const" -> {
            require(
                name != null && header == null && words.length >= 2,
                "expected const NAME type=INT value=INTEGER outside a block");
            var opts = options(words, 2);
            var type = integerScalar(takeRequired(opts, "type"));
            constants.add(new Constant(words[1], type, integer(takeRequired(opts, "value"))));
            empty(opts);
          }
          case "struct", "import", "export", "callback", "enum", "flags" -> {
            require(
                name != null && header == null && words.length >= 2,
                "expected a named top-level block");
            header = words;
            options = options(words, 2);
            parameters.clear();
            fixedCount = 0;
            fields.clear();
            enumValues.clear();
            flagBits.clear();
            flagRanges.clear();
          }
          case "format", "node", "element" -> {
            require(
                name != null && header == null && words.length >= 2,
                "expected a named top-level block");
            header = words;
            options = options(words, 2);
            if (persisted == null) persisted = new PersistedDsl();
            persisted.open(words, i + 1);
          }
          case "snapshot", "table" -> {
            require(
                name != null && header == null && words.length >= 2,
                "expected a named top-level block");
            header = words;
            options = options(words, 2);
            if (snapshots == null) snapshots = new SnapshotDsl();
            snapshots.open(words, i + 1);
          }
          case "value" -> {
            require(header != null && header[0].equals("enum"), "value requires an enum block");
            require(words.length == 4 && words[2].equals("="), "expected: value NAME = INTEGER");
            enumValues.add(new EnumValue(words[1], integer(words[3])));
          }
          case "bit" -> {
            require(header != null && header[0].equals("flags"), "bit requires a flags block");
            require(words.length == 4 && words[2].equals("="), "expected: bit NAME = INDEX");
            require(words[3].matches("[0-9]{1,9}"), "invalid bit index: " + words[3]);
            flagBits.add(new FlagBit(words[1], Integer.parseInt(words[3])));
          }
          case "range" -> {
            require(header != null && header[0].equals("flags"), "range requires a flags block");
            require(
                words.length >= 4 && words[2].equals("="),
                "expected: range NAME = LOW..HIGH [enum=ENUM]");
            require(
                words[3].matches("[0-9]{1,9}\\.\\.[0-9]{1,9}"), "invalid bit range: " + words[3]);
            String[] bounds = words[3].split("\\.\\.", 2);
            var opts = options(words, 4);
            String enumName = opts.remove("enum");
            empty(opts);
            flagRanges.add(
                new FlagRange(
                    words[1], Integer.parseInt(bounds[0]), Integer.parseInt(bounds[1]), enumName));
          }
          case "varargs" -> {
            require(
                header != null && header[0].equals("import"), "varargs requires an import block");
            require(fixedCount == 0, "declare the variadic boundary only once");
            require(
                words.length == 2 && words[1].matches("fixed=[1-9][0-9]{0,8}"),
                "expected varargs fixed=N with a positive parameter count");
            fixedCount = Integer.parseInt(words[1].substring("fixed=".length()));
          }
          case "param" -> {
            require(
                header != null
                    && (header[0].equals("import")
                        || header[0].equals("export")
                        || header[0].equals("callback"))
                    && words.length >= 3,
                "param requires a function block and a type");
            var opts = options(words, 2);
            var type = Seam.type(takeRequired(opts, "type"));
            boolean nullable = bool(take(opts, "nullable", "true"));
            var ownership =
                Ownership.valueOf(take(opts, "ownership", "unspecified").toUpperCase(Locale.ROOT));
            var access =
                Access.valueOf(take(opts, "access", "unspecified").toUpperCase(Locale.ROOT));
            var group = group(opts);
            parameters.add(
                new Parameter(words[1], type, nullable, ownership, access, facts(opts), group));
          }
          case "field" -> {
            if (persisted != null
                && header != null
                && (header[0].equals("node") || header[0].equals("element"))
                && words.length >= 3) {
              persisted.line(words, header, i + 1);
              continue;
            }
            if (header != null && header[0].equals("table") && words.length >= 3) {
              java.util.Objects.requireNonNull(snapshots).line(words, header, i + 1);
              continue;
            }
            require(
                header != null && header[0].equals("struct") && words.length >= 3,
                "field requires a struct block");
            var opts = options(words, 2);
            var type = Seam.type(takeRequired(opts, "type"));
            long offset = Long.parseLong(takeRequired(opts, "offset"));
            fields.add(new Field(words[1], type, offset, group(opts), opts.remove("count")));
            empty(opts);
          }
          case "when" -> {
            require(
                header != null
                    && header[0].equals("struct")
                    && ("field".equals(directive) || "when".equals(directive)),
                "when must directly follow a field or another when");
            String[] tag = words.length >= 2 ? words[1].split("=", 2) : new String[0];
            require(
                tag.length == 2 && !tag[0].isEmpty() && !tag[1].isEmpty(),
                "expected: when FIELD=VALUE enum=ENUM|flags=FLAGS");
            var opts = options(words, 2);
            var group = group(opts);
            if (group == null) throw new IllegalArgumentException("when requires enum= or flags=");
            empty(opts);
            fields.add(fields.removeLast().withCase(new FieldCase(tag[0], tag[1], group)));
          }
          case "end" -> {
            if (header == null || options == null || words.length != 1)
              throw new IllegalArgumentException("unexpected end");
            if (header[0].equals("callback")) {
              callbacks.add(
                  new Signature(
                      header[1],
                      Seam.type(takeRequired(options, "return")),
                      parameters,
                      options.remove("java_type"),
                      options.remove("ffm_java"),
                      options.remove("ffm_sentinel"),
                      group(options),
                      bool(take(options, "truffle_upcall", "false"))));
              empty(options);
            } else if (header[0].equals("enum")) {
              enums.add(
                  new EnumGroup(
                      header[1], integerScalar(takeRequired(options, "type")), enumValues));
              empty(options);
            } else if (header[0].equals("flags")) {
              var type = integerScalar(takeRequired(options, "type"));
              boolean bitfields = bool(take(options, "c_bitfields", "false"));
              flagSets.add(new FlagSet(header[1], type, flagBits, bitfields, flagRanges));
              empty(options);
            } else if (header[0].equals("format")
                || header[0].equals("node")
                || header[0].equals("element")) {
              java.util.Objects.requireNonNull(persisted).end(header, options);
            } else if (header[0].equals("snapshot") || header[0].equals("table")) {
              java.util.Objects.requireNonNull(snapshots).end(header, options);
            } else if (header[0].equals("struct")) {
              structs.add(
                  new Struct(
                      header[1],
                      Long.parseLong(takeRequired(options, "size")),
                      Integer.parseInt(takeRequired(options, "align")),
                      fields));
              empty(options);
            } else {
              if (fixedCount != 0) {
                require(
                    !options.containsKey("variadic_after"),
                    "declare the variadic boundary only once");
                require(fixedCount < parameters.size(), "varargs requires a trailing argument");
                options.put("variadic_after", parameters.get(fixedCount - 1).name());
              }
              String symbol = take(options, "symbol", header[1]);
              var returns = Seam.type(takeRequired(options, "return"));
              var error =
                  ErrorConvention.valueOf(takeRequired(options, "error").toUpperCase(Locale.ROOT));
              String sentinel = options.remove("sentinel");
              if (sentinel != null && sentinel.matches("-?[0-9]+"))
                sentinel = new java.math.BigInteger(sentinel).toString();
              String javaTarget = options.remove("java");
              String include = options.remove("include");
              String callback = options.remove("callback");
              String isolate = take(options, "isolate", "none");
              require(
                  isolate.equals("none") || isolate.equals("thread") || isolate.equals("attach"),
                  "isolate must be none, thread or attach");
              String cc = take(options, "cc", "c");
              require(cc.equals("c"), "only cc=c is supported");
              var returnsGroup = group(options);
              String variadicAfter = options.remove("variadic_after");
              String capture = options.remove("capture");
              functions.add(
                  new Function(
                      header[1],
                      symbol,
                      Direction.valueOf(header[0].toUpperCase(Locale.ROOT)),
                      returns,
                      parameters,
                      error,
                      sentinel,
                      javaTarget,
                      include,
                      callback,
                      Isolation.valueOf(isolate.toUpperCase(Locale.ROOT)),
                      facts(options),
                      returnsGroup,
                      variadicAfter,
                      capture));
            }
            header = null;
            options = null;
          }
          default -> {
            if (header != null && (header[0].equals("snapshot") || header[0].equals("table"))) {
              require(SnapshotDsl.DIRECTIVES.contains(words[0]), "unknown directive: " + words[0]);
              java.util.Objects.requireNonNull(snapshots).line(words, header, i + 1);
            } else {
              require(
                  PersistedDsl.DIRECTIVES.contains(words[0])
                      || SnapshotDsl.DIRECTIVES.contains(words[0]),
                  "unknown directive: " + words[0]);
              require(
                  PersistedDsl.DIRECTIVES.contains(words[0]), words[0] + " requires a table block");
              if (name == null) throw new IllegalArgumentException("missing module");
              if (persisted == null) persisted = new PersistedDsl();
              persisted.line(words, header, i + 1);
            }
          }
        }
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("line " + (i + 1) + ": " + e.getMessage(), e);
      }
    }
    if (name == null) throw new IllegalArgumentException("missing module");
    require(header == null, "unterminated block");
    return new Module(
        name,
        abi,
        target,
        javaPackage,
        javaClass,
        opaque,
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
        persisted == null ? Persisted.Declarations.EMPTY : persisted.declarations(),
        snapshots == null ? Snapshots.Declarations.EMPTY : snapshots.declarations());
  }

  /** Parses the constants-only seam at {@code path} and adds its declarations to the lists. */
  private static void include(
      String path,
      Path base,
      Set<Path> includes,
      List<Constant> constants,
      List<EnumGroup> enums,
      List<FlagSet> flagSets) {
    Path relative = Path.of(path);
    require(!relative.isAbsolute(), "include path must be relative: " + path);
    Path file = base.resolve(relative);
    String text;
    Path real;
    try {
      text = Files.readString(file);
      real = file.toRealPath();
    } catch (IOException e) {
      throw new IllegalArgumentException("include " + path + ": cannot read", e);
    }
    require(includes.add(real), path + " is already included");
    Module shared;
    try {
      shared = parse(text, null, true);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(path + ": " + e.getMessage(), e);
    }
    constants.addAll(shared.constants());
    enums.addAll(shared.enums());
    flagSets.addAll(shared.flagSets());
  }

  /** Decimal or {@code 0x} hexadecimal; hex is a magnitude, so only decimal is negative. */
  public static BigInteger integer(String text) {
    if (text.matches("-?[0-9]+")) return new BigInteger(text);
    if (text.matches("0[xX][0-9a-fA-F]+")) return new BigInteger(text.substring(2), 16);
    throw new IllegalArgumentException("invalid integer: " + text);
  }

  private static Scalar integerScalar(String text) {
    // Any scalar parses; the validator rejects carriers that are not integers.
    if (Seam.type(text) instanceof Scalar s) return s;
    throw new IllegalArgumentException("carrier must be an integer scalar, found " + text);
  }

  /** Takes {@code enum=} or {@code flags=}, before the remaining options become facts. */
  static @Nullable GroupRef group(Map<String, String> opts) {
    String enumName = opts.remove("enum"), flagsName = opts.remove("flags");
    require(enumName == null || flagsName == null, "enum= and flags= are mutually exclusive");
    if (enumName != null) return new GroupRef(GroupKind.ENUM, enumName);
    return flagsName == null ? null : new GroupRef(GroupKind.FLAGS, flagsName);
  }

  static Map<String, String> options(String[] words, int start) {
    var result = new LinkedHashMap<String, String>();
    for (int i = start; i < words.length; i++) {
      String[] pair = words[i].split("=", 2);
      require(pair.length == 2 && !pair[1].isEmpty(), "expected key=value: " + words[i]);
      require(result.putIfAbsent(pair[0], pair[1]) == null, "duplicate option: " + pair[0]);
    }
    return result;
  }

  private static SortedMap<String, Fact> facts(Map<String, String> options) {
    var result = new TreeMap<String, Fact>();
    options.forEach((key, value) -> {
      String[] pieces = value.split("@", -1);
      require(pieces.length == 2, "contract " + key + " requires VALUE@PROVENANCE");
      result.put(
          key,
          new Fact(
              pieces[0], Provenance.valueOf(pieces[1].toUpperCase(Locale.ROOT)), "DSL contract"));
    });
    return result;
  }

  private static <E extends Enum<E>> E option(Class<E> type, String key, String value) {
    try {
      return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("invalid " + key + ": " + value, e);
    }
  }

  static String take(Map<String, String> opts, String key, String fallback) {
    String value = opts.remove(key);
    return value == null ? fallback : value;
  }

  static String takeRequired(Map<String, String> opts, String key) {
    String value = opts.remove(key);
    if (value == null) throw new IllegalArgumentException("missing " + key);
    return value;
  }

  static void empty(Map<String, String> opts) {
    require(opts.isEmpty(), "unknown options: " + opts.keySet());
  }

  static boolean bool(String value) {
    require(value.equals("true") || value.equals("false"), "expected true or false");
    return Boolean.parseBoolean(value);
  }

  static void require(boolean test, String message) {
    if (!test) throw new IllegalArgumentException(message);
  }
}
