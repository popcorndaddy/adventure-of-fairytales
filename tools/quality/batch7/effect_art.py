"""Effect icons for the two effects only tonics give (phase 7a), 18x18 like vanilla's mob_effect icons.

Research: vanilla Resistance and Fire Resistance share one shield, Fire Resistance adds a flame inside. Frost Ward follows
that: the same shield in ice blues with a snowflake inside. Hush (your steps make no vibration) is a pair of footprints in
the Deep Dark's sculk teal, a faint cyan glow on their edges.

    python3 tools/quality/batch7/effect_art.py            # preview
    python3 tools/quality/batch7/effect_art.py --write    # into the mod, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/mob_effect"

FROST = [
    "..................",
    "...aaa......aaa...",
    "..abbcaaaaaacbba..",
    "..adcbbeeeebbcda..",
    "..adfccccccccfda..",
    "..adfccccwccccda..",
    "..ahfcwcwcwcccha..",
    "..ahfccwwwccccha..",
    "..ihfwwwXwwwcfhi..",
    "..ihdccwwwcccdhi..",
    "..igdcwcwcwccdgi..",
    "...idfccwcccfdi...",
    "...ihfccccccfhi...",
    "....idfccccfdi....",
    ".....igdffdgi.....",
    "......iggggi......",
    ".......iiii.......",
    "..................",
]
FROST_PAL = {"a": "#234d66", "b": "#b9dcec", "c": "#6fa6c4", "d": "#3f7a9c", "e": "#d3ecf6", "f": "#5790b0",
             "g": "#1e4a63", "h": "#2f6584", "i": "#0f2a38", "w": "#f6fdff", "X": "#a8ecff"}
HUSH = [
    "..................",
    "..........oooo....",
    ".........ohgShso..",
    ".........oSSSSso..",
    ".........oSSSsso..",
    "..........oSsso...",
    "...........oo.....",
    "..oooo....oSso....",
    ".ohgShso..oSso....",
    ".oSSSSso...oo.....",
    ".oSSSsso..........",
    "..oSsso...........",
    "...oo.............",
    "..oSso............",
    "..oSso............",
    "...oo.............",
    "..................",
    "..................",
]
HUSH_PAL = {"o": "#05252a", "S": "#0f5d68", "s": "#0a414a", "h": "#2aa7ad", "g": "#7cf2ec"}

if __name__ == "__main__":
    frost, hush = draw(FROST, FROST_PAL), draw(HUSH, HUSH_PAL)
    if "--write" in sys.argv:
        OUT.mkdir(parents=True, exist_ok=True)
        frost.save(OUT / "frost_ward.png"); hush.save(OUT / "hush.png"); print("written")
    else:
        from PIL import Image, ImageDraw
        icons = [Image.open(f"/tmp/ref7a/{n}.png").convert("RGBA") for n in ("resistance", "fire_resistance", "night_vision")] + [frost, hush]
        names = ["Resistance", "Fire Res.", "Night Vision", "Frost Ward", "Hush"]
        S = 6
        sheet = Image.new("RGBA", (len(icons) * (18 * S + 20) + 20, 18 * S + 60), (60, 60, 60, 255))
        d = ImageDraw.Draw(sheet)
        for i, (im, n) in enumerate(zip(icons, names)):
            x = 20 + i * (18 * S + 20)
            sheet.alpha_composite(im.resize((18 * S, 18 * S), Image.NEAREST), (x, 30))
            d.text((x, 10), n, fill=(255, 255, 255, 255))
        sheet.save("/tmp/effects_x6.png"); print("/tmp/effects_x6.png")
