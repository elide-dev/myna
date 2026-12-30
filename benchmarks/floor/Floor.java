// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package bench;
import org.graalvm.nativeimage.c.function.CFunction;
import com.oracle.svm.shared.Uninterruptible;
import example.leaf.LongLeaf;
import example.leaf.LeafBindings;

/** Bounded uninterruptible caller experiments remain separate from the portable generated API. */
public final class Floor {
  @CFunction(value="myna_bench_leaf", transition=CFunction.Transition.NO_TRANSITION)
  static native long leaf(long value);
  @Uninterruptible(reason="Fixed 4-call batch of explicit bounded native leaves")
  static long javaBatch4(Generated.leaf_Leaf fn, long x) { for(int i=0;i<4;i++) x=fn.invoke(x); return x; }
  @Uninterruptible(reason="Fixed 16-call batch of explicit bounded native leaves")
  static long javaBatch16(Generated.leaf_Leaf fn, long x) { for(int i=0;i<16;i++) x=fn.invoke(x); return x; }
  @Uninterruptible(reason="Fixed 64-call batch of explicit bounded native leaves")
  static long javaBatch64(Generated.leaf_Leaf fn, long x) { for(int i=0;i<64;i++) x=fn.invoke(x); return x; }
  @Uninterruptible(reason="Fixed 256-call batch of explicit bounded native leaves")
  static long javaBatch256(Generated.leaf_Leaf fn, long x) { for(int i=0;i<256;i++) x=fn.invoke(x); return x; }
  static LongLeaf pointer;
  static Generated.leaf_Leaf defaultPointer;
  @CFunction("myna_bench_identity_address") static native LongLeaf identityAddress();
  @CFunction(value="myna_bench_identity", transition=CFunction.Transition.NO_TRANSITION)
  static native long identity(long value);
  @CFunction("myna_bench_leaf") static native long normal(long value);
  @CFunction("myna_bench_spill_address") static native long spillAddress();
  @CFunction("myna_bench_spill")
  static native long spill(long a,long b,long c,long d,long e,long f,long g,long h,long x);

  // Prepare the runtime signature, address and caller-owned arrays outside the timed loop.
  static Measure.Loop dynamic(boolean stack, boolean leaf, boolean words) {
    int abi = System.getProperty("os.name").equals("Mac OS X") ? 2
        : System.getProperty("os.arch").equals("aarch64") ? 1 : 0;
    int gp = abi == 0 ? 6 : 8;
    int count = stack ? 9 : 1;
    byte[] plan = new byte[12 + 4*count];
    byte[] header = {'M','D','C',1,(byte)abi,(byte)(stack?8:0),0,0,-1,(byte)count,7,0};
    System.arraycopy(header,0,plan,0,12);
    for (int i=0;i<count;i++) {
      plan[12+4*i] = 7;
      plan[13+4*i] = (byte)(i<gp?0:3);
      plan[14+4*i] = (byte)(i<gp?i:8*(i-gp));
    }
    Dynamic.Plan prepared = leaf ? Dynamic.Plan.boundedLeaf(plan) : Dynamic.Plan.decode(plan);
    long address = stack ? spillAddress() : pointer.rawValue();
    if (words && stack) return (n,x) -> {
      for (int i=0;i<n;i++) x=prepared.callWords(address,0,0,0,0,0,0,0,0,x);
      return x;
    };
    if (words) return (n,x) -> {
      for (int i=0;i<n;i++) x=prepared.callWords(address,x);
      return x;
    };
    long[] arguments = new long[count], scratch = new long[prepared.scratchWords()];
    return (n,x) -> {
      for (int i=0;i<n;i++) {
        arguments[count-1]=x;
        x=prepared.call(address,arguments,scratch);
      }
      return x;
    };
  }

  @CFunction("myna_bench_errno_address") static native long errnoAddress();

  static void errno(String name, int count) throws Throwable {
    byte[] bytes=Dynamic.Plan.encode(Dynamic.Scalar.I64,Dynamic.Scalar.I64);
    var plan=name.contains("-leaf") ? Dynamic.Plan.boundedLeaf(bytes) : Dynamic.Plan.decode(bytes);
    long address=errnoAddress();
    boolean capture=!name.endsWith("-control");
    try(var arena=java.lang.foreign.Arena.ofConfined()) {
      var error=arena.allocate(java.lang.foreign.ValueLayout.JAVA_INT);
      long errorAddress=error.address();
      Measure.Loop loop;
      if (name.startsWith("words-")) {
        loop=capture ? (n,x)-> {
          for(int i=0;i<n;i++) x=plan.callWordsCaptured(address,errorAddress,true,x);
          return x;
        } : (n,x)-> {
          for(int i=0;i<n;i++) x=plan.callWords(address,x);
          return x;
        };
      } else {
        long[] raw=new long[1], scratch=new long[plan.scratchWords()];
        loop=capture ? (n,x)-> {
          for(int i=0;i<n;i++) {
            raw[0]=x;
            x=plan.callCaptured(address,errorAddress,true,raw,scratch);
          }
          return x;
        } : (n,x)-> {
          for(int i=0;i<n;i++) {
            raw[0]=x;
            x=plan.call(address,raw,scratch);
          }
          return x;
        };
      }
      FloorMeasure.run(name,count,loop,capture ? error : null);
    }
  }

  @CFunction("myna_bench_pair_address") static native long pairAddress();
  @CFunction("myna_bench_pair_manual")
  static native void manualPair(long address, long value, long check, long output);

  static void struct16(String name, int count) throws Throwable {
    int abi = System.getProperty("os.name").equals("Mac OS X") ? 2
        : System.getProperty("os.arch").equals("aarch64") ? 1 : 0;
    // MDA1 pair of uint64_t. Both inputs and both results use GP0 and GP1.
    byte[] bytes={'M','D','A',1,(byte)abi,0,3,16,0,2,0,0,0,0,0,16,1,0,8,16};
    var plan=Dynamic.RecordPlan.decode(bytes,null,"none");
    long[] raw=new long[2], scratch=new long[plan.scratchWords()];
    long address=pairAddress();
    boolean manual=name.equals("manual-struct16");
    try(var arena=java.lang.foreign.Arena.ofConfined()) {
      long output=arena.allocate(16,16).address();
      if (name.equals("words-struct16")) {
        FloorMeasure.run(name,count,(n,x)-> {
          org.graalvm.word.Pointer pointer=org.graalvm.word.WordFactory.pointer(output);
          long check=0;
          for(int i=0;i<n;i++) {
            plan.callPair(address,x,check,output);
            x=pointer.readLong(0); check=pointer.readLong(8);
          }
          return x^check;
        });
        return;
      }
      FloorMeasure.run(name,count,(n,x)-> {
        org.graalvm.word.Pointer pointer=org.graalvm.word.WordFactory.pointer(output);
        long check=0;
        for(int i=0;i<n;i++) {
          if(manual) manualPair(address,x,check,output);
          else {
            raw[0]=x; raw[1]=check;
            plan.call(address,raw,scratch,output);
          }
          x=pointer.readLong(0); check=pointer.readLong(8);
        }
        return x^check;
      });
    }
  }

  static volatile byte[] allocation;
  static void stress() throws Exception {
    LongLeaf fn=LeafBindings.resolve();
    var generated=Generated.leafLeafPointer();
    long before=java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream()
        .mapToLong(b -> Math.max(0,b.getCollectionCount())).sum();
    var failure=new java.util.concurrent.atomic.AtomicReference<Throwable>();
    var ready=new java.util.concurrent.CountDownLatch(1);
    Thread collector=new Thread(() -> {
      try {
        ready.countDown();
        for(int i=0;i<512;i++) { allocation=new byte[65536]; if(i%16==0) System.gc(); }
      } catch(Throwable t) { failure.set(t); }
    });
    collector.start(); ready.await();
    long x=123456789L, expected=x;
    for(int i=0;i<1048576 || collector.isAlive();i++) {
      x=fn.invoke(x); expected=expected*1664525L+1013904223L;
      if(x!=expected) throw new AssertionError("leaf during GC");
      if(i%256==0 && javaBatch256(generated,x)!=Measure.reference(256,x)) throw new AssertionError("bounded batch during GC");
    }
    collector.join();
    if(failure.get()!=null) throw new AssertionError(failure.get());
    long after=java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream()
        .mapToLong(b -> Math.max(0,b.getCollectionCount())).sum();
    if(after<=before) throw new AssertionError("No GC observed during stress test");
    System.out.println("Leaf and bounded-batch GC stress passed; collections="+(after-before));
  }
  public static void main(String[] args) throws Throwable {
    if(args[0].equals("stress")) { stress(); return; }
    String name=args[0]; int count=Integer.parseInt(args[1]);
    if (count <= 0 || count % 256 != 0) throw new IllegalArgumentException("count must be a positive multiple of 256");
    if(name.equals("words-struct16") || name.equals("manual-struct16") || name.equals("dyncall-struct16")) { struct16(name,count); return; }
    switch(name) {
      case "dyncall-errno", "dyncall-errno-control", "dyncall-errno-leaf", "dyncall-errno-leaf-control",
           "words-errno", "words-errno-control", "words-errno-leaf", "words-errno-leaf-control" -> {
        errno(name,count);
        return;
      }
    }
    defaultPointer=Generated.leafLeafPointer();
    pointer=name.startsWith("identity-") ? identityAddress() : LeafBindings.resolve();
    Measure.Loop loop = switch(name) {
      case "inline-pointer" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i++) x=fn.invoke(x); return x; };
      case "identity-generated" -> (n,x) -> { for(int i=0;i<n;i++) x=Identity.leaf(x); return x; };
      case "identity-manual" -> (n,x) -> { for(int i=0;i<n;i++) x=identity(x); return x; };
      case "identity-inline-pointer" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i++) x=fn.invoke(x); return x; };
      case "inline-pointer-u4" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i+=4) { x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); } return x; };
      case "identity-inline-pointer-u4" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i+=4) { x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); } return x; };
      case "inline-pointer-u16" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i+=16) { x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); } return x; };
      case "identity-inline-pointer-u16" -> (n,x) -> { LongLeaf fn=pointer; for(int i=0;i<n;i+=16) { x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); x=fn.invoke(x); } return x; };
      case "dyncall-k0" -> dynamic(false,false,false);
      case "words-k0" -> dynamic(false,false,true);
      case "dyncall-k0-leaf" -> dynamic(false,true,false);
      case "words-k0-leaf" -> dynamic(false,true,true);
      case "dyncall-k8" -> dynamic(true,false,false);
      case "words-k8" -> dynamic(true,false,true);
      case "manual-normal" -> (n,x) -> { for(int i=0;i<n;i++) x=normal(x); return x; };
      case "manual-spill" -> (n,x) -> { for(int i=0;i<n;i++) x=spill(0,0,0,0,0,0,0,0,x); return x; };
      case "control" -> Measure::reference;
      case "generated-normal" -> (n,x) -> { for(int i=0;i<n;i++) x=Generated.step(x); return x; };
      case "generated-leaf" -> (n,x) -> { for(int i=0;i<n;i++) x=Generated.leaf(x); return x; };
      case "manual-leaf" -> (n,x) -> { for(int i=0;i<n;i++) x=leaf(x); return x; };
      case "java-batch-4" -> (n,x) -> { for(int i=0;i<n;i+=4) x=javaBatch4(defaultPointer,x); return x; };
      case "java-batch-16" -> (n,x) -> { for(int i=0;i<n;i+=16) x=javaBatch16(defaultPointer,x); return x; };
      case "java-batch-64" -> (n,x) -> { for(int i=0;i<n;i+=64) x=javaBatch64(defaultPointer,x); return x; };
      case "java-batch-256" -> (n,x) -> { for(int i=0;i<n;i+=256) x=javaBatch256(defaultPointer,x); return x; };
      case "batch-4" -> (n,x) -> { for(int i=0;i<n;i+=4) x=Batch.batch4(x); return x; };
      case "batch-16" -> (n,x) -> { for(int i=0;i<n;i+=16) x=Batch.batch16(x); return x; };
      case "batch-64" -> (n,x) -> { for(int i=0;i<n;i+=64) x=Batch.batch64(x); return x; };
      case "batch-256" -> (n,x) -> { for(int i=0;i<n;i+=256) x=Batch.batch256(x); return x; };
      default -> throw new IllegalArgumentException(name);
    };
    FloorMeasure.run(name, count, loop);
  }
}
