// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT

//! Classify C prototypes with aggregates. Use [encode] for the MDA1
//! helper descriptor. Indirect arguments require caller-owned, aligned copies.
//! Arrays can appear inside records. C array parameters decay to pointers. Bitfields
//! remain layout-only and cannot be used to construct a by-value argument here.

use crate::layout::{Field, Layout, LayoutError, Record};
use crate::{Abi, Location, Scalar};
use std::fmt;

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
enum Kind {
    Scalar,
    Array,
    Record,
}

/// Starts and natural alignments of scalar members in the first two
/// eightbytes. Keeping offsets here lets an enclosing packed record shift a
/// nested member across an eightbyte boundary, or restore its alignment.
#[derive(Clone, Copy, Debug, Default)]
struct Leaf {
    align: u8,
    integer: bool,
}

/// A complete scalar, aggregate, or fixed-length array for one ABI.
/// Each type keeps the layout and classification facts needed by an enclosing record.
#[derive(Clone, Debug)]
pub struct Type {
    abi: Abi,
    layout: Layout,
    kind: Kind,
    signed: bool,
    /// Element width of a homogeneous floating-point object.
    float: Option<u8>,
    leaves: [Leaf; 16],
    x87: bool,
}

impl Type {
    pub fn scalar(abi: Abi, scalar: Scalar) -> Self {
        let mut value = Self::primitive(abi, Layout::scalar(abi, scalar), scalar.floating(), false);
        value.signed = matches!(scalar, Scalar::I8 | Scalar::I16 | Scalar::I32);
        value
    }

    pub fn long_double(abi: Abi) -> Self {
        Self::primitive(abi, Layout::long_double(abi), true, abi == Abi::SysV)
    }

    fn primitive(abi: Abi, layout: Layout, floating: bool, x87: bool) -> Self {
        let mut leaves = [Leaf::default(); 16];
        if !x87 {
            leaves[0] = Leaf {
                align: layout.alignment(),
                integer: !floating,
            };
        }
        Self {
            abi,
            kind: Kind::Scalar,
            signed: false,
            float: floating.then_some(layout.alignment()),
            leaves,
            x87,
            layout,
        }
    }

    pub fn layout(&self) -> &Layout {
        &self.layout
    }

    /// Apply the pack limit to this record only. An array field keeps its element stride.
    pub fn record(
        abi: Abi,
        kind: Record,
        members: &[&Self],
        pack: Option<u8>,
    ) -> Result<Self, LayoutError> {
        let fields: Vec<_> = members.iter().map(|m| Field::Object(&m.layout)).collect();
        let layout = Layout::record(abi, kind, &fields, pack)?;
        let mut result = Self::composite(abi, layout, Kind::Record, members[0].float);
        for (i, member) in members.iter().enumerate() {
            result.insert(result.layout.bit_offsets()[i] / 8, member)?;
        }
        Ok(result)
    }

    pub fn array(&self, count: u64) -> Result<Self, LayoutError> {
        let layout = self.layout.array(count)?;
        let mut result = Self::composite(self.abi, layout, Kind::Array, self.float);
        if result.layout.size() <= 16 {
            for i in 0..count {
                result.insert(i * self.layout.size(), self)?;
            }
        }
        Ok(result)
    }

    fn composite(abi: Abi, layout: Layout, kind: Kind, float: Option<u8>) -> Self {
        Self {
            abi,
            layout,
            kind,
            signed: false,
            float,
            leaves: [Leaf::default(); 16],
            x87: false,
        }
    }

    fn insert(&mut self, offset: u64, child: &Self) -> Result<(), LayoutError> {
        if self.float != child.float {
            self.float = None;
        }
        if self.abi == Abi::SysV && self.layout.size() <= 16 {
            self.x87 |= child.x87;
            // Only the low 16 bytes can participate in register classification.
            for (dest, source) in self
                .leaves
                .iter_mut()
                .skip(usize::try_from(offset).map_err(|_| LayoutError::Overflow)?)
                .zip(child.leaves)
            {
                dest.align = dest.align.max(source.align);
                dest.integer |= source.integer;
            }
        }
        Ok(())
    }

    fn width(&self) -> u64 {
        self.layout.size()
    }

    fn hfa(&self) -> Option<u8> {
        self.float.filter(|&n| self.width() <= 4 * u64::from(n))
    }
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct Part {
    /// Ordinal within the corresponding argument or return register bank.
    pub register: Location,
    /// Byte offset in the C object.
    pub offset: u8,
    /// Extent of this part, including any padding within the object.
    /// A marshaller must supply initialized storage for the full extent.
    pub bytes: u8,
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum Passing {
    Registers(Box<[Part]>),
    /// Offset from the first stack argument, excluding the Windows shadow area.
    Stack(u8),
    /// Address of a caller-owned copy or result buffer. On AArch64 the
    /// indirect result register is x8, outside the argument bank.
    Indirect {
        pointer: Location,
        alignment: u8,
    },
    /// The low 80 bits are returned in ST(0).
    X87,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Error {
    MixedAbi,
    BareArray,
    StackOverflow,
    ObjectTooLarge,
    FrameTooLarge,
    InvalidFixedCount,
    UnpromotedTail,
}

impl fmt::Display for Error {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(match self {
            Self::MixedAbi => "all values must use the signature's ABI",
            Self::BareArray => "array values are only valid inside aggregate types",
            Self::StackOverflow => "call exceeds 32 stack words",
            Self::ObjectTooLarge => "MDA1 objects are limited to 64 bytes",
            Self::FrameTooLarge => "MDA1 inputs are limited to 255 words",
            Self::InvalidFixedCount => {
                "expected at least one fixed argument and no more than the arity"
            }
            Self::UnpromotedTail => {
                "apply C default argument promotions before classifying the tail"
            }
        })
    }
}

impl std::error::Error for Error {}

/// C prototype classification. Byte ranges describe the original C object.
/// Register ordinals refer to each ABI's argument bank or its separate return bank.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Signature {
    pub result: Option<Passing>,
    pub arguments: Box<[Passing]>,
    /// Capacity of the smallest matching prototype, excluding shadow space.
    pub stack_words: u8,
}

impl Signature {
    pub fn classify(abi: Abi, arguments: &[&Type], result: Option<&Type>) -> Result<Self, Error> {
        Self::classify_with_fixed(abi, arguments, result, None)
    }

    /// Set `fixed` for a variadic prototype, including one with an empty tail.
    /// Scalar arguments in the tail require default argument promotions.
    pub fn classify_with_fixed(
        abi: Abi,
        arguments: &[&Type],
        result: Option<&Type>,
        fixed: Option<usize>,
    ) -> Result<Self, Error> {
        if fixed.is_some_and(|n| n == 0 || n > arguments.len()) {
            return Err(Error::InvalidFixedCount);
        }
        let result = result
            .map(|t| Bank::default().place(abi, t, true))
            .transpose()?;
        // Return registers have their own numbering. Only an indirect result
        // consumes an argument slot, and on ARM it has a dedicated register.
        let mut bank = Bank::default();
        if matches!(
            result,
            Some(Passing::Indirect {
                pointer: Location::Gp(0),
                ..
            })
        ) {
            bank.gp = 1;
        }
        let arguments = arguments
            .iter()
            .enumerate()
            .map(|(index, t)| {
                if fixed.is_some_and(|n| index >= n) {
                    if t.kind == Kind::Scalar && (t.width() < 4 || t.float == Some(4)) {
                        return Err(Error::UnpromotedTail);
                    }
                    if abi == Abi::AppleArm64 {
                        // Every unnamed argument starts on an eight-byte boundary
                        // on the stack. The ordinary spill logic still decides
                        // whether a composite is direct (including HFA) or indirect.
                        bank.gp = 8;
                        bank.fp = 8;
                        bank.stack = bank.stack.next_multiple_of(8);
                    }
                }
                let mut value = bank.place(abi, t, false)?;
                if abi == Abi::WindowsX64
                    && fixed.is_some()
                    && let Passing::Registers(parts) = &mut value
                    && let Location::Fp(slot) = parts[0].register
                {
                    parts[0].register = Location::GpAndFp(slot);
                }
                Ok(value)
            })
            .collect::<Result<_, _>>()?;
        Ok(Self {
            result,
            arguments,
            stack_words: match bank.stack {
                0 => 0,
                1..=64 => 8,
                _ => 32,
            },
        })
    }
}

#[derive(Default, Clone, Copy)]
struct Bank {
    gp: u8,
    fp: u8,
    stack: u64,
}

fn direct(register: Location, bytes: u8) -> Passing {
    Passing::Registers(Box::new([Part {
        register,
        bytes,
        offset: 0,
    }]))
}

impl Bank {
    fn place(&mut self, abi: Abi, t: &Type, ret: bool) -> Result<Passing, Error> {
        if t.abi != abi {
            return Err(Error::MixedAbi);
        }
        if t.kind == Kind::Array {
            return Err(Error::BareArray);
        }
        match abi {
            Abi::WindowsX64 => self.windows(t, ret),
            Abi::SysV => self.sysv(t, ret),
            Abi::Aapcs64 | Abi::AppleArm64 => self.arm(t, ret),
        }
    }

    fn spill(&mut self, bytes: u64, align: u8) -> Result<u8, Error> {
        let start = self.stack.next_multiple_of(u64::from(align));
        if start + bytes > 256 {
            return Err(Error::StackOverflow);
        }
        self.stack = start + bytes;
        u8::try_from(start).map_err(|_| Error::StackOverflow)
    }

    fn indirect(&mut self, abi: Abi, t: &Type, ret: bool) -> Result<Passing, Error> {
        let pointer = if ret && matches!(abi, Abi::Aapcs64 | Abi::AppleArm64) {
            Location::Gp(8)
        } else if self.gp < abi.gp_slots() {
            let gp = self.gp;
            self.gp += 1;
            Location::Gp(gp)
        } else {
            Location::Stack(self.spill(8, 8)?)
        };
        // The Windows caller supplies a 16-byte-aligned temporary for a by-reference argument.
        let alignment = if !ret && abi == Abi::WindowsX64 {
            16
        } else {
            t.layout.alignment()
        };
        Ok(Passing::Indirect { pointer, alignment })
    }

    fn windows(&mut self, t: &Type, ret: bool) -> Result<Passing, Error> {
        if !matches!(t.width(), 1 | 2 | 4 | 8) {
            return self.indirect(t.abi, t, ret);
        }
        if self.gp == 4 {
            return Ok(Passing::Stack(self.spill(8, 8)?));
        }
        let slot = self.gp;
        self.gp += 1;
        let register = if t.kind == Kind::Scalar && t.float.is_some() {
            Location::Fp(slot)
        } else {
            Location::Gp(slot)
        };
        Ok(direct(
            register,
            u8::try_from(t.width()).map_err(|_| Error::StackOverflow)?,
        ))
    }

    fn arm(&mut self, t: &Type, ret: bool) -> Result<Passing, Error> {
        let apple = t.abi == Abi::AppleArm64;
        let align = t.layout.alignment();
        // Homogeneous aggregates take up to four independent SIMD registers,
        // even beyond the normal 16-byte limit for a by-value composite.
        let hfa = t.hfa();
        if hfa.is_none() && t.width() > 16 {
            return self.indirect(t.abi, t, ret);
        }
        let width = u8::try_from(t.width()).map_err(|_| Error::StackOverflow)?;
        let (unit, bank, reg): (u8, &mut u8, fn(u8) -> Location) = if let Some(size) = hfa {
            (size, &mut self.fp, Location::Fp)
        } else {
            if !apple && align == 16 {
                self.gp = self.gp.next_multiple_of(2);
            }
            (8, &mut self.gp, Location::Gp)
        };
        let slots = width.div_ceil(unit);
        if *bank + slots > 8 {
            // Do not split across registers and the stack or reuse a leftover slot.
            *bank = 8;
            let (bytes, alignment) = if apple && (t.kind == Kind::Scalar || hfa.is_some()) {
                (t.width(), hfa.unwrap_or(align))
            } else {
                (t.width().next_multiple_of(8), align.max(8))
            };
            return Ok(Passing::Stack(self.spill(bytes, alignment)?));
        }
        let first = *bank;
        *bank += slots;
        let parts = (0..slots)
            .map(|i| Part {
                register: reg(first + i),
                offset: i * unit,
                bytes: unit.min(width - i * unit),
            })
            .collect();
        Ok(Passing::Registers(parts))
    }

    /// Classify at most two eightbytes. Try both banks together so a failed
    /// second allocation leaves the first available for the next argument.
    fn sysv(&mut self, t: &Type, ret: bool) -> Result<Passing, Error> {
        if t.width() <= 16 {
            let bytes = u8::try_from(t.width()).map_err(|_| Error::StackOverflow)?;
            let leaves = &t.leaves[..usize::from(bytes)];
            let aligned = leaves
                .iter()
                .enumerate()
                .all(|(i, m)| m.align == 0 || i % usize::from(m.align) == 0);
            if t.x87 && ret && leaves.iter().all(|m| m.align == 0) {
                return Ok(Passing::X87);
            }
            // X87 and X87UP may only be displaced by integer members covering
            // both halves. A surviving X87UP with no X87 goes to memory.
            let integer_pair = leaves
                .chunks(8)
                .all(|chunk| chunk.iter().any(|m| m.integer));
            if aligned && (!t.x87 || integer_pair) {
                let mut next = *self;
                let mut parts = Vec::new();
                for (offset, chunk) in [0, 8].into_iter().zip(leaves.chunks(8)) {
                    let register = if chunk.iter().any(|m| m.integer) {
                        next.gp += 1;
                        Location::Gp(next.gp - 1)
                    } else {
                        next.fp += 1;
                        Location::Fp(next.fp - 1)
                    };
                    parts.push(Part {
                        register,
                        offset,
                        bytes: 8.min(bytes - offset),
                    });
                }
                if next.gp <= 6 && next.fp <= 8 {
                    *self = next;
                    return Ok(Passing::Registers(parts.into_boxed_slice()));
                }
            }
        }
        if ret {
            return self.indirect(t.abi, t, true);
        }
        let bytes = t.width().next_multiple_of(8);
        Ok(Passing::Stack(
            self.spill(bytes, t.layout.alignment().max(8))?,
        ))
    }
}

/// Encode the register and stack moves for a fixed C prototype (MDA1). Each
/// by-value C object occupies ceil(size/8) little-endian input words, including
/// initialized padding. An indirect argument occupies a single word containing
/// the address of an aligned, writable, private copy for this invocation.
/// A separate native output buffer receives the result's C object representation.
pub fn encode(abi: Abi, args: &[&Type], result: Option<&Type>) -> Result<Vec<u8>, Error> {
    encode_with_fixed(abi, args, result, None)
}

/// Encode a fixed or variadic prototype. Passing a named count applies
/// target-specific variadic rules during classification. The resulting moves
/// have the same MDA1 representation. No decoder needs to reclassify a tail.
pub fn encode_with_fixed(
    abi: Abi,
    args: &[&Type],
    result: Option<&Type>,
    fixed: Option<usize>,
) -> Result<Vec<u8>, Error> {
    let sig = Signature::classify_with_fixed(abi, args, result, fixed)?;
    let size = |ty: &Type| {
        u8::try_from(ty.width())
            .ok()
            .filter(|&n| n <= 64)
            .ok_or(Error::ObjectTooLarge)
    };
    let width = result.map_or(Ok(0), size)?;
    let class = match &sig.result {
        None => 0,
        Some(Passing::Indirect { .. }) => 9,
        Some(Passing::X87) => 10,
        Some(Passing::Registers(parts)) => match parts[0].register {
            Location::Gp(_) if parts.len() == 1 => 1,
            Location::Gp(_) if matches!(parts[1].register, Location::Gp(_)) => 3,
            Location::Gp(_) => 4,
            Location::Fp(_) if parts.len() == 1 && width <= 8 => 2,
            Location::Fp(_) if parts.len() == 1 => 10,
            Location::Fp(_) if matches!(parts[1].register, Location::Gp(_)) => 5,
            Location::Fp(_) if abi == Abi::SysV => 6,
            Location::Fp(_) if parts[0].bytes == 4 => 7,
            Location::Fp(_) if parts[0].bytes == 8 => 8,
            Location::Fp(_) => 11,
            _ => unreachable!("invalid result register"),
        },
        Some(Passing::Stack(_)) => unreachable!("stack result"),
    };
    let mut out = vec![
        b'M',
        b'D',
        b'A',
        1,
        abi as u8,
        sig.stack_words,
        class,
        width,
        0,
        0,
        0,
        0,
    ];
    let fp_width = if abi == Abi::Aapcs64 { 16 } else { 8 };
    let fp_base = if abi == Abi::WindowsX64 {
        0
    } else {
        abi.gp_slots() * 8
    };
    let stack_base = if abi == Abi::WindowsX64 {
        32
    } else {
        fp_base + fp_width * 8
    };
    let mut base = 0u8;
    for (&arg, passing) in args.iter().zip(sig.arguments.iter()) {
        let width = size(arg)?;
        let words = if matches!(passing, Passing::Indirect { .. }) {
            1
        } else {
            width.div_ceil(8)
        };
        let next = base.checked_add(words).ok_or(Error::FrameTooLarge)?;
        let mut emit = |loc: Location, mut offset: u8, len: u8, signed: bool| {
            let mut dest = match loc {
                Location::Gp(n) => u16::from(n) * 8,
                Location::Fp(n) | Location::GpAndFp(n) => {
                    if abi == Abi::WindowsX64 {
                        out[8] |= 1 << n;
                    }
                    u16::from(fp_base + n * fp_width)
                }
                Location::Stack(n) => u16::from(stack_base) + u16::from(n),
            };
            // Splitting at both word boundaries also handles packed Darwin spills.
            let end = offset + len;
            while offset < end {
                let [lo, hi] = dest.to_le_bytes();
                let count = (end - offset).min(8 - offset % 8).min(8 - lo % 8);
                out.extend([
                    base + offset / 8,
                    offset % 8,
                    lo,
                    hi | (count << 1) | (u8::from(signed) << 5),
                ]);
                dest += u16::from(count);
                offset += count;
            }
        };
        match passing {
            Passing::Indirect { pointer, .. } => emit(*pointer, 0, 8, false),
            Passing::Stack(n) => emit(Location::Stack(*n), 0, width, false),
            Passing::Registers(parts) => {
                for p in parts {
                    emit(p.register, p.offset, p.bytes, arg.signed);
                }
            }
            Passing::X87 => unreachable!("x87 argument"),
        }
        base = next;
    }
    out[9] = base;
    Ok(out)
}
