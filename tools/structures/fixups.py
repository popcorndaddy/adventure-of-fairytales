"""Passes every build runs before export so the fiddly blocks behave in game:

  beds     - every bed is a proper two-block bed: head and foot in line, the head against a wall where there is one,
             space to lie in, and a free side to get in from. A lone half becomes a whole bed or, if there is no room,
             a rug.
  ladders  - every ladder has a solid block behind it (a log is added where there isn't one), and the whole column
             agrees which way it faces.
  doors    - every door has both halves, with open floor on both sides of it.
  chests   - a chest needs open space above its lid; one that is buried gets the block over it cleared (or is lifted).
"""
import numpy as np
from blocks import ID

D4 = {'north': (0, -1), 'south': (0, 1), 'east': (1, 0), 'west': (-1, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}
SOFT = None
NAMEOF = {}


def _soft():
    global SOFT
    if not NAMEOF or len(NAMEOF) < len(ID):
        NAMEOF.clear(); NAMEOF.update({v: k for k, v in ID.items()})
    if SOFT is None:
        import export
        SOFT = {0, ID['airx'], ID['water']} | {ID[n] for n in export.FULL_NON if n in ID} | {ID[n] for n in ('tall_grass', 'fern', 'flower_p', 'flower_y', 'flower_r', 'flower_w', 'seagrass', 'carpet', 'carpet_r') if n in ID}
    return SOFT


def clear_val(w, x, y, z):
    """What an emptied cell becomes: air inside a dry room, water in a flooded build, air on land."""
    g = w.g
    for (dx, dy, dz) in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
        xx, yy, zz = x + dx, y + dy, z + dz
        if 0 <= xx < g.shape[0] and 0 <= yy < g.shape[1] and 0 <= zz < g.shape[2] and g[xx, yy, zz] == ID['airx']: return ID['airx']
    return 0 if getattr(w, 'sea', False) else ID['airx']


def solid(g, x, y, z):
    X, Y, Z = g.shape
    if not (0 <= x < X and 0 <= y < Y and 0 <= z < Z): return False
    v = int(g[x, y, z]); n = NAMEOF.get(v, '')
    if any(k in n for k in ('stairs', 'slab', 'fence', 'wall', 'pane', 'carpet', 'bed', 'door', 'pressure_plate', 'banner', 'button', 'candle', 'pot', 'rod')): return False
    return v not in _soft() and v not in (ID['bed'], ID['ladder'], ID['chest'])


def free(g, x, y, z):
    X, Y, Z = g.shape
    if not (0 <= x < X and 0 <= y < Y and 0 <= z < Z): return False
    return int(g[x, y, z]) in (0, ID['airx'], ID['water']) or int(g[x, y, z]) in _soft() and int(g[x, y, z]) not in (ID['bed'], ID['ladder'], ID['chest'], ID['door'], ID['door_w'])


def fix_beds(w):
    g = w.g; meta = w.meta; st = {'pairs': 0, 'completed': 0, 'rugs': 0, 'kept': 0}
    BEDS = {v for k, v in ID.items() if k == 'bed' or (isinstance(k, str) and k.endswith('_bed'))}
    cells = {tuple(map(int, p)) for p in zip(*np.nonzero(np.isin(g, list(BEDS))))}
    done = set()
    for c in cells:                                           # beds laid on purpose (head/foot recorded) are kept as they are
        m = meta.get(c)
        if isinstance(m, tuple) and m[0] in ('foot', 'head'):
            dx, dz = D4[m[1]]; q = (c[0] + dx, c[1], c[2] + dz) if m[0] == 'foot' else (c[0] - dx, c[1], c[2] - dz)
            if q in cells and isinstance(meta.get(q), tuple) and meta[q][1] == m[1] and meta[q][0] != m[0]: done.add(c); st['kept'] += 1
    def best_facing(x, y, z, options):
        """facing = foot -> head. Prefer a head with a wall behind it, then a free side to climb in."""
        sc = []
        for f in options:
            dx, dz = D4[f]; hx, hz = x + dx, z + dz
            score = (3 if solid(g, hx + dx, y, hz + dz) else 0)
            side = [D4[s] for s in D4 if s not in (f, OPP[f])]
            score += sum(1 for (sx, sz) in side if free(g, x + sx, y, z + sz) or free(g, hx + sx, y, hz + sz))
            score += 1 if free(g, x - dx, y, z - dz) else 0
            sc.append((score, f))
        return max(sc)[1]
    for c in sorted(cells):
        if c in done: continue
        x, y, z = c
        mates = [f for f, (dx, dz) in D4.items() if (x + dx, y, z + dz) in cells and (x + dx, y, z + dz) not in done]
        if mates:
            f = best_facing(x, y, z, mates)                  # this cell is the foot, the mate is the head
            dx, dz = D4[f]
            # but if the other way round puts the head on a wall, flip
            if not solid(g, x + 2 * dx, y, z + 2 * dz) and solid(g, x - dx, y, z - dz): x, z, f = x + dx, z + dz, OPP[f]; dx, dz = D4[f]
            meta[(x, y, z)] = ('foot', f); meta[(x + dx, y, z + dz)] = ('head', f)
            done |= {(x, y, z), (x + dx, y, z + dz)}; st['pairs'] += 1
            continue
        room = [f for f, (dx, dz) in D4.items() if free(g, x + dx, y, z + dz) and free(g, x + dx, y + 1, z + dz) and solid(g, x + dx, y - 1, z + dz)]
        if room:
            f = best_facing(x, y, z, room); dx, dz = D4[f]
            g[x + dx, y, z + dz] = g[x, y, z]
            meta[(x, y, z)] = ('foot', f); meta[(x + dx, y, z + dz)] = ('head', f)
            done |= {(x, y, z), (x + dx, y, z + dz)}; st['completed'] += 1
        else:
            g[x, y, z] = ID['carpet']; done.add(c); st['rugs'] += 1
    for (x, y, z) in done:                                   # room to lie down: nothing solid on the mattress
        if g[x, y, z] in BEDS and y + 1 < g.shape[1] and solid(g, x, y + 1, z) and g[x, y + 1, z] not in (ID['lantern'],):
            g[x, y + 1, z] = clear_val(w, x, y + 1, z)
    return st


def fix_ladders(w, backing='log_sp'):
    g = w.g; L = ID['ladder']; st = {'backed': 0}
    for (x, y, z) in zip(*np.nonzero(g == L)):
        x, y, z = int(x), int(y), int(z)
        if any(solid(g, x - dx, y, z - dz) for (dx, dz) in D4.values()): continue
        # back it on the side away from the most open space
        opts = sorted(D4.items(), key=lambda kv: (free(g, x + kv[1][0], y, z + kv[1][1]), kv[0]))
        for f, (dx, dz) in reversed(opts):
            bx, bz = x - dx, z - dz
            if 0 <= bx < g.shape[0] and 0 <= bz < g.shape[2] and int(g[bx, y, bz]) in ({0, ID['airx']} | _soft()) and g[bx, y, bz] not in (L, ID['bed'], ID['chest']):
                g[bx, y, bz] = ID[backing]; st['backed'] += 1; break
    return st


def fix_doors(w):
    g = w.g; st = {'paired': 0, 'cleared': 0}
    for dn in ('door', 'door_w'):
        D = ID[dn]
        for (x, y, z) in zip(*np.nonzero(g == D)):
            x, y, z = int(x), int(y), int(z)
            if g[x, y - 1, z] == D: continue                     # the upper half: handled with its lower half
            if y + 1 < g.shape[1] and g[x, y + 1, z] != D: g[x, y + 1, z] = D; st['paired'] += 1
            # open the way through: along the axis with the most open space, clear both sides at both heights
            best = None
            for ax in ((1, 0), (0, 1)):
                op = sum(free(g, x + s * ax[0], y + k, z + s * ax[1]) for s in (-1, 1) for k in (0, 1))
                walls = sum(solid(g, x + s * ax[1], y, z + s * ax[0]) for s in (-1, 1))
                cand = (op + walls * 2, ax)
                if best is None or cand > best: best = cand
            ax = best[1]
            for s in (-1, 1):
                for k in (0, 1):
                    xx, zz = x + s * ax[0], z + s * ax[1]
                    if 0 <= xx < g.shape[0] and 0 <= zz < g.shape[2] and solid(g, xx, y + k, zz):
                        g[xx, y + k, zz] = clear_val(w, xx, y + k, zz); st['cleared'] += 1
    return st


def fix_chests(w):
    g = w.g; st = {'lids': 0}
    for (x, y, z) in zip(*np.nonzero(g == ID['chest'])):
        x, y, z = int(x), int(y), int(z)
        if y + 1 < g.shape[1] and solid(g, x, y + 1, z) and g[x, y + 1, z] not in (ID['glass'],):
            g[x, y + 1, z] = clear_val(w, x, y + 1, z); st['lids'] += 1
    return st


def all_fixes(w):
    return {'beds': fix_beds(w), 'ladders': fix_ladders(w), 'doors': fix_doors(w), 'chests': fix_chests(w)}
