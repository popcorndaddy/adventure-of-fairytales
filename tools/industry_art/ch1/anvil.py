"""The Artificer's Anvil (owner, 19 Dec: drop the table; Minecraft's anvil shape, retextured with its own details so it
can't be confused with the vanilla one). Our own textures: forged dark iron, a polished grey face, brass bands and a brass
maker's plate, and a few hot coals in front that glow softly and brighter on the beat (owner, 19 Dec).
Usage: python3 anvil.py <assets/aof_industry dir>"""
import json, os, sys
from PIL import Image

IRON = {'K': (28, 29, 34), '1': (40, 41, 47), '2': (54, 56, 63), '3': (70, 72, 80), '4': (96, 98, 107), '5': (150, 152, 158),
        '6': (186, 188, 194)}
BRASS = {'p': (104, 62, 30), 'q': (152, 98, 40), 'r': (196, 138, 58), 's': (228, 182, 96), 't': (250, 224, 156)}
GLOW = {'g': (118, 38, 22), 'h': (196, 78, 30), 'i': (246, 146, 52), 'j': (255, 218, 120)}
P = {**IRON, **BRASS, **GLOW}

BODY = [  # forged iron: even, with faint hammer marks (the base, the step and the waist)
    "2222222222222222",
    "2232222223222222",
    "2222222222222322",
    "2222232222222222",
    "2322222222322222",
    "2222222232222222",
    "2222322222222232",
    "2222222222222222",
    "2322222322222222",
    "2222222222232222",
    "2222232222222222",
    "2222222222222222",
    "3333333333333333",
    "2222222222222222",
    "1111111111111111",
    "KKKKKKKKKKKKKKKK",
]
RIM = [  # the sides of the top block (16x6): a lit bevel, forged sides, a dark underside edge
    "5555555555555555",
    "4444444444444444",
    "3323333333332333",
    "3333333233333333",
    "2222222222222222",
    "1111111111111111",
]
TOP = [  # the striking face (10x16): polished grey, brighter down the middle
    "5555555555",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "5666666665",
    "4444444444",
]
BAND = [  # a brass band (16x6) around the top block, with rivets
    "tsssssssssssssst",
    "srrtrrrrrrrrtrrs",
    "rrrqrrrrrrrrqrrr",
    "rrrrrrrrrrrrrrrr",
    "qqqqqqqqqqqqqqqq",
    "pppppppppppppppp",
]
PLATE = [  # the maker's plate on the waist (4x3): an engraved gear
    "tssr",
    "sqrq",
    "rqqp",
]
COAL = [  # hot coals (4x4): black charcoal split by glowing cracks; they glow brighter on the beat in game
    "1gK1",
    "hiKg",
    "Kgih",
    "1Khg",
]

def grid(rows, w=16, h=16):
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((x, y), P[ch] + (255,))
    return im

def textures():
    return {'artificers_anvil_body': grid(BODY), 'artificers_anvil_rim': grid(RIM), 'artificers_anvil_top': grid(TOP),
            'artificers_anvil_band': grid(BAND), 'artificers_anvil_plate': grid(PLATE), 'artificers_anvil_coal': grid(COAL)}

def F(t, uv): return {'texture': '#' + t, 'uv': uv}
def box(fr, to, faces): return {'from': fr, 'to': to, 'faces': faces}
SIDES = ('north', 'south', 'east', 'west')

def model():
    ns = 'aof_industry:block/'
    return {'parent': 'minecraft:block/block', 'textures': {
        'body': ns + 'artificers_anvil_body', 'rim': ns + 'artificers_anvil_rim', 'top': ns + 'artificers_anvil_top',
        'band': ns + 'artificers_anvil_band', 'plate': ns + 'artificers_anvil_plate', 'coal': ns + 'artificers_anvil_coal',
        'particle': ns + 'artificers_anvil_body'},
        'elements': [
            # Minecraft's anvil shape
            box([2, 0, 2], [14, 4, 14], {**{d: F('body', [2, 12, 14, 16]) for d in SIDES}, 'up': F('body', [2, 2, 14, 14]), 'down': F('body', [2, 2, 14, 14])}),
            box([4, 4, 3], [12, 5, 13], {**{d: F('body', [4, 11, 12, 12]) for d in SIDES}, 'up': F('body', [4, 3, 12, 13])}),
            box([6, 5, 4], [10, 10, 12], {**{d: F('body', [4, 4, 12, 9]) for d in SIDES}}),
            box([3, 10, 0], [13, 16, 16], {'north': F('rim', [3, 0, 13, 6]), 'south': F('rim', [3, 0, 13, 6]),
                                           'east': F('rim', [0, 0, 16, 6]), 'west': F('rim', [0, 0, 16, 6]),
                                           'up': F('top', [0, 0, 10, 16]), 'down': F('body', [3, 0, 13, 16])}),
            # its own details: two brass bands round the top and the maker's plate
            box([2.9, 10.4, 2.5], [13.1, 15.6, 4.0], {d: F('band', [0, 0, 2, 5]) for d in ('east', 'west')}),
            box([2.9, 10.4, 12.0], [13.1, 15.6, 13.5], {d: F('band', [0, 0, 2, 5]) for d in ('east', 'west')}),
            box([2.9, 15.6, 2.5], [13.1, 16.1, 4.0], {'up': F('band', [0, 0, 10, 2]), **{d: F('band', [0, 4, 2, 5]) for d in ('east', 'west')}}),
            box([2.9, 15.6, 12.0], [13.1, 16.1, 13.5], {'up': F('band', [0, 0, 10, 2]), **{d: F('band', [0, 4, 2, 5]) for d in ('east', 'west')}}),
            box([6.5, 6, 3.95], [9.5, 9, 4], {'north': F('plate', [0, 0, 3, 3])}),
            # a few hot coals in front, on the anvil's foot and one fallen to the floor (they give a soft light)
            box([3.5, 4, 1.8], [5.5, 5.2, 3.6], {**{d: F('coal', [0, 0, 2, 1]) for d in SIDES}, 'up': F('coal', [0, 0, 2, 2])}),
            box([6.2, 4, 1.6], [7.6, 4.9, 3.0], {**{d: F('coal', [0, 0, 2, 1]) for d in SIDES}, 'up': F('coal', [0, 0, 2, 2])}),
            box([10, 4, 1.9], [11.8, 5.3, 3.5], {**{d: F('coal', [0, 0, 2, 1]) for d in SIDES}, 'up': F('coal', [0, 0, 2, 2])}),
            box([8.2, 0, 0.3], [9.8, 1.1, 1.8], {**{d: F('coal', [0, 0, 2, 1]) for d in SIDES}, 'up': F('coal', [0, 0, 2, 2])}),
        ]}

if __name__ == '__main__':
    root = sys.argv[1]
    for k, im in textures().items(): im.save(os.path.join(root, 'textures', 'block', k + '.png'))
    json.dump(model(), open(os.path.join(root, 'models', 'block', 'artificers_anvil.json'), 'w'), indent=2)
    print('ok')
