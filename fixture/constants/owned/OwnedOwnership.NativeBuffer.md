---
title: "OwnedOwnership.NativeBuffer"
description: "Consumer-owned off-heap bytes."
kind: "interface"
id: "fixture.constants.owned.OwnedOwnership$NativeBuffer"
module: "Myna"
---

# ◇ OwnedOwnership.NativeBuffer

[Myna](../../../index.md) › [fixture.constants.owned](index.md) · Every page: [llms.txt](../../../llms.txt)

Interface in [`fixture.constants.owned`](index.md). Nested in [`OwnedOwnership`](OwnedOwnership.md).

```java
public interface OwnedOwnership.NativeBuffer
```

Consumer-owned off-heap bytes. A successful acquire keeps address/size stable and live until release; writable access must be exclusive, read access must prevent mutation. acquire may throw without acquiring; release must not throw. Views may share an owner. A consumer with an externally guaranteed lifetime may implement these hooks as no-ops.

## Methods

### acquire(boolean)
<a id="acquire(boolean)"></a>`void acquire(boolean writable)`. Acquires stable access to the buffer for a native call. Cite: `fixture/constants/owned/OwnedOwnership.NativeBuffer.html#acquire(boolean)`
Parameters: `writable` `boolean`: `true` when native code may mutate the buffer.

### address()
<a id="address()"></a>`long address()`. Returns the native base address of the buffer. Cite: `fixture/constants/owned/OwnedOwnership.NativeBuffer.html#address()`
Returns `long`: the native base address.

### byteSize()
<a id="byteSize()"></a>`long byteSize()`. Returns the byte length of the buffer. Cite: `fixture/constants/owned/OwnedOwnership.NativeBuffer.html#byteSize()`
Returns `long`: the byte length.

### release(boolean)
<a id="release(boolean)"></a>`void release(boolean writable)`. Releases access acquired by `acquire(boolean)`. Cite: `fixture/constants/owned/OwnedOwnership.NativeBuffer.html#release(boolean)`
Parameters: `writable` `boolean`: `true` when acquired for mutation.
