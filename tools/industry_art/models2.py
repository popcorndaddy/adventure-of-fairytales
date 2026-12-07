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

def render(parts, size=(420, 470), ox=210, oy=300):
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
        (1, 0, 1, 15, 13, 15, FIREBRICK, door, FIREBRICK),                 # fire-brick body, the main mass
        (0, 0, 0, 2, 14, 2, IRON, IRON, IRON),                             # slim corner posts
        (14, 0, 0, 16, 14, 2, IRON, IRON, IRON),
        (0, 0, 14, 2, 14, 16, IRON, IRON, IRON),
        (0, 0, 1, 16, 2, 15, IRON, IRON_BOLTED, IRON_BOLTED),              # iron plinth
        (1, 13, 1, 15, 15, 15, IRON_BOLTED, IRON_BOLTED, IRON_BOLTED),     # hood, no overhang
        (6, 15, 6, 10, 19, 10, IRON_BOLTED, IRON, IRON),                   # chimney
        (5, 19, 5, 11, 20, 11, BRASS, BRASS, BRASS),                       # chimney cap
        (14, 0, 14, 16, 14, 16, IRON, IRON, IRON),                         # front corner post
        (15, 3, 4, 16, 11, 12, BRASS, BRASS, GEAR_FACE),                   # gear on the side
    ]

def press(head):
    return [
        (0, 0, 0, 16, 6, 16, PLANKS, PLANKS, PLANKS),                      # plank base
        (0, 6, 0, 16, 8, 16, IRON, IRON_BOLTED, IRON_BOLTED),              # iron band
        (1, 8, 1, 4, 15, 4, IRON, POST, POST),                             # back pillars
        (12, 8, 1, 15, 15, 4, IRON, POST, POST),
        (1, 8, 12, 4, 15, 15, IRON, POST, POST),
        (0, 15, 1, 16, 17, 4, IRON_BOLTED, IRON_BOLTED, IRON_BOLTED),      # back beam
        (5, 8, 5, 11, 9, 11, IRON_BOLTED, IRON, IRON),                     # anvil
        (7, head + 4, 7, 9, 15, 9, IRON, POST, POST),                      # screw
        (3, head, 3, 13, head + 4, 13, BRASS, BRASS, BRASS),               # press head
        (6, 15, 1, 10, 17, 15, IRON_BOLTED, IRON, IRON_BOLTED),            # centre beam carrying the screw
        (12, 8, 12, 15, 15, 15, IRON, POST, POST),                         # front pillar
        (0, 15, 12, 16, 17, 15, IRON_BOLTED, IRON_BOLTED, IRON_BOLTED),    # front beam
        (5, 17, 5, 11, 18, 11, GEAR_FACE, BRASS, BRASS),                   # drive gear on top
    ]

def ore_preview(over):
    im = STONE.copy(); im.alpha_composite(over); return im

if __name__ == "__main__":
    shots = [render(smelter(False)), render(smelter(True)), render(press(10)), render(press(8))]
    row = Image.new("RGBA", (sum(s.width for s in shots), shots[0].height), (40, 40, 44, 255))
    x = 0
    for s in shots: row.alpha_composite(s, (x, 0)); x += s.width
    small = Image.new("RGBA", (row.width, 110), (40, 40, 44, 255))
    for i, t in enumerate([ore_preview(EMBER_ORE), ore_preview(MOON_ORE), EMBER_DUST, PLANKS, IRON_BOLTED, BRASS, FIREBRICK, GEAR_FACE]):
        small.alpha_composite(t.resize((96, 96), Image.NEAREST), (10 + i * 110, 7))
    out = Image.new("RGBA", (row.width, row.height + small.height), (40, 40, 44, 255))
    out.alpha_composite(row, (0, 0)); out.alpha_composite(small, (0, row.height)); out.save("/tmp/models2.png")
