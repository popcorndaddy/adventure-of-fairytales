"""Path emblems, 32x32: the original heater shields (owner, 27 Dec: "the originals were better"), redrawn at twice the
size with more care. They keep the same shield, colours and symbols. A bevelled gold rim lit from the upper left, an
enamel field in the path's colour, and each symbol drawn by hand with its own light and shadow. Outlines are dark
gold-brown, never black.

Usage: python3 class_emblems.py <out dir> [preview.png] [names...]"""
import sys, os
from PIL import Image

# the shield: 32x32, flat top, straight sides, curving to a point
SHIELD = [
"................................",
"..oooooooooooooooooooooooooooo..",
".oGGGGGGGGGGGGGGGGGGGGGGGGGGGGo.",
".oGgggggggggggggggggggggggggggo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
".oGgffffffffffffffffffffffffgDo.",
"..oGgffffffffffffffffffffffgDo..",
"..oGgffffffffffffffffffffffgDo..",
"...oGgffffffffffffffffffffgDo...",
"...oGgffffffffffffffffffffgDo...",
"....oGgffffffffffffffffffgDo....",
".....oGgffffffffffffffffgDo.....",
"......oGgffffffffffffffgDo......",
".......oGgffffffffffffgDo.......",
"........oGgffffffffffgDo........",
".........oGgffffffffgDo.........",
"..........ooGggggggDDoo.........",
"............ooDDDDoo............",
"..............oooo..............",
"................................",
]


# The pickaxe and the arrow lie along the diagonal from the top-right corner to the bottom-left. Both are built to be
# exactly even about that diagonal: every pixel is mirrored by (x, y) -> (C - y, C - x).
N = 18; C = N - 1
def _grid(pix):
    return '\n'.join(''.join(pix.get((x, y), '.') for x in range(N)) for y in range(N))
def _mirror(pix):
    out = dict(pix)
    for (x, y), ch in pix.items(): out[(C - y, C - x)] = ch
    return out

def pickaxe():
    pix = {}
    # the handle: three pixels wide, right on the diagonal, from the bottom-left corner up into the head
    for y in range(N):
        for x in range(N):
            if 16 <= x + y <= 18 and x - y >= -15: pix[(x, y)] = 'W'
    # one arm of the iron head (the top one); the mirror makes the other, so both arms match exactly
    head = {1: range(6, 14), 2: range(4, 16), 3: range(5, 16), 4: range(12, 16)}
    for y, xs in head.items():
        for x in xs: pix[(x, y)] = 'S'
    pix = _mirror(pix)
    return _grid(pix)

def arrow():
    pix = {}
    for y in range(N):
        for x in range(N):
            t, d = x - y, x + y - C            # t runs along the arrow (up-right), d across it
            if -13 <= t <= 10 and abs(d) <= 1: pix[(x, y)] = 'W'                     # the shaft
            if 10 <= t <= C and abs(d) <= min(3, (18 - t) // 2): pix[(x, y)] = 'S'    # the head: base square to the shaft, tapering to the point
            if -13 <= t <= -6 and 2 <= abs(d) <= (4 if -12 <= t <= -8 else 3): pix[(x, y)] = 'F'  # the feathers, both sides
    return _grid(pix)

COL = {'human': 0xC9BFA8, 'knight': 0xD8B56A, 'ranger': 0x8FC07A, 'mage': 0xA983E6, 'farmer': 0xD7A14A, 'miner': 0xD07A4E, 'rogue': 0x6FA3C9}
def rgb(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255)
def mix(a, b, t): return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))
INK = (10, 10, 16); CREAM = (255, 250, 235)

# rim golds: G lit edge, g inner bevel, D shadow edge, o outline
RIM = {'o': (58, 36, 16), 'G': (240, 204, 104), 'g': (196, 150, 58), 'D': (132, 92, 34)}

# symbols, 20x20, placed on the field. h highlight, l light, m mid, d dark (the symbol's material);
# G g gold, b c grip leather; H a white glint. '.' is the field.
SYMBOLS = {
    'knight': ("""
.........hl.........
........hhlm........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
........hlmd........
.....G..hlmd..G.....
..GGGGGGGGGGGGGGGG..
..gGGGGGGGGGGGGGGq..
...gggggggggggggq...
........bbbc........
........bbcc........
........bbcc........
.......GGGGGq.......
.......gGGGqq.......
........gqqq........
""", 'steel'),
    # the rest are masks: '#' the path colour, S steel, W wood, G gold; light and shade are placed by shade_mask()
    'mage': ("""
.................h..
................hlm.
.........h.......m..
.........l..........
........hlm.........
........hlm.........
.......hllmd........
......hlllmmd.......
...hhllllllmmmdd....
..hlllllHHllmmmmd...
...ddmmmmllmmmdd....
......dmmlmmd.......
.......dmlmd........
........mlm.........
........dmd.........
.........m..........
.........d.....h....
..............hlm...
...............m....
""", 'sym', (6, 6)),
    'human': ("""
.........##.........
........####........
.......######.......
......########......
.....##########.....
....############....
...##############...
..################..
.##################.
####################
####################
.##################.
..################..
...##############...
....############....
.....##########.....
......########......
.......######.......
........####........
.........##.........
""", 'mask'),
    'ranger': (arrow(), 'mask'),
    'farmer': ("""
.........YY.........
........YYYY........
........YYYY........
....YY...YY...YY....
...YYYY..YY..YYYY...
...YYYYY.WW.YYYYY...
....YYYYYWWYYYYY....
.....YYYYWWYYYY.....
...YY....WW....YY...
..YYYY...WW...YYYY..
..YYYYY..WW..YYYYY..
...YYYYY.WW.YYYYY...
....YYYYYWWYYYYY....
.....YYYYWWYYYY.....
.........WW.........
........GGGG........
.........WW.........
.........WW.........
""", 'mask'),
    'miner': (pickaxe(), 'mask'),
    'rogue': ("""
.......######.......
.....########.......
....######..........
...#####........#...
..#####.........#...
..####.........###..
.#####.......#######
.####..........###..
.####...........#...
.####...........#...
.####...............
.#####..............
..####..............
..#####.............
...#####............
....######..........
.....########.......
.......######.......
....................
....................
""", 'mask'),
}
MATERIAL = {
    'steel': {'h': (250, 252, 255), 'l': (214, 220, 230), 'm': (160, 168, 182), 'd': (104, 110, 126)},
}
# ramps for mask letters: highlight, light, mid, dark
RAMP = {'S': [(250, 252, 255), (214, 220, 230), (160, 168, 182), (104, 110, 126)],
        'W': [(196, 146, 92), (160, 112, 62), (122, 82, 44), (86, 54, 28)],
        'G': [(252, 232, 150), (238, 196, 84), (186, 138, 48), (120, 82, 28)],
        'F': [(255, 255, 252), (230, 228, 220), (190, 188, 180), (132, 130, 124)],
        'Y': [(250, 230, 150), (226, 192, 96), (190, 148, 58), (138, 98, 34)]}

def shade_mask(rows, c):
    """Light from the upper left: a pixel with open space above or to its left is lit, one with open space below or
    to its right is in shadow; inside, the upper-left half is lighter than the lower-right."""
    path = [mix(c, CREAM, 0.88), mix(c, CREAM, 0.62), mix(c, CREAM, 0.34), mix(c, INK, 0.12)]
    h, w = len(rows), max(len(r) for r in rows)
    get = lambda x, y: rows[y][x] if 0 <= y < h and 0 <= x < len(rows[y]) else '.'
    out = {}
    for y in range(h):
        for x in range(len(rows[y])):
            ch = rows[y][x]
            if ch == '.': continue
            ramp = RAMP.get(ch, path)
            same = lambda q: get(*q) == ch
            if not same((x - 1, y)) or not same((x, y - 1)): k = 0
            elif not same((x + 1, y)) or not same((x, y + 1)): k = 3
            else: k = 1 if (x / max(1, w) + y / max(1, h)) < 1.0 else 2
            out[(x, y)] = ramp[k]
    return out
GOLD = {'G': (238, 196, 84), 'g': (186, 138, 48), 'q': (120, 82, 28)}

def make(name):
    c = rgb(COL[name])
    field_top, field_bot = mix(c, INK, 0.42), mix(c, INK, 0.62)
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    for y, row in enumerate(SHIELD):
        for x, ch in enumerate(row):
            if ch in RIM: im.putpixel((x, y), RIM[ch] + (255,))
            elif ch == 'f':
                col = mix(field_top, field_bot, max(0, min(1, (y - 4) / 24)))
                if x + y < 16: col = mix(col, c, 0.12)            # a soft sheen in the upper-left corner
                im.putpixel((x, y), col + (255,))
    text, mat, *anchor = SYMBOLS[name]
    rows = text.strip('\n').split('\n')
    pal = {'h': mix(c, CREAM, 0.85), 'l': mix(c, CREAM, 0.6), 'm': mix(c, CREAM, 0.3), 'd': mix(c, INK, 0.15), 'H': (255, 255, 250)}
    pal.update(MATERIAL.get(mat, {})); pal.update(GOLD); pal.update({'b': (122, 80, 44), 'c': (86, 54, 28)})
    filled = [(x, y) for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.']
    x0, x1 = min(p[0] for p in filled), max(p[0] for p in filled)
    y0, y1 = min(p[1] for p in filled), max(p[1] for p in filled)
    ox = round(15.5 - (x0 + x1) / 2)          # the field runs x 4..27, centre 15.5
    oy = round(15.0 - (y0 + y1) / 2)          # the heater's visual centre sits a little above its middle
    if anchor: ox, oy = anchor[0]
    pts = set()
    if mat == 'mask':
        for (x, y), col in shade_mask(rows, c).items(): im.putpixel((ox + x, oy + y), col + (255,)); pts.add((ox + x, oy + y))
    for y, row in enumerate(rows if mat != 'mask' else []):
        for x, ch in enumerate(row):
            if ch in pal: im.putpixel((ox + x, oy + y), pal[ch] + (255,)); pts.add((ox + x, oy + y))
    # a soft dark edge around the symbol (the field's own darkest shade), heavier down-right like a cast shadow
    dark = mix(c, INK, 0.82)
    for (x, y) in list(pts):
        for dx, dy in ((1, 0), (0, 1), (1, 1), (-1, 0), (0, -1)):
            q = (x + dx, y + dy)
            if q in pts or not (0 <= q[0] < 32 and 0 <= q[1] < 32) or SHIELD[q[1]][q[0]] != 'f': continue
            im.putpixel(q, (dark if (dx, dy) in ((1, 0), (0, 1), (1, 1)) else mix(dark, field_top, 0.5)) + (255,))
    return im

if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    names = sys.argv[3:] or list(SYMBOLS)
    ims = {n: make(n) for n in names}
    for n, im in ims.items(): im.save(os.path.join(out, f'emblem_{n}.png'))
    if len(sys.argv) > 2 and sys.argv[2]:
        old = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'buddies-mod/res/assets/aof_buddies/textures/item')
        prev = Image.new('RGBA', (len(ims) * 560 + 16, 340), (48, 48, 56, 255))
        for i, (n, im) in enumerate(ims.items()):
            o = Image.open(os.path.join(old, f'emblem_{n}.png')).convert('RGBA')
            prev.alpha_composite(o.resize((256, 256), Image.NEAREST), (16 + i * 560, 16))
            prev.alpha_composite(im.resize((256, 256), Image.NEAREST), (16 + i * 560 + 272, 16))
            for j, sz in enumerate((32, 48)):
                slot = Image.new('RGBA', (sz + 4, sz + 4), (139, 139, 139, 255)); slot.alpha_composite(im.resize((sz, sz), Image.LANCZOS), (2, 2))
                prev.alpha_composite(slot, (16 + i * 560 + 272 + j * 70, 280))
        prev.save(sys.argv[2])
