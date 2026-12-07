"""Isometric preview of the Mechanical Press model with real pixel textures on every face (the head animates in game)."""
from PIL import Image, ImageDraw
import machines
P = machines.P

def tex(rows):
    return machines.face(rows)

IRON = tex("""
2333333333333332
3444444444444443
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3433333333333343
3444444444444443
2333333333333332""")
DARK_IRON = tex("""
1222222222222221
2333333333333332
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2322222222222232
2333333333333332
1222222222222221""")
BRASS = tex("""
bBBBBBBBBBBBBBBb
BYYYYYYYYYYYYYYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBbBBBBBBbBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYBBbBBBBBBbBBYB
BYBBBBBBBBBBBBYB
BYBBBBBBBBBBBBYB
BYYYYYYYYYYYYYYB
bbbbbbbbbbbbbbbb""")
WOOD = tex("""
1222222222222221
2wllwwllwwllwlw2
2wwwwwwwwwwwwww2
2bbbbbbbbbbbbbb2
2llwwllwwwlllww2
2wwwwwwwwwwwwww2
2bbbbbbbbbbbbbb2
2wlllwwwllwwwlw2
2wwwwwwwwwwwwww2
2bbbbbbbbbbbbbb2
2llwwwllwwlllww2
2wwwwwwwwwwwwww2
2bbbbbbbbbbbbbb2
2wwllwwwllwwlww2
2wwwwwwwwwwwwww2
1222222222222221""".replace("b", "w").replace("2wwwwwwwwwwwwww2", "2wwwwwwwwwwwwww2"))

K = 12
def proj(x, y, z, ox, oy): return (ox + (x - z) * K, oy + (x + z) * K / 2 - y * K)

def box(dr, x0, y0, z0, x1, y1, z1, t_top, t_side, ox, oy):
    def shade(c, f): return tuple(int(v * f) for v in c[:3])
    # top face: texel (u, v) over x and z
    for u in range(x1 - x0):
        for v in range(z1 - z0):
            c = t_top.getpixel(((x0 + u) % 16, (z0 + v) % 16))
            x, z = x0 + u, z0 + v
            dr.polygon([proj(x, y1, z, ox, oy), proj(x + 1, y1, z, ox, oy), proj(x + 1, y1, z + 1, ox, oy), proj(x, y1, z + 1, ox, oy)], fill=c[:3])
    # front (z = z1) and right (x = x1) faces, texel columns along the edge and rows down y
    for u in range(x1 - x0):
        for v in range(y1 - y0):
            c = t_side.getpixel(((x0 + u) % 16, (15 - (y1 - 1 - v)) % 16 if False else (16 - y1 + v) % 16))
            x, y = x0 + u, y1 - v
            dr.polygon([proj(x, y, z1, ox, oy), proj(x + 1, y, z1, ox, oy), proj(x + 1, y - 1, z1, ox, oy), proj(x, y - 1, z1, ox, oy)], fill=shade(c, 0.85))
    for u in range(z1 - z0):
        for v in range(y1 - y0):
            c = t_side.getpixel(((16 - z1 + u) % 16, (16 - y1 + v) % 16))
            z, y = z1 - u, y1 - v
            dr.polygon([proj(x1, y, z, ox, oy), proj(x1, y, z - 1, ox, oy), proj(x1, y - 1, z - 1, ox, oy), proj(x1, y - 1, z, ox, oy)], fill=shade(c, 0.66))

def render(head_y):
    im = Image.new("RGBA", (440, 470), (40, 40, 44, 255)); dr = ImageDraw.Draw(im)
    ox, oy = 220, 260
    parts = [  # (x0,y0,z0,x1,y1,z1, top, side), drawn back to front
        (0, 0, 0, 16, 6, 16, WOOD, WOOD),
        (0, 6, 0, 16, 7, 16, IRON, DARK_IRON),
        (1, 7, 1, 3, 16, 3, IRON, DARK_IRON), (13, 7, 1, 15, 16, 3, IRON, DARK_IRON), (1, 7, 13, 3, 16, 15, IRON, DARK_IRON),
        (5, 7, 5, 11, 8, 11, DARK_IRON, DARK_IRON),
        (7, head_y + 3, 7, 9, 16, 9, DARK_IRON, DARK_IRON),
        (4, head_y, 4, 12, head_y + 3, 12, BRASS, BRASS),
        (13, 7, 13, 15, 16, 15, IRON, DARK_IRON),
        (1, 16, 1, 15, 18, 15, IRON, DARK_IRON),
        (6, 18, 6, 10, 19, 10, BRASS, BRASS),
    ]
    for p in parts: box(dr, *p, ox, oy)
    return im

if __name__ == "__main__":
    a, b = render(12), render(8)
    out = Image.new("RGBA", (a.width * 2, a.height), (40, 40, 44, 255))
    out.alpha_composite(a, (0, 0)); out.alpha_composite(b, (a.width, 0)); out.save("/tmp/press_model.png")
