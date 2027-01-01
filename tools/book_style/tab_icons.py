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

# ------------------------------------------------------------------ Adventure Book (the Adventure Book, oxblood leather)
GOLD = {"O": (110, 62, 14), "S": (176, 112, 26), "F": (226, 168, 48), "H": (255, 226, 120)}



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

# Dragons: a whole red dragon's head in profile facing right, after the shape of Ice and Fire's dragon skull item:
# two bone horns swept back, gold eye, long snout, teeth, jaw spikes, no cut-off neck (owner, 28 Dec).
DRAGON = ("""
.OO..OO......
OIIOOIIO.....
OJIIOJIIO....
.OJJIOJJIO...
..OOJOOJJOO..
.OSFHHHHHFOO.
OSFFFHHEKFFO.
OSSFFFFKKFFHO
.OSSFFFFFFFFN
OSOSSFFFFFFFO
.O.OSSMWMWMWO
..OSOOSSSSSO.
...O..OOOOO..
""", {"O": (74, 20, 20), "S": (124, 34, 30), "F": (180, 50, 38), "H": (228, 106, 74), "E": (255, 222, 96), "K": (40, 10, 10), "N": (40, 10, 10), "M": (74, 20, 20), "W": (250, 240, 216), "J": (158, 124, 82), "I": (230, 212, 166)})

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

ADVENTURE = {   # the questbook's chapters (owner, 27 Dec)
    "pack": SUN, "first_days": PACK, "nether": POTION, "legends": DRAGON, "end": PORTAL,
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

# Thriving Crops: a full-grown crop in tilled soil.
CROP = ("""
......O......
..O..OHO..O..
.OHO.OYO.OHO.
OHYSOHYSOHYSO
OYYSOYYSOYYSO
OHYSOHYSOHYSO
OYYSOYYSOYYSO
.OYOOYYSOOYO.
..OGOOYOOGO..
...OGOGOGO...
....OGGGO....
..OOOOGOOOO..
.ODEDDDDEDDO.
..OOOOOOOOO..
""", {"O": (92, 60, 18), "H": (255, 238, 150), "Y": (236, 192, 64), "S": (188, 132, 36), "G": (98, 150, 48), "D": (112, 76, 46), "E": (150, 108, 70)})

# Hive Jobs: a straw hive.
HIVE = ("""
....OOOOO....
...OHYYYSO...
..OHYYYYYSO..
..ODDDDDDDO..
.OHYYYYYYYSO.
.OHYYYYYYYSO.
.ODDDDDDDDDO.
OHYYYOOOYYYSO
OHYYOKKKOYYSO
ODDDOKKKODDDO
OHYYOKKKOYYSO
OSSSOKKKOSSSO
.OOOOOOOOOOO.
""", {"O": (92, 56, 14), "D": (166, 104, 28), "S": (196, 134, 40), "Y": (232, 178, 64), "H": (255, 226, 130), "K": (48, 28, 14)})

# The Bee Shrine: a gold shrine crystal over its stone pillar.
SHRINE = ("""
......O......
.....OWO.....
....OWHYO....
...OWHHYSO...
...OHHYYSO...
...OHHYYSO...
....OHYSO....
.....OSO.....
......O......
..OGOOOOOGO..
..QGGLLGGDQ..
...QQGGDQQ...
...QLGGGDQ...
..QQQQQQQQQ..
""", {"O": (120, 68, 14), "W": (255, 252, 224), "H": (255, 226, 120), "Y": (238, 176, 48), "S": (190, 118, 28), "Q": (64, 58, 66), "G": (142, 136, 146), "L": (188, 184, 192), "D": (100, 94, 106)})

# Rare Combinations: two linked rings, honey gold and rune purple.
RINGS = ("""
...OOOO......
..OHHYYO.....
.OHYOOYSO....
OHYO.QQQQQ...
OYYOQLLPPPQ..
OYYQLPQQQPPQ.
OYSQLPQOYQPDQ
.OSQPPQSOQPDQ
..OQPPQO.QPDQ
...OQPPQQPDQ.
....QPPPDDQ..
.....QQQQQ...
""", {"O": (110, 64, 12), "H": (255, 234, 150), "Y": (240, 184, 56), "S": (196, 130, 32), "Q": (62, 30, 96), "L": (222, 184, 252), "P": (158, 96, 220), "D": (108, 58, 164)})

# Dragon Bees: the bee in a fire dragon's colours, with its horns.
DRAGON_BEE = ("""
.......OO.OO.
.OOO..OIOOIO.
OWWWO.OJOOJO.
OWWGWO.OJOJO.
.OWGGOOOOOO..
..OOFOKKFFHO.
.OFKKFKKFFFFO
OOFKKFKKFFEKO
.OSKKSKKSFFFO
..OOKSKKSSOO.
....OOOOOO...
""", {"O": (74, 18, 16), "F": (214, 70, 40), "H": (250, 150, 90), "S": (146, 38, 28), "K": (52, 18, 22), "E": (255, 222, 96), "W": (255, 244, 232), "G": (238, 190, 166), "J": (170, 136, 88), "I": (240, 222, 178)})

# Nectar Still: a corked tonic, honey gold.
TONIC = ("""
....OOOO....
...OCCCTO...
....OOOO....
....QWGQ....
...QW.GQ....
..QWHYYYGQ..
.QWHYYYYYGQ.
.QHYYYYYYAQ.
.QHYYYYYAAQ.
.QYYYYYAAAQ.
..QAAAAAAQ..
...QQQQQQ...
""", {"O": (96, 60, 26), "C": (214, 164, 96), "T": (158, 108, 54), "Q": (94, 72, 54), "W": (255, 255, 255), "G": (206, 216, 214), "H": (255, 232, 140), "Y": (244, 178, 48), "A": (204, 120, 24)})

# Beeswax and Lights: the mod's Wax Lantern, drawn larger.
LANTERN = ("""
.....OO.....
....O..O....
.....OO.....
...OOOOOO...
..OHBBBBDO..
.OOOOOOOOOO.
.OBOYYYYOBO.
.OBOYWWYOBO.
.OBAYWWYABO.
.OBAAYYAABO.
.OBOAAAAOBO.
.OOOOOOOOOO.
..OHBBBBDO..
...OOOOOO...
""", {"O": (84, 46, 16), "H": (240, 196, 104), "B": (206, 148, 60), "D": (158, 102, 36), "A": (244, 150, 48), "Y": (255, 214, 96), "W": (255, 250, 214)})

# The five sets read as one family with the Stormforged bolt: each is its element's own sign.
FROST = ("""
.....OOO.....
..OO.OWO.OO..
.OWHOOHOOHCO.
.OHHHOHOHHCO.
..OHHHHHHCO..
.OOOHHWHCOOO.
OWHHHWWWHHCCO
.OOOHHWHCOOO.
..OHHHHHHCO..
.OHHHOHOHHCO.
.OHCOOCOOCCO.
..OO.OCO.OO..
.....OOO.....
""", {"O": (36, 78, 122), "C": (98, 168, 216), "H": (166, 218, 244), "W": (246, 254, 255)})

LEAF = ("""
.......OOOOO.
.....OOHHHLO.
...OOHHLLVLO.
..OHHLLLVLSO.
.OHLLLLVLLSO.
.OHLLLVLLSO..
OHLLLVLLLSO..
OLLLVLLLSO...
OLLVLLLSO....
.OVLSSSO.....
.VOOOOO......
VO...........
O............
""", {"O": (28, 66, 26), "S": (54, 112, 40), "L": (92, 164, 56), "H": (168, 222, 104), "V": (40, 86, 32)})

SOUL = ("""
...OOOOOOO...
..OWWBBBBAO..
.OWWBBBBBAAO.
.OWBBBBBBBAO.
.OBKKKBKKKAO.
.OBKCKBKCKAO.
.OBKKKBKKKAO.
.OABBBKBBBAO.
..OOBBBBAOO..
...OBOBOAO...
...OAOAOAO...
....OOOOO....
""", {"O": (58, 34, 84), "W": (250, 244, 255), "B": (222, 208, 236), "A": (172, 150, 196), "K": (44, 24, 64), "C": (110, 240, 240)})


BEES_BOOK = {
    "start": SPROUT, "pollination": BLOOM, "cross": STAKE, "hybrids": SACK, "bees": BEE,
    "garden": CROP, "jobs": HIVE, "shrine": SHRINE, "combos": RINGS, "dragons": DRAGON_BEE, "still": TONIC,
    "decor": LANTERN, "stormforged": BOLT, "frostforged": FROST, "verdantforged": LEAF, "soulforged": SOUL,
    "reference": SCROLL,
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

# Ores: an ore block, Emberbrass clusters in stone.
ORE = ("""
OOOOOOOOOOOO
OHHHHHHHHHSO
OHSSSSKKSSDO
OHSKKSYAKSDO
OHKYAKKAKSDO
OHKAAEKSSSDO
OHSKKKSSKKDO
OHSSSSSKYADO
OHSKKSSKAEDO
OHKYAKSSKKDO
OSKAEKDDDDDO
OOOOOOOOOOOO
""", {"O": (58, 54, 58), "H": (168, 164, 166), "S": (130, 126, 128), "D": (98, 94, 98), "K": (76, 70, 72), "Y": (255, 226, 140), "A": (236, 150, 56), "E": (178, 88, 30)})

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

# Arcane Quarry: vanilla's iron pickaxe shape with a head two pixels thick and softer edges, so it still reads as a
# pickaxe at tab size (owner, 28 Dec: "no weird pickaxes").
PICK = ("""
..OOOOOO.....
.OWHHHFFOOO..
..OOOFFFFKBO.
.....OOFKBCO.
......OKBCFO.
.....OKBCOFFO
....OKBCO.OFO
...OKBCO..OFO
..OKBCO...OHO
.OKBCO....OHO
OKBCO.....OWO
OBCO.......O.
.OO..........
""", {"O": (66, 58, 58), "W": (255, 255, 255), "H": (226, 228, 232), "F": (180, 184, 192), "K": (170, 126, 68), "B": (134, 94, 46), "C": (98, 66, 32)})

BEES_BOOK["emberforged"] = FLAME   # the same flame as the Journal's Power tab

# the Journal's own (31 Dec 2026): wheat, a lantern and a brush from the game's items, and our Voidstone Shard
WHEAT = ("""
........A....
......BCD....
....B.CDAC..A
....BCAEADDA.
....DAFAEAAAB
....DEFDAEAB.
...CDFDEAEDCB
...DEFFDEABB.
...BFFDACB...
..CCBDCBBA...
BCEBBBB..BB..
ADCB.........
ABBB.........
B............
""", {'A': (141, 119, 61), 'B': (86, 81, 56), 'C': (127, 106, 51), 'D': (166, 149, 83), 'E': (205, 177, 89), 'F': (220, 187, 101)})

VOID = ("""
.......AAAAA
......ABBBBC
.....DEBBFGC
....ABEEFGHC
...AGBEGAHHC
..AEGBGDAHC.
.AEEGFAHAC..
AHHHBEAHC...
CAHEHEAC....
CCCAHEC.....
CCACHC......
.CCHA.......
..AA........
""", {'A': (26, 23, 48), 'B': (168, 180, 230), 'C': (14, 12, 24), 'D': (168, 238, 230), 'E': (84, 82, 143), 'F': (223, 246, 242), 'G': (124, 127, 184), 'H': (39, 35, 74)})

LANTERN = ("""
...A..
..AB..
..BA..
..A...
.ABBA.
.CDDC.
ABBBBA
DEFFED
CFGGFC
CGHIGC
CGIHGC
DFGGFD
ABBBBA
""", {'A': (62, 68, 83), 'B': (73, 80, 101), 'C': (139, 82, 48), 'D': (129, 64, 35), 'E': (195, 99, 34), 'F': (240, 145, 73), 'G': (249, 201, 102), 'H': (255, 255, 213), 'I': (253, 253, 139)})

BRUSH = ("""
.......AAA...
.......BCDAAA
......ABCBBCA
.....ACCBBBA.
.....ABCBBDCE
.....ACBBDCCE
....ACDBDCCE.
...FGHFEE....
..IJKLK......
.IJMNK.......
IJONP........
IJNP.........
.IP..........
""", {'A': (135, 110, 91), 'B': (238, 195, 154), 'C': (219, 166, 145), 'D': (191, 149, 127), 'E': (115, 95, 78), 'F': (165, 73, 38), 'G': (252, 153, 130), 'H': (251, 195, 182), 'I': (73, 54, 21), 'J': (134, 101, 38), 'K': (109, 52, 33), 'L': (193, 90, 54), 'M': (89, 67, 25), 'N': (117, 88, 33), 'O': (107, 81, 31), 'P': (32, 24, 10)})

JOURNAL = {   # one icon per tab, keyed by the journal's category ids
    "basics": HAMMER, "fire": FLAME, "turning": COG, "ores": ORE, "logistics": CHEST, "world": WHEAT, "resonance": CRYSTAL,
    "runes": RUNESTONE, "core": CORE, "quarry": PICK, "void": VOID, "decor": LANTERN, "discoveries": BRUSH,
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
