"""Chapter banners for the questbook, pixel art in the spirit of the big packs' headers: a small scene in silhouette for
the chapter, standing on a crimson ribbon that carries the title in embossed gold letters.

Letters come from Monocraft's pixel glyphs (SIL OFL 1.1, Idrees Hassan), trimmed so they space like a title, doubled
and shaded here. Everything else is drawn by hand, pixel by pixel.

Used by build.py (ribbon_banner, label); run alone for a preview:
    python3 banners_lib.py <monocraft characters.json> <out dir> [preview.png]"""
import sys, os, json, random
from PIL import Image

GLYPHS = {}
def load_font(path):
    if not GLYPHS:
        GLYPHS.update({c['character']: c['pixels'] for c in json.load(open(path)) if len(c.get('character', '')) == 1 and 'pixels' in c})

def glyph(ch):
    rows = GLYPHS[ch]
    if ch == ' ': return [[0, 0, 0]] * len(rows)
    cols = [x for x in range(len(rows[0])) if any(r[x] for r in rows)]
    return [r[cols[0]:cols[-1] + 1] for r in rows]

INK = (24, 18, 32)          # silhouettes
WIN = (255, 196, 92)        # lit windows
GOLD = [(98, 62, 18), (170, 118, 38), (226, 176, 72), (252, 226, 140), (255, 246, 204)]
RED = [(58, 14, 18), (96, 24, 28), (138, 36, 38), (172, 54, 50), (204, 86, 70)]

class Px:
    def __init__(s, w, h): s.im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); s.w, s.h = w, h
    def put(s, x, y, c):
        if 0 <= x < s.w and 0 <= y < s.h: s.im.putpixel((x, y), c + (255,) if len(c) == 3 else c)
    def rect(s, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): s.put(x, y, c)
    def grid(s, x, y, rows, pal):
        for j, r in enumerate(rows.strip('\n').split('\n')):
            for i, ch in enumerate(r):
                if ch in pal: s.put(x + i, y + j, pal[ch])
    def get(s, x, y): return s.im.getpixel((x, y)) if 0 <= x < s.w and 0 <= y < s.h else (0, 0, 0, 0)

def ribbon(p, x0, x1, y0, h):
    """A cloth ribbon with gold edges and swallowtail ends folded behind it."""
    # tails behind each end, dropped a few pixels, with a V notch cut into the outer end
    for side in (0, 1):
        for y in range(y0 + 5, y0 + h + 5):
            depth = 24
            mid = y0 + 5 + h // 2
            notch = 9 - abs(y - mid) * 9 // (h // 2)
            for d in range(depth):
                if d >= depth - max(0, notch): continue
                x = x0 - 1 - d if side == 0 else x1 + 1 + d
                p.put(x, y, RED[1] if d < 3 or y < y0 + 8 else RED[0] if d < 6 else RED[1])
        for y in range(y0 + 5, y0 + h + 5):
            p.put(x0 - 1 if side == 0 else x1 + 1, y, (40, 8, 12))      # the shadow where it folds behind
    # the face of the ribbon
    for y in range(y0, y0 + h):
        for x in range(x0, x1 + 1):
            t = (y - y0) / (h - 1)
            k = 4 if t < 0.12 else 3 if t < 0.45 else 2 if t < 0.85 else 1
            p.put(x, y, RED[k])
    # gold edges, lit on top
    for x in range(x0, x1 + 1):
        p.put(x, y0, GOLD[3]); p.put(x, y0 + 1, GOLD[2]); p.put(x, y0 + h - 2, GOLD[1]); p.put(x, y0 + h - 1, GOLD[0])
    for y in range(y0, y0 + h): p.put(x0, y, GOLD[1]); p.put(x1, y, GOLD[0])
    # studs along the edge
    for x in range(x0 + 8, x1 - 4, 16): p.put(x, y0 + 3, GOLD[3]); p.put(x, y0 + h - 4, GOLD[2])

def title(p, text, cx, y, scale=2):
    """Embossed gold letters: lit top-left, shaded bottom-right, a dark outline in the ribbon's own deepest red."""
    gs = [glyph(ch) for ch in text]
    width = sum(len(g[0]) * scale + scale for g in gs) - scale
    x = cx - width // 2
    mask = set()
    for g in gs:
        for j, row in enumerate(g):
            for i, v in enumerate(row):
                if v:
                    for a in range(scale):
                        for b in range(scale): mask.add((x + i * scale + a, y + j * scale + b))
        x += len(g[0]) * scale + scale
    for (mx, my) in mask:        # outline and drop shadow
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (2, 2), (1, 2), (2, 1)):
            q = (mx + dx, my + dy)
            if q not in mask: p.put(*q, RED[0] if dx + dy < 3 else (40, 8, 12))
    for (mx, my) in mask:
        up, left = (mx, my - 1) in mask, (mx - 1, my) in mask
        down, right = (mx, my + 1) in mask, (mx + 1, my) in mask
        k = 4 if not up else 3 if not left else 1 if not down or not right else 2
        p.put(mx, my, GOLD[k])

def small(p, text, cx, y, col):
    gs = [glyph(ch) for ch in text]
    width = sum(len(g[0]) + 1 for g in gs) - 1
    x = cx - width // 2
    for g in gs:
        for j, row in enumerate(g):
            for i, v in enumerate(row):
                if v: p.put(x + i, y + j, col)
        x += len(g[0]) + 1

# ---------------------------------------------------------------- the scenes, in silhouette

PINE = """
.......#.......
......###......
.......#.......
.....#####.....
....#######....
......###......
....#######....
...#########...
.....#####.....
...#########...
..###########..
....#######....
..###########..
.#############.
###############
.......#.......
.......#.......
"""
SMALL_PINE = """
....#....
...###...
....#....
..#####..
.#######.
...###...
.#######.
#########
....#....
"""
HOUSE = """
......................##....
...........##.........##....
..........####........##....
.........######.......##....
........########......##....
.......##########.....##....
......############....##....
.....##############...##....
....################..##....
...##################.##....
..########################..
.##########################.
############################
...######################...
...###ww####ww###########...
...###ww####ww#####ww####...
...################ww####...
...#######dd#############...
...#######dd#############...
...#######dd#############...
"""
TOWER = """
...#.#.#.#...
...#######...
...#######...
....#####....
....##w##....
....##w##....
....#####....
....#####....
....##w##....
....#####....
....#####....
...#######...
...#######...
"""
MILL = """
#.........#
.#.......#.
..#.....#..
...#...#...
....#.#....
.....#.....
....#.#....
...#...#...
..#.....#..
.#.......#.
#.........#
"""

def first_days(p, base):
    """A hamlet on a low hill at nightfall: two cottages with lit windows, a watchtower, a windmill, tall pines, a
    campfire and its smoke, and the first stars."""
    hill = [4, 4, 5, 5, 6, 7, 8, 9, 10, 11, 11, 12, 12, 12, 12, 11, 11, 10, 9, 8, 7, 7, 6, 6, 5, 5, 6, 7, 8, 8, 7, 6]
    # distant hills first, a step lighter, for depth
    far = [0, 3, 7, 10, 12, 13, 12, 10, 9, 10, 12, 15, 17, 18, 17, 15, 13, 12, 13, 15, 16, 15, 13, 10, 7, 4, 0]
    FAR = (52, 44, 66)
    for x in range(14, p.w - 14):
        f = (x - 14) * (len(far) - 1) / (p.w - 29); i = int(f)
        hgt = round(far[i] + (far[min(i + 1, len(far) - 1)] - far[i]) * (f - i))
        p.rect(x, base - hgt, x, base, FAR)
    hill = [0, 2, 4, 5, 6, 7, 8, 9, 10, 11, 11, 12, 12, 12, 12, 11, 11, 10, 9, 8, 7, 7, 6, 6, 5, 5, 6, 7, 6, 4, 2, 0]
    for x in range(p.w):
        f = x * (len(hill) - 1) / (p.w - 1); i = int(f)
        hgt = round(hill[i] + (hill[min(i + 1, len(hill) - 1)] - hill[i]) * (f - i))
        if hgt <= 0: continue
        p.rect(x, base - hgt, x, base - 1, INK)
    pal = {'#': INK, 'w': WIN, 'd': (120, 72, 30)}
    p.grid(146, base - 12 - 20, HOUSE, pal)
    p.grid(178, base - 12 - 15, HOUSE.replace('......................##....', '............................'), pal) if False else None
    p.grid(118, base - 11 - 13, TOWER, pal)
    # windmill on the far rise: body and sails
    p.grid(244, base - 8 - 9, """
..###..
.#####.
.##w##.
.#####.
#######
#######
#######
#######
#######
""", pal)
    p.grid(242, base - 8 - 17, MILL, {'#': INK})
    for x, big, lift in ((96, True, 9), (80, False, 7), (182, True, 11), (198, False, 10), (210, True, 9), (60, False, 5),
                          (274, False, 6), (44, True, 4), (288, True, 2)):
        g = PINE if big else SMALL_PINE
        hgt = len(g.strip().split('\n'))
        p.grid(x, base - lift - hgt + 1, g, {'#': INK})
    # campfire in front of the cottage, smoke drifting right
    p.grid(140, base - 12 - 4, """
..f..
.fFf.
.FyF.
##.##
""", {'#': INK, 'f': (232, 112, 40), 'F': (255, 170, 60), 'y': (255, 236, 150)})
    for i, (dx, dy) in enumerate(((2, -6), (2, -8), (3, -10), (4, -12), (6, -14), (7, -16), (9, -17), (11, -18))):
        p.put(140 + dx, base - 16 + dy, (126, 118, 136) if i < 4 else (96, 90, 106))
    for sx, sy in ((30, 8), (70, 3), (104, 12), (226, 6), (262, 2), (300, 9), (14, 16), (190, 4)):
        p.put(sx, sy, (240, 232, 200))
    for sx, sy in ((70, 3),):
        p.put(sx - 1, sy, (180, 172, 150)); p.put(sx + 1, sy, (180, 172, 150)); p.put(sx, sy - 1, (180, 172, 150)); p.put(sx, sy + 1, (180, 172, 150))

SCENES = {'first_days': first_days}
SCENES_ON = False
# dusk behind each scene: colours from the horizon up, fading out at the top and the sides
SKY = {'first_days': [(236, 140, 86), (196, 98, 104), (120, 74, 128), (62, 50, 102)]}

BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]

def sky(p, base, cols):
    """A dithered band of dusk behind the scene, so the silhouette stands against colour instead of nothing."""
    top = 4
    for y in range(top, base + 1):
        t = (base - y) / (base - top)                 # 0 at the horizon, 1 at the top
        f = t * (len(cols) - 1); i = min(int(f), len(cols) - 2); k = f - i
        col = tuple(round(cols[i][j] + (cols[i + 1][j] - cols[i][j]) * k) for j in range(3))
        for x in range(p.w):
            edge = min(x, p.w - 1 - x) / 40                 # fade at the sides
            a = min(1.0, edge) * (1 - t) ** 0.8           # and towards the top
            # ordered dither instead of soft alpha, so it stays pixel art
            if a > (BAYER[y % 4][x % 4] + 0.5) / 16: p.put(x, y, col)
CHAPTERS = [('first_days', 'CHAPTER I', 'FIRST DAYS')]

COLOURS = {
    'gold': (230, 184, 92), 'amber': (220, 140, 76), 'green': (140, 200, 102), 'steel': (158, 184, 220), 'teal': (108, 194, 198),
    'violet': (174, 136, 234), 'crimson': (214, 92, 92), 'rose': (226, 132, 170), 'sky': (120, 170, 236), 'stone': (170, 168, 160),
}

def label(text, colour):
    """A section label: letter-spaced capitals in the section's colour, lit on top, with a dark outline."""
    col = COLOURS[colour]
    lite = tuple(min(255, round(v * 0.55 + 255 * 0.45)) for v in col)
    gs = [glyph(ch) for ch in text]
    width = sum(len(g[0]) + 2 for g in gs) - 2
    p = Px(width + 4, 11)
    x = 2; mask = set()
    for g in gs:
        for j, row in enumerate(g):
            for i, v in enumerate(row):
                if v: mask.add((x + i, 2 + j))
        x += len(g[0]) + 2
    for (mx, my) in mask:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1)):
            q = (mx + dx, my + dy)
            if q not in mask: p.put(*q, (16, 14, 24))
    for (mx, my) in mask: p.put(mx, my, lite if my < 5 else col)
    return p.im

def ribbon_banner(kicker, name):
    """The chapter banner: a small dark plate with the chapter number over the crimson ribbon with the title."""
    title_w = sum(len(glyph(ch)[0]) * 2 + 2 for ch in name)
    W = max(200, title_w + 120); H = 50
    p = Px(W, H)
    base = 4
    plate_w = sum(len(glyph(ch)[0]) + 1 for ch in kicker) + 12
    p.rect(W // 2 - plate_w // 2, base + 1, W // 2 + plate_w // 2, base + 10, INK)
    for x in range(W // 2 - plate_w // 2, W // 2 + plate_w // 2 + 1): p.put(x, base + 10, GOLD[0])
    small(p, kicker, W // 2, base + 2, GOLD[3])
    ribbon(p, 30, W - 31, base + 12, 30)
    title(p, name, W // 2, base + 17, 2)
    return p.im

def banner(key, kicker, name):
    W, H = 320, 104 if SCENES_ON else 50
    p = Px(W, H)
    base = 58 if SCENES_ON else 4
    if SCENES_ON:      # the silhouette scenes are on hold (owner, 27 Dec: "skip that for now"); banners are ribbon-only
        sky(p, base, SKY.get(key, SKY['first_days']))
        SCENES[key](p, base)
    # a small dark plate under the scene for the chapter number
    plate_w = 60
    p.rect(W // 2 - plate_w // 2, base + 1, W // 2 + plate_w // 2, base + 10, INK)
    for x in range(W // 2 - plate_w // 2, W // 2 + plate_w // 2 + 1): p.put(x, base + 10, GOLD[0])
    small(p, kicker, W // 2, base + 2, GOLD[3])
    ribbon(p, 70, W - 71, base + 12, 30)
    title(p, name, W // 2, base + 17, 2)
    return p.im

if __name__ == '__main__':
    load_font(sys.argv[1])
    out = sys.argv[2]; os.makedirs(out, exist_ok=True)
    ims = []
    for key, k, n in CHAPTERS:
        im = banner(key, k, n); im.save(os.path.join(out, f'banner_{key}.png')); ims.append(im)
    if len(sys.argv) > 3:
        pv = Image.new('RGBA', (320 * 4 + 40, (104 * 4 + 20) * len(ims) + 20), (77, 81, 84, 255))
        for i, im in enumerate(ims): pv.alpha_composite(im.resize((1280, 416), Image.NEAREST), (20, 20 + i * 436))
        pv.save(sys.argv[3])
