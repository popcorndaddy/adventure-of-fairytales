"""Meadow Comb and Wild Pollen icons, drawn as 16x16 pixel grids (one character per pixel).

The comb follows the round honeycomb outline that vanilla's and Productive Bees' combs share, so players know it at a
glance, in the Meadow Bee's pale honey colours; its mark is two cells packed with cream pollen. Wild Pollen follows the
pack's pollen family (round grains in a loose cluster, like Bloom Pollen) in pale lemon cream with a meadow-green sparkle.

    python3 tools/quality/meadow_items.py
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")

# 4 darkest edge (lower right), 5 edge (upper left), 1 comb, 2 cell wall, 3 lit wall, 0 cell hole, c/C pollen
COMB_PAL = {"4": "#8e5517", "5": "#b06d1a", "1": "#e09a26", "2": "#f3bd45", "3": "#ffe08a", "0": "#a5621a",
            "c": "#fff2be", "C": "#ecd082", ".": None}
COMB = [
    "......5555......",
    "....55311355....",
    "...5300230025...",
    "..513002300214..",
    ".51332233223314.",
    ".530023cc230024.",
    ".530023CC230024.",
    ".51223322332234.",
    ".51130023cc2304.",
    ".51130023CC2304.",
    "..533223322334..",
    "..500230023004..",
    "...5023002304...",
    "....44122144....",
    "......4444......",
    "................",
]

# Wild Pollen: e edge (golden olive), d shade, m body (cream-yellow), l light, h highlight, s sparkle
POLLEN_PAL = {"e": "#7d6a22", "d": "#c9b54e", "m": "#f1e48c", "l": "#fbf3bf", "h": "#fffef0", "s": "#a6d36b", ".": None}
POLLEN = [
    "................",
    ".s.......eee....",
    "........ehlme...",
    "...eee..elmmde..",
    "..ehlme.emmdde..",
    "..elmmde.edde...",
    "..emmdde..ee....",
    "...edde.........",
    "....ee...eee....",
    "........ehlme..s",
    ".....eeeelmmde..",
    "....ehlmemmdde..",
    "....elmmdedde...",
    "....emmdde.ee...",
    ".....edde.......",
    "......ee........",
]


def grid_png(rows, pal):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, len(row), row)
        for x, ch in enumerate(row):
            c = pal[ch]
            if c: img.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    return img


def main():
    comb, pollen = grid_png(COMB, COMB_PAL), grid_png(POLLEN, POLLEN_PAL)
    comb.save(OUT / "meadow_comb.png"); pollen.save(OUT / "wild_pollen.png")
    # slot preview: each icon at 1x and 2x GUI scale on Minecraft's slot gray, then 8x beside the family references
    refs = [ROOT.parent / "ref/mcassets/assets/minecraft/textures/item/honeycomb.png",
            OUT / "bloom_pollen.png"]
    gray, slot = (139, 139, 139, 255), (139, 139, 139, 255)
    big = [comb, pollen] + [Image.open(r).convert("RGBA").crop((0, 0, 16, 16)) for r in refs if r.exists()]
    sheet = Image.new("RGBA", (len(big) * 140 + 20, 220), gray)
    for i, im in enumerate(big):
        sheet.alpha_composite(im.resize((128, 128), Image.NEAREST), (10 + i * 140, 10))
        sheet.alpha_composite(im, (10 + i * 140, 160))
        sheet.alpha_composite(im.resize((32, 32), Image.NEAREST), (40 + i * 140, 160))
    PREVIEW.mkdir(parents=True, exist_ok=True)
    sheet.save(PREVIEW / "meadow_items_v1.png")
    return PREVIEW / "meadow_items_v1.png"


if __name__ == "__main__":
    print(main())
