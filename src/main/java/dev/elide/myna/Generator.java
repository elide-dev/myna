// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import dev.elide.myna.backend.*;
import dev.elide.myna.model.Seam;
import dev.elide.myna.model.Seam.Module;
import dev.elide.myna.serialize.Fingerprint;
import dev.elide.myna.validate.Validator;
import java.util.*;

public final class Generator {
  private Generator() {}

  public static SortedMap<String, String> generate(Module module, boolean strict) {
    return generate(module, strict, new Fingerprint(module));
  }

  /**
   * Validates and generates {@code module}, serializing and hashing it at most once: validation and
   * every backend share {@code abi}, which must have been computed for exactly {@code module}.
   */
  public static SortedMap<String, String> generate(Module module, boolean strict, Fingerprint abi) {
    return generate(module, strict, abi, false);
  }

  public static SortedMap<String, String> generate(
      Module module, boolean strict, Fingerprint abi, boolean rustOnly) {
    Validator.validate(module, strict, abi);
    if (!rustOnly && Seam.targetAbi(module.targetTriple()).rustOnly())
      throw new IllegalArgumentException(
          "target "
              + module.targetTriple()
              + " requires generate --rust-only: the C header, Java, Native Image and LLVM"
              + " outputs support 64-bit targets only");
    var outputs = new TreeMap<String, String>();
    outputs.put("seam.json", abi.json());
    outputs.put("seam.abi", abi.value() + "\n");
    if (module.functions().stream().anyMatch(f -> f.capture() != null)) {
      if (rustOnly)
        throw new IllegalArgumentException("capture requires C and Native Image output");
      outputs.put("seam-capture.c", CapturedImports.generate(module, abi));
    }
    if (module.functions().stream().anyMatch(Seam.Function::attaches)) {
      if (rustOnly)
        throw new IllegalArgumentException("isolate=attach requires Native Image output");
      outputs.put("seam-attach.c", AttachExports.generate(module, abi));
    }
    if (rustOnly) {
      var rust = new RustFfi().parts(module, abi);
      outputs.put("seam.rs", rust.records() + rust.checks());
      outputs.putAll(rust.files());
      if (RustFormats.applies(module))
        outputs.put(RustFormats.FILENAME, new RustFormats().generate(module));
      if (RustSnapshots.applies(module))
        outputs.put(RustSnapshots.FILENAME, new RustSnapshots().generate(module));
      return Collections.unmodifiableSortedMap(outputs);
    }
    if (module.functions().stream().anyMatch(f -> f.variadicAfter() != null))
      throw new IllegalArgumentException("variadic imports require generate --rust-only");
    if (module.formatsOnly()) {
      // No call boundary: the records and the formats/snapshots, nothing to link or bind.
      var rust = new RustFfi();
      outputs.put(rust.filename(module), rust.generate(module, abi));
      if (JavaConstants.applies(module)) {
        var constants = new JavaConstants();
        outputs.put(constants.filename(module), constants.generate(module));
      }
      if (RustFormats.applies(module))
        outputs.put(RustFormats.FILENAME, new RustFormats().generate(module));
      if (JavaFormats.applies(module)) outputs.putAll(new JavaFormats().generate(module));
      if (RustSnapshots.applies(module))
        outputs.put(RustSnapshots.FILENAME, new RustSnapshots().generate(module));
      if (JavaSnapshots.applies(module)) outputs.putAll(new JavaSnapshots().generate(module));
      return Collections.unmodifiableSortedMap(outputs);
    }
    var c = new CHeader();
    CHeader.Generated header = c.header(module, abi);
    outputs.put(c.filename(module), header.text());
    // seam.rs, and the same text split into records and implementer checks for a workspace
    // that defines the records in one crate and implements the imports in another.
    RustFfi.Parts rust = new RustFfi().parts(module, abi);
    outputs.put("seam.rs", rust.records() + rust.checks());
    outputs.putAll(rust.files());
    for (Backend backend : List.of(new JavaFfm(), new NativeImage()))
      outputs.put(backend.filename(module), backend.generate(module, abi));
    // The directives class embeds the seam.h just generated rather than building it again.
    var directives = new NativeImageDirectives();
    outputs.put(directives.filename(module), directives.withHeader(module, header));
    for (Backend backend :
        List.of(new NativeImageProperties(), new NativeImageForeign(), new Llvm()))
      outputs.put(backend.filename(module), backend.generate(module, abi));
    if (!module.ownedResources().isEmpty()
        || !module.callBorrows().isEmpty()
        // C string wrappers live in the ownership class too.
        || module.functions().stream()
            .anyMatch(
                f -> f.parameters().stream().anyMatch(p -> p.access() == Seam.Access.CSTRING))) {
      var ownership = new NativeOwnership();
      outputs.put(ownership.filename(module), ownership.generate(module));
    }
    if (JavaConstants.applies(module)) {
      var constants = new JavaConstants();
      outputs.put(constants.filename(module), constants.generate(module));
    }
    if (RustFormats.applies(module))
      outputs.put(RustFormats.FILENAME, new RustFormats().generate(module));
    if (JavaFormats.applies(module)) outputs.putAll(new JavaFormats().generate(module));
    if (RustSnapshots.applies(module))
      outputs.put(RustSnapshots.FILENAME, new RustSnapshots().generate(module));
    if (JavaSnapshots.applies(module)) outputs.putAll(new JavaSnapshots().generate(module));
    if (module.truffleConfig() != null) {
      var cells = new TruffleCells();
      outputs.put(cells.filename(module), cells.generate(module, abi));
    }
    return Collections.unmodifiableSortedMap(outputs);
  }
}
