"""Items and the Frost Bloom for Mystical Bees batch 1, drawn to match the batch 1 bees (species_bee_art.py).

Owner, 20 Dec: "all comb and pollen should match that of vanilla or productive bees (if there are any) with only
distinct coloring or effects on it". So:
- combs are Productive Bees' own comb, tinted in code (SpeciesItems.COMB_TINTS); nothing is copied, the preview only
  shows the tint;
- pollens are our own pollen shape (bloom_pollen.png; neither vanilla nor Productive Bees has a pollen item),
  recoloured;
- Glow Wax is drawn in batch1_effects_art.py (owner's reference lump, 20 Dec);
- Storm Essence and the Frost Bloom are new hand-drawn grids (the Frost Bloom studied from vanilla's cornflower and
  blue orchid: a thin stem, two leaves, one flower head in the top half).

    python3 tools/quality/batch1_items_art.py           # preview sheet
    python3 tools/quality/batch1_items_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import meadow_bee_colours as mc  # noqa: E402
from pix import draw  # noqa: E402

ROOT = HERE.parents[1]
ITEMS = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
BLOCKS = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/block"
VANILLA = ROOT.parent / "ref/mcassets/assets/minecraft/textures"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")

# comb tint (base, flecks), matched to each bee's body and stripes
COMBS = {"bloom": ("#f7b8cc", "#7cc261"), "glow": ("#8fe8d6", "#fff0a0"), "frost": ("#e2f3ff", "#4b80c5"),
         "gale": ("#d9dee5", "#ffffff"), "thunder": ("#6a7286", "#ffd93f")}

# pollen colours: edge, dark, mid, light, fleck, highlight
POLLENS = {
    "verdant_pollen": ["#24501f", "#3f8a3a", "#62b552", "#9ad874", "#f7a8c0", "#effcd9"],   # Bloom Bee
    "frost_pollen": ["#2b4f7a", "#6fa3d4", "#a9d3f2", "#dcf0ff", "#ffffff", "#ffffff"],     # Frost Bee
    "storm_pollen": ["#3c4452", "#7d8798", "#b3bccb", "#e1e7f0", "#ffd93f", "#ffffff"],     # Gale and Thunder Bees
}

STORM_ESSENCE_PAL = {"0": "#6e4508", "1": "#a8770d", "2": "#e0a91a", "3": "#ffd23a", "4": "#fff07a", "5": "#fffde6",
                     "a": "#9fd8ff", "A": "#5aa6e8"}
STORM_ESSENCE = [
    "................",
    "..........a.....",
    ".........aA.....",
    "......0000A.....",
    "....00344300....",
    "...0344444310...",
    "...0345554320...",
    ".a03455554320...",
    ".A03445543210a..",
    "...0234433210A..",
    "...0123332110...",
    "....00122100....",
    "....a.0000......",
    "...aA...........",
    "................",
    "................"]

FROST_BLOOM_PAL = {"o": "#4f78a6", "b": "#7ca9d1", "c": "#aad3f1", "d": "#d6ecfb", "w": "#ffffff", "y": "#e8f6ff",
                   "s": "#3e6f63", "S": "#5a9483", "l": "#7fb8a4"}
FROST_BLOOM = [
    "................",
    "................",
    "................",
    ".......w........",
    "......odo.......",
    "...wo.bdb.ow....",
    "....obcdcbo.....",
    "...odcywycdo....",
    "....obcdcbo.....",
    "...wo.bdb.ow....",
    "......oSo.......",
    ".......S........",
    "....ll.S........",
    ".....lSs..ll....",
    ".......Ssll.....",
    ".......s........"]


def recolour(src: Path, old, new):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    out = im.copy()
    po = out.load()
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if p[3] and p[:3] in old:
                po[x, y] = mc.hexrgb(new[old.index(p[:3])]) + (255,)
    return out


POLLEN_OLD = [(122, 63, 10), (194, 122, 28), (232, 168, 50), (246, 209, 86), (255, 143, 200), (255, 243, 176)]


def build():
    out = {}
    for sp, (base, hi) in COMBS.items():
        out[f"{sp}_comb"] = mc.comb({"comb": base, "comb_hi": hi})
    for name, cols in POLLENS.items():
        out[name] = recolour(ITEMS / "bloom_pollen.png", POLLEN_OLD, cols)
    out["storm_essence"] = draw(STORM_ESSENCE, STORM_ESSENCE_PAL)
    out["frost_bloom"] = draw(FROST_BLOOM, FROST_BLOOM_PAL)
    return out


def sheet(imgs):
    refs = [("vanilla honeycomb", VANILLA / "item/honeycomb.png"), ("vanilla cornflower", VANILLA / "block/cornflower.png"),
            ("vanilla blue orchid", VANILLA / "block/blue_orchid.png"), ("our Bloom Pollen", ITEMS / "bloom_pollen.png")]
    entries = list(imgs.items()) + [(n, Image.open(p).convert("RGBA")) for n, p in refs if p.exists()]
    W = 150
    cols = 7
    rows = (len(entries) + cols - 1) // cols
    sh = Image.new("RGBA", (W * cols, 200 * rows + 24), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, im) in enumerate(entries):
        x, y = (i % cols) * W, (i // cols) * 200
        d.text((x + 6, y + 4), name.replace("_", " "), fill=(255, 255, 255, 255))
        sh.alpha_composite(im.resize((96, 96), Image.NEAREST), (x + 6, y + 20))
        slot = Image.new("RGBA", (36, 36), (139, 139, 139, 255))
        ImageDraw.Draw(slot).rectangle((0, 0, 35, 35), outline=(55, 55, 55, 255))
        slot.alpha_composite(im.resize((32, 32), Image.NEAREST), (2, 2))
        sh.alpha_composite(slot, (x + 6, y + 124))
        sh.alpha_composite(im, (x + 56, y + 134))
    d.text((6, 200 * rows + 6), "Each: 6x, in a slot at 2x GUI scale, true size. Combs show Productive Bees' comb with our tint.",
           fill=(255, 255, 255, 255))
    PREVIEW.mkdir(parents=True, exist_ok=True)
    p = PREVIEW / "batch1_items_v1.png"
    sh.save(p)
    return p


def write(imgs):
    for name, im in imgs.items():
        if name.endswith("_comb"):
            continue   # tinted in code from Productive Bees' textures
        (BLOCKS if name == "frost_bloom" else ITEMS).mkdir(parents=True, exist_ok=True)
        im.save((BLOCKS if name == "frost_bloom" else ITEMS) / f"{name}.png")


if __name__ == "__main__":
    imgs = build()
    print(sheet(imgs))
    if "--write" in sys.argv:
        write(imgs)
