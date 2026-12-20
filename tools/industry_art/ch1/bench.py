"""The Artificer's Workbench: model, hand-drawn textures, and the metal's flattening steps.
Wood uses Minecraft's own oak textures by reference (nothing copied). Ours: the iron-bracketed edge, the anvil plate,
the ember pot, and the worked-metal texture the flattening steps are drawn with (grey, tinted per metal in game).
Usage: python3 bench.py <assets/aof_industry dir>"""
import json, os, sys
from PIL import Image
from icons import PAL

GLOW = {'g': (118, 38, 22), 'h': (196, 78, 30), 'i': (246, 146, 52), 'j': (255, 218, 120), 'k': (34, 28, 28)}
P = {**PAL, **GLOW}

EDGE = [  # the bench top's sides (16x2): an oak board with iron brackets on both corners
    "34dddddddddddd43",
    "2obbbbbbbbbbbbo2",
]
APRON = [  # the drawer under the front of the top (14x3), with a brass knob
    "dddddddddddddd",
    "bccccccsrccccb",
    "aabbbbbqpbbbaa",
]
RACK = [  # the tool board along the back (9x5): three brass pegs holding tongs, a file and a chisel
    "ddddddddd",
    "c5qcc5qcq",
    "c4c4c4cc3",
    "4cc4c3cc3",
    "bbbbbbbbO",
]
FORGE = [  # the little brick forge: its mouth (4x3) at (0,0), the coal grate on top (4x4) at (5,0)
    "kOOk.2O2O",
    "khik.Okgk",
    "kijk.2gh2",
    ".....OkgO",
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
# The five steps from ingot to plate. The metal is the real item lying flat on the anvil (the ingot you put down, then
# the plate it becomes), so it always shows that metal's own texture. Each step: (which item, width, depth, height in
# pixels). The ingot spreads wider and flatter for three strikes; from the fourth it is the plate.
STEPS = [('ingot', 8.0, 8.0, 1.2), ('ingot', 8.8, 8.4, 1.0), ('ingot', 9.6, 8.8, 0.8), ('plate', 9.2, 8.6, 0.7),
         ('plate', 9.8, 9.0, 0.6)]
PLATE_CENTRE = (7.5, 16.0, 8.0)

def grid(rows, pal=P, size=16, im=None, ox=0, oy=0):
    im = im or Image.new('RGBA', (size, size), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im

def textures():
    return {'artificers_workbench_edge': grid(EDGE), 'artificers_workbench_apron': grid(APRON),
            'artificers_workbench_rack': grid(RACK), 'artificers_workbench_forge': grid(FORGE), 'worked_metal': grid(WORKED)}

def F(t, uv): return {'texture': '#' + t, 'uv': uv}
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
SIDES = ('north', 'south', 'east', 'west')
def all_(t, side, top): return {**{d: F(t, side) for d in SIDES}, 'up': F(t, top), 'down': F(t, top)}

def model():
    leg = lambda x, z: box([x, 0, z], [x + 2, 10, z + 2], {**{d: F('log', [0, 0, 2, 10]) for d in SIDES},
                                                          'up': F('log_top', [0, 0, 2, 2]), 'down': F('log_top', [0, 0, 2, 2])})
    return {'parent': 'minecraft:block/block', 'textures': {
        'planks': 'minecraft:block/oak_planks', 'log': 'minecraft:block/stripped_oak_log', 'log_top': 'minecraft:block/stripped_oak_log_top',
        'anvil': 'minecraft:block/anvil', 'anvil_top': 'minecraft:block/anvil_top', 'bricks': 'minecraft:block/bricks',
        'edge': 'aof_industry:block/artificers_workbench_edge', 'apron': 'aof_industry:block/artificers_workbench_apron',
        'rack': 'aof_industry:block/artificers_workbench_rack', 'forge': 'aof_industry:block/artificers_workbench_forge',
        'particle': 'minecraft:block/oak_planks'},
        'elements': [
            # the top, two thick, over a drawer apron, on four legs joined by low rails
            box([0, 10, 0], [16, 12, 16], {**{d: F('edge', [0, 0, 16, 2]) for d in SIDES},
                                           'up': F('planks', [0, 0, 16, 16]), 'down': F('planks', [0, 0, 16, 16])}),
            box([1, 7, 1], [15, 10, 2], {'north': F('apron', [0, 0, 14, 3]), 'south': F('planks', [1, 6, 15, 9]),
                                         'east': F('planks', [0, 6, 1, 9]), 'west': F('planks', [0, 6, 1, 9]), 'down': F('planks', [1, 0, 15, 1])}),
            leg(1, 1), leg(13, 1), leg(1, 13), leg(13, 13),
            box([3, 2, 1], [13, 3, 2], all_('log', [0, 0, 10, 1], [0, 0, 10, 1])),
            box([3, 2, 14], [13, 3, 15], all_('log', [0, 0, 10, 1], [0, 0, 10, 1])),
            box([1, 2, 3], [2, 3, 13], all_('log', [0, 0, 10, 1], [0, 0, 1, 10])),
            box([14, 2, 3], [15, 3, 13], all_('log', [0, 0, 10, 1], [0, 0, 1, 10])),
            # a small anvil: feet, waist, face and horn (Minecraft's own anvil textures)
            box([5, 12, 6], [11, 13, 10], all_('anvil', [0, 0, 6, 1], [0, 0, 6, 4])),
            box([6, 13, 7], [10, 14, 9], all_('anvil', [0, 0, 4, 1], [0, 0, 4, 2])),
            box([3, 14, 5], [12, 16, 11], {**{d: F('anvil', [0, 0, 9, 2]) for d in SIDES},
                                           'up': F('anvil_top', [3, 5, 12, 11]), 'down': F('anvil', [0, 0, 9, 6])}),
            box([1, 14, 7], [3, 15, 9], all_('anvil', [0, 0, 2, 1], [0, 0, 2, 2])),
            # the forge in the back corner, with its chimney
            box([1, 12, 11], [5, 15, 15], {'north': F('forge', [0, 0, 4, 3]), 'south': F('bricks', [0, 0, 4, 3]),
                                             'east': F('bricks', [4, 0, 8, 3]), 'west': F('bricks', [4, 0, 8, 3]),
                                             'up': F('forge', [5, 0, 9, 4]), 'down': F('bricks', [0, 0, 4, 4])}),
            box([2, 15, 13], [4, 18, 15], all_('bricks', [0, 0, 2, 3], [0, 0, 2, 2])),
            # the tool board along the back
            box([6, 12, 15], [15, 17, 16], {'north': F('rack', [0, 0, 9, 5]), 'south': F('planks', [0, 0, 9, 5]),
                                            'east': F('planks', [0, 0, 1, 5]), 'west': F('planks', [0, 0, 1, 5]),
                                            'up': F('planks', [0, 0, 9, 1])}),
        ]}

if __name__ == '__main__':
    root = sys.argv[1]
    for k, im in textures().items(): im.save(os.path.join(root, 'textures', 'block', k + '.png'))
    json.dump(model(), open(os.path.join(root, 'models', 'block', 'artificers_workbench.json'), 'w'), indent=2)
    print('ok')
