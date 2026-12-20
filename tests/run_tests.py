#!/usr/bin/env python3
"""Compile production and mission code, then run headless regression tests."""
import argparse
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
options = parser.add_mutually_exclusive_group(required=True)
options.add_argument('--core', type=Path)
options.add_argument('--classpath')
parser.add_argument('--package', action='store_true', help='Rebuild production JAR only after all tests pass')
args = parser.parse_args()
classpath = args.classpath or os.pathsep.join(str(p.resolve()) for p in sorted(args.core.glob('*.jar')))
if not classpath:
    parser.error('No dependency JARs found')
with tempfile.TemporaryDirectory(prefix='pathmaker-tests-') as temporary:
    classes = Path(temporary) / 'classes'
    classes.mkdir()
    sources = sorted(root.glob('src/**/*.java')) + sorted(root.glob('data/missions/**/*.java'))
    subprocess.run(['javac', '--release', '8', '-cp', classpath, '-d', str(classes), *map(str, sources)], check=True)
    print(f'PASS compilation ({len(sources)} source files)', flush=True)
    # The minimal development handoff lacks the game JSON JAR, required by
    # reflection over MissileAPI. Use a test-only type when it is absent.
    has_json = any(
        zipfile.is_zipfile(entry) and 'org/json/JSONObject.class' in zipfile.ZipFile(entry).namelist()
        for entry in classpath.split(os.pathsep)
    )
    if not has_json:
        stub = root / 'tests/fixtures/api-stubs/org/json/JSONObject.java'
        subprocess.run(['javac', '--release', '8', '-d', str(classes), str(stub)], check=True)
        print('Test-only JSON type stub (no JSON behavior exercised)', flush=True)
    test_sources = sorted((root / 'tests').glob('*Test.java'))
    test_cp = os.pathsep.join([str(classes), classpath])
    subprocess.run(['javac', '--release', '8', '-cp', test_cp, '-d', str(classes), *map(str, test_sources)], check=True)
    for test in test_sources:
        subprocess.run(['java', '-cp', test_cp, test.stem], check=True)
    production_classes = {p.relative_to(classes).as_posix(): p.read_bytes() for p in classes.rglob('*.class')
                          if p.relative_to(classes).as_posix().startswith('pathmaker/')}
    jar = root / 'jars/pathmaker.jar'
    if args.package:
        staged = jar.with_suffix('.jar.tmp')
        with zipfile.ZipFile(staged, 'w', compression=zipfile.ZIP_DEFLATED) as archive:
            archive.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\n\r\n')
            for name, contents in sorted(production_classes.items()):
                archive.writestr(name, contents)
        with zipfile.ZipFile(staged) as archive:
            assert archive.testzip() is None
            assert {n for n in archive.namelist() if n.endswith('.class')} == set(production_classes)
            assert all(archive.read(n) == contents for n, contents in production_classes.items())
        staged.replace(jar)
        print(f'PASS clean package ({len(production_classes)} production classes, no tests or game libraries)')
    with zipfile.ZipFile(jar) as archive:
        assert archive.testzip() is None, 'Corrupt mod JAR'
        assert {n for n in archive.namelist() if n.endswith('.class')} == set(production_classes), 'JAR class inventory mismatch'
        assert all(archive.read(n) == contents for n, contents in production_classes.items()), 'JAR differs from clean compile; run with --package'
    print('PASS JAR integrity, class inventory and bytecode equivalence')
