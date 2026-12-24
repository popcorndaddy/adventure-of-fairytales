"""Side-tab icons for every book in the shared style, drawn by hand as pixel grids at 1 texel per GUI pixel.

Rules (from docs/art/style-guide.md and the Book of Creatures review): each outline is the material's own darkest
shade, never black; light comes from the top left; 3 to 6 colours per icon; at most 13 px wide and 14 px tall so it
sits inside a parchment tab (tabs are 18 px apart, so neighbouring icons never touch). Books share an icon when they mean the same thing (the paw for creatures, the horned
skull for bosses, the bee for bees), so a player learns them once.
"""
from __future__ import annotations

from sprites import draw

# Creatures: a paw print, four toes close over one rounded pad.
PAW = ("""
....OO.OO....
...OHFOHFO...
...OFSOFSO...
.OO.OO.OO.OO.
OHFO.....OHFO
OFSO.....OFSO
.OO..OOO..OO.
....OHHFO....
...OHFFFFO...
..OHFFFFFSO..
..OFFFFFFSO..
...OFFFSSO...
....OOOOO....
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

# Bees: a bee in profile facing right, wing up, black bands, stinger behind.
BEE = ("""
.....OO......
....OWWO.....
....OWGWO....
..OOOOOOOOO..
.OYKKYHKKYEO.
OYYKKYYKKYEEO
.OYKKYYKKYYO.
..OSKKSSKKSO.
...OOOOOOOO..
""", {"O": (74, 46, 12), "Y": (232, 178, 40), "H": (255, 224, 120), "S": (176, 118, 22), "K": (52, 36, 20),
      "E": (30, 20, 14), "W": (236, 244, 246), "G": (176, 204, 214)})

# ------------------------------------------------------------------ Adventure Book (Apollo's journal, oxblood leather)
GOLD = {"O": (110, 62, 14), "S": (176, 112, 26), "F": (226, 168, 48), "H": (255, 226, 120)}

# Apollo's Notes: a sealed letter (the chapter is his letters), cream paper with the flap folds and a red wax seal.
LETTER = ("""
.OOOOOOOOOOO.
OWWWWWWWWWWPO
OWLPPPPPPPLSO
OPPLPPPPPLPSO
OPPPLPPPLPPSO
OPPPPDRDPPPSO
OPPPDRHRDPPSO
OPPPPDRDPPPSO
OPPPPPPPPPPSO
OSSSSSSSSSSSO
.OOOOOOOOOOO.
""", {"O": (122, 96, 62), "W": (252, 246, 226), "P": (236, 222, 190), "L": (190, 168, 128), "S": (204, 184, 146),
      "R": (180, 44, 40), "D": (112, 24, 26), "H": (240, 120, 100)})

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

# Tinkers and Create: a brass cogwheel with an andesite hub.
COG = ("""
.....OOO.....
..OO.OHO.OO..
.OHHOOHOOHSO.
.OHHHHHHHHSO.
..OHHFFFFSO..
OOOHFOOOFSOOO
OHHHFOAOFSSSO
OOOHFOOOFSOOO
..OHFFFFSSO..
.OHSSSSSSSSO.
.OSSOOSOOSSO.
..OO.OSO.OO..
.....OOO.....
""", {"O": (96, 56, 14), "S": (170, 110, 30), "F": (214, 156, 52), "H": (246, 208, 110), "A": (60, 60, 64)})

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

# Dragons: a red dragon's head in profile facing left, two bone horns swept back, gold eye, closed jaw, no teeth.
DRAGON = ("""
.........IJ..
........IJ..I
.......IJ..IJ
.....OIJ..IJ.
....OHHOOIJ..
...OHFFFFFSO.
..OHFBBBFFSSO
.OHFFFEKFFSSO
OHHHFFFFFFSSO
OFNFFFFFFFSSO
OSSSSFFFFSSSO
.OMMMOSSSSSO.
..OOO.OSSSO..
......OSSO...
""", {"O": (64, 20, 18), "S": (120, 34, 28), "F": (170, 52, 36), "H": (220, 104, 70), "E": (255, 214, 90),
      "K": (40, 12, 10), "N": (90, 22, 18), "M": (96, 26, 22), "B": (96, 26, 22), "J": (92, 70, 48), "I": (206, 190, 150)})

# The End: an eye of ender, round green iris with a dark slit.
EYE = ("""
...OOOOO...
.OOTTTTTOO.
.OTGGGGGTO.
OTGLHKLLGTO
OTGHLKLLGTO
OTGLLKLLGTO
OTGLLKLLGTO
OTGGLKLGGTO
.OTGGGGGTO.
.OOTTTTTOO.
...OOOOO...
""", {"O": (10, 40, 34), "T": (24, 92, 74), "G": (58, 140, 74), "L": (140, 200, 70), "H": (214, 246, 160),
      "K": (12, 30, 12)})

ADVENTURE = {   # 13 chapters (owner, Dec 13: merged so the tabs fit inside the cover with a gap)
    "notes": LETTER, "chronicle": CROWN, "world": SUN, "travel": PACK, "food": FISH, "crafting": COG,
    "bees": BEE, "villages": BELL, "gear": SWORD, "magic": POTION,
    "creatures": DRAGON, "realms": PORTAL, "bosses": SKULL,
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

# Cultivars: a tied seed sack with a leaf mark.
SACK = ("""
....O..O....
.....OO.....
....OJJO....
...OHPPSO...
..OHPPPPSO..
.OHPPPPPPSO.
OHPPPLLPPPSO
OPPPLLGPPPSO
OPPPPGPPPPSO
OPPPPPPPPSSO
.OSSSSSSSSO.
..OOOOOOOO..
""", {"O": (92, 66, 36), "J": (196, 160, 96), "H": (226, 200, 150), "P": (196, 162, 108), "S": (150, 116, 70),
      "L": (110, 170, 56), "G": (60, 110, 34)})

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
    "start": SPROUT, "pollination": BLOOM, "cross": STAKE, "cultivars": SACK, "bees": BEE,
    "stormforged": BOLT, "reference": SCROLL,
}

CREATURES = {"creatures": PAW, "companions": HEART, "bosses": SKULL}

# ------------------------------------------------------------------ Artificer's Journal (Storage & Industry), owner's OK 24 Dec
J_IRON = {"O": (52, 54, 64), "S": (118, 120, 130), "F": (168, 170, 178), "H": (222, 224, 230), "K": (84, 86, 96)}
J_WOOD = {"W": (66, 42, 20), "D": (128, 88, 46), "L": (184, 138, 80)}
# Getting Started is the mod's own Artificer's Hammer, made smaller.
HAMMER = ("""
......aaa....
.....abca....
....abcbda...
...abcdbbda..
...eccddbbdee
...eeccdddcde
.....efcdccce
....ghefccfe.
...ghijeffe..
..ghij.eee...
.ghij........
ghij.........
jjj..........
""",{"a":(92,95,106),"b":(236,237,240),"c":(160,162,168),"d":(200,202,206),"e":(54,56,66),"f":(128,130,138),"g":(92,66,34),"h":(170,130,76),"i":(134,98,54),"j":(62,42,20)})

FLAME = ("""
......O......
.....OFO.....
.....ORFO....
....ORFYO....
...ORRFYFO...
..ORRFYYFO...
..ORFYYWYFO..
.ORRFYWWYFO..
.ORFYWWWYRO..
.ORFYWWWYRO..
..ORFYWYFRO..
...OORRRRO...
.....OOOO....
""",{"O":(110,30,14),"R":(196,60,22),"F":(238,120,30),"Y":(252,196,70),"W":(255,244,190)})

ORE = ("""
....OOO......
..OOHHSO.OO..
.OHHAHSSOHSO.
.OHAASSDOSSO.
OHHASSSDDSSO.
OHSSSDSSDDSO.
OSSDDSSAASDO.
.OSDSSAHASDO.
.OSSDSSAASO..
..OSDDSSSDO..
..OOSDDDOO...
....OOOO.....
""",{"O":(82,58,44),"D":(138,98,72),"S":(186,146,110),"H":(222,190,154),"A":(244,224,198)})

CHEST = ("""
.OOOOOOOOOOO.
OHHHHHHHHHHFO
OHFFFFFFFFFSO
OFFFFFFFFFFSO
OOOOOAAOOOOOO
OSDDDAKADDDSO
OHFFFFAFFFFSO
OFFFFFFFFFFSO
OFFFFFFFFFFSO
OFSSSSSSSSSSO
OOOOOOOOOOOOO
""",{"O":(70,44,22),"S":(112,74,38),"D":(150,104,56),"F":(176,128,70),"H":(214,172,110),"A":(200,200,206),"K":(70,70,78)})

GRID = ("""
OOOOOOOOOOOOO
OHHHFOHHFOHFO
OHFFSOHFSOFSO
OFFSSOFSSOSSO
OOOOOOOOOOOOO
OHHFOVVPOHFFO
OHFSOVPPOFFSO
OFSSOPPDOFSSO
OOOOOOOOOOOOO
OHFFOHFFOHFSO
OFFSOFFSOFSSO
OFSSOFSSOSSSO
OOOOOOOOOOOOO
""",{"O":(74,48,26),"S":(128,88,46),"F":(170,124,70),"H":(212,170,110),"V":(232,206,255),"P":(178,120,240),"D":(110,64,170)})

CRYSTAL = ("""
.....O.......
....OWO..O...
....OHPO.OO..
.O..OHPO.OHO.
.OO.OHPOOHPO.
.OHOOHPPOHPO.
.OHPOHPPOHDO.
..OHOHPDOPO..
..OHPOPDOPO..
...OHPPDDO...
..OOOOOOOOO..
.ODDSSSSDDDO.
..OOOOOOOOO..
""",{"O":(54,22,92),"D":(96,46,150),"P":(150,90,214),"H":(206,160,250),"W":(250,236,255),"S":(98,90,96)})

RUNESTONE = ("""
...OOOOOOO...
..OHHHHSSSO..
.OHSSSSSSSDO.
.OHSVSVSVSDO.
.OHSPSPSPSDO.
.OHSSPPPSSDO.
.OHSSSPSSSDO.
.OHSSSPSSSDO.
.OHSSSPSSSDO.
.OHSSSSSSSDO.
.OSDDDDDDDDO.
..OOOOOOOOO..
""",{"O":(56,52,58),"D":(92,88,96),"S":(132,128,136),"H":(176,172,180),"V":(226,200,255),"P":(160,96,240)})

CORE = ("""
....OOOOO....
..OOGGGGGOO..
.OGGO...OGGO.
.OGO..W..OGO.
OGO..OHO..OGO
OGO.OHPDO.OGO
OGO.OPPDO.OGO
OGO..ODO..OGO
.OGO..O..OGO.
.OGGO...OGGO.
..OOGGGGGOO..
....OOOOO....
""",{"O":(80,50,16),"G":(220,170,64),"W":(250,236,255),"H":(214,170,255),"P":(156,92,232),"D":(92,44,150)})

# Arcane Quarry: vanilla's iron pickaxe, pixel for pixel (owner, 24 Dec: use the vanilla design when one exists).
PICK = ("""
....OOOOO....
...OBHFFHOKW.
....ODDDFFLX.
........KHFD.
.......KWXFHD
......KLX.DFD
.....KWX..DFD
....KLX...DHD
...KWX....DBD
..KLX......D.
.KWX.........
KLX..........
XX...........
""", {"O": (68, 68, 68), "B": (255, 255, 255), "H": (216, 216, 216), "F": (193, 193, 193), "K": (73, 54, 21),
      "W": (104, 78, 30), "D": (24, 24, 24), "L": (137, 103, 39), "X": (40, 30, 11)})

JOURNAL = {   # one icon per tab, keyed by the journal's category ids (tools/industry_book/journal.py)
    "basics": HAMMER, "machines": COG, "power": FLAME, "ores": ORE, "logistics": CHEST, "automation": GRID,
    "resonance": CRYSTAL, "runes": RUNESTONE, "core": CORE, "quarry": PICK,
}

BOOKS = {"adventure_book": ADVENTURE, "field_guide": BEES_BOOK, "book_of_creatures": CREATURES, "artificers_journal": JOURNAL}


def icons(book):
    return {k: draw(v) for k, v in BOOKS[book].items()}


if __name__ == "__main__":
    import sys
    from sprites import sheet
    out = sys.argv[1] if len(sys.argv) > 1 else "/tmp"
    for b in BOOKS:
        sheet(icons(b)).save(f"{out}/{b}_tabs.png")
        print(f"{out}/{b}_tabs.png")
