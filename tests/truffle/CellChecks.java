// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.cells;
import com.oracle.truffle.api.CompilerDirectives;
import com.oracle.truffle.api.interop.InteropException;
import com.oracle.truffle.api.interop.InteropLibrary;
import com.oracle.truffle.api.nodes.Node;
import com.oracle.truffle.api.strings.TruffleString;
import dev.elide.myna.truffle.*;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
/** The same guest-level checks for the Native Image and FFM cell backends. */
public final class CellChecks {
  private static final InteropLibrary INTEROP = InteropLibrary.getUncached();
  static void check(boolean condition, String what) { if (!condition) throw new AssertionError(what); }
  static Object call(Function<String, NativeFunction> cells, String name, Object... args) throws Exception {
    return INTEROP.execute(cells.apply(name), args);
  }
  static void rejects(Function<String, NativeFunction> cells, String name, Object... args) throws Exception {
    try { call(cells, name, args); } catch (NativeCellException expected) { return; }
    throw new AssertionError(name + " accepted " + java.util.Arrays.toString(args));
  }
  /** Rejects an owner passed for a parameter that is not declared to take its resource. */
  static void rejectsOwner(Function<String, NativeFunction> cells, String name, Object... args) throws Exception {
    try { call(cells, name, args); } catch (NativeCellException expected) {
      check(expected.getMessage().contains(" takes no resource, got a Counter"), name + ": " + expected.getMessage());
      return;
    }
    throw new AssertionError(name + " accepted " + java.util.Arrays.toString(args));
  }
  interface Access { void run() throws Exception; }
  static void outOfBounds(Access access, String what) throws Exception {
    try { access.run(); } catch (com.oracle.truffle.api.interop.InvalidBufferOffsetException expected) { return; }
    throw new AssertionError(what + " was accepted");
  }
  /** What cells_pair computes from two C strings: their UTF-8 lengths and first bytes. */
  public static long pair(String left, String right) {
    byte[] l = left.getBytes(StandardCharsets.UTF_8), r = right.getBytes(StandardCharsets.UTF_8);
    return ((long) l.length << 32) | ((long) r.length << 16) | ((l.length == 0 ? 0 : l[0] & 0xff) << 8) | (r.length == 0 ? 0 : r[0] & 0xff);
  }
  /** A guest string as JavaScript passes one: a UTF-16 TruffleString, never a Java string. */
  public static TruffleString guest(String text) {
    return TruffleString.fromCharArrayUTF16Uncached(text.toCharArray());
  }
  /**
   * Guest strings lend the bytes their Java strings would, to C strings and to borrowed buffers
   * alike: ASCII, Latin-1, wider text, a surrogate pair, and an unpaired surrogate as a question
   * mark. They are read-only, like Java strings.
   */
  static void guestStrings(Function<String, NativeFunction> cells) throws Exception {
    for (String text : new String[] {"", "abc", "h\u00e9llo", "\u3053\u3093\u306b\u3061\u306f", "a\ud83d\ude00b", "a\ud83db",
        "x".repeat(100), "\u00e9".repeat(100), "\u20ac".repeat(100)}) {
      byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
      long sum = 0;
      for (byte b : utf8) sum += b & 0xff;
      check(call(cells, "strlen", guest(text)).equals((long) utf8.length), "strlen of a guest string: " + text);
      check(call(cells, "checksum", guest(text)).equals(sum), "checksum of a guest string: " + text);
      check(call(cells, "pair", guest(text), text).equals(pair(text, text)), "pair of a guest and a Java string: " + text);
      check(call(cells, "pair", "left", guest(text)).equals(pair("left", text)), "pair of a Java and a guest string: " + text);
    }
    check(call(cells, "sumBytes", guest("abc"), 3L, NativePointer.NULL).equals(294L), "sumBytes guest string");
    rejects(cells, "fill", guest("text"), 1);
    // A string in another encoding, as Python passes one, and one made from a Java string.
    check(call(cells, "strlen", TruffleString.fromIntArrayUTF32Uncached(new int[] {'p', 0xe9, 0x20ac, 0x1f600})).equals(10L), "strlen of a UTF-32 guest string");
    check(call(cells, "strlen", TruffleString.fromJavaStringUncached("h\u00e9llo", TruffleString.Encoding.UTF_8)).equals(6L), "strlen of a UTF-8 guest string");
    // access=cstring: the same lending, and a string with an embedded NUL is refused.
    check(call(cells, "titleLength", "h\u00e9llo").equals(6L), "titleLength of a host string");
    check(call(cells, "titleLength", TruffleString.fromJavaStringUncached("h\u00e9llo", TruffleString.Encoding.UTF_8)).equals(6L), "titleLength of a guest string");
    rejects(cells, "titleLength", "ab\0cd");
    rejects(cells, "titleLength", TruffleString.fromJavaStringUncached("evil.so\0.txt", TruffleString.Encoding.UTF_8));
    // Strings only: bytes, even NUL-terminated ones, are not a C string parameter's to take.
    rejects(cells, "titleLength", new HeapBytes(new byte[] {'a', 0}, false));
    rejects(cells, "titleLength", NativeVoid.INSTANCE);
    // A NUL in a wide or a non-ASCII Latin-1 guest string is found in the bytes they encode to.
    rejects(cells, "titleLength", TruffleString.fromJavaStringUncached("\u3053\0\u3093", TruffleString.Encoding.UTF_16));
    rejects(cells, "titleLength", TruffleString.fromJavaStringUncached("h\u00e9\0llo", TruffleString.Encoding.ISO_8859_1));
    check(call(cells, "titleLength", TruffleString.fromJavaStringUncached("h\u00e9llo", TruffleString.Encoding.ISO_8859_1)).equals(6L), "titleLength of a Latin-1 guest string");
    // A nullable C string takes null, which reaches native code as the null pointer.
    check(call(cells, "titleOrEmpty", NativeVoid.INSTANCE).equals(0L), "titleOrEmpty of null");
    check(call(cells, "titleOrEmpty", "abc").equals(3L), "titleOrEmpty of a string");
    rejects(cells, "titleOrEmpty", "a\0b");
  }
  /**
   * TruffleData's UTF-16 session decode (#120): a UTF-16 heap input and a writable heap text_out,
   * lent together (the second copy stacks on the first) at every length and odd output size.
   */
  static void utf16Inputs(Function<String, NativeFunction> cells) throws Exception {
    for (int length : new int[] {0, 2, 6, 254, 256, 258, 4096, 20_000, 40_000}) {
      for (int extra : new int[] {0, 1, 3}) {
        for (boolean writable : new boolean[] {false, true}) {
          byte[] data = new byte[length], out = new byte[length + extra];
          check(call(cells, "utf16Probe", new HeapBytes(data, writable), (long) length, 1, new HeapBytes(out, true), (long) out.length).equals(0),
              "utf16Probe: input of " + length + " bytes, output of " + out.length);
        }
      }
    }
  }
  /**
   * TruffleData's JSON cells, as its json/cells tests call them (#120): a session decode with a
   * heap, native or guest-string input and an absent or present text_out, a flags word per input
   * encoding, and decode_adopted's held input with padding. The natives refuse a misaligned
   * text_out or UTF-16 input, a text_out without WANT_TEXT, and a misaligned result.
   */
  static void truffleData(Function<String, NativeFunction> cells) throws Exception {
    final long WANT_TEXT = 1, UTF16 = 2;
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment result = arena.allocate(88, 8);
      Object session = call(cells, "tdSessionCreate");
      for (int length : new int[] {2, 6, 254, 258, 4096, 20_000}) {
        byte[] heap = new byte[length];
        MemorySegment segment = arena.allocate(length + 8, 16);
        for (Object data : new Object[] {new HeapBytes(heap, false), new HeapBytes(heap, true), NativeBytes.of(segment.asSlice(0, length), false)}) {
          for (int extra : new int[] {0, 1, 2, 5}) {
            // UTF-16 input with a text_out of any size: both are 2-byte aligned wherever lent.
            Object out = new HeapBytes(new byte[length + extra], true);
            check(call(cells, "tdSessionDecode", session, data, UTF16 | WANT_TEXT, out, NativeBytes.of(result, true)).equals(0),
                "tdSessionDecode: " + data + " with text of " + (length + extra));
          }
          check(call(cells, "tdSessionDecode", session, data, UTF16, null, NativeBytes.of(result, true)).equals(0), "tdSessionDecode without text_out: " + data);
          // A present empty text_out without WANT_TEXT is the argument status, as in api.cc.
          check(call(cells, "tdSessionDecode", session, data, UTF16, new HeapBytes(new byte[0], true), NativeBytes.of(result, true)).equals(3), "empty text_out without WANT_TEXT");
        }
        // decode_adopted: held input, capacity = length + padding.
        byte[] padded = new byte[length + 64];
        Object owner = call(cells, "tdDecodeAdopted", new HeapBytes(padded, false), (long) length, 1L << 20, NativeBytes.of(result, true));
        check(owner instanceof NativeResource, "decode_adopted of " + length + " bytes: " + owner);
        ((NativeResource) owner).close();
      }
      // A guest string is lent as the UTF-8 of its text, never as UTF-16 units.
      check(call(cells, "tdSessionDecode", session, guest("ab"), 0, null, NativeBytes.of(result, true)).equals(0), "guest string, UTF-8");
      check(call(cells, "tdSessionDecode", session, guest("abc"), UTF16, null, NativeBytes.of(result, true)).equals(3), "a guest string is not UTF-16 input (odd UTF-8 length)");
      ((NativeResource) session).close();
    }
  }

  /** Native buffers at odd offsets reach the same decode: the align facts make the cell copy them. */
  static void utf16NativeInputs(Function<String, NativeFunction> cells) throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment base = arena.allocate(256, 16);
      for (int offset = 0; offset < 4; offset++) {
        for (int outOffset = 0; outOffset < 4; outOffset++) {
          NativeBytes data = NativeBytes.of(base.asSlice(offset, 64), false);
          NativeBytes out = NativeBytes.of(base.asSlice(128 + outOffset, 64), true);
          check(call(cells, "utf16Probe", data, 64L, 1, out, 64L).equals(0), "utf16Probe: native input at offset " + offset + ", output at " + outOffset);
        }
      }
    }
  }
  /** A borrow derives its byte count; the other cells take it as an argument. */
  static Object addressOf(Function<String, NativeFunction> cells, String name, Object buffer, long length) throws Exception {
    return name.equals("addressOfBorrow") ? call(cells, name, buffer) : call(cells, name, buffer, length);
  }
  /** The address a call received: every lent copy is 16-byte aligned and align facts are honored. */
  static void alignment(Function<String, NativeFunction> cells, byte[] large) throws Exception {
    byte[][] arrays = {new byte[1], new byte[3], new byte[255], new byte[4097], large, new byte[40_000]};
    for (byte[] array : arrays) {
      for (String name : new String[] {"addressOf", "addressOfWide", "addressOfBorrow"}) {
        long want = name.equals("addressOfWide") ? 64 : 16;
        long at = (Long) addressOf(cells, name, new HeapBytes(array, false), array.length);
        check(at % want == 0, name + " of " + array.length + " heap bytes at " + Long.toHexString(at));
      }
      long text = (Long) call(cells, "addressOf", "x".repeat(Math.min(array.length, 1000)), 1L);
      check(text % 16 == 0, "addressOf a string at " + Long.toHexString(text));
    }
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment base = arena.allocate(256, 64);
      for (int offset : new int[] {0, 1, 8, 16, 33}) {
        NativeBytes slice = NativeBytes.of(base.asSlice(offset, 32), false);
        for (String name : new String[] {"addressOf", "addressOfWide", "addressOfBorrow"}) {
          long want = name.equals("addressOfWide") ? 64 : 16;
          long at = (Long) addressOf(cells, name, slice, 32);
          check(at % want == 0, name + " of native memory at offset " + offset + ": " + Long.toHexString(at));
          check(((base.address() + offset) % want == 0) == (at == slice.address()), name + " lends aligned memory in place and copies the rest, offset " + offset);
        }
      }
    }
  }
  /**
   * What only FFM cells do: a buffer lent from a caller's segment reaches the downcall as that
   * segment, so the linker refuses a closed one and one confined to another thread, and keeps a
   * shared arena open while native code reads it. Native Image cells pass addresses.
   */
  public static void scopes(Function<String, NativeFunction> cells) throws Exception {
    // One call site: global memory has no scope to check, a shared segment flips the site to
    // checking, global memory still passes, and a closed segment is refused from then on.
    NativeFunction site = cells.apply("checksum");
    MemorySegment everywhere = Arena.global().allocate(4);
    everywhere.fill((byte) 1);
    check(INTEROP.execute(site, NativeBytes.of(everywhere, false)).equals(4L), "checksum of global memory");
    Arena flip = Arena.ofShared();
    MemorySegment flipped = flip.allocate(4);
    flipped.fill((byte) 2);
    check(INTEROP.execute(site, NativeBytes.of(flipped, false)).equals(8L), "checksum of a shared segment");
    check(INTEROP.execute(site, NativeBytes.of(everywhere, false)).equals(4L), "checksum of global memory after a scope");
    flip.close();
    try {
      INTEROP.execute(site, NativeBytes.of(flipped, false));
      throw new AssertionError("a closed shared segment was accepted after the site flipped");
    } catch (NativeCellException expected) {
      // refused by the downcall's scope check
    }
    // Every pattern of two lent buffers, one call site: neither, either, both with a scope.
    NativeFunction transfer = cells.apply("transfer");
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment in = arena.allocate(4), out = arena.allocate(4);
      in.fill((byte) 3);
      MemorySegment gin = Arena.global().allocate(4), gout = Arena.global().allocate(4);
      gin.fill((byte) 3);
      Object[][] patterns = {
        {NativeBytes.of(gin, false), NativeBytes.of(gout, true)},
        {NativeBytes.of(gin, false), NativeBytes.of(out, true)},
        {NativeBytes.of(in, false), NativeBytes.of(gout, true)},
        {NativeBytes.of(in, false), NativeBytes.of(out, true)},
      };
      for (Object[] pattern : patterns)
        check(INTEROP.execute(transfer, pattern[0], pattern[1], NativePointer.NULL).equals(12L), "transfer pattern");
      // Having lent two segments in place, the site makes that call before it borrows anything:
      // the same result, the same refusal of a read-only output, and every other pattern still
      // leaves through its borrows.
      check(INTEROP.execute(transfer, patterns[3][0], patterns[3][1], NativePointer.NULL).equals(12L), "transfer without a borrow");
      try {
        INTEROP.execute(transfer, patterns[3][0], NativeBytes.of(out, false), NativePointer.NULL);
        throw new AssertionError("a read-only output segment was accepted without a borrow");
      } catch (NativeCellException expected) {
        // refused by the coercion, as its borrow would be
      }
      for (Object[] pattern : patterns)
        check(INTEROP.execute(transfer, pattern[0], pattern[1], NativePointer.NULL).equals(12L), "transfer pattern after a call without a borrow");
      check(INTEROP.execute(transfer, patterns[3][0], new HeapBytes(new byte[4], true), NativePointer.NULL).equals(12L), "transfer into a heap array after a call without a borrow");
    }
    Arena closed = Arena.ofConfined();
    NativeBytes stale = NativeBytes.of(closed.allocate(4), true);
    check(call(cells, "checksum", stale).equals(0L), "checksum of a live confined segment");
    closed.close();
    rejects(cells, "checksum", stale);
    rejects(cells, "strlen", stale);
    rejects(cells, "transfer", new HeapBytes(new byte[4], false), stale, NativePointer.NULL);
    // The scratch stack is balanced after a refused call: the next copies still work.
    check(call(cells, "pair", "ab", "c").equals(pair("ab", "c")), "pair after a refused segment");
    try (Arena confined = Arena.ofConfined()) {
      NativeBytes bytes = NativeBytes.of(confined.allocate(4), false);
      var outcome = new java.util.concurrent.atomic.AtomicReference<Object>();
      Thread other = new Thread(() -> {
        try { outcome.set(call(cells, "checksum", bytes)); } catch (Throwable failure) { outcome.set(failure); }
      });
      other.start();
      other.join();
      check(outcome.get() instanceof NativeCellException, "a segment confined to another thread was accepted: " + outcome.get());
      check(call(cells, "checksum", bytes).equals(0L), "the owner thread still lends its segment");
    }
    // A shared arena cannot be closed while a call that was lent its memory is in native code.
    Arena shared = Arena.ofShared();
    MemorySegment data = shared.allocate(8);
    data.fill((byte) 2);
    MemorySegment gate = Arena.global().allocate(8, 4);
    var result = new java.util.concurrent.atomic.AtomicReference<Object>();
    Thread caller = new Thread(() -> {
      try { result.set(call(cells, "hold", NativeBytes.of(data, false), NativePointer.of(gate.address()))); } catch (Throwable failure) { result.set(failure); }
    });
    caller.start();
    while (gate.get(ValueLayout.JAVA_INT, 0) == 0 && caller.isAlive()) Thread.sleep(1);
    check(gate.get(ValueLayout.JAVA_INT, 0) == 1, "hold never reached native code: " + result.get());
    boolean refused = false;
    try { shared.close(); } catch (IllegalStateException expected) { refused = true; }
    gate.set(ValueLayout.JAVA_INT, 4, 1);
    caller.join();
    check(refused, "a shared arena was closed under a native call reading its memory");
    check(Long.valueOf(16).equals(result.get()), "hold read its buffer: " + result.get());
    shared.close();
    rejects(cells, "hold", NativeBytes.of(data, false), NativePointer.of(gate.address()));
    heldBorrowRefusesClosedSegment(cells);
    heldBorrowRefusesForeignThreadConfinedSegment(cells);
  }
  /**
   * A misaligned writable buffer is lent as a copy and written back after the call. Guest code that
   * closes the buffer's arena meanwhile gets a NativeCellException at write-back and nothing is
   * written: the write-back is a scope-checked segment copy in every runtime, never the raw word
   * stores a Native Image compiles buffer messages to. The buffer views memory that stays allocated
   * under an arena of its own, so the check can see that nothing reached it.
   *
   * <p>A confined arena can be closed only by its owner, here between the coercion's execute and
   * release on this thread, where a callback would close it. A shared arena is closed from this
   * thread while another one is inside holdFill. Prints which arenas were checked: an image without
   * shared arena support says so, and the integration test records it.
   */
  /**
   * A constructor whose writable buffer cannot be written back after the call returned a resource:
   * the cell destroys that resource, since the guest never receives its owner, and reports the
   * write-back failure. A shared arena closed while the call runs makes the write-back fail, as in
   * copyBackAfterClose; without shared arenas only the successful path is checked.
   */
  static void constructorWriteBack(Function<String, NativeFunction> cells) throws Exception {
    MemorySegment gate = Arena.global().allocate(8, 4);
    try (Arena open = Arena.ofConfined()) {
      MemorySegment base = open.allocate(32, 16);
      gate.set(ValueLayout.JAVA_INT, 4, 1);
      Object filled = call(cells, "fillText", NativeBytes.of(base.asSlice(3, 8), true), NativePointer.of(gate.address()));
      check(filled instanceof NativeResource r && r.type().equals("Parsed"), "fillText owner");
      check(call(cells, "parsedValue", filled).equals(8L), "fillText value");
      for (int i = 0; i < 32; i++) check(base.get(ValueLayout.JAVA_BYTE, i) == (i >= 3 && i < 11 ? 0x5a : 0), "fillText wrote back byte " + i);
      call(cells, "parsedRelease", filled);
    }
    check(call(cells, "counterLive").equals(0L), "fillText released");
    Arena arena;
    try {
      arena = Arena.ofShared();
    } catch (UnsupportedOperationException | Error unsupported) {
      return;
    }
    MemorySegment backing = Arena.global().allocate(64, 64);
    NativeBytes slice = NativeBytes.of(backing.reinterpret(64, arena, null).asSlice(3, 8), true);
    gate.set(ValueLayout.JAVA_LONG, 0, 0L);
    var result = new java.util.concurrent.atomic.AtomicReference<Object>();
    Thread caller = new Thread(() -> {
      try { result.set(call(cells, "fillText", slice, NativePointer.of(gate.address()))); } catch (Throwable failure) { result.set(failure); }
    });
    caller.start();
    while (gate.get(ValueLayout.JAVA_INT, 0) == 0 && caller.isAlive()) Thread.sleep(1);
    check(gate.get(ValueLayout.JAVA_INT, 0) == 1, "fillText never reached native code: " + result.get());
    arena.close();
    gate.set(ValueLayout.JAVA_INT, 4, 1);
    caller.join();
    check(result.get() instanceof NativeCellException failure && failure.getMessage().contains("closed before write-back"),
        "fillText wrote back into a closed shared arena: " + result.get());
    // The resource the call made was destroyed rather than lost with its owner.
    check(call(cells, "counterLive").equals(0L), "fillText leaked its resource after a failed write-back");
    System.out.println("constructor write-back failure destroyed its resource");
  }

  static void copyBackAfterClose(Function<String, NativeFunction> cells) throws Exception {
    MemorySegment backing = Arena.global().allocate(64, 64);
    for (Object coercion : new Object[] {
        new AlignedBytesCoercion("f", "bytes", false, true, true, false, 8),
        new OverAlignedBytesCoercion("f", "bytes", false, true, true, false, 64)}) {
      backing.fill((byte) 0);
      Arena guest = Arena.ofConfined();
      NativeBytes slice = NativeBytes.of(backing.reinterpret(64, guest, null).asSlice(3, 8), true);
      Borrow lent = coercion instanceof AlignedBytesCoercion a ? a.execute(slice) : ((OverAlignedBytesCoercion) coercion).execute(slice);
      check(lent.address() != slice.address(), "a misaligned slice is copied");
      MemorySegment.ofAddress(lent.address()).reinterpret(8).fill((byte) 0x5a);
      guest.close();
      try {
        lent.release();
        throw new AssertionError("write-back reached a closed confined arena");
      } catch (NativeCellException expected) {
        check(expected.getMessage().contains("closed before write-back"), expected.getMessage());
      }
      for (int i = 0; i < 64; i++) check(backing.get(ValueLayout.JAVA_BYTE, i) == 0, "write-back wrote byte " + i + " of a closed arena");
    }
    String shared;
    Arena arena;
    try {
      arena = Arena.ofShared();
    } catch (UnsupportedOperationException | Error unsupported) {
      arena = null;
    }
    if (arena == null) {
      shared = "shared arenas unsupported";
    } else {
      backing.fill((byte) 0);
      NativeBytes slice = NativeBytes.of(backing.reinterpret(64, arena, null).asSlice(3, 8), true);
      MemorySegment gate = Arena.global().allocate(8, 4);
      var result = new java.util.concurrent.atomic.AtomicReference<Object>();
      Thread caller = new Thread(() -> {
        try { result.set(call(cells, "holdFill", slice, NativePointer.of(gate.address()))); } catch (Throwable failure) { result.set(failure); }
      });
      caller.start();
      while (gate.get(ValueLayout.JAVA_INT, 0) == 0 && caller.isAlive()) Thread.sleep(1);
      check(gate.get(ValueLayout.JAVA_INT, 0) == 1, "holdFill never reached native code: " + result.get());
      // Native code holds the copy, not the guest's segment, so nothing keeps the arena open.
      arena.close();
      gate.set(ValueLayout.JAVA_INT, 4, 1);
      caller.join();
      check(result.get() instanceof NativeCellException failure && failure.getMessage().contains("closed before write-back"),
          "holdFill wrote back into a closed shared arena: " + result.get());
      for (int i = 0; i < 64; i++) check(backing.get(ValueLayout.JAVA_BYTE, i) == 0, "write-back wrote byte " + i + " of a closed shared arena");
      shared = "shared";
    }
    // With the arena open the same call writes its result back.
    try (Arena open = Arena.ofConfined()) {
      MemorySegment base = open.allocate(32, 16);
      MemorySegment gate = Arena.global().allocate(8, 4);
      gate.set(ValueLayout.JAVA_INT, 4, 1);
      check(call(cells, "holdFill", NativeBytes.of(base.asSlice(3, 8), true), NativePointer.of(gate.address())).equals(8L), "holdFill");
      for (int i = 0; i < 32; i++) check(base.get(ValueLayout.JAVA_BYTE, i) == (i >= 3 && i < 11 ? 0x5a : 0), "holdFill wrote back byte " + i);
    }
    System.out.println("copy-back after close refused: confined, " + shared);
  }
  // The fixture's batch digest (tests/truffle/native.c): the count, then each element's length and
  // bytes, or NULL_ELEMENT for an absent one; the empty batch folds in ABSENT.
  static final long FNV_OFFSET = 0xcbf29ce484222325L;
  static long mix(long hash, long value) { return (hash ^ value) * 0x100000001b3L; }
  static long foldBatch(long hash, byte[]... buffers) {
    if (buffers.length == 0) return mix(hash, 1L << 32);
    hash = mix(hash, buffers.length);
    for (byte[] buffer : buffers) {
      if (buffer == null) { hash = mix(hash, -2L); continue; }
      hash = mix(hash, buffer.length);
      for (byte b : buffer) hash = mix(hash, b & 0xff);
    }
    return hash;
  }
  /** Where the scratch stack's top is: a probe borrow lands there, and is released at once. */
  static long scratchTop() {
    Borrow probe = Borrow.ofString("probe", true);
    long at = probe.address();
    probe.release();
    return at;
  }
  /**
   * Batches (#132): a guest array of buffers or strings, each element lent as a single buffer is,
   * and null or an empty array for the empty batch. Every path leaves the scratch stack balanced.
   */
  static void batches(Function<String, NativeFunction> cells, byte[] large) throws Exception {
    byte[] a = {1, 2, 3}, none = {}, b = {(byte) 255}, text = "h\u00e9".getBytes(StandardCharsets.UTF_8);
    // Many elements spill the arrays into an arena, and their copies past the scratch block too;
    // the block then grows to that high-water mark on its next use, so the top is measured after.
    Object[] many = new Object[1100];
    byte[][] manyBytes = new byte[many.length][];
    for (int i = 0; i < many.length; i++) {
      manyBytes[i] = new byte[] {(byte) i, (byte) (i >> 8)};
      many[i] = new HeapBytes(manyBytes[i], false);
    }
    long previous = -1, top = scratchTop();
    for (int round = 0; round < 8 && top != previous; round++) {
      check(call(cells, "digest", BufferArray.of(many)).equals(foldBatch(FNV_OFFSET, manyBytes)), "digest of 1100 elements");
      previous = top;
      top = scratchTop();
    }
    check(previous == top, "scratch stack balanced after 1100 elements");
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment native1 = arena.allocateFrom(ValueLayout.JAVA_BYTE, b);
      // Three buffers of different sizes, one empty, plus a string: the native side folds exactly
      // those bytes.
      check(call(cells, "digest", BufferArray.of(new HeapBytes(a, false), new HeapBytes(none, false), NativeBytes.of(native1, false), "h\u00e9"))
          .equals(foldBatch(FNV_OFFSET, a, none, b, text)), "digest of a batch");
      check(call(cells, "digest", BufferArray.of(NativeBytes.of(Arena.global().allocate(0), false)))
          .equals(foldBatch(FNV_OFFSET, none)), "digest of an empty native element");
      // The empty batch, as null, an interop null or an empty array, passes null arrays.
      long empty = foldBatch(FNV_OFFSET);
      check(cells.apply("digest").call((Object) null).equals(empty), "digest of host null");
      check(call(cells, "digest", NativeVoid.INSTANCE).equals(empty), "digest of interop null");
      check(call(cells, "digest", BufferArray.of()).equals(empty), "digest of an empty array");
      // A large element is pinned in a Native Image.
      check(call(cells, "digest", BufferArray.of(new HeapBytes(large, false), new HeapBytes(a, false)))
          .equals(foldBatch(FNV_OFFSET, large, a)), "digest with a large element");
      // Two batches; the second's elements may be absent, and its lengths are signed 64-bit.
      check(call(cells, "merge", BufferArray.of(new HeapBytes(a, false), "h\u00e9"), BufferArray.of(NativeBytes.of(native1, false), null, new HeapBytes(none, false)))
          .equals(foldBatch(foldBatch(FNV_OFFSET, a, text), b, null, none)), "merge of two batches");
      check(call(cells, "merge", null, BufferArray.of()).equals(foldBatch(foldBatch(FNV_OFFSET))), "merge of two empty batches");
      check(scratchTop() == top, "scratch stack balanced after batches");
      // An absent element where none may be, a value that is no buffer, or a closed segment fails
      // the call; the elements lent before it are released.
      rejects(cells, "digest", BufferArray.of(new HeapBytes(a, false), null));
      rejects(cells, "digest", BufferArray.of(new HeapBytes(a, false), "ok", 42));
      rejects(cells, "digest", BufferArray.of(new HeapBytes(large, false), 42));
      rejects(cells, "digest", new HeapBytes(a, false));
      check(scratchTop() == top, "scratch stack balanced after refused batches");
    }
    System.out.println("batches passed");
  }
  /**
   * FFM cells copy a batch element of scoped native memory through its segment, since no downcall
   * holds its scope: a live confined segment is read, a closed one is refused, and the stack stays
   * balanced. (Native Image cells lend native memory in place, as for a single buffer.)
   */
  public static void batchScopes(Function<String, NativeFunction> cells) throws Exception {
    long top = scratchTop();
    byte[] a = {1, 2, 3};
    Arena closing = Arena.ofConfined();
    MemorySegment live = closing.allocateFrom(ValueLayout.JAVA_BYTE, (byte) 7, (byte) 8);
    check(call(cells, "digest", BufferArray.of(NativeBytes.of(live, false))).equals(foldBatch(FNV_OFFSET, new byte[] {7, 8})), "digest of a confined element");
    closing.close();
    rejects(cells, "digest", BufferArray.of(new HeapBytes(a, false), NativeBytes.of(live, false)));
    check(scratchTop() == top, "scratch stack balanced after a closed element");
    // digest is a leaf, so a confined element is lent in place; a host proxy array whose get(1)
    // closes element 0's arena fails the call before native code runs, as a recheck right before
    // the downcall finds the arena closed.
    try (org.graalvm.polyglot.Context context = org.graalvm.polyglot.Context.newBuilder()
        .option("engine.WarnInterpreterOnly", "false").build()) {
      var digest = context.asValue(cells.apply("digest"));
      Arena racing = Arena.ofConfined();
      NativeBytes first = NativeBytes.of(racing.allocateFrom(ValueLayout.JAVA_BYTE, (byte) 1), false);
      var closingArray = new org.graalvm.polyglot.proxy.ProxyArray() {
        public Object get(long index) {
          if (index == 0) return first;
          racing.close();
          return new HeapBytes(a, false);
        }
        public void set(long index, org.graalvm.polyglot.Value value) { throw new UnsupportedOperationException(); }
        public long getSize() { return 2; }
      };
      try {
        digest.execute(closingArray);
        throw new AssertionError("a batch element closed during coercion reached native code");
      } catch (org.graalvm.polyglot.PolyglotException expected) {
        check(expected.getMessage().contains("was closed before the call"), "recheck message: " + expected.getMessage());
      }
    }
    check(scratchTop() == top, "scratch stack balanced after a recheck failure");
    System.out.println("batch scopes passed");
  }
  /** The refusal a cell raises for {@code args}, which it must refuse. */
  static NativeCellException refusal(Function<String, NativeFunction> cells, String name, Object... args) throws Exception {
    try { call(cells, name, args); } catch (NativeCellException expected) { return expected; }
    throw new AssertionError(name + " accepted " + java.util.Arrays.toString(args));
  }
  /**
   * A borrow held by the resource a create makes passes its segment to the create call too, so the
   * linker refuses a closed one before native code runs, as it refuses a call borrow's (#120):
   * the same error, nothing adopted, and the next create still works.
   */
  static void heldBorrowRefusesClosedSegment(Function<String, NativeFunction> cells) throws Exception {
    long live = (Long) call(cells, "counterLive");
    try (Arena results = Arena.ofConfined()) {
      Object out = NativeBytes.of(results.allocate(24), true);
      Arena arena = Arena.ofShared();
      MemorySegment input = arena.allocate(8);
      input.fill((byte) 1);
      NativeBytes bytes = NativeBytes.of(input, false);
      Object owner = call(cells, "adopt", bytes, null, out);
      check(call(cells, "adoptedSum", owner).equals(8L), "adopted a live shared segment");
      check(call(cells, "adoptedRelease", owner) == NativeVoid.INSTANCE, "released");
      arena.close();
      NativeCellException held = refusal(cells, "adopt", bytes, null, out);
      NativeCellException borrowed = refusal(cells, "checksum", bytes);
      check(held.getMessage().equals(borrowed.getMessage()), "held: " + held.getMessage() + ", call: " + borrowed.getMessage());
      check(call(cells, "counterLive").equals(live), "a closed segment was adopted");
      // A call borrow of the same create is refused the same way.
      refusal(cells, "adopt", new HeapBytes(new byte[] {1}, false), bytes, out);
      check(call(cells, "counterLive").equals(live), "a closed key was read");
      Object after = call(cells, "adopt", new HeapBytes(new byte[] {2}, false), null, out);
      check(call(cells, "adoptedSum", after).equals(2L), "adopt after a refused create");
      check(call(cells, "adoptedRelease", after) == NativeVoid.INSTANCE, "released");
    }
    check(call(cells, "counterLive").equals(live), "every adoption released");
  }
  /** A held borrow of a segment confined to another thread is refused by the create call. */
  static void heldBorrowRefusesForeignThreadConfinedSegment(Function<String, NativeFunction> cells) throws Exception {
    long live = (Long) call(cells, "counterLive");
    try (Arena confined = Arena.ofConfined()) {
      MemorySegment input = confined.allocate(8);
      input.fill((byte) 3);
      NativeBytes bytes = NativeBytes.of(input, false);
      var outcome = new java.util.concurrent.atomic.AtomicReference<Object>();
      Thread other = new Thread(() -> {
        try (Arena results = Arena.ofConfined()) {
          outcome.set(call(cells, "adopt", bytes, null, NativeBytes.of(results.allocate(24), true)));
        } catch (Throwable failure) { outcome.set(failure); }
      });
      other.start();
      other.join();
      check(outcome.get() instanceof NativeCellException, "a segment confined to another thread was adopted: " + outcome.get());
      check(call(cells, "counterLive").equals(live), "another thread's segment reached native code");
      // The owner thread still lends it, and the resource keeps it until its release.
      Object owner = call(cells, "adopt", bytes, null, NativeBytes.of(confined.allocate(24), true));
      check(call(cells, "adoptedSum", owner).equals(24L), "the owner thread adopts its segment");
      check(call(cells, "adoptedRelease", owner) == NativeVoid.INSTANCE, "released");
    }
    check(call(cells, "counterLive").equals(live), "every adoption released");
  }
  /**
   * Two borrows with lengths of their own beside a pointer that passes through: the guest gives
   * the two buffers and the pointer, and the cell derives both lengths. {@code large} holds ones.
   */
  static void transfers(Function<String, NativeFunction> cells, byte[] large) throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment input = arena.allocate(4);
      input.fill((byte) 5);
      MemorySegment output = arena.allocate(3);
      MemorySegment copied = arena.allocate(ValueLayout.JAVA_LONG);
      NativePointer count = NativePointer.of(copied.address());
      // Native memory is lent in place, both ways.
      copied.set(ValueLayout.JAVA_LONG, 0, -1);
      check(call(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output, true), count).equals(15L), "transfer native");
      check(copied.get(ValueLayout.JAVA_LONG, 0) == 3 && output.get(ValueLayout.JAVA_BYTE, 2) == 5, "transfer wrote native memory in place");
      // The pointer beside the buffers keeps its own contract: here, nullable.
      check(call(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output, true), NativePointer.NULL).equals(15L), "transfer without a count");
      check(call(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output, true), NativeVoid.INSTANCE).equals(15L), "transfer with interop null");
      // Heap arrays, copied or pinned, in either position; a writable one is written back.
      byte[] small = new byte[5];
      check(call(cells, "transfer", new HeapBytes(new byte[] {1, 2, 3}, false), new HeapBytes(small, true), count).equals(6L), "transfer small heap");
      check(small[0] == 1 && small[2] == 3 && small[3] == 0 && copied.get(ValueLayout.JAVA_LONG, 0) == 3, "transfer wrote a copied array back");
      byte[] wide = new byte[large.length + 1];
      check(call(cells, "transfer", new HeapBytes(large, false), new HeapBytes(wide, true), count).equals((long) large.length), "transfer large heap");
      check(wide[0] == 1 && wide[large.length - 1] == 1 && wide[large.length] == 0 && copied.get(ValueLayout.JAVA_LONG, 0) == large.length, "transfer wrote a large array back");
      // Mixed kinds: a string or a heap array into native memory, native memory into a heap array.
      check(call(cells, "transfer", "abc", NativeBytes.of(output, true), count).equals(294L), "transfer string");
      check(output.get(ValueLayout.JAVA_BYTE, 0) == 'a' && output.get(ValueLayout.JAVA_BYTE, 2) == 'c', "transfer copied the string's bytes, unterminated");
      check(call(cells, "transfer", NativeBytes.of(input, false), new HeapBytes(small, true), NativePointer.NULL).equals(20L), "transfer native to heap");
      check(small[0] == 5 && small[3] == 5 && small[4] == 0, "transfer native to heap wrote back");
      // Either buffer may be empty.
      check(call(cells, "transfer", new HeapBytes(new byte[0], false), NativeBytes.of(output, true), count).equals(0L), "transfer empty input");
      check(copied.get(ValueLayout.JAVA_LONG, 0) == 0, "transfer empty input count");
      copied.set(ValueLayout.JAVA_LONG, 0, -1);
      check(call(cells, "transfer", NativeBytes.of(input, false), new HeapBytes(new byte[0], true), count).equals(0L), "transfer empty output");
      check(copied.get(ValueLayout.JAVA_LONG, 0) == 0, "transfer empty output count");
      // Both lengths are derived: the guest signature has the two buffers and the pointer only.
      rejects(cells, "transfer", NativeBytes.of(input, false), 4L, NativeBytes.of(output, true), 3, count);
      rejects(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output, true));
      // Each buffer keeps its own access rules, and a bare pointer has no size to derive.
      rejects(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output.asReadOnly(), true), count);
      rejects(cells, "transfer", NativeBytes.of(input, false), "text", count);
      rejects(cells, "transfer", NativePointer.of(input.address()), NativeBytes.of(output, true), count);
      rejects(cells, "transfer", NativeBytes.of(input, false), NativePointer.of(output.address()), count);
      rejects(cells, "transfer", NativeBytes.of(input, false), NativeBytes.of(output, true), 7);
      // A second borrow that fails releases the first: the next call's copies still work.
      rejects(cells, "transfer", "kept", 1, count);
      check(call(cells, "transfer", "ab", new HeapBytes(small, true), count).equals(195L), "transfer after a failed second borrow");
      check(small[0] == 'a' && small[1] == 'b' && small[2] == 5, "transfer after a failed second borrow wrote back");
    }
  }
  /** What cells_decode reports for an absent output buffer: the null pointer with capacity zero. */
  public static final long ABSENT = 1L << 32;
  /**
   * A nullable borrow: interop null, a null pointer or host null is an absent buffer, for which
   * the cell lends the null address and derives length zero. A buffer that is present, empty or
   * not, is lent as any other borrow is and never has the null address.
   */
  static void decodes(Function<String, NativeFunction> cells) throws Exception {
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment data = arena.allocate(3);
      data.fill((byte) 4);
      MemorySegment text = arena.allocate(2);
      check(call(cells, "decode", NativeBytes.of(data, false), NativeBytes.of(text, true)).equals(3L), "decode native");
      check(text.get(ValueLayout.JAVA_BYTE, 0) == 5 && text.get(ValueLayout.JAVA_BYTE, 1) == 5, "decode wrote native memory in place");
      // Absent, in each spelling a guest or a host has for it.
      check(call(cells, "decode", NativeBytes.of(data, false), NativeVoid.INSTANCE).equals(3L | ABSENT), "decode with interop null");
      check(call(cells, "decode", NativeBytes.of(data, false), NativePointer.NULL).equals(3L | ABSENT), "decode with the null pointer");
      check(cells.apply("decode").call(NativeBytes.of(data, false), null).equals(3L | ABSENT), "decode with host null");
      check(call(cells, "decode", "abc", NativeVoid.INSTANCE).equals(3L | ABSENT), "decode a string without an output");
      check(call(cells, "decode", new HeapBytes(new byte[0], false), NativeVoid.INSTANCE).equals(ABSENT), "decode nothing without an output");
      // Present and empty is not absent: every kind of empty buffer keeps a non-null address.
      check(call(cells, "decode", NativeBytes.of(data, false), new HeapBytes(new byte[0], true)).equals(3L), "decode into an empty heap array");
      check(call(cells, "decode", NativeBytes.of(data, false), NativeBytes.of(text.asSlice(2, 0), true)).equals(3L), "decode into empty native memory");
      // A heap output is copied and written back as for any writable borrow.
      byte[] small = new byte[4];
      check(call(cells, "decode", new HeapBytes(new byte[] {1, 2, 3}, false), new HeapBytes(small, true)).equals(3L), "decode heap");
      check(small[0] == 2 && small[2] == 4 && small[3] == 0, "decode wrote a copied array back");
      // One call site sees absent and present outputs in turn.
      NativeFunction site = cells.apply("decode");
      for (int i = 0; i < 6; i++) {
        Object output = (i & 1) == 0 ? NativeVoid.INSTANCE : new HeapBytes(small, true);
        check(INTEROP.execute(site, "ab", output).equals((i & 1) == 0 ? 2L | ABSENT : 2L), "decode alternating at " + i);
      }
      check(small[0] == 'a' + 1 && small[1] == 'b' + 1 && small[2] == 4, "decode alternating wrote back");
      // The length is derived, so the guest signature is the two buffers only.
      rejects(cells, "decode", NativeBytes.of(data, false));
      rejects(cells, "decode", NativeBytes.of(data, false), NativeVoid.INSTANCE, 0);
      // Only the nullable buffer may be absent, and a present one keeps every other rule: no
      // strings or read-only buffers for a writable borrow, and no bare pointer without a size.
      rejects(cells, "decode", NativeVoid.INSTANCE, NativeBytes.of(text, true));
      rejects(cells, "decode", NativeBytes.of(data, false), "text");
      rejects(cells, "decode", NativeBytes.of(data, false), NativeBytes.of(text.asReadOnly(), true));
      rejects(cells, "decode", NativeBytes.of(data, false), NativePointer.of(text.address()));
      rejects(cells, "decode", NativeBytes.of(data, false), 7);
    }
  }
  /** The sum cells_adopt records: the adopted bytes plus the key's, both unsigned. */
  static long sum(byte[]... parts) {
    long sum = 0;
    for (byte[] part : parts) for (byte b : part) sum += b & 0xff;
    return sum;
  }
  /**
   * A borrow held by the resource its create makes: the native side reads the adopted bytes after
   * the call, until its release, and once more during it. A copy (heap arrays, strings) is the
   * resource's own, so the guest's later writes and other calls' scratch copies do not reach it;
   * native memory is lent in place. The borrow ends exactly once, after the release, and at once
   * when the create fails.
   */
  static void adopts(Function<String, NativeFunction> cells, byte[] large) throws Exception {
    long live = (Long) call(cells, "counterLive");
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment result = arena.allocate(24);
      Object out = NativeBytes.of(result, true);
      // A small heap array, which a call borrow would copy onto the scratch stack.
      byte[] small = {1, 2, 3, 4};
      Object owner = call(cells, "adopt", new HeapBytes(small, false), "k", out);
      check(owner instanceof NativeResource r && r.type().equals("Adopted"), "adopted owner");
      check(result.get(ValueLayout.JAVA_LONG, 16) == 10 + 'k', "the call borrow is read during the call");
      check(result.get(ValueLayout.JAVA_LONG, 8) == 4, "derived length");
      check(call(cells, "counterLive").equals(live + 1), "one live adoption");
      // Later calls reuse the scratch stack; the held copy is elsewhere and stays intact.
      check(call(cells, "checksum", new HeapBytes(new byte[] {9, 9, 9, 9}, false)).equals(36L), "a later scratch copy");
      check(call(cells, "pair", "overwrite", "the scratch stack").equals(pair("overwrite", "the scratch stack")), "later C strings");
      small[0] = 100;
      check(call(cells, "adoptedSum", owner).equals(10L), "held copy intact after other calls and guest writes");
      // A large array is copied too, never pinned across calls.
      byte[] big = large.clone();
      Object bigOwner = call(cells, "adopt", new HeapBytes(big, false), null, out);
      java.util.Arrays.fill(big, (byte) 0);
      check(call(cells, "adoptedSum", bigOwner).equals(sum(large)), "large held copy intact");
      // Strings, Java and guest, are held as their UTF-8 bytes.
      Object text = call(cells, "adopt", "h\u00e9llo", null, out);
      check(call(cells, "adoptedSum", text).equals(sum("h\u00e9llo".getBytes(StandardCharsets.UTF_8))), "held Java string");
      Object guestText = call(cells, "adopt", guest("\u20acuro"), null, out);
      check(call(cells, "adoptedSum", guestText).equals(sum("\u20acuro".getBytes(StandardCharsets.UTF_8))), "held guest string");
      // Native memory is lent in place: the struct records the guest's own address.
      MemorySegment lent = arena.allocate(8);
      lent.fill((byte) 2);
      Object inPlace = call(cells, "adopt", NativeBytes.of(lent, false), new HeapBytes(new byte[] {1}, false), out);
      check(result.get(ValueLayout.JAVA_LONG, 0) == lent.address(), "native memory lent in place");
      check(call(cells, "adoptedSum", inPlace).equals(16L), "native memory read after the call");
      check(call(cells, "counterLive").equals(live + 5), "five live adoptions");
      // A failed create keeps nothing: the status is raised and the borrow ends at once.
      for (Object empty : new Object[] {new HeapBytes(new byte[0], false), "", NativeVoid.INSTANCE, NativePointer.NULL}) {
        try {
          call(cells, "adopt", empty, null, out);
          throw new AssertionError("an empty adoption returned");
        } catch (NativeStatusException failed) {
          check(failed.status() == 3, "adopt status carried");
        }
      }
      check(call(cells, "counterLive").equals(live + 5), "failed adoptions create nothing");
      // Release reads the bytes once more, then the borrow ends; a second release does nothing.
      check(call(cells, "adoptedRelease", owner) == NativeVoid.INSTANCE, "adopted released");
      check(call(cells, "adoptedLast").equals(10L), "bytes still held during release");
      check(call(cells, "adoptedRelease", owner) == NativeVoid.INSTANCE, "second release is a no-op");
      INTEROP.invokeMember(owner, "close");
      check(call(cells, "adoptedLast").equals(10L), "no second native release");
      rejects(cells, "adoptedSum", owner);
      // The owner is confined: another thread can neither close it nor end its borrow.
      Throwable[] failure = new Throwable[1];
      Thread other = new Thread(() -> {
        try { ((NativeResource) bigOwner).close(); } catch (Throwable t) { failure[0] = t; }
      });
      other.start();
      other.join();
      check(failure[0] instanceof NativeCellException, "confined close from another thread refused");
      check(call(cells, "adoptedSum", bigOwner).equals(sum(large)), "held copy survives a refused close");
      for (Object o : new Object[] {bigOwner, text, guestText, inPlace})
        check(call(cells, "adoptedRelease", o) == NativeVoid.INSTANCE, "released");
      check(call(cells, "adoptedLast").equals(16L), "in-place bytes read during release");
      check(call(cells, "counterLive").equals(live), "every adoption released");
      // Refused before anything is lent: a writable buffer is fine, a bare pointer has no size.
      rejects(cells, "adopt", NativePointer.of(lent.address()), null, out);
      rejects(cells, "adopt", 7, null, out);
      rejects(cells, "adopt", owner, null, out);
      check(call(cells, "counterLive").equals(live), "refused adoptions create nothing");
    }
  }
  public static void run(Function<String, NativeFunction> cells) throws Exception {
    // Host Java null bypasses guest interop values; exercise the public host call API.
    for (Object[] sample : new Object[][] {
        {"add", 1, null}, {"widen", 0, 0, 0, null}, {"scale", null, 2},
        {"peek", null}, {"strlen", null}, {"checksum", null}, {"fill", null, 1},
        {"transfer", null, new HeapBytes(new byte[1], true), NativePointer.NULL},
        {"transfer", new HeapBytes(new byte[1], false), null, NativePointer.NULL},
        {"decode", null, new HeapBytes(new byte[1], true)}}) {
      String name = (String) sample[0];
      try {
        cells.apply(name).call(java.util.Arrays.copyOfRange(sample, 1, sample.length));
        throw new AssertionError(name + " accepted host null");
      } catch (NativeCellException expected) {
        check(expected.getMessage().contains("got null"), name + " host null diagnostic");
      }
    }
    check(cells.apply("rawLength").call((Object) null).equals(0L), "nullable host null");
    batches(cells, new byte[600]);
    copyBackAfterClose(cells);
    check(call(cells, "add", 40, 2).equals(42), "add");
    check(call(cells, "add", 40L, 2.0).equals(42), "add from long and double");
    rejects(cells, "add", 1);
    rejects(cells, "add", 1, "two");
    rejects(cells, "add", 1, 2147483648L);
    long widened = (long) call(cells, "widen", 255, 65535, 4294967295L, true);
    check(widened == (255L | (65535L << 8) | (4294967295L << 24) | (1L << 56)), "widen " + widened);
    rejects(cells, "widen", 256, 0, 0, true);
    rejects(cells, "widen", 0, 0, 0, 1);
    check(call(cells, "scale", 1.5, 2).equals(3.0), "scale");
    check(call(cells, "lowByte", 0x1ff).equals(255), "lowByte");
    check(call(cells, "sleepyAdd", 1L, 2).equals(3L), "sleepyAdd");
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment cell = arena.allocate(ValueLayout.JAVA_LONG);
      NativePointer pointer = NativePointer.of(cell.address());
      check(call(cells, "poke", pointer, 7L) == NativeVoid.INSTANCE, "poke returns void");
      check(cell.get(ValueLayout.JAVA_LONG, 0) == 7, "poke wrote");
      check(call(cells, "peek", pointer).equals(7L), "peek");
      check(call(cells, "peek", NativeBytes.of(cell, true)).equals(7L), "peek through a buffer pointer");
      rejects(cells, "peek", NativeVoid.INSTANCE);
      rejects(cells, "peek", cell.address());
      MemorySegment text = arena.allocateFrom("abc");
      check(call(cells, "rawLength", text.address()).equals(3L), "raw pointer opt-in");
      check(call(cells, "rawLength", NativeVoid.INSTANCE).equals(0L), "nullable raw pointer");
      check(call(cells, "strlen", NativeBytes.of(text, false)).equals(3L), "strlen over native bytes");
      check(call(cells, "strlen", "héllo").equals(6L), "strlen encodes UTF-8");
      rejects(cells, "strlen", NativeVoid.INSTANCE);
      MemorySegment buffer = arena.allocate(8);
      check(call(cells, "fill", NativeBytes.of(buffer, true), 9) == NativeVoid.INSTANCE, "fill native");
      check(buffer.get(ValueLayout.JAVA_BYTE, 7) == 9, "fill wrote native memory in place");
      check(call(cells, "checksum", NativeBytes.of(buffer, false)).equals(72L), "checksum native");
      NativeBytes view = NativeBytes.of(buffer, true);
      INTEROP.writeBufferLong(view, java.nio.ByteOrder.LITTLE_ENDIAN, 0, 0x0102030405060708L);
      check(INTEROP.readBufferByte(view, 0) == 8 && INTEROP.readBufferByte(view, 7) == 1, "native byte reads");
      check(INTEROP.readBufferShort(view, java.nio.ByteOrder.BIG_ENDIAN, 0) == 0x0807, "native short big-endian");
      check(INTEROP.readBufferInt(view, java.nio.ByteOrder.LITTLE_ENDIAN, 4) == 0x01020304, "native int");
      INTEROP.writeBufferInt(view, java.nio.ByteOrder.BIG_ENDIAN, 0, 0x11223344);
      INTEROP.writeBufferShort(view, java.nio.ByteOrder.LITTLE_ENDIAN, 4, (short) 0x5566);
      INTEROP.writeBufferByte(view, 6, (byte) 0x77);
      check(INTEROP.readBufferLong(view, java.nio.ByteOrder.BIG_ENDIAN, 0) == 0x1122334466557701L, "native writes " + Long.toHexString(INTEROP.readBufferLong(view, java.nio.ByteOrder.BIG_ENDIAN, 0)));
      INTEROP.writeBufferDouble(view, java.nio.ByteOrder.LITTLE_ENDIAN, 0, 2.5);
      check(INTEROP.readBufferDouble(view, java.nio.ByteOrder.LITTLE_ENDIAN, 0) == 2.5, "native double");
      INTEROP.writeBufferFloat(view, java.nio.ByteOrder.BIG_ENDIAN, 4, 1.5f);
      check(INTEROP.readBufferFloat(view, java.nio.ByteOrder.BIG_ENDIAN, 4) == 1.5f, "native float");
      // Untrusted offsets and lengths never reach the image's word accesses.
      long before = INTEROP.readBufferLong(view, java.nio.ByteOrder.LITTLE_ENDIAN, 0);
      for (long offset : new long[] {-1, 8, 9, Long.MIN_VALUE, Long.MAX_VALUE, Long.MAX_VALUE - 7}) {
        outOfBounds(() -> INTEROP.readBufferByte(view, offset), "native byte read at " + offset);
        outOfBounds(() -> INTEROP.writeBufferByte(view, offset, (byte) 0), "native byte write at " + offset);
        outOfBounds(() -> INTEROP.readBufferLong(view, java.nio.ByteOrder.LITTLE_ENDIAN, offset), "native long read at " + offset);
      }
      outOfBounds(() -> INTEROP.readBufferLong(view, java.nio.ByteOrder.LITTLE_ENDIAN, 1), "native straddling long read");
      outOfBounds(() -> INTEROP.writeBufferInt(view, java.nio.ByteOrder.BIG_ENDIAN, 5, 0), "native straddling int write");
      outOfBounds(() -> INTEROP.readBuffer(view, 4, new byte[8], 0, 5), "native bulk read past the end");
      outOfBounds(() -> INTEROP.readBuffer(view, 0, new byte[8], 0, -1), "native bulk read of negative length");
      outOfBounds(() -> INTEROP.readBuffer(view, Long.MAX_VALUE, new byte[8], 0, 1), "native bulk read at a huge offset");
      check(INTEROP.readBufferLong(view, java.nio.ByteOrder.LITTLE_ENDIAN, 0) == before, "rejected writes left memory intact");
      rejects(cells, "fill", NativeBytes.of(buffer.asReadOnly(), true), 1);
    }
    // Two copied C strings in one call: both terminated, neither overwriting the other.
    check(call(cells, "pair", "héllo", "wörld!").equals(pair("héllo", "wörld!")), "pair of strings");
    check(call(cells, "pair", new HeapBytes("ab".getBytes(StandardCharsets.UTF_8), false), "xyz").equals(pair("ab", "xyz")), "pair heap and string");
    rejects(cells, "pair", "kept", 1);
    check(call(cells, "pair", "", "z").equals(pair("", "z")), "pair after a failed second borrow");
    check(call(cells, "checksum", new HeapBytes(new byte[] {1, 2, 3}, false)).equals(6L), "checksum heap");
    check(call(cells, "checksum", "abc").equals(294L), "checksum string");
    byte[] large = new byte[Borrow.pinThreshold() * 4];
    java.util.Arrays.fill(large, (byte) 1);
    check(call(cells, "checksum", new HeapBytes(large, false)).equals((long) large.length), "checksum pins or copies");
    // A truffle_buffer parameter is raw bytes beside other pointers: the guest passes the count,
    // nothing is terminated, and a large heap array is pinned in an image rather than copied.
    check(call(cells, "sumBytes", new HeapBytes(large, false), (long) large.length, NativePointer.NULL).equals((long) large.length), "sumBytes large heap");
    check(call(cells, "sumBytes", new HeapBytes(new byte[] {1, 2, 3}, false), 3L, NativePointer.NULL).equals(6L), "sumBytes small heap");
    check(call(cells, "sumBytes", "abc", 3L, NativePointer.NULL).equals(294L), "sumBytes string");
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment raw = arena.allocate(4);
      raw.fill((byte) 5);
      MemorySegment bias = arena.allocate(8);
      bias.set(java.lang.foreign.ValueLayout.JAVA_LONG, 0, 100L);
      check(call(cells, "sumBytes", NativeBytes.of(raw, false), 4L, NativePointer.of(bias.address())).equals(120L), "sumBytes native with bias");
      check(call(cells, "sumBytes", NativePointer.of(raw.address()), 2L, NativePointer.NULL).equals(10L), "sumBytes bare pointer");
    }
    utf16Inputs(cells);
    truffleData(cells);
    utf16NativeInputs(cells);
    alignment(cells, large);
    transfers(cells, large);
    decodes(cells);
    guestStrings(cells);
    // A call that blocks until its gate opens; here the gate is open before the call.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment held = arena.allocate(4);
      held.fill((byte) 3);
      MemorySegment gate = arena.allocate(8, 4);
      gate.set(ValueLayout.JAVA_INT, 4, 1);
      check(call(cells, "hold", NativeBytes.of(held, false), NativePointer.of(gate.address())).equals(12L), "hold");
      check(gate.get(ValueLayout.JAVA_INT, 0) == 1, "hold marked its entry");
      check(call(cells, "hold", new HeapBytes(new byte[] {1, 2}, false), NativeBytes.of(gate, true)).equals(3L), "hold of a heap array");
    }
    adopts(cells, large);
    check(call(cells, "fill", new HeapBytes(large, true), 7) == NativeVoid.INSTANCE, "fill heap");
    check(large[0] == 7 && large[large.length - 1] == 7, "fill wrote back");
    rejects(cells, "fill", new HeapBytes(large, false), 1);
    rejects(cells, "fill", "text", 1);
    rejects(cells, "fill", new HeapBytes(new byte[2], true), 256);
    check(call(cells, "counterLive").equals(0L), "no counters yet");
    Object counter = call(cells, "counterCreate", 5);
    check(counter instanceof NativeResource, "create returns an owner");
    check(call(cells, "counterNext", counter).equals(5L), "next");
    check(call(cells, "counterNext", counter).equals(6L), "next again");
    check(call(cells, "counterLive").equals(1L), "one live counter");
    check(call(cells, "counterDestroy", counter) == NativeVoid.INSTANCE, "destroy");
    check(call(cells, "counterLive").equals(0L), "destroyed");
    check(((NativeResource) counter).isClosed(), "closed");
    rejects(cells, "counterNext", counter);
    check(call(cells, "counterDestroy", counter) == NativeVoid.INSTANCE, "second destroy is a no-op");
    check(call(cells, "counterLive").equals(0L), "still destroyed once");
    check(call(cells, "counterCreate", -1) == NativeVoid.INSTANCE, "failed creation is null");
    rejects(cells, "counterDestroy", NativeVoid.INSTANCE);
    rejects(cells, "counterDestroy", NativePointer.of(16));
    // A create that takes pointers: another resource's handle and a pointer to plain memory.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment step = arena.allocate(8);
      step.set(ValueLayout.JAVA_LONG, 0, 5L);
      Object parent = call(cells, "counterCreate", 10);
      Object stepper = call(cells, "stepperCreate", parent, NativeBytes.of(step, false));
      check(stepper instanceof NativeResource r && r.type().equals("Stepper"), "stepper owner");
      check(call(cells, "counterLive").equals(2L), "counter and stepper live");
      check(call(cells, "stepperNext", stepper).equals(10L), "stepper reads its counter");
      check(call(cells, "counterNext", parent).equals(15L), "stepper advanced its counter");
      // The handle argument is typed by its pointer, not by resource: a closed parent, a null
      // and a failed creation are all reported, and nothing leaks.
      step.set(ValueLayout.JAVA_LONG, 0, 0L);
      check(call(cells, "stepperCreate", parent, NativeBytes.of(step, false)) == NativeVoid.INSTANCE, "failed stepper is null");
      rejects(cells, "stepperCreate", NativeVoid.INSTANCE, NativeBytes.of(step, false));
      rejects(cells, "stepperDestroy", parent);
      // An owner is taken only where its own resource is expected: a stepper's address read as
      // a counter, or the reverse, would be type confusion in native code.
      rejects(cells, "counterNext", stepper);
      rejects(cells, "stepperNext", parent);
      rejects(cells, "stepperCreate", stepper, NativeBytes.of(step, false));
      // A pointer to anything but a resource takes no owner: a live resource's state never reaches
      // a function that is not declared to take it, as a struct, a scalar, bytes or an opaque word.
      rejectsOwner(cells, "stepperCreate", parent, parent);
      rejectsOwner(cells, "peek", parent);
      rejectsOwner(cells, "poke", parent, 1L);
      rejectsOwner(cells, "rawLength", parent);
      rejectsOwner(cells, "strlen", parent);
      rejectsOwner(cells, "checksum", parent);
      rejectsOwner(cells, "sumBytes", parent, 0L, NativeVoid.INSTANCE);
      rejectsOwner(cells, "sumBytes", NativeBytes.of(step, false), 8L, parent);
      // The stepper keeps its counter open: closing the counter under it would leave the stepper
      // pointing at freed memory, so that is refused until the stepper is gone.
      rejects(cells, "counterDestroy", parent);
      check(call(cells, "counterLive").equals(2L), "parent survives a refused close");
      check(call(cells, "stepperNext", stepper).equals(16L), "stepper still usable");
      check(call(cells, "stepperDestroy", stepper) == NativeVoid.INSTANCE, "stepper destroyed");
      rejects(cells, "stepperNext", stepper);
      check(call(cells, "counterDestroy", parent) == NativeVoid.INSTANCE, "parent destroyed after its stepper");
      rejects(cells, "stepperCreate", parent, NativeBytes.of(step, false));
      check(call(cells, "counterLive").equals(0L), "both destroyed");
    }
    // Two constructors of one resource, each with the owner semantics of a single create, each
    // lending its guest buffer for the call only: the resource keeps what it computed.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment source = arena.allocate(3);
      source.set(ValueLayout.JAVA_BYTE, 0, (byte) 1);
      source.set(ValueLayout.JAVA_BYTE, 1, (byte) 2);
      source.set(ValueLayout.JAVA_BYTE, 2, (byte) 3);
      Object parsed = call(cells, "parseText", NativeBytes.of(source, false));
      check(parsed instanceof NativeResource r && r.type().equals("Parsed"), "parseText owner");
      source.set(ValueLayout.JAVA_BYTE, 0, (byte) 100);
      check(call(cells, "parsedValue", parsed).equals(6L), "parsed keeps its own value");
      byte[] request = {4, 5};
      Object analyzed = call(cells, "analyzeText", new HeapBytes(request, false), 3);
      check(analyzed instanceof NativeResource r && r.type().equals("Parsed"), "analyzeText owner");
      check(call(cells, "parsedValue", analyzed).equals(27L), "analyzed value");
      Object fromText = call(cells, "analyzeText", "ab", 1);
      check(call(cells, "parsedValue", fromText).equals(195L), "analyzed text");
      check(call(cells, "counterLive").equals(3L), "three parsed live");
      // An absent source reaches native code as null, which parseText reports as failure.
      check(call(cells, "parseText", NativeVoid.INSTANCE) == NativeVoid.INSTANCE, "absent source is null");
      check(call(cells, "analyzeText", new HeapBytes(request, false), 0) == NativeVoid.INSTANCE, "failed analyze is null");
      rejects(cells, "analyzeText", NativeVoid.INSTANCE, 1);
      check(call(cells, "counterLive").equals(3L), "failures leave nothing live");
      for (Object owner : new Object[] {parsed, analyzed, fromText})
        check(call(cells, "parsedRelease", owner) == NativeVoid.INSTANCE, "parsed released");
      check(call(cells, "parsedRelease", parsed) == NativeVoid.INSTANCE, "second release is a no-op");
      rejects(cells, "parsedValue", parsed);
      rejects(cells, "parsedRelease", NativeVoid.INSTANCE);
      check(call(cells, "counterLive").equals(0L), "parsed destroyed once each");
    }
    constructorWriteBack(cells);
    // Status plus out-pointer: the guest lends an 8-byte buffer for the slot and receives a copy;
    // a success status adopts the handle, any other is a guest error naming it, after the error
    // buffer received its message.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment slot = arena.allocate(8);
      byte[] message = new byte[32];
      Object window = call(cells, "windowOpen", 9, NativeBytes.of(slot, true), new HeapBytes(message, true));
      check(window instanceof NativeResource r && r.type().equals("Window"), "windowOpen owner");
      check(call(cells, "windowWidth", window).equals(9L), "window width");
      check(slot.get(ValueLayout.JAVA_LONG, 0) != 0, "the guest's slot received the handle");
      try {
        call(cells, "windowOpen", -1, NativeBytes.of(slot, true), new HeapBytes(message, true));
        throw new AssertionError("a failed windowOpen made an owner");
      } catch (NativeCellException expected) {
        check(expected.getMessage().contains("status 3"), expected.getMessage());
      }
      check(new String(message, 0, 14, StandardCharsets.US_ASCII).equals("negative width"), "window message");
      check(call(cells, "counterLive").equals(1L), "one window live");
      check(call(cells, "windowClose", window) == NativeVoid.INSTANCE, "window closed");
      check(call(cells, "counterLive").equals(0L), "window destroyed");
    }
    // Creates that report a status and write the resource through a parameter. The guest passes
    // a buffer for the struct, as a C caller would, and reads its fields from it afterwards; the
    // native side writes into memory the runtime owns and the buffer receives a copy.
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment result = arena.allocate(24);
      Object out = NativeBytes.of(result, true);
      Object layout = call(cells, "layoutCompile", new HeapBytes(new byte[] {5, 1}, false), out);
      check(layout instanceof NativeResource r && r.type().equals("Layout"), "layout owner");
      check(result.get(ValueLayout.JAVA_LONG, 0) == 2, "count beside the handle");
      check(result.get(ValueLayout.JAVA_LONG, 16) == 4, "capacity beside the handle");
      check(call(cells, "layoutByteWidth", layout).equals(5L), "byte handle accepts its owner");
      rejects(cells, "layoutRawWidth", layout);
      check(call(cells, "layoutRawWidth", NativePointer.of(((NativeResource) layout).address())).equals(5L), "raw pointer accepted");
      check(call(cells, "layoutWidth", layout).equals(5L), "layout usable");
      check(call(cells, "counterLive").equals(1L), "one live layout");
      // Every listed status is success.
      Object second = call(cells, "layoutCompile", new HeapBytes(new byte[] {2}, false), out);
      check(call(cells, "layoutWidth", second).equals(2L), "status 2 also creates");
      check(call(cells, "layoutRelease", second) == NativeVoid.INSTANCE, "second released");
      // Any other status is an error carrying it, and nothing is created.
      try {
        call(cells, "layoutCompile", new HeapBytes(new byte[0], false), out);
        throw new AssertionError("a failed create returned");
      } catch (NativeStatusException failed) {
        check(failed.status() == 7, "status carried");
        check(result.get(ValueLayout.JAVA_LONG, 0) == 0, "the struct is copied on failure too");
        check(INTEROP.isException(failed), "an ordinary guest error");
        check(INTEROP.readMember(failed, "status").equals(7L), "status member");
        check(failed.getMessage().equals("layoutCompile created no resource: status 7"), failed.getMessage());
      }
      // Success without a handle is reported, not wrapped.
      try {
        call(cells, "layoutCompile", new HeapBytes(new byte[] {(byte) 0xff}, false), out);
        throw new AssertionError("a create without a handle returned an owner");
      } catch (NativeStatusException unexpected) {
        throw new AssertionError("no status to report", unexpected);
      } catch (NativeCellException missing) {
        check(missing.getMessage().equals("layoutCompile reported success but wrote no resource"), missing.getMessage());
      }
      check(call(cells, "counterLive").equals(1L), "failed creates leave nothing");
      rejects(cells, "layoutWidth", NativeVoid.INSTANCE);
      check(call(cells, "layoutRelease", layout) == NativeVoid.INSTANCE, "layout released");
      rejects(cells, "layoutWidth", layout);
      rejects(cells, "layoutByteWidth", layout);
      // A result initialized in place: the struct is the resource and release takes it back.
      MemorySegment view = arena.allocate(16);
      Object memory = NativeBytes.of(view, true);
      Object owned = call(cells, "viewInit", new HeapBytes(new byte[] {1, 2, 3}, false), memory);
      check(owned instanceof NativeResource r && r.type().equals("View"), "view owner");
      check(call(cells, "viewSum", owned).equals(6L), "view usable through its owner");
      check(view.get(ValueLayout.JAVA_LONG, 0) == 6, "the guest reads the struct's fields");
      check(view.get(ValueLayout.JAVA_LONG, 8) != 0, "native state copied with them");
      check(call(cells, "counterLive").equals(1L), "one live view");
      // The resource does not live in the guest's buffer, so nothing the guest does with that
      // buffer reaches it: overwriting the copy changes nothing, and passing the same buffer
      // again makes a second, independent resource instead of a second owner of the first.
      view.fill((byte) 0x5a);
      check(call(cells, "viewSum", owned).equals(6L), "the resource is out of the guest's reach");
      Object again = call(cells, "viewInit", new HeapBytes(new byte[] {7}, false), memory);
      check(call(cells, "viewSum", again).equals(7L) && call(cells, "viewSum", owned).equals(6L), "independent resources");
      check(call(cells, "counterLive").equals(2L), "two live views");
      rejects(cells, "viewReuse", NativePointer.of(view.address()), 8L);
      check(call(cells, "viewReuse", again, 8L).equals(0), "successful reuse");
      check(call(cells, "viewSum", again).equals(8L), "same owner reads replacement");
      check(call(cells, "viewReuse", again, -1L).equals(-1), "failed reuse status");
      rejects(cells, "viewSum", again);
      check(call(cells, "viewRelease", again) == NativeVoid.INSTANCE, "consumed owner closes idempotently");
      check(call(cells, "counterLive").equals(1L), "failed reuse consumed exactly once");
      // An owner is not memory for a new resource, and neither is a pointer without a size, a
      // read-only buffer, or one too small for the struct: the create is not called for those.
      rejects(cells, "viewInit", new HeapBytes(new byte[] {1}, false), owned);
      rejects(cells, "viewInit", new HeapBytes(new byte[] {1}, false), NativePointer.of(view.address()));
      rejects(cells, "viewInit", new HeapBytes(new byte[] {1}, false), NativeBytes.of(view, false));
      rejects(cells, "viewInit", new HeapBytes(new byte[] {1}, false), NativeBytes.of(view.asSlice(0, 15), true));
      check(call(cells, "counterLive").equals(1L), "refused creates create nothing");
      // A heap buffer takes the copy as well as native memory does.
      byte[] heapView = new byte[16];
      Object onHeap = call(cells, "viewInit", new HeapBytes(new byte[] {4, 4}, false), new HeapBytes(heapView, true));
      check(heapView[0] == 8, "struct copied into a heap buffer");
      check(call(cells, "viewRelease", onHeap) == NativeVoid.INSTANCE, "heap-buffered view released");
      try {
        call(cells, "viewInit", new HeapBytes(new byte[0], false), NativeBytes.of(arena.allocate(16), true));
        throw new AssertionError("a failed init returned");
      } catch (NativeStatusException failed) {
        check(failed.status() == -1, "negative status carried");
      }
      check(call(cells, "viewReuse", owned, 9L).equals(0), "owner reused before explicit release");
      check(call(cells, "viewRelease", owned) == NativeVoid.INSTANCE, "replacement released");
      rejects(cells, "viewSum", owned);
      check(call(cells, "counterLive").equals(0L), "nothing left");
    }
    Object other = call(cells, "counterCreate", 1);
    INTEROP.invokeMember(other, "close");
    check(call(cells, "counterLive").equals(0L), "closed through the member");
    check(new String("ok".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8).equals("ok"), "sanity");
  }
  /**
   * Guest code over the seam's constants: each iteration reads {@code constants.Status.ok} through
   * interop, as a guest language does with constant member names, compares it with the result of
   * {@code add} and names that result through {@code StatusNames}. Compiled, the reads fold to the
   * number and the name to a constant, so the loop allocates nothing and never deoptimizes.
   */
  static final class GuestConstants extends NativeCell {
    static final int CALLS = 4096;
    private final Object constants;
    @Node.Child private InteropLibrary groups = InteropLibrary.getFactory().createDispatched(2);
    @Node.Child private InteropLibrary values = InteropLibrary.getFactory().createDispatched(2);
    @Node.Child private InteropLibrary numbers = InteropLibrary.getFactory().createDispatched(2);
    @Node.Child private InteropLibrary octets = InteropLibrary.getFactory().createDispatched(2);
    @Node.Child private InteropLibrary bytes = InteropLibrary.getFactory().createDispatched(2);
    @Node.Child private CellApiTruffle.add_Cell add = new CellApiTruffle.add_Cell();
    @Node.Child private CellApiTruffle.lowByte_Cell lowByte = new CellApiTruffle.lowByte_Cell();
    GuestConstants(Object constants) { super("guest:constants", 2); this.constants = constants; }
    @Override public Object execute(Object[] arguments) {
      long matches = 0, named = 0, folded = 0, unsigned = 0;
      try {
        for (int i = 0; i < CALLS; i++) {
          Object status = groups.readMember(constants, "Status");
          int ok = numbers.asInt(values.readMember(status, "ok"));
          int result = add.executeInt(arguments);
          if (result == ok) matches++;
          if (CellApiTruffle.StatusNames.name(result) != null) named++;
          // A read that folded is a compilation constant; the boundary lookup's result is not.
          if (CompilerDirectives.isCompilationConstant(ok)) folded++;
          // u8 255 from a cell and from constants() are the same int.
          int top = bytes.asInt(octets.readMember(groups.readMember(constants, "Octet"), "top"));
          if (lowByte.executeInt(new Object[] {0x1ffL}) == top) unsigned++;
        }
      } catch (InteropException e) {
        throw CompilerDirectives.shouldNotReachHere(e);
      }
      return new Object[] {matches, named, CompilerDirectives.inCompiledCode(), folded, unsigned};
    }
  }
  /**
   * The guest constants loop over {@code add(2, -2)}. With {@code compiled}, it must reach compiled
   * code, stay there for the rest of the run (no deoptimization), and allocate nothing beyond the
   * host call's own result array. Without, it runs interpreted (HotSpot with no compiler) for the
   * functional result only.
   */
  public static void guestConstants(Object constants, boolean compiled) throws Exception {
    // Functional checks first, through the uncached library a host or guest without caches uses.
    Object status = INTEROP.readMember(constants, "Status");
    check(INTEROP.readMember(status, "ok").equals(0), "constants.Status.ok");
    check(INTEROP.readMember(status, "five").equals(5), "constants.Status.five");
    check(INTEROP.readMember(constants, "LIMIT").equals(-2L), "u64 const is its raw long bits");
    check(INTEROP.readMember(INTEROP.readMember(constants, "Mode"), "high").equals(128), "u8 bit 7 is the int 128");
    Object top = INTEROP.readMember(INTEROP.readMember(constants, "Octet"), "top");
    check(top.equals(255), "u8 255 is the int 255");
    // An unsigned result with its high bit set equals its constant, as a guest compares them.
    check(CellApiTruffle.lowByte().call(0x1ffL).equals(top), "lowByte result equals constants.Octet.top");
    check(CellApiTruffle.OctetNames.name(255).toJavaStringUncached().equals("top"), "OctetNames.name(int)");
    check(CellApiTruffle.OctetNames.name((byte) -1).toJavaStringUncached().equals("top"), "OctetNames.name(byte)");
    check(CellApiTruffle.StatusNames.name(5).toJavaStringUncached().equals("five"), "StatusNames.name(5)");
    check(CellApiTruffle.StatusNames.name(1) == null, "an unlisted value has no name");
    NativeFunction loop = new GuestConstants(constants).function();
    var bean = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
    long thread = Thread.currentThread().threadId();
    boolean reached = false;
    for (int i = 0; i < 20 && !(compiled && reached); i++) reached = (Boolean) ((Object[]) loop.call(2, -2))[2];
    if (compiled && !reached) throw new AssertionError("guest constants loop did not run in compiled code");
    long before = bean.getThreadAllocatedBytes(thread);
    Object[] outcome = (Object[]) loop.call(2, -2);
    long allocated = bean.getThreadAllocatedBytes(thread) - before;
    check(outcome[0].equals((long) GuestConstants.CALLS), "guest constants matches: " + outcome[0]);
    check(outcome[1].equals((long) GuestConstants.CALLS), "guest constants names: " + outcome[1]);
    check(outcome[4].equals((long) GuestConstants.CALLS), "unsigned cell results equal their constant: " + outcome[4]);
    if (compiled) {
      if (!(Boolean) outcome[2]) throw new AssertionError("guest constants loop left compiled code");
      // The uncached boundary lookup also allocates nothing and never deoptimizes: only this
      // tells a folded read from an unfolded one.
      if (!outcome[3].equals((long) GuestConstants.CALLS)) throw new AssertionError("constants.Status.ok folded in " + outcome[3] + " of " + GuestConstants.CALLS + " compiled iterations");
      if (allocated > 1024) throw new AssertionError("guest constants loop allocated " + allocated + " bytes over " + GuestConstants.CALLS + " iterations");
      for (int i = 0; i < 1_000; i++)
        if (!(Boolean) ((Object[]) loop.call(2, -2))[2]) throw new AssertionError("guest constants loop deoptimized at " + i);
      System.out.println("guest constants folded and allocated " + allocated + " bytes over " + GuestConstants.CALLS + " compiled iterations");
    } else {
      System.out.println("guest constants read and named");
    }
  }
}
