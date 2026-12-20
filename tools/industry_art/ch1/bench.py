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
ANVIL_PAL = {'K': (30, 31, 36), '2': (54, 56, 62), '3': (72, 74, 82), '4': (104, 106, 114), '5': (168, 170, 176)}
ANVIL_SIDE = [  # dark wrought iron: a lit bevel along the top edge, smooth sides, a darker foot (16 wide, used in strips)
    "4444444444444444",
    "3333333333333333",
    "2323232222323232",
    "2222222222222222",
    "2222K22222222K22",
    "KKKKKKKKKKKKKKKK",
]
ANVIL_FACE = [  # the polished striking face (10x6): bright worn centre, darker rim, the square hardy hole at the heel
    "4444444444",
    "4555555554",
    "4555555554",
    "45555555K4",
    "4555555554",
    "3333333333",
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
# The five steps from ingot to plate, as real 3D shapes in pixels: (width, depth, height) boxes stacked from the anvil
# face up. Step 0 is a proper ingot (a wide base and a narrower top, like Minecraft's ingot); each strike spreads it
# wider and thinner; step 4 is a flat plate. They are coloured from the ingot's own texture (see metal_palette).
STEPS = [
    [(6.0, 3.0, 1.0), (4.6, 2.0, 0.9)],
    [(6.8, 3.6, 0.9), (5.4, 2.6, 0.6)],
    [(7.6, 4.4, 0.8), (6.4, 3.4, 0.35)],
    [(8.4, 5.2, 0.85)],
    [(9.2, 6.0, 0.6)],
]
PLATE_CENTRE = (8.0, 17.0, 8.0)

def metal_palette(icon):
    """Five colours from an item texture, darkest to brightest, so the 3D metal wears that metal's own colours."""
    px = [p[:3] for p in icon.getdata() if p[3] > 0]
    px.sort(key=lambda c: c[0] * 0.3 + c[1] * 0.59 + c[2] * 0.11)
    return [px[min(len(px) - 1, int(q * len(px)))] for q in (0.04, 0.3, 0.55, 0.8, 0.97)]

def grid(rows, pal=P, size=16, im=None, ox=0, oy=0):
    im = im or Image.new('RGBA', (size, size), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im

def textures():
    return {'artificers_workbench_edge': grid(EDGE), 'artificers_workbench_apron': grid(APRON),
            'artificers_workbench_rack': grid(RACK), 'artificers_workbench_forge': grid(FORGE), 'worked_metal': grid(WORKED),
            'artificers_workbench_anvil_side': grid(ANVIL_SIDE, ANVIL_PAL), 'artificers_workbench_anvil_face': grid(ANVIL_FACE, ANVIL_PAL)}

def F(t, uv): return {'texture': '#' + t, 'uv': uv}
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
SIDES = ('north', 'south', 'east', 'west')
def all_(t, side, top): return {**{d: F(t, side) for d in SIDES}, 'up': F(t, top), 'down': F(t, top)}

def model():
    leg = lambda x, z: box([x, 0, z], [x + 2, 10, z + 2], {**{d: F('log', [0, 0, 2, 10]) for d in SIDES},
                                                          'up': F('log_top', [0, 0, 2, 2]), 'down': F('log_top', [0, 0, 2, 2])})
    return {'parent': 'minecraft:block/block', 'textures': {
        'planks': 'minecraft:block/oak_planks', 'log': 'minecraft:block/stripped_oak_log', 'log_top': 'minecraft:block/stripped_oak_log_top',
        'anvil': 'aof_industry:block/artificers_workbench_anvil_side', 'anvil_face': 'aof_industry:block/artificers_workbench_anvil_face', 'bricks': 'minecraft:block/bricks',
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
            # the anvil: feet, waist, body, the polished face, and the horn stepping down to its tip
            box([4, 12, 5], [12, 13, 11], all_('anvil', [0, 4, 8, 6], [0, 0, 8, 6])),
            box([6, 13, 6], [10, 15, 10], all_('anvil', [0, 2, 4, 4], [0, 0, 4, 4])),
            box([4, 15, 5], [12, 16, 11], all_('anvil', [0, 1, 8, 2], [0, 0, 8, 6])),
            box([3, 16, 5], [13, 17, 11], {**{d: F('anvil', [0, 0, 10, 1]) for d in SIDES},
                                           'up': F('anvil_face', [0, 0, 10, 6]), 'down': F('anvil', [0, 0, 10, 6])}),
            box([1, 16, 6], [3, 17, 10], {**{d: F('anvil', [0, 0, 2, 1]) for d in SIDES}, 'up': F('anvil_face', [0, 1, 2, 5]), 'down': F('anvil', [0, 0, 2, 4])}),
            box([0, 16.25, 7], [1, 16.85, 9], {**{d: F('anvil', [0, 0, 1, 1]) for d in SIDES}, 'up': F('anvil_face', [0, 2, 1, 4]), 'down': F('anvil', [0, 0, 1, 2])}),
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
