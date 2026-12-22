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

# honey wood (from vanilla's beehive), the metal (two choices for the owner, below), soft glass, the mist
PAL = {"A": "#c29d62", "B": "#b8945f", "C": "#af8f55", "D": "#987e47", "E": "#7e6237", "F": "#67502c",
       "g": "#eef4f5", "G": "#c6d5da", "W": "#ffffff",
       "m": "#eef0f2", "M": "#d3d8de", "n": "#aab1ba", "o": "#f3d3a4", ".": None}
# metal ramp: r highlight, k lit, K body, q shade, Q darkest edge
METALS = {"copper": {"r": "#eea083", "k": "#d67b5b", "K": "#c26b4c", "q": "#a75a40", "Q": "#87442e"},
          "brass": {"r": "#f8e3a0", "k": "#e9c46a", "K": "#d2a44a", "q": "#a97a30", "Q": "#7d5622"}}
e.PAL.update(PAL)
e.PAL.update(METALS["copper"])


def _grid(w, h, fn):
    return ["".join(fn(x, y, w, h) for x in range(w)) for y in range(h)]


def wood(x, y, w, h):
    """Planks running across, like the beehive's sides: a lit top row, grain lines, a dark bottom edge."""
    if y == h - 1:
        return "F"
    if y == 0:
        return "A"
    if x in (0, w - 1):
        return "E"
    if (x + 3 * y) % 7 == 0:
        return "D"
    return "B" if y % 2 else "C"


def metal(x, y, w, h):
    """Smooth shaded metal: lit top and left, shade underneath and on the right, one highlight; no speckle."""
    if h > 1 and y == h - 1:
        return "Q"
    if x == w - 1 and w > 1:
        return "q"
    if y == 0:
        return "k"
    if x == 1 and y == 1 and w > 3:
        return "r"
    return "K"


def metal_top(x, y, w, h):
    if x in (0, w - 1) or y in (0, h - 1):
        return "q"
    if (x, y) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)) and w > 4:
        return "k"
    return "K"


def glass(x, y, w, h):
    """Clear like vanilla glass, but soft: a pale frame, darker underneath, and one bright streak."""
    if y == h - 1:
        return "G"
    if x in (0, w - 1) or y == 0:
        return "g"
    if (x, y) in ((1, 1), (2, 1), (1, 2)):
        return "W"
    return "."


def mist(x, y, w, h):
    """A soft cloud: pale on top, greyer underneath, one warm fleck of pollen."""
    if (x, y) == (w // 2, h // 2):
        return "o"
    if y == 0:
        return "m"
    if y == h - 1:
        return "n" if x % 3 else "M"
    return "M" if (x + y) % 5 == 0 else "m"


def part(x, y, z, w, h, d, u, v, fn, top=None):
    faces = {"north": _grid(w, h, fn), "south": _grid(w, h, fn), "east": _grid(d, h, fn), "west": _grid(d, h, fn),
             "up": _grid(w, d, top or fn), "down": _grid(w, d, top or fn)}
    return (x, y, z, w, h, d, u, v, faces)


def parts(full=True, turned=False):
    out = [
        part(-5, 0, -5, 10, 2, 10, 0, 0, wood),                     # round honey-wood foot
        part(-1, 2, -1, 2, 6, 2, 40, 0, metal),                    # copper pipe
        part(-5, 8, -5, 10, 1, 10, 0, 12, metal, metal_top),      # the ring holding the globe
        part(-4, 9, -4, 8, 6, 8, 0, 24, glass),                     # the glass globe
        part(-3, 15, -3, 6, 1, 6, 32, 24, metal, metal_top),      # riveted cap
        part(-1, 16, -1, 2, 2, 2, 56, 24, metal),                  # nozzle
    ]
    if full:
        out.append(part(-3, 10, -3, 6, 4, 6, 40, 12, mist))        # Mist Pollen swirling inside
    # the two spray arms; the preview shows them turning by swapping lengths, in game they are one model spun smoothly
    a, b = (8, 6) if not turned else (6, 8)
    out += [part(-a / 2, 17, -0.5, a, 1, 1, 0, 40, metal), part(-0.5, 17, -b / 2, 1, 1, b, 20, 40, metal)]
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


def render(full=True, turned=False, yaw=28, pitch=-20, size=(300, 340), scale=12, metal="copper"):
    e.PAL.update(METALS[metal])
    ps = parts(full, turned)
    key = f"{int(full)}{int(turned)}"
    g = geo(ps, Path(f"/tmp/mister_{key}.geo.json"))
    t = Path(f"/tmp/mister_{key}.png")
    e.texture(ps).save(t)
    return m.geo_render.render(g, t, size=size, yaw=yaw, pitch=pitch, scale=scale, center=(0, 9))


def sheet(tag="v4"):
    W, H = 260, 300
    sh = Image.new("RGBA", (W * 4, H * 2 + 40), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for r, metal in enumerate(("copper", "brass")):
        y = r * (H + 20)
        for i, (label, full, yaw) in enumerate((("with Mist Pollen", True, 28), ("run dry", False, 28),
                                                ("from the side", True, 100))):
            d.text((i * W + 8, y + 6), f"{metal.title()}, {label}", fill=(255, 255, 255, 255))
            sh.alpha_composite(render(full, False, yaw=yaw, size=(W, H), scale=11, metal=metal), (i * W, y + 20))
        small = render(True, False, size=(60, 60), scale=2.6, metal=metal)
        sh.alpha_composite(small, (3 * W + 10, y + 120))
        sh.alpha_composite(small.resize((120, 120), Image.NEAREST), (3 * W + 90, y + 90))
        d.text((3 * W + 10, y + 220), "in a slot, and 2x", fill=(255, 255, 255, 255))
    p = b1.PREVIEW / f"batch3_mister_{tag}.png"
    sh.save(p)
    return p


def gif(tag="v4", metal="copper"):
    frames = []
    for k in range(8):
        im = render(True, k % 2 == 1, size=(260, 300), metal=metal)
        bg = Image.new("RGBA", im.size, (139, 139, 139, 255)); bg.alpha_composite(im)
        frames.append(bg.convert("RGB").convert("P", palette=Image.ADAPTIVE))
    p = b1.PREVIEW / f"batch3_mister_spin_{tag}.gif"
    frames[0].save(p, save_all=True, append_images=frames[1:], duration=180, loop=0)
    return p


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v4")
    print(sheet(tag))
