"""Wild nests for the batch 2 bees, each drawn as its own design (owner, 22 Dec: "the nests can vary in design ...
be a little creative with them"), not on the Meadow Nest's straw drawing. Studied from vanilla's basalt, soul soil,
bone block, sculk, sculk catalyst and sculk shrieker; nothing copied. The Ember Bee has no nest: it only comes from
Cinder Bees near lava (owner, 22 Dec: "Lava only").

- Cinder Nest (nether wastes, basalt deltas): a chunk of basalt columns split by glowing magma seams; the bees use an
  ember-lit hollow in the front and the glowing point where the column tops meet.
- Grave Nest (soul sand valleys): soul soil with bones stacked through it like an ossuary wall; the front is a skull
  whose eye sockets glow soul blue (the bees go in through the eyes), and crossed bones on top.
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


# ---------------------------------------------------------------- Cinder Nest
CINDER_PAL = {"1": "#c3bcb8", "2": "#9c9590", "3": "#7b7470", "4": "#5c5653", "5": "#423d3b", "6": "#2b2827",
              "m": "#ff9a3a", "M": "#e8601a", "r": "#b8360f", "R": "#6e1a0c", "y": "#ffd36b", "h": "#1a0b07"}
CINDER_SIDE = [
    "1236122361236123",
    "2346233462346234",
    "234r23346234M234",
    "244M23446234m234",
    "23462334r244M234",
    "23462434M2346244",
    "23462334m2346234",
    "334r2334M2346234",
    "234M23346334r234",
    "234m23446234M234",
    "23462334r234m244",
    "24462334M2346234",
    "234r233462346234",
    "234M33346234r334",
    "3456344563456345",
    "4566455664566456"]
CINDER_HOLE = ["..hhhh..",
               ".hRrrRh.",
               "hRrMMrRh",
               "hrMmymrh",
               "hRrMMrRh",
               ".hhhhhh."]
_CELL = ["2122212", "1233321", "2334332", "2343432", "2334332", "1233321", "2122212"]
_TOP = [c + "66" + c for c in _CELL] + ["666M66666666r666", "66r6666M666666M6"] + [c + "66" + c for c in _CELL]
CINDER_TOP = stamp(_TOP, [".hh.", "hMyh", "hymh", ".hh."], 6, 6)


def cinder():
    return {"front": draw(stamp(CINDER_SIDE, CINDER_HOLE, 4, 6), CINDER_PAL), "side": draw(CINDER_SIDE, CINDER_PAL),
            "top": draw(CINDER_TOP, CINDER_PAL),
            "bottom": draw(recolour(_TOP, {"1": "3", "2": "4", "3": "5", "4": "5", "M": "6", "r": "6"}), CINDER_PAL)}


# ---------------------------------------------------------------- Grave Nest
GRAVE_PAL = {"1": "#8a6f5c", "2": "#6e5646", "3": "#574235", "4": "#413128", "5": "#2c201a",
             "o": "#f2ecdc", "O": "#d6cdb4", "B": "#b2a98d", "h": "#120c0a",
             "q": "#6fe9f2", "Q": "#2fb8c4"}
GRAVE_SIDE = [
    "2232122321232212",
    "3223212q32321223",
    "2321232212232321",
    "1232232312322232",
    "2oo3223212322oo3",
    "oOOooooooooooOOo",
    "2OB3232212232BO2",
    "3223212232321223",
    "2321232212232321",
    "1232q32312322232",
    "2oo3223212322oo3",
    "oOOooooooooooOOo",
    "2OB3232212232BO2",
    "3223212232321223",
    "4332343323433234",
    "5443454434544345"]
GRAVE_FRONT = [
    "2232122321232212",
    "3223BOOOOOOB3223",
    "232BOooooooOB321",
    "12BOooooooooOB32",
    "23BooooooooooB22",
    "32BOhhhOOhhhOB23",
    "21BOhqhOOhqhOB12",
    "32BOhQhOOhQhOB23",
    "23BOOhhOOhhOOB32",
    "32BOooOhhOooOB23",
    "21BBOooOOooOBB12",
    "322BhOhOhOhOB232",
    "2323BOhOhOhB3223",
    "32232BBBBBB32232",
    "4332343323433234",
    "5443454434544345"]
GRAVE_TOP = [
    "oO322123221232Oo",
    "1oO2321223212Oo1",
    "23oO32122321Oo32",
    "322oO321232Oo212",
    "2321oO2123Oo2321",
    "32122oO22Oo23212",
    "212321oOOo232121",
    "321232OqQO232123",
    "212321OQqO121232",
    "232123oOOo321232",
    "21232Oo22oO12321",
    "3212Oo2321oO2123",
    "232Oo321232oO232",
    "21Oo32122321oO12",
    "3Oo2321223212oO3",
    "Oo232122321232oO"]


def grave():
    bottom = recolour(GRAVE_SIDE[:4] * 4, {"1": "3", "2": "4", "3": "4", "q": "4"})
    return {"front": draw(GRAVE_FRONT, GRAVE_PAL), "side": draw(GRAVE_SIDE, GRAVE_PAL),
            "top": draw(GRAVE_TOP, GRAVE_PAL), "bottom": draw(bottom, GRAVE_PAL)}


# ---------------------------------------------------------------- Echo Nest
ECHO_PAL = {"1": "#1f4a56", "2": "#163a45", "3": "#102d36", "4": "#0b2129", "5": "#06161c",
            "c": "#1fbdb4", "C": "#4fe3d6", "W": "#c9fff8", "p": "#cfd9c0", "P": "#a8b39a", "h": "#010406"}
ECHO_SIDE = [
    "1223212232123221",
    "2312C32123212332",
    "3221232321c32123",
    "2132123213C21232",
    "3213212323212321",
    "2c23212321232c23",
    "32C2123232123C32",
    "2321232c21232123",
    "3212323C32123212",
    "2123212c21232123",
    "3212c32123212c32",
    "23213C2321232C23",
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
    target = out.with_name("batch2_nests_v2.png")
    out.replace(target)
    print(target)
