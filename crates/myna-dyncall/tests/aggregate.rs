// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT

use myna_dyncall::aggregate::{
    Error, Part, Passing,
    Passing::{Indirect, Stack, X87},
    Signature, Type,
};
use myna_dyncall::layout::Record::{Struct, Union};
use myna_dyncall::{
    Abi::{Aapcs64, AppleArm64, SysV, WindowsX64},
    Location,
    Location::{Fp, Gp},
    Scalar::{F32, F64, I8, I32, I64, U8},
};
use std::io::Write;
use std::path::PathBuf;
use std::process::{Command, Stdio};

type Test = Result<(), Box<dyn std::error::Error>>;

fn regs(parts: &[(Location, u8, u8)]) -> Passing {
    Passing::Registers(
        parts
            .iter()
            .map(|&(register, offset, bytes)| Part {
                register,
                offset,
                bytes,
            })
            .collect(),
    )
}

#[test]
fn sysv_rollback_and_nested_alignment() -> Test {
    let i = Type::scalar(SysV, I64);
    let d = Type::scalar(SysV, F64);
    let mixed = Type::record(SysV, Struct, &[&i, &d], None)?;
    let mut args = vec![&i; 6];
    args.extend([&mixed, &d]);
    let sig = Signature::classify(SysV, &args, Some(&mixed))?;
    assert_eq!(sig.arguments[6], Stack(0));
    assert_eq!(sig.arguments[7], regs(&[(Fp(0), 0, 8)]));
    assert_eq!(sig.result, Some(regs(&[(Gp(0), 0, 8), (Fp(0), 8, 8)])));
    let mut args = vec![&d; 8];
    args.extend([&mixed, &i]);
    let sig = Signature::classify(SysV, &args, None)?;
    assert_eq!(sig.arguments[8], Stack(0));
    assert_eq!(sig.arguments[9], regs(&[(Gp(0), 0, 8)]));
    let b = Type::scalar(SysV, I8);
    let inner = Type::record(SysV, Struct, &[&b, &Type::scalar(SysV, I32)], Some(1))?;
    let aligned = Type::record(SysV, Struct, &[&b.array(3)?, &inner], Some(1))?;
    let sig = Signature::classify(SysV, &[&inner, &aligned], Some(&inner))?;
    assert_eq!(
        sig.result,
        Some(Indirect {
            pointer: Gp(0),
            alignment: 1
        })
    );
    assert_eq!(sig.arguments[0], Stack(0));
    assert_eq!(sig.arguments[1], regs(&[(Gp(1), 0, 8)]));
    let ld = Type::long_double(SysV);
    let record = Type::record(SysV, Struct, &[&ld], None)?;
    let sig = Signature::classify(SysV, &[&inner, &ld, &record], Some(&ld))?;
    assert_eq!(sig.result, Some(X87));
    assert_eq!(*sig.arguments, [Stack(0), Stack(16), Stack(32)]);
    let union = Type::record(SysV, Union, &[&ld, &d], None)?;
    let both = Type::record(SysV, Union, &[&ld, &i.array(2)?], None)?;
    let sig = Signature::classify(SysV, &[&union], Some(&both))?;
    assert_eq!(sig.result, Some(regs(&[(Gp(0), 0, 8), (Gp(1), 8, 8)])));
    assert_eq!(sig.arguments[0], Stack(0));
    Ok(())
}

#[test]
fn arm_hfa_exhaustion_and_indirect_results() -> Test {
    for abi in [AppleArm64, Aapcs64] {
        let f = Type::scalar(abi, F32);
        let i = Type::scalar(abi, I32);
        let hfa = Type::record(abi, Union, &[&f, &f.array(3)?], None)?;
        let big = Type::record(abi, Struct, &[&f.array(5)?], None)?;
        let pair = Type::record(abi, Struct, &[&i.array(4)?], None)?;
        let mut args = vec![&f; 7];
        args.extend([&hfa, &f, &i, &big]);
        let sig = Signature::classify(abi, &args, Some(&big))?;
        assert_eq!(
            sig.result,
            Some(Indirect {
                pointer: Gp(8),
                alignment: 4
            })
        );
        assert_eq!(sig.arguments[7], Stack(0));
        assert_eq!(
            sig.arguments[8],
            Stack(if abi == AppleArm64 { 12 } else { 16 })
        );
        assert_eq!(sig.arguments[9], regs(&[(Gp(0), 0, 4)]));
        assert_eq!(
            sig.arguments[10],
            Indirect {
                pointer: Gp(1),
                alignment: 4
            }
        );
        let mut args = vec![&i; 7];
        args.extend([&pair, &i, &big]);
        let sig = Signature::classify(abi, &args, Some(&hfa))?;
        assert_eq!(sig.arguments[7], Stack(0));
        assert_eq!(sig.arguments[8], Stack(16));
        assert_eq!(
            sig.arguments[9],
            Indirect {
                pointer: Location::Stack(24),
                alignment: 4
            }
        );
        assert_eq!(
            sig.result,
            Some(regs(&[(Fp(0), 0, 4), (Fp(1), 4, 4), (Fp(2), 8, 4)]))
        );
        let ld = Type::long_double(abi);
        let aligned = Type::record(abi, Union, &[&ld, &i], None)?;
        let sig = Signature::classify(abi, &[&i, &aligned], Some(&ld))?;
        if abi == Aapcs64 {
            assert_eq!(sig.arguments[1], regs(&[(Gp(2), 0, 8), (Gp(3), 8, 8)]));
            assert_eq!(sig.result, Some(regs(&[(Fp(0), 0, 16)])));
        } else {
            assert_eq!(sig.arguments[1], regs(&[(Gp(1), 0, 8)]));
            assert_eq!(sig.result, Some(regs(&[(Fp(0), 0, 8)])));
        }
    }
    Ok(())
}

#[test]
fn windows_positional_slots_and_copies() -> Test {
    let d = Type::long_double(WindowsX64);
    let small = Type::record(WindowsX64, Struct, &[&d], None)?;
    let big = Type::record(WindowsX64, Struct, &[&d, &d], None)?;
    let sig = Signature::classify(WindowsX64, &[&d, &small, &big, &big, &d], Some(&big))?;
    assert_eq!(
        sig.result,
        Some(Indirect {
            pointer: Gp(0),
            alignment: 8
        })
    );
    assert_eq!(
        *sig.arguments,
        [
            regs(&[(Fp(1), 0, 8)]),
            regs(&[(Gp(2), 0, 8)]),
            Indirect {
                pointer: Gp(3),
                alignment: 16
            },
            Indirect {
                pointer: Location::Stack(0),
                alignment: 16
            },
            Stack(8)
        ]
    );
    Ok(())
}

#[test]
fn limits() -> Test {
    let i = Type::scalar(SysV, I64);
    let large = Type::record(SysV, Struct, &[&i.array(32)?], None)?;
    assert_eq!(large.layout().size(), 256);
    assert_eq!(Signature::classify(SysV, &[&large], None)?.stack_words, 32);
    assert_eq!(Signature::classify(SysV, &[&i; 7], None)?.stack_words, 8);
    for (call, error) in [
        (
            Signature::classify(SysV, &[&large, &large], None),
            Error::StackOverflow,
        ),
        (
            Signature::classify(WindowsX64, &[], Some(&i)),
            Error::MixedAbi,
        ),
        (
            Signature::classify(SysV, &[&i.array(1)?], None),
            Error::BareArray,
        ),
    ] {
        assert_eq!(call, Err(error));
        assert!(!error.to_string().is_empty());
    }
    Ok(())
}

/// Compare front-end argument and result carrier decisions using identity functions.
/// The target calling convention assigns physical registers after this IR stage.
#[test]
fn clang_carriers() -> Test {
    let Some(root) = std::env::var_os("ELIDE_TOOLCHAIN_HOME") else {
        return Ok(());
    };
    let compiler = PathBuf::from(root).join("bin/clang");
    let source = br#"
        typedef struct { int a; double b; } Mixed;
        typedef struct { float a[3]; } Triple;
        typedef struct { double a[3]; } Large;
        typedef struct { long double a; } Extended;
        typedef union { double a; double b[2]; } Pair;
        typedef union { long long a; double b; } Overlap;
        #pragma pack(push,1)
        typedef struct { int a; double b; } Packed;
        #pragma pack(pop)
        #define PROBE(T) T probe_##T(T arg) {return arg;}
        PROBE(Mixed) PROBE(Triple) PROBE(Large) PROBE(Extended)
        PROBE(Pair) PROBE(Overlap) PROBE(Packed)
    "#;
    for (abi, triple) in [
        (SysV, "x86_64-unknown-linux-gnu"),
        (SysV, "x86_64-unknown-linux-musl"),
        (Aapcs64, "aarch64-unknown-linux-gnu"),
        (AppleArm64, "arm64-apple-darwin"),
        (WindowsX64, "x86_64-pc-windows-msvc"),
    ] {
        let mut child = Command::new(&compiler)
            .args([
                "--no-default-config",
                "-target",
                triple,
                "-x",
                "c",
                "-std=c11",
                "-Werror",
                "-S",
                "-emit-llvm",
                "-o",
                "-",
                "-",
            ])
            .stdin(Stdio::piped())
            .stdout(Stdio::piped())
            .spawn()?;
        child
            .stdin
            .take()
            .ok_or("missing clang stdin")?
            .write_all(source)?;
        let output = child.wait_with_output()?;
        assert!(output.status.success(), "{triple}");
        let ir = String::from_utf8(output.stdout)?;
        let i = Type::scalar(abi, I32);
        let d = Type::scalar(abi, F64);
        let f = Type::scalar(abi, F32);
        for (name, ty) in [
            ("Mixed", Type::record(abi, Struct, &[&i, &d], None)?),
            ("Triple", Type::record(abi, Struct, &[&f.array(3)?], None)?),
            ("Large", Type::record(abi, Struct, &[&d.array(3)?], None)?),
            (
                "Extended",
                Type::record(abi, Struct, &[&Type::long_double(abi)], None)?,
            ),
            ("Pair", Type::record(abi, Union, &[&d, &d.array(2)?], None)?),
            (
                "Overlap",
                Type::record(abi, Union, &[&Type::scalar(abi, I64), &d], None)?,
            ),
            ("Packed", Type::record(abi, Struct, &[&i, &d], Some(1))?),
        ] {
            let sig = Signature::classify(abi, &[&ty], Some(&ty))?;
            let label = format!(" @probe_{name}(");
            let (ret, args) = ir
                .lines()
                .filter(|l| l.starts_with("define "))
                .find_map(|l| l.split_once(&label))
                .ok_or_else(|| format!("missing {name} in {triple}"))?;
            let actual = sig.result.ok_or("missing result")?;
            assert_eq!(
                args.contains("sret("),
                matches!(actual, Indirect { .. }),
                "{name} {triple} {args}"
            );
            assert_eq!(
                args.contains("byval("),
                matches!(sig.arguments[0], Stack(_)),
                "{name} {triple} {args}"
            );
            assert_eq!(
                args.contains(", ptr ") && !args.contains("byval("),
                matches!(sig.arguments[0], Indirect { .. }),
                "{name} {triple} {args}"
            );
            match actual {
                Passing::Registers(parts) => {
                    assert_eq!(sig.arguments[0], Passing::Registers(parts.clone()));
                    let regs = parts.iter().map(|p| p.register).collect::<Vec<_>>();
                    let expected = match (abi, regs.as_slice()) {
                        (_, [Gp(0)]) => "i64",
                        (SysV, [Gp(0), Fp(0)]) => "{ i32, double }",
                        (SysV, [Fp(0), Fp(1)]) if name == "Triple" => "{ <2 x float>, float }",
                        (SysV, [Fp(0), Fp(1)]) => "{ double, double }",
                        (_, [Gp(0), Gp(1)]) => "[2 x i64]",
                        (_, _) => {
                            let base = match parts[0].bytes {
                                4 => "float",
                                8 => "double",
                                _ => "fp128",
                            };
                            assert!(
                                args.starts_with(&format!("[{} x {base}]", parts.len())),
                                "{args}"
                            );
                            for (i, p) in parts.iter().enumerate() {
                                assert_eq!(p.register, Fp(u8::try_from(i)?));
                            }
                            name
                        }
                    };
                    assert!(ret.ends_with(expected), "{triple} {name} {ret}");
                }
                X87 => assert!(ret.ends_with("x86_fp80")),
                _ => assert!(ret.ends_with("void")),
            }
        }
    }
    Ok(())
}

/// Return only the trailing scalar so the optimized callee exposes its stack offset.
#[test]
fn arm_spilled_records_match_clang() -> Test {
    let source = br#"
        struct Floats { float values[3]; };
        struct Bytes { unsigned char values[3]; };
        float tail_float(double a, double b, double c, double d, double e, double f,
                         double g, double h, struct Floats record, float tail) { return tail; }
        unsigned char tail_byte(int a, int b, int c, int d, int e, int f,
                                int g, int h, struct Bytes record, unsigned char tail) { return tail; }
    "#;
    for (abi, triple, float_offset) in [
        (AppleArm64, "arm64-apple-darwin", 12),
        (Aapcs64, "aarch64-unknown-linux-gnu", 16),
    ] {
        for (leading, trailing, offset) in [(F64, F32, float_offset), (I32, U8, 8)] {
            let first = Type::scalar(abi, leading);
            let tail = Type::scalar(abi, trailing);
            let record = Type::record(abi, Struct, &[&tail.array(3)?], None)?;
            let mut args = vec![&first; 8];
            args.extend([&record, &tail]);
            let sig = Signature::classify(abi, &args, Some(&tail))?;
            assert_eq!(sig.arguments[8..], [Stack(0), Stack(offset)]);
        }
        let Some(root) = std::env::var_os("ELIDE_TOOLCHAIN_HOME") else {
            continue;
        };
        let mut child = Command::new(PathBuf::from(root).join("bin/clang"))
            .args(["--no-default-config", "-target", triple, "-x", "c"])
            .args(["-O2", "-S", "-o", "-", "-"])
            .stdin(Stdio::piped())
            .stdout(Stdio::piped())
            .spawn()?;
        child
            .stdin
            .take()
            .ok_or("missing clang stdin")?
            .write_all(source)?;
        let output = child.wait_with_output()?;
        assert!(output.status.success(), "{triple}");
        let code = String::from_utf8(output.stdout)?;
        for (name, offset) in [("tail_float", float_offset), ("tail_byte", 8)] {
            let (_, body) = code
                .split_once(&format!("{name}:"))
                .ok_or("missing callee")?;
            let (body, _) = body
                .split_once(".cfi_endproc")
                .ok_or("missing end of callee")?;
            assert!(
                body.contains(&format!("[sp, #{offset}]")),
                "{triple} {name} {body}"
            );
        }
    }
    Ok(())
}

#[test]
fn helper_descriptors() -> Test {
    use myna_dyncall::aggregate::encode;
    let s = Type::scalar(SysV, I8);
    let i = Type::scalar(SysV, I64);
    let d = Type::scalar(SysV, F64);
    let pair = Type::record(SysV, Struct, &[&i, &i], None)?;
    assert_eq!(
        encode(SysV, &[&pair, &s], Some(&pair))?,
        [
            b'M', b'D', b'A', 1, 0, 0, 3, 16, 0, 3, 0, 0, 0, 0, 0, 16, 1, 0, 8, 16, 2, 0, 16, 34,
        ]
    );
    let mixed = Type::record(SysV, Struct, &[&i, &d], None)?;
    let reverse = Type::record(SysV, Struct, &[&d, &i], None)?;
    let doubles = Type::record(SysV, Struct, &[&d, &d], None)?;
    assert_eq!(encode(SysV, &[], None)?[6], 0);
    assert_eq!(encode(SysV, &[], Some(&i))?[6], 1);
    assert_eq!(encode(SysV, &[], Some(&d))?[6], 2);
    assert_eq!(encode(SysV, &[&reverse], Some(&mixed))?[6], 4);
    assert_eq!(encode(SysV, &[&mixed], Some(&reverse))?[6], 5);
    assert_eq!(encode(SysV, &[&doubles], Some(&doubles))?[6], 6);
    let ld = Type::long_double(SysV);
    assert_eq!(encode(SysV, &[&ld], Some(&ld))?[6], 10);
    let too_large = Type::record(SysV, Struct, &[&i.array(9)?], None)?;
    assert_eq!(
        encode(SysV, &[], Some(&too_large)),
        Err(Error::ObjectTooLarge)
    );
    assert_eq!(
        encode(SysV, &[&too_large], None),
        Err(Error::ObjectTooLarge)
    );
    let b = Type::scalar(AppleArm64, U8);
    assert_eq!(
        encode(AppleArm64, &[&b; 256], None),
        Err(Error::FrameTooLarge)
    );
    let f = Type::scalar(Aapcs64, F32);
    let d = Type::scalar(Aapcs64, F64);
    let q = Type::long_double(Aapcs64);
    for (class, t) in [(7, f), (8, d), (11, q.clone())] {
        let hfa = Type::record(Aapcs64, Struct, &[&t.array(3)?], None)?;
        assert_eq!(encode(Aapcs64, &[&hfa], Some(&hfa))?[6], class);
    }
    assert_eq!(encode(Aapcs64, &[&q], Some(&q))?[6], 10);
    let d = Type::scalar(WindowsX64, F64);
    let indirect = Type::record(WindowsX64, Struct, &[&d, &d], None)?;
    let win = encode(WindowsX64, &[&indirect, &d], Some(&indirect))?;
    assert_eq!(&win[6..], [9, 16, 4, 2, 0, 0, 0, 0, 8, 16, 1, 0, 16, 16]);
    let upper = encode(Aapcs64, &[&q; 16], None)?;
    assert_eq!(upper[5], 32);
    assert_eq!(&upper[upper.len() - 4..], [31, 0, 56, 17]);
    Ok(())
}

#[test]
fn variadic_records_use_the_target_calling_convention() -> Test {
    use myna_dyncall::aggregate::{encode, encode_with_fixed};
    let d = Type::scalar(AppleArm64, F64);
    let f = Type::scalar(AppleArm64, F32);
    let b = Type::scalar(AppleArm64, I8);
    let hfa = Type::record(AppleArm64, Struct, &[&f.array(3)?], None)?;
    let large = Type::record(AppleArm64, Struct, &[&d.array(5)?], None)?;
    let args = [&d, &hfa, &large, &d];
    let apple = Signature::classify_with_fixed(AppleArm64, &args, None, Some(1))?;
    assert_eq!(
        *apple.arguments,
        [
            regs(&[(Fp(0), 0, 8)]),
            Stack(0),
            Indirect {
                pointer: Location::Stack(16),
                alignment: 8
            },
            Stack(24),
        ]
    );
    assert_eq!(apple.stack_words, 8);
    assert_ne!(
        encode(AppleArm64, &args, None)?,
        encode_with_fixed(AppleArm64, &args, None, Some(1))?
    );
    for bad in [0, 5] {
        assert_eq!(
            Signature::classify_with_fixed(AppleArm64, &args, None, Some(bad)),
            Err(Error::InvalidFixedCount)
        );
    }
    for small in [&b, &f] {
        assert_eq!(
            encode_with_fixed(AppleArm64, &[&d, small], None, Some(1)),
            Err(Error::UnpromotedTail)
        );
    }
    let win_d = Type::scalar(WindowsX64, F64);
    let win = Signature::classify_with_fixed(WindowsX64, &[&win_d], None, Some(1))?;
    assert_eq!(win.arguments[0], regs(&[(Location::GpAndFp(0), 0, 8)]));
    assert_eq!(
        encode_with_fixed(WindowsX64, &[&win_d], None, Some(1))?[8],
        1
    );
    Ok(())
}
