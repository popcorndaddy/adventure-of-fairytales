"""First-person view check for held items (owner's test list, 24 Dec: the Tempest Spear blocks the view, the Soul Scythe
is too small). Projects an item model the way 1.20.1's ItemInHandRenderer does (arm offset 0.56, -0.52, -0.72, then
the model's display transform: translate, rotate XYZ, scale, then -0.5 centring; 70 degree FOV, 16:9), and draws the
item's silhouette beside a vanilla iron sword for scale. Not a render: shape and size only.

    python3 tools/quality/hud/held_view.py
"""
from __future__ import annotations

import json
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[3]
MODELS = ROOT / "mysticalbees-mod/res/assets/mysticalbees/models/item"
TEX = ROOT / "mysticalbees-mod/res/assets/mysticalbees/textures/item"
W, H = 640, 360


def rot(rx, ry, rz):
    a, b, c = map(math.radians, (-rx, -ry, -rz))   # matches what the game shows (sword tip up and to the left)
    X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Y = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    Z = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return X @ Y @ Z


def box_faces(f, t, r=None):
    f, t = np.array(f, float), np.array(t, float)
    c = [np.array([x, y, z]) for x in (f[0], t[0]) for y in (f[1], t[1]) for z in (f[2], t[2])]
    if r:
        ax = {"x": (1, 0, 0), "y": (0, 1, 0), "z": (0, 0, 1)}[r["axis"]]
        R = rot(*(np.array(ax) * r["angle"]))
        o = np.array(r["origin"], float)
        c = [R @ (p - o) + o for p in c]
    idx = [(0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5)]
    return [[c[i] for i in q] for q in idx]


def sprite_faces(path, frame=0):
    im = Image.open(path).convert("RGBA")
    n = im.width
    im = im.crop((0, frame * n, n, frame * n + n))
    s = 16 / n
    out = []
    for y in range(n):
        for x in range(n):
            if im.getpixel((x, y))[3] > 0:
                x0, y0 = x * s, 16 - (y + 1) * s
                out.append(([np.array(p) for p in ((x0, y0, 8), (x0 + s, y0, 8), (x0 + s, y0 + s, 8), (x0, y0 + s, 8))],
                            im.getpixel((x, y))[:3]))
    return out


def project(faces, disp, img, colour):
    g = ImageDraw.Draw(img)
    t = np.array(disp.get("translation", [0, 0, 0]), float) / 16
    R = rot(*disp.get("rotation", [0, 0, 0]))
    s = np.array(disp.get("scale", [1, 1, 1]), float)
    arm = np.array([0.56, -0.52, -0.72])
    f = 1 / math.tan(math.radians(70) / 2)
    for quad, col in faces:
        pts = []
        for p in quad:
            q = arm + t + R @ ((p / 16 - 0.5) * s)
            if q[2] >= -0.05:
                break
            pts.append((W / 2 + q[0] / -q[2] * f * H / 2, H / 2 - q[1] / -q[2] * f * H / 2))
        else:
            g.polygon(pts, fill=col or colour)


def model_faces(name):
    d = json.loads((MODELS / f"{name}.json").read_text())
    if "elements" in d:
        return [(q, None) for e in d["elements"] for q in box_faces(e["from"], e["to"], e.get("rotation"))], d.get("display", {})
    return sprite_faces(TEX / f"{name}.png"), d.get("display", {})


HANDHELD_FP = {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68] * 3}


def view(name, disp=None, label=""):
    img = Image.new("RGB", (W, H), (110, 140, 100))
    faces, d = model_faces(name)
    project(faces, disp or d.get("firstperson_righthand", HANDHELD_FP), img, (200, 220, 240))
    ImageDraw.Draw(img).text((8, 8), label or name, fill=(255, 255, 255))
    ImageDraw.Draw(img).line([(W / 2 - 6, H / 2), (W / 2 + 6, H / 2)], fill=(255, 255, 255))
    ImageDraw.Draw(img).line([(W / 2, H / 2 - 6), (W / 2, H / 2 + 6)], fill=(255, 255, 255))
    return img


if __name__ == "__main__":
    import sys
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("/tmp/held_view.png")
    sword = Image.new("RGB", (W, H), (110, 140, 100))
    project([(q, (200, 200, 210)) for q, _ in sprite_faces("/tmp/iron_sword.png")], HANDHELD_FP, sword, None)
    ImageDraw.Draw(sword).text((8, 8), "vanilla iron sword", fill=(255, 255, 255))
    tiles = [sword, view("tempest_spear", label="Tempest Spear"), view("soul_scythe", label="Soul Scythe")]
    sheet = Image.new("RGB", (W * len(tiles), H))
    for i, t in enumerate(tiles):
        sheet.paste(t, (i * W, 0))
    sheet.save(out)
    print(out)
