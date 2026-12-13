"""Compile updated sources against the original Conversation Focus Hotfix 2 JAR."""
import argparse
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile

from build_patch import prepare

ROOT = Path(__file__).resolve().parent
SOURCES = ROOT / 'src/main/java'
RESOURCES = ROOT / 'src/main/resources'
MANIFEST = ROOT / 'hotfix3-files.txt'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('baseline', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('--cache', type=Path, default=ROOT / 'build/dependencies')
    args = parser.parse_args()
    cache = args.cache.resolve()
    cache.mkdir(parents=True, exist_ok=True)
    classpath = [args.baseline.resolve(), *prepare(cache)]
    files = MANIFEST.read_text(encoding='utf-8').splitlines()

    with TemporaryDirectory() as directory:
        classes = Path(directory)
        empty = classes / 'sourcepath'
        empty.mkdir()
        subprocess.run([
            'java', '-jar', str(cache / 'ecj.jar'), '-21', '-nowarn', '-encoding', 'UTF-8', '-proc:none', '-sourcepath', str(empty),
            '-cp', os.pathsep.join(map(str, classpath)), '-d', str(classes),
            *[str(SOURCES / name) for name in files if name.endswith('.java')],
        ], check=True)
        changes = {file.relative_to(classes).as_posix(): file.read_bytes()
                   for file in classes.rglob('*.class')}
        changes.update({name: (RESOURCES / name).read_bytes()
                        for name in files if not name.endswith('.java')})
        args.output.parent.mkdir(parents=True, exist_ok=True)
        with ZipFile(args.baseline) as old, ZipFile(args.output, 'w', ZIP_DEFLATED) as new:
            for entry in old.infolist():
                replacement = changes.pop(entry.filename, None)
                new.writestr(entry, old.read(entry) if replacement is None else replacement)
            for name, data in sorted(changes.items()):
                new.writestr(name, data)
        with ZipFile(args.output) as result:
            if result.testzip() is not None:
                raise ValueError('Invalid output JAR')


if __name__ == '__main__':
    main()
