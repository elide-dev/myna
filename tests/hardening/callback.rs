// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
//! The hardening fixture's Rust callback (opt-in nightly profile, `MYNA_RUST_HARDENED=1`).
//!
//! Built as a static library with a hardening mode's Rust flags and the standard library rebuilt
//! with them (`-Zbuild-std`), then linked into that mode's image. The image hands
//! `hardening_rust_reduce` (from `hardening_rust_reducer`) to the seam's `invoke` import as a
//! `fn<Reducer>`, so native code calls into Rust through a pointer. `hardening_rust_calls` lets
//! the image check the callback ran.
//! The types come from the generated Rust for tests/hardening/hardening.seam, whose directory the
//! suite passes in `MYNA_HARDENING_SEAM`; nothing here needs a nightly language feature.

use std::ffi::c_void;
use std::sync::atomic::{AtomicI64, Ordering};

#[allow(dead_code)]
mod seam {
    include!(concat!(env!("MYNA_HARDENING_SEAM"), "/seam.rs"));
}

static CALLS: AtomicI64 = AtomicI64::new(0);

/// The `Reducer` callback: native code calls it through the pointer the image passed to `invoke`.
///
/// # Safety
/// Called only by the fixture's native code, with the image's isolate thread.
#[unsafe(no_mangle)]
pub unsafe extern "C" fn hardening_rust_reduce(thread: *mut c_void, left: i64, right: i64) -> i64 {
    if thread.is_null() {
        return -1;
    }
    CALLS.fetch_add(1, Ordering::SeqCst);
    left + right
}

/// The callback as the generated `Reducer` type, which also pins its signature to the seam's.
#[unsafe(no_mangle)]
pub extern "C" fn hardening_rust_reducer() -> seam::Reducer {
    Some(hardening_rust_reduce)
}

/// How many times `hardening_rust_reduce` has run; the stand-in without Rust reports -1.
#[unsafe(no_mangle)]
pub extern "C" fn hardening_rust_calls() -> i64 {
    CALLS.load(Ordering::SeqCst)
}
