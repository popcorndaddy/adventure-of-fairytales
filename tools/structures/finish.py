"""Last pass over finished structure NBTs (after repair.py, before audit.py). What a player notices walking through:

  valuables   gold, quartz, amethyst and the like are mostly swapped for look-alikes (honeycomb for gold, white
              concrete and calcite for quartz, bone blocks for quartz pillars); about one in eight of each stays, so the
              builds keep their accents but are not worth strip-mining
  doorways    lanterns, candles, pots and lamp posts standing in or right in front of a door or doorway are cleared
  windows     a one-block hole through a one-block wall, with wall above and below, is glazed (land builds only)
  rooms       every indoor floor with too little in it is furnished along its walls: storerooms, studies and workrooms on
              the ground floors, barrels, hay, cobwebs and lumber in attics, rubble, moss and webs in ruins, pots,
              pickles and coral in flooded halls. A path through the room is always kept and nothing goes in front of
              doors, ladders, stairs, beds or chests. Some barrels hold a little everyday loot.
  shapes      fences, walls, panes and bars are joined to their neighbours (structure blocks don't update shapes)
Usage: finish.py <file.nbt>...  (prints what it changed)"""
import sys, collections, hashlib, random
sys.path.insert(0, '/tmp'); sys.path.insert(0, '/home/claude/structures')
import tnbt
from audit import is_solid

D4 = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
RUINS = ('thornwatch', 'abandoned_camp', 'deserter_camp', 'bones/')
SEA = ('velmara/',)
SKIP = ('arena', 'gatekeeper_arena')

# valuable -> (look-alike, fraction kept)
VALUE = {
    'minecraft:gold_block': ('minecraft:honeycomb_block', .10), 'minecraft:raw_gold_block': ('minecraft:honeycomb_block', .10),
    'minecraft:diamond_block': ('minecraft:prismarine_bricks', .10), 'minecraft:emerald_block': ('minecraft:oxidized_copper', .10),
    'minecraft:iron_block': ('minecraft:smooth_stone', .12), 'minecraft:netherite_block': ('minecraft:polished_blackstone', .10),
    'minecraft:lapis_block': ('minecraft:blue_terracotta', .15),
    'minecraft:quartz_block': ('minecraft:white_concrete', .12), 'minecraft:smooth_quartz': ('minecraft:white_concrete', .12),
    'minecraft:quartz_bricks': ('minecraft:calcite', .15), 'minecraft:chiseled_quartz_block': ('minecraft:chiseled_stone_bricks', .30),
    'minecraft:quartz_pillar': ('minecraft:bone_block', .12), 'minecraft:quartz_stairs': ('minecraft:diorite_stairs', .15),
    'minecraft:smooth_quartz_stairs': ('minecraft:diorite_stairs', .15), 'minecraft:quartz_slab': ('minecraft:diorite_slab', .15),
    'minecraft:smooth_quartz_slab': ('minecraft:diorite_slab', .15),
    'minecraft:amethyst_block': ('minecraft:purpur_block', .25),
}
# the goddess is a gift and a showpiece: her white stone stays, only her gold is thinned
KEEP_WHITE = ('butterfly_goddess',)

LAND = [('minecraft:barrel', 5), ('minecraft:bookshelf', 3), ('minecraft:crafting_table', 1), ('minecraft:composter', 1), ('minecraft:hay_block', 1),
        ('minecraft:decorated_pot', 1), ('minecraft:cauldron', 1), ('minecraft:loom', 1), ('minecraft:fletching_table', 1), ('minecraft:cartography_table', 1),
        ('minecraft:smithing_table', 1), ('minecraft:potted_fern', 1), ('minecraft:potted_red_tulip', 1), ('minecraft:candle', 1), ('minecraft:chiseled_bookshelf', 1),
        ('minecraft:spruce_slab', 1), ('minecraft:white_wool', 1), ('minecraft:target', .3)]
ATTIC = [('minecraft:barrel', 6), ('minecraft:hay_block', 2), ('minecraft:composter', 1), ('minecraft:decorated_pot', 1), ('minecraft:spruce_slab', 1),
         ('minecraft:stripped_spruce_log', 1), ('minecraft:white_wool', 1), ('minecraft:brown_wool', 1), ('minecraft:bookshelf', 1), ('minecraft:cobweb', 2)]
RUIN = [('minecraft:cobweb', 4), ('minecraft:moss_carpet', 3), ('minecraft:cobblestone_slab', 2), ('minecraft:mossy_cobblestone', 1), ('minecraft:barrel', 2),
        ('minecraft:decorated_pot', 1), ('minecraft:gravel', 1), ('minecraft:skeleton_skull', .5), ('minecraft:bookshelf', 1), ('minecraft:stripped_oak_log', 1)]
UNDER = [('minecraft:sea_pickle', 3), ('minecraft:decorated_pot', 2), ('minecraft:barrel', 2), ('minecraft:bookshelf', 1), ('minecraft:tube_coral_fan', 1),
         ('minecraft:brain_coral_fan', 1), ('minecraft:prismarine_slab', 2), ('minecraft:cracked_stone_bricks', 1), ('minecraft:seagrass', 2), ('minecraft:mossy_cobblestone', 1)]
CLUTTER_KEYS = ('lantern', 'candle', 'flower_pot', 'potted_', 'decorated_pot', 'torch')
BLOCKERS = ('door', 'ladder', 'trapdoor', 'stairs', 'bed', 'chest', 'barrel', 'gate', 'lectern', 'furnace', 'smoker', 'anvil', 'brewing', 'spawner',
            'crafting', 'scaffolding', 'vine', 'bell', 'enchanting', 'grindstone', 'stonecutter', 'loom', 'cartography', 'smithing', 'fletching', 'composter')
FURNITURE = ('barrel', 'bookshelf', 'crafting', 'furnace', 'smoker', 'chest', 'loom', 'table', 'hay', 'composter', 'cauldron', 'lectern', 'anvil',
             'pot', 'chair', 'stool', 'bench', 'drawer', 'shelf', 'cabinet', 'crate', 'sack', 'bed', 'candle', 'lantern', 'carpet', 'wool', 'web',
             'pickle', 'coral', 'skull', 'banner', 'sconce', 'cask', 'counter', 'brewing', 'grindstone', 'anvil', 'kitchen', 'basket', 'jar', 'globe')


def h(*a):  # stable per-position randomness
    return int(hashlib.md5(repr(a).encode()).hexdigest()[:8], 16) / 0xffffffff


def finish(path):
    rel = path.split('/structures/')[-1]
    if any(rel.startswith(s) for s in SKIP): return {}
    r = tnbt.load(path)
    pal = r['palette'][1][1]
    X, Y, Z = r['size'][1][1]
    W = {}; B = {}
    for b in r['blocks'][1][1]:
        p = tuple(b['pos'][1][1]); W[p] = b['state'][1]; B[p] = b
    names = [c['Name'][1] for c in pal]
    props = [{k: v[1] for k, v in c.get('Properties', (10, {}))[1].items()} for c in pal]
    pidx = {}
    for i in range(len(pal)): pidx.setdefault((names[i], tuple(sorted(props[i].items()))), i)
    def sid(name, pr):
        key = (name, tuple(sorted((k, str(v).lower()) for k, v in pr.items())))
        if key not in pidx:
            c = {'Name': (8, name)}
            if pr: c['Properties'] = (10, {k: (8, str(v).lower()) for k, v in pr.items()})
            pal.append(c); names.append(name); props.append({k: str(v).lower() for k, v in pr.items()}); pidx[key] = len(pal) - 1
        return pidx[key]
    def nm(p): return names[W[p]] if p in W else None
    def pr(p): return props[W[p]] if p in W else {}
    def short(p): n = nm(p); return n.split(':')[-1] if n else ''
    def setb(p, name, prp=None, nbt=None):
        s = sid(name, prp or {})
        if p in B: B[p]['state'] = (3, s); B[p].pop('nbt', None)
        else: B[p] = {'pos': (9, (3, list(p))), 'state': (3, s)}
        if nbt is not None: B[p]['nbt'] = (10, nbt)
        W[p] = s
    sea = any(rel.startswith(s) for s in SEA)
    ruin = any(k in rel for k in RUINS)
    EMPTYV = 'minecraft:water' if sea else 'minecraft:air'
    low = {}
    for (x, y, z) in W: low[(x, z)] = min(low.get((x, z), 1 << 30), y)
    def inside(p): return 0 <= p[0] < X and 0 <= p[1] < Y and 0 <= p[2] < Z
    def empty(p):
        if p in W: return nm(p) in ('minecraft:air', 'minecraft:cave_air', 'minecraft:water')
        return inside(p) and (sea or p[1] > low.get((p[0], p[2]), 1 << 30))
    def solid(p): return is_solid(nm(p))
    st = collections.Counter()

    # ---- valuables
    for p in list(W):
        n = nm(p)
        if n in VALUE:
            alt, keep = VALUE[n]
            if any(k in rel for k in KEEP_WHITE) and 'gold' not in n: continue
            if h(rel, p, 'v') < keep: continue
            setb(p, alt, {k: v for k, v in pr(p).items() if k in ('axis', 'facing', 'half', 'shape', 'type', 'waterlogged')})
            st['valuable swapped'] += 1

    ents = set()
    for e in r['entities'][1][1]:
        bp = e['blockPos'][1] if e['blockPos'][0] == 11 else e['blockPos'][1][1]
        bp = tuple(bp); ents |= {bp, (bp[0], bp[1] + 1, bp[2])}

    def clutter(q): s = short(q); return any(k in s for k in CLUTTER_KEYS) and 'wall_torch' not in s and 'sea_lantern' not in s and 'lantern_block' not in s
    # ---- doorways: nothing small standing in a door or just in front of / behind it
    def door_cells():
        for p in W:
            s = short(p)
            if s.endswith('_door') and pr(p).get('half') == 'lower':
                f = pr(p).get('facing', 'north'); dx, dz = D4[f]
                yield p, (dx, dz)
        cells = set(W) | {(x, y + 1, z) for (x, y, z) in W}
        for p in cells:                                      # open doorways: two high, walls either side, a lintel over
            if not ((empty(p) or clutter(p)) and (empty((p[0], p[1] + 1, p[2])) or clutter((p[0], p[1] + 1, p[2]))) and solid((p[0], p[1] + 2, p[2])) and solid((p[0], p[1] - 1, p[2]))): continue
            for (ax, az), (bx, bz) in (((1, 0), (0, 1)), ((0, 1), (1, 0))):
                if solid((p[0] + ax, p[1], p[2] + az)) and solid((p[0] - ax, p[1], p[2] - az)) and solid((p[0] + ax, p[1] + 1, p[2] + az)) and solid((p[0] - ax, p[1] + 1, p[2] - az)) \
                        and not solid((p[0] + bx, p[1], p[2] + bz)) and not solid((p[0] - bx, p[1], p[2] - bz)):
                    yield p, (bx, bz)
    doorset = set()
    for p, (dx, dz) in list(door_cells()):
        for k in (-2, -1, 0, 1, 2):
            for y in (0, 1):
                q = (p[0] + dx * k, p[1] + y, p[2] + dz * k); doorset.add(q)
                if abs(k) <= 1 and clutter(q):
                    setb(q, EMPTYV); st['doorway cleared'] += 1
                    under = (q[0], q[1] - 1, q[2])                           # a lamp post: take its post too
                    if short(under).endswith('_fence') and not any(short((under[0] + a, under[1], under[2] + b)).endswith('_fence') for a, b in D4.values()):
                        setb(under, EMPTYV)

    for p in list(W):
        if not clutter(p) or pr(p).get('hanging') == 'true': continue
        for (ax, az), (bx, bz) in (((1, 0), (0, 1)), ((0, 1), (1, 0))):
            if not empty((p[0] + ax, p[1], p[2] + az)) and not empty((p[0] - ax, p[1], p[2] - az)) \
                    and empty((p[0] + bx, p[1], p[2] + bz)) and empty((p[0] - bx, p[1], p[2] - bz)) and solid((p[0], p[1] - 1, p[2])):
                setb(p, EMPTYV); st['passage cleared'] += 1; break
    # ---- windows: a single hole straight through a single-block wall is glazed
    if not sea and not ruin and 'goddess' not in rel:
        for p in list(W):
            if not empty(p) or nm(p) == 'minecraft:water' or not solid((p[0], p[1] + 1, p[2])) or not solid((p[0], p[1] - 1, p[2])): continue
            for (ax, az), (bx, bz) in (((1, 0), (0, 1)), ((0, 1), (1, 0))):
                a1, a2 = (p[0] + ax, p[1], p[2] + az), (p[0] - ax, p[1], p[2] - az)
                b1, b2 = (p[0] + bx, p[1], p[2] + bz), (p[0] - bx, p[1], p[2] - bz)
                if solid(a1) and solid(a2) and empty(b1) and empty(b2) and nm(b1) != 'minecraft:water' and nm(b2) != 'minecraft:water' \
                        and p not in doorset and (solid((b1[0], b1[1] + 3, b1[2])) or solid((b2[0], b2[1] + 3, b2[2]))):
                    setb(p, 'minecraft:glass_pane', {}); st['window glazed'] += 1; break

    # ---- rooms
    def roofed(p, n=12):
        for k in range(1, n):
            q = (p[0], p[1] + k, p[2])
            if not inside(q): return False
            if not empty(q): return True
        return False
    def walled(p):
        c = 0
        for dx, dz in D4.values():
            for k in range(1, 10):
                q = (p[0] + dx * k, p[1], p[2] + dz * k)
                if not inside(q): break
                if not empty(q) and not short(q).endswith('carpet'): c += 1; break
        return c
    floors = [p for p in ((a, b + 1, c) for (a, b, c) in W) if empty(p) and empty((p[0], p[1] + 1, p[2])) and solid((p[0], p[1] - 1, p[2]))
              and (roofed(p) if not ruin else roofed(p, 4) or walled(p) == 4) and walled(p) == 4]
    fset = set(floors); seen = set(); rooms = []
    for p in floors:
        if p in seen: continue
        comp = []; q = [p]; seen.add(p)
        while q:
            c = q.pop(); comp.append(c)
            for dx, dz in D4.values():
                n = (c[0] + dx, c[1], c[2] + dz)
                if n in fset and n not in seen: seen.add(n); q.append(n)
        if 4 <= len(comp) <= 180: rooms.append(comp)
    def furnishing(p):
        s = short(p); return any(k in s for k in FURNITURE)
    def near_blocker(p):
        for dx, dz in list(D4.values()) + [(1, 1), (1, -1), (-1, 1), (-1, -1)]:
            for dy in (-1, 0, 1):
                q = (p[0] + dx, p[1] + dy, p[2] + dz)
                s = short(q)
                if any(k in s for k in BLOCKERS) and not (dy == -1 and 'stairs' in s and abs(dx) + abs(dz) == 2): return True
        return p in doorset or p in ents
    def attic(comp):
        hit = 0
        for p in comp[::3]:
            for k in range(1, 5):
                s = short((p[0], p[1] + k, p[2]))
                if s and s not in ('air', 'cave_air', 'water'):
                    hit += ('stairs' in s or 'slab' in s or 'shingle' in s); break
        return hit > len(comp[::3]) * .45
    def connected(cells):
        if not cells: return True
        cells = set(cells); start = next(iter(cells)); q = [start]; got = {start}
        while q:
            c = q.pop()
            for dx, dz in D4.values():
                n = (c[0] + dx, c[1], c[2] + dz)
                if n in cells and n not in got: got.add(n); q.append(n)
        return len(got) == len(cells)
    def waterlog(name, base):
        if sea and any(k in name for k in ('slab', 'pickle', 'coral_fan', 'pot', 'stairs', 'lantern', 'candle', 'chest')): base = dict(base, waterlogged='true')
        return base
    if rel.startswith(('bones/', 'butterfly_goddess', 'camps/')): rooms = []        # skeletons, the garden and tents are dressed by hand
    for comp in rooms:
        y = comp[0][1]
        have = set()
        for (x, _, z) in comp:
            for dx, dz in list(D4.values()) + [(0, 0)]:
                for dy in (0, 1):
                    q = (x + dx, y + dy, z + dz)
                    if furnishing(q) and not (sea and any(k in short(q) for k in ('coral', 'pickle', 'kelp', 'seagrass', 'lantern'))): have.add(q)
        is_attic = attic(comp)
        want = max(0, len(comp) // (5 if is_attic or ruin else 7) + 1 - len(have))
        kit = UNDER if sea else RUIN if ruin else ATTIC if is_attic else LAND
        rng = random.Random(f'{rel}{comp[0]}')
        free = set(comp)
        cand = [p for p in comp if any(solid((p[0] + dx, y, p[2] + dz)) for dx, dz in D4.values()) and not near_blocker(p)
                and sum(solid((p[0] + dx, y, p[2] + dz)) for dx, dz in D4.values()) < 3 or False]
        cand = [p for p in cand if not (solid((p[0] + 1, y, p[2])) and solid((p[0] - 1, y, p[2]))) and not (solid((p[0], y, p[2] + 1)) and solid((p[0], y, p[2] - 1)))]
        rng.shuffle(cand)
        placed = 0
        for p in cand:
            if placed >= want or len(free) - 1 < len(comp) * .6: break
            if not connected(free - {p}): continue
            name = rng.choices([k for k, _ in kit], [w for _, w in kit])[0]
            prp = {}; nbt = None
            if name in ('minecraft:barrel',):
                prp = {'facing': 'up', 'open': 'false'}
                if rng.random() < .55: nbt = {'id': (8, 'minecraft:barrel'), 'LootTable': (8, 'aof_buddies:chests/clutter_sea' if sea else 'aof_buddies:chests/clutter'),
                                              'LootTableSeed': (4, rng.randrange(1 << 40))}
            elif name.endswith('_slab'): prp = {'type': 'bottom'}
            elif name == 'minecraft:sea_pickle': prp = {'pickles': str(rng.randint(1, 3))}
            elif name.endswith('_log'): prp = {'axis': rng.choice(['x', 'z'])}
            elif name == 'minecraft:candle': prp = {'candles': str(rng.randint(1, 3)), 'lit': 'false'}
            elif name in ('minecraft:decorated_pot', 'minecraft:chiseled_bookshelf', 'minecraft:skeleton_skull'):
                wall = next((d for d, (dx, dz) in D4.items() if solid((p[0] + dx, y, p[2] + dz))), 'north')
                opp = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}[wall]
                prp = {'facing': opp} if name != 'minecraft:skeleton_skull' else {'rotation': str(rng.randrange(16))}
            elif name == 'minecraft:cauldron' or name == 'minecraft:composter': prp = {'level': '0'} if name == 'minecraft:composter' else {}
            elif name in ('minecraft:loom',): prp = {'facing': rng.choice(list(D4))}
            elif name == 'minecraft:seagrass' and not sea: continue
            setb(p, name, waterlog(name, prp), nbt)
            free.discard(p); placed += 1; st['furnished'] += 1
        # cobwebs and lamps up in the corners of attics, ruins and big dim rooms
        if not sea and (is_attic or ruin or len(comp) > 30):
            for p in comp:
                for top in range(2, 7):
                    q = (p[0], y + top, p[2])
                    if not empty(q): break
                    if solid((q[0], q[1] + 1, q[2])) and sum(solid((q[0] + dx, q[1], q[2] + dz)) for dx, dz in D4.values()) >= 2 and q not in ents:
                        if h(rel, q, 'web') < (.55 if is_attic or ruin else .2): setb(q, 'minecraft:cobweb'); st['cobweb'] += 1
                        break

    # ---- shapes: fences, walls, panes and bars join up
    def family(s):
        if s.endswith('_fence') or s.endswith('_fence_gate'): return 'fence'
        if s.endswith('_wall') and not any(k in s for k in ('torch', 'sign', 'banner', 'head', 'skull', 'fan')): return 'wall'
        if s.endswith('pane') or s == 'iron_bars': return 'pane'
        return None
    for p in list(W):
        n = nm(p)
        if not n or not n.startswith('minecraft:'): continue
        s = short(p); fam = family(s)
        if fam is None or s.endswith('_fence_gate'): continue
        conn = {}
        for d, (dx, dz) in D4.items():
            q = (p[0] + dx, p[1], p[2] + dz); qs = short(q); qf = family(qs)
            ok = solid(q) or qf == fam or (fam == 'pane' and qf == 'wall') or (fam == 'wall' and qf == 'pane') or (fam == 'fence' and qs.endswith('_fence_gate')) \
                 or (fam == 'wall' and qs.endswith('_fence_gate'))
            conn[d] = ok
        new = dict(pr(p))
        if fam == 'wall':
            for d in D4: new[d] = 'low' if conn[d] else 'none'
            straight = (conn['north'] and conn['south'] and not conn['east'] and not conn['west']) or (conn['east'] and conn['west'] and not conn['north'] and not conn['south'])
            new['up'] = 'false' if straight and empty((p[0], p[1] + 1, p[2])) else 'true'
        else:
            for d in D4: new[d] = 'true' if conn[d] else 'false'
        if new != pr(p): setb(p, n, new); st['shape joined'] += 1
    r['blocks'] = (9, (10, [B[p] for p in sorted(B)]))
    tnbt.save(path, r)
    return st


if __name__ == '__main__':
    tot = collections.Counter()
    for path in sys.argv[1:]:
        st = finish(path); tot.update(st)
        print(path.split('/structures/')[-1], dict(st) if st else 'clean')
    print('TOTAL', dict(tot))
