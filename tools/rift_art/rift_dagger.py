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
    # galaxy version (owner, 26 Dec 20:53: "a mystical magic galaxy rift blade"): the blade's face is cut out of the
    # base and drawn as the End portal's moving starfield through this mask, behind the tear
    base = im.copy(); mask = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(GRID):
        for x, ch in enumerate(row):
            if ch in 'de' and y <= 10:                  # the violet stays as a see-through haze over the stars
                base.putpixel((x, y), PAL[ch] + (120,)); mask.putpixel((x, y), (255, 255, 255, 255))
    base.save(os.path.join(out, 'rift_blade_frame.png')); mask.save(os.path.join(out, 'rift_blade_void.png'))
    # the tear (on the plain icon) / a glint of light that runs down the blade over the stars (galaxy version)
    frames = Image.new('RGBA', (16, 64), (0, 0, 0, 0))
    for f in range(4):
        for i, (x, y, b) in enumerate(TEAR):
            lift = 1 if (i - f) % 4 == 0 else 0
            frames.putpixel((x, y + f * 16), GLOW[min(2, b + lift)] + (255,))
    glint = Image.new('RGBA', (16, 16 * 8), (0, 0, 0, 0))
    for f in range(8):
        k = f - 1                                   # one frame of rest, then the glint runs tip to guard
        for i, (x, y, b) in enumerate(TEAR):
            if i == k: glint.putpixel((x, y + f * 16), GLOW[2] + (255,))
            elif i == k - 1: glint.putpixel((x, y + f * 16), GLOW[1] + (170,))
            elif i == k - 2: glint.putpixel((x, y + f * 16), GLOW[0] + (90,))
    glint.save(os.path.join(out, 'rift_blade_glint.png'))
    with open(os.path.join(out, 'rift_blade_glint.png.mcmeta'), 'w') as fh:
        json.dump({"animation": {"frametime": 3, "frames": [0, {"index": 0, "time": 30}, 1, 2, 3, 4, 5, 6, 7]}}, fh)
    frames.save(os.path.join(out, 'rift_blade_tear.png'))
    with open(os.path.join(out, 'rift_blade_tear.png.mcmeta'), 'w') as fh:
        json.dump({"animation": {"frametime": 4, "interpolate": True}}, fh)

if __name__ == '__main__':
    build(sys.argv[1])
