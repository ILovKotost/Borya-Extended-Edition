"""Build Borya Hotfix 4 on top of the supplied Fabric 1.21.1 Hotfix 3 JAR."""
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
MANIFEST = ROOT / 'hotfix4-files.txt'
DEFAULT_BASELINE = ROOT.parent / 'Borya_1.21.1_Hotfix3.jar'
DEFAULT_OUTPUT = ROOT.parent / 'Borya_1.21.1_Hotfix4.jar'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--baseline', type=Path, default=DEFAULT_BASELINE)
    parser.add_argument('--output', type=Path, default=DEFAULT_OUTPUT)
    parser.add_argument('--cache', type=Path, default=ROOT / 'build/dependencies')
    args = parser.parse_args()

    baseline = args.baseline.resolve()
    output = args.output.resolve()
    if not baseline.is_file():
        raise FileNotFoundError(f'Baseline JAR not found: {baseline}')

    cache = args.cache.resolve()
    cache.mkdir(parents=True, exist_ok=True)
    classpath = [baseline, *prepare(cache)]
    files = [line.strip() for line in MANIFEST.read_text(encoding='utf-8').splitlines()
             if line.strip() and not line.lstrip().startswith('#')]

    missing = [name for name in files if name.endswith('.java') and not (SOURCES / name).is_file()]
    missing += [name for name in files if not name.endswith('.java') and not (RESOURCES / name).is_file()]
    if missing:
        raise FileNotFoundError('Missing manifest entries: ' + ', '.join(missing))

    output.parent.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory() as directory:
        classes = Path(directory)
        empty_sourcepath = classes / 'sourcepath'
        empty_sourcepath.mkdir()
        java_sources = [str(SOURCES / name) for name in files if name.endswith('.java')]
        subprocess.run([
            'java', '-jar', str(cache / 'ecj.jar'), '-21', '-nowarn', '-encoding', 'UTF-8',
            '-proc:none', '-sourcepath', str(empty_sourcepath),
            '-cp', os.pathsep.join(map(str, classpath)), '-d', str(classes), *java_sources,
        ], check=True)

        changes = {file.relative_to(classes).as_posix(): file.read_bytes()
                   for file in classes.rglob('*.class')}
        if not changes:
            raise RuntimeError('Compiler produced no class files')
        changes.update({name: (RESOURCES / name).read_bytes()
                        for name in files if not name.endswith('.java')})

        with ZipFile(baseline) as old, ZipFile(output, 'w', ZIP_DEFLATED) as new:
            for entry in old.infolist():
                replacement = changes.pop(entry.filename, None)
                new.writestr(entry, old.read(entry) if replacement is None else replacement)
            for name, data in sorted(changes.items()):
                new.writestr(name, data)

    with ZipFile(output) as result:
        if result.testzip() is not None:
            raise ValueError('Output JAR failed ZIP integrity check')
        required = (
            'net/donila/friend/talk/AiTextSanitizer.class',
            'net/donila/friend/client/CosmeticLayer.class',
            'ru/tixyyy/boryaskineditor/BoryaEyeTextures.class',
            'assets/minecraft/models/item/fishing_rod.json',
        )
        missing_output = [name for name in required if name not in result.namelist()]
        if missing_output:
            raise RuntimeError('Output JAR is missing: ' + ', '.join(missing_output))

    print(output)


if __name__ == '__main__':
    main()
