"""Ice crystal texture for the ice dragon's spine (owner, 26 Dec). Hand-drawn box layouts on a 16x16 sheet:
a tall crystal (box 2x4x2 at uv 0,0) and a short one (2x3x2 at uv 0,8). Pale ice, brighter edges, a little see-through.
python3 crystal.py <out.png>"""
import sys
from PIL import Image

C = {'w': (236, 252, 255, 240), 'l': (160, 228, 250, 215), 'm': (100, 190, 236, 205), 'd': (56, 136, 214, 215), 'e': (34, 92, 176, 230)}
TALL = [  # box 2x4x2 layout: row 0-1 top|bottom (cols 2-3 | 4-5); rows 2-5 sides: -x(0-1) front(2-3) +x(4-5) back(6-7)
    "..wwll..",
    "..wlmm..",
    "elwlmdel",
    "elwlmdel",
    "dmlmmddm",
    "edmdddee",
]
SHORT = [
    "..wwll..",
    "..wlmm..",
    "elwlmdel",
    "dmlmmddm",
    "edmdddee",
]
def build(out):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for oy, grid in ((0, TALL), (8, SHORT)):
        for y, row in enumerate(grid):
            for x, ch in enumerate(row):
                if ch in C: im.putpixel((x, oy + y), C[ch])
    im.save(out)
if __name__ == '__main__':
    build(sys.argv[1])
