"""Side-tab icons for every book in the shared style, drawn by hand as pixel grids at 1 texel per GUI pixel.

Rules (from docs/art/style-guide.md and the Book of Creatures review): each outline is the material's own darkest
shade, never black; light comes from the top left; 3 to 6 colours per icon; at most 13 px wide and 13 px tall so it
sits inside a parchment tab. Books share an icon when they mean the same thing (the paw for creatures, the horned
skull for bosses, the bee for bees), so a player learns them once.
"""
from __future__ import annotations

from sprites import draw

# ------------------------------------------------------------------ shared marks (first drawn for the Book of Creatures)
PAW = ("""
...OO...OO...
..OHFO.OHFO..
..OFSO.OFSO..
...OO...OO...
.OO.......OO.
OHFO.....OHFO
OFSO.....OFSO
.OO.OOOOO.OO.
...OHFFFFO...
..OHFFFFFFO..
..OFFFFFFSO..
...OFSOFSO...
....OO.OO....
""", {"O": (78, 50, 20), "S": (122, 84, 34), "F": (164, 118, 50), "H": (226, 184, 96)})

HEART = ("""
.OOO...OOO.
OHHRO.ORRSO
OHRRRORRRSO
ORRRRRRRRSO
ORRRRRRRSSO
.ORRRRRRSO.
..ORRRRSO..
...ORRSO...
....OSO....
.....O.....
""", {"O": (70, 18, 22), "S": (120, 30, 34), "R": (176, 42, 40), "H": (232, 130, 110)})

SKULL = ("""
J...........J
KJ.........JK
KJ..OOOOO..JK
.KJOWWBBBOJK.
..KOWBBBAOK..
...OEEBEEO...
...OEEBEEO...
...OBBEBAO...
....OBABO....
....OBDBO....
.....OOO.....
""", {"O": (110, 106, 84), "A": (203, 198, 165), "B": (232, 229, 210), "W": (252, 251, 237), "E": (44, 30, 28),
      "D": (123, 120, 98), "K": (84, 58, 40), "J": (150, 112, 72)})

# A plump bee seen from the side, wings up, sting to the left. Honey yellow and soot black, pale wing glass.
BEE = ("""
.....OO......
....OWWQ.....
...QWWGQ.....
...QWGGQ.....
..OOQQQOOOO..
.OYYKKYYKKEO.
OKYHKKYYKKYO.
.OSYKKSYKKO..
..OOOOOOOO...
""", {"O": (74, 46, 12), "Y": (232, 178, 40), "H": (255, 224, 120), "S": (176, 118, 22), "K": (52, 36, 20),
      "E": (30, 20, 14), "W": (236, 244, 246), "G": (176, 204, 214), "Q": (110, 130, 140)})

# ------------------------------------------------------------------ Adventure Book (Apollo's journal, oxblood leather)
GOLD = {"O": (110, 62, 14), "S": (176, 112, 26), "F": (226, 168, 48), "H": (255, 226, 120)}

QUILL = ("""
.........OOO
........OWWO
.......OWWBO
......OWWBSO
.....OWWBSO.
....OWWBSO..
...OWBBSO...
...OBBSO....
..OOSSO.....
..OIOO......
.OIO........
OIO.........
""", {"O": (110, 106, 84), "W": (252, 251, 237), "B": (222, 218, 200), "S": (170, 164, 140), "I": (40, 30, 34)})

CROWN = ("""
.O....O....O.
OHO..OHO..OHO
OFO..OFO..OFO
OFFO.OFO.OFFO
OFFFOFFFOFFFO
OHFFFFFFFFFSO
OFRFFFGFFFRSO
OFFFFFFFFFFSO
OSSSSSSSSSSSO
.OOOOOOOOOOO.
""", {**GOLD, "R": (176, 42, 40), "G": (64, 150, 170)})

SUN = ("""
.....F.....
.F...F...F.
..F.OOO.F..
...OHHFO...
..OHFFFFO..
FFOHFFFSOFF
..OFFFFSO..
...OFSSO...
..F.OOO.F..
.F...F...F.
.....F.....
""", GOLD)

PACK = ("""
...OOOOO...
..OO...OO..
.OOOOOOOOO.
OHLLLLLLLSO
OLLLLLLLLSO
OLOOOOOOOSO
OLOLLBLLOSO
OLOLLDLLOSO
OLOOOOOOOSO
OLLLLLLLLSO
OSSSSSSSSSO
.OOOOOOOOO.
""", {"O": (62, 36, 20), "S": (104, 62, 32), "L": (146, 92, 48), "H": (190, 132, 76), "B": (226, 184, 96),
      "D": (164, 118, 50)})

FISH = ("""
....OOOO...OO
..OOHHFFO.OSO
.OHFFFFFFOOSO
OEFFFFFFFSSO.
OFFFFFFFSSSO.
.OOSSFFSSOOSO
...OOSSSO.OSO
.....OOO...OO
""", {"O": (98, 44, 38), "S": (176, 84, 70), "F": (222, 124, 100), "H": (248, 190, 164), "E": (36, 22, 22)})

HAMMER = ("""
......OO....
.....OHWO...
....OHWWSO..
...OHWWSSO..
....OWSSSSO.
.....OSOSSO.
....OBO.OO..
...OBO......
..OBO.......
.ODO........
ODO.........
OO..........
""", {"O": (52, 52, 58), "S": (130, 130, 138), "W": (200, 200, 206), "H": (240, 240, 244), "B": (150, 104, 56),
      "D": (98, 64, 34)})

CRATE = ("""
OOOOOOOOOOO
OHHHHHHHHFO
OHOOOOOOOFO
OHOFFFFLOFO
OHOFFFLSOFO
OHOFFLSFOFO
OHOFLSFFOFO
OHOLSFFFOFO
OHOOOOOOOFO
OFSSSSSSSSO
OOOOOOOOOOO
""", {"O": (70, 44, 22), "S": (112, 74, 38), "F": (158, 112, 62), "L": (196, 150, 92), "H": (214, 172, 110)})

BELL = ("""
....OOO....
....O.O....
...OOOOO...
..OHHFFSO..
..OHFFFSO..
..OHFFFSO..
.OHFFFFFSO.
.OHFFFFFSO.
OHFFFFFFFSO
OOOOOOOOOOO
....OKO....
.....O.....
""", {**GOLD, "K": (62, 36, 20)})

SWORD = ("""
.........OOO
........OWWO
.......OWWSO
......OWWSO.
.....OWWSO..
.OO.OWWSO...
.OGOWWSO....
..OGGSO.....
..OBOGO.....
.OBO.OO.....
OBO.........
OO..........
""", {"O": (60, 60, 64), "W": (236, 236, 236), "S": (160, 160, 166), "G": (226, 168, 48), "B": (122, 82, 44)})

AMULET = ("""
C.........C
.C.......C.
.C.......C.
..C.....C..
...C...C...
....OOO....
...OHTTO...
..OHTTTSO..
..OTTTTSO..
...OTTSO...
....OSO....
.....O.....
""", {"C": (204, 146, 58), "O": (24, 70, 74), "S": (36, 120, 122), "T": (64, 190, 176), "H": (190, 250, 232)})

POTION = ("""
...OOO...
...OCO...
...OCO...
..OOOOO..
.OGGGGGO.
OGHPPPPSO
OHPPPPPSO
OPPPPPPSO
OPPPPPSSO
.OPPPSSO.
..OOOOO..
""", {"O": (52, 26, 66), "C": (164, 118, 50), "G": (200, 214, 222), "H": (236, 196, 250), "P": (160, 74, 204),
      "S": (104, 44, 140)})

PORTAL = ("""
...OOOOO...
..OHHHHSO..
.OHOOOOOSO.
.OHOPPQOSO.
OHOPPQPPOSO
OHOPQPPQOSO
OHOPPQPQOSO
OHOQPPQPOSO
OHOPQPPPOSO
OHOPPPQPOSO
OHOOOOOOOSO
OSSSSSSSSSO
OOOOOOOOOOO
""", {"O": (54, 50, 60), "S": (92, 88, 98), "H": (146, 142, 150), "P": (110, 52, 170), "Q": (206, 150, 250)})

DRAGON = ("""
........O.OO.
.......OHOHO.
......OHFHO..
...OOOHFFOO..
..OHHFFFFFSO.
OOHFFEFFFFFSO
OHFFFFFFFFFSO
OKFFFSSSFFSO.
.OTOTOOOSFSO.
..O.O..OSSO..
.......OSO...
.......OO....
""", {"O": (64, 20, 18), "S": (120, 34, 28), "F": (170, 52, 36), "H": (220, 104, 70), "E": (255, 214, 90),
      "T": (240, 232, 210), "K": (40, 12, 10)})

ENDER_EYE = ("""
...OOOOO...
..OHHGGGO..
.OHGGGGGSO.
OHGGGOGGGSO
OGGGOKOGGSO
OGGGOKOGGSO
OGGGOKOGGSO
OGGGGOGGSSO
.OGGGGGSSO.
..OSSSSSO..
...OOOOO...
""", {"O": (12, 52, 44), "S": (24, 92, 74), "G": (52, 150, 112), "H": (150, 230, 190), "K": (8, 24, 20)})

ADVENTURE = {
    "notes": QUILL, "chronicle": CROWN, "world": SUN, "travel": PACK, "food": FISH, "crafting": HAMMER,
    "industry": CRATE, "bees": BEE, "villages": BELL, "gear": SWORD, "trinkets": AMULET, "magic": POTION,
    "creatures": PAW, "realms": PORTAL, "dragons": DRAGON, "bosses": SKULL, "end": ENDER_EYE,
}

# ------------------------------------------------------------------ Mystical Bees (slate leather, honey gilt, storm blue)
SPROUT = ("""
...OO.......
..OHLO.OOO..
..OLLSOHLLO.
...OLSOLLSO.
....OSOSSO..
.....OSO....
.....OSO....
..OOOOOOOO..
.ODDDDDDDDO.
OEDDEDDDEDDO
OOOOOOOOOOOO
""", {"O": (34, 60, 22), "S": (70, 112, 36), "L": (110, 170, 56), "H": (176, 226, 110), "D": (104, 72, 44),
      "E": (140, 100, 64)})

BLOOM = ("""
....OOO....
...OHFFO...
.OOOFFFOOO.
OHFOOYOOFSO
OFFOYYYOFSO
.OOOOYOOOO.
...OFFSO...
....OSO.OO.
.OO..OSOLSO
OLLO.OSOOO.
.OSSOOSO...
..OO.OSO...
""", {"O": (60, 40, 84), "F": (170, 120, 220), "H": (226, 196, 250), "S": (112, 72, 160), "Y": (255, 214, 90),
      "L": (110, 170, 56)})

STAKE = ("""
.Y.....Y...
..Y.O.Y....
....OH.....
.YYOHSOYY..
....OHO....
..Y.OSO.Y..
.Y..OHO..Y.
....OSO....
....OHO....
....OSO....
...OOSOO...
..OHHSSSO..
...OOOOO...
""", {"O": (62, 40, 24), "S": (112, 76, 44), "H": (170, 124, 76), "Y": (120, 236, 250)})

SEEDS = ("""
....OO......
...OHGO.....
...OGGO..OO.
...OGSO.OHGO
....OO..OGGO
.OO.....OGSO
OHGO.....OO.
OGGO.OO.....
OGSO.OHGO...
.OO..OGGO...
.....OGSO...
......OO....
""", {"O": (40, 50, 30), "H": (200, 226, 150), "G": (130, 170, 80), "S": (84, 116, 50)})

BOLT = ("""
......OOOO
.....OHHCO
....OHHCO.
...OHHCO..
..OHHCOOO.
.OHHHHHHCO
..OOOHHCO.
....OHCO..
...OHCO...
..OHCO....
..OCO.....
..OO......
""", {"O": (20, 60, 80), "C": (40, 150, 196), "H": (190, 250, 255)})

SCROLL = ("""
.OOOOOOOOO.
OHPPPPPPPSO
OOOOOOOOOOO
.OPPPPPPPO.
.OPIIIIIPO.
.OPPPPPPPO.
.OPIIIIPPO.
.OPPPPPPPO.
OOOOOOOOOOO
OHPPPPPPPSO
.OOOOOOOOO.
""", {"O": (120, 92, 60), "S": (196, 164, 118), "P": (240, 224, 188), "H": (252, 244, 222), "I": (98, 80, 64)})

BEES_BOOK = {
    "start": SPROUT, "pollination": BLOOM, "cross": STAKE, "cultivars": SEEDS, "bees": BEE,
    "stormforged": BOLT, "reference": SCROLL,
}

CREATURES = {"creatures": PAW, "companions": HEART, "bosses": SKULL}

BOOKS = {"adventure_book": ADVENTURE, "field_guide": BEES_BOOK, "book_of_creatures": CREATURES}


def icons(book):
    return {k: draw(v) for k, v in BOOKS[book].items()}


if __name__ == "__main__":
    import sys
    from sprites import sheet
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    for b in BOOKS:
        sheet(icons(b)).save(f"{out}/{b}_tabs.png")
        print(f"{out}/{b}_tabs.png")
