from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json
import os
import subprocess
from tempfile import TemporaryDirectory
from build_patch import prepare

root = Path(__file__).resolve().parent
cache = root / 'build/dependencies'
cache.mkdir(parents=True, exist_ok=True)
baseline = root.parent / 'Borya_1.21.1_Hotfix6.jar'
output = root.parent / 'Borya_1.21.1_Hotfix7.jar'
sources = root / 'src/main/java'
resources = root / 'src/main/resources'
editor = 'ru/tixyyy/boryaskineditor/'
friend = 'net/donila/friend/'
files = [editor + name + '.java' for name in (
    'BoryaEyePlacement', 'BoryaEyesScreen', 'BoryaSkinEditor', 'BoryaSkinScreen', 'StudioLayout',
)] + [friend + name + '.java' for name in (
    'client/FaceLayer', 'client/BoryaOptions', 'blueprint/Blueprint', 'task/Рыбалка',
    'talk/ContextChat', 'talk/ReplyStyle', 'wheel/Wheel', 'entity/ServerAppearance',
)]

with TemporaryDirectory() as directory:
    classes = Path(directory)
    sourcepath = classes / 'sourcepath'
    sourcepath.mkdir()
    cp = os.pathsep.join(map(str, [baseline, *prepare(cache)]))
    subprocess.run(['java', '-jar', str(cache/'ecj.jar'), '-21', '-nowarn', '-encoding', 'UTF-8',
                    '-proc:none', '-sourcepath', str(sourcepath), '-cp', cp, '-d', str(classes),
                    *(str(sources / name) for name in files)], check=True)
    changes = {file.relative_to(classes).as_posix(): file.read_bytes()
               for file in classes.rglob('*.class')}
    for asset in ('peeper_eyes_tint.png', 'presets/winter.png', 'presets/white.png', 'presets/ginger.png'):
        name = 'assets/mcfriend/textures/entity/' + asset
        changes[name] = (resources / name).read_bytes()
    with ZipFile(baseline) as previous, ZipFile(output, 'w', ZIP_DEFLATED) as result:
        for entry in previous.infolist():
            if entry.filename == 'fabric.mod.json':
                data = json.loads(previous.read(entry))
                data['version'] = '1.0.0+hf7'
                result.writestr(entry.filename, json.dumps(data, ensure_ascii=False, indent=2))
            elif entry.filename in changes:
                result.writestr(entry.filename, changes.pop(entry.filename))
            else:
                result.writestr(entry, previous.read(entry))
        for name, data in changes.items():
            result.writestr(name, data)

with ZipFile(output) as result:
    bad = result.testzip()
    if bad:
        raise RuntimeError(f'Corrupt member: {bad}')
print(output.name)

