"""Rift Blade as a dagger (owner, 26 Dec 20:47: "a small dagger style blade"). Hand-drawn 16x16 grid in vanilla's sword
language (outline in the material's darkest shade, a lit upper edge, a darker lower edge), in the approved
crying-obsidian colours, with the glowing tear on its own shimmering full-bright layer.
python3 rift_dagger.py <out dir>"""
import sys, os, json
from PIL import Image

PAL = {
    'a': (34, 16, 52),   # outline
    'b': (122, 96, 160), # lit edge
    'd': (84, 58, 120),  # blade face
    'e': (54, 32, 84),   # blade core (the tear sits here)
    'c': (18, 8, 30),    # shadow outline
    'g': (36, 20, 58),   # guard dark
    'h': (92, 62, 134),  # guard light
    'i': (47, 33, 34), 'j': (96, 52, 50), 'k': (115, 69, 67), 'm': (22, 8, 20),   # grip (vanilla netherite sword's)
    'p': (150, 90, 210), 'q': (214, 160, 250),                                      # pommel gem
}
GRID = [
    "................",
    "................",
    "................",
    "............ac..",
    "...........abc..",
    "..........abec..",
    ".........abedc..",
    "........abedc...",
    "....a..abedc....",
    "....haabedc.....",
    ".....hgedc......",
    ".....jgcha......",
    "....jkc..hc.....",
    "...jkc....c.....",
    "..qjc...........",
    ".qpc............",
]
TEAR = [(12, 5, 0), (11, 6, 1), (10, 7, 2), (9, 8, 1), (8, 9, 1)]
GLOW = [(214, 92, 255), (240, 140, 255), (255, 226, 255)]

def build(out):
    os.makedirs(out, exist_ok=True)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(GRID):
        assert len(row) == 16, (y, len(row))
        for x, ch in enumerate(row):
            if ch in PAL: im.putpixel((x, y), PAL[ch] + (255,))
    im.save(os.path.join(out, 'rift_blade.png'))
    frames = Image.new('RGBA', (16, 64), (0, 0, 0, 0))
    for f in range(4):
        for i, (x, y, b) in enumerate(TEAR):
            lift = 1 if (i - f) % 4 == 0 else 0
            frames.putpixel((x, y + f * 16), GLOW[min(2, b + lift)] + (255,))
    frames.save(os.path.join(out, 'rift_blade_tear.png'))
    with open(os.path.join(out, 'rift_blade_tear.png.mcmeta'), 'w') as fh:
        json.dump({"animation": {"frametime": 4, "interpolate": True}}, fh)

if __name__ == '__main__':
    build(sys.argv[1])
