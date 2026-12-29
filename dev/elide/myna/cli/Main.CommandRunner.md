---
title: "Main.CommandRunner"
kind: "interface"
id: "dev.elide.myna.cli.Main$CommandRunner"
module: "Myna"
---

# ◇ Main.CommandRunner

[Myna](../../../../index.md) › [dev.elide.myna.cli](index.md) · Every page: [llms.txt](../../../../llms.txt)

Interface in [`dev.elide.myna.cli`](index.md). Reference types generally default to non-null in this null-marked scope. Nested in [`Main`](Main.md).

```java
@FunctionalInterface
public interface Main.CommandRunner
```

## Methods

### run(List, PrintStream, PrintStream)
<a id="run(java.util.List,java.io.PrintStream,java.io.PrintStream)"></a>`int run(List<String> command, PrintStream out, PrintStream err) throws IOException, InterruptedException`. `Myna · dev.elide.myna.cli.Main$CommandRunner#run(java.util.List,java.io.PrintStream,java.io.PrintStream)` `command · @NullMarked on package dev.elide.myna.cli` `out · @NullMarked on package dev.elide.myna.cli` `err · @NullMarked on package dev.elide.myna.cli` Runs `command`; its stderr goes to `err`, merged into stdout when the same. Cite: `dev/elide/myna/cli/Main.CommandRunner.html#run(java.util.List,java.io.PrintStream,java.io.PrintStream)`
Parameters: `command` `List<String>` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
`out` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
`err` `PrintStream` (non-null, implied by @NullMarked on package dev.elide.myna.cli).
