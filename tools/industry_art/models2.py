"""Isometric renders of the second-pass machine models with real textures on each face (top, front z+, side x+)."""
from PIL import Image, ImageDraw
from art2 import *

K = 11
def proj(x, y, z, ox, oy): return (ox + (x - z) * K, oy + (x + z) * K / 2 - y * K)

def faces(b):
    """Every visible texel face of a box as (depth, polygon in block units, colour, light)."""
    x0, y0, z0, x1, y1, z1, top, front, side = b
    out = []
    for x in range(x0, x1):
        for z in range(z0, z1):
            out.append(([(x, y1, z), (x + 1, y1, z), (x + 1, y1, z + 1), (x, y1, z + 1)], top.getpixel((x % 16, z % 16)), 1.0))
    for x in range(x0, x1):
        for y in range(y0, y1):
            out.append(([(x, y + 1, z1), (x + 1, y + 1, z1), (x + 1, y, z1), (x, y, z1)], front.getpixel((x % 16, (15 - y) % 16)), 0.86))
    for z in range(z0, z1):
        for y in range(y0, y1):
            out.append(([(x1, y + 1, z), (x1, y + 1, z + 1), (x1, y, z + 1), (x1, y, z)], side.getpixel(((15 - z) % 16, (15 - y) % 16)), 0.68))
    return out

def render(parts, size=(420, 500), ox=210, oy=330):
    """Painter's algorithm per texel: draw every face farthest-first (the viewer looks from +x, +y, +z)."""
    im = Image.new("RGBA", size, (40, 40, 44, 255)); dr = ImageDraw.Draw(im)
    allf = []
    for b in parts: allf += faces(b)
    def depth(f):
        pts = f[0]
        return sum(p[0] + p[1] + p[2] for p in pts) / len(pts)
    for poly, c, light in sorted(allf, key=depth):
        if c[3] == 0: continue
        dr.polygon([proj(*p, ox, oy) for p in poly], fill=tuple(int(v * light) for v in c[:3]))
    return im

def smelter(lit=True):
    door = FIRE_DOOR_ON if lit else FIRE_DOOR_OFF
    return [
        (0, 0, 0, 16, 2, 16, IRON, IRON, IRON),                            # iron plinth
        (1, 2, 1, 15, 13, 15, FIREBRICK, door, FIREBRICK),                 # fire-brick body
        (0, 13, 0, 16, 15, 16, IRON, IRON, IRON),                          # iron hood
        (6, 15, 6, 10, 19, 10, IRON, IRON, IRON),                          # chimney
        (15, 4, 5, 16, 10, 11, BRASS, BRASS, GEAR_FACE),                   # gear on the side
    ]

def press(head, item=None):
    parts = [
        (0, 0, 0, 16, 6, 16, PLANKS, PLANKS, PLANKS),                      # plank base
        (0, 6, 0, 16, 8, 16, IRON, IRON, IRON),                            # iron band
        (5, 8, 5, 11, 9, 11, IRON, IRON, IRON),                            # anvil
        (1, 8, 6, 4, 21, 10, IRON, POST, POST),                            # left post
        (12, 8, 6, 15, 21, 10, IRON, POST, POST),                          # right post
        (0, 21, 6, 16, 23, 10, IRON, IRON, IRON),                          # crossbeam
        (7, head + 3, 7, 9, 21, 9, IRON, POST, POST),                      # screw
        (5, head, 5, 11, head + 3, 11, BRASS, BRASS, BRASS),               # press head
    ]
    if item == "raw":  parts.insert(3, (6, 9, 6, 10, 11, 10, RAW, RAW, RAW))
    if item == "flat": parts.insert(3, (4, 9, 4, 12, 10, 12, DUST, DUST, DUST))
    return parts

def ore_preview(over):
    im = STONE.copy(); im.alpha_composite(over); return im

RAW = None; DUST = None
def _items():
    global RAW, DUST
    RAW = ore_preview(EMBER_ORE)
    d = Image.new("RGBA", (16, 16), PAL["g"] + (255,) if len(PAL["g"]) == 3 else PAL["g"])
    d.alpha_composite(EMBER_DUST); DUST = d
_items()

def _unused(over):
    im = STONE.copy(); im.alpha_composite(over); return im

if __name__ == "__main__":
    shots = [render(smelter(False)), render(smelter(True)), render(press(15, "raw")), render(press(10, "flat"))]
    row = Image.new("RGBA", (sum(s.width for s in shots), shots[0].height), (40, 40, 44, 255))
    x = 0
    for s in shots: row.alpha_composite(s, (x, 0)); x += s.width
    small = Image.new("RGBA", (row.width, 110), (40, 40, 44, 255))
    for i, t in enumerate([ore_preview(EMBER_ORE), ore_preview(MOON_ORE), EMBER_DUST, PLANKS, IRON, BRASS, FIREBRICK, GEAR_FACE]):
        small.alpha_composite(t.resize((96, 96), Image.NEAREST), (10 + i * 110, 7))
    out = Image.new("RGBA", (row.width, row.height + small.height), (40, 40, 44, 255))
    out.alpha_composite(row, (0, 0)); out.alpha_composite(small, (0, row.height)); out.save("/tmp/models2.png")
