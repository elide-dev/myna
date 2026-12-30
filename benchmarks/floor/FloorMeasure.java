// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package bench;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

/** AOT-only timing: identity and recurrence have distinct correctness oracles. */
final class FloorMeasure {
  static volatile long sink;
  static void run(String name, int count, Measure.Loop loop) throws Throwable {
    run(name,count,loop,null);
  }
  static void run(String name, int count, Measure.Loop loop, MemorySegment error) throws Throwable {
    var output = new StringBuilder();
    boolean counters = Boolean.getBoolean("myna.bench.counters");
    for(int sample=-10; sample<10; sample++) {
      long seed=123456789L+sample;
      long expected=name.startsWith("identity-") ? seed : Measure.reference(count,seed);
      if (error!=null) error.set(ValueLayout.JAVA_INT,0,(int)seed);
      // instructions() snapshots both counters. Read cycles from that same snapshot.
      long ins = counters ? Measure.instructions() : 0;
      long ticks = counters ? Measure.cycles() : 0;
      if (counters && (ins < 0 || ticks < 0)) throw new AssertionError("Hardware counters unavailable");
      long start=System.nanoTime();
      long result=loop.run(count,seed);
      long elapsed=System.nanoTime()-start;
      if (counters) {
        ins = Measure.instructions() - ins;
        ticks = Measure.cycles() - ticks;
        if (ins <= 0 || ticks <= 0) throw new AssertionError("Invalid hardware counter delta");
      }
      sink=result;
      // Restoring the preceding error on every call must advance it by exactly count.
      if (error!=null && error.get(ValueLayout.JAVA_INT,0)!=((seed+count)&Integer.MAX_VALUE))
        throw new AssertionError("errno: "+name);
      if(result!=expected) throw new AssertionError("checksum: "+name);
      if(sample>=0) output.append(String.format(java.util.Locale.ROOT,
          "{\"case\":\"%s\",\"sample\":%d,\"iterations\":%d,\"ns\":%d,\"checksum\":%d%s}%n",
          name,sample,count,elapsed,result,
          counters ? ",\"instructions\":" + ins + ",\"cycles\":" + ticks : ""));
    }
    java.nio.file.Files.writeString(java.nio.file.Path.of(System.getProperty("myna.bench.results")),output);
    if (System.getenv("MYNA_BENCH_PID") != null) System.err.println("myna-bench-pid=" + ProcessHandle.current().pid());
  }
}
