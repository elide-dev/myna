// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.backend;

import java.util.List;
import java.util.StringJoiner;

/** Scalar call-state adapters for the error source selected by a dyncall module. */
record DynamicCapture(int abi, List<Integer> sizes, String capture, int gp) {
  static final String BUILDER_EXPORT =
      "JavaArgs ="
          + " --add-exports=org.graalvm.nativeimage.builder/com.oracle.svm.core.nodes=ALL-UNNAMED"
          + " --add-exports=org.graalvm.nativeimage.guest.staging/com.oracle.svm.guest.staging.core.threadlocal=ALL-UNNAMED\n";

  String methods() {
    var code = new StringBuilder();
    String source =
        switch (capture) {
          case "wsa" -> "WSAGetLastError";
          case "last_error" -> "GetLastError";
          default -> "errno";
        };
    String errno =
        switch (abi) {
          case 2 -> "__error";
          case 3 -> "_errno";
          default -> "__errno_location";
        };
    code.append(API.replace("@CALL@", abi == 3 ? WINDOWS : posix(errno)));
    code.append(JVM.replace("@SOURCE@", source).replace("@SETTER@", setter(errno)));
    return code.toString();
  }

  private static final String API =
      """
          @com.oracle.svm.shared.AlwaysInline("Validate the error cell before dispatch")
          private static void checkError(long address) {
            if(address==0 || (address&3)!=0) throw new IllegalArgumentException("bad error address");
          }

          // Exact sites encode 4096 + 2*arity + leaf and never need scratch words.
          // All other sites are below 4096, so the signed shift cannot match a length.
          private boolean checkCaptureFrame(long address,long[] raw,long[] scratch) {
            if(address==0 || raw==scratch) throw new IllegalArgumentException("bad dynamic call frame");
            if(((site-4096)>>1)==raw.length && scratch!=null) return true;
            if(raw.length!=arity || scratch.length<words) throw new IllegalArgumentException("bad dynamic call frame");
            return false;
          }

          /** Invoke and save the module's native error state in a caller-owned int.
           * @param address the target function address
           * @param errorAddress aligned native address of four writable bytes live throughout the call
           * @param restore also read that int to seed the native error before the call
           * @param raw the raw argument words
           * @param scratch the caller-owned scratch words
           * @return the encoded result word
           */
          public long callCaptured(long address,long errorAddress,boolean restore,long[] raw,long[] scratch) {
            boolean exact=checkCaptureFrame(address,raw,scratch);
            checkError(errorAddress);
            if(!ImageInfo.inImageCode()) return jvmCaptured(address,errorAddress,restore,raw);
            @CALL@
      """;

  private static final String WINDOWS =
      """
            int k=exact ? (arity<=GP?0:8) : (site/4)%33;
            if(words!=0) pack(raw,scratch);
            return extend(result,captureWindows(k,(site&1)!=0,address,errorAddress,restore,
                exact?0:site/4/33,result,words==0?raw:scratch));
          }
      """;

  private String posix(String errno) {
    var code = new StringBuilder();
    var stubs = new StringBuilder();
    // A validated exact plan already checked raw.length against arity. Switching
    // on that length proves all the loads in bounds, including spilled arguments.
    if (sizes.contains(0) || sizes.contains(8)) {
      code.append("if(exact) return capturedWords(address,errorAddress,restore,raw);\n");
      var words =
          new StringBuilder(
              """
                private long capturedWords(long address,long errorAddress,boolean restore,long[] raw) {
                  return switch(raw.length) {
              """);
      var args = new StringJoiner(",");
      for (int n = 0; n <= gp + 8; n++) {
        if (n > 0) args.add("raw[" + (n - 1) + "]");
        if (!sizes.contains(n <= gp ? 0 : 8)) continue;
        int key = 4096 + 2 * n;
        stub(stubs, key, n, -1, false);
        words.append("        case ").append(n).append(" -> ");
        if (n <= gp)
          words
              .append("(site&1)!=0 ? ")
              .append(invocation(key, true, args.toString()))
              .append(" : ");
        words.append(invocation(key, false, args.toString())).append(";\n");
      }
      endSwitch(words);
      stubs.append(words).append("    }\n");
    }
    code.append(
        """
            return capturedFrame(address,errorAddress,restore,raw,scratch);
          }

          private long capturedFrame(long address,long errorAddress,boolean restore,long[] raw,long[] scratch) {
            if(words!=0) pack(raw,scratch);
            long[] a=words==0?raw:scratch;
            long bits=switch(site) {
        """);
    for (int size : sizes) {
      int registers = gp + 8;
      var args = new StringBuilder();
      for (int i = 0; i < registers + size; i++) {
        int index = i >= registers ? i - 8 : i;
        args.append(",words==0?");
        if (i >= gp && i < registers) {
          args.append("0d:Double.longBitsToDouble(a[").append(i).append("])");
        } else {
          args.append("(a.length>")
              .append(index)
              .append("?a[")
              .append(index)
              .append("]:0L):a[")
              .append(i)
              .append("]");
        }
      }
      for (int fp = 0; fp < 2; fp++) {
        int key = 4 * size + 2 * fp;
        stub(stubs, key, registers + size, gp, fp == 1);
        dispatch(code, key, fp == 1, args.toString(), size == 0);
      }
    }
    endSwitch(code);
    code.append(
        """
            return extend(result,bits);
          }

          @CFunction(value="@ERRNO@", transition=CFunction.Transition.NO_TRANSITION)
          private static native org.graalvm.nativeimage.c.type.CIntPointer errnoLocation();

          // Only the slot descriptor is created at build time. An IsolateThread belongs
          // to a platform thread, so a remounted virtual thread uses its current carrier.
          private static final class ErrnoCache {
            static final com.oracle.svm.guest.staging.core.threadlocal.FastThreadLocalWord<
                org.graalvm.nativeimage.c.type.CIntPointer> SLOT =
                com.oracle.svm.guest.staging.core.threadlocal.FastThreadLocalFactory.createWord("Myna errno " + ABI_FINGERPRINT);
          }

          @com.oracle.svm.shared.AlwaysInline("Load the current carrier's errno address")
          @com.oracle.svm.shared.Uninterruptible(reason="Called inside native interval", callerMustBe=true)
          private static org.graalvm.nativeimage.c.type.CIntPointer localError() {
            var local=ErrnoCache.SLOT.get();
            if(local.isNull()) {
              local=errnoLocation();
              ErrnoCache.SLOT.set(local);
            }
            return local;
          }
        """
            .replace("@ERRNO@", errno));
    return code.append(stubs).toString();
  }

  private static void endSwitch(StringBuilder code) {
    code.append(
        "        default -> throw new IllegalArgumentException(\"unknown call site\");\n"
            + "      };\n");
  }

  private static void dispatch(
      StringBuilder code, int key, boolean fp, String args, boolean hasLeaf) {
    for (int i = 0; i <= (hasLeaf ? 1 : 0); i++) {
      String call = invocation(key, i == 1, args.isEmpty() ? args : args.substring(1));
      code.append("        case ")
          .append(key + i)
          .append(" -> ")
          .append(fp ? "Double.doubleToRawLongBits(" + call + ")" : call)
          .append(";\n");
    }
  }

  // Keep native arguments first, in their ABI registers across the transition.
  static String invocation(int key, boolean leaf, String args) {
    return (leaf ? "inside" : "transition")
        + key
        + "("
        + (args.isEmpty() ? "" : args + ",")
        + "address,errorAddress,restore)";
  }

  // Match SVM NFI's transition shape. No managed references, array loads, boxing,
  // class initialization or safepoints are legal in the native interval. The inner
  // call is shared with a leaf only when the descriptor explicitly permits it.
  private static void stub(StringBuilder out, int key, int count, int fpStart, boolean fp) {
    var params = new StringJoiner(",");
    var args = new StringJoiner(",");
    for (int i = 0; i < count; i++) {
      boolean floating = fpStart >= 0 && i >= fpStart && i < fpStart + 8;
      params.add((floating ? "double " : "long ") + "p" + i);
      args.add("p" + i);
    }
    out.append(
        STUB.replace("@KEY@", String.valueOf(key))
            .replace("@TYPE@", fp ? "double" : "long")
            .replace("@FORMALS@", params.toString())
            .replace("@ARGS@", args.toString())
            .replace("@SEP@", count > 0 ? "," : ""));
  }

  private static final String STUB =
      """
          private interface Native@KEY@ extends CFunctionPointer {
            @InvokeCFunctionPointer(transition=CFunction.Transition.NO_TRANSITION)
            @com.oracle.svm.shared.Uninterruptible(reason="Already in native or explicit bounded leaf")
            @TYPE@ call(@FORMALS@);
          }

          @BOUNDARY@
          @com.oracle.svm.shared.NeverInline("Keep exception handlers outside the native transition")
          private static @TYPE@ transition@KEY@(@FORMALS@@SEP@long target,long error,boolean restore) {
            com.oracle.svm.core.nodes.CFunctionPrologueNode.cFunctionPrologue(
                com.oracle.svm.core.thread.VMThreads.StatusSupport.STATUS_IN_NATIVE);
            @TYPE@ value=inside@KEY@(@ARGS@@SEP@target,error,restore);
            com.oracle.svm.core.nodes.CFunctionEpilogueNode.cFunctionEpilogue(
                com.oracle.svm.core.thread.VMThreads.StatusSupport.STATUS_IN_NATIVE);
            return value;
          }

          @com.oracle.svm.shared.NeverInline("SVM requires exactly one invoke inside a native transition")
          @com.oracle.svm.shared.Uninterruptible(reason="Preserve errno across the call without a safepoint")
          private static @TYPE@ inside@KEY@(@FORMALS@@SEP@long target,long error,boolean restore) {
            org.graalvm.nativeimage.c.type.CIntPointer cell=WordFactory.pointer(error);
            var local=localError();
            if(restore) local.write(cell.read());
            @TYPE@ value=((Native@KEY@)WordFactory.pointer(target)).call(@ARGS@);
            cell.write(local.read());
            return value;
          }
      """;

  private String setter(String errno) {
    String lookup =
        abi != 3
            ? "Linker.nativeLinker().defaultLookup()"
            : "SymbolLookup.libraryLookup(\""
                + switch (capture) {
                  case "wsa" -> "Ws2_32.dll";
                  case "last_error" -> "Kernel32.dll";
                  default -> "ucrtbase.dll";
                }
                + "\",Arena.global())";
    boolean posix = capture.equals("errno");
    String symbol = posix ? errno : capture.equals("wsa") ? "WSASetLastError" : "SetLastError";
    String signature = posix ? "of(ValueLayout.ADDRESS)" : "ofVoid(ValueLayout.JAVA_INT)";
    return """
        private static final MethodHandle SET=Linker.nativeLinker().downcallHandle(
            %s.find("%s").orElseThrow(), FunctionDescriptor.%s,Linker.Option.critical(false));
        private static MemorySegment seed(MemorySegment state) throws Throwable {
          int value=state.get(ValueLayout.JAVA_INT,OFFSET);
          %s
          return state;
        }
    """
        .formatted(
            lookup,
            symbol,
            signature,
            posix
                ? "((MemorySegment)SET.invokeExact()).reinterpret(4).set(ValueLayout.JAVA_INT,0,value);"
                : "SET.invokeExact(value);");
  }

  private static final String JVM =
      """
          private final int jvmFixed;
          private volatile JvmState jvmState;

          // Only the first captured JVM invocation needs a capture-enabled handle.
          private synchronized JvmState initJvmState() {
            if(jvmState==null) jvmState=new JvmState(descriptor(),jvmFixed,(site&1)!=0);
            return jvmState;
          }

          @SuppressWarnings("restricted")
          private static final class JvmState {
            static final MemoryLayout LAYOUT=Linker.Option.captureStateLayout();
            static final long OFFSET=LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("@SOURCE@"));
            @SETTER@
            final MethodHandle save, restore;
            JvmState(FunctionDescriptor signature,int fixed,boolean leaf) {
              var options=new java.util.ArrayList<Linker.Option>();
              if(fixed!=255) options.add(Linker.Option.firstVariadicArg(fixed));
              if(leaf) options.add(Linker.Option.critical(false));
              options.add(Linker.Option.captureCallState("@SOURCE@"));
              save=Linker.nativeLinker().downcallHandle(signature,options.toArray(Linker.Option[]::new));
              try {
                var seed=java.lang.invoke.MethodHandles.lookup().findStatic(JvmState.class,"seed",
                    java.lang.invoke.MethodType.methodType(MemorySegment.class,MemorySegment.class));
                restore=java.lang.invoke.MethodHandles.filterArguments(save,1,seed);
              } catch(java.lang.ReflectiveOperationException failure) {
                throw new java.lang.ExceptionInInitializerError(failure);
              }
            }
          }

          @BOUNDARY@
          @SuppressWarnings("restricted")
          private long jvmCaptured(long address,long error,boolean restore,long[] raw) {
            var handles=jvmState;
            if(handles==null) handles=initJvmState();
            MemorySegment cell=MemorySegment.ofAddress(error).reinterpret(4);
            try(var arena=JvmState.LAYOUT.byteSize()==4 ? null : Arena.ofConfined()) {
              // Windows has a multi-field layout. The caller owns a single int.
              MemorySegment state=arena==null?cell:arena.allocate(JvmState.LAYOUT);
              if(restore && state!=cell) state.set(ValueLayout.JAVA_INT,JvmState.OFFSET,cell.get(ValueLayout.JAVA_INT,0));
              Object[] args=new Object[raw.length+2];
              args[0]=MemorySegment.ofAddress(address);
              args[1]=state;
              for(int i=0;i<raw.length;i++)
                args[i+2]=carrier(jvmCarrier(moves[i]),extend(moves[i]&255,raw[i]));
              Object value=(restore?handles.restore:handles.save).invokeWithArguments(args);
              if(state!=cell) cell.set(ValueLayout.JAVA_INT,0,state.get(ValueLayout.JAVA_INT,JvmState.OFFSET));
              return bits(result,value);
            } catch(RuntimeException|Error ex) {throw ex;}
              catch(Throwable ex) {throw new IllegalStateException(ex);}
          }
      """;
}
