"""Build the standalone Minigames and Litematica add-ons for Borya Hotfix 8."""
from pathlib import Path
import os
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parent
FABRIC = ROOT.parent / "Fabric_1.21.1"
sys.path.insert(0, str(FABRIC / "src"))
from build_patch import prepare

ADDONS = {
    "Minigames": "mcfriend_minigames_addon",
    "Litematica": "mcfriend_litematica_bridge",
}


def main():
    baseline = FABRIC / "Borya_1.21.1_Hotfix8.jar"
    if not baseline.is_file():
        subprocess.run([sys.executable, str(FABRIC / "src" / "build_hotfix8.py")], check=True)

    cache = FABRIC / "src" / "build" / "dependencies"
    cache.mkdir(parents=True, exist_ok=True)
    classpath = os.pathsep.join(map(str, [baseline, *prepare(cache)]))
    for folder, mod in ADDONS.items():
        source = ROOT / folder / "src"
        output = source.parent / (mod + ".jar")
        with TemporaryDirectory() as temp:
            classes = Path(temp) / "classes"
            sourcepath = Path(temp) / "sourcepath"
            classes.mkdir()
            sourcepath.mkdir()
            subprocess.run([
                "java", "-jar", str(cache / "ecj.jar"), "-21", "-encoding", "UTF-8", "-nowarn",
                "-proc:none", "-sourcepath", str(sourcepath), "-cp", classpath, "-d", str(classes),
                *map(str, sorted(source.rglob("*.java"))),
            ], check=True)
            with ZipFile(output, "w", ZIP_DEFLATED) as jar:
                for file in sorted(classes.rglob("*.class")):
                    jar.write(file, file.relative_to(classes).as_posix())
                for file in sorted(source.glob("*.json")):
                    jar.write(file, file.name)
        with ZipFile(output) as jar:
            if jar.testzip() is not None:
                raise RuntimeError(f"Broken JAR: {output}")
        print(output.name)


if __name__ == "__main__":
    main()

