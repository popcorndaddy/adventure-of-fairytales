"""Crate restyle (owner, 13 Dec: full icon redesign; no harsh black outlines). The approved crate layouts stay exactly
(the amber waiting lamp at (10,8), the label slot, the Moonsilver lid's gem sockets): every colour is repainted by
role. Old colour -> new colour per tier; colours not listed (the lamps) are kept.
Usage: python3 crates.py <src textures/block> <outdir>"""
import os, sys
from PIL import Image

# shared by every tier: the wood, the brass label, the dark holes
COMMON = {
    (20, 18, 18): (50, 42, 42),          # the label slot and gauge holes: deep warm grey, not black
    (46, 40, 34): (64, 54, 46),          # the gauge panel
    (96, 62, 34): (112, 74, 42),         # wood, darkest seam
    (140, 98, 56): (154, 106, 60),       # wood
    (172, 124, 74): (186, 138, 84),      # wood, lit
    (200, 156, 98): (216, 174, 112),     # wood, highlight
    (150, 106, 44): (164, 116, 46),      # brass label, shade
    (214, 170, 84): (224, 178, 86),      # brass label
    (246, 214, 128): (252, 226, 150),    # brass label, highlight
}
TIER = {
    '': {(46, 48, 54): (80, 84, 94), (84, 88, 96): (100, 104, 114), (132, 138, 146): (142, 148, 156),
         (184, 190, 198): (196, 202, 208)},
    'iron_': {(34, 36, 42): (76, 80, 90), (66, 70, 78): (92, 96, 106), (78, 82, 92): (104, 108, 118),
              (108, 108, 114): (124, 124, 130), (112, 118, 126): (130, 136, 144), (122, 128, 138): (140, 146, 156),
              (160, 160, 162): (170, 170, 172), (200, 206, 214): (210, 214, 220), (222, 222, 220): (232, 232, 228)},
    'emberbrass_': {(40, 34, 36): (84, 64, 58), (74, 68, 70): (98, 84, 80), (120, 116, 118): (136, 124, 120),
                    (172, 78, 36): (182, 88, 40), (232, 148, 66): (238, 158, 74)},
    'moonsilver_': {(34, 38, 60): (72, 82, 126), (26, 28, 66): (66, 74, 132), (70, 78, 104): (90, 100, 138),
                    (128, 138, 162): (140, 152, 184), (64, 80, 136): (78, 94, 152), (40, 48, 98): (60, 70, 128)},
}

def restyle(im, tier):
    m = dict(COMMON); m.update(TIER[tier])
    out = im.copy(); px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a and (r, g, b) in m: px[x, y] = m[(r, g, b)] + (a,)
    return out

if __name__ == '__main__':
    src, od = sys.argv[1], sys.argv[2]; os.makedirs(od, exist_ok=True)
    for tier in TIER:
        for face in ('front', 'front_waiting', 'side', 'top'):
            n = f'{tier}sorting_crate_{face}.png'
            restyle(Image.open(os.path.join(src, n)).convert('RGBA'), tier).save(os.path.join(od, n))
    print('ok')
