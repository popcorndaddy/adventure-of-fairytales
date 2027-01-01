"""The three abandoned workshops (owner approved 31 Dec, previews b8d.py) as real blocks: the approved layouts are run again with a
builder that writes block states instead of preview boxes, then checked the way the Blueprints are, and written as structure files
(industry-mod/res/data/aof_industry/structures/workshops). Needs the preview scripts unpacked in $AOF_ART (default /home/user/b1).
python3 workshops.py [preview.png]"""
import gzip, os, struct, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from build import B, st
from check import check
from world import parse
ART = os.environ.get('AOF_ART', '/home/user/b1')
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../../industry-mod/res/data/aof_industry/structures/workshops')
VB = 'minecraft:block/'
FACE = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west'}; OPP = {'n': 'south', 's': 'north', 'e': 'west', 'w': 'east'}
SIDE = {'dirt': 'grass_block', 'barrel_side': 'barrel[facing=up]', 'crafting_table_front': 'crafting_table', 'basalt_side': 'basalt[axis=y]', 'crimson_nylium_side': 'crimson_nylium', 'magma': 'magma_block',
        'hay_block_side': 'hay_block[axis=y]', 'chorus_flower': 'chorus_flower[age=5]', 'spruce_log': 'spruce_log[axis=y]', 'stripped_spruce_log': 'stripped_spruce_log[axis=y]', 'purpur_pillar': 'purpur_pillar[axis=y]'}
STAIRS = {'spruce_planks': 'spruce', 'dark_oak_planks': 'dark_oak', 'cobblestone': 'cobblestone', 'polished_blackstone': 'polished_blackstone', 'polished_blackstone_bricks': 'polished_blackstone_brick', 'purpur_block': 'purpur', 'end_stone_bricks': 'end_stone_brick'}
MODELS = {'emberforge': 'aof_industry:ember_boiler', 'press': 'aof_industry:mechanical_press', 'smelter3_cinderite': 'aof_industry:cinderite_hearth_smelter', 'smelter3_voidstone': 'aof_industry:void_hearth_smelter'}


class Rec:
    """Takes the preview builder's calls and sets blocks."""
    def __init__(s): s.b = B(); s.cubes = s.b.b; s.els = []; s.nbt = {}
    def put(s, x, y, z, v): s.b.set(x, y, z, v)
    def cube(s, x, y, z, t):
        t = t if isinstance(t, dict) else {'side': t}; n = t['side']
        if n == 'v2:voidstone_ore': s.put(x, y, z, 'aof_industry:voidstone_ore'); return
        n = n.split('/')[-1]; s.put(x, y, z, 'minecraft:' + (SIDE.get(n, n) if n != 'dirt' or 'grass' in t.get('top', '') else 'dirt'))
    def rm(s, x, y, z): s.b.b.pop((x, y, z), None)
    def at(s, *a, **k): pass
    def box(s, *a, **k): pass
    def model(s, path, x, y, z): s.put(x, y, z, MODELS[path.split('/')[-1][:-5]] + '[facing=north,lit=false]')
    def stair(s, x, y, z, tex, high): s.put(x, y, z, st(STAIRS[tex.split('/')[-1]] + '_stairs', facing=FACE[high], half='bottom'))
    def slab(s, x, y, z, tex, top=False): s.put(x, y, z, st({'nether_brick': 'nether_brick', 'stone_bricks': 'stone_brick'}.get(tex.split('/')[-1], STAIRS.get(tex.split('/')[-1], '')) + '_slab', type='top' if top else 'bottom'))
    def pane(s, x, y, z, axis, tex=None): s.put(x, y, z, 'minecraft:glass_pane')
    def cross(s, x, y, z, tex):
        n = tex.split('/')[-1]; s.put(x, y, z, 'minecraft:' + {'v2:fern_t': 'fern', 'crimson_roots': 'crimson_roots'}.get(n, n))
    def carpet(s, x, y, z, tex): s.put(x, y, z, 'minecraft:' + {'moss_block': 'moss_carpet', 'brown_wool': 'brown_carpet'}[tex.split('/')[-1]])
    def vine(s, x, y, z, side):
        """The preview draws it on the wall's own face; a real vine hangs in the block outside it."""
        dx, dz = {'w': (-1, 0), 'e': (1, 0), 'n': (0, -1), 's': (0, 0)}[side]; to = {'w': 'east', 'e': 'west', 'n': 'south', 's': 'north'}[side]; p = (x + dx, y, z + dz)
        if p not in s.b.b: s.put(*p, st('vine', **{k: str(k == to).lower() for k in ('north', 'south', 'east', 'west', 'up')}))
    def lantern(s, x, y, z, tex='lantern', hang=True): s.put(x, y, z, st(tex.split('/')[-1], hanging=str(hang).lower()))
    def chest(s, x, y, z): s.put(x, y, z, 'minecraft:chest[facing=north,type=single]')
    def lectern(s, x, y, z): s.put(x, y, z, 'minecraft:lectern[facing=north,has_book=true]')
    def save(s, name): s.b.finish(); DONE[name] = s


DONE = {}
def helpers(g):
    def logx(b, x, y, z, n='spruce_log', top=None): b.put(x, y, z, st(n, axis='x'))
    def logz(b, x, y, z, n='spruce_log', top=None): b.put(x, y, z, st(n, axis='z'))
    def trap(b, x, y, z, side, tex=None):
        """An open trapdoor lying against the block on its 'side'."""
        b.put(x, y, z, st('spruce_trapdoor', facing=OPP[side], half='bottom', open='true'))
    def fence(b, x, y, z, arms=(), tex=''): b.put(x, y, z, 'minecraft:' + ('nether_brick_fence' if 'nether' in tex else 'spruce_fence'))
    def door_open(b, x, y, z):
        for h, d in (('lower', 0), ('upper', 1)): b.put(x, y + d, z, st('spruce_door', facing='south', half=h, hinge='left', open='true'))
    def anvil(b, x, y, z): b.put(x, y, z, 'minecraft:chipped_anvil[facing=east]')
    def grindstone(b, x, y, z): b.put(x, y, z, 'minecraft:grindstone[face=floor,facing=north]')
    def cauldron(b, x, y, z, fill=None): b.put(x, y, z, 'minecraft:lava_cauldron' if fill and 'lava' in fill else 'minecraft:water_cauldron[level=3]')
    def plant(b, x, y, z, tex): b.cross(x, y, z, tex)
    def pot(b, x, y, z, flower): pass
    g.update(logx=logx, logz=logz, trap=trap, fence=fence, door_open=door_open, anvil=anvil, grindstone=grindstone, cauldron=cauldron, plant=plant, pot=pot)


def run():
    src = open(ART + '/b8d.py', encoding='utf8').read(); head, body = src.split('# ======================= Overworld', 1)
    g = {'B': Rec, 'VB': VB, 'O': ART + '/v2', 'math': __import__('math'), 'json': __import__('json')}
    mat = lambda n, top=None, bottom=None: {'side': VB + n, 'top': VB + (top or n), 'bottom': ''}
    g.update(M=mat, mat=mat, LOG=mat('spruce_log'), PL=VB + 'spruce_planks', GR={'side': VB + 'dirt', 'top': 'v2:grass_t', 'bottom': ''}); helpers(g)
    exec(compile('# Overworld' + body, 'b8d', 'exec'), g)
    # ---- what the previews drew as loose boxes
    w, n, e = DONE['workshop_overworld2'], DONE['workshop_nether2'], DONE['workshop_end2']
    for x in (2, 3, 7, 8): w.put(x, 1, -1, 'minecraft:rooted_dirt'); w.put(x, 2, -1, 'minecraft:' + ('poppy' if x % 2 else 'dandelion'))      # window boxes: earth held by open trapdoors
    for x in (2, 3, 7, 8): w.put(x, 1, -2, st('spruce_trapdoor', facing='north', half='bottom', open='true'))
    for x in (1, 4, 6, 9): w.put(x, 2, -1, st('spruce_trapdoor', facing='north', half='bottom', open='true'))       # shutters, folded back against the wall
    w.put(5, 2, 3, 'minecraft:spruce_pressure_plate'); w.put(6, 1, 3, 'minecraft:brown_carpet')
    for z in (5, 6): w.rm(1, 3, z); w.put(1, 3, z, st('spruce_trapdoor', facing='east', half='top', open='false'))       # shelves on the wall, with a pot and a candle
    w.put(1, 4, 5, 'minecraft:potted_azure_bluet'); w.put(1, 4, 6, 'minecraft:candle[candles=2,lit=false]')
    for (x, z) in ((2, 0), (8, 0), (0, 2), (0, 6), (10, 2), (10, 6)): n.put(x, 3, z, 'minecraft:iron_bars')
    for x in (4, 6): n.put(x, 3, 0, st('polished_blackstone_brick_stairs', facing='west' if x == 4 else 'east', half='top'))
    for x in (4, 5, 6):
        for z in (3, 4): n.put(x, 0, z, 'minecraft:lava[level=0]'); n.put(x, -1, z, 'minecraft:polished_blackstone')
    n.put(5, 4, 4, 'minecraft:chain[axis=y]'); n.put(5, 3, 4, 'minecraft:cauldron')
    n.put(4, 5, 4, 'minecraft:basalt[axis=x]')                                                                        # what's left of the beam the ladle hangs from
    for (x, z) in ((0, 0), (8, 0), (0, 8), (8, 8)): e.put(x, 1, z, 'minecraft:purpur_pillar[axis=y]')               # the corner pillars stand past the floor's edge
    for y in (2, 3): e.put(4, y, 4, 'minecraft:purpur_pillar[axis=y]')
    e.put(4, 4, 4, 'aof_industry:broken_telescope[facing=north]')
    for (x, z) in ((2, 2), (6, 2), (2, 6)): e.put(x, 2, z, 'minecraft:end_rod[facing=up]')
    for d in (w, n, e): d.b.finish()
    for r, kind, zone, k in ((w, 'suspicious_gravel', lambda x, z: z <= -2 and 3 <= x <= 7, 3), (n, 'suspicious_gravel', lambda x, z: z <= -1, 3), (e, 'suspicious_sand', lambda x, z: z <= 0, 3)):       # a few brushable blocks in the ground out front
        b = r.b.b; spots = sorted(p for p, s in b.items() if p[1] == 0 and zone(p[0], p[2]) and (p[0], 1, p[2]) not in b and parse(s)[0].split(':')[1] in ('dirt_path', 'gravel', 'coarse_dirt', 'grass_block', 'netherrack', 'blackstone', 'end_stone', 'rooted_dirt', 'polished_blackstone', 'soul_soil', 'crimson_nylium'))
        for i in range(k): b[spots[(i * 2 + 1) * len(spots) // (k * 2)]] = f'minecraft:{kind}[dusted=0]'
    return w, n, e


def trim(r, kind):
    """Leaves out the flat ground the previews stood on: the land it's built in takes its place. Loose ends the previews hid are tidied."""
    b = r.b.b; x0, x1, z0, z1 = {'overworld': (0, 10, 0, 7), 'nether': (0, 10, 0, 8), 'end': (-2, 10, -2, 10)}[kind]
    for (x, y, z), s in list(b.items()):
        nme = parse(s)[0]
        if y == 0 and (x, 1, z) not in b and not (x0 <= x <= x1 and z0 <= z <= z1) and nme in ('minecraft:grass_block', 'minecraft:rooted_dirt', 'minecraft:netherrack', 'minecraft:crimson_nylium', 'minecraft:end_stone', 'minecraft:dirt'): del b[(x, y, z)]
        if nme.endswith('_carpet') and (x, y - 1, z) not in b: del b[(x, y, z)]; continue        # the moss the preview laid over the hole in the roof
        if nme == 'minecraft:chorus_plant': b[(x, y, z)] = st('chorus_plant', down='true', up='true', north='false', south='false', east='false', west='false')
    return r


_DUG = lambda k, i: {'id': 'minecraft:brushable_block', 'LootTable': 'aof_industry:archaeology/workshop'}
NBT = {'minecraft:suspicious_gravel': _DUG, 'minecraft:suspicious_sand': _DUG,
       'minecraft:chest': lambda k, i: {'id': 'minecraft:chest', 'LootTable': f'aof_industry:chests/workshop_{k}' + ('' if i == 0 else '_store')},
       'minecraft:barrel': lambda k, i: {'id': 'minecraft:barrel', 'LootTable': f'aof_industry:chests/workshop_{k}_store'},
       'minecraft:lectern': lambda k, i: {'id': 'minecraft:lectern', 'Page': 0, 'Book': {'id': 'aof_industry:workshop_notes', 'Count': ('b', 1), 'tag': {'Workshop': k}}}}


def tag(v):
    """(type id, bytes) of a value: str, int, ('b', byte), list, dict."""
    s = lambda t: struct.pack('>H', len(t.encode())) + t.encode()
    if isinstance(v, str): return 8, s(v)
    if isinstance(v, tuple): return 1, struct.pack('>b', v[1])
    if isinstance(v, int): return 3, struct.pack('>i', v)
    if isinstance(v, list):
        it = [tag(x) for x in v]; return 9, struct.pack('>bi', it[0][0] if it else 0, len(it)) + b''.join(x[1] for x in it)
    out = b''
    for k, x in v.items(): t, d = tag(x); out += struct.pack('>b', t) + s(k) + d
    return 10, out + b'\0'


def write(r, kind):
    b = {k: v for k, v in r.b.b.items() if 'air' not in parse(v)[0].split(':')[1].split('_')}
    o = [min(k[i] for k in b) for i in range(3)]; size = [max(k[i] for k in b) - o[i] + 1 for i in range(3)]
    pal, at, blocks, seen = [], {}, [], {}
    inside = {'overworld': (1, 9, 1, 6, 1, 4), 'nether': (1, 9, 1, 7, 1, 7), 'end': (0, 8, 0, 8, 2, 6)}[kind]           # rooms are cleared of whatever the land had there
    for x in range(inside[0], inside[1] + 1):
        for z in range(inside[2], inside[3] + 1):
            for y in range(inside[4], inside[5] + 1): b.setdefault((x, y, z), 'minecraft:air')
    for (x, y, z), s in sorted(b.items(), key=lambda t: (t[0][1], t[0][2], t[0][0])):
        if s not in at: n, p = parse(s); at[s] = len(pal); pal.append({'Name': n, **({'Properties': p} if p else {})})
        e = {'state': at[s], 'pos': [x - o[0], y - o[1], z - o[2]]}; n = parse(s)[0]
        if n in NBT: e['nbt'] = NBT[n](kind, seen.get(n, 0)); seen[n] = seen.get(n, 0) + 1
        blocks.append(e)
    os.makedirs(OUT, exist_ok=True); t, d = tag({'DataVersion': 3465, 'size': size, 'palette': pal, 'blocks': blocks, 'entities': []})
    with open(f'{OUT}/{kind}.nbt', 'wb') as f: f.write(gzip.compress(b'\x0a\0\0' + d, mtime=0))
    print(kind, 'size', size, 'lowest layer', o[1], len(blocks), 'blocks')


if __name__ == '__main__':
    for r, k in zip(run(), ('overworld', 'nether', 'end')):
        for p in check(r.b): print(k, p)
        trim(r, k); write(r, k)
        if len(sys.argv) > 1: r.b.render(scale=15, size=(900, 700), yaw=35).save(f'{sys.argv[1]}_{k}.png')
