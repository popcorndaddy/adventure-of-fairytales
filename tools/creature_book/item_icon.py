"""Book of Creatures item icon, 16x16, drawn by hand on the vanilla book's own silhouette and lighting
(the flat book seen from its front corner, pages showing on the lower edges) so it sits in a slot and in the hand
like any vanilla book, in the Book of Creatures' green leather with a gilt paw and a red ribbon tail."""
from PIL import Image

# Letters: O outline (darkest green), K underside outline, S cover shadow, C cover, M cover mid, L cover light,
# E cover edge crease, 0/1/2 brass, P/Q/R/T pages (light to dark), X/Y ribbon.
GRID = """
................
........OOO.....
......OOSLMO....
....OOSCCLLCO...
..OOSCC2C2CLCO..
OOSMCC2C1C2CCMO.
O1MCCCC111CCCC1O
OOSCCCCCCCCCEER.
OOQSCCCCCCEETQT.
KSPQSMCCEETQQTOE
.KSPQSEETQQTOEKK
..KSPQTQQTOEKK..
...KSPQTEEKK....
....KSEYKK......
.....KKY........
.......X........
"""

COLOURS = {
    "O": (20, 32, 24), "K": (12, 20, 14), "S": (36, 56, 38), "C": (56, 82, 50), "M": (46, 70, 44),
    "L": (70, 98, 58), "E": (30, 46, 32),
    "0": (78, 50, 20), "1": (164, 118, 50), "2": (226, 184, 96),
    "P": (246, 228, 192), "Q": (214, 184, 136), "R": (150, 122, 88), "T": (176, 136, 90),
    "X": (70, 18, 22), "Y": (120, 30, 34),
}


def icon(grid=GRID):
    rows = [r for r in grid.strip("\n").split("\n")]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in COLOURS:
                img.putpixel((x, y), COLOURS[ch] + (255,))
    return img


if __name__ == "__main__":
    import sys
    icon().save(sys.argv[1] if len(sys.argv) > 1 else "book_of_creatures.png")
