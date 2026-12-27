"""Tumbleweed texture (16x16, hand-drawn grid), coloured like vanilla's dead bush shifted paler and drier.
The entity draws it on eight crossed planes, so it reads as a ball of tangled twigs from every side."""
import sys
from PIL import Image

PAL = {'1': (92, 68, 40), '2': (138, 104, 62), '3': (176, 140, 88), '4': (206, 174, 118)}
GRID = [
    ".....112211.....",
    "...12.....321...",
    "..2..1223...12..",
    ".2..2....32...2.",
    ".1.2..112..3..1.",
    "2..1.2...2..3..2",
    "1.2..1.43.2..2.1",
    "2.1.2..3..1..1.2",
    "1.2..32..2..2..1",
    "2..2...21..2...2",
    ".1..32....2..21.",
    ".2...2234221..2.",
    "..21..........1.",
    "...122.....112..",
    ".....112211.....",
    "................",
]
def build(out):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(GRID):
        assert len(row) == 16, (y, len(row))
        for x, ch in enumerate(row):
            if ch in PAL: im.putpixel((x, y), PAL[ch] + (255,))
    im.save(out)
if __name__ == '__main__':
    build(sys.argv[1])
