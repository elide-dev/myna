// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.snapshots;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Cross-language equivalence driver for arena snapshots and discriminated sum-tables. */
public final class SnapshotsMain {
  private SnapshotsMain() {}

  private static byte[] buildFull() {
    HirWriter w1 = new HirWriter();
    int sMod = w1.string("core.math");
    int sAdd = w1.string("add");
    int sDoc = w1.string("Adds two numbers.");
    int symAdd = w1.reserveSymbol();
    int eTen = w1.addExpr_IntLit(0, 2, 10L, false);
    int eHex = w1.addExpr_IntLit(5, 9, 0x20L, true);
    int eSum = w1.addExpr_Binary(0, 9, (byte) 2, eTen, eHex);
    int eRec = w1.addExpr_Call(10, 20, symAdd, new int[] {eSum}, new double[] {1.5, -2.25});
    w1.putSymbol(
        symAdd,
        sAdd,
        sDoc,
        (short) 0b011,
        eRec,
        new int[] {symAdd},
        new int[] {10, 12, 15},
        new byte[] {(byte) 0xCA, (byte) 0xFE, (byte) 0xBA},
        (byte) -16,
        Long.MIN_VALUE);

    HirWriter w2 = new HirWriter();
    int sGreet = w2.string("greet");
    w2.string("add");
    int sHello = w2.string("hello caf\u00e9 \u2014 \uD83E\uDD80\u2713");
    int eStr = w2.addExpr_StrLit(30, 48, sHello);
    int eShlLhs = w2.addExpr_IntLit(50, 52, 3L, false);
    int eShl = w2.addExpr_Binary(50, 56, (byte) 16, eShlLhs, eShlLhs);
    int eXor = w2.addExpr_Binary(50, 60, (byte) 20, eShl, eShlLhs);
    int symGreet =
        w2.addSymbol(
            sGreet,
            HirWriter.NO_REF,
            (short) 0b101,
            eStr,
            new int[0],
            new int[0],
            new byte[0],
            (byte) -1,
            -20L);
    int sBits = w2.string("bits");
    int symBits =
        w2.addSymbol(
            sBits,
            HirWriter.NO_REF,
            (short) 0b001,
            eXor,
            new int[] {symGreet},
            new int[0],
            new byte[0],
            (byte) 16,
            16L);

    HirWriter.Remap remap = w1.merge(w2);
    int mappedGreet = remap.symbol(symGreet);
    int mappedBits = remap.symbol(symBits);
    int modUnit = w1.addModuleUnit(sMod, new int[] {symAdd, mappedGreet, mappedBits});
    byte[] out = w1.finishModuleUnit(3, modUnit);
    if (HirSnapshot.peekBytes(out).totalRows() != 12) {
      throw new AssertionError("expected peek totalRows=12");
    }
    byte[] badPeek = out.clone();
    ByteBuffer.wrap(badPeek).order(ByteOrder.LITTLE_ENDIAN).putInt(44, 4097);
    try {
      HirSnapshot.peekBytes(badPeek);
      throw new AssertionError("expected BadHeader for huge table_count");
    } catch (HirException e) {
      if (e.kind() != HirSnapshot.ERR_BAD_HEADER || e.offset() != 44L) {
        throw new AssertionError("unexpected peek failure: " + e);
      }
    }
    return out;
  }

  private static byte[] buildTiny() {
    HirTinyWriter w = new HirTinyWriter();
    int s0 = w.string("a");
    int s1 = w.string("b");
    int r0 = w.reserveTinyItem();
    int r1 = w.addTinyItem(s1, new byte[] {1, 2}, new int[] {7}, new int[] {r0});
    w.putTinyItem(r0, s0, new byte[] {9}, new int[] {3, 4}, new int[] {r1});
    return w.finish(r0);
  }

  static String dumpHir(HirSnapshot view) {
    StringBuilder out = new StringBuilder();
    out.append("hdr=")
        .append(view.apiLevel())
        .append(" strings=")
        .append(view.stringCount())
        .append(" mods=")
        .append(view.moduleUnitCount())
        .append(" exprs=")
        .append(view.exprCount())
        .append(" syms=")
        .append(view.symbolCount())
        .append('\n');
    if (view.rootTable() == HirSnapshot.TABLE_MODULE_UNIT) {
      int r = view.rootRow();
      List<Integer> syms = new ArrayList<>();
      for (int i = 0; i < view.moduleUnit_symbolsCount(r); i++) {
        syms.add(view.moduleUnit_symbolsAt(r, i));
      }
      out.append("root=ModuleUnit(")
          .append(r)
          .append(") name=")
          .append(view.moduleUnit_name(r))
          .append(" syms=")
          .append(syms)
          .append('\n');
    } else {
      int r = view.rootRow();
      out.append("root=Expr(").append(r).append(") tag=").append(view.exprTagEnum(r)).append('\n');
    }

    HirSnapshot.SymbolCursor sc = view.symbolCursor();
    while (sc.next()) {
      List<Integer> ov = new ArrayList<>();
      for (int i = 0; i < sc.overloadsCount(); i++) ov.add(sc.overloadsAt(i));
      List<Long> lines = new ArrayList<>();
      for (int i = 0; i < sc.lineTableCount(); i++) {
        lines.add(Integer.toUnsignedLong(sc.lineTableAt(i)));
      }
      List<Integer> meta = new ArrayList<>();
      for (byte b : sc.metadata()) meta.add(b & 0xff);
      String doc = sc.doc();
      String docStr = doc == null ? "None" : "Some(\"" + doc + "\")";
      int body = sc.body();
      String bodyStr = body == HirSnapshot.NO_REF ? "None" : "Some(" + body + ")";
      out.append("sym[")
          .append(sc.row())
          .append("] name=")
          .append(sc.name())
          .append(" doc=")
          .append(docStr)
          .append(" mods=")
          .append(Short.toUnsignedInt(sc.modifiers()))
          .append(" pol=")
          .append(sc.polarity())
          .append(" sent=")
          .append(sc.sentinel())
          .append(" body=")
          .append(bodyStr)
          .append(" ov=")
          .append(ov)
          .append(" lines=")
          .append(lines)
          .append(" meta=")
          .append(meta)
          .append('\n');
    }

    HirSnapshot.ExprCursor ec = view.exprCursor();
    while (ec.next()) {
      out.append("expr[")
          .append(ec.row())
          .append("] span=")
          .append(Integer.toUnsignedLong(ec.spanStart()))
          .append("..")
          .append(Integer.toUnsignedLong(ec.spanEnd()))
          .append(' ');
      switch (ec.tagEnum()) {
        case INT_LIT ->
            out.append("IntLit(")
                .append(ec.intLit_value())
                .append(',')
                .append(ec.intLit_hexLiteral())
                .append(")\n");
        case STR_LIT -> out.append("StrLit(").append(ec.strLit_text()).append(")\n");
        case BINARY ->
            out.append("Binary(")
                .append(Byte.toUnsignedInt(ec.binary_op()))
                .append(',')
                .append(ec.binary_lhs())
                .append(',')
                .append(ec.binary_rhs())
                .append(")\n");
        case CALL -> {
          List<Integer> args = new ArrayList<>();
          for (int i = 0; i < ec.call_argsCount(); i++) args.add(ec.call_argsAt(i));
          List<String> weights = new ArrayList<>();
          for (int i = 0; i < ec.call_weightsCount(); i++) {
            double w = ec.call_weightsAt(i);
            weights.add(w == (long) w ? String.format("%.1f", w) : Double.toString(w));
          }
          out.append("Call(sym=")
              .append(ec.call_callee())
              .append(",args=")
              .append(args)
              .append(",weights=[")
              .append(String.join(", ", weights))
              .append("])\n");
        }
      }
    }
    return out.toString();
  }

  private static void recordWriteError(StringBuilder out, String label, Runnable action) {
    try {
      action.run();
      throw new AssertionError("expected failure for " + label);
    } catch (HirException e) {
      out.append(label).append(' ').append(e.kindName()).append('\n');
    } catch (HirTinyException e) {
      out.append(label).append(' ').append(e.kindName()).append('\n');
    }
  }

  private static String writerErrors() {
    StringBuilder out = new StringBuilder();
    {
      HirTinyWriter w = new HirTinyWriter();
      w.string("s0");
      w.string("s1");
      recordWriteError(out, "too-many-strings", () -> w.string("s2"));
    }
    {
      HirTinyWriter w = new HirTinyWriter();
      int s = w.string("a");
      w.addTinyItem(s, new byte[0], new int[0], new int[0]);
      w.addTinyItem(s, new byte[0], new int[0], new int[0]);
      w.addTinyItem(s, new byte[0], new int[0], new int[0]);
      recordWriteError(
          out, "too-many-rows", () -> w.addTinyItem(s, new byte[0], new int[0], new int[0]));
    }
    {
      HirTinyWriter w = new HirTinyWriter();
      int s = w.string("a");
      recordWriteError(
          out,
          "bytes-too-long",
          () -> w.addTinyItem(s, new byte[] {1, 2, 3, 4, 5}, new int[0], new int[0]));
      recordWriteError(
          out,
          "list-too-long",
          () -> w.addTinyItem(s, new byte[0], new int[] {1, 2, 3}, new int[0]));
      int r = w.addTinyItem(s, new byte[0], new int[0], new int[0]);
      recordWriteError(
          out,
          "rows-too-long",
          () -> w.addTinyItem(s, new byte[0], new int[0], new int[] {r, r, r}));
    }
    {
      HirWriter w = new HirWriter();
      int e = w.addExpr_IntLit(0, 1, 1L, false);
      recordWriteError(out, "bad-enum", () -> w.addExpr_Binary(0, 1, (byte) 99, e, e));
      int s = w.string("x");
      recordWriteError(
          out,
          "bad-flags",
          () ->
              w.addSymbol(
                  s, -1, (short) 0x100, -1, new int[0], new int[0], new byte[0], (byte) 0, 0L));
      recordWriteError(
          out,
          "bad-i8-enum",
          () ->
              w.addSymbol(
                  s, -1, (short) 0, -1, new int[0], new int[0], new byte[0], (byte) -2, 0L));
      recordWriteError(
          out,
          "bad-i64-enum",
          () ->
              w.addSymbol(
                  s, -1, (short) 0, -1, new int[0], new int[0], new byte[0], (byte) 0, -2L));
    }
    {
      HirWriter w = new HirWriter();
      recordWriteError(out, "bad-string", () -> w.addExpr_StrLit(0, 1, 5));
      recordWriteError(out, "bad-ref", () -> w.addExpr_Binary(0, 1, (byte) 1, 1, 1));
      recordWriteError(out, "bad-root-ref", () -> w.finishModuleUnit(1, 0));
    }
    {
      HirWriter w = new HirWriter();
      int sym = w.reserveSymbol();
      int s = w.string("f");
      int m = w.addModuleUnit(s, new int[] {sym});
      recordWriteError(out, "unfilled-finish", () -> w.finishModuleUnit(1, m));
      HirWriter wOther = new HirWriter();
      recordWriteError(out, "unfilled-merge", () -> wOther.merge(w));
      w.putSymbol(sym, s, -1, (short) 0, -1, new int[0], new int[0], new byte[0], (byte) 0, 0L);
      recordWriteError(
          out,
          "already-populated",
          () ->
              w.putSymbol(
                  sym, s, -1, (short) 0, -1, new int[0], new int[0], new byte[0], (byte) 0, 0L));
    }
    {
      HirTinyWriter w = new HirTinyWriter();
      int s = w.string("x".repeat(240));
      int r = w.addTinyItem(s, new byte[] {1, 2, 3, 4}, new int[] {1, 2}, new int[0]);
      recordWriteError(out, "too-large", () -> w.finish(r));
    }
    return out.toString();
  }

  /**
   * Runs the requested equivalence subcommand.
   *
   * @param args the subcommand and file arguments
   * @throws Exception if an I/O or assertion failure occurs
   */
  public static void main(String[] args) throws Exception {
    switch (args[0]) {
      case "golden" -> {
        Path out = Path.of(args[1]);
        Files.write(out.resolve("hir-full.bin"), buildFull());
        Files.write(out.resolve("hirtiny.bin"), buildTiny());
      }
      case "dump" -> {
        byte[] raw = Files.readAllBytes(Path.of(args[1]));
        byte[] padded = new byte[raw.length + 11];
        System.arraycopy(raw, 0, padded, 7, raw.length);
        HirSnapshot bytesView = HirSnapshot.fromBytes(padded, 7, raw.length, hw -> hw <= 5);
        String dumpBytes = dumpHir(bytesView);
        try (Arena arena = Arena.ofConfined()) {
          MemorySegment seg = arena.allocate(Math.max(1L, raw.length), 8L);
          MemorySegment.copy(MemorySegment.ofArray(raw), 0L, seg, 0L, raw.length);
          HirSnapshot segView =
              HirSnapshot.fromSegment(seg.asSlice(0L, raw.length), hw -> hw <= 5);
          String dumpSeg = dumpHir(segView);
          if (!dumpBytes.equals(dumpSeg)) {
            throw new AssertionError("Bytes vs Segment dump mismatch");
          }
        }
        System.out.write(dumpBytes.getBytes(StandardCharsets.UTF_8));
        System.out.flush();
      }
      case "verdict" -> {
        for (int i = 1; i < args.length; i++) {
          Path p = Path.of(args[i]);
          String name = p.getFileName().toString();
          byte[] raw = Files.readAllBytes(p);
          if (name.startsWith("hirtiny-")) {
            int[] errBytes = HirTinySnapshot.checkBytes(raw, 0, raw.length);
            try (Arena arena = Arena.ofConfined()) {
              MemorySegment seg = arena.allocate(Math.max(1L, raw.length), 8L);
              if (raw.length > 0) {
                MemorySegment.copy(MemorySegment.ofArray(raw), 0L, seg, 0L, raw.length);
              }
              int[] errSeg = HirTinySnapshot.checkSegment(seg.asSlice(0L, raw.length));
              if (!Arrays.equals(errBytes, errSeg)) {
                throw new AssertionError(name + ": Bytes vs Segment verdict mismatch");
              }
            }
            if (errBytes == null) {
              HirTinySnapshot v = HirTinySnapshot.fromBytes(raw);
              System.out.println(name + " OK " + v.tinyItemCount());
            } else {
              System.out.println(
                  name
                      + " ERR "
                      + HirTinySnapshot.errorName(errBytes[0])
                      + " "
                      + Integer.toUnsignedLong(errBytes[1])
                      + " "
                      + errBytes[2]);
            }
          } else {
            int[] errBytes = HirSnapshot.checkBytes(raw, 0, raw.length, hw -> hw <= 5);
            try (Arena arena = Arena.ofConfined()) {
              MemorySegment seg = arena.allocate(Math.max(1L, raw.length), 8L);
              if (raw.length > 0) {
                MemorySegment.copy(MemorySegment.ofArray(raw), 0L, seg, 0L, raw.length);
              }
              int[] errSeg =
                  HirSnapshot.checkSegment(seg.asSlice(0L, raw.length), hw -> hw <= 5);
              if (!Arrays.equals(errBytes, errSeg)) {
                throw new AssertionError(name + ": Bytes vs Segment verdict mismatch");
              }
            }
            if (errBytes == null) {
              HirSnapshot v = HirSnapshot.fromBytes(raw, hw -> hw <= 5);
              System.out.println(name + " OK " + v.exprCount());
            } else {
              System.out.println(
                  name
                      + " ERR "
                      + HirSnapshot.errorName(errBytes[0])
                      + " "
                      + Integer.toUnsignedLong(errBytes[1])
                      + " "
                      + errBytes[2]);
            }
          }
        }
      }
      case "writer-errors" -> System.out.print(writerErrors());
      default -> throw new IllegalArgumentException("unknown mode: " + args[0]);
    }
  }
}
