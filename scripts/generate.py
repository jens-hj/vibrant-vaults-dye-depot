"""Generate only the new variants from the pinned MIT-licensed Vibrant Vaults data."""
import json
from pathlib import Path
import re
import shutil
import sys
from zipfile import ZipFile

vaults, depot, destination = sys.argv[1:]
out = Path(destination)
if out.exists():
    shutil.rmtree(out)

with ZipFile(depot) as jar:
    pattern = re.compile(r"assets/dye_depot/models/item/([a-z_]+)_dye.json")
    dyes = sorted(m[1] for path in jar.namelist() if (m := pattern.fullmatch(path)))
    assert len(dyes) == 16, dyes


def write(path, data):
    target = out / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n")


with ZipFile(vaults) as jar:
    for path in sorted(jar.namelist()):
        if not path.endswith(".json"):
            continue
        if path.endswith("/lang/en_us.json"):
            names = json.loads(jar.read(path))
            write(path, {key.replace("purple", dye): value.replace("Purple", dye.title())
                         for key, value in names.items() if ".purple_" in key for dye in dyes})
        elif "/tags/" in path and "purple" not in path:
            # Merge only the new members. Existing members come from the parent mod.
            entries = [v for v in json.loads(jar.read(path))["values"] if "purple" in v]
            if entries:
                write(path, {"values": [v.replace("purple", dye) for v in entries for dye in dyes]})
        elif "purple" in path:
            template = jar.read(path).decode().replace("minecraft:purple_dye", "dye_depot:purple_dye")
            for dye in dyes:
                write(path.replace("purple", dye), json.loads(template.replace("purple", dye)))

    # Let the client derive the sprites from the installed resource pack at reload time.
    sources = [p.removeprefix("assets/create_vibrant_vaults/textures/").removesuffix(".png")
               for p in sorted(jar.namelist()) if "/white/" in p and p.endswith(".png")]
    assert len(sources) == 71, len(sources)
    write("assets/minecraft/atlases/blocks.json", {"sources": [
        {"type": "vibrant_vaults_dye_depot:recolor", "templates": sources}
    ]})
