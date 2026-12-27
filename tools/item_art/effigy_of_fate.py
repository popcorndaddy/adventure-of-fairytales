"""Effigy of Fate (formerly the Tome of Rebirth): a small carved wooden figure, sized like the Totem of Undying, crowned in gold
with violet eyes, holding a sword up beside its head, in a violet robe on a gold base. Drawn by hand as a pixel grid;
outlines are the darkest shade of each material. Usage: python3 effigy_of_fate.py <out.png>"""
import sys
from PIL import Image

PAL = {
    # pale carved wood
    'o': (0x5E, 0x44, 0x2E), 'd': (0x9A, 0x77, 0x52), 'm': (0xC4, 0xA2, 0x76), 'l': (0xE0, 0xC6, 0x9C), 'h': (0xF4, 0xE4, 0xC2),
    # gold
    'Y': (0x86, 0x55, 0x18), 'G': (0xD6, 0xA0, 0x36), 'W': (0xF6, 0xD8, 0x78),
    # violet eyes and gems
    'V': (0x7B, 0x3F, 0xC4), 'v': (0xC6, 0x9E, 0xF2),
    # steel
    'k': (0x4E, 0x55, 0x62), 's': (0x8E, 0x98, 0xA6), 'T': (0xE4, 0xEA, 0xF0),
    # robe
    'x': (0x33, 0x1B, 0x52), 'p': (0x55, 0x2E, 0x82), 'P': (0x7C, 0x4C, 0xB0), 'q': (0xA4, 0x7C, 0xD8),
}

GRID = """
....W..W..W..T..
....GW.WW.WG.Tk.
....YGVGGVGY.Tk.
....olhhhllo.Tk.
....ohlllmmo.Tk.
....ovVlmvVo.Tk.
....ollddmmo.Tk.
....odlmmddokGGk
.....oddddo..YY.
..oomxqqqPPxolmo
.omlmxqPPPpxomdo
.oddoxPPPPpxooo.
....xpPPPPppx...
....xppPPPppx...
.....YGWWGGY....
.....YYYYYYY....
"""

def draw():
    rows = GRID.strip('\n').split('\n')
    assert all(len(r) == 16 for r in rows), [len(r) for r in rows]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in PAL: im.putpixel((x, y), PAL[c] + (255,))
    return im

if __name__ == '__main__':
    draw().save(sys.argv[1])
