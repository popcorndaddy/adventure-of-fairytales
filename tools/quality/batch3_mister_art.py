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

# honey wood (from vanilla's beehive), soft glass, the mist; the metal below
PAL = {"A": "#c29d62", "B": "#b8945f", "C": "#af8f55", "D": "#987e47", "E": "#7e6237", "F": "#67502c",
       "g": "#eef4f5", "G": "#c6d5da", "W": "#ffffff",
       "m": "#eef0f2", "M": "#d3d8de", "n": "#aab1ba", "o": "#f3d3a4", ".": None}
# copper (owner's pick over brass, 22 Dec), from vanilla's copper: r highlight, k lit, K body, q shade, Q darkest edge
METALS = {"copper": {"r": "#eea083", "k": "#d67b5b", "K": "#c26b4c", "q": "#a75a40", "Q": "#87442e"}}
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
    sh = Image.new("RGBA", (W * 4, H + 30), (139, 139, 139, 255))
    d = ImageDraw.Draw(sh)
    for r, metal in enumerate(("copper",)):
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


# ---------------------------------------------------------------- in game: block models and their texture
MOD = HERE.parents[1] / "mysticalbees-mod/res/assets/mysticalbees"


def write_game():
    """The approved v4 parts as Java block models sharing one 64 by 64 texture. Each face is drawn as seen from
    outside, so the faces keep the preview's look. The arms are their own model, spun by MisterRenderer."""
    body, mist_p, arms = parts(False)[:6], parts(True)[6], parts(False)[6:]
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    cur = [0, 0, 0]   # x, y, row height of a simple shelf packer
    def place(grid):
        w, h = len(grid[0]), len(grid)
        if cur[0] + w > 64: cur[0], cur[1], cur[2] = 0, cur[1] + cur[2], 0
        x, y = cur[0], cur[1]
        assert y + h <= 64, "texture full"
        e.paste(img, grid, (x, y))
        cur[0] += w; cur[2] = max(cur[2], h)
        return [x / 4, y / 4, (x + w) / 4, (y + h) / 4]
    def element(pt):
        x, y, z, w, h, d, u, v, faces = pt
        f = {k: {"uv": place(g), "texture": "#all"} for k, g in faces.items()}
        return {"from": [x + 8, y, z + 8], "to": [x + w + 8, y + h, z + d + 8], "faces": f}
    els_body = [element(pt) for pt in body]
    # the globe's walls seen from inside (Java faces are one-sided): flat panes facing in, so the far side of the globe
    # shows through the glass as it does in the preview
    gx, gy, gz, gw, gh, gd = body[3][:6]
    flip = lambda g: [row[::-1] for row in g]
    pane = lambda frm, to, face, grid: {"from": frm, "to": to, "faces": {face: {"uv": place(grid), "texture": "#all"}}}
    X0, X1, Z0, Z1, Y0, Y1 = gx + 8, gx + gw + 8, gz + 8, gz + gd + 8, gy, gy + gh
    els_body += [pane([X0, Y0, Z0], [X1, Y1, Z0], "south", flip(_grid(gw, gh, glass))),
                 pane([X0, Y0, Z1], [X1, Y1, Z1], "north", flip(_grid(gw, gh, glass))),
                 pane([X0, Y0, Z0], [X0, Y1, Z1], "east", flip(_grid(gd, gh, glass))),
                 pane([X1, Y0, Z0], [X1, Y1, Z1], "west", flip(_grid(gd, gh, glass))),
                 pane([X0, Y1, Z0], [X1, Y1, Z1], "down", _grid(gw, gd, glass))]
    el_mist = element(mist_p)
    els_arms = [element(pt) for pt in arms]
    img.save(MOD / "textures/block/mister.png")
    tex = {"all": "mysticalbees:block/mister", "particle": "mysticalbees:block/mister"}
    def model(name, els):
        with open(MOD / f"models/block/{name}.json", "w") as f:
            json.dump({"render_type": "minecraft:cutout", "ambientocclusion": False, "textures": tex, "elements": els}, f, indent=1)
    model("mister", els_body)
    model("mister_full", els_body + [el_mist])
    model("mister_arms", els_arms)
    item = {"render_type": "minecraft:cutout", "ambientocclusion": False, "textures": tex, "elements": els_body + [el_mist] + els_arms,
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.55, 0.55, 0.55]},
                        "ground": {"translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
                        "fixed": {"translation": [0, -1, 0], "scale": [0.5, 0.5, 0.5]},
                        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
                        "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.4, 0.4, 0.4]},
                        "firstperson_lefthand": {"rotation": [0, 225, 0], "scale": [0.4, 0.4, 0.4]}}}
    with open(MOD / "models/item/mister.json", "w") as f:
        json.dump(item, f, indent=1)
    with open(MOD / "blockstates/mister.json", "w") as f:
        json.dump({"variants": {"misting=false": {"model": "mysticalbees:block/mister"},
                                "misting=true": {"model": "mysticalbees:block/mister_full"}}}, f, indent=1)
    return img


if __name__ == "__main__":
    tag = next((a.split("=", 1)[1] for a in sys.argv if a.startswith("--tag=")), "v4")
    if "--write" in sys.argv:
        write_game()
        print("wrote the Mister's models and texture")
    else:
        print(sheet(tag))
