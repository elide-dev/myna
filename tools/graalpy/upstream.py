# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Run with the smoke host, passing this script and an isolated GraalPy checkout."""
import importlib
from pathlib import Path
import os
import subprocess
import sys
import sysconfig
import tempfile
import unittest

root = Path(sys.argv[1]).resolve() / "graalpython"
sys.path.insert(0, str(root / "com.oracle.graal.python.test/src"))
import tests

# Embedded engines don't have a standalone GraalPy launcher for setuptools.
# Substitute only the C compilation step, leaving upstream test bodies intact.
scratch = tempfile.TemporaryDirectory()
tests.DIR = Path(scratch.name)


def compile_c(self, name, check_duplicate_name=True):
    source = tests.DIR / f"{name}.c"
    obj = tests.DIR / (Path(name).name + sysconfig.get_config_var("EXT_SUFFIX"))
    linker = ["-bundle", "-undefined", "dynamic_lookup"] if sys.platform == "darwin" else ["-shared"]
    subprocess.run([os.environ["CC"], *linker, "-fPIC", "-O2", "-DGRAALPY_ENABLE_TESTING_CAPI=1",
                    "-I", sysconfig.get_path("include"), str(source), "-o", str(obj)], check=True)
    importlib.invalidate_caches()
    return str(tests.DIR)


tests.ccompile = compile_c
if sys.argv[2] == "cpyext":
    names = ["tests.cpyext.test_" + name for name in sys.argv[3:]]
    suite = unittest.defaultTestLoader.loadTestsFromNames(names)
    result = unittest.TextTestRunner().run(suite)
    if not result.wasSuccessful() or not result.testsRun:
        raise RuntimeError("cpyext failed")
else:
    # Each upstream benchmark builds a different extension with the same name.
    # Run each in its own process so the module cache cannot select the wrong one.
    benchmark = root / "com.oracle.graal.python.benchmarks/python/micro" / (sys.argv[2] + ".py")
    scope = {"ccompile": lambda name, code: tests.compile_module_from_string(code, name)}
    exec(compile(benchmark.read_text(), str(benchmark), "exec"), scope)
    scope["__benchmark__"]()
    print(benchmark.name, "completed")
