// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Seam;
import dev.elide.myna.serialize.SeamJson;
import java.util.*;
import javax.lang.model.SourceVersion;

/** Build-time call sites for MDC1 and MDA1 plans. No entry address is captured by the image. */
public final class DynamicCalls {
  private final String name;
  private final String target;
  private final String pkg;
  private final String api;
  private final int abi;
  private final List<Integer> sizes;
  private final boolean truffle;
  private final int slots;
  private final String coercion;
  private final String capture;
  private final List<String> helpers;

  private DynamicCalls(
      String name,
      Map<String, String> options,
      List<Integer> sizes,
      int slots,
      List<String> helpers) {
    this.slots = slots;
    this.helpers = helpers;
    this.name = name;
    target = options.getOrDefault("target", "");
    api = options.getOrDefault("java_class", "");
    pkg = options.getOrDefault("java_package", "");
    truffle = options.getOrDefault("truffle_cells", "false").equals("true");
    if (!SourceVersion.isName(pkg)
        || !simple(name)
        || !simple(api)
        || api.matches(
            "Math|java|com|record|yield|var|sealed|permits|RecordPlan|RecordCallNode|SymbolLookup|Plan|Scalar|Shape|Adapter|RawCallback|CallbackContext|Callback|CallbackLimitException|Arena|AutoCloseable|OutOfMemoryError|Site[0-9]+|Native[0-9]+|JvmState|ErrnoCache|SuppressWarnings|Object|Long|Integer|Double|Float|String|System|Node|Arrays|DynCallNode|CFunctionPointer|CFunction|InvokeCFunctionPointer|WordFactory|ImageInfo|MethodHandle|Linker|MemorySegment|MemoryLayout|ValueLayout|FunctionDescriptor|IllegalArgumentException|IllegalStateException|UnsupportedOperationException|Throwable|RuntimeException|Error|AssertionError"))
      throw new IllegalArgumentException("invalid dyncall name, java_package or java_class");
    if (!Set.of("true", "false").contains(options.getOrDefault("truffle_cells", "false"))
        || !options.getOrDefault("abi", "1").equals("1")
        || !"dyncall".equals(options.get("kind")))
      throw new IllegalArgumentException("expected kind=dyncall, abi=1 and boolean truffle_cells");
    abi =
        switch (target) {
          case "x86_64-unknown-linux-gnu", "x86_64-unknown-linux-musl" -> 0;
          case "aarch64-unknown-linux-gnu" -> 1;
          case "aarch64-apple-darwin" -> 2;
          case "x86_64-pc-windows-msvc" -> 3;
          default -> throw new IllegalArgumentException("unsupported dyncall target: " + target);
        };
    coercion = options.getOrDefault("truffle_coercion", "");
    if (options.containsKey("truffle_coercion")
        && (!truffle || api.equals("dev") || !Set.of("strict", "wrap").contains(coercion)))
      throw new IllegalArgumentException(
          "truffle_coercion requires truffle_cells=true and strict or wrap");
    capture = options.getOrDefault("capture", "none");
    if (!capture.equals("none")
        && (abi == 3
            ? helpers.isEmpty() || !Set.of("errno", "last_error", "wsa").contains(capture)
            : !capture.equals("errno")))
      throw new IllegalArgumentException(
          "unsupported error source for target or missing Windows helpers");
    this.sizes = List.copyOf(sizes);
  }

  private static boolean simple(String s) {
    return s.matches("[a-zA-Z][a-zA-Z0-9_]*") && SourceVersion.isName(s);
  }

  public static Optional<DynamicCalls> read(String source, Optional<String> override) {
    var lines =
        source.lines().map(s -> s.split("#", 2)[0].strip()).filter(s -> !s.isEmpty()).iterator();
    if (!lines.hasNext()) return Optional.empty();
    var header = lines.next().split("\\s+");
    if (!header[0].equals("module") || !Arrays.asList(header).contains("kind=dyncall"))
      return Optional.empty();
    var opts = new HashMap<String, String>();
    for (int i = 2; i < header.length; i++) {
      var part = header[i].split("=", 2);
      if (part.length != 2
          || !Set.of(
                  "abi",
                  "target",
                  "kind",
                  "java_package",
                  "java_class",
                  "truffle_cells",
                  "capture",
                  "truffle_coercion")
              .contains(part[0])
          || opts.put(part[0], part[1]) != null)
        throw new IllegalArgumentException("unknown or duplicate dyncall option: " + header[i]);
    }
    override.ifPresent(t -> opts.put("target", t));
    String[] stack = lines.hasNext() ? lines.next().split("\\s+") : new String[0];
    if (stack.length < 2 || !stack[0].equals("stack_words"))
      throw new IllegalArgumentException("dyncall expects stack_words");
    int slots = 0;
    List<String> helpers = List.of();
    String line = (lines.hasNext() ? lines.next() : "");
    if (line.startsWith("slots count=")) {
      slots = Integer.parseInt(line.substring("slots count=".length()));
      if (slots <= 0) throw new IllegalArgumentException("expected positive slot count");
      line = (lines.hasNext() ? lines.next() : "");
    }
    if (line.startsWith("helpers ")) {
      helpers = Arrays.stream(line.split("\\s+")).skip(1).toList();
      if (!helpers.equals(List.of("struct16"))
          && !helpers.equals(List.of("struct16", "long_double")))
        throw new IllegalArgumentException("expected helpers struct16 [long_double]");
      line = (lines.hasNext() ? lines.next() : "");
    }
    if (!line.equals("end") || lines.hasNext())
      throw new IllegalArgumentException("dyncall expects end");
    var sizes = new ArrayList<Integer>();
    for (int i = 1; i < stack.length; i++) {
      int k = Integer.parseInt(stack[i]);
      if (!Set.of(0, 8, 32).contains(k) || (!sizes.isEmpty() && sizes.getLast() >= k))
        throw new IllegalArgumentException("stack_words must be an increasing subset of 0 8 32");
      sizes.add(k);
    }
    return Optional.of(new DynamicCalls(header[1], opts, sizes, slots, helpers));
  }

  public String name() {
    return name;
  }

  private String json() {
    return """
    {"kind":"dyncall","abi":1,"generatorVersion":"%s","name":"%s","target":"%s","java_package":"%s","java_class":"%s","truffle_cells":%s,"stack_words":%s%s%s%s%s}
    """
        .formatted(
            Seam.VERSION,
            name,
            target,
            pkg,
            api,
            truffle,
            sizes,
            coercion.isEmpty() ? "" : ",\"truffle_coercion\":\"" + coercion + "\"",
            capture.equals("none") ? "" : ",\"capture\":\"" + capture + "\"",
            slots == 0 ? "" : ",\"slots\":" + slots,
            helpers.isEmpty() ? "" : ",\"helpers\":[\"" + String.join("\",\"", helpers) + "\"]");
  }

  public String fingerprint() {
    return SeamJson.fingerprintOf(json());
  }

  public Map<String, String> generate() {
    var out = new TreeMap<String, String>();
    out.put("seam.json", json());
    out.put("seam.abi", fingerprint() + "\n");
    var source = new StringBuilder("package " + pkg + ";\n").append(IMPORTS);
    source
        .append("/** Pre-generated dynamic call sites and plans for {@code ")
        .append(name)
        .append("}. */\n")
        .append("public final class ")
        .append(api)
        .append(" {\n  private ")
        .append(api)
        .append("() {}\n");
    source
        .append("  /** Fingerprint of this dynamic-call configuration. */\n")
        .append("  public static final String ABI_FINGERPRINT = \"")
        .append(fingerprint())
        .append("\";\n");
    source.append("  private static final int ABI = ").append(abi).append(";\n");
    String options = String.join(", ", sizes.stream().map(String::valueOf).toList());
    String boundary = truffle ? "@com.oracle.truffle.api.CompilerDirectives.TruffleBoundary" : "";
    boolean windowsAdapter = abi == 3 && !helpers.isEmpty();
    boolean capturing = !capture.equals("none");
    var errors = new DynamicCapture(abi, sizes, capture, gpRegisters());
    source.append(CALLBACKS.replace("@BOUNDARY@", boundary));
    source.append(
        PLAN.replace("@SIZES@", options)
            .replace("@WORD_CALL@", wordCall())
            .replace(
                "@WORD_OVERLOADS@", wordOverloads(false) + (capturing ? wordOverloads(true) : ""))
            .replace("@CAPTURE_METHODS@", capturing ? errors.methods() : "")
            .replace("@CAPTURE_HANDLE@", capturing ? "jvmFixed=fixed;" : "")
            .replace(
                "@REJECT_DUPLICATE@",
                windowsAdapter
                    ? ""
                    : """
                    if(ImageInfo.inImageCode() && bytes[7]!=0)
                      throw new UnsupportedOperationException("Windows variadic FP requires duplicate register adapter");
                    """)
            .replace(
                "@DUPLICATE@",
                windowsAdapter
                    ? "if(variadicFP) return extend(result,helper(words-4,(site&1)!=0,address,"
                        + " (site/4/33<<8)|(result>=10?2:1),0,scratch));"
                    : "")
            .replace(
                "@FINAL@",
                truffle
                    ? "@com.oracle.truffle.api.CompilerDirectives.CompilationFinal(dimensions=1)"
                    : "")
            .replace("@BOUNDARY@", boundary)
            .replace("@UNROLL@", truffle ? "@com.oracle.truffle.api.nodes.ExplodeLoop" : ""));
    if (!helpers.isEmpty()) {
      var generator =
          new DynamicHelpers(
              abi, sizes, helpers.contains("long_double"), truffle, fingerprint(), capture);
      out.put(api + "-helpers.c", generator.generate(source));
    }
    if (truffle) {
      source.append(
          NODE.replace("@SETUP@", coercion.isEmpty() ? "" : "this.coercions=createCoercions(plan);")
              .replace(
                  "@GUEST@",
                  coercion.isEmpty()
                      ? ""
                      : GUEST.replace("@POLICY@", coercion.toUpperCase(Locale.ROOT))));
    }
    String qualified = pkg + "." + api;
    String init = qualified + "$Plan$Adapter";
    if (capturing && abi != 3) init += "," + qualified + "$Plan$ErrnoCache";
    if (truffle) init += "," + qualified + "," + qualified + "$Plan," + qualified + "$DynCallNode";
    // Runtime compilation can reach the inlined leaf interfaces. They contain no fields
    // or native addresses and are safe to initialize in the image.
    if (truffle && sizes.contains(0))
      for (int n = 0; n <= gpRegisters(); n++) init += "," + qualified + "$Site" + wordKey(n, true);
    if (truffle && !helpers.isEmpty())
      init += "," + qualified + "$RecordPlan," + qualified + "$RecordCallNode";
    out.put(
        "META-INF/native-image/" + qualified + "/native-image.properties",
        "Args = "
            + NativeImageProperties.CODE_ALIGNMENT
            + " --initialize-at-build-time="
            + init
            + (slots == 0
                ? ""
                : " -H:+UnlockExperimentalVMOptions -H:ForeignUpcallSlots="
                    + slots
                    + " -H:-UnlockExperimentalVMOptions")
            + "\n"
            + (capturing && abi != 3 ? DynamicCapture.BUILDER_EXPORT : ""));
    var dispatch = dispatcher("invoke");
    var words = dispatcher("invokeWords");
    // Keep the register-only switch small enough for Native Image to inline. Combining
    // it with spilled arguments left an extra dispatch call even for one argument.
    var methods = new ArrayList<>(List.of(dispatch, words));
    int gp = gpRegisters();
    if (sizes.contains(0)) {
      var registers = dispatcher("invokeRegisters");
      methods.add(registers);
      for (int count = 0; count <= gp; count++) {
        wordSite(source, registers, count, false, false);
        wordSite(source, registers, count, true, false);
      }
    }
    if (sizes.contains(8)) {
      // Spilled word calls always transition. On SysV AMD64, dispatch by the validated
      // array length to prove each argument load in bounds. The same switch slowed
      // down Apple ARM64, where we keep site dispatch.
      var spill =
          abi == 0
              ? new StringBuilder(
                  "  private static long invokeSpill(long address, long[] a) {\n"
                      + "    return switch (a.length) {\n")
              : dispatcher("invokeSpill");
      methods.add(spill);
      for (int count = gp + 1; count <= gp + 8; count++)
        wordSite(source, spill, count, false, abi == 0);
    }
    for (int mask = 0; mask < (abi == 3 ? 16 : 1); mask++)
      for (int size : sizes)
        for (int fp = 0; fp < 2; fp++)
          for (int leaf = 0; leaf <= (size == 0 ? 1 : 0); leaf++)
            site(source, dispatch, words, mask, size, fp == 1, leaf == 1);
    for (var method : methods) {
      source
          .append(method)
          .append(
              "      default -> throw new IllegalArgumentException(\"unknown call site\");\n"
                  + "    };\n"
                  + "  }\n");
    }
    source.append("}\n");
    out.put(api + ".java", source.toString());
    return out;
  }

  private int gpRegisters() {
    return abi == 0 ? 6 : abi == 3 ? 4 : 8;
  }

  private static int wordKey(int count, boolean leaf) {
    return 4096 + 2 * count + (leaf ? 1 : 0);
  }

  // An exact site encodes both arity and transition policy. Keep the site check
  // even for a fixed Java signature: the plan itself is supplied at runtime.
  private String wordOverloads(boolean captured) {
    var out = new StringBuilder();
    int gp = gpRegisters();
    for (int n = 0; n <= gp + 8; n++) {
      if (!sizes.contains(n <= gp ? 0 : 8)) continue;
      int key = wordKey(n, false);
      var args = new StringJoiner(", ");
      out.append(
              "    /** Fixed word arguments and word result. The caller keeps all addresses"
                  + " live.\n")
          .append("     * @param address the target function address\n");
      if (captured)
        out.append(
                "     * @param errorAddress caller-owned aligned writable native int for error"
                    + " state\n")
            .append("     * @param restore seed the native error from this int before calling\n");
      for (int i = 0; i < n; i++)
        out.append("     * @param p")
            .append(i)
            .append(" the argument word at index ")
            .append(i)
            .append("\n");
      out.append("     * @return the result word\n     */\n")
          .append("    public long callWords")
          .append(
              captured
                  ? "Captured(long address,long errorAddress,boolean restore"
                  : "(long address");
      for (int i = 0; i < n; i++) {
        out.append(", long p").append(i);
        args.add("p" + i);
      }
      out.append(
          ") {\n"
              + "      if(address==0) throw new IllegalArgumentException(\"null address\");\n"
              + "      ");
      if (captured) out.append("checkError(errorAddress);\n      ");
      if (n <= gp)
        out.append("if(site==")
            .append(key + 1)
            .append(") {\n        if(ImageInfo.inImageCode()) return ")
            .append(wordInvocation(key, true, args, captured))
            .append(";\n      } else ");
      out.append("if(site!=")
          .append(key)
          .append(") throw new IllegalArgumentException(\"bad word call\");\n")
          .append("      if(!ImageInfo.inImageCode()) return ")
          .append(captured ? "jvmCaptured(address,errorAddress,restore," : "jvmCall(address,")
          .append("new long[]{")
          .append(args)
          .append("});\n")
          .append("      return ")
          .append(wordInvocation(key, false, args, captured))
          .append(";\n    }\n");
    }
    return out.toString();
  }

  private String wordInvocation(int key, boolean leaf, StringJoiner args, boolean captured) {
    if (!captured)
      return "((Site"
          + (key + (leaf ? 1 : 0))
          + ") WordFactory.pointer(address)).call("
          + args
          + ")";
    if (abi != 3) return DynamicCapture.invocation(key, leaf, args.toString());
    return "captureWindowsWords("
        + leaf
        + ",address,errorAddress,restore"
        + (args.length() == 0 ? "" : "," + args)
        + ")";
  }

  private String wordCall() {
    if (!sizes.contains(0) && !sizes.contains(8)) return "";
    String registers = "invokeRegisters(site,address,raw)";
    String spill = abi == 0 ? "invokeSpill(address,raw)" : "invokeSpill(site,address,raw)";
    String call = sizes.contains(0) ? registers : spill;
    if (sizes.contains(0) && sizes.contains(8))
      call = "raw.length<=GP ? " + registers + " : " + spill;
    return "if(site>=4096) return " + call + ";";
  }

  private static StringBuilder dispatcher(String name) {
    return new StringBuilder(
        "  private static long "
            + name
            + "(int site, long address, long[] a) {\n"
            + "    return switch (site) {\n");
  }

  // Fixed word-only signatures need neither unused FP registers nor a bounds test
  // and zero fill per absent GP argument. Keep their keys disjoint from the ABI masks.
  private static void wordSite(
      StringBuilder code, StringBuilder words, int count, boolean leaf, boolean byLength) {
    int key = wordKey(count, leaf);
    var params = new StringJoiner(", ");
    var args = new StringJoiner(", ");
    for (int i = 0; i < count; i++) {
      params.add("long p" + i);
      args.add("a[" + i + "]");
    }
    emitInterface(code, key, params, false, leaf);
    addCase(words, byLength ? count : key, key, false, args);
  }

  private void site(
      StringBuilder code,
      StringBuilder dispatch,
      StringBuilder words,
      int mask,
      int size,
      boolean fp,
      boolean leaf) {
    int key = (mask * 33 + size) * 4 + (fp ? 2 : 0) + (leaf ? 1 : 0);
    int regs = abi == 0 ? 14 : abi == 3 ? 4 : 16;
    var params = new StringJoiner(", ");
    var args = new StringJoiner(", ");
    var direct = new StringJoiner(", ");
    for (int i = 0; i < regs + size; i++) {
      boolean d = i < regs && (abi == 3 ? (mask & (1 << i)) != 0 : i >= regs - 8);
      params.add((d ? "double" : "long") + " p" + i);
      if (mask == 0) {
        int index = i >= regs && abi != 3 ? i - 8 : i;
        direct.add(d ? "0d" : "(a.length > " + index + " ? a[" + index + "] : 0L)");
      }
      args.add(d ? "Double.longBitsToDouble(a[" + i + "])" : "a[" + i + "]");
    }
    emitInterface(code, key, params, fp, leaf);
    addCase(dispatch, key, fp, args);
    if (mask == 0) addCase(words, key, fp, direct);
  }

  private static void emitInterface(
      StringBuilder code, int key, StringJoiner params, boolean fp, boolean leaf) {
    code.append("  interface Site").append(key).append(" extends CFunctionPointer {\n");
    if (leaf && key >= 4096)
      code.append("    @com.oracle.svm.shared.AlwaysInline(\"Myna exact word leaf\")\n")
          .append(
              "    @com.oracle.svm.shared.Uninterruptible(reason = \"Bounded word call without"
                  + " reentry\", mayBeInlined = true)\n");
    code.append("    @InvokeCFunctionPointer")
        .append(leaf ? "(transition = CFunction.Transition.NO_TRANSITION)" : "")
        .append("\n    ")
        .append(fp ? "double" : "long")
        .append(" call(")
        .append(params)
        .append(");\n  }\n");
  }

  private static void addCase(StringBuilder dispatch, int key, boolean fp, StringJoiner args) {
    addCase(dispatch, key, key, fp, args);
  }

  private static void addCase(
      StringBuilder dispatch, int selector, int key, boolean fp, StringJoiner args) {
    String call = "((Site" + key + ") WordFactory.pointer(address)).call(" + args + ")";
    dispatch
        .append("      case ")
        .append(selector)
        .append(" -> ")
        .append(fp ? "Double.doubleToRawLongBits(" + call + ")" : call)
        .append(";\n");
  }

  private static final String IMPORTS =
      """
      import java.lang.foreign.*;
      import java.lang.invoke.MethodHandle;
      import org.graalvm.nativeimage.ImageInfo;
      import org.graalvm.nativeimage.c.function.CFunction;
      import org.graalvm.nativeimage.c.function.CFunctionPointer;
      import org.graalvm.nativeimage.c.function.InvokeCFunctionPointer;
      import org.graalvm.word.WordFactory;

      """;

  private static final String CALLBACKS =
      """
        /** The argument words and return value use the same encoding as Plan.call. */
        public interface RawCallback {
          /** Invokes the callback with encoded argument words.
           * @param arguments the raw argument words
           * @return the encoded return word
           * @throws Throwable when the callback fails
           */
          long invoke(long[] arguments) throws Throwable;
        }

        /** Distinguishes guest callback capacity failures from unrelated allocation errors. */
        public static final class CallbackLimitException extends IllegalStateException {
          private static final long serialVersionUID = 1L;
          private CallbackLimitException(String message, Throwable cause) { super(message, cause); }
        }

        /** One owner per guest context. Deregister and drain native users before closing. */
        public static final class CallbackContext implements AutoCloseable {
          private final int limit;
          private final java.util.Set<Callback> live = new java.util.HashSet<>();
          private boolean closed;

          /** Creates a callback context bounded to {@code limit} active registrations.
           * @param limit the maximum number of live callbacks
           */
          public CallbackContext(int limit) {
            if (limit <= 0) throw new IllegalArgumentException("positive callback limit required");
            this.limit = limit;
          }

          /** Factory must create one typed upcall in the supplied shared arena (e.g. createDirect).
           * @param factory the stub factory receiving the callback arena
           * @return the registered callback handle
           */
          @BOUNDARY@
          public synchronized Callback register(java.util.function.Function<Arena, MemorySegment> factory) {
            if (closed) throw new IllegalStateException("callback context closed");
            if (live.size() >= limit) throw new CallbackLimitException("context callback limit reached", null);
            var callback = new Callback(this);
            live.add(callback);
            try {
              var stub = factory.apply(callback.arena);
              if (closed) throw new IllegalStateException("callback context closed during registration");
              if (!callback.arena.scope().isAlive() || !stub.isNative() || stub.address() == 0 || !stub.scope().equals(callback.arena.scope()))
                throw new IllegalArgumentException("expected callback in supplied arena");
              callback.stub = stub;
              return callback;
            } catch (RuntimeException | Error failure) {
              callback.close();
              // The pinned Graal pool reports exhaustion as OOME. Preserve unrelated VM failures.
              if (ImageInfo.inImageRuntimeCode() && failure instanceof OutOfMemoryError && failure.getMessage() != null
                  && failure.getMessage().startsWith("All ")
                  && failure.getMessage().contains(" linked FFM upcall slots are in use."))
                throw new CallbackLimitException("linked callback pool exhausted", failure);
              throw failure;
            }
          }

          /** Closes all live callbacks owned by this context. */
          @BOUNDARY@
          @Override public synchronized void close() {
            closed = true;
            for (var callback : java.util.List.copyOf(live)) callback.close();
          }
        }

        /** A distinct address valid only until this registration or its owner is closed. */
        public static final class Callback implements AutoCloseable {
          private final CallbackContext owner;
          private final Arena arena = Arena.ofShared();
          private MemorySegment stub;
          private Callback(CallbackContext owner) { this.owner = owner; }

          /** Returns the native code address of this upcall stub.
           * @return the native stub address
           */
          @BOUNDARY@
          public long address() {
            synchronized (owner) {
              if (!owner.live.contains(this)) throw new IllegalStateException("callback closed");
              return stub.address();
            }
          }

          /** Call only after native deregistration and completion of all in-flight calls. */
          @BOUNDARY@
          @Override public void close() {
            synchronized (owner) {
              if (owner.live.contains(this)) {
                if (arena.scope().isAlive()) arena.close();
                owner.live.remove(this);
              }
            }
          }
        }
      """;

  private static final String NODE =
      """
        /** Truffle node executing a pre-validated scalar dynamic-call {@link Plan}. */
        public static final class DynCallNode extends com.oracle.truffle.api.nodes.Node {
          private final Plan plan;
          /** Creates a dynamic-call node for {@code plan}.
           * @param plan the validated call plan
           */
          public DynCallNode(Plan plan) {
            this.plan = java.util.Objects.requireNonNull(plan);
            @SETUP@
          }
          @GUEST@
          /** Executes {@code plan} against {@code address} using raw argument and scratch words.
           * @param address the target function address
           * @param raw the raw argument words
           * @param scratch the caller-owned scratch words
           * @return the encoded result word
           */
          public long execute(long address, long[] raw, long[] scratch) {
            com.oracle.truffle.api.CompilerAsserts.partialEvaluationConstant(plan);
            return plan.call(address, raw, scratch);
          }
        }
      """;
  private static final String GUEST =
      """
          @Children private final dev.elide.myna.truffle.Coercion[] coercions;

          private static dev.elide.myna.truffle.Coercion[] createCoercions(Plan plan) {
            var nodes=new dev.elide.myna.truffle.Coercion[plan.arity()];
            for(int i=0;i<nodes.length;i++) {
              int kind=plan.moves[i]&255;
              String parameter="arg"+i;
              nodes[i]=switch(kind) {
                case 9 -> new dev.elide.myna.truffle.PointerCoercion("dyncall",parameter,false,false);
                case 10,11 -> new dev.elide.myna.truffle.FloatingCoercion("dyncall",parameter);
                default -> new dev.elide.myna.truffle.IntegerCoercion("dyncall",parameter,
                    Plan.width(kind)*8,(kind&1)==0,dev.elide.myna.truffle.CoercionPolicy.@POLICY@);
              };
            }
            return nodes;
          }

          /** Coerce into caller-owned, per-invocation words. Pointers must remain live through the call.
           * @param address the target function address
           * @param arguments the guest arguments to coerce
           * @param raw the per-call coerced argument word buffer
           * @param scratch the per-call scratch word buffer
           * @return the encoded result word
           */
          @com.oracle.truffle.api.nodes.ExplodeLoop
          public long executeGuest(long address,Object[] arguments,long[] raw,long[] scratch) {
            com.oracle.truffle.api.CompilerAsserts.partialEvaluationConstant(plan);
            if(arguments.length!=coercions.length || raw.length!=coercions.length || raw==scratch) {
              com.oracle.truffle.api.CompilerDirectives.transferToInterpreter();
              throw new IllegalArgumentException("bad guest call frame");
            }
            for(int i=0;i<coercions.length;i++) {
              Object argument=arguments[i];
              var node=coercions[i];
              raw[i]=switch(plan.moves[i]&255) {
                case 9 -> ((dev.elide.myna.truffle.PointerCoercion)node).execute(argument);
                case 10 -> Integer.toUnsignedLong(Float.floatToRawIntBits(
                    (float)((dev.elide.myna.truffle.FloatingCoercion)node).execute(argument)));
                case 11 -> Double.doubleToRawLongBits(
                    ((dev.elide.myna.truffle.FloatingCoercion)node).execute(argument));
                default -> ((dev.elide.myna.truffle.IntegerCoercion)node).execute(argument);
              };
            }
            return execute(address,raw,scratch);
          }
      """;

  private static final String PLAN =
      """
        /** MDC1 scalar types. VOID is valid only as a result. */
        public enum Scalar {
          /** No return value. */
          VOID(0),
          /** Signed 8-bit integer. */
          I8(1),
          /** Unsigned 8-bit integer. */
          U8(2),
          /** Signed 16-bit integer. */
          I16(3),
          /** Unsigned 16-bit integer. */
          U16(4),
          /** Signed 32-bit integer. */
          I32(5),
          /** Unsigned 32-bit integer. */
          U32(6),
          /** Signed 64-bit integer. */
          I64(7),
          /** Unsigned 64-bit integer. */
          U64(8),
          /** Native pointer carried as a raw address. */
          POINTER(9),
          /** IEEE 754 binary32. */
          F32(10),
          /** IEEE 754 binary64. */
          F64(11);

          private final byte code;
          Scalar(int code) { this.code=(byte)code; }
        }

        /** A trusted native signature, validated once. Values are raw bits in declaration order. */
        public static final class Plan {
          private static final int GP = ABI == 0 ? 6 : ABI == 3 ? 4 : 8;
          private static final int REGISTERS = ABI == 3 ? 4 : GP + 8;
          @FINAL@ private final int[] moves;
          private final int result, words, site, arity;
          private final int gpUsed, fpUsed, stackUsed;
          private final MethodHandle jvm;
          private final boolean callbackEligible, variadicFP;

          /** Encodes a fixed scalar signature for this module's target.
           * @param result return type, including VOID
           * @param arguments parameter types in declaration order
           * @return a new address-free MDC1 descriptor for decode or boundedLeaf
           * @throws IllegalArgumentException for invalid signatures or insufficient stack capacity
           */
          @BOUNDARY@
          public static byte[] encode(Scalar result, Scalar... arguments) {
            return descriptor(result,255,arguments);
          }

          /** Encodes a variadic signature, including calls with an empty tail.
           * @param result return type, including VOID
           * @param namedCount number of named parameters, from one through 254
           * @param arguments all parameter types, with C default promotions applied to the tail
           * @return a new address-free MDC1 descriptor for decode or boundedLeaf
           * @throws IllegalArgumentException for invalid signatures or insufficient stack capacity
           */
          @BOUNDARY@
          public static byte[] encodeVariadic(Scalar result, int namedCount, Scalar... arguments) {
            if(namedCount<=0 || namedCount>=255 || namedCount>arguments.length)
              throw new IllegalArgumentException("invalid variadic named count");
            return descriptor(result,namedCount,arguments);
          }

          private static byte[] descriptor(Scalar result, int fixed, Scalar[] arguments) {
            if(arguments.length>255) throw new IllegalArgumentException("MDC1 allows at most 255 arguments");
            byte[] bytes=new byte[12+4*arguments.length];
            bytes[0]='M'; bytes[1]='D'; bytes[2]='C'; bytes[3]=1; bytes[4]=ABI;
            bytes[8]=(byte)fixed; bytes[9]=(byte)arguments.length; bytes[10]=result.code;
            for(int i=0;i<arguments.length;i++) bytes[12+4*i]=arguments[i].code;
            classify(bytes,null);
            return bytes;
          }

          /** Use a normal native transition, including for calls which can block or call Java.
           * @param descriptor the encoded MDC1 plan bytes
           * @return the validated plan
           */
          @BOUNDARY@
          public static Plan decode(byte[] descriptor) { return new Plan(descriptor.clone(), false); }

          /** Caller guarantees bounded, short, nonblocking execution without re-entry or safepoints.
           * @param descriptor the encoded MDC1 plan bytes
           * @return the validated leaf plan
           */
          @BOUNDARY@
          public static Plan boundedLeaf(byte[] descriptor) { return new Plan(descriptor.clone(), true); }

          private Plan(byte[] bytes, boolean leaf) {
            if (bytes.length < 12 || bytes[0]!='M' || bytes[1]!='D' || bytes[2]!='C' || bytes[3]!=1
                || bytes[4]!=ABI || bytes[11]!=0) throw invalid();
            int k = bytes[5], fixed = bytes[8]&255, count = bytes[9]&255;
            result = bytes[10];
            if (bytes.length != 12 + 4*count || result < 0 || result > 11 ||
                fixed == 0 || (fixed != 255 && fixed > count) || (leaf && k!=0)) throw invalid();
            arity=count;
            moves=new int[count];
            var shape=classify(bytes,moves);
            boolean direct=shape.direct;
            int mask=bytes[6];
            variadicFP=bytes[7]!=0;
            @REJECT_DUPLICATE@
            host();
            // The frame check in call guarantees exactly count raw arguments.
            boolean exact=direct && k==(count<=GP?0:8) && fixed==255 && result>=7 && result<=9;
            site=(exact ? 4096+2*count : (mask*33+k)*4+(result>=10?2:0))+(leaf?1:0);
            words=direct?0:REGISTERS+k;
            gpUsed=ABI==3?Math.min(count,4):shape.gp;
            fpUsed=shape.fp;
            stackUsed=(shape.stack+7)>>>3;
            callbackEligible=!leaf && fixed==255;
            jvm=ImageInfo.inImageCode()?null:handle(fixed);
            @CAPTURE_HANDLE@
          }

          private record Shape(int gp, int fp, int stack, boolean direct) {}

          // One ABI classifier: encode locations into a fresh descriptor or verify every
          // location while decoding an untrusted descriptor into precomputed frame moves.
          private static Shape classify(byte[] bytes, int[] moves) {
            int fixed=bytes[8]&255, count=bytes[9]&255;
            int gp=0, fp=0, stack=0, mask=0;
            boolean direct=true;
            for(int i=0;i<count;i++) {
              int j=12+i*4, t=bytes[j], size=width(t);
              boolean tail=i>=fixed, floating=t>=10;
              if (t<1 || t>11 || bytes[j+3]!=0 || (tail && (size<4 || t==10))) throw invalid();
              int bank, index, destination, shift=0;
              if (ABI==3 && i<4) {
                index=destination=i;
                bank=floating ? (fixed==255 ? 1 : 2) : 0;
                if(floating) mask |= 1<<i;
              } else if (ABI!=3 && !(ABI==2 && tail) && (floating ? fp<8 : gp<GP)) {
                bank=floating?1:0;
                index=floating?fp++:gp++;
                destination=floating?GP+index:index;
              } else {
                int alignment=ABI==2 && !tail ? size:8;
                bank=3;
                stack=(stack+alignment-1)&-alignment;
                index=stack;
                destination=REGISTERS+(stack>>>3);
                shift=(stack&7)*8;
                stack+=alignment;
              }
              if (moves==null) {
                bytes[j+1]=(byte)bank;
                bytes[j+2]=(byte)index;
              } else {
                if(bytes[j+1]!=bank || (bytes[j+2]&255)!=index) throw invalid();
                moves[i]=t | destination<<8 | shift<<16;
              }
              // Word-sized GP arguments already occupy their final order in the input array.
              // Apple variadic tails may leave a gap between the last GP argument and the stack.
              direct &= t>=7 && t<=9 && destination==(i<GP ? i : REGISTERS+i-GP);
            }
            for(int k:new int[]{@SIZES@}) {
              if(stack>8*k) continue;
              int duplicate=fixed==255 ? 0:mask;
              if(moves==null) {
                bytes[5]=(byte)k;
                bytes[6]=(byte)mask;
                bytes[7]=(byte)duplicate;
              } else if(bytes[5]!=k || bytes[6]!=mask || bytes[7]!=duplicate) throw invalid();
              return new Shape(gp,fp,stack,direct);
            }
            throw new IllegalArgumentException("no declared stack_words capacity fits the signature");
          }

          private static void host() {
            String arch=System.getProperty("os.arch"), os=System.getProperty("os.name");
            boolean arm=arch.equals("aarch64") || arch.equals("arm64");
            boolean x64=arch.equals("amd64") || arch.equals("x86_64");
            if(!(switch(ABI) {
              case 0 -> x64 && os.equals("Linux");
              case 1 -> arm && os.equals("Linux");
              case 2 -> arm && os.equals("Mac OS X");
              default -> x64 && os.startsWith("Windows");
            })) throw new IllegalArgumentException("wrong host for generated call sites");
          }

          private static IllegalArgumentException invalid() {
            return new IllegalArgumentException("invalid or unsupported MDC1 plan");
          }

          private static int width(int t) {
            return switch(t) { case 1,2 -> 1; case 3,4 -> 2; case 5,6,10 -> 4; default -> 8; };
          }
          private static long extend(int t,long bits) {
            return switch(t) {
              case 0 -> 0;
              case 1 -> (byte)bits; case 2 -> bits&255;
              case 3 -> (short)bits; case 4 -> bits&65535;
              case 5 -> (int)bits; case 6,10 -> bits&0xffffffffL;
              default -> bits;
            };
          }
          /** Number of scratch words required per invocation.
           * @return the required scratch word count
           */
          public int scratchWords() {return words;}
          /** Number of declared arguments in this plan.
           * @return the argument arity
           */
          public int arity() {return arity;}

      @CAPTURE_METHODS@
      @WORD_OVERLOADS@
          /** Address, raw arguments and per-invocation scratch belong to the caller.
           * @param address the target function address
           * @param raw the raw argument words
           * @param scratch the caller-owned scratch words
           * @return the encoded result word
           */
          public long call(long address,long[] raw,long[] scratch) {
            if(address==0 || raw.length!=arity || scratch.length<words || raw==scratch)
              throw new IllegalArgumentException("bad dynamic call frame");
            if(!ImageInfo.inImageCode()) return jvmCall(address,raw);
            @WORD_CALL@
            return callFrame(address,raw,scratch);
          }

          private long callFrame(long address,long[] raw,long[] scratch) {
            if(words==0) return extend(result,invokeWords(site,address,raw));
            pack(raw,scratch);
            @DUPLICATE@
            return extend(result,invoke(site,address,scratch));
          }

          @UNROLL@
          private void pack(long[] raw,long[] scratch) {
            // Moves overwrite all used words. Padding must not leak stale scratch contents.
            for(int i=gpUsed;i<GP;i++) scratch[i]=0;
            for(int i=GP+fpUsed;i<REGISTERS;i++) scratch[i]=0;
            for(int i=REGISTERS+stackUsed;i<words;i++) scratch[i]=0;
            for(int i=0;i<moves.length;i++) {
              int move=moves[i], t=move&255, dest=move>>>8&255;
              long value=extend(t,raw[i]);
              if(dest>=REGISTERS) value &= -1L >>> (64-width(t)*8);
              int shift=move>>>16;
              if(shift==0) scratch[dest]=value;
              else scratch[dest] |= value << shift;
            }
          }

          private static MemoryLayout layout(int t) {
            return switch(t) {
              case 1,2 -> ValueLayout.JAVA_BYTE;
              case 3,4 -> ValueLayout.JAVA_SHORT;
              case 5,6 -> ValueLayout.JAVA_INT;
              case 7,8 -> ValueLayout.JAVA_LONG;
              case 9 -> ValueLayout.ADDRESS;
              case 10 -> ValueLayout.JAVA_FLOAT;
              case 11 -> ValueLayout.JAVA_DOUBLE;
              default -> throw invalid();
            };
          }
          // Preserve the natural footprint of stacked narrow parameters on Darwin.
          private static int jvmCarrier(int move) {
            int type=move&255;
            return (move>>>8&255)<REGISTERS && (type==2 || type==4) ? 5 : type;
          }
          private FunctionDescriptor descriptor() {
            var args=new MemoryLayout[moves.length];
            // Apple can pack more byte arguments on the stack than a JVM handle accepts.
            int slots=1; // target address
            for(int i=0;i<args.length;i++) {
              int type=jvmCarrier(moves[i]);
              slots+=type==7 || type==8 || type==11 ? 2 : 1;
              args[i]=layout(type);
            }
            if(slots>254) throw new UnsupportedOperationException("JVM method handle arity limit");
            return result==0 ? FunctionDescriptor.ofVoid(args) : FunctionDescriptor.of(layout(result),args);
          }
          @SuppressWarnings("restricted")
          private MethodHandle handle(int fixed) {
            var descriptor=descriptor();
            var linker=Linker.nativeLinker();
            return fixed==255 ? linker.downcallHandle(descriptor)
                : linker.downcallHandle(descriptor,Linker.Option.firstVariadicArg(fixed));
          }
          /** Cold path for a registered scalar signature. Prefer a typed createDirect for hot sites.
           * @param owner the callback context owning the stub
           * @param target the Java callback target
           * @param sentinel the value returned when the callback throws
           * @return the registered callback handle
           */
          @BOUNDARY@
          @SuppressWarnings("restricted")
          public Callback callback(CallbackContext owner, RawCallback target, long sentinel) {
            if (!callbackEligible) throw new IllegalArgumentException("callback requires a fixed non-leaf plan");
            java.util.Objects.requireNonNull(target);
            var args = new MemoryLayout[moves.length];
            for (int i=0; i<args.length; i++) {
              int t = moves[i]&255;
              if (t==2 || t==4) throw new UnsupportedOperationException("unsigned narrow callback argument");
              args[i] = layout(t);
            }
            // Match the zero-extending adapter in generated typed FFM callbacks.
            var signature = result==0 ? FunctionDescriptor.ofVoid(args)
                : FunctionDescriptor.of(layout(result==2 || result==4 ? 5 : result), args);
            var handle = Adapter.INVOKE.bindTo(new Adapter(this, target, sentinel))
                .asCollector(Object[].class, args.length).asType(signature.toMethodType());
            return owner.register(arena -> Linker.nativeLinker().upcallStub(handle, signature, arena));
          }

          private record Adapter(Plan plan, RawCallback target, long sentinel) {
            static final MethodHandle INVOKE;
            static {
              try {
                INVOKE = java.lang.invoke.MethodHandles.lookup().findVirtual(Adapter.class, "dispatch",
                    java.lang.invoke.MethodType.methodType(Object.class, Object[].class));
              } catch (java.lang.ReflectiveOperationException failure) {
                throw new java.lang.ExceptionInInitializerError(failure);
              }
            }

            private Object dispatch(Object[] args) {
              long value;
              try {
                long[] raw = new long[args.length];
                for (int i=0; i<args.length; i++) raw[i] = bits(plan.moves[i]&255, args[i]);
                value = target.invoke(raw);
              } catch (Throwable failure) {
                value = sentinel;
              }
              int t = plan.result;
              return carrier(t==2 || t==4 ? 5 : t, extend(t, value));
            }
          }

          private static long bits(int type, Object value) {
            return switch(type) {
              case 0 -> 0;
              case 9 -> ((MemorySegment)value).address();
              case 10 -> Integer.toUnsignedLong(Float.floatToRawIntBits((Float)value));
              case 11 -> Double.doubleToRawLongBits((Double)value);
              default -> extend(type,((java.lang.Number)value).longValue());
            };
          }

          private static Object carrier(int type, long bits) {
            return switch(type) {
              case 0 -> null;
              case 1,2 -> (byte)bits;
              case 3,4 -> (short)bits;
              case 5,6 -> (int)bits;
              case 9 -> MemorySegment.ofAddress(bits);
              case 10 -> Float.intBitsToFloat((int)bits);
              case 11 -> Double.longBitsToDouble(bits);
              default -> bits;
            };
          }

          @BOUNDARY@
          private long jvmCall(long address,long[] raw) {
            Object[] args=new Object[raw.length+1];
            args[0]=MemorySegment.ofAddress(address);
            for(int i=0;i<raw.length;i++) {
              long bits=extend(moves[i]&255,raw[i]);
              args[i+1]=carrier(jvmCarrier(moves[i]),bits);
            }
            try {
              return bits(result,jvm.invokeWithArguments(args));
            } catch(RuntimeException|Error ex) {throw ex;}
              catch(Throwable ex) {throw new IllegalStateException(ex);}
          }
        }
      """;
}
