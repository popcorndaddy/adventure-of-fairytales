"""Chapter 15's Core Key, a hand-placed grid: a brass key whose bow holds a small Resonance crystal, with a Runesteel bit.
Laid on the diagonal like vanilla's tools. Outlines are the brass's own darkest shade (owner's rule), the bit a dark steel.
    python3 core_key.py <assets/aof_industry>      (writes textures/item/core_key.png)"""
import os, sys
from PIL import Image
PAL={'a':'5A3A12','b':'8A5A1E','c':'B8832C','d':'E8B84A','e':'FFE38A','p':'3E2C66','q':'6A4AA8','r':'9A72E0','s':'E2D0FF','t':'2E3836','u':'5E6E6B','v':'9AB0AA'}
KEY=[
"................",
"..........aaaa..",
".........adeeda.",
"........adbaabda",
"........aeaprada",
"........adaqsada",
"........adbaabda",
".......adcdddca.",
"......adcaaaaa..",
".....adca.......",
"....adca........",
"...adcaaa.......",
"..adcavvua......",
".adcaauta.......",
".acaa.ava.......",
"..aa...a........",
]
def img(g):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(g):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), tuple(int(PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im
if __name__ == '__main__':
    out = sys.argv[1] + '/textures/item'; os.makedirs(out, exist_ok=True)
    img(KEY).save(f'{out}/core_key.png')
