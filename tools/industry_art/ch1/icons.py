"""Chapter 1 item icons, drawn by hand as tone grids (style guide: edges are the material's own darker shade, light
from the top-left, 7-9 tones). References studied: vanilla tools (2-pixel handles, top-left light), TConstruct's sledge and vein hammers (a head turned
across the handle), Create's and Supplementaries' wrenches, and our own Adventure Book and Field Guide (the journal
keeps their exact book shape).
Usage: python3 icons.py <out dir>"""
import os, sys
from PIL import Image

STEEL = {'O': (58, 60, 70), 'o': (50, 52, 62), '2': (82, 86, 98), '3': (122, 126, 136), '4': (168, 172, 180), '5': (214, 218, 222)}
OAK = {'a': (56, 38, 18), 'b': (92, 66, 34), 'c': (134, 98, 54), 'd': (170, 130, 76)}
BRASS = {'p': (104, 62, 30), 'q': (152, 98, 40), 'r': (196, 138, 58), 's': (228, 182, 96), 't': (250, 224, 156)}
LEATHER = {'A': (62, 34, 20), 'B': (96, 54, 30), 'C': (132, 78, 42), 'D': (166, 104, 60), 'E': (192, 134, 82)}
PAPER = {'w': (204, 194, 164), 'x': (234, 228, 204)}
RED = {'R': (122, 30, 30), 'S': (170, 52, 44)}
BOOK = {'0': (36, 22, 12), '1': (66, 40, 22), '2': (138, 92, 50), '3': (84, 52, 28), '4': (102, 64, 34),
        '6': (150, 104, 56), '8': (52, 32, 18), '9': (150, 122, 88), 'a': (214, 184, 136), 'b': (176, 136, 90),
        'c': (22, 13, 8), 'd': (246, 228, 192), 'e': (150, 48, 40), 'f': (82, 22, 20),
        'F': (234, 190, 100), 'G': (168, 118, 52), 'H': (88, 56, 26)}   # F/G/H: the brass gear and its hub
PAL = {**STEEL, **OAK, **BRASS, **LEATHER, **PAPER, **RED}   # the tools and the pouch


HAMMER = [  # a smith's hammer: a steel head with a striking face on the left, brass collar, oak handle
    "................",
    "........OO......",
    ".......O55O.....",
    "......O5544O....",
    "......O454443O..",
    ".......O44332O..",
    "........O33222..",
    "........rO22O...",
    ".......sqpOO....",
    "......dba.......",
    ".....cba........",
    "....dba.........",
    "...cba..........",
    "..dba...........",
    ".cba............",
    ".aa.............",
]
WRENCH = [  # a steel spanner with an open jaw top-right and a brass grip
    ".........52...52",
    ".........432..42",
    ".........432.532",
    "........5332.432",
    "........4333433O",
    "........433333O.",
    ".......533332O..",
    "......53322O....",
    ".....533O.......",
    "....533O........",
    "...533O.........",
    "..533O..........",
    ".533O...........",
    ".43O............",
    ".2O.............",
    "................",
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
    "........000.....",
    "......001230....",
    "....001442240...",
    "..001444GFG240..",
    "001344FFHFF4430.",
    "06344444GFG4460.",
    "001444444444889.",
    "00a144444488bab.",
    "c1da134488baab08",
    ".c1da188baab08cc",
    "..c1dabaab08cc..",
    "...c1dab88cc....",
    "....c18ecc......",
    ".....cce........",
    ".......f........",
]

def paint(grid, pal=None):
    pal = pal or PAL
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), pal[ch] + (255,))
    return im

ICONS = {'artificers_hammer': HAMMER, 'artificers_wrench': WRENCH, 'parts_pouch': POUCH, 'artificers_journal': JOURNAL}
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for k, g in ICONS.items(): paint(g, BOOK if k == 'artificers_journal' else PAL).save(os.path.join(out, k + '.png'))
    print('ok')
