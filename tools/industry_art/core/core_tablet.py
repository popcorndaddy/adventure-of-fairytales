"""Chapter 15's Core Tablet and Dimensional Upgrade, hand-placed grids (owner, 23 Dec: "it doesnt need to be actual key... it can be a
tablet or a wireless transmitter of sorts"). The tablet: a slate in a brass frame, its screen showing the Core's items in violet, a green
lamp and a Resonance crystal for an antenna. The upgrade: our upgrade frame with a violet portal in it.
    python3 core_tablet.py <assets/aof_industry>      (writes textures/item/core_tablet.png and dimensional_upgrade.png)"""
import os, sys
from PIL import Image
PAL={'a':'5A3A12','b':'8A5A1E','c':'B8832C','d':'E8B84A','e':'FFE38A','p':'2A1E4A','q':'6A4AA8','r':'9A72E0','s':'E2D0FF',
     '1':'141A19','2':'3D4C47','3':'25302D','4':'2F3C38','g':'4EE07A','G':'1E6A36'}
TAB=[
"...........s....",
"..........qsr...",
"..aaaaaaaaarqa..",
".acddddddddddca.",
".ad1111111111ba.",
".ad1pppppppp2ba.",
".ad1prpspprp2ba.",
".ad1pppppppp2ba.",
".ad1pspprpsp2ba.",
".ad1pppppppp2ba.",
".ad1222222222ba.",
".ad3434343434ba.",
".ad3GgG33qrq3ba.",
".ac3434343434ba.",
"..abbbbbbbbbba..",
"................",
]
PORTAL = ["..qqq.", ".qrsrq", "qrpprq", "qrppsq", ".qrrq.", "..qq.."]
def img(g, base=None, at=(0, 0)):
    im = base.copy() if base else Image.new('RGBA', (16, 16)); px = im.load()
    for y, row in enumerate(g):
        for x, ch in enumerate(row):
            if ch != '.': px[at[0] + x, at[1] + y] = tuple(int(PAL[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,)
    return im
if __name__ == '__main__':
    out = sys.argv[1] + '/textures/item'; os.makedirs(out, exist_ok=True)
    img(TAB).save(f'{out}/core_tablet.png')
    img(PORTAL, Image.open(f'{out}/upgrade_frame.png').convert('RGBA'), (5, 5)).save(f'{out}/dimensional_upgrade.png')
