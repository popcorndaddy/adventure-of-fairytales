"""The Nectar Still block (phase 7a), second design (owner, 24 Dec: the glass wasn't framed all the way round and the
first design was bland). Redrawn from scratch.

A brick hearth with an arched fire mouth (Farmer's Delight's stove and the vanilla furnace for how a lit opening reads),
a riveted copper pot with a brass bee plate, a glass head framed on every edge and corner in copper (the brew shows
inside, drawn by NectarStillRenderer), a copper cap, and a swan neck that runs out over the front and down into a small
receiving flask on the hearth. Copper as vanilla shades it with a little verdigris; honey wax dripped down the pot.

Painted in block space: the model uses automatic UVs, so a face shows the part of its texture under where it sits.

    python3 tools/quality/batch7/still_art.py            # preview textures (then still_view.py for 3D)
    python3 tools/quality/batch7/still_art.py --write    # textures, model, blockstate, item model, after approval
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from pix import draw, strip  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / "mysticalbees-mod/res/assets/mysticalbees"

COP = {"k": "#4f261b", "D": "#7a3b28", "d": "#99503a", "m": "#b26247", "M": "#c87456", "l": "#d67b5b", "L": "#e88b70",
       "H": "#f6b096", "p": "#3d8670", "P": "#6bbfa3", "y": "#f7c94a", "Y": "#d9952a", "u": "#a6621c",
       "b": "#e8c050", "B": "#b98a2a", "n": "#7a5414", "w": "#fff0b8", "x": "#2b1a10"}
BRICK = {"g": "#3b2c28", "G": "#4c3a34", "b": "#6e382b", "B": "#844434", "c": "#9c5440", "C": "#b0644d", "e": "#c4765c",
         "s": "#5a5552", "S": "#77716d", "T": "#938c87", "x": "#1c1210", "r": "#5a1d0c", "o": "#c2410f", "O": "#ef7a1d",
         "f": "#ffb43c", "F": "#ffe48a"}
GLASS = {"w": "#f0fbfa", "a": "#c6e6e9", "s": "#93c4cf", "t": "#6f9fa9"}

POT = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "kLLLHLLLLLLHLLLk",
    "kdddLdddddLddddk",
    "lMyMMMlMMMMMlMMd",
    "lMyMMlMMMMHMMMmd",
    "LMYMMMMMlMMMMmmd",
    "kdpdLdddddLddpdk",
    "kDDDDDDDDDDDDDDk",
    "................",
    "................",
    "................",
    "................",
]
POT_FRONT = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "kLLLHLLLLLLHLLLk",
    "kdddLdddddLddddk",
    "lMyMMMnBbBnMMMmd",
    "lMyMMnbwbbBnMMmd",
    "LMYMMMnBBBnMMmmd",
    "kdpdLdddddLddpdk",
    "kDDDDDDDDDDDDDDk",
    "................",
    "................",
    "................",
    "................",
]
POT_TOP = [
    "................",
    "................",
    "................",
    "...kDDDDDDDDDk..",
    "...DLLLLLLLLLD..",
    "...DLMMMMMMMlD..",
    "...DLMdddddmlD..",
    "...DLMdkkkdmlD..",
    "...DLMdkkkdmlD..",
    "...DLMdkkkdmlD..",
    "...DLMdddddmlD..",
    "...DlmmmmmmmmD..",
    "...kDDDDDDDDDk..",
    "................",
    "................",
    "................",
]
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
    "STTTTTTSTTTTTTTS",
    "cBGeCCCCcBGeCCCC",
    "cbGCccccbbGCcccc",
    "gsssssssssssssss",
]
HEARTH_TOP = [
    "STTTTTTTTTTTTTTS",
    "TSSSSSSSSSSSSSST",
    "TSsssssssssssSST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsGGGGGGGGGGsST",
    "TSsssssssssssSST",
    "TSSSSSSSSSSSSSST",
    "STTTTTTTTTTTTTTS",
]
# the fire mouth, four frames for a soft flicker (an arch of stone, embers at the back, flames licking up)
FIRE = [
    ["STTTTSSSSSSTTTTS", "cBGeSxxxxxxSCCCC", "cbGSxrOfOorxSccc", "gsssxoFfFfoxssss"],
    ["STTTTSSSSSSTTTTS", "cBGeSxxxrxxSCCCC", "cbGSxrofOOrxSccc", "gsssxoffFFoxssss"],
    ["STTTTSSSSSSTTTTS", "cBGeSxxxxxxSCCCC", "cbGSxroOfOrxSccc", "gsssxOfFfFoxssss"],
    ["STTTTSSSSSSTTTTS", "cBGeSxrxxxxSCCCC", "cbGSxrOOforxSccc", "gsssxoFFffOxssss"],
]
GLASS_TEX = [
    "................",
    "a...............",
    ".....w..........",
    "....wa..........",
    "....a.........s.",
    ".............st.",
    "................",
    "..........a.....",
    "................",
    "...s............",
    "................",
    "................",
    "........w.......",
    ".......wa.......",
    "................",
    "............t...",
]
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
# the receiving flask: vanilla's glass shades, half full of honey
FLASK_PAL = {"H": "#d4e5f7", "L": "#b3cfec", "M": "#8badd0", "D": "#5d8fc2", "h": "#ffd32d", "o": "#ff9116", "r": "#d76f18", "R": "#ba5f1b"}
FLASK = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".......LM.......",
    "......HLMD......",
    "......LhoD......",
    "......Lhor......",
    "......MorR......",
    "......DDDD......",
    "................",
    "................",
]

TEXTURES = {"nectar_still_pot": (POT, COP), "nectar_still_pot_front": (POT_FRONT, COP), "nectar_still_pot_top": (POT_TOP, COP),
            "nectar_still_hearth": (HEARTH, BRICK), "nectar_still_hearth_top": (HEARTH_TOP, BRICK),
            "nectar_still_glass": (GLASS_TEX, GLASS), "nectar_still_copper": (COPPER, COP), "nectar_still_flask": (FLASK, FLASK_PAL)}


def fire_frames():
    frames = []
    for f in FIRE:
        rows = HEARTH[:12] + f
        frames.append(draw(rows, BRICK))
    return frames


def el(frm, to, faces, name=None):
    e = {"from": frm, "to": to, "faces": {f: {"texture": "#" + t} for f, t in faces.items()}}
    if name: e["name"] = name
    return e


def model():
    all6 = lambda t: {k: t for k in ("north", "south", "east", "west", "up", "down")}
    side4 = lambda t: {k: t for k in ("north", "south", "east", "west")}
    els = [
        el([0.5, 0, 0.5], [15.5, 4, 15.5], {**side4("hearth"), "north": "hearth_front", "up": "hearth_top", "down": "hearth_top"}, "hearth"),
        el([4, 4, 4], [12, 5, 12], side4("pot"), "pot foot"),
        el([3, 5, 3], [13, 10, 13], {**side4("pot"), "north": "pot_front", "up": "pot_top", "down": "pot_top"}, "pot"),
        el([4, 10, 4], [12, 11, 12], {**side4("pot"), "up": "pot_top"}, "pot shoulder"),
        el([4.5, 11, 4.5], [11.5, 11.75, 11.5], all6("copper"), "glass collar"),
        el([4.75, 11.75, 4.75], [11.25, 15, 11.25], {**side4("glass"), "up": "glass"}, "glass head"),
    ]
    for x, z in ((4.25, 4.25), (10.75, 4.25), (4.25, 10.75), (10.75, 10.75)):
        els.append(el([x, 11.75, z], [x + 1, 15, z + 1], all6("copper"), "glass rib"))
    els += [
        el([4.25, 15, 4.25], [11.75, 15.5, 5.25], all6("copper"), "top frame north"),
        el([4.25, 15, 10.75], [11.75, 15.5, 11.75], all6("copper"), "top frame south"),
        el([4.25, 15, 5.25], [5.25, 15.5, 10.75], all6("copper"), "top frame west"),
        el([10.75, 15, 5.25], [11.75, 15.5, 10.75], all6("copper"), "top frame east"),
        el([6, 15.5, 6], [10, 16, 10], all6("copper"), "cap"),
        el([7.25, 14, 1.5], [8.75, 15.25, 4.25], all6("copper"), "swan neck"),
        el([7.25, 8, 1.5], [8.75, 14, 2.75], all6("copper"), "down pipe"),
        el([6.5, 4, 0.75], [9.5, 7, 3.75], {**side4("flask"), "up": "flask"}, "flask"),
        el([7.5, 7, 1.75], [8.5, 8, 2.75], side4("flask"), "flask neck"),
    ]
    tex = {"particle": "mysticalbees:block/nectar_still_pot"}
    for k in ("pot", "pot_front", "pot_top", "hearth", "hearth_front", "hearth_top", "glass", "copper", "flask"):
        tex[k] = f"mysticalbees:block/nectar_still_{k}"
    return {"parent": "minecraft:block/block", "render_type": "minecraft:translucent", "textures": tex, "elements": els}


def blockstate():
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    return {"variants": {f"facing={f}": ({"model": "mysticalbees:block/nectar_still"} | ({"y": r} if r else {})) for f, r in rot.items()}}


if __name__ == "__main__":
    imgs = {n: draw(g, p) for n, (g, p) in TEXTURES.items()}
    frames = fire_frames()
    if "--write" in sys.argv:
        out = RES / "textures/block"
        for n, im in imgs.items(): im.save(out / f"{n}.png")
        strip(frames).save(out / "nectar_still_hearth_front.png")
        (out / "nectar_still_hearth_front.png.mcmeta").write_text(json.dumps({"animation": {"frametime": 4, "interpolate": False}}) + "\n")
        (RES / "models/block/nectar_still.json").write_text(json.dumps(model(), indent=1) + "\n")
        (RES / "blockstates/nectar_still.json").write_text(json.dumps(blockstate(), indent=1) + "\n")
        (RES / "models/item/nectar_still.json").write_text(json.dumps({"parent": "mysticalbees:block/nectar_still"}, indent=1) + "\n")
        print("written")
    else:
        Path("/tmp/still_tex").mkdir(exist_ok=True)
        for f in Path("/tmp/still_tex").glob("*.png"): f.unlink()
        for n, im in imgs.items(): im.save(f"/tmp/still_tex/{n}.png")
        frames[0].save("/tmp/still_tex/nectar_still_hearth_front.png")
        Path("/tmp/still_tex/model.json").write_text(json.dumps(model()))
        print("/tmp/still_tex")
