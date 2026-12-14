"""Owner, 13 Dec: the old machine textures had more texture and depth; keep those, but take the new furnace mouth and
fire. The mouth (rim in neutral iron tones so it suits every tier) is painted into the old smelter front panel.
Usage: python3 combo.py <old front png> <out dir>; the old front is hearth_smelter_front.png as of commit 3f560f8."""
import json, os, sys
from PIL import Image

IRON = {'1': (44, 38, 44), '2': (60, 54, 58), '3': (78, 72, 74), '4': (98, 92, 92), '5': (124, 118, 112), '6': (156, 150, 138)}
GLOW = {'a': (118, 38, 22), 'b': (196, 78, 30), 'c': (246, 146, 52), 'e': (255, 218, 120), 'k': (30, 25, 26)}
TIERS = {  # o outline-dark, d dark, m mid, l light, h highlight
    'brass':      dict(o=(104, 62, 30), d=(150, 96, 40), m=(194, 136, 58), l=(226, 178, 92), h=(248, 220, 150)),
    'iron':       dict(o=(68, 72, 82), d=(102, 106, 116), m=(138, 142, 150), l=(178, 182, 188), h=(218, 220, 224)),
    'emberbrass': dict(o=(110, 48, 26), d=(160, 74, 34), m=(204, 110, 52), l=(238, 156, 86), h=(255, 204, 140)),
    'moonsilver': dict(o=(60, 68, 116), d=(96, 108, 158), m=(138, 150, 194), l=(188, 198, 230), h=(230, 236, 252)),
}
PREFIX = {'brass': '', 'iron': 'iron_', 'emberbrass': 'emberbrass_', 'moonsilver': 'moonsilver_'}
GLOW = {'a': (118, 38, 22), 'b': (196, 78, 30), 'c': (246, 146, 52), 'e': (255, 218, 120), 'k': (30, 25, 26)}
TIERS = {  # o outline-dark, d dark, m mid, l light, h highlight
    'brass':      dict(o=(104, 62, 30), d=(150, 96, 40), m=(194, 136, 58), l=(226, 178, 92), h=(248, 220, 150)),
    'iron':       dict(o=(68, 72, 82), d=(102, 106, 116), m=(138, 142, 150), l=(178, 182, 188), h=(218, 220, 224)),
    'emberbrass': dict(o=(110, 48, 26), d=(160, 74, 34), m=(204, 110, 52), l=(238, 156, 86), h=(255, 204, 140)),
    'moonsilver': dict(o=(60, 68, 116), d=(96, 108, 158), m=(138, 150, 194), l=(188, 198, 230), h=(230, 236, 252)),
}
PREFIX = {'brass': '', 'iron': 'iron_', 'emberbrass': 'emberbrass_', 'moonsilver': 'moonsilver_'}
FIRE = [  # the mouth's 8x5 interior when lit, four frames (rows 3-7, cols 3-10)
    ["abbaabba", "bccbbcab", "c2e2c2e2", "e2c2e2c2", "cecceecc"],
    ["babbaabb", "bcabbccb", "e2c2e2c2", "c2e2c2e2", "ecceccee"],
    ["abbaabba", "bacbbcab", "c2c2e2e2", "e2e2c2c2", "ceeccece"],
    ["bbaabbab", "cbbccbab", "e2e2c2c2", "c2c2e2e2", "eccecbec"],
]
SMELTER_SIDE = [  # 14x10: vent slats
    "44444444444444",
    "35333333333353",
    "33311111111333",
    "33344444444333",
    "33311111111333",
    "33344444444333",
    "33311111111333",
    "33344444444333",
    "35333333333353",
    "22222222222222",
]
SMELTER_TOP = {  # 14x14; the chimney stands on cols 8-12, rows 9-13
    'plain': ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53m2222m333332",
              "53m2442m333332",
              "53m2442m333332",
              "53m2222m333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
    'ember': ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53mabbam333332",
              "53mbcebm333332",
              "53mbecbm333332",
              "53mabbam333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
    'moon':  ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53m2hl2m333332",
              "53mhl22m333332",
              "53mhl22m333332",
              "53m2hl2m333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
}

def paint(grid, pal, size=16, ox=0, oy=0, im=None):
    im = im or Image.new('RGBA', (size, size), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im

RIM = {'l': (150, 144, 134), 'm': (124, 118, 112), 'd': (74, 68, 70), 'o': (52, 46, 50)}
MOUTH = [  # 10x7, painted at (3, 5): sits inside the old frame, centred on the face's visible part
    "llllllllll",
    "lkkkkkkkkd",
    "lkkkkkkkkd",
    "lk2k2k2k2d",
    "lk2k2k2k2d",
    "lkkkkkkkkd",
    "mddddddddo",
]
OX, OY = 3, 5
if __name__ == '__main__':
    old = Image.open(sys.argv[1]).convert('RGBA'); out = sys.argv[2]
    old = old.crop((0, 0, 16, 16))
    pal = {**IRON, **GLOW, **RIM}
    front = old.copy(); paint(MOUTH, pal, im=front, ox=OX, oy=OY)
    front.save(os.path.join(out, 'hearth_smelter_front.png'))
    sheet = Image.new('RGBA', (16, 16 * len(FIRE)))
    for i, f in enumerate(FIRE):
        fr = front.copy(); paint(f, pal, im=fr, ox=OX + 1, oy=OY + 1); sheet.alpha_composite(fr, (0, 16 * i))
    sheet.save(os.path.join(out, 'hearth_smelter_front_on.png'))
    json.dump({'animation': {'frametime': 3, 'interpolate': True}}, open(os.path.join(out, 'hearth_smelter_front_on.png.mcmeta'), 'w'), indent=2)
    print('ok')
