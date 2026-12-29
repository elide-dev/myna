---
title: "fixture.formats"
kind: "package"
id: "fixture.formats"
module: "Myna"
---

# ▣ fixture.formats

[Myna](../../index.md) · Every page: [llms.txt](../../llms.txt)

Package in Myna.

## Classes

- [`DocFileReader`](DocFileReader.md): Format DocFile (version 1) of family Doc.
- [`DocFragmentReader`](DocFragmentReader.md): Format DocFragment (version 1) of family Doc.
- [`DocNodes`](DocNodes.md): Family Doc: tags, error codes, the validating core and static accessors over validated bytes.
- [`DocTinyReader`](DocTinyReader.md): Format DocTiny (version 2) of family Doc.
- [`DocWriter`](DocWriter.md): Builds Doc nodes in any order that puts children first; finish\* writes canonical bytes.
- [`MynaNativeConstants`](MynaNativeConstants.md): Named constants of seam formats\_fixture: literal primitives, no imports, no static initializer.

## Exceptions

- [`DocException`](DocException.md): A rejected input or an unencodable value: the error kind, byte offset and node index.
