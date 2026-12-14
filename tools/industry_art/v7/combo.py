"""Owner, 13 Dec: the old machine textures had more texture and depth; keep those, but take the new furnace mouth and
fire. The mouth (rim in neutral iron tones so it suits every tier) is painted into the old smelter front panel.
Usage: python3 combo.py <old front png> <out dir>"""
import json, os, sys
from PIL import Image
from machines import IRON, GLOW, FIRE, paint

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
