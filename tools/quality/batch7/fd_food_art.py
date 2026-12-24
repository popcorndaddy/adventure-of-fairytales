"""Farmer's Delight foods (phase 7a): Ember-Glazed Ham, served in a bowl like Farmer's Delight's plated meals, and a Honey
Cake Slice in the shape of its pie and cake slices. Drawn by hand; research: FD's Honey Glazed Ham, Steak and Potatoes and
Cake Slice (1.20). Our own pixels: the ham glazed in Ember Honey's orange-red with an Emberbell sprig, the cake in golden
sponge layers with honey running down and a cube of honeycomb on top.

    python3 tools/quality/batch7/fd_food_art.py            # preview
    python3 tools/quality/batch7/fd_food_art.py --write    # into the mod, after approval
"""
from __future__ import annotations

import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"

HAM_PAL = {"o": "#5e170d", "r": "#a3301a", "e": "#e0621f", "y": "#f39a2c", "Y": "#ffd765", "w": "#fff3c4",
           "P": "#ffd6cc", "p": "#f29a8c", "q": "#d9685c", "Q": "#9c3b33",
           "B": "#efe6d4", "b": "#bfb19a", "k": "#7d6f5c", "g": "#3f7a2c", "G": "#64ab3d", "f": "#ff8a2a", "F": "#ffc04a",
           "A": "#24180a", "v": "#553a10", "u": "#71501b", "t": "#8f6a2c", "x": "#ae8748", "s": "#3a270b"}
HAM = [
    "................",
    "................",
    "........gG......",
    ".....oooGfFo....",
    "...ooyyYYfyoo.Bk",
    "..oQqyYwYyyeroBb",
    ".oQpPqyYyyeerrbk",
    ".oqPPpqyyeeerro.",
    ".oqpPpqyeeerrro.",
    "uoQqppqeerrrroou",
    "uxoQQqoerrroootv",
    ".uxtoooooooottv.",
    "..uuxttttttxvv..",
    "...suuvvvvvvAA..",
    ".....sAAAAAA....",
    "................",
]
CAKE_PAL = {"o": "#5a3008", "h": "#f4a71e", "H": "#ffd35a", "d": "#c2700f", "a": "#fff1c9", "A": "#e8cf98",
            "c": "#e9b45a", "C": "#c98d38", "s": "#9a6022", "W": "#ffe9a0", "w": "#d6a03a"}
CAKE = [
    "................",
    "................",
    "...........ww...",
    "..........wWWw..",
    ".........ohwwho.",
    "........ohHhhhdo",
    ".......ohHhhhhdo",
    "......ohhhhhdhdo",
    ".....oaahaaaadao",
    "....occcccccdcco",
    "...oaAaaaAaaaaAo",
    "...occcCccccCcco",
    "...oCCCsCCCCsCo.",
    "...osssssssso...",
    "....ooooooo.....",
    "................",
]

if __name__ == "__main__":
    ham, cake = draw(HAM, HAM_PAL), draw(CAKE, CAKE_PAL)
    if "--write" in sys.argv:
        ham.save(TEX / "ember_glazed_ham.png"); cake.save(TEX / "honey_cake_slice.png"); print("written")
    else:
        ham.save("/tmp/ham.png"); cake.save("/tmp/cake.png")
        ref = ",".join(f"/tmp/ref7a/fd_{n}.png" for n in ("honey_glazed_ham", "steak_and_potatoes", "cake_slice", "apple_pie_slice"))
        for gs in (2, 6):
            subprocess.run([sys.executable, str(ROOT / "tools/quality/slot_preview.py"), f"/tmp/fd_food_x{gs}.png", str(gs),
                            "Farmer's Delight=" + ref, "ours=/tmp/ham.png,/tmp/cake.png"], check=True)
