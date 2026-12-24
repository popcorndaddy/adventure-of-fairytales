"""The Nectar Still block (phase 7a): a copper pot on a little brick hearth, a glass head on top where the brew shows
(drawn by NectarStillRenderer), and a copper swan neck out to a spout at the front. Magic-workshop, not machinery.

Research: vanilla copper block and cut copper (palette and the way plates are shaded), bricks, glass, the brewing stand
and the cauldron (an open pot read at a glance). Each texture is painted in block space: the model uses automatic UVs,
so a face shows the part of its texture under where it sits in the block.

    python3 tools/quality/batch7/still_art.py            # preview (textures and a 3D view)
    python3 tools/quality/batch7/still_art.py --write    # textures, model and blockstate into the mod, after approval
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / "mysticalbees-mod/res/assets/mysticalbees"

# copper as vanilla shades it, a touch of verdigris where it has aged, honey wax where the brew has dripped
COP = {"k": "#5a2c20", "D": "#7f3f2b", "d": "#9a5038", "m": "#b26247", "M": "#c87456", "l": "#d67b5b", "L": "#e3826c",
       "H": "#f3a789", "p": "#3f8a74", "P": "#69bba0", "y": "#f7c94a", "Y": "#d9952a", "r": "#8a3a24"}
BRICK = {"g": "#4a3a36", "G": "#5c4943", "b": "#7a3f30", "B": "#8f4c3a", "c": "#a45a45", "C": "#b86c54", "e": "#c97b60",
         "f": "#ffb347", "F": "#ffe08a", "o": "#e2611b", "O": "#9c2f12", "x": "#2a1d1a"}
GLASS = {"k": "#5a2c20", "d": "#9a5038", "M": "#c87456", "L": "#e3826c", "H": "#f3a789",
         "w": "#e9f7f6", "a": "#b9dde2", "s": "#8bc1cd", "t": "#6e9ea8"}

# the pot: riveted copper plates, a seam down the middle, aged at the rivets, honey dripped down from the rim
POT = [
    "LLLLLLLHLLLLLLLL",
    "lMMMMMMlMMMMMMMl",
    "lMMMlMMlMMMMlMMd",
    "dmmmmmmdmmmmmmmd",
    "kDkDkDkDkDkDkDkk",
    "HLyLLLLHLLLLLLLl",
    "lMyMMMMlMMHMMMMd",
    "lMYMlMMlMMMMMMMd",
    "LHMMMMMlMLMMMMMd",
    "lMMMMMMlMMMMMMmd",
    "lMMMMlMlMMMMMmmd",
    "lMMMMMMdMMMMmmmd",
    "dHkDmPmdmmmkPDmd",
    "dmpmmmmdmmmmpmmD",
    "DmmmmmmDmmmmmmmD",
    "kDDDDDDkDDDDDDDk",
]
POT_TOP = [
    "kDDDDDDDDDDDDDDk",
    "DLLLLLLLLLLLLLLD",
    "DLMMMMMMMMMMMMlD",
    "DLMddddddddddmlD",
    "DLMdkkkkkkkkdmlD",
    "DLMdk......kdmlD",
    "DLMdk......kdmlD",
    "DLMdk......kdmlD",
    "DLMdk......kdmlD",
    "DLMdk......kdmlD",
    "DLMdk......kdmlD",
    "DLMdkkkkkkkkdmlD",
    "DLMddddddddddmlD",
    "DlmmmmmmmmmmmmmD",
    "DmmmmmmmmmmmmmmD",
    "kDDDDDDDDDDDDDDk",
]
# the hearth: small dark-fired bricks, and on the front a fire mouth with embers
HEARTH = [
    "gGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGgGGGGGGGgGGGG",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "bbgbbbbbbbgbbbbb",
    "GGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGgGGGGGGGgGGGG",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "bbgbbbbbbbgbbbbb",
]
HEARTH_FRONT = [
    "gGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGgGGGGGGGgGGGG",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "bbgbbbbbbbgbbbbb",
    "GGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGGGGGgGGGGGGGG",
    "cBGeCxxxxxxeCCCC",
    "cbGCxOoOOoxCcccc",
    "bbgbxofFFoxbbbbb",
]
HEARTH_TOP = [
    "gGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGgGGGGGGGgGGGG",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "bbgbbbbbbbgbbbbb",
    "GGGGGGGgGGGGGGGg",
    "GeCCCcBGeCCCCcBG",
    "GCccccbGCcccccbG",
    "gbbbbbbgbbbbbbbg",
    "GGGgGGGGGGGgGGGG",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "bbgbbbbbbbgbbbbb",
]
# the glass head: clear glass with a pale glint, held in a copper frame (bands top and bottom, posts at the corners)
GLASS_HEAD = [
    "................",
    "kddkddddddddkddk",
    "dL.dLw......d.Md",
    "dL.dwa......d.Md",
    "dL.dL......sd.Md",
    "dL.dL.....std.Md",
    "kddkddddddddkddk",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
]
# plain worn copper for the lid, the swan neck and the spout
COPPER = [
    "HLLLLLLHLLLLLLLl",
    "LMMMMlMMMMMMlMMd",
    "LMMMMMMMMMMMMMMd",
    "lMMlMMMMMMMMMMmd",
    "LMMMMMMMMMlMMMmd",
    "lMMMMMMMMMMMMmmd",
    "LMMMMMMlMMMMMmmd",
    "lMMMMMMMMMMMmmmd",
    "LMlMMMMMMMMMmmmd",
    "lMMMMMMMMMMmmmmd",
    "lMMMMMMMMlMmmmmd",
    "lMMMMMMMMMmmmmPd",
    "lMMMMMMMMmmmmpmd",
    "dmmmmmmmmmmmmmmd",
    "dmmmmmmmmmmmmmmD",
    "DDDDDDDDDDDDDDDk",
]

TEXTURES = {"nectar_still_pot": (POT, COP), "nectar_still_pot_top": (POT_TOP, COP), "nectar_still_hearth": (HEARTH, BRICK),
            "nectar_still_hearth_front": (HEARTH_FRONT, BRICK), "nectar_still_hearth_top": (HEARTH_TOP, BRICK),
            "nectar_still_glass": (GLASS_HEAD, GLASS), "nectar_still_copper": (COPPER, COP)}


def el(frm, to, faces, name=None):
    e = {"from": frm, "to": to, "faces": {f: {"texture": "#" + t} for f, t in faces.items()}}
    if name: e["name"] = name
    return e


def model():
    side4 = lambda t: {"north": t, "south": t, "east": t, "west": t}
    hearth = el([2, 0, 2], [14, 3, 14], {**side4("hearth"), "north": "hearth_front", "up": "hearth_top", "down": "hearth_top"}, "hearth")
    pot = el([3, 3, 3], [13, 10, 13], {**side4("pot"), "up": "pot_top"}, "pot")
    band = el([2.5, 7, 2.5], [13.5, 8, 13.5], {**side4("copper"), "up": "copper", "down": "copper"}, "band")
    glass = el([4, 10, 4], [12, 15, 12], {**side4("glass")}, "glass head")
    lid = el([5, 15, 5], [11, 16, 11], {**side4("copper"), "up": "copper", "down": "copper"}, "lid")
    knob = el([7, 16, 7], [9, 16.5, 9], {**side4("copper"), "up": "copper"}, "knob")
    neck = el([7, 13, 1.5], [9, 14.5, 4], {"east": "copper", "west": "copper", "up": "copper", "down": "copper", "north": "copper"}, "swan neck")
    spout = el([7, 10.5, 1.5], [9, 13, 3], {"east": "copper", "west": "copper", "north": "copper", "south": "copper", "down": "copper"}, "spout")
    lip = el([6.5, 10, 1], [9.5, 10.5, 3.5], {"east": "copper", "west": "copper", "north": "copper", "south": "copper", "down": "copper", "up": "copper"}, "spout lip")
    tex = {"particle": "mysticalbees:block/nectar_still_pot"}
    for k in ("pot", "pot_top", "hearth", "hearth_front", "hearth_top", "glass", "copper"):
        tex[k] = f"mysticalbees:block/nectar_still_{k}"
    return {"parent": "minecraft:block/block", "render_type": "minecraft:translucent", "textures": tex,
            "elements": [hearth, pot, band, glass, lid, knob, neck, spout, lip]}


def blockstate():
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    return {"variants": {f"facing={f}": ({"model": "mysticalbees:block/nectar_still"} | ({"y": r} if r else {})) for f, r in rot.items()}}


if __name__ == "__main__":
    imgs = {n: draw(g, p) for n, (g, p) in TEXTURES.items()}
    if "--write" in sys.argv:
        for n, im in imgs.items(): im.save(RES / "textures/block" / f"{n}.png")
        (RES / "models/block/nectar_still.json").write_text(json.dumps(model(), indent=1) + "\n")
        (RES / "blockstates/nectar_still.json").write_text(json.dumps(blockstate(), indent=1) + "\n")
        (RES / "models/item/nectar_still.json").write_text(json.dumps({"parent": "mysticalbees:block/nectar_still"}, indent=1) + "\n")
        print("written")
    else:
        from PIL import Image
        Path("/tmp/still_tex").mkdir(exist_ok=True)
        for n, im in imgs.items(): im.save(f"/tmp/still_tex/{n}.png")
        Path("/tmp/still_tex/model.json").write_text(json.dumps(model()))
        print("/tmp/still_tex")
