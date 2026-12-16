// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
#![deny(
    unsafe_code,
    unsafe_op_in_unsafe_fn,
    clippy::undocumented_unsafe_blocks
)]
use myna_values::{Bump, Document, RawView};
use serde::Serialize;
use std::ffi::c_void;

#[derive(Serialize)]
struct Data<'a> {
    id: u64,
    name: &'a str,
    active: bool,
    signed: i64,
    ratio: f64,
    absent: Option<u8>,
    nested: Vec<Vec<i32>>,
    text: Vec<String>,
}

/// Synchronous fixture: descriptor and buffers stay live until every callback
/// returns. No Rust panic is permitted to unwind through a foreign frame.
///
/// # Safety
/// The consumer and isolate must be valid and obey the call-scoped ABI.
#[allow(
    unsafe_code,
    reason = "exercise a synchronous native callback while the backing storage is alive"
)]
#[unsafe(no_mangle)]
pub unsafe extern "C" fn myna_value_drive(
    consumer: unsafe extern "C" fn(*mut c_void, *const RawView, i32) -> i64,
    isolate: *mut c_void,
    iterations: u32,
    mode: i32,
) -> i64 {
    std::panic::catch_unwind(|| {
        if (2..=4).contains(&mode) {
            let nodes = [myna_values::Node {
                tag: myna_values::STRING | myna_values::REGION_TEXT,
                len: 300,
                payload: 0,
                next: 1,
            }];
            let bytes = [0xff_u8; 300];
            let raw = RawView {
                version: if mode == 3 {
                    1
                } else {
                    myna_values::ABI_VERSION
                },
                flags: if mode == 4 { 2 } else { 0 },
                nodes: nodes.as_ptr(),
                node_count: 1,
                bytes: bytes.as_ptr(),
                byte_count: 300,
                regions: std::ptr::null(),
                region_count: 0,
            };
            // SAFETY: caller guarantees callback; this deliberately invalid
            // UTF-8 producer still supplies live allocations and valid layout.
            return unsafe { consumer(isolate, &raw const raw, mode) };
        }
        if (5..=8).contains(&mode) {
            let mut doc = Document::with_options_in(
                myna_values::allocator_api2::alloc::Global,
                myna_values::Limits::default(),
                myna_values::Options {
                    allow_non_finite: true,
                },
            );
            let view = doc
                .encode(&[
                    f64::INFINITY,
                    f64::NEG_INFINITY,
                    f64::from_bits(0x7ff8_0000_0000_0042),
                ])
                .unwrap();
            let descriptor = view.raw();
            // SAFETY: descriptor and all backing storage remain live through callback.
            let mut raw = unsafe { *descriptor.as_ptr() };
            if mode == 6 {
                raw.flags = 0;
            }
            if mode == 7 {
                raw.version = 2;
            }
            if mode == 8 {
                raw.flags |= 2;
            }
            // SAFETY: only descriptor flags/version change. The callback is synchronous
            // and the view keeps all backing allocations live until it returns.
            return unsafe { consumer(isolate, &raw const raw, mode) };
        }
        if mode == 9 {
            let arena = Bump::new();
            let mut b = myna_values::Builder::new_in(&arena);
            b.enable_v4(2, true).unwrap();
            b.begin_array().unwrap();
            b.begin_object().unwrap();
            b.value("costarring").unwrap();
            b.value("café").unwrap();
            b.value("liquid").unwrap();
            b.value("🦀").unwrap();
            b.value("costarring").unwrap();
            b.value("duplicate").unwrap();
            b.end().unwrap();
            b.metadata(1, 42).unwrap();
            b.reference_node(1).unwrap();
            b.end().unwrap();
            let view = b.finish().unwrap();
            let raw = view.raw();
            // SAFETY: all storage remains live throughout the synchronous callback.
            return unsafe { consumer(isolate, raw.as_ptr(), mode) };
        }
        if mode >= 10 {
            let which = ((mode - 10) / 2).cast_unsigned() as usize;
            let size = [16, 32, 64, 128, 256, 512, 1024, 4096][which % 8];
            let pattern = match which / 8 {
                0 => "a",
                1 => "🦀",
                _ => "\n\t\\\"",
            };
            let value = pattern.repeat(size / pattern.len());
            let arena = Bump::new();
            let mut builder = myna_values::Builder::new_in(&arena);
            let region = builder.region(value.as_bytes()).unwrap();
            let Ok(len) = u32::try_from(value.len()) else {
                return -1;
            };
            builder.string_ref(region, 0, len).unwrap();
            let view = builder.finish().unwrap();
            let raw = view.raw();
            let mut total = 0;
            for _ in 0..iterations {
                // SAFETY: view/descriptor remain live across synchronous calls.
                let result = unsafe { consumer(isolate, raw.as_ptr(), mode) };
                if result < 0 {
                    return result;
                }
                total += result;
            }
            return total;
        }
        let arena = Bump::new();
        let mut document = Document::new(&arena);
        let data = Data {
            id: u64::MAX,
            name: "Myna\0🦀",
            active: true,
            signed: i64::MIN,
            ratio: -0.0,
            absent: None,
            nested: vec![vec![1, 2], vec![], vec![3]],
            text: [
                "",
                "1234567",
                "12345678",
                "123456789",
                "123456789abcdef",
                "123456789abcdef0",
                "123456789abcdef01",
                "🦀🦀🦀🦀",
            ]
            .into_iter()
            .map(str::to_owned)
            .chain(["Myna🦀\0".repeat(128)])
            .collect(),
        };
        let mut total = 0_i64;
        for _ in 0..iterations {
            let Ok(view) = document.encode(&data) else {
                return -1;
            };
            let raw = view.raw();
            // SAFETY: caller guarantees the callback; both buffers and the
            // descriptor remain live and immutably borrowed until it returns.
            let result = unsafe { consumer(isolate, raw.as_ptr(), mode) };
            if result < 0 {
                return result;
            }
            total = match total.checked_add(result) {
                Some(total) => total,
                None => return -2,
            };
        }
        total
    })
    .unwrap_or(-3)
}
