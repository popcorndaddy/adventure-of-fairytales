"""Items for Mystical Bees batch 2 (Cinder, Ember, Grave, Echo), drawn to match the batch 2 bees.

Same rules as batch 1 (owner, 20 Dec): combs are Productive Bees' comb tinted in code; pollens are our pollen shape
recoloured; essences share Storm Essence's orb so the family reads as one; waxes share Glow Wax's lump (the owner's
reference). Ember Honey is a new bottle, drawn by hand in vanilla's bottle shapes (cork, thin neck, round body,
pale glass edge), filled with ember-orange honey.

    python3 tools/quality/batch2_items_art.py           # preview sheet
    python3 tools/quality/batch2_items_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import batch1_effects_art as fx  # noqa: E402
import meadow_bee_colours as mc  # noqa: E402
from pix import draw  # noqa: E402

# comb tint (base, flecks), matched to each bee's body and stripes
COMBS = {"cinder": ("#a89a91", "#f47c2c"), "ember": ("#ffb53d", "#9e1a16"), "grave": ("#8a6f5c", "#6fe9f2"),
         "echo": ("#1f3b48", "#4fe3d6")}

# pollen colours: edge, dark, mid, light, fleck, highlight
POLLENS = {
    "ember_pollen": ["#5a1808", "#9e2e10", "#e0581c", "#ffa040", "#ffe07a", "#fff2c0"],   # Cinder Bee
    "echo_pollen": ["#04181c", "#0b3a40", "#127a78", "#27c2b8", "#a9fff5", "#e0fffb"],    # Echo Bee
}

EMBER_ESSENCE_PAL = {"0": "#5a1205", "1": "#9e2a0c", "2": "#e0561a", "3": "#ff8f2e", "4": "#ffc85a", "5": "#fff1b8",
                     "a": "#ffd36b", "A": "#ff7a1e"}

# Soul Wax: Glow Wax's lump in bone-grey wax, with soul-fire glints
SOUL_WAX_PAL = {"0": "#3b342c", "1": "#5e554a", "2": "#8a7f70", "3": "#b3a895", "4": "#d6ccb8", "5": "#ece4d2",
                "6": "#fffaf0", "q": "#6fe9f2"}
SOUL_GLINTS = [(6, 7, "q"), (10, 9, "q"), (8, 11, "q")]

EMBER_HONEY_PAL = {"c": "#c98a52", "C": "#8f5a2e", "g": "#d7ecf7", "G": "#a9cbe3", "E": "#6d93b8",
                   "w": "#ffffff", "h": "#ffe08a", "a": "#ffb03a", "o": "#f07a1e", "r": "#c4421a", "R": "#8a2410"}
EMBER_HONEY = [
    "................",
    "................",
    ".......ccC......",
    "......cccCC.....",
    "......EGgGE.....",
    ".......EgE......",
    ".......EgE......",
    "......EgaoE.....",
    ".....EghaaoE....",
    "....EgwhaaorE...",
    "....EghaaoorE...",
    "....EGaaoorrE...",
    "....EGaoorrRE...",
    ".....EGorrRE....",
    "......EEEEE.....",
    "................"]


def soul_wax():
    grid = [list(r) for r in fx.WAX_A]
    for x, y, ch in SOUL_GLINTS:
        if grid[y][x] not in ".0":
            grid[y][x] = ch
    return draw(["".join(r) for r in grid], SOUL_WAX_PAL)


def build():
    out = {}
    for sp, (base, hi) in COMBS.items():
        out[f"{sp}_comb"] = mc.comb({"comb": base, "comb_hi": hi})
    for name, cols in POLLENS.items():
        out[name] = b1.recolour(b1.ITEMS / "bloom_pollen.png", b1.POLLEN_OLD, cols)
    out["ember_essence"] = draw(b1.STORM_ESSENCE, EMBER_ESSENCE_PAL)
    out["ember_honey"] = draw(EMBER_HONEY, EMBER_HONEY_PAL)
    out["soul_wax"] = soul_wax()
    return out


def sheet(imgs):
    from PIL import ImageDraw
    refs = [("our Storm Essence", b1.ITEMS / "storm_essence.png"), ("our Glow Wax", b1.ITEMS / "glow_wax.png"),
            ("our Bloom Pollen", b1.ITEMS / "bloom_pollen.png"), ("vanilla honeycomb", b1.VANILLA / "item/honeycomb.png")]
    entries = list(imgs.items()) + [(n, Image.open(p).convert("RGBA").crop((0, 0, 16, 16))) for n, p in refs if p.exists()]
    W, cols = 150, 7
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
    d.text((6, 200 * rows + 6), "Each: 6x, in a slot at 2x GUI scale, true size. Combs are Productive Bees' comb with our tint; "
           "the last row is our approved items and vanilla for comparison.", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / "batch2_items_v1.png"
    sh.save(p)
    return p


def write(imgs):
    for name, im in imgs.items():
        if not name.endswith("_comb"):
            im.save(b1.ITEMS / f"{name}.png")


if __name__ == "__main__":
    imgs = build()
    print(sheet(imgs))
    if "--write" in sys.argv:
        write(imgs)
