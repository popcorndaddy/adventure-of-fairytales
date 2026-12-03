"""Post-process exported structure .nbt files so they sit in the world naturally:
crop the deep ground slab, bevel the ground sheet's edge, drop uncovered explicit air (pits),
remove unsupported vines/chains/lanterns, swap the gate portcullis for raised iron bars,
and wrap placed mobs in aof_buddies:spawn_marker (spawned on first tick, not during worldgen)."""
import sys, json, glob, os, collections
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); import tnbt
SOIL = {'grass_block','dirt','coarse_dirt','rooted_dirt','podzol','mycelium','sand','red_sand','gravel','snow_block','mud','moss_block','dirt_path','clay'}
PLANT = {'grass','short_grass','tall_grass','fern','large_fern','poppy','dandelion','allium','azure_bluet','oxeye_daisy','cornflower','lily_of_the_valley',
         'red_tulip','orange_tulip','white_tulip','pink_tulip','blue_orchid','sweet_berry_bush','dead_bush','pink_petals','moss_carpet','snow','sunflower',
         'lilac','rose_bush','peony','brown_mushroom','red_mushroom','torchflower','wither_rose','azalea','flowering_azalea','green_carpet'}
EMPTY = {'air','structure_void','cave_air'}
def short(n): return n.split(':', 1)[1]

def process(nbt_path, k, land):
    r = tnbt.load(nbt_path)
    pal = r['palette'][1][1]; names = [short(c['Name'][1]) for c in pal]
    X, Y, Z = r['size'][1][1]
    W = {}                                             # (x,y,z) -> block compound
    for b in r['blocks'][1][1]: W[tuple(b['pos'][1][1])] = b
    def nm(p):
        b = W.get(p); return None if b is None else names[b['state'][1]]
    def filled(p):
        n = nm(p); return n is not None and n not in EMPTY and n not in PLANT
    def props(b): return pal[b['state'][1]].get('Properties', (10, {}))[1]
    def restate(b, name, pr):
        key = ('minecraft:' + name, tuple(sorted(pr.items())))
        for i, c in enumerate(pal):
            cp = {k: v[1] for k, v in c.get('Properties', (10, {}))[1].items()}
            if c['Name'][1] == key[0] and tuple(sorted(cp.items())) == key[1]: b['state'] = (3, i); return
        c = {'Name': (8, key[0])}
        if pr: c['Properties'] = (10, {k: (8, str(v).lower()) for k, v in pr.items()})
        pal.append(c); names.append(name); b['state'] = (3, len(pal) - 1)
    st = {'crop': 0, 'lost_build': 0, 'pits': 0, 'bevel': 0, 'plants': 0, 'vines': 0, 'chains': 0, 'lanterns': 0, 'portc': 0, 'cogs': 0, 'lichen': 0}
    c = 0
    if land:
        tops = collections.Counter()
        for p in W:
            if nm(p) in SOIL and not nm((p[0], p[1] + 1, p[2])) in SOIL: tops[p[1]] += 1
        kg = max((y for y in tops if tops[y] >= max(tops.values()) * .25), default=k - 1)   # the main ground sheet (highest common soil top)
        kg = min(kg, max(tops, key=tops.get) + 2)
        k = kg + 1; c = max(0, kg - 2); st['ground'] = kg
        # 1. crop the slab under the ground sheet
        for p in [p for p in W if p[1] < c]:
            if nm(p) not in SOIL and nm(p) not in EMPTY: st['lost_build'] += 1
            del W[p]
        st['crop'] = c
        # 2. explicit air below the surface with nothing over it digs pits: drop it
        for p in [p for p in W if p[1] < k and nm(p) == 'air']:
            if not any(filled((p[0], p[1] + d, p[2])) for d in range(1, 6)): del W[p]; st['pits'] += 1
        # 3. bevel the ground sheet's edge so it meets the land instead of ending in a wall
        cols = collections.defaultdict(list)
        for p in W: cols[(p[0], p[2])].append(p[1])
        flat = set()
        for (x, z), ys in cols.items():
            if any(nm((x, y, z)) in SOIL for y in range(c, k)) and not any(filled((x, y, z)) for y in ys if y >= k): flat.add((x, z))
        ground = {xz for xz, ys in cols.items() if any(nm((xz[0], y, xz[1])) in SOIL for y in range(c, k))}
        dist = {}; frontier = [xz for xz in ground if any((xz[0] + dx, xz[1] + dz) not in ground for dx in (-1, 0, 1) for dz in (-1, 0, 1))]
        for xz in frontier: dist[xz] = 0
        for d in (1, 2):
            frontier = [(x + dx, z + dz) for (x, z) in frontier for dx in (-1, 0, 1) for dz in (-1, 0, 1) if (x + dx, z + dz) in ground and (x + dx, z + dz) not in dist]
            for xz in frontier: dist.setdefault(xz, d)
        for (x, z), d in dist.items():
            if (x, z) not in flat: continue
            for y in range(c + d, k):
                if nm((x, y, z)) in SOIL: del W[(x, y, z)]; st['bevel'] += 1
        # exposed dirt left by the bevel grows grass, where the structure has grass at all
        if any(nm(p) == 'grass_block' for p in W):
            gid = None
            for p in [p for p in W if nm(p) in ('dirt', 'coarse_dirt', 'rooted_dirt')]:
                if not filled((p[0], p[1] + 1, p[2])):
                    restate(W[p], 'grass_block', {'snowy': False})
    # 4. plants left standing on nothing
    for p in sorted([p for p in W if nm(p) in PLANT], key=lambda p: p[1]):
        below = (p[0], p[1] - 1, p[2])
        if p in W and not (filled(below) or nm(below) in PLANT): del W[p]; st['plants'] += 1
    # 5. supports: portcullis -> raised iron bars; gate cogs go; chains, lanterns, vines, lichen must hang off something
    portc = [p for p in W if nm(p) == 'iron_portcullis']
    for p in portc:
        f = props(W[p]).get('facing', (8, 'south'))[1]; ax = f in ('north', 'south')
        restate(W[p], 'iron_bars', {'east': ax, 'west': ax, 'north': not ax, 'south': not ax, 'waterlogged': False}); st['portc'] += 1
    for p in [p for p in W if nm(p) in ('cogwheel', 'large_cogwheel', 'shaft')]:
        if any(abs(p[0] - q[0]) <= 6 and abs(p[2] - q[2]) <= 6 and abs(p[1] - q[1]) <= 6 for q in portc): del W[p]; st['cogs'] += 1
    for _ in range(3):
        for p in sorted([p for p in W if nm(p) == 'chain' and props(W[p]).get('axis', (8, 'y'))[1] == 'y'], key=lambda p: -p[1]):
            if not filled((p[0], p[1] + 1, p[2])): del W[p]; st['chains'] += 1
        for p in [p for p in W if nm(p) in ('lantern', 'soul_lantern')]:
            up, dn = filled((p[0], p[1] + 1, p[2])), filled((p[0], p[1] - 1, p[2]))
            hang = props(W[p]).get('hanging', (8, 'false'))[1] == 'true'
            if (hang and up) or (not hang and dn): continue
            if up or dn: restate(W[p], nm(p), {'hanging': up and not dn, 'waterlogged': False})
            else: del W[p]; st['lanterns'] += 1
        for p in sorted([p for p in W if nm(p) == 'vine'], key=lambda p: -p[1]):
            above = (p[0], p[1] + 1, p[2])
            if not (filled(above) or nm(above) == 'vine'): del W[p]; st['vines'] += 1
        for p in [p for p in W if nm(p) == 'glow_lichen']:
            pr = {kk: v[1] for kk, v in props(W[p]).items()}
            sides = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
            ok = {d: filled((p[0] + v[0], p[1] + v[1], p[2] + v[2])) for d, v in sides.items()}
            if not any(pr.get(d) == 'true' and ok[d] for d in sides):
                if any(ok.values()):
                    restate(W[p], 'glow_lichen', {**{d: ok[d] for d in sides}, 'waterlogged': False})
                else: del W[p]; st['lichen'] += 1
    # 6. write back, shifted by the crop
    blocks = []
    for (x, y, z), b in W.items():
        b['pos'] = (9, (3, [x, y - c, z])); blocks.append(b)
    r['blocks'] = (9, (10, blocks)); r['size'] = (9, (3, [X, Y - c, Z]))
    ents = []
    for e in r['entities'][1][1]:
        bp = e['blockPos'][1] if e['blockPos'][0] == 11 else e['blockPos'][1][1]
        if bp[1] < c: continue
        e['blockPos'] = (9, (3, [bp[0], bp[1] - c, bp[2]])) if e['blockPos'][0] == 9 else (11, [bp[0], bp[1] - c, bp[2]])
        pp = e['pos'][1][1]; e['pos'] = (9, (6, [pp[0], pp[1] - c, pp[2]]))
        inner = e['nbt'][1]
        if inner['id'][1] != 'aof_buddies:spawn_marker':
            outer = {'id': (8, 'aof_buddies:spawn_marker'), 'Spawn': (10, dict(inner)), 'Pos': inner.get('Pos', (9, (6, list(pp))))}
            outer['Pos'] = (9, (6, [pp[0], pp[1] - c, pp[2]]))
            e['nbt'] = (10, outer)
        ents.append(e)
    r['entities'] = (9, (10, ents))
    tnbt.save(nbt_path, r)
    st['start'] = -(k - c)
    return st

if __name__ == '__main__':
    D = sys.argv[1]
    for jp in sorted(glob.glob(D + '/worldgen/structure/*.json')):
        J = json.load(open(jp)); name = os.path.basename(jp)[:-5]
        pool = json.load(open(D + '/worldgen/template_pool/' + J['start_pool'].split(':')[1] + '.json'))
        land = J['project_start_to_heightmap'] != 'OCEAN_FLOOR_WG'; k = -J['start_height']['absolute']
        starts = []
        for el in pool['elements']:
            loc = el['element']['location'].split(':')[1]
            st = process(D + '/structures/' + loc + '.nbt', k, land); starts.append(st['start'])
            print(name, loc, {a: b for a, b in st.items() if b})
        if land:
            J['start_height'] = {'absolute': max(starts)}; J['terrain_adaptation'] = 'beard_thin'
            json.dump(J, open(jp, 'w'), indent=2)
