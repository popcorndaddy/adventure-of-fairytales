"""Wild nests for the batch 2 bees, each drawn as its own design (owner, 22 Dec: "the nests can vary in design ...
be a little creative with them"), not on the Meadow Nest's straw drawing. Studied from vanilla's basalt, soul soil,
bone block, sculk, sculk catalyst and sculk shrieker; nothing copied. The Ember Bee has no nest: it only comes from
Cinder Bees near lava (owner, 22 Dec: "Lava only").

- Cinder Nest (nether wastes, basalt deltas): a bee nest of basalt and ash layers whose seams glow like magma, with
  a row of ember-lit comb cells and ember-lit holes.
- Grave Nest (soul sand valleys): a bee nest of soul-soil layers with soul-fire glints, a bone and a tiny skull
  tucked into its middle layer, and soul-lit holes.
- Echo Nest (deep dark): a lump of sculk with glowing veins; its front is a shrieker-like mouth rimmed with pale plates
  and glowing sculk inside.

    python3 tools/quality/batch2_nest_art.py           # preview sheet
    python3 tools/quality/batch2_nest_art.py --write   # also writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_nest_art as n1  # noqa: E402
from pix import draw  # noqa: E402


def stamp(rows, st, x0, y0):
    rows = [list(r) for r in rows]
    for y, line in enumerate(st):
        for x, ch in enumerate(line):
            if ch != ".":
                rows[y0 + y][x0 + x] = ch
    return ["".join(r) for r in rows]


def recolour(rows, mapping):
    return [r.translate(str.maketrans(mapping)) for r in rows]


# ---------------------------------------------------------------- Cinder and Grave Nests
# Owner, 22 Dec, on the first two tries: "echo nest is cool, i do not like the other two, give me a good in between,
# they are still bees". So these keep a bee nest's build (stacked layers, ringed top, round entrance holes, a base band,
# all from the approved Meadow Nest) and change what it is made of and what is tucked into it.
import meadow_nest_art as mn  # noqa: E402

def _rows(grid, mapping=None, replace=None):
    rows = [r.translate(str.maketrans(mapping)) if mapping else r for r in grid]
    for i, r in (replace or {}).items():
        rows[i] = r
    return rows


# basalt and ash layers; the seams between them glow like magma; a row of glowing comb cells in place of flowers
CINDER_PAL = {"a": "#c3bcb8", "b": "#9c9590", "c": "#7b7470", "d": "#5c5653", "e": "#423d3b", "f": "#2b2827",
              "m": "#ff9a3a", "M": "#e8601a", "y": "#ffd36b", "o": "#6e1a0c",
              "h": "#2a1510", "H": "#b8360f", "w": "#3a2f31", "v": "#2b2224", "k": "#1c1517"}
CINDER_SIDE = _rows(mn.SIDE, {"G": "d", "g": "d"}, {
    3: "effMeeeffmeefeMf",
    7: "fMffeemffffMfeff",
    8: "cbomocbcbomocomo",
    9: "dcmymdcdcmymdmym",
    10: "dbomodddbomodomo",
    11: "ffMfffmffffffMff",
    12: "dddcddddcddddccd",
    13: "wvvwwwvvvwwwvvww"})
CINDER_TOP = _rows(mn.TOP, {"P": "M", "Q": "o"})


def cinder():
    front = mn.stamp(mn.stamp(CINDER_SIDE, mn.HOLE, 9, 3), mn.HOLE, 1, 11)
    bottom = _rows(mn.TOP, {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"})
    return {"front": draw(front, CINDER_PAL), "side": draw(CINDER_SIDE, CINDER_PAL),
            "top": draw(CINDER_TOP, CINDER_PAL), "bottom": draw(bottom, CINDER_PAL)}


# soul-soil layers with soul-fire glints; a bone and a tiny skull tucked into the middle layer; soul-lit holes
GRAVE_PAL = {"a": "#9a8472", "b": "#806a59", "c": "#6a5546", "d": "#523f33", "e": "#3f3027", "f": "#2c201a",
             "o": "#f2ecdc", "O": "#d6cdb4", "B": "#b2a98d", "q": "#6fe9f2", "Q": "#2fb8c4",
             "h": "#120c0a", "H": "#123f44", "w": "#4a3a2e", "v": "#3a2d24", "k": "#241a14", "y": "#6fe9f2"}
GRAVE_SIDE = _rows(mn.SIDE, {"G": "q", "g": "c"}, {
    8: "ccocbccoccoOOOoc",
    9: "coOOOOOOocOqOqOc",
    10: "ddBddddBdddOhOdd",
    12: "dddqddddddddcccd",
    13: "wvvwwwvvvwqwwwww"})
GRAVE_TOP = _rows(mn.TOP, {"P": "O", "Q": "B"})


def grave():
    front = mn.stamp(mn.stamp(GRAVE_SIDE, mn.HOLE, 9, 3), mn.HOLE, 1, 11)
    bottom = _rows(mn.TOP, {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"})
    return {"front": draw(front, GRAVE_PAL), "side": draw(GRAVE_SIDE, GRAVE_PAL),
            "top": draw(GRAVE_TOP, GRAVE_PAL), "bottom": draw(bottom, GRAVE_PAL)}


# ---------------------------------------------------------------- Echo Nest (rows 3, 7 and 11 are a bee nest's layer seams;
# owner, 22 Dec: "add the hive stripes to the echo one")
ECHO_PAL = {"1": "#1f4a56", "2": "#163a45", "3": "#102d36", "4": "#0b2129", "5": "#06161c",
            "c": "#1fbdb4", "C": "#4fe3d6", "W": "#c9fff8", "p": "#cfd9c0", "P": "#a8b39a", "h": "#010406"}
ECHO_SIDE = [
    "1223212232123221",
    "2312C32123212332",
    "3221232321c32123",
    "5445545c45544554",
    "1213212121212121",
    "2c23212321232c23",
    "32C2123232123C32",
    "54454c5445445C45",
    "1212121C12121212",
    "2123212c21232123",
    "3212c32123212c32",
    "5544c5455454c545",
    "3232123232123232",
    "4323434c23434323",
    "4434343443434434",
    "5454545545454545"]
ECHO_MOUTH = ["pP......Pp",
              "P..hhhh..P",
              "..hhcchh..",
              ".hhcCCchh.",
              ".hcCWWCch.",
              ".hcCWWCch.",
              ".hhcCCchh.",
              "..hhcchh..",
              "P..hhhh..P",
              "pP......Pp"]
ECHO_TOP_RING = ["..pp..", ".hcch.", "pcWWcp", "pcWWcp", ".hcch.", "..pp.."]


def echo():
    bottom = recolour(ECHO_SIDE, {"1": "3", "2": "4", "c": "3", "C": "3"})
    return {"front": draw(stamp(ECHO_SIDE, ECHO_MOUTH, 3, 3), ECHO_PAL), "side": draw(ECHO_SIDE, ECHO_PAL),
            "top": draw(stamp(ECHO_SIDE, ECHO_TOP_RING, 5, 5), ECHO_PAL), "bottom": draw(bottom, ECHO_PAL)}


NAMES = {"cinder": "Cinder Nest", "grave": "Grave Nest", "echo": "Echo Nest"}
SETTING = {"cinder": ("netherrack", "below"), "grave": ("soul_soil", "below"), "echo": ("sculk", "below")}

if __name__ == "__main__":
    n1.NAMES, n1.SETTING = NAMES, SETTING
    n1.VAN = Path("/tmp/mca/assets/minecraft/textures/block")   # vanilla 1.20.1 references, never copied into the repo
    sets = {"cinder": cinder(), "grave": grave(), "echo": echo()}
    if "--write" in sys.argv:
        for kind, imgs in sets.items():
            n1.write(kind, imgs)
    out = n1.preview(sets, "batch2_tmp")   # its own name, so batch 1's preview is never overwritten
    target = out.with_name("batch2_nests_v4.png")
    out.replace(target)
    print(target)
