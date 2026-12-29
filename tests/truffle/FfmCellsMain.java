// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.cells;
import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.nodes.Node;
import dev.elide.myna.truffle.*;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import org.graalvm.nativeimage.ImageInfo;
import org.graalvm.polyglot.Context;
/** FFM-backend cells against the shared fixture library, on HotSpot and in a Native Image. */
public final class FfmCellsMain {
  /** Runs a cell many times inside one compiled root, so the host can measure what a call allocates. */
  static final class Repeat extends NativeCell {
    static final int CALLS = 4096;
    @Node.Child private NativeCell inner;
    Repeat(NativeCell inner) { super("repeat:" + inner.name(), inner.arity()); this.inner = inner; }
    @Override public Object execute(Object[] arguments) {
      long sum = 0;
      for (int i = 0; i < CALLS; i++) sum += ((Number) inner.execute(arguments)).longValue();
      return new Object[] {sum, CompilerDirectives.inCompiledCode()};
    }
  }
  /**
   * Java heap bytes from runtime-compiled code, per pattern of lent segments: the borrow, the
   * argument array, the boxed result and every segment made from an address stay out of the heap.
   */
  static void allocates(String what, NativeCell cell, long expected, Object... arguments) {
    var bean = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
    long thread = Thread.currentThread().threadId();
    NativeFunction repeat = new Repeat(cell).function();
    for (int warmup = 0; warmup < 20; warmup++) repeat.call(arguments);
    long before = bean.getThreadAllocatedBytes(thread);
    Object[] outcome = (Object[]) repeat.call(arguments);
    long allocated = bean.getThreadAllocatedBytes(thread) - before;
    if (!(Boolean) outcome[1]) throw new AssertionError(what + " did not run in compiled code");
    if ((Long) outcome[0] != expected * Repeat.CALLS) throw new AssertionError(what + ": " + outcome[0]);
    if (allocated > 1024) throw new AssertionError(what + " allocated " + allocated + " bytes over " + Repeat.CALLS + " calls");
    System.out.println(what + " allocated " + allocated + " bytes over " + Repeat.CALLS + " compiled calls");
  }
  static void compiledAllocations() throws Exception {
    try (Context context = Context.newBuilder().allowExperimentalOptions(true)
        .option("engine.CompileImmediately", "true").option("engine.BackgroundCompilation", "false")
        .option("engine.MultiTier", "false").option("engine.CompilationFailureAction", "Throw").build();
        Arena confined = Arena.ofConfined(); Arena shared = Arena.ofShared()) {
      context.enter();
      try {
        CellChecks.guestConstants(CellApiTruffle.constants(), true);
        MemorySegment global = Arena.global().allocate(4), globalOut = Arena.global().allocate(4);
        MemorySegment mine = confined.allocate(4), mineOut = confined.allocate(4), common = shared.allocate(4);
        global.fill((byte) 1);
        mine.fill((byte) 1);
        common.fill((byte) 1);
        allocates("checksum of global memory", new CellApiTruffle.checksum_Cell(), 4, NativeBytes.of(global, false));
        allocates("checksum of a confined segment", new CellApiTruffle.checksum_Cell(), 4, NativeBytes.of(mine, false));
        allocates("checksum of a shared segment", new CellApiTruffle.checksum_Cell(), 4, NativeBytes.of(common, false));
        allocates("checksum of a copied heap array", new CellApiTruffle.checksum_Cell(), 4, new HeapBytes(new byte[] {1, 1, 1, 1}, false));
        allocates("strlen of a string", new CellApiTruffle.strlen_Cell(), 11, "hello world");
        allocates("utf16Probe of aligned native bytes", new CellApiTruffle.utf16Probe_Cell(), 0, NativeBytes.of(global, false), 4L, 1, NativePointer.NULL, 0L);
        allocates("utf16Probe of a scoped segment", new CellApiTruffle.utf16Probe_Cell(), 0, NativeBytes.of(mine, false), 4L, 1, NativePointer.NULL, 0L);
        allocates("utf16Probe of a copied heap array", new CellApiTruffle.utf16Probe_Cell(), 0, new HeapBytes(new byte[4], false), 4L, 1, NativePointer.NULL, 0L);
        allocates("utf16Probe of a string", new CellApiTruffle.utf16Probe_Cell(), 0, "hello world", 11L, 0, NativePointer.NULL, 0L);
        // Every pattern of two lent buffers: neither with a scope to check, either, both.
        allocates("transfer, no scope", new CellApiTruffle.transfer_Cell(), 4, NativeBytes.of(global, false), NativeBytes.of(globalOut, true), NativePointer.NULL);
        allocates("transfer, output scoped", new CellApiTruffle.transfer_Cell(), 4, NativeBytes.of(global, false), NativeBytes.of(mineOut, true), NativePointer.NULL);
        allocates("transfer, input scoped", new CellApiTruffle.transfer_Cell(), 4, NativeBytes.of(mine, false), NativeBytes.of(globalOut, true), NativePointer.NULL);
        allocates("transfer, both scoped", new CellApiTruffle.transfer_Cell(), 4, NativeBytes.of(mine, false), NativeBytes.of(mineOut, true), NativePointer.NULL);
        allocates("transfer, scoped and copied", new CellApiTruffle.transfer_Cell(), 4, NativeBytes.of(mine, false), new HeapBytes(new byte[4], true), NativePointer.NULL);
        // A batch costs what its elements' lending does: heap arrays and strings copied onto the
        // scratch stack, a confined segment lent in place under the leaf digest, and a shared one
        // copied straight onto the stack through its segment, none of which allocates.
        byte[] one = {1, 2, 3}, two = {4};
        allocates("digest of three small heap arrays", new CellApiTruffle.digest_Cell(),
            CellChecks.foldBatch(CellChecks.FNV_OFFSET, one, two, new byte[64]),
            BufferArray.of(new HeapBytes(one, false), new HeapBytes(two, false), new HeapBytes(new byte[64], false)));
        byte[] ones = {1, 1, 1, 1};
        allocates("digest of global, confined and shared segments", new CellApiTruffle.digest_Cell(),
            CellChecks.foldBatch(CellChecks.FNV_OFFSET, ones, ones, ones),
            BufferArray.of(NativeBytes.of(global, false), NativeBytes.of(mine, false), NativeBytes.of(common, false)));
        allocates("merge of a string batch and a nullable batch with a confined segment", new CellApiTruffle.merge_Cell(),
            CellChecks.foldBatch(CellChecks.foldBatch(CellChecks.FNV_OFFSET, "abc".getBytes(), one), null, ones),
            BufferArray.of("abc", new HeapBytes(one, false)), BufferArray.of(null, NativeBytes.of(mine, false)));
        // A mapped file's segment is checked like any other.
        java.nio.file.Path file = java.nio.file.Files.createTempFile("myna-cells", ".bin");
        try (var channel = java.nio.channels.FileChannel.open(file, java.nio.file.StandardOpenOption.READ, java.nio.file.StandardOpenOption.WRITE);
            Arena arena = Arena.ofConfined()) {
          channel.write(java.nio.ByteBuffer.wrap(new byte[] {2, 2, 2, 2}));
          MemorySegment mapped = channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, 0, 4, arena);
          allocates("checksum of a mapped segment", new CellApiTruffle.checksum_Cell(), 8, NativeBytes.of(mapped, false));
        } finally {
          java.nio.file.Files.delete(file);
        }
      } finally {
        context.leave();
      }
    }
  }
  /**
   * A call borrow's align fact is the caller's contract: the FFM wrapper asserts it, and only where
   * assertions are enabled (HotSpot with -ea). The cell copies instead; see CellChecks.alignment.
   */
  static void debugAlignment(String library) throws Throwable {
    boolean enabled = false;
    assert enabled = true;
    var binding = new CellApiFFM.LibraryBinding(java.nio.file.Path.of(library), Arena.global());
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment base = arena.allocate(64, 16);
      if (binding.addressOfBorrow(base.asSlice(16, 16)) != base.address() + 16) throw new AssertionError("aligned borrow");
      AssertionError fired = null;
      long address = 0;
      try { address = binding.addressOfBorrow(base.asSlice(1, 16)); } catch (AssertionError e) { fired = e; }
      if (enabled != (fired != null)) throw new AssertionError("assertions " + enabled + " but the wrapper " + (fired == null ? "accepted" : "refused") + " a misaligned buffer");
      if (fired != null && !"addressOfBorrow.bytes requires 16-byte alignment".equals(fired.getMessage())) throw fired;
      if (fired == null && address != base.address() + 1) throw new AssertionError("misaligned borrow passes through " + address);
      System.out.println("wrapper assertions " + (enabled ? "enabled: fired" : "disabled: silent"));
    }
  }
  public static void main(String[] args) throws Throwable {
    System.load(args[0]);
    CellChecks.run(CellApiTruffle::function);
    CellChecks.scopes(CellApiTruffle::function);
    CellChecks.batchScopes(CellApiTruffle::function);
    debugAlignment(args[0]);
    // The static entry still takes raw addresses, whose validity is the caller's to keep.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment bytes = arena.allocate(4);
      bytes.fill((byte) 5);
      if (CellApiTruffle.checksum_Cell.invoke(bytes.address(), 4) != 20) throw new AssertionError("invoke checksum");
      if (CellApiTruffle.sameBytes_Cell.invoke(bytes.address(), 2, bytes.address() + 1, 2) != 1
          || CellApiTruffle.sameBytes_Cell.invoke(bytes.address(), 1, bytes.address(), 3) != 0)
        throw new AssertionError("invoke sameBytes");
    }
    if (CellApiTruffle.CELLS.size() != 62 || !CellApiTruffle.CELLS.contains("seeded")) throw new AssertionError("cells: " + CellApiTruffle.CELLS.size());
    // An over-page align fact on a NUL-terminated (C string) byte pointer: an empty native buffer
    // must reach the callee as a real zeroed dummy, so strlen scans "" and returns 0 — not the
    // dangling address 8192 itself, which a NUL scan would dereference and segfault on (myna#186).
    try (Arena arena = Arena.ofConfined()) {
      NativeBytes empty = NativeBytes.of(arena.allocate(0, 1), true);
      long len = ((Number) new CellApiTruffle.strlenAligned_Cell().execute(new Object[] {empty})).longValue();
      if (len != 0) throw new AssertionError("strlenAligned of empty: " + len);
    }
    // Only an image compiles at run time here; on HotSpot the fixture runs without a compiler.
    // The same guest code as the image runs compiled; here interpreted, for the result.
    if (!ImageInfo.inImageRuntimeCode()) CellChecks.guestConstants(CellApiTruffle.constants(), false);
    if (ImageInfo.inImageRuntimeCode()) compiledAllocations();
    System.out.println("Truffle FFM cells passed");
  }
}
