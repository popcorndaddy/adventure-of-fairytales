"""The Artificer's Workbench: model, hand-drawn textures, and the metal's flattening steps.
Wood uses Minecraft's own oak textures by reference (nothing copied). Ours: the iron-bracketed edge, the anvil plate,
the ember pot, and the worked-metal texture the flattening steps are drawn with (grey, tinted per metal in game).
Usage: python3 bench.py <assets/aof_industry dir>"""
import json, os, sys
from PIL import Image
from icons import PAL

GLOW = {'g': (118, 38, 22), 'h': (196, 78, 30), 'i': (246, 146, 52), 'j': (255, 218, 120), 'k': (34, 28, 28)}
P = {**PAL, **GLOW}

EDGE = [  # the bench top's sides (16x3): an oak board with iron brackets on both corners
    "34dddddddddddd43",
    "3occccccccccccoo",
    "22bbbbbbbbbbbb22",
]
ANVIL = [  # the anvil plate: top 8x8, then its 8x1 side
    "55555554",
    "54444442",
    "54344342",
    "54434442",
    "54443442",
    "54344342",
    "54444442",
    "42222222",
    "33333332",
]
POT = [  # the ember pot: sides 3x2 at (0,0), coals on top 3x3 at (4,0); the beat glow is drawn over them in game
    "343.kgk",
    "2o2.ghg",
    "....kgk",
]
WORKED = [  # the metal being hammered, in greys (tinted in game): dents from the strikes
    "5555555555555554",
    "5444444444444443",
    "5443444444434443",
    "5444444344444443",
    "5434444444443443",
    "5444444444444443",
    "5444434444444343",
    "5344444443444443",
    "5444444444444443",
    "5444344444344443",
    "5444444444444443",
    "5443444434444443",
    "5444444444443443",
    "5444434444444443",
    "5444444444444443",
    "4333333333333333",
]
# the five steps from ingot to plate (x, z sizes and height in pixels), centred on the anvil plate
STEPS = [(6.0, 3.0, 2.0), (6.5, 3.8, 1.75), (7.0, 4.8, 1.5), (7.0, 5.8, 1.25), (7.0, 6.8, 1.0)]
PLATE_CENTRE = (7.0, 14.0, 8.0)

def grid(rows, pal=P, size=16, im=None, ox=0, oy=0):
    im = im or Image.new('RGBA', (size, size), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im

def textures():
    return {'artificers_workbench_edge': grid(EDGE), 'artificers_workbench_anvil': grid(ANVIL),
            'artificers_workbench_pot': grid(POT), 'worked_metal': grid(WORKED)}

def F(t, uv): return {'texture': '#' + t, 'uv': uv}
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
SIDES = ('north', 'south', 'east', 'west')

def model():
    leg = lambda x, z: box([x, 0, z], [x + 3, 10, z + 3], {**{d: F('log', [0, 0, 3, 10]) for d in SIDES},
                                                          'up': F('log_top', [0, 0, 3, 3]), 'down': F('log_top', [0, 0, 3, 3])})
    return {'parent': 'minecraft:block/block', 'textures': {
        'planks': 'minecraft:block/oak_planks', 'log': 'minecraft:block/stripped_oak_log', 'log_top': 'minecraft:block/stripped_oak_log_top',
        'edge': 'aof_industry:block/artificers_workbench_edge', 'anvil': 'aof_industry:block/artificers_workbench_anvil',
        'pot': 'aof_industry:block/artificers_workbench_pot', 'particle': 'minecraft:block/oak_planks'},
        'elements': [
            box([0, 10, 0], [16, 13, 16], {**{d: F('edge', [0, 0, 16, 3]) for d in SIDES},
                                           'up': F('planks', [0, 0, 16, 16]), 'down': F('planks', [0, 0, 16, 16])}),
            leg(1, 1), leg(12, 1), leg(1, 12), leg(12, 12),
            box([2, 3, 2], [14, 4, 14], {**{d: F('planks', [0, 0, 12, 1]) for d in SIDES},
                                         'up': F('planks', [2, 2, 14, 14]), 'down': F('planks', [2, 2, 14, 14])}),
            box([3, 13, 4], [11, 14, 12], {**{d: F('anvil', [0, 8, 8, 9]) for d in SIDES},
                                           'up': F('anvil', [0, 0, 8, 8]), 'down': F('anvil', [0, 0, 8, 8])}),
            box([12, 13, 12], [15, 15, 15], {**{d: F('pot', [0, 0, 3, 2]) for d in SIDES},
                                             'up': F('pot', [4, 0, 7, 3]), 'down': F('pot', [4, 0, 7, 3])}),
        ]}

if __name__ == '__main__':
    root = sys.argv[1]
    for k, im in textures().items(): im.save(os.path.join(root, 'textures', 'block', k + '.png'))
    json.dump(model(), open(os.path.join(root, 'models', 'block', 'artificers_workbench.json'), 'w'), indent=2)
    print('ok')
