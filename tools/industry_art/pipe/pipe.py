"""The Item Pipe, drawn by hand:  python3 pipe.py <assets/aof_industry folder>

A glass tube held in a cage of copper rails, so you can see what's moving. Its ends show their mode twice over, by shape and
by colour (owner, 20 Dec): Output opens into a wide iron mouth behind an orange band, Import narrows to a spout behind a
blue band. Parts are drawn for the north side; the block state turns them."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from hand import model, pack, part, save

G = {
 'rail6':   ["qpopon"], 'rail6v': ["q", "p", "o", "p", "o", "n"], 'rail5': ["popon"], 'rail5v': ["p", "o", "p", "o", "n"], 'rail1': ["o"], 'joint': ["q"],
 'rail4':   ["popo"], 'rail4v': ["p", "o", "p", "o"], 'rail2': ["po"], 'rail2v': ["p", "o"],
 'pane4':   ["w...", ".v..", "..u.", "...."],                                   # the window in the middle of a pipe
 'pane_n':  ["..v..", ".v...", "v....", "....."], 'pane_nv': ["..v.", ".v..", "v...", "....", "...."],
 'cap4':    ["porn", "omno", "nmmr", "snon"],                                   # a copper plate where nothing joins
 # bands
 'out_f':   ["JJJIIIIIIH", "JIIIIIIIHH", "J2......1H", "I2......1H", "I2......1H", "I2......1H", "I2......1G", "I2......1G", "IHHHHHHHGG", "HHHHGGGGGG"],
 'out_s':   ["JJIIIIIIIH", "IIHIIHIIHH", "HHHHHGGGGG"], 'out_v': ["JJH", "JIH", "IHH", "IIH", "IIG", "IHG", "IIG", "HHG", "HHG", "HGG"],
 'in_f':    ["NNMMMMLL", "N......L", "M......L", "M......L", "M......L", "M......K", "L......K", "LLLKKKKK"],
 'in_s':    ["NNMMMMLL", "LLLLLKKK"], 'in_v': ["NL", "ML", "ML", "ML", "MK", "LK", "LK", "KK"],
 # the wide mouth: an iron funnel, its lip against the container
 'lip_f':   ["555544444433", "543333333321", "543222222321", "53211111122 1".replace(' ', '')[:12], "432100001221", "432100001221", "432100001221", "432100001221", "432111111221", "432222222221", "422222222211", "321111111110"],
 'lip_s':   ["655545544443", "433323322221"], 'lip_v': ["64", "53", "53", "43", "52", "42", "42", "42", "32", "32", "21", "10"],
 # the narrow spout: a copper nozzle with an iron ring at the tip
 'tip_f':   ["5443", "4002", "4002", "3211"], 'tip_s': ["5443"], 'tip_v': ["5", "4", "3", "2"],
 'noz_s':   ["qppo", "nnmm"], 'noz_v': ["qn", "pn", "pm", "om"],
}
G['lip_f'][3] = "532111111221"
for k in ('joint',): G.pop(k)

def core():
    """The middle: 12 copper rails round a glass cube."""
    e = []
    for x in (5, 10):
        for y in (5, 10): e.append(part([x, y, 5], [x + 1, y + 1, 11], north='rail1', south='rail1', east='rail6', west='rail6', up='rail6v', down='rail6v'))
        for z in (5, 10): e.append(part([x, 6, z], [x + 1, 10, z + 1], north='rail4v', south='rail4v', east='rail4v', west='rail4v'))
    for y in (5, 10):
        for z in (5, 10): e.append(part([6, y, z], [10, y + 1, z + 1], north='rail4', south='rail4', up='rail4', down='rail4'))
    return e
def shut():
    """Side with nothing joined: its window."""
    return [part([6, 6, 5.25], [10, 10, 5.75], north='pane4', south='pane4')]
def arm(z0):
    """Rails and panes from the middle out to z0."""
    n = 5 - z0; r, v = {5: ('rail5', 'rail5v'), 2: ('rail2', 'rail2v')}[n]; e = []
    for x in (5, 10):
        for y in (5, 10): e.append(part([x, y, z0], [x + 1, y + 1, 5], north='rail1', east=r, west=r, up=v, down=v))
    if n == 5:
        for x in (5.25, 10.25): e.append(part([x, 6, z0], [x + .5, 10, 5], east='pane_n', west='pane_n'))
        for y in (5.25, 10.25): e.append(part([6, y, z0], [10, y + .5, 5], up='pane_nv', down='pane_nv'))
    return e
def band(k, a=4, z=3): return part([a, a, z], [16 - a, 16 - a, 5], north=k + '_f', south=k + '_f', east=k + '_s', west=k + '_s', up=k + '_s', down=k + '_s')
def vband(k, *at):      # sides are drawn upright
    fr, to, f = band(k, *at); f['east'] = (k + '_v', 0); f['west'] = (k + '_v', 0); return fr, to, f
def output():
    return [vband('out', 3, 2),
            part([2, 2, 0], [14, 14, 2], north='lip_f', south='lip_f', up='lip_s', down='lip_s', east='lip_v', west='lip_v')]
def imp():
    return [vband('in'),
            part([6, 6, 1], [10, 10, 3], up='noz_s', down='noz_s', east='noz_v', west='noz_v', north='cap4'),
            part([6, 6, 0], [10, 10, 1], north='tip_f', south='tip_f', up='tip_s', down='tip_s', east='tip_v', west='tip_v')]

TURN = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
def write(A):
    im, at = pack(G); im.save(f'{A}/textures/block/item_pipe.png')
    M = lambda els, **k: model([(e, 0) for e in els], at, 'aof_industry:block/item_pipe', 'minecraft:block/copper_block', cutout=True, **k)
    for n, els in (('core', core()), ('shut', shut()), ('arm', arm(0)), ('output', output()), ('import', imp())): save(f'{A}/models/block/item_pipe_{n}.json', M(els))
    # the item: a straight piece with one mouth of each kind
    flip = lambda p: ([16 - p[1][0], p[0][1], 16 - p[1][2]], [16 - p[0][0], p[1][1], 16 - p[0][2]], {{'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}.get(f, f): v for f, v in p[2].items()})
    save(f'{A}/models/item/item_pipe.json', M(core() + output() + [flip(p) for p in imp()] + shut_sides()))
    parts = [{'apply': {'model': 'aof_industry:block/item_pipe_core'}}]
    for d, t in TURN.items():
        for link, m in (('none', 'shut'), ('pipe', 'arm'), ('import', 'import'), ('output', 'output')):
            parts.append({'when': {d: link}, 'apply': {'model': f'aof_industry:block/item_pipe_{m}', **t}})
    save(f'{A}/blockstates/item_pipe.json', {'multipart': parts})
def shut_sides():
    return [part([5.25, 6, 6], [5.75, 10, 10], east='pane4', west='pane4'), part([10.25, 6, 6], [10.75, 10, 10], east='pane4', west='pane4'),
            part([6, 10.25, 6], [10, 10.75, 10], up='pane4', down='pane4'), part([6, 5.25, 6], [10, 5.75, 10], up='pane4', down='pane4')]
if __name__ == '__main__': write(sys.argv[1])
