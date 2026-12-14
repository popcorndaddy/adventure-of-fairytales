"""Icon redesign, batch 1 (owner, 13 Dec: "a full redesign of all the icons"): raw Emberstone, raw Moonsilver, Ember
Dust, Ember Charge, Emberbrass and Moonsilver ingots. Every pixel is placed by hand as a tone grid (style guide), then
coloured with hue-shifted ramps. Animated items export a vertical frame strip plus .mcmeta.
Usage: python3 items_b1.py <outdir>   (writes <name>.png [+ .mcmeta] and preview frames)"""
import json, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'v5'))
from ingot_grid import INGOT
from PIL import Image

# ---- ramps: 1 = darkest (the outline) .. 8 = brightest; warm saturated shadows, paler yellower highlights ----
# Outlines are a darker shade of the material, never near-black (owner, 13 Dec: no harsh black outlines).
STONE_EMBER = {'1': (62, 52, 54), '2': (36, 29, 33), '3': (52, 43, 47), '4': (70, 59, 61), '5': (90, 77, 77),
               '6': (112, 97, 95), '7': (136, 119, 113), '8': (160, 143, 133)}   # cool dark basalt, so the glow pops
EMBER = {'a': (138, 34, 18), 'b': (228, 92, 26), 'c': (255, 176, 58), 'w': (255, 238, 176)}
MOON = {'1': (64, 72, 128), '2': (82, 94, 152), '3': (64, 77, 136), '4': (100, 117, 173), '5': (142, 158, 205),
        '6': (183, 196, 229), '7': (216, 224, 245), '8': (247, 250, 255)}
ASH = {'1': (74, 56, 48), '2': (60, 44, 38), '3': (86, 63, 52), '4': (113, 85, 67), '5': (142, 110, 86)}
BRASS = {'O': (116, 70, 30), 'D': (120, 72, 26), 'M': (172, 116, 42), 'L': (222, 172, 80), 'H': (250, 224, 148)}
EMBERBRASS = {'1': (118, 50, 22), '2': (108, 40, 16), '3': (146, 60, 22), '4': (184, 88, 30), '5': (216, 122, 44),
              '6': (236, 158, 64), '7': (247, 194, 104), '8': (255, 230, 168)}

# ---- grids ----
RAW = [  # two lumps: a big one top-left, a smaller one in front at the bottom right
    "................",
    "................",
    "....11111.......",
    "...1677651......",
    "..167888651.....",
    ".16788776521....",
    ".15777665521....",
    ".1567665541111..",
    ".15666544167651.",
    ".14555431678651.",
    "..1444321566541.",
    "..1233211455431.",
    "...11111113321..",
    "..........111...",
    "................",
    "................",
]
# glowing cracks on raw Emberstone: (x, y, ember tone per frame)
RAW_EMBER_VEINS = [(2, 5, 'ab'), (3, 5, 'bc'), (4, 6, 'cw'), (5, 7, 'cw'), (6, 7, 'bc'), (7, 8, 'ab'),   # main crack
                   (5, 5, 'bc'), (6, 4, 'ab'),                                                   # its branch
                   (10, 9, 'ab'), (11, 10, 'bc'), (12, 10, 'cw'), (13, 11, 'ab')]                # the small lump
DUST = [  # a full-size mound (14 x 10), lit from the top left, with glowing grains
    "................",
    "................",
    ".......11.......",
    "......1551......",
    ".....155441.....",
    "....15c54331....",
    "...1554b44321...",
    "..155c4433a321..",
    ".14554433b32221.",
    ".1443c332a22221.",
    ".1433332222b221.",
    "..111111111111..",
    "................",
    "................",
    "................",
    "................",
]
# grains that flicker: letter -> (frame 1, frame 2)
DUST_FLICKER = {'a': 'ab', 'b': 'bc', 'c': 'cw'}
CHARGE = [  # a straight capsule: brass caps and bands, a glass core with the ember glowing inside
    "................",
    ".....OOOOOO.....",
    "....OLHHLMDO....",
    "....OMLLMMDO....",
    "....OODDDDOO....",
    "....OwyyyroO....",
    "....OwyyyyoO....",
    "....OoyyyyoO....",
    "....OoyyyyoO....",
    "....OoyyyorO....",
    "....OroooorO....",
    "....OODDDDOO....",
    "....OMLMMDDO....",
    "....ODDDDDDO....",
    ".....OOOOOO.....",
    "................",
]
# the core's glow over 4 frames: tone letter -> colour per frame
CHARGE_CORE = {'r': [(150, 40, 16)] * 4, 'R': [(120, 30, 12)] * 4,
               'o': [(222, 90, 26), (236, 112, 32), (246, 136, 40), (236, 112, 32)],
               'y': [(250, 160, 52), (255, 186, 70), (255, 214, 110), (255, 186, 70)],
               'w': [(255, 226, 150), (255, 238, 180), (255, 248, 214), (255, 238, 180)]}
# Emberbrass ingot: a bold crack across the top face; (x, y, tone frames) with a scorch under it
# one bold crack across the top face and down the front, with a dark scorched edge so it reads on the pale metal
INGOT_CRACK = [(9, 4, 'bc'), (8, 5, 'cw'), (8, 6, 'cw'), (7, 7, 'bc'), (7, 8, 'ab')]
INGOT_SCORCH = [(10, 4), (9, 5), (9, 6), (8, 7), (8, 8), (6, 8)]

def paint(grid, ramp, extra=None):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch == '.': continue
            c = (extra or {}).get(ch) or ramp.get(ch)
            if c: img.putpixel((x, y), c + (255,))
    return img

def strip(frames):
    s = Image.new('RGBA', (16, 16 * len(frames)), (0, 0, 0, 0))
    for i, f in enumerate(frames): s.paste(f, (0, 16 * i))
    return s

def build():
    out = {}
    # raw Emberstone: 2 frames, veins pulse
    frames = []
    for f in range(2):
        im = paint(RAW, STONE_EMBER)
        for x, y, t in RAW_EMBER_VEINS: im.putpixel((x, y), EMBER[t[f]] + (255,))
        frames.append(im)
    out['raw_emberstone'] = (frames, 20)
    out['raw_moonsilver'] = ([paint(RAW, MOON)], None)
    # Ember Dust: 2 frames, grains flicker
    frames = []
    for f in range(2):
        frames.append(paint(DUST, ASH, {k: EMBER[v[f]] for k, v in DUST_FLICKER.items()}))
    out['ember_dust'] = (frames, 16)
    # Ember Charge: 4 frames, the core breathes
    frames = []
    for f in range(4):
        frames.append(paint(CHARGE, BRASS, {k: v[f] for k, v in CHARGE_CORE.items()}))
    out['ember_charge'] = (frames, 6)
    # Emberbrass ingot: 2 frames, the crack pulses
    frames = []
    for f in range(2):
        im = paint(INGOT, EMBERBRASS)
        for x, y in INGOT_SCORCH: im.putpixel((x, y), EMBERBRASS['2'] + (255,))
        for x, y, t in INGOT_CRACK: im.putpixel((x, y), EMBER[t[f]] + (255,))
        frames.append(im)
    out['emberbrass_ingot'] = (frames, 20)
    # Moonsilver ingot: 8 frames, a pale sheen sweeps left to right along the top face, then rests
    base = paint(INGOT, MOON)
    frames = []
    for f in range(8):
        im = base.copy()
        if f < 5:
            cx = 2 + f * 3
            for y in range(16):
                for x in range(16):
                    p = im.getpixel((x, y))
                    if p[3] and INGOT[y][x] in '5678' and abs((x - cx) - (6 - y) * 0) <= 0 and False: pass
            for y in range(2, 13):
                for x in (cx + (6 - y) // 1, cx + (6 - y) + 1):
                    if 0 <= x < 16 and INGOT[y][x] in '678':
                        im.putpixel((x, y), MOON['8'] + (255,))
        frames.append(im)
    out['moonsilver_ingot'] = (frames, 3)
    return out

if __name__ == '__main__':
    od = sys.argv[1]; os.makedirs(od, exist_ok=True)
    for name, (frames, ft) in build().items():
        strip(frames).save(os.path.join(od, name + '.png'))
        mc = os.path.join(od, name + '.png.mcmeta')
        if ft:
            json.dump({'animation': {'frametime': ft, 'interpolate': name in ('ember_charge',)}}, open(mc, 'w'))
        elif os.path.exists(mc): os.remove(mc)
        print(name, len(frames), 'frame(s)')
