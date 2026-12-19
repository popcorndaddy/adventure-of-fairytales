"""Chapter 1 item icons, drawn by hand as tone grids (style guide: edges are the material's own darker shade, light
from the top-left, 7-9 tones). References studied: vanilla axe (handle), bundle, book; Supplementaries' wrench.
Usage: python3 icons.py <out dir>"""
import os, sys
from PIL import Image

STEEL = {'o': (50, 52, 62), '2': (82, 86, 98), '3': (122, 126, 136), '4': (168, 172, 180), '5': (214, 218, 222)}
OAK = {'a': (56, 38, 18), 'b': (92, 66, 34), 'c': (134, 98, 54), 'd': (170, 130, 76)}
BRASS = {'p': (104, 62, 30), 'q': (152, 98, 40), 'r': (196, 138, 58), 's': (228, 182, 96), 't': (250, 224, 156)}
LEATHER = {'A': (62, 34, 20), 'B': (96, 54, 30), 'C': (132, 78, 42), 'D': (166, 104, 60), 'E': (192, 134, 82)}
PAPER = {'w': (204, 194, 164), 'x': (234, 228, 204)}
RED = {'R': (122, 30, 30), 'S': (170, 52, 44)}
PAL = {**STEEL, **OAK, **BRASS, **LEATHER, **PAPER, **RED}

HAMMER = [  # a smith's hammer: a steel head with a striking face on the left, brass collar, oak handle
    "................",
    "....o22222o.....",
    "...o4555543o....",
    "..o455555432o...",
    "..2455554432o...",
    "..24444443322...",
    "...o2rsr222o....",
    "....qtrq........",
    "....dcqa........",
    "...dcb..........",
    "..dcb...........",
    ".dcb............",
    "dcb.............",
    "cb..............",
    "a...............",
    "................",
]
WRENCH = [  # a steel spanner with an open jaw top-right and a brass grip
    "..........o22o..",
    ".........o45..o.",
    "........o45....2",
    "........345...o2",
    "........3442.o32",
    "........o34443o.",
    ".......o34443o..",
    "......o3443oo...",
    ".....o3443o.....",
    "....trq3o.......",
    "...tsrqo........",
    "..tsrq..........",
    ".tsrq...........",
    "o4rq............",
    "o32o............",
    ".oo.............",
]
POUCH = [  # a leather belt pouch, flap closed with a brass buckle
    "................",
    "......pqqp......",
    "......q..q......",
    "...BBBBBBBBBB...",
    "..BEEEEEEEEEEB..",
    "..BDEEEEEEEEDB..",
    "..ABDDDrrDDDBA..",
    "..ACABBtsBBACA..",
    "..ACCCCqpCCCCA..",
    "..BDCCCCCCCCBA..",
    "..BDCCCCCCCCBA..",
    "..BDCCCCCCCCBA..",
    "..BCCCCCCCCCBA..",
    "..ABCCCCCCCBAA..",
    "...AAAAAAAAAA...",
    "................",
]
JOURNAL = [  # a leather-bound journal with brass corners, a gear on the cover and a red ribbon
    "................",
    "..ttBBBBBBBBtt..",
    "..tBCCCCCCCCBr..",
    "..BCDDDDDDDDCBx.",
    "..BCDDDrrDDDCBx.",
    "..BCDDrssrDDCBx.",
    "..BCDrsqqsrDCBx.",
    "..BCDrsqqsrDCBx.",
    "..BCDDrssrDDCBx.",
    "..BCDDDrrDDDCBx.",
    "..BCDDDDDDDDCBx.",
    "..BCDDDDDDDDCBw.",
    "..rBCCCCCCCCBrw.",
    "..prBBBBBBBBrpw.",
    "....wwwSwwwwww..",
    ".......R........",
]

def paint(grid):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), PAL[ch] + (255,))
    return im

ICONS = {'artificers_hammer': HAMMER, 'artificers_wrench': WRENCH, 'parts_pouch': POUCH, 'artificers_journal': JOURNAL}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for k, g in ICONS.items(): paint(g).save(os.path.join(out, k + '.png'))
    print('ok')
