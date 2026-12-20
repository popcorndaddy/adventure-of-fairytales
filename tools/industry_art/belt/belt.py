"""The Drive Belt, its pulley and arm, and the Belt Post, drawn by hand:  python3 belt.py <assets/aof_industry folder>"""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from hand import PAL, model, pack, part, save
from PIL import Image

G = {
 # pulley: a turned oak drum between two iron-rimmed cheeks with cut corners, a copper axle end
 'cheek':    ["5544433", "5fedcc2", "4e4p3c2", "4dpqoc2", "4c3o2b1", "3bbbaa1", "2221110"],
 'cheek_o':  ["54433", "43322"],
 'rim5':     ["5", "4", "4", "3", "2"],
 'rim1':     ["4"],
 'drum':     ["edd", "fed", "edc", "dcb"],
 # the arm that holds a pulley off a machine or an axle
 'plate':    ["455543", "4q33n2", "432221", "432221", "3o33m1", "221110"],
 'plate_s':  ["5", "4", "3", "3", "2", "1"],
 'plate_u':  ["544332"],
 'stem':     ["43", "32", "43", "32"],
 # post: one oak pole, iron ferrule, and a fork at the top
 'pole':     ["fedc", "efdc", "eedb", "fedc", "fdec", "eedc", "efdb", "fedc", "eddc", "fedb", "eedc", "efdc", "fddb", "eedc", "fedc", "eddb"],
 'pole_h':   ["5443", "3221", "fdec", "eedc", "efdb", "fedc"],
 'pole_e':   ["edcd", "dbbc", "cbac", "dccb"], 'pole_t': ["5544", "5433", "4332", "4322"],
 # the fork that holds the pulleys by the ends of their axle: a base bar, and an arm each side with a copper bearing
 'bar_s':    ["54443"], 'bar_u': ["55", "54", "54", "54", "43"],
 'arm_f':    ["55", "qp", "on", "43", "54", "43", "32", "43", "32", "32"], 'arm_s': ["5", "q", "n", "4", "4", "3", "3", "2", "2", "2"], 'arm_u': ["54"],
 'armt_f':   ["54", "43", "54", "43", "54", "43", "43", "qp", "on", "43", "54", "43", "32", "43", "32", "32"], 'armt_s': ["5", "4", "4", "4", "4", "3", "3", "q", "n", "4", "4", "3", "3", "2", "2", "2"],
}
def pulley():
    """Drawn facing north: the axle runs along z. 3 pixels of drum between 1-pixel cheeks, inside a 7 by 7 pixel circle."""
    els = []
    for z in (6, 9):
        lo, hi = z - .5, z + .5
        els.append((part([4.5, 5.5, lo], [11.5, 10.5, hi], north='cheek_m', south='cheek_m', east='rim5', west='rim5', up='rim7', down='rim7'), 0))
        els.append((part([5.5, 10.5, lo], [10.5, 11.5, hi], north='cheek_t', south='cheek_t', up='rim5u', east='rim1', west='rim1'), 0))
        els.append((part([5.5, 4.5, lo], [10.5, 5.5, hi], north='cheek_b', south='cheek_b', down='rim5u', east='rim1', west='rim1'), 0))
    els.append((part([6, 6, 6.5], [10, 10, 8.5], east='drum', west='drum', up='drum', down='drum'), 0))
    return els
g = G.pop('cheek'); G.pop('cheek_o')
G.update({'cheek_t': [g[0][1:6]], 'cheek_m': g[1:6], 'cheek_b': [g[6][1:6]], 'rim7': ["5444332"], 'rim5u': ["54433"], 'drum': ["ed", "fe", "ed", "dc"]})

def bracket():
    return [(part([5, 5, 11], [11, 11, 12], north='plate', south='plate', east='plate_s', west='plate_s', up='plate_u', down='plate_u'), 0),
            (part([7, 7, 8], [9, 9, 11], east='stem3', west='stem3', up='stem3u', down='stem3u', north='stem2'), 0)]
G.pop('stem'); G.update({'stem3': ["433", "322"], 'stem3u': ["43", "43", "32"], 'stem2': ["43", "32"]})

STEM8 = ["43", "32", "43", "32", "43", "43", "32", "43", "43", "32", "32"]
G.update({'stem8': STEM8, 'stem8u': [r[0] + r[1] for r in STEM8]})
def bracket_top():
    """On top of a machine: the same arm, 12 pixels tall."""
    return [(part([5, 5, 19], [11, 11, 20], north='plate', south='plate', east='plate_s', west='plate_s', up='plate_u', down='plate_u'), 0),
            (part([7, 7, 8], [9, 9, 19], east='stem8h', west='stem8h', up='stem8', down='stem8', north='stem2'), 0)]
G['stem8h'] = ["43434343332", "32323232221"]; del G['stem8u']

def fork_bar():
    """One pulley's share of the fork: 5 pixels of base bar, 7 pixels under the axle."""
    return [(part([7, 0, 5.5], [9, 1, 10.5], east='bar_s', west='bar_s', up='bar_u', down='bar_u'), 0)]
def fork_arm(tall):
    top, f, s = (16, 'armt_f', 'armt_s') if tall else (10, 'arm_f', 'arm_s')
    return [(part([7, 0, 7.5], [9, top, 8.5], north=f, south=f, east=s, west=s, up='arm_u', down='arm_u'), 0)]
def post(head):
    if not head: return [(part([6, 0, 6], [10, 16, 10], north='pole', south='pole', east='pole', west='pole', up='pole_e', down='pole_e'), 0)]
    return [(part([6, 0, 6], [10, 6, 10], north='pole_h', south='pole_h', east='pole_h', west='pole_h', down='pole_e', up='pole_t'), 0)]
# the leather, 16 pixels long and repeating: stitched edges outside, the cut edge in the last row
BELT = ["DEDDEDDDEDEDDDED", "CDCCDCCCCDCCDCCC", "BCBBCBCBBCBBBCBB", "ABAABAAABAABABAA"]
STITCH = {1: 'F', 5: 'F', 9: 'F', 13: 'F'}

# the item: a hand-drawn coil of belt with its loose end
ICON = [
"................",
"....CDDEEDC.....",
"..BDEFEDEFEDB...",
".BDEDCBBBCDEDB..",
".CEDBAAAAABDEC..",
"BDFCAB...BACFDB.",
"BEDBA.....ABDEB.",
"BDEBAB...BABEDB.",
"ACFDBAAAAABDFCA.",
".BDEDCCCCCDEDBB.",
".ABDEFEDEFEDBCDB",
"..AABCDDDCBAABDE",
"....AAAAAAA..BCF",
"..............BD",
"..............AB",
"................"]
def icon(rows):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        assert len(r) == 16, (y, len(r))
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), PAL[c] + (255,))
    return im

def write(A):
    im, at = pack(G, 32); im.save(f'{A}/textures/block/drive_belt_parts.png')
    M = lambda els, **k: model(els, at, 'aof_industry:block/drive_belt_parts', 'minecraft:block/oak_planks', **k)
    save(f'{A}/models/block/belt_pulley.json', M(pulley())); save(f'{A}/models/block/belt_bracket.json', M(bracket()))
    save(f'{A}/models/block/belt_bracket_top.json', M(bracket_top())); save(f'{A}/models/block/belt_fork_bar.json', M(fork_bar()))
    save(f'{A}/models/block/belt_fork_arm.json', M(fork_arm(False))); save(f'{A}/models/block/belt_fork_arm_tall.json', M(fork_arm(True)))
    save(f'{A}/models/block/belt_post.json', M(post(True))); save(f'{A}/models/block/belt_post_pole.json', M(post(False)))
    save(f'{A}/models/item/belt_post.json', M(post(True) + [(up(p), a) for p, a in pulley() + fork_bar()] + [(up(p, dz), a) for dz in (-3, 3) for p, a in fork_arm(False)]))
    save(f'{A}/blockstates/belt_post.json', {'variants': {'head=true': {'model': 'aof_industry:block/belt_post'}, 'head=false': {'model': 'aof_industry:block/belt_post_pole'}}})
    b = Image.new('RGBA', (16, 4))
    for y, r in enumerate(BELT):
        for x, c in enumerate(r): b.putpixel((x, y), PAL[STITCH.get(x, c) if y == 1 else c] + (255,))
    b.save(f'{A}/textures/entity/drive_belt.png')
    icon(ICON).save(f'{A}/textures/item/drive_belt.png')
    save(f'{A}/models/item/drive_belt.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'aof_industry:item/drive_belt'}})
def up(p, dz=0): (a, b, f) = p; return [a[0], a[1] + 6, a[2] + dz], [b[0], b[1] + 6, b[2] + dz], f
if __name__ == '__main__': write(sys.argv[1])
