# Changelog

## [0.32.0](https://github.com/elide-dev/myna/compare/v0.31.0...v0.32.0) (2026-12-30)


### Features

* **dyncall:** capture scalar errno within the native transition or bounded leaf ([1384db8](https://github.com/elide-dev/myna/commit/1384db8c928cbd6cd841d3dde939f7c27bbf06d2))
* **dyncall:** encode scalar MDC1 signatures directly in generated Java ([26d11be](https://github.com/elide-dev/myna/commit/26d11beb6342cd4e4bc69b3990930d970b728d9b)), refs [#323](https://github.com/elide-dev/myna/issues/323)


### Bug Fixes

* **dyncall:** give each module a distinct errno slot and test helper-free capture ([a9b7b46](https://github.com/elide-dev/myna/commit/a9b7b46ea3a29e22356185b7455e6bd10503cbf0))
* **ffm:** register unconditional calls through hosted ForeignAccess ([2fda435](https://github.com/elide-dev/myna/commit/2fda435dc2ca595738e79310f87095f9f4b8ffa4)), refs [#331](https://github.com/elide-dev/myna/issues/331) [#332](https://github.com/elide-dev/myna/issues/332)


### Performance Improvements

* **dyncall:** cache errno per carrier and keep capture arguments in ABI order ([36fd2a7](https://github.com/elide-dev/myna/commit/36fd2a7de8ae0a61d5e3c18b08b406907bc51cb4))
* **dyncall:** dispatch captured word arrays by validated length ([92c8ec3](https://github.com/elide-dev/myna/commit/92c8ec3d657efb53886afba99bee3e31f702579d))

## [0.31.0](https://github.com/elide-dev/myna/compare/v0.30.0...v0.31.0) (2026-12-29)


### Features

* **docs:** build HTML and Markdown API references with Elide 1.7.0-rc.4 ([52b30a3](https://github.com/elide-dev/myna/commit/52b30a3ca6f33de9bcb26f2f9f1f81d4abb3f3d5))
* **java:** emit complete Javadoc across generated Java backends ([65492e4](https://github.com/elide-dev/myna/commit/65492e4daa21a3cea6f3f5e64c82f444b714701e))
* **seam:** add discriminated sum-tables and borrowed arena snapshot cursors ([a6ebb9b](https://github.com/elide-dev/myna/commit/a6ebb9ba17acaca2bd970138d753db01578fce08))


### Bug Fixes

* **bench:** generate upcall fixtures with the packaged CLI on Elide 1.7 ([835d8f1](https://github.com/elide-dev/myna/commit/835d8f12fc71889bfa7118858f3573bf7b9b216d))
* **graalpy:** preserve virtual-thread native affinity across extension calls and callbacks ([fae6b1b](https://github.com/elide-dev/myna/commit/fae6b1b675b5f22dec8142746d390811579fd83d))
* **snapshots:** preserve numerical enum sort and harden snapshot validation ([f3d386b](https://github.com/elide-dev/myna/commit/f3d386bf6b13b99d11cc1acc5aaef74535dcefc4))
* **svm:** support checked ownership on virtual threads and test compiled cells with Shenandoah ([fc5e371](https://github.com/elide-dev/myna/commit/fc5e3711b6281231adeb2f2087fe0f91cddbee10))
* **truffle:** preserve primary failures during cleanup and tighten generated bindings ([a5fd6c3](https://github.com/elide-dev/myna/commit/a5fd6c330fd8c0d9879333b462443aab339cfe4b))


### Performance Improvements

* mute unstable wall times and flag clock shifts without dropping raw samples ([b139292](https://github.com/elide-dev/myna/commit/b139292498fb33ce99814826d29332cc214246fc))
* track Native Image calls on dedicated hosts with wall time, retired instructions and RSS ([9a5191b](https://github.com/elide-dev/myna/commit/9a5191b7de07ad5daac7363a6f58d68b196e3014))

## [0.30.0](https://github.com/elide-dev/myna/compare/v0.29.0...v0.30.0) (2026-12-26)


### Features

* capture native error state on typed imports before returning to Java ([fbe496b](https://github.com/elide-dev/myna/commit/fbe496bf132a67e74e6994edcbc9cfb3f3f5b3b6))
* **dyncall:** classify variadic aggregates and coerce compiled guest arguments ([5d34283](https://github.com/elide-dev/myna/commit/5d34283f610047cb1fe99d180045fbca5aabf087))
* **dyncall:** default error capture per module and verify overrides ([e0f63a9](https://github.com/elide-dev/myna/commit/e0f63a9b997195d0ca420fb2391ea01d003e6754))
* **dyncall:** generate aggregate helpers and test ABI and error capture ([7a5768b](https://github.com/elide-dev/myna/commit/7a5768b54a245bad9ad192e43f071229498ae697))
* **graalpy:** exercise the .16 builtin table and add paired profiling for downcall selection ([fb25049](https://github.com/elide-dev/myna/commit/fb2504997dcb8ba9e4ae5636a29d4a86d6c11495))
* **graalpy:** link checked downcall signatures after profiling the FFM control ([421159c](https://github.com/elide-dev/myna/commit/421159ca27732a08e5ce4a7e1859adefd2c8ba53))
* **truffle:** generate checked heap ranges, cached cell factories and typed upcalls ([09c5b77](https://github.com/elide-dev/myna/commit/09c5b77394a097e93a0f5171be6dfa469a6e6ce3))


### Bug Fixes

* **truffle:** close unpublished pins on failure and isolate generated identifiers ([1523138](https://github.com/elide-dev/myna/commit/15231382e0f65a7ffd9adab102361d51f8a17a95))
* validate generated member names and omit unused Rust alignment statics ([f15be50](https://github.com/elide-dev/myna/commit/f15be503db9d38584a41c0e218baeccf101dfcef))


### Performance Improvements

* **cells:** compare checked windows against handwritten and scoped borrows with hardware counters ([ece677a](https://github.com/elide-dev/myna/commit/ece677a416ccdf12480d7f7af13bfd06c8992bc1))
* pair benchmark processes and stabilize the JMH heap and sampling budget ([669bc4a](https://github.com/elide-dev/myna/commit/669bc4acafe93f1998f405d910717b1753e578cb))

## [0.29.0](https://github.com/elide-dev/myna/compare/v0.28.1...v0.29.0) (2026-12-21)


### Features

* **native-image:** bind direct_call leaves as direct NO_TRANSITION calls ([#303](https://github.com/elide-dev/myna/issues/303)) ([80726cb](https://github.com/elide-dev/myna/commit/80726cb39c6eb99c6e846b74e0334b9ecd8ca71a))


### Bug Fixes

* **deps:** bump dependencies ([#305](https://github.com/elide-dev/myna/issues/305)) ([80b2b16](https://github.com/elide-dev/myna/commit/80b2b16979b766017a98a4ce8d3cacdb59d5fab1))

## [0.28.1](https://github.com/elide-dev/myna/compare/v0.28.0...v0.28.1) (2026-12-18)


### Bug Fixes

* **feature:** route dyncall seams through DynamicCalls in MynaFeature ([#297](https://github.com/elide-dev/myna/issues/297)) ([c3b5c07](https://github.com/elide-dev/myna/commit/c3b5c07a63c9a2472c36cb85917fe53671e8159e)), refs [#289](https://github.com/elide-dev/myna/issues/289)
* **formats:** rename Rust writer-core `count` helper to `__count` ([#301](https://github.com/elide-dev/myna/issues/301)) ([7138e42](https://github.com/elide-dev/myna/commit/7138e4215b02f3843b9255b4cbb7af9cc65aa89d))
* **truffle:** accept raw-bits u64/usize values from results and constants in STRICT parameters ([#295](https://github.com/elide-dev/myna/issues/295)) ([6498d10](https://github.com/elide-dev/myna/commit/6498d1097e53ac756bcd42f061220420d88441cc))
* **truffle:** classify sizeless interop buffer as guest error in call-scoped coercions ([#298](https://github.com/elide-dev/myna/issues/298)) ([e59b79c](https://github.com/elide-dev/myna/commit/e59b79ce75dac64520eaca064659acb231d84b1f))
* **truffle:** isolate per-parent release failures so one throwing destructor cannot strand siblings ([#299](https://github.com/elide-dev/myna/issues/299)) ([4e54b36](https://github.com/elide-dev/myna/commit/4e54b36dd6b1f9abbc999d72b7c2a87efbf9cd19))
* **validate:** reserve &lt;name&gt;Native accessor only for lowered imports ([#296](https://github.com/elide-dev/myna/issues/296)) ([c04ffd4](https://github.com/elide-dev/myna/commit/c04ffd448057825f64722c0aaa9152ae94025057))
* **validate:** reserve Any type name to avoid writer wildcard id collision ([#300](https://github.com/elide-dev/myna/issues/300)) ([46acf9e](https://github.com/elide-dev/myna/commit/46acf9e61f9b78ed2d09a23fa9c0dffc8bf43801))

## [0.28.0](https://github.com/elide-dev/myna/compare/v0.27.0...v0.28.0) (2026-12-16)


### Features

* support linked dynamic callbacks and retry container index updates ([#282](https://github.com/elide-dev/myna/issues/282)) ([c7e490f](https://github.com/elide-dev/myna/commit/c7e490fd09b6f49a8fe1639ef5cf00c59e4afe6a))

## [0.27.0](https://github.com/elide-dev/myna/compare/v0.26.0...v0.27.0) (2026-12-16)


### Features

* consolidate dynamic calls, GraalPy upcalls and native lifetime fixes ([#278](https://github.com/elide-dev/myna/issues/278)) ([a0d0315](https://github.com/elide-dev/myna/commit/a0d03157a20b516edbc4f695b28a93df0a8193f9))


### Bug Fixes

* prepare existing release PR from its trusted main base ([#281](https://github.com/elide-dev/myna/issues/281)) ([9ab0d7c](https://github.com/elide-dev/myna/commit/9ab0d7c2a1ff746ad35723aa64334adacc8088df))

## [0.26.0](https://github.com/elide-dev/myna/compare/v0.25.0...v0.26.0) (2026-12-15)


### Features

* **cli:** verify-hardening checks protection marks and writes a manifest ([e87e87e](https://github.com/elide-dev/myna/commit/e87e87e5e3db52613b606c61355777c85e4a779f))
* **dsl:** share constants across seams with include ([#251](https://github.com/elide-dev/myna/issues/251)) ([156b06a](https://github.com/elide-dev/myna/commit/156b06a6f89e8474c74f4c8b05512c4d4a1e656e)), refs [#159](https://github.com/elide-dev/myna/issues/159)
* **hardening:** bound each bitcode read in verify-hardening ([c4b8517](https://github.com/elide-dev/myna/commit/c4b851778463b936960e251f856f171244d39676))
* **truffle:** declare owner acceptance and per-constructor outputs ([#259](https://github.com/elide-dev/myna/issues/259)) ([2dbc55a](https://github.com/elide-dev/myna/commit/2dbc55ab24e7cd310a7babc354ed2aa2dc8a80a5))


### Bug Fixes

* **cli:** verify-hardening bounds note sizes before rounding to the file's alignment ([e27e890](https://github.com/elide-dev/myna/commit/e27e890d6d2265719779bd048bb4aaccf715b69b))
* **cli:** verify-hardening counts bitcode flags only for the module's architecture ([9044170](https://github.com/elide-dev/myna/commit/9044170917fae0c796c159940618e673a5cd4dc6))
* **cli:** verify-hardening exits 2 on bitcode that crashes the reader or has non-integer flags ([cef7272](https://github.com/elide-dev/myna/commit/cef7272f55fffd609e815adf63d1e2dd959865f4))
* **cli:** verify-hardening reads marks only where the linker and loader do ([e2502f2](https://github.com/elide-dev/myna/commit/e2502f286ac3f4f8636dfcb5ec5e7b42957826a4))
* **cli:** verify-hardening reads PT_GNU_PROPERTY where the loader maps it ([0ce86af](https://github.com/elide-dev/myna/commit/0ce86af0294612289108196879c72c7a03612710))
* **release:** publish verified drafts independently of Linux symbols ([#239](https://github.com/elide-dev/myna/issues/239)) ([b2b4d3d](https://github.com/elide-dev/myna/commit/b2b4d3d533e5b50eb1a13ceaea65cb56d1f37cdc))
* **release:** reconcile open release PRs after a no-op Release Please run ([#260](https://github.com/elide-dev/myna/issues/260)) ([218d109](https://github.com/elide-dev/myna/commit/218d109bf90d54a4a09778f46ee618ce602f4f13))
* **release:** reject stale checkouts before regenerating the release PR ([#258](https://github.com/elide-dev/myna/issues/258)) ([a5b7d8b](https://github.com/elide-dev/myna/commit/a5b7d8b0fd9cfba2407c4e1a1623249eca05ee85))
* **truffle:** accept raw BigInteger arguments for floating parameters ([1a94fec](https://github.com/elide-dev/myna/commit/1a94fecf8c9ba70b09a751c415148c9e1bf0f115)), refs [#217](https://github.com/elide-dev/myna/issues/217)
* **truffle:** lend a real zeroed dummy for an empty C string under an over-page align fact ([#248](https://github.com/elide-dev/myna/issues/248)) ([d20cae8](https://github.com/elide-dev/myna/commit/d20cae86a7eba15a85a11b5be488e396f27da9dc))
* **truffle:** scope-check empty NativeBytes coerced as a pointer parameter ([#249](https://github.com/elide-dev/myna/issues/249)) ([ad9141d](https://github.com/elide-dev/myna/commit/ad9141df3d16a61ee0d149593f7b267adce64740))
* **validate:** reject by-value struct returns beside C string parameters ([#247](https://github.com/elide-dev/myna/issues/247)) ([7940351](https://github.com/elide-dev/myna/commit/79403516ee72a979dee45c0a425ea997fb897f5b))
* **validate:** reject flag bits whose Java predicates collide ([767ff41](https://github.com/elide-dev/myna/commit/767ff41a14078e28f6456fc1d034c34c6246f332)), refs [#210](https://github.com/elide-dev/myna/issues/210)
* **validate:** reserve ownership for enums and flag sets too ([602b917](https://github.com/elide-dev/myna/commit/602b917be00778864bb9ff06505702ca18a5584e)), refs [#209](https://github.com/elide-dev/myna/issues/209)
* **validate:** reserve the Java writer's own names in persisted formats ([eecb01a](https://github.com/elide-dev/myna/commit/eecb01a92aca51afb2f54eee11079b6a1756526d)), refs [#246](https://github.com/elide-dev/myna/issues/246) [#241](https://github.com/elide-dev/myna/issues/241)

## [0.25.0](https://github.com/elide-dev/myna/compare/v0.24.0...v0.25.0) (2026-12-07)


### Features

* **generator:** add wasm32-unknown-unknown as a Rust-only 32-bit target ([#231](https://github.com/elide-dev/myna/issues/231)) ([551cf20](https://github.com/elide-dev/myna/commit/551cf20520b80af20c823ffd6b2f521084867ba2))
* **rust:** const conversions and implementations bound at compile time ([#233](https://github.com/elide-dev/myna/issues/233)) ([7f98be7](https://github.com/elide-dev/myna/commit/7f98be78006deef0da3b4709440b5e2b74e9960b)), refs [#142](https://github.com/elide-dev/myna/issues/142)


### Bug Fixes

* produce verified release preparation commits ([#232](https://github.com/elide-dev/myna/issues/232)) ([57636d3](https://github.com/elide-dev/myna/commit/57636d31db89b71bc68b370d320c5e74756efd0b))

## [0.24.0](https://github.com/elide-dev/myna/compare/v0.23.1...v0.24.0) (2026-12-07)


### Features

* **release:** ship verified OpenPGP tags and signed Myna downloads ([#228](https://github.com/elide-dev/myna/issues/228)) ([587ab80](https://github.com/elide-dev/myna/commit/587ab806e13aad00360dca9e660a7bdc228fb8f0))


### Bug Fixes

* **release:** synchronize versions and regenerate goldens on release PRs ([#230](https://github.com/elide-dev/myna/issues/230)) ([912cb4f](https://github.com/elide-dev/myna/commit/912cb4fceb2453325c695fac18ea87d32c9c8640))
