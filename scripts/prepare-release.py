# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Synchronize release files in a checkout of the protected base revision."""
import re
import subprocess
import sys
import tempfile
from pathlib import Path

import trufflecheck

version = sys.argv[1]
if not re.fullmatch(r'(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)', version):
    raise SystemExit(f'Unsupported release version: {version}')


def update(path, prefix, suffix):
    file = Path(path)
    pattern = re.escape(prefix) + r'\d+\.\d+\.\d+' + re.escape(suffix)
    contents, count = re.subn(pattern, lambda _: prefix + version + suffix, file.read_text())
    if count != 1:
        raise ValueError(f'Expected one version after {prefix!r} in {path}, found {count}')
    file.write_text(contents)


update('pom.xml', '<artifactId>myna</artifactId><version>', '</version>')
update('elide.pkl', 'version = "', '"')
update('src/main/java/dev/elide/myna/model/Seam.java', 'VERSION = "', '";')
update('src/main/java/dev/elide/myna/cli/Main.java', 'myna ', ' — Native Image')
update('src/test/java/dev/elide/myna/CliTest.java', 'assertEquals("', r'\n", run("--version")')
for lock, packages in [('Cargo.lock', ['myna-dyncall', 'myna-values', 'myna-values-fixture']),
                       ('crates/myna-values/fuzz/Cargo.lock', ['myna-values'])]:
    for package in packages:
        update(lock, f'name = "{package}"\nversion = "', '"')

fixtures = {'.': 'examples/buffer.seam', 'views': 'examples/views.seam',
            'constants': 'examples/constants.seam', 'constants-ownership': 'examples/constants_ownership.seam',
            'truffle': 'examples/truffle.seam', 'formats': 'tests/formats/doc.seam'}
with tempfile.TemporaryDirectory() as temp:
    classes = Path(temp, 'classes')
    spec = trufflecheck.PINS["analyzers"]["jspecify"]
    annotations = trufflecheck.fetch(trufflecheck.cache_dir(), spec["url"], spec["sha256"])
    subprocess.run(['javac', '-cp', annotations, '-d', classes, *sorted(Path('src/main/java').rglob('*.java'))], check=True)
    for name, fixture in fixtures.items():
        output = Path(temp, 'generated', name if name != '.' else 'buffer')
        subprocess.run(['java', '-cp', classes, 'dev.elide.myna.cli.Main', 'generate',
                        fixture, '--out', output], check=True)
        golden = Path('tests/golden', name)
        for generated in output.rglob('*'):
            target = golden / generated.relative_to(output)
            if generated.is_file() and target.is_file():
                target.write_bytes(generated.read_bytes())
