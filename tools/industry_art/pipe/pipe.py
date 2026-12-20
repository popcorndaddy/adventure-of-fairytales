"""The Item Pipe, drawn by hand:  python3 pipe.py <assets/aof_industry folder> [bronze|iron|oak]

Clear glass held in worn rails, with a bolted collar where two pipes meet, so you can see what's moving. Its ends show their
mode twice over, by shape and by colour (owner, 20 Dec): Output opens into a wide mouth behind an ochre band, Import narrows
to a spout behind a blue band. The glass is an even tint with no marks (owner, 20 Dec: the white dots were "an eye sore").
Parts are drawn for the north side; the block state turns them."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from hand import PAL, model, pack, part, save

# the pipe's own metal, darkest first (a-f), its wear (x, y) and the collar (1-5)
IRONWORK = {'0': (22, 20, 20), '1': (36, 33, 33), '2': (56, 51, 49), '3': (80, 73, 69), '4': (106, 98, 92), '5': (136, 127, 118)}
SETS = {
    # aged bronze: brown and dull, going green in the corners
    'bronze': {'a': (46, 35, 25), 'b': (70, 53, 36), 'c': (94, 73, 48), 'd': (119, 95, 63), 'e': (145, 119, 82), 'f': (172, 147, 106),
               'x': (72, 90, 70), 'y': (96, 116, 88), **IRONWORK},
    # weathered iron: dark grey with rust
    'iron': {'a': (34, 32, 33), 'b': (52, 49, 49), 'c': (72, 68, 66), 'd': (94, 89, 85), 'e': (118, 112, 106), 'f': (146, 139, 131),
             'x': (100, 58, 38), 'y': (128, 78, 48), **IRONWORK},
    # dark oak rails in iron collars
    'oak': {'a': (43, 29, 20), 'b': (62, 42, 27), 'c': (82, 57, 36), 'd': (103, 73, 46), 'e': (124, 90, 58), 'f': (146, 110, 74),
            'x': (52, 35, 24), 'y': (94, 66, 42), **IRONWORK},
}
G = {
 'rail6': ["edfcxd"], 'rail6v': ["e", "d", "e", "c", "x", "d"], 'rail5': ["dedcx"], 'rail5v': ["d", "e", "c", "d", "x"],
 'rail1': ["d"], 'rail4': ["decd"], 'rail4v': ["d", "e", "c", "d"], 'rail2': ["dc"], 'rail2v': ["d", "c"],
 'glass':   ["ggggg", "ggggg", "ggggg", "ggggg", "ggggg"],
 'cap4':    ["fedc", "eyxb", "dxcb", "cbba"],
 # the collar between pipes: an iron ring with a bolt in each corner
 'col_f':   ["54444443", "45......32"[:1] + "5" + "....".replace('.', '.') + "32", "4......2", "4......2", "4......2", "3......2", "34....21", "32222221"],
 'col_s':   ["54434443"], 'col_v': ["5", "4", "4", "3", "4", "3", "3", "2"],
 # bands: paint over iron, chipped at the edges
 'out_f':   ["JIIIHIIIIH", "IIHIIIHIIH", "I222222221", "I2......1H", "H2......1H", "I2......1G", "I2......1H", "I2......1G", "IHHIHHHGHG", "HHGHHGGGGG"],
 'out_s':   ["JIIIHIIIIH", "IIHIIIHI3H", "H3HHGHHGGG"], 'out_v': ["JIH", "IIH", "IHG", "I3H", "HIG", "IIH", "IHG", "IIG", "HHG", "HGG"],
 'in_f':    ["NMMMLMML", "M......L", "M......L", "L......K", "M......L", "M......K", "L......K", "LLKLLKKK"],
 'in_s':    ["NMMMLMM3", "LLKLLLKK"], 'in_v': ["NL", "ML", "MK", "LL", "MK", "ML", "M3", "LK"],
 # the wide mouth: iron, its lip against the container
 'lip_f':   ["555445444443", "544333433332", "543222222321", "432111111221", "432100001221", "532100001221", "432100001221", "432100001221", "432111111221", "432222222211", "332222322211", "322211221111"],
 'lip_s':   ["554445444443", "433323332221"], 'lip_v': ["54", "43", "43", "53", "42", "42", "43", "42", "32", "32", "21", "21"],
 # the narrow spout, with an iron ring at the tip
 'tip_f':   ["5443", "4112", "4112", "3221"], 'tip_s': ["5443"], 'tip_v': ["5", "4", "3", "2"],
 'noz_s':   ["fedc", "xcbb"], 'noz_v': ["fc", "eb", "dx", "cb"],
}
G['col_f'][1] = "45....32"

def core():
    """The middle: 12 rails round a glass cube."""
    e = []
    for x in (5, 10):
        for y in (5, 10): e.append(part([x, y, 5], [x + 1, y + 1, 11], north='rail1', south='rail1', east='rail6', west='rail6', up='rail6v', down='rail6v'))
        for z in (5, 10): e.append(part([x, 6, z], [x + 1, 10, z + 1], north='rail4v', south='rail4v', east='rail4v', west='rail4v'))
    for y in (5, 10):
        for z in (5, 10): e.append(part([6, y, z], [10, y + 1, z + 1], north='rail4', south='rail4', up='rail4', down='rail4'))
    return e
def arm():
    e = []
    for x in (5, 10):
        for y in (5, 10): e.append(part([x, y, 1], [x + 1, y + 1, 5], east='rail4', west='rail4', up='rail4v', down='rail4v'))
    return e + [part([4, 4, 0], [12, 12, 1], north='col_f', south='col_f', up='col_s', down='col_s', east='col_v', west='col_v')]
def pane(): return [part([6, 6, 5.4], [10, 10, 5.4], north='glass', south='glass')]                   # where nothing joins
def panes(z0):
    """The glass of an arm, a single sheet each side."""
    return [part([x, 6, z0], [x, 10, 5], east='glass', west='glass') for x in (5.4, 10.6)] + [part([6, y, z0], [10, y, 5], up='glass', down='glass') for y in (5.4, 10.6)]
def band(k, a, z): return part([a, a, z], [16 - a, 16 - a, 5], north=k + '_f', south=k + '_f', east=k + '_v', west=k + '_v', up=k + '_s', down=k + '_s')
def output():
    return [band('out', 3, 2), part([2, 2, 0], [14, 14, 2], north='lip_f', south='lip_f', up='lip_s', down='lip_s', east='lip_v', west='lip_v')]
def imp():
    return [band('in', 4, 3), part([6, 6, 1], [10, 10, 3], up='noz_s', down='noz_s', east='noz_v', west='noz_v', north='cap4'),
            part([6, 6, 0], [10, 10, 1], north='tip_f', south='tip_f', up='tip_s', down='tip_s', east='tip_v', west='tip_v')]

TURN = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
def write(A, metal='bronze'):
    im, at = pack(G, pal={**PAL, **SETS[metal], 'g': (150, 176, 176, 46)}); im.save(f'{A}/textures/block/item_pipe.png')
    M = lambda els, render='cutout', **k: model([(e, 0) for e in els], at, 'aof_industry:block/item_pipe', 'minecraft:block/iron_bars', render=render, **k)
    for n, els in (('core', core()), ('arm', arm()), ('output', output()), ('import', imp())): save(f'{A}/models/block/item_pipe_{n}.json', M(els))
    save(f'{A}/models/block/item_pipe_shut.json', M(pane(), 'translucent')); save(f'{A}/models/block/item_pipe_glass.json', M(panes(1), 'translucent'))
    # the item: a straight piece with one mouth of each kind
    flip = lambda p: ([16 - p[1][0], p[0][1], 16 - p[1][2]], [16 - p[0][0], p[1][1], 16 - p[0][2]], {{'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}.get(f, f): v for f, v in p[2].items()})
    save(f'{A}/models/item/item_pipe.json', M(core() + output() + [flip(p) for p in imp()]))
    parts = [{'apply': {'model': 'aof_industry:block/item_pipe_core'}}]
    for d, t in TURN.items():
        for link, models in (('none', ['shut']), ('pipe', ['arm', 'glass']), ('import', ['import']), ('output', ['output'])):
            for m in models: parts.append({'when': {d: link}, 'apply': {'model': f'aof_industry:block/item_pipe_{m}', **t}})
    save(f'{A}/blockstates/item_pipe.json', {'multipart': parts})
if __name__ == '__main__': write(*sys.argv[1:])
