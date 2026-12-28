// Copyright the Myna contributors.
// SPDX-License-Identifier: Apache-2.0 OR MIT
mod snapshots;

use snapshots::hir::{
    ErrorKind, ExprId, ExprKind, ExprTag, Hir, ModuleUnitId, Root, StrId, write::HirWriter,
};
use snapshots::hir_tiny::{self, write::HirTinyWriter};
use std::env;
use std::fs;
use std::path::Path;

fn build_full() -> Vec<u8> {
    // Build worker shard 1 (core math symbols with cyclic Symbol <-> Expr references)
    let mut w1 = HirWriter::new();
    let s_mod = w1.string("core.math").unwrap();
    let s_add = w1.string("add").unwrap();
    let s_doc = w1.string("Adds two numbers.").unwrap();
    let sym_add = w1.reserve_symbol().unwrap();
    let e_ten = w1.add_expr_int_lit(0, 2, 10, false).unwrap();
    let e_hex = w1.add_expr_int_lit(5, 9, 0x20, true).unwrap();
    let e_sum = w1.add_expr_binary(0, 9, 2, e_ten, e_hex).unwrap();
    let e_rec = w1
        .add_expr_call(10, 20, sym_add, &[e_sum], &[1.5, -2.25])
        .unwrap();
    w1.put_symbol(
        sym_add,
        s_add,
        Some(s_doc),
        0b011,
        Some(e_rec),
        &[sym_add],
        &[10, 12, 15],
        &[0xCA, 0xFE, 0xBA],
        -16,
        i64::MIN,
    )
    .unwrap();

    // Build worker shard 2 (greeting + bit-op symbols sharing "add" string for dedup test)
    let mut w2 = HirWriter::new();
    let s_greet = w2.string("greet").unwrap();
    let _s_dup = w2.string("add").unwrap();
    let s_hello = w2.string("hello café — 🦀✓").unwrap();
    let e_str = w2.add_expr_str_lit(30, 48, s_hello).unwrap();
    let e_shl_lhs = w2.add_expr_int_lit(50, 52, 3, false).unwrap();
    let e_shl = w2.add_expr_binary(50, 56, 16, e_shl_lhs, e_shl_lhs).unwrap();
    let e_xor = w2.add_expr_binary(50, 60, 20, e_shl, e_shl_lhs).unwrap();
    let sym_greet = w2
        .add_symbol(s_greet, None, 0b101, Some(e_str), &[], &[], &[], -1, -20)
        .unwrap();
    let s_bits = w2.string("bits").unwrap();
    let sym_bits = w2
        .add_symbol(
            s_bits,
            None,
            0b001,
            Some(e_xor),
            &[sym_greet],
            &[],
            &[],
            16,
            16,
        )
        .unwrap();

    let remap = w1.merge(&w2).unwrap();
    let mapped_greet = remap.symbol(sym_greet);
    let mapped_bits = remap.symbol(sym_bits);
    let mod_unit = w1
        .add_module_unit(s_mod, &[sym_add, mapped_greet, mapped_bits])
        .unwrap();
    let frozen = w1.finish_module_unit(3, mod_unit).unwrap();

    // Exercise FrozenHir::view, peek, and from_raw_parts
    let v = frozen.view();
    assert_eq!(v.api_level(), 3);
    let peek = Hir::peek(frozen.as_bytes()).unwrap();
    assert_eq!(peek.total_rows, 12);
    let mut bad_peek = frozen.as_bytes().to_vec();
    bad_peek[44..48].copy_from_slice(&4097u32.to_le_bytes());
    let peek_err = Hir::peek(&bad_peek).unwrap_err();
    assert_eq!((peek_err.kind, peek_err.offset), (ErrorKind::BadHeader, 44));
    let mut sat_peek = vec![0u8; 48 + 16];
    sat_peek[0..4].copy_from_slice(&snapshots::hir::MAGIC.to_le_bytes());
    sat_peek[44..48].copy_from_slice(&2u32.to_le_bytes());
    sat_peek[48..52].copy_from_slice(&u32::MAX.to_le_bytes());
    sat_peek[56..60].copy_from_slice(&100u32.to_le_bytes());
    assert_eq!(Hir::peek(&sat_peek).unwrap().total_rows, u32::MAX);

    let raw_v = unsafe { Hir::from_raw_parts(frozen.as_ptr(), frozen.len(), |hw| hw == 3).unwrap() };
    assert_eq!(raw_v.symbol_count(), 3);
    assert_eq!(raw_v.expr_count(), 8);
    let back: Vec<usize> = raw_v.exprs().rev().map(|c| c.index()).collect();
    assert_eq!(back, vec![7, 6, 5, 4, 3, 2, 1, 0]);
    frozen.as_bytes().to_vec()
}

fn build_tiny() -> Vec<u8> {
    let mut w = HirTinyWriter::new();
    let s0 = w.string("a").unwrap();
    let s1 = w.string("b").unwrap();
    let r0 = w.reserve_tiny_item().unwrap();
    let r1 = w.add_tiny_item(s1, &[1, 2], &[7], &[r0]).unwrap();
    w.put_tiny_item(r0, s0, &[9], &[3, 4], &[r1]).unwrap();
    let frozen = w.finish(r0).unwrap();
    assert_eq!(frozen.view().tiny_item_count(), 2);
    frozen.as_bytes().to_vec()
}

fn dump_hir(view: Hir<'_>) -> String {
    let mut out = String::new();
    out.push_str(&format!(
        "hdr={} strings={} mods={} exprs={} syms={}\n",
        view.api_level(),
        view.string_count(),
        view.module_unit_count(),
        view.expr_count(),
        view.symbol_count()
    ));
    match view.root() {
        Root::ModuleUnit(m) => {
            let syms: Vec<u32> = m.symbols().map(|s| s.id().0).collect();
            let rev_syms: Vec<u32> = m.symbols().rev().map(|s| s.id().0).collect();
            assert_eq!(syms.len(), rev_syms.len());
            out.push_str(&format!("root=ModuleUnit({}) name={} syms={:?}\n", m.index(), m.name(), syms));
        }
        Root::Expr(e) => {
            out.push_str(&format!("root=Expr({}) tag={:?}\n", e.index(), e.tag()));
        }
    }
    for s in view.symbols() {
        let ov: Vec<u32> = s.overloads().map(|o| o.id().0).collect();
        let lines: Vec<u32> = s.line_table().collect();
        out.push_str(&format!(
            "sym[{}] name={} doc={:?} mods={} pol={} sent={} body={:?} ov={:?} lines={:?} meta={:?}\n",
            s.index(),
            s.name(),
            s.doc(),
            s.modifiers(),
            s.polarity(),
            s.sentinel(),
            s.body().map(|e| e.id().0),
            ov,
            lines,
            s.metadata()
        ));
    }
    for e in view.exprs() {
        out.push_str(&format!("expr[{}] span={}..{} ", e.index(), e.span_start(), e.span_end()));
        match e.kind() {
            ExprKind::IntLit(v) => {
                assert_eq!(e.tag(), ExprTag::IntLit);
                assert!(e.as_int_lit().is_some());
                out.push_str(&format!("IntLit({},{})\n", v.value(), v.hex_literal()));
            }
            ExprKind::StrLit(v) => {
                assert_eq!(e.tag(), ExprTag::StrLit);
                out.push_str(&format!("StrLit({})\n", v.text()));
            }
            ExprKind::Binary(v) => {
                assert_eq!(e.tag(), ExprTag::Binary);
                out.push_str(&format!("Binary({},{},{})\n", v.op(), v.lhs().id().0, v.rhs().id().0));
            }
            ExprKind::Call(v) => {
                assert_eq!(e.tag(), ExprTag::Call);
                let args: Vec<u32> = v.args().map(|a| a.id().0).collect();
                let weights: Vec<f64> = v.weights().collect();
                out.push_str(&format!(
                    "Call(sym={},args={:?},weights={:?})\n",
                    v.callee().id().0,
                    args,
                    weights
                ));
            }
        }
    }
    out
}

fn writer_errors() -> String {
    let mut lines = String::new();
    let mut rec = |label: &str, name: &str| {
        lines.push_str(&format!("{} {}\n", label, name));
    };

    // 1. TooManyStrings on HirTiny (max_strings=2)
    {
        let mut w = HirTinyWriter::new();
        w.string("s0").unwrap();
        w.string("s1").unwrap();
        rec("too-many-strings", w.string("s2").unwrap_err().kind.name());
    }
    // 2. TooManyRows on HirTiny (max_rows=3)
    {
        let mut w = HirTinyWriter::new();
        let s = w.string("a").unwrap();
        w.add_tiny_item(s, &[], &[], &[]).unwrap();
        w.add_tiny_item(s, &[], &[], &[]).unwrap();
        w.add_tiny_item(s, &[], &[], &[]).unwrap();
        rec("too-many-rows", w.add_tiny_item(s, &[], &[], &[]).unwrap_err().kind.name());
    }
    // 3. FieldTooLong on bytes, list, rows
    {
        let mut w = HirTinyWriter::new();
        let s = w.string("a").unwrap();
        rec("bytes-too-long", w.add_tiny_item(s, &[1, 2, 3, 4, 5], &[], &[]).unwrap_err().kind.name());
        rec("list-too-long", w.add_tiny_item(s, &[], &[1, 2, 3], &[]).unwrap_err().kind.name());
        let r = w.add_tiny_item(s, &[], &[], &[]).unwrap();
        rec("rows-too-long", w.add_tiny_item(s, &[], &[], &[r, r, r]).unwrap_err().kind.name());
    }
    // 4. BadValue on enum & flags
    {
        let mut w = HirWriter::new();
        let e = w.add_expr_int_lit(0, 1, 1, false).unwrap();
        rec("bad-enum", w.add_expr_binary(0, 1, 99, e, e).unwrap_err().kind.name());
        let s = w.string("x").unwrap();
        rec(
            "bad-flags",
            w.add_symbol(s, None, 0x100, None, &[], &[], &[], 0, 0).unwrap_err().kind.name(),
        );
        rec(
            "bad-i8-enum",
            w.add_symbol(s, None, 0, None, &[], &[], &[], -2, 0).unwrap_err().kind.name(),
        );
        rec(
            "bad-i64-enum",
            w.add_symbol(s, None, 0, None, &[], &[], &[], 0, -2).unwrap_err().kind.name(),
        );
    }
    // 5. BadString & BadRef
    {
        let mut w = HirWriter::new();
        rec("bad-string", w.add_expr_str_lit(0, 1, StrId(5)).unwrap_err().kind.name());
        rec(
            "bad-ref",
            w.add_expr_binary(0, 1, 1, ExprId(1), ExprId(1)).unwrap_err().kind.name(),
        );
        rec(
            "bad-root-ref",
            w.finish_module_unit(1, ModuleUnitId(0)).unwrap_err().kind.name(),
        );
    }
    // 6. UnfilledReservation & AlreadyPopulated
    {
        let mut w = HirWriter::new();
        let sym = w.reserve_symbol().unwrap();
        let s = w.string("f").unwrap();
        let m = w.add_module_unit(s, &[sym]).unwrap();
        rec("unfilled-finish", w.finish_module_unit(1, m).unwrap_err().kind.name());
        let mut w_other = HirWriter::new();
        rec("unfilled-merge", w_other.merge(&w).unwrap_err().kind.name());
        w.put_symbol(sym, s, None, 0, None, &[], &[], &[], 0, 0).unwrap();
        rec(
            "already-populated",
            w.put_symbol(sym, s, None, 0, None, &[], &[], &[], 0, 0).unwrap_err().kind.name(),
        );
    }
    // 7. TooLarge on HirTiny (max_bytes=256)
    {
        let mut w = HirTinyWriter::new();
        let big = "x".repeat(240);
        let s = w.string(&big).unwrap();
        let r = w.add_tiny_item(s, &[1, 2, 3, 4], &[1, 2], &[]).unwrap();
        rec("too-large", w.finish(r).unwrap_err().kind.name());
    }
    lines
}

fn main() {
    let args: Vec<String> = env::args().skip(1).collect();
    match args[0].as_str() {
        "golden" => {
            let out = Path::new(&args[1]);
            fs::write(out.join("hir-full.bin"), build_full()).unwrap();
            fs::write(out.join("hirtiny.bin"), build_tiny()).unwrap();
        }
        "dump" => {
            let bytes = fs::read(&args[1]).unwrap();
            let view = Hir::validate(&bytes, |hw| hw <= 5).unwrap();
            print!("{}", dump_hir(view));
        }
        "verdict" => {
            for p in &args[1..] {
                let path = Path::new(p);
                let name = path.file_name().unwrap().to_str().unwrap();
                let bytes = fs::read(path).unwrap();
                if name.starts_with("hirtiny-") {
                    match hir_tiny::HirTiny::validate(&bytes) {
                        Ok(v) => println!("{} OK {}", name, v.tiny_item_count()),
                        Err(e) => println!(
                            "{} ERR {} {} {}",
                            name,
                            e.kind.name(),
                            e.offset,
                            e.row.map(|r| r as i64).unwrap_or(-1)
                        ),
                    }
                } else {
                    match Hir::validate(&bytes, |hw| hw <= 5) {
                        Ok(v) => println!("{} OK {}", name, v.expr_count()),
                        Err(e) => println!(
                            "{} ERR {} {} {}",
                            name,
                            e.kind.name(),
                            e.offset,
                            e.row.map(|r| r as i64).unwrap_or(-1)
                        ),
                    }
                }
            }
        }
        "writer-errors" => {
            print!("{}", writer_errors());
        }
        other => panic!("unknown mode: {other}"),
    }
}
