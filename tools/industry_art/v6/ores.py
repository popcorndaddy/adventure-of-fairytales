"""Ore redesign (owner, 13 Dec: "make sure the ore blocks get re designs too"). Overlays drawn by hand as small cluster
grids placed on the 16x16 tile; a translucent socket ring is added around each cluster so one overlay works on stone
and deepslate. Emberstone: dark basalt chunks with pulsing ember cracks (matches raw Emberstone). Moonsilver: pale
silver clusters with midnight shading and an occasional twinkle. Usage: python3 ores.py <outdir>"""
import json, os, sys
from PIL import Image

SOCKET = (60, 56, 56, 34)          # a faint stone shadow, not a black ring (owner: no harsh black outlines)
EMBER_TONES = {'1': (66, 56, 56), '2': (84, 72, 70), '3': (104, 90, 86), 'a': (150, 36, 18), 'b': (232, 96, 28),
               'c': (255, 178, 60), 'w': (255, 236, 170)}
EMBER_PULSE = {'a': 'b', 'b': 'c', 'c': 'w', 'w': 'w'}          # frame 2: every ember pixel one step hotter
EMBER = [((1, 2), ["2332.", "3bc32", ".1221"]),
         ((10, 3), [".233.", "23b32", "1a221"]),
         ((5, 7), ["2333.", "3cwb2", "12a21", ".11.."]),
         ((11, 10), ["233.", "3b21", ".12."]),
         ((2, 12), [".23.", "2b32", "1221"]),
         ((8, 2), ["2"]), ((14, 14), ["b"]), ((8, 13), ["3"])]

MOON_TONES = {'1': (112, 124, 168), '2': (130, 144, 190), '3': (146, 160, 204), '4': (200, 210, 236), '5': (246, 250, 255)}
MOON = [((2, 2), ["344.", "3552", ".122"]),
        ((10, 1), [".34.", "3452", "1221"]),
        ((6, 7), ["2344.", "34552", ".1221"]),
        ((12, 9), ["34.", "452", "121"]),
        ((2, 11), [".344", "3452", "1221"]),
        ((9, 13), ["3"]), ((14, 14), ["4"]), ((7, 3), ["2"])]
# twinkles: (frame, x, y) a bright cross on a cluster's lit face; other frames rest
TWINKLE = {1: (8, 8), 3: (4, 12)}

def overlay(clusters, tones, swap=None):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    cells = {}
    for (ox, oy), g in clusters:
        for y, row in enumerate(g):
            for x, ch in enumerate(row):
                if ch != '.': cells[(ox + x, oy + y)] = ch
    for (x, y) in list(cells):                                 # the socket: a soft dark ring around each cluster
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            p = (x + dx, y + dy)
            if p not in cells and 0 <= p[0] < 16 and 0 <= p[1] < 16: im.putpixel(p, SOCKET)
    for (x, y), ch in cells.items():
        if swap: ch = swap.get(ch, ch)
        im.putpixel((x, y), tones[ch] + (255,))
    return im

def strip(frames):
    s = Image.new('RGBA', (16, 16 * len(frames)), (0, 0, 0, 0))
    for i, f in enumerate(frames): s.paste(f, (0, 16 * i))
    return s

def build():
    ember = [overlay(EMBER, EMBER_TONES), overlay(EMBER, EMBER_TONES, EMBER_PULSE)]
    moon = []
    for f in range(4):
        im = overlay(MOON, MOON_TONES)
        if f in TWINKLE:
            x, y = TWINKLE[f]
            for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
                if im.getpixel((x + dx, y + dy))[3] == 255: im.putpixel((x + dx, y + dy), MOON_TONES['5'] + (255,))
        moon.append(im)
    return {'emberstone_ore_overlay': (ember, 30), 'moonsilver_ore_overlay': (moon, 18)}

if __name__ == '__main__':
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for n, (frames, ft) in build().items():
        strip(frames).save(os.path.join(od, n + '.png'))
        json.dump({'animation': {'frametime': ft, 'interpolate': n.startswith('ember')}}, open(os.path.join(od, n + '.png.mcmeta'), 'w'))
        print(n, len(frames))
