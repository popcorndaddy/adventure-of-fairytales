"""Side-tab icons for the Book of Creatures, drawn by hand as pixel grids at 1 texel per GUI pixel.
Each outline is its material's darkest shade, lit from the top left, like vanilla's item icons and GUI hearts.

Creatures: a gilt paw print, four toes close over one pad (redrawn Dec 12, same grid as tools/book_style). Companions: a heart in the ribbon's reds. Bosses: a horned skull in
vanilla bone colours with dark horn."""
from PIL import Image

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


def draw(spec):
    grid, cols = spec
    rows = grid.strip("\n").split("\n")
    img = Image.new("RGBA", (max(map(len, rows)), len(rows)), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in cols:
                img.putpixel((x, y), cols[ch] + (255,))
    return img


def all_icons():
    return {"creatures": draw(PAW), "companions": draw(HEART), "bosses": draw(SKULL)}
