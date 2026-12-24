"""Nectar Still tonics (phase 7a): the drinkable tonic and the splash tonic, drawn by hand on 16x16 grids.

Research: vanilla potion, splash potion, honey bottle and glass bottle (1.20.1). Ours must read as "a tonic", not a
recoloured potion: a squat round flask with a honey-wax seal dripping down the neck (the still is a bee still). The splash
tonic keeps vanilla's splash language (neck tipped to the side) so players know it throws. Layer 0 is glass and seal,
layer 1 the liquid in greys, tinted in game by the tonic's colour exactly as vanilla tints potion_overlay.

    python3 tools/quality/batch7/tonic_art.py            # preview
    python3 tools/quality/batch7/tonic_art.py --write    # into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
PREVIEW = Path("/mnt/project-files/aof-previews/mystical-bees")

# glass: vanilla's own four bottle shades; seal: honey wax, warm and saturated in shadow, paler and yellower in light
PAL = {"H": "#d4e5f7", "L": "#b3cfec", "M": "#8badd0", "D": "#5d8fc2",
       "a": "#fff1a8", "b": "#f7c94a", "c": "#d9952a", "d": "#a6621c",
       "p": "#c79a63", "q": "#9c7243", "r": "#6f4f2d"}
LIQ = {"w": "#ffffff", "l": "#dedede", "m": "#c5c5c5", "s": "#9a9a9a", "k": "#6e6e6e"}

TONIC = [
    "................",
    "................",
    "......pppq......",
    "......pqqr......",
    ".....abbbbc.....",
    "......Hbcd......",
    "......Hc.D......",
    ".....HL...MD....",
    "....HL.....MD...",
    "...HL.......MD..",
    "...L.........D..",
    "...L.........D..",
    "...L.........D..",
    "...M........D...",
    "....M......D....",
    ".....DDDDDD.....",
]
LIQUID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".....wllllls....",
    "....lwmmmmmsk...",
    "....lwmmmmmsk...",
    "....lmmmmmssk...",
    "....smmmmssk....",
    ".....kssssk.....",
    "................",
]
TONIC_LIQ = LIQUID
SPLASH = [
    "................",
    "................",
    "..........ppq...",
    ".........pqqr...",
    "........abbbc...",
    "........Hbcd....",
    ".......HLc.D....",
    ".....HLL..MD....",
    "....HL.....MD...",
    "...HL.......MD..",
    "...L.........D..",
    "...L.........D..",
    "...L.........D..",
    "...M........D...",
    "....M......D....",
    ".....DDDDDD.....",
]
SPLASH_LIQ = LIQUID


def tint(liq: Image.Image, colour: int) -> Image.Image:
    r, g, b = (colour >> 16) & 255, (colour >> 8) & 255, colour & 255
    out = liq.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]: px[x, y] = (p[0] * r // 255, p[1] * g // 255, p[2] * b // 255, p[3])
    return out


def compose(glass, liq, colour):
    im = Image.new("RGBA", (16, 16)); im.alpha_composite(tint(draw(liq, LIQ), colour)); im.alpha_composite(draw(glass, PAL))
    return im


if __name__ == "__main__":
    if "--write" in sys.argv:
        draw(TONIC, PAL).save(TEX / "tonic.png"); draw(TONIC_LIQ, LIQ).save(TEX / "tonic_overlay.png")
        draw(SPLASH, PAL).save(TEX / "splash_tonic.png"); draw(SPLASH_LIQ, LIQ).save(TEX / "splash_tonic_overlay.png")
        print("written")
    else:
        sys.path.insert(0, str(ROOT / "mysticalbees-mod/src"))
        colours = [0x7CC243, 0xF5B02E, 0xC9D6FF, 0x5FCBFF, 0xE8642C, 0x9FE3F5, 0x5DA132, 0x2A6F78, 0xD9A441, 0x8F6BFF]
        tmp = Path("/tmp/tonic_tiles"); tmp.mkdir(exist_ok=True)
        files = []
        for i, c in enumerate(colours):
            compose(TONIC, TONIC_LIQ, c).save(tmp / f"t{i}.png"); files.append(str(tmp / f"t{i}.png"))
        sfiles = []
        for i, c in enumerate(colours[3:7]):
            compose(SPLASH, SPLASH_LIQ, c).save(tmp / f"s{i}.png"); sfiles.append(str(tmp / f"s{i}.png"))
        ref = [f"/tmp/ref7a/{n}.png" for n in ("potion", "splash_potion", "honey_bottle")]
        import subprocess
        for gs, name in ((2, "tonic_slots_x2.png"), (6, "tonic_slots_x6.png")):
            subprocess.run([sys.executable, str(ROOT / "tools/quality/slot_preview.py"), f"/tmp/{name}", str(gs),
                            "vanilla=" + ",".join(ref), "tonics=" + ",".join(files[:5]), "tonics 2=" + ",".join(files[5:]),
                            "splash=" + ",".join(sfiles)], check=True)
