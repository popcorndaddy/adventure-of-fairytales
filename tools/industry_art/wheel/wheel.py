"""The Water Wheel: every face drawn by hand as a pixel grid (docs/art/style-guide.md), then the model built from them.

  python3 tools/industry_art/wheel/wheel.py <assets/aof_industry folder>

Two octagon rims of lapped timbers that fill one block, a boarded drum between them, 8 paddles standing on the drum and
reaching 2 px past the rims into the water, an iron hub with a copper cap (the Hand Crank's family). Signature:
river-worn. The paddles go dark and wet towards their tips, and the copper straps have started to turn green. Drawn facing north. water_wheel_wheel turns; water_wheel is the trestle it stands on
(water_wheel_deep when there's water below).
"""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from hand import model, pack, part, quarter, save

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
 # trestle: oak legs on a foot beam, an iron bearing with a copper ring; wet posts down to the stream bed
 'leg':      ["fd", "ec", "ed", "fd", "ec", "dc"],
 'leg_s':    ["dc", "cb", "cc", "db", "cb", "cb"],
 'beam':     ["egfefgfefefe", "cdcdccdcddcb"],
 'beam_t':   ["fgffgffefgfe", "deeededeedde"],
 'beam_e':   ["ec", "cb"],
 'bearing':  ["45543", "4qpo2", "4p0n2", "3onm1", "32211"],
 'bearing_u':["55443", "43332"],
 'bearing_s':["54", "43", "43", "32", "21"],
 'deep':     ["dc", "cb", "kj", "lj", "kj", "ki", "lj", "kj", "ji", "kj", "ki", "jh", "kj", "ji", "ji", "ih"],
}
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

TURNED = {'hub_side', 'hub_sideb'}
def trestle(deep):
    """An A-frame at each end of the axle; with water below, posts carry on down to the stream bed."""
    els = []
    for z in (0, 14):
        for a in (22.5, -22.5):
            els.append((part([7, -0.5, z + .25], [9, 5.5, z + 1.75], north='leg', south='leg', east='leg_s', west='leg_s'), a))
        els.append((part([2, 0, z], [14, 2, z + 2], north='beam', south='beam', up='beam_t', down='beam_t', east='beam_e', west='beam_e'), 0))
        els.append((part([5.5, 5.5, z], [10.5, 10.5, z + 2], north='bearing', south='bearing', up='bearing_u', down='bearing_u', east='bearing_s', west='bearing_s'), 0))
        if deep:
            for x in (3, 11): els.append((part([x, -16, abs(z - .5)], [x + 2, 0, abs(z - .5) + 2], north='deep', south='deep', east='deep', west='deep'), 0))
    return els

def write(A):
    im, at = pack(G); im.save(f'{A}/textures/block/water_wheel.png')
    M = lambda els, **k: model([(e, 45 if d is True else d or 0) for e, d in els], at, 'aof_industry:block/water_wheel', 'minecraft:block/spruce_planks', turned=TURNED, **k)
    save(f'{A}/models/block/water_wheel_wheel.json', M(wheel()))
    save(f'{A}/models/block/water_wheel.json', M(trestle(False))); save(f'{A}/models/block/water_wheel_deep.json', M(trestle(True)))
    save(f'{A}/models/item/water_wheel.json', M(wheel() + trestle(False), display={'gui': {'rotation': [20, 150, 0], 'translation': [0, 0, 0], 'scale': [.58] * 3}}))
    save(f'{A}/blockstates/water_wheel.json', {'variants': {f'deep={str(deep).lower()},facing={d}': {'model': 'aof_industry:block/water_wheel' + ('_deep' if deep else ''), **({'y': y} if y else {})}
         for deep in (False, True) for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
if __name__ == '__main__': write(sys.argv[1])
