"""Chapter 11 items, hand-placed grids: the Runesteel ingot (the approved ingot grid, tools/industry_art/v5/ingot_grid.py, in
Runesteel's dark green-steel with a violet rune burning along its top face), the Blank Sigil (a Runesteel disc with a lit rim and an
engraved ring) and the sigils (the same disc with a glyph in the sigil's colour, glowing on the metal around it).
Studied first: vanilla iron and netherite ingots, the nether star, Ars Nouveau's glyphs and Botania's runes (for how a symbol reads
at 16 px), our Moonsilver and Emberbrass ingots. The glyphs are our own shapes.
    python3 items.py <assets/aof_industry>      (writes textures/item)"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'v5')); from ingot_grid import INGOT

RAMP = {'1': '121615', '2': '1B2120', '3': '252D2C', '4': '303A38', '5': '3E4A48', '6': '52615E', '7': '6A7C78', '8': '9CB2AB'}
VIOLET = {'a': '5E3E9E', 'b': '9A72E0', 'c': 'E2D0FF'}       # rune: edge, glow, white-hot core
# Glowing violet cracks through the bar (owner, 22 Dec: "more purple glowing lines through it almost like cracks"): a main crack
# across the top face, one running over the ridge and down the front, a short fork; scorched metal beside them (s) and a soft violet
# halo on the plain metal next to each lit pixel. a = edge glow, b = glow, c = white-hot core. It pulses slowly (4 frames).
CR = [
"................",
"................",
"................",
"..........ab....",
"........abs.....",
"...a..bc........",
"..ab.cb.........",
"..s..ba.........",
".....bc.........",
"......ca..ab....",
"......sbcb......",
"........s.......",
"................",
"................",
"................",
"................"]

def hexrgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def ingot(level=1.0):
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(INGOT):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), hexrgb(RAMP[c]) + (255,))
    for y, r in enumerate(CR):
        for x, c in enumerate(r):
            if c == '.' or INGOT[y][x] in '.1': continue
            if c == 's': col = hexrgb(RAMP['2'])
            else:
                col, base = hexrgb(VIOLET[c]), hexrgb(RAMP[INGOT[y][x]])
                col = tuple(round(base[i] + (col[i] - base[i]) * level) for i in range(3))
            im.putpixel((x, y), col + (255,))
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if INGOT[y][x] in '.1' or CR[y][x] != '.': continue
            n = sum(1 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < 16 and 0 <= y + dy < 16 and CR[y + dy][x + dx] in 'bc')
            if n:
                p, v, t = im.getpixel((x, y)), hexrgb(VIOLET['a']), min(0.35, 0.2 * n) * level
                out.putpixel((x, y), tuple(round(p[i] + (v[i] - p[i]) * t) for i in range(3)) + (255,))
    return out

def ingot_strip():
    """The pulse: bright, dimming, dim, brightening; frametime 6 in runesteel_ingot.png.mcmeta."""
    frames = [ingot(l) for l in (1.0, 0.9, 0.75, 0.9)]
    out = Image.new('RGBA', (16, 64))
    for i, f in enumerate(frames): out.paste(f, (0, 16 * i))
    return out

DISC = ["................",
        ".....oooooo.....",
        "...ooRRRRRRoo...",
        "..oRRggggggrro..",
        "..oRgffffffgro..",
        ".oRgffffffffgdo.",
        ".oRgffffffffgdo.",
        ".oRgffffffffgdo.",
        ".oRgffffffffgdo.",
        ".oRgffffffffgdo.",
        ".oRgffffffffgdo.",
        "..orgffffffgdo..",
        "..orrggggggddo..",
        "...ooddddddoo...",
        ".....oooooo.....",
        "................"]
DISC_PAL = {'o': '1E2524', 'd': '3A4644', 'r': '5E6E6B', 'R': '9AB0AA', 'g': '263030', 'f': '46524F', 'F': '56635F'}
# Each glyph is 6 x 6 at columns 5-10, rows 5-10: '#' its core, the metal touching it takes a faint glow of the same colour.
GLYPHS = {
    'kindling': (["..#...",
                  "..##..",
                  ".####.",
                  ".##.#.",
                  "##..##",
                  ".####."], 'FFD36B', 'E8823A'),          # a flame
    'wisdom':   (["..##..",
                  ".#..#.",
                  "#.##.#",
                  "#.##.#",
                  ".#..#.",
                  "..##.."], 'E4FF8A', '7FD14A'),          # an experience orb: a ring with a bright heart
    'gathering': (["#.##.#",
                   ".#..#.",
                   "..##..",
                   ".####.",
                   "######",
                   ".####."], 'FFE29A', 'C98A3A'),        # a sack drawn shut, its cords out to the sides: it gathers what lies about
    'plenty':   ([".#.#..",
                  "..#.#.",
                  ".#.#..",
                  "..#.#.",
                  "...#..",
                  "...#.."], 'FFF2A8', 'D6B436'),          # an ear of wheat: a little more from each harvest
    'mending':  (["..##..",
                  "..##..",
                  "######",
                  "######",
                  "..##..",
                  "..##.."], 'FFC2D8', 'E0607E'),          # a cross: worn gear made whole again
}
def mix(a, b, t): return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))

def disc(glyph=None):
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(DISC):
        for x, c in enumerate(r):
            if c == '.': continue
            if c == 'f' and x + y < 12: c = 'F'                  # the face catches light at its top left
            im.putpixel((x, y), hexrgb(DISC_PAL[c]) + (255,))
    if glyph:
        rows, core, glow = GLYPHS[glyph]
        on = {(5 + i, 5 + j) for j, row in enumerate(rows) for i, ch in enumerate(row) if ch == '#'}
        for (x, y) in on: im.putpixel((x, y), hexrgb(core) + (255,))
        for (x, y) in on:                                        # the glow on the metal round it
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                p = (x + dx, y + dy)
                if p not in on and DISC[p[1]][p[0]] in 'fg':
                    im.putpixel(p, mix(hexrgb(DISC_PAL['f']), hexrgb(glow), 0.45) + (255,))
    return im

# The mark a bound sigil leaves glowing on a machine's face (and the Rune Table's ritual rune): a faint ring and the glyph at twice
# size, its core bright and a soft edge of the same colour round it. Drawn translucent, full bright, in the block atlas.
def ring32():
    # a crisp one-pixel circle, radius 14.5 on a 32 grid (midpoint circle, so every step is a whole pixel)
    pts, x, y, d = set(), 14, 0, 1 - 14
    while x >= y:
        for a, b in ((x, y), (y, x)):
            for sa in (1, -1):
                for sb in (1, -1): pts.add((15 + (a if sa > 0 else -a + 1), 15 + (b if sb > 0 else -b + 1)))
        y += 1
        if d < 0: d += 2 * y + 1
        else: x -= 1; d += 2 * (y - x) + 1
    return pts
RUNE = (["#....#",
         ".#..#.",
         "..##..",
         "..##..",
         ".#..#.",
         "#.##.#"], 'E6D4FF', '9B6FE0')                 # the ritual's own rune: a crossed stave over a cup, in Resonance violet

def mark(rows, core, glow):
    # 32 x 32: the ring faint, the glyph at three times size (18 px, centred), its edge a step toward the glow colour and a thin,
    # dim halo outside it, so the shape still reads on a busy machine face.
    im = Image.new('RGBA', (32, 32)); G, C = hexrgb(glow), hexrgb(core)
    for p in ring32(): im.putpixel(p, G + (120,))
    on = {(7 + 3 * i + a, 7 + 3 * j + b) for j, row in enumerate(rows) for i, ch in enumerate(row) if ch == '#' for a in range(3) for b in range(3)}
    for (x, y) in on:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            p = (x + dx, y + dy)
            if p not in on: im.putpixel(p, G + (95,))
    for (x, y) in on:
        lit = (x - 1, y) not in on or (x, y - 1) not in on          # top-left edges paler, bottom-right edges toward the glow
        dark = (x + 1, y) not in on or (x, y + 1) not in on
        c = mix(C, (255, 255, 255), 0.35) if lit and not dark else mix(C, G, 0.45) if dark else C
        im.putpixel((x, y), c + (255,))
    return im

if __name__ == '__main__':
    T = sys.argv[1] + '/textures/item/'; os.makedirs(T, exist_ok=True)
    ingot_strip().save(T + 'runesteel_ingot.png'); open(T + 'runesteel_ingot.png.mcmeta', 'w').write('{"animation": {"frametime": 6, "interpolate": true}}'); disc().save(T + 'blank_sigil.png')
    for g in GLYPHS: disc(g).save(T + f'{g}_sigil.png')
    B = sys.argv[1] + '/textures/block/'; os.makedirs(B, exist_ok=True)
    for g, (rows, core, glow) in {**GLYPHS, 'rune': RUNE}.items(): mark(rows, core, glow).save(B + f'sigil_mark_{g}.png')
    print('ok')
