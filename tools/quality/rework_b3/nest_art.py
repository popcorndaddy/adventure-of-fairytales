"""The set bees' rare wild nests (rework batch 3; owner, 27 Dec: a nest of its own for each, "sure"), drawn in the
approved nest way: a bee nest's build (stacked layers, ringed top, round entrance holes, a base band, from the Meadow
Nest) in its own materials, with something of its own. The Thunder Nest (phase 6) already exists.

- Ember Nest (basalt deltas, on basalt and blackstone): dark cooled basalt layers cracked open by two glowing cracks
  that run down from its top, molten comb cells, holes lit from inside; its top is a little crater round a pool of
  lava. Darker and hotter than the Cinder Nest's ash-grey layers and ember seams.
- Frost Nest (the Twilight Forest's snowy forest and glacier, Aquamirae's Ice Maze; on snow and ice): packed and blue
  ice layers with white rime along each seam, frost-crystal cells; its top a six-armed frost star.
- Grove Nest (lush caves, hanging from the ceiling): bark layers under a cap of moss, roots wound round the seams and
  hanging from the base, lichen cells; holes face down.
- Wraith Nest (soul sand valleys, on soul soil): pale bone layers bound with dusk-violet soul stone, soul-blue cells and
  holes that glow; its top a hollow ring like an empty eye. Paler and colder than the Grave Nest beside it.

    python3 tools/quality/rework_b3/nest_art.py           # preview sheet
    python3 tools/quality/rework_b3/nest_art.py --write   # writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import batch1_nest_art as n1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402
from batch2_nest_art import _rows  # noqa: E402
from pix import draw  # noqa: E402

BASE = {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"}

EMBER_PAL = {"a": "#6c6870", "b": "#56535b", "c": "#45434a", "d": "#36343b", "e": "#28262c", "f": "#1b1a1e",
             "m": "#ffb347", "M": "#ff7a1e", "y": "#ffe07a", "o": "#8a2a0c", "p": "#ffd08a", "P": "#ff9a3a", "Q": "#b8360f", "g": "#5c1a0a",
             "h": "#1a0e0b", "H": "#d4461a", "w": "#2e2a2c", "v": "#221f21", "k": "#151314"}
EMBER_SIDE = [   # cooled basalt layers, cracked open: two glowing cracks run down from the top, a few comb cells glow
    "aabbaaaaaabbmaaa",
    "abbbbaaaabbbMbba",
    "cccccbbbccdcMccd",
    "effffeeeffeeMMff",
    "bbbaaaabbbbbbMbb",
    "ccMcbbbbccccbMbc",
    "ddMMcccccddcbMcd",
    "fffMeeeffffffMff",
    "ccPMbccpcbccPMbc",
    "cPyPMcpypocPyMoc",
    "ddQdMddodgddQMgd",
    "fffffMffffffffMf",
    "dddcdMdddddddcMd",
    "wvvwwwMvvwwwwwMw",
    "vvwvvvvvwvvvvvvv",
    "kkkkkkkkkkkkkkkk",
]
EMBER_TOP = _rows(mn.TOP, {"P": "M", "Q": "m", "y": "y"})

FROST_PAL = {"a": "#e6f6ff", "b": "#bfe4f8", "c": "#93c9ec", "d": "#6aa6d9", "e": "#4a82bd", "f": "#315f99",
             "r": "#ffffff", "P": "#e9fbff", "Q": "#8fd8f5", "y": "#ffffff", "p": "#ffffff", "o": "#bfe6fa",
             "h": "#2b4c73", "H": "#16304f", "w": "#4c79a8", "v": "#3a6290", "k": "#2a4a70"}
FROST_SIDE = _rows(mn.SIDE, {"G": "r", "g": "b"}, {
    3: "efrffeeeffrfeeff",
    7: "fffefrefffffrfff",
    11: "ffrfffffrffffrff"})
FROST_TOP = [   # a six-armed frost star seen from above
    "ffeffeeffffeefff",
    "fbbbbcbbbcbbbbbf",
    "fbaaabaPaabaaabe",
    "fbabbbbPbbbbabbf",
    "fbaPbbbPbbbPbbcf",
    "ebabPbbPbbPbbabe",
    "fcbbbPbPbPbbcabf",
    "fbaPPPPyPPPPbbbf",
    "fbabbbPyPbbbbbcf",
    "ebabbPbPbPbbcabe",
    "fcbbPbbPbbPbcabf",
    "fbaPbbbPbbbPbbbf",
    "fbabbbbPbbbbabcf",
    "fbaaaabPaabaaabf",
    "fbbbcbbbbcbbbbbf",
    "fffeeffffeeffeff",
]

GROVE_PAL = {"a": "#a8bd68", "b": "#8aa04c", "c": "#6d8239", "d": "#7a5434", "e": "#5e4026", "f": "#432d1a",
             "r": "#8a6a44", "R": "#5a3f24", "P": "#d2d9a6", "Q": "#98a46a", "y": "#e3e9c0", "p": "#eef2d0", "o": "#b7c288",
             "h": "#1f160c", "H": "#100b06", "w": "#5e4026", "v": "#4a321d", "k": "#2f2012"}
GROVE_SIDE = _rows(mn.SIDE, {"G": "r", "g": "R"}, {
    0: "aabbaaaaaabbbaaa",
    1: "abbbbaaaabbbbbba",
    2: "ccrccbbbccrcccrc",
    3: "eRfffeerffeeeRff",
    7: "fffRerefffRffrff",
    11: "ffRfffrffRfffrff",
    13: "wvrwwwvRvwrwwwRw",
    14: "vRwvvrvvwvvRvvrv",
    15: "kRkkrkkkkRkkkrkk"})
GROVE_TOP = _rows(mn.TOP, {"P": "P", "Q": "Q", "y": "y"})

WRAITH_PAL = {"a": "#ece7f2", "b": "#d0c8de", "c": "#aea4c2", "d": "#7c6f9a", "e": "#5a4e78", "f": "#3b3254",
              "s": "#8a5cc4", "S": "#5c3a99", "P": "#8ff2ff", "Q": "#3fb5c8", "y": "#d8fbff", "p": "#d8fbff", "o": "#6fd6e6",
              "h": "#0f0a1a", "H": "#2fb8c4", "w": "#4a3f66", "v": "#3a3052", "k": "#271f3a"}
WRAITH_SIDE = _rows(mn.SIDE, {"G": "s", "g": "S"}, {
    3: "eSSffeeSffeSSeff",
    7: "fSfeSeefSffSfSff",
    11: "SffSffSffSffSffS"})
WRAITH_TOP = [   # a hollow ring like an empty eye, soul light in its middle
    "ffeffeeffffeefff",
    "fbbbbcbbbcbbbbbf",
    "fbaaabaaabaaaabe",
    "fbabbSSSSSSbabbf",
    "fbabSSeeeeSSbbcf",
    "ebaSSeffffeSSabe",
    "fcbSefQQQQfeSabf",
    "fbaSefQPPQfeSbbf",
    "fbaSefQPyQfeSbcf",
    "ebaSefQQQQfeSabe",
    "fcbSSeffffeSScbf",
    "fbabSSeeeeSSbbbf",
    "fbabbSSSSSSbabcf",
    "fbaaaabaaabaaabf",
    "fbbbcbbbbcbbbbbf",
    "fffeeffffeeffeff",
]


def nest(side, top, pal):
    front = mn.stamp(mn.stamp(side, mn.HOLE, 9, 3), mn.HOLE, 1, 11)
    bottom = _rows(mn.TOP, BASE)
    return {"front": draw(front, pal), "side": draw(side, pal), "top": draw(top, pal), "bottom": draw(bottom, pal)}


SETS = {"ember": (EMBER_SIDE, EMBER_TOP, EMBER_PAL), "frost": (FROST_SIDE, FROST_TOP, FROST_PAL),
        "grove": (GROVE_SIDE, GROVE_TOP, GROVE_PAL), "wraith": (WRAITH_SIDE, WRAITH_TOP, WRAITH_PAL)}

if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    n1.NAMES = {"ember": "Ember Nest", "frost": "Frost Nest", "grove": "Grove Nest", "wraith": "Wraith Nest"}
    n1.SETTING = {"ember": ("basalt_top", "below"), "frost": ("blue_ice", "below"), "grove": ("rooted_dirt", "above"),
                  "wraith": ("soul_soil", "below")}
    sets = {k: nest(*v) for k, v in SETS.items()}
    if "--write" in sys.argv:
        for k, imgs in sets.items(): n1.write(k + "_set", imgs)
    out = n1.preview(sets, "rework_b3_tmp")
    target = Path("/tmp/set_nests") / f"set_nests_{tag}.png"
    target.parent.mkdir(exist_ok=True)
    import shutil; shutil.move(str(out), target)
    print(target)
