// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT

//! C object layout for the supported little-endian ABIs.
//!
//! Build inner records first. The outer record's pack limit affects placement of
//! each member, leaving the stride and internal padding of nested objects intact.
//! Bitfields describe layout only and have no addressable scalar representation.

use crate::{Abi, Scalar};
use std::fmt;

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Record {
    Struct,
    Union,
}

#[derive(Clone, Copy, Debug)]
pub enum Field<'a> {
    Object(&'a Layout),
    /// Width zero is an unnamed alignment barrier.
    Bitfield {
        base: Scalar,
        width: u8,
        named: bool,
    },
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum LayoutError {
    EmptyArray,
    EmptyRecord,
    InvalidPack(u8),
    MixedAbi,
    InvalidBitfieldBase(Scalar),
    NamedZeroWidth,
    ExcessWidth {
        base: Scalar,
        width: u8,
    },
    /// The size or an offset cannot be represented as a u64 bit count.
    Overflow,
}

impl fmt::Display for LayoutError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            Self::EmptyArray => f.write_str("expected a positive C array length"),
            Self::EmptyRecord => f.write_str("record has no storage"),
            Self::InvalidPack(p) => write!(f, "invalid pragma pack value {p}"),
            Self::MixedAbi => f.write_str("member ABI differs from its enclosing record"),
            Self::InvalidBitfieldBase(base) => {
                write!(f, "bitfield requires an integral base, got {base:?}")
            }
            Self::NamedZeroWidth => f.write_str("a zero-width bitfield must be unnamed"),
            Self::ExcessWidth { base, width } => {
                write!(f, "{width} bits exceed the width of {base:?}")
            }
            Self::Overflow => f.write_str("layout exceeds the bit offset range"),
        }
    }
}

impl std::error::Error for LayoutError {}

/// A complete C object. Size includes tail padding and doubles as the array stride.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Layout {
    abi: Abi,
    bits: u64,
    align: u8,
    offsets: Box<[u64]>,
}

impl Layout {
    pub fn scalar(abi: Abi, scalar: Scalar) -> Self {
        Self::primitive(abi, scalar.width())
    }

    /// x87 extended in 16 bytes on SysV, binary128 on Linux arm64, binary64 elsewhere.
    pub fn long_double(abi: Abi) -> Self {
        Self::primitive(
            abi,
            match abi {
                Abi::SysV | Abi::Aapcs64 => 16,
                Abi::AppleArm64 | Abi::WindowsX64 => 8,
            },
        )
    }

    fn primitive(abi: Abi, width: u8) -> Self {
        Self {
            abi,
            bits: u64::from(width) * 8,
            align: width,
            offsets: Box::default(),
        }
    }

    /// A fixed-length array. Flexible array members have no complete object size.
    pub fn array(&self, count: u64) -> Result<Self, LayoutError> {
        if count == 0 {
            return Err(LayoutError::EmptyArray);
        }
        let bits = self.bits.checked_mul(count).ok_or(LayoutError::Overflow)?;
        Ok(Self {
            abi: self.abi,
            bits,
            align: self.align,
            offsets: Box::default(),
        })
    }

    /// `pack` is the explicit pragma pack value in bytes. Use None for natural layout.
    pub fn record(
        abi: Abi,
        kind: Record,
        fields: &[Field<'_>],
        pack: Option<u8>,
    ) -> Result<Self, LayoutError> {
        if let Some(p) = pack
            && (!p.is_power_of_two() || p > 16)
        {
            return Err(LayoutError::InvalidPack(p));
        }
        let mut cursor = Cursor {
            abi,
            kind,
            pack,
            align: 1,
            end: 0,
            unit: None,
        };
        let mut offsets = Vec::with_capacity(fields.len());
        for &field in fields {
            offsets.push(cursor.place(field)?);
        }
        if cursor.end == 0 {
            return Err(LayoutError::EmptyRecord);
        }
        Ok(Self {
            abi,
            bits: round_up(cursor.end, cursor.align)?,
            align: cursor.align,
            offsets: offsets.into_boxed_slice(),
        })
    }

    /// Total byte size, including internal and tail padding.
    pub const fn size(&self) -> u64 {
        self.bits / 8
    }

    /// Alignment in bytes.
    pub const fn alignment(&self) -> u8 {
        self.align
    }

    /// Bit positions from the start of a record in declaration order, including
    /// unnamed fields. Scalars and arrays have no record offsets.
    pub fn bit_offsets(&self) -> &[u64] {
        &self.offsets
    }
}

fn round_up(bits: u64, align: u8) -> Result<u64, LayoutError> {
    bits.checked_next_multiple_of(u64::from(align) * 8)
        .ok_or(LayoutError::Overflow)
}

/// Microsoft bitfields reserve their entire storage unit when it is opened.
struct Unit {
    bits: u8,
    remaining: u8,
}

struct Cursor {
    abi: Abi,
    kind: Record,
    pack: Option<u8>,
    align: u8,
    end: u64,
    unit: Option<Unit>,
}

impl Cursor {
    fn limit(&self, align: u8) -> u8 {
        align.min(self.pack.unwrap_or(align))
    }

    fn place(&mut self, field: Field<'_>) -> Result<u64, LayoutError> {
        let start = if self.kind == Record::Union {
            0
        } else {
            self.end
        };
        let (offset, size) = match field {
            Field::Object(layout) => {
                if self.abi != layout.abi {
                    return Err(LayoutError::MixedAbi);
                }
                self.unit = None;
                let align = self.limit(layout.align);
                self.align = self.align.max(align);
                (round_up(start, align)?, layout.bits)
            }
            Field::Bitfield { base, width, named } => {
                if base == Scalar::Pointer || base.floating() {
                    return Err(LayoutError::InvalidBitfieldBase(base));
                }
                if width == 0 && named {
                    return Err(LayoutError::NamedZeroWidth);
                }
                if width > base.width() * 8 {
                    return Err(LayoutError::ExcessWidth { base, width });
                }
                if self.abi == Abi::WindowsX64 {
                    self.microsoft(start, base.width(), width)?
                } else {
                    self.gcc_bitfield(start, base.width(), width, named)?
                }
            }
        };
        self.end = self
            .end
            .max(offset.checked_add(size).ok_or(LayoutError::Overflow)?);
        Ok(offset)
    }

    fn gcc_bitfield(
        &mut self,
        start: u64,
        bytes: u8,
        width: u8,
        named: bool,
    ) -> Result<(u64, u64), LayoutError> {
        // AAPCS64 counts unnamed fields towards aggregate alignment. A zero-width
        // barrier uses the natural alignment of its base even under pragma pack.
        if named || self.abi == Abi::Aapcs64 {
            self.align = self
                .align
                .max(if width == 0 { bytes } else { self.limit(bytes) });
        }
        let unit = u64::from(bytes) * 8;
        let width = u64::from(width);
        // In natural layout successive fields can share an aligned container
        // even when the declared base sizes differ. Pack permits straddling.
        let offset = if width == 0 || (self.pack.is_none() && start % unit + width > unit) {
            round_up(start, bytes)?
        } else {
            start
        };
        Ok((offset, width))
    }

    fn microsoft(&mut self, start: u64, bytes: u8, width: u8) -> Result<(u64, u64), LayoutError> {
        let previous = self.unit.take();
        if width == 0 && previous.is_none() {
            return Ok((start, 0));
        }
        let bits = bytes * 8;
        self.unit = (width != 0).then_some(Unit {
            bits,
            remaining: bits - width,
        });
        if self.kind == Record::Union {
            // A union bitfield contributes storage but does not raise alignment.
            return Ok((0, u64::from(bits)));
        }
        let align = self.limit(bytes);
        self.align = self.align.max(align);
        if width == 0 {
            return Ok((round_up(start, align)?, 0));
        }
        if let Some(mut unit) = previous
            && unit.bits == bits
            && width <= unit.remaining
        {
            let offset = start - u64::from(unit.remaining);
            unit.remaining -= width;
            self.unit = Some(unit);
            return Ok((offset, 0));
        }
        Ok((round_up(start, align)?, u64::from(bits)))
    }
}
