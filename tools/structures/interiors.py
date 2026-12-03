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

    def ff(s, piece):
        import buildings as bd
        return bd.ff(bd.PALETTES[getattr(s.w, 'pal', 'nordic')], piece)

    def deco(s, name):
        import buildings as bd
        return bd.deco(name)

    def mod(s, name):
        from blocks import mod
        return mod(name)

    def setp(s, u, v, dy, props):
        x, z = s.xz(u, v); s.w.mark(x, s.wy + dy, z, props)

    def chandelier(s, u, v, height):
        x, z = s.xz(u, v)
        for dy in range(2, height + 6):                                         # hang it from the ceiling, wherever that is
            if s.w.get(x, s.wy + dy, z) not in EMPTY:
                if dy >= 3 and s.w.get(x, s.wy + dy - 1, z) in EMPTY: s.w.put(x, s.wy + dy - 1, z, s.ff('chandelier'))
                return

    def sconces(s, every=4):
        for u in range(1, s.L, every):
            for v, face in ((s.D, 'back'), (0, 'front')):
                if (u, v) in s.reserved: continue
                x, z = s.xz(u, v)
                if s.w.get(x, s.wy + 2, z) in EMPTY and s.w.get(x + (0 if s.ax else (1 if v == s.D else -1)), s.wy + 2, z + ((1 if v == s.D else -1) if s.ax else 0)) not in EMPTY:
                    s.w.put(x, s.wy + 2, z, s.ff('wall_light')); s.w.mark(x, s.wy + 2, z, s.dirs[face])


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
    """The great hall: a long feasting table set with food and drink, the lord's seat at its head, a kitchen at the
    door end with a stove, cooking pot and cutting board, herbs hung from the beams, rugs, paintings and lights."""
    D, L, mid, cu = r.D, r.L, r.mid, r.cu
    pal = getattr(r.w, 'pal', 'nordic')
    r.keep_clear(cu - 1, D - 2, cu + 1, D)                                        # the way in from the door
    food = {'royal': ['royal_platter', 'royal_food_0', 'royal_food_1', 'royal_chalices'], 'venthyr': ['venthyr_platter', 'venthyr_food_0', 'venthyr_food_1', 'venthyr_chalices'],
            'nordic': ['nordic_sweetrolls', 'tankards_honeymead', 'nordic_mead_bottles', 'nordic_boiled_creme_treats'],
            'dunmer': ['dunmer_pottery_0', 'tankards_sweetberry', 'bowl_mushroom_stew', 'dunmer_pottery_1']}.get(pal, ['tankards_empty', 'bowl_empty'])
    for u in range(3, L - 1):                                                     # the long table, with an aisle opposite the door
        if cu - 1 <= u <= cu + 1: continue
        if r.put(u, mid, 'mtable'):
            r.put(u, mid, r.deco(food[u % len(food)]) if u % 3 else r.deco('royal_candelabra' if pal == 'royal' else 'venthyr_candles' if pal == 'venthyr' else 'bone_candles' if pal == 'bone' else 'tankards_empty'), 'front', dy=1)
        r.put(u, mid - 1, r.ff('chair'), 'front'); r.put(u, mid + 1, r.ff('chair'), 'back')
    r.put(L, mid, r.ff('chair'), '-u')                                            # the lord's seat at the head of the table
    if r.put(L - 1, mid, 'mtable'): r.put(L - 1, mid, r.deco('royal_crown' if pal == 'royal' else 'coin_stack_gold'), 'front', dy=1)
    r.put(L, mid - 1, r.ff('floor_light')); r.put(L, mid + 1, r.ff('floor_light'))
    for u in range(4, L - 1, 5): r.chandelier(u, mid, fh - 3)
    # the kitchen corner by the door end
    r.put(0, D, r.mod('farmersdelight:stove'), 'back'); r.put(0, D, r.mod('farmersdelight:cooking_pot'), dy=1)
    r.put(1, D, r.ff('counter'), 'back'); r.put(1, D, r.mod('farmersdelight:cutting_board'), 'back', dy=1)
    r.put(2, D, r.mod('farmersdelight:oak_cabinet'), 'back'); r.put(0, D - 1, 'barrel', 'back')
    r.put(0, D - 2, r.mod('farmersdelight:onion_crate')); r.put(0, D - 2, r.deco('hanging_herbs'), dy=fh - 3)
    r.put(1, D, r.deco('hanging_herbs'), dy=fh - 3); r.put(2, D - 1, r.mod('farmersdelight:cabbage_crate'))
    r.chest(L, D, table, 'back'); r.put(L - 1, D, r.ff('lockbox'), 'back'); r.put(L, D - 1, 'pot_deco')
    for u in range(4, L - 2, 6): r.put(u, 0, r.ff('painting_small'), 'front', dy=2)
    for u in range(4, L - 1):
        for v in (mid - 2, mid + 2):
            if r.free(u, v): r.put(u, v, r.ff('carpet'))
    r.sconces(4)


def library(r, table, fh):
    D, L, mid, cu = r.D, r.L, r.mid, r.cu
    for u in range(0, L + 1):                                                     # shelves floor to head height along both long walls
        for v in (D, 0):
            if r.put(u, v, 'bookshelf'): r.put(u, v, r.ff('bookshelf'), 'back' if v == D else 'front', dy=1)
    for a in (cu - 3, cu + 2):                                                    # two reading tables, chairs either side, books and candles
        for i, u in enumerate((a, a + 1)):
            if r.put(u, mid, r.ff('table_small')): r.put(u, mid, r.deco(['book_stack', 'paper_stack'][i]), 'front', dy=1)
            r.put(u, mid - 1, r.ff('chair'), 'front'); r.put(u, mid + 1, r.ff('chair'), 'back')
    r.put(cu, mid, 'lectern', 'front')                                            # the librarian's lectern
    r.put(cu, mid - 1, r.deco('floating_tomes'), 'front', dy=1)
    r.put(L, 1, 'cartography'); r.put(L, 2, 'globe'); r.put(L, D - 1, 'hourglass')
    r.put(L, mid + 1, r.ff('floor_light'))
    r.chest(L, mid, table, '-u')
    for u in range(2, L - 1):
        if r.free(u, mid + 2): r.put(u, mid + 2, r.ff('carpet'))
    r.chandelier(cu, mid, fh - 3)


def bedrooms(r, table, fh):
    D, L, mid = r.D, r.L, r.mid
    for u in range(1, L, 3):                                                      # beds head to the front wall, a nightstand with a lamp
        if r.bed(u, D, D - 1, 'front'):
            if r.put(u + 1, D, r.ff('drawer'), 'back'): r.put(u + 1, D, 'lantern', dy=1)
            if u % 2: r.chest(u, D - 2, 'keep_room', 'front')
            else: r.put(u, D - 2, r.ff('cushion'), 'back')
    for u in range(8, L, 3):                                                      # and along the back wall, past the stairs
        if r.bed(u, 0, 1, 'back'):
            if r.put(u + 1, 0, r.ff('drawer'), 'front'): r.put(u + 1, 0, 'lantern', dy=1)
    for u in range(1, L):
        if r.free(u, mid): r.put(u, mid, r.ff('carpet'))
    # a wardrobe and a dresser with a mirror at the far end
    if r.put(L, mid - 1, r.ff('wardrobe_bottom'), '-u'): r.put(L, mid - 1, r.ff('wardrobe_top'), '-u', dy=1)
    r.put(L, mid + 1, r.ff('dresser'), '-u')
    r.put(L, mid, 'brewing'); r.put(L - 1, mid, r.deco('potion_bottles'), 'front')   # the cleric's stand
    r.chandelier(r.cu, mid, fh - 3)
    r.sconces(6)


def armory(r, table, fh):
    D, L, mid = r.D, r.L, r.mid
    for k, n in enumerate(('blast', 'grindstone', 'smithing', 'anvil', 'fletching')):    # armorer, weaponsmith, toolsmith, fletcher
        r.put(8 + 2 * k, 0, n, 'front')
        r.put(9 + 2 * k, 0, r.mod('supplementaries:item_shelf'), 'front', dy=1)
    for u in range(1, L, 2):                                                      # barracks bunks along the front
        r.bed(u, D, D - 1, 'front')
    for u in (2, 6, 10):
        r.chest(u, D - 2, 'armory', 'front')
    for u in (4, 8):
        r.put(u, D - 2, r.ff('lockbox'), 'front')
    r.put(L, mid - 1, 'hay'); r.put(L, mid - 1, 'target', dy=1)                   # a practice target
    r.put(L, mid + 1, 'hay'); r.put(L, mid + 1, 'target', dy=1)
    r.put(r.cu, mid, r.ff('table_small')); r.put(r.cu, mid, r.deco('coin_stack_iron'), 'front', dy=1)
    r.put(r.cu - 1, mid, r.ff('stool')); r.put(r.cu + 1, mid, r.ff('stool'))
    r.chandelier(r.cu, mid, fh - 3)
    r.sconces(5)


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


def dress_courtyard(w, cx, cz, R, seed=0, plan=(), pal='nordic', extras=('well', 'stalls', 'dummies', 'cart', 'stores', 'flowers', 'benches')):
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
            for a in range(-1, 2):
                for b in range(-1, 2):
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

    # the castle's own buildings first: each faces the yard centre, sits on levelled ground, and gets a path to its door
    import buildings as bd
    P = bd.PALETTES[pal] if isinstance(pal, str) else pal

    def fits_b(x, z, w_, d_, gap):
        """Footprint on open yard ground within 2 blocks of level; the ring round it may lean on a wall but not on
        anything already laid out in the yard."""
        ys = []
        for a in range(-gap, w_ + gap):
            for b in range(-gap, d_ + gap):
                q = (x + a, z + b)
                inside = 0 <= a < w_ and 0 <= b < d_
                if q in used and (inside or q not in keep): return None
                if inside:
                    if q not in ground: return None
                    ys.append(ground[q])
        return max(ys) if max(ys) - min(ys) <= 2 else None

    def lay_path(x, z):
        """From a door step, walk toward the yard centre laying path until a paved way (or the centre) is reached."""
        n = int(math.hypot(cx - x, cz - z)) + 1
        for i in range(n + 1):
            q = (int(round(x + (cx - x) * i / n)), int(round(z + (cz - z) * i / n)))
            if q in keep: break
            if q in ground and (q not in used or i < 3):
                w.put(q[0], ground[q], q[1], 'path'); used.add(q)

    w.buildings_log = []
    import os
    if os.environ.get('YDBG'):
        for z in range(int(cz - R), int(cz + R) + 1):
            print(''.join(('K' if (x, z) in keep else 'U' if (x, z) in used else chr(48 + ground[(x, z)] % 10)) if (x, z) in ground else '#' for x in range(int(cx - R), int(cx + R) + 1)))
    for item in plan:
        name, kw = (item, {}) if isinstance(item, str) else (item[0], dict(item[1]))
        if name in ('fountain', 'fountain_s', 'training', 'well'):
            yard = {'fountain': (7, 7, lambda x, z, y: bd.fountain(w, x + 3, z + 3, y)), 'fountain_s': (5, 5, lambda x, z, y: bd.fountain(w, x + 2, z + 2, y, R=2)), 'training': (7, 5, lambda x, z, y: bd.training_yard(w, x, z, y)),
                    'well': (3, 3, lambda x, z, y: bd.well(w, x + 1, z + 1, y))}[name]
            w.buildings_log.append((name, place(yard[0], yard[1], yard[2], near=kw.get('near', (int(cx), int(cz))) if name != 'training' else None, gap=1)))
            continue
        fn, W_, D_ = bd.BUILDINGS[name]
        near = kw.pop('near', None)
        best = None; done = False
        for (x, z) in cells:
            ddx, ddz = cx - x, cz - z
            pref = ('east' if ddx > 0 else 'west') if abs(ddx) > abs(ddz) else ('south' if ddz > 0 else 'north')
            faces = [kw['face']] if 'face' in kw else [pref] + [d for d in ('south', 'east', 'west', 'north') if d != pref]
            for fi, face in enumerate(faces):
                fw, fd = (W_, D_) if face in ('south', 'north') else (D_, W_)
                x0, z0 = x - fw // 2, z - fd // 2
                y = fits_b(x0, z0, fw, fd, 1)
                if y is None: continue
                fr = bd.Frame(w, x0, z0, y, face, W_, D_)
                front = [fr.xz(u, v) for u in range(W_ // 2 - 1, W_ // 2 + 2) for v in (-1, -2)]
                if any(q not in ground or (q in used and q not in keep) for q in front): continue
                if any(abs(ground[q] - y) > 1 for q in front): continue
                # hug the walls: count ring cells that are wall (not yard), prefer facing the centre, then nearness to `near`
                hug = sum(1 for a_ in range(-1, fw + 1) for b_ in range(-1, fd + 1)
                          if not (0 <= a_ < fw and 0 <= b_ < fd) and (x0 + a_, z0 + b_) not in ground)
                score = hug * 2 - fi * 3 - (math.hypot(x - near[0], z - near[1]) if near else 0)
                if best is None or score > best[0]: best = (score, x0, z0, y, face)
        if best:
            _, x0, z0, y, face = best
            claim(x0, z0, fw if False else ((W_, D_) if face in ('south', 'north') else (D_, W_))[0], ((W_, D_) if face in ('south', 'north') else (D_, W_))[1], 1)
            args = {k: v for k, v in kw.items() if k != 'face'}
            f = fn(w, x0, z0, y, face, P, **args)
            dx_, dz_ = f.xz(W_ // 2, -2)
            lay_path(dx_, dz_)
            w.buildings_log.append((name, x0, z0, y, face)); done = True
        if not done: w.buildings_log.append((name, None))
    import camps
    has_well = any(w.get(x, y - 1, z) == ID['water'] for (x, z), y in ground.items())
    centre = (int(cx), int(cz))
    if not has_well and 'well' in extras: place(3, 3, well, near=centre, gap=2)
    for k in range(3 if 'stalls' in extras else 0): place(4, 3, stall, gap=1)
    if 'dummies' in extras: place(5, 4, dummies, gap=1)
    if 'cart' in extras and place(13, 5, lambda x, z, y: camps.cart(w, x + 3, z + 2, y - 1), gap=1) is None: pass
    for k in range(2 if 'stores' in extras else 0): place(3, 2, stores, gap=1)
    for k in range(3 if 'flowers' in extras else 0): place(3, 2, bed_of_flowers, gap=1)
    for k in range(4 if 'benches' in extras else 0): place(2, 1, bench, near=centre, gap=1)
    # lamp posts along the paved ways
    for (x, z) in sorted(keep):
        if (x * 13 + z * 7) % 23 == 0 and (x, z) in ground and (x, z) not in used:
            edge = any((x + a, z + b) not in keep for a in (-1, 0, 1) for b in (-1, 0, 1))
            if edge: lamp(x, z, ground[(x, z)]); used.add((x, z))
