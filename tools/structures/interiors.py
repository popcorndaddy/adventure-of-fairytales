"""Hand-laid castle interiors and courtyards, the way a builder would lay them out: every room has a purpose and a
plan, floors are joined by real staircases, villagers get their job blocks, and the courtyard is a working yard."""
import math
from blocks import ID

EMPTY = (0, ID['airx'])


class Room:
    """A hall floor in plan coordinates: u runs along the hall, v from the back wall (0) to the front wall (D).
    The front wall is the one with the main door."""
    def __init__(s, w, x0, z0, x1, z1, wy, along_x):
        s.w, s.wy, s.ax = w, wy, along_x
        s.x0, s.z0, s.x1, s.z1 = x0, z0, x1, z1
        if along_x: s.L, s.D = x1 - x0 - 2, z1 - z0 - 2
        else: s.L, s.D = z1 - z0 - 2, x1 - x0 - 2
        s.cu, s.mid = s.L // 2, s.D // 2
        s.reserved = set()
        s.dirs = ({'back': 'north', 'front': 'south', '+u': 'east', '-u': 'west'} if along_x else
                  {'back': 'west', 'front': 'east', '+u': 'south', '-u': 'north'})

    def xz(s, u, v):
        return (s.x0 + 1 + u, s.z0 + 1 + v) if s.ax else (s.x0 + 1 + v, s.z0 + 1 + u)

    def free(s, u, v, dy=0):
        if not (0 <= u <= s.L and 0 <= v <= s.D) or (u, v) in s.reserved: return False
        x, z = s.xz(u, v)
        return s.w.get(x, s.wy + dy, z) in EMPTY

    def put(s, u, v, name, face=None, dy=0, force=False):
        if not force and not s.free(u, v, dy): return False
        x, z = s.xz(u, v)
        s.w.put(x, s.wy + dy, z, name)
        if face: s.w.mark(x, s.wy + dy, z, s.dirs.get(face, face))
        return True

    def chest(s, u, v, table, face='front'):
        if not s.free(u, v): return
        x, z = s.xz(u, v); s.w.chest(x, s.wy, z, table); s.w.mark(x, s.wy, z, s.dirs[face])

    def bed(s, u, v_head, v_foot, face):
        """face: 'front' (head against the front wall) or 'back'."""
        if not (s.free(u, v_head) and s.free(u, v_foot)): return False
        for v, part in ((v_head, 'head'), (v_foot, 'foot')):
            x, z = s.xz(u, v); s.w.put(x, s.wy, z, 'bed'); s.w.mark(x, s.wy, z, (part, s.dirs[face]))
        return True

    def keep_clear(s, u0, v0, u1, v1):
        for u in range(u0, u1 + 1):
            for v in range(v0, v1 + 1): s.reserved.add((u, v))

    def chandelier(s, u, v, height):
        x, z = s.xz(u, v)
        if s.w.get(x, s.wy + height, z) in EMPTY and s.w.get(x, s.wy + height + 1, z) not in EMPTY: s.w.put(x, s.wy + height, z, 'chandelier')

    def sconces(s, every=4):
        for u in range(1, s.L, every):
            for v, face in ((s.D, 'back'), (0, 'front')):
                if (u, v) in s.reserved: continue
                x, z = s.xz(u, v)
                if s.w.get(x, s.wy + 2, z) in EMPTY: s.w.put(x, s.wy + 2, z, 'sconce'); s.w.mark(x, s.wy + 2, z, s.dirs[face])


def staircase(w, r, fh):
    """A two-wide stair up the back wall to the floor above, a hatch in that floor, and a rail round the hatch."""
    up = Room(w, r.x0, r.z0, r.x1, r.z1, r.wy + fh, r.ax)
    for k in range(fh):
        for v in (0, 1):
            x, z = r.xz(1 + k, v)
            w.put(x, r.wy + k, z, 'step'); w.mark(x, r.wy + k, z, r.dirs['+u'])
            for y in range(r.wy + k + 1, r.wy + k + 3):
                if y < r.wy + fh - 1 or (y == r.wy + fh - 1 and k < fh - 1): w.put(x, y, z, 'airx')   # headroom / the hatch
    for k in range(fh - 1):                                                    # rail round the hatch upstairs
        x, z = up.xz(1 + k, 2); w.put(x, up.wy, z, 'fence')
    for v in (0, 1):
        x, z = up.xz(0, v); w.put(x, up.wy, z, 'fence')
    r.keep_clear(0, 0, fh + 1, 2); up.keep_clear(0, 0, fh + 1, 2)
    return up


def great_hall(r, table, fh):
    D, L, mid, cu = r.D, r.L, r.mid, r.cu
    r.keep_clear(cu - 1, D - 2, cu + 1, D)                                        # the way in from the door
    for u in range(3, L - 1):                                                     # the long table, with an aisle opposite the door
        if cu - 1 <= u <= cu + 1: continue
        r.put(u, mid, 'mtable')
        r.put(u, mid - 1, 'chair', 'front'); r.put(u, mid + 1, 'chair', 'back')
    r.put(L, mid, 'chair', '-u')                                                  # the lord's seat at the head of the table
    r.put(L - 1, mid, 'mtable')
    for u in range(4, L - 1, 5): r.chandelier(u, mid, fh - 3)
    r.put(0, D, 'smoker', 'back'); r.put(1, D, 'table'); r.put(2, D, 'barrel', 'back'); r.put(0, D - 1, 'barrel', 'back')   # the kitchen corner
    r.put(0, D - 2, 'cauldron')
    r.chest(L, D, table, 'back'); r.put(L - 1, D, 'barrel', 'back'); r.put(L, D - 1, 'pot_deco')
    r.sconces(4)


def library(r, table, fh):
    D, L, mid, cu = r.D, r.L, r.mid, r.cu
    for u in range(0, L + 1):                                                     # shelves floor to head height along both long walls
        for v in (D, 0):
            if r.put(u, v, 'bookshelf'): r.put(u, v, 'bookshelf', dy=1)
    for a in (cu - 3, cu + 2):                                                    # two reading tables, chairs either side, candles
        for u in (a, a + 1):
            if r.put(u, mid, 'mtable'): r.put(u, mid, 'candle', dy=1)
            r.put(u, mid - 1, 'chair', 'front'); r.put(u, mid + 1, 'chair', 'back')
    r.put(cu, mid, 'lectern', 'front')                                            # the librarian's lectern
    r.put(L, 1, 'cartography'); r.put(L, 2, 'globe'); r.put(L, D - 1, 'hourglass')
    r.chest(L, mid, table, '-u')
    r.chandelier(cu, mid, fh - 3)


def bedrooms(r, table, fh):
    D, L, mid = r.D, r.L, r.mid
    for u in range(1, L, 3):                                                      # beds head to the front wall, a nightstand with a lamp
        if r.bed(u, D, D - 1, 'front'):
            if r.put(u + 1, D, 'drawer', 'back'): r.put(u + 1, D, 'lantern', dy=1)
            r.chest(u, D - 2, 'keep_room', 'front') if u % 2 else None
    for u in range(8, L, 3):                                                      # and along the back wall, past the stairs
        if r.bed(u, 0, 1, 'back'):
            if r.put(u + 1, 0, 'drawer', 'front'): r.put(u + 1, 0, 'lantern', dy=1)
    for u in range(1, L): r.put(u, mid, 'carpet_r')
    r.put(L, mid, 'brewing'); r.put(L, mid - 1, 'pot_deco')                       # the cleric's stand
    r.chandelier(r.cu, mid, fh - 3)


def armory(r, table, fh):
    D, L, mid = r.D, r.L, r.mid
    for k, n in enumerate(('blast', 'grindstone', 'smithing', 'anvil', 'fletching')):    # armorer, weaponsmith, toolsmith, fletcher
        r.put(8 + 2 * k, 0, n, 'front')
    for u in range(1, L, 2):                                                      # barracks bunks along the front
        r.bed(u, D, D - 1, 'front')
    for u in (2, 6, 10):
        r.chest(u, D - 2, 'armory', 'front')
    r.put(L, mid - 1, 'hay'); r.put(L, mid - 1, 'target', dy=1)                   # a practice target
    r.put(L, mid + 1, 'hay'); r.put(L, mid + 1, 'target', dy=1)
    r.chandelier(r.cu, mid, fh - 3)


ROOMS = {'dining': great_hall, 'library': library, 'bedrooms': bedrooms, 'storage': armory}


def furnish_hall(w, x0, z0, x1, z1, y0, floors, fh, along_x, table):
    """Called by Castle2.hall in place of the old scattered furniture and corner ladder."""
    r = Room(w, x0, z0, x1, z1, y0 + 1, along_x)
    kinds = ['dining'] + [['library', 'bedrooms', 'storage'][(f - 1) % 3] for f in range(1, floors)]
    for f, kind in enumerate(kinds):
        nxt = staircase(w, r, fh) if f < floors - 1 else None
        ROOMS[kind](r, table if f == 0 else 'keep_room', fh)
        gx, gz = r.xz(r.cu, r.mid); w.garrison.append((gx, r.wy, gz))
        if nxt is None: break
        r = nxt


# ---------------------------------------------------------------- the courtyard
WALK = None


def top_y(w, x, z):
    col = w.g[int(x), :, int(z)]
    nz = [y for y in range(len(col) - 1, -1, -1) if col[y] not in EMPTY]
    return nz[0] if nz else -1


def dress_courtyard(w, cx, cz, R, seed=0):
    """Turn the open ground inside the walls into a working yard: paved ways from the gates to the doors, a well,
    market stalls, a training yard with dummies and targets, a cart, hay and stores, lamp posts and benches."""
    global WALK
    WALK = {ID[k] for k in ('grass', 'path', 'cobble2', 'stone_b', 'gravel', 'dirt', 'cdirt', 'moss') if k in ID}
    r = w.rnd
    ground = {}
    for x in range(int(cx - R), int(cx + R) + 1):
        for z in range(int(cz - R), int(cz + R) + 1):
            if not (0 < x < w.X - 1 and 0 < z < w.Z - 1) or math.hypot(x - cx, z - cz) > R: continue
            y = top_y(w, x, z)
            if y >= 0 and w.g[x, y, z] in WALK: ground[(x, z)] = y
    # paved ways: from the yard centre to every gate and door, three wide, kept clear of everything
    keep = set()
    targets = [(gx, gz) for (gx, gz, _) in getattr(w, 'gates', [])] + [(dx, dz) for (dx, dz) in getattr(w, 'doors', [])]
    for (tx, tz) in targets:
        n = int(math.hypot(tx - cx, tz - cz)) + 1
        for i in range(n + 1):
            px, pz = cx + (tx - cx) * i / n, cz + (tz - cz) * i / n
            for a in range(-2, 3):
                for b in range(-2, 3):
                    q = (int(round(px)) + a, int(round(pz)) + b); keep.add(q)
                    if abs(a) <= 1 and abs(b) <= 1 and q in ground:
                        y = ground[q]; w.put(q[0], y, q[1], 'cobble2' if (q[0] * 7 + q[1] * 3) % 5 else 'path')
                        if w.get(q[0], y + 1, q[1]) not in EMPTY and w.get(q[0], y + 1, q[1]) in (ID.get('tall_grass'), ID.get('flower_y'), ID.get('flower_r'), ID.get('fern')): w.put(q[0], y + 1, q[1], None)
    used = set(keep)

    def fits(x, z, w_, d_, gap=1):
        ys = set()
        for a in range(-gap, w_ + gap):
            for b in range(-gap, d_ + gap):
                q = (x + a, z + b)
                if q not in ground or q in used: return None
                if 0 <= a < w_ and 0 <= b < d_: ys.add(ground[q])
        return ys.pop() if len(ys) == 1 else None

    def claim(x, z, w_, d_, gap=1):
        for a in range(-gap, w_ + gap):
            for b in range(-gap, d_ + gap): used.add((x + a, z + b))

    cells = sorted(ground, key=lambda q: (math.hypot(q[0] - cx, q[1] - cz), (q[0] * 31 + q[1] * 17 + seed) % 7))

    def place(w_, d_, build, near=None, gap=1, tries=None):
        pool = cells if near is None else sorted(cells, key=lambda q: math.hypot(q[0] - near[0], q[1] - near[1]))
        for (x, z) in pool[:tries]:
            y = fits(x, z, w_, d_, gap)
            if y is None: continue
            claim(x, z, w_, d_, gap); build(x, z, y); w.yard_log = getattr(w, 'yard_log', []) + [(build.__name__ if hasattr(build, '__name__') else 'x', x, z)]; return (x, z)
        return None

    def well(x, z, y):
        for a in range(3):
            for b in range(3):
                w.put(x + a, y, z + b, 'water' if (a, b) == (1, 1) else 'stone_b'); w.put(x + a, y + 1, z + b, None if (a, b) == (1, 1) else 'stone_b')
        for (a, b) in ((0, 0), (2, 0), (0, 2), (2, 2)): w.put(x + a, y + 2, z + b, 'fence'); w.put(x + a, y + 3, z + b, 'fence')
        for a in range(3):
            for b in range(3): w.put(x + a, y + 4, z + b, 'deck')
        w.put(x + 1, y + 3, z + 1, 'chain'); w.put(x + 1, y + 2, z + 1, 'lantern')

    def stall(x, z, y):
        cols = r.choice([('w_red', 'w_white'), ('w_blue', 'w_yellow'), ('w_green', 'w_white')])
        for (a, b) in ((0, 0), (3, 0), (0, 2), (3, 2)): w.put(x + a, y + 1, z + b, 'fence'); w.put(x + a, y + 2, z + b, 'fence')
        for a in range(-1, 5):
            for b in range(-1, 4): w.put(x + a, y + 3, z + b, cols[a % 2])
        w.put(x + 1, y + 1, z, 'barrel'); w.put(x + 2, y + 1, z, 'crate'); w.chest(x + 1, y + 1, z + 2, 'market')
        w.put(x + 2, y + 1, z + 2, r.choice(['loom', 'composter', 'stonecut', 'cartography']))     # a trade for the stallholder

    def dummies(x, z, y):
        for a in (0, 2, 4):
            w.put(x + a, y + 1, z, 'fence'); w.put(x + a, y + 2, z, 'hay'); w.put(x + a, y + 3, z, 'pumpkin')
        for a in (1, 3): w.put(x + a, y + 1, z + 3, 'hay'); w.put(x + a, y + 2, z + 3, 'target')
        for a in range(5): w.put(x + a, y, z + 1, 'gravel'); w.put(x + a, y, z + 2, 'gravel')

    def stores(x, z, y):
        for (a, b, n) in ((0, 0, 'hay'), (1, 0, 'hay'), (0, 1, 'hay'), (1, 1, 'barrel'), (2, 0, 'crate'), (2, 1, 'sack')):
            w.put(x + a, y + 1, z + b, n)
        w.put(x, y + 2, z, 'hay')

    def lamp(x, z, y):
        for k in (1, 2, 3): w.put(x, y + k, z, 'fence')
        w.put(x, y + 4, z, 'lantern')

    def bench(x, z, y):
        w.put(x, y + 1, z, 'bench'); w.put(x + 1, y + 1, z, 'bench')

    def bed_of_flowers(x, z, y):
        for a in range(3):
            for b in range(2):
                w.put(x + a, y, z + b, 'grass'); w.put(x + a, y + 1, z + b, r.choice(['flower_r', 'flower_y', 'flower_w', 'lotv']))

    import camps
    has_well = any(w.get(x, y - 1, z) == ID['water'] for (x, z), y in ground.items())
    centre = (int(cx), int(cz))
    if not has_well: place(3, 3, well, near=centre, gap=2)
    for k in range(3): place(4, 3, stall, gap=1)
    place(5, 4, dummies, gap=1)
    if place(13, 5, lambda x, z, y: camps.cart(w, x + 3, z + 2, y - 1), gap=1) is None: pass
    for k in range(2): place(3, 2, stores, gap=1)
    for k in range(3): place(3, 2, bed_of_flowers, gap=1)
    for k in range(4): place(2, 1, bench, near=centre, gap=1)
    # lamp posts along the paved ways
    for (x, z) in sorted(keep):
        if (x * 13 + z * 7) % 23 == 0 and (x, z) in ground and (x, z) not in used:
            edge = any((x + a, z + b) not in keep for a in (-1, 0, 1) for b in (-1, 0, 1))
            if edge: lamp(x, z, ground[(x, z)]); used.add((x, z))
