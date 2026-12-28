"""The Wraith ritual's hooded spirits: robe, ragged hem, hood and face, recoloured from vanilla's light grey wool in pale
soul blues (the colour of vanilla's soul fire), so they match the game's own cloth. Writes into the mod and a preview.
Usage: python3 spirit_art.py VANILLA_TEXTURES [--write]"""
import os, sys
import numpy as np
from PIL import Image

V = sys.argv[1]
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "..", "mysticalbees-mod/res/assets/mysticalbees/textures/block")
SOUL = [(38, 66, 84), (60, 104, 122), (92, 150, 166), (136, 198, 210), (186, 232, 238), (226, 250, 252)]

wool = np.asarray(Image.open(os.path.join(V, "block/light_gray_wool.png")).convert("RGBA"), np.float32)
L = wool[..., :3] @ np.array([.299, .587, .114])
t = np.clip((L - L.min()) / max(1, L.max() - L.min()), 0, .999)

def ramp(lo=0, hi=len(SOUL)):
    idx = (lo + t * (hi - lo)).astype(int)
    out = np.zeros((16, 16, 4), np.float32); out[..., :3] = np.array(SOUL, np.float32)[idx]; out[..., 3] = 255
    return out

robe = ramp(1, 5)
for y in range(16):                       # the robe is a touch darker toward its folds' shadow at the bottom
    robe[y, :, :3] *= 1 - 0.18 * y / 15

hem = robe.copy()                         # the hem's ragged edge, cut in the top 8 rows that the lower robe shows
edge = [7, 5, 6, 7, 4, 6, 7, 5, 7, 6, 4, 7, 5, 6, 7, 5]
for x, e in enumerate(edge):
    hem[e + 1:, x, 3] = 0
    hem[e, x, :3] *= 0.8

hood = ramp(2, 6)
face = hood.copy()
for y in range(3, 15):                    # the hood's opening: dark inside, darkest at its back
    for x in range(3, 13):
        if (x in (3, 12) and y in (3, 14)): continue
        d = min(x - 3, 12 - x, y - 3) / 4
        face[y, x, :3] = np.array((10, 16, 24)) * (1 + 0.6 * (1 - min(1, d)))
for (x, y) in ((5, 8), (6, 8), (9, 8), (10, 8)):   # two soul-blue eyes, with a faint ring of light under them
    face[y, x, :3] = (150, 244, 255)
    face[y + 1, x, :3] = (40, 96, 112)

names = {"shrine_spirit_robe": robe, "shrine_spirit_hem": hem, "shrine_spirit_hood": hood, "shrine_spirit_face": face}
if "--write" in sys.argv:
    for n, a in names.items(): Image.fromarray(a.astype(np.uint8)).save(os.path.join(OUT, n + ".png"))
sheet = Image.new("RGBA", (4 * 16 * 12 + 30, 16 * 12 + 10), (40, 44, 52, 255))
for i, (n, a) in enumerate(names.items()):
    sheet.alpha_composite(Image.fromarray(a.astype(np.uint8)).resize((192, 192), Image.NEAREST), (5 + i * 200, 5))
sheet.save(os.path.join(HERE, "..", "..", "..", ".preview", "spirit_textures.png")); print("ok")
