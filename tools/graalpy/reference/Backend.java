// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
package dev.elide.myna.graalpy;

/** Build this host without the substitution or the linked table. */
final class Backend {
  static void bind() {}

  static void verify() {}

  static void verifyAddress(int id, long address) {}

  static void unbind() {}
}
