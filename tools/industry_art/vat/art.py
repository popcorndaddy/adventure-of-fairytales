"""The Mixing Vat's hand-drawn 32x32 atlas (owner, 21 Dec 20:50: a witch's cauldron, one block). Cast iron studied from
vanilla's cauldron (cool greys 45-103) made a little warmer and sooted; every face drawn to its size with a light top edge and a
dark bottom edge; a casting seam down the belly; a worn bright lip. The logs and flames are vanilla's own campfire textures,
referenced, not copied.   python3 art.py <assets/aof_industry>"""
import sys
from PIL import Image
PAL = {'0': '232327', '1': '2E2E33', '2': '3B3B41', '3': '4B4A51', '4': '5D5B62', '5': '726F76', '6': '8E8A90', '7': 'A8A3A8',
       'K': '2A1C12', 'L': '3A2818', 'M': '4E3622', 'N': '664830', 'P': '7E5A3A', 'Q': '9A7350'}
R = {
    'belly': (0, 0, ["5565566555565", "4443444434444", "3343334333433", "2222122221222"]),           # widest band
    'belly_c': (0, 4, ["5655", "4344", "3334", "2122"]),                                              # its chamfered corners
    'tier': (0, 8, ["44344443444", "22212222122"]),
    'bottom': (0, 10, ["32333323", "11211121"]),
    'shoulder': (0, 12, ["66766676667"]),
    'rim': (0, 13, ["776777767776", "333233332333"]),
    'rim_top': (0, 15, ["7777777777"]),
    'inner': (14, 0, ["1111111111", "0101101011", "0000000000"]),
    'leg': (14, 3, ["43", "32", "21"]),
    'handle': (16, 3, ["54", "32"]),
    'paddle': (18, 3, ["PQPPQPPPQPPP"]),
    'blade': (18, 4, ["PQP", "NPN", "NPN", "MNM"]),
    'floor': (14, 8, ["22222222222", "21111111112", "21101111112", "21111111012", "21111011112", "21111111112",
                      "21011111112", "21111110112", "21111111112", "21111101112", "22222222222"]),   # the pot's sooty floor
}
def rgb(c): return tuple(int(PAL[c][i:i + 2], 16) for i in (0, 2, 4))
def build():
    im = Image.new("RGBA", (32, 32))
    for n, (x0, y0, rows) in R.items():
        assert all(len(r) == len(rows[0]) for r in rows), n
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                assert im.getpixel((x0 + x, y0 + y))[3] == 0, (n, x, y)
                im.putpixel((x0 + x, y0 + y), rgb(c) + (255,))
    return im
def region(n): x0, y0, rows = R[n]; return x0, y0, len(rows[0]), len(rows)
def uvs(name, face, lo, hi):
    d = [hi[i] - lo[i] for i in range(3)]
    w, h = {'north': (d[0], d[1]), 'south': (d[0], d[1]), 'east': (d[2], d[1]), 'west': (d[2], d[1]), 'up': (d[0], d[2]), 'down': (d[0], d[2])}[face]
    x0, y0, rw, rh = region(name); w, h = min(rw, w), min(rh, h)
    return [x0 / 2, y0 / 2, (x0 + w) / 2, (y0 + h) / 2]
if __name__ == "__main__": build().save(f"{sys.argv[1]}/textures/block/mixing_vat.png")
