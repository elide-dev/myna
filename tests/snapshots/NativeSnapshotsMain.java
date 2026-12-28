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
   * Validates and dumps the given snapshot file from unmanaged native memory.
   *
   * @param args single path to an encoded {@code Hir} snapshot file
   * @throws Exception if reading the input file fails
   */
  public static void main(String[] args) throws Exception {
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
