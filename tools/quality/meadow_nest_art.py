"""The Meadow Nest's block textures, drawn as 16x16 pixel grids (one character per pixel). It follows the layered
straw look of vanilla's bee nest and Productive Bees' nests, so players read it as a nest at once, in paler meadow
straw with green grass strands and small white and lavender flowers woven into one band as its mark (lavender to match the bee, owner's pick 20 Dec).

    python3 tools/quality/meadow_nest_art.py        # writes front, side, top and bottom, and a review preview
"""
from __future__ import annotations

from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/block"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")
VAN = ROOT.parent / "ref/mcassets/assets/minecraft/textures/block"

PAL = {
    "a": "#fff1b8", "b": "#f3d77e", "c": "#ddb665", "d": "#c6964a", "e": "#9e7037", "f": "#7b532a",
    "G": "#93c25a", "g": "#6b9a3e",                  # grass strands
    "p": "#fffdf5", "o": "#d6c8e2",                  # flowers: white petal and its shade
    "P": "#a47ed8", "Q": "#77559f", "y": "#f8c92e",  # lavender petal (the bee's colour), its shade, yellow centre
    "h": "#6a4524", "H": "#3f2715",                  # entrance holes
    "w": "#b39467", "v": "#9a7c56", "k": "#6f553b",  # weathered base band
    ".": None,
}

SIDE = [
    "aabbaaaaaabbbaaa",
    "abbbbaaaabbbbbba",
    "cccccbbbccdccccd",
    "effffeeeffeeeeff",
    "bbbaaaabbbbbbbbb",
    "ccGcbbbbccccGbbc",
    "dddGcccccddcGbcd",
    "fffeeeefffffffff",
    "ccPcbccpcbccPcbc",
    "cPyPGcpypGcPyPGc",
    "ddQdgddodgddQdgd",
    "ffffffffffffffff",
    "dddGddddddddcccd",
    "wvvwwwvvvwGwwwww",
    "vvwvvvvvwvvvvvvv",
    "kkkkkkkkkkkkkkkk",
]
HOLE = ["..hhh.", ".hHHHh", "hHHHHh", ".hhhh."]
TOP = [
    "ffeffeeffffeefff",
    "fbbbbcbbbcbbbbbf",
    "fbaaabaaabaaaabe",
    "fbafeefffeefabbf",
    "fbaebbbbbbbbebcf",
    "ebaebaaaaaabfabe",
    "fcbebafPPfabfabf",
    "fbafbaPyyPabebbf",
    "fbafbaQyyQabebcf",
    "ebaebafQQfabfabe",
    "fcbebaaaaaabeabf",
    "fbaebbbbbbbbebbf",
    "fbafeeffeeffabcf",
    "fbaaaabaaabaaabf",
    "fbbbcbbbbcbbbbbf",
    "fffeeffffeeffeff",
]


def grid_img(rows):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            c = PAL[ch]
            if c: img.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    return img


def stamp(rows, hole, x0, y0):
    out = [list(r) for r in rows]
    for dy, r in enumerate(hole):
        for dx, ch in enumerate(r):
            if ch != ".": out[y0 + dy][x0 + dx] = ch
    return ["".join(r) for r in out]


def faces():
    front = stamp(stamp(SIDE, HOLE, 9, 3), HOLE, 1, 11)
    # the bottom is the top seen weathered: the same rings in the base band's colours
    bottom = [r.translate(str.maketrans({"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "p": "w", "Q": "v", "o": "v", "e": "k", "f": "k"})) for r in TOP]
    return {"front": front, "side": SIDE, "top": TOP, "bottom": bottom}


def write():
    OUT.mkdir(parents=True, exist_ok=True)
    out = {}
    for name, rows in faces().items():
        im = grid_img(rows); im.save(OUT / f"meadow_nest_{name}.png"); out[name] = im
    return out


# ---------------------------------------------------------------- preview: a block in the world, the old-fashioned iso way
def iso(top, left, right, s=8, top_shade=1.0):
    """A cube in the 2:1 view inventories use: top full light, front (left) 80%, side (right) 60%."""
    W = 32 * s; img = Image.new("RGBA", (W, W), (0, 0, 0, 0)); px = img.load()
    T, L, R = (np.asarray(f.convert("RGBA")).astype(float) for f in (top, left, right))
    cx = 16 * s
    for Y in range(W):
        for X in range(W):
            dx, y = (X + 0.5 - cx) / s, (Y + 0.5) / s
            u, v = (dx + 2 * y) / 2, (2 * y - dx) / 2
            if 0 <= u < 16 and 0 <= v < 16:
                c = T[int(v), int(u)]
                if c[3] > 0: px[X, Y] = tuple(int(k * top_shade) for k in c[:3]) + (255,)
                continue
            if -16 <= dx < 0:
                col = dx + 16; row = y - 8 - col / 2; face, shade = L, 0.8
            elif 0 <= dx < 16:
                col = dx; row = y - 16 + col / 2; face, shade = R, 0.6
            else:
                continue
            if 0 <= row < 16:
                c = face[int(row), int(col)]
                if c[3] > 0: px[X, Y] = tuple(int(k * shade) for k in c[:3]) + (255,)
    return img


def previews(tag="v1"):
    f = write()
    gray = (139, 139, 139, 255)
    van = {k: Image.open(VAN / f"bee_nest_{k}.png") for k in ("front", "side", "top", "bottom")} if VAN.exists() else None
    sheet = Image.new("RGBA", (1000, 560), gray); d = ImageDraw.Draw(sheet)
    d.text((10, 6), "Meadow Nest (front, side, top, bottom) at 8x", fill=(255, 255, 255, 255))
    for i, k in enumerate(("front", "side", "top", "bottom")):
        sheet.alpha_composite(f[k].resize((128, 128), Image.NEAREST), (10 + i * 140, 24))
    d.text((10, 166), "As a block (left), vanilla's bee nest to compare (right)", fill=(255, 255, 255, 255))
    sheet.alpha_composite(iso(f["top"], f["front"], f["side"], s=6), (10, 186))
    if van: sheet.alpha_composite(iso(van["top"], van["front"], van["side"], s=6), (230, 186))
    # true size in an inventory slot
    d.text((470, 166), "In a slot at normal and 2x GUI scale", fill=(255, 255, 255, 255))
    small = iso(f["top"], f["front"], f["side"], s=1)
    sheet.alpha_composite(small, (470, 190)); sheet.alpha_composite(small.resize((64, 64), Image.NEAREST), (510, 190))
    # hanging under oak leaves, the way it generates (holes face down, hanging model)
    leaves = Image.open(VAN / "oak_leaves.png").convert("RGBA") if VAN.exists() else None
    if leaves is not None:
        lv = Image.fromarray((np.asarray(leaves).astype(float) * np.array([0.47, 0.73, 0.28, 1.0])).clip(0, 255).astype("uint8"))
        d.text((470, 300), "Hanging under oak leaves: from above, and from below", fill=(255, 255, 255, 255))
        for i in range(3):
            sheet.alpha_composite(iso(lv, lv, lv, s=4), (470 + i * 64, 320))
        sheet.alpha_composite(iso(f["top"], f["side"], f["side"], s=4), (534, 384))
        flip = lambda im: im.transpose(Image.FLIP_TOP_BOTTOM)
        below = flip(iso(f["front"], flip(f["side"]), flip(f["side"]), s=5, top_shade=0.55))
        sheet.alpha_composite(below, (780, 340))
    PREVIEW.mkdir(parents=True, exist_ok=True)
    out = PREVIEW / f"meadow_nest_{tag}.png"; sheet.save(out)
    return out


if __name__ == "__main__":
    print(previews())
