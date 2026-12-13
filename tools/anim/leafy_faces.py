"""Leafy's mood faces: extra face sets on his head (same pixel language as his friendly and scared faces: small blocks
coloured from the swatches at texture row 33), switched by mood in LeafyTravelerRenderer.Model. Rebuilding replaces
the previous mood-face bones, so it can be re-run.

    python3 tools/anim/leafy_faces.py [--write]      (always writes the front-on preview to /tmp/leafy_faces.png)
"""
import copy
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import anim

GEO = anim.RES / "geo/leafy_traveler.geo.json"
# brows use the tan of his mouth: the darker brow swatch barely shows on his face
SW = {"eye": 194, "rim": 197, "pupil": 200, "shine": 203, "mouth": 206, "brow": 206, "dark": 215}
Z = {"eye": -4.49, "rim": -4.49, "pupil": -4.63, "shine": -4.73, "mouth": -4.49, "brow": -4.49, "dark": -4.55}
D = {"eye": 0.29, "rim": 0.29, "pupil": 0.17, "shine": 0.17, "mouth": 0.18, "brow": 0.24, "dark": 0.14}
EYES = (-2.15, 2.15)          # eye centres (x), as his friendly eyes
# no happy face: his usual face already reads as happy (owner, 12 Dec 2026); a happy Leafy keeps it
FACES = ("sad_face", "nervous_face", "curious_face", "sleepy_face")
EYE_KINDS = {194, 197, 200, 203, 215}     # eye, rim, pupil, shine, lid: these go in "<face>_eyes" so blinking squashes only them
PUPIL_KINDS = {200, 203}                  # pupil and shine: these go in "<face>_pupils" so his gaze can move them
ALL_BONES = FACES + tuple(f.replace("_face", "_eyes") for f in FACES) + tuple(f.replace("_face", "_pupils") for f in FACES) + ("friendly_pupils",)


def c(x, y, w, h, kind):
    u = SW[kind]
    face = {"uv": [u, 33], "uv_size": [1, 1]}
    return {"origin": [round(x, 3), round(y, 3), Z[kind]], "size": [round(w, 3), round(h, 3), D[kind]],
            "uv": {"north": face, "south": face, "east": face, "west": face, "up": {"uv": [u + 1, 34], "uv_size": [-1, -1]},
                   "down": {"uv": [u + 1, 34], "uv_size": [-1, -1]}}}


def sad():
    cubes = []
    for cx in EYES:
        out = -1 if cx < 0 else 1                     # the brow slopes down toward the outside
        cubes += [c(cx - 1.08, 15.08, 2.16, 1.35, "eye"), c(cx - 0.62, 15.15, 1.24, 1.0, "pupil"), c(cx - 0.32, 15.7, 0.5, 0.42, "shine"),
                  c(cx - 1.08, 16.38, 2.16, 0.22, "dark"),                          # heavy upper lid
                  c(cx + (0.15 if out < 0 else -0.85), 17.05, 0.7, 0.28, "brow"), c(cx + (-0.75 if out < 0 else 0.05), 16.78, 0.7, 0.28, "brow")]
    cubes += [c(-0.6, 14.5, 1.2, 0.24, "mouth"), c(-0.86, 14.28, 0.3, 0.26, "mouth"), c(0.56, 14.28, 0.3, 0.26, "mouth")]   # small frown
    return cubes


def nervous():
    cubes = []
    for cx in EYES:
        inner = 1 if cx < 0 else -1                   # worried brows: the inner ends lift
        cubes += [c(cx - 1.15, 14.95, 2.3, 2.45, "eye"), c(cx - 1.15, 17.2, 2.3, 0.2, "rim"),
                  c(cx - 0.45, 15.55, 0.9, 1.0, "pupil"), c(cx - 0.1, 16.15, 0.42, 0.4, "shine"),
                  c(cx + (0.05 if inner > 0 else -0.75), 18.0, 0.7, 0.28, "brow"), c(cx + (-0.75 if inner > 0 else 0.05), 17.72, 0.7, 0.28, "brow")]
    cubes += [c(-0.62, 14.36, 0.42, 0.22, "mouth"), c(-0.21, 14.52, 0.42, 0.22, "mouth"), c(0.2, 14.36, 0.42, 0.22, "mouth")]   # wobbly
    return cubes


def curious():
    cubes = []
    for i, cx in enumerate(EYES):
        if i == 0:                                    # the ordinary eye
            cubes += [c(cx - 1.08, 15.08, 2.16, 2.15, "eye"), c(cx - 0.5, 15.45, 1.4, 1.6, "pupil"), c(cx + 0.35, 16.4, 0.55, 0.5, "shine"),
                      c(cx - 0.75, 17.55, 1.5, 0.26, "brow")]
        else:                                         # the bigger, interested eye with its brow raised
            cubes += [c(cx - 1.25, 14.95, 2.5, 2.55, "eye"), c(cx - 0.62, 15.35, 1.55, 1.85, "pupil"), c(cx + 0.28, 16.5, 0.6, 0.55, "shine"),
                      c(cx - 0.9, 18.05, 0.7, 0.28, "brow"), c(cx - 0.2, 18.28, 0.7, 0.28, "brow")]
    cubes += [c(-0.3, 14.2, 0.6, 0.6, "mouth"), c(-0.15, 14.35, 0.3, 0.3, "dark")]           # a little "o"
    return cubes


def sleepy():
    cubes = []
    for cx in EYES:                                   # closed lids, curving down at the ends
        cubes += [c(cx - 0.8, 15.55, 1.6, 0.3, "eye"), c(cx - 1.05, 15.38, 0.32, 0.3, "eye"), c(cx + 0.73, 15.38, 0.32, 0.3, "eye")]
    cubes += [c(-0.35, 14.4, 0.7, 0.22, "mouth")]
    return cubes


BUILD = {"sad_face": sad, "nervous_face": nervous, "curious_face": curious, "sleepy_face": sleepy}


OLD_FRIENDLY_PUPILS = []


def build():
    data = json.load(open(GEO))
    g = data["minecraft:geometry"][0]
    g["bones"] = [b for b in g["bones"] if b["name"] not in ALL_BONES and b["name"] not in ("happy_face", "happy_eyes")]
    friendly = next(b for b in g["bones"] if b["name"] == "friendly_face")
    for name, f in BUILD.items():
        cubes = f()
        eyes = [q for q in cubes if q["uv"]["north"]["uv"][0] in EYE_KINDS]
        rest = [q for q in cubes if q not in eyes]
        g["bones"].append({"name": name, "parent": "head", "pivot": list(friendly["pivot"]), "cubes": rest})
        # blink pivot: the middle of the eyes, so a blink closes toward the centre line
        ys = [q["origin"][1] for q in eyes] + [q["origin"][1] + q["size"][1] for q in eyes]
        mid = round((min(ys) + max(ys)) / 2, 3) if ys else 16.0
        lids = [q for q in eyes if q["uv"]["north"]["uv"][0] not in PUPIL_KINDS]
        pupils = [q for q in eyes if q not in lids]
        g["bones"].append({"name": name.replace("_face", "_eyes"), "parent": name, "pivot": [0, mid, -4.5], "cubes": lids})
        if pupils:
            g["bones"].append({"name": name.replace("_face", "_pupils"), "parent": name.replace("_face", "_eyes"), "pivot": [0, mid, -4.5], "cubes": pupils})
    # his usual eyes: the same split, done in place so they look exactly as before
    fe = next(b for b in g["bones"] if b["name"] == "friendly_eyes")
    moved = [q for q in fe["cubes"] if q["uv"]["north"]["uv"][0] in PUPIL_KINDS]
    if moved:
        fe["cubes"] = [q for q in fe["cubes"] if q not in moved]
        g["bones"].append({"name": "friendly_pupils", "parent": "friendly_eyes", "pivot": list(fe["pivot"]), "cubes": moved})
    else:  # re-run: the pupils were split off before; keep that bone as it was
        g["bones"].append(OLD_FRIENDLY_PUPILS[0])
    return data


def preview(data, out="/tmp/leafy_faces.png"):
    import geo_render
    from PIL import Image, ImageDraw
    tmp = Path("/tmp/leafy_faces.geo.json"); json.dump(data, open(tmp, "w"))
    tex = anim.RES / "textures/entity/leafy_traveler.png"
    always_hidden = ["scared_face", "pack_peek"]
    shots = [("friendly (today)", [b for b in ALL_BONES if b != "friendly_pupils"])]
    for f in FACES:
        mine = (f, f.replace("_face", "_eyes"), f.replace("_face", "_pupils"))
        shots.append((f.replace("_face", ""), [x for x in ALL_BONES if x not in mine] + ["friendly_face", "friendly_eyes"]))
    W = 260
    sheet = Image.new("RGBA", (W * len(shots), W + 22), (236, 232, 222, 255))
    d = ImageDraw.Draw(sheet)
    for i, (label, hide) in enumerate(shots):
        im = geo_render.render(tmp, tex, size=(W, W), yaw=0, pitch=0, scale=26, center=(0, 16.2), hide=hide + always_hidden)
        sheet.alpha_composite(im, (i * W, 0))
        d.text((i * W + 8, W + 4), label, fill=(40, 30, 20, 255))
    sheet.save(out)
    return out


if __name__ == "__main__":
    data = build()
    print(preview(data))
    if "--write" in sys.argv:
        json.dump(data, open(GEO, "w"), indent=1)
        print("written", GEO)
