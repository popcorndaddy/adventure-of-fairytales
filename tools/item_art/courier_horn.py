"""Bramble's Courier Horn, drawn by hand as pixel grids (one character per pixel, palette below).
Concept sheet for the owner: each design at true size in a slot, zoomed with a pixel grid, and as a held 3D item.
    python3 tools/item_art/courier_horn.py            -> /tmp/horn/designs.png
"""
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
OLD = ROOT / "buddies-mod/res/assets/aof_buddies/textures/item/courier_horn.png"

P = {
    # brass, hue-shifted: warm red-brown shadow to pale yellow highlight (Bramble's model horn and the staff's brass)
    "o": (92, 48, 18), "d": (122, 68, 22), "m": (178, 112, 34), "l": (222, 162, 56), "h": (248, 208, 106), "w": (255, 246, 200),
    # inside the bell
    "k": (40, 20, 10), "q": (86, 46, 18),
    # copper bells (the two on his model's horn)
    "r": (90, 34, 20), "s": (160, 72, 40), "t": (222, 132, 80),
    # cord and leather
    "c": (70, 40, 24), "e": (106, 66, 38), "f": (156, 108, 66),
    # rabbit hide
    "1": (88, 62, 38), "2": (138, 100, 64), "3": (178, 138, 90), "4": (206, 168, 112),
    # goat horn, warm ivory (not vanilla's grey)
    "A": (78, 58, 42), "B": (126, 98, 70), "C": (172, 142, 104), "D": (208, 184, 140), "E": (236, 222, 184),
    # feather
    "x": (140, 140, 146), "y": (198, 198, 204), "z": (250, 250, 252),
}

DESIGNS = {}

DESIGNS["A: herald's brass horn"] = [
    "................",
    ".........oooo...",
    "........ohwhlo..",
    ".......ohkkkqmo.",
    "......ohkkkkqmo.",
    "......olkkkqqmo.",
    ".....odllqqqmo..",
    "....odmmllmmdo..",
    "...ohmddcddoo...",
    "..ohmdo.c..c....",
    "..o3co..t..c....",
    ".oc2o..tsr.c....",
    ".ohdo..rrr.t....",
    ".odo......tsr...",
    ".oo.......rrr...",
    "................",
]

DESIGNS["B: courier's goat horn"] = [
    "................",
    "................",
    ".ooooo..........",
    "ohhhlmo.........",
    "olkkkqmo....z...",
    "olkkqqdo...zy...",
    "odmmmddo..zyy...",
    ".oDDDCBo.zyy....",
    ".oDCCBAo.yy.oho.",
    "..oDDCBAo..olmo.",
    "..o3332Bo..oDBo.",
    "..o2121CBooDBAo.",
    "...oDDCCBCDCBo..",
    "....oCBBABBAAo..",
    ".....oooooooo...",
    "................",
]

def grid(rows):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    assert len(rows) == 16, len(rows)
    for y, row in enumerate(rows):
        assert len(row) == 16, (y, row, len(row))
        for x, ch in enumerate(row):
            if ch != ".":
                im.putpixel((x, y), P[ch] + (255,))
    return im


def slot(im, z):
    """In a vanilla inventory slot (grey with its bevel), at zoom z."""
    s = Image.new("RGBA", (18 * z, 18 * z), (139, 139, 139, 255)); d = ImageDraw.Draw(s)
    d.rectangle([0, 0, 18 * z - 1, z - 1], fill=(55, 55, 55)); d.rectangle([0, 0, z - 1, 18 * z - 1], fill=(55, 55, 55))
    d.rectangle([0, 17 * z, 18 * z - 1, 18 * z - 1], fill=(255, 255, 255)); d.rectangle([17 * z, 0, 18 * z - 1, 18 * z - 1], fill=(255, 255, 255))
    s.alpha_composite(im.resize((16 * z, 16 * z), Image.NEAREST), (z, z))
    return s


def zoom(im, z=16):
    big = slot(im, z); g = ImageDraw.Draw(big)
    for k in range(17):
        g.line([(z + k * z, z), (z + k * z, 17 * z)], fill=(0, 0, 0, 40)); g.line([(z, z + k * z), (17 * z, z + k * z)], fill=(0, 0, 0, 40))
    return big


def extruded(im, yaw, pitch, roll, size=160):
    """The sprite as Minecraft holds it: every pixel a 1x1x1 voxel (item/generated is one pixel thick), lit from above."""
    a = np.asarray(im)
    vox = [(x, y) for y in range(16) for x in range(16) if a[y, x, 3] > 0]
    def R(ax, deg):
        c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        return {"x": np.array([[1, 0, 0], [0, c, -s], [0, s, c]]), "y": np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]]),
                "z": np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])}[ax]
    M = R("x", pitch) @ R("y", yaw) @ R("z", roll)
    faces = {(0, 0, -1): 1.0, (0, 0, 1): 0.8, (0, 1, 0): 1.0, (0, -1, 0): 0.5, (1, 0, 0): 0.6, (-1, 0, 0): 0.8}
    quads = []
    for x, y in vox:
        col = a[y, x, :3].astype(float)
        X, Y = x - 8, 8 - y
        for n, sh in faces.items():
            if n[2] == 0 and 0 <= x + n[0] < 16 and 0 <= y - n[1] < 16 and a[y - n[1], x + n[0], 3] > 0:
                continue
            ctr = np.array([X + 0.5 + n[0] * 0.5, Y - 0.5 + n[1] * 0.5, n[2] * 0.5])
            ax = [i for i in range(3) if n[i] == 0]
            corners = []
            for du, dv in ((-.5, -.5), (.5, -.5), (.5, .5), (-.5, .5)):
                p = ctr.copy(); p[ax[0]] += du; p[ax[1]] += dv; corners.append(M @ p)
            nn = M @ np.array(n, float)
            if nn[2] > 0:
                continue
            quads.append((np.mean([c[2] for c in corners]), corners, col * sh))
    quads.sort(key=lambda q: -q[0])
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    k = size / 26
    for _, cs, col in quads:
        d.polygon([(size / 2 + c[0] * k, size / 2 - c[1] * k) for c in cs], fill=tuple(int(v) for v in col) + (255,))
    return img


def sheet(designs, out):
    rows = [("current horn", Image.open(OLD).convert("RGBA"))] + [(n, grid(g)) for n, g in designs.items()]
    W, H = 17 * 16 + 20 + 3 * 18 + 20 + 170 + 170 + 20, 17 * 16 + 40
    im = Image.new("RGBA", (W, H * len(rows) + 10), (198, 198, 198, 255)); d = ImageDraw.Draw(im)
    for i, (name, sp) in enumerate(rows):
        y = 10 + i * H
        im.alpha_composite(zoom(sp), (10, y))
        x = 10 + 18 * 16 + 14
        im.alpha_composite(slot(sp, 1), (x, y)); im.alpha_composite(slot(sp, 2), (x, y + 30)); im.alpha_composite(slot(sp, 3), (x, y + 76))
        x += 3 * 18 + 16
        sky = Image.new("RGBA", (170, 170), (120, 167, 255, 255)); sky.alpha_composite(extruded(sp, -35, 15, 25, 170))
        im.alpha_composite(sky, (x, y))
        sky = Image.new("RGBA", (170, 170), (120, 167, 255, 255)); sky.alpha_composite(extruded(sp, 60, -10, -10, 170))
        im.alpha_composite(sky, (x + 175, y))
        d.text((10, y + 18 * 16 + 2), name, fill=(20, 20, 20))
    im.save(out)
    return out


if __name__ == "__main__":
    Path("/tmp/horn").mkdir(exist_ok=True)
    print(sheet(DESIGNS, "/tmp/horn/designs.png"))


VANILLA = Path("/home/user/ref/mca/assets/minecraft/textures/item")   # study copies, never committed


def hotbar(items, z):
    """A strip of vanilla-style slots at GUI scale z, like the hotbar or a chest row."""
    im = Image.new("RGBA", (len(items) * 18 * z, 18 * z), (198, 198, 198, 255))
    for i, it in enumerate(items):
        im.alpha_composite(slot(it, z), (i * 18 * z, 0))
    return im


def preview(out, bramble=None):
    """The sheet sent to the owner: Bramble's model horn, then each design zoomed, in slots at GUI scales 1-3 beside
    vanilla items, and held (one-pixel-thick 3D, as item/generated renders in hand)."""
    names = ["current horn"] + list(DESIGNS)
    sprites = [Image.open(OLD).convert("RGBA")] + [grid(g) for g in DESIGNS.values()]
    neighbours = [Image.open(VANILLA / f"{n}.png").convert("RGBA") for n in ("goat_horn", "spyglass", "bell")] if VANILLA.exists() else []
    colw = 18 * 12 + 30
    W = 30 + colw * len(sprites)
    H = 640
    im = Image.new("RGBA", (W, H), (198, 198, 198, 255)); d = ImageDraw.Draw(im)
    for i, (n, sp) in enumerate(zip(names, sprites)):
        x = 20 + i * colw
        d.text((x, 8), n, fill=(20, 20, 20))
        im.alpha_composite(zoom(sp, 12), (x, 24))
        y = 24 + 18 * 12 + 14
        for z in (1, 2, 3):
            strip = hotbar([sp] + neighbours, z)
            im.alpha_composite(strip, (x, y)); d.text((x + strip.width + 4, y), f"x{z}", fill=(60, 60, 60))
            y += strip.height + 10
        sky = Image.new("RGBA", (200, 200), (120, 167, 255, 255)); sky.alpha_composite(extruded(sp, -35, 15, 25, 200))
        im.alpha_composite(sky, (x, y + 6)); d.text((x, y + 210), "held (3D, approximate)", fill=(60, 60, 60))
    if bramble is not None:
        im.alpha_composite(bramble, (20, H - bramble.height - 10))
    im.save(out)
    return out
