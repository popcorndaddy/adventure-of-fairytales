"""Stage II, Ch 4 art: the Ember Boiler and the Brass Heat Pipe, in the redesigned press's family (slate, light steel,
copper; tools/industry_art/stage1/press_art.py). Hand-drawn 16x16 grids; edges a darker shade of each material.
Writes textures, models and blockstates.

    python3 tools/industry_art/stage2/heat_art.py <assets/aof_industry>
"""
import json, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'stage1'))
from PIL import Image
from press_art import COPPER, STEEL, SLATE, BASE, grid

EMBER = {'g': (110, 30, 16), 'h': (190, 70, 26), 'i': (240, 136, 46), 'j': (255, 206, 110), 'k': (255, 240, 190)}
DARK = {'x': (26, 28, 34), 'y': (38, 42, 50)}

# the tank: riveted steel plates, a seam down the middle
TANK = """
4444444444444443
3333333333333332
3433333223333332
3333333223333332
3333333223333332
3333333223333332
3433333223333432
3333333223333332
3333333223333332
3333333223333332
3433333223333332
3333333223333332
3333333223333332
3333333223333432
3333333223333332
2222222222222221"""
# the fire-box door (16 x 9, drawn for a 7 x 4 door): a copper frame and hinges round a barred grille; unlit the grille
# is dark, lit it glows from the fire behind
DOOR = """
3444444444444443
4322222222222233
42xyxyxyxyxyxy23
42yxyxyxyxyxyx24
52xyxyxyxyxyxy25
42yxyxyxyxyxyx24
42xyxyxyxyxyxy23
4322222222222233
3222222222222221
................
................
................
................
................
................
................"""
DOOR_ON = DOOR.replace('x', 'h').replace('y', 'i').split('\n')
DOOR_ON[4] = DOOR_ON[4][:3] + 'jkjjkjjkjjk' + DOOR_ON[4][14:]
DOOR_ON[3] = DOOR_ON[3][:3] + 'ijiijiijiij' + DOOR_ON[3][14:]
DOOR_ON = '\n'.join(DOOR_ON)
# the pipe: copper tube with a darker seam and two rings; hot, a glowing line runs along the seam
PIPE = """
4444444444444443
3333333333333332
3333223333322332
3333333333333332
3333333333333332
2222222222222221
1111111111111110
3333333333333332
3333333333333332
3333333333333332
3333223333322332
3333333333333332
3333333333333332
2222222222222221
1111111111111110
0000000000000000"""
PIPE_HOT = PIPE.split('\n')
PIPE_HOT[5] = 'iiiiiiiiiiiiiiih'; PIPE_HOT[6] = 'kjjjjjjjjjjjjjji'; PIPE_HOT[13] = 'iiiiiiiiiiiiiiih'; PIPE_HOT[14] = 'kjjjjjjjjjjjjjji'
PIPE_HOT = '\n'.join(PIPE_HOT)

def g(rows, pal):
    pal = {**pal, **EMBER, **DARK}
    rows = rows.strip('\n').split('\n')
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((x, y), pal[ch] + (255,))
    return im

def box(fr, to, tex, faces=('north', 'south', 'east', 'west', 'up', 'down')):
    return {'from': fr, 'to': to, 'faces': {f: {'texture': '#' + (tex[f] if isinstance(tex, dict) else tex)} for f in faces}}

def boiler(door):
    T = {'base': 'press_base', 'trim': 'press_trim', 'beam': 'press_beam', 'tank': 'boiler_tank', 'door': door, 'post': 'press_post'}
    els = [
        box([0, 0, 0], [16, 2, 16], 'base'),
        box([0, 2, 0], [16, 2.5, 16], 'trim'),
        box([2, 2.5, 1], [14, 8, 15], 'beam'),                     # fire-box
        {'from': [4.5, 3.5, 0.5], 'to': [11.5, 7.5, 1], 'faces': {   # its door: the whole drawn door on the front
            'north': {'texture': '#door', 'uv': [0, 0, 16, 9]}, 'east': {'texture': '#trim'}, 'west': {'texture': '#trim'},
            'up': {'texture': '#trim'}, 'down': {'texture': '#trim'}}},
        box([2.5, 8, 2.5], [13.5, 15, 13.5], 'tank'),
        box([2.2, 8.5, 2.2], [13.8, 9.5, 13.8], 'trim'),            # copper bands round the tank
        box([2.2, 13.5, 2.2], [13.8, 14.5, 13.8], 'trim'),
        box([3.5, 15, 3.5], [12.5, 16, 12.5], 'beam'),              # lid
        box([9.5, 16, 9.5], [12.5, 20, 12.5], 'beam'),              # flue
        box([9, 19.5, 9], [13, 20.5, 13], 'trim'),                 # flue cap
        box([6, 10.5, 2.0], [10, 12.5, 2.5], 'post'),              # gauge plate on the front of the tank
    ]
    tex = {k: f'aof_industry:block/{v}' for k, v in T.items()}; tex['particle'] = 'aof_industry:block/boiler_tank'
    return {'parent': 'minecraft:block/block', 'textures': tex, 'elements': els}

def pipe_part(kind, hot):
    t = 'heat_pipe_hot' if hot else 'heat_pipe'
    tex = {'pipe': f'aof_industry:block/{t}', 'ring': 'aof_industry:block/press_trim', 'particle': f'aof_industry:block/{t}'}
    if kind == 'core':
        els = [box([5.5, 5.5, 5.5], [10.5, 10.5, 10.5], 'pipe')]
    else:                                                          # an arm towards north; blockstates turn it
        els = [box([6, 6, 0], [10, 10, 5.5], 'pipe', ('east', 'west', 'up', 'down')),
               box([5.5, 5.5, 0], [10.5, 10.5, 1], 'ring', ('north', 'east', 'west', 'up', 'down'))]
    return {'parent': 'minecraft:block/block', 'textures': tex, 'elements': els}

def write(A):
    d = f'{A}/textures/block'
    for name, rows, pal in (('boiler_tank', TANK, STEEL), ('boiler_door', DOOR, COPPER), ('boiler_door_on', DOOR_ON, COPPER),
                            ('heat_pipe', PIPE, COPPER), ('heat_pipe_hot', PIPE_HOT, COPPER)):
        g(rows, pal).save(f'{d}/{name}.png')
    w = lambda p, o: json.dump(o, open(f'{A}/{p}', 'w'), indent=2)
    w('models/block/ember_boiler.json', boiler('boiler_door'))
    w('models/block/ember_boiler_on.json', boiler('boiler_door_on'))
    w('models/item/ember_boiler.json', {'parent': 'aof_industry:block/ember_boiler'})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    v = {}
    for f, y in rot.items():
        for lit in ('false', 'true'):
            m = {'model': 'aof_industry:block/ember_boiler' + ('_on' if lit == 'true' else '')}
            if y: m['y'] = y
            v[f'facing={f},lit={lit}'] = m
    w('blockstates/ember_boiler.json', {'variants': v})
    for hot in (False, True):
        sfx = '_hot' if hot else ''
        w(f'models/block/brass_heat_pipe_core{sfx}.json', pipe_part('core', hot))
        w(f'models/block/brass_heat_pipe_arm{sfx}.json', pipe_part('arm', hot))
    # arm rotations: model faces north
    turn = {'north': {}, 'south': {'y': 180}, 'east': {'y': 90}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
    parts = []
    for hot in ('false', 'true'):
        sfx = '_hot' if hot == 'true' else ''
        parts.append({'when': {'hot': hot}, 'apply': {'model': f'aof_industry:block/brass_heat_pipe_core{sfx}'}})
        for side, r in turn.items():
            parts.append({'when': {side: 'true', 'hot': hot}, 'apply': {'model': f'aof_industry:block/brass_heat_pipe_arm{sfx}', 'uvlock': False, **r}})
    w('blockstates/brass_heat_pipe.json', {'multipart': parts})
    item = pipe_part('core', False)
    item['elements'] = [box([5.5, 5.5, 0], [10.5, 10.5, 16], 'pipe'), box([5, 5, 0], [11, 11, 1], 'ring'), box([5, 5, 15], [11, 11, 16], 'ring')]
    w('models/item/brass_heat_pipe.json', item)

if __name__ == '__main__':
    write(sys.argv[1])
