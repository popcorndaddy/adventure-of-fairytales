"""The Hand Crank (redesign v2, Ch 3): one 16x16 texture drawn by hand as a pixel grid, its block models (the fixed
mounting plate and hub; the turning arm and handle), blockstate and item model. Colours from the anvil's iron and brass
(tools/industry_art/ch1/anvil.py) and a worn oak handle. Edges are each material's darkest shade, never black.

    python3 tools/industry_art/stage1/crank.py <assets/aof_industry>
"""
import json, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'ch1'))
from PIL import Image
from anvil import IRON, BRASS

OAK = {'a': (62, 40, 22), 'b': (96, 64, 36), 'c': (128, 88, 50), 'd': (158, 114, 68), 'e': (186, 140, 88)}
P = {**IRON, **BRASS, **OAK}

# rows 0-5: the mounting plate (6x6, rivets in the corners); rows 0-3 at x 8-11: the hub face; rows 6-7: the arm;
# rows 8-15: the handle's grain (4 wide), its end cap at x 12-15
GRID = [
    "234443..tssr....",
    "3t55t3..srrq....",
    "455554..rqqp....",
    "455554..qppp....",
    "3t55t3..........",
    "234443..........",
    "45555554........",
    "23333332........",
    "bdcb........cdcb",
    "bdcb........deec",
    "bccb........dedc",
    "adcb........bccb",
    "bdcb............",
    "bccb............",
    "adbb............",
    "bdcb............",
]

def texture():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(GRID):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), P[ch] + (255,))
    return im

T = '#crank'
def F(uv, rot=0):
    f = {'texture': T, 'uv': uv}
    if rot: f['rotation'] = rot
    return f
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
def all6(uv_front, uv_side): return {'north': F(uv_front), 'south': F(uv_front), 'east': F(uv_side), 'west': F(uv_side), 'up': F(uv_side), 'down': F(uv_side)}

# Models face north: the crank sticks out towards -z from a machine behind it (at +z).
PLATE = box([5, 5, 15], [11, 11, 16], all6([0, 0, 6, 6], [0, 0, 6, 1]))
HUB = box([6.5, 6.5, 12.5], [9.5, 9.5, 15], all6([8, 0, 11, 3], [8, 2, 11, 4]))
ARM = box([7, 7, 11.5], [9, 15, 12.5], {'north': F([0, 6, 8, 8], 90), 'south': F([0, 6, 8, 8], 90), 'east': F([0, 7, 8, 8], 90),
                                        'west': F([0, 7, 8, 8], 90), 'up': F([0, 6, 2, 7]), 'down': F([0, 6, 2, 7])})
HANDLE = box([7, 13, 6.5], [9, 15, 11.5], {'north': F([12, 8, 14, 10]), 'south': F([12, 8, 14, 10]), 'east': F([0, 8, 2, 13], 90),
                                           'west': F([0, 8, 2, 13], 90), 'up': F([0, 8, 2, 13]), 'down': F([0, 8, 2, 13])})

def model(elements, particle=True):
    return {'parent': 'minecraft:block/block', 'textures': {'crank': 'aof_industry:block/hand_crank', 'particle': 'aof_industry:block/hand_crank'},
            'elements': elements}

def write(assets):
    os.makedirs(f'{assets}/textures/block', exist_ok=True)
    texture().save(f'{assets}/textures/block/hand_crank.png')
    json.dump(model([PLATE, HUB]), open(f'{assets}/models/block/hand_crank.json', 'w'), indent=2)
    json.dump(model([ARM, HANDLE]), open(f'{assets}/models/block/hand_crank_arm.json', 'w'), indent=2)
    item = model([PLATE, HUB, ARM, HANDLE])
    item['display'] = {'gui': {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [1.1, 1.1, 1.1]},
                       'fixed': {'rotation': [0, 180, 0], 'scale': [1, 1, 1]}}
    json.dump(item, open(f'{assets}/models/item/hand_crank.json', 'w'), indent=2)
    rot = {'north': {}, 'south': {'y': 180}, 'east': {'y': 90}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    json.dump({'variants': {f'facing={k}': {'model': 'aof_industry:block/hand_crank', **v} for k, v in rot.items()}},
              open(f'{assets}/blockstates/hand_crank.json', 'w'), indent=2)

if __name__ == '__main__':
    write(sys.argv[1])
