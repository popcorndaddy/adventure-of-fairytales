"""Book item icons, 16x16, drawn on the vanilla book's own silhouette and lighting (the flat book seen from its
front corner, pages showing on the lower edges), so each of our books sits in a slot and in the hand like a
vanilla book. The shape is shared; each book brings its own leather, gilt mark and ribbon.

The Book of Creatures' approved icon (tools/creature_book/item_icon.py) is this grid with the green theme and the
paw mark: render('book_of_creatures') must stay pixel-identical to it.
"""
from __future__ import annotations

from PIL import Image

# Letters: O outline (darkest leather), K underside outline, S cover shadow, C cover, M cover mid, L cover light,
# E cover edge crease, 0/1/2 gilt, P/Q/R/T pages (light to dark), X/Y ribbon, 3/4 the mark's own colours.
# The six cells the mark may use are left as cover ('c'); each book paints its mark over them.
GRID = """
................
........OOO.....
......OOSLMO....
....OOSCCLLCO...
..OOSCCcCcCLCO..
OOSMCCcCcCcCCMO.
O1MCCCCcccCCCC1O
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

PAGES = {"P": (246, 228, 192), "Q": (214, 184, 136), "R": (150, 122, 88), "T": (176, 136, 90)}

THEMES = {
    "book_of_creatures": {
        "leather": {"O": (20, 32, 24), "K": (12, 20, 14), "S": (36, 56, 38), "C": (56, 82, 50), "M": (46, 70, 44),
                    "L": (70, 98, 58), "E": (30, 46, 32)},
        "gilt": {"0": (78, 50, 20), "1": (164, 118, 50), "2": (226, 184, 96)},
        "ribbon": {"X": (70, 18, 22), "Y": (120, 30, 34)},
        "R": (150, 122, 88),
        # the gilt paw: three toes over a pad
        "mark": {(7, 4): "2", (9, 4): "2", (6, 5): "2", (8, 5): "1", (10, 5): "2", (7, 6): "1", (8, 6): "1",
                 (9, 6): "1"},
    },
    "adventure_book": {
        # the Adventure Book's oxblood leather, the same ramp as the open book's cover
        "leather": {"O": (34, 15, 14), "K": (22, 9, 8), "S": (66, 26, 22), "C": (98, 38, 30), "M": (82, 32, 26),
                    "L": (128, 56, 40), "E": (50, 20, 18)},
        "gilt": {"0": (78, 50, 20), "1": (164, 118, 50), "2": (226, 184, 96)},
        "ribbon": {"X": (70, 18, 22), "Y": (160, 52, 50)},
        "R": (150, 122, 88),
        # a gilt five-pointed star (owner, 27 Dec: an open book with a star, in place of the old story's crown)
        "mark": {(8, 3): "2", (7, 4): "2", (8, 4): "3", (9, 4): "2", (6, 5): "1", (7, 5): "2", (8, 5): "3", (9, 5): "2",
                 (10, 5): "1", (7, 6): "2", (9, 6): "2", (6, 7): "1", (10, 7): "1"},
        "extra": {"3": (255, 240, 190)},
    },
    "field_guide": {
        # Mystical Bees: the slate leather and honey gilt of its first guide, a gilt honeycomb cell holding a storm-blue spark
        "leather": {"O": (18, 19, 24), "K": (12, 13, 17), "S": (34, 37, 47), "C": (49, 52, 66), "M": (42, 46, 58),
                    "L": (72, 78, 98), "E": (26, 28, 36)},
        "gilt": {"0": (108, 69, 11), "1": (183, 131, 29), "2": (255, 215, 106)},
        "ribbon": {"X": (108, 69, 11), "Y": (183, 131, 29)},
        "R": (143, 95, 16),
        "mark": {(8, 4): "2", (9, 4): "2", (7, 5): "2", (8, 5): "4", (9, 5): "3", (10, 5): "1", (8, 6): "1",
                 (9, 6): "1"},
        "extra": {"3": (95, 227, 245), "4": (214, 250, 255)},
    },
}


def render(book: str) -> Image.Image:
    th = THEMES[book]
    cols = {**PAGES, **th["leather"], **th["gilt"], **th["ribbon"], "R": th["R"], **th.get("extra", {})}
    cols["c"] = th["leather"]["C"]
    rows = GRID.strip("\n").split("\n")
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            ch = th["mark"].get((x, y), ch)
            if ch in cols:
                img.putpixel((x, y), cols[ch] + (255,))
    return img


if __name__ == "__main__":
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else "."
    for b in THEMES:
        render(b).save(f"{out}/{b}.png")
        print(f"{out}/{b}.png")
