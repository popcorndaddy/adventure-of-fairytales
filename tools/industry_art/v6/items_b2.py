"""Icon redesign, batch 2: the plates (the owner kept the old gear, wire and spring, 13 Dec). Silhouettes placed by hand as grids; tones from
the batch 1 ramps. Usage: python3 items_b2.py <outdir>"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from items_b1 import MOON, EMBERBRASS, paint
from PIL import Image

IRON = {'1': (44, 44, 48), '2': (70, 70, 76), '3': (98, 98, 104), '4': (128, 128, 134), '5': (160, 160, 164),
        '6': (192, 192, 194), '7': (222, 222, 222), '8': (250, 250, 248)}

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
def build():
    return {
        'iron_plate': paint(PLATE, IRON),
        'emberbrass_plate': paint(PLATE, EMBERBRASS),
        'moonsilver_plate': paint(PLATE, MOON),
    }

if __name__ == '__main__':
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for n, im in build().items():
        im.save(os.path.join(od, n + '.png')); print(n)
    for nm, g in (('PLATE', PLATE),):
        bad = [i for i, r in enumerate(g) if len(r) != 16]
        if bad: print('row length problem', nm, bad)
