"""The Ember Engine and the press's shape plates, drawn by hand:  python3 engine.py <assets/aof_industry folder>

A small beam engine: fuel burns in the open brick firebox, the boiler behind it fills the cylinder, the piston rocks the
beam and the beam turns the flywheel. Brick, iron and oak, the same family as the crucible, Crusher and Sifter. Everything
moves in one plane (about z), drawn facing north. Shape plates lie on the press bed; the metal fills the cut-out shape."""
import os, sys
H = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, H + '/..'); sys.path.insert(0, H + '/../crucible'); sys.path.insert(0, H + '/../sifting')
from hand import model, pack, save
from sifting import INK, P, G as KIT
G = {
 # firebox: two brick piers, an iron lintel, the fire open between them
 'pier':   ["feZ", "cbb", "ZdZ", "dcb", "544"], 'pier_r': ["Zfe", "bbc", "ZZd", "bdc", "443"], 'pier_i': ["ZbZ", "zzZ", "zbz", "Zzz", "222"],
 'lintel': ["65655655", "43443433"], 'hearth': ["12112112", "21221121", "11212211"], 'back': ["11111111", "12111211", "11211121"],
 'base_s': ["fedZeddZfed", "cbbZcbaZcbb", "ZzzZzZzzZzz", "edZfeddZedc", "44344344334"], 'base_b': KIT['base_b'] + ["44344344334433"], 'base_t': KIT['base_t'],
 'coal':   ["lkmlkkml", "kmlkmklk", "mklkklmk"], 'coal_f': ["kmlkmlkk", "lkkmkklm"], 'coal_s': ["kml", "mkk"],
 'ember':  ["rqsrtqsr", "qsrtsrqs", "srqsrtrq"], 'ember_f': ["rstrqsrq", "qrqsrqrr"], 'ember_s': ["rsq", "qrr"],
 # boiler: riveted iron plates with a brass band
 'boil_s': ["66565665656", "54454i54454", "4x444h44444", "44344h44344", "43444g4443x", "33433g33433", "32233g33223"], 'boil_t': ["6565i65656", "5554h55545", "5455h54555", "5554h55545", "6555h55565", "5545h55455", "5554h55545", "5455h55554", "5545g54555", "4544g45444"],
 'boil_f': ["2665566552", "6544444453", "5444334443", "5443x33443", "4443333433", "4344334433", "2333333322"], 'boil_side': ["55545", "43433"],
 'stack':  ["654", "543", "643", "432"], 'stack_t': ["656", "616", "565"], 'stack_r': ["66565", "44343"], 'stack_rt': ["66565", "61116", "51115", "61116", "56565"],
 # cylinder, beam, column, rods
 'cyl':    ["6665", "i%hg", "5443", "5443", "544x", "ihhg", "4332"], 'cyl_s': ["665", "ihg", "543", "443", "543", "ihg", "332"], 'cyl_t': ["5665", "6116", "5665"],
 'col':    ["87", "8Y", "7Y", "8S", "7Y", "8Y", "7S", "7Y", "8Y", "7Y", "YS"], 'col_s': ["7Y", "YS", "7S", "YS", "YS", "7S", "YS", "SR", "YS", "YS", "SR"],
 'beam':   ["6588788887856", "43YY7Y7YYY732"], 'beam_t': ["6688788788866"], 'beam_b': ["43SYSYSSYS332"], 'beam_e': ["6", "3"], 'pin': ["ih", "hg"],
 'rod':    ["6", "5", "5", "4", "5", "4"], 'rod_e': ["5"],
 # flywheel: a heavy iron rim with worn edge
 'rim':    ["%$##"], 'rim_o': ["%%$%", "#$#@"], 'rim_i': ["@!@@", "!!@!"], 'rim_s': ["$", "#"], 'spoke': ["5", "4", "4"], 'spoke_s': ["43", "32", "32"],
 'hub':    ["665", "6ih", "5hg"], 'hub_s': ["655", "432", "543"], 'crank': ["65", "5i", "43"], 'crank_s': ["5", "4", "3"],
 # shape plates: worn iron with the shape cut in
 'sh_e':   ["@#@@#@@@"], 'sh_gear': ["#@##@##@", "#0#00#0#", "@#0000#@", "#00##00#", "@00##00@", "#@0000##", "@0#00@0#", "@##@###$"], 'sh_wire': ["#@##@##@", "##0000@#", "@0###@0#", "#0#00#0#", "@0#00@0@", "#0#@##0#", "@#0000@#", "@##@##0$"],
 'in_gear': ["........", ".O.NN.O.", "..POOO..", ".OO..ON.", ".OO..ON.", "..OOON..", ".N.MN.M.", "........"], 'in_wire': ["........", "..POOO..", ".P....O.", ".O.PO.N.", ".O.ON.N.", ".O....M.", "..NNNM..", "......M."],
 'ingot_t': ["PQPPO", "PPOPO", "OOONN"], 'ingot_f': ["OPOON", "NNMNM"], 'ingot_s': ["PON", "NMM"], 'plate_t': ["QQQQQQ", "QNNNNQ", "OOOOOO", "OOOOOO", "OOOOOO", "QOOOOQ", "PPPPPP"], 'plate_w': ["QNNNNNP", "QOOOOOP", "QOOOOOP", "QOOOOOP", "QOOOOOP", "QOOOOOP"], 'plate_e': ["OONONM"], 'plate_e7': ["OONONNM"],
}
def body(lit, coal):
    """Everything that stands still. coal: how high the fuel is heaped (0 none to 1)."""
    e = [P([1, 0, 1], [4, 5, 5], n='pier', s='pier', w='pier', e='pier_i', u='pier'), P([12, 0, 1], [15, 5, 5], n='pier_r', s='pier', e='pier', w='pier_i', u='pier'),
         P([4, 3.5, 1], [12, 5, 5], n='lintel', u='lintel', d='hearth'), P([4, 0, 1], [12, .5, 5], n='hearth', u='hearth'),
         P([1, 0, 5], [15, 5, 15], n='base_b', s='base_b', e='base_s', w='base_s', u='base_t'), P([4, .5, 4.9], [12, 3.5, 5], n='back'),
         P([3, 5, 5], [13, 11, 15], n='boil_f', s='boil_f', e='boil_s', w='boil_s', u='boil_t'), P([4, 11, 5.5], [12, 12, 14.5], n='boil_side', s='boil_side', e='boil_side', w='boil_side', u='boil_t'),
         P([9, 12, 10], [12, 15, 13], n='stack', s='stack', e='stack', w='stack'), P([8.5, 15, 9.5], [12.5, 16, 13.5], n='stack_r', s='stack_r', e='stack_r', w='stack_r', u='stack_rt', d='stack_rt'),
         P([11, 5, 1.5], [15, 11, 4.5], n='cyl', s='cyl', e='cyl_s', w='cyl_s', u='cyl_t'),
         P([8.5, 5, 3.5], [10.5, 15, 5], n='col', s='col', e='col_s', w='col_s', u='pin_col')]
    if coal:
        k = 'ember' if lit else 'coal'
        e.append(P([4.2, .5, 1.6], [11.8, .5 + 2.4 * coal, 4.9], n=k + '_f', u=k, e=k + '_s', w=k + '_s'))
    return e
G['pin_col'] = ["8Y"]
def flywheel():
    out = []
    for a, g in ((0, 0), (45, .06)):                                  # the turned half is a hair thinner, so the laps don't flicker
        for fr, to in (([6.1, 11.5, 2 + g], [9.9, 12.6 - g, 4 - g]), ([6.1, 3.4 + g, 2 + g], [9.9, 4.5, 4 - g])): out.append((P(fr, to, n='rim', s='rim', u='rim_o', d='rim_i' if fr[1] > 8 else 'rim_o', e='rim_s', w='rim_s'), a))
        for fr, to in (([3.4 + g, 6.1, 2 + g], [4.5, 9.9, 4 - g]), ([11.5, 6.1, 2 + g], [12.6 - g, 9.9, 4 - g])): out.append((P(fr, to, n='rim_v', s='rim_v', u='rim_s', d='rim_s', e='rim_ov', w='rim_ov'), a))
    for fr, to in (([7.5, 4.5, 2.5], [8.5, 11.5, 3.5]),): out.append((P(fr, to, n='spoke', s='spoke', e='spoke', w='spoke'), 0)); out.append((P(fr, to, n='spoke', s='spoke', e='spoke', w='spoke'), 45)); out.append((P(fr, to, n='spoke', s='spoke', e='spoke', w='spoke'), -45))
    out.append((P([4.5, 7.5, 2.5], [11.5, 8.5, 3.5], n='spoke_h', s='spoke_h', u='spoke_h', d='spoke_h'), 0))
    out += [(P([6.5, 6.5, 1.5], [9.5, 9.5, 4.5], n='hub', s='hub', e='hub_s', w='hub_s', u='hub_s', d='hub_s'), 0), (P([7.4, 10, 1], [8.6, 11.2, 2.5], n='pin', u='pin', d='pin', e='pin', w='pin'), 0)]
    return out
G['rim_v'] = ["%", "$", "#", "#"]; G['rim_ov'] = ["%#", "%$", "$#", "%@"]; G['spoke_h'] = ["4545444"]
beam = lambda: [P([1.5, 7.25, 1.4], [14.5, 8.75, 2.9], n='beam', s='beam', u='beam_t', d='beam_b', e='beam_e', w='beam_e'), P([7, 7, 1.1], [9, 9, 3.6], n='pin', u='pin', d='pin', e='pin', w='pin')]
rod = lambda: [P([7.6, 0, 1.6], [8.4, 1, 2.4], n='rod', s='rod', e='rod', w='rod')]
G.update({
 # the open press: iron foot, oak block with iron straps, a worn steel bed, a C-shaped iron frame and the ram
 'p_foot': ["5565565555655565", "3343433343334333"], 'p_foot_t': ["5655565556555655", *["4544454445444544", "4454445444544454"] * 7, "4434443444344434"],
 'p_oak': ["65878878878856", "437YY7YY7YY734"], 'p_oak_s': ["65878878878856", "437Y7YY7YY7734"], 'p_oak_t': ["6588788887885" + "6", *["548778777877" + "45", "547Y7YY7YY7745"] * 6, "43YSYYSYSYYS34"],
 'p_bed_e': ["$#$$#$##$#$#"], 'p_bed_s': ["$#$##$#$##$"], 'p_bed': ["$%%$%%%$%%%$", "%$$#$$$$#$$#", "%$##@####@$#", "$$#@#@@#@##@", "%$@#@@@@#@$#", "$#@@#@@@@#$#", "%$#@@@#@@#$@", "$$@#@@@@#@##", "%$##@#@@##$#", "$#$#$$#$$#$@", "@#@@#@@#@@#@"],
 'p_col': ["65555554", "54444443", "5x4444x3", "54433443", "54333343", "54333343", "54433443", "5x4444x3"], 'p_col_s': ["554", "443", "4x3", "443", "433", "443", "4x3", "432"], 'p_col_b': ["55555554", "44444443", "4x4444x3", "44444443", "44434443", "44444433", "4x4444x3", "33333332"],
 'p_cheek': ["87", "7Y", "8Y", "7S", "7Y", "YS", "SR"], 'p_gus': ["5544", "4433", "3332"], 'p_gus_s': ["54", "43", "32"],
 'p_arm': ["655556", "544444", "544443", "433332"], 'p_arm_s': ["656555655556", "5x444ii444x4", "544443h44443", "433332g33332"], 'p_arm_t': ["665656", "565455", "555455", "545555", "566665", "561165", "561165", "566665", "545554", "565544", "555545", "454444"], 'p_arm_d': ["443434", "343333", "333433", "343333", "333333", "331133", "331133", "333333", "343333", "333433", "343333", "333333", "323232"],
 'p_ram': ["%$%%$%%$", "#@##@##@"], 'p_ram_t': ["65566556", "54454445", "54555545", "64566545", "54566544", "54555545", "54445444", "45544554"], 'p_ram_d': ["$#$$#$$#", "#@#@##@#", "$#@##@#$", "#@#@@#@#", "#@#@@#@#", "$#@##@#$", "#@#@##@#", "$#$#$$#$"],
 'p_neck': ["%@", "$!", "%@", "$!", "%@"], 'p_whl': ["6556", "ihhg"], 'p_whl_t': ["6556", "5hg5", "5hg5", "6554"],
})
# each tier's trim: what the oak and the brass fittings are made of
TIERS = {'': {}, 'iron_': {'R': (44, 45, 50), 'S': (78, 80, 86), 'Y': (112, 114, 120), '7': (146, 148, 152), '8': (186, 188, 190)},
         'emberbrass_': {'R': (74, 36, 20), 'S': (120, 62, 30), 'Y': (162, 88, 40), '7': (196, 116, 56), '8': (224, 156, 88), 'g': (120, 62, 30), 'h': (176, 98, 44), 'i': (232, 172, 104)},
         'moonsilver_': {'R': (48, 54, 92), 'S': (82, 92, 142), 'Y': (122, 136, 188), '7': (162, 176, 218), '8': (206, 216, 242), 'g': (82, 92, 142), 'h': (146, 160, 208), 'i': (220, 228, 250)}}
def press(B, M):
    """The press stands open at the front so the metal on its bed shows. The ram slides in y; its wheel turns on the screw."""
    body = [P([0, 0, 0], [16, 2, 16], n='p_foot', s='p_foot', e='p_foot', w='p_foot', u='p_foot_t', d='p_foot_t'), P([1, 2, 1], [15, 4, 15], n='p_oak', s='p_oak', e='p_oak_s', w='p_oak_s', u='p_oak_t'),
        P([2, 4, 2], [14, 5, 13], n='p_bed_e', s='p_bed_e', e='p_bed_s', w='p_bed_s', u='p_bed'), P([4, 4, 13], [12, 12, 16], n='p_col', s='p_col_b', e='p_col_s', w='p_col_s'),
        P([3, 4, 13.5], [4, 11, 15.5], w='p_cheek', n='p_cheek', s='p_cheek', u='p_cheek'), P([12, 4, 13.5], [13, 11, 15.5], e='p_cheek', n='p_cheek', s='p_cheek', u='p_cheek'),
        P([6, 9, 11.5], [10, 12, 13], n='p_gus', e='p_gus_s', w='p_gus_s', d='p_gus'), P([5, 12, 4], [11, 16, 16], n='p_arm', s='p_arm', e='p_arm_s', w='p_arm_s', u='p_arm_t', d='p_arm_d')]
    for tier in TIERS: save(B + tier + 'mechanical_press.json', {**M(body), 'textures': {'s': f'aof_industry:block/{tier}mechanical_press', 'particle': f'aof_industry:block/{tier}mechanical_press'}})
    save(B + 'mechanical_press_head.json', M([P([4, 10, 4], [12, 11.5, 12], n='p_ram', s='p_ram', e='p_ram', w='p_ram', u='p_ram_t', d='p_ram_d'), P([7, 11.5, 7], [9, 16.5, 9], n='p_neck', s='p_neck', e='p_neck', w='p_neck')]))
    save(B + 'mechanical_press_wheel.json', M([P([6, 16, 6], [10, 17.2, 10], n='p_whl', s='p_whl', e='p_whl', w='p_whl', u='p_whl_t', d='p_whl_t'), P([4.5, 16.3, 7.5], [11.5, 16.9, 8.5], n='spoke_h', s='spoke_h', u='spoke_h', d='spoke_h', e='rod_e', w='rod_e')]))
    for s in ('gear', 'wire'):
        save(B + f'press_shape_{s}.json', M([P([4, 5, 4], [12, 6, 12], n='sh_e', s='sh_e', e='sh_e', w='sh_e', u='sh_' + s)])); save(B + f'press_metal_{s}.json', M([P([4, 6.03, 4], [12, 6.04, 12], u='in_' + s)], render='cutout', tint=True))
    save(B + 'press_ingot.json', M([P([5.5, 5, 6.5], [10.5, 6.6, 9.5], u='ingot_t', n='ingot_f', s='ingot_f', e='ingot_s', w='ingot_s')], tint=True)); save(B + 'press_plate.json', M([P([5, 5, 4.5], [11, 5.7, 11.5], u='plate_t', n='plate_e', s='plate_e', e='plate_e7', w='plate_e7'), P([4.5, 5, 5], [11.5, 5.68, 11], u='plate_w', n='plate_e7', s='plate_e7', e='plate_e', w='plate_e')], tint=True))
def write(A):
    im, at = pack(G, size=128, pal=INK); im.save(f'{A}/textures/block/ember_engine.png')
    for tier, trim in TIERS.items(): pack(G, size=128, pal={**INK, **trim})[0].save(f'{A}/textures/block/{tier}mechanical_press.png')
    B = f'{A}/models/block/'
    M = lambda els, **k: model([e if isinstance(e[0], tuple) else (e, 0) for e in els], at, 'aof_industry:block/ember_engine', k.pop('particle', 'minecraft:block/bricks'), **k)
    save(B + 'ember_engine.json', M(body(False, 0))); save(B + 'ember_engine_coal.json', M(body(False, 1)[-1:])); save(B + 'ember_engine_embers.json', M(body(True, 1)[-1:]))
    save(B + 'ember_engine_wheel.json', M(flywheel())); save(B + 'ember_engine_beam.json', M(beam())); save(B + 'ember_engine_rod.json', M(rod()))
    press(B, M)
    def put(m, dx, dy, dz=0): return [{**e, 'from': [e['from'][0] + dx, e['from'][1] + dy, e['from'][2] + dz], 'to': [e['to'][0] + dx, e['to'][1] + dy, e['to'][2] + dz], **({'rotation': {**e['rotation'], 'origin': [8 + dx, 8 + dy, 8]}} if 'rotation' in e else {})} for e in m['elements']]
    j = M(body(False, 1)); j['elements'] += put(M(flywheel()), -2.8, 0) + put(M(beam()), .3, 6.4) + M([P([4.8, 10.5, .9], [5.6, 14, 1.7], n='rod', s='rod', e='rod', w='rod'), P([12.6, 11, 2.2], [13.4, 14, 3], n='rod', s='rod', e='rod', w='rod')])['elements']
    save(f'{A}/models/item/ember_engine.json', j)
    save(f'{A}/blockstates/ember_engine.json', {'variants': {f'facing={d}': {'model': 'aof_industry:block/ember_engine', **({'y': y} if y else {})} for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    import json
    for tier in TIERS:
        m = json.load(open(B + tier + 'mechanical_press.json'))
        for part_, dy in (('mechanical_press_head', 0), ('mechanical_press_wheel', 0)): m['elements'] += json.load(open(B + part_ + '.json'))['elements']
        save(f'{A}/models/item/{tier}mechanical_press.json', m)
if __name__ == '__main__': write(sys.argv[1])
