"""The Moon Nest, batch 3's wild nest (high on mountains, above y 120), drawn in the batch 2 way: a bee nest's build
(stacked layers, ringed top, round entrance holes, a base band, from the approved Meadow Nest) in its own materials,
with something of its own tucked in (owner, 22 Dec, on the batch 2 nests: "they are still bees", "be a little
creative with them"). Studied from vanilla's calcite, amethyst block and amethyst buds; nothing copied.

- Moon Nest: a little geode made into a bee nest. Pale calcite layers over a smooth basalt base, small amethyst
  crystals growing out of the layer seams, a row of amethyst cells in the middle layer, entrance holes rimmed with
  amethyst and a gold crescent moon set into its front. Its top is the geode broken open: a basalt rim, a calcite ring
  and an amethyst heart with a crescent in it. The Frost Bee
  has no nest: it only comes from Rime Bees kept in the Twilight Forest or the Ice Maze.

    python3 tools/quality/batch3_nest_art.py           # preview sheet
    python3 tools/quality/batch3_nest_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_nest_art as n1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402
from batch2_nest_art import _rows  # noqa: E402
from pix import draw  # noqa: E402

# layers tinted moonbeam lilac, the Moon Bee's body (owner, 22 Dec: "can you make it a little more purple")
MOON_PAL = {"a": "#efe8fa", "b": "#dcd0f0", "c": "#c5b5e3", "d": "#a995cf", "e": "#8c76b6", "f": "#6c5796",
            "G": "#c99cf2", "g": "#8a5ec7",                      # amethyst buds in the seams
            "P": "#a874dc", "Q": "#6b42a3", "y": "#f2e3ff",      # amethyst cells: crystal, its shade, a glint
            "p": "#d9c4f5", "o": "#9d7ad0",
            "m": "#f2c94c", "M": "#b8901f",                      # the gold crescent
            "h": "#3a2c4c", "H": "#1e1630",                      # entrance holes
            "w": "#5a5d68", "v": "#4a4d57", "k": "#3b3d46"}      # smooth basalt base, as a geode's shell
MOON_SIDE = _rows(mn.SIDE, None, {
    3: "effGfeegffeeGegf",
    7: "fGfeegefffGffgff",
    8: "ccPcbcopcbccPcbc",
    9: "cPyPgcpyPgcPyPgc",
    10: "ddQdgddQdgddQdgd"})
# a crescent opening to the right, between the two holes
CRESCENT = [".mm.", "mM..", "m...", "mM..", ".mm."]
HOLE = ["..ggg.", ".gHHHg", "gHHHHg", ".gggg."]
MOON_TOP = [
    "kkkkkkkkkkkkkkkk",
    "kvvvvvvvvvvvvvvk",
    "kvaaaabaaabaaavk",
    "kvabbbbbbbbbbavk",
    "kvabQQQQQQQQbavk",
    "kvabQPPgPPgPbavk",
    "kvabQPyPmmPgbavk",
    "kvabQgPmPPPPbavk",
    "kvabQPPmPPyPbavk",
    "kvabQPyPmmPgbavk",
    "kvabQgPPPPPPbavk",
    "kvabQQQQQQQQbavk",
    "kvabbbbbbbbbbavk",
    "kvaaabaaaabaaavk",
    "kvvvvvvvvvvvvvvk",
    "kkkkkkkkkkkkkkkk"]


def moon():
    front = mn.stamp(mn.stamp(mn.stamp(MOON_SIDE, HOLE, 9, 3), HOLE, 1, 11), CRESCENT, 3, 2)
    bottom = _rows(mn.TOP, {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"})
    return {"front": draw(front, MOON_PAL), "side": draw(MOON_SIDE, MOON_PAL), "top": draw(MOON_TOP, MOON_PAL),
            "bottom": draw(bottom, MOON_PAL)}


NAMES = {"moon": "Moon Nest"}
SETTING = {"moon": ("stone", "below")}

if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    n1.NAMES, n1.SETTING = NAMES, SETTING
    n1.VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo
    sets = {"moon": moon()}
    if "--write" in sys.argv:
        for kind, imgs in sets.items():
            n1.write(kind, imgs)
    out = n1.preview(sets, "batch3_tmp")   # its own name, so batch 1's preview is never overwritten
    target = out.with_name(f"batch3_nests_{tag}.png")
    out.replace(target)
    print(target)
