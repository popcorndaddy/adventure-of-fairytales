"""Batch 6: the seven Dragon Bee Nests, drawn in the approved nest way (rework_b3/nest_art.py: a bee nest's stacked
layers, ringed top, round entrance holes and base band, from the Meadow Nest) in each dragon's own scales.

Every one is a nest of overlapping dragon scales in its dragon's colours, its bands of honey cells in the dragon's
accent colour, sitting in a band of hoard gold: a stage 5 dragon guards it among its treasure (owner, 28 Dec).

    python3 tools/quality/rework_b6/dragon_nest_art.py           # preview sheet
    python3 tools/quality/rework_b6/dragon_nest_art.py --write   # writes the block textures, after approval
"""
from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import batch1_nest_art as n1  # noqa: E402
import meadow_nest_art as mn  # noqa: E402
from batch2_nest_art import _rows  # noqa: E402
from pix import draw  # noqa: E402
import importlib.util  # noqa: E402

spec = importlib.util.spec_from_file_location("dba", HERE / "dragon_bee_art.py")
dba = importlib.util.module_from_spec(spec); spec.loader.exec_module(dba)

SIDE = [   # overlapping dragon scales (each row offset half a scale, lit at its top-left), a band in the dragon's
           # accent colour with honey glints (like its bee's bands), more scales, then the hoard gold it sits in
    "fabbfabbfabbfabb",
    "abccabccabccabcc",
    "bcddbcddbcddbcdd",
    "bbfabbfabbfabbfa",
    "ccabccabccabccab",
    "ddbcddbcddbcddbc",
    "fabbfabbfabbfabb",
    "abccabccabccabcc",
    "QQQQQQQQQQQQQQQQ",
    "PyPPPPyPPPPPyPPP",
    "QPQQQPQQQQPQQQPQ",
    "bbfabbfabbfabbfa",
    "ddbcddbcddbcddbc",
    "wvywwvkwywvwwyvw",
    "vwvvywvvwvvyvwvv",
    "kkkkkkkkkkkkkkkk",
]
BOTTOM_MAP = {"a": "w", "b": "w", "c": "v", "y": "v", "P": "v", "Q": "v", "e": "k", "f": "k"}


def darker(hexc, k=0.7):
    r, g, b = (int(hexc[i:i + 2], 16) for i in (1, 3, 5))
    return "#%02x%02x%02x" % (int(r * k), int(g * k), int(b * k))


def palette(sp):
    p, *_ = dba.DRAGONS[sp]
    return {"a": p["H"], "b": p["L"], "c": p["M"], "d": p["S"], "e": p["D"], "f": darker(p["D"]),
            "P": p["b"], "Q": p["k"], "o": p["n"], "y": "#ffe27a", "p": "#fff6d0",
            "w": "#f8d24a", "v": "#d9a72c", "k": "#8a5c14",
            "h": darker(p["D"], 0.5), "H": darker(p["D"], 0.3), "G": p["b"], "g": p["n"]}


def nest(sp):
    pal = palette(sp)
    front = mn.stamp(mn.stamp(SIDE, mn.HOLE, 9, 3), mn.HOLE, 1, 9)
    return {"front": draw(front, pal), "side": draw(SIDE, pal), "top": draw(mn.TOP, pal),
            "bottom": draw(_rows(mn.TOP, BOTTOM_MAP), pal)}


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v1")
    n1.NAMES = {f"{k}_dragon": f"{dba.DRAGONS[k + '_dragon'][2].replace(' Bee', '')} Nest" for k in
                ("fire", "ice", "lightning", "dune", "astral", "thorn", "umbral")}
    n1.SETTING = {k: ("gold_block", "below") for k in n1.NAMES}
    sets = {k: nest(k) for k in n1.NAMES}
    if "--write" in sys.argv:
        for k, imgs in sets.items(): n1.write(k, imgs)
    out = n1.preview(sets, "rework_b6_tmp")
    target = Path("/tmp/dragon_bees") / f"dragon_nests_{tag}.png"
    target.parent.mkdir(exist_ok=True)
    import shutil; shutil.move(str(out), target)
    print(target)
