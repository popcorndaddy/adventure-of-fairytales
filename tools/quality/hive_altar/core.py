"""Hive Altar Core icon, hand-placed. A pointy-top honeycomb cell in a gold frame, honey glowing inside, and the
Crown Sigil's crown at its heart (owner, 23 Dec: the Crown Sigil is the Core's middle item)."""
from PIL import Image
PAL = {'o': (92, 44, 8), '1': (142, 80, 14), '2': (184, 116, 24), '3': (222, 164, 44), '4': (246, 206, 96), '5': (255, 240, 182),
       'a': (128, 54, 8), 'b': (176, 82, 12), 'c': (232, 138, 26), 'd': (255, 186, 70), 'e': (255, 222, 140)}
CORE = [
    "................",
    ".......oo.......",
    ".....oo54oo.....",
    "...oo44cc33oo...",
    "..o44cbbbbc33o..",
    "..o4b5b55b5b3o..",
    "..o4b5e55e5b3o..",
    "..o4b555555b3o..",
    "..o4b444444b2o..",
    "..o4cbbbbbbc2o..",
    "..o4cbbbaaaa2o..",
    "..o43cbaaaa11o..",
    "...oo33aa11oo...",
    ".....oo31oo.....",
    ".......oo.......",
    "................",
]
def img(rows):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, len(r))
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), PAL[c] + (255,))
    return im
if __name__ == '__main__':
    import sys
    im = img(CORE)
    big = Image.new('RGBA', (360, 200), (139, 139, 139, 255))
    s = im.resize((160, 160), Image.NEAREST); big.paste(s, (10, 20), s)
    big.paste(im.resize((32, 32), Image.NEAREST), (200, 60), im.resize((32, 32), Image.NEAREST))
    big.paste(im, (260, 70), im)
    big.save(sys.argv[1] if len(sys.argv) > 1 else '/tmp/altar/core.png')
