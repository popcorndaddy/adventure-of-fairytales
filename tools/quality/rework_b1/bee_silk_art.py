"""Bee Silk (the Spider Bee's web, rework batch 1): vanilla's cobweb recoloured to pale honey silk.
Reads the vanilla 1.20.1 texture from a sparse clone of InventivetalentDev/minecraft-assets (never copied into the repo).
  python3 tools/quality/rework_b1/bee_silk_art.py [--write]   (preview always goes to .preview/rework_b1/)"""
import sys
from pathlib import Path
from PIL import Image
ROOT = Path(__file__).resolve().parents[3]
VAN = Path("/home/user/ref/mcassets/assets/minecraft/textures/block/cobweb.png")
MAP = {(255, 255, 255): (255, 238, 178), (228, 233, 233): (240, 212, 136), (196, 206, 210): (206, 164, 88)}

def silk():
    im = Image.open(VAN).convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a and (r, g, b) in MAP: px[x, y] = MAP[(r, g, b)] + (a,)
    return im

if __name__ == "__main__":
    im = silk()
    out = ROOT / ".preview/rework_b1"; out.mkdir(parents=True, exist_ok=True)
    im.resize((128, 128), Image.NEAREST).save(out / "bee_silk_x8.png")
    if "--write" in sys.argv:
        im.save(ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/block/bee_silk.png")
        print("wrote bee_silk.png")
