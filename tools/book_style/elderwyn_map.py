"""The Map of Elderwyn: a two-page map in the Adventure Book that joins the 17 story bosses along one road.

Every place starts as a faded ink sketch on the map. When the reader beats a place's boss, the place is painted in,
a red flag goes up beside it and the road leading to it turns red.

Everything here is drawn at 1 texel per GUI pixel, the same scale as the tab icons. The land is a hand-typed grid of
4 x 4 cells (one letter per cell, run-length written); the places, flags and scenery marks are hand-drawn pixel grids.
Code only rounds the cell corners, inks the coasts and scatters the scenery marks inside their land.

    python3 tools/book_style/elderwyn_map.py <outdir>       writes map previews (base, a few beaten, all beaten)
    python3 tools/book_style/elderwyn_map.py export <repo>  writes the game texture (fairy_book.py writes the page)
"""
from __future__ import annotations

import random
import sys
from pathlib import Path

from PIL import Image

W, H = 229, 128                 # the map's size; it sits at book x 14, y 10, above the page arrows
GUTTER = (108, 121)             # map columns hidden under the book's fold (book x 122 to 134)
ORIGIN = (14, 10)

# ---------------------------------------------------------------- the land
# Bottom row of the map is where the story starts (green land, left to right), the middle row runs back right to
# left, and the top row (the Nether, the deep places and the End) runs left to right to the dragon.
LAND = """
N18 C9 | A11 C8 E9
N18 C9 | A10 C8 E10
N19 C8 | A11 C8 E9
N18 C9 | A12 C7 E9
N17 C10 | A11 C8 E9
N16 C11 | A11 C8 E9
N17 C10 | A10 C9 E9
N16 C11 | A11 C8 E9
N15 C12 | A12 C8 E8
w2 N12 C4 d9 | d1 A11 C8 t2 E6
w5 N8 d14 | d3 A8 s3 C6 t5 E3
w8 N3 d16 | d6 A4 s6 C3 t9
w16 d11 | d10 s8 t10
w4 W5 w8 d10 | d10 s7 t11
w3 W7 w7 d10 | d11 s7 t10
w3 W8 w6 d10 | d10 s8 t10
w2 W9 w7 d9 | d10 s8 t10
w3 W8 w7 d9 | d11 s7 t10
w4 W6 w8 d9 | d10 s8 t10
w5 W4 w9 d9 | d10 s8 t10
w17 d10 | d11 s7 t10
w14 v4 d9 | d9 f2 s7 t10
w10 s4 v6 d7 | d6 f5 y4 s5 i2 t6
g2 w6 h3 s5 v8 d3 | f9 y6 s3 i4 t6
g4 w3 h5 s6 v9 | f10 y7 i6 s1 t4
g5 h7 s7 v8 | f10 y8 i10
g6 h6 s6 v9 | f9 y8 i11
g6 h7 s5 v9 | f10 y7 i11
g7 h7 s5 v8 | f10 y7 i11
g8 h6 s5 v8 | f9 y8 i11
g8 h7 s4 v8 | f10 y6 i12
g9 h6 s4 v8 | f9 y7 i12
"""

# light washes over the parchment, so the map still reads as ink on paper
TINT = {
    "g": (218, 220, 160), "h": (200, 204, 150), "s": (244, 242, 232), "v": (234, 212, 146),
    "d": (240, 218, 158), "w": (182, 206, 198), "W": (158, 188, 186), "i": (212, 228, 226),
    "f": (176, 184, 128), "y": (204, 204, 166), "t": (176, 196, 176), "N": (220, 160, 128),
    "C": (196, 184, 164), "A": (206, 196, 176), "E": (196, 184, 210),
}
WATER = set("wWi")
OTHER_WORLDS = set("NCAE")      # the Nether, the deep places and the End get an ink line round them like water
INK = (72, 44, 28)
INK_SOFT = (150, 120, 88)
RED = (150, 40, 30)


def land_grid():
    rows = []
    for line in LAND.strip().splitlines():
        left, right = line.split("|")
        row = []
        for part in left.split():
            row += [part[0]] * int(part[1:])
        row += ["|"] * 3
        for part in right.split():
            row += [part[0]] * int(part[1:])
        assert len(row) == 58, (line, len(row))
        rows.append(row)
    assert len(rows) == 32
    return rows


def land_pixels():
    """Each pixel's land letter. Cell corners are rounded by a 5 x 5 majority vote, so coasts don't step in 4s."""
    g = land_grid()
    raw = [[g[min(y // 4, 31)][min(x // 4, 57)] for x in range(W)] for y in range(H)]
    out = [r[:] for r in raw]
    for _ in range(3):
        src = [r[:] for r in out]
        for y in range(H):
            for x in range(W):
                if src[y][x] == "|":
                    continue
                count = {}
                for dy in (-2, -1, 0, 1, 2):
                    for dx in (-2, -1, 0, 1, 2):
                        yy, xx = y + dy, x + dx
                        if 0 <= yy < H and 0 <= xx < W and src[yy][xx] != "|":
                            count[src[yy][xx]] = count.get(src[yy][xx], 0) + 1
                best = max(count.items(), key=lambda kv: kv[1])
                if best[1] >= 13:
                    out[y][x] = best[0]
    return out


# ---------------------------------------------------------------- hand-drawn grids
def sprite(grid, pal):
    rows = [r for r in grid.strip("\n").splitlines()]
    w = max(len(r) for r in rows)
    img = Image.new("RGBA", (w, len(rows)))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch in pal:
                img.putpixel((x, y), pal[ch] + (255,))
    return img


O = (70, 44, 26)                                    # the map's ink, used as the outline of every place

# scenery marks: small and soft, so the places stand out
MARKS = {
    "tree": ("""
.OO.
OFFO
OFSO
.OO.
.T..
""", {"O": (96, 106, 52), "F": (146, 158, 82), "S": (118, 130, 64), "T": (110, 80, 50)}),
    "dark_tree": ("""
.OO.
OFFO
OFFO
.OO.
.T..
""", {"O": (66, 76, 40), "F": (104, 118, 60), "T": (90, 64, 40)}),
    "tuft": ("""
O.O
.O.
""", {"O": (150, 160, 96)}),
    "hill": ("""
..OOO..
.O...O.
O.....O
""", {"O": (140, 140, 100)}),
    "peak": ("""
...O...
..OSO..
.OSSRO.
ORRRRRO
""", {"O": (124, 128, 136), "S": (255, 255, 255), "R": (196, 200, 206)}),
    "acacia": ("""
OOOOO
.OTO.
..T..
""", {"O": (150, 150, 64), "T": (130, 96, 56)}),
    "dune": ("""
.OO..
O..OO
""", {"O": (200, 166, 100)}),
    "cactus": ("""
.O.
OOO
.O.
""", {"O": (120, 150, 70)}),
    "wave": ("""
.O..O
O.OO.
""", {"O": (120, 156, 156)}),
    "floe": ("""
.OO.
OSSO
.OO.
""", {"O": (170, 196, 200), "S": (250, 252, 252)}),
    "pine": ("""
.O.
OSO
OOO
.T.
""", {"O": (80, 110, 96), "S": (236, 240, 240), "T": (100, 80, 60)}),
    "twilight_tree": ("""
.OO.
OPFO
OFPO
.OO.
.T..
""", {"O": (70, 104, 96), "F": (110, 156, 136), "P": (168, 140, 196), "T": (86, 70, 60)}),
    "grave": ("""
.O.
OOO
.O.
.O.
""", {"O": (130, 128, 120)}),
    "crack": ("""
O...
.OO.
...O
""", {"O": (196, 84, 40)}),
    "rock": ("""
.OO
OOO
""", {"O": (150, 136, 120)}),
    "dead_tree": ("""
O.O
.O.
.O.
""", {"O": (120, 104, 90)}),
    "star": ("""
.O.
OOO
.O.
""", {"O": (120, 96, 150)}),
    "dot": ("""
O
""", {"O": (130, 110, 150)}),
}

SCENERY = {   # land letter -> (marks, how many per 100 pixels of that land)
    "g": (["tree", "tuft", "tuft"], 0.55), "h": (["hill", "tree"], 0.45), "s": (["peak", "pine"], 0.45),
    "v": (["acacia", "tuft"], 0.45), "d": (["dune", "dune", "cactus"], 0.45), "w": (["wave"], 0.4),
    "W": (["wave"], 0.3), "i": (["floe", "wave"], 0.45), "f": (["dark_tree"], 0.9), "y": (["grave", "tuft"], 0.45),
    "t": (["twilight_tree"], 0.8), "N": (["crack", "rock"], 0.45), "C": (["rock", "rock", "crack"], 0.3),
    "A": (["dead_tree", "rock"], 0.35), "E": (["star", "dot", "dot"], 0.5),
}

# the places, each one hand-drawn (O is always the map's ink)
PLACES = {
    "start": ("""
....O....
...OHO...
..OHFSO..
.OHFOFSO.
OHFFOFFSO
OOOOOOOOO
""", {"H": (240, 226, 190), "F": (214, 186, 136), "S": (172, 140, 96)}),
    "p01": ("""
....OOOOO....
..OOGGGGGOO..
.OGGHGGGGGGO.
OGGGOOOOOGGGO
OGGOIHIHIOGGO
OGGOIOIOIOGGO
OGGOIHIHIOGGO
OGGOIOIOIOGGO
OOOOOOOOOOOOO
""", {"G": (132, 140, 112), "H": (170, 178, 142), "I": (176, 176, 180)}),
    "p02": ("""
......B......
.....BCB.....
......B......
.....OWO.....
....OWWWO....
...OWWSWWO...
..OWSSOSSWO..
.OSSRRRRRSSO.
ORRRRRRRRRRRO
OOOOOOOOOOOOO
""", {"B": (90, 170, 220), "C": (200, 240, 255), "W": (255, 255, 255), "S": (206, 220, 232), "R": (130, 136, 150)}),
    "p03": ("""
.....Y.....
..Y..Y..Y..
...YOOOY...
YYOOFFFOOYY
..OFOFOFO..
..OFFFFFO..
...OFRFO...
....OOO....
""", {"Y": (236, 176, 40), "F": (206, 120, 50), "R": (160, 40, 30)}),
    "p04": ("""
......G......
.F...GG.....F
.C..OOOOO...C
.C.OPPOPPO..C
OOOPYPPPYPOOO
.C.PPPPPPPO.C
.C.PYPYPYPO.C
...OPPPPPO...
....OOOOO....
""", {"G": (90, 120, 50), "P": (222, 128, 34), "Y": (255, 220, 90), "F": (255, 190, 60), "C": (236, 226, 200)}),
    "p05": ("""
..Y.Y.Y..
..YYYYY..
..YRYBY..
.........
.OOOOOOO.
OGGGGGGGO
OGOOOOOGO
OGODDDOGO
OGODDDOGO
OOOOOOOOO
""", {"Y": (230, 180, 50), "R": (190, 40, 40), "B": (60, 100, 200), "G": (150, 150, 144), "D": (50, 40, 36)}),
    "p06": ("""
.....K.....
.....OS....
....OSSO...
...OSSSO...
..OSSSSO...
.....O.....
OWWWWWWWWWO
.OWHWHWHWO.
CCOOOOOOOCC
.CCCCCCCCC.
""", {"K": (40, 36, 40), "S": (236, 232, 218), "W": (110, 76, 50), "H": (150, 110, 70), "C": (210, 236, 240)}),
    "p07": ("""
.....C.....
....OOO....
...OPPPO...
...OOOOO...
....OGO....
....OHO....
...OGGGO...
...OGHGO...
...OGGGO...
..OGGGGGO..
..OOOOOOO..
""", {"C": (120, 220, 200), "P": (130, 90, 170), "G": (130, 136, 128), "H": (90, 200, 180)}),
    "p08": ("""
.....C.....
....CWC....
.....C.....
.....O.....
....ODO....
....ODO....
...ODDDO...
...ODCDO...
..ODDDDDO..
.ODDDDDDDO.
.OOOOOOOOO.
""", {"C": (110, 200, 230), "W": (230, 250, 255), "D": (70, 68, 88)}),
    "p09": ("""
...OOOOO...
..OTWTWTO..
.OTODDDOTO.
.OTODDDOTO.
..OTTTTTO..
...OTHTO...
...OTHTO...
.SSOTHTOSS.
SSSSOTOSSSS
SSSSSSSSSSS
""", {"T": (176, 124, 80), "H": (214, 168, 110), "W": (250, 246, 230), "D": (60, 34, 30), "S": (214, 180, 112)}),
    "p10": ("""
......O......
.....OHO.....
....OHHSO....
...OHHHSSO...
..OHHHHSSSO..
.OHHHHODSSSO.
OHHHHHODSSSSO
OOOOOOOOOOOOO
""", {"H": (232, 198, 126), "S": (178, 136, 78), "D": (60, 40, 32)}),
    "p11": ("""
...OOO......
..OLLLO.....
.OLEOLLO....
.OLO.OLLO...
.OO...OLO...
BBBBB.OLOBBB
.BBBBBOLOBB.
""", {"L": (60, 110, 120), "E": (230, 220, 90), "B": (90, 140, 160)}),
    "p12": ("""
..L...L....
OOOOOOOOOOO
ONNNHNNNNNO
.OONNNNNOO.
...ONLNO...
...ONNNO...
..ONNNNNO..
.ONNNNNNNO.
.OOOOOOOOO.
""", {"N": (64, 56, 60), "H": (110, 100, 104), "L": (240, 120, 30)}),
    "p13": ("""
H.........H
.S.......S.
..S.....S..
...S...S...
....S.S....
.....S.....
....S.S....
..GO...OG..
.G.......G.
""", {"S": (196, 200, 210), "H": (240, 244, 250), "G": (150, 40, 30), "O": (70, 44, 26)}),
    "p14": ("""
....P.P....
...PPPPP...
..PPPYPPP..
...PPPPP...
....P.P....
.....G.....
...OGGGO...
.ODDDDDDDO.
ODDDDDDDDDO
.ODDDDDDDO.
""", {"P": (170, 90, 200), "Y": (240, 220, 120), "G": (80, 120, 70), "D": (36, 30, 40)}),
    "p15": ("""
.OOOOOOO.
OKKKKKKKO
OKOOKOOKO
OKOOKOOKO
OKKKKKKKO
.OKOKOKO.
..OKKKO..
SSSSSSSSS
.SSSSSSS.
""", {"K": (60, 60, 64), "S": (110, 90, 70)}),
    "p16": ("""
....OO....
.OO.OO.OO.
.OMMMMMMO.
..OMOOMO..
OOMO..OMOO
OOMO..OMOO
..OMOOMO..
.OMMMMMMO.
.OO.OO.OO.
....OO....
""", {"M": (200, 150, 60)}),
    "p17": ("""
.OO.......OO.
OKKO.....OKKO
.OKKO...OKKO.
..OKKOOOKKO..
...OKKKKKO...
....OKPKO....
.....OKO.....
......O......
""", {"K": (36, 30, 44), "P": (210, 120, 230)}),
}

# where each place sits on the map (its centre), in story order
SPOTS = {
    "start": (9, 112), "p01": (34, 104), "p02": (62, 98), "p03": (92, 109),
    "p04": (141, 108), "p05": (172, 103), "p06": (210, 111),
    "p07": (208, 64), "p08": (177, 60), "p09": (145, 72), "p10": (88, 66), "p11": (50, 68),
    "p12": (16, 26), "p13": (46, 18), "p14": (84, 28), "p15": (144, 22), "p16": (177, 28), "p17": (212, 16),
}
ORDER = ["start"] + [f"p{n:02d}" for n in range(1, 18)]
# a bend for each stretch of road (added to the straight line's middle), so the road wanders like a real one
BEND = {
    "p01": (0, 4), "p02": (2, 6), "p03": (-2, -6), "p04": (0, 10), "p05": (-2, 6), "p06": (0, -8),
    "p07": (10, 0), "p08": (0, -6), "p09": (2, 8), "p10": (0, -8), "p11": (0, 6),
    "p12": (-6, 10), "p13": (0, -6), "p14": (0, 8), "p15": (0, -6), "p16": (0, 8), "p17": (-4, -4),
}

COMPASS = sprite("""
.....O.....
.....R.....
....ORO....
....ORO....
.O..ORO..O.
OIIIIOIIIIO
.O..OIO..O.
....OIO....
....OIO....
.....I.....
.....O.....
""", {"O": (70, 44, 26), "R": (186, 44, 36), "I": (120, 92, 64)})
COMPASS_AT = (6, 76)

FLAG = sprite("""
OR..
ORRR
ORR.
O...
O...
""", {"O": (70, 44, 26), "R": (186, 44, 36)})


def ghost(img):
    """An unbeaten place: the same drawing in faded brown ink, as if sketched in before the journey."""
    out = Image.new("RGBA", img.size)
    for y in range(img.height):
        for x in range(img.width):
            p = img.getpixel((x, y))
            if p[3] == 0:
                continue
            v = (p[0] * 30 + p[1] * 59 + p[2] * 11) / 25500          # 0 dark to 1 light
            # dark ink to pale paper, in the map's brown
            dark, light = (128, 98, 70), (226, 206, 168)
            out.putpixel((x, y), tuple(round(d + (l - d) * v) for d, l in zip(dark, light)) + (255,))
    return out


def road_points():
    """Every pixel of the road, per stretch: a gentle curve through a bent midpoint."""
    stretches = {}
    for a, b in zip(ORDER, ORDER[1:]):
        (x0, y0), (x1, y1) = SPOTS[a], SPOTS[b]
        bx, by = BEND[b]
        cx, cy = (x0 + x1) / 2 + bx, (y0 + y1) / 2 + by
        n = int(abs(x1 - x0) + abs(y1 - y0)) * 2 + 8
        pts = []
        for i in range(n + 1):
            t = i / n
            x = (1 - t) ** 2 * x0 + 2 * (1 - t) * t * cx + t * t * x1
            y = (1 - t) ** 2 * y0 + 2 * (1 - t) * t * cy + t * t * y1
            p = (round(x), round(y))
            if not pts or pts[-1] != p:
                pts.append(p)
        stretches[b] = pts
    return stretches


def place_box(key):
    img = sprite(*PLACES[key])
    x, y = SPOTS[key]
    return x - img.width // 2, y - img.height // 2, img


def build(beaten=()):
    land = land_pixels()
    img = Image.new("RGBA", (W, H))
    # washes
    for y in range(H):
        for x in range(W):
            c = land[y][x]
            if c == "|":
                continue
            img.putpixel((x, y), TINT[c] + (255,))
    # an ink line where water meets land, and round the other worlds; kinds of land just change colour
    for y in range(H):
        for x in range(W):
            c = land[y][x]
            if c == "|":
                continue
            for dx, dy in ((1, 0), (0, 1)):
                xx, yy = x + dx, y + dy
                if xx >= W or yy >= H or land[yy][xx] in ("|", c):
                    continue
                o = land[yy][xx]
                hard = (c in WATER) != (o in WATER) or (c in OTHER_WORLDS) != (o in OTHER_WORLDS)
                if hard:
                    # ink the land side of a coast, the outside of another world
                    tx, ty = (xx, yy) if (o not in WATER and c in WATER) or (c in OTHER_WORLDS and o not in OTHER_WORLDS) else (x, y)
                    img.putpixel((tx, ty), INK_SOFT + (255,))

    # keep scenery off the road and away from the places
    road = road_points()
    busy = set()
    for pts in road.values():
        for x, y in pts:
            for dx in range(-2, 3):
                for dy in range(-2, 3):
                    busy.add((x + dx, y + dy))
    for key in ORDER:
        x0, y0, s = place_box(key)
        for x in range(x0 - 3, x0 + s.width + 3):
            for y in range(y0 - 3, y0 + s.height + 3):
                busy.add((x, y))

    cx, cy = COMPASS_AT
    for x in range(cx - 2, cx + COMPASS.width + 2):
        for y in range(cy - 2, cy + COMPASS.height + 2):
            busy.add((x, y))

    rnd = random.Random(7)
    counts = {}
    for row in land:
        for c in row:
            counts[c] = counts.get(c, 0) + 1
    for c, (marks, per100) in SCENERY.items():
        want = int(counts.get(c, 0) / 100 * per100 * 1.8)
        tries = 0
        placed = 0
        while placed < want and tries < want * 40:
            tries += 1
            name = rnd.choice(marks)
            m = sprite(*MARKS[name])
            x, y = rnd.randrange(1, W - m.width - 1), rnd.randrange(1, H - m.height - 1)
            cells = [(x + i, y + j) for i in range(-1, m.width + 1) for j in range(-1, m.height + 1)]
            if any(p in busy for p in cells) or any(land[j][i] != c for i, j in cells if 0 <= i < W and 0 <= j < H):
                continue
            img.alpha_composite(m, (x, y))
            busy.update(cells)
            placed += 1

    # the road: faded ink dashes, red ink once its boss is beaten
    for key, pts in road.items():
        done = key in beaten
        for i, (x, y) in enumerate(pts):
            if not (0 <= x < W and 0 <= y < H) or land[y][x] == "|":
                continue
            if done or (i // 2) % 2 == 0:
                img.putpixel((x, y), (RED if done else INK_SOFT) + (255,))

    img.alpha_composite(COMPASS, COMPASS_AT)

    # the places, with a ring of paper so they lift off the land
    for key in ORDER:
        x0, y0, s = place_box(key)
        shown = s if (key == "start" or key in beaten) else ghost(s)
        halo = Image.new("RGBA", (s.width + 2, s.height + 2))
        for y in range(s.height):
            for x in range(s.width):
                if s.getpixel((x, y))[3]:
                    for dx in range(3):
                        for dy in range(3):
                            halo.putpixel((x + dx, y + dy), (246, 228, 192, 200 if key in beaten or key == "start" else 140))
        img.alpha_composite(halo, (x0 - 1, y0 - 1))
        img.alpha_composite(shown, (x0, y0))
        if key in beaten:
            img.alpha_composite(FLAG, (x0 + s.width - 1, y0 - 4))

    # a printed map's frame on each page
    for x0, x1 in ((0, GUTTER[0] - 1), (GUTTER[1], W - 1)):
        for x in range(x0, x1 + 1):
            img.putpixel((x, 0), INK + (255,)); img.putpixel((x, H - 1), INK + (255,))
        for y in range(H):
            img.putpixel((x0, y), INK + (255,)); img.putpixel((x1, y), INK + (255,))
    for y in range(H):
        for x in range(GUTTER[0], GUTTER[1]):
            img.putpixel((x, y), (0, 0, 0, 0))
    return img


# ---------------------------------------------------------------- the game's copy
TEXTURE = "aof_buddies:textures/gui/books/elderwyn_map.png"
NAMES = {
    "p01": "The Ferrous Wroughtnaut", "p02": "The Frostmaw", "p03": "Umvuthi", "p04": "Sir Pumpkinhead",
    "p05": "The Dead King", "p06": "Captain Cornelia", "p07": "The Twilight Lich", "p08": "The Night Lich",
    "p09": "The Sandworm", "p10": "The Ancient Remnant", "p11": "The Leviathan", "p12": "The Netherite Monstrosity",
    "p13": "The Underworld Knight", "p14": "The Void Blossom", "p15": "The Wither", "p16": "The Harbinger",
    "p17": "The Ender Dragon",
}


def _halo(s, alpha):
    halo = Image.new("RGBA", (s.width + 2, s.height + 2))
    for y in range(s.height):
        for x in range(s.width):
            if s.getpixel((x, y))[3]:
                for dx in range(3):
                    for dy in range(3):
                        halo.putpixel((x + dx, y + dy), (246, 228, 192, alpha))
    return halo


def atlas():
    """The texture the game draws (the unbeaten map, then each place painted in and each red stretch of road,
    cut to their own boxes) and the page that tells the book where each piece goes."""
    base = build(())
    land = land_pixels()
    covered = set()                                     # what's drawn over the road: every place and its paper ring
    for key in ORDER:
        x0, y0, s = place_box(key)
        for y in range(s.height):
            for x in range(s.width):
                if s.getpixel((x, y))[3]:
                    for dx in (-1, 0, 1):
                        for dy in (-1, 0, 1):
                            covered.add((x0 + x + dx, y0 + y + dy))
    cx, cy = COMPASS_AT
    covered.update((cx + x, cy + y) for x in range(COMPASS.width) for y in range(COMPASS.height))

    pieces = []                                         # (kind, key, image, map x, map y)
    for key in ORDER[1:]:
        x0, y0, s = place_box(key)
        layer = Image.new("RGBA", (W, H))
        layer.alpha_composite(_halo(s, 133), (x0 - 1, y0 - 1))   # over the sketch's own ring, it adds up to the same paper
        layer.alpha_composite(s, (x0, y0))
        layer.alpha_composite(FLAG, (x0 + s.width - 1, y0 - 4))
        pieces.append(("place", key, layer))
    for key, pts in road_points().items():
        layer = Image.new("RGBA", (W, H))
        for x, y in pts:
            if 0 <= x < W and 0 <= y < H and land[y][x] != "|" and (x, y) not in covered:
                layer.putpixel((x, y), RED + (255,))
        pieces.append(("road", key, layer))

    # shelf-pack the pieces under the map
    sheet_w, x, y, shelf = 256, 0, H + 1, 0
    placed = []
    for kind, key, layer in pieces:
        box = layer.getbbox()
        if box is None:
            continue
        crop = layer.crop(box)
        if x + crop.width > sheet_w:
            x, y, shelf = 0, y + shelf + 1, 0
        placed.append((kind, key, crop, box[0], box[1], x, y))
        x += crop.width + 1
        shelf = max(shelf, crop.height)
    sheet_h = 1
    while sheet_h < y + shelf:
        sheet_h *= 2
    sheet = Image.new("RGBA", (sheet_w, sheet_h))
    sheet.alpha_composite(base, (0, 0))
    page = {"type": "aof_books:map", "texture": TEXTURE, "texture_size": [sheet_w, sheet_h],
            "at": list(ORIGIN), "size": [W, H], "roads": [], "places": []}
    for kind, key, crop, mx, my, u, v in placed:
        sheet.alpha_composite(crop, (u, v))
        piece = {"x": mx, "y": my, "u": u, "v": v, "w": crop.width, "h": crop.height,
                 "advancement": f"kubejs:fairytale/{key}"}
        if kind == "road":
            page["roads"].append(piece)
        else:
            x0, y0, s = place_box(key)
            n = int(key[1:])
            piece.update({"hit": [x0, y0, s.width, s.height], "name": NAMES[key], "number": n,
                          "entry": f"bosses/story_{key}"})
            page["places"].append(piece)
    return sheet, page


if __name__ == "__main__" and len(sys.argv) > 2 and sys.argv[1] == "export":
    # python3 tools/book_style/elderwyn_map.py export <repo>: writes the texture into the Buddies mod's resources
    sheet, _ = atlas()
    dest = Path(sys.argv[2]) / "buddies-mod/res/assets/aof_buddies/textures/gui/books/elderwyn_map.png"
    sheet.save(dest)
    print(dest, sheet.size)
elif __name__ == "__main__":
    out = Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    for name, beaten in (("none", ()), ("six", ORDER[1:7]), ("all", ORDER[1:])):
        im = build(beaten)
        im.save(out / f"map_{name}.png")
        im.resize((W * 5, H * 5), Image.NEAREST).save(out / f"map_{name}_x5.png")
    print(out)
