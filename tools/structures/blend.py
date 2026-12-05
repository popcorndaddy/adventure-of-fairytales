"""Post-process exported structure .nbt files so they sit in the world naturally:
crop the deep ground slab, bevel the ground sheet's edge, drop uncovered explicit air (pits),
remove unsupported vines/chains/lanterns, swap the gate portcullis for raised iron bars,
and wrap placed mobs in aof_buddies:spawn_marker (spawned on first tick, not during worldgen)."""
import sys, json, glob, os, collections
sys.path.insert(0, '/tmp'); import tnbt
SOIL = {'grass_block','dirt','coarse_dirt','rooted_dirt','podzol','mycelium','sand','red_sand','gravel','snow_block','mud','moss_block','dirt_path','clay'}
PLANT = {'grass','short_grass','tall_grass','fern','large_fern','poppy','dandelion','allium','azure_bluet','oxeye_daisy','cornflower','lily_of_the_valley',
         'red_tulip','orange_tulip','white_tulip','pink_tulip','blue_orchid','sweet_berry_bush','dead_bush','pink_petals','moss_carpet','snow','sunflower',
         'lilac','rose_bush','peony','brown_mushroom','red_mushroom','torchflower','wither_rose','azalea','flowering_azalea','green_carpet'}
EMPTY = {'air','structure_void','cave_air'}
def short(n): return n.split(':', 1)[1]

CLEAR = ('ladder', 'door', 'stairs', 'trapdoor', 'chest', 'barrel', 'bed', 'lectern', 'furnace', 'smoker', 'anvil', 'crafting', 'portcullis', 'gate', 'bars', 'pulley', 'crank', 'water', 'lava', 'campfire', 'cauldron')
LIGHTS = ('lantern', 'sconce', 'torch', 'chandelier', 'glowstone', 'shroomlight', 'sea_lantern', 'candle', 'campfire', 'lamp', 'froglight', 'jack_o')
RUGS = ['red', 'blue', 'green', 'purple', 'brown', 'cyan', 'orange', 'magenta', 'light_blue', 'yellow']
POTS = ['potted_fern', 'potted_azalea_bush', 'potted_red_tulip', 'potted_blue_orchid', 'potted_allium', 'potted_oxeye_daisy', 'potted_flowering_azalea_bush', 'potted_lily_of_the_valley']
def decorate(W, nm, filled, put, st, DIR4, OPP):
    def empty(p): return p not in W or nm(p) in EMPTY
    def roofed(p):
        for k in range(2, 9):
            q = (p[0], p[1] + k, p[2])
            if filled(q): return 'leaves' not in nm(q) and nm(q) not in SOIL
        return False
    floor = set()
    for (x, y, z), b in list(W.items()):
        n = nm((x, y, z))
        if not filled((x, y, z)) or n in SOIL or 'leaves' in n or 'log' in n or n in ('chain', 'lantern', 'iron_bars', 'vine'): continue
        p = (x, y + 1, z)
        if empty(p) and empty((x, y + 2, z)) and roofed(p): floor.add(p)
    seen = set(); rooms = []
    for p in floor:
        if p in seen: continue
        comp = []; q = [p]; seen.add(p)
        while q:
            c = q.pop(); comp.append(c)
            for d in DIR4.values():
                n_ = (c[0] + d[0], c[1], c[2] + d[2])
                if n_ in floor and n_ not in seen: seen.add(n_); q.append(n_)
        if len(comp) >= 6: rooms.append(comp)
    for R in rooms:
        Rs = set(R); n = len(R); seed = (R[0][0] * 73856093 ^ R[0][1] * 19349663 ^ R[0][2] * 83492791) & 0xffff
        def ceil(c):
            for k in range(2, 12):
                if filled((c[0], c[1] + k, c[2])): return k
            return 12
        def wall(c, d): return filled((c[0] + d[0], c[1], c[2] + d[2])) and filled((c[0] + d[0], c[1] + 1, c[2] + d[2]))
        # a gate passage, an archway or a space open to the outside is not a room: light it, don't furnish it
        open_sides = sum(1 for c in R for d in DIR4.values() if (c[0] + d[0], c[1], c[2] + d[2]) not in Rs and empty((c[0] + d[0], c[1], c[2] + d[2])) and empty((c[0] + d[0], c[1] + 1, c[2] + d[2])))
        wall_sides = sum(1 for c in R for d in DIR4.values() if wall(c, d))
        gate = any(nm((c[0], c[1] + k, c[2])) in ('iron_bars', 'rope_pulley', 'iron_portcullis') for c in R for k in range(1, 12))
        roof_cov = sum(1 for c in R if roofed(c)) / n
        passage = gate or open_sides > max(4, .3 * (open_sides + wall_sides)) or roof_cov < .85
        clear = set()
        for c in R:
            near = [(c[0] + dx, c[1] + dy, c[2] + dz) for dx in (-1, 0, 1) for dy in (-1, 0, 1) for dz in (-1, 0, 1)]
            if any(nm(q_) and any(k in nm(q_) for k in CLEAR) for q_ in near): clear.add(c)
            for d in DIR4.values():
                o = (c[0] + d[0], c[1], c[2] + d[2])
                if o not in Rs and not wall(c, d):                       # a doorway / passage out of the room: keep it and its neighbours clear
                    clear.add(c)
                    for e in DIR4.values(): clear.add((c[0] + e[0], c[1], c[2] + e[2]))
        # rugs
        if n >= 12 and not passage:
            col = RUGS[seed % len(RUGS)]
            for c in R:
                if c in clear: continue
                if all((c[0] + dx, c[1], c[2] + dz) in Rs for dx in (-1, 0, 1) for dz in (-1, 0, 1)) and empty(c):
                    put(c, col + '_carpet'); st['carpet'] += 1
        # light: count what is already there
        lit = sum(1 for c in R for k in range(0, 6) if nm((c[0], c[1] + k, c[2])) and any(l in nm((c[0], c[1] + k, c[2])) for l in LIGHTS))
        lit += sum(1 for c in R for d in DIR4.values() for k in (0, 1, 2) if nm((c[0] + d[0], c[1] + k, c[2] + d[2])) and any(l in nm((c[0] + d[0], c[1] + k, c[2] + d[2])) for l in LIGHTS))
        want = max(1, n // 22) - lit
        inner = sorted([c for c in R if all((c[0] + dx, c[1], c[2] + dz) in Rs for dx in (-1, 0, 1) for dz in (-1, 0, 1))], key=lambda c: (c[0] * 31 + c[2] * 17 + seed) % 97)
        placed = []
        for c in ([] if passage else inner):
            if want <= 0: break
            h = ceil(c)
            if h < 4 or h >= 12 or any(abs(c[0] - p_[0]) + abs(c[2] - p_[2]) < 7 for p_ in placed): continue
            spot = (c[0], c[1] + h - 1, c[2])
            if empty(spot):
                put(spot, 'mcwlights:golden_chandelier' if n >= 45 else 'mcwlights:iron_chandelier'); placed.append(c); want -= 1; st['chandelier'] += 1
        walls = [(c, dn) for c in R for dn, d in DIR4.items() if wall(c, d)]
        for c, dn in sorted(walls, key=lambda t: (t[0][0] * 7 + t[0][2] * 13 + seed) % 101):
            if want <= 0: break
            spot = (c[0], c[1] + 2, c[2]); d_ = DIR4[dn]; behind = nm((c[0] + d_[0], c[1] + 2, c[2] + d_[2]))
            mount_ok = behind is not None and filled((c[0] + d_[0], c[1] + 2, c[2] + d_[2])) and not any(k in behind for k in ('glass', 'pane', 'bars', 'window', 'door', 'leaves', 'slit'))
            if mount_ok and ceil(c) >= 4 and empty(spot) and empty((c[0], c[1] + 1, c[2])) and not any(abs(c[0] - p_[0]) + abs(c[2] - p_[2]) < 5 for p_ in placed):
                put(spot, 'mcwlights:tavern_wall_lantern', {'facing': OPP[dn]}); placed.append(c); want -= 1; st['wall_lantern'] += 1
        # furniture along the walls
        theme = ['library', 'lounge', 'storage', 'lounge', 'library', 'study'][seed % 6] if n >= 14 else 'small'
        if passage: cap_override = 0
        else: cap_override = None
        wood = 'spruce'
        cap = max(2, n // 3) if cap_override is None else 0; used = 0
        for c, dn in sorted(walls, key=lambda t: (t[0][1], t[0][0], t[0][2])):
            if used >= cap: break
            d = DIR4[dn]; inw = (-d[0], 0, -d[2])
            if c in clear or not empty(c) or nm(c) in PLANT: continue
            if ((c[0] + c[2]) % 2) and theme != 'library': continue
            if not ((c[0] + inw[0], c[1], c[2] + inw[2]) in Rs and (c[0] + 2 * inw[0], c[1], c[2] + 2 * inw[2]) in Rs): continue
            sides = [dd for dd2, dd in DIR4.items() if dd2 != dn and dd2 != OPP[dn]]
            corner = sum(1 for e in DIR4.values() if wall(c, e)) >= 2
            if corner:
                put(c, POTS[(c[0] + c[2] + seed) % len(POTS)]); used += 1; st['plants_added'] += 1; continue
            k = (c[0] * 3 + c[2] * 5 + seed) % 4
            face = OPP[dn]
            if theme == 'library' or (theme == 'study' and k == 0):
                put(c, 'bookshelf')
                if ceil(c) >= 4 and empty((c[0], c[1] + 1, c[2])): put((c[0], c[1] + 1, c[2]), 'bookshelf')
                st['bookshelf'] += 1
            elif theme == 'lounge':
                if k % 2 == 0: put(c, 'mcwfurnitures:%s_chair' % wood, {'facing': face}); st['chair'] += 1
                else:
                    put(c, 'mcwfurnitures:%s_end_table' % wood, {'north': False, 'south': False, 'east': False, 'west': False})
                    if empty((c[0], c[1] + 1, c[2])): put((c[0], c[1] + 1, c[2]), POTS[k % len(POTS)] if k == 1 else 'candle', {} if k == 1 else {'candles': 3, 'lit': True, 'waterlogged': False})
                    st['side_table'] += 1
            elif theme == 'study':
                put(c, 'mcwfurnitures:%s_desk' % wood, {'facing': face, 'connection': 'single'}); st['desk'] += 1
            elif theme == 'storage':
                if k == 0: put(c, 'barrel', {'facing': 'up', 'open': False})
                elif k == 1: put(c, 'mcwfurnitures:%s_drawer' % wood, {'facing': face, 'connection': 'single'})
                else: put(c, 'decorated_pot', {'facing': face, 'cracked': False, 'waterlogged': False})
                st['storage'] += 1
            else:
                put(c, POTS[k % len(POTS)]); st['plants_added'] += 1
            used += 1

FORCE_KG = {'hollowmere': 1, 'ironhold': 2, 'grimfang': 0, 'kingsreach': 6, 'thornwatch': 6, 'highspire': 6}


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
    pidx = {}
    for i, c in enumerate(pal):
        pidx.setdefault((c['Name'][1], tuple(sorted((k, v[1]) for k, v in c.get('Properties', (10, {}))[1].items()))), i)
    def restate(b, name, pr):
        full = name if ':' in name else 'minecraft:' + name
        key = (full, tuple(sorted((k, str(v).lower()) for k, v in pr.items())))
        if key not in pidx:
            c = {'Name': (8, full)}
            if pr: c['Properties'] = (10, {k: (8, str(v).lower()) for k, v in pr.items()})
            pal.append(c); names.append(short(full)); pidx[key] = len(pal) - 1
        b['state'] = (3, pidx[key])
    st = collections.Counter(); st.update({'crop': 0, 'lost_build': 0, 'pits': 0, 'bevel': 0, 'plants': 0, 'vines': 0, 'chains': 0, 'lanterns': 0, 'portc': 0, 'cogs': 0, 'lichen': 0})
    c = 0
    if land:
        tops = collections.Counter()
        for p in W:
            if nm(p) in SOIL and not nm((p[0], p[1] + 1, p[2])) in SOIL: tops[p[1]] += 1
        kg = max((y for y in tops if tops[y] >= max(tops.values()) * .25), default=k - 1)   # the main ground sheet (highest common soil top)
        kg = min(kg, max(tops, key=tops.get) + 2)
        stem = os.path.basename(nbt_path)[:-4]
        if stem in FORCE_KG: kg = FORCE_KG[stem]                     # lakes and moats: the ground is their bed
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
    DIR4 = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}
    OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
    def put(p, name, pr=None):
        b = {'pos': (9, (3, list(p))), 'state': (3, 0)}; restate(b, name, pr or {}); W[p] = b
    def first_filled(p, dy, n):
        for k in range(1, n + 1):
            q = (p[0], p[1] + dy * k, p[2])
            if filled(q): return k
            if q in W and nm(q) not in EMPTY: return None          # something in the way (a plant, water...)
        return None
    # 4. plants left standing on nothing drop to the ground below them
    for p in sorted([p for p in W if nm(p) in PLANT], key=lambda p: p[1]):
        below = (p[0], p[1] - 1, p[2])
        if p in W and not (filled(below) or nm(below) in PLANT):
            kf = first_filled(p, -1, 6); b = W.pop(p)
            if kf and not filled((p[0], p[1] - kf + 1, p[2])): b['pos'] = None; W[(p[0], p[1] - kf + 1, p[2])] = b; st['plants_moved'] += 1
            else: st['plants'] += 1
    # 5. supports: hang chains and lanterns from the nearest ceiling, stand lanterns on posts, turn vines onto the wall beside them
    portc = [p for p in W if nm(p) == 'iron_portcullis']
    for p in portc:
        f = props(W[p]).get('facing', (8, 'south'))[1]; ax = f in ('north', 'south')
        restate(W[p], 'iron_bars', {'east': ax, 'west': ax, 'north': not ax, 'south': not ax, 'waterlogged': False}); st['portc'] += 1
    for p in [p for p in W if nm(p) in ('cogwheel', 'large_cogwheel', 'shaft')]:
        if any(abs(p[0] - q[0]) <= 6 and abs(p[2] - q[2]) <= 6 and abs(p[1] - q[1]) <= 6 for q in portc): del W[p]; st['cogs'] += 1
    for p in sorted([p for p in W if nm(p) == 'chain' and props(W[p]).get('axis', (8, 'y'))[1] == 'y'], key=lambda p: -p[1]):
        if p not in W or filled((p[0], p[1] + 1, p[2])): continue
        kf = first_filled(p, 1, 16)
        if kf:
            for j in range(1, kf): put((p[0], p[1] + j, p[2]), 'chain', {'axis': 'y', 'waterlogged': False})
            st['chains_fixed'] += 1
        else: del W[p]; st['chains'] += 1
    for p in [p for p in W if nm(p) in ('lantern', 'soul_lantern')]:
        up, dn = filled((p[0], p[1] + 1, p[2])), filled((p[0], p[1] - 1, p[2]))
        hang = props(W[p]).get('hanging', (8, 'false'))[1] == 'true'
        if (hang and up) or (not hang and dn): continue
        if up or dn: restate(W[p], nm(p), {'hanging': up and not dn, 'waterlogged': False}); st['lanterns_fixed'] += 1; continue
        kf = first_filled(p, 1, 24)
        if kf:
            for j in range(1, kf): put((p[0], p[1] + j, p[2]), 'chain', {'axis': 'y', 'waterlogged': False})
            restate(W[p], nm(p), {'hanging': True, 'waterlogged': False}); st['lanterns_fixed'] += 1; continue
        kf = first_filled(p, -1, 6)
        if kf:
            for j in range(1, kf): put((p[0], p[1] - j, p[2]), 'spruce_fence', {'north': False, 'south': False, 'east': False, 'west': False, 'waterlogged': False})
            restate(W[p], nm(p), {'hanging': False, 'waterlogged': False}); st['lanterns_fixed'] += 1; continue
        del W[p]; st['lanterns'] += 1
    for p in sorted([p for p in W if nm(p) == 'vine'], key=lambda p: -p[1]):
        above = (p[0], p[1] + 1, p[2])
        if filled(above) or nm(above) == 'vine': continue
        sides = {d: filled((p[0] + v[0], p[1], p[2] + v[2])) for d, v in DIR4.items()}
        if any(sides.values()): restate(W[p], 'vine', {**sides, 'up': False}); st['vines_fixed'] += 1
        else: del W[p]; st['vines'] += 1
    for p in [p for p in W if nm(p) == 'glow_lichen']:
        pr = {kk: v[1] for kk, v in props(W[p]).items()}
        sides = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
        ok = {d: filled((p[0] + v[0], p[1] + v[1], p[2] + v[2])) for d, v in sides.items()}
        if not any(pr.get(d) == 'true' and ok[d] for d in sides):
            if any(ok.values()): restate(W[p], 'glow_lichen', {**{d: ok[d] for d in sides}, 'waterlogged': False})
            else: del W[p]; st['lichen'] += 1
    # 5a. iron bars join up with their neighbours (they were saved as loose posts)
    for p in [p for p in W if nm(p) == 'iron_bars']:
        con = {d: (nm((p[0] + v[0], p[1], p[2] + v[2])) == 'iron_bars' or filled((p[0] + v[0], p[1], p[2] + v[2]))) for d, v in DIR4.items()}
        restate(W[p], 'iron_bars', {**con, 'waterlogged': False}); st['bars'] += 1
    # 5a'. ladders: climb through the ceiling they run into, and reach down to the floor
    lad = {p for p in W if nm(p) == 'ladder'}
    for p in sorted(lad, key=lambda p: -p[1]):
        if p not in W or nm(p) != 'ladder': continue
        up = (p[0], p[1] + 1, p[2])
        if nm(up) == 'ladder': continue
        if filled(up) and not filled((p[0], p[1] + 2, p[2])) and not filled((p[0], p[1] + 3, p[2])) and nm(up) not in SOIL:
            W[up] = {'pos': (9, (3, list(up))), 'state': W[p]['state']}; st['ladder_hatch'] += 1   # cut a hatch: same ladder, one up
    for p in sorted([p for p in W if nm(p) == 'ladder'], key=lambda p: p[1]):
        dn_ = (p[0], p[1] - 1, p[2])
        if nm(dn_) == 'ladder' or filled(dn_): continue
        kf = first_filled(p, -1, 8)
        if kf:
            for j in range(1, kf): W[(p[0], p[1] - j, p[2])] = {'pos': (9, (3, [p[0], p[1] - j, p[2]])), 'state': W[p]['state']}
            st['ladder_extended'] += 1
    # 5b. furnish interiors: rugs, chandeliers / wall lanterns, bookshelves, chairs and side tables, storage, potted plants
    pass   # interiors are laid out by hand in the generators now (interiors.py), not scattered here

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
