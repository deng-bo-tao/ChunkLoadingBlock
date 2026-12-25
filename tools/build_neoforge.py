"""Build the NeoForge 1.21.1 Chunk Loading Block jar (direct javac + zip).

Usage: python tools/build_neoforge.py 1.21.1
"""
from __future__ import annotations

import json
import os
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BUILD = Path(os.environ.get("CLB_BUILD", r"E:\mc\chunkloadingblock_build"))
JDK_HOME = Path(os.environ.get("JDK_HOME", r"E:\mc\_jdk\jdk-21.0.13.1+2"))
MC_LIBRARIES = Path(os.environ.get("MC_LIBRARIES", r"E:\mc\.minecraft\libraries"))
MC_NAMED_121 = Path(os.environ.get("MC_NAMED_JAR", r"E:\mc\_mc_named.jar"))
NF_VERSION_JSON = Path(os.environ.get(
    "NF_VERSION_JSON",
    r"E:\mc\.minecraft\versions\1.21.1-NeoForge_21.1.268\1.21.1-NeoForge_21.1.268.json",
))
VERSION = "1.0.2"
MOD_ID = "chunkloadingblock"


def run(cmd):
    print(">>", " ".join(str(x) for x in cmd[:8]), "...")
    r = subprocess.run(cmd)
    if r.returncode != 0:
        raise SystemExit(f"command failed: {r.returncode}")


def classpath():
    jars = []
    version = json.loads(NF_VERSION_JSON.read_text(encoding="utf-8"))
    for library in version.get("libraries", []):
        path = library.get("downloads", {}).get("artifact", {}).get("path")
        if path:
            jars.append(str(MC_LIBRARIES / path))
    jars.append(str(MC_LIBRARIES / "net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar"))
    jars.append(str(MC_LIBRARIES / "net/neoforged/neoforge/21.1.268/neoforge-21.1.268-client.jar"))
    jars.append(str(MC_NAMED_121))
    loader = sorted((MC_LIBRARIES / "net/fabricmc/fabric-loader").glob("*/*.jar"))
    if loader:
        jars.append(str(loader[-1]))
    out, seen = [], set()
    for j in jars:
        if j not in seen and Path(j).exists():
            seen.add(j)
            out.append(j)
    return ";".join(out)


def main():
    if len(sys.argv) != 2 or sys.argv[1] != "1.21.1":
        raise SystemExit("usage: build_neoforge.py 1.21.1")
    target = "1.21.1"
    platform = ROOT / "platforms" / f"neoforge-{target}"
    work = BUILD / f"neoforge-{target}"
    src = work / "java-src"
    classes = work / "classes"
    if src.exists():
        shutil.rmtree(src)
    if classes.exists():
        shutil.rmtree(classes)
    shutil.copytree(ROOT / "common" / "src" / "main" / "java", src / "common")
    shutil.copytree(ROOT / f"mc-{target}" / "src" / "main" / "java", src / "mc")
    shutil.copytree(platform / "src" / "main" / "java", src / "platform")
    classes.mkdir(parents=True)

    sources = [str(p) for p in sorted(src.rglob("*.java"))]
    argfile = work / "javac-args.txt"
    args = ["-encoding", "UTF-8", "-proc:none", "--release", "21", "-cp", classpath(),
            "-d", str(classes)] + sources
    argfile.write_text("\n".join(args) + "\n", encoding="ascii")
    run([str(JDK_HOME / "bin" / "javac.exe"), f"@{argfile}"])

    release_dir = ROOT / "release"
    release_dir.mkdir(exist_ok=True)
    artifact = release_dir / f"{MOD_ID}-neoforge-{target}-{VERSION}.jar"
    resources = [ROOT / f"mc-{target}" / "src" / "main" / "resources", platform / "src" / "main" / "resources"]
    manifest = ("Manifest-Version: 1.0\r\n"
                f"Implementation-Title: {MOD_ID}\r\n"
                f"Implementation-Version: {VERSION}\r\n\r\n")
    with zipfile.ZipFile(artifact, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        z.writestr("META-INF/MANIFEST.MF", manifest.encode("utf-8"))
        for p in sorted(classes.rglob("*")):
            if p.is_file():
                z.write(p, p.relative_to(classes).as_posix())
        for res in resources:
            for p in sorted(res.rglob("*")):
                if p.is_file():
                    z.write(p, p.relative_to(res).as_posix())
    with zipfile.ZipFile(artifact) as z:
        bad = z.testzip()
        if bad:
            raise SystemExit("corrupt entry: " + bad)
        names = z.namelist()
        required = {"META-INF/neoforge.mods.toml", "fabric.mod.json" if False else "data/chunkloadingblock/recipe/chunk_loading_block.json",
                    "assets/chunkloadingblock/textures/block/chunk_loading_block.png"}
        if not required.issubset(set(names)):
            raise SystemExit("missing " + str(required - set(names)))
        for lang in ("en_us.json", "zh_cn.json"):
            json.loads(z.read(f"assets/{MOD_ID}/lang/{lang}").decode("utf-8"))
        print("jar:", artifact)
        print("entries:", len(names), "size:", artifact.stat().st_size)


if __name__ == "__main__":
    main()
