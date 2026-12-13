"""Leafy's kit, drawn by hand as pixel grids (one character per pixel, palette below): the Traveler's Staff icon.
Palette: warm wood ramp, his strap leather, the Sorting Charm's brass and green gem, his own leaf greens.
    python3 tools/item_art/traveler_kit.py [--write]   -> /tmp/kit_preview.png"""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

P = {
    "1": (46, 27, 14), "2": (86, 54, 29), "3": (126, 84, 45), "4": (166, 119, 68), "5": (203, 158, 96),      # wood
    "a": (98, 52, 28), "b": (146, 86, 52), "c": (184, 126, 84),                                              # leather wrap
    "g": (110, 70, 14), "h": (168, 116, 26), "i": (227, 179, 60), "j": (255, 236, 150),                     # brass
    "m": (30, 78, 26), "n": (47, 107, 34), "o": (94, 168, 58), "p": (198, 240, 138),                         # gem
    "q": (66, 84, 22), "r": (100, 128, 40), "s": (138, 168, 56), "t": (180, 204, 88),                        # leaves
}

STAFF = [
    ".........st....t",
    "..........45432s",
    "..........42pon.",
    "..........42onm3",
    "..........32nmm2",
    "..........324331",
    ".........3421...",
    "........hjg.....",
    ".......341......",
    "......341.......",
    ".....bca........",
    "....bca.........",
    "...341..........",
    "..341...........",
    ".hjg............",
    ".ig.............",
]


def grid(rows):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row, len(row))
        for x, ch in enumerate(row):
            if ch != ".": im.putpixel((x, y), P[ch] + (255,))
    return im


def slot(im, z):
    """How it looks in an inventory slot (vanilla slot grey with its bevel), at zoom z."""
    s = Image.new("RGBA", (18 * z, 18 * z), (139, 139, 139, 255)); d = ImageDraw.Draw(s)
    d.rectangle([0, 0, 18 * z - 1, z - 1], fill=(55, 55, 55)); d.rectangle([0, 0, z - 1, 18 * z - 1], fill=(55, 55, 55))
    d.rectangle([0, 17 * z, 18 * z - 1, 18 * z - 1], fill=(255, 255, 255)); d.rectangle([17 * z, 0, 18 * z - 1, 18 * z - 1], fill=(255, 255, 255))
    s.alpha_composite(im.resize((16 * z, 16 * z), Image.NEAREST), (z, z))
    return s


def board(items, out):
    """Each icon at 1x and 2x in a slot (true in-game sizes) and 16x with a pixel grid."""
    W = 18 * 16 + 18 * 3 + 18 * 2 + 40
    sheet = Image.new("RGBA", (W, len(items) * (18 * 16 + 30) + 10), (198, 198, 198, 255)); d = ImageDraw.Draw(sheet)
    for i, (name, im) in enumerate(items):
        y = 10 + i * (18 * 16 + 30)
        big = slot(im, 16); g = ImageDraw.Draw(big)
        for k in range(17): g.line([(16 + k * 16, 16), (16 + k * 16, 16 * 17)], fill=(0, 0, 0, 40)); g.line([(16, 16 + k * 16), (16 * 17, 16 + k * 16)], fill=(0, 0, 0, 40))
        sheet.alpha_composite(big, (10, y)); sheet.alpha_composite(slot(im, 3), (18 * 16 + 20, y)); sheet.alpha_composite(slot(im, 2), (18 * 16 + 20, y + 18 * 3 + 10))
        sheet.alpha_composite(slot(im, 1), (18 * 16 + 20, y + 18 * 5 + 20))
        d.text((10, y + 18 * 16 + 4), name, fill=(20, 20, 20))
    sheet.save(out)


if __name__ == "__main__":
    staff = grid(STAFF)
    old = Image.open(Path(__file__).resolve().parents[2] / "buddies-mod/res/assets/aof_buddies/textures/item/traveler_staff.png").convert("RGBA")
    board([("current staff", old), ("new staff: forked branch", staff)], "/tmp/kit_preview.png")
    if "--write" in sys.argv:
        staff.save(Path(__file__).resolve().parents[2] / "buddies-mod/res/assets/aof_buddies/textures/item/traveler_staff.png")


# ---------------------------------------------------------------------------------------------------- 3D staff
# Texture for the held model (32x32; one model pixel = one texel). Regions, by hand:
#   x0      rows 0-27  bark: the shaft and prongs (one texel wide; Minecraft shades each face itself)
#   x2-5    rows 0-9   leather grip (2 texels a face)
#   x6-7    rows 0-1   brass (foot cap, collar)
#   x8-10   rows 0-2   gem face (3x3), x8-10 rows 3-5 gem top
#   x12-17  rows 0-7   leaf (cutout)
BARK = "4433243344323443342334433243"           # grain and a couple of knots ("2") down the shaft
GRIP = ["cc", "bc", "bb", "ab", "aa", "cc", "bc", "bb", "ab", "aa"]   # a leather strip wound round: light edge, body, dark seam
GEM_FACE = ["pon", "oon", "onn"]
GEM_TOP = ["ppo", "pon", "onn"]
LEAF = [
    "..st..",
    ".stts.",
    "srtsr.",
    "rsrsrq",
    ".rsrq.",
    ".qrq..",
    "..q...",
    "..2...",
]


def staff_texture():
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    def put(x, y, ch):
        if ch != ".": im.putpixel((x, y), P[ch] + (255,))
    for y, ch in enumerate(BARK): put(0, y, ch)
    for y, row in enumerate(GRIP):
        for x, ch in enumerate(row): put(2 + x, y, ch); put(4 + x, y, ch)
    for y, row in enumerate(["ij", "hg"]):
        for x, ch in enumerate(row): put(6 + x, y, ch)
    for y, row in enumerate(GEM_FACE):
        for x, ch in enumerate(row): put(8 + x, y, ch)
    for y, row in enumerate(GEM_TOP):
        for x, ch in enumerate(row): put(8 + x, 3 + y, ch)
    for y, row in enumerate(LEAF):
        for x, ch in enumerate(row): put(12 + x, y, ch)
    return im


def _faces(uv, sides=("north", "south", "east", "west")):
    return {s: {"uv": uv, "texture": "#0"} for s in sides}


def _box(fr, to, side_uv, end_uv=None, rot=None, name=None):
    f = _faces(side_uv)
    if end_uv: f.update({"up": {"uv": end_uv, "texture": "#0"}, "down": {"uv": end_uv, "texture": "#0"}})
    e = {"name": name, "from": fr, "to": to, "faces": f}
    if rot: e["rotation"] = rot
    return e


def staff_model():
    """The held staff (model pixels; the item is held at its grip, x and z centred on 8). uv in 0-16 units of a 32px
    texture, so 0.5 = one texel."""
    BARK = lambda h, y0=0: [0, y0, 0.5, y0 + h / 2]
    E = []
    E.append(_box([7, -14, 7], [9, -12, 9], [3, 0, 4, 1], [3, 0, 4, 1], name="foot cap"))
    E.append(_box([7.5, -12, 7.5], [8.5, 15, 8.5], BARK(27), [0, 0, 0.5, 0.5], name="shaft"))
    E.append(_box([7, 0, 7], [9, 8, 9], [1, 0, 2, 4], [1, 0, 2, 1], name="grip"))
    E.append(_box([7, 14, 7], [9, 15, 9], [3, 0, 4, 0.5], [3, 0, 4, 1], name="collar"))
    # knots: where side twigs were trimmed, so it reads as a real branch
    E.append(_box([8.5, -5, 7.6], [9.3, -3.8, 8.4], BARK(1, 6), [0, 3, 0.5, 3.5], name="knot"))
    E.append(_box([6.8, 10, 7.6], [7.5, 11, 8.4], BARK(1, 10), [0, 5, 0.5, 5.5], name="knot"))
    # four prongs rising from the collar, leaning out 22.5 degrees, two on each axis: an open crown
    L = 8
    for axis, ang in (("z", 22.5), ("z", -22.5), ("x", 22.5), ("x", -22.5)):
        E.append(_box([7.5, 15, 7.5], [8.5, 15 + L, 8.5], BARK(L, 4), [0, 0, 0.5, 0.5],
                      rot={"angle": ang, "axis": axis, "origin": [8, 15, 8]}, name=f"prong {axis}{ang:+}"))
    tip = 0.414 * L          # how far out each prong's top is (tan 22.5 x its length)
    top = 15 + L * 0.924
    # the gem, set diamond-wise in the open crown: its corners point between the prongs, so every view shows it
    E.append(_box([6.5, 18.5, 6.5], [9.5, 21.5, 9.5], [4, 0, 5.5, 1.5], [4, 1.5, 5.5, 3],
                  rot={"angle": 45, "axis": "y", "origin": [8, 20, 8]}, name="gem"))
    # the gem gives off a soft light of its own (Forge face data), so it reads even in shade
    E[-1]["forge_data"] = {"block_light": 12, "sky_light": 12}
    # three leaves sprouting from prong tips (flat, like vanilla plants), leaning outward
    lx = 8 + tip
    E.append({"name": "leaf", "from": [lx - 0.6, top - 0.5, 8], "to": [lx + 3.4, top + 4.5, 8], "rotation": {"angle": -22.5, "axis": "z", "origin": [lx, top, 8]},
              "faces": {"north": {"uv": [6, 0, 9, 4], "texture": "#0"}, "south": {"uv": [6, 0, 9, 4], "texture": "#0"}}})
    E.append({"name": "leaf", "from": [8, top - 0.5, 8 - tip - 3.4], "to": [8, top + 4.5, 8 - tip + 0.6], "rotation": {"angle": -22.5, "axis": "x", "origin": [8, top, 8 - tip]},
              "faces": {"east": {"uv": [9, 0, 6, 4], "texture": "#0"}, "west": {"uv": [6, 0, 9, 4], "texture": "#0"}}})
    E.append({"name": "leaf", "from": [8 - tip - 2.6, top - 0.8, 8], "to": [8 - tip + 0.4, top + 3, 8], "rotation": {"angle": 22.5, "axis": "z", "origin": [8 - tip, top, 8]},
              "faces": {"north": {"uv": [9, 0, 6, 4], "texture": "#0"}, "south": {"uv": [9, 0, 6, 4], "texture": "#0"}}})
    for e in E:
        if e.get("name") is None: e.pop("name")
    return {
        "credit": "Adventures of Fairytale: Leafy's Traveler's Staff, tools/item_art/traveler_kit.py",
        "texture_size": [32, 32],
        "textures": {"0": "aof_buddies:item/traveler_staff_model", "particle": "aof_buddies:item/traveler_staff"},
        "elements": E,
        "display": {
            "thirdperson_righthand": {"translation": [0, 3, 1.25]}, "thirdperson_lefthand": {"translation": [0, 3, 1.25]},
            "firstperson_righthand": {"translation": [1.5, -1, -2.75]}, "firstperson_lefthand": {"translation": [1.5, -1, -2.75]},
            "ground": {"translation": [0, 6, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 0, 45], "translation": [0, 0, -0.75], "scale": [0.5, 0.5, 0.5]},
        },
    }


def staff_item_model():
    """3D everywhere except the inventory, where the hand-drawn icon shows (Forge's separate_transforms)."""
    return {"loader": "forge:separate_transforms", "gui_light": "front",
            "base": {"parent": "aof_buddies:item/traveler_staff_3d"},
            "perspectives": {"gui": {"parent": "minecraft:item/generated", "textures": {"layer0": "aof_buddies:item/traveler_staff"}}}}


# ------------------------------------------------------------------------------------------ model preview renderer
def render_model(model, tex, yaw=30, pitch=-15, scale=12, size=(360, 560), center=(8, 4)):
    """Draws a Java item model's elements (Minecraft face shading: up 1, down 0.5, north/south 0.8, east/west 0.6)."""
    import math
    out = Image.new("RGBA", size, (0, 0, 0, 0))
    TW = tex.width
    def rot(p, axis, deg, o):
        a = math.radians(deg); c, s = math.cos(a), math.sin(a)
        x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
        if axis == "x": y, z = y * c - z * s, y * s + z * c
        if axis == "y": x, z = x * c + z * s, -x * s + z * c
        if axis == "z": x, y = x * c - y * s, x * s + y * c
        return (x + o[0], y + o[1], z + o[2])
    def view(p):
        p = rot((p[0] - 8, p[1] - center[1], p[2] - 8), "y", yaw, (0, 0, 0))
        p = rot(p, "x", pitch, (0, 0, 0))
        return (size[0] / 2 + p[0] * scale, size[1] / 2 - p[1] * scale, p[2])
    SH = {"up": 1, "down": .5, "north": .8, "south": .8, "east": .6, "west": .6}
    polys = []
    for e in model["elements"]:
        f, t = e["from"], e["to"]
        C = {"north": [(t[0], t[1], f[2]), (f[0], t[1], f[2]), (f[0], f[1], f[2]), (t[0], f[1], f[2])],
             "south": [(f[0], t[1], t[2]), (t[0], t[1], t[2]), (t[0], f[1], t[2]), (f[0], f[1], t[2])],
             "west": [(f[0], t[1], f[2]), (f[0], t[1], t[2]), (f[0], f[1], t[2]), (f[0], f[1], f[2])],
             "east": [(t[0], t[1], t[2]), (t[0], t[1], f[2]), (t[0], f[1], f[2]), (t[0], f[1], t[2])],
             "up": [(f[0], t[1], f[2]), (t[0], t[1], f[2]), (t[0], t[1], t[2]), (f[0], t[1], t[2])],
             "down": [(f[0], f[1], t[2]), (t[0], f[1], t[2]), (t[0], f[1], f[2]), (f[0], f[1], f[2])]}
        for side, face in e["faces"].items():
            pts = C[side]
            r = e.get("rotation")
            if r: pts = [rot(p, r["axis"], r["angle"], r["origin"]) for p in pts]
            vp = [view(p) for p in pts]
            polys.append((sum(p[2] for p in vp) / 4, vp, face["uv"], SH[side]))
    polys.sort(key=lambda q: -q[0])          # far first (view z grows toward the viewer? we draw larger z last)
    polys.sort(key=lambda q: q[0])
    for _, vp, uv, sh in polys:
        u1, v1, u2, v2 = [c * TW / 16 for c in uv]
        w, h = max(1, round(abs(u2 - u1))), max(1, round(abs(v2 - v1)))
        crop = tex.crop((int(min(u1, u2)), int(min(v1, v2)), int(min(u1, u2)) + w, int(min(v1, v2)) + h))
        if u2 < u1: crop = crop.transpose(Image.FLIP_LEFT_RIGHT)
        if v2 < v1: crop = crop.transpose(Image.FLIP_TOP_BOTTOM)
        if sh < 1:
            a = crop.split()[3]; crop = Image.eval(crop.convert("RGB"), lambda c: int(c * sh)).convert("RGBA"); crop.putalpha(a)
        big = crop.resize((w * 16, h * 16), Image.NEAREST)
        dst = [(p[0], p[1]) for p in vp]
        src = [(0, 0), (big.width, 0), (big.width, big.height), (0, big.height)]
        coeffs = _persp(dst, src)
        minx, miny = int(min(p[0] for p in dst)) - 1, int(min(p[1] for p in dst)) - 1
        maxx, maxy = int(max(p[0] for p in dst)) + 2, int(max(p[1] for p in dst)) + 2
        if maxx - minx < 1 or maxy - miny < 1: continue
        layer = big.transform(size, Image.PERSPECTIVE, coeffs, Image.NEAREST)
        mask = Image.new("L", size, 0); ImageDraw.Draw(mask).polygon(dst, fill=255)
        la = layer.split()[3]; from PIL import ImageChops
        layer.putalpha(ImageChops.multiply(la, mask))
        out.alpha_composite(layer)
    return out


def _persp(dst, src):
    import numpy as np
    A = []
    for (x, y), (u, v) in zip(dst, src):
        A.append([x, y, 1, 0, 0, 0, -u * x, -u * y]); A.append([0, 0, 0, x, y, 1, -v * x, -v * y])
    b = np.array([c for p in src for c in p], float)
    return list(np.linalg.lstsq(np.array(A, float), b, rcond=None)[0])
