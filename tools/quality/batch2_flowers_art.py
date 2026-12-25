"""The two batch 2 flowers, hand-drawn as 16x16 cross-model plants (studied from vanilla's crimson and warped fungi,
roots, wither rose, torchflower and the sculk blocks; nothing copied).

- Emberbell: wild only in nether wastes and basalt deltas (owner, 20 Dec). A charred crimson stem arching into two
  hanging bells that glow ember orange inside, with charred leaves at the base.
- Echo Bloom: wild only in the deep dark. A thin sculk stem with a cupped bloom whose rings glow sculk cyan, like the
  ripples of a sound, and two tendril tips above it like a sculk sensor's.

    python3 tools/quality/batch2_flowers_art.py           # preview sheet
    python3 tools/quality/batch2_flowers_art.py --write   # also writes the textures into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
from pix import draw  # noqa: E402

VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo

EMBERBELL_PAL = {"s": "#4a1c14", "S": "#6e2a1a", "l": "#5a1418", "L": "#8a1f22",
                 "b": "#7a1e0c", "B": "#b8360f", "o": "#e8601a", "O": "#ff9a3a", "y": "#ffd36b", "Y": "#fff2b0"}
EMBERBELL = [
    "................",
    "........sSS.....",
    ".......s...S....",
    ".......s...b....",
    ".......s..bBb...",
    "....sS.s.bBoBb..",
    "...b.s.s.BoOoB..",
    "..BoB.ss.BOyOB..",
    ".bOyOb.sbBOYOBb.",
    "...y...s...Y....",
    ".......s........",
    ".......s........",
    ".....lLsLl......",
    "....lLLsLLl.....",
    "......lsl.......",
    ".......s........"]

ECHO_BLOOM_PAL = {"s": "#123a42", "S": "#1a4c55", "l": "#134a52", "L": "#1f6a72",
                  "p": "#0e5a63", "P": "#1d8f94", "c": "#2fd3cf", "C": "#9ff5ee", "W": "#e8fffc"}
ECHO_BLOOM = [
    "................",
    ".....c....c.....",
    ".....P.cc.P.....",
    "....pPcCCcPp....",
    "...pPcCWWCcPp...",
    "...pPPcCCcPPp...",
    "....ppPPPPpp....",
    "......pssp......",
    ".......s........",
    ".......s........",
    "....lLLs........",
    "...lLLls.lL.....",
    "......Ls.lLLl...",
    ".......slLl.....",
    ".......s........",
    ".......s........"]


def build():
    return {"emberbell": draw(EMBERBELL, EMBERBELL_PAL), "echo_bloom": draw(ECHO_BLOOM, ECHO_BLOOM_PAL)}


def in_world(plant, ground, sky=(139, 139, 139, 255)):
    """The plant as the cross model looks from the front, standing on a block of ground (a quick side view)."""
    im = Image.new("RGBA", (16, 32), sky)
    im.alpha_composite(plant, (0, 0))
    im.alpha_composite(Image.open(VAN / f"{ground}.png").convert("RGBA").crop((0, 0, 16, 16)), (0, 16))
    return im


def sheet(imgs):
    refs = ["crimson_fungus", "warped_fungus", "crimson_roots", "wither_rose", "torchflower"]
    entries = list(imgs.items()) + [(f"vanilla {r.replace('_', ' ')}", Image.open(VAN / f"{r}.png").convert("RGBA").crop((0, 0, 16, 16)))
                                    for r in refs if (VAN / f"{r}.png").exists()]
    W = 150
    sh = Image.new("RGBA", (W * len(entries), 400), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (name, im) in enumerate(entries):
        x = i * W
        d.text((x + 6, 4), name.replace("_", " "), fill=(255, 255, 255, 255))
        sh.alpha_composite(im.resize((96, 96), Image.NEAREST), (x + 6, 20))
        sh.alpha_composite(im, (x + 110, 60))
    d.text((6, 124), "Planted (side view, 6x):", fill=(255, 255, 255, 255))
    for i, (name, ground) in enumerate((("emberbell", "netherrack"), ("emberbell", "basalt_top"),
                                        ("echo_bloom", "sculk"), ("echo_bloom", "deepslate"))):
        if (VAN / f"{ground}.png").exists():
            sh.alpha_composite(in_world(imgs[name], ground, (40, 22, 22, 255) if "ember" in name else (14, 20, 26, 255))
                               .resize((96, 192), Image.NEAREST), (i * 150 + 6, 140))
            d.text((i * 150 + 6, 336), f"on {ground.replace('_', ' ')}", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / "batch2_flowers_v1.png"
    sh.save(p)
    return p


def glow_frames():
    """Owner, 22 Dec: "Looks right, with glow": a slow flicker in the Emberbell's bells, a slow pulse in the Echo Bloom."""
    import batch1_effects_art as fx
    dim = dict(EMBERBELL_PAL); dim.update({"O": "#f07a28", "y": "#ffb84a", "Y": "#ffe08a"})
    bright = dict(EMBERBELL_PAL); bright.update({"o": "#ff7a2a", "O": "#ffb24a", "y": "#ffe48a", "Y": "#ffffff"})
    ember = ([draw(EMBERBELL, EMBERBELL_PAL), draw(EMBERBELL, dim), draw(EMBERBELL, bright)],
             [(0, 30), (1, 6), (0, 10), (2, 4), (0, 24), (1, 4), (0, 12)])
    lit = dict(ECHO_BLOOM_PAL); lit.update({"P": "#2fd3cf", "c": "#7ff5ea", "C": "#d8fffa"})
    echo = ([draw(ECHO_BLOOM, ECHO_BLOOM_PAL), draw(ECHO_BLOOM, lit)], None)
    return {"emberbell": ember, "echo_bloom": echo}, fx


if __name__ == "__main__":
    imgs = build()
    print(sheet(imgs))
    if "--write" in sys.argv:
        anims, fx = glow_frames()
        for name, (frames, timing) in anims.items():
            fx.write_anim(b1.BLOCKS, name, frames, timing)
