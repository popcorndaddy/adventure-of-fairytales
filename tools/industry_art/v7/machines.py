"""Mechanical Press and Hearth Smelter, redrawn (owner, 13 Dec: redo the machines with the new system, no harsh black
outlines). Every face gets its own hand-placed grid instead of one tile stretched over everything. The iron body is the
same for every tier; the tier metal is the frame (plinth, beam, posts, furnace rim) plus a mark of its own on the beam
and the smelter top. Edges are the material's own darker shade. Writes textures and models; geometry is unchanged.
Usage: python3 machines.py <assets/aof_industry dir>"""
import json, os, sys
from PIL import Image

IRON = {'1': (44, 38, 44), '2': (60, 54, 58), '3': (78, 72, 74), '4': (98, 92, 92), '5': (124, 118, 112), '6': (156, 150, 138)}
GLOW = {'a': (118, 38, 22), 'b': (196, 78, 30), 'c': (246, 146, 52), 'e': (255, 218, 120), 'k': (30, 25, 26)}
TIERS = {  # o outline-dark, d dark, m mid, l light, h highlight
    'brass':      dict(o=(104, 62, 30), d=(150, 96, 40), m=(194, 136, 58), l=(226, 178, 92), h=(248, 220, 150)),
    'iron':       dict(o=(68, 72, 82), d=(102, 106, 116), m=(138, 142, 150), l=(178, 182, 188), h=(218, 220, 224)),
    'emberbrass': dict(o=(110, 48, 26), d=(160, 74, 34), m=(204, 110, 52), l=(238, 156, 86), h=(255, 204, 140)),
    'moonsilver': dict(o=(60, 68, 116), d=(96, 108, 158), m=(138, 150, 194), l=(188, 198, 230), h=(230, 236, 252)),
}
PREFIX = {'brass': '', 'iron': 'iron_', 'emberbrass': 'emberbrass_', 'moonsilver': 'moonsilver_'}

# ---- tier frame atlas: rows 0-2 plinth side, 3-4 smelter base band, 5 thin ring, 6-11 beam top (16x6),
#      cols 0-1 rows 12-15 + cap: posts are drawn in their own texture below ----
TRIM_STRIPS = [
    "llllllllllllllll",
    "mmhmmmmmmmmmmhmm",
    "dddodddddddddodd",
    "mmhmmmmmmmmmmhmm",
    "dddodddddddddodd",
    "llllllllllllllll",
]
BEAM_TOP = {  # 16x6, row 0 is the front edge (the edge over the press opening)
    'brass': ["llllllllllllllll",
              "lmhmmmmmmmmmmhmd",
              "lmdmmmmmmmmmmdmd",
              "lmmmmdddddmmmmmd",
              "lmmmmmlllllmmmmd",
              "dddddddddddddddo"],
    'iron':  ["llllllllllllllll",
              "lmhmmmmmmmmmmhmd",
              "lmdmmmmmmmmmmdmd",
              "lmmmdddddddmmmmd",
              "lmmmmmmmmmmmmmmd",
              "dddddddddddddddo"],
    'emberbrass': ["llllllllllllllll",
                   "lmhmmmmmmmmmmhmd",
                   "lmdmmddddddmmdmd",
                   "lmmmmdbccbdmmmmd",
                   "lmmmmddddddmmmmd",
                   "dddddddddddddddo"],
    'moonsilver': ["llllllllllllllll",
                   "lmhmmmmmmmmmmhmd",
                   "lmdmmmhhmmmmmdmd",
                   "lmmmmhmmmmmmmmmd",
                   "lmmmmmhhmmmmmmmd",
                   "dddddddddddddddo"],
}
POST = [  # cols 0-1: a 2-wide post face (smelter corners), col 3: a 1-wide post (press), rows 0-1 cols 5-6: post cap
    "lm.ll.hl",
    "lm.m..ld",
    "hm.h....",
    "ld.d....",
    "lm.m....",
    "lm.m....",
    "lm.m....",
    "hm.m....",
    "ld.h....",
    "lm.d....",
    "lm.m....",
    "dd......",
]
CHIMNEY = ["llll", "2332", "....", "lllm", "lkkd", "lkkd", "mddd"]   # tier rim: sides 4x2, then top 4x4 from row 3
# ---- shared iron parts ----
WALL_FRONT = [  # 14x11: the press's back wall, seen through the opening
    "55555555555555",
    "45233333333254",
    "42133333333124",
    "43222222223dmd",
    "43233333342m6m",
    "43233333342dmd",
    "4322222222243d",
    "4323333334243m",
    "42133333333m2m",
    "45233333333d54",
    "22222222222222",
]
WALL_SIDE = [  # 5x11
    "55555", "45332", "43332", "43332", "43332", "42222", "43332", "43332", "43332", "45332", "22222",
]
FLOOR = [  # 14x14: the press floor, a tread plate
    "55555555555554",
    "53343343343342",
    "54333333333332",
    "53333333333342",
    "53433433433432",
    "53333333333332",
    "54333333333342",
    "53343343343332",
    "53333333333332",
    "54333333333342",
    "53433433433432",
    "53333333333332",
    "54333333333342",
    "42222222222222",
]
ANVIL = [  # 8x8 top of the die bed, then row 8: its 8x1 side
    "66666665",
    "65555554",
    "65322354",
    "65233254",
    "65233254",
    "65322354",
    "65555554",
    "54444442",
    "44444443",
]
HOUSING = [  # front 4x3 at (0,0); sides 7x3 at (0,4); top 4x7 at (8,0)
    "4554....4554....",
    "3dd3....4334....",
    "2332....4dd4....",
    "........4334....",
    "4555555.4334....",
    "3dmmmd3.4dd4....",
    "2222222.2332....",
]
HEAD = [  # die block sides 6x2 at (0,0), its top/bottom 6x6 at (0,3); the ram shaft 2x4 at (8,0)
    "455554..65......",
    "2dmmd2..54......",
    "........54......",
    "455554..43......",
    "433334..........",
    "432234..........",
    "432234..........",
    "433334..........",
    "422222..........",
]
SMELTER_FRONT = [  # 14x10, the furnace mouth (the corner posts cover the outer columns)
    "44444444444444",
    "33333333333333",
    "333lllllllm333",
    "33lkkkkkkkkd33",
    "33lkkkkkkkkd33",
    "33lk2k2k2k2d33",
    "33lk2k2k2k2d33",
    "33lkkkkkkkkd33",
    "33mddddddddo33",
    "22222222222222",
]
FIRE = [  # the mouth's 8x5 interior when lit, four frames (rows 3-7, cols 3-10)
    ["abbaabba", "bccbbcab", "c2e2c2e2", "e2c2e2c2", "cecceecc"],
    ["babbaabb", "bcabbccb", "e2c2e2c2", "c2e2c2e2", "ecceccee"],
    ["abbaabba", "bacbbcab", "c2c2e2e2", "e2e2c2c2", "ceeccece"],
    ["bbaabbab", "cbbccbab", "e2e2c2c2", "c2c2e2e2", "eccecbec"],
]
SMELTER_SIDE = [  # 14x10: vent slats
    "44444444444444",
    "35333333333353",
    "33311111111333",
    "33344444444333",
    "33311111111333",
    "33344444444333",
    "33311111111333",
    "33344444444333",
    "35333333333353",
    "22222222222222",
]
SMELTER_TOP = {  # 14x14; the chimney stands on cols 8-12, rows 9-13
    'plain': ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53m2222m333332",
              "53m2442m333332",
              "53m2442m333332",
              "53m2222m333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
    'ember': ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53mabbam333332",
              "53mbcebm333332",
              "53mbecbm333332",
              "53mabbam333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
    'moon':  ["55555555555554",
              "53333333333332",
              "53dmmmmd333332",
              "53m2hl2m333332",
              "53mhl22m333332",
              "53mhl22m333332",
              "53m2hl2m333332",
              "53dmmmmd333332",
              "53333333333332",
              "52222222222222",
              "54444444444442",
              "53433333333332",
              "53333333333332",
              "42222222222222"],
}

def paint(grid, pal, size=16, ox=0, oy=0, im=None):
    im = im or Image.new('RGBA', (size, size), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im

def textures(tier):
    pal = {**IRON, **GLOW, **TIERS[tier]}; p = PREFIX[tier]; out = {}
    trim = paint(TRIM_STRIPS, pal); paint(BEAM_TOP[tier], pal, im=trim, oy=6)
    out[f'{p}machine_trim'] = trim
    post = paint(POST, pal); paint(CHIMNEY, pal, im=post, ox=9, oy=3)
    out[f'{p}machine_post'] = post
    mark = {'emberbrass': 'ember', 'moonsilver': 'moon'}.get(tier, 'plain')
    out[f'{p}hearth_smelter_top'] = paint(SMELTER_TOP[mark], pal)
    front = paint(SMELTER_FRONT, pal); out[f'{p}hearth_smelter_front'] = front
    frames = Image.new('RGBA', (16, 16 * len(FIRE)), (0, 0, 0, 0))
    for i, f in enumerate(FIRE):
        fr = paint(SMELTER_FRONT, pal)
        paint(f, pal, im=fr, ox=3, oy=3)
        frames.alpha_composite(fr, (0, 16 * i))
    out[f'{p}hearth_smelter_front_on'] = frames
    return out

def shared():
    pal = {**IRON, **GLOW, **TIERS['brass']}; out = {}
    out['press_wall'] = paint(WALL_FRONT, pal)
    side = paint(WALL_SIDE, pal); out['press_wall_side'] = side
    out['press_floor'] = paint(FLOOR, pal)
    out['press_anvil'] = paint(ANVIL, pal)
    out['press_housing'] = paint(HOUSING, pal)
    out['press_head'] = paint(HEAD, pal)
    out['hearth_smelter_side'] = paint(SMELTER_SIDE, pal)
    return out

# ---- models: (texture key, uv) for each face of each element; the geometry is the old one ----
def F(t, uv): return {'texture': '#' + t, 'uv': uv}
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
def all6(t, side, top, bottom=None):
    return {'north': F(t, side), 'south': F(t, side), 'east': F(t, side), 'west': F(t, side), 'up': F(t, top), 'down': F(t, bottom or top)}

def press_elements():
    return [
        box([0, 0, 0], [16, 3, 16], {**{d: F('trim', [0, 0, 16, 3]) for d in ('north', 'south', 'east', 'west')},
                                     'up': F('floor', [0, 0, 14, 14]), 'down': F('floor', [0, 0, 14, 14])}),
        box([1, 3, 1], [15, 4, 15], {**{d: F('floor', [0, 13, 14, 14]) for d in ('north', 'south', 'east', 'west')},
                                     'up': F('floor', [0, 0, 14, 14]), 'down': F('floor', [0, 0, 14, 14])}),
        box([4, 4, 2], [12, 5, 10], {**{d: F('anvil', [0, 8, 8, 9]) for d in ('north', 'south', 'east', 'west')},
                                     'up': F('anvil', [0, 0, 8, 8]), 'down': F('anvil', [0, 0, 8, 8])}),
        box([1, 4, 11], [15, 15, 16], {'north': F('wall', [0, 0, 14, 11]), 'south': F('wall', [0, 0, 14, 11]),
                                       'east': F('wall_side', [0, 0, 5, 11]), 'west': F('wall_side', [0, 0, 5, 11]),
                                       'up': F('floor', [0, 0, 14, 5]), 'down': F('floor', [0, 0, 14, 5])}),
        box([0, 15, 10], [16, 16, 16], {'north': F('trim', [0, 5, 16, 6]), 'south': F('trim', [0, 5, 16, 6]),
                                        'east': F('trim', [0, 5, 6, 6]), 'west': F('trim', [0, 5, 6, 6]),
                                        'up': F('trim', [0, 6, 16, 12]), 'down': F('trim', [0, 6, 16, 12])}),
        box([1, 4, 10.99], [2, 15, 11], {'north': F('post', [3, 0, 4, 11])}),
        box([14, 4, 10.99], [15, 15, 11], {'north': F('post', [3, 0, 4, 11])}),
        box([6, 12, 4], [10, 15, 11], {'north': F('housing', [0, 0, 4, 3]), 'south': F('housing', [0, 0, 4, 3]),
                                       'east': F('housing', [0, 4, 7, 7]), 'west': F('housing', [0, 4, 7, 7]),
                                       'up': F('housing', [8, 0, 12, 7]), 'down': F('housing', [8, 0, 12, 7])}),
    ]

def smelter_elements():
    post = lambda x0, z0: box([x0, 2, z0], [x0 + 2, 12, z0 + 2], {**{d: F('post', [0, 0, 2, 10]) for d in ('north', 'south', 'east', 'west')},
                                                                  'up': F('post', [5, 0, 7, 2]), 'down': F('post', [5, 0, 7, 2])})
    return [
        box([0, 0, 0], [16, 2, 16], {**{d: F('trim', [0, 3, 16, 5]) for d in ('north', 'south', 'east', 'west')},
                                     'up': F('top', [0, 0, 14, 14]), 'down': F('top', [0, 0, 14, 14])}),
        box([1, 2, 1], [15, 12, 15], {'north': F('front', [0, 0, 14, 10]), 'south': F('side', [0, 0, 14, 10]),
                                      'east': F('side', [0, 0, 14, 10]), 'west': F('side', [0, 0, 14, 10]),
                                      'up': F('top', [0, 0, 14, 14]), 'down': F('top', [0, 0, 14, 14])}),
        box([0, 12, 0], [16, 13, 16], {**{d: F('trim', [0, 5, 16, 6]) for d in ('north', 'south', 'east', 'west')},
                                       'up': F('trim', [0, 6, 16, 12]), 'down': F('trim', [0, 6, 16, 12])}),
        box([1, 13, 1], [15, 14, 15], {**{d: F('top', [0, 13, 14, 14]) for d in ('north', 'south', 'east', 'west')},
                                       'up': F('top', [0, 0, 14, 14]), 'down': F('top', [0, 0, 14, 14])}),
        box([9, 14, 10], [13, 16, 14], {**{d: F('post', [9, 3, 13, 5]) for d in ('north', 'south', 'east', 'west')},
                                        'up': F('post', [9, 6, 13, 10]), 'down': F('post', [9, 6, 13, 10])}),
        post(0, 0), post(14, 0), post(14, 14), post(0, 14),
    ]

def models(tier, lit=False):
    p = PREFIX[tier]; ns = 'aof_industry:block/'
    press = {'parent': 'minecraft:block/block', 'textures': {
        'trim': ns + p + 'machine_trim', 'post': ns + p + 'machine_post', 'floor': ns + 'press_floor', 'anvil': ns + 'press_anvil',
        'wall': ns + 'press_wall', 'wall_side': ns + 'press_wall_side', 'housing': ns + 'press_housing',
        'particle': ns + p + 'machine_trim'}, 'elements': press_elements()}
    smelter = lambda on: {'parent': 'minecraft:block/block', 'textures': {
        'trim': ns + p + 'machine_trim', 'post': ns + p + 'machine_post', 'top': ns + p + 'hearth_smelter_top',
        'front': ns + p + ('hearth_smelter_front_on' if on else 'hearth_smelter_front'), 'side': ns + 'hearth_smelter_side',
        'particle': ns + p + 'machine_trim'}, 'elements': smelter_elements()}
    return {f'{p}mechanical_press': press, f'{p}hearth_smelter': smelter(False), f'{p}hearth_smelter_on': smelter(True)}

HEAD_MODEL = {'parent': 'minecraft:block/block', 'textures': {'head': 'aof_industry:block/press_head', 'particle': 'aof_industry:block/press_head'},
              'elements': [
                  box([7, 11, 5], [9, 15, 7], {**{d: F('head', [8, 0, 10, 4]) for d in ('north', 'south', 'east', 'west')},
                                               'up': F('head', [8, 0, 10, 2]), 'down': F('head', [8, 0, 10, 2])}),
                  box([5, 9, 3], [11, 11, 9], {**{d: F('head', [0, 0, 6, 2]) for d in ('north', 'south', 'east', 'west')},
                                               'up': F('head', [0, 3, 6, 9]), 'down': F('head', [0, 3, 6, 9])})]}

if __name__ == '__main__':
    root = sys.argv[1]; td = os.path.join(root, 'textures', 'block'); md = os.path.join(root, 'models', 'block')
    for tier in TIERS:
        for k, im in textures(tier).items():
            im.save(os.path.join(td, k + '.png'))
            if k.endswith('front_on'):
                json.dump({'animation': {'frametime': 3, 'interpolate': True}}, open(os.path.join(td, k + '.png.mcmeta'), 'w'), indent=2)
        for k, m in models(tier).items():
            json.dump(m, open(os.path.join(md, k + '.json'), 'w'), indent=2)
    for k, im in shared().items(): im.save(os.path.join(td, k + '.png'))
    json.dump(HEAD_MODEL, open(os.path.join(md, 'mechanical_press_head.json'), 'w'), indent=2)
    print('ok')
