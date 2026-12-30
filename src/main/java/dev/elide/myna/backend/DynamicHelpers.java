// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import java.util.List;
import java.util.StringJoiner;

/** C return carriers that a Java function-pointer prototype cannot describe. */
record DynamicHelpers(
    int abi,
    List<Integer> sizes,
    boolean extended,
    boolean truffle,
    String fingerprint,
    String capture) {
  private static final List<String> RESULTS =
      List.of(
          "void",
          "uint64_t",
          "double",
          "ii",
          "id_pair",
          "di",
          "dd",
          "hfa_f",
          "hfa_d",
          "indirect",
          "long double",
          "hfa_q");

  private boolean supported(int result) {
    return switch (result) {
      case 3 -> abi != 3;
      case 4, 5, 6 -> abi == 0;
      case 7, 8 -> abi == 1 || abi == 2;
      case 10 -> extended && abi <= 1;
      case 11 -> extended && abi == 1;
      default -> true;
    };
  }

  private int registers() {
    // SIMD registers on Linux AArch64 may contain an entire IEEE binary128.
    return switch (abi) {
      case 0 -> 14;
      case 1 -> 24;
      case 2 -> 16;
      default -> 4;
    };
  }

  String generate(StringBuilder source) {
    String symbol = "myna_dc_" + fingerprint.substring(0, 24) + "_";
    StringBuilder c = new StringBuilder(HEADER);
    if (abi == 1)
      c.append(
          """
          static long double quad(uint64_t lo, uint64_t hi) {
            long double result;
            uint64_t words[2] = {lo, hi};
            memcpy(&result, words, sizeof(result));
            return result;
          }
          """);
    else
      c.append(
          "static double fp(uint64_t raw) { double result; memcpy(&result, &raw, 8); return result;"
              + " }\n");
    if (abi == 3)
      c.append(
          """
          #include <winsock2.h>
          #include <windows.h>
          #pragma comment(lib, "Ws2_32.lib")
          """);
    StringBuilder dispatch =
        new StringBuilder(
            """
              private static long helper(int k, boolean leaf, long target, long shape, long out, long[] a) {
                return switch(k) {
            """);
    for (int k : sizes) {
      StringBuilder params = new StringBuilder("long target, long shape, long out");
      StringBuilder call = new StringBuilder("target,shape,out");
      c.append("uint64_t ")
          .append(symbol)
          .append(k)
          .append("(uintptr_t target, uint64_t shape, uintptr_t out");
      for (int i = 0; i < registers() + k; i++) {
        params.append(", long a").append(i);
        call.append(",a[").append(i).append(']');
        c.append(", uint64_t a").append(i);
      }
      c.append(") {\n  switch(shape & 65535) {\n");
      for (int mask = 0; mask < (abi == 3 ? 16 : 1); mask++)
        for (int result = 0; result < RESULTS.size(); result++)
          if (supported(result)) emit(c, k, mask, result);
      c.append("    default: return UINT64_MAX;\n  }\n}\n");
      source
          .append("  @CFunction(\"")
          .append(symbol)
          .append(k)
          .append("\") private static native long invokeHelper")
          .append(k)
          .append("(")
          .append(params)
          .append(");\n");
      dispatch.append("      case ").append(k).append(" -> ");
      if (k == 0 && abi == 3) {
        // Ordinary MDC1 leaf plans retain their explicit K=0 contract on Windows.
        source
            .append("  @CFunction(value=\"")
            .append(symbol)
            .append(k)
            .append(
                "\", transition=CFunction.Transition.NO_TRANSITION) private static native long"
                    + " invokeHelperLeaf(")
            .append(params)
            .append(");\n");
        dispatch.append("leaf ? invokeHelperLeaf(").append(call).append(") : ");
      }
      dispatch.append("invokeHelper").append(k).append("(").append(call).append(");\n");
    }
    source
        .append(dispatch)
        .append(
            """
                  default -> throw new IllegalArgumentException("unsupported K");
                };
              }
            """);
    if (abi == 3 && !capture.equals("none")) windowsCapture(source);
    String direct = "";
    String pair = "";
    if (abi != 3 && sizes.contains(0)) {
      // A register-only integer signature can use its input words as-is. Avoid
      // clearing unused SIMD lanes and routing through a generic result switch.
      int gp = abi == 0 ? 6 : 8;
      var types = new StringJoiner(", ");
      var values = new StringJoiner(", ");
      c.append("void ").append(symbol).append("pair(uintptr_t target, uintptr_t out");
      source
          .append("  @CFunction(\"")
          .append(symbol)
          .append("pair\") private static native void invokePair(long target, long out");
      var args =
          new StringBuilder(
              "if(ImageInfo.inImageCode() && pairWords) { if(raw.length==2)"
                  + " invokePair2(address,raw[0],raw[1],output); else invokePair(address,output");
      for (int i = 0; i < gp; i++) {
        c.append(", uint64_t a").append(i);
        source.append(", long a").append(i);
        args.append(", raw.length>").append(i).append(" ? raw[").append(i).append("] : 0L");
        types.add("uint64_t");
        values.add("a" + i);
      }
      c.append(") {\n  ii value = ((ii (*)(")
          .append(abi == 0 ? "uint64_t, ..." : types.toString())
          .append("))target)(")
          .append(values)
          .append(");\n  memcpy((void *)out, &value, sizeof(value));\n}\n");
      source.append(");\n");
      // Two integer words in and two out fit entirely in registers, including
      // the helper's target and output pointers. SysV still requires the FP count.
      c.append("void ")
          .append(symbol)
          .append("pair2(uintptr_t target, uint64_t a, uint64_t b, uintptr_t out) {\n")
          .append("  ii value = ((ii (*)(")
          .append(abi == 0 ? "uint64_t, ..." : "uint64_t, uint64_t")
          .append("))target)(a, b);\n  memcpy((void *)out, &value, sizeof(value));\n}\n");
      source
          .append("  @CFunction(\"")
          .append(symbol)
          .append(
              "pair2\") private static native void invokePair2(long target, long a, long b, long"
                  + " out);\n");
      pair =
          """
              /** Pass two words and store the returned pair.
               * @param address the target function address
               * @param first the first argument word
               * @param second the second argument word
               * @param output the address of 16 writable bytes
               */
              public void callPair(long address,long first,long second,long output) {
                if(!pairWords || count!=2 || address==0 || output==0)
                  throw new IllegalArgumentException("bad record pair");
                if(ImageInfo.inImageCode()) invokePair2(address,first,second,output);
                else call(address,new long[]{first,second},new long[scratchWords()],output);
              }
          """;
      direct = args.append("); return 0; }").toString();
    }
    source.append(
        PLAN.replace("@SYMBOL@", symbol)
            .replace("@CAPTURE@", capture)
            .replace("@DIRECT@", direct)
            .replace("@PAIR@", pair)
            .replace("@REGISTERS@", Integer.toString(registers()))
            .replace("@SIZES@", String.join(",", sizes.stream().map(String::valueOf).toList()))
            .replace("@EXTENDED@", Boolean.toString(extended))
            .replace(
                "@FINAL@",
                truffle
                    ? "@com.oracle.truffle.api.CompilerDirectives.CompilationFinal(dimensions=1)"
                    : "")
            .replace("@UNROLL@", truffle ? "@com.oracle.truffle.api.nodes.ExplodeLoop" : "")
            .replace(
                "@BOUNDARY@",
                truffle ? "@com.oracle.truffle.api.CompilerDirectives.TruffleBoundary" : ""));
    if (truffle) source.append(NODE);
    return c.toString();
  }

  // Bits 0..31 retain the record convention. A marked call returns its result bits directly
  // and uses out for the caller's error word. Only K=0 can have a no-transition site.
  private void windowsCapture(StringBuilder source) {
    source.append(
        """
          private static long scalarFlags(boolean restore) {
            return (1L << 32) | (restore ? 1L << 33 : 0);
          }
          private static long captureWindows(int k,boolean leaf,long address,long errorAddress,
              boolean restore,int mask,int result,long[] a) {
            long shape=scalarFlags(restore) | (mask<<8) | (result>=10?2:1);
            return switch(k) {
        """);
    for (int k : sizes)
      source
          .append("      case ")
          .append(k)
          .append(" -> ")
          .append(windowsCall(k, -1))
          .append(";\n");
    source.append(
        """
              default -> throw new IllegalArgumentException("unsupported K");
            };
          }
        """);
    for (int n = 0; n <= 12; n++) {
      int k = n <= 4 ? 0 : 8;
      if (!sizes.contains(k)) continue;
      source.append(
          "  private static long captureWindowsWords(boolean leaf,long address,long errorAddress,"
              + "boolean restore");
      for (int i = 0; i < n; i++) source.append(",long p").append(i);
      source
          .append(") {\n    long shape=scalarFlags(restore) | 1;\n    return ")
          .append(windowsCall(k, n))
          .append(";\n  }\n");
    }
  }

  private static String windowsCall(int k, int arity) {
    var args = new StringBuilder("(address,shape,errorAddress");
    for (int i = 0; i < 4 + k; i++) {
      if (arity < 0) args.append(",a.length>").append(i).append("?a[").append(i).append("]:0L");
      else args.append(i < arity ? ",p" + i : ",0L");
    }
    args.append(')');
    return (k == 0 ? "leaf ? invokeHelperLeaf" + args + " : " : "") + "invokeHelper" + k + args;
  }

  private void emit(StringBuilder c, int k, int mask, int result) {
    // Hidden sret consumes positional slot zero on x86, but x8 on ARM.
    int first = result == 9 && (abi == 0 || abi == 3) ? 1 : 0;
    boolean scalar = abi == 3 && !capture.equals("none") && (result == 1 || result == 2);
    var types = new StringJoiner(", ");
    var args = new StringJoiner(", ");
    c.append("    case ").append(mask * 256 + result).append(": {\n      ");
    for (int i = first; i < registers() + k; i++) {
      boolean fp = i < registers() && (abi == 3 ? (mask & 1 << i) != 0 : i >= (abi == 0 ? 6 : 8));
      boolean quad = fp && abi == 1;
      types.add(quad ? "long double" : fp ? "double" : "uint64_t");
      if (scalar && fp) {
        // Complete the bit casts before restoring the thread's error state.
        c.append("double f").append(i).append(" = fp(a").append(i).append(");\n      ");
        args.add("f" + i);
      } else args.add(quad ? "quad(a" + i + ",a" + (i + 1) + ")" : fp ? "fp(a" + i + ")" : "a" + i);
      if (quad) i++;
    }
    // MSVC duplicates each FP value into its GP slot for a variadic prototype,
    // including a named double. SysV uses AL to describe its vector registers.
    String prototype =
        abi == 3 || abi == 0
            ? ((mask & 1 << first) != 0 ? "double" : "uint64_t") + ", ..."
            : types.toString();
    String type = RESULTS.get(result);
    if (scalar) {
      String restore =
          switch (capture) {
            case "errno" -> "errno = prior";
            case "last_error" -> "SetLastError((DWORD)prior)";
            case "wsa" -> "WSASetLastError(prior)";
            default -> throw new IllegalArgumentException(capture);
          };
      c.append("if ((shape >> 32) == 3) {\n")
          .append("        int32_t prior; memcpy(&prior, (const void *)out, sizeof(prior));\n")
          .append("        ")
          .append(restore)
          .append(";\n      }\n      ");
    }
    if (result != 0) c.append(type).append(" value = ");
    c.append("((")
        .append(type)
        .append(" (*)(")
        .append(prototype)
        .append("))target)(")
        .append(args)
        .append(");\n");
    if (scalar) {
      String read =
          switch (capture) {
            case "errno" -> "errno";
            case "last_error" -> "GetLastError()";
            case "wsa" -> "WSAGetLastError()";
            default -> throw new IllegalArgumentException(capture);
          };
      c.append("      if (shape & (UINT64_C(1) << 32)) {\n")
          .append("        uint32_t code = (uint32_t)")
          .append(read)
          .append(";\n")
          .append("        uint64_t bits; memcpy((void *)out, &code, sizeof(code));\n")
          .append("        memcpy(&bits, &value, sizeof(bits)); return bits;\n      }\n");
    }
    c.append("      uint64_t capture = shape >> 24;\n      uint64_t error = ");
    if (abi == 3)
      c.append("capture == 2 ? GetLastError() : capture == 3 ? (uint32_t)WSAGetLastError() : ");
    c.append("capture == 1 ? (uint32_t)errno : 0;\n");
    if (abi == 3 && (result == 1 || result == 2))
      c.append("      if (!out) { uint64_t bits; memcpy(&bits, &value, 8); return bits; }\n");
    if (result != 0)
      c.append(
          "      size_t bytes = (shape >> 16) & 255;\n"
              + "      if (bytes <= sizeof(value)) memcpy((void *)out, &value, bytes);\n");
    c.append("      return error;\n    }\n");
  }

  private static final String HEADER =
      """
      /* Generated Myna MDA1 call carriers. Compile for the module target without LTO. */
      #include <errno.h>
      #include <stdint.h>
      #include <string.h>
      typedef struct { uint64_t a,b; } ii;
      typedef struct { uint64_t a; double b; } id_pair;
      typedef struct { double a; uint64_t b; } di;
      typedef struct { double a,b; } dd;
      typedef struct { float a[4]; } hfa_f;
      typedef struct { double a[4]; } hfa_d;
      typedef struct { long double a[4]; } hfa_q;
      typedef struct { _Alignas(16) unsigned char bytes[64]; } indirect;
      """;

  private static final String NODE =
      """
        /** Truffle node executing a pre-validated aggregate {@link RecordPlan}. */
        public static final class RecordCallNode extends com.oracle.truffle.api.nodes.Node {
          private final RecordPlan plan;
          /** Creates an aggregate dynamic-call node for {@code plan}.
           * @param plan the validated aggregate call plan
           */
          public RecordCallNode(RecordPlan plan) { this.plan=java.util.Objects.requireNonNull(plan); }
          /** Executes {@code plan} against {@code address} and writes aggregate output to {@code output}.
           * @param address the target function address
           * @param raw the input argument words
           * @param scratch the caller-owned scratch words
           * @param output the native output buffer address, or 0 for void
           * @return the captured error code, or 0
           */
          public int execute(long address,long[] raw,long[] scratch,long output) {
            com.oracle.truffle.api.CompilerAsserts.partialEvaluationConstant(plan);
            return plan.call(address,raw,scratch,output);
          }
        }
      """;

  private static final String PLAN =
      """
        /** Fixed-size C values, including by-value aggregates. Always uses a normal transition. */
        public static final class RecordPlan {
          @FINAL@ private final int[] moves;
          private final int k, count;
          private final long shape;
          private final boolean pairWords;
          private final MethodHandle jvm;

          /** Use the lookup of the compiled helper library on the JVM. SVM links the helper directly.
           * @param bytes the encoded MDA1 or MDC1 plan bytes
           * @param lookup the helper symbol lookup for JVM execution
           * @return the validated aggregate plan
           */
          @BOUNDARY@
          public static RecordPlan decode(byte[] bytes, SymbolLookup lookup) {
            return decode(bytes,lookup,"@CAPTURE@");
          }

          /** Decodes an aggregate plan with an explicit error-capture mode.
           * @param bytes the encoded MDA1 or MDC1 plan bytes
           * @param lookup the helper symbol lookup for JVM execution
           * @param capture the error-capture mode ({@code none}, {@code errno}, {@code last_error}, {@code wsa})
           * @return the validated aggregate plan
           */
          @BOUNDARY@
          public static RecordPlan decode(byte[] bytes, SymbolLookup lookup, String capture) {
            byte[] b=bytes.clone();
            return new RecordPlan(b.length>=3 && b[2]=='C' ? scalar(b) : b,lookup,capture);
          }

          // Reuse full MDC1 validation, including variadic promotions, positional
          // masks and Darwin stack packing, then widen Linux ARM SIMD slots.
          private static byte[] scalar(byte[] b) {
            Plan scalar=new Plan(b,false);
            int result=scalar.result;
            b[2]='A';
            b[7]=(byte)(result==0?0:Plan.width(result));
            b[8]=b[6];
            b[6]=(byte)(result==0?0:result>=10?2:1);
            b[10]=0;
            for(int i=0;i<scalar.moves.length;i++) {
              int move=scalar.moves[i], t=move&255, dest=move>>>8&255;
              boolean signed=dest<Plan.GP && (t==1 || t==3 || t==5);
              if(ABI==1 && dest>=Plan.GP) dest+=Math.min(dest-Plan.GP,8);
              int offset=dest*8+(move>>>19);
              int j=12+4*i;
              b[j]=(byte)i;
              b[j+1]=0;
              b[j+2]=(byte)offset;
              b[j+3]=(byte)((offset>>>8)|(Plan.width(t)<<1)|(signed?32:0));
            }
            return b;
          }

          private static IllegalArgumentException invalid() {
            return new IllegalArgumentException("invalid or unsupported MDA1 plan");
          }

          @SuppressWarnings("restricted")
          private RecordPlan(byte[] b, SymbolLookup lookup, String capture) {
            Plan.host();
            if(b.length<12 || b.length%4!=0 || b[0]!='M'||b[1]!='D'||b[2]!='A'||b[3]!=1 ||
                b[4]!=ABI || b[10]!=0 || b[11]!=0) throw invalid();
            k=b[5];
            switch(k) {case @SIZES@ -> {} default -> throw invalid();}
            int result=b[6], width=b[7], mask=b[8];
            boolean supported=switch(result) {
              case 0 -> width==0;
              case 1,2 -> width>0 && width<=8;
              case 3 -> ABI!=3 && width>8 && width<=16;
              case 4,5,6 -> ABI==0 && width>8 && width<=16;
              case 7 -> (ABI==1 || ABI==2) && width>=8 && width<=16 && width%4==0;
              case 8 -> (ABI==1 || ABI==2) && width>=16 && width<=32 && width%8==0;
              case 9 -> width>0 && width<=64;
              case 10 -> @EXTENDED@ && ABI<=1 && width==16;
              case 11 -> @EXTENDED@ && ABI==1 && width>=32 && width<=64 && width%16==0;
              default -> false;
            };
            if(!supported || mask<0 || mask>(ABI==3?15:0)) throw invalid();
            int error=switch(capture) {
              case "none" -> 0;
              case "errno" -> 1;
              case "last_error" -> 2;
              case "wsa" -> 3;
              default -> throw invalid();
            };
            if(error>1 && ABI!=3) throw invalid();
            shape=result | mask<<8 | width<<16 | error<<24;
            count=b[9]&255;
            moves=new int[(b.length-12)/4];
            boolean direct=k==0 && result==3 && width==16 &&
                error==0 && count<=Plan.GP && moves.length==count;
            long[] used=new long[@REGISTERS@+k];
            for(int i=0;i<moves.length;i++) {
              int j=12+4*i, src=b[j]&255, offset=b[j+1], dest=(b[j+2]&255)|((b[j+3]&1)<<8);
              int length=(b[j+3]>>>1)&15;
              boolean sign=(b[j+3]&32)!=0;
              int shift=dest%8, word=dest/8;
              if(src>=count || offset<0 || length==0 || offset+length>8 || shift+length>8 ||
                  word>=used.length || (b[j+3]&192)!=0 || (sign && shift!=0)) throw invalid();
              long occupied=sign?-1L:(-1L >>> (64-length*8)) << (shift*8);
              if((used[word]&occupied)!=0) throw invalid();
              used[word]|=occupied;
              direct &= src==i && dest==8*i && length==8;
              moves[i]=src | offset<<8 | word<<12 | shift<<18 | length<<21 | (sign?1<<25:0);
            }
            pairWords=direct;
            if(ImageInfo.inImageCode()) {
              jvm=null;
            } else {
              MemoryLayout[] layouts=new MemoryLayout[3+scratchWords()];
              java.util.Arrays.fill(layouts,ValueLayout.JAVA_LONG);
              jvm=Linker.nativeLinker().downcallHandle(lookup.find("@SYMBOL@"+k).orElseThrow(),
                  FunctionDescriptor.of(ValueLayout.JAVA_LONG,layouts));
            }
          }

          /** Number of input words read from {@code raw}.
           * @return the input word count
           */
          public int inputWords() { return count; }
          /** Number of scratch words required per invocation.
           * @return the scratch word count
           */
          public int scratchWords() { return ImageInfo.inImageCode() && pairWords?0:@REGISTERS@+k; }
          /** Byte size written to {@code output}.
           * @return the result size in bytes
           */
          public int resultBytes() { return (int)(shape>>>16)&255; }

      @PAIR@
          /** Return the captured error code. The caller owns aligned indirect copies and output storage.
           * @param address the target function address
           * @param raw the input argument words
           * @param scratch the caller-owned scratch words
           * @param output the native output buffer address, or 0 when {@link #resultBytes()} is 0
           * @return the captured error code, or 0
           */
          @UNROLL@
          public int call(long address,long[] raw,long[] scratch,long output) {
            if(address==0 || raw==scratch || raw.length!=count || scratch.length<scratchWords()
                || (output==0 && resultBytes()!=0)) throw new IllegalArgumentException("bad record frame");
            @DIRECT@
            for(int i=0;i<scratchWords();i++) scratch[i]=0;
            for(int i=0;i<moves.length;i++) {
              int m=moves[i], bits=((m>>>21)&15)*8;
              long value=raw[m&255]>>>(((m>>>8)&7)*8);
              value<<=64-bits;
              value=m>=1<<25 ? value>>(64-bits) : value>>>(64-bits);
              scratch[(m>>>12)&63]|=value<<(((m>>>18)&7)*8);
            }
            if(!ImageInfo.inImageCode()) return jvmCall(address,output,scratch);
            return (int)helper(k,false,address,shape,output,scratch);
          }

          @BOUNDARY@
          private int jvmCall(long address,long out,long[] a) {
            Object[] args=new Object[3+scratchWords()];
            args[0]=address; args[1]=shape; args[2]=out;
            for(int i=0;i<scratchWords();i++) args[i+3]=a[i];
            try {return (int)(long)jvm.invokeWithArguments(args);}
            catch(RuntimeException|Error ex) {throw ex;}
            catch(Throwable ex) {throw new IllegalStateException(ex);}
          }
        }
      """;
}
