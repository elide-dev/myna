// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Test-only entry point for the production applicator translation unit.
#include "llvm/IR/IRBuilder.h"
#include <chrono>
#include <sys/wait.h>
#include <thread>
#include <unistd.h>

static void rejects(Error E, StringRef Expected) {
  if (!E) {
    errs() << "Expected rejection: " << Expected << '\n';
    std::abort();
  }
  auto Message = toString(std::move(E));
  if (!StringRef(Message).contains(Expected)) {
    errs() << "Wrong rejection: " << Message << '\n';
    std::abort();
  }
}

int main() {
  rejects(run(), "input and output must differ");
  // The subcommand maps MissingMarks to exit 1 without printing it; keep its message meaningful.
  if (toString(make_error<myna::MissingMarks>()) != "missing required protection marks" ||
      myna::MissingMarks().convertToErrorCode() != inconvertibleErrorCode())
    std::abort();
  LLVMContext Ctx;
  auto Set = [&](Attribute A) { return AttributeSet::get(Ctx, {A}); };
  rejects(validateAttributes(Set(Attribute::get(Ctx, Attribute::NoUnwind)), false),
          "function contract on parameter");
  rejects(validateAttributes(Set(Attribute::get(Ctx, Attribute::NonNull)), true),
          "parameter contract on function");
  auto Conflict = merge(Ctx, Set(Attribute::get(Ctx, Attribute::StackAlignment, 8)),
                        Set(Attribute::get(Ctx, Attribute::StackAlignment, 16)));
  if (Conflict)
    std::abort();
  rejects(Conflict.takeError(), "parameterized contract conflicts");

  Module Invalid("invalid-contract", Ctx);
  Invalid.setTargetTriple(Triple("x86_64-unknown-linux-gnu"));
  auto *I64 = Type::getInt64Ty(Ctx);
  auto *F = Function::Create(FunctionType::get(I64, {I64}, false), GlobalValue::ExternalLinkage,
                             "f", Invalid);
  F->addParamAttr(0, Attribute::NonNull);
  rejects(validateContracts(Invalid), "pointer contracts on non-pointer");

  Module Contract("contract", Ctx);
  Contract.setTargetTriple(Invalid.getTargetTriple());
  auto *Ptr = PointerType::getUnqual(Ctx);
  auto *Signature = FunctionType::get(Ptr, false);
  Function::Create(Signature, GlobalValue::ExternalLinkage, "f", Contract);
  Module Input("input", Ctx);
  Input.setTargetTriple(Contract.getTargetTriple());
  F = Function::Create(Signature, GlobalValue::ExternalLinkage, "f", Input);
  F->addRetAttr(Attribute::getWithByRefType(Ctx, I64));
  rejects(apply(Input, Contract, std::string(64, 'a')), "unsupported ABI attribute");
  F->removeRetAttr(Attribute::ByRef);
  auto *Caller = Function::Create(Signature, GlobalValue::ExternalLinkage, "caller", Input);
  IRBuilder<> Builder(BasicBlock::Create(Ctx, "entry", Caller));
  auto *Call = Builder.CreateCall(F);
  Call->addRetAttr(Attribute::getWithByRefType(Ctx, I64));
  Builder.CreateRet(Call);
  rejects(apply(Input, Contract, std::string(64, 'a')), "unsupported ABI attribute");
  Call->removeRetAttr(Attribute::ByRef);
  // A malformed return must never survive final module verification.
  Caller->getEntryBlock().getTerminator()->eraseFromParent();
  Builder.SetInsertPoint(&Caller->getEntryBlock());
  Builder.CreateRetVoid();
  rejects(apply(Input, Contract, std::string(64, 'a')),
          "rewritten module failed LLVM verification");

  // A bitcode read that outlasts its limit ends the process with status 2, naming the module. The
  // stuck read is simulated, so the limit fires every time; it runs in a child, which it ends.
  int Pipe[2];
  if (pipe(Pipe) != 0)
    std::abort();
  pid_t Child = fork();
  if (Child < 0)
    std::abort();
  if (Child == 0) {
    dup2(Pipe[1], 2);
    close(Pipe[0]);
    myna::runUnderBitcodeLimit(5, "stuck.bc",
                               [] { std::this_thread::sleep_for(std::chrono::seconds(60)); });
    _exit(0);
  }
  close(Pipe[1]);
  std::string Stderr;
  char Chunk[256];
  for (ssize_t Read; (Read = read(Pipe[0], Chunk, sizeof Chunk)) > 0;)
    Stderr.append(Chunk, Read);
  close(Pipe[0]);
  int Status = 0;
  if (waitpid(Child, &Status, 0) != Child || !WIFEXITED(Status) || WEXITSTATUS(Status) != 2 ||
      Stderr != "myna: stuck.bc: malformed bitcode: the bitcode reader did not finish within 5 ms\n") {
    errs() << "bitcode limit: status " << Status << ", stderr: " << Stderr << '\n';
    std::abort();
  }
  // A read that finishes in time returns normally and leaves the process running.
  bool Ran = false;
  myna::runUnderBitcodeLimit(60000, "quick.bc", [&] { Ran = true; });
  if (!Ran)
    std::abort();
  return 0;
}
