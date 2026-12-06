"""Repair finished structure NBTs (run after blend.py) so everything works the way a player expects:

  beds       halves paired in line, matching facing, head toward a wall; lone halves completed or removed;
             nothing solid on the mattress
  doors      missing upper halves added; halves agree; a door that opens onto a wall is turned to face the open way,
             or the decoration blocking it is moved
  ladders    a ladder with a solid block on another side turns to cling to it; one with nothing to cling to gets a
             backing of the wall material nearby; a whole column agrees
  chests     a chest whose lid is blocked has the block over it cleared
  entities   anyone placed inside a block (a villager on its work block, a knight in a wall) is moved to the nearest
             spot where they can stand, reachable without passing through walls; villagers in a flooded build are
             moved into an air pocket or left out
  water      in flooded builds, anything that can be waterlogged and touches the sea is waterlogged, so there are no
             stray dry cells or dead coral
Usage: repair.py <file.nbt>...  (prints what it changed)"""
import sys, collections
sys.path.insert(0, '/tmp'); sys.path.insert(0, '/home/claude/structures')
import tnbt
from audit import is_solid

D4 = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
WATERLOGGABLE = ('stairs', 'slab', 'fence', 'wall', 'pane', 'bars', 'chain', 'lantern', 'ladder', 'chest', 'sign', 'trapdoor', 'coral', 'pickle',
                 'conduit', 'lichen', 'decorated_pot', 'candle', 'rod', 'scaffolding', 'campfire', 'hanging')


def repair(path):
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
    def setb(p, name, prp=None):
        s = sid(name, prp or {})
        if p in B: B[p]['state'] = (3, s)
        else: B[p] = {'pos': (9, (3, list(p))), 'state': (3, s)}
        W[p] = s
    def short(p): n = nm(p); return n.split(':')[-1] if n else None
    sea = sum(1 for n in (names[s] for s in list(W.values())[::97]) if n == 'minecraft:water') > 20
    EMPTYV = 'minecraft:water' if sea else 'minecraft:air'
    def solid(p): return is_solid(nm(p))
    def openc(p):
        n = nm(p)
        if n is None: return True
        s = n.split(':')[-1]
        return s in ('air', 'cave_air', 'water') or (not is_solid(n) and not any(k in s for k in ('bed', 'chest', 'fence', 'wall', 'bars', 'pane', 'door', 'ladder', 'lectern', 'anvil', 'cauldron', 'campfire', 'brewing')))
    def decor(p):
        """a block that can be moved out of a doorway without hurting the building"""
        s = short(p) or ''
        return not solid(p) or any(k in s for k in ('barrel', 'crafting', 'bookshelf', 'chair', 'table', 'drawer', 'cabinet', 'crate', 'hay', 'pumpkin', 'pot', 'counter', 'shelf', 'stool', 'lamp', 'jar', 'sack', 'basket'))
    st = collections.Counter()
    # ---- beds
    beds = {p for p in W if (short(p) or '').endswith('_bed') or short(p) == 'bed'}
    done = set()
    for p in sorted(beds):
        if p in done: continue
        x, y, z = p; f = pr(p).get('facing'); part = pr(p).get('part')
        if f in D4:
            dx, dz = D4[f]
            mate = (x + dx, y, z + dz) if part == 'foot' else (x - dx, y, z - dz)
            if mate in beds and mate not in done and pr(mate).get('facing') == f and pr(mate).get('part') != part:
                done |= {p, mate}; continue
        # re-pair with any free neighbouring bed cell
        nbrs = [(d, (x + D4[d][0], y, z + D4[d][1])) for d in D4 if (x + D4[d][0], y, z + D4[d][1]) in beds and (x + D4[d][0], y, z + D4[d][1]) not in done]
        colour = nm(p)
        def score(foot, f):
            hx, hz = foot[0] + D4[f][0], foot[2] + D4[f][1]
            return (3 if solid((hx + D4[f][0], y, hz + D4[f][1])) else 0) + sum(openc((foot[0] + D4[s][0], y, foot[2] + D4[s][1])) for s in D4 if s not in (f, OPP[f]))
        if nbrs:
            opts = []
            for d, q in nbrs:
                opts.append((score(p, d), p, q, d)); opts.append((score(q, OPP[d]), q, p, OPP[d]))
            _, foot, head, f = max(opts)
            setb(foot, colour, {'facing': f, 'part': 'foot', 'occupied': False}); setb(head, colour, {'facing': f, 'part': 'head', 'occupied': False})
            done |= {foot, head}; st['bed re-paired'] += 1; continue
        room = [d for d in D4 if openc((x + D4[d][0], y, z + D4[d][1])) and openc((x + D4[d][0], y + 1, z + D4[d][1])) and solid((x + D4[d][0], y - 1, z + D4[d][1]))]
        if room:
            f = max(room, key=lambda d: score(p, d)); q = (x + D4[f][0], y, z + D4[f][1])
            setb(p, colour, {'facing': f, 'part': 'foot', 'occupied': False}); setb(q, colour, {'facing': f, 'part': 'head', 'occupied': False})
            done |= {p, q}; st['bed completed'] += 1
        else:
            setb(p, colour.replace('_bed', '_carpet') if colour.endswith('_bed') else 'minecraft:red_carpet'); done.add(p); st['bed -> rug'] += 1
    for p in list(done):
        if (short(p) or '').endswith('_bed') and solid((p[0], p[1] + 1, p[2])) and decor((p[0], p[1] + 1, p[2])):
            setb((p[0], p[1] + 1, p[2]), EMPTYV); st['bed cleared above'] += 1
    # ---- doors
    for p in [p for p in W if (short(p) or '').endswith('_door') and 'trap' not in short(p)]:
        x, y, z = p
        if pr(p).get('half') != 'lower':
            if nm((x, y - 1, z)) != nm(p):                       # an upper half with no lower: make it the lower and add an upper
                P = dict(pr(p)); P['half'] = 'lower'; setb(p, nm(p), P); st['door half fixed'] += 1
            else: continue
        P = dict(pr(p)); up = (x, y + 1, z)
        if nm(up) != nm(p):
            if up in W and solid(up) and not decor(up): setb(p, EMPTYV if sea else 'minecraft:air'); st['door removed (no headroom)'] += 1; continue
            st['door upper added'] += 1
        def side_open(f):
            dx, dz = D4[f]
            return sum(openc((x + s * dx, y + k, z + s * dz)) for s in (1, -1) for k in (0, 1))
        f = P.get('facing', 'north')
        if side_open(f) < 4:
            alt = max(D4, key=side_open)
            if side_open(alt) > side_open(f) and side_open(alt) == 4 and alt not in (f, OPP[f]): f = alt; st['door turned'] += 1
            else:
                dx, dz = D4[f]
                for s in (1, -1):
                    for k in (0, 1):
                        q = (x + s * dx, y + k, z + s * dz)
                        if not openc(q) and decor(q): setb(q, EMPTYV); st['doorway cleared'] += 1
                    # a door straight onto a wall with a room just behind it: cut the one-block passage through
                    if all(openc((x + s * dx, y + k, z + s * dz)) for k in (0, 1)): continue
                    for depth in range(2, 5):                      # the nearest open space straight through, up to 3 blocks of wall
                        if all(openc((x + depth * s * dx, y + k, z + depth * s * dz)) for k in (0, 1)) or nm((x + depth * s * dx, y, z + depth * s * dz)) is None:
                            for j in range(1, depth):
                                for k in (0, 1): setb((x + j * s * dx, y + k, z + j * s * dz), EMPTYV)
                                if not solid((x + j * s * dx, y - 1, z + j * s * dz)): setb((x + j * s * dx, y - 1, z + j * s * dz), nm((x, y - 1, z)))
                            st['door passage cut'] += 1; break
        P['facing'] = f
        setb(p, nm(p), {**P, 'half': 'lower'}); setb(up, nm(p), {**P, 'half': 'upper'})
    # ---- ladders
    lad = sorted([p for p in W if short(p) == 'ladder'], key=lambda p: (p[0], p[2], p[1]))
    cols = collections.defaultdict(list)
    for p in lad: cols[(p[0], p[2])].append(p)
    for (x, z), ps in cols.items():
        # one facing for each run: the side with a solid block behind for most of the rungs
        runs = []; cur = []
        for p in sorted(ps, key=lambda p: p[1]):
            if cur and p[1] != cur[-1][1] + 1: runs.append(cur); cur = []
            cur.append(p)
        if cur: runs.append(cur)
        for run in runs:
            votes = collections.Counter()
            for p in run:
                for f, (dx, dz) in D4.items():
                    if solid((p[0] - dx, p[1], p[2] - dz)): votes[f] += 1
            f0 = pr(run[0]).get('facing', 'north')
            f = max(D4, key=lambda d: (votes[d], d == f0))
            dx, dz = D4[f]
            # backing material: what the rest of the run clings to, else planks
            mat = next((nm((p[0] - dx, p[1], p[2] - dz)) for p in run if solid((p[0] - dx, p[1], p[2] - dz))), 'minecraft:spruce_planks')
            if 'stairs' in mat or 'slab' in mat or not is_solid(mat): mat = 'minecraft:spruce_planks'
            for p in run:
                if pr(p).get('facing') != f: st['ladder turned'] += 1
                setb(p, 'minecraft:ladder', {'facing': f, 'waterlogged': sea and False})
                back = (p[0] - dx, p[1], p[2] - dz)
                if not solid(back):
                    if back in W and not openc(back) and not decor(back): continue
                    setb(back, mat); st['ladder backed'] += 1
    # ---- chests
    for p in [p for p in W if short(p) == 'chest']:
        up = (p[0], p[1] + 1, p[2])
        if solid(up) and 'glass' not in (nm(up) or ''):
            setb(up, EMPTYV); st['chest lid cleared'] += 1
    # ---- containers buried on every side: open the space over the lid
    for p in [p for p in W if short(p) in ('chest', 'barrel', 'trapped_chest')]:
        x, y, z = p
        if not any(openc((x + dx, y, z + dz)) for dx, dz in D4.values()) and not openc((x, y + 1, z)):
            setb((x, y + 1, z), EMPTYV); st['container unburied'] += 1
    # ---- water: waterlog everything waterloggable that touches the sea
    if sea:
        for p in list(W):
            s = short(p) or ''
            if not any(k in s for k in WATERLOGGABLE): continue
            P = pr(p)
            if 'waterlogged' in P and P['waterlogged'] == 'true': continue
            wet = any(nm((p[0] + a, p[1] + b, p[2] + c)) == 'minecraft:water' for (a, b, c) in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, 1, 0)))
            dry = any(nm((p[0] + a, p[1] + b, p[2] + c)) == 'minecraft:air' for (a, b, c) in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, 1, 0)))
            if wet and not dry and ('waterlogged' in P or s.endswith('coral') or s.endswith('_fan') or s == 'sea_pickle'):
                setb(p, nm(p), {**P, 'waterlogged': True}); st['waterlogged'] += 1
    # ---- entities: out of blocks, onto somewhere they can stand
    def standable(p, air_only=False):
        x, y, z = p
        feet, head = nm(p), nm((x, y + 1, z))
        ok = lambda n: n is None or n.split(':')[-1] in (('air', 'cave_air') if air_only else ('air', 'cave_air', 'water')) or (not is_solid(n) and not any(k in n for k in ('bed', 'chest', 'fence', 'wall', 'lava', 'fire', 'campfire', 'cauldron', 'door', 'bars', 'pane', 'ladder', 'lectern', 'anvil')) and not (air_only and 'water' in n))
        below = nm((x, y - 1, z))
        return ok(feet) and ok(head) and (below is not None and (is_solid(below) or any(k in below for k in ('slab', 'stairs', 'farmland', 'path', 'carpet'))))
    ents = r['entities'][1][1]
    keep = []
    for e in ents:
        bp = e['blockPos'][1] if e['blockPos'][0] == 11 else e['blockPos'][1][1]
        inner = e['nbt'][1]; core = inner['Spawn'][1] if inner['id'][1] == 'aof_buddies:spawn_marker' else inner
        eid = core['id'][1]
        swimmer = eid.split(':')[-1] in ('glow_squid', 'tropical_fish', 'dolphin', 'axolotl', 'salmon', 'cod', 'squid', 'guardian', 'drowned', 'turtle', 'pufferfish')
        air_only = sea and eid == 'minecraft:villager'
        p = tuple(bp)
        if 'rig' in eid or 'marker' in eid: keep.append(e); continue           # mechanisms sit inside their blocks on purpose
        stuck = solid(p) or (not swimmer and eid != 'minecraft:armor_stand' and solid((p[0], p[1] + 1, p[2])))
        drowning = air_only and nm(p) == 'minecraft:water'
        if not stuck and not drowning: keep.append(e); continue
        # breadth-first through passable cells (never through walls) to the nearest standing spot
        seen = {p}; q = collections.deque([(p, 0)]); found = None
        def passable(c): return not solid(c) or c == p
        while q:
            c, d = q.popleft()
            if (standable(c, air_only) if not swimmer else (not solid(c) and nm(c) in (None, 'minecraft:water', 'minecraft:air'))) and c != p: found = c; break
            if d >= 7: continue
            for (a, b, cc) in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, 1, 0), (0, -1, 0)):
                n_ = (c[0] + a, c[1] + b, c[2] + cc)
                if n_ in seen or not (0 <= n_[0] < X and 0 <= n_[1] < Y and 0 <= n_[2] < Z): continue
                seen.add(n_)
                if passable(n_) or d == 0: q.append((n_, d + 1))
        if found is None:                                   # walled in: the nearest spot to stand at all, within ten blocks
            cands = [(abs(a) + abs(b) * 2 + abs(c), (p[0] + a, p[1] + b, p[2] + c)) for a in range(-10, 11) for b in range(-3, 4) for c in range(-10, 11)]
            for _, cpos in sorted(cands):
                if 0 <= cpos[0] < X and 0 <= cpos[1] < Y and 0 <= cpos[2] < Z and standable(cpos, air_only): found = cpos; break
        if found is None:
            st[f'entity dropped ({eid})'] += 1; continue
        dx, dy, dz = found[0] - p[0], found[1] - p[1], found[2] - p[2]
        newbp = [found[0], found[1], found[2]]
        e['blockPos'] = (11, newbp) if e['blockPos'][0] == 11 else (9, (3, newbp))
        pp = e['pos'][1][1]; e['pos'] = (9, (6, [pp[0] + dx, pp[1] + dy, pp[2] + dz]))
        for holder in (inner, core):
            if 'Pos' in holder:
                hp = holder['Pos'][1][1]; holder['Pos'] = (9, (6, [hp[0] + dx, hp[1] + dy, hp[2] + dz]))
        keep.append(e); st[f'entity moved ({eid.split(":")[-1]})'] += 1
    r['entities'] = (9, (10, keep))
    r['blocks'] = (9, (10, [B[p] for p in B]))
    tnbt.save(path, r)
    return st


if __name__ == '__main__':
    for path in sys.argv[1:]:
        st = repair(path)
        print(path.split('/structures/')[-1], dict(st) if st else 'clean')
