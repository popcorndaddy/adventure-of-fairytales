"""The Meadow Bee's texture for Productive Bees' own bee model (its "default" model, the same shape and 64x64 layout
as vanilla's bee), drawn by hand as pixel grids, plus the angry and nectar variants Productive Bees asks for.
Owner, 19 Dec: "i want all of our bees and animations to match that of productive bees", so our bees use Productive
Bees' model and movement and only bring their own textures.

    python3 tools/quality/meadow_bee_art.py        # writes the four textures and the review preview

Layout (Minecraft box UV): body box 7x7x10 at (0,0); antennae 1x2x3 at (2,0) and (2,3); stinger at (26,7); legs
7x2 strips at (26,1), (26,3), (26,5); wings 9x0x6 at (0,18). Grids below are written as each face appears from
outside; side, top and bottom grids run front to back and are turned to match each face's place in the layout.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools/creature_book"))
import geo_render  # noqa: E402

OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/entity/bee/meadow"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")
VANILLA = ROOT.parent / "ref/mcassets/assets/minecraft/textures/entity/bee/bee.png"

PAL = {
    # butter yellow (darkest = edge); owner picked the "Lavender" colours on 20 Dec
    "H": "#fbe9a0", "L": "#f2d677", "M": "#dfb955", "S": "#b88d3c", "D": "#82602a",
    # soft lavender stripes and rear
    "b": "#9a7bb8", "n": "#7c5d9e", "k": "#5e437f", "X": "#3f2c5a",
    # pale pollen-dusted fuzz (the Meadow Bee's mark)
    "w": "#fffaf0", "f": "#f4ead2", "s": "#dccbab", "d": "#b29f80",
    # eyes: deep navy, meadow green, glint
    "e": "#1f1c2c", "i": "#3f7a4e", "g": "#eaf7e6",
    # angry brows
    "r": "#8f2f24",
    # legs and pollen baskets
    "l": "#3a2414", "P": "#f5a623",
    # wings
    "v": "#f4f8ff", "V": "#d8e6f2",
    # nectar flecks
    "y": "#fff36b",
    ".": None,
}


def rgba(c):
    if c is None: return (0, 0, 0, 0)
    c = c.lstrip("#")
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), 255)


def g(*rows):
    out = [list(r.replace(" ", "")) for r in rows]
    assert len({len(r) for r in out}) == 1, rows
    return out


def flip(grid):
    return [list(reversed(r)) for r in grid]


def vflip(grid):
    return [list(r) for r in reversed(grid)]


# ---------------------------------------------------------------- body 7 wide x 7 tall x 10 long
SIDE = g("L L w w H n H n k k",      # front -> back, top -> bottom
         "L L w f L n L n k k",
         "M L f w L n M n k k",
         "M M w f M n M n n k",
         "M M f f M n M n n k",
         "S S f s S k S k k X",
         "D D s d D k D k X X")
TOP = g("L H H H H H L",               # front row first
        "L H H H H H L",
        "f w w f w w f",
        "w f w w f w w",
        "L H H H H H L",
        "n b b b b b n",
        "L H H H H H L",
        "n b b b b b n",
        "k n n n n n k",
        "k k k k k k k")
BOTTOM = g("S M M M M M S",            # front row first
           "S M M M M M S",
           "d s s s s s d",
           "d s s d s s d",
           "S M M M M M S",
           "k n n n n n k",
           "S M M M M M S",
           "k n n n n n k",
           "k k n n n k k",
           "X k k k k k X")
FACE = g("H H H H H H H",
         "L L L L L L L",
         "e g L L L g e",
         "e i M L M i e",
         "e e M f M e e",
         "S M M f M M S",
         "D S S S S S D")
FACE_ANGRY = g("H H H H H H H",
               "r r L L L r r",
               "e r L L L r e",
               "e i M L M i e",
               "e e M f M e e",
               "S M M f M M S",
               "D S S S S S D")
BACK = g("n n n n n n n",
         "n k k k k k n",
         "k k k k k k k",
         "k k k X k k k",
         "k k k k k k k",
         "k k k k k k k",
         "X X X X X X X")
# ---------------------------------------------------------------- small parts, drawn where vanilla draws them
# legs: two leg pixels per 7x2 strip; the back pair carries orange pollen baskets
LEGS_FRONT = g(". . l . l . .", ". . l . l . .")
LEGS_MID = g(". l . . . l .", ". l . . . l .")
LEGS_BACK = g(". l . . . l .", ". P . . . P .")
# antennae: the curl on each antenna's side face (3 long x 2 tall), tip toward the front
ANT_SIDE = g("k k .", ". . k")
STINGER = g("k X")
WING = g(". . . v v v . . .",
         ". . v . . . v . .",
         ". . v . V . . v .",
         ". . . v . . . . v",
         ". . . . v v . . v",
         ". . . . . . v v .")
# A species may give its west side its own drawing (None: the west side mirrors SIDE)
SIDE_WEST = None
# Which way the down face's rows run in the layout; checked against vanilla's bee in the preview.
DOWN_BACK_FIRST = True


def mcbox(u, v, w, h, d):
    f4, f5, f6, f8 = u, u + d, u + d + w, u + d + w + d
    return {"down": (f5, v), "up": (f6, v), "west": (f4, v + d), "north": (f5, v + d), "east": (f6, v + d),
            "south": (f8, v + d)}


def paste(img, grid, xy):
    x0, y0 = xy
    for r, row in enumerate(grid):
        for c, ch in enumerate(row):
            if PAL[ch] is not None: img.putpixel((x0 + c, y0 + r), rgba(PAL[ch]))


def texture(angry=False, nectar=False):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    b = mcbox(0, 0, 7, 7, 10)
    paste(img, flip(SIDE_WEST or SIDE), b["west"])     # west's texture runs back -> front (front edge meets the face)
    paste(img, SIDE, b["east"])                        # east's runs front -> back
    paste(img, FACE_ANGRY if angry else FACE, b["north"])
    paste(img, BACK, b["south"])
    paste(img, vflip(TOP), b["up"])                    # up is stored back row first
    paste(img, vflip(BOTTOM) if DOWN_BACK_FIRST else BOTTOM, b["down"])
    for strip, y in ((LEGS_FRONT, 1), (LEGS_MID, 3), (LEGS_BACK, 5)):
        paste(img, strip, (26, y)); paste(img, flip(strip), (33, y))
    # like vanilla's, each antenna is a thin curl drawn on one side face only (the model draws both sides of it)
    paste(img, flip(ANT_SIDE), mcbox(2, 0, 1, 2, 3)["west"])
    paste(img, ANT_SIDE, mcbox(2, 3, 1, 2, 3)["east"])
    paste(img, STINGER, (26, 9)); paste(img, flip(STINGER), (28, 9))
    w = mcbox(0, 18, 9, 0, 6)
    paste(img, WING, w["down"]); paste(img, flip(WING), w["up"])
    if nectar:   # pollen flecks on the legs and the fuzz, as vanilla's nectar texture shows them
        for xy in ((28, 2), (30, 1), (27, 4), (31, 3), (6, 11), (5, 13), (19, 12), (20, 14), (20, 5), (21, 3)):
            img.putpixel(xy, rgba(PAL["y"]))
    return img


def write():
    OUT.mkdir(parents=True, exist_ok=True)
    for angry in (False, True):
        for nectar in (False, True):
            name = "bee" + ("_angry" if angry else "") + ("_nectar" if nectar else "")
            texture(angry, nectar).save(OUT / f"{name}.png")
    return OUT / "bee.png"


# ---------------------------------------------------------------- preview: the same model Productive Bees draws
def bee_geo():
    def uv(u, v, w, h, d):
        f5, f6, f8 = u + d, u + d + w, u + d + w + d
        f10, f11 = v, v + d
        faces = {"down": (f5, f10, w, d), "up": (f6, f11, w, -d), "west": (f5, f11, -d, h), "north": (f5, f11, w, h),
                 "east": (f8, f11, -d, h), "south": (f8, f11, w, h)}
        return {k: {"uv": [a, b_], "uv_size": [c, e]} for k, (a, b_, c, e) in faces.items()}

    def box(x, y, z, w, h, d, u, v, ox=0, oy=19, oz=0):
        X0, Y0, Z0 = ox + x, oy + y, oz + z
        return {"origin": [-(X0 + w), 24 - Y0 - h, Z0], "size": [w, h, d], "uv": uv(u, v, w, h, d)}

    cubes = [box(-3.5, -4, -5, 7, 7, 10, 0, 0),
             box(1.5, -2, -3, 1, 2, 3, 2, 0, oz=-5, oy=17), box(-2.5, -2, -3, 1, 2, 3, 2, 3, oz=-5, oy=17),
             box(0, -1, 5, 0, 1, 2, 26, 7),
             box(-5, 0, 0, 7, 2, 0, 26, 1, ox=1.5, oy=22, oz=-2), box(-5, 0, 0, 7, 2, 0, 26, 3, ox=1.5, oy=22, oz=0),
             box(-5, 0, 0, 7, 2, 0, 26, 5, ox=1.5, oy=22, oz=2),
             box(-9, 0, 0, 9, 0, 6, 0, 18, ox=-1.5, oy=15, oz=-3), box(0, 0, 0, 9, 0, 6, 0, 18, ox=1.5, oy=15, oz=-3)]
    p = Path("/tmp/pb_default_bee.geo.json")
    json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry.pb_bee",
              "texture_width": 64, "texture_height": 64}, "bones": [{"name": "body", "pivot": [0, 0, 0], "cubes": cubes}]}]},
              open(p, "w"))
    return p


def previews(tag="v2"):
    geo = bee_geo()
    gray = (139, 139, 139, 255)
    angles = [(28, -14), (90, 0), (200, -14), (0, -70), (0, 70)]
    names = ["front", "side", "back", "top", "underside"]
    tiles = [geo_render.render(geo, OUT / "bee.png", size=(240, 200), yaw=a, pitch=p, scale=13, center=(0, 5))
             for a, p in angles]
    extra = [("angry", OUT / "bee_angry.png"), ("carrying nectar", OUT / "bee_nectar.png")]
    if VANILLA.exists(): extra.append(("vanilla bee, to compare", VANILLA))
    tiles += [geo_render.render(geo, t, size=(240, 200), yaw=28, pitch=-14, scale=13, center=(0, 5)) for _, t in extra]
    labels = names + [n for n, _ in extra]
    cols = 4
    rows = (len(tiles) + cols - 1) // cols
    sheet = Image.new("RGBA", (250 * cols, 230 * rows + 170), gray)
    d = ImageDraw.Draw(sheet)
    for i, (t, lab) in enumerate(zip(tiles, labels)):
        x, y = (i % cols) * 250, (i // cols) * 230
        sheet.alpha_composite(t, (x, y + 22)); d.text((x + 8, y + 6), lab, fill=(255, 255, 255, 255))
    # true size: a few blocks away (about 2 screen pixels per model pixel), Meadow Bee then vanilla
    y = 230 * rows
    d.text((8, y + 4), "In game a few blocks away (shown 3x): Meadow Bee, then vanilla's bee", fill=(255, 255, 255, 255))
    for j, t in enumerate([OUT / "bee.png"] + ([VANILLA] if VANILLA.exists() else [])):
        im = geo_render.render(geo, t, size=(60, 44), yaw=28, pitch=-14, scale=2.2, center=(0, 5))
        sheet.alpha_composite(im.resize((180, 132), Image.NEAREST), (10 + j * 200, y + 24))
    PREVIEW.mkdir(parents=True, exist_ok=True)
    out = PREVIEW / f"meadow_bee_{tag}.png"
    sheet.save(out)
    return out


if __name__ == "__main__":
    write()
    print(previews())
