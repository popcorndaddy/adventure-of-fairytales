"""Chapter 11 items, hand-placed grids: the Runesteel ingot (the approved ingot grid, tools/industry_art/v5/ingot_grid.py, in
Runesteel's dark green-steel with a violet rune burning along its top face), the Blank Sigil (a Runesteel disc with a lit rim and an
engraved ring) and the four sigils (the same disc with a glyph in the sigil's colour, glowing on the metal around it).
Studied first: vanilla iron and netherite ingots, the nether star, Ars Nouveau's glyphs and Botania's runes (for how a symbol reads
at 16 px), our Moonsilver and Emberbrass ingots. The glyphs are our own shapes.
    python3 items.py <assets/aof_industry>      (writes textures/item)"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'v5')); from ingot_grid import INGOT

RAMP = {'1': '121615', '2': '1B2120', '3': '252D2C', '4': '303A38', '5': '3E4A48', '6': '52615E', '7': '6A7C78', '8': '9CB2AB'}
VIOLET = {'a': '5E3E9E', 'b': '9A72E0', 'c': 'E2D0FF'}       # rune: edge, glow, white-hot core
# along the top face where Emberbrass carries its crack (the approved mark's line), with a dark scorch under it
RUNE = [(4, 6, 'a'), (5, 6, 'b'), (6, 5, 'c'), (7, 5, 'c'), (8, 5, 'b'), (9, 4, 'b'), (10, 4, 'a'), (5, 7, '2'), (6, 6, '2'), (7, 6, '2'), (8, 6, '2')]

def ingot():
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(INGOT):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), tuple(int(RAMP[c][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    for x, y, t in RUNE: im.putpixel((x, y), tuple(int((VIOLET.get(t) or RAMP[t])[i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im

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
    'reach':    ([".#.#..",
                  "..#.#.",
                  "...#.#",
                  "...#.#",
                  "..#.#.",
                  ".#.#.."], 'D8F0FF', '6FB8F0'),          # two chevrons reaching forward
    'ward':     (["######",
                  "#....#",
                  "#.##.#",
                  "#.##.#",
                  ".#..#.",
                  "..##.."], 'FFF2B8', 'D8B85A'),          # a shield with a keep inside
    'quiet':    (["......",
                  "......",
                  "#....#",
                  ".####.",
                  "#.##.#",
                  "......"], 'EEF0F4', 'A0A6B0'),          # a closed eye, its lashes down
}
def hexrgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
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

if __name__ == '__main__':
    T = sys.argv[1] + '/textures/item/'; os.makedirs(T, exist_ok=True)
    ingot().save(T + 'runesteel_ingot.png'); disc().save(T + 'blank_sigil.png')
    for g in GLYPHS: disc(g).save(T + f'{g}_sigil.png')
    print('ok')
