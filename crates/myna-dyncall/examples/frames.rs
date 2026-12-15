// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
//! Drive the differential tests with the same plan bytes and raw frames a host would use.
//! Each input line contains a result type, signature and unsigned raw argument words.

use myna_dyncall::{Abi, Frame, Plan, Scalar};
use std::error::Error;
use std::io::{self, BufRead, Write};

fn scalar(t: u8) -> Result<Scalar, &'static str> {
    match t {
        b'b' => Ok(Scalar::I8),
        b'B' => Ok(Scalar::U8),
        b'h' => Ok(Scalar::I16),
        b'H' => Ok(Scalar::U16),
        b'i' => Ok(Scalar::I32),
        b'I' => Ok(Scalar::U32),
        b'l' => Ok(Scalar::I64),
        b'L' => Ok(Scalar::U64),
        b'p' => Ok(Scalar::Pointer),
        b'f' => Ok(Scalar::F32),
        b'd' => Ok(Scalar::F64),
        _ => Err("unknown scalar type"),
    }
}

fn main() -> Result<(), Box<dyn Error>> {
    let abi = match std::env::args().nth(1).as_deref() {
        Some("sysv") => Abi::SysV,
        Some("aapcs") => Abi::Aapcs64,
        Some("apple") => Abi::AppleArm64,
        Some("win") => Abi::WindowsX64,
        _ => return Err("unknown ABI".into()),
    };
    let mut frame = Frame::default();
    let mut out = io::BufWriter::new(io::stdout().lock());
    for line in io::stdin().lock().lines() {
        let line = line?;
        let mut fields = line.split_whitespace();
        let result = match fields.next().map(str::as_bytes) {
            Some(b"v") => None,
            Some([t]) => Some(scalar(*t)?),
            _ => return Err("missing result type".into()),
        };
        let signature = fields.next().ok_or("missing signature")?;
        let signature = if signature == "void" { "" } else { signature };
        let (named, tail) = signature.split_once(':').unwrap_or((signature, ""));
        let types = named
            .bytes()
            .chain(tail.bytes())
            .map(scalar)
            .collect::<Result<Vec<_>, _>>()?;
        let plan = Plan::classify(abi, &types, result, signature.find(':'))?;
        let values = fields.map(str::parse).collect::<Result<Vec<u64>, _>>()?;
        plan.marshal(&values, &mut frame)?;
        for byte in plan.encode() {
            write!(out, "{byte:02x}")?;
        }
        // The positional Windows prototype has a single argument per slot. Its
        // adapter supplies the second copy when the plan selects both registers.
        if abi == Abi::WindowsX64 {
            for i in 0..4 {
                let fp = plan.windows_fp_mask() & (1 << i) != 0;
                if plan.windows_duplicate_mask() & (1 << i) != 0 && frame.fp[i] != frame.gp[i] {
                    return Err("missing duplicate".into());
                }
                let bits = if fp { frame.fp[i] } else { frame.gp[i] };
                write!(out, " {}", bits.cast_signed())?;
            }
        } else {
            for word in frame.gp[..usize::from(abi.gp_slots())]
                .iter()
                .chain(&frame.fp)
            {
                write!(out, " {}", word.cast_signed())?;
            }
        }
        for word in frame
            .stack
            .as_chunks::<8>()
            .0
            .iter()
            .take(usize::from(plan.stack_words()))
        {
            write!(out, " {}", i64::from_le_bytes(*word))?;
        }
        writeln!(out)?;
    }
    out.flush()?;
    Ok(())
}
