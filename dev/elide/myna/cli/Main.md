---
title: "Main"
kind: "class"
id: "dev.elide.myna.cli.Main"
module: "Myna"
---

# ◆ Main

[Myna](../../../../index.md) › [dev.elide.myna.cli](index.md) · Every page: [llms.txt](../../../../llms.txt)

Class in [`dev.elide.myna.cli`](index.md). Reference types generally default to non-null in this null-marked scope.

```java
public final class Main
```

Inheritance: `Object` > `Main`

## Nested types

- [`Main.CommandRunner`](Main.CommandRunner.md) (interface): No description.

## Methods

### main(String[])
<a id="main(java.lang.String[])"></a>`public static void main(String[] args)`. `Myna · dev.elide.myna.cli.Main#main(java.lang.String[])` `args · @NullMarked on package dev.elide.myna.cli` Parameters: `args` `String[]` (non-null, implied by @NullMarked on package dev.elide.myna.cli). Cite: `dev/elide/myna/cli/Main.html#main(java.lang.String[])`

### run(String[], PrintStream, PrintStream)
<a id="run(java.lang.String[],java.io.PrintStream,java.io.PrintStream)"></a>`public static int run(String[] args, PrintStream out, PrintStream err)`. `Myna · dev.elide.myna.cli.Main#run(java.lang.String[],java.io.PrintStream,java.io.PrintStream)` `args · @NullMarked on package dev.elide.myna.cli` `out · @NullMarked on package dev.elide.myna.cli` `err · @NullMarked on package dev.elide.myna.cli` Parameters: `args` `String[]` (non-null, implied by @NullMarked on package dev.elide.myna.cli). Cite: `dev/elide/myna/cli/Main.html#run(java.lang.String[],java.io.PrintStream,java.io.PrintStream)`
`out` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
`err` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).

### run(String[], PrintStream, …)
<a id="run(java.lang.String[],java.io.PrintStream,java.io.PrintStream,dev.elide.myna.cli.Main.CommandRunner)"></a>`public static int run( String[] args, PrintStream out, PrintStream err, Main.CommandRunner runner)`. `Myna · dev.elide.myna.cli.Main#run(java.lang.String[],java.io.PrintStream,java.io.PrintStream,dev.elide.myna.cli.Main.CommandRunner)` `args · @NullMarked on package dev.elide.myna.cli` `out · @NullMarked on package dev.elide.myna.cli` `err · @NullMarked on package dev.elide.myna.cli` `runner · @NullMarked on package dev.elide.myna.cli` Parameters: `args` `String[]` (non-null, implied by @NullMarked on package dev.elide.myna.cli). Cite: `dev/elide/myna/cli/Main.html#run(java.lang.String[],java.io.PrintStream,java.io.PrintStream,dev.elide.myna.cli.Main.CommandRunner)`
`out` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
`err` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
`runner` `Main.CommandRunner` (non-null, implied by @NullMarked on package dev.elide.myna.cli).

### sharedFingerprint(SortedMap)
<a id="sharedFingerprint(java.util.SortedMap)"></a>`public static String sharedFingerprint(SortedMap<String, List<String>> byFingerprint)`. `Myna · dev.elide.myna.cli.Main#sharedFingerprint(java.util.SortedMap)` `byFingerprint · @NullMarked on package dev.elide.myna.cli` `Returns · @NullMarked on package dev.elide.myna.cli` The one fingerprint of `byFingerprint`, or a diagnostic naming each group. Cite: `dev/elide/myna/cli/Main.html#sharedFingerprint(java.util.SortedMap)`
Parameters: `byFingerprint` `SortedMap<String, List<String>>` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
Returns `String` (non-null, implied by @NullMarked on package dev.elide.myna.cli).

### write(Map, Path)
<a id="write(java.util.Map,java.nio.file.Path)"></a>`public static void write(Map<String, String> outputs, Path destination) throws IOException`. `Myna · dev.elide.myna.cli.Main#write(java.util.Map,java.nio.file.Path)` `outputs · @NullMarked on package dev.elide.myna.cli` `destination · @NullMarked on package dev.elide.myna.cli` Parameters: `outputs` `Map<String, String>` (non-null, implied by @NullMarked on package dev.elide.myna.cli). Cite: `dev/elide/myna/cli/Main.html#write(java.util.Map,java.nio.file.Path)`
`destination` `Path` (non-null, implied by @NullMarked on package dev.elide.myna.cli).

## Inherited members

- From class `Object`: `clone`, `equals`, `finalize`, `getClass`, `hashCode`, `notify`, `notifyAll`, `toString`, `wait`, `wait`, `wait`
