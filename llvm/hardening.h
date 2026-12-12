// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Control-flow protection marks of ELF objects, archives and LLVM bitcode, per member.
#ifndef MYNA_LLVM_HARDENING_H
#define MYNA_LLVM_HARDENING_H

#include "llvm/ADT/ArrayRef.h"
#include "llvm/ADT/STLFunctionalExtras.h"
#include "llvm/ADT/StringRef.h"
#include "llvm/Support/Error.h"
#include <string>

namespace myna {

/// Every input was read, and at least one member lacks a required mark. Its failure lines
/// (`myna: <input>(<member>): missing <mark>`) are already on stderr.
class MissingMarks : public llvm::ErrorInfo<MissingMarks> {
public:
  static char ID;
  void log(llvm::raw_ostream &OS) const override;
  std::error_code convertToErrorCode() const override;
};

/// Reads every input, writes the manifest when \p ManifestPath is not empty, and checks
/// \p Require (`cet=shstk+ibt`, `cet=ibt`, `cet=shstk`, `pac-ret`, `bti`, `pac-ret+bti`, or empty
/// to only report). Returns MissingMarks when a member lacks a required mark; any other error
/// means an unsupported or malformed input, and then no manifest is written. Reading one bitcode
/// module may take at most \p BitcodeTimeoutMs milliseconds; past that the process names the
/// module on stderr and exits with status 2 (malformed input) without reporting anything.
llvm::Error verifyHardening(llvm::ArrayRef<std::string> Inputs, llvm::StringRef Require,
                            llvm::StringRef ManifestPath, unsigned BitcodeTimeoutMs);

/// Runs \p Work as verifyHardening runs one bitcode read: if it outlasts \p LimitMs, the process
/// names \p Name on stderr and exits with status 2. Exposed for tests of the limit itself.
void runUnderBitcodeLimit(unsigned LimitMs, llvm::StringRef Name, llvm::function_ref<void()> Work);

} // namespace myna

#endif
