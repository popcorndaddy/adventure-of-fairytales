"""Castle towns that grow out of the land, after the classic hilltop-town and mountain-castle builds:

  hill  - a terraced hill whose top is ringed by a wall that follows the hill's own irregular outline: straight
          curtain runs between round towers with corbelled tops and dark cone roofs, grey rock outcrops at its foot,
          a road winding up to the gatehouse, houses packed along the inside of the wall facing a lane, a main street
          climbing to a square, and on a raised knoll the cathedral with its bell tower and the keep; fields of wheat
          and flowers all round the hill.
  crag  - a steep rock mountain: a walled lower bailey with a village on a broad ledge, switchback stairs, and on the
          summit a tall gothic palace with buttresses, pinnacles and a cluster of needle spires.
"""
import math, numpy as np
from blocks import ID
from castlekit2 import Castle2
import buildings as bd
import townhouse as th
from townhouse import V
from citadel import THEMES as CT, theme

EMPTY = (0, ID['airx'])


def smooth(t): t = min(1, max(0, t)); return t * t * (3 - 2 * t)


class Town(Castle2):
    pass


def outline_fn(R0, rnd, amp=(.16, .10, .06), aspect=1.0):
    p = [rnd.uniform(0, 6.28) for _ in range(3)]
    def f(a):
        e = 1.0 if aspect == 1.0 else aspect / math.sqrt((math.cos(a)) ** 2 + (aspect * math.sin(a)) ** 2)
        return R0 * e * (1 + amp[0] * math.sin(2 * a + p[0]) + amp[1] * math.sin(3 * a + p[1]) + amp[2] * math.sin(5 * a + p[2]))
    return f


# ------------------------------------------------------------------ towers with character
def fancy_tower(w, cx, cz, R, H, base, T, roof=None, flag=None, cone=1.0, square=False):
    """A round (or square) tower with a corbelled, crenellated overhang and a flared cone roof with a finial and banner."""
    roof = roof or T['spire_roof']
    if square:
        top = w.square_tower(int(cx - R), int(cz - R), int(cx + R), int(cz + R), H, roof=None, base=base)
    else:
        top = w.round_tower(cx, cz, R, H, roof=None, base=base)
    corb = V(T['corbel'])
    Ro = R + 1.0
    for x in range(int(cx - Ro - 2), int(cx + Ro + 3)):
        for z in range(int(cz - Ro - 2), int(cz + Ro + 3)):
            d = max(abs(x - cx), abs(z - cz)) if square else math.hypot(x - cx, z - cz)
            if R - .2 < d <= Ro + .1:
                ddx, ddz = cx - x, cz - z
                fc = ('east' if ddx > 0 else 'west') if abs(ddx) >= abs(ddz) else ('south' if ddz > 0 else 'north')
                w.put(x, top - 1, z, corb); w.mark(x, top - 1, z, {'half': 'top', 'facing': fc, 'shape': 'straight', 'waterlogged': 'false'})
                w.put(x, top, z, w.M());
                if (x + z) % 2 == 0: w.put(x, top + 1, z, w.M())
            elif d <= R - .2:
                w.put(x, top, z, w.M('floor'))
    rh = int(Ro * 2.1 * cone) + 3
    for x in range(int(cx - Ro - 3), int(cx + Ro + 4)):
        for z in range(int(cz - Ro - 3), int(cz + Ro + 4)):
            d = max(abs(x - cx), abs(z - cz)) if square else math.hypot(x - cx, z - cz)
            for k in range(rh):
                f = k / rh
                rr = (Ro + .6) * (1 - f) ** (1.35 if not square else 1.0)
                if k == 0: rr = Ro + 1.1                                           # the flared eave
                if rr - 1.3 < d <= rr: w.put(x, top + 2 + k, z, roof)
    py = top + 2 + rh
    for k in range(3): w.put(cx, py + k - 1, cz, V('minecraft:lightning_rod') if k == 2 else 'fence')
    if flag: w.put(cx, py + 2, cz, flag); w.mark(cx, py + 2, cz, 'east')
    return top


def boulder(w, x, y, z, r, rnd, mats):
    R = rnd.uniform(2.2, 4.4)
    for dx in range(-4, 5):
        for dy in range(-3, 5):
            for dz in range(-4, 5):
                d = math.sqrt(dx * dx + (dy * 1.3) ** 2 + dz * dz) + rnd.uniform(-.4, .4)
                if d <= R: w.put(x + dx, y + dy, z + dz, V(rnd.choice(mats)))


# ------------------------------------------------------------------ the hill town
def build_hill(name, T, seed):
    S = T['size']; C = S // 2
    w = Town(S, 150, S, seed, mat=T['castle_mat']); r = w.rnd
    w.pal = T['pal']; GY = w.GY
    w.hillinfo = (C, C, S * .72); w.center = (C, C)
    R0 = T.get('hill_r', 66); Ht = T.get('hill_h', 14); slope = T.get('slope', 30)
    Rfun = outline_fn(R0, r, T.get('amp', (.16, .10, .06)), T.get('aspect', 1.0))
    moat = T.get('moat_w', 0); lake = T.get('lake_a')
    Rc, Hc = 20, 6                                                          # the knoll at the top
    kx, kz = C + r.randint(-6, 6), C - 10 + r.randint(-4, 4)               # knoll centre, a little toward the back
    occ = np.zeros((S, S), np.int8)
    H = np.zeros((S, S), int)
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C); Rw = Rfun(a)
            if d <= Rw: h = Ht
            else:
                t = (d - Rw) / slope
                h = int(round(Ht * (1 - smooth(t)) / 2.0)) * 2                 # terraced: two-block steps
            dk = math.hypot(x - kx, z - kz)
            if dk < Rc: h = Ht + Hc
            if moat and Rw + 1 < d < Rw + 1 + moat: h = -4
            if lake is not None and d > Rw + 4 and abs(((a - lake + math.pi) % (2 * math.pi)) - math.pi) < 1.15 and max(abs(x - C), abs(z - C)) < C - 10: h = -5
            H[x, z] = GY + h
    for x in range(S):
        for z in range(S):
            h = H[x, z]
            for y in range(0, h): w.put(x, y, z, 'dirt')
            if h < GY:
                w.put(x, h, z, V('minecraft:gravel') if (x + z) % 3 else V('minecraft:sand'))
                for y in range(h + 1, GY + 1): w.put(x, y, z, 'water')
                w.gh[(x, z)] = GY + 1
                continue
            w.put(x, h, z, 'grass'); w.gh[(x, z)] = h + 1
    # rock faces on terrace risers outside the wall, and outcrops at the wall's foot
    rock = T['rock']
    for x in range(1, S - 1):
        for z in range(1, S - 1):
            h = H[x, z]
            lower = min(H[x - 1, z], H[x + 1, z], H[x, z - 1], H[x, z + 1])
            if h - lower >= 2 and r.random() < .55:
                for y in range(lower + 1, h + 1): w.put(x, y, z, V(r.choice(rock)))
    top = GY + Ht + 1
    # ---- the wall: vertices along the outline, straight runs between them
    n = max(10, int(2 * math.pi * R0 / 31))
    gate_a = math.pi / 2
    angs = [gate_a + 2 * math.pi * i / n for i in range(n)]
    verts = [(C + math.cos(a) * (Rfun(a) - 2), C + math.sin(a) * (Rfun(a) - 2), a) for a in angs]
    wall_h = T.get('wall_h', 9)
    for i in range(n):
        (ax, az, _), (bx, bz, _) = verts[i], verts[(i + 1) % n]
        w.wall((ax, az), (bx, bz), wall_h + Ht, th=3, y0=GY)
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C)
            if abs(d - (Rfun(a) - 2)) < 2.5: occ[x, z] = 4
    # outcrops along the outside of the wall
    for i in range(n * 9):
        a = r.uniform(0, 2 * math.pi)
        if abs(((a - gate_a + math.pi) % (2 * math.pi)) - math.pi) < .25: continue
        d = Rfun(a) + r.uniform(1, 9)
        x, z = int(C + math.cos(a) * d), int(C + math.sin(a) * d)
        if 4 < x < S - 4 and 4 < z < S - 4: boulder(w, x, H[x, z] - 1, z, 3, r, rock)
    # towers at the vertices (the one at the gate becomes the gatehouse)
    tops = []
    for i, (vx, vz, a) in enumerate(verts):
        if i == 0: continue
        big = i % 3 == 0
        Rt = 4.2 if big else 3.3
        t = fancy_tower(w, vx, vz, Rt, wall_h + Ht + (7 if big else 4), GY, T, flag=T['flags'][i % 2] if T['flags'][0] else None, square=(T.get('square_every', 0) and i % T['square_every'] == 0))
        tops.append((vx, vz, a, Rt))
        for xx in range(int(vx - 6), int(vx + 7)):
            for zz in range(int(vz - 6), int(vz + 7)):
                if 0 <= xx < S and 0 <= zz < S and math.hypot(xx - vx, zz - vz) < Rt + 1.5: occ[xx, zz] = 4
    # doors from the wall-walk into each tower
    walk_y = GY + wall_h + Ht + 1
    for (vx, vz, a, Rt) in tops:
        for x in range(int(vx - Rt - 1), int(vx + Rt + 2)):
            for z in range(int(vz - Rt - 1), int(vz + Rt + 2)):
                if math.hypot(x - vx, z - vz) < Rt - .9: w.put(x, walk_y - 1, z, w.M('floor'))
        ta = math.atan2(vz - C, vx - C)
        for sgn in (-1, 1):
            ux, uz = -math.sin(ta) * sgn, math.cos(ta) * sgn
            for k in np.arange(Rt - 1.5, Rt + 1.2, .5):
                w.put(vx + ux * k, walk_y, vz + uz * k, 'airx'); w.put(vx + ux * k, walk_y + 1, vz + uz * k, 'airx')
    # the gatehouse and the road winding up to it
    gx, gz, _ = verts[0]; gx, gz = int(round(gx)), int(round(gz))
    w.gh[(gx, gz)] = top
    w.grand_gate(gx, gz, 'south', w=3, H=10, roof=T['spire_roof'], flag=T['flags'][0])
    road = []
    x, z = float(gx), float(gz + 4)
    phase = r.uniform(0, 6.28)
    while z < S - 2:
        z += .5
        x = gx + math.sin(phase + (z - gz) / 11.0) * 9 * smooth((z - gz) / 20)
        road.append((x, z))
    for (x, z) in road:
        for b in (-2, -1, 0, 1, 2):
            px, pz = int(round(x + b)), int(round(z))
            if not (0 <= px < S and 0 <= pz < S): continue
            h = H[px, pz]
            if h < GY:                                                      # a bridge over the moat or lake
                w.put(px, GY + 1, pz, V(T.get('bridge', 'minecraft:spruce_planks')) if abs(b) < 2 else w.M())
                if abs(b) == 2: w.put(px, GY + 2, pz, V('minecraft:stone_brick_wall'))
                if abs(b) < 2 and int(pz) % 6 == 0:
                    for y in range(h, GY + 1): w.put(px, y, pz, w.M())
                occ[px, pz] = 1; continue
            for y in range(h + 1, h + 4): w.put(px, y, pz, 'airx')
            w.put(px, h, pz, V('minecraft:dirt_path') if abs(b) < 2 else V(r.choice(['minecraft:coarse_dirt', 'minecraft:gravel', 'minecraft:dirt_path'])))
            occ[px, pz] = 1
    for (x, z) in road[::14]:
        px, pz = int(round(x + 3)), int(round(z))
        if 0 < px < S - 1 and 0 < pz < S - 1 and occ[px, pz] == 0: th.lamp(w, px, H[px, pz] + 1, pz, T)
    # ---- inside: a lane round the inside of the wall, the main street to the knoll, a square, side streets
    def pave(x, z, main=False):
        if not (0 <= x < S and 0 <= z < S) or occ[x, z] in (2, 4): return
        y = w.gh[(x, z)] - 1
        w.put(x, y, z, V(r.choice(T['pave_main'] if main else T['pave'])))
        occ[x, z] = 1
    lane_in = T.get('lane_in', 13)
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C); Rw = Rfun(a) - 2
            if Rw - lane_in - 2 <= d <= Rw - lane_in + 1 and math.hypot(x - kx, z - kz) > Rc + 2: pave(x, z)
    for t in np.arange(0, 1.0, .004):                                      # main street: gate to the knoll, gently curving
        x = gx + (kx - gx) * t + math.sin(t * math.pi) * 6
        z = gz + (kz + Rc - gz) * t
        for b in range(-2, 3): pave(int(round(x + b)), int(round(z)), main=True)
    sq = (int(round(gx + (kx - gx) * .62 + 5)), int(round(gz + (kz + Rc - gz) * .62)))     # the market square on the way up
    for x in range(sq[0] - 11, sq[0] + 12):
        for z in range(sq[1] - 8, sq[1] + 9):
            if 0 <= x < S and 0 <= z < S and occ[x, z] != 4 and math.hypot(x - kx, z - kz) > Rc + 1:
                w.put(x, w.gh[(x, z)] - 1, z, V(r.choice(T['pave_main']))); occ[x, z] = 3
    for a in np.arange(0, 2 * math.pi, 2 * math.pi / 7):                    # side streets from the knoll to the wall lane
        if abs(((a - gate_a + math.pi) % (2 * math.pi)) - math.pi) < .5: continue
        for k in np.arange(Rc + 2, Rfun(a) - lane_in, .5):
            for b in (-1, 0, 1):
                x = int(round(kx + math.cos(a) * k - math.sin(a) * b)); z = int(round(kz + math.sin(a) * k + math.cos(a) * b))
                pave(x, z)
    # ---- the knoll: retaining wall, stairs, the cathedral, the keep
    ky = GY + Ht + Hc
    for x in range(int(kx - Rc - 1), int(kx + Rc + 2)):
        for z in range(int(kz - Rc - 1), int(kz + Rc + 2)):
            d = math.hypot(x - kx, z - kz)
            if Rc - 1.5 < d < Rc + .5:
                for y in range(GY + Ht, ky + 1): w.put(x, y, z, w.M())
                if (x + z) % 2: w.put(x, ky + 1, z, w.M('trim'))
            if d < Rc + 1: occ[x, z] = max(occ[x, z], 2) if d < Rc - 1 else 4
    for k in range(Hc + 1):                                                 # broad stairs up the front of the knoll
        z = kz + Rc + Hc - k
        for b in range(-3, 4):
            x = kx + b
            for y in range(GY + Ht, GY + Ht + k + 1): w.put(x, y, z, w.M())
            w.put(x, GY + Ht + 1 + k, z, 'stairs_sb'); w.mark(x, GY + Ht + 1 + k, z, 'north')
            for y in range(GY + Ht + 2 + k, GY + Ht + 6 + k): w.put(x, y, z, 'airx')
            occ[x, z] = 1
    for b in range(-3, 4):
        for z in range(kz + Rc - 2, kz + Rc + 1): w.put(kx + b, ky, z, V(r.choice(T['pave_main']))); w.gh[(kx + b, z)] = ky + 1
    centre = T.get('centre', 'cathedral')
    if centre == 'cathedral':                                               # cathedral facing the stairs, bell tower, keep
        f, _ = th.cathedral(w, kx - 8, kz - 16, ky, 'south', T, r)
        for x in range(kx - 8, kx + 9):
            for z in range(kz - 16, kz + 17): occ[max(0, min(S - 1, x)), max(0, min(S - 1, z))] = 2
        bt = fancy_tower(w, kx - 12, kz + 12, 3.6, 34, ky - 1, T, flag=T['flags'][0], square=True, cone=1.6)
        for y in range(bt - 6, bt - 2):
            for (dx, dz) in ((-3, 0), (3, 0), (0, -3), (0, 3)): w.put(kx - 12 + dx, y, kz + 12 + dz, 'airx')
        w.put(kx - 12, bt - 4, kz + 12, V('minecraft:bell'))
        fancy_tower(w, kx + 13, kz - 2, 5.0, 30, ky - 1, T, flag=T['flags'][1], square=False, cone=1.2)
    elif centre == 'keep':                                                  # a great square keep with corner turrets and a hall
        kt = fancy_tower(w, kx, kz - 3, 7.0, 32, ky - 1, T, flag=T['flags'][0], square=True, cone=.9)
        for (dx, dz) in ((-7, -10), (7, -10), (-7, 4), (7, 4)):
            fancy_tower(w, kx + dx, kz + dz, 2.6, 38, ky - 1, T, flag=T['flags'][1], cone=1.3)
        w.hall(kx - 15, kz + 6, kx + 15, kz + 14, stone=2, timber=0, roof=T['hall_roof'], fh=5, base=ky, table='keep')
    else:                                                                   # a long mead hall with a watch tower
        w.hall(kx - 14, kz - 6, kx + 14, kz + 6, stone=1, timber=1, roof=T['hall_roof'], fh=5, base=ky, table='keep')
        fancy_tower(w, kx + 15, kz - 10, 4.0, 26, ky - 1, T, flag=T['flags'][0], cone=1.4)
        fancy_tower(w, kx - 15, kz - 10, 3.0, 18, ky - 1, T, flag=T['flags'][1], cone=1.4)
    for (bx, bz) in ((kx + 3, kz + Rc - 4), (kx - 3, kz + Rc - 4)): th.lamp(w, bx, ky + 1, bz, T)
    # ---- the market square: fountain, stalls, life
    th.fountain(w, sq[0], top - 1, sq[1], T, R=3)
    k = 0
    for (dx, dz, face) in ((-9, -6, 'south'), (-3, -6, 'south'), (5, -6, 'south'), (-9, 5, 'north'), (5, 5, 'north')):
        if not T['awnings']: break
        bd.market_stall(w, sq[0] + dx, sq[1] + dz, top - 1, face, T['ff'], color=T['awnings'][k % len(T['awnings'])],
                        goods=r.choice([('farmersdelight:carrot_crate', 'farmersdelight:potato_crate'), ('farmersdelight:cabbage_crate', 'farmersdelight:tomato_crate'), ('minecraft:melon', 'minecraft:pumpkin')]),
                        job=r.choice(['loom', 'composter', 'smoker', 'cartography', 'fletching']))
        k += 1
    for (lx, lz) in ((sq[0] - 11, sq[1]), (sq[0] + 11, sq[1])): th.lamp(w, lx, top, lz, T)
    # ---- houses: first a ring against the wall facing the lane, then along every street
    dist, idx = __import__('scipy.ndimage', fromlist=['x']).distance_transform_edt(~np.isin(occ, (1, 3)), return_indices=True)

    def inside(x, z):
        a = math.atan2(z - C, x - C); return math.hypot(x - C, z - C) < Rfun(a) - 5 and math.hypot(x - kx, z - kz) > Rc + 1

    def free(x0, z0, fw, fd, m=1):
        if x0 - m < 2 or z0 - m < 2 or x0 + fw + m > S - 2 or z0 + fd + m > S - 2: return False
        if occ[x0:x0 + fw, z0:z0 + fd].any(): return False
        return not np.isin(occ[x0 - m:x0 + fw + m, z0 - m:z0 + fd + m], (2, 4)).any()

    CARD = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}
    shops = list(T['shops']); r.shuffle(shops)
    houses = 0; si = 0
    cand = [(x, z) for x in range(4, S - 4) for z in range(4, S - 4) if inside(x, z) and 1.0 <= dist[x, z] <= 2.5 and occ[x, z] == 0]
    r.shuffle(cand); cand.sort(key=lambda q: dist[q])
    for (x, z) in cand:
        if occ[x, z]: continue
        sx, sz = idx[0][x, z], idx[1][x, z]
        ddx, ddz = sx - x, sz - z
        face = ('east' if ddx > 0 else 'west') if abs(ddx) >= abs(ddz) else ('south' if ddz > 0 else 'north')
        placed = None
        for (Wd, Dp, sb) in [(q[0], q[1], b) for q in [(r.choice([7, 8, 9, 9]), r.choice([8, 9, 10])), (7, 8), (7, 7), (6, 7)] for b in (0, 1)]:
            fw, fd = (Wd, Dp) if face in ('south', 'north') else (Dp, Wd)
            if face == 'south': x0, z0 = x - fw // 2, z - fd + 1 - sb
            elif face == 'north': x0, z0 = x - fw // 2, z + sb
            elif face == 'east': x0, z0 = x - fd + 1 - sb, z - fw // 2
            else: x0, z0 = x + sb, z - fw // 2
            if not all(inside(a, b) for a, b in ((x0, z0), (x0 + fw, z0), (x0, z0 + fd), (x0 + fw, z0 + fd))): continue
            if not free(x0, z0, fw, fd, m=1): continue
            placed = (Wd, Dp, fw, fd, x0, z0); break
        if not placed: continue
        Wd, Dp, fw, fd, x0, z0 = placed
        y = top - 1
        for xx in range(x0 - 1, x0 + fw + 1):
            for zz in range(z0 - 1, z0 + fd + 1):
                if occ[xx, zz] not in (1, 3): w.put(xx, y, zz, 'grass' if (xx < x0 or zz < z0 or xx >= x0 + fw or zz >= z0 + fd) else T['found'])
        floors = r.choice([2, 2, 3]) if T['ruin'] < .3 else r.choice([1, 2])
        shop = shops[si % len(shops)] if r.random() > T['home_share'] else None
        if shop: si += 1
        th.townhouse(w, x0, z0, y, face, T, Wd, Dp, floors, shop, r)
        occ[x0:x0 + fw, z0:z0 + fd] = 2; houses += 1
    # ---- docks out into the lake
    if lake is not None:
        for off in (-.45, 0, .45):
            a = lake + off; d0 = Rfun(a) + 6
            for k in range(0, 16):
                x, z = int(C + math.cos(a) * (d0 + k)), int(C + math.sin(a) * (d0 + k))
                if not (1 < x < S - 1 and 1 < z < S - 1): break
                for b in (-1, 0, 1):
                    px, pz = int(x - math.sin(a) * b), int(z + math.cos(a) * b)
                    if H[px, pz] < GY:
                        w.put(px, GY + 1, pz, V('minecraft:spruce_planks'))
                        if k % 4 == 0 and b != 0:
                            for y in range(H[px, pz], GY + 1): w.put(px, y, pz, V('minecraft:stripped_spruce_log'))
                            w.put(px, GY + 2, pz, 'fence'); w.put(px, GY + 3, pz, 'lantern')
            w.spawns.append((int(C + math.cos(a) * (d0 + 6)), GY + 2, int(C + math.sin(a) * (d0 + 6)), 'vill:fisherman'))
    # ---- greenery and life inside: trees in the gaps, flowers, lamps along the lane
    for x in range(3, S - 3):
        for z in range(3, S - 3):
            if occ[x, z] == 0 and inside(x, z) and w.get(x, top, z) in EMPTY:
                q = r.random()
                if q < .02 and occ[x - 2:x + 3, z - 2:z + 3].max() <= 1 and not (occ[x - 2:x + 3, z - 2:z + 3] == 1).any(): th.tree(w, x, top, z, T, r)
                elif q < .3: w.put(x, top, z, r.choice(['tall_grass', 'flower_r', 'flower_y', 'flower_w', 'flower_p', 'tall_grass']))
    # ---- fields round the foot of the hill: big wheat parcels, a flower field, haystacks, a windmill
    flower_field = r.random() < .8
    for x0 in range(3, S - 16, 15):
        for z0 in range(3, S - 13, 12):
            dmin = min(math.hypot(a - C, b - C) - Rfun(math.atan2(b - C, a - C)) for a, b in ((x0, z0), (x0 + 14, z0), (x0, z0 + 11), (x0 + 14, z0 + 11)))
            if dmin < slope - 4 or occ[x0:x0 + 15, z0:z0 + 12].any(): continue
            hh = H[x0:x0 + 15, z0:z0 + 12]
            if hh.max() - hh.min() > 0: continue
            y = int(hh.max())
            crop = 'flowers' if flower_field and (x0 // 15 + z0 // 12) % 7 == 3 else r.choice(['crop', 'crop', 'crop', 'minecraft:carrots', 'minecraft:potatoes'])
            for x in range(x0, x0 + 14):
                for z in range(z0, z0 + 11):
                    if x in (x0, x0 + 13) or z in (z0, z0 + 10):
                        if T['ruin'] == 0 and (x + z) % 3: w.put(x, y + 1, z, V('minecraft:oak_leaves')); w.mark(x, y + 1, z, {'persistent': 'true', 'distance': '1', 'waterlogged': 'false'})
                        continue
                    if T['ruin'] > 0:
                        if r.random() < .5: w.put(x, y + 1, z, 'tall_grass')
                        continue
                    if crop == 'flowers':
                        w.put(x, y + 1, z, V(r.choice(['minecraft:pink_petals', 'minecraft:allium', 'minecraft:pink_tulip', 'minecraft:peony'])))
                        if 'petals' in str(w.get(x, y + 1, z)): pass
                        continue
                    if z == z0 + 5 and x % 5 == 0: w.put(x, y, z, 'water'); continue
                    w.put(x, y, z, 'farmland'); w.put(x, y + 1, z, V(crop))
                    w.mark(x, y + 1, z, {'age': '7'} if crop == 'crop' else {'age': '7'})
            occ[x0:x0 + 14, z0:z0 + 11] = 5
            if r.random() < .3:
                for (hx, hz) in ((x0 + 2, z0 + 2), (x0 + 3, z0 + 2), (x0 + 2, z0 + 3)): w.put(hx, y + 1, hz, 'hay')
            if r.random() < .25: w.spawns.append((x0 + 6, y + 1, z0 + 5, 'vill:farmer'))
    for (mx, mz) in ((C + R0 + slope + 6, C - 20), (C - R0 - slope - 6, C + 18)):
        mx, mz = int(mx), int(mz)
        if 6 < mx < S - 6 and 6 < mz < S - 6 and not occ[mx - 4:mx + 5, mz - 4:mz + 5].any():
            w.windmill(mx, mz); occ[mx - 4:mx + 5, mz - 4:mz + 5] = 2
    for _ in range(40):                                                     # trees dotted over the outer slopes
        a = r.uniform(0, 6.28); d = Rfun(a) + r.uniform(8, slope + 10)
        x, z = int(C + math.cos(a) * d), int(C + math.sin(a) * d)
        if 3 < x < S - 3 and 3 < z < S - 3 and occ[x, z] == 0: th.tree(w, x, H[x, z] + 1, z, T, r); occ[x, z] = 6
    # ---- people
    import populate
    from castles import knights
    if T['guards']: populate.guards(w, T['guards'], gates=[(gx - 2, gz - 3), (gx + 2, gz - 3), (kx, kz + Rc + 2)])
    if T['kids'] or T['cats']: populate.town_life(w, C, C, 8, R0 - 6, kids=T['kids'], cats=T['cats'], golems=T['golems'])
    knights(w, *T['knights'])
    if T['ruin'] > 0: ruin_hill(w, T, r, H)
    w.scatter_life(int(S * S * .01))
    w.city_stats = dict(houses=houses, shops=si)
    return w


def ruin_hill(w, T, r, H):
    """A fallen town: every building broken off at a ragged height above its own ground, cone roofs and flags gone,
    the people gone, moss, vines and cobwebs."""
    S = w.X; g = w.g; GY = w.GY
    w.spawns[:] = [s_ for s_ in w.spawns if not str(s_[3]).startswith(('vill:', 'kid:', 'cat', 'golem', 'sheep', 'cow', 'minecraft:'))]
    g[g == ID[T['spire_roof']]] = 0
    for fl in ('flag_red', 'flag_blue', 'flag_yellow', 'flag_green', 'flag_black'): g[g == ID[fl]] = 0
    keep = np.array(sorted({ID[k] for k in ('dirt', 'grass', 'path', 'farmland', 'water') if k in ID}))
    rnd = np.random.default_rng(5)
    cell = 5
    for cx in range(0, S, cell):
        for cz in range(0, S, cell):
            ground = int(H[min(S - 1, cx + 2), min(S - 1, cz + 2)])
            cut = ground + int(rnd.integers(3, 11))
            for x in range(cx, min(S, cx + cell)):
                for z in range(cz, min(S, cz + cell)):
                    col = g[x, cut + int(rnd.integers(-1, 2)):, z]
                    col[~np.isin(col, keep)] = 0
    web = V('minecraft:cobweb'); moss = V('minecraft:moss_carpet'); vine = V('minecraft:vine')
    for _ in range(int(S * S * .05)):
        x, z = r.randint(2, S - 3), r.randint(2, S - 3)
        col = np.nonzero(g[x, :, z])[0]
        if len(col) and r.random() < .5: w.put(x, int(col.max()) + 1, z, moss)
    for _ in range(int(S * S * .03)):
        x, z = r.randint(2, S - 3), r.randint(2, S - 3); y = int(H[x, z]) + r.randint(1, 8)
        if w.get(x, y, z) in EMPTY and w.get(x, y + 1, z) not in EMPTY: w.put(x, y, z, web)
    for k in range(10): w.spawns.append((S // 2 + r.randint(-40, 40), int(H[S // 2, S // 2]) + 1, S // 2 + r.randint(-40, 40), 'aof_buddies:deserter'))


# ------------------------------------------------------------------ the crag castle
def gothic_block(w, x0, z0, x1, z1, H, base, T, r):
    """A tall gothic range: pilastered walls with tall pointed windows, a steep roof, pinnacles at every corner."""
    stone = w.M(); trim = w.M('trim'); glass = V(T.get('stained', 'glass_p'))
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            for y in range(base, base + H):
                if not edge:
                    w.put(x, y, z, w.M('floor') if (y - base) % 6 == 0 else 'airx'); continue
                lv = (y - base) % 6
                along = x if z in (z0, z1) else z
                if along % 3 == 0 or (x in (x0, x1) and z in (z0, z1)): w.put(x, y, z, trim)
                elif lv in (2, 3, 4) and y > base + 1: w.put(x, y, z, glass)
                else: w.put(x, y, z, stone)
    # steep roof along the long side
    roof = V(T['church_roof']); full = V(T['church_roof_full'])
    along_x = (x1 - x0) >= (z1 - z0)
    span = (z1 - z0) if along_x else (x1 - x0)
    for k in range(span // 2 + 2):
        for t in range((x0 if along_x else z0) - 1, (x1 if along_x else z1) + 2):
            for dd in (0, 1):
                y = base + H + 2 * k + dd
                a, b = (z0 - 1 + k, z1 + 1 - k)
                if a > b: break
                if along_x:
                    w.put(t, y, a, full if dd == 0 else roof); w.put(t, y, b, full if dd == 0 else roof)
                    if dd == 1: w.mark(t, y, a, 'south'); w.mark(t, y, b, 'north')
                else:
                    w.put(a, y, t, full if dd == 0 else roof); w.put(b, y, t, full if dd == 0 else roof)
                    if dd == 1: w.mark(a, y, t, 'east'); w.mark(b, y, t, 'west')
        for q in range(z0 + k, z1 - k + 1) if along_x else range(x0 + k, x1 - k + 1):
            for dd in (0, 1):
                y = base + H + 2 * k + dd
                if along_x: w.put(x0, y, q, stone); w.put(x1, y, q, stone)
                else: w.put(q, y, z0, stone); w.put(q, y, z1, stone)
    for (px, pz) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):                 # pinnacles
        for y in range(base + H, base + H + 4): w.put(px, y, pz, trim)
        for k in range(5): w.put(px, base + H + 4 + k, pz, V(T['spire_roof']) if k < 4 else 'fence')
    return base + H


def needle(w, cx, cz, R, H, base, T, flag=None):
    """A slender tower with a very tall needle spire: the crag castle's signature."""
    top = w.round_tower(cx, cz, R, H, roof=None, base=base)
    roof = T['spire_roof']
    rh = int(R * 6.5) + 8
    for x in range(int(cx - R - 3), int(cx + R + 4)):
        for z in range(int(cz - R - 3), int(cz + R + 4)):
            d = math.hypot(x - cx, z - cz)
            if R - .2 < d <= R + 1.1: w.put(x, top, z, w.M('trim'))
            for k in range(rh):
                rr = (R + 1.0) * (1 - k / rh) ** 1.6
                if k < 2: rr = R + 1.2
                if rr - 1.2 < d <= rr: w.put(x, top + 1 + k, z, roof)
    for k in range(3): w.put(cx, top + rh + k, cz, 'fence')
    if flag: w.put(cx, top + rh + 3, cz, flag); w.mark(cx, top + rh + 3, cz, 'east')
    return top


def build_crag(name, T, seed):
    S = T['size']; C = S // 2
    w = Town(S, 170, S, seed, mat=T['castle_mat']); r = w.rnd
    w.pal = T['pal']; GY = w.GY
    w.hillinfo = (C, C, S * .72); w.center = (C, C)
    Rb, Rl, Rp = T.get('base_r', 92), T.get('ledge_r', 60), T.get('peak_r', 24)
    Hl, Hp = T.get('ledge_h', 24), T.get('peak_h', 58)
    Rf = outline_fn(1.0, r, (.12, .08, .05))
    H = np.zeros((S, S), int)
    rock = T['rock']
    occ = np.zeros((S, S), np.int8)
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C) / Rf(a)
            if d <= Rp: h = Hp
            elif d <= Rp + 7: h = Hp - (Hp - Hl) * smooth((d - Rp) / 7)                  # the summit cliff
            elif d <= Rl: h = Hl
            elif d <= Rl + 6: h = Hl * (1 - .55 * smooth((d - Rl) / 6))                   # the ledge cliff
            elif d <= Rb: h = Hl * .45 * (1 - smooth((d - Rl - 6) / (Rb - Rl - 6)))
            else: h = -6 if T.get('island') and max(abs(x - C), abs(z - C)) < C - 9 else 0
            H[x, z] = GY + int(round(h))
    for x in range(S):
        for z in range(S):
            h = H[x, z]
            steep = max(abs(h - H[max(0, x - 1), z]), abs(h - H[min(S - 1, x + 1), z]), abs(h - H[x, max(0, z - 1)]), abs(h - H[x, min(S - 1, z + 1)]))
            if h < GY:
                for y in range(0, h + 1): w.put(x, y, z, 'dirt' if y < h else V('minecraft:gravel'))
                for y in range(h + 1, GY + 1): w.put(x, y, z, 'water')
                w.gh[(x, z)] = GY + 1; continue
            for y in range(0, h): w.put(x, y, z, V(r.choice(rock)) if y > GY - 2 and steep >= 2 else 'dirt')
            w.put(x, h, z, V(r.choice(rock)) if steep >= 3 else 'grass'); w.gh[(x, z)] = h + 1
    ledge_y = GY + Hl + 1; peak_y = GY + Hp + 1
    # the lower bailey wall round the ledge rim, with towers
    n = 16
    verts = []
    for i in range(n):
        a = math.pi / 2 + 2 * math.pi * i / n
        rr = (Rl - 1) * Rf(a)
        verts.append((C + math.cos(a) * rr, C + math.sin(a) * rr, a))
    for i in range(n):
        (ax, az, _), (bx, bz, _) = verts[i], verts[(i + 1) % n]
        w.wall((ax, az), (bx, bz), 8, th=3, y0=ledge_y - 1)
    for i, (vx, vz, a) in enumerate(verts):
        if i == 0: continue
        fancy_tower(w, vx, vz, 3.2, 12, ledge_y - 1, T, flag=T['flags'][i % 2])
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C) / Rf(a)
            if abs(d - (Rl - 1)) < 2.6: occ[x, z] = 4
            if d < Rp + 7: occ[x, z] = 4
    gx, gz = int(verts[0][0]), int(verts[0][1])
    w.gh[(gx, gz)] = ledge_y
    w.grand_gate(gx, gz, 'south', w=3, H=10, roof=T['spire_roof'], flag=T['flags'][0])
    # switchback stairs from the foot to the gate
    y = GY + 1; x = gx; z = S - 3
    path = []
    zz = S - 3
    while zz > gz + 3:
        path.append((gx + int(7 * math.sin(zz / 6.0)), zz)); zz -= 1
    for (px, pz) in path:
        hy = max(H[px, pz], GY)
        for b in range(-2, 3):
            q = px + b
            if not (0 <= q < S): continue
            for yy in range(min(GY, hy), hy + 1): w.put(q, yy, pz, V(r.choice(rock)) if hy >= GY else w.M())
            w.put(q, hy + 1, pz, (V('minecraft:dirt_path') if hy >= GY else V(T.get('bridge', 'minecraft:stone_bricks'))) if abs(b) < 2 else (V('minecraft:coarse_dirt') if hy >= GY else V('minecraft:stone_brick_wall')))
            for yy in range(hy + 2, hy + 6): w.put(q, yy, pz, 'airx')
    # stairs cut up the summit cliff from the ledge, round the back
    for k in range(Hp - Hl + 1):
        a = math.pi / 2 + .9 + k * .055
        rr = (Rp + 5.5)
        cx_, cz_ = C + math.cos(a) * rr, C + math.sin(a) * rr
        for b in (-1, 0, 1):
            px, pz = int(round(cx_ + math.cos(a) * b)), int(round(cz_ + math.sin(a) * b))
            for yy in range(GY, ledge_y + k): w.put(px, yy, pz, V(r.choice(rock)))
            w.put(px, ledge_y + k, pz, 'stairs_sb')
            ta = a + math.pi / 2
            w.mark(px, ledge_y + k, pz, 'east' if abs(math.cos(ta)) > abs(math.sin(ta)) and math.cos(ta) > 0 else 'west' if abs(math.cos(ta)) > abs(math.sin(ta)) else 'south' if math.sin(ta) > 0 else 'north')
            for yy in range(ledge_y + k + 1, ledge_y + k + 5): w.put(px, yy, pz, 'airx')
    # village on the ledge: houses facing a ring street
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C) / Rf(a)
            if Rp + 18 <= d <= Rp + 21 and occ[x, z] == 0:
                w.put(x, ledge_y - 1, z, V(r.choice(T['pave']))); occ[x, z] = 1
    from scipy.ndimage import distance_transform_edt
    dist, idx = distance_transform_edt(occ != 1, return_indices=True)
    houses = 0; si = 0; shops = list(T['shops']); r.shuffle(shops)
    cand = [(x, z) for x in range(4, S - 4) for z in range(4, S - 4) if occ[x, z] == 0 and 1 <= dist[x, z] <= 2.5 and abs(H[x, z] - (ledge_y - 1)) <= 0]
    r.shuffle(cand); cand.sort(key=lambda q: dist[q])
    for (x, z) in cand:
        if occ[x, z]: continue
        sx, sz = idx[0][x, z], idx[1][x, z]; ddx, ddz = sx - x, sz - z
        face = ('east' if ddx > 0 else 'west') if abs(ddx) >= abs(ddz) else ('south' if ddz > 0 else 'north')
        ok = None
        for (Wd, Dp, sb) in [(a_, b_, c_) for (a_, b_) in [r.choice([(7, 8), (8, 9)]), (7, 7), (6, 7)] for c_ in (0, 1)]:
            fw, fd = (Wd, Dp) if face in ('south', 'north') else (Dp, Wd)
            x0, z0 = {'south': (x - fw // 2, z - fd + 1 - sb), 'north': (x - fw // 2, z + sb), 'east': (x - fd + 1 - sb, z - fw // 2), 'west': (x + sb, z - fw // 2)}[face]
            if x0 < 2 or z0 < 2 or x0 + fw > S - 2 or z0 + fd > S - 2: continue
            if occ[x0:x0 + fw, z0:z0 + fd].any() or np.isin(occ[x0 - 1:x0 + fw + 1, z0 - 1:z0 + fd + 1], (2, 4)).any(): continue
            if (H[x0:x0 + fw, z0:z0 + fd] != ledge_y - 1).any(): continue
            ok = (Wd, Dp, fw, fd, x0, z0); break
        if not ok: continue
        Wd, Dp, fw, fd, x0, z0 = ok
        shop = shops[si % len(shops)] if r.random() > T['home_share'] else None
        if shop: si += 1
        th.townhouse(w, x0, z0, ledge_y - 1, face, T, Wd, Dp, r.choice([2, 2, 3]), shop, r)
        occ[x0:x0 + fw, z0:z0 + fd] = 2; houses += 1
    # the palace on the summit: a gothic range, a great central tower, and a crown of needle spires
    py = peak_y - 1
    gothic_block(w, C - 15, C - 6, C + 15, C + 6, 18, py, T, r)
    gothic_block(w, C - 6, C - 16, C + 6, C - 7, 22, py, T, r)
    ttop = w.square_tower(C - 5, C - 5, C + 5, C + 5, 34, roof=None, base=py)
    needle(w, C, C, 4.0, 8, ttop, T, flag=T['flags'][0])
    for (dx, dz, R_, Hh) in ((-15, -6, 2.6, 30), (15, -6, 2.6, 30), (-15, 6, 2.6, 24), (15, 6, 2.6, 24),
                             (-6, -16, 2.4, 32), (6, -16, 2.4, 32), (-20, 0, 3.0, 20), (20, 0, 3.0, 20), (0, 10, 3.2, 16)):
        needle(w, C + dx, C + dz, R_, Hh, py, T, flag=T['flags'][(dx + dz) % 2 and 1 or 0])
    # the palace terrace and its garden
    for x in range(S):
        for z in range(S):
            if math.hypot(x - C, z - C) < Rp - 1 and w.get(x, peak_y, z) in EMPTY and w.get(x, peak_y - 1, z) == ID['grass']:
                if r.random() < .25: w.put(x, peak_y, z, r.choice(['flower_r', 'flower_w', 'tall_grass', 'flower_p']))
    for _ in range(60):                                                     # trees over the lower slopes
        a = r.uniform(0, 6.28); d = r.uniform(Rl + 8, Rb + 6) * Rf(a)
        x, z = int(C + math.cos(a) * d), int(C + math.sin(a) * d)
        if 3 < x < S - 3 and 3 < z < S - 3 and abs(x - gx) > 10: th.tree(w, x, H[x, z] + 1, z, T, r)
    import populate
    from castles import knights
    if T['guards']: populate.guards(w, T['guards'], gates=[(gx - 2, gz - 3), (gx + 2, gz - 3)])
    if T['kids'] or T['cats']: populate.town_life(w, C, C, Rp + 10, Rl - 4, kids=T['kids'], cats=T['cats'], golems=T['golems'])
    knights(w, *T['knights'])
    w.scatter_life(int(S * S * .008))
    w.city_stats = dict(houses=houses, shops=si)
    return w


KINDS = {'kingsreach': 'hill', 'hollowmere': 'hill', 'ironhold': 'hill', 'thornwatch': 'hill', 'highspire': 'crag', 'grimfang': 'crag'}
EXTRA = {
    'kingsreach': dict(corbel='minecraft:stone_brick_stairs', rock=['minecraft:andesite', 'minecraft:stone', 'minecraft:cobblestone', 'minecraft:tuff', 'minecraft:andesite'],
                       castle_mat={'wall': ['sb'] * 6 + ['sb_c', 'stone_b', 'andp', 'msb'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank_do'},
                       spire_roof='roof_slate', flags=('flag_red', 'flag_yellow'), hill_r=84, hill_h=14, slope=24, size=240),
    'hollowmere': dict(corbel='minecraft:mossy_stone_brick_stairs', rock=['minecraft:mossy_cobblestone', 'minecraft:stone', 'minecraft:andesite', 'minecraft:moss_block'], hill_r=68, hill_h=10, slope=20, lake_a=-math.pi / 2, centre='hall', amp=(.2, .12, .08), size=224),
    'ironhold': dict(corbel='minecraft:deepslate_brick_stairs', rock=['minecraft:deepslate', 'minecraft:tuff', 'minecraft:cobbled_deepslate', 'minecraft:andesite'], hill_r=70, hill_h=5, slope=14, aspect=1.45, moat_w=6, square_every=1, centre='keep', amp=(.06, .04, .02), bridge='minecraft:dark_oak_planks', size=240),
    'thornwatch': dict(corbel='minecraft:mossy_stone_brick_stairs', rock=['minecraft:mossy_cobblestone', 'minecraft:stone', 'minecraft:moss_block', 'minecraft:andesite'], hill_r=66, hill_h=16, slope=22, amp=(.26, .16, .1), size=224),
    'highspire': dict(corbel='minecraft:stone_brick_stairs', rock=['minecraft:stone', 'minecraft:andesite', 'minecraft:tuff', 'minecraft:calcite', 'minecraft:stone'],
                      castle_mat={'wall': ['minecraft:polished_andesite', 'sb', 'sb', 'minecraft:polished_deepslate', 'sb'], 'trim': 'minecraft:polished_deepslate', 'roof': 'roof_orange', 'floor': 'plank_do'},
                      spire_roof='minecraft:cut_copper', church_roof='minecraft:deepslate_tile_stairs', church_roof_full='minecraft:deepslate_tiles', flags=('flag_red', 'flag_yellow')),
    'grimfang': dict(corbel='minecraft:polished_blackstone_brick_stairs', rock=['minecraft:deepslate', 'minecraft:blackstone', 'minecraft:basalt', 'minecraft:tuff', 'minecraft:deepslate'],
                     spire_roof='minecraft:red_nether_bricks', island=True, peak_h=64, peak_r=22, size=232),
}


def build(name, seed=None):
    T = dict(CT[name]); T.update({k: (V(v) if isinstance(v, str) and ':' in v else v) for k, v in EXTRA[name].items()})
    if 'castle_mat' in EXTRA[name]:
        T['castle_mat'] = {k: ([V(x) if ':' in x else x for x in v] if isinstance(v, list) else (V(v) if ':' in v else v)) for k, v in EXTRA[name]['castle_mat'].items()}
    seed = seed if seed is not None else sum(map(ord, name)) + 7
    w = (build_hill if KINDS[name] == 'hill' else build_crag)(name, T, seed)
    # four house chests in every city hold one of that city's own journals
    homes = [i for i, c in enumerate(w.chests) if c[3] == 'house']
    w.rnd.shuffle(homes)
    if T['ruin'] > 0: homes = [i for i in homes if w.g[w.chests[i][0], w.chests[i][1], w.chests[i][2]] == ID['chest']]   # only chests that survived the fall
    for i in homes[:4]:
        x, y, z, _ = w.chests[i]; w.chests[i] = (x, y, z, f'{name}_journal')
    return w


ALL = {k: (lambda k=k: build(k)) for k in KINDS}
