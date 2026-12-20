"""Chapter 6, drawn by hand:  python3 sifting.py <assets/aof_industry folder>

Crusher: ore goes in the oak hopper, two toothed iron drums turn towards each other, and the crushed ore lands in the front
tray. Sifting Table: an oak table with a wire mesh; brushing clears the crushed ore off it in four steps. Sifter: the same
mesh hung between iron posts, shaken by the fire below. Drawn facing north, in the crucible's brick, iron and oak."""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/..'); sys.path.insert(0, H + '/../crucible')
from hand import model, pack, part, save
from crucible import INK
from PIL import Image

INK = {**INK,
    # gravel, warm and cool greys as in vanilla's
    'G': (84, 76, 76), 'H': (104, 96, 95), 'I': (124, 116, 114), 'J': (144, 138, 135), 'K': (164, 160, 156), 'L': (138, 120, 116), 'T': (66, 58, 60),
    # tarnished brass wire
    'g': (84, 66, 44), 'h': (128, 103, 66), 'i': (164, 136, 90),
    # drums, worn bright where they bite
    '!': (60, 60, 66), '@': (92, 93, 99), '#': (126, 127, 132), '$': (164, 165, 168), '%': (206, 206, 206),
    # oak in shade
    'R': (52, 35, 23), 'S': (88, 61, 37), 'Y': (122, 88, 53), '7': (152, 113, 69), '8': (180, 141, 90),
}
G = {
 # the brick firebox and front tray the two machines share
 'base_f':  ["fedZfeddZedcZd", "cb233333333 2cb".replace(' ', '')[:14], "dc2lkmklkml2dc", "54454434443433"],
 'base_on': ["fedZfeddZedcZd", "cb2333333332cb", "dc2rsqrtsqr2dc", "54454434443433"],
 'base_b':  ["edZfeddZedcZfe", "cbZcbbaZcbbZcb", "ZzzZzZzzZzzZzz", "45443444344334"],
 'base_s':  ["fedZeddZfedZ", "cbbZcbaZcbbZ", "ZzzZzZzzZzzz", "443443443433"],
 'base_t':  ["22122212212221", "12221222122212", "21222122212221", "22212221222122", "21221222122122", "22122212221221", "12221222122212", "22212221222122", "21222122212221", "22122212221222", "12212221222122", "21222122212212"],
 'tray_t':  ["433433343332", "333233323322", "323332333222", "222122212211"], 'tray_f': ["655554555444"], 'tray_b': ["433343332322"], 'tray_s': ["5443"],
 'lip_t':   ["666565556555"], 'lip_f': ["555455444543"], 'lip_i': ["322232223222"], 'lips_t': ["6", "5", "5"], 'lips_s': ["544"], 'lips_i': ["322"], 'lip_e': ["5"], 'mid': ["5", "4", "5"],
 # iron plates round the drums
 'plate_s': ["65555555554", "56444444643", "52444444243", "54443444433", "5444x444433", "54434443433", "56444444633", "42333333222"],
 'plate_i': ["32222222221", "22222122221", "22122222211", "21222212211", "22221222211", "21222221211", "22122122111", "11111111111"],
 'plate_b': ["65555555555554", "56444444444643", "52444334444243", "54443443444433", "54434444344433", "5444x444434433", "56444444444633", "42333333333222"],
 'plate_bi':["32222222222221", "22122222122221", "22222122222211", "21222221222211", "22221222212211", "21222222122211", "22122122221111", "11111111111111"],
 'edge':    ["5", "4", "4", "5", "4", "x", "4", "3"],
 'bar_e':   ["4"],
 'drum':    ["%%$%%", "#$##$", "@#@@#", "#$##$", "%%$%%"], 'drum_e': ["%$##$", "$@@@#", "#@!@#", "#@@@@", "$##@#"], 'hub': ["65", "43"],
 # oak hopper with iron at the corners, and its rim
 'hop_f':   ["58878Y78878Y75", "4YY7YSYY7YYSY4", "3SYSSRSYSYSRS3"], 'hop_fi': ["RSRRSRSRRSRSRR", "RRSRRRRSRRRRSR", "RRRRRRRRRRRRRR"],
 'hop_s':   ["8878Y7887Y", "Y7YSYY7YSY", "SYSRSYSYRS"], 'hop_si': ["RSRRSRSRRS", "RRSRRRRSRR", "RRRRRRRRRR"],
 'rim_f':   ["6565555655555554"], 'rim_t': ["6665666566656665", "5544544545445444"], 'rim_i': ["322232223222"], 'rim_s': ["5554555455"], 'rim_si': ["3222322232"],
 'rim_st':  ["65", "54", "64", "55", "64", "54", "65", "54", "64", "54"], 'rim_e': ["54"],
 # lumps of ore, drawn pale and coloured by the game
 'ore':     ["NOPMNPQOMNOP", "OPQNMOPNMOPQ", "MNOMNPOMNPQO", "NPQOMNMNOPOM", "OPOMNOPMNOMN", "MNMNPQPOMNOP", "NOPMOPOMNPQO", "OPQOMNMNOPOM", "MOPNMOPQMNMN", "NMNMNPQONOPN"],
 'ore_f':   ["NOMNPONMOPNO", "MNMMNOMMNOMN"],
 'crush':   ["MNOMPNMONM", "NOPMNOMNPO", "OMNOPMNOMN"], 'crush_f': ["MNOMNOMNOM"], 'crush_s': ["NMN"],
 # the Sifting Table
 'leg':     ["87", "7Y", "8Y", "7S", "7Y", "8Y", "7S", "7Y", "YS", "SR"], 'leg_d': ["YS", "SR"],
 'rail':    ["87Y878Y788", "YSSYYSYSYS"], 'rail_t': ["8787878887"],
 'top_f':   ["8788878887887888", "7Y7YY7Y77YY7YY7Y", "YSYSSYSYYSYSSYSS"], 'top_t': ["8887888788878887", "7Y77Y7Y77Y7YY77Y"], 'top_i': ["SYSSRSYSSRSY", "RRSRRSRRRSRR"],
 'top_s':   ["887888788878", "Y7Y77YY7Y7YY", "SYSYSSYSYSSY"], 'top_st': ["87", "8Y", "87", "7Y", "8Y", "87", "8Y", "7Y", "87", "8Y", "87", "7Y"], 'top_sf': ["87", "7Y", "YS"],
 'shelf':   ["787878787878", "YY7YYY7YYYY7", "SSSSSRSSSSSS", "878788787878", "7YYY7YYY7YYY", "SSRSSSSSSRSS", "788787878878", "Y7YYYY7YYY7Y", "SSSSRSSSSSRS", "878788787887", "Y7YYY7YYY7YY", "RRSRRRRSRRRR"], 'shelf_e': ["7Y7Y77Y7YY7Y"],
 'mesh':    ["h.h.h.h.h.h.", "gihigihigihi", "h.h.h.h.h.h.", "gihigihigihi", "h.h.h.h.h.h.", "gihigihigihi", "h.h.h.h.h.h.", "gihigihigihi", "h.h.h.h.h.h.", "gihigihigihi", "h.h.h.h.h.h.", "gihigihigihi"],
 # crushed ore on the mesh: whole, then brushed away to three steps (like vanilla's suspicious gravel)
 'bed0':    ["HIJHGIJIHLIH", "IKJIHIKJIHJI", "JIHGIJLIGIKJ", "HGIJKIHGIJIH", "ILJIHGIJKJHG", "JKIHIJLIHIIJ", "IHGIJKJIGHJK", "HIJLIHIJKIHI", "GIKJIHGILJIH", "IJIHIJKIHGIJ", "JHGIKJIHIJKI", "HIIJIHGIJIHG"],
 'bed1':    ["HIJHGIJIHLIH", "IKJIHIKJIHJI", "JIHGIJHIGIKJ", "HGIJHGHGIJIH", "ILHHGGHGHJHG", "JKIGGTGGHIIJ", "IHGHGTTGGHJK", "HIJHGGTHHIHI", "GIKJHGGHLJIH", "IJIHIHGIHGIJ", "JHGIKJIHIJKI", "HIIJIHGIJIHG"],
 'bed2':    ["HIJHGIJIHLIH", "IKJHGHHJIHJI", "JIGGTGHGGIKJ", "HGTT.TT.GHIH", "IHGT....TGHG", "JGT......TGJ", "IHG......TIK", "HGTT....TGHI", "GIGT.TT.GHIH", "IJHGTGTGGGIJ", "JHGIHGGHIJKI", "HIIJIHGIJIHG"],
 'bed3':    ["HIGTGHGTHLIH", "IGT.TT..TGJI", "GT........GJ", "H........TGH", "GT........TG", "T..........I", "G..........G", "T.........TH", "GT........GI", "HG.......TGJ", "IGT.T..TGHKI", "HIGGIHGTIJHG"],
 'bed_e':   ["HIJHGIJIHLIH", "GHGHGGHGHGHG"],
 'heap':    ["HIJIHGIJ", "IJKJIHIH", "JKJIHIJI", "IJIHIJKJ", "HIJIJKJI", "GHIJKJIH", "IHGIJIHG", "HGHIIHGH"], 'heap_s': ["IJHIJIHI", "HGHGHHGH"], 'heap2': ["JKJI", "KJIJ", "IJKJ", "JIJI"], 'heap2_s': ["IJIH"],
 # the Sifter's posts, sieve and hopper
 'post':    ["5555", "4463", "4423", "3443", "4433", "3433", "4332", "4432", "3322"], 'post_i': ["65", "54", "43", "54", "4x", "43", "43", "43", "32"], 'post_t': ["66", "65", "65", "54"],
 'siv_f':   ["587887887885", "4YY7YYS7YYS4"], 'siv_fi': ["RSRRSRSR", "RRSRRRRS"], 'siv_t': ["688788878876"], 'siv_s': ["87887887887", "Y7YSYY7YYSY"], 'siv_si': ["RSRRSRSRRSR", "RRSRRRRSRRR"], 'siv_st': ["8", "7", "8", "8", "7", "8", "7", "8", "8", "7", "8"], 'siv_e': ["5", "4"],
 'pin':     ["65", "43"], 'pin_t': ["6", "5"],
 'mesh2':   ["h.h.h.h.h.", "gihigihigi", "h.h.h.h.h.", "gihigihigi", "h.h.h.h.h.", "gihigihigi", "h.h.h.h.h.", "gihigihigi", "h.h.h.h.h.", "gihigihigi", "h.h.h.h.h."],
 'hb_f':    ["5878Y78785", "4Y7YSYY7Y4", "3SYSRSYSS3"], 'hb_i': ["RSRRSRSR", "RRSRRRRS", "RRRRRRRR"], 'hb_s': ["8878", "Y7YS", "SYSR"], 'hb_si': ["RSR", "RRS", "RRR"], 'hb_r': ["6565565554"], 'hb_rt': ["6656665665"], 'hb_rs': ["554"], 'hb_rst': ["6", "5", "6"], 'hb_re': ["5"], 'hb_d': ["RRSRRRSRRR", "SRRRSRRRSR", "RRSRRRRSRR", "RSRRRSRRRR", "RRRSRRRSRR"],
 'arm':     ["55", "44"], 'arm_t': ["6", "5"], 'arm_l': ["54"],
}
def P(fr, to, **f): return part(list(fr), list(to), **{{'n': 'north', 's': 'south', 'e': 'east', 'w': 'west', 'u': 'up', 'd': 'down'}[k]: v for k, v in f.items()})
def brick_base(lit, split=False):
    e = [P([1, 0, 3], [15, 4, 15], n='base_on' if lit else 'base_f', s='base_b', e='base_s', w='base_s', u='base_t', d='base_t'),
         P([2, 4, 0], [14, 5, 4], n='tray_f', s='tray_b', e='tray_s', w='tray_s', u='tray_t', d='tray_t'),
         P([2, 5, 0], [14, 6, 1], n='lip_f', s='lip_i', u='lip_t', e='lip_e', w='lip_e'),
         P([2, 5, 1], [3, 6, 4], e='lips_i', w='lips_s', u='lips_t'), P([13, 5, 1], [14, 6, 4], w='lips_i', e='lips_s', u='lips_t')]
    if split: e.append(P([7.5, 5, 1], [8.5, 6, 4], e='lips_i', w='lips_i', u='mid'))
    return e
def crusher(lit):
    return brick_base(lit) + [
        P([0, 4, 4], [1, 12, 15], w='plate_s', e='plate_i', n='edge', s='edge'), P([15, 4, 4], [16, 12, 15], e='plate_s', w='plate_i', n='edge', s='edge'),
        P([1, 4, 14], [15, 12, 15], s='plate_b', n='plate_bi'),
        P([1, 12.5, 3], [15, 15, 4], n='hop_f', s='hop_fi', d='hop_bot'), P([1, 12, 14], [15, 15, 15], s='hop_f', n='hop_fi', d='hop_bot'),
        P([1, 12, 4], [2, 15, 14], w='hop_s', e='hop_si', d='hop_bs'), P([14, 12, 4], [15, 15, 14], e='hop_s', w='hop_si', d='hop_bs'),
        P([0, 15, 2.5], [16, 16, 4], n='rim_f', s='rim_i16', u='rim_t', d='rim_t', e='rim_e', w='rim_e'), P([0, 15, 14], [16, 16, 16], s='rim_f', n='rim_i16', u='rim_t', d='rim_t', e='rim_e', w='rim_e'),
        P([0, 15, 4], [2, 16, 14], w='rim_s', e='rim_si', u='rim_st', d='rim_st'), P([14, 15, 4], [16, 16, 14], e='rim_s', w='rim_si', u='rim_st', d='rim_st')]
G['hop_bot'] = ["SRSSRSRSSRSRSR"]; G['hop_bs'] = [c for c in "SRSSRSRSSR"]; G['rim_i16'] = ["3222322232223222"]
def drum():
    """One drum, middle at (8, 8): two sets of eight teeth, the back set half a tooth round."""
    out = []
    for z, angles in ((3, (0, 45)), (8.3, (22.5, -22.5))):
        for k, a in enumerate(angles): out.append((P([5.7, 5.7, z + .15 * k], [10.3, 10.3, z + 5.3 - .15 * k], n='drum_e', s='drum_e', e='drum', w='drum', u='drum_u', d='drum_u'), a))
    out.append((P([7, 7, 2.5], [9, 9, 3], n='hub', e='bar_e', w='bar_e', u='bar_e', d='bar_e'), 0))
    return out
G['drum_u'] = ["%#@#%", "%$#$%", "$#@#$", "%#@#%", "%$#$%"]
def table():
    e = [P([x, 0, z], [x + 2, 10, z + 2], n='leg', s='leg', e='leg', w='leg', d='leg_d') for x in (1, 13) for z in (1, 13)]
    e += [P([3, 2, z], [13, 4, z + 1], n='rail', s='rail', u='rail_t', d='rail_t') for z in (1.5, 13.5)]
    e += [P([2, 3, 2.5], [14, 4, 13.5], n='shelf_e', s='shelf_e', e='shelf_e', w='shelf_e', u='shelf', d='shelf'),
          P([0, 10, 0], [16, 13, 2], n='top_f', s='top_f', u='top_t', d='top_t', e='top_sf', w='top_sf'), P([0, 10, 14], [16, 13, 16], n='top_f', s='top_f', u='top_t', d='top_t', e='top_sf', w='top_sf'),
          P([0, 10, 2], [2, 13, 14], w='top_s', e='top_s', u='top_st', d='top_st'), P([14, 10, 2], [16, 13, 14], e='top_s', w='top_s', u='top_st', d='top_st'),
          P([2, 11, 2], [14, 11, 14], u='mesh', d='mesh'),
          P([4, 4, 4], [12, 5.5, 12], n='heap_s', s='heap_s', e='heap_s', w='heap_s', u='heap'), P([6, 5.5, 6], [10, 6.5, 10], n='heap2_s', s='heap2_s', e='heap2_s', w='heap2_s', u='heap2')]
    return e
def bed(i): return [P([2, 11.1, 2], [14, 12.6 - .35 * i, 14], u=f'bed{i}')]
def sifter(lit):
    e = brick_base(lit, True)
    for x in (0, 14):
        e += [P([x, 4, 6], [x + 2, 13, 10], w='post', e='post', n='post_i', s='post_i', u='post_t')]
    e += [P([3, 12, 10], [13, 15, 11], n='hb_f', s='hb_i10', d='hb_d1'), P([3, 12, 14], [13, 15, 15], s='hb_f', n='hb_i10', d='hb_d1'), P([3, 12, 11], [4, 15, 14], w='hb_s3', e='hb_si'), P([12, 12, 11], [13, 15, 14], e='hb_s3', w='hb_si'),
          P([4, 12, 11], [12, 12.5, 14], u='hb_in', d='hb_in'),
          P([2.5, 15, 9.5], [13.5, 16, 11], n='hb_r', s='hb_r', u='hb_rt', d='hb_rt', e='hb_re', w='hb_re'), P([2.5, 15, 14], [13.5, 16, 15.5], n='hb_r', s='hb_r', u='hb_rt', d='hb_rt', e='hb_re', w='hb_re'),
          P([2.5, 15, 11], [4, 16, 14], w='hb_rs', e='hb_rs', u='hb_rst'), P([12, 15, 11], [13.5, 16, 14], w='hb_rs', e='hb_rs', u='hb_rst')]
    for x in (3, 12): e.append(P([x, 4, 13], [x + 1, 12, 15], n='leg1', s='leg1', e='leg2', w='leg2'))          # legs under the hopper
    return e
G.update({'hb_i10': ["RSRRSRSRRS", "RRSRRRRSRR", "RRRRRRRRRR"], 'hb_d1': ["SRSSRSRSSR"], 'hb_s3': ["887", "Y7Y", "SYS"], 'hb_in': ["RRSRRRSR", "SRRRSRRR", "RRSRRRRS"], 'leg1': ["5", "4", "4", "3", "4", "3", "3", "2"], 'leg2': ["54", "43", "53", "43", "4x", "43", "43", "32"]})
def sieve():
    """The shaken part: an oak frame with the mesh in it, hung on two pins (pivot y 10, z 8)."""
    return [P([2.5, 9, 2], [13.5, 11, 3], n='siv_f', s='siv_f', u='siv_t', d='siv_t'), P([2.5, 9, 13], [13.5, 11, 14], n='siv_f', s='siv_f', u='siv_t', d='siv_t'),
            P([2.5, 9, 3], [3.5, 11, 13], w='siv_s', e='siv_si', u='siv_st', d='siv_st'), P([12.5, 9, 3], [13.5, 11, 13], e='siv_s', w='siv_si', u='siv_st', d='siv_st'),
            P([3.5, 9.5, 3], [12.5, 9.5, 13], u='mesh2', d='mesh2'),
            P([2, 9.2, 7.2], [2.5, 10.8, 8.8], w='pin'), P([13.5, 9.2, 7.2], [14, 10.8, 8.8], e='pin')]

# ---- crushed ore, the item: a low heap of broken lumps. One drawing, coloured from each raw ore's own tones, darkest first
CRUSHED = ["................", "................", "................", "................", "................", "................", ".......2332.....", "......256432....", "..222.2454321...", ".25643234332133.", ".245432133212642", "2343321254313431", "2332132564322321", "1321254543213213", ".11.1233321.111.", ".....11111......"]
# sifted ore: the same lumps with the dirt gone, three clean pieces sitting apart
SIFTED = ["................", "................", "................", "................", "................", "......2333......", ".....245654.....", ".....3566543....", ".....3455432....", "..2333244321.2..", ".24565432212332.", ".35665431.256543", ".24554321.245432", "..233221..134321", "...111.....1111.", "................"]
NUGGET = ["................", "................", "................", "................", "................", "......222.......", ".....25643......", "....2566542.....", "....24554332....", "....134432432...", ".....12211321...", "......11..11....", "................", "................", "................", "................"]
RAW = {'iron': ['3b3429', '574d39', '887455', 'af8e77', 'd8af93', 'fedec8'], 'gold': ['6d4718', 'b26411', 'e29104', 'f7c431', 'faea2e', 'fffbc0'],
       'copper': ['4a2418', '6d3421', 'a54926', 'c95e35', 'e97a52', 'fcb09c']}
PATINA = [(2, 9), (3, 9), (8, 7), (9, 8), (13, 10), (9, 12), (6, 13), (1, 11)]                # copper keeps its green spots
def tones(A, item):
    g = Image.open(f'{A}/textures/item/{item}.png').convert('RGBA').crop((0, 0, 16, 16)); c = sorted({g.getpixel((x, y))[:3] for x in range(16) for y in range(16) if g.getpixel((x, y))[3]}, key=lambda c: c[0] * 3 + c[1] * 6 + c[2])
    return [c[round(i * (len(c) - 1) / 5)] for i in range(6)]
def grid(A, name, rows, pal):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.': im.putpixel((x, y), pal[int(c) - 1] + (255,))
    im.save(f'{A}/textures/item/{name}.png'); save(f'{A}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'aof_industry:item/{name}'}})
    return im
def items(A):
    for n in ('iron', 'gold', 'copper', 'moonsilver'):
        pal = [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in RAW[n]] if n in RAW else tones(A, 'raw_' + n)
        grid(A, 'sifted_' + n, SIFTED, pal)
        im = grid(A, 'crushed_' + n, CRUSHED, pal)
        if n == 'copper':
            for x, y in PATINA: k = int(CRUSHED[y][x]); im.putpixel((x, y), [(36, 59, 52), (42, 84, 71), (58, 116, 99), (77, 141, 121), (79, 186, 152), (132, 226, 197)][k - 1] + (255,))
            im.save(f'{A}/textures/item/crushed_{n}.png')
    grid(A, 'moonsilver_nugget', NUGGET, tones(A, 'moonsilver_ingot'))

def write(A):
    im, at = pack(G, size=128, pal=INK); im.save(f'{A}/textures/block/sifting.png')
    M = lambda els, **k: model([e if isinstance(e[0], tuple) else (e, 0) for e in els], at, 'aof_industry:block/sifting', k.pop('particle', 'minecraft:block/bricks'), **k)
    B = f'{A}/models/block/'; gui = lambda s=.6: {'gui': {'rotation': [25, 210, 0], 'translation': [0, 0, 0], 'scale': [s] * 3}}
    save(B + 'crusher.json', M(crusher(False))); save(B + 'crusher_on.json', M(crusher(True))); save(B + 'crusher_drum.json', M(drum()))
    save(B + 'crusher_ore.json', M([P([2, 13, 4], [14, 14, 14], u='ore')], tint=True)); save(B + 'tray_crushed.json', M([P([3, 5, 1], [13, 6.2, 4], u='crush', n='crush_f')], tint=True))
    save(B + 'sifting_table.json', M(table(), render='cutout', particle='minecraft:block/oak_planks'))
    for i in range(4): save(B + f'sifting_bed_{i}.json', M(bed(i), render='cutout', particle='minecraft:block/gravel', tint=True))
    save(B + 'sifter.json', M(sifter(False))); save(B + 'sifter_on.json', M(sifter(True))); save(B + 'sifter_sieve.json', M(sieve(), render='cutout'))
    items(A)
    # as items: the moving parts in place
    def join(name, base, *more):
        m = dict(base)
        for part_, dx, dy in more:
            for e in part_['elements']:
                e = {**e, 'from': [e['from'][0] + dx, e['from'][1] + dy, e['from'][2]], 'to': [e['to'][0] + dx, e['to'][1] + dy, e['to'][2]]}
                if 'rotation' in e: e['rotation'] = {**e['rotation'], 'origin': [8 + dx, 8 + dy, 8]}
                m['elements'] = m['elements'] + [e]
        save(f'{A}/models/item/{name}.json', m)
    join('crusher', M(crusher(False)), (M(drum()), -3.25, 1), (M(drum()), 3.25, 1)); join('sifter', M(sifter(False), render='cutout'), (M(sieve()), 0, 0))
    save(f'{A}/models/item/sifting_table.json', {'parent': 'aof_industry:block/sifting_table'}); save(f'{A}/blockstates/sifting_table.json', {'variants': {'': {'model': 'aof_industry:block/sifting_table'}}})
    for b in ('crusher', 'sifter'):
        save(f'{A}/blockstates/{b}.json', {'variants': {f'facing={d},lit={str(l).lower()}': {'model': f'aof_industry:block/{b}' + ('_on' if l else ''), **({'y': y} if y else {})}
             for l in (False, True) for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
if __name__ == '__main__': write(sys.argv[1])
