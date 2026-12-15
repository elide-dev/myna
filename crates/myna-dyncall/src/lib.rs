// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT

//! Classify once and marshal scalar bits into precompiled Native Image call shapes.
//! Caller-owned frames keep plans shareable. The host supplies the call site and
//! selects the transition policy independently from this ABI description.
#![forbid(unsafe_code)]

pub mod aggregate;
pub mod layout;

use std::fmt;

/// The supported little-endian 64-bit C calling conventions.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
#[repr(u8)]
pub enum Abi {
    SysV = 0,
    Aapcs64 = 1,
    AppleArm64 = 2,
    WindowsX64 = 3,
}

impl Abi {
    /// Windows counts positional slots. Other ABIs have eight additional FP slots.
    pub const fn gp_slots(self) -> u8 {
        match self {
            Self::SysV => 6,
            Self::Aapcs64 | Self::AppleArm64 => 8,
            Self::WindowsX64 => 4,
        }
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
#[repr(u8)]
pub enum Scalar {
    I8 = 1,
    U8 = 2,
    I16 = 3,
    U16 = 4,
    I32 = 5,
    U32 = 6,
    I64 = 7,
    U64 = 8,
    Pointer = 9,
    F32 = 10,
    F64 = 11,
}

impl Scalar {
    pub const fn width(self) -> u8 {
        match self {
            Self::I8 | Self::U8 => 1,
            Self::I16 | Self::U16 => 2,
            Self::I32 | Self::U32 | Self::F32 => 4,
            _ => 8,
        }
    }

    const fn floating(self) -> bool {
        matches!(self, Self::F32 | Self::F64)
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Location {
    Gp(u8),
    Fp(u8),
    /// Both positional registers contain the same bits for a Windows variadic call.
    GpAndFp(u8),
    /// Byte offset from the first stack argument, excluding Windows shadow space.
    Stack(u8),
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Extension {
    None,
    Sign,
    Zero,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct Move {
    pub scalar: Scalar,
    pub location: Location,
    /// Number of bytes in the source value, including for narrow register arguments.
    pub width: u8,
    pub extension: Extension,
}

impl Move {
    fn new(t: Scalar, location: Location) -> Self {
        let extension = match (location, t) {
            (Location::Stack(_), _) => Extension::None,
            (_, Scalar::I8 | Scalar::I16 | Scalar::I32) => Extension::Sign,
            (_, Scalar::U8 | Scalar::U16 | Scalar::U32) => Extension::Zero,
            _ => Extension::None,
        };
        Self {
            scalar: t,
            location,
            width: t.width(),
            extension,
        }
    }

    fn bits(self, raw: u64) -> u64 {
        let shift = 64 - self.width * 8;
        let shifted = raw << shift;
        match self.extension {
            Extension::Sign => (shifted.cast_signed() >> shift).cast_unsigned(),
            _ => shifted >> shift,
        }
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Error {
    TooManyArguments,
    InvalidFixedCount,
    UnpromotedTail,
    StackOverflow,
    WrongArity,
}

impl fmt::Display for Error {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(match self {
            Self::TooManyArguments => "a version 1 plan can contain at most 255 arguments",
            Self::InvalidFixedCount => {
                "expected 1 to 254 named arguments and no more than the arity"
            }
            Self::UnpromotedTail => "variadic arguments require C default promotions",
            Self::StackOverflow => "call exceeds 32 stack words",
            Self::WrongArity => "argument count differs from plan",
        })
    }
}

impl std::error::Error for Error {}

/// An immutable sequence of argument moves and an optional result move.
#[derive(Debug)]
pub struct Plan {
    abi: Abi,
    fixed: u8,
    arity: u8,
    args: Box<[Move]>,
    result: Option<Move>,
    stack_words: u8,
    fp_mask: u8,
    duplicate: u8,
}

impl Plan {
    /// A fixed count identifies a variadic prototype even with an empty tail.
    /// The caller supplies C-promoted tail types.
    pub fn classify(
        abi: Abi,
        args: &[Scalar],
        result: Option<Scalar>,
        fixed: Option<usize>,
    ) -> Result<Self, Error> {
        let arity = u8::try_from(args.len()).map_err(|_| Error::TooManyArguments)?;
        if fixed.is_some_and(|n| n == 0 || n > args.len() || n == usize::from(u8::MAX)) {
            return Err(Error::InvalidFixedCount);
        }
        let (mut gp, mut fp, mut stack) = (0, 0, 0u16);
        let mut fp_mask = 0;
        let mut moves = Vec::with_capacity(args.len());
        for (i, &t) in args.iter().enumerate() {
            let tail = fixed.is_some_and(|n| i >= n);
            if tail && (t.width() < 4 || t == Scalar::F32) {
                return Err(Error::UnpromotedTail);
            }
            if abi == Abi::WindowsX64 && gp < abi.gp_slots() {
                let slot = gp;
                gp += 1;
                let location = if t.floating() {
                    fp_mask |= 1 << slot;
                    if fixed.is_some() {
                        Location::GpAndFp(slot)
                    } else {
                        Location::Fp(slot)
                    }
                } else {
                    Location::Gp(slot)
                };
                moves.push(Move::new(t, location));
                continue;
            }
            if abi != Abi::WindowsX64 && !(abi == Abi::AppleArm64 && tail) {
                if t.floating() && fp < 8 {
                    moves.push(Move::new(t, Location::Fp(fp)));
                    fp += 1;
                    continue;
                }
                if !t.floating() && gp < abi.gp_slots() {
                    moves.push(Move::new(t, Location::Gp(gp)));
                    gp += 1;
                    continue;
                }
            }
            // Darwin packs fixed parameters by natural width. The first variadic
            // argument starts a fresh eight-byte slot even after a partial word.
            let size = if abi == Abi::AppleArm64 && !tail {
                u16::from(t.width())
            } else {
                8
            };
            stack = stack.next_multiple_of(size);
            let offset = u8::try_from(stack).map_err(|_| Error::StackOverflow)?;
            moves.push(Move::new(t, Location::Stack(offset)));
            stack += size;
        }
        Ok(Self {
            abi,
            arity,
            fixed: fixed.and_then(|n| u8::try_from(n).ok()).unwrap_or(u8::MAX),
            args: moves.into_boxed_slice(),
            result: result.map(|t| {
                Move::new(
                    t,
                    if t.floating() {
                        Location::Fp(0)
                    } else {
                        Location::Gp(0)
                    },
                )
            }),
            stack_words: match stack {
                0 => 0,
                1..=64 => 8,
                _ => 32,
            },
            fp_mask,
            duplicate: if fixed.is_some() { fp_mask } else { 0 },
        })
    }

    pub const fn abi(&self) -> Abi {
        self.abi
    }
    pub fn arguments(&self) -> &[Move] {
        &self.args
    }
    pub const fn result(&self) -> Option<Move> {
        self.result
    }
    /// Capacity K of the smallest matching prototype, in eight-byte words.
    pub const fn stack_words(&self) -> u8 {
        self.stack_words
    }
    pub const fn windows_fp_mask(&self) -> u8 {
        self.fp_mask
    }
    /// Nonzero requires a call site capable of duplicating FP bits into GP registers.
    pub const fn windows_duplicate_mask(&self) -> u8 {
        self.duplicate
    }

    /// The stable MDC v1 byte layout consumed by generated call sites.
    /// Only type codes and relative locations enter a plan. It contains no addresses.
    pub fn encode(&self) -> Vec<u8> {
        let mut out = Vec::with_capacity(12 + self.args.len() * 4);
        out.extend_from_slice(b"MDC\x01");
        out.extend_from_slice(&[
            self.abi as u8,
            self.stack_words,
            self.fp_mask,
            self.duplicate,
            self.fixed,
            self.arity,
            self.result.map_or(0, |r| r.scalar as u8),
            0,
        ]);
        for arg in &self.args {
            // classify bounds every stack offset to 0..=255 and every register to 0..=7.
            let (bank, offset) = match arg.location {
                Location::Gp(i) => (0, i),
                Location::Fp(i) => (1, i),
                Location::GpAndFp(i) => (2, i),
                Location::Stack(i) => (3, i),
            };
            out.extend_from_slice(&[arg.scalar as u8, bank, offset, 0]);
        }
        out
    }

    /// Interpret the low bits of the return register selected by [Self::result].
    /// Returns None for void. Floating-point values remain raw IEEE bits.
    pub fn decode_result(&self, raw: u64) -> Option<u64> {
        self.result.map(|action| action.bits(raw))
    }

    /// Write a caller-owned frame. No allocation or classification occurs here.
    /// On arity mismatch the prior contents of the frame are unchanged.
    pub fn marshal(&self, bits: &[u64], frame: &mut Frame) -> Result<(), Error> {
        if bits.len() != self.args.len() {
            return Err(Error::WrongArity);
        }
        frame.gp.fill(0);
        frame.fp.fill(0);
        frame.stack[..usize::from(self.stack_words) * 8].fill(0);
        for (&action, &raw) in self.args.iter().zip(bits) {
            let value = action.bits(raw);
            match action.location {
                Location::Gp(i) => frame.gp[usize::from(i)] = value,
                Location::Fp(i) => frame.fp[usize::from(i)] = value,
                Location::GpAndFp(i) => {
                    frame.fp[usize::from(i)] = value;
                    frame.gp[usize::from(i)] = value;
                }
                Location::Stack(offset) => {
                    let start = usize::from(offset);
                    let size = usize::from(action.width);
                    frame.stack[start..start + size].copy_from_slice(&value.to_le_bytes()[..size]);
                }
            }
        }
        Ok(())
    }
}

/// Physical register contents plus the outgoing argument area.
/// Only the stack prefix selected by [Plan::stack_words] is live.
pub struct Frame {
    pub gp: [u64; 8],
    pub fp: [u64; 8],
    pub stack: [u8; 256],
}

impl Default for Frame {
    fn default() -> Self {
        Self {
            gp: [0; 8],
            fp: [0; 8],
            stack: [0; 256],
        }
    }
}
