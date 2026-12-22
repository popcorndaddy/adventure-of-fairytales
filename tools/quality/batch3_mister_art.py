"""The Mister (batch 3, steam garden): a block loaded with Mist Pollen by hand or hopper that keeps every crop in a 5 by
5 patch Thriving while it has pollen. Hand-drawn, studied from vanilla's beehive, copper block, glass and composter
(nothing copied), and held to the owner's block rule (22 Dec: "everything should have that same effort": worn,
shaded materials and real trims, not flat colour).

A squat honey-wood tank with copper bands and rivets; a copper-framed glass window on each side shows the Mist
Pollen inside (dark and empty when it runs out); on top, a riveted copper spray plate with a ring of holes and a
nozzle in the middle that the mist puffs from.

    python3 tools/quality/batch3_mister_art.py           # preview sheet
    python3 tools/quality/batch3_mister_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402
from pix import draw  # noqa: E402

VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo

PAL = {"A": "#d2ad72", "B": "#c29d62", "C": "#af8f55", "D": "#987e47", "E": "#7e6237", "F": "#5e4626",
       "k": "#e3826c", "K": "#c87456", "q": "#a75a40", "Q": "#7a3e2a", "r": "#f0b49a", "h": "#2e1d16", "H": "#55342a",
       "g": "#d0eae9", "G": "#8bc1cd", "i": "#26303a", "I": "#33404a",
       "v": "#5fa38f", "V": "#3f7d6c",   # verdigris where the copper has weathered
       "m": "#e9ecef", "M": "#b8bec6", "n": "#7f8792", "w": "#ffffff", "o": "#ffc98f"}

BANDS = ["FEEEEEEEEEEEEEEF",
         "EBACBBACBBBACBBE",
         "EDCDDCEDCDDDCDEE",
         "QqKkKKrKKvKrKkqQ"]
LOW_BAND = "QqKkvKrKKKKrKkVQ"
FULL = ["EBCQQQQQQQQQQCBE",
        "EBCQgMmmwmMmQCBE",
        "EACQMmmmmmomQCAE",
        "EBCQmMmwmmMmQCBE",
        "EBCQnMmmMmmMQCBE",
        "EACQnnMmmMnMQCAE",
        "EBCQnnnMnnnnQCBE",
        "EBCQQQQQQQQQQCBE"]
EMPTY = ["EBCQQQQQQQQQQCBE",
         "EBCQgIiiiiiiQCBE",
         "EACQIiiiiiiiQCAE",
         "EBCQiiiiiiiGQCBE",
         "EBCQiiiiiiGiQCBE",
         "EACQiiiiiiiiQCAE",
         "EBCQiiiiiiiiQCBE",
         "EBCQQQQQQQQQQCBE"]
SIDE_FULL = BANDS + FULL + [LOW_BAND, "EBACBDACBBBACBBE", "EDCEDCDDCDDDCDDE", BANDS[0]]
SIDE_EMPTY = BANDS + EMPTY + [LOW_BAND, "EBACBDACBBBACBBE", "EDCEDCDDCDDDCDDE", BANDS[0]]
TOP = ["FEEEEEEEEEEEEEEF",
       "EBACBBACBBBACBBE",
       "ECQQQQQQQQQQQQCE",
       "EBQrkkkkkkkkrqBE",
       "ECQkKKhKKhKKvqCE",
       "EBQkKKKKKKKKKqBE",
       "ECQkhKKHHHKKhqCE",
       "EBQkKKHhhHKKKqBE",
       "ECQkKKHhhHKKKqCE",
       "EBQkhKKHHHKKhqBE",
       "ECQkKKKKKKKKKqCE",
       "EBQkVKhKKhKKKqBE",
       "ECQrqqqqqqqqrqCE",
       "EBQQQQQQQQQQQQBE",
       "EDCDDCDDCDDDCDDE",
       "FEEEEEEEEEEEEEEF"]
BOTTOM = ["FEEEEEEEEEEEEEEF"] + [BANDS[1] if i % 2 else BANDS[2] for i in range(14)] + ["FEEEEEEEEEEEEEEF"]


def build():
    return {"side": draw(SIDE_FULL, PAL), "side_empty": draw(SIDE_EMPTY, PAL), "top": draw(TOP, PAL),
            "bottom": draw(BOTTOM, PAL)}


def sheet(imgs, tag="v1"):
    W = 260
    sh = Image.new("RGBA", (W * 3, 520), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, k in enumerate(("side", "side_empty", "top", "bottom")):
        sh.alpha_composite(imgs[k].resize((96, 96), Image.NEAREST), (8 + i * 110, 24))
        d.text((8 + i * 110, 6), k.replace("_", " "), fill=(255, 255, 255, 255))
    d.text((8, 132), "With Mist Pollen, and run dry:", fill=(255, 255, 255, 255))
    sh.alpha_composite(mn.iso(imgs["top"], imgs["side"], imgs["side"], s=6), (8, 150))
    sh.alpha_composite(mn.iso(imgs["top"], imgs["side_empty"], imgs["side_empty"], s=6), (W + 8, 150))
    refs = [n for n in ("beehive_side", "copper_block", "composter_side") if (VAN / f"{n}.png").exists()]
    for j, n in enumerate(refs):
        im = Image.open(VAN / f"{n}.png").convert("RGBA").crop((0, 0, 16, 16))
        sh.alpha_composite(im.resize((64, 64), Image.NEAREST), (2 * W + 8, 150 + j * 90))
        d.text((2 * W + 80, 175 + j * 90), f"vanilla {n.replace('_', ' ')}", fill=(255, 255, 255, 255))
    small = mn.iso(imgs["top"], imgs["side"], imgs["side"], s=1)
    sh.alpha_composite(small, (8, 470)); sh.alpha_composite(small.resize((32, 32), Image.NEAREST), (48, 470))
    d.text((90, 480), "in a slot at normal and 2x GUI scale", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_mister_{tag}.png"
    sh.save(p)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    imgs = build()
    print(sheet(imgs, tag))
    if "--write" in sys.argv:
        for k, im in imgs.items():
            im.save(b1.BLOCKS / f"mister_{k}.png")
