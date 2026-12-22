"""The Mister (batch 3, steam garden): loaded with Mist Pollen by hand or hopper, it keeps every crop in a 5 by 5 patch
Thriving while it has pollen. Owner, 22 Dec, on a first try drawn as a full block: "the mister doesnt need to be shaped
like an actual block, get a little creative with it". So it is a model of its own, held to the owner's block rule
("everything should have that same effort": worn, shaded materials and real trims, not flat colour).

A garden sprinkler for magic pollen: a round honey-wood foot, a copper pipe, a glass globe held in a copper ring with
the Mist Pollen swirling inside (clear when it runs dry), a riveted copper cap, and on top a nozzle with two spray arms
that turn while it works, puffing mist from their tips. Studied from vanilla's beehive, copper, glass and lightning
rod, and Create's mechanical parts (nothing copied).

    python3 tools/quality/batch3_mister_art.py           # preview sheet and turning-arms animation
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import batch1_items_art as b1  # noqa: E402
import easter_egg_art as e  # noqa: E402
import meadow_bee_art as m  # noqa: E402

PAL = {"A": "#d2ad72", "B": "#c29d62", "C": "#af8f55", "D": "#987e47", "E": "#7e6237", "F": "#5e4626",
       "k": "#e3826c", "K": "#c87456", "q": "#a75a40", "Q": "#7a3e2a", "r": "#f0b49a",
       "v": "#5fa38f", "V": "#3f7d6c",
       "g": "#d0eae9", "G": "#8bc1cd", "W": "#ffffff",
       "m": "#e9ecef", "M": "#b8bec6", "n": "#7f8792", "o": "#ffc98f", "w": "#ffffff", ".": None}
e.PAL.update(PAL)


def _grid(w, h, fn):
    return ["".join(fn(x, y, w, h) for x in range(w)) for y in range(h)]


def wood(x, y, w, h):
    if y == h - 1:
        return "F"
    if x in (0, w - 1):
        return "E"
    return "ABCDCB"[(x * 3 + y * 5) % 6] if (x + y) % 4 else "C"


def copper(x, y, w, h):
    if y == 0 and h > 1:
        return "k"
    if (y == h - 1 and h > 1) or x == w - 1:
        return "q"
    if x == 0:
        return "k"
    if (x * 7 + y * 3) % 23 == 5:
        return "v"
    if w > 4 and h > 2 and x in (1, w - 2) and y in (1, h - 2):
        return "r"
    return "K"


def copper_top(x, y, w, h):
    if x in (0, w - 1) or y in (0, h - 1):
        return "Q" if (x + y) % 2 else "q"
    if (x, y) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        return "r"
    if (x * 5 + y * 3) % 17 == 4:
        return "v"
    return "K" if (x + y) % 3 else "k"


def glass(x, y, w, h):
    if x in (0, w - 1) or y in (0, h - 1):
        return "g" if (x + y) % 3 else "G"
    if (x, y) in ((1, 1), (2, 1), (1, 2)):
        return "W"
    return "."


def mist(x, y, w, h):
    k = (x * 13 + y * 7 + x * y) % 11
    return "o" if k == 0 else "w" if k in (1, 2) else "m" if k < 6 else "M" if k < 9 else "n"


def part(x, y, z, w, h, d, u, v, fn, top=None):
    faces = {"north": _grid(w, h, fn), "south": _grid(w, h, fn), "east": _grid(d, h, fn), "west": _grid(d, h, fn),
             "up": _grid(w, d, top or fn), "down": _grid(w, d, top or fn)}
    return (x, y, z, w, h, d, u, v, faces)


def parts(full=True, turned=False):
    out = [
        part(-5, 0, -5, 10, 2, 10, 0, 0, wood),                     # round honey-wood foot
        part(-1, 2, -1, 2, 6, 2, 40, 0, copper),                    # copper pipe
        part(-5, 8, -5, 10, 1, 10, 0, 12, copper, copper_top),      # the ring holding the globe
        part(-4, 9, -4, 8, 6, 8, 0, 24, glass),                     # the glass globe
        part(-3, 15, -3, 6, 1, 6, 32, 24, copper, copper_top),      # riveted cap
        part(-1, 16, -1, 2, 2, 2, 56, 24, copper),                  # nozzle
    ]
    if full:
        out.append(part(-3, 10, -3, 6, 4, 6, 40, 12, mist))        # Mist Pollen swirling inside
    # the two spray arms; the preview shows them turning by swapping lengths, in game they are one model spun smoothly
    a, b = (8, 6) if not turned else (6, 8)
    out += [part(-a / 2, 17, -0.5, a, 1, 1, 0, 40, copper), part(-0.5, 17, -b / 2, 1, 1, b, 20, 40, copper)]
    return out


def geo(ps, path):
    def uv(u, v, w, h, d):
        f5, f6, f8 = u + d, u + d + w, u + d + w + d
        faces = {"down": (f5, v, w, d), "up": (f6, v + d, w, -d), "west": (f5, v + d, -d, h),
                 "north": (f5, v + d, w, h), "east": (f8, v + d, -d, h), "south": (f8, v + d, w, h)}
        return {k: {"uv": [a, b], "uv_size": [c, ee]} for k, (a, b, c, ee) in faces.items()}

    cubes = [{"origin": [-(x + w), y, z], "size": [w, h, d], "uv": uv(u, v, w, h, d)} for x, y, z, w, h, d, u, v, _ in ps]
    doc = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": "geometry.mister", "texture_width": 64, "texture_height": 64},
        "bones": [{"name": "mister", "pivot": [0, 0, 0], "cubes": cubes}]}]}
    json.dump(doc, open(path, "w"))
    return path


def render(full=True, turned=False, yaw=28, pitch=-20, size=(300, 340), scale=12):
    ps = parts(full, turned)
    key = f"{int(full)}{int(turned)}"
    g = geo(ps, Path(f"/tmp/mister_{key}.geo.json"))
    t = Path(f"/tmp/mister_{key}.png")
    e.texture(ps).save(t)
    return m.geo_render.render(g, t, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 9))


def sheet(tag="v3"):
    W = 300
    sh = Image.new("RGBA", (W * 3, 470), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for i, (label, full, yaw) in enumerate((("With Mist Pollen", True, 28), ("Run dry", False, 28),
                                            ("From the side", True, 100))):
        d.text((i * W + 8, 6), label, fill=(255, 255, 255, 255))
        sh.alpha_composite(render(full, False, yaw=yaw), (i * W, 20))
    small = render(True, False, size=(60, 60), scale=2.6)
    sh.alpha_composite(small, (8, 380)); sh.alpha_composite(small.resize((120, 120), Image.NEAREST), (80, 350))
    d.text((210, 400), "true size in a slot, and 2x", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_mister_{tag}.png"
    sh.save(p)
    return p


def gif(tag="v3"):
    frames = []
    for k in range(8):
        im = render(True, k % 2 == 1, size=(260, 300))
        bg = Image.new("RGBA", im.size, (139, 139, 139, 255)); bg.alpha_composite(im)
        frames.append(bg.convert("RGB").convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_mister_spin_{tag}.gif"
    frames[0].save(p, save_all=True, append_images=frames[1:], duration=180, loop=0)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v3")
    print(sheet(tag))
