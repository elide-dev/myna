// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
// Compiles the generated views seam under #![deny(warnings)], with debug assertions, and checks
// the counted slices: their elements, index count, and the null rule.
#![deny(warnings)]
#[allow(dead_code, non_snake_case)]
mod seam {
    include!(concat!(env!("SEAM_GENERATED"), "/seam.rs"));
}
use seam::{Function, Program};

static FUNCTIONS: [Function; 2] = [
    Function {
        id: 10,
        arity: 1,
        seamPadding0: [0; 2],
        entry: 0x1000,
    },
    Function {
        id: 11,
        arity: 2,
        seamPadding0: [0; 2],
        entry: 0x2000,
    },
];
static TEXT: [u16; 3] = [b'h' as u16, b'i' as u16, 0xffff];

fn program() -> Program {
    Program {
        functions: FUNCTIONS.as_ptr().cast_mut(),
        functionCount: 2,
        text: TEXT.as_ptr().cast_mut(),
        textLength: 3,
        version: 1,
        roots: core::ptr::null_mut(),
        rootCount: 0,
    }
}

fn empty() -> Program {
    Program {
        functions: core::ptr::null_mut(),
        functionCount: 0,
        text: core::ptr::null_mut(),
        textLength: 0,
        version: 0,
        roots: core::ptr::null_mut(),
        rootCount: 0,
    }
}

// The accessors are const fns: a record in a constant reads its views at compile time.
const PROGRAM: Program = Program {
    functions: FUNCTIONS.as_ptr().cast_mut(),
    functionCount: 2,
    text: TEXT.as_ptr().cast_mut(),
    textLength: 3,
    version: 1,
    roots: core::ptr::null_mut(),
    rootCount: 0,
};
// SAFETY: the record's pointers address static arrays of the counted lengths.
const TEXT_VIEW: &[u16] = unsafe { PROGRAM.text() };
const _: () = assert!(TEXT_VIEW.len() == 3 && TEXT_VIEW[2] == 0xffff);
const _: () = assert!(unsafe { PROGRAM.functions() }.len() == 2);
const _: () = assert!(unsafe { PROGRAM.functions() }[1].entry == 0x2000);
const _: () = assert!(unsafe { PROGRAM.roots() }.is_empty());

#[unsafe(no_mangle)]
pub extern "C" fn views_program() -> *mut Program {
    core::ptr::null_mut()
}
#[unsafe(no_mangle)]
pub extern "C" fn views_empty() -> *mut Program {
    core::ptr::null_mut()
}
seam::assert_implementations!(seam);

#[test]
fn views_have_the_counted_elements() {
    let p = program();
    // SAFETY: the record's pointers address static arrays of the counted lengths.
    let (functions, text) = unsafe { (p.functions(), p.text()) };
    assert_eq!(functions.len(), 2);
    assert_eq!(functions[1].id, 11);
    assert_eq!(functions[1].entry, 0x2000);
    assert_eq!(text, &[b'h' as u16, b'i' as u16, 0xffff]);
}

#[test]
fn pointer_arrays_hold_the_element_pointers() {
    let mut roots = [
        (&raw const FUNCTIONS[1]).cast_mut(),
        (&raw const FUNCTIONS[0]).cast_mut(),
    ];
    let mut p = program();
    p.roots = roots.as_mut_ptr();
    p.rootCount = roots.len();
    // SAFETY: `roots` outlives the borrow and holds `rootCount` pointers to live functions.
    let view: &[*mut Function] = unsafe { p.roots() };
    assert_eq!(view.len(), 2);
    // SAFETY: each element points into FUNCTIONS.
    assert_eq!(unsafe { (*view[0]).id }, 11);
    assert_eq!(unsafe { (*view[1]).id }, 10);
}

#[test]
#[should_panic]
fn pointer_array_index_count_panics() {
    let mut roots = [(&raw const FUNCTIONS[0]).cast_mut()];
    let mut p = program();
    p.roots = roots.as_mut_ptr();
    p.rootCount = 1;
    // SAFETY: as above; the index is what is out of bounds.
    let _ = unsafe { p.roots() }[p.rootCount];
}

#[test]
#[should_panic]
fn index_count_panics() {
    let p = program();
    let index = p.functionCount as usize;
    // SAFETY: as above; the index is what is out of bounds.
    let _ = unsafe { p.functions() }[index].id;
}

#[test]
#[should_panic]
fn scalar_index_count_panics() {
    let p = program();
    let index = p.textLength as usize;
    // SAFETY: as above; the index is what is out of bounds.
    let _ = unsafe { p.text() }[index];
}

#[test]
fn null_with_zero_count_is_empty() {
    let p = empty();
    // SAFETY: null pointers with zero counts obey the contract.
    assert!(unsafe { p.functions() }.is_empty());
    assert!(unsafe { p.text() }.is_empty());
    assert!(unsafe { p.roots() }.is_empty());
}

#[test]
#[should_panic(expected = "Program.text: null with a nonzero count")]
fn null_with_a_count_panics_in_debug() {
    let mut p = empty();
    p.textLength = 1;
    // SAFETY: deliberately breaks the contract; the debug assertion stops it before any read.
    let _ = unsafe { p.text() };
}

/// Breaks the alignment rule. Run only by `a_misaligned_view_aborts_in_debug`, in a child
/// process: the check is `core::slice::from_raw_parts`'s own, which does not unwind.
#[test]
#[ignore = "aborts the process; a_misaligned_view_aborts_in_debug runs it"]
fn misaligned_view_probe() {
    let mut p = program();
    p.text = TEXT.as_ptr().cast::<u8>().wrapping_add(1).cast::<u16>().cast_mut();
    // SAFETY: deliberately breaks the contract; the debug check stops it before any read.
    let _ = std::hint::black_box(unsafe { p.text() }.len());
}

#[test]
fn a_misaligned_view_aborts_in_debug() {
    let probe = std::process::Command::new(std::env::current_exe().unwrap())
        .args(["--exact", "misaligned_view_probe", "--ignored", "--nocapture"])
        .output()
        .unwrap();
    assert!(!probe.status.success());
    let stderr = String::from_utf8_lossy(&probe.stderr);
    assert!(stderr.contains("slice::from_raw_parts requires the pointer to be aligned"), "{stderr}");
}
