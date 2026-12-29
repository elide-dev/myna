---
title: "fixture.constants"
kind: "package"
id: "fixture.constants"
module: "Myna"
---

# ▣ fixture.constants

[Myna](../../index.md) · Every page: [llms.txt](../../llms.txt)

Package in Myna.

## Classes

- [`Consts`](Consts.md): Native Image C-interface bindings for seam constants.
- [`ConstsConstants`](ConstsConstants.md): Named constants of seam constants: literal primitives, no imports, no static initializer.
- [`ConstsDirectives`](ConstsDirectives.md): The C context of Consts: the seam.h these bindings were generated with, which the image build's C query checks against the fingerprinted macro the bindings read.
- [`ConstsFFM`](ConstsFFM.md): Java 25 FFM bindings for seam constants.
- [`ConstsForeignFeature`](ConstsForeignFeature.md): Registers FFM descriptors and upcall targets of ConstsFFM with Native Image.
- [`ConstsTruffle`](ConstsTruffle.md): Truffle cells for seam constants.
