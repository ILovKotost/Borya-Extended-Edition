"""Build Borya for Minecraft 1.21.1 from its Java sources and resources."""

from pathlib import Path
import os
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile

from build_patch import MAVEN, fetch, prepare


ROOT = Path(__file__).resolve().parent
CACHE = ROOT / "build/dependencies"
SOURCES = ROOT / "src/main/java"
RESOURCES = ROOT / "src/main/resources"
OUTPUT = ROOT.parent / "Borya_1.21.1_Hotfix10_SourceBuild.jar"


def main():
    CACHE.mkdir(parents=True, exist_ok=True)
    classpath = prepare(CACHE)
    glfw = CACHE / "lwjgl-glfw-3.3.3.jar"
    fetch(glfw, MAVEN + "org/lwjgl/lwjgl-glfw/3.3.3/lwjgl-glfw-3.3.3.jar")
    jlayer = CACHE / "jlayer-1.0.1.4.jar"
    fetch(jlayer, MAVEN + "com/googlecode/soundlibs/jlayer/1.0.1.4/jlayer-1.0.1.4.jar",
          "b8df07ad72b482f7d6e6dee7fed669385e8dd92f")

    with TemporaryDirectory(dir=CACHE.parent) as directory:
        work = Path(directory)
        classes = work / "classes"
        compiler_args = work / "compiler.args"
        paths = os.pathsep.join(map(str, [*classpath, glfw, jlayer]))
        compiler_args.write_text("\n".join([
            "-21", "-encoding", "UTF-8", "-nowarn", "-proc:none",
            "-cp", f'"{paths}"', "-d", f'"{classes}"',
            *(f'"{source}"' for source in sorted(SOURCES.rglob("*.java"))),
        ]), encoding="utf-8")
        subprocess.run(["java", "-Dfile.encoding=UTF-8", "-jar", str(CACHE / "ecj.jar"),
                        "@" + str(compiler_args)], check=True)

        artifact = work / OUTPUT.name
        with ZipFile(artifact, "w", ZIP_DEFLATED) as jar:
            for root in (classes, RESOURCES):
                for file in sorted(root.rglob("*")):
                    if file.is_file():
                        jar.write(file, file.relative_to(root).as_posix())
            jar.write(jlayer, "META-INF/jars/" + jlayer.name)
        with ZipFile(artifact) as jar:
            invalid = jar.testzip()
            if invalid is not None:
                raise RuntimeError(f"Invalid member: {invalid}")
        artifact.replace(OUTPUT)
    print(OUTPUT.name)


if __name__ == "__main__":
    main()

