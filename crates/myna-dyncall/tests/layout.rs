// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT

use myna_dyncall::layout::{
    Field,
    Field::Object,
    Layout, LayoutError,
    Record::{Struct, Union},
};
use myna_dyncall::{
    Abi, Scalar,
    Scalar::{U8, U16, U32, U64},
};
use std::error::Error;
use std::io::Write;
use std::path::PathBuf;
use std::process::{Command, Stdio};

fn bits(base: Scalar, width: u8) -> Field<'static> {
    Field::Bitfield {
        base,
        width,
        named: true,
    }
}

fn padding(base: Scalar, width: u8) -> Field<'static> {
    Field::Bitfield {
        base,
        width,
        named: false,
    }
}

#[test]
fn rejects_invalid_layouts() -> Result<(), LayoutError> {
    let abi = Abi::SysV;
    let byte = Layout::scalar(abi, U8);
    let foreign = Layout::scalar(Abi::Aapcs64, U32);
    let huge = byte.array(u64::MAX / 8)?;
    let word = Layout::scalar(abi, U64);
    let record = |fields: &[Field<'_>]| Layout::record(abi, Struct, fields, None);
    let cases = [
        (byte.array(0), LayoutError::EmptyArray),
        (record(&[]), LayoutError::EmptyRecord),
        (record(&[padding(U32, 0)]), LayoutError::EmptyRecord),
        (record(&[Object(&foreign)]), LayoutError::MixedAbi),
        (
            record(&[bits(Scalar::Pointer, 1)]),
            LayoutError::InvalidBitfieldBase(Scalar::Pointer),
        ),
        (
            record(&[bits(Scalar::F32, 1)]),
            LayoutError::InvalidBitfieldBase(Scalar::F32),
        ),
        (record(&[bits(U8, 0)]), LayoutError::NamedZeroWidth),
        (
            record(&[bits(U16, 17)]),
            LayoutError::ExcessWidth {
                base: U16,
                width: 17,
            },
        ),
        (huge.array(2), LayoutError::Overflow),
        (
            record(&[Object(&huge), Object(&byte)]),
            LayoutError::Overflow,
        ),
        (
            record(&[Object(&huge), Object(&word)]),
            LayoutError::Overflow,
        ),
        (record(&[Object(&huge), bits(U8, 7)]), LayoutError::Overflow),
    ];
    for (actual, expected) in cases {
        assert_eq!(actual, Err(expected));
        assert!(!expected.to_string().is_empty());
    }
    for pack in [0, 3, 32] {
        let error = LayoutError::InvalidPack(pack);
        assert_eq!(
            Layout::record(abi, Struct, &[Object(&byte)], Some(pack)),
            Err(error)
        );
        assert!(!error.to_string().is_empty());
    }
    Ok(())
}

#[test]
fn bitfield_rules_and_array_stride() -> Result<(), LayoutError> {
    for abi in [Abi::SysV, Abi::AppleArm64, Abi::Aapcs64, Abi::WindowsX64] {
        let byte = Layout::scalar(abi, U8);
        let word = Layout::scalar(abi, U32);
        let inner = Layout::record(abi, Struct, &[Object(&word), Object(&byte)], None)?;
        let array = inner.array(3)?;
        let outer = Layout::record(abi, Struct, &[Object(&byte), Object(&array)], Some(1))?;
        assert_eq!(
            (outer.size(), outer.alignment(), outer.bit_offsets()),
            (25, 1, &[0, 8][..])
        );
        let fields = [
            Object(&byte),
            bits(U32, 3),
            bits(U32, 27),
            bits(U32, 29),
            bits(U16, 7),
            Object(&byte),
        ];
        let natural = Layout::record(abi, Struct, &fields, None)?;
        let packed = Layout::record(abi, Struct, &fields, Some(1))?;
        if abi == Abi::WindowsX64 {
            assert_eq!(natural.bit_offsets(), [0, 32, 35, 64, 96, 112]);
            assert_eq!(packed.bit_offsets(), [0, 8, 11, 40, 72, 88]);
        } else {
            assert_eq!(natural.bit_offsets(), [0, 8, 32, 64, 96, 104]);
            assert_eq!(packed.bit_offsets(), [0, 8, 11, 38, 67, 80]);
        }
        let barrier = Layout::record(
            abi,
            Struct,
            &[Object(&byte), padding(U32, 0), Object(&byte)],
            Some(1),
        )?;
        let expected = match abi {
            Abi::SysV | Abi::AppleArm64 => (5, 1),
            Abi::Aapcs64 => (8, 4),
            Abi::WindowsX64 => (2, 1),
        };
        assert_eq!((barrier.size(), barrier.alignment()), expected);
        let union = Layout::record(abi, Union, &[Object(&byte), bits(U32, 1)], None)?;
        assert_eq!(union.size(), 4);
        assert_eq!(union.bit_offsets(), [0, 0]);
        let ld = Layout::long_double(abi);
        assert_eq!(
            ld.size(),
            if matches!(abi, Abi::SysV | Abi::Aapcs64) {
                16
            } else {
                8
            }
        );
    }
    Ok(())
}

/// Clang's AST includes exact bit offsets, even for unnamed fields that cannot
/// be inspected with offsetof. No target headers, libraries or emulation needed.
#[test]
fn clang_record_layouts() -> Result<(), Box<dyn Error>> {
    let Some(root) = std::env::var_os("ELIDE_TOOLCHAIN_HOME") else {
        // Cargo users can run the pure-Rust tests without Myna's compiler suite.
        return Ok(());
    };
    let compiler = PathBuf::from(root).join("bin/clang");
    for (abi, triple) in [
        (Abi::SysV, "x86_64-unknown-linux-gnu"),
        (Abi::SysV, "x86_64-unknown-linux-musl"),
        (Abi::Aapcs64, "aarch64-unknown-linux-gnu"),
        (Abi::AppleArm64, "arm64-apple-darwin"),
        (Abi::WindowsX64, "x86_64-pc-windows-msvc"),
    ] {
        let mut source = String::from("struct Inner { unsigned int id; char flag; };\n");
        let mut records = Vec::new();
        let byte = Layout::scalar(abi, U8);
        let word = Layout::scalar(abi, U32);
        let pointer = Layout::scalar(abi, Scalar::Pointer);
        let ld = Layout::long_double(abi);
        let inner = Layout::record(abi, Struct, &[Object(&word), Object(&byte)], None)?;
        let elements = inner.array(3)?;
        for pack in [None, Some(1), Some(2), Some(4), Some(8), Some(16)] {
            if let Some(p) = pack {
                source.push_str(&format!("#pragma pack(push, {p})\n"));
            }
            let mut add = |kind,
                           declaration: &str,
                           fields: &[Field<'_>]|
             -> Result<(String, Layout), LayoutError> {
                let layout = Layout::record(abi, kind, fields, pack)?;
                let tag = if kind == Struct { "struct" } else { "union" };
                let name = format!("{tag} Probe{}", records.len());
                source.push_str(&format!("{name} {{ {declaration} }};\n"));
                records.push((name.clone(), layout.clone()));
                Ok((name, layout))
            };
            add(
                Struct,
                "char a; unsigned b:3; unsigned c:27; unsigned d:29; unsigned short e:7; char f;",
                &[
                    Object(&byte),
                    bits(U32, 3),
                    bits(U32, 27),
                    bits(U32, 29),
                    bits(U16, 7),
                    Object(&byte),
                ],
            )?;
            add(
                Struct,
                "char a; unsigned :0; char b;",
                &[Object(&byte), padding(U32, 0), Object(&byte)],
            )?;
            add(
                Struct,
                "unsigned char x:1; unsigned :0; unsigned long long :0; char c;",
                &[bits(U8, 1), padding(U32, 0), padding(U64, 0), Object(&byte)],
            )?;
            add(
                Struct,
                "unsigned short a:3; unsigned b:1; unsigned long long c:1; char d;",
                &[bits(U16, 3), bits(U32, 1), bits(U64, 1), Object(&byte)],
            )?;
            add(
                Struct,
                "char a; unsigned long long :63; char c;",
                &[Object(&byte), padding(U64, 63), Object(&byte)],
            )?;
            add(
                Union,
                "unsigned a:3; char b;",
                &[bits(U32, 3), Object(&byte)],
            )?;
            add(
                Union,
                "unsigned a:10; unsigned long long :0; char c;",
                &[bits(U32, 10), padding(U64, 0), Object(&byte)],
            )?;
            add(
                Struct,
                "char a; long double b; char c;",
                &[Object(&byte), Object(&ld), Object(&byte)],
            )?;
            let (name, variant) = add(
                Union,
                "struct Inner rows[3]; long double value; void *ptr;",
                &[Object(&elements), Object(&ld), Object(&pointer)],
            )?;
            add(
                Struct,
                &format!("char a; {name} payload; char b;"),
                &[Object(&byte), Object(&variant), Object(&byte)],
            )?;
            if pack.is_some() {
                source.push_str("#pragma pack(pop)\n");
            }
        }
        let mut child = Command::new(&compiler)
            .args([
                "--no-default-config",
                "-target",
                triple,
                "-x",
                "c",
                "-std=c11",
                "-Werror",
                "-fsyntax-only",
                "-Xclang",
                "-fdump-record-layouts-simple",
                "-Xclang",
                "-fdump-record-layouts-complete",
                "-",
            ])
            .stdin(Stdio::piped())
            .stdout(Stdio::piped())
            .spawn()?;
        child
            .stdin
            .take()
            .ok_or("no compiler stdin")?
            .write_all(source.as_bytes())?;
        let output = child.wait_with_output()?;
        assert!(output.status.success(), "{triple}");
        let dump = String::from_utf8(output.stdout)?;
        for (name, layout) in records {
            let (_, tail) = dump
                .split_once(&format!("Type: {name}\n"))
                .ok_or_else(|| format!("missing {name} on {triple}"))?;
            let fields = tail.split_once('>').ok_or("incomplete layout")?.0;
            let lines: Vec<_> = fields.lines().map(str::trim).collect();
            for expected in [
                format!("Size:{}", layout.size() * 8),
                format!("Alignment:{}", layout.alignment() * 8),
                format!("FieldOffsets: {:?}", layout.bit_offsets()),
            ] {
                assert!(
                    lines.contains(&expected.as_str()),
                    "{triple} {name}: expected {expected}, got {fields}"
                );
            }
        }
    }
    Ok(())
}
