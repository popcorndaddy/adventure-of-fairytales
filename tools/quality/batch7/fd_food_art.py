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
# Honey Cake Slice, third try (owner, 24 Dec: start from the existing asset, never a new shape): Farmer's Delight's own
# Cake Slice, recoloured. Chocolate sponge becomes golden honey sponge, the cherry becomes a honey drop, and honey runs over
# the frosting. Read from Farmer's Delight 1.20's source (github.com/vectorwing/FarmersDelight, branch 1.20, ~/ref/fd).
FD = Path("/home/user/ref/fd")
CAKE_MAP = {
    "#97491a": "#d58b2c", "#7f3a1d": "#b06a1f", "#af5823": "#e9a23d", "#592510": "#7a4512", "#c7825b": "#f2bd5a",
    "#d5c8ac": "#f1d48a", "#f0735a": "#ffd25e", "#e83535": "#f6a81f", "#b02132": "#c2700f",
}


def fd_texture(name):
    import io, subprocess
    data = subprocess.run(["git", "-C", str(FD), "show", f"HEAD:src/main/resources/assets/farmersdelight/textures/item/{name}.png"],
                          capture_output=True, check=True).stdout
    from PIL import Image
    return Image.open(io.BytesIO(data)).convert("RGBA")


def honey_cake():
    im = fd_texture("cake_slice"); px = im.load()
    m = {tuple(int(k[i:i + 2], 16) for i in (1, 3, 5)): tuple(int(v[i:i + 2], 16) for i in (1, 3, 5)) for k, v in CAKE_MAP.items()}
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3] and p[:3] in m: px[x, y] = m[p[:3]] + (p[3],)
    return im


if __name__ == "__main__":
    ham, cake = draw(HAM, HAM_PAL), honey_cake()
    if "--write" in sys.argv:
        ham.save(TEX / "ember_glazed_ham.png"); cake.save(TEX / "honey_cake_slice.png"); print("written")
    else:
        ham.save("/tmp/ham.png"); cake.save("/tmp/cake.png")
        ref = ",".join(f"/tmp/ref7a/fd_{n}.png" for n in ("honey_glazed_ham", "steak_and_potatoes", "cake_slice", "apple_pie_slice"))
        for gs in (2, 6):
            subprocess.run([sys.executable, str(ROOT / "tools/quality/slot_preview.py"), f"/tmp/fd_food_x{gs}.png", str(gs),
                            "Farmer's Delight=" + ref, "ours=/tmp/ham.png,/tmp/cake.png"], check=True)
