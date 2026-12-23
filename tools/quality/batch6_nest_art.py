"""The Thunder Nest (phase 6, approved 13 Dec: wild Thunder Bee nests in the Aether's storm clouds), drawn in the
approved nest way: a bee nest's build (stacked layers, ringed top, round entrance holes, a base band, from the Meadow
Nest) in its own materials, with something of its own. Studied from the Aether's cold, blue and golden aerclouds (soft,
near-flat cloud whites) and vanilla's bee nest; nothing copied.

- Thunder Nest: a nest built from packed storm cloud. Charcoal and rain-grey cloud layers, a yellow lightning zigzag
  crackling along each seam, a row of charged comb cells, entrance holes rimmed in electric yellow, a rain-dark base.
  Its top is a cloud swirl round a lightning bolt. It sits on top of the Aether's aerclouds.

    python3 tools/quality/batch6_nest_art.py           # preview sheet
    python3 tools/quality/batch6_nest_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import shutil
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_nest_art as n1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402
from batch2_nest_art import _rows  # noqa: E402
from pix import draw  # noqa: E402

# storm-cloud layers in the Thunder Bee's charcoal, light to dark; its electric yellow for the lightning
THUNDER_PAL = {"A": "#eef2f8", "a": "#d3dae6", "b": "#aeb8c9", "c": "#8893a7", "d": "#677186", "e": "#4c5468", "f": "#363c4b",
               "m": "#fff47e", "M": "#ffd93f", "o": "#c9961a",          # lightning: bright, mid, its shade
               "P": "#ffe066", "Q": "#b88a12", "y": "#fffbe0",          # charged cells: crystal, shade, glint
               "h": "#2a2e38", "H": "#15171d",                          # entrance holes
               "w": "#3d4350", "v": "#30353f", "k": "#22262e"}          # rain-dark base band
THUNDER_SIDE = [   # three puffy cloud bands, each lit on top and shadowed below; one thin bolt zigzags down through them
    ".AaA..AaaA...AaA".replace(".", "b"),
    "aabaaaabaaaaabaa",
    "ccbcccccbccccbcc",
    "ddcddmMddcdddcdd",
    "eedddddMmdddedde",
    "AaAbbAaaMbAaAbbA",
    "aaabaaaaaMaabaaa",
    "cccbcccmMcccbccc",
    "ddddcddMddcddddd",
    "eededdMmeeddeede",
    "bAaAbbAMaAbbbAaA",
    "aaaabaaamaaabaaa",
    "ccccbccccMcccbcc",
    "wvvwwwvvvwvwwwww",
    "vvwvvvvvwvvvvvvv",
    "kkkkkkkkkkkkkkkk",
]
HOLE = ["..hhh.", ".hHHHh", "hHHHHh", ".hooh."]   # dark holes with a faint charged glow at the lip
THUNDER_TOP = [   # a cloud swirl seen from above, round a lightning bolt
    "ffeffeeffffeefff",
    "fbbbbcbbbcbbbbbf",
    "fbaaabaaabaaaabe",
    "fbabbbccccbbabbf",
    "fbabcdddddddcbcf",
    "ebabcdeemMedcabe",
    "fcbbcdemMeedcabf",
    "fbabcdmMMMedcbbf",
    "fbabcdeeMmedcbcf",
    "ebabcdeMmeedcabe",
    "fcbbcdMmeeedcabf",
    "fbabcdddddddcbbf",
    "fbabbbccccbbabcf",
    "fbaaaabaaabaaabf",
    "fbbbcbbbbcbbbbbf",
    "fffeeffffeeffeff",
]


def thunder():
    front = mn.stamp(mn.stamp(THUNDER_SIDE, HOLE, 9, 3), HOLE, 1, 11)
    bottom = _rows(mn.TOP, {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"})
    return {"front": draw(front, THUNDER_PAL), "side": draw(THUNDER_SIDE, THUNDER_PAL), "top": draw(THUNDER_TOP, THUNDER_PAL),
            "bottom": draw(bottom, THUNDER_PAL)}


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    ref = Path("/tmp/nest_refs"); ref.mkdir(exist_ok=True)
    shutil.copy("/tmp/cold_aercloud.png", ref / "cold_aercloud.png")   # the Aether's cloud, studied only, never copied in
    n1.NAMES, n1.SETTING, n1.VAN = {"thunder": "Thunder Nest"}, {"thunder": ("cold_aercloud", "below")}, ref
    sets = {"thunder": thunder()}
    if "--write" in sys.argv:
        n1.write("thunder", sets["thunder"])
    out = n1.preview(sets, "batch6_tmp")
    target = out.with_name(f"thunder_nest_{tag}.png")
    out.replace(target)
    print(target)
