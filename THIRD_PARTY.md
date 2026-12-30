# Third-party components

Myna's own code is available under `Apache-2.0 OR MIT`. Dependencies retain their own licenses; Myna's dual-license grant does not replace those terms.

- Rust dependencies are recorded in `Cargo.lock` and package manifests. The portable SDK includes the `myna-values` crate; its Rust dependencies are resolved by Cargo, not vendored into that archive.
- The C++ simdjson conformance source is downloaded at a pinned version with checked hashes by `tests/values_cpp.py`. It is a test dependency, not bundled into Myna's value ABI.
- `third-party/codspeed-jvm` and its nested submodules are benchmark dependencies. Their license texts remain in the respective upstream trees, including `jmh-fork/LICENSE` and the instrument-hooks `LICENSE-APACHE` / `LICENSE-MIT` files. They are not part of the portable value SDK.
- LLVM, GraalVM, Elide, compiler runtimes, and container base packages have separate distribution terms. Container SBOMs inventory the resulting image contents; source SBOMs and package manifests describe different scopes and are not interchangeable.

Preserve upstream notices when redistributing a bundled dependency or toolchain. Review the SBOM and the original package's license text for the exact distribution being shipped.

- The Truffle Native Image regression fixture uses checksum-pinned GraalVM 25.7.0-elide.19 Java dependencies listed in `tests/values/truffle-deps.json`. They are test-only and are not bundled in the portable value SDK.
- Historical Matplotlib charts under `docs/charts/` embed glyph outlines from Instrument Sans and JetBrains Mono, both under the SIL Open Font License 1.1. The chart scripts download the fonts from pinned upstream commits and verify the hashes in `benchmarks/comparison/fonts.json`. The fonts are not bundled in any Myna artifact.
- The light and dark benchmark cards adapt [TruffleData’s renderer](https://github.com/elide-dev/truffledata/blob/15e42655a5fd13efc5b6c4cd7570090dbbaf00f9/tools/bench/cards.py) under the [MIT license](third-party/truffledata-cards/LICENSE-MIT). Myna adjusts the legend and card width and preserves font notices and timestamps. The SVGs embed subsets of Instrument Sans, Inter and JetBrains Mono from the [same revision](third-party/truffledata-cards/fonts/README.md), each licensed under SIL OFL 1.1.
