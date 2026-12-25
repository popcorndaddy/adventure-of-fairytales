"""Wild nests for the batch 1 bees, on the Meadow Nest's approved layered-straw drawing (meadow_nest_art.py) so every
nest reads as a nest at once, each in its own materials with its own woven band:

- Bloom Nest (on the ground in flower fields): dried rose petals with green leaf strands and white blossoms.
- Glow Nest (hanging from cave ceilings in lush caves): dark moss with glow berries and aqua glow lichen.
- Frost Nest (on snow and ice): packed snow and ice with frost blooms.
- Gale Nest (on bare stone, high up): weathered silver-gray layers with white feathers.

    python3 tools/quality/batch1_nest_art.py           # preview sheet
    python3 tools/quality/batch1_nest_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw
import numpy as np

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_nest_art as mn  # noqa: E402

OUT = mn.OUT
VAN = mn.VAN

NESTS = {
    "bloom": {"a": "#ffe6ec", "b": "#f7c6d3", "c": "#eaa3b8", "d": "#d07f99", "e": "#a95c76", "f": "#7d4057",
              "G": "#9ad874", "g": "#62b552",
              "p": "#9ad874", "o": "#62b552", "P": "#fffaf2", "Q": "#e2c7cf", "y": "#ffd84d",
              "h": "#5a2a3b", "H": "#361824", "w": "#8a6a45", "v": "#6f5236", "k": "#4c3826"},
    "glow": {"a": "#7fa88a", "b": "#5f8c6d", "c": "#476f55", "d": "#355a43", "e": "#264433", "f": "#1a3125",
             "G": "#9ff3df", "g": "#5fd3bb",
             "p": "#ffe08a", "o": "#c99a45", "P": "#ffb347", "Q": "#d98227", "y": "#fff4b0",
             "h": "#14231b", "H": "#0b140f", "w": "#5b5f6b", "v": "#474b56", "k": "#32353e"},
    "frost": {"a": "#ffffff", "b": "#eef7ff", "c": "#d4e9f8", "d": "#b3d4ee", "e": "#8bb6dc", "f": "#6893bf",
              "G": "#ffffff", "g": "#cfeaff",
              "p": "#ffffff", "o": "#d6ecfb", "P": "#aad3f1", "Q": "#4f78a6", "y": "#ffffff",
              "h": "#45678f", "H": "#2a4566", "w": "#9cc7ef", "v": "#7eaee0", "k": "#5c8cc4"},
    "gale": {"a": "#dfe3e8", "b": "#c4cad2", "c": "#a6aeb9", "d": "#8a929e", "e": "#6c7480", "f": "#4e5560",
             "G": "#ffffff", "g": "#e8edf2",
             "p": "#ffffff", "o": "#c9d1da", "P": "#ffffff", "Q": "#b9c4ce", "y": "#5d7f9e",
             "h": "#33383f", "H": "#1f2227", "w": "#8f8f8f", "v": "#757575", "k": "#5c5c5c"},
}
NAMES = {"bloom": "Bloom Nest", "glow": "Glow Nest", "frost": "Frost Nest", "gale": "Gale Nest"}
# what each nest sits on or hangs from in the world, for the preview (vanilla block textures)
SETTING = {"bloom": ("grass_block_top", "below"), "glow": ("moss_block", "above"), "frost": ("snow", "below"),
           "gale": ("stone", "below")}


def faces(kind):
    mn.PAL.update(NESTS[kind])
    out = {k: mn.grid_img(rows) for k, rows in mn.faces().items()}
    return out


def write(kind, imgs):
    OUT.mkdir(parents=True, exist_ok=True)
    for k, im in imgs.items():
        im.save(OUT / f"{kind}_nest_{k}.png")


def block(name):
    p = VAN / f"{name}.png"
    im = Image.open(p).convert("RGBA")
    if name == "grass_block_top":   # vanilla greys this texture and tints it in game; plains green
        a = np.asarray(im).astype(float) * np.array([0.57, 0.74, 0.35, 1.0])
        im = Image.fromarray(a.clip(0, 255).astype("uint8"))
    return im.crop((0, 0, 16, 16))


def preview(sets, tag="v1"):
    gray = (139, 139, 139, 255)
    W = 250
    sheet = Image.new("RGBA", (W * len(sets) + W, 600), gray)
    d = ImageDraw.Draw(sheet)
    base = dict(mn.PAL)
    meadow = {k: Image.open(OUT / f"meadow_nest_{k}.png").convert("RGBA") for k in ("front", "side", "top", "bottom")}
    cols = list(sets.items()) + [("meadow", meadow)]
    for i, (kind, f) in enumerate(cols):
        x = i * W
        d.text((x + 8, 6), NAMES.get(kind, "Meadow Nest (approved)"), fill=(255, 255, 255, 255))
        for j, k in enumerate(("front", "side", "top")):
            sheet.alpha_composite(f[k].resize((64, 64), Image.NEAREST), (x + 8 + j * 72, 24))
        sheet.alpha_composite(mn.iso(f["top"], f["side"], f["side"], s=6), (x + 20, 100))
        if kind in SETTING:
            ground, where = SETTING[kind]
            g = block(ground)
            d.text((x + 8, 300), "in place" + (" (hangs, holes face down)" if where == "above" else " (holes face up)"),
                   fill=(255, 255, 255, 255))
            if where == "below":
                for dx in (-32, 0, 32):
                    sheet.alpha_composite(mn.iso(g, g, g, s=2), (x + 80 + dx, 400 + abs(dx) // 2))
                sheet.alpha_composite(mn.iso(f["front"], f["side"], f["side"], s=2), (x + 80, 368))
            else:
                for dx in (-32, 0, 32):
                    sheet.alpha_composite(mn.iso(g, g, g, s=2), (x + 80 + dx, 330 + abs(dx) // 2))
                flip = lambda im: im.transpose(Image.FLIP_TOP_BOTTOM)
                sheet.alpha_composite(mn.iso(f["side"], f["side"], f["side"], s=2), (x + 80, 362))
                sheet.alpha_composite(flip(mn.iso(f["front"], flip(f["side"]), flip(f["side"]), s=2, top_shade=0.55)),
                                      (x + 80, 470))
                d.text((x + 8, 452), "from below:", fill=(230, 230, 230, 255))
        small = mn.iso(f["top"], f["front"], f["side"], s=1)
        sheet.alpha_composite(small, (x + 20, 548)); sheet.alpha_composite(small.resize((32, 32), Image.NEAREST), (x + 60, 548))
    d.text((8, 584), "Bottom row: in a slot at normal and 2x GUI scale", fill=(255, 255, 255, 255))
    mn.PAL.clear(); mn.PAL.update(base)
    out = mn.PREVIEW / f"batch1_nests_{tag}.png"
    sheet.save(out)
    return out


if __name__ == "__main__":
    base = dict(mn.PAL)
    sets = {}
    for kind in NESTS:
        mn.PAL.clear(); mn.PAL.update(base)
        sets[kind] = faces(kind)
        if "--write" in sys.argv:
            write(kind, sets[kind])
    mn.PAL.clear(); mn.PAL.update(base)
    print(preview(sets))
