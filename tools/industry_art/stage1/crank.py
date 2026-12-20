"""The Hand Crank (redesign v2, Ch 3): its block models (the fixed mounting plate and hub; the turning arm and handle),
blockstate and item model, in the press's textures.

    python3 tools/industry_art/stage1/crank.py <assets/aof_industry>
"""
import json, os, sys

# The crank uses the press's own textures (tools/industry_art/stage1/press_art.py): copper arm, steel hub, wooden
# handle; it sits on top of the press (owner, 19 Dec 22:09) and turns flat around the screw.
def box(fr, to, tex):
    return {'from': fr, 'to': to, 'faces': {f: {'texture': '#' + tex} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}

# Models face north: the crank sticks out towards -z from the block behind it (at +z). On top of the press (facing up)
# the arm lies flat and the handle stands up, like the lever in the owner's concept.
PLATE = box([5.5, 5.5, 15.25], [10.5, 10.5, 16], 'beam')
HUB = box([6.75, 6.75, 13.5], [9.25, 9.25, 15.25], 'post')
ARM = box([7, 7, 12.5], [9, 14.5, 13.5], 'trim')
HANDLE = box([7, 12.5, 9], [9, 14.5, 12.5], 'wood')

def model(elements):
    t = {k: f'aof_industry:block/press_{k}' for k in ('beam', 'post', 'trim', 'wood')}
    t['particle'] = 'aof_industry:block/press_wood'
    return {'parent': 'minecraft:block/block', 'textures': t, 'elements': elements}

def write(assets):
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
