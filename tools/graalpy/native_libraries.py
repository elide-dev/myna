# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Exercise GraalPy's native POSIX and compression invokers in the embedded host."""
import bz2
import lzma
import os
import tempfile
import zlib

data = bytes(range(256)) * 30
for codec in (zlib, bz2, lzma):
    if codec.decompress(codec.compress(data)) != data:
        raise AssertionError(codec.__name__)
with tempfile.TemporaryDirectory() as directory:
    path = os.path.join(directory, "payload")
    fd = os.open(path, os.O_CREAT | os.O_EXCL | os.O_RDWR, 0o600)
    try:
        if os.write(fd, data) != len(data) or os.fstat(fd).st_size != len(data):
            raise AssertionError("write or fstat")
        os.lseek(fd, 0, os.SEEK_SET)
        if os.read(fd, len(data)) != data:
            raise AssertionError("read")
    finally:
        os.close(fd)
    os.unlink(path)
print("GraalPy native libraries passed")
