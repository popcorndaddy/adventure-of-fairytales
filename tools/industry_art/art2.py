"""Second pass, Create-inspired: chunky bevelled materials with 5-6 tone ramps, bolts and grain; ores as overlays
on the game's own stone; machines as real 3D shapes. Every texture is written out pixel by pixel."""
from PIL import Image

PAL = {
    # oak-ish planks (warm)
    "A": (58, 36, 20), "B": (88, 58, 32), "C": (120, 84, 48), "D": (150, 110, 64), "E": (178, 136, 84), "F": (204, 164, 108),
    # iron (cool, chunky)
    "1": (34, 36, 42), "2": (60, 64, 72), "3": (92, 98, 108), "4": (128, 134, 144), "5": (166, 172, 182), "6": (208, 212, 220),
    # brass (polished)
    "m": (96, 58, 22), "n": (142, 92, 36), "p": (190, 132, 52), "q": (226, 172, 74), "r": (248, 210, 120), "s": (255, 240, 186),
    # fire-brick
    "u": (52, 22, 18), "v": (92, 40, 30), "w": (132, 62, 44), "x": (164, 88, 62), "y": (190, 116, 84),
    # fire and ember
    "f": (110, 30, 10), "g": (200, 80, 20), "h": (246, 150, 40), "i": (255, 214, 100), "j": (255, 246, 210),
    # moonsilver
    "M": (54, 66, 92), "N": (98, 118, 154), "O": (152, 172, 206), "P": (204, 220, 240), "Q": (246, 250, 255),
    # stone (preview only; in game the ore overlays sit on the game's own stone texture)
    "S": (98, 98, 100), "T": (114, 114, 116), "U": (128, 128, 130), "V": (142, 142, 144), "W": (158, 158, 160),
    "k": (14, 12, 12), ".": None,
}

def tex(rows):
    rows = rows.strip("\n").split("\n")
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if PAL[c]: im.putpixel((x, y), PAL[c] + (255,))
    return im

# Stone, written by hand for previews (irregular, low contrast, no grid).
STONE = tex("""
UUTUUVUUTTUUVUUU
UVUTTUUUUVUTUUTU
TUUUVUSTUUUUUVUU
UUTUUUTUUUVUTUUT
UVUUUTUUVUUUUUUU
UUUTUUUUUUTUUVUU
TUUUVUUTUUUUTUUU
UUVUUUUUUVUUUUTU
UTUUUTUVUUUTUUUU
UUUUVUUUUUUUVUUT
UVUTUUUTUVUUUUUU
UUUUUUVUUUUTUUVU
TUUVUTUUUUVUUUUU
UUUUUUUUTUUUUTUU
UVUTUUVUUUUVUUUV
UUUUTUUUUTUUUUUU""")

# Ore overlays: irregular embedded clusters, lit from the top-left, with dark seams where they meet the stone.
EMBER_ORE = tex("""
................
...kk...........
..kgfk......kk..
.kihgfk....kgfk.
.kjihfk...khigk.
..khgk....kihgf.
...kk......kgfk.
.......kk...kk..
......kihk......
.....kjihgk.....
.....kihgfk.....
......kggk...kk.
..kk...kk...kigk
.kigk.......khgk
.khgk........kk.
..kk............""")
MOON_ORE = tex("""
................
..........kk....
....kk...kPNk...
...kQOk..kONk...
...kPNMk..kk....
....kNk.........
.....k......kk..
...........kQOk.
..kk.......kPNMk
.kQOk.......kNk.
.kPNMk.......k..
..kNk...........
...k....kk......
.......kQOk.....
.......kONk.....
........kk......""")

# Ember dust, like gunpowder: a loose, grainy pile with stray grains.
EMBER_DUST = tex("""
................
................
................
................
................
.........g......
......k.........
.....kgk..f.....
....kghgk.......
...kgihgfgk.h...
..kghigfhgfk....
.kfhggihfgfgk...
.kgfhgfggfhfk.g.
..kffgfffgfk....
...kkkkkkkk.....
................""")

# Chunky, bevelled material faces (Create-style): heavy outline, bright top-left bevel, dark bottom-right.
PLANKS = tex("""
ABBBBBBBBBBBBBBA
BEFEEDEEEFEEDEEB
BDDDDDDDDDDDDDCB
BCCCCCCCCCCCCCCB
AAAAAAAAAAAAAAAA
BEEDEEEFEEDEEEEB
B6DDDDDDDDDDD6CB
BCCCCCCCCCCCCCCB
AAAAAAAAAAAAAAAA
BEFEEDEEEEFEDEEB
BDDDDDDDDDDDDDCB
BCCCCCCCCCCCCCCB
AAAAAAAAAAAAAAAA
BEEEDEEFEEEDEEEB
B6DDDDDDDDDDD6CB
ABBBBBBBBBBBBBBA""")
IRON = tex("""
1222222222222221
2665555555555432
2655555555555432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2543333333333332
2433333333333322
1222222222222221""")
IRON_BOLTED = tex("""
1222222222222221
2665555555555432
2615555555555132
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2554444444444432
2513333333333132
2433333333333322
1222222222222221""")
BRASS = tex("""
mnnnnnnnnnnnnnnm
nsrrrrrrrrrrrrqn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nrqqqqqqqqqqqqpn
nqppppppppppppnn
mnnnnnnnnnnnnnnm""")
FIREBRICK = tex("""
uvvvvvvuvvvvvvvu
vyxxxxwvyxxxxxwv
vxwwwwvuxwwwwwvu
uuuuuuuuuuuuuuuu
vvvuvvvvvvvuvvvv
xxwvyxxxxxwvyxxx
wwvuxwwwwwvuxwww
uuuuuuuuuuuuuuuu
uvvvvvvuvvvvvvvu
vyxxxxwvyxxxxxwv
vxwwwwvuxwwwwwvu
uuuuuuuuuuuuuuuu
vvvuvvvvvvvuvvvv
xxwvyxxxxxwvyxxx
wwvuxwwwwwvuxwww
uuuuuuuuuuuuuuuu""")
# The smelter's front: an iron-framed fire door with a brass latch and a glowing grille.
FIRE_DOOR_ON = tex("""
uvvvvvvuvvvvvvvu
vyx1222222221xwv
vxw2555555542wvu
uuu25kkkkkk42uuu
vvv25khihgk42vvv
xxw25kkkkkk42xxx
wwv25kgihgk42www
uuu25kkkkkk42uuu
uvv25kfhgfk42vvu
vyx25kkkkkk42xwv
vxw2544444432wvu
uuu1222rq2221uuu
vvvuvvvqrvvuvvvv
xxwvyxxxxxwvyxxx
wwvuxwwwwwvuxwww
uuuuuuuuuuuuuuuu""")
FIRE_DOOR_OFF = Image.new("RGBA", (16, 16))
FIRE_DOOR_OFF.paste(FIRE_DOOR_ON)
for (x, y) in [(x, y) for x in range(6, 10) for y in (4, 6, 8)]:
    FIRE_DOOR_OFF.putpixel((x, y), PAL["2"] + (255,))
GEAR_FACE = tex("""
................
......nmmn......
...nm.nqqn.mn...
..mqnnqrrqnnqm..
..nqqqqrrqqqqn..
...nqqp22pqqn...
.nnqqp2112pqqnn.
.mqrq2111..2qrm.
.mqrq2111..2qrm.
.nnqqp2112pqqnn.
...nqqp22pqqn...
..nqqqqppqqqqn..
..mqnnqppqnnqm..
...nm.nppn.mn...
......nmmn......
................""".replace("..2", "112").replace("1..", "111"))

# A square iron post: bevelled vertical faces so pillars read as posts, not panels.
POST = tex("""
2465432124654321
2465432124654321
1222222212222222
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
2465432124654321
1222222212222222
2465432124654321""")
