// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import dev.elide.myna.model.Seam;
import dev.elide.myna.serialize.SeamJson;
import java.util.*;
import javax.lang.model.SourceVersion;

/** Build-time call sites for MDC1 scalar plans. No entry address is captured by the image. */
public final class DynamicCalls {
  private final String name;
  private final String target;
  private final String pkg;
  private final String api;
  private final int abi;
  private final List<Integer> sizes;
  private final boolean truffle;

  private DynamicCalls(String name, Map<String, String> options, List<Integer> sizes) {
    this.name = name;
    target = options.getOrDefault("target", "");
    api = options.getOrDefault("java_class", "");
    pkg = options.getOrDefault("java_package", "");
    truffle = options.getOrDefault("truffle_cells", "false").equals("true");
    if (!SourceVersion.isName(pkg)
        || !simple(name)
        || !simple(api)
        || api.matches(
            "Math|java|com|record|yield|var|sealed|permits|Plan|Site[0-9]+|SuppressWarnings|Object|Long|Integer|Double|Float|String|System|Node|Arrays|DynCallNode|CFunctionPointer|CFunction|InvokeCFunctionPointer|WordFactory|ImageInfo|MethodHandle|Linker|MemorySegment|MemoryLayout|ValueLayout|FunctionDescriptor|IllegalArgumentException|IllegalStateException|UnsupportedOperationException|Throwable|RuntimeException|Error|AssertionError"))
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
          || !Set.of("abi", "target", "kind", "java_package", "java_class", "truffle_cells")
              .contains(part[0])
          || opts.put(part[0], part[1]) != null)
        throw new IllegalArgumentException("unknown or duplicate dyncall option: " + header[i]);
    }
    override.ifPresent(t -> opts.put("target", t));
    String[] stack = lines.hasNext() ? lines.next().split("\\s+") : new String[0];
    if (stack.length < 2
        || !stack[0].equals("stack_words")
        || !lines.hasNext()
        || !lines.next().equals("end")
        || lines.hasNext())
      throw new IllegalArgumentException("dyncall expects stack_words followed by end");
    var sizes = new ArrayList<Integer>();
    for (int i = 1; i < stack.length; i++) {
      int k = Integer.parseInt(stack[i]);
      if (!Set.of(0, 8, 32).contains(k) || (!sizes.isEmpty() && sizes.getLast() >= k))
        throw new IllegalArgumentException("stack_words must be an increasing subset of 0 8 32");
      sizes.add(k);
    }
    return Optional.of(new DynamicCalls(header[1], opts, sizes));
  }

  public String name() {
    return name;
  }

  private String json() {
    return """
    {"kind":"dyncall","abi":1,"generatorVersion":"%s","name":"%s","target":"%s","java_package":"%s","java_class":"%s","truffle_cells":%s,"stack_words":%s}
    """
        .formatted(Seam.VERSION, name, target, pkg, api, truffle, sizes);
  }

  public String fingerprint() {
    return SeamJson.fingerprintOf(json());
  }

  public Map<String, String> generate() {
    var out = new TreeMap<String, String>();
    out.put("seam.json", json());
    out.put("seam.abi", fingerprint() + "\n");
    var source = new StringBuilder("package " + pkg + ";\n").append(IMPORTS);
    source.append("public final class ").append(api).append(" {\n");
    source
        .append("  public static final String ABI_FINGERPRINT = \"")
        .append(fingerprint())
        .append("\";\n");
    source.append("  private static final int ABI = ").append(abi).append(";\n");
    String options = String.join(", ", sizes.stream().map(String::valueOf).toList());
    source.append(
        PLAN.replace("@SIZES@", options)
            .replace(
                "@FINAL@",
                truffle
                    ? "@com.oracle.truffle.api.CompilerDirectives.CompilationFinal(dimensions=1)"
                    : "")
            .replace(
                "@BOUNDARY@",
                truffle ? "@com.oracle.truffle.api.CompilerDirectives.TruffleBoundary" : "")
            .replace("@UNROLL@", truffle ? "@com.oracle.truffle.api.nodes.ExplodeLoop" : ""));
    if (truffle) {
      source.append(NODE);
      out.put(
          "META-INF/native-image/" + pkg + "." + api + "/native-image.properties",
          "Args = --initialize-at-build-time="
              + pkg
              + "."
              + api
              + ","
              + pkg
              + "."
              + api
              + "$Plan,"
              + pkg
              + "."
              + api
              + "$DynCallNode\n");
    }
    var dispatch = dispatcher("invoke");
    var words = dispatcher("invokeWords");
    for (int mask = 0; mask < (abi == 3 ? 16 : 1); mask++)
      for (int size : sizes)
        for (int fp = 0; fp < 2; fp++)
          for (int leaf = 0; leaf <= (size == 0 ? 1 : 0); leaf++)
            site(source, dispatch, words, mask, size, fp == 1, leaf == 1);
    for (var method : List.of(dispatch, words)) {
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

  private static StringBuilder dispatcher(String name) {
    return new StringBuilder(
        "  private static long "
            + name
            + "(int site, long address, long[] a) {\n"
            + "    return switch (site) {\n");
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
    code.append("  interface Site")
        .append(key)
        .append(" extends CFunctionPointer {\n    @InvokeCFunctionPointer")
        .append(leaf ? "(transition = CFunction.Transition.NO_TRANSITION)" : "")
        .append("\n    ")
        .append(fp ? "double" : "long")
        .append(" call(")
        .append(params)
        .append(");\n  }\n");
    addCase(dispatch, key, fp, args);
    if (mask == 0) addCase(words, key, fp, direct);
  }

  private static void addCase(StringBuilder dispatch, int key, boolean fp, StringJoiner args) {
    String call = "((Site" + key + ") WordFactory.pointer(address)).call(" + args + ")";
    dispatch
        .append("      case ")
        .append(key)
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

  private static final String NODE =
      """
        public static final class DynCallNode extends com.oracle.truffle.api.nodes.Node {
          private final Plan plan;
          public DynCallNode(Plan plan) { this.plan = java.util.Objects.requireNonNull(plan); }
          public long execute(long address, long[] raw, long[] scratch) {
            com.oracle.truffle.api.CompilerAsserts.partialEvaluationConstant(plan);
            return plan.call(address, raw, scratch);
          }
        }
      """;
  private static final String PLAN =
      """
        /** A trusted native signature, validated once. Values are raw bits in declaration order. */
        public static final class Plan {
          private static final int GP = ABI == 0 ? 6 : ABI == 3 ? 4 : 8;
          private static final int REGISTERS = ABI == 3 ? 4 : GP + 8;
          @FINAL@ private final int[] moves;
          private final int result, words, site;
          private final int gpUsed, fpUsed, stackUsed;
          private final MethodHandle jvm;

          /** Use a normal native transition, including for calls which can block or call Java. */
          @BOUNDARY@
          public static Plan decode(byte[] descriptor) { return new Plan(descriptor.clone(), false); }

          /** Caller guarantees bounded, short, nonblocking execution without re-entry or safepoints. */
          @BOUNDARY@
          public static Plan boundedLeaf(byte[] descriptor) { return new Plan(descriptor.clone(), true); }

          private Plan(byte[] bytes, boolean leaf) {
            if (bytes.length < 12 || bytes[0]!='M' || bytes[1]!='D' || bytes[2]!='C' || bytes[3]!=1
                || bytes[4]!=ABI || bytes[11]!=0) throw invalid();
            int k = bytes[5], fixed = bytes[8]&255, count = bytes[9]&255;
            result = bytes[10];
            if (bytes.length != 12 + 4*count || result < 0 || result > 11 ||
                fixed == 0 || (fixed != 255 && fixed > count) || (leaf && k!=0)) throw invalid();
            switch (k) { case @SIZES@ -> {} default -> throw invalid(); }
            int gp=0, fp=0, stack=0, mask=0;
            boolean direct=true;
            moves=new int[count];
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
              if (bytes[j+1]!=bank || (bytes[j+2]&255)!=index) throw invalid();
              // Word-sized GP arguments already occupy their final order in the input array.
              // Apple variadic tails may leave a gap between the last GP argument and the stack.
              direct &= t>=7 && t<=9 && destination==(i<GP ? i : REGISTERS+i-GP);
              moves[i]=t | destination<<8 | shift<<16;
            }
            if(stack>256 || (stack==0?0:stack<=64?8:32)!=k || mask!=bytes[6]
                || bytes[7]!=(fixed==255?0:mask)) throw invalid();
            if(ImageInfo.inImageCode() && bytes[7]!=0)
              throw new UnsupportedOperationException("Windows variadic FP requires duplicate register adapter");
            String arch=System.getProperty("os.arch"), os=System.getProperty("os.name");
            boolean arm=arch.equals("aarch64") || arch.equals("arm64");
            boolean x64=arch.equals("amd64") || arch.equals("x86_64");
            if(!(switch(ABI) {
              case 0 -> x64 && os.equals("Linux");
              case 1 -> arm && os.equals("Linux");
              case 2 -> arm && os.equals("Mac OS X");
              default -> x64 && os.startsWith("Windows");
            })) throw new IllegalArgumentException("wrong host for generated call sites");
            site=(mask*33+k)*4+(result>=10?2:0)+(leaf?1:0);
            words=direct?0:REGISTERS+k;
            gpUsed=ABI==3?Math.min(count,4):gp;
            fpUsed=fp;
            stackUsed=(stack+7)>>>3;
            jvm=ImageInfo.inImageCode()?null:handle(fixed);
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
          public int scratchWords() {return words;}
          public int arity() {return moves.length;}

          /** Address, raw arguments and per-invocation scratch belong to the caller. */
          @UNROLL@
          public long call(long address,long[] raw,long[] scratch) {
            if(address==0 || raw.length!=moves.length || scratch.length<words || raw==scratch)
              throw new IllegalArgumentException("bad dynamic call frame");
            if(!ImageInfo.inImageCode()) return jvmCall(address,raw);
            if(words==0) return extend(result,invokeWords(site,address,raw));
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
            return extend(result,invoke(site,address,scratch));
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
          @SuppressWarnings("restricted")
          private MethodHandle handle(int fixed) {
            var args=new MemoryLayout[moves.length];
            // Apple can pack more byte arguments on the stack than a JVM handle accepts.
            int slots=1; // target address
            for(int i=0;i<args.length;i++) {
              int type=jvmCarrier(moves[i]);
              slots+=type==7 || type==8 || type==11 ? 2 : 1;
              args[i]=layout(type);
            }
            if(slots>254) throw new UnsupportedOperationException("JVM method handle arity limit");
            var descriptor=result==0 ? FunctionDescriptor.ofVoid(args) : FunctionDescriptor.of(layout(result),args);
            var linker=Linker.nativeLinker();
            return fixed==255 ? linker.downcallHandle(descriptor)
                : linker.downcallHandle(descriptor,Linker.Option.firstVariadicArg(fixed));
          }
          @BOUNDARY@
          private long jvmCall(long address,long[] raw) {
            Object[] args=new Object[raw.length+1];
            args[0]=MemorySegment.ofAddress(address);
            for(int i=0;i<raw.length;i++) {
              long bits=extend(moves[i]&255,raw[i]);
              args[i+1]=switch(jvmCarrier(moves[i])) {
                case 1,2 -> (byte)bits;
                case 3,4 -> (short)bits;
                case 5,6 -> (int)bits;
                case 9 -> MemorySegment.ofAddress(bits);
                case 10 -> Float.intBitsToFloat((int)bits);
                case 11 -> Double.longBitsToDouble(bits);
                default -> bits;
              };
            }
            try {
              Object value=jvm.invokeWithArguments(args);
              return switch(result) {
                case 0 -> 0;
                case 9 -> ((MemorySegment)value).address();
                case 10 -> Integer.toUnsignedLong(Float.floatToRawIntBits((Float)value));
                case 11 -> Double.doubleToRawLongBits((Double)value);
                default -> extend(result,((java.lang.Number)value).longValue());
              };
            } catch(RuntimeException|Error ex) {throw ex;}
              catch(Throwable ex) {throw new IllegalStateException(ex);}
          }
        }
      """;
}
