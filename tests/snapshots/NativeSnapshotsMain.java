// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package fixture.snapshots;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.graalvm.nativeimage.UnmanagedMemory;
import org.graalvm.word.Pointer;
import org.graalvm.word.WordFactory;

/** SubstrateVM Native Image entry point exercising {@link HirNativeSnapshot} over unmanaged memory. */
public final class NativeSnapshotsMain {
  private NativeSnapshotsMain() {}

  /**
   * Validates and dumps or checks snapshot files from unmanaged native memory.
   *
   * @param args either a single snapshot path to dump or {@code verdict <paths...>}
   * @throws Exception if reading an input file fails
   */
  public static void main(String[] args) throws Exception {
    if (args[0].equals("verdict")) {
      for (int i = 1; i < args.length; i++) {
        Path p = Path.of(args[i]);
        String name = p.getFileName().toString();
        byte[] raw = Files.readAllBytes(p);
        Pointer mem = UnmanagedMemory.malloc(WordFactory.unsigned(Math.max(1, raw.length)));
        try {
          for (int b = 0; b < raw.length; b++) mem.writeByte(b, raw[b]);
          int[] err = HirNativeSnapshot.checkPointer(mem, raw.length, hw -> hw <= 5);
          if (err == null) {
            HirNativeSnapshot v = HirNativeSnapshot.fromPointer(mem, raw.length, hw -> hw <= 5);
            System.out.println(name + " OK " + v.exprCount());
          } else {
            System.out.println(
                name
                    + " ERR "
                    + HirSnapshot.errorName(err[0])
                    + " "
                    + Integer.toUnsignedLong(err[1])
                    + " "
                    + err[2]);
          }
        } finally {
          UnmanagedMemory.free(mem);
        }
      }
      return;
    }
    byte[] raw = Files.readAllBytes(Path.of(args[0]));
    Pointer mem = UnmanagedMemory.malloc(WordFactory.unsigned(Math.max(1, raw.length)));
    try {
      for (int i = 0; i < raw.length; i++) mem.writeByte(i, raw[i]);
      HirNativeSnapshot nativeView = HirNativeSnapshot.fromPointer(mem, raw.length, hw -> hw <= 5);
      // Verify zero-copy native string pointer matches decoded UTF-8 bytes
      for (int i = 0; i < nativeView.stringCount(); i++) {
        byte[] expected = nativeView.string(i).getBytes(StandardCharsets.UTF_8);
        Pointer sp = nativeView.stringPointer(i);
        for (int b = 0; b < expected.length; b++) {
          if (sp.readByte(b) != expected[b]) {
            throw new AssertionError("native stringPointer mismatch at string " + i);
          }
        }
      }
      System.out.print(SnapshotsMain.dumpHir(nativeView));
    } finally {
      UnmanagedMemory.free(mem);
    }
  }
}
