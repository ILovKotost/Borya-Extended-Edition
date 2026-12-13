#!/usr/bin/env python3
"""Build the patched Fabric JAR with Java 21 and Python 3."""
import argparse
import hashlib
import json
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import os
import subprocess
from tempfile import TemporaryDirectory
from urllib.request import urlopen
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parent
MAVEN = 'https://repo.maven.apache.org/maven2/'
FABRIC = 'https://maven.fabricmc.net/'
VERSION = '1.21.1'
SOURCES = (
    'task/Инструменты.java',
    'task/Observations.java',
    'task/DanceStyle.java',
    'task/PortalCompanion.java',
    'task/CompanionRecall.java',
    'entity/OwnLoading.java',
    'task/SecondHome.java',
    'mixin/BlockItemPlacing.java',
    'task/Уход.java',
    'client/BubbleHud.java',
    'McFriend.java',
    'blueprint/Blueprint.java',
    'blueprint/Construction.java',
    'client/McFriendClient.java',
    'client/BlueprintScreen.java',
    'client/BlueprintExport.java',
    'client/mixin/LitematicaBlueprint.java',
    'debug/SkillsCommand.java',
    'debug/PlayerTrace.java',
    'debug/VillagerInBed.java',
    'debug/HomePlots.java',
    'debug/Replay.java',
    'client/КамераПовтора.java',
    'talk/TalkCommand.java',
    'talk/Talk.java',
    'task/Sleep.java',
    'task/СоннаяПасхалка.java',
    'skills/SkillNetwork.java',
    'debug/BoryaCommand.java',
    'debug/PersonalCompanionCommand.java',
    'entity/Появление.java',
    'entity/BoryaEntity.java',
    'okno/ОкноБориСервер.java',
    'entity/WalkerEntity.java',
    'entity/Steering.java',
    'client/BoryaOptions.java',
    'client/WardrobeGuide.java',
    'client/BoryaUi.java',
    'client/mixin/WardrobeButton.java',
    'client/mixin/WardrobeBackground.java',
    'client/BoryaModel.java',
    'client/BoryaRenderer.java',
    'client/skills/SkillsScreen.java',
    'client/skills/UpdateCake.java',
    'client/skills/ActivityScreen.java',
    'client/skills/MineScreen.java',
    'client/skills/FightScreen.java',
    'client/skills/BranchScreen.java',
    'move/Router.java',
    'move/Snapshot.java',
    'move/Surface.java',
    'talk/ContextMind.java',
    'talk/ContextChat.java',
    'talk/AiDialogues.java',
    'task/Кирка.java',
    'task/Рыбалка.java',
    'task/Поесть.java',
    'task/Лодка.java',
    'task/Лишнее.java',
    'task/РудаВСундук.java',
    'task/ПойдёмПокажу.java',
    'task/МоментыБори.java',
    'wheel/Wheel.java',
    'wheel/WheelAsk.java',
    'wheel/WheelPetting.java',
    'skills/BoryaProgress.java',
    'skills/WorldSkills.java',
    'entity/BoryaBag.java',
    'entity/МешокБори.java',
    'client/BoryaBagScreen.java',
    'client/skills/Branches.java',
    'task/Tasks.java',
    'task/CompanionCare.java',
    'task/Замурован.java',
    'task/РемонтДома.java',
    'mixin/CreeperRepair.java',
    'mixin/CreeperAvoidsBorya.java',
    'task/ПроситсяДнём.java',
    'task/ПроситсяВШахту.java',
    'task/Fight.java',
    'task/ПокаТебяНет.java',
    'task/БезДома.java',
    'task/СвояШахта.java',
    'task/Садовничество.java',
    'skills/MineProgress.java',
    'task/Follow.java',
    'task/ДелаетВещи.java',
    'task/Печка.java',
    'task/Добывает.java',
    'task/ПодЗемлёй.java',
    'home/HomeMemory.java',
    'home/BoryaBed.java',
    'task/Находки.java',
    'task/СамВШахту.java',
)


def read_json(url):
    with urlopen(url, timeout=60) as response:
        return json.load(response)


def fetch(path, url, sha1=None):
    if path.is_file() and (sha1 is None or hashlib.sha1(path.read_bytes()).hexdigest() == sha1):
        return
    with urlopen(url, timeout=60) as response:
        data = response.read()
    if sha1 is not None and hashlib.sha1(data).hexdigest() != sha1:
        raise ValueError(f'Invalid checksum for {path.name}')
    path.write_bytes(data)


def prepare(cache):
    version_file = cache / 'minecraft.json'
    if not version_file.exists():
        manifest = read_json('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json')
        url = next(entry['url'] for entry in manifest['versions'] if entry['id'] == VERSION)
        version_file.write_text(json.dumps(read_json(url)), encoding='utf-8')

    metadata = json.loads(version_file.read_text(encoding='utf-8'))
    downloads = [
        ('ecj.jar', MAVEN + 'org/eclipse/jdt/ecj/3.41.0/ecj-3.41.0.jar', None),
        ('intermediary.jar', FABRIC + f'net/fabricmc/intermediary/{VERSION}/intermediary-{VERSION}-v2.jar', None),
        ('tiny-remapper.jar', FABRIC + 'net/fabricmc/tiny-remapper/0.11.1/tiny-remapper-0.11.1-fat.jar', None),
        ('sponge-mixin.jar', FABRIC + 'net/fabricmc/sponge-mixin/0.15.5+mixin.0.8.7/sponge-mixin-0.15.5+mixin.0.8.7.jar', None),
        ('fabric-loader.jar', FABRIC + 'net/fabricmc/fabric-loader/0.16.14/fabric-loader-0.16.14.jar', None),
        ('fabric-api.jar', FABRIC + f'net/fabricmc/fabric-api/fabric-api/0.116.6+{VERSION}/fabric-api-0.116.6+{VERSION}.jar', None),
    ]
    for kind in ('client', 'server'):
        entry = metadata['downloads'][kind]
        downloads.append((f'minecraft-{kind}.jar', entry['url'], entry['sha1']))
    with ThreadPoolExecutor(max_workers=6) as workers:
        list(workers.map(lambda job: fetch(cache / job[0], job[1], job[2]), downloads))

    mapped = cache / 'minecraft-intermediary.jar'
    if not mapped.is_file():
        mapping = cache / 'intermediary.tiny'
        with ZipFile(cache / 'intermediary.jar') as archive:
            mapping.write_bytes(archive.read('mappings/mappings.tiny'))
        temporary = cache / 'minecraft-intermediary-tmp.jar'
        subprocess.run(['java', '-Xmx2g', '-jar', str(cache / 'tiny-remapper.jar'),
                        str(cache / 'minecraft-client.jar'), str(temporary), str(mapping),
                        'official', 'intermediary'], check=True)
        temporary.replace(mapped)

    libraries = cache / 'libs'
    libraries.mkdir(exist_ok=True)
    for name, prefix in (('minecraft-server.jar', 'META-INF/libraries/'), ('fabric-api.jar', 'META-INF/jars/')):
        with ZipFile(cache / name) as archive:
            for entry in archive.namelist():
                if entry.startswith(prefix) and entry.endswith('.jar'):
                    (libraries / entry.rsplit('/', 1)[-1]).write_bytes(archive.read(entry))
    for entry in metadata['libraries']:
        if entry['name'].startswith(('org.lwjgl:lwjgl:', 'org.lwjgl:lwjgl-opengl:')) and 'natives' not in entry['name']:
            item = entry['downloads']['artifact']
            fetch(libraries / item['path'].rsplit('/', 1)[-1], item['url'], item['sha1'])
    tools = os.pathsep.join(map(str, [cache / 'fabric-loader.jar', cache / 'tiny-remapper.jar']))
    widened = cache / 'compile-access.jar'
    with TemporaryDirectory(dir=cache) as directory:
        subprocess.run(['java', '-jar', str(cache / 'ecj.jar'), '-21', '-proc:none',
                        '-cp', tools, '-d', directory, str(ROOT / 'WidenForCompile.java')], check=True)
        subprocess.run(['java', '-cp', directory + os.pathsep + tools, 'WidenForCompile',
                        str(mapped), str(next(libraries.glob('fabric-transitive-access-wideners*.jar'))),
                        str(widened)], check=True)
    litematica = cache / 'litematica-check.jar'
    malilib = cache / 'malilib-check.jar'
    fetch(litematica, 'https://api.modrinth.com/maven/maven/modrinth/bEpr0Arc/o7i8oi1Z/bEpr0Arc-o7i8oi1Z.jar',
          'efce2dd7118b1e61c8aa461bd8cc9902907dd863')
    fetch(malilib, 'https://api.modrinth.com/maven/maven/modrinth/GcWjdA9I/C99LEy6r/GcWjdA9I-C99LEy6r.jar',
          'e2699ef71618c54fc03c6c8b28e336603596dcef')
    return [litematica, malilib, widened, mapped, cache / 'fabric-loader.jar', cache / 'sponge-mixin.jar', *sorted(libraries.glob('*.jar'))]


def assemble(original, classes, resources, output):
    changes = {file.relative_to(classes).as_posix(): file for file in classes.rglob('*.class')}
    if not changes:
        raise ValueError('No replacement classes')
    assets = {file.relative_to(resources).as_posix(): file for file in resources.rglob('*') if file.is_file()}
    with ZipFile(original) as source, ZipFile(output, 'w', ZIP_DEFLATED) as target:
        for entry in source.infolist():
            if entry.is_dir() or entry.filename.endswith('.class'):
                replacement = changes.pop(entry.filename, None)
                target.writestr(entry, replacement.read_bytes() if replacement else source.read(entry))
            elif entry.filename in assets:
                target.writestr(entry, assets.pop(entry.filename).read_bytes())
        for name, path in sorted({**changes, **assets}.items()):
            target.writestr(name, path.read_bytes())
    with ZipFile(output) as target:
        if target.testzip() is not None:
            raise ValueError('Invalid output JAR')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--cache', type=Path, default=ROOT / 'build' / 'dependencies')
    args = parser.parse_args()
    cache = args.cache.resolve()
    cache.mkdir(parents=True, exist_ok=True)
    classpath = prepare(cache)
    original = ROOT / 'original' / 'mcfriend.jar'
    sources = ROOT / 'src' / 'main' / 'java' / 'net' / 'donila' / 'friend'
    build = ROOT / 'build'
    build.mkdir(exist_ok=True)
    output = build / 'McFriend_1.0.0_mine_patch.jar'
    with TemporaryDirectory(dir=build) as directory:
        classes = Path(directory)
        subprocess.run(
            ['java', '-jar', str(cache / 'ecj.jar'), '-21', '-encoding', 'UTF-8', '-proc:none', '-nowarn',
             '-cp', os.pathsep.join(map(str, [original, *classpath])), '-d', str(classes),
             *[str(sources / name) for name in SOURCES]], check=True)
        assemble(original, classes, ROOT / 'src' / 'main' / 'resources', output)
    print(output)


if __name__ == '__main__':
    main()
