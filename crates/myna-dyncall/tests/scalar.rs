// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
use myna_dyncall::{Abi, Error, Extension, Frame, Location, Plan, Scalar};

#[test]
fn register_banks_spill_independently() -> Result<(), Error> {
    for abi in [Abi::SysV, Abi::AppleArm64, Abi::Aapcs64] {
        let n = usize::from(abi.gp_slots());
        let mut types = vec![Scalar::Pointer; n + 1];
        types.extend([Scalar::F64; 9]);
        let plan = Plan::classify(abi, &types, Some(Scalar::I16), None)?;
        assert_eq!(plan.abi(), abi);
        assert_eq!(plan.stack_words(), 8);
        assert_eq!(plan.arguments()[n].location, Location::Stack(0));
        assert_eq!(plan.arguments()[n + 1].location, Location::Fp(0));
        assert_eq!(plan.arguments()[n + 9].location, Location::Stack(8));
        assert_eq!(plan.result().map(|m| m.location), Some(Location::Gp(0)));
        assert_eq!(plan.decode_result(0x1ffff), Some(u64::MAX));
        let plan = Plan::classify(abi, &[Scalar::U64; 17], None, None)?;
        assert_eq!(plan.stack_words(), 32);
        assert!(plan.decode_result(42).is_none());
        assert_eq!(plan.encode()[10], 0);
    }
    Ok(())
}

#[test]
fn packed_arguments_align_to_width_and_tail_restarts_on_word() -> Result<(), Error> {
    let mut types = vec![Scalar::I64; 8];
    types.extend([
        Scalar::U8,
        Scalar::I16,
        Scalar::U8,
        Scalar::F64,
        Scalar::I32,
    ]);
    let plan = Plan::classify(Abi::AppleArm64, &types, Some(Scalar::F64), Some(11))?;
    let pos: Vec<_> = plan.arguments()[8..].iter().map(|m| m.location).collect();
    assert_eq!(pos, [0, 2, 4, 8, 16].map(Location::Stack));
    let mut words = vec![0; 8];
    words.extend([0x1234, u64::MAX, 0xaa, 1.25f64.to_bits(), u64::MAX]);
    let mut frame = Frame::default();
    frame.stack.fill(0xff);
    plan.marshal(&words, &mut frame)?;
    assert_eq!(&frame.stack[..8], &[0x34, 0, 255, 255, 0xaa, 0, 0, 0]);
    assert_eq!(&frame.stack[8..16], &1.25f64.to_le_bytes());
    assert_eq!(&frame.stack[16..24], &[255, 255, 255, 255, 0, 0, 0, 0]);
    assert!(frame.stack[24..64].iter().all(|&b| b == 0));
    assert_eq!(plan.result().map(|m| m.location), Some(Location::Fp(0)));
    Ok(())
}

#[test]
fn named_double_with_an_empty_variadic_tail() -> Result<(), Box<dyn std::error::Error>> {
    use std::fmt::Write;

    // Shared with the Java decoder. Columns are ABI, double f(double), double f(double, ...).
    let mut encoded = String::new();
    let args = [Scalar::F64];
    let bits = 1.25f64.to_bits();
    for abi in [Abi::SysV, Abi::Aapcs64, Abi::AppleArm64, Abi::WindowsX64] {
        write!(encoded, "{}", abi as u8)?;
        let mut frame = Frame::default();
        for fixed in [None, Some(args.len())] {
            let plan = Plan::classify(abi, &args, Some(Scalar::F64), fixed)?;
            let duplicate = abi == Abi::WindowsX64 && fixed.is_some();
            let bank = if duplicate {
                Location::GpAndFp(0)
            } else {
                Location::Fp(0)
            };
            assert_eq!(plan.arguments()[0].location, bank);
            assert_eq!(plan.windows_fp_mask(), u8::from(abi == Abi::WindowsX64));
            assert_eq!(plan.windows_duplicate_mask(), u8::from(duplicate));
            plan.marshal(&[bits], &mut frame)?;
            assert_eq!(frame.fp[0], bits);
            assert_eq!(frame.gp[0], if duplicate { bits } else { 0 });

            encoded.push('\t');
            for byte in plan.encode() {
                write!(encoded, "{byte:02x}")?;
            }
        }
        encoded.push('\n');
    }
    assert_eq!(
        encoded,
        include_str!("named-double.tsv").replace("\r\n", "\n")
    );
    Ok(())
}

#[test]
fn windows_positional_and_variadic_copies() -> Result<(), Error> {
    let args = [
        Scalar::F32,
        Scalar::I32,
        Scalar::F64,
        Scalar::F64,
        Scalar::F64,
    ];
    let normal = Plan::classify(Abi::WindowsX64, &args, None, None)?;
    assert_eq!(normal.windows_fp_mask(), 13);
    assert_eq!(normal.windows_duplicate_mask(), 0);
    assert_eq!(normal.arguments()[0].location, Location::Fp(0));
    let plan = Plan::classify(Abi::WindowsX64, &args, Some(Scalar::U32), Some(3))?;
    assert_eq!(plan.windows_duplicate_mask(), 13);
    assert_eq!(plan.arguments()[3].location, Location::GpAndFp(3));
    let mut frame = Frame::default();
    plan.marshal(&[0x7fc0_0123, 0xffff_ffff, 3, 4, 5], &mut frame)?;
    assert_eq!(frame.gp, [0x7fc0_0123, u64::MAX, 3, 4, 0, 0, 0, 0]);
    assert_eq!(frame.fp, [0x7fc0_0123, 0, 3, 4, 0, 0, 0, 0]);
    assert_eq!(&frame.stack[..8], &5_u64.to_le_bytes());
    assert_eq!(
        plan.encode(),
        [
            77, 68, 67, 1, 3, 8, 13, 13, 3, 5, 6, 0, 10, 2, 0, 0, 5, 0, 1, 0, 11, 2, 2, 0, 11, 2,
            3, 0, 11, 3, 0, 0,
        ]
    );
    Ok(())
}

#[test]
fn scalar_widths_and_result_bits() -> Result<(), Error> {
    let types = [
        Scalar::I8,
        Scalar::U8,
        Scalar::I16,
        Scalar::U16,
        Scalar::I32,
        Scalar::U32,
        Scalar::I64,
        Scalar::U64,
        Scalar::F32,
        Scalar::F64,
    ];
    let plan = Plan::classify(Abi::Aapcs64, &types, Some(Scalar::F32), None)?;
    assert_eq!(plan.arguments()[0].extension, Extension::Sign);
    assert_eq!(plan.arguments()[1].extension, Extension::Zero);
    let mut frame = Frame::default();
    plan.marshal(&[u64::MAX; 10], &mut frame)?;
    assert_eq!(
        frame.gp,
        [
            u64::MAX,
            255,
            u64::MAX,
            65535,
            u64::MAX,
            0xffff_ffff,
            u64::MAX,
            u64::MAX
        ]
    );
    assert_eq!(frame.fp[..2], [0xffff_ffff, u64::MAX]);
    assert_eq!(plan.decode_result(0xffff_ffff_7fc0_0123), Some(0x7fc0_0123));
    assert_eq!(
        &plan.encode()[..12],
        &[77, 68, 67, 1, 1, 0, 0, 0, 255, 10, 10, 0]
    );
    assert_eq!(&plan.encode()[44..48], &[10, 1, 0, 0]);
    Ok(())
}

#[test]
fn reject_unrepresentable_calls_without_mutating_a_frame() -> Result<(), Error> {
    let abi = Abi::WindowsX64;
    let invalid = [
        (
            Plan::classify(abi, &[Scalar::U8; 256], None, None),
            Error::TooManyArguments,
        ),
        (
            Plan::classify(abi, &[Scalar::U8; 255], None, Some(255)),
            Error::InvalidFixedCount,
        ),
        (
            Plan::classify(abi, &[], None, Some(0)),
            Error::InvalidFixedCount,
        ),
        (
            Plan::classify(abi, &[], None, Some(1)),
            Error::InvalidFixedCount,
        ),
        (
            Plan::classify(abi, &[Scalar::U32, Scalar::F32], None, Some(1)),
            Error::UnpromotedTail,
        ),
        (
            Plan::classify(abi, &[Scalar::U32, Scalar::I16], None, Some(1)),
            Error::UnpromotedTail,
        ),
        (
            Plan::classify(abi, &[Scalar::U64; 37], None, None),
            Error::StackOverflow,
        ),
    ];
    for (outcome, error) in invalid {
        assert_eq!(outcome.err(), Some(error));
        assert!(!error.to_string().is_empty());
    }
    let max = Plan::classify(abi, &[Scalar::U64; 36], None, None)?;
    assert_eq!(max.stack_words(), 32);
    let mut frame = Frame::default();
    frame.gp[0] = 7;
    assert_eq!(max.marshal(&[], &mut frame), Err(Error::WrongArity));
    assert_eq!(frame.gp[0], 7);
    assert!(!Error::WrongArity.to_string().is_empty());
    Ok(())
}
