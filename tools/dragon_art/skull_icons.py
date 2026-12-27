"""Skull icons for the new types: Ice and Fire's own skull icon for the body, with the type's head extras added by
hand in that icon's own bone palette (owner, 26 Dec 23:10). Pixel edits are written out below as (x, y, palette
index), index 0 darkest. python3 skull_icons.py <iceandfire item textures dir> <out dir>"""
import os, sys
from PIL import Image

EDITS = {
    'dune':   ('fire', [(14, 8, 11), (14, 7, 12), (13, 6, 11), (15, 8, 4), (15, 7, 4), (14, 6, 4), (13, 5, 4), (12, 6, 4), (13, 7, 4)]),   # a small horn at the end of the face, above the mouth, curling back
    'astral': ('lightning', [(1, 0, 12), (2, 0, 11), (6, 0, 12), (7, 0, 11), (0, 5, 11), (0, 7, 11), (0, 9, 11)]),          # pale crystal caps on the horn tips
    'thorn':  ('ice', [(1, 9, 5), (0, 10, 5), (2, 10, 5), (1, 10, 9), (3, 4, 5), (2, 4, 9)]),                              # bony frill ridges at the back of the head
    'umbral': ('ice', [(0, 0, 6), (0, 1, 10), (4, 0, 6), (5, 0, 10), (3, 1, 6), (0, 2, 6)]),                                # horns running further back, with a barb
}

def make(src, base, edits):
    im = Image.open(os.path.join(src, f'dragon_skull_{base}.png')).convert('RGBA'); px = im.load()
    pal = sorted({px[x, y] for x in range(im.width) for y in range(im.height) if px[x, y][3] > 0}, key=lambda c: sum(c[:3]))
    for x, y, i in edits: px[x, y] = pal[min(i, len(pal) - 1)]
    return im

if __name__ == '__main__':
    src, out = sys.argv[1], sys.argv[2]; os.makedirs(out, exist_ok=True)
    for t, (base, e) in EDITS.items(): make(src, base, e).save(os.path.join(out, f'{t}_skull_icon.png'))
