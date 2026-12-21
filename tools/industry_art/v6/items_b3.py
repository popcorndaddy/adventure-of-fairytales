"""Icon redesign, batch 3: dies, the upgrade frame and upgrades, the Moonsilver Tuning Fork (with its two tint layers).
Silhouettes from exact integer rules (2:1 edges, 45-degree cuts, diagonal bands) or hand-placed pixels; symbols and
cavities placed by hand. Usage: python3 items_b3.py <outdir>"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from items_b1 import MOON, EMBERBRASS
from items_b2 import IRON
from PIL import Image

STEEL = {'1': (74, 78, 88), '2': (56, 59, 68), '3': (80, 84, 94), '4': (106, 110, 120), '5': (134, 138, 146),
         '6': (162, 166, 172), '7': (192, 196, 200), '8': (226, 228, 230)}
BRASS = EMBERBRASS

def img(): return Image.new('RGBA', (16, 16), (0, 0, 0, 0))
def put(im, x, y, c): im.putpixel((x, y), tuple(c) + (255,))

# ---------------- dies: a front-facing steel block, bevelled, four corner bolts, a recessed cavity ----------------
def die(mask):
    im = img()
    for y in range(1, 15):
        for x in range(1, 15):
            if (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)): continue        # clipped corners
            edge = x in (1, 14) or y in (1, 14)
            if edge: put(im, x, y, STEEL['1' if (x == 14 or y == 14) else '3'])
            elif x == 2 or y == 2: put(im, x, y, STEEL['8'])                      # lit bevel, top and left
            elif x == 13 or y == 13: put(im, x, y, STEEL['4'])                    # shaded bevel, bottom and right
            else: put(im, x, y, STEEL['7' if x + y < 15 else '6'])
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):                          # bolt heads
        put(im, x, y, STEEL['8']); put(im, x + (1 if x < 8 else -1), y + (1 if y < 8 else -1), STEEL['3'])
    # the cavity, an 8x8 mask in the middle (cols 4-11, rows 4-11): shadowed walls top-left, lit lip bottom-right
    cells = {(4 + x, 4 + y) for y, r in enumerate(mask) for x, ch in enumerate(r) if ch == '#'}
    for (x, y) in cells:
        wall = (x, y - 1) not in cells or (x - 1, y) not in cells
        put(im, x, y, STEEL['2' if wall else '3'])
    for (x, y) in cells:
        for (nx, ny) in ((x + 1, y), (x, y + 1)):
            if (nx, ny) not in cells and 3 <= nx <= 12 and 3 <= ny <= 12: put(im, nx, ny, STEEL['8'])
    return im

CAVITIES = {
    'plate_die': ["........", "........", "########", "########", "########", "........", "........", "........"],
    'gear_die': ["...##...", ".######.", ".######.", "###..###", "###..###", ".######.", ".######.", "...##..."],
    'wire_die': ["........", "..###...", ".#####..", ".#####..", ".#####..", "..###...", "........", "........"],
    'crushing_die': ["########", "........", "########", "........", "########", "........", "########", "........"],
}

# ---------------- upgrades: an octagonal brass medallion (exact 45-degree corner cuts) ----------------
def medallion(field):
    im = img()
    inside = lambda x, y, r, cut: abs(x - 7.5) <= r and abs(y - 7.5) <= r and abs(x - 7.5) + abs(y - 7.5) <= cut
    for y in range(16):
        for x in range(16):
            if not inside(x, y, 6.5, 9.5): continue
            if not inside(x, y, 5.5, 8.5):                                   # the outer edge
                put(im, x, y, BRASS['1' if x + y > 15 else '3'])
            elif not inside(x, y, 3.5, 5.5):                                 # the brass ring, lit top-left
                t = 8 - max(0, min(4, (x + y - 6) // 4))
                put(im, x, y, BRASS[str(t)])
            else:                                                            # the dark field the symbol sits on
                put(im, x, y, field)
    for (x, y) in ((7, 2), (2, 7), (13, 8), (8, 13)): put(im, x, y, (255, 240, 200))   # four rivets
    return im

FIELD = (46, 38, 40)
SYMBOLS = {  # 6x6 glyphs centred on the field (cols 5-10, rows 5-10): '#' main colour, '+' light, '-' dark
    'speed_upgrade': (["#..#..", "+#.+#.", ".+#.+#", ".+#.+#", "+#.+#.", "#..#.."], (255, 214, 72), (255, 246, 180), (150, 100, 20)),
    'efficiency_upgrade': (["....++", "...+#-", "..+#-.", ".+#-..", ".#-...", "#....."], (110, 200, 80), (190, 244, 150), (40, 110, 40)),
    'output_upgrade': (["....+.", "...++.", "#####+", "#####+", "...--.", "....-."], (244, 140, 50), (255, 206, 130), (150, 70, 20)),
}

def upgrade(name):
    im = medallion(FIELD)
    if name in SYMBOLS:
        g, main, light, dark = SYMBOLS[name]
        for y, row in enumerate(g):
            for x, ch in enumerate(row):
                if ch != '.': put(im, 5 + x, 5 + y, {'#': main, '+': light, '-': dark}[ch])
    return im

def build():
    out = {n: die(m) for n, m in CAVITIES.items()}
    out['upgrade_frame'] = medallion((70, 58, 52))
    for n in SYMBOLS: out[n] = upgrade(n)
    return out

if __name__ == '__main__':
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for n, im in build().items(): im.save(os.path.join(od, n + '.png')); print(n)
