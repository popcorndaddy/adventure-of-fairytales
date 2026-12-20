"""The Alloy Crucible and the steel items, drawn by hand:  python3 crucible.py <assets/aof_industry folder>

A sooty brick firebox with an iron shelf in front, two iron posts, and an iron-bound clay pot hung between them that tips
forward to pour into the mould on the shelf. Drawn facing north. crucible = the still parts (lit: crucible_on),
crucible_pot = what tips (about y 14, z 8), crucible_melt / crucible_flow (along the spout) / crucible_stream / crucible_cast = the metal, drawn in pale tones
and coloured by the game as it cools."""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/..'); sys.path.insert(0, H + '/../v6')
from hand import PAL, model, pack, part, save
from PIL import Image

INK = {
    # fire-darkened brick and its mortar
    'a': (44, 27, 24), 'b': (66, 39, 33), 'c': (88, 52, 42), 'd': (108, 65, 51), 'e': (128, 80, 62), 'f': (149, 98, 76), 'z': (58, 47, 43), 'Z': (72, 60, 54),
    # the lever's oak grip
    'U': (74, 50, 31), 'V': (106, 74, 45), 'W': (138, 101, 62), 'X': (166, 126, 80),
    # weathered iron, as on the Item Pipe (Colten's pick), and its rust
    '0': (22, 20, 20), '1': (36, 33, 33), '2': (56, 51, 49), '3': (80, 73, 69), '4': (106, 98, 92), '5': (136, 127, 118), '6': (168, 159, 148), 'x': (100, 58, 38), 'y': (128, 78, 48),
    # the pot: grey clay, paler where it's worn and black with soot low down
    'A': (30, 28, 31), 'B': (44, 42, 46), 'C': (60, 57, 61), 'D': (78, 74, 77), 'E': (98, 93, 94), 'F': (122, 116, 114),
    # coals, then fire
    'k': (26, 20, 20), 'l': (44, 32, 30), 'm': (70, 46, 40), 'p': (120, 30, 14), 'q': (186, 58, 18), 'r': (232, 104, 28), 's': (252, 160, 56), 't': (255, 212, 112), 'u': (255, 242, 190),
    # molten metal before it's coloured
    'M': (150, 150, 150), 'N': (186, 186, 186), 'O': (218, 218, 218), 'P': (242, 242, 242), 'Q': (255, 255, 255),
}
G = {
 # firebox
 'side':    ["fedZedcedZdecb", "dcbZcbbdcZcbba", "ZzZzZzzZzZzzZz", "dZfedddZedcbZc", "cZdcbbcZcbbaZb"],
 'back':    ["edcZfeddZe", "cbbZdcbbZc", "ZzzZzZzzZz", "dZedccZfdc", "cZcbbaZdba"],
 'plinth':  ["54544454434433", "32232221322211"], 'plinth_t': ["44", "43"],
 'pier':    ["fZ", "cz", "ed", "cb"], 'pier_s': ["eZ", "bz", "dc", "ba"],
 'wall_t':  ["ed", "dc", "Zz", "ec", "db", "Zz", "dc", "cb", "Zz", "ed", "cb", "Zz", "dc", "cb"],
 'wall_bt': ["edcZddcZec", "cbbzcbbzcb"],
 'cap_s':   ["5445434434"], 'cap_t': ["54", "43", "44", "53", "43", "43", "4x", "43", "43", "32"], 'cap_e': ["54"],
 'cap_bt':  ["5445434443", "4334333y32"], 'cap_bs': ["4434433432"],
 'shelf_t': ["5655554554", "5444444343", "4433333332", "4333333332", "4323323322"], 'shelf_f': ["6555545444"], 'shelf_e': ["54443"],
 'coals':   ["klmklklmkl", "lkklmlkklk", "mlklkklmlk", "klkmlklklm", "lmklklmkkl", "klklmklklk", "mklklklkml", "lklmklmklk", "klmklklklm", "lkklklmlkl"],
 'coals_on':["pqrqpqrspq", "qrsrqpqrqp", "rstsrqrsrq", "qrsrstsrqr", "pqrqrsrqpq", "qrsrqrqrsr", "rstsrqpqrq", "qrsrqrsrqp", "pqrqrstsrq", "qpqpqrsrqp"],
 'coal_f':  ["lmklkmlkml", "klklmklklk"], 'coal_fon': ["rstsrqrstr", "pqrqpqrqpq"],
 # posts and bearings
 'post':    ["54", "43", "53", "43", "4x", "43", "32"], 'post_s': ["43", "42", "43", "32", "43", "32", "21"],
 'bear':    ["5554", "5443", "4021", "4321"], 'bear_s': ["65", "43", "43", "21"], 'bear_t': ["65", "54", "54", "43"],
 # pot: clay sides between an iron rim and a belly band
 'pot':     ["FEDDEDDC", "54434433", "EDDCDDCB", "DCCDCCBB", "CBBCBBAA"], 'pot_s': ["FEDEDC", "544433", "EDCDCB", "DCCCBB", "CBBBAA"],
 'pot_in':  ["DCCCCB", "CBBBBB", "BBAABA", "BAAAAA"], 'pot_ins': ["DCCB", "CBBB", "BBAA", "BAAA"],
 'pot_b':   ["CBBCBA"], 'pot_bs': ["CBBA"], 'pot_f': ["BBABBA", "BAABAA", "ABAAAA", "AAABAA"],
 'rim':     ["65554554"], 'rim_t': ["65655554", "54444443"], 'rim_s': ["5443"], 'rim_st': ["5", "4", "5", "4"], 'rim_e': ["54"],
 'lip':     ["5443"], 'lip_t': ["4334", "4224"], 'lip_s': ["43"], 'cheek': ["6"], 'cheek_s': ["54"], 'cheek_t': ["6", "5"],
 'lever':   ["65", "54", "43", "54", "43", "32"], 'grip': ["cb", "dc", "cb"], 'grip_e': ["dc", "cb"], 'stub': ["54", "43"],
 # mould: a heavy iron tray
 'mould_f': ["56555544", "32222221"], 'mould_t': ["66555554"], 'mould_s': ["655", "322"], 'mould_st': ["5", "5", "4"], 'mould_in': ["211112", "100001", "211112"], 'mould_w': ["322223", "211112"], 'mould_ws': ["323", "212"],
 # metal
 'melt':    ["NOPOON", "OPQPPO", "NOPQPO", "MNOPON"], 'stream': ["PQ", "OP", "PQ", "OP"], 'flow': ["OP", "PQ", "QP", "PQ"], 'flow_s': ["OPPO"], 'cast': ["OPPOPO", "PQQPQP", "OPPQPO"], 'cast_f': ["NOOPON"],
}
def base(lit):
    c, cf = ('coals_on', 'coal_fon') if lit else ('coals', 'coal_f')
    e = [part([1, 0, 1], [15, 2, 15], north='plinth', south='plinth', east='plinth', west='plinth', up='coals', down='coals')]
    for x in (1, 13):
        e.append(part([x, 2, 1], [x + 2, 7, 15], east='side', west='side', north='pier5', south='pier5', up='wall_t'))
        e.append(part([x, 7, 5], [x + 2, 8, 15], east='cap_s', west='cap_s', north='cap_e', south='cap_e', up='cap_t'))
        e.append(part([x, 8, 7], [x + 2, 15, 9], north='post', south='post', east='post_s', west='post_s'))
        e.append(part([x if x == 13 else 1, 12.5, 6], [x + 2, 16.5, 10], east='bear', west='bear', north='bear_s', south='bear_s', up='bear_t', down='bear_t'))
    for x in (3, 11): e.append(part([x, 2, 1], [x + 2, 6, 3], north='pier', south='pier', east='pier_s', west='pier_s'))
    e += [part([3, 2, 13], [13, 7, 15], north='back', south='back', up='wall_bt'), part([3, 7, 13], [13, 8, 15], north='cap_bs', south='cap_bs', up='cap_bt'),
          part([3, 2, 3], [13, 4, 13], up=c, north=cf),
          part([3, 6, 0], [13, 7, 5], up='shelf_t', down='shelf_t', north='shelf_f', south='shelf_f', east='shelf_e', west='shelf_e'),
          part([4, 7, 0], [12, 9, 1], north='mould_f', south='mould_w8', up='mould_t', east='m1', west='m1'), part([4, 7, 4], [12, 9, 5], north='mould_w8', south='mould_f', up='mould_t', east='m1', west='m1'),
          part([4, 7, 1], [5, 9, 4], east='mould_ws', west='mould_s', up='mould_st'), part([11, 7, 1], [12, 9, 4], west='mould_ws', east='mould_s', up='mould_st'),
          part([5, 7, 1], [11, 7.05, 4], up='mould_in')]
    return e
G['pier5'] = ["fe", "cb", "Zz", "ed", "cb"]; G['mould_w8'] = ["32222223", "21111112"]; G['m1'] = ["5", "2"]
def pot():
    e = [part([4, 10, 5], [12, 15, 6], north='pot', south='pot', east='m5', west='m5'), part([4, 10, 10], [12, 15, 11], north='pot', south='pot', east='m5', west='m5'),
         part([4, 10, 6], [5, 15, 10], west='pot_s4', east='pot_s4'), part([11, 10, 6], [12, 15, 10], east='pot_s4', west='pot_s4'),
         part([5, 10, 6], [11, 11, 10], up='pot_f', down='pot_f'), part([5, 9, 6], [11, 10, 10], north='pot_b', south='pot_b', east='pot_bs', west='pot_bs', down='pot_f'),
         # iron rim, spout, stubs of the axle, and the lever that tips it
         *[part([x, 15, 4], [x + 3, 16, 6], north='rim3', south='rim3', up='rim_t3', down='rim_t3', east='rim_e', west='rim_e') for x in (4, 9)],      # the gap between them is the spout
         part([4, 15, 10], [12, 16, 12], north='rim', south='rim', up='rim_t', down='rim_t', east='rim_e', west='rim_e'),
         part([4, 15, 6], [5, 16, 10], west='rim_s', east='rim_s', up='rim_st'), part([11, 15, 6], [12, 16, 10], east='rim_s', west='rim_s', up='rim_st'),
         part([6, 14, 2], [10, 15, 5], north='lip', up='lip_t3', down='lip_t3', east='lip_s3', west='lip_s3'),
         part([6, 15, 2], [7, 16, 4], north='cheek', west='cheek_s', east='cheek_s', up='cheek_t'), part([9, 15, 2], [10, 16, 4], north='cheek', west='cheek_s', east='cheek_s', up='cheek_t'),
         part([3, 13, 7], [4, 15, 9], north='stub1', south='stub1', up='stub1u', down='stub1u'), part([12, 13, 7], [13, 15, 9], north='stub1', south='stub1', up='stub1u', down='stub1u'),
         part([15, 13, 7], [16, 15, 9], east='stub', north='stub1', south='stub1', up='stub1u', down='stub1u'),
         part([15, 14, 9], [16, 15, 14], east='lever_h', west='lever_h', up='lever_u', down='lever_u'), part([15, 13.5, 14], [16, 15.5, 17], east='grip_h', west='grip_h', north='grip_n', south='grip_n', up='grip_u', down='grip_u')]
    return e
G.update({'m5': ["F", "5", "D", "C", "B"], 'pot_s4': ["FEDC", "5443", "EDCB", "DCCB", "CBBA"], 'lip_t3': ["4334", "4224", "4224"], 'lip_s3': ["543"], 'rim3': ["655"], 'rim_t3': ["656", "544"],
          'stub1': ["5", "3"], 'stub1u': ["5", "4"], 'lever_h': ["65545"], 'lever_u': ["6", "5", "5", "4", "5"], 'grip_h': ["XWV", "VVU"], 'grip_n': ["W", "U"], 'grip_u': ["X", "W", "V"]})
for k in ('pot_s', 'pot_in', 'pot_ins', 'lip_t', 'lip_s', 'lever', 'grip', 'grip_e', 'mould_w', 'plinth_t', 'cast_f'): G.pop(k)

PIVOT = (14, 8)                                                                        # y, z
def write(A):
    im, at = pack(G, pal=INK); im.save(f'{A}/textures/block/alloy_crucible.png')
    M = lambda els, **k: model([(e, 0) for e in els], at, 'aof_industry:block/alloy_crucible', 'minecraft:block/bricks', **k)
    save(f'{A}/models/block/alloy_crucible.json', M(base(False))); save(f'{A}/models/block/alloy_crucible_on.json', M(base(True))); save(f'{A}/models/block/alloy_crucible_pot.json', M(pot()))
    save(f'{A}/models/block/alloy_crucible_melt.json', M([part([5, 14, 6], [11, 14, 10], up='melt')], tint=True))
    save(f'{A}/models/block/alloy_crucible_stream.json', M([part([7, 0, 0], [9, 4, 1], north='stream', south='stream', east='stream1', west='stream1')], tint=True))
    save(f'{A}/models/block/alloy_crucible_flow.json', M([part([7, 15, 2], [9, 15.5, 6], up='flow', north='stream1h', east='flow_s', west='flow_s')], tint=True))      # along the spout
    save(f'{A}/models/block/alloy_crucible_cast.json', M([part([5, 7, 1], [11, 8.5, 4], up='cast')], tint=True))
    save(f'{A}/models/item/alloy_crucible.json', M(base(False) + pot(), display={'gui': {'rotation': [25, 210, 0], 'translation': [0, -.5, 0], 'scale': [.58] * 3}}))
    items(A); state(A)
G['stream1h'] = ["PQ"]
G['stream1'] = ["P", "O", "P", "O"]

# ---- steel: the approved ingot and plate, cold blue-grey, marked by folding: two wavering lines across the top
STEEL = {'1': (34, 39, 50), '2': (46, 53, 66), '3': (64, 74, 89), '4': (84, 96, 113), '5': (106, 119, 136), '6': (131, 145, 161), '7': (160, 174, 188), '8': (216, 227, 235)}
FOLDS = [(4, 6, '5'), (5, 6, '5'), (6, 5, '5'), (7, 5, '5'), (8, 5, '5'), (9, 4, '5'), (10, 4, '5'), (5, 8, '6'), (6, 8, '6'), (7, 7, '6'), (8, 7, '6'), (9, 6, '6'), (10, 6, '6'), (11, 6, '6')]
PLATE_FOLDS = [(6, 6, '4'), (7, 6, '4'), (8, 5, '4'), (9, 5, '4')]
def items(A):
    from items_b1 import INGOT, paint
    from items_b2 import PLATE
    for name, grid, marks in (('steel_ingot', INGOT, FOLDS), ('steel_plate', PLATE, PLATE_FOLDS)):
        im = paint(grid, STEEL)
        for x, y, t in marks: im.putpixel((x, y), STEEL[t] + (255,))
        im.save(f'{A}/textures/item/{name}.png')
    # the gear keeps the shape of the one Colten kept; each of its tones becomes the steel of the same rank
    g = Image.open(f'{A}/textures/item/emberbrass_gear.png').convert('RGBA'); lum = lambda c: c[0] * 3 + c[1] * 6 + c[2]
    tones = sorted({g.getpixel((x, y)) for x in range(16) for y in range(16) if g.getpixel((x, y))[3]}, key=lum)
    to = {c: STEEL[str(1 + round(i * 7 / max(1, len(tones) - 1)))] + (255,) for i, c in enumerate(tones)}
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(16):
        for y in range(16):
            if g.getpixel((x, y))[3]: out.putpixel((x, y), to[g.getpixel((x, y))])
    out.save(f'{A}/textures/item/steel_gear.png')
    for n in ('ingot', 'plate', 'gear'): save(f'{A}/models/item/steel_{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'aof_industry:item/steel_{n}'}})
# blockstate: lit and facing
def state(A):
    save(f'{A}/blockstates/alloy_crucible.json', {'variants': {f'facing={d},lit={str(l).lower()}': {'model': 'aof_industry:block/alloy_crucible' + ('_on' if l else ''), **({'y': y} if y else {})}
         for l in (False, True) for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
if __name__ == '__main__': write(sys.argv[1])
