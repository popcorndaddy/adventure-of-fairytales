"""Icon redesign, batch 2: the parts (plates, gear, wire, spring). Silhouettes placed by hand as grids; tones from
the batch 1 ramps. Usage: python3 items_b2.py <outdir>"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from items_b1 import MOON, EMBERBRASS, paint
from PIL import Image

IRON = {'1': (44, 44, 48), '2': (70, 70, 76), '3': (98, 98, 104), '4': (128, 128, 134), '5': (160, 160, 164),
        '6': (192, 192, 194), '7': (222, 222, 222), '8': (250, 250, 248)}
WOOD = {'a': (58, 36, 20), 'b': (92, 60, 32), 'c': (128, 88, 48), 'd': (164, 120, 70)}

# a pressed plate lying flat at vanilla's 3:1 angle: a raised stamped rim (light top-left, dark bottom-right), hammer
# marks in the middle, and a visible edge underneath (lit on the left)
PLATE = [  # a square plate seen from above (exact 2:1 edges), stamped rim, two hammer marks, edge lit on the left
    "................",
    "................",
    "................",
    "........333.....",
    "......3388733...",
    "....33887666533.",
    "..3388767666552.",
    ".38766676655112.",
    ".4116665551132..",
    "..4311551132....",
    "....431132......",
    "......32........",
    "................",
    "................",
    "................",
    "................",
]
# an eight-tooth gear: an octagonal body, square teeth on the sides, diagonal teeth on the corners, a hub hole
GEAR = [
    "................",
    "......2112......",
    "..12..2772..21..",
    "..2712788727721.",
    "...278888777621.",
    "...27888776665..",
    ".12788876666651.",
    ".278876..666551.",
    ".277776..655431.",
    ".1277666665541..",
    "...27666555541..",
    "...1666555441...",
    "..12245554431...",
    "..12..2443..11..",
    "......1111......",
    "................",
]
# a wooden spool wound with Moonsilver wire; the loose end trails off to the right
WIRE = [
    "................",
    "....aaaaaaaa....",
    "...adddddccba...",
    "...abccccbbba...",
    ".....18877641...",
    ".....17766531...",
    ".....18877641...",
    ".....17766531...",
    ".....18877641...",
    ".....17766531...",
    ".....18877641.67",
    ".....177665317..",
    "...adddddccba...",
    "...abccccbbba...",
    "....aaaaaaaa....",
    "................",
]
# a coil spring: bright front strands cross in front of dark back strands, four turns
SPRING = [  # four stacked rings: dark back arcs, bright front arcs, a short tail
    "................",
    "....22222222....",
    "...4........4...",
    "....78888776....",
    "....22222222....",
    "...4........4...",
    "....78888776....",
    "....22222222....",
    "...4........4...",
    "....78888776....",
    "....22222222....",
    "...4........4...",
    "....78888776....",
    "...........65...",
    "............4...",
    "................",
]

def shade_gear(grid):
    """Keep the hand-drawn gear silhouette; light it from the top left (8) to the bottom right (4), outline 1/2, and give
    the hub hole a lip: shadowed on its upper-left inside edge, lit on its lower-right."""
    out = [list(r) for r in grid]
    for y, r in enumerate(grid):
        for x, ch in enumerate(r):
            if ch in '345678':
                t = 8 - round((x + y - 6) / 5.5)
                out[y][x] = str(max(4, min(8, t)))
    for x, y in ((7, 6), (8, 6), (6, 7), (6, 8)): out[y][x] = '4'
    for x, y in ((9, 7), (9, 8), (7, 9), (8, 9)): out[y][x] = '8'
    return [''.join(r) for r in out]

def build():
    return {
        'iron_plate': paint(PLATE, IRON),
        'emberbrass_plate': paint(PLATE, EMBERBRASS),
        'moonsilver_plate': paint(PLATE, MOON),
        'emberbrass_gear': paint(shade_gear(GEAR), EMBERBRASS),
        'moonsilver_wire': paint(WIRE, MOON, WOOD),
        'moonsilver_spring': paint(SPRING, MOON),
    }

if __name__ == '__main__':
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for n, im in build().items():
        for row in (PLATE, GEAR, WIRE, SPRING): pass
        im.save(os.path.join(od, n + '.png')); print(n)
    for nm, g in (('PLATE', PLATE), ('GEAR', GEAR), ('WIRE', WIRE), ('SPRING', SPRING)):
        bad = [i for i, r in enumerate(g) if len(r) != 16]
        if bad: print('row length problem', nm, bad)
