"""The Water Wheel: every face drawn by hand as a pixel grid (docs/art/style-guide.md), then the model built from them.

  python3 tools/industry_art/wheel/wheel.py <assets/aof_industry folder>

Two octagon rims of lapped timbers that fill one block, a boarded drum between them, 8 paddles standing on the drum and
reaching 2 px past the rims into the water, an iron hub with a copper cap (the Hand Crank's family). Signature:
river-worn. The paddles go dark and wet towards their tips, and the copper straps have started to turn green. Drawn facing north. water_wheel_wheel turns; water_wheel is the still bracket.
"""
import json, os, sys
from PIL import Image

PAL = {  # one letter per tone, darkest first
    # dry timber (the Sorting Crate's warm oak, with deeper shadows)
    'a': (64, 41, 29), 'b': (90, 58, 36), 'c': (116, 78, 46), 'd': (142, 100, 60), 'e': (168, 122, 72), 'f': (192, 148, 92), 'g': (214, 174, 116),
    # wet timber
    'h': (44, 36, 36), 'i': (60, 48, 44), 'j': (80, 63, 54), 'k': (102, 81, 65), 'l': (126, 103, 82),
    # copper, then its green patina
    'm': (92, 46, 34), 'n': (134, 70, 44), 'o': (172, 98, 58), 'p': (204, 132, 80), 'q': (240, 190, 140),
    'r': (54, 98, 88), 's': (82, 138, 118), 't': (132, 182, 154),
    # iron
    '0': (30, 33, 43), '1': (46, 51, 64), '2': (66, 73, 88), '3': (90, 99, 115), '4': (120, 131, 146), '5': (158, 169, 182), '6': (208, 217, 225),
}
G = {
 # rim timber seen from in front, outer edge on top; a bolted copper strap at each end holds the lapped joint
 'rim': ["qfgfgfp", "oeddeds"],
 'rim_b': ["edeeed", "cdccdc"],
 'rim_out': ["pfgffgs", "oeffefp"],
 'rim_outb': ["deeded"],
 'rim_in': ["ncbccbn", "nbccbbn"],
 'rim_inb': ["bccbcb"],
 'rim_end':  ["ed", "cb"],
 'rim_endb': ["d", "b"],
 # paddles, outer end on top: wet boards, dry at the foot (two boards side by side, seam down the middle)
 'paddle1': ["lklkkl", "kjkijk", "kkjikj", "dedced"],
 'paddle2': ["klklkk", "jkjijj", "jkkijk", "eddcdd"],
 'tip': ["l", "k", "l", "k", "l", "k"],
 'edge': ["l", "k", "j", "c"],
 'foot': ["b", "a", "b", "b", "a", "b"],
 # the drum's boards, seen from outside and inside
 'drum':     ["dcdde", "cbccd", "bbabc", "cbccd"],
 'drum_in':  ["babba", "aabab", "babba", "ababb"],
 # spokes, outer end on top
 'spoke':    ["cb", "ec", "fd", "ed"],
 'spoke_s':  ["b", "c", "c", "b"],
 # hub: an iron drum with copper rivets, banded along its length
 'hub':      ["45443", "4q33n", "43232", "3o3n1", "32110"],
 'hub_side': ["4pn554pn4", "3nm443nm3", "2nm332nm2", "2nm221nm2", "1mm111mm1"],
 'hub_b': ["44333", "43223", "33223", "32233", "33322"],
 'hub_sideb': ["44554444", "33443333", "32333322", "22222221", "11111110"],
 'cap':      ["qpo", "ptn", "onm"],
 'cap_s':    ["pon"],
 'cap_v':    ["q", "p", "n"],
 # bracket: the plate on the machine and the axle housing
 'plate':    ["45555443", "4q3333n2", "43222232", "43211232", "43211232", "43222232", "3o3333m1", "32222110"],
 'plate_e':  ["54433221"],
 'plate_v':  ["5", "4", "4", "3", "3", "2", "2", "1"],
 'house':    ["qppn", "pmmn", "omnn", "nnmm"],
 'house_h':  ["pppo", "onnm"],
 'house_v':  ["qp", "po", "on", "nm"],
}
for k, g in G.items(): assert len({len(r) for r in g}) == 1, k

SHEET = 64
def pack():
    im = Image.new('RGBA', (SHEET, SHEET), (0, 0, 0, 0)); at = {}; x = y = h = 0
    for k in sorted(G, key=lambda k: (-len(G[k]), k)):
        g = G[k]; w = len(g[0])
        if x + w > SHEET: x = 0; y += h + 1; h = 0
        for j, r in enumerate(g):
            for i, c in enumerate(r): im.putpixel((x + i, y + j), PAL[c] + (255,))
        at[k] = [v * 16 / SHEET for v in (x, y, x + w, y + len(g))]; x += w + 1; h = max(h, len(g))
    assert y + h <= SHEET
    return im, at

# ---- geometry. Parts are written for the 12 o'clock position, then turned in quarter turns (boxes) and 45s (rotation).
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'zview'))
from zview import corners, rot_z

NORMAL = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
def near(a, b): return all(abs(x - y) < 1e-6 for x, y in zip(a, b))

def quarter(el, k):
    """The same element k quarter turns clockwise (seen from in front, the north), its pixels turning with it."""
    if k % 4 == 0: return el
    fr, to, faces = el; turn = rot_z(90 * k)
    p, q = turn(fr), turn(to)
    lo = [round(min(a, b), 4) for a, b in zip(p, q)]; hi = [round(max(a, b), 4) for a, b in zip(p, q)]
    out = {}
    for f, (tex, rot) in faces.items():
        n = rot_z(90 * k, 0, 0)(NORMAL[f])
        nf = next(g for g, v in NORMAL.items() if near(v, n))
        tl, tr, bl = (turn(c) for c in corners(f, fr, to))
        TL, TR, BL = corners(nf, lo, hi); BR = tuple(TR[i] + BL[i] - TL[i] for i in range(3))
        add = next(a for a, (c0, c1) in {0: (TL, TR), 90: (TR, BR), 180: (BR, BL), 270: (BL, TL)}.items() if near(c0, tl) and near(c1, tr))
        out[nf] = (tex, (rot + add) % 360)
    return lo, hi, out

def part(fr, to, **faces): return fr, to, {f: (t, 0) for f, t in faces.items()}

def wheel():
    els = []                                                         # (element, turned a further 45)
    rim = lambda z0, z1: part([4.5, 14, z0], [11.5, 16, z1], north='rim', south='rim', up='rim_out', down='rim_in', east='rim_end', west='rim_end')
    rimb = lambda z0, z1: part([5, 14, z0], [11, 16, z1], north='rim_b', south='rim_b', up='rim_outb', down='rim_inb', east='rim_endb', west='rim_endb')
    spoke = lambda z: part([7, 10, z], [9, 14, z + 1], north='spoke', south='spoke', east='spoke_s', west='spoke_s')
    for k in range(4):
        for z in (4, 10): els.append((quarter(rim(z, z + 2), k), False)); els.append((quarter(rimb(z + .5, z + 1.5), k), True))
        for z in (4.5, 10.5): els.append((quarter(spoke(z), k), False))
        for diag in (False, True):
            p = 'paddle1' if (k + diag) % 2 == 0 else 'paddle2'
            pad = part([7.5, 14, 5], [8.5, 18, 11], east=p, west=p, up='tip', north='edge', south='edge')
            els.append((quarter(pad, k), diag))
            els.append((quarter(part([5.5, 13, 6], [10.5, 14, 10], up='drum', down='drum_in'), k), diag))
    els.append((part([5.5, 5.5, 3.5], [10.5, 10.5, 12.5], north='hub', south='hub', east='hub_side', west='hub_side', up='hub_side', down='hub_side'), False))
    els.append((part([5.5, 5.5, 4], [10.5, 10.5, 12], north='hub_b', south='hub_b', east='hub_sideb', west='hub_sideb', up='hub_sideb', down='hub_sideb'), True))
    els.append((part([6.5, 6.5, 2.5], [9.5, 9.5, 3.5], north='cap', up='cap_s', down='cap_s', east='cap_v', west='cap_v'), False))
    return els

TURNED = {'hub_side', 'hub_sideb'}                                   # drawn lengthways: turned a quarter on the top and bottom
def bracket():
    return [(part([4, 4, 15], [12, 12, 16], north='plate', south='plate', up='plate_e', down='plate_e', east='plate_v', west='plate_v'), False),
            (part([6, 6, 12.5], [10, 10, 15], north='house', up='house_h', down='house_h', east='house_v', west='house_v'), False)]

def model(els, at, display=None, parent='minecraft:block/block'):
    out = []
    for (fr, to, faces), diag in els:
        e = {'from': fr, 'to': to}
        if diag: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'z', 'angle': 45}
        e['faces'] = {}
        for f, (t, r) in faces.items():
            if t in TURNED and f in ('up', 'down'): r = (r + 90) % 360
            e['faces'][f] = {'texture': '#s', 'uv': at[t], **({'rotation': r} if r else {})}
        out.append(e)
    m = {'parent': parent, 'textures': {'s': 'aof_industry:block/water_wheel', 'particle': 'minecraft:block/spruce_planks'}, 'elements': out}
    if display: m['display'] = display
    return m

def write(A):
    im, at = pack(); im.save(f'{A}/textures/block/water_wheel.png')
    def w(p, d): json.dump(d, open(f'{A}/{p}', 'w'), separators=(',', ':'))
    w('models/block/water_wheel_wheel.json', model(wheel(), at)); w('models/block/water_wheel.json', model(bracket(), at))
    s = 0.52
    w('models/item/water_wheel.json', model(wheel() + bracket(), at, {'gui': {'rotation': [20, 150, 0], 'translation': [0, 0, 0], 'scale': [s + .06] * 3}}))
    w('blockstates/water_wheel.json', {'variants': {f'facing={d}': {'model': 'aof_industry:block/water_wheel', **({'y': y} if y else {})}
                                                    for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
if __name__ == '__main__': write(sys.argv[1])
