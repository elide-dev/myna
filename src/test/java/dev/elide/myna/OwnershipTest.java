// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna;

import static org.junit.jupiter.api.Assertions.*;

import dev.elide.myna.backend.StaticJni;
import dev.elide.myna.frontend.Dsl;
import dev.elide.myna.model.Seam.RustBinding;
import dev.elide.myna.serialize.SeamJson;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class OwnershipTest {
  static String source() throws Exception {
    return Files.readString(Path.of("examples/ownership.seam"));
  }

  @Test
  void inPlaceConstructorsMayOverrideTheOutputParameter() throws Exception {
    String source = Files.readString(Path.of("tests/truffle/cells.seam"));
    String override = "viewSingle:output";
    var outputs = Generator.generate(Dsl.parse(source), true);
    assertTrue(outputs.get("seam.json").contains("\"createHandles\":{\"viewSingle\":\"output\"}"));
    String shared =
        source
            .replace(override, "viewSingle")
            .replace("param view type=u8", "param input type=u8")
            .replace("param output type=ptr<View>", "param view type=ptr<View>");
    assertFalse(
        Generator.generate(Dsl.parse(shared), true).get("seam.json").contains("createHandles"));
    for (String invalid :
        List.of(
            source.replace(override, "viewSingle"),
            source.replace(override, "viewSingle:"),
            source.replace(override, "viewSingle:missing"),
            source.replace(override, "viewSingle:output:data"),
            source.replace(override, "viewSingle:output,viewSingle:view"),
            source.replace("create=counterCreate ", "create=counterCreate:output "),
            source.replace("create=layoutCompile ", "create=layoutCompile:result "))) {
      assertThrows(
          IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(invalid), true));
    }
  }

  @Test
  void reuseRequiresAnExclusiveInPlaceStatusContract() throws Exception {
    String source = Files.readString(Path.of("tests/truffle/cells.seam"));
    assertTrue(SeamJson.canonical(Dsl.parse(source)).contains("\"reuse\":\"viewReuse\""));
    String handle = "param view type=ptr<View> nullable=false ownership=borrowed access=read_write";
    Generator.generate(
        Dsl.parse(
            source.replace(
                handle,
                handle + " align=16@explicit_contract dereferenceable=16@explicit_contract")),
        true);
    for (String invalid :
        List.of(
            source.replace(handle, handle + " align=32@explicit_contract"),
            source.replace(handle, handle + " dereferenceable=17@explicit_contract"),
            source.replace("reuse=viewReuse", "reuse=missing"),
            source.replace(
                "resource View representation=native threading=confined",
                "resource View representation=native threading=shared"),
            source.replace("reuse=viewReuse", "reuse=viewRelease"),
            source.replace(
                "symbol=cells_view_reuse return=i32", "symbol=cells_view_reuse return=void"),
            source.replace(
                "type=ptr<View> nullable=false ownership=borrowed access=read_write",
                "type=ptr<View> nullable=false ownership=borrowed access=write"))) {
      assertThrows(
          IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(invalid), true));
    }
  }

  @Test
  void generatesConsumerPolicyAndRustOwners() throws Exception {
    var module = Dsl.parse(source());
    var output = Generator.generate(module, true);
    String java = output.get("NativeApiOwnership.java"), rust = output.get("seam.rs");
    assertTrue(java.contains("interface ResourceFactory<T>"));
    assertTrue(java.contains("interface NativeBuffer"));
    assertFalse(java.contains("Cleaner"));
    assertFalse(java.contains("AutoCloseable"));
    assertTrue(java.contains("factory.adopt(address, DESTRUCTOR, null)"));
    assertTrue(java.contains("DESTRUCTOR.destroy(address)"));
    assertTrue(java.contains(".acquire(true)"));
    assertTrue(java.contains(".release(false)"));
    assertTrue(rust.contains("unsafe impl core::marker::Send for Ticket"));
    assertTrue(rust.contains("unsafe impl core::marker::Sync for Ticket"));
    assertTrue(rust.contains("impl core::ops::Drop for Ticket"));
    assertTrue(rust.contains("TicketBorrow<'owner>"));
    assertTrue(rust.contains("core::mem::forget(self);"));
    assertTrue(rust.contains("checksum(bytes: &[u8]) -> u64"));
    assertTrue(rust.contains("increment(bytes: &mut [u8])"));
    assertTrue(SeamJson.canonical(module).contains("\"threading\":\"shared\""));
    assertTrue(
        SeamJson.canonical(module.withTarget("x86_64-unknown-linux-gnu")).contains("\"borrows\""));
    assertEquals(module.resources(), module.withTarget("x86_64-unknown-linux-gnu").resources());
    var confined =
        Generator.generate(
            Dsl.parse(source().replace("threading=shared", "threading=confined")), true);
    assertFalse(confined.get("seam.rs").contains("unsafe impl core::marker::Send"));
    assertTrue(
        confined
            .get("NativeApiOwnership.java")
            .contains("factory.adopt(address, DESTRUCTOR, java.lang.Thread.currentThread())"));
    assertNotEquals(output.get("seam.abi"), confined.get("seam.abi"));
    assertFalse(output.get("seam.ll").contains("noalias"));
  }

  @Test
  void scalarConstructorsAndIntegerLengths() throws Exception {
    for (String length : new String[] {"u32", "i32", "i64"}) {
      var output =
          Generator.generate(
              Dsl.parse(
                  source()
                      .replace("param count type=u64", "param count type=" + length)
                      .replace(
                          "import ticketCreate symbol=ticket_create return=ptr<Ticket>"
                              + " error=no_failure nounwind=true@explicit_contract"
                              + " native_leaf=false@explicit_contract\n"
                              + "end",
                          "import ticketCreate symbol=ticket_create return=ptr<Ticket>"
                              + " error=no_failure nounwind=true@explicit_contract"
                              + " native_leaf=false@explicit_contract\n"
                              + "param size type=u64\n"
                              + "end")),
              true);
      assertTrue(output.get("seam.rs").contains("pub fn create(size: u64)"));
      assertTrue(
          output
              .get("NativeApiOwnership.java")
              .contains("create(ResourceFactory<T> factory, long arg0)"));
      if (!length.equals("i64"))
        assertTrue(
            output.get("NativeApiOwnership.java").contains("buffer length exceeds ABI range"));
    }
  }

  @Test
  void ownershipAndCallbackMetadataSurviveTargetOverride() throws Exception {
    String source =
        source()
            + "\n"
            + "callback Sink return=i32\n"
            + "param thread type=isolate_thread\n"
            + "param value type=usize\n"
            + "end\n"
            + "import runCallback return=void error=no_failure\n"
            + "param cb type=fn<Sink>\n"
            + "end\n";
    var original = Dsl.parse(source);
    var retargeted = original.withTarget("x86_64-unknown-linux-gnu");
    assertEquals(original.callbacks(), retargeted.callbacks());
    assertEquals(original.resources(), retargeted.resources());
    assertEquals(original.borrows(), retargeted.borrows());
    var output = Generator.generate(retargeted, true);
    assertTrue(output.get("seam.json").contains("\"callbacks\""));
    assertTrue(output.containsKey("NativeApiOwnership.java"));
    assertTrue(output.get("seam.rs").contains("TicketBorrow<'owner>"));
    assertTrue(output.get("NativeApi.java").contains("interface Sink"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "representation=native|representation=java",
        "threading=shared|threading=guess",
        "lifetime=call|lifetime=owner",
        "create=ticketCreate|create=missing",
        "destroy=ticketDestroy|destroy=ticketCreate",
        "resource Ticket|resource Missing",
        "return=ptr<Ticket>|return=i64",
        "ownership=transferred_to_callee|ownership=borrowed",
        "access=read_write\nend\n\n#|access=read\nend\n\n#",
        "borrow checksum bytes|borrow absent bytes",
        "borrow checksum bytes|borrow checksum missing",
        "length=count|length=bytes",
        "type=u64|type=f64",
        "nocapture=true@explicit_contract|nocapture=false@explicit_contract",
        "readonly=true@explicit_contract|readonly=false@explicit_contract",
        "ownership=borrowed|ownership=owned_by_caller",
        "access=read nocapture|access=write nocapture",
        "readonly=true@explicit_contract|readonly=true@heuristic",
        "type=ptr<u8>|type=ptr<i64>",
        "nullable=false ownership=borrowed|nullable=true ownership=borrowed"
            + " nonnull=true@explicit_contract",
        "readonly=true@explicit_contract|readonly=true@explicit_contract"
            + " noalias=true@explicit_contract",
        "resource Ticket representation|resource Ticket representation=native threading=shared"
            + " create=ticketCreate destroy=ticketDestroy\n"
            + "resource Ticket representation",
        "borrow checksum bytes length=count lifetime=call|borrow checksum bytes length=count"
            + " lifetime=call\n"
            + "borrow checksum bytes length=count lifetime=call",
        "nounwind=true@explicit_contract|nounwind=true@heuristic"
      })
  void rejectsUnsafeOrUnsupportedContractsEvenRelaxed(String mutation) throws Exception {
    String[] parts = mutation.split("\\|", -1);
    String original = source();
    assertTrue(original.contains(parts[0]), "mutation must affect fixture");
    String changed = original.replace(parts[0], parts[1]);
    assertThrows(
        IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(changed), false));
  }

  /** Two buffers with lengths of their own, one length ahead of its buffer, beside pointers. */
  static final String TRANSFER =
      "module transfers target=aarch64-apple-darwin java_class=Api\n"
          + "opaque Session\n"
          + "borrow transfer output length=capacity lifetime=call\n"
          + "borrow transfer input length=count lifetime=call\n"
          + "import transfer return=i32 error=no_failure nounwind=true@explicit_contract\n"
          + "  param session type=ptr<Session> nullable=false ownership=borrowed"
          + " access=read_write\n"
          + "  param input type=ptr<u8> nullable=false ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param count type=u64\n"
          + "  param capacity type=u32\n"
          + "  param output type=ptr<u8> nullable=false ownership=borrowed access=read_write"
          + " nocapture=true@explicit_contract\n"
          + "  param written type=ptr<u32> nullable=true ownership=borrowed access=write\n"
          + "  param flags type=u8\n"
          + "end\n";

  @Test
  void severalBuffersAcquireInParameterOrderAndReleaseInReverse() {
    String java = Generator.generate(Dsl.parse(TRANSFER), true).get("ApiOwnership.java");
    // Other pointers keep the raw binding's carriers; every buffer is acquired and validated in
    // parameter order and released in reverse, each in a finally of its own.
    assertTrue(
        java.contains(
            """
                public static int transfer(Api.Session arg0, NativeBuffer arg1, NativeBuffer arg4, org.graalvm.nativeimage.c.type.CIntPointer arg5, byte arg6) {
                    arg1.acquire(false);
                    try {
                        long length1 = arg1.byteSize();
                        long address1 = arg1.address();
                        if (length1 < 0 || (address1 == 0 && length1 != 0)) throw new IllegalArgumentException("invalid buffer extent");
                        org.graalvm.nativeimage.c.type.CCharPointer pointer1 = address1 == 0
                            ? Api.empty$() : org.graalvm.word.WordFactory.pointer(address1);
                        arg4.acquire(true);
                        try {
                            long length4 = arg4.byteSize();
                            if (length4 > 4294967295L) throw new IllegalArgumentException("buffer length exceeds ABI range");
                            long address4 = arg4.address();
                            if (length4 < 0 || (address4 == 0 && length4 != 0)) throw new IllegalArgumentException("invalid buffer extent");
                            org.graalvm.nativeimage.c.type.CCharPointer pointer4 = address4 == 0
                                ? Api.empty$() : org.graalvm.word.WordFactory.pointer(address4);
                            return Api.transfer(arg0, pointer1, length1, (int) length4, pointer4, arg5, arg6);
                        } finally {
                            arg4.release(true);
                            java.lang.ref.Reference.reachabilityFence(arg4);
                        }
                    } finally {
                        arg1.release(false);
                        java.lang.ref.Reference.reachabilityFence(arg1);
                    }
                }
            """),
        java);
    // Arrays: non-empty ones are pinned in turn and unpinned in reverse; empty ones get the dummy.
    assertTrue(
        java.contains(
            """
                /** Array convenience path; caller prevents conflicting concurrent array access.
                 * @param arg0 the call or array argument
                 * @param arg1 the call or array argument
                 * @param arg4 the call or array argument
                 * @param arg5 the call or array argument
                 * @param arg6 the call or array argument
                 * @return the native return value
                 */
                public static int transfer(Api.Session arg0, byte[] arg1, byte[] arg4, org.graalvm.nativeimage.c.type.CIntPointer arg5, byte arg6) {
                    long length1 = arg1.length;
                    long length4 = arg4.length;
                    org.graalvm.nativeimage.PinnedObject pin1 = length1 == 0 ? null : org.graalvm.nativeimage.PinnedObject.create(arg1);
                    try {
                        org.graalvm.nativeimage.c.type.CCharPointer pointer1 = pin1 == null
                            ? Api.empty$() : pin1.addressOfArrayElement(0);
                        org.graalvm.nativeimage.PinnedObject pin4 = length4 == 0 ? null : org.graalvm.nativeimage.PinnedObject.create(arg4);
                        try {
                            org.graalvm.nativeimage.c.type.CCharPointer pointer4 = pin4 == null
                                ? Api.empty$() : pin4.addressOfArrayElement(0);
                            return Api.transfer(arg0, pointer1, length1, (int) length4, pointer4, arg5, arg6);
                        } finally {
                            if (pin4 != null) pin4.close();
                        }
                    } finally {
                        if (pin1 != null) pin1.close();
                    }
                }
            """),
        java);
    // Plain try/finally only: these wrappers may sit on partially evaluated paths (#87).
    assertFalse(java.contains("try ("), java);
    assertFalse(java.contains("addSuppressed"), java);
    // A void result needs no early return when several arrays share one call site.
    String none =
        Generator.generate(Dsl.parse(TRANSFER.replace("return=i32", "return=void")), true)
            .get("ApiOwnership.java");
    assertTrue(
        none.contains(
            "                Api.transfer(arg0, pointer1, length1, (int) length4, pointer4, arg5,"
                + " arg6);\n"
                + "            } finally {\n"
                + "                if (pin4 != null) pin4.close();\n"),
        none);
    assertFalse(none.contains("return;") || none.contains("return Api."), none);
  }

  @Test
  void oneBufferBesidePointersKeepsTheSingleBufferWrapper() throws Exception {
    // The pointer the old rules rejected now passes through, in the binding's own carrier, and
    // the wrapper is otherwise what a single buffer has always produced.
    var before = Generator.generate(Dsl.parse(source()), true);
    var after =
        Generator.generate(
            Dsl.parse(
                source()
                    .replace(
                        "param count type=u64\nend\nborrow increment",
                        "param count type=u64\n"
                            + "  param extra type=ptr<void>\n"
                            + "  param words type=ptr<usize>\n"
                            + "  param names type=ptr<ptr<char>>\n"
                            + "  param ticket type=ptr<Ticket>\n"
                            + "end\nborrow increment")),
            true);
    String java = after.get("NativeApiOwnership.java");
    String signature =
        "(NativeBuffer arg0, org.graalvm.nativeimage.c.type.VoidPointer arg2,"
            + " org.graalvm.nativeimage.c.type.WordPointer arg3,"
            + " org.graalvm.nativeimage.c.type.CCharPointerPointer arg4,"
            + " NativeApi.Ticket arg5) {\n";
    assertTrue(java.contains("    public static long checksum" + signature), java);
    assertTrue(
        java.contains("return NativeApi.checksum(pointer, length, arg2, arg3, arg4, arg5);"), java);
    assertEquals(
        before.get("NativeApiOwnership.java"),
        java.replace(signature, "(NativeBuffer arg0) {\n")
            .replace(
                "     * @param arg2 the call or buffer argument\n"
                    + "     * @param arg3 the call or buffer argument\n"
                    + "     * @param arg4 the call or buffer argument\n"
                    + "     * @param arg5 the call or buffer argument\n",
                "")
            .replace(
                "(byte[] arg0, org.graalvm.nativeimage.c.type.VoidPointer arg2,"
                    + " org.graalvm.nativeimage.c.type.WordPointer arg3,"
                    + " org.graalvm.nativeimage.c.type.CCharPointerPointer arg4,"
                    + " NativeApi.Ticket arg5) {\n",
                "(byte[] arg0) {\n")
            .replace(
                "     * @param arg2 the call or array argument\n"
                    + "     * @param arg3 the call or array argument\n"
                    + "     * @param arg4 the call or array argument\n"
                    + "     * @param arg5 the call or array argument\n",
                "")
            .replace("(pointer, length, arg2, arg3, arg4, arg5);", "(pointer, length);"));
  }

  @Test
  void rustWrappersAreUnsafeOnlyWhenTheyPassPointers() throws Exception {
    String rust = Generator.generate(Dsl.parse(TRANSFER), true).get("seam.rs");
    assertTrue(
        rust.contains(
            """
                /// # Safety
                /// Every pointer other than a borrowed buffer must satisfy the raw function's requirements.
                pub unsafe fn transfer(session: *mut super::Session, input: &[u8], output: &mut [u8], written: *mut u32, flags: u8) -> i32 {
                    unsafe { super::transfer(session, input.as_ptr(), input.len() as u64, output.len().try_into().expect("buffer length exceeds ABI range"), output.as_mut_ptr(), written, flags) }
                }
            """),
        rust);
    // Scalars and buffers alone: the slices vouch for everything, so the wrapper stays safe.
    String scalars =
        Generator.generate(
                Dsl.parse(
                    TRANSFER
                        .replace(
                            "  param session type=ptr<Session> nullable=false ownership=borrowed"
                                + " access=read_write\n",
                            "")
                        .replace(
                            "  param written type=ptr<u32> nullable=true ownership=borrowed"
                                + " access=write\n",
                            "")),
                true)
            .get("seam.rs");
    assertTrue(
        scalars.contains(
            "    pub fn transfer(input: &[u8], output: &mut [u8], flags: u8) -> i32 {\n"
                + "        unsafe { super::transfer(input.as_ptr(), "),
        scalars);
    assertFalse(scalars.contains("# Safety"), scalars);
    // One buffer beside a pointer is unsafe for the same reason; without it nothing changes.
    String example = Generator.generate(Dsl.parse(source()), true).get("seam.rs");
    assertTrue(example.contains("    pub fn checksum(bytes: &[u8]) -> u64 {\n"), example);
    assertFalse(example.contains("pub unsafe fn checksum"), example);
    String pointer =
        Generator.generate(
                Dsl.parse(
                    source()
                        .replace(
                            "param count type=u64\nend\nborrow increment",
                            "param count type=u64\n  param seed type=ptr<u64> access=read\n"
                                + "end\nborrow increment")),
                true)
            .get("seam.rs");
    assertTrue(
        pointer.contains(
            "    pub unsafe fn checksum(bytes: &[u8], seed: *const u64) -> u64 {\n"
                + "        unsafe { super::checksum(bytes.as_ptr(), bytes.len() as u64, seed) }\n"),
        pointer);
    assertTrue(pointer.contains("    pub fn increment(bytes: &mut [u8]) {\n"), pointer);
  }

  @Test
  void writeOnlyBuffersAreWritableInEveryWrapper() throws Exception {
    String writeOnly = TRANSFER.replace("access=read_write nocapture", "access=write nocapture");
    assertNotEquals(TRANSFER, writeOnly);
    var expected = Generator.generate(Dsl.parse(TRANSFER), true);
    var actual = Generator.generate(Dsl.parse(writeOnly), true);
    // The declared access is part of the descriptor, and so of the fingerprint.
    assertTrue(actual.get("seam.json").contains("\"access\":\"WRITE\""));
    String was = expected.get("seam.abi").strip();
    String now = actual.get("seam.abi").strip();
    assertNotEquals(was, now);
    // Every wrapper treats the buffer exactly as it treats a read/write one: nothing relies on
    // the callee not reading it. Only the fingerprint constant differs.
    for (String file : List.of("ApiOwnership.java", "ApiFFM.java", "Api.java"))
      assertEquals(expected.get(file), actual.get(file).replace(now, was), file);
    String rust = actual.get("seam.rs");
    assertEquals(
        expected.get("seam.rs").substring(expected.get("seam.rs").indexOf("pub mod ownership")),
        rust.substring(rust.indexOf("pub mod ownership")).replace(now, was));
    assertTrue(rust.contains("output: &mut [u8]"), rust);
    assertTrue(rust.contains("output.as_mut_ptr()"), rust);
    String java = actual.get("ApiOwnership.java");
    assertTrue(java.contains("arg4.acquire(true);"), java);
    assertTrue(java.contains("arg4.release(true);"), java);
    assertTrue(
        actual
            .get("ApiFFM.java")
            .contains(
                "if (arg4.isReadOnly()) throw new IllegalArgumentException(\"writable segment"
                    + " required\");"));
    var jniExpected = StaticJni.generate(Dsl.parse(TRANSFER));
    var jni = StaticJni.generate(Dsl.parse(writeOnly));
    for (String file : List.of("ApiJNI.java", "seam-jni.c", "seam-jni.h", "seam-jni.rs"))
      assertEquals(jniExpected.get(file), jni.get(file).replace(now, was), file);
    assertTrue(
        jni.get("ApiJNI.java")
            .contains(
                "if (arg4.isReadOnly()) throw new IllegalArgumentException(\"writable buffer"
                    + " required\");"));
    // Cells: a writable borrow, written back when it was copied.
    String module = " java_class=Api";
    var cellsExpected =
        Generator.generate(
            Dsl.parse(TRANSFER.replace(module, module + " truffle_cells=true")), true);
    var cells =
        Generator.generate(
            Dsl.parse(writeOnly.replace(module, module + " truffle_cells=true")), true);
    assertEquals(
        cellsExpected.get("ApiTruffle.java"),
        cells
            .get("ApiTruffle.java")
            .replace(cells.get("seam.abi").strip(), cellsExpected.get("seam.abi").strip()));
    assertTrue(
        cells
            .get("ApiTruffle.java")
            .contains("new BytesCoercion(\"transfer\", \"output\", false, true, true);"));
    // An approved writeonly fact is an optimizer contract of its own; the wrappers ignore it.
    var declared =
        Generator.generate(
            Dsl.parse(
                writeOnly.replace(
                    "access=write nocapture=true@explicit_contract",
                    "access=write nocapture=true@explicit_contract"
                        + " writeonly=true@explicit_contract")),
            true);
    assertEquals(
        java, declared.get("ApiOwnership.java"), "the writeonly fact does not change a wrapper");
    assertTrue(declared.get("seam.ll").contains("writeonly"), declared.get("seam.ll"));
    assertFalse(actual.get("seam.ll").contains("writeonly"), actual.get("seam.ll"));
    // One write-only buffer on its own, beside scalars: a safe Rust fn over a mutable slice.
    String single =
        Generator.generate(
                Dsl.parse(
                    source().replace("access=read_write nocapture", "access=write nocapture")),
                true)
            .get("seam.rs");
    assertTrue(single.contains("    pub fn increment(bytes: &mut [u8]) {\n"), single);
  }

  @Test
  void borrowDeclarationOrderDoesNotChangeTheDescriptor() {
    var declared = Dsl.parse(TRANSFER);
    var swapped =
        Dsl.parse(
            TRANSFER.replace(
                "borrow transfer output length=capacity lifetime=call\n"
                    + "borrow transfer input length=count lifetime=call\n",
                "borrow transfer input length=count lifetime=call\n"
                    + "borrow transfer output length=capacity lifetime=call\n"));
    assertEquals(declared.borrows(), swapped.borrows());
    assertEquals(SeamJson.fingerprint(declared), SeamJson.fingerprint(swapped));
    assertEquals(Generator.generate(declared, true), Generator.generate(swapped, true));
    assertTrue(
        SeamJson.canonical(declared)
            .contains(
                "\"borrows\": [{\"function\":\"transfer\",\"parameter\":\"input\","
                    + "\"length\":\"count\",\"lifetime\":\"call\"},"
                    + "{\"function\":\"transfer\",\"parameter\":\"output\","
                    + "\"length\":\"capacity\",\"lifetime\":\"call\"}]"),
        SeamJson.canonical(declared));
  }

  /** Creates that take pointers: a record and a C string, then a parent resource's handle. */
  static final String CREATES =
      "module creates target=aarch64-apple-darwin java_class=Api\n"
          + "opaque Session\n"
          + "opaque Stream\n"
          + "struct Limits size=16 align=8\n"
          + "  field max_bytes type=u64 offset=0\n"
          + "  field max_depth type=u64 offset=8\n"
          + "end\n"
          + "resource Session representation=native threading=shared create=sessionCreate"
          + " destroy=sessionDestroy\n"
          + "resource Stream representation=native threading=confined create=streamCreate"
          + " destroy=streamDestroy\n"
          + "import sessionCreate symbol=session_create return=ptr<Session> error=no_failure"
          + " nounwind=true@explicit_contract native_leaf=false@explicit_contract\n"
          + "  param limits type=ptr<Limits> nullable=false ownership=borrowed access=read\n"
          + "  param name type=ptr<char> nullable=false ownership=borrowed access=read\n"
          + "end\n"
          + "import sessionDestroy symbol=session_destroy return=void error=no_failure"
          + " nounwind=true@explicit_contract native_leaf=false@explicit_contract\n"
          + "  param session type=ptr<Session> nullable=false ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n"
          + "import streamCreate symbol=stream_create return=ptr<Stream> error=no_failure"
          + " nounwind=true@explicit_contract native_leaf=false@explicit_contract\n"
          + "  param session type=ptr<Session> nullable=false ownership=borrowed"
          + " access=read_write\n"
          + "  param max_bytes type=u64\n"
          + "  param batch type=u16\n"
          + "end\n"
          + "import streamDestroy symbol=stream_destroy return=void error=no_failure"
          + " nounwind=true@explicit_contract native_leaf=false@explicit_contract\n"
          + "  param stream type=ptr<Stream> nullable=false ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n";

  @Test
  void resourceCreatesPassPointerArgumentsThrough() throws Exception {
    var output = Generator.generate(Dsl.parse(CREATES), true);
    // Native Image: the raw binding's carriers, by their qualified names.
    String java = output.get("ApiOwnership.java");
    assertTrue(
        java.contains(
            """
                    public static <T> T create(ResourceFactory<T> factory, Api.Limits arg0, org.graalvm.nativeimage.c.type.CCharPointer arg1) {
                        java.util.Objects.requireNonNull(factory);
                        long address = Api.sessionCreate(arg0, arg1).rawValue();
                        if (address == 0) return null;
                        return adoptUnsafe(address, factory);
                    }
            """),
        java);
    assertTrue(
        java.contains(
            """
                    public static <T> T create(ResourceFactory<T> factory, Api.Session arg0, long arg1, short arg2) {
                        java.util.Objects.requireNonNull(factory);
                        long address = Api.streamCreate(arg0, arg1, arg2).rawValue();
            """),
        java);
    assertTrue(java.contains("factory.adopt(address, DESTRUCTOR, null)"), java);
    assertTrue(
        java.contains("factory.adopt(address, DESTRUCTOR, java.lang.Thread.currentThread())"),
        java);
    // FFM: pointers are the raw binding's segments.
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " MemorySegment arg0, MemorySegment arg1) throws Throwable {\n"
                + "            java.util.Objects.requireNonNull(factory);\n"
                + "            MemorySegment address = binding.sessionCreate(arg0, arg1);\n"),
        ffm);
    assertTrue(
        ffm.contains(
            "        public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " MemorySegment arg0, long arg1, short arg2) throws Throwable {\n"
                + "            java.util.Objects.requireNonNull(factory);\n"
                + "            MemorySegment address = binding.streamCreate(arg0, arg1, arg2);\n"),
        ffm);
    // Rust: nothing vouches for a pointer argument or for how long the resource needs it.
    String rust = output.get("seam.rs");
    assertTrue(
        rust.contains(
            """
                    /// # Safety
                    /// Every pointer argument must satisfy the raw function's requirements, for as long
                    /// as the created resource depends on it.
                    pub unsafe fn create(limits: *const super::Limits, name: *const core::ffi::c_char) -> Option<Self> {
                        core::ptr::NonNull::new(unsafe { super::sessionCreate(limits, name) }).map(|pointer| Self { pointer, _thread: core::marker::PhantomData })
                    }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                    /// # Safety
                    /// Every pointer argument must satisfy the raw function's requirements, for as long
                    /// as the created resource depends on it.
                    pub unsafe fn create(session: *mut super::Session, max_bytes: u64, batch: u16) -> Option<Self> {
                        core::ptr::NonNull::new(unsafe { super::streamCreate(session, max_bytes, batch) }).map(|pointer| Self { pointer, _thread: core::marker::PhantomData })
                    }
            """),
        rust);
    // A create with scalar arguments only is the safe fn it has always been.
    String scalars =
        Generator.generate(
                Dsl.parse(
                    CREATES.replace(
                        "  param session type=ptr<Session> nullable=false ownership=borrowed"
                            + " access=read_write\n  param max_bytes",
                        "  param max_bytes")),
                true)
            .get("seam.rs");
    assertTrue(
        scalars.contains(
            "    impl Stream {\n"
                + "        pub fn create(max_bytes: u64, batch: u16) -> Option<Self> {\n"
                + "            core::ptr::NonNull::new(unsafe { super::streamCreate(max_bytes,"
                + " batch) })"),
        scalars);
    String example = Generator.generate(Dsl.parse(source()), true).get("seam.rs");
    assertTrue(example.contains("        pub fn create() -> Option<Self> {\n"), example);
    assertFalse(example.contains("pub unsafe fn create"), example);
    // Relaxed mode accepts the same shapes.
    assertEquals(output, Generator.generate(Dsl.parse(CREATES), false));
  }

  /** Two constructors of one resource, each with a call-scoped buffer, and a nullable release. */
  static final String CONSTRUCTORS =
      "module constructors target=aarch64-apple-darwin java_class=Api\n"
          + "opaque Parsed\n"
          + "resource Parsed representation=native threading=shared create=parse,analyze"
          + " destroy=release\n"
          + "borrow parse source length=length lifetime=call\n"
          + "borrow analyze request length=length lifetime=call\n"
          + "import parse return=ptr<Parsed> error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param source type=ptr<u8> nullable=true ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param length type=u64\n"
          + "end\n"
          + "import analyze return=ptr<Parsed> error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param request type=ptr<u8> nullable=false ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param length type=u32\n"
          + "  param options type=ptr<u64> nullable=true ownership=borrowed access=read\n"
          + "end\n"
          + "import release return=void error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param parsed type=ptr<Parsed> nullable=true ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n";

  @Test
  void severalConstructorsAreNamedAfterTheirImportsAndLendTheirBuffers() {
    var module = Dsl.parse(CONSTRUCTORS);
    var output = Generator.generate(module, true);
    assertEquals(output, Generator.generate(Dsl.parse(CONSTRUCTORS), false));
    assertEquals(List.of("parse", "analyze"), module.resources().getFirst().creates());
    // seam.json lists several constructors; one keeps its string form.
    assertTrue(
        output.get("seam.json").contains("\"create\":[\"parse\",\"analyze\"],\"destroy\""),
        output.get("seam.json"));
    var single =
        Dsl.parse(
            CONSTRUCTORS
                .replace("create=parse,analyze", "create=parse")
                .replace("borrow analyze request length=length lifetime=call\n", ""));
    assertTrue(SeamJson.canonical(single).contains("\"create\":\"parse\","));
    assertNotEquals(SeamJson.fingerprint(module), SeamJson.fingerprint(single));
    // A nullable release carries no nonnull fact; a constructor's buffer keeps its own facts.
    String ll = output.get("seam.ll");
    assertTrue(ll.contains("declare void @release(ptr %parsed) nounwind"), ll);
    assertTrue(
        ll.contains("declare ptr @parse(ptr captures(none) readonly %source, i64 %length)"), ll);
    // Rust: one associated function per constructor, lending each slice through the buffer
    // wrapper of its import; only the one that passes another pointer through is unsafe.
    String rust = output.get("seam.rs");
    assertTrue(
        rust.contains(
            """
                    pub fn parse(source: Option<&[u8]>) -> Option<Self> {
                        core::ptr::NonNull::new(self::parse(source)).map(|pointer| Self { pointer, _thread: core::marker::PhantomData })
                    }
                    /// # Safety
                    /// Every pointer argument other than a borrowed buffer must satisfy the raw function's requirements, for as long
                    /// as the created resource depends on it.
                    pub unsafe fn analyze(request: &[u8], options: *const u64) -> Option<Self> {
                        core::ptr::NonNull::new(unsafe { self::analyze(request, options) }).map(|pointer| Self { pointer, _thread: core::marker::PhantomData })
                    }
            """),
        rust);
    assertTrue(
        rust.contains("    pub fn parse(source: Option<&[u8]>) -> *mut super::Parsed {\n"), rust);
    assertFalse(rust.contains("fn create("), rust);
    // Native Image: one static per constructor and carrier, over the import's buffer wrappers.
    String java = output.get("ApiOwnership.java");
    for (String buffer : new String[] {"NativeBuffer", "byte[]"}) {
      assertTrue(
          java.contains(
              "        public static <T> T parse(ResourceFactory<T> factory, "
                  + buffer
                  + " arg0) {\n"
                  + "            java.util.Objects.requireNonNull(factory);\n"
                  + "            long address = ApiOwnership.parse(arg0).rawValue();\n"
                  + "            if (address == 0) return null;\n"
                  + "            return adoptUnsafe(address, factory);\n"),
          java);
      assertTrue(
          java.contains(
              "        public static <T> T analyze(ResourceFactory<T> factory, "
                  + buffer
                  + " arg0, org.graalvm.nativeimage.c.type.CLongPointer arg2) {\n"),
          java);
    }
    assertTrue(java.contains("    public static Api.Parsed parse(NativeBuffer arg0) {\n"), java);
    assertFalse(java.contains(" create("), java);
    // FFM: one static per constructor, taking a segment for each buffer.
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public static <T> T parse(LibraryBinding binding, ResourceFactory<T> factory,"
                + " MemorySegment arg0) throws Throwable {\n"
                + "            java.util.Objects.requireNonNull(factory);\n"
                + "            MemorySegment address = binding.parse(arg0);\n"),
        ffm);
    assertTrue(
        ffm.contains(
            "        public static <T> T analyze(LibraryBinding binding, ResourceFactory<T>"
                + " factory, MemorySegment arg0, MemorySegment arg2) throws Throwable {\n"
                + "            java.util.Objects.requireNonNull(factory);\n"
                + "            MemorySegment address = binding.analyze(arg0, arg2);\n"),
        ffm);
    // One constructor keeps the name create, and its call buffers too.
    var one = Generator.generate(single, true);
    assertTrue(one.get("seam.rs").contains("pub fn create(source: Option<&[u8]>) -> Option<Self>"));
    assertTrue(
        one.get("ApiOwnership.java")
            .contains("public static <T> T create(ResourceFactory<T> factory, NativeBuffer arg0)"));
    assertTrue(
        one.get("ApiFFM.java")
            .contains(
                "public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                    + " MemorySegment arg0)"));
    // Truffle: every constructor's cell returns an owner and lends its buffer for the call.
    String cells =
        Generator.generate(
                Dsl.parse(
                    CONSTRUCTORS.replace("java_class=Api", "java_class=Api truffle_cells=true")),
                true)
            .get("ApiTruffle.java");
    for (String name : new String[] {"parse", "analyze"}) {
      int start = cells.indexOf("class " + name + "_Cell");
      String cell = cells.substring(start, cells.indexOf("public static final class", start + 1));
      assertTrue(cell.contains("new NativeResource(\"Parsed\", created, DESTRUCTOR"), cell);
      assertTrue(cell.contains("@Node.Child private BytesCoercion coerce_"), cell);
      assertTrue(cell.contains(".release();"), cell);
    }
  }

  @Test
  void createCellsDestroyWhatTheyMadeWhenAWriteBackFails() {
    // A writable call buffer on a constructor: its write-back runs after the owner exists.
    String writable =
        CONSTRUCTORS
            .replace("java_class=Api", "java_class=Api truffle_cells=true")
            .replace(
                "  param request type=ptr<u8> nullable=false ownership=borrowed access=read"
                    + " nocapture=true@explicit_contract readonly=true@explicit_contract\n",
                "  param request type=ptr<u8> nullable=false ownership=borrowed access=read_write"
                    + " nocapture=true@explicit_contract\n");
    String cells = Generator.generate(Dsl.parse(writable), true).get("ApiTruffle.java");
    String analyze =
        cells.substring(
            cells.indexOf("class analyze_Cell"),
            cells.indexOf("public static final class", cells.indexOf("class analyze_Cell") + 1));
    assertTrue(analyze.contains("NativeResource owner$ = null;\n"), analyze);
    assertTrue(
        analyze.contains("NativeResource resource = owner$ = new NativeResource(\"Parsed\""),
        analyze);
    assertTrue(
        analyze.contains("NativeResource.closeOnFailure(borrow_request, primary$);"), analyze);
    assertTrue(analyze.contains("NativeResource.closeOnFailure(owner$, failure);"), analyze);
    assertTrue(analyze.contains("throw failure;"), analyze);
    // A read-only buffer cannot fail its release: that cell is unchanged.
    String parse =
        cells.substring(
            cells.indexOf("class parse_Cell"),
            cells.indexOf("public static final class", cells.indexOf("class parse_Cell") + 1));
    assertFalse(parse.contains("owner$"), parse);
    // The same for a create that reports a status through a handle.
    String handles =
        Generator.generate(
                Dsl.parse(
                    HANDLES.replace(
                        "  param schema type=ptr<u8> nullable=false ownership=borrowed access=read"
                            + " nocapture=true@explicit_contract readonly=true@explicit_contract\n",
                        "  param schema type=ptr<u8> nullable=false ownership=borrowed"
                            + " access=read_write nocapture=true@explicit_contract\n")),
                true)
            .get("ApiTruffle.java");
    assertTrue(
        handles.contains("NativeResource resource = owner$ = new NativeResource(\"Layout\""),
        handles);
    assertTrue(handles.contains("NativeResource.closeOnFailure(owner$, failure);"), handles);
  }

  @Test
  void callBorrowsOnPointerResultsNeedADeclaredConstructor() {
    // Without the resource, nothing ties the returned pointer to a fresh allocation.
    String plain =
        CONSTRUCTORS.replace(
            "resource Parsed representation=native threading=shared create=parse,analyze"
                + " destroy=release\n",
            "");
    assertEquals(
        "call borrow cannot return a pointer: analyze request",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(plain), true))
            .getMessage());
    // A constructor of another resource is no constructor of this one.
    String other =
        CONSTRUCTORS
            .replace("create=parse,analyze", "create=parse")
            .replace("import analyze return=ptr<Parsed>", "import analyze return=ptr<u64>");
    assertEquals(
        "call borrow cannot return a pointer: analyze request",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(other), true))
            .getMessage());
    // Several constructors are named after their imports, so none may shadow an owner's member.
    String shadow = CONSTRUCTORS.replace("analyze", "borrow");
    assertEquals(
        "a resource constructor's wrapper is named after its import, which borrow shadows:"
            + " Parsed create=parse,borrow",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(shadow), true))
            .getMessage());
  }

  @Test
  void rustImplementationTraitIsOptIn() throws Exception {
    String plain = Files.readString(Path.of("tests/ownership/ownership.seam"));
    String opted =
        plain.replace("java_class=NativeApi", "java_class=NativeApi rust_implementation=trait");
    var before = Generator.generate(Dsl.parse(plain), true);
    var after = Generator.generate(Dsl.parse(opted), true);
    assertFalse(before.get("seam.rs").contains("Implementation"));
    assertFalse(before.get("seam.json").contains("rustImplementation"));
    assertTrue(after.get("seam.json").contains("\"rustImplementation\": \"trait\""));
    assertNotEquals(before.get("seam.abi"), after.get("seam.abi"));
    // Only the Rust files and the fingerprint they carry change.
    for (var entry : before.entrySet())
      if (!entry.getKey().endsWith(".rs")
          && !entry.getKey().equals("seam.json")
          && !entry.getKey().equals("seam.abi"))
        assertEquals(
            entry.getValue().replace(SeamJson.fingerprint(Dsl.parse(plain)), ""),
            after.get(entry.getKey()).replace(SeamJson.fingerprint(Dsl.parse(opted)), ""),
            entry.getKey());
    String rust = after.get("seam.rs");
    String trait = rust.substring(rust.indexOf("pub trait OwnershipDemoImplementation {"));
    trait = trait.substring(0, trait.indexOf("\n}\n") + 1);
    for (String line :
        List.of(
            "    type Parsed: Send + Sync;",
            "    type Ticket: Send + Sync;",
            "    fn checksum(bytes: &[u8]) -> u64;",
            "    fn decode(data: &[u8], text: Option<&mut [u8]>) -> u64;",
            "    fn increment(bytes: &mut [u8]);",
            "    fn tally(bytes: Option<&[u8]>) -> u64;",
            "    fn transfer(input: &[u8], output: &mut [u8], copied: *mut u64) -> u64;",
            "    fn analyze(request: &[u8], scale: u8) -> Option<Box<Self::Parsed>>;",
            "    fn parse(source: Option<&[u8]>) -> Option<Box<Self::Parsed>>;",
            "    fn release(parsed: Option<Box<Self::Parsed>>);",
            "    fn parsedValue(parsed: &Self::Parsed) -> u64;",
            "    fn ticketCreate() -> Option<Box<Self::Ticket>>;",
            "    fn ticketDestroy(ticket: Box<Self::Ticket>);",
            "    fn liveCount() -> i64;"))
      assertTrue(trait.contains(line + "\n"), line + "\n" + trait);
    assertTrue(
        rust.contains(
            """
                    pub unsafe extern "C" fn buffer_decode(data: *const u8, length: u64, text: *mut u8, capacity: u32) -> u64 {
                        let data = unsafe { myna_implementation::slice(data, myna_implementation::signed(length as i64)) };
                        let text = unsafe { myna_implementation::optional_mut(text, capacity as usize) };
                        <$implementation as OwnershipDemoImplementation>::decode(data, text)
                    }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                    pub unsafe extern "C" fn ticket_destroy(ticket: *mut $($seam)::+::Ticket) {
                        if ticket.is_null() {
                            ::core::debug_assert!(false, "ticketDestroy: null Ticket");
                            return;
                        }
            """),
        rust);
    // A signed length is checked before it becomes a slice's.
    String signed =
        Generator.generate(
                Dsl.parse(
                    opted.replace(
                        "param count type=u64\nend\nborrow increment",
                        "param count type=i64\nend\nborrow increment")),
                true)
            .get("seam.rs");
    assertTrue(signed.contains("myna_implementation::signed(count as i64)"), signed);
    // The generated items cannot be shadowed, and the option takes one value.
    assertEquals(
        "rust_implementation=trait names OwnershipDemoImplementation, which a declaration"
            + " shadows",
        assertThrows(
                IllegalArgumentException.class,
                () ->
                    Generator.generate(
                        Dsl.parse(
                            opted.replace(
                                "opaque Ticket\n",
                                "opaque Ticket\nopaque OwnershipDemoImplementation\n")),
                        true))
            .getMessage());
    assertEquals(
        "rust_implementation=trait names Box, which a declaration shadows",
        assertThrows(
                IllegalArgumentException.class,
                () ->
                    Generator.generate(
                        Dsl.parse(opted.replace("opaque Ticket\n", "opaque Ticket\nopaque Box\n")),
                        true))
            .getMessage());
    // Shared resources must be Send + Sync; a confined one has no bound.
    assertTrue(trait.contains("    type Parsed: Send + Sync;\n"), trait);
    assertTrue(
        Generator.generate(Dsl.parse(opted.replace("threading=shared", "threading=confined")), true)
            .get("seam.rs")
            .contains("    type Parsed;\n"));
    // A 64-bit length is guarded, and a null resource argument aborts rather than dereferenced.
    assertTrue(
        rust.contains(
            "myna_implementation::slice(bytes, myna_implementation::signed(count as i64))"),
        rust);
    assertTrue(
        rust.contains("if parsed.is_null() { ::core::panic!(\"parsedValue: null Parsed\") }\n"),
        rust);
    assertTrue(
        assertThrows(
                IllegalArgumentException.class,
                () ->
                    Dsl.parse(
                        plain.replace(
                            "java_class=NativeApi",
                            "java_class=NativeApi rust_implementation=yes")))
            .getMessage()
            .endsWith("rust_implementation is trait or const: yes"));
    assertEquals(
        Dsl.parse(opted).rustImplementation(),
        Dsl.parse(opted).withTarget("x86_64-unknown-linux-gnu").rustImplementation());
  }

  static String bound() throws Exception {
    return Files.readString(Path.of("tests/ownership/bound.seam"));
  }

  @Test
  void rustImplementationConstBindsAtCompileTime() throws Exception {
    String opted = bound();
    String traited = opted.replace("rust_implementation=const", "rust_implementation=trait");
    var after = Generator.generate(Dsl.parse(opted), true);
    var before = Generator.generate(Dsl.parse(traited), true);
    assertEquals(RustBinding.CONST, Dsl.parse(opted).rustBinding());
    assertEquals(RustBinding.TRAIT, Dsl.parse(traited).rustBinding());
    assertEquals(
        RustBinding.NONE, Dsl.parse(opted.replace(" rust_implementation=const", "")).rustBinding());
    assertTrue(Dsl.parse(opted).rustImplementation());
    assertEquals(
        RustBinding.CONST, Dsl.parse(opted).withTarget("x86_64-unknown-linux-gnu").rustBinding());
    assertTrue(after.get("seam.json").contains("\"rustImplementation\": \"const\""));
    assertTrue(before.get("seam.json").contains("\"rustImplementation\": \"trait\""));
    // Only the Rust files and the fingerprint they carry differ from the trait's.
    assertNotEquals(before.get("seam.abi"), after.get("seam.abi"));
    for (var entry : before.entrySet())
      if (!entry.getKey().endsWith(".rs")
          && !entry.getKey().equals("seam.json")
          && !entry.getKey().equals("seam.abi"))
        assertEquals(
            entry.getValue().replace(SeamJson.fingerprint(Dsl.parse(traited)), ""),
            after.get(entry.getKey()).replace(SeamJson.fingerprint(Dsl.parse(opted)), ""),
            entry.getKey());
    String rust = after.get("seam.rs"), plain = before.get("seam.rs");
    // The trait is the trait's, except where a contract has a type of its own: a constructor's
    // failure, and an import that never returns.
    assertTrue(rust.contains("    fn fail(code: i32) -> !;\n"), rust);
    assertTrue(plain.contains("    fn fail(code: i32);\n"), plain);
    assertTrue(
        rust.contains(
            "    fn counterOpen(start: i64) -> Result<Box<Self::Counter>, CounterFailure>;\n"),
        rust);
    assertTrue(
        plain.contains("    fn counterOpen(start: i64) -> Result<Box<Self::Counter>, Status>;\n"),
        plain);
    assertTrue(rust.contains("    fn counterAdd(counter: &Self::Counter, amount: i64) -> i64;\n"));
    for (String item :
        List.of("BoundDemoBinding", "BoundDemoEntries", "CounterFailure", "CONTRACT"))
      assertFalse(plain.contains(item), item);
    // The failure type: the enum's declared failures, and a constructor that decides the rest.
    assertTrue(
        rust.contains(
            """

            /// A status of a `Counter` constructor that made no resource: any status but 0, 1.
            #[derive(Clone, Copy, PartialEq, Eq, Hash, Debug)]
            pub struct CounterFailure(Status);
            impl CounterFailure {
                pub const INVALID: Self = Self(Status::INVALID);
                pub const EXHAUSTED: Self = Self(Status::EXHAUSTED);
                /// `status` as a failure.
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                pub const fn new(status: Status) -> Self {
                    assert!(!(status.0 == 0 || status.0 == 1), "Counter: a success status is not a failure");
                    Self(status)
                }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                pub const fn checked(status: Status) -> Option<Self> {
                    if status.0 == 0 || status.0 == 1 { None } else { Some(Self(status)) }
                }
            """),
        rust);
    assertTrue(rust.contains("    pub const fn status(self) -> Status { self.0 }\n"), rust);
    // The table of entry points, and the binding whose functions they are.
    assertTrue(
        rust.contains(
            """
            #[derive(Clone, Copy)]
            #[allow(non_snake_case)]
            pub struct BoundDemoEntries {
                /// `bound_checksum`.
                pub checksum: ChecksumFn,
                /// `bound_fail`.
                pub fail: FailFn,
            """),
        rust);
    assertTrue(
        rust.contains(
            """
            pub struct BoundDemoBinding<I: BoundDemoImplementation>(::core::marker::PhantomData<fn() -> I>);
            #[allow(non_snake_case)]
            impl<I: BoundDemoImplementation> BoundDemoBinding<I> {
            """),
        rust);
    // A handle is the implementation's Box: the layout its declaration states is asserted of it.
    assertTrue(
        rust.contains(
            """
                pub const CONTRACT: () = {
                    assert!(::core::mem::align_of::<I::Counter>() >= 16, "counterAdd.counter declares align=16, which the implementation's Counter does not meet");
                    assert!(::core::mem::size_of::<I::Counter>() >= 32, "counterAdd.counter declares dereferenceable=32, which the implementation's Counter does not meet");
                };
                /// Every entry point, bound to `I`.
                pub const ENTRIES: BoundDemoEntries = {
                    let () = Self::CONTRACT;
                    BoundDemoEntries {
                        checksum: Self::checksum,
                        fail: Self::fail,
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                #[inline(always)]
                pub unsafe extern "C" fn checksum(bytes: *const u8, count: u64) -> u64 {
                    let () = Self::CONTRACT;
                    let bytes = unsafe { myna_implementation::slice(bytes, myna_implementation::signed(count as i64)) };
                    I::checksum(bytes)
                }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                pub unsafe extern "C" fn fail(code: i32) {
                    let () = Self::CONTRACT;
                    I::fail(code)
                }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                pub unsafe extern "C" fn counterAdd(counter: *mut Counter, amount: i64) -> i64 {
                    let () = Self::CONTRACT;
                    if counter.is_null() { ::core::panic!("counterAdd: null Counter") }
                    I::counterAdd(unsafe { &*counter.cast::<I::Counter>() }, amount)
                }
            """),
        rust);
    // A failure's type has no success status, so the entry point returns it unchecked.
    assertTrue(
        rust.contains(
            """
                pub unsafe extern "C" fn counterOpen(start: i64, out: *mut *mut Counter) -> Status {
                    let () = Self::CONTRACT;
                    match I::counterOpen(start) {
                        Ok(myna_owned) => {
                            if out.is_null() {
                                drop(myna_owned);
                            } else {
                                unsafe { out.write(Box::into_raw(myna_owned).cast()) };
                            }
                            Status(0)
                        }
                        Err(failure) => failure.status(),
                    }
                }
            """),
        rust);
    assertFalse(rust.contains("Err with a success status"), rust);
    assertTrue(plain.contains("counterOpen: Err with a success status"), plain);
    // The macro evaluates the contract as an item and exports each entry point.
    assertTrue(
        rust.contains(
            """
                ($implementation:ty) => {
                    const _: () = BoundDemoBinding::<$implementation>::CONTRACT;
                    #[unsafe(no_mangle)]
                    #[allow(non_snake_case)]
                    pub unsafe extern "C" fn bound_checksum(bytes: *const u8, count: u64) -> u64 {
                        unsafe { BoundDemoBinding::<$implementation>::checksum(bytes, count) }
                    }
                    #[unsafe(no_mangle)]
                    #[allow(non_snake_case)]
                    pub unsafe extern "C" fn bound_fail(code: i32) {
                        unsafe { BoundDemoBinding::<$implementation>::fail(code) }
                    }
            """),
        rust);
    assertTrue(
        rust.contains(
            """
                    const _: () = $($seam)::+::BoundDemoBinding::<$implementation>::CONTRACT;
                    #[unsafe(no_mangle)]
                    #[allow(non_snake_case)]
                    pub unsafe extern "C" fn bound_checksum(bytes: *const u8, count: u64) -> u64 {
                        unsafe { $($seam)::+::BoundDemoBinding::<$implementation>::checksum(bytes, count) }
                    }
            """),
        rust);
    assertTrue(
        rust.contains(
            "        pub unsafe extern \"C\" fn counter_open(start: i64, out: *mut *mut"
                + " $($seam)::+::Counter) -> $($seam)::+::Status {\n"),
        rust);
    assertTrue(
        after.get("seam_impl.rs").contains("/// Exports every import's entry point, bound at"),
        after.get("seam_impl.rs"));
    assertEquals(rust, after.get("seam_types.rs") + after.get("seam_impl.rs").split("\n", 3)[2]);
  }

  @Test
  void boundContractHoldsApprovedLayoutFactsOnly() throws Exception {
    String facts = " align=16@explicit_contract dereferenceable=32@explicit_contract";
    assertTrue(bound().contains(facts));
    // Without a layout fact nothing is asserted, and no entry point evaluates the contract.
    String none = Generator.generate(Dsl.parse(bound().replace(facts, "")), true).get("seam.rs");
    assertTrue(none.contains("    pub const CONTRACT: () = ();\n"), none);
    assertTrue(
        none.contains(
            """
                pub unsafe extern "C" fn checksum(bytes: *const u8, count: u64) -> u64 {
                    let bytes = unsafe {\
            """),
        none);
    assertTrue(
        none.contains("        const _: () = BoundDemoBinding::<$implementation>::CONTRACT;\n"));
    // One fact is one assertion; a fact without approval states nothing, as in seam.ll.
    String aligned =
        Generator.generate(Dsl.parse(bound().replace(facts, " align=8@explicit_contract")), true)
            .get("seam.rs");
    assertTrue(aligned.contains("align_of::<I::Counter>() >= 8, \"counterAdd.counter declares"));
    assertFalse(aligned.contains("size_of::<I::Counter>()"), aligned);
    String heuristic =
        Generator.generate(
                Dsl.parse(
                    bound()
                        .replace(facts, " align=16@heuristic")
                        .replace("noreturn=true@explicit_contract", "noreturn=true@heuristic")),
                false)
            .get("seam.rs");
    assertTrue(heuristic.contains("    pub const CONTRACT: () = ();\n"), heuristic);
    assertTrue(heuristic.contains("    fn fail(code: i32);\n"), heuristic);
    // A pointer that is not a resource's, and a resource pointer the trait leaves raw.
    String raw =
        Generator.generate(
                Dsl.parse(
                    bound()
                        .replace("opaque Counter\n", "opaque Counter\nopaque Tag\n")
                        .replace(
                            "param amount type=i64\n",
                            "param amount type=ptr<i64> nullable=false ownership=borrowed"
                                + " access=read align=8@explicit_contract\n"
                                + "  param tag type=ptr<Tag> nullable=false ownership=borrowed"
                                + " access=read align=64@explicit_contract\n"
                                + "  param other type=ptr<Counter> nullable=false"
                                + " ownership=owned_by_callee access=read"
                                + " dereferenceable=8@explicit_contract\n")),
                true)
            .get("seam.rs");
    assertTrue(
        raw.contains(
            """
                pub const CONTRACT: () = {
                    assert!(::core::mem::align_of::<I::Counter>() >= 16, "counterAdd.counter declares align=16, which the implementation's Counter does not meet");
                    assert!(::core::mem::size_of::<I::Counter>() >= 32, "counterAdd.counter declares dereferenceable=32, which the implementation's Counter does not meet");
                    assert!(::core::mem::size_of::<I::Counter>() >= 8, "counterAdd.other declares dereferenceable=8, which the implementation's Counter does not meet");
                };
            """),
        raw);
    // A noreturn fact that is declared false returns as any other import does.
    assertTrue(
        Generator.generate(
                Dsl.parse(
                    bound()
                        .replace(
                            "noreturn=true@explicit_contract", "noreturn=false@explicit_contract")),
                true)
            .get("seam.rs")
            .contains("    fn fail(code: i32);\n"));
  }

  @Test
  void boundFailureHoldsARawStatusToo() {
    // A status without an enum: the failure holds the integer, and has no named constants.
    String rust =
        Generator.generate(
                Dsl.parse(
                    OUT_POINTER.replace(
                        "java_class=Api", "java_class=Api rust_implementation=const")),
                true)
            .get("seam.rs");
    assertTrue(
        rust.contains(
            """
            pub struct SurfaceFailure(i32);
            impl SurfaceFailure {
                /// `status` as a failure.
            """),
        rust);
    assertTrue(
        rust.contains(
            "        assert!(!(status == 0), \"Surface: a success status is not a failure\");\n"),
        rust);
    assertTrue(
        rust.contains(
            "    fn open(width: i32, error: Option<&mut [u8]>) -> Result<Box<Self::Surface>,"
                + " SurfaceFailure>;\n"),
        rust);
    assertTrue(
        rust.contains(
            """
                                unsafe { out.write(Box::into_raw(myna_owned).cast()) };
                            }
                            0
                        }
                        Err(failure) => failure.status(),
            """),
        rust);
    assertTrue(rust.contains("    pub const CONTRACT: () = ();\n"), rust);
  }

  @Test
  void boundItemsCannotBeShadowed() throws Exception {
    for (String generated :
        List.of(
            "BoundDemoBinding",
            "BoundDemoEntries",
            "CounterFailure",
            "BoundDemoImplementation",
            "Box"))
      assertEquals(
          "rust_implementation=const names " + generated + ", which a declaration shadows",
          assertThrows(
                  IllegalArgumentException.class,
                  () ->
                      Generator.generate(
                          Dsl.parse(
                              bound()
                                  .replace(
                                      "opaque Counter\n",
                                      "opaque Counter\nopaque " + generated + "\n")),
                          true))
              .getMessage());
    // A resource whose constructors return its pointer has no failure type to shadow.
    assertTrue(
        Generator.generate(
                Dsl.parse(
                    Files.readString(Path.of("tests/ownership/ownership.seam"))
                        .replace(
                            "java_class=NativeApi",
                            "java_class=NativeApi rust_implementation=const")
                        .replace("opaque Ticket\n", "opaque Ticket\nopaque TicketFailure\n")),
                true)
            .containsKey("seam.rs"));
    // The trait alone generates none of the binding's items, so it reserves none of their names.
    String traited = bound().replace("rust_implementation=const", "rust_implementation=trait");
    for (String free : List.of("BoundDemoBinding", "BoundDemoEntries", "CounterFailure"))
      assertTrue(
          Generator.generate(
                  Dsl.parse(
                      traited.replace("opaque Counter\n", "opaque Counter\nopaque " + free + "\n")),
                  true)
              .containsKey("seam.rs"));
    // The binding's constants share a namespace with its entry points, named after the imports.
    for (String constant : List.of("CONTRACT", "ENTRIES")) {
      String clash =
          "import "
              + constant
              + " return=i64 error=no_failure nounwind=true@explicit_contract\nend\n";
      assertEquals(
          "rust_implementation=const names "
              + constant
              + " on the binding, which import "
              + constant
              + " shadows",
          assertThrows(
                  IllegalArgumentException.class,
                  () -> Generator.generate(Dsl.parse(bound() + clash), true))
              .getMessage());
      assertTrue(Generator.generate(Dsl.parse(traited + clash), true).containsKey("seam.rs"));
      // An export of that name is not an entry point of the binding.
      String export =
          "export "
              + constant
              + " return=i64 java=fixture.Bound.constant isolate=thread"
              + " error=integer_sentinel sentinel=-1\nend\n";
      assertTrue(Generator.generate(Dsl.parse(bound() + export), true).containsKey("seam.rs"));
    }
  }

  @Test
  void usizeLengthsAndResolvedAddresses() {
    // usize is size_t: a 64-bit unsigned length in every wrapper.
    var output =
        Generator.generate(
            Dsl.parse(TRANSFER.replace("param count type=u64", "param count type=usize")), true);
    assertTrue(
        output
            .get("seam.rs")
            .contains("pub unsafe fn transfer(session: *mut super::Session, input: &[u8]"),
        output.get("seam.rs"));
    assertTrue(
        output.get("ApiOwnership.java").contains("long length1 = arg1.byteSize();"),
        output.get("ApiOwnership.java"));
    // FFM: the address each binding resolved, without a second lookup.
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public MemorySegment transfer_address() {\n"
                + "            if (this.transfer_address == null) throw new"
                + " UnsatisfiedLinkError(\"transfer\");\n"
                + "            return this.transfer_address;\n"
                + "        }\n"),
        ffm);
    // An import named like an accessor, taking nothing, would collide with it.
    String clash = TRANSFER + "import transfer_address return=i32 error=no_failure\nend\n";
    assertEquals(
        "FFM address accessor transfer_address() collides with the import of that name",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(clash), true))
            .getMessage());
  }

  /** A status-plus-out-pointer create: handle=out names a ptr<ptr<R>> parameter. */
  static final String OUT_POINTER =
      "module surfaces target=aarch64-apple-darwin java_class=Api\n"
          + "opaque Surface\n"
          + "resource Surface representation=native threading=confined create=open"
          + " destroy=close handle=out success=0\n"
          + "borrow open error length=capacity lifetime=call\n"
          + "import open return=i32 error=no_failure nounwind=true@explicit_contract\n"
          + "  param width type=i32\n"
          + "  param out type=ptr<ptr<Surface>> nullable=true ownership=borrowed access=write\n"
          + "  param error type=ptr<u8> nullable=true ownership=borrowed access=write"
          + " nocapture=true@explicit_contract\n"
          + "  param capacity type=usize\n"
          + "end\n"
          + "import close return=void error=no_failure nounwind=true@explicit_contract\n"
          + "  param surface type=ptr<Surface> nullable=false ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n";

  @Test
  void outPointerCreatesAreOwnedEverywhere() {
    var output = Generator.generate(Dsl.parse(OUT_POINTER), true);
    assertEquals(output, Generator.generate(Dsl.parse(OUT_POINTER), false));
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " Failure<? extends T> onFailure, int arg0, MemorySegment arg2) throws Throwable"
                + " {\n"),
        ffm);
    assertTrue(ffm.contains("public interface Failure<T> {"));
    assertTrue(ffm.contains("T failed(int status) throws Throwable;"));
    assertTrue(ffm.contains("                status = binding.open(arg0, slot, arg2);\n"), ffm);
    assertTrue(ffm.contains("            if (!(status == 0)) return onFailure.failed(status);\n"));
    String java = output.get("ApiOwnership.java");
    assertTrue(
        java.contains(
            "                status = ApiOwnership.open(arg0,"
                + " org.graalvm.word.WordFactory.pointer(slot.rawValue()), arg2);\n"),
        java);
    assertTrue(java.contains("public interface Failure<T> {"), java);
    assertTrue(java.contains("T failed(int status);"), java);
    String rust = output.get("seam.rs");
    assertTrue(
        rust.contains(
            "        pub fn create(width: i32, error: Option<&mut [u8]>) -> Result<Self, i32> {\n"
                + "            let mut slot: *mut super::Surface = core::ptr::null_mut();\n"
                + "            let status = unsafe { self::open(width, &mut slot, error) };\n"),
        rust);
    // No Truffle cell needed, unlike a struct handle.
    assertFalse(output.containsKey("ApiTruffle.java"));
  }

  @Test
  void outPointerStatusesCompareUnsignedAndANullSlotIsAFailure() {
    // A u8 status of 200 is 200, not -56, in its signed Java carrier.
    String narrow =
        OUT_POINTER
            .replace("import open return=i32", "import open return=u8")
            .replace("success=0", "success=200");
    var output = Generator.generate(Dsl.parse(narrow), true);
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "            if (!(Byte.toUnsignedInt(status) == 200)) return"
                + " onFailure.failed(status);\n"),
        ffm);
    assertTrue(
        ffm.contains("            if (address.address() == 0) return onFailure.failed(status);\n"),
        ffm);
    String java = output.get("ApiOwnership.java");
    assertTrue(
        java.contains("if (!(Byte.toUnsignedInt(status) == 200)) return onFailure.failed(status);"),
        java);
    assertTrue(
        java.contains("            if (address == 0) return onFailure.failed(status);\n"), java);
    // u16 and u32 widen too, u32 to a long.
    for (String[] type :
        new String[][] {
          {"u16", "Short.toUnsignedInt(status) == 40000"},
          {"u32", "Integer.toUnsignedLong(status) == 3000000000L"}
        }) {
      String wide =
          OUT_POINTER
              .replace("import open return=i32", "import open return=" + type[0])
              .replace("success=0", "success=" + type[1].replaceAll(".* == |L", ""));
      assertTrue(
          Generator.generate(Dsl.parse(wide), true).get("ApiFFM.java").contains(type[1]), type[0]);
    }
    // The implementer trait: Ok fills the slot and returns the first success status.
    String rust =
        Generator.generate(
                Dsl.parse(
                    OUT_POINTER.replace(
                        "java_class=Api", "java_class=Api rust_implementation=trait")),
                true)
            .get("seam.rs");
    assertTrue(
        rust.contains(
            "    fn open(width: i32, error: Option<&mut [u8]>) -> Result<Box<Self::Surface>,"
                + " i32>;\n"),
        rust);
    assertTrue(rust.contains("    fn close(surface: Box<Self::Surface>);\n"), rust);
    assertTrue(
        rust.contains("            unsafe { out.write(Box::into_raw(myna_owned).cast()) };\n"),
        rust);
    assertTrue(rust.contains("if status == 0 {\n"), rust);
    assertTrue(rust.contains("    ::core::panic!(\"open: Err with a success status\");\n"), rust);
  }

  static Stream<Arguments> outPointerRejections() {
    String out =
        "  param out type=ptr<ptr<Surface>> nullable=true ownership=borrowed access=write\n";
    return Stream.of(
        Arguments.of(
            out,
            out.replace("access=write", "access=read_write"),
            "a resource out-pointer must be a ptr<ptr<Surface>> parameter with access=write: open"
                + " out"),
        Arguments.of(
            out,
            out.replace("access=write", "access=write align=64@explicit_contract"),
            "a resource out-pointer is an 8-byte slot; align promises more: open out"),
        Arguments.of(
            "import open return=i32",
            "import open return=void",
            "a resource create with an out-pointer returns an integer status: open"),
        Arguments.of(
            " handle=out success=0",
            " handle=out",
            "a resource create with a handle must list the results that mean success: Surface"
                + " handle=out"),
        Arguments.of(
            "create=open destroy",
            "create=open,reopen destroy",
            "the out-pointer constructors of Surface return one status type: reopen differs from"
                + " open"));
  }

  @ParameterizedTest
  @MethodSource("outPointerRejections")
  void rejectsOutPointerShapesWithTheirReason(String from, String to, String message) {
    String valid =
        OUT_POINTER
            + "import reopen return=i64 error=no_failure nounwind=true@explicit_contract\n"
            + "  param out type=ptr<ptr<Surface>> nullable=true ownership=borrowed access=write\n"
            + "end\n";
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(valid), true));
    assertTrue(valid.contains(from), "mutation must affect fixture");
    String changed = valid.replace(from, to);
    assertEquals(
        message,
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(changed), true))
            .getMessage());
  }

  @Test
  void batchesBesideCStringsAndOnOutPointerConstructors() throws Exception {
    var module = Dsl.parse(Files.readString(Path.of("tests/ownership/combinations.seam")));
    var output = Generator.generate(module, true);
    String rust = output.get("seam.rs");
    assertTrue(
        rust.contains(
            "        pub fn create(title: &::core::ffi::CStr, parts: &[&[u8]]) -> Result<Self,"
                + " super::WinStatus> {\n"),
        rust);
    assertTrue(
        rust.contains("pub fn create_with_scratch(title: &::core::ffi::CStr, parts: &[&[u8]],"),
        rust);
    assertTrue(
        rust.contains(
            "    fn winBatch(title: &::core::ffi::CStr, parts: BufferBatch<'_, u64>) ->"
                + " Result<Box<Self::Win>, WinStatus>;\n"),
        rust);
    assertTrue(
        rust.contains(
            "    fn labelled(name: Option<&::core::ffi::CStr>, parts: BufferBatch<'_, u32>) ->"
                + " u64;\n"),
        rust);
    String java = output.get("ComboOwnership.java");
    assertTrue(
        java.contains(
            "public static <T> T create(ResourceFactory<T> factory, Failure<? extends T> onFailure,"
                + " String arg0, byte[][] arg1)"),
        java);
    String ffm = output.get("ComboFFM.java");
    assertTrue(
        ffm.contains(
            "public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " Failure<? extends T> onFailure, String arg0, MemorySegment[] arg1)"),
        ffm);
    Path dir = Files.createTempDirectory("myna-combinations");
    Path file = dir.resolve("fixture/combo/ComboFFM.java");
    Files.createDirectories(file.getParent());
    Files.writeString(file, ffm);
    assertEquals(
        0,
        javax.tools.ToolProvider.getSystemJavaCompiler()
            .run(
                null,
                null,
                null,
                "-proc:none",
                "-d",
                dir.resolve("classes").toString(),
                file.toString()),
        ffm);
  }

  static final String CSTRING =
      "module strings target=aarch64-apple-darwin java_class=Api\n"
          + "import titleLength symbol=title_length return=u64 error=no_failure"
          + " nounwind=true@explicit_contract\n"
          + "  param title type=ptr<u8> nullable=false ownership=borrowed access=cstring"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "end\n";

  @Test
  void cStringsPassCallbacksThroughAndTheFfmOutputCompiles() throws Exception {
    String source =
        CSTRING
            .replace(
                "module strings target=aarch64-apple-darwin java_class=Api\n",
                "module strings target=aarch64-apple-darwin java_class=Api\n"
                    + "callback Visit return=void\n  param value type=i64\nend\n")
            .replace("end\n", "  param visit type=fn<Visit>\nend\n")
            .replace(
                "callback Visit return=void\n"
                    + "  param value type=i64\n"
                    + "  param visit type=fn<Visit>\n"
                    + "end\n",
                "callback Visit return=void\n  param value type=i64\nend\n");
    var output = Generator.generate(Dsl.parse(source), true);
    assertTrue(
        output
            .get("seam.rs")
            .contains(
                "    pub fn titleLength(title: &::core::ffi::CStr, visit: super::Visit) -> u64"
                    + " {\n"),
        output.get("seam.rs"));
    assertTrue(
        output.get("ApiOwnership.java").contains("public static long titleLength(String arg0, "),
        output.get("ApiOwnership.java"));
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public long titleLength(String arg0, MemorySegment arg1) throws Throwable"
                + " {\n"),
        ffm);
    // The FFM output compiles as generated.
    Path dir = Files.createTempDirectory("myna-cstring");
    String pkg = Dsl.parse(source).javaPackageName();
    Path file = dir.resolve(pkg.replace('.', '/') + "/ApiFFM.java");
    Files.createDirectories(file.getParent());
    Files.writeString(file, ffm);
    var compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
    assertEquals(
        0,
        compiler.run(
            null,
            null,
            null,
            "-proc:none",
            "-d",
            dir.resolve("classes").toString(),
            file.toString()),
        ffm);
  }

  @Test
  void cStringsAreLentNulTerminated() {
    var output = Generator.generate(Dsl.parse(CSTRING), true);
    assertTrue(
        output
            .get("seam.rs")
            .contains("    pub fn titleLength(title: &::core::ffi::CStr) -> u64 {\n"),
        output.get("seam.rs"));
    assertTrue(
        output.get("seam.ll").contains("@title_length(ptr captures(none) readonly %title)"),
        output.get("seam.ll"));
    assertTrue(output.get("seam.h").contains("uint64_t title_length(uint8_t const * title);"));
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "if (java.util.Objects.requireNonNull(arg0) != null && arg0.indexOf('\\0') >= 0) throw"
                + " new IllegalArgumentException(\"titleLength title: embedded NUL in a C"
                + " string\");\n"),
        ffm);
    assertTrue(ffm.contains("MemorySegment text0 = empty.allocateFrom(arg0);"), ffm);
    assertTrue(
        ffm.contains("        public long titleLength(String arg0) throws Throwable {\n"), ffm);
    // Truffle cells lend a guest string NUL-terminated, read-only.
    String cells =
        Generator.generate(
                Dsl.parse(CSTRING.replace("java_class=Api", "java_class=Api truffle_cells=true")),
                true)
            .get("ApiTruffle.java");
    assertTrue(
        cells.contains(
            "this.coerce_title = new BytesCoercion(\"titleLength\", \"title\", false, false,"
                + " false);"),
        cells);
    assertTrue(
        cells.contains(
            "coerce_title.execute(CStrings.strings(arguments[0], false, \"titleLength\","
                + " \"title\", this))"),
        cells);
    assertTrue(
        cells.contains(
            "CStrings.checkLent(borrow_title.address(), borrow_title.length(), \"titleLength\","
                + " \"title\", this);"),
        cells);
    // The implementer trait takes a CStr, and a null one aborts.
    String trait =
        Generator.generate(
                Dsl.parse(
                    CSTRING.replace("java_class=Api", "java_class=Api rust_implementation=trait")),
                true)
            .get("seam.rs");
    assertTrue(trait.contains("    fn titleLength(title: &::core::ffi::CStr) -> u64;\n"), trait);
    assertTrue(
        trait.contains("if title.is_null() { ::core::panic!(\"titleLength: null title\") }"),
        trait);
    for (var rejection :
        List.of(
            List.of(
                " readonly=true@explicit_contract",
                "",
                "access=cstring requires approved nocapture=true and readonly=true: titleLength"
                    + " title"),
            List.of(
                "type=ptr<u8>",
                "type=ptr<u16>",
                "access=cstring requires a borrowed ptr<u8>: titleLength title"),
            List.of(
                "import titleLength",
                "borrow titleLength title length=title lifetime=call\nimport titleLength",
                "a C string has no length and is no borrow's buffer or length: titleLength"
                    + " title"),
            // A by-value record has no pass-through carrier in every wrapper.
            List.of(
                "end\n",
                "  param pair type=Pair\nend\n",
                "C string wrappers pass no by-value record beside their strings: titleLength"
                    + " pair"),
            // A by-value record return needs a SegmentAllocator the string wrapper omits.
            List.of(
                "return=u64",
                "return=Pair",
                "C string wrappers cannot return a by-value record: titleLength"),
            List.of(
                " readonly=true@explicit_contract",
                " readonly=true@explicit_contract dereferenceable=16@explicit_contract",
                "access=cstring takes no align, dereferenceable or truffle_buffer fact:"
                    + " titleLength title"))) {
      String changed =
          CSTRING
              .replace(rejection.get(0), rejection.get(1))
              .replace(
                  "module strings target=aarch64-apple-darwin java_class=Api\n",
                  "module strings target=aarch64-apple-darwin java_class=Api\n"
                      + "struct Pair size=16 align=8\n"
                      + "  field a type=i64 offset=0\n"
                      + "  field b type=i64 offset=8\n"
                      + "end\n");
      assertEquals(
          rejection.get(2),
          assertThrows(
                  IllegalArgumentException.class,
                  () -> Generator.generate(Dsl.parse(changed), true))
              .getMessage());
    }
  }

  static Stream<Arguments> createRejections() {
    String limits =
        "  param limits type=ptr<Limits> nullable=false ownership=borrowed access=read\n";
    return Stream.of(
        // Arguments with no pass-through carrier in every backend.
        Arguments.of(
            limits,
            "  param limits type=Limits\n",
            "resource create takes only scalar and pointer arguments: sessionCreate limits"),
        Arguments.of(
            limits,
            "  param visit type=fn<Visit>\n",
            "resource create takes only scalar and pointer arguments: sessionCreate visit"),
        // The handle is the result: null means failure, and nothing else is a create.
        Arguments.of(
            "return=ptr<Session>",
            "return=i32",
            "resource create must return ptr<resource>: sessionCreate for Session"),
        Arguments.of(
            "return=ptr<Session>",
            "return=ptr<Stream>",
            "resource create must return ptr<resource>: sessionCreate for Session"),
        Arguments.of(
            "return=ptr<Session>",
            "return=ptr<ptr<Session>>",
            "resource create must return ptr<resource>: sessionCreate for Session"),
        // A constructor's call borrows are byte buffers like any other.
        Arguments.of(
            "import sessionCreate",
            "borrow sessionCreate name length=limits lifetime=call\nimport sessionCreate",
            "call buffer requires borrowed ptr<u8>: sessionCreate name"),
        // Several constructors: each is a declared import, constructs one resource only, and is
        // validated as a single create is.
        Arguments.of(
            "create=sessionCreate destroy",
            "create=sessionCreate,sessionOpen destroy",
            "unknown resource lifecycle function: Session create=sessionCreate,sessionOpen:"
                + " sessionOpen"),
        Arguments.of(
            "create=sessionCreate destroy",
            "create=sessionCreate, destroy",
            "resource create lists the names of imports: Session create=sessionCreate,"),
        Arguments.of(
            "create=streamCreate destroy",
            "create=streamCreate,sessionCreate destroy",
            "lifecycle functions must be distinct per resource: sessionCreate is a lifecycle"
                + " function of Session and Stream"),
        Arguments.of(
            "create=streamCreate destroy",
            "create=streamCreate,sessionDestroy destroy",
            "lifecycle functions must be distinct per resource: sessionDestroy is a lifecycle"
                + " function of Session and Stream"),
        Arguments.of(
            "create=streamCreate destroy",
            "create=streamCreate,streamCreate destroy",
            "lifecycle functions must be distinct per resource: streamCreate is listed twice in"
                + " the constructors of Stream"),
        Arguments.of(
            "create=streamCreate destroy",
            "create=streamCreate,streamDestroy destroy",
            "lifecycle functions must be distinct per resource: streamDestroy is both a"
                + " constructor and the destroy of Stream"),
        Arguments.of(
            "create=sessionCreate destroy",
            "create=sessionCreate,streamCreate destroy",
            "resource create must return ptr<resource>: streamCreate for Session"),
        // A destroy names itself and its parameter.
        Arguments.of(
            "  param session type=ptr<Session> nullable=false ownership=transferred_to_callee",
            "  param session type=ptr<Session> nullable=false ownership=borrowed",
            "resource destroy requires a transferred_to_callee read_write resource pointer:"
                + " sessionDestroy session"),
        // Out-parameter handles and in-place results are not a form of resource.
        Arguments.of(
            "create=sessionCreate destroy=sessionDestroy",
            "create=sessionCreate destroy=sessionDestroy out=handle",
            "unknown options: [out]"));
  }

  @ParameterizedTest
  @MethodSource("createRejections")
  void rejectsCreateShapesWithTheirReason(String from, String to, String message) {
    String valid =
        CREATES.replace("opaque Session\n", "opaque Session\ncallback Visit return=void\nend\n");
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(valid), true));
    assertTrue(valid.contains(from), "mutation must affect fixture");
    String changed = valid.replace(from, to);
    for (boolean strict : new boolean[] {false, true}) {
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> Generator.generate(Dsl.parse(changed), strict),
              to);
      // The parser prefixes its own errors with the source line; validation errors have none.
      assertEquals(message, error.getMessage().replaceFirst("^line \\d+: ", ""));
    }
  }

  /** Creates that report a status and write their resource through a parameter. */
  static final String HANDLES =
      "module handles target=aarch64-apple-darwin java_class=Api truffle_cells=true\n"
          + "opaque Layout\n"
          + "struct LayoutResult size=24 align=8\n"
          + "  field count type=u64 offset=0\n"
          + "  field data type=ptr<Layout> offset=8\n"
          + "  field capacity type=u64 offset=16\n"
          + "end\n"
          + "resource Layout representation=native threading=confined create=layoutCompile"
          + " destroy=layoutRelease handle=result.data success=0,2\n"
          + "borrow layoutCompile schema length=length lifetime=call\n"
          + "import layoutCompile return=i32 error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param schema type=ptr<u8> nullable=false ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param length type=u64\n"
          + "  param result type=ptr<LayoutResult> nullable=false ownership=borrowed access=write\n"
          + "end\n"
          + "import layoutRelease return=void error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param layout type=ptr<Layout> nullable=false ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n"
          + "struct View size=16 align=8\n"
          + "  field sum type=i64 offset=0\n"
          + "  field scratch type=ptr<u8> offset=8\n"
          + "end\n"
          + "resource View representation=native threading=shared create=viewInit"
          + " destroy=viewRelease handle=view\n"
          + "import viewInit return=void error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param seed type=i64\n"
          + "  param view type=ptr<View> nullable=false ownership=borrowed access=read_write\n"
          + "end\n"
          + "import viewRelease return=void error=no_failure nounwind=true@explicit_contract"
          + " native_leaf=false@explicit_contract\n"
          + "  param view type=ptr<View> nullable=false ownership=transferred_to_callee"
          + " access=read_write\n"
          + "end\n";

  /**
   * The handle forms are a contract only Truffle cells project: the other ownership APIs leave
   * those creates to their raw bindings, and the descriptor records the form.
   */
  @Test
  void handleResourcesAreProjectedByCellsOnly() {
    var output = Generator.generate(Dsl.parse(HANDLES), true);
    assertTrue(output.get("ApiTruffle.java").contains("class layoutCompile_Cell"));
    // The borrow on the create still gets its wrappers; the resource gets no owner type.
    assertTrue(output.get("ApiOwnership.java").contains("layoutCompile(NativeBuffer arg0"));
    for (String file : List.of("ApiOwnership.java", "ApiFFM.java", "seam.rs")) {
      assertFalse(output.get(file).contains("class Layout "), file);
      assertFalse(output.get(file).contains("ResourceFactory"), file);
      assertFalse(output.get(file).contains("impl core::ops::Drop for"), file);
    }
    String json = output.get("seam.json");
    assertTrue(json.contains("\"handle\":\"result.data\",\"success\":[0,2]"), json);
    assertTrue(json.contains("\"handle\":\"view\",\"success\":[]"), json);
    // The form is part of the contract, so it is part of the fingerprint.
    assertNotEquals(
        output.get("seam.abi"),
        Generator.generate(Dsl.parse(HANDLES.replace("success=0,2", "success=0")), true)
            .get("seam.abi"));
    // A module with only handle resources has nothing for the ownership class to hold.
    String bare = HANDLES.replace("borrow layoutCompile schema length=length lifetime=call\n", "");
    assertFalse(Generator.generate(Dsl.parse(bare), true).containsKey("ApiOwnership.java"));
  }

  static Stream<Arguments> handleRejections() {
    String cellsOnly =
        "a resource handle is generated for Truffle cells only; layoutCompile needs one: Layout"
            + " handle=result.data";
    String pointer = "resource handle must name a non-null pointer parameter with write access: ";
    String result =
        "  param result type=ptr<LayoutResult> nullable=false ownership=borrowed access=write\n";
    return Stream.of(
        Arguments.of(" truffle_cells=true", "", cellsOnly),
        Arguments.of(
            "import layoutCompile return=i32 error=no_failure",
            "import layoutCompile return=i32 error=no_failure truffle_cell=false@explicit_contract",
            cellsOnly),
        Arguments.of(
            "handle=result.data",
            "handle=result.data.more",
            "resource handle is PARAMETER or PARAMETER.FIELD: Layout handle=result.data.more"),
        Arguments.of(
            "handle=result.data",
            "handle=.data",
            "resource handle is PARAMETER or PARAMETER.FIELD: Layout handle=.data"),
        Arguments.of(
            "handle=result.data",
            "handle=result.",
            "resource handle is PARAMETER or PARAMETER.FIELD: Layout handle=result."),
        Arguments.of(
            "handle=result.data", "handle=absent.data", pointer + "Layout handle=absent.data"),
        Arguments.of(
            "handle=result.data", "handle=length.data", pointer + "Layout handle=length.data"),
        Arguments.of(
            result,
            result.replace("access=write", "access=read"),
            pointer + "Layout handle=result.data"),
        Arguments.of(
            result,
            result.replace("nullable=false", "nullable=true"),
            pointer + "Layout handle=result.data"),
        Arguments.of(
            result,
            result.replace("ptr<LayoutResult>", "ptr<u64>"),
            "resource handle field requires a pointer to a struct: Layout handle=result.data"),
        Arguments.of(
            "handle=result.data",
            "handle=result.count",
            "resource handle field must be a ptr<resource> field of LayoutResult: Layout"
                + " handle=result.count"),
        Arguments.of(
            "handle=result.data",
            "handle=result.absent",
            "resource handle field must be a ptr<resource> field of LayoutResult: Layout"
                + " handle=result.absent"),
        Arguments.of(
            " success=0,2",
            "",
            "a resource create with a handle must list the results that mean success: Layout"
                + " handle=result.data"),
        Arguments.of(
            "import layoutCompile return=i32",
            "import layoutCompile return=f64",
            "a resource create with a handle returns an integer status or void: Layout"
                + " handle=result.data"),
        Arguments.of(
            "import layoutCompile return=i32",
            "import layoutCompile return=bool",
            "a resource create with a handle returns an integer status or void: Layout"
                + " handle=result.data"),
        Arguments.of(
            "destroy=viewRelease handle=view",
            "destroy=viewRelease handle=view success=0",
            "a create that returns void has no result to compare with success: View handle=view"),
        // In place, the resource is the struct the parameter points to.
        Arguments.of(
            "struct View size=16 align=8\n  field sum type=i64 offset=0\n"
                + "  field scratch type=ptr<u8> offset=8\nend\n",
            "opaque View\n",
            "a resource initialized in place must name a struct: View"),
        Arguments.of(
            "  param view type=ptr<View> nullable=false ownership=borrowed access=read_write\n",
            "  param view type=ptr<LayoutResult> nullable=false ownership=borrowed"
                + " access=read_write\n",
            "a resource initialized in place is what its handle parameter points to: View"
                + " handle=view"),
        // Through a field, the resource is still an opaque allocation.
        Arguments.of(
            "resource Layout representation",
            "resource LayoutResult representation",
            "resource must name an opaque type: LayoutResult"),
        Arguments.of("success=0,2", "success=0,two", "success lists integer results: 0,two"));
  }

  @ParameterizedTest
  @MethodSource("handleRejections")
  void rejectsHandleShapesWithTheirReason(String from, String to, String message) {
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(HANDLES), true));
    assertTrue(HANDLES.contains(from), "mutation must affect fixture");
    String changed = HANDLES.replace(from, to);
    var error =
        assertThrows(
            IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(changed), true), to);
    assertEquals(message, error.getMessage().replaceFirst("^line \\d+: ", ""));
  }

  /** A {@code success} value the declared return scalar's guest carrier can never represent. */
  static String handlesReturn(String returnType, String success) {
    return HANDLES
        .replace(
            "import layoutCompile return=i32 error=no_failure",
            "import layoutCompile return=" + returnType + " error=no_failure")
        .replace("handle=result.data success=0,2", "handle=result.data success=" + success);
  }

  static Stream<Arguments> successRangeChecks() {
    String range =
        "a resource create's success status is outside its return scalar's carrier range: Layout"
            + " handle=result.data";
    return Stream.of(
        // In range for the declared carrier: accepted on aarch64-apple-darwin (signed char).
        Arguments.of("i8", "-1", null),
        Arguments.of("i8", "127", null),
        Arguments.of("i8", "-128", null),
        Arguments.of("i8", "0,2,127", null),
        Arguments.of("u8", "0", null),
        Arguments.of("u8", "255", null),
        Arguments.of("u16", "65535", null),
        Arguments.of("u32", "0", null),
        Arguments.of("u32", "4294967295", null),
        Arguments.of("i32", "0,2", null),
        Arguments.of("i64", "-1", null),
        Arguments.of("i64", "9223372036854775807", null),
        Arguments.of("u64", "0", null),
        Arguments.of("u64", "9223372036854775807", null),
        Arguments.of("usize", "0", null),
        Arguments.of("usize", "9223372036854775807", null),
        Arguments.of("char", "0", null),
        Arguments.of("char", "127", null),
        Arguments.of("char", "-128", null),
        // Out of range: the carrier can never take the value, so the guard always fails.
        Arguments.of("i8", "128", range),
        Arguments.of("i8", "-129", range),
        Arguments.of("i8", "300", range),
        Arguments.of("u8", "-1", range),
        Arguments.of("u8", "256", range),
        Arguments.of("u16", "65536", range),
        Arguments.of("u16", "-1", range),
        Arguments.of("u32", "-1", range),
        Arguments.of("u32", "4294967296", range),
        Arguments.of("i16", "32768", range),
        Arguments.of("i16", "-32769", range),
        Arguments.of("usize", "-1", range),
        Arguments.of("char", "128", range),
        Arguments.of("char", "-129", range),
        Arguments.of("char", "256", range));
  }

  @ParameterizedTest
  @MethodSource("successRangeChecks")
  void checksSuccessStatusesAgainstTheReturnScalarCarrier(
      String returnType, String success, String message) {
    String source = handlesReturn(returnType, success);
    if (message == null) {
      assertDoesNotThrow(
          () -> Generator.generate(Dsl.parse(source), true), returnType + " success=" + success);
    } else {
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> Generator.generate(Dsl.parse(source), true),
              returnType + " success=" + success);
      assertEquals(message, error.getMessage().replaceFirst("^line \\d+: ", ""));
    }
  }

  /** The range check follows the target's {@code char} signedness, not a fixed rule. */
  @ParameterizedTest
  @CsvSource({"200, true", "-1, false", "255, true", "256, false", "-128, false"})
  void successRangeCheckFollowsTargetCharSignedness(String success, boolean accepted) {
    String source =
        handlesReturn("char", success)
            .replace("target=aarch64-apple-darwin", "target=aarch64-unknown-linux-gnu");
    if (accepted) {
      assertDoesNotThrow(
          () -> Generator.generate(Dsl.parse(source), true), "char success=" + success);
    } else {
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> Generator.generate(Dsl.parse(source), true),
              "char success=" + success);
      assertEquals(
          "a resource create's success status is outside its return scalar's carrier range: Layout"
              + " handle=result.data",
          error.getMessage().replaceFirst("^line \\d+: ", ""));
    }
  }

  /** A resource whose create returns it has no handle parameter or field. */
  @Test
  void returnedResourcesHaveNoHandle() {
    var session = Dsl.parse(CREATES).resources().getFirst();
    assertNull(session.handleParameter());
    assertNull(session.handleField());
  }

  /** A returned-pointer resource has no result to list as success. */
  @Test
  void successBelongsToHandleCreates() {
    String source =
        CREATES.replace(
            "create=sessionCreate destroy=sessionDestroy",
            "create=sessionCreate destroy=sessionDestroy success=0");
    assertEquals(
        "success applies to a resource create with a handle: Session",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(source), true))
            .getMessage());
  }

  /**
   * A create that keeps its input until its resource is released: the borrow is held by the
   * resource, and a call borrow on the same create still ends with the call.
   */
  static final String HELD =
      HANDLES
          .replace(
              "borrow layoutCompile schema length=length lifetime=call\n",
              "borrow layoutCompile schema length=length lifetime=resource:Layout\n")
          .replace(
              "  param schema type=ptr<u8> nullable=false ownership=borrowed access=read"
                  + " nocapture=true@explicit_contract readonly=true@explicit_contract\n",
              "  param schema type=ptr<u8> nullable=false ownership=borrowed access=read"
                  + " readonly=true@explicit_contract\n");

  /**
   * An align fact on a borrow buffer is a caller contract. seam.ll promises it, Truffle cells copy
   * a buffer that violates it, and every other wrapper asserts it in debug builds only: a Java
   * {@code assert} or a Rust {@code debug_assert!}, a single AND of the address.
   */
  @Test
  void alignOnCallBorrowsIsACallerContractCheckedInDebugBuilds() {
    String aligned =
        HANDLES.replace(
            " readonly=true@explicit_contract\n  param length",
            " readonly=true@explicit_contract align=8@explicit_contract\n  param length");
    assertNotEquals(HANDLES, aligned);
    var output = Generator.generate(Dsl.parse(aligned), true);
    assertTrue(output.get("seam.ll").contains("align 8"), output.get("seam.ll"));
    assertTrue(
        output
            .get("ApiTruffle.java")
            .contains(
                "new AlignedBytesCoercion(\"layoutCompile\", \"schema\", false, false, true,"
                    + " false, 8)"),
        output.get("ApiTruffle.java"));
    // Every non-cell wrapper, on a function with no resource around it.
    String plain =
        TRANSFER.replace(
            " readonly=true@explicit_contract\n",
            " readonly=true@explicit_contract align=16@explicit_contract\n");
    assertNotEquals(TRANSFER, plain);
    var all = Generator.generate(Dsl.parse(plain), true);
    var jniPlain = StaticJni.generate(Dsl.parse(plain));
    assertTrue(
        all.get("ApiFFM.java")
            .contains("& 15L) == 0 : \"transfer.input requires 16-byte alignment\";"),
        all.get("ApiFFM.java"));
    assertTrue(
        all.get("ApiOwnership.java")
            .contains("& 15L) == 0 : \"transfer.input requires 16-byte" + " alignment\";"),
        all.get("ApiOwnership.java"));
    assertTrue(
        jniPlain
            .get("ApiJNI.java")
            .contains("& 15L) == 0 : \"transfer.input requires 16-byte" + " alignment\";"),
        jniPlain.get("ApiJNI.java"));
    assertTrue(
        all.get("seam.rs")
            .contains(
                "debug_assert!(input.len() == 0 || (input.as_ptr() as usize) & 15 == 0,"
                    + " \"transfer.input requires 16-byte alignment\");"),
        all.get("seam.rs"));
    // A nullable buffer is an Option until it is consumed into its (pointer, length) pair under
    // the same name; the assertion reads that pair, so it must come after the binding.
    String nullable =
        plain.replace(
            "param input type=ptr<u8> nullable=false", "param input type=ptr<u8> nullable=true");
    assertNotEquals(plain, nullable);
    String rust = Generator.generate(Dsl.parse(nullable), true).get("seam.rs");
    int binding = rust.indexOf("let input = input.map_or(");
    int check =
        rust.indexOf(
            "debug_assert!(input.1 == 0 || (input.0 as usize) & 15 == 0,"
                + " \"transfer.input requires 16-byte alignment\");");
    assertTrue(binding >= 0 && check > binding, rust);
    // Without the fact nothing is asserted anywhere.
    var none = Generator.generate(Dsl.parse(TRANSFER), true);
    for (String file : List.of("ApiFFM.java", "ApiOwnership.java", "seam.rs"))
      assertFalse(none.get(file).contains("requires 16-byte"), file);
    // Only align: an extent or noalias requirement on a buffer is still rejected.
    var refused =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Generator.generate(
                    Dsl.parse(
                        aligned.replace(
                            "align=8@explicit_contract",
                            "align=8@explicit_contract dereferenceable=8@explicit_contract")),
                    true));
    assertTrue(refused.getMessage().contains("cannot impose extent or noalias"));
  }

  /** An align fact on a borrow buffer is a power of two, at most 4096. */
  @Test
  void alignOnBorrowsMustBeAPowerOfTwoWithinAPage() {
    for (String bad : new String[] {"24", "3", "8192", "0"}) {
      String source =
          TRANSFER.replace(
              " readonly=true@explicit_contract\n",
              " readonly=true@explicit_contract align=" + bad + "@explicit_contract\n");
      assertThrows(
          IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(source), true), bad);
    }
    var message =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                Generator.generate(
                    Dsl.parse(
                        TRANSFER.replace(
                            " readonly=true@explicit_contract\n",
                            " readonly=true@explicit_contract align=24@explicit_contract\n")),
                    true));
    assertTrue(message.getMessage().contains("power of two"), message.getMessage());
  }

  /** A held borrow takes the same fact; its cell copies a buffer that violates it. */
  @Test
  void alignOnHeldBorrowsReachesTheirCoercion() {
    String aligned =
        HELD.replace(
            " readonly=true@explicit_contract\n  param length",
            " readonly=true@explicit_contract align=32@explicit_contract\n  param length");
    assertNotEquals(HELD, aligned);
    var output = Generator.generate(Dsl.parse(aligned), true);
    assertTrue(output.get("seam.ll").contains("align 32"));
    assertTrue(
        output
            .get("ApiTruffle.java")
            .contains("new HeldBytesCoercion(\"layoutCompile\", \"schema\", false, 32)"),
        output.get("ApiTruffle.java"));
  }

  /**
   * Only a Truffle cell's owner can end a borrow after its call, so the other backends leave a
   * create with a held buffer to its raw binding: no call-scoped wrapper, which would end it early.
   */
  @Test
  void heldBorrowsAreProjectedByCellsOnly() {
    assertNotEquals(HANDLES, HELD);
    var output = Generator.generate(Dsl.parse(HELD), true);
    assertTrue(output.get("ApiTruffle.java").contains("borrow_schema.keep()"));
    // Nothing is left for the ownership class: the only borrow is held.
    assertFalse(output.containsKey("ApiOwnership.java"));
    assertFalse(output.get("ApiFFM.java").contains("NativeBuffer"));
    assertFalse(output.get("ApiFFM.java").contains("layoutCompile(MemorySegment schema)"));
    assertFalse(output.get("seam.rs").contains("pub mod ownership"));
    var jni = StaticJni.generate(Dsl.parse(HELD));
    assertFalse(jni.get("ApiJNI.java").contains("layoutCompileBuffer"), jni.get("ApiJNI.java"));
    // The raw binding is unchanged.
    assertTrue(
        output.get("seam.rs").contains("pub fn layoutCompile(schema: *const u8, length: u64,"),
        output.get("seam.rs"));
    String json = output.get("seam.json");
    assertTrue(
        json.contains(
            "{\"function\":\"layoutCompile\",\"parameter\":\"schema\",\"length\":\"length\","
                + "\"lifetime\":\"resource\",\"resource\":\"Layout\"}"),
        json);
    assertNotEquals(
        Generator.generate(Dsl.parse(HANDLES), true).get("seam.abi"), output.get("seam.abi"));
    // A call borrow beside a held one: the function still has no call-scoped wrapper anywhere,
    // and the cell lends the call borrow for the call only.
    String mixed =
        HELD.replace(
                "  param length type=u64\n  param result",
                "  param length type=u64\n"
                    + "  param key type=ptr<u8> nullable=true ownership=borrowed access=read"
                    + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
                    + "  param keyLength type=u32\n"
                    + "  param result")
            .replace(
                "borrow layoutCompile schema",
                "borrow layoutCompile key length=keyLength lifetime=call\n"
                    + "borrow layoutCompile schema");
    var both = Generator.generate(Dsl.parse(mixed), true);
    assertFalse(both.containsKey("ApiOwnership.java"));
    assertTrue(
        both.get("seam.json")
            .contains("\"parameter\":\"key\",\"length\":\"keyLength\",\"lifetime\":\"call\""));
    String truffle = both.get("ApiTruffle.java");
    assertTrue(
        truffle.contains("new HeldBytesCoercion(\"layoutCompile\", \"schema\", false)"), truffle);
    assertTrue(
        truffle.contains("new BytesCoercion(\"layoutCompile\", \"key\", true, false, true)"),
        truffle);
    assertTrue(truffle.contains(", borrow_schema.keep());"), truffle);
    assertFalse(truffle.contains("borrow_key.keep()"), truffle);
    // A call borrow elsewhere in the module keeps its wrappers.
    String other =
        HELD
            + "borrow checksum bytes length=count lifetime=call\n"
            + "import checksum return=u64 error=no_failure nounwind=true@explicit_contract\n"
            + "  param bytes type=ptr<u8> nullable=false ownership=borrowed access=read"
            + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
            + "  param count type=u64\n"
            + "end\n";
    String ownership = Generator.generate(Dsl.parse(other), true).get("ApiOwnership.java");
    assertTrue(ownership.contains("checksum(NativeBuffer"), ownership);
    assertFalse(ownership.contains("layoutCompile("), ownership);
  }

  static Stream<Arguments> heldRejections() {
    String held = "borrow layoutCompile schema length=length lifetime=resource:Layout";
    String schema =
        "  param schema type=ptr<u8> nullable=false ownership=borrowed access=read"
            + " readonly=true@explicit_contract\n";
    String form = ": layoutCompile schema lifetime=resource:";
    return Stream.of(
        Arguments.of(
            held,
            held.replace("resource:Layout", "resource:"),
            "lifetime is call or resource:RESOURCE: resource:"),
        Arguments.of(
            held,
            held.replace("resource:Layout", "forever"),
            "lifetime is call or resource:RESOURCE: forever"),
        Arguments.of(
            held,
            held.replace("Layout", "Absent"),
            "a held borrow names a declared resource" + form + "Absent"),
        Arguments.of(
            held,
            held.replace("Layout", "View"),
            "a held borrow belongs to its resource's create, viewInit" + form + "View"),
        Arguments.of(
            schema,
            schema
                .replace("access=read", "access=read_write")
                .replace(" readonly=true@explicit_contract", ""),
            "a held buffer is read-only (access=read)" + form + "Layout"),
        Arguments.of(
            schema,
            schema.replace("access=read", "access=read nocapture=true@explicit_contract"),
            "a held buffer is captured by its create and cannot be nocapture" + form + "Layout"),
        // The call-borrow rules still apply to a held buffer.
        Arguments.of(
            schema,
            schema.replace(" readonly=true@explicit_contract", ""),
            "shared call buffer requires approved readonly=true: layoutCompile schema"),
        Arguments.of(
            schema,
            schema.replace("ptr<u8>", "ptr<u16>"),
            "call buffer requires borrowed ptr<u8>: layoutCompile schema"));
  }

  @ParameterizedTest
  @MethodSource("heldRejections")
  void rejectsHeldBorrowsWithTheirReason(String from, String to, String message) {
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(HELD), true));
    assertTrue(HELD.contains(from), "mutation must affect fixture");
    String changed = HELD.replace(from, to);
    var error =
        assertThrows(
            IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(changed), true), to);
    assertEquals(message, error.getMessage().replaceFirst("^line \\d+: ", ""));
  }

  /**
   * A held borrow needs a cell, and a create that reports a status: a returned pointer is rejected
   * beside any borrow, and no other backend can end a borrow after its call.
   */
  @Test
  void heldBorrowsOnOwnedResourcesAreWrappedEverywhere() throws Exception {
    String open =
        "module held target=aarch64-apple-darwin java_class=Api\n"
            + "opaque Doc\n"
            + "resource Doc representation=native threading=confined create=docOpen"
            + " destroy=docClose\n"
            + "borrow docOpen data length=length lifetime=resource:Doc\n"
            + "import docOpen return=ptr<Doc> error=no_failure nounwind=true@explicit_contract"
            + " native_leaf=false@explicit_contract\n"
            + "  param data type=ptr<u8> nullable=false ownership=borrowed access=read"
            + " readonly=true@explicit_contract\n"
            + "  param length type=u64\n"
            + "end\n"
            + "import docClose return=void error=no_failure nounwind=true@explicit_contract"
            + " native_leaf=false@explicit_contract\n"
            + "  param doc type=ptr<Doc> nullable=false ownership=transferred_to_callee"
            + " access=read_write\n"
            + "end\n";
    // A create that returns its resource is wrapped everywhere: Rust by lifetime, Java by a copy.
    var output = Generator.generate(Dsl.parse(open), true);
    String rust = output.get("seam.rs");
    assertTrue(rust.contains("    pub struct Doc<'held> {\n"), rust);
    assertTrue(rust.contains("        _held: core::marker::PhantomData<&'held [u8]>,\n"), rust);
    assertTrue(rust.contains("    impl<'held> Doc<'held> {\n"), rust);
    assertTrue(
        rust.contains("        pub unsafe fn create(data: &'held [u8]) -> Option<Self> {\n"), rust);
    assertTrue(
        rust.contains(
            "        pub fn with_create<T>(data: &'held [u8], scope: impl FnOnce(&Self) -> T) ->"
                + " Option<T> {\n"),
        rust);
    assertTrue(rust.contains("    impl core::ops::Drop for Doc<'_> {\n"), rust);
    assertTrue(
        rust.contains("    pub struct DocBorrow<'owner> { owner: &'owner Doc<'owner> }\n"), rust);
    String ffm = output.get("ApiFFM.java");
    assertTrue(
        ffm.contains(
            "        public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " MemorySegment arg0) throws Throwable {\n"),
        ffm);
    assertTrue(ffm.contains("            Arena kept = Arena.ofConfined();\n"), ffm);
    // The copy is freed only after a destroy that returned: one that throws leaks it.
    assertTrue(
        ffm.contains("                binding.docClose(handle);\n                kept.close();\n"),
        ffm);
    String java = output.get("ApiOwnership.java");
    assertTrue(
        java.contains("public static <T> T create(ResourceFactory<T> factory, byte[] arg0) {"),
        java);
    assertTrue(
        java.contains(
            "public static <T> T create(ResourceFactory<T> factory, NativeBuffer arg0) {"),
        java);
    assertTrue(
        java.contains(
            "org.graalvm.nativeimage.UnmanagedMemory.free(org.graalvm.word.WordFactory.pointer(kept));"),
        java);
    // A module whose only borrows are held still declares NativeBuffer, and compiles.
    assertTrue(java.contains("public interface NativeBuffer {"), java);
    compileJava(
        Generator.generate(
            Dsl.parse(open.replace("aarch64-apple-darwin", "x86_64-unknown-linux-gnu")), true),
        "Api.java",
        "ApiDirectives.java",
        "ApiOwnership.java");
    // Resources without held borrows keep their unparameterized owner.
    assertTrue(
        Generator.generate(Dsl.parse(CREATES), true)
            .get("seam.rs")
            .contains("    pub struct Session {\n"));
    // A Truffle cell holds a buffer only beside the struct or slot of a handle= create.
    String cells = open.replace(" java_class=Api\n", " java_class=Api truffle_cells=true\n");
    assertEquals(
        "a Truffle cell holds a buffer only for a create that writes its resource through a"
            + " parameter (handle=...); opt docOpen out with truffle_cell=false@explicit_contract:"
            + " docOpen data lifetime=resource:Doc",
        assertThrows(
                IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(cells), true))
            .getMessage());
    String noCell =
        cells.replace(
            " native_leaf=false@explicit_contract\n  param data",
            " native_leaf=false@explicit_contract truffle_cell=false@explicit_contract\n"
                + "  param data");
    assertNotEquals(cells, noCell);
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(noCell), true));
    // A struct handle is still a Truffle cell's alone.
    String optedOut =
        HELD.replace(
            "import layoutCompile return=i32 error=no_failure",
            "import layoutCompile return=i32 error=no_failure"
                + " truffle_cell=false@explicit_contract");
    assertThrows(
        IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(optedOut), true));
  }

  /** Held buffers on both owned forms, nullable and narrow, beside call buffers and C strings. */
  /**
   * Compiles generated Java files with javac: the test classpath carries the Native Image SDK, and
   * the running GraalVM's SVM jars the pinned-fork classes the Native Image class imports.
   */
  static void compileJava(java.util.Map<String, String> output, String... files) throws Exception {
    Path dir = Files.createTempDirectory("myna-compile");
    var sources = new java.util.ArrayList<String>();
    for (String file : files) {
      String text = output.get(file);
      assertNotNull(text, file);
      var pkg = java.util.regex.Pattern.compile("package ([\\w.]+);").matcher(text);
      String path = pkg.find() ? pkg.group(1).replace('.', '/') + "/" : "";
      Path source = dir.resolve(path + file);
      Files.createDirectories(source.getParent());
      Files.writeString(source, text);
      sources.add(source.toString());
    }
    var classpath = new StringBuilder(System.getProperty("java.class.path"));
    Path svm = Path.of(System.getProperty("java.home"), "lib", "svm");
    for (String jar : List.of("svm-guest-staging.jar", "svm-shared.jar", "svm-guest.jar"))
      classpath.append(java.io.File.pathSeparator).append(svm.resolve(jar));
    var args =
        new java.util.ArrayList<>(
            List.of(
                "-proc:none",
                "-nowarn",
                "-cp",
                classpath.toString(),
                "-d",
                dir.resolve("classes").toString()));
    args.addAll(sources);
    var errors = new java.io.ByteArrayOutputStream();
    int status =
        javax.tools.ToolProvider.getSystemJavaCompiler()
            .run(null, null, errors, args.toArray(String[]::new));
    assertEquals(0, status, errors.toString());
  }

  static String heldShapes() throws Exception {
    return Files.readString(Path.of("tests/ownership/held_shapes.seam"));
  }

  @Test
  void scopedConstructorReservesItsRustName() throws Exception {
    String conflict = heldShapes().replace("docOpen", "with_docMixed");
    var error =
        assertThrows(
            IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(conflict), true));
    assertTrue(error.getMessage().contains("with_docMixed is reserved"), error.getMessage());
  }

  @Test
  void heldConstructorWithBatchEmitsNoUnusedAlignedStatic() throws Exception {
    String batch =
        heldShapes()
            .replace(
                "borrow winOpen data",
                "borrow winOpen parts lengths=sizes count=count lifetime=call\nborrow winOpen data")
            .replace(
                "  param out type=",
                """
                  param parts type=ptr<ptr<u8>> nullable=true ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
                  param sizes type=ptr<u64> nullable=true ownership=borrowed access=read nocapture=true@explicit_contract readonly=true@explicit_contract
                  param count type=u64
                """
                    + "  param out type=");
    String rust = Generator.generate(Dsl.parse(batch), true).get("seam.rs");
    assertFalse(rust.contains("EMPTY_32"), rust);
  }

  @Test
  void heldBuffersInEveryShapeOfConstructor() throws Exception {
    String HELD_SHAPES = heldShapes();
    var output = Generator.generate(Dsl.parse(HELD_SHAPES), true);
    assertEquals(output, Generator.generate(Dsl.parse(HELD_SHAPES), false));
    String rust = output.get("seam.rs");
    // A nullable held buffer, a narrow length and a pointer nothing vouches for.
    assertTrue(
        rust.contains(
            "        pub unsafe fn docOpen(data: Option<&'held [u8]>, hint: *const u64) ->"
                + " Option<Self> {\n"
                + "            let data = data.map_or((core::ptr::null(), 0), |data|"
                + " (data.as_ptr(), data.len()));\n"),
        rust);
    // Call buffers and C strings beside a held one are lent for the call only.
    assertTrue(
        rust.contains(
            "        pub unsafe fn docMixed(title: Option<&::core::ffi::CStr>, data: &'held [u8],"
                + " scratch: Option<&mut [u8]>) -> Option<Self> {\n"),
        rust);
    assertTrue(
        rust.contains(
            "        pub fn with_docMixed<T>(title: Option<&::core::ffi::CStr>, data: &'held [u8],"
                + " scratch: Option<&mut [u8]>, scope: impl FnOnce(&Self) -> T) -> Option<T> {\n"
                + "            let owner = unsafe { Self::docMixed(title, data, scratch) }?;\n"
                + "            Some(scope(&owner))\n"),
        rust);
    assertTrue(
        rust.contains("        pub unsafe fn create(data: &'held [u8]) -> Result<Self, u8> {\n"),
        rust);
    assertTrue(
        rust.contains(
            "        pub fn with_create<T>(data: &'held [u8], scope: impl FnOnce(&Self) -> T) ->"
                + " Result<T, u8> {\n"),
        rust);
    String ffm = output.get("ApiFFM.java");
    // Java wraps a constructor whose only borrow is one held buffer.
    assertTrue(
        ffm.contains(
            "        public static <T> T docOpen(LibraryBinding binding, ResourceFactory<T>"
                + " factory, MemorySegment arg0, MemorySegment arg2) throws Throwable {\n"),
        ffm);
    assertTrue(
        ffm.contains("            long length = arg0 == null ? 0 : arg0.byteSize();\n"), ffm);
    assertTrue(ffm.contains("if (length > 4294967295L) throw new IllegalArgumentException"), ffm);
    assertTrue(ffm.contains("            Arena kept = Arena.ofShared();\n"), ffm);
    assertFalse(ffm.contains(" docMixed(LibraryBinding"), ffm);
    assertTrue(
        ffm.contains(
            "        public static <T> T create(LibraryBinding binding, ResourceFactory<T> factory,"
                + " Failure<? extends T> onFailure, MemorySegment arg0) throws Throwable {\n"),
        ffm);
    assertTrue(
        ffm.contains(
            "            if (!(Byte.toUnsignedInt(status) == 0) || address.address() == 0) {\n"),
        ffm);
    String java = output.get("ApiOwnership.java");
    assertTrue(
        java.contains(
                "public static <T> T docOpen(ResourceFactory<T> factory, byte[] arg0,"
                    + " org.graalvm.word.PointerBase arg2) {")
            || java.contains(
                "public static <T> T docOpen(ResourceFactory<T> factory, byte[] arg0,"),
        java);
    assertTrue(java.contains("            if (arg0 == null) {\n"), java);
    assertTrue(
        java.contains("if (raw.isNonNull()) org.graalvm.nativeimage.UnmanagedMemory.free(raw);"),
        java);
    // An align fact above malloc's rounds the copy up, and the Rust owner lends an aligned empty.
    assertTrue(
        java.contains("copy = org.graalvm.word.WordFactory.pointer((raw.rawValue() + 31) & -32L);"),
        java);
    assertTrue(
        rust.contains(
            "if data.is_empty() { EMPTY_32.0.as_ptr() as *const u8 } else { data.as_ptr() }"),
        rust);
    assertTrue(
        rust.contains(
            "debug_assert!(data.len() == 0 || (data.as_ptr() as usize) & 31 == 0, \"winOpen.data"
                + " requires 32-byte alignment\");"),
        rust);
    // The generated Java compiles: FFM alone, Native Image against the SDK and SVM jars.
    compileJava(output, "ApiFFM.java");
    compileJava(output, "Api.java", "ApiDirectives.java", "ApiOwnership.java");
    assertTrue(
        java.contains(
            "public static <T> T create(ResourceFactory<T> factory, Failure<? extends T> onFailure,"
                + " NativeBuffer arg0) {"),
        java);
    assertFalse(java.contains(" docMixed(ResourceFactory"), java);
  }

  static Stream<Arguments> borrowRejections() {
    String output =
        "  param output type=ptr<u8> nullable=false ownership=borrowed access=read_write"
            + " nocapture=true@explicit_contract\n";
    String outputBorrow = "borrow transfer output length=capacity lifetime=call\n";
    return Stream.of(
        // What a function's borrows may not share.
        Arguments.of(
            outputBorrow, outputBorrow + outputBorrow, "duplicate borrow: transfer output"),
        Arguments.of(
            "length=capacity",
            "length=count",
            "borrows cannot share a length parameter: transfer count"),
        Arguments.of(
            "length=capacity",
            "length=input",
            "call buffer cannot be another borrow's length: transfer input"),
        Arguments.of(
            "length=capacity",
            "length=output",
            "borrow must identify distinct buffer and length parameters: transfer output"
                + " length=output"),
        Arguments.of(
            "length=capacity",
            "length=absent",
            "borrow must identify distinct buffer and length parameters: transfer output"
                + " length=absent"),
        // Out of scope: a result that could point into a borrowed buffer.
        Arguments.of(
            "return=i32",
            "return=ptr<Session>",
            "call borrow cannot return a pointer: transfer input"),
        Arguments.of(
            "return=i32", "return=ptr<u8>", "call borrow cannot return a pointer: transfer input"),
        // Parameters with no pass-through carrier in every backend.
        Arguments.of(
            "  param flags type=u8\n",
            "  param visit type=fn<Visit>\n",
            "call buffer wrappers pass only scalars and pointers beside their buffers:"
                + " transfer visit"),
        Arguments.of(
            "  param flags type=u8\n",
            "  param pair type=Pair\n",
            "call buffer wrappers pass only scalars and pointers beside their buffers:"
                + " transfer pair"),
        // Every per-buffer rule applies to each buffer.
        Arguments.of(
            output,
            output.replace("nullable=false", "nullable=true nonnull=true@explicit_contract"),
            "nonnull contradicts nullable=true"),
        Arguments.of(
            output,
            output.replace("ptr<u8>", "ptr<i8>"),
            "call buffer requires borrowed ptr<u8>: transfer output"),
        Arguments.of(
            output,
            output.replace("ownership=borrowed", "ownership=owned_by_caller"),
            "call buffer requires borrowed ptr<u8>: transfer output"),
        Arguments.of(
            output,
            output.replace("access=read_write", "access=none"),
            "call buffer requires read, write or read_write access: transfer output"),
        Arguments.of(
            output,
            output.replace(" access=read_write", ""),
            "call buffer requires read, write or read_write access: transfer output"),
        Arguments.of(
            output,
            output.replace("access=read_write", "access=write readonly=true@explicit_contract"),
            "readonly contradicts access"),
        Arguments.of(
            output,
            output.replace(" nocapture=true@explicit_contract", ""),
            "call buffer requires approved nocapture=true: transfer output"),
        Arguments.of(
            output,
            output.replace("access=read_write", "access=read"),
            "shared call buffer requires approved readonly=true: transfer output"),
        Arguments.of(
            output,
            output.replace("\n", " noalias=true@explicit_contract\n"),
            "call buffer cannot impose extent or noalias preconditions: transfer output"),
        Arguments.of(
            "param capacity type=u32",
            "param capacity type=u16",
            "buffer length must be a 32/64-bit integer or usize (bytes): transfer output"
                + " length=capacity"),
        Arguments.of(
            " nounwind=true@explicit_contract\n",
            "\n",
            "ownership wrappers require approved nounwind=true: transfer"),
        Arguments.of(
            "return=i32 error=no_failure nounwind=true@explicit_contract\n",
            "return=void error=no_failure nounwind=true@explicit_contract"
                + " noreturn=true@explicit_contract native_leaf=false@explicit_contract\n",
            "ownership wrappers require returning no_failure native imports: transfer"));
  }

  @ParameterizedTest
  @MethodSource("borrowRejections")
  void rejectsBorrowShapesWithTheirReason(String from, String to, String message) {
    String declarations =
        "callback Visit return=void\nend\n"
            + "struct Pair size=16 align=8\n"
            + "  field a type=i64 offset=0\n"
            + "  field b type=i64 offset=8\n"
            + "end\n";
    String valid = TRANSFER.replace("opaque Session\n", "opaque Session\n" + declarations);
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(valid), true));
    assertTrue(valid.contains(from), "mutation must affect fixture");
    String changed = valid.replace(from, to);
    for (boolean strict : new boolean[] {false, true}) {
      var error =
          assertThrows(
              IllegalArgumentException.class,
              () -> Generator.generate(Dsl.parse(changed), strict),
              to);
      assertEquals(message, error.getMessage());
    }
  }

  /**
   * An optional output beside a required input, one optional input on its own, and one optional
   * buffer behind its 32-bit length on a void function, declared without {@code nullable}.
   */
  static final String DECODE =
      "module decoder target=aarch64-apple-darwin java_class=Api\n"
          + "borrow decode data length=length lifetime=call\n"
          + "borrow decode text length=capacity lifetime=call\n"
          + "import decode return=u64 error=no_failure nounwind=true@explicit_contract\n"
          + "  param data type=ptr<u8> nullable=false ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param length type=u64\n"
          + "  param text type=ptr<u8> nullable=true ownership=borrowed access=write"
          + " nocapture=true@explicit_contract\n"
          + "  param capacity type=u32\n"
          + "end\n"
          + "borrow tally bytes length=count lifetime=call\n"
          + "import tally return=u64 error=no_failure nounwind=true@explicit_contract\n"
          + "  param bytes type=ptr<u8> nullable=true ownership=borrowed access=read"
          + " nocapture=true@explicit_contract readonly=true@explicit_contract\n"
          + "  param count type=u64\n"
          + "end\n"
          + "borrow clear bytes length=count lifetime=call\n"
          + "import clear return=void error=no_failure nounwind=true@explicit_contract\n"
          + "  param count type=i32\n"
          + "  param bytes type=ptr<u8> ownership=borrowed access=read_write"
          + " nocapture=true@explicit_contract\n"
          + "end\n";

  @Test
  void nullableBuffersAreAcceptedInBothModes() throws Exception {
    assertTrue(
        source().contains("nullable=false ownership=borrowed"),
        "fixture must hold nullable=false on a borrow buffer");
    // The DSL default is nullable=true, so a buffer declared without nullable is a nullable one.
    String defaulted = source().replace("nullable=false ownership=borrowed", "ownership=borrowed");
    String explicit =
        source().replace("nullable=false ownership=borrowed", "nullable=true ownership=borrowed");
    for (boolean strict : new boolean[] {false, true}) {
      var required = Generator.generate(Dsl.parse(source()), strict);
      var optional = Generator.generate(Dsl.parse(explicit), strict);
      assertEquals(optional, Generator.generate(Dsl.parse(defaulted), strict));
      // Nullability is part of the descriptor, and only the nullable form takes an absent buffer.
      assertNotEquals(required.get("seam.abi"), optional.get("seam.abi"));
      assertTrue(required.get("seam.rs").contains("pub fn checksum(bytes: &[u8]) -> u64 {"));
      assertFalse(required.get("seam.rs").contains("Option<&"), required.get("seam.rs"));
      assertFalse(required.get("NativeApiOwnership.java").contains("== null"));
      assertFalse(required.get("NativeApiFFM.java").contains("absent"));
      assertTrue(
          optional.get("seam.rs").contains("pub fn checksum(bytes: Option<&[u8]>) -> u64 {"),
          optional.get("seam.rs"));
      assertTrue(
          optional.get("seam.rs").contains("pub fn increment(bytes: Option<&mut [u8]>) {"),
          optional.get("seam.rs"));
      assertTrue(
          optional
              .get("NativeApiOwnership.java")
              .contains("        if (arg0 != null) arg0.acquire(false);\n"));
    }
    // A buffer cannot be both: the general rule for every pointer still applies to it.
    String contradictory =
        source()
            .replace(
                "nullable=false ownership=borrowed access=read nocapture",
                "nullable=true ownership=borrowed access=read nonnull=true@explicit_contract"
                    + " nocapture");
    assertNotEquals(source(), contradictory);
    for (boolean strict : new boolean[] {false, true})
      assertEquals(
          "nonnull contradicts nullable=true",
          assertThrows(
                  IllegalArgumentException.class,
                  () -> Generator.generate(Dsl.parse(contradictory), strict))
              .getMessage());
  }

  @Test
  void absentBuffersAreNeverAcquiredPinnedOrReleased() {
    String java = Generator.generate(Dsl.parse(DECODE), true).get("ApiOwnership.java");
    // Off-heap: a null NativeBuffer is absent. It is not acquired or released, reads as length
    // zero and passes the null pointer; one that is present keeps the stack dummy when empty.
    assertTrue(
        java.contains(
            """
                public static long decode(NativeBuffer arg0, NativeBuffer arg2) {
                    arg0.acquire(false);
                    try {
                        long length0 = arg0.byteSize();
                        long address0 = arg0.address();
                        if (length0 < 0 || (address0 == 0 && length0 != 0)) throw new IllegalArgumentException("invalid buffer extent");
                        org.graalvm.nativeimage.c.type.CCharPointer pointer0 = address0 == 0
                            ? Api.empty$() : org.graalvm.word.WordFactory.pointer(address0);
                        if (arg2 != null) arg2.acquire(true);
                        try {
                            long length2 = arg2 == null ? 0 : arg2.byteSize();
                            if (length2 > 4294967295L) throw new IllegalArgumentException("buffer length exceeds ABI range");
                            long address2 = arg2 == null ? 0 : arg2.address();
                            if (length2 < 0 || (address2 == 0 && length2 != 0)) throw new IllegalArgumentException("invalid buffer extent");
                            org.graalvm.nativeimage.c.type.CCharPointer pointer2 = arg2 == null ? org.graalvm.word.WordFactory.nullPointer() : address2 == 0
                                ? Api.empty$() : org.graalvm.word.WordFactory.pointer(address2);
                            return Api.decode(pointer0, length0, pointer2, (int) length2);
                        } finally {
                            if (arg2 != null) arg2.release(true);
                            java.lang.ref.Reference.reachabilityFence(arg2);
                        }
                    } finally {
                        arg0.release(false);
                        java.lang.ref.Reference.reachabilityFence(arg0);
                    }
                }
            """),
        java);
    // Arrays beside others: a null array has length zero, is not pinned, and passes null.
    assertTrue(
        java.contains(
            """
                /** Array convenience path; caller prevents conflicting concurrent array access.
                 * @param arg0 the call or array argument
                 * @param arg2 the call or array argument
                 * @return the native return value
                 */
                public static long decode(byte[] arg0, byte[] arg2) {
                    long length0 = arg0.length;
                    long length2 = arg2 == null ? 0 : arg2.length;
                    org.graalvm.nativeimage.PinnedObject pin0 = length0 == 0 ? null : org.graalvm.nativeimage.PinnedObject.create(arg0);
                    try {
                        org.graalvm.nativeimage.c.type.CCharPointer pointer0 = pin0 == null
                            ? Api.empty$() : pin0.addressOfArrayElement(0);
                        org.graalvm.nativeimage.PinnedObject pin2 = length2 == 0 ? null : org.graalvm.nativeimage.PinnedObject.create(arg2);
                        try {
                            org.graalvm.nativeimage.c.type.CCharPointer pointer2 = arg2 == null ? org.graalvm.word.WordFactory.nullPointer() : pin2 == null
                                ? Api.empty$() : pin2.addressOfArrayElement(0);
                            return Api.decode(pointer0, length0, pointer2, (int) length2);
                        } finally {
                            if (pin2 != null) pin2.close();
                        }
                    } finally {
                        if (pin0 != null) pin0.close();
                    }
                }
            """),
        java);
    // One array: the absent case returns ahead of the path a single buffer has always had.
    assertTrue(
        java.contains(
            """
                /** Array convenience path; caller prevents conflicting concurrent array access.
                 * @param arg0 the call or array argument
                 * @return the native return value
                 */
                public static long tally(byte[] arg0) {
                    if (arg0 == null) {
                        long length = 0;
                        org.graalvm.nativeimage.c.type.CCharPointer pointer = org.graalvm.word.WordFactory.nullPointer();
                        return Api.tally(pointer, length);
                    }
                    long length = arg0.length;
                    if (length == 0) {
                        org.graalvm.nativeimage.c.type.CCharPointer pointer = Api.empty$();
                        return Api.tally(pointer, length);
                    }
                    org.graalvm.nativeimage.PinnedObject pin = org.graalvm.nativeimage.PinnedObject.create(arg0);
                    try {
                        org.graalvm.nativeimage.c.type.CCharPointer pointer = pin.addressOfArrayElement(0);
                        return Api.tally(pointer, length);
                    } finally {
                        pin.close();
                    }
                }
            """),
        java);
    // A void result returns explicitly, and a 32-bit length is still range-checked and narrowed.
    assertTrue(
        java.contains(
            """
                public static void clear(NativeBuffer arg1) {
                    if (arg1 != null) arg1.acquire(true);
                    try {
                        long length = arg1 == null ? 0 : arg1.byteSize();
                        if (length > 2147483647L) throw new IllegalArgumentException("buffer length exceeds ABI range");
                        long address = arg1 == null ? 0 : arg1.address();
                        if (length < 0 || (address == 0 && length != 0)) throw new IllegalArgumentException("invalid buffer extent");
                        org.graalvm.nativeimage.c.type.CCharPointer pointer = arg1 == null ? org.graalvm.word.WordFactory.nullPointer() : address == 0
                            ? Api.empty$() : org.graalvm.word.WordFactory.pointer(address);
                        Api.clear((int) length, pointer);
                    } finally {
                        if (arg1 != null) arg1.release(true);
                        java.lang.ref.Reference.reachabilityFence(arg1);
                    }
                }
                /** Array convenience path; caller prevents conflicting concurrent array access.
                 * @param arg1 the call or array argument
                 */
                public static void clear(byte[] arg1) {
                    if (arg1 == null) {
                        long length = 0;
                        org.graalvm.nativeimage.c.type.CCharPointer pointer = org.graalvm.word.WordFactory.nullPointer();
                        Api.clear((int) length, pointer);
                        return;
                    }
                    long length = arg1.length;
            """),
        java);
    // Plain try/finally only: these wrappers may sit on partially evaluated paths (#87).
    assertFalse(java.contains("try ("), java);
    assertFalse(java.contains("addSuppressed"), java);
    // Declaring the same buffers non-null gives the wrappers such buffers have always had.
    String required =
        Generator.generate(
                Dsl.parse(
                    DECODE
                        .replace("nullable=true", "nullable=false")
                        .replace(
                            "type=ptr<u8> ownership=borrowed",
                            "type=ptr<u8> nullable=false ownership=borrowed")),
                true)
            .get("ApiOwnership.java");
    assertFalse(required.contains("nullPointer"), required);
    assertFalse(required.contains("arg2 == null") || required.contains("arg2 != null"), required);
    assertTrue(required.contains("            arg2.acquire(true);\n"), required);
  }

  @Test
  void nullableBuffersAreOptionalSlicesInRust() {
    String rust = Generator.generate(Dsl.parse(DECODE), true).get("seam.rs");
    // None is the null pointer with length zero. The option is consumed once, under its own
    // name, whichever of the buffer and its length comes first among the arguments.
    assertTrue(
        rust.contains(
            """
            pub mod ownership {
                // A slice's length or a batch's count always fits a u64: the wrappers pass one as a cast, decided
                // here once. Only a narrower or signed carrier is checked at each call.
                const _: () = assert!(usize::BITS <= u64::BITS);
                pub fn clear(bytes: Option<&mut [u8]>) {
                    let bytes = bytes.map_or((core::ptr::null_mut(), 0), |bytes| (bytes.as_mut_ptr(), bytes.len()));
                    unsafe { super::clear(bytes.1.try_into().expect("buffer length exceeds ABI range"), bytes.0) }
                }
                pub fn decode(data: &[u8], text: Option<&mut [u8]>) -> u64 {
                    let text = text.map_or((core::ptr::null_mut(), 0), |text| (text.as_mut_ptr(), text.len()));
                    unsafe { super::decode(data.as_ptr(), data.len() as u64, text.0, text.1.try_into().expect("buffer length exceeds ABI range")) }
                }
                pub fn tally(bytes: Option<&[u8]>) -> u64 {
                    let bytes = bytes.map_or((core::ptr::null(), 0), |bytes| (bytes.as_ptr(), bytes.len()));
                    unsafe { super::tally(bytes.0, bytes.1 as u64) }
                }
            }
            """),
        rust);
    // The wrapper is unsafe for a pointer that passes through, never for an optional buffer.
    String pointer =
        Generator.generate(
                Dsl.parse(
                    DECODE.replace(
                        "  param capacity type=u32\n",
                        "  param capacity type=u32\n  param written type=ptr<u32>\n")),
                true)
            .get("seam.rs");
    assertTrue(
        pointer.contains(
            "    pub unsafe fn decode(data: &[u8], text: Option<&mut [u8]>, written: *mut u32)"
                + " -> u64 {\n"
                + "        let text = text.map_or("),
        pointer);
    assertTrue(pointer.contains("    pub fn tally(bytes: Option<&[u8]>) -> u64 {\n"), pointer);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "NativeBuffer",
        "NativeDestructor",
        "ResourceFactory",
        "java",
        "org",
        "core",
        "Option",
        "Drop",
        "Send",
        "Sync"
      })
  void rejectsReservedNativeClassNamesInOwnershipScope(String reserved) throws Exception {
    assertTrue(source().contains("java_class=NativeApi"), "fixture must name a java_class");
    String changed = source().replace("java_class=NativeApi", "java_class=" + reserved);
    var relaxed =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(changed), false),
            "relaxed mode must reject reserved java_class=" + reserved);
    assertEquals("reserved native/ownership class name", relaxed.getMessage());
    var strict =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(changed), true),
            "strict mode must reject reserved java_class=" + reserved);
    assertEquals("reserved native/ownership class name", strict.getMessage());
  }

  @ParameterizedTest
  @CsvSource({
    "Drop, reserved resource name",
    "Send, reserved resource name",
    "Sync, reserved resource name",
    "Option, type shadows generated name: Option",
    "core, type shadows generated name: core"
  })
  void rejectsReservedResourceNamesInOwnershipScope(String reserved, String message)
      throws Exception {
    assertTrue(source().contains("opaque Ticket"), "fixture must name a resource Ticket");
    String changed = source().replace("Ticket", reserved);
    // Globally reserved type names are rejected before ownership-specific validation.
    var relaxed =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(changed), false),
            "relaxed mode must reject reserved resource name=" + reserved);
    assertEquals(message, relaxed.getMessage());
    var strict =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(changed), true),
            "strict mode must reject reserved resource name=" + reserved);
    assertEquals(message, strict.getMessage());
  }

  @Test
  void ownershipTraitsAreEmittedFullyQualified() throws Exception {
    String rust = Generator.generate(Dsl.parse(source()), true).get("seam.rs");
    assertTrue(rust.contains("impl core::ops::Drop for Ticket"));
    assertTrue(rust.contains("unsafe impl core::marker::Send for Ticket"));
    assertTrue(rust.contains("unsafe impl core::marker::Sync for Ticket"));
    assertFalse(rust.contains("impl Drop for Ticket"));
    assertFalse(rust.contains("unsafe impl Send for Ticket"));
    assertFalse(rust.contains("unsafe impl Sync for Ticket"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "opaque ownership",
        "struct ownership size=8 align=8\nfield a type=i64 offset=0\nend",
        "callback ownership return=void\nend",
        "enum ownership type=u8\nvalue a = 0\nend",
        "flags ownership type=u8\nbit a = 0\nend"
      })
  void rejectsOwnershipNameReservedForWrappers(String declaration) throws Exception {
    String source = source() + "\n" + declaration + "\n";
    var relaxed =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(source), false),
            "relaxed mode must reject reserved name for: " + declaration);
    assertEquals("ownership is reserved when wrappers are generated", relaxed.getMessage());
    var strict =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(source), true),
            "strict mode must reject reserved name for: " + declaration);
    assertEquals("ownership is reserved when wrappers are generated", strict.getMessage());
  }

  @Test
  void reservedNameGuardSkipsBareModulesWithoutOwnership() {
    String bare =
        "module demo target=aarch64-apple-darwin java_class=java\n"
            + "import inspect return=i64 error=no_failure\n"
            + "  param value type=ptr<i64> nullable=false ownership=borrowed access=read\n"
            + "end\n";
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(bare), false));
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(bare), true));
    assertTrue(Generator.generate(Dsl.parse(bare), true).containsKey("java.java"));
  }

  @Test
  void reservedNameGuardAllowsCallbackOwnershipInBareModules() {
    String bare =
        "module demo target=aarch64-apple-darwin\n"
            + "callback ownership return=void\nend\n"
            + "import inspect return=i64 error=no_failure\n"
            + "  param value type=ptr<i64> nullable=false ownership=borrowed access=read\n"
            + "end\n";
    var relaxed = assertDoesNotThrow(() -> Generator.generate(Dsl.parse(bare), false));
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(bare), true));
    assertTrue(relaxed.get("seam.rs").contains("pub type ownership = "));
    assertFalse(relaxed.get("seam.rs").contains("pub mod ownership"));
  }

  static Stream<Arguments> coreAndOptionAcrossDeclaredKinds() {
    return Stream.of(
        Arguments.of("opaque", "core"),
        Arguments.of("opaque", "Option"),
        Arguments.of("struct", "core"),
        Arguments.of("struct", "Option"),
        Arguments.of("callback", "core"),
        Arguments.of("callback", "Option"));
  }

  static String reservedDeclaration(String kind, String name) {
    return switch (kind) {
      case "opaque" -> "opaque " + name;
      case "struct" -> "struct " + name + " size=8 align=8\nfield a type=i64 offset=0\nend";
      case "callback" -> "callback " + name + " return=void\nend";
      default -> throw new IllegalArgumentException(kind);
    };
  }

  @ParameterizedTest
  @MethodSource("coreAndOptionAcrossDeclaredKinds")
  void rejectsCoreOrOptionDeclaredTypesInBareModules(String kind, String reserved) {
    String source =
        "module demo target=aarch64-apple-darwin\n"
            + reservedDeclaration(kind, reserved)
            + "\nimport inspect return=i64 error=no_failure\n"
            + "  param value type=ptr<i64> nullable=false ownership=borrowed access=read\n"
            + "end\n";
    String message = "type shadows generated name: " + reserved;
    var relaxed =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(source), false),
            "relaxed mode must reject " + kind + " '" + reserved + "'");
    assertEquals(message, relaxed.getMessage());
    var strict =
        assertThrows(
            IllegalArgumentException.class,
            () -> Generator.generate(Dsl.parse(source), true),
            "strict mode must reject " + kind + " '" + reserved + "'");
    assertEquals(message, strict.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"NativeBuffer", "NativeDestructor", "ResourceFactory", "java", "org"})
  void keepsOwnershipReservedNamesAllowedForDeclaredTypesInBareModules(String name) {
    String source =
        "module demo target=aarch64-apple-darwin\n"
            + "opaque "
            + name
            + "\n"
            + "import inspect return=i64 error=no_failure\n"
            + "  param value type=ptr<i64> nullable=false ownership=borrowed access=read\n"
            + "end\n";
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(source), false), "relaxed: " + name);
    assertDoesNotThrow(() -> Generator.generate(Dsl.parse(source), true), "strict: " + name);
  }

  @ParameterizedTest
  @CsvSource({"align,false", "align,abc", "align,0", "dereferenceable,x", "dereferenceable,false"})
  void rejectsNonNumericAlignmentFacts(String fact, String value) throws Exception {
    String anchor = "readonly=true@explicit_contract";
    String original = source();
    assertTrue(original.contains(anchor), "mutation must affect fixture");
    String changed =
        original.replace(anchor, anchor + " " + fact + "=" + value + "@explicit_contract");
    IllegalArgumentException e =
        assertThrows(
            IllegalArgumentException.class, () -> Generator.generate(Dsl.parse(changed), false));
    assertEquals(fact + " requires a positive integer: " + value, e.getMessage());
  }
}
