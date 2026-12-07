// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
//! `rust_implementation=const`: the bound fixture's imports implemented against the generated
//! trait and bound at compile time. One implementation is exported under the imports' symbols and
//! reached through the raw declarations and the ownership API; a second, of the same trait, is
//! bound in the same binary without a symbol, through the binding's functions and its table.
#![deny(warnings)]
#[allow(dead_code, non_snake_case, unused_imports)]
mod seam {
    include!(concat!(env!("SEAM_GENERATED"), "/seam.rs"));
}
use seam::{BoundDemoBinding, BoundDemoEntries, BoundDemoImplementation, CounterFailure, Status};
use std::sync::atomic::{AtomicI64, Ordering};

static LIVE: AtomicI64 = AtomicI64::new(0);

/// What a counter handle points to. `counterAdd` declares its handle aligned to 16 bytes and
/// dereferenceable for 32, which the binding asserts of this type when it is bound.
#[repr(align(16))]
pub struct Cell {
    total: AtomicI64,
    step: i64,
    _reserved: [u64; 2],
}
impl Drop for Cell {
    fn drop(&mut self) {
        LIVE.fetch_sub(1, Ordering::SeqCst);
    }
}

/// An implementation per step: every one is a distinct type, bound on its own.
pub struct Step<const BY: i64>;
impl<const BY: i64> Step<BY> {
    fn open(start: i64) -> Result<Box<Cell>, CounterFailure> {
        if start < 0 {
            return Err(CounterFailure::INVALID);
        }
        if start > 1 << 40 {
            // A status the enum does not declare: checked where it is made, here at compile time.
            return Err(const { CounterFailure::new(Status(77)) });
        }
        LIVE.fetch_add(1, Ordering::SeqCst);
        Ok(Box::new(Cell { total: AtomicI64::new(start), step: BY, _reserved: [0; 2] }))
    }
}
impl<const BY: i64> BoundDemoImplementation for Step<BY> {
    type Counter = Cell;
    fn checksum(bytes: &[u8]) -> u64 {
        bytes.iter().map(|&b| u64::from(b)).sum::<u64>().wrapping_mul(BY.unsigned_abs())
    }
    fn fail(code: i32) -> ! {
        std::process::exit(code)
    }
    fn counterOpen(start: i64) -> Result<Box<Cell>, CounterFailure> {
        Self::open(start)
    }
    fn counterFrom(seed: &[u8]) -> Result<Box<Cell>, CounterFailure> {
        if seed.is_empty() {
            return Err(CounterFailure::EXHAUSTED);
        }
        Self::open(seed.iter().map(|&b| i64::from(b)).sum())
    }
    fn counterClose(counter: Box<Cell>) {
        drop(counter);
    }
    fn counterAdd(counter: &Cell, amount: i64) -> i64 {
        counter.total.fetch_add(amount * counter.step, Ordering::SeqCst) + amount * counter.step
    }
    fn counterLive() -> i64 {
        LIVE.load(Ordering::SeqCst)
    }
}
type Up = Step<1>;
type Down = Step<-3>;

// Up is the implementation the imports' symbols name; the pins hold of what the macro exports.
seam::define_implementations!(Up, seam);
seam::assert_implementations!(seam);

// Down is bound without a symbol: its contract and its table are constants.
const _: () = BoundDemoBinding::<Down>::CONTRACT;
const DOWN: BoundDemoEntries = BoundDemoBinding::<Down>::ENTRIES;

// A failure is decided where it is made: these at compile time.
const INVALID: CounterFailure = CounterFailure::new(Status::INVALID);
const _: () = assert!(INVALID.status().0 == 7);
const _: () = assert!(CounterFailure::EXHAUSTED.status().0 == 9);
const _: () = assert!(CounterFailure::checked(Status::OK).is_none());
const _: () = assert!(CounterFailure::checked(Status::AGAIN).is_none());
const _: () =
    assert!(matches!(CounterFailure::checked(Status(42)), Some(failure) if failure.status().0 == 42));

/// The tests share the live count.
static SERIAL: std::sync::Mutex<()> = std::sync::Mutex::new(());
fn serial() -> std::sync::MutexGuard<'static, ()> {
    SERIAL.lock().unwrap_or_else(|poisoned| poisoned.into_inner())
}

#[test]
fn exported_symbols_reach_the_bound_implementation() {
    let _serial = serial();
    // The raw declarations and the ownership API link against what the macro exported.
    assert_eq!(seam::ownership::checksum(&[1, 2, 3]), 6);
    let counter = seam::ownership::Counter::counterOpen(5).expect("a counter");
    assert_eq!(unsafe { seam::counterAdd(counter.borrow().as_ptr(), 2) }, 7);
    assert_eq!(unsafe { seam::counterLive() }, 1);
    drop(counter);
    assert_eq!(unsafe { seam::counterLive() }, 0);
    let seeded = seam::ownership::Counter::counterFrom(&[4, 6]).expect("a counter");
    assert_eq!(unsafe { seam::counterAdd(seeded.borrow().as_ptr(), 0) }, 10);
    drop(seeded);
    // Each failure reaches the caller as the status its type holds.
    assert_eq!(seam::ownership::Counter::counterOpen(-1).err(), Some(Status::INVALID));
    assert_eq!(seam::ownership::Counter::counterFrom(&[]).err(), Some(Status::EXHAUSTED));
    assert_eq!(seam::ownership::Counter::counterOpen(1 << 41).err(), Some(Status(77)));
    assert_eq!(unsafe { seam::counterLive() }, 0);
}

#[test]
fn a_second_implementation_is_bound_without_a_symbol() {
    let _serial = serial();
    let bytes = [1u8, 2, 3];
    // The binding's function, instantiated here against Down itself.
    assert_eq!(unsafe { BoundDemoBinding::<Down>::checksum(bytes.as_ptr(), 3) }, 18);
    // The same entry points as the ABI's function pointers, from a constant.
    assert_eq!(unsafe { (DOWN.checksum)(bytes.as_ptr(), 3) }, 18);
    let mut counter = core::ptr::null_mut();
    assert_eq!(unsafe { (DOWN.counterOpen)(10, &mut counter) }, Status::OK);
    assert!(!counter.is_null());
    assert_eq!(unsafe { (DOWN.counterAdd)(counter, 2) }, 4);
    assert_eq!(unsafe { (DOWN.counterLive)() }, 1);
    unsafe { (DOWN.counterClose)(counter) };
    assert_eq!(unsafe { (DOWN.counterLive)() }, 0);
    // A null slot, which the declaration allows, drops what was made.
    assert_eq!(unsafe { (DOWN.counterOpen)(10, core::ptr::null_mut()) }, Status::OK);
    assert_eq!(unsafe { (DOWN.counterLive)() }, 0);
    // A failure writes nothing through the slot.
    let mut untouched = core::ptr::dangling_mut();
    let before = untouched;
    assert_eq!(unsafe { (DOWN.counterOpen)(-1, &mut untouched) }, Status::INVALID);
    assert_eq!(untouched, before);
    let table: BoundDemoEntries = BoundDemoBinding::<Up>::ENTRIES;
    assert_eq!(unsafe { (table.checksum)(bytes.as_ptr(), 3) }, 6);
    let _: seam::FailFn = table.fail;
}

#[test]
fn failures_are_never_success_statuses() {
    assert_eq!(CounterFailure::INVALID, INVALID);
    assert_eq!(CounterFailure::new(Status(-2)).status(), Status(-2));
    assert_eq!(CounterFailure::checked(std::hint::black_box(Status::AGAIN)), None);
    assert_eq!(CounterFailure::checked(Status::EXHAUSTED), Some(CounterFailure::EXHAUSTED));
}

#[test]
#[should_panic(expected = "Counter: a success status is not a failure")]
fn a_success_status_made_at_run_time_panics_where_it_is_made() {
    let _ = CounterFailure::new(std::hint::black_box(Status::AGAIN));
}
