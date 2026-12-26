// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package bench.upcalls;

import dev.elide.myna.truffle.NativeVoid;
import dev.elide.myna.truffle.UpcallBytes;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.file.Path;
import org.graalvm.nativeimage.CurrentIsolate;
import org.graalvm.nativeimage.IsolateThread;
import org.graalvm.nativeimage.ObjectHandle;
import org.graalvm.nativeimage.ObjectHandles;
import org.graalvm.nativeimage.c.function.CFunctionPointer;
import org.graalvm.nativeimage.c.function.InvokeCFunctionPointer;
import org.graalvm.nativeimage.c.type.VoidPointer;
import org.graalvm.word.WordFactory;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.proxy.ProxyExecutable;

/** The integration image runs the shared callback checks without the benchmark timer or NFI. */
public final class UpcallCellMain {
  interface Numeric extends CFunctionPointer {
    @InvokeCFunctionPointer
    double invoke(IsolateThread thread, ObjectHandle receiver, VoidPointer ctx, double x, int y, int wide, boolean enabled);
  }

  private static void numeric(UpcallsFFM.LibraryBinding binding, Arena arena) throws Throwable {
    var nested = new UpcallsTruffle.ReducerUpcall(Long::sum, -1, arena).stub();
    var failure = new IllegalArgumentException("query failed");
    var callback = new UpcallsTruffle.NumericUpcall((ctx, x, y, wide, enabled) -> {
      if (!enabled) throw failure;
      if (ctx != 43 || wide != 0xffffffffL) throw new AssertionError();
      return x + binding.checkReducer(nested, y, 3, false);
    }, -1, arena);
    Numeric direct = WordFactory.pointer(UpcallsTruffle.NumericUpcall.Direct.ENTRY.getFunctionPointer().rawValue());
    ObjectHandle handle = ObjectHandles.getGlobal().create(callback);
    try {
      double result = direct.invoke(CurrentIsolate.getCurrentThread(), handle, WordFactory.pointer(43), 0.25, -1, -1, true);
      if (result != 2.25 || callback.takeFailure() != null) throw new AssertionError("direct entry");
      result = direct.invoke(CurrentIsolate.getCurrentThread(), handle, WordFactory.pointer(43), 0, 0, 0, false);
      if (result != -1 || callback.takeFailure() != failure || callback.takeFailure() != null)
        throw new AssertionError("failure capture");
    } finally {
      ObjectHandles.getGlobal().destroy(handle);
    }
  }

  private static void query(UpcallsFFM.LibraryBinding binding, Arena arena) throws Throwable {
    UpcallBytes[] saved = new UpcallBytes[1];
    var query = new UpcallsTruffle.QueryUpcall((ctx, text, bytes, first, args) -> {
      if (ctx == 0 || !"A\0B".equals(text.toJavaStringUncached()) || bytes.copy()[2] != 66 ||
          !first.equals(42L) || args.length != 4 || args[0] != NativeVoid.INSTANCE ||
          !args[1].equals(first) || !args[2].toString().equals("A\0B")) throw new AssertionError();
      saved[0] = bytes;
      return args[3];
    }, arena);
    int result = binding.checkQuery(query.stub());
    Throwable failure = query.takeFailure();
    if (failure != null) throw failure;
    if (result != 1) throw new AssertionError("native result copy");
    try {
      saved[0].copy();
      throw new AssertionError("stale bytes");
    } catch (IllegalStateException expected) {
      // The callback scope has closed.
    }
  }

  private static void optimized(UpcallsFFM.LibraryBinding binding, Arena arena) throws Throwable {
    try (var host = Context.newBuilder("upcallbench").allowHostAccess(HostAccess.EXPLICIT).build()) {
      ProxyExecutable adder = args -> args[0].asLong() + args[1].asLong();
      var target = host.asValue(adder).as(UpcallsTruffle.ReducerUpcall.Target.class);
      var callback = new UpcallsTruffle.ReducerUpcall(target, -1L, arena);
      if (binding.checkReducer(callback.stub(), 20L, 22L, false) != 42L)
        throw new AssertionError(callback.takeFailure());
    }
  }

  public static void main(String[] args) throws Throwable {
    try (var arena = Arena.ofShared()) {
      var binding = new UpcallsFFM.LibraryBinding(Path.of(args[0]), arena);
      ReducerCellChecks.verify(binding, arena);
      optimized(binding, arena);
      numeric(binding, arena);
      query(binding, arena);
    }
    System.out.println("Truffle upcall cells passed worker delivery, context restoration and sentinels");
  }
}
