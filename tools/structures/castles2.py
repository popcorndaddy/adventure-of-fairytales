"""The six castles, v2: on rocky hills, contour walls, needle spires with flags, timber-topped halls with steep coloured
roofs, grand gates with portcullis and gear mechanisms, stairways, and (for Kingsreach) a town climbing the hill."""
import numpy as np, math
from blocks import ID
from castlekit2 import Castle2
import camps
from castles import STONE, MOSSY, WHITE, DARK, knights
import populate

def contour(w, cx, cz, R, n, H, wobble=.12, skip=(), seed_ph=0.0, th=3):
    pts = []
    for i in range(n):
        a = i / n * 2 * math.pi + seed_ph
        rr = R * (1 + wobble * math.sin(3 * a + 1.3) + wobble * .5 * math.sin(5 * a))
        pts.append((cx + math.cos(a) * rr, cz + math.sin(a) * rr))
    for i in range(n):
        if i in skip: continue
        w.wall(pts[i], pts[(i + 1) % n], H, th=th)
        (ax, az), (bx, bz) = pts[i], pts[(i + 1) % n]
        mx, mz = (ax + bx) / 2, (az + bz) / 2; L = math.hypot(cx - mx, cz - mz) or 1
        lx, lz = mx + (cx - mx) / L * (th / 2 + 1.0), mz + (cz - mz) / L * (th / 2 + 1.0)
        top = w.ground(mx, mz) - 1 + H
        for y in range(w.ground(lx, lz), top + 2): w.put(lx, y, lz, 'ladder')
    return pts

def hollowmere(seed=1):
    w = Castle2(84, 80, 84, seed, mat=STONE); C = 42; r = w.rnd
    w.pal = 'nordic'
    w.hill(C, C, 34, 16, plateau=.5)
    pts = contour(w, C, C, 15.5, 6, 7, seed_ph=.3)
    for i, (x, z) in enumerate(pts): w.spire(x, z, 3.0, 12 + (i % 2) * 3, roof='roof_orange', flag='flag_red')
    w.grand_gate(C, C + 16, 'south', w=2, H=8, roof='roof_orange')
    w.stairway(C, C + 19, 'south', 22)
    y0, top = w.hall(C - 8, C - 9, C + 6, C - 1, stone=2, timber=1, roof='roof_orange')
    w.spire(C + 9, C - 6, 4.2, 26, roof='roof_orange', flag='flag_yellow')
    w.garrison += [(C + 2, w.ground(C + 2, C + 9), C + 9), (C - 3, w.ground(C - 3, C + 11), C + 11)]
    import interiors; interiors.dress_courtyard(w, C, C, 13, 1, pal='nordic', plan=[('cottage', {'job': 'fletching', 'villager': 'vill:fletcher'}), 'forge', ('stall', {'color': 'red'}), 'well'], extras=('cart', 'stores', 'flowers', 'benches'))
    knights(w, 1, 2); w.scatter_life(500); return w

def thornwatch(seed=2):
    w = Castle2(84, 60, 84, seed, mat=MOSSY); C = 42; r = w.rnd
    w.pal = 'bone'
    w.hill(C, C, 38, 9, plateau=.62)
    w.ruin = .55
    pts = contour(w, C, C, 24, 7, 9, wobble=.1, skip=(1,))
    for (x, z) in pts: w.square_tower(int(x) - 3, int(z) - 3, int(x) + 3, int(z) + 3, 16)
    w.ruin = .45; y0, top = w.keep(C - 8, C - 9, C + 8, C + 7, floors=3, fh=6)
    w.ruin = .7; w.gatehouse(C, C + 24, 'z', 8, w=3)
    w.ruin = 0
    for (x, y, z) in [(C - 5, y0 + 1, C - 5), (int(pts[3][0]), w.ground(pts[3][0], pts[3][1]), int(pts[3][1]))]:
        w.put(x, y, z, 'spawner'); w.spawns.append((x, y, z, 'minecraft:skeleton'))
    b0, b1 = pts[1], pts[2]
    for _ in range(140):
        t = r.random(); x, z = b0[0] + (b1[0] - b0[0]) * t + r.gauss(0, 2), b0[1] + (b1[1] - b0[1]) * t + r.gauss(0, 2); y = w.ground(x, z)
        while w.get(x, y, z) and y < 50: y += 1
        w.put(x, y, z, r.choice(['sb_c', 'msb', 'stone', 'gravel']))
    for (tx, tz) in ((C + 12, C + 12), (C - 14, C + 10), (C + 14, C - 13)):
        y = w.ground(tx, tz)
        for k in range(7): w.put(tx, y + k, tz, 'log_do')
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                for dy in range(0, 4):
                    if dx * dx + dz * dz + (dy - 1) ** 2 * 2 < 11 and r.random() < .9: w.put(tx + dx, y + 6 + dy, tz + dz, 'leaf_oak', over=False)
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['sb'], ID['msb'], ID['sb_c'], ID['stone_b']]))
    for k in range(len(xs)):
        x, y, z = xs[k], ys[k], zs[k]
        if y > w.GY + 3 and r.random() < .03:
            for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if w.get(x + dx, y, z + dz) == 0:
                    for dy in range(r.randint(2, 6)):
                        if w.get(x + dx, y - dy, z + dz) == 0: w.put(x + dx, y - dy, z + dz, 'vine')
                    break
    for _ in range(25):
        x, z = r.uniform(C - 7, C + 7), r.uniform(C - 8, C + 6); y = y0 + 1 + 6 * r.randint(0, 2)
        if w.get(x, y + 2, z) == ID['airx']: w.put(x, y + 2, z, 'cobweb')
    for k in range(4): w.spawns.append((C + r.randint(-12, 12), w.ground(C, C + 14), C + r.randint(10, 16), 'aof_buddies:deserter'))
    w.chest(C + 16, w.ground(C + 16, C + 14), C + 14, 'ruin'); w.scatter_life(600); return w

def highspire(seed=3):
    w = Castle2(86, 100, 86, seed, mat=WHITE); C = 43; r = w.rnd
    w.pal = 'royal'
    w.hill(C, C, 36, 15, plateau=.5)
    pts = contour(w, C, C, 17, 7, 6, th=2, seed_ph=.2)
    for i, (x, z) in enumerate(pts): w.spire(x, z, 2.6, 14 + (i % 3) * 3, roof='roof_blue', flag='flag_blue')
    w.grand_gate(C, C + 17, 'south', w=2, H=8, roof='roof_blue', flag='flag_yellow')
    w.stairway(C, C + 20, 'south', 22)
    y0, top = w.hall(C - 8, C - 8, C + 8, C + 1, stone=3, timber=0, roof='roof_blue')
    for (tx, tz, R, H) in ((C - 10, C - 9, 3.4, 36), (C + 10, C - 9, 3.2, 32), (C, C - 11, 4, 44), (C + 10, C + 2, 2.6, 28), (C - 10, C + 2, 2.6, 25)):
        w.spire(tx, tz, R, H, roof='roof_blue', flag='flag_yellow', base=y0)
    w.garrison += [(C - 3, w.ground(C - 3, C + 8), C + 8), (C + 4, w.ground(C + 4, C + 10), C + 10)]
    for p in ('villager_priest', 'villager_shepherd'): w.spawns.append((C + r.randint(-8, 8), w.ground(C, C + 9), C + 9, p))
    import interiors; interiors.dress_courtyard(w, C, C, 14, 3, pal='royal', plan=['fountain_s', ('stall', {'color': 'blue', 'job': 'cartography'}), ('stall', {'color': 'yellow', 'job': 'loom', 'goods': ('farmersdelight:cabbage_crate', 'farmersdelight:tomato_crate')})], extras=('stores', 'benches', 'flowers'))
    for x in range(C - 12, C + 13):
        for z in range(C + 4, C + 13):
            y = w.ground(x, z)
            if w.get(x, y, z) or w.get(x, y - 1, z) not in (ID['grass'],): continue
            if (x - C) % 5 == 0: w.put(x, y, z, 'leaf_oak')
            elif r.random() < .55: w.put(x, y, z, r.choice(['flower_r', 'flower_p', 'flower_y', 'tall_grass']))
    knights(w, 1, 2); w.scatter_life(500); return w

def ironhold(seed=4):
    w = Castle2(116, 104, 116, seed, mat=STONE); C = 58; r = w.rnd
    w.pal = 'dunmer'
    w.hill(C, C, 52, 18, plateau=.52)
    pts = contour(w, C, C, 24, 9, 10, seed_ph=.25)
    for i, (x, z) in enumerate(pts):
        if abs(x - C) < 6 and z > C: continue
        w.spire(x, z, 3.6, 16 + (i % 3) * 2, roof='sh_green', flag='flag_red')
    w.grand_gate(C, C + 25, 'south', w=3, H=10, roof='sh_green', flag='flag_red')
    w.stairway(C, C + 28, 'south', 28, w=3)
    y0, top = w.hall(C - 13, C - 12, C + 9, C - 2, stone=2, timber=1, roof='sh_green')
    w.spire(C - 2, C - 15, 5.0, 36, roof='sh_green', flag='flag_red', base=y0)
    for (tx, tz, R, H) in ((C - 15, C - 13, 2.8, 24), (C - 15, C - 1, 2.8, 22), (C + 21, C - 15, 2.8, 26), (C + 21, C + 5, 2.8, 22)):
        w.spire(tx, tz, R, H, roof='sh_green', flag='flag_yellow', base=y0)
    w.well(C + 2, C + 10)
    w.garrison += [(C - 5, w.ground(C - 5, C + 18), C + 18), (C + 4, w.ground(C + 4, C + 20), C + 20), (C, w.ground(C, C + 31), C + 31)]
    import interiors; interiors.dress_courtyard(w, C, C, 21, 4, pal='dunmer', plan=['stable', 'barracks', 'forge', 'training', ('cottage', {'job': 'fletching', 'villager': 'vill:fletcher', 'table': 'armory'})], extras=('dummies', 'cart', 'stores', 'benches'))
    knights(w, 2, 4); w.scatter_life(900); return w

def grimfang(seed=5):
    w = Castle2(104, 96, 104, seed, mat=DARK); C = 52; r = w.rnd
    w.pal = 'venthyr'
    w.hill(C, C - 6, 44, 12, plateau=.58)
    pts = contour(w, C, C - 6, 24, 8, 11, seed_ph=.4, skip=(2,))
    for i, (x, z) in enumerate(pts): w.spire(x, z, 3.6, 17, roof='roof_red', flag='flag_black')
    w.grand_gate(C + 25, C - 6, 'east', w=3, H=10, roof='roof_red', flag='flag_black')
    y0, top = w.hall(C - 11, C - 22, C + 7, C - 10, stone=3, timber=0, roof='roof_red')
    w.spire(C + 10, C - 18, 5, 34, roof='roof_red', flag='flag_black', base=y0)
    b0, b1 = pts[2], pts[3]
    for _ in range(170):
        t = r.random(); x, z = b0[0] + (b1[0] - b0[0]) * t + r.gauss(0, 2), b0[1] + (b1[1] - b0[1]) * t + r.gauss(0, 2); y = w.ground(x, z)
        while w.get(x, y, z) and y < 60: y += 1
        w.put(x, y, z, r.choice(['bs_cb', 'bs_b', 'gravel', 'bs_p']))
    bx, bz = (b0[0] + b1[0]) / 2, (b0[1] + b1[1]) / 2
    for i, (tx, tz) in enumerate(((C - 24, C + 34), (C - 9, C + 38), (C + 8, C + 37), (C + 22, C + 33))):
        camps.tent(w, tx, tz, w.ground(tx, tz) - 1, 4, 3, 5, 'x', ('w_black', 'w_red'), 'deserter', 'siege')
    for (fx, fz) in ((C - 15, C + 29), (C + 2, C + 30), (C + 16, C + 28)): w.put(fx, w.ground(fx, fz), fz, 'fire')
    cx, cz = C + 30, C + 42; y = w.ground(cx, cz)
    for dx in range(-2, 3):
        for dz in (-1, 1): w.put(cx + dx, y, cz + dz, 'log_do')
    for dy in range(1, 4): w.put(cx, y + dy, cz - 1, 'log_do'); w.put(cx, y + dy, cz + 1, 'log_do')
    w.put(cx, y + 3, cz, 'cog_l'); w.mark(cx, y + 3, cz, 'z')
    for k in range(6): w.put(cx - 1 + k * .2, y + 3 + k * .9, cz, 'log_sp')
    sx, sz = bx - 6, bz + 5; y = w.ground(sx, sz)
    for dy in range(0, 15):
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if abs(dx) == 2 or abs(dz) == 2: w.put(sx + dx, y + dy, sz + dz, 'plank' if dy % 4 else 'log_sp')
    for k in range(5): w.spawns.append((C - 22 + k * 11, w.ground(C, C + 34), C + 34, 'aof_buddies:deserter'))
    for k in range(3): w.spawns.append((int(bx) - 4 + k * 4, w.ground(bx, bz + 3), int(bz) + 3, 'aof_buddies:deserter'))
    w.garrison += [(C - 3, w.ground(C - 3, C - 4), C - 4), (C + 5, w.ground(C + 5, C - 2), C - 2), (C, w.ground(C, C + 2), C + 2)]
    import interiors; interiors.dress_courtyard(w, C, C - 6, 21, 5, pal='venthyr', plan=['chapel', 'barracks', 'smithy'], extras=('dummies', 'stores', 'cart'))
    knights(w, 1, 4); w.scatter_life(600); return w

def kingsreach(seed=6):
    w = Castle2(210, 118, 210, seed, mat=STONE); C = 105; r = w.rnd
    w.pal = 'royal'
    w.hill(C, C, 76, 26, plateau=.27)
    # the river along the west side, with a dock
    for x in range(4, 16):
        for z in range(w.Z):
            gx = x + int(3 * math.sin(z * .05))
            for y in range(w.GY - 2, w.GY + 2): w.put(gx, y, z, 'water' if y < w.GY + 1 else None)
            w.gh[(gx, z)] = w.GY + 1
    for z in range(C - 4, C + 5):
        for x in range(14, 24): w.put(x, w.GY + 1, z, 'plank_do' if x < 22 else 'plank')
    for z in (C - 4, C + 4):
        for x in range(14, 22, 3):
            for y in range(w.GY - 2, w.GY + 1): w.put(x, y, z, 'log_sp')
    w.chest(16, w.GY + 2, C, 'market'); w.put(18, w.GY + 2, C + 2, 'barrel')
    # the castle on the top
    pts = contour(w, C, C, 19, 7, 9, seed_ph=.5)
    for i, (x, z) in enumerate(pts): w.spire(x, z, 3.4, 15 + (i % 3) * 3, roof='roof_blue', flag='flag_red')
    w.grand_gate(C, C + 20, 'south', w=3, H=9, roof='roof_blue', flag='flag_yellow')
    y0, top = w.hall(C - 11, C - 11, C + 7, C - 1, stone=2, timber=1, roof='roof_blue')
    w.spire(C + 10, C - 9, 5.2, 36, roof='roof_blue', flag='flag_red', base=y0)
    w.spire(C - 13, C - 9, 3, 26, roof='roof_blue', flag='flag_yellow', base=y0)
    # the town wall around the foot of the hill: grey towers with dark cones, gates north and south
    pts2 = contour(w, C, C, 66, 14, 9, wobble=.08, seed_ph=.11)
    for i, (x, z) in enumerate(pts2):
        if (abs(x - C) < 10 and z > C) or (abs(x - C) < 10 and z < C): continue
        w.spire(x, z, 3.8, 15, roof='roof_slate', flag='flag_red' if i % 2 else 'flag_yellow')
    w.grand_gate(C, C + 66, 'south', w=3, H=9, roof='roof_slate', flag='flag_red')
    w.grand_gate(C, C - 66, 'north', w=3, H=9, roof='roof_slate', flag='flag_red')
    # a winding road from the south gate up to the castle
    a, rad = math.pi / 2, 64.0; road = set()
    while rad > 22:
        x, z = C + math.cos(a) * rad, C + math.sin(a) * rad
        for b in np.arange(-2, 2.01, .5):
            px, pz = x + math.cos(a) * b, z + math.sin(a) * b
            y = w.ground(px, pz) - 1; w.put(px, y, pz, 'path' if r.random() < .75 else 'cobble2'); road.add((int(round(px)), int(round(pz))))
        a += .045; rad -= .32
    w.stairway(C, C + 23, 'south', 6, w=2)
    # market square with striped stalls, a church, the tavern, the smithy
    mx, mz = C - 30, C + 44
    w.flatten(mx - 9, mz - 7, mx + 9, mz + 7, w.ground(mx, mz), top='stone_b')
    w.well(mx, mz)
    for i, (sx, sz) in enumerate(((mx - 8, mz - 6), (mx + 4, mz - 6), (mx - 8, mz + 3), (mx + 4, mz + 3))):
        w.stall2(sx, sz, (['w_red', 'w_yellow', 'w_blue', 'w_green'][i], 'w_white'))
    placed = [(mx - 10, mz - 8, 20, 16), (C - 25, C - 25, 50, 50)]
    import buildings as bd
    TOWN = bd.PALETTES['nordic']

    def town_building(kind, x0, z0, face, **kw):
        fn, W_, D_ = bd.BUILDINGS[kind]
        fw, fd = (W_, D_) if face in ('south', 'north') else (D_, W_)
        y = w.ground(x0 + fw // 2, z0 + fd // 2) - 1
        w.flatten(x0 - 1, z0 - 1, x0 + fw, z0 + fd, y + 1, top='grass')
        f = fn(w, x0, z0, y, face, TOWN, **kw)
        dx_, dz_ = f.xz(W_ // 2, -1); w.put(dx_, y, dz_, 'path')
        return fw, fd
    fw, fd = town_building('chapel', C + 34, C + 26, 'west')
    w.spire(C + 34 + fw + 2, C + 26 + fd // 2, 2.6, 24, roof='roof_slate', flag='flag_red', base=w.ground(C + 34, C + 26) - 1); placed.append((C + 32, C + 24, fw + 8, fd + 4))
    fw, fd = town_building('tavern', C - 48, C - 10, 'east'); placed.append((C - 50, C - 12, fw + 4, fd + 4))
    def ok(x0, z0, w_, d_):
        for (a_, b_, c_, e_) in placed:
            if x0 < a_ + c_ + 2 and a_ < x0 + w_ + 2 and z0 < b_ + e_ + 2 and b_ < z0 + d_ + 2: return False
        for x in range(x0 - 1, x0 + w_ + 1):
            for z in range(z0 - 1, z0 + d_ + 1):
                d = math.hypot(x - C, z - C)
                if d < 25 or d > 60 or (abs(x - C) < 5 and (z > C + 58 or z < C - 58)): return False
                if (x, z) in road or (x + 1, z) in road or (x, z + 1) in road: return False
        return True
    # the town: cottages with a trade each, a smithy, a stable and a barracks, every door turned to the nearest road
    JOBS = [('composter', 'farmer'), ('loom', 'shepherd'), ('fletching', 'fletcher'), ('lectern', 'librarian'), ('cartography', 'cartographer'),
            ('stonecut', 'mason'), ('smoker', 'butcher'), ('smithing', 'toolsmith'), ('cauldron', 'leatherworker'), (None, None)]
    roadl = sorted(road)
    kinds = ['smithy', 'stable', 'barracks'] + ['cottage'] * 60
    n = 0; ji = 0
    for _ in range(30000):
        if n >= len(kinds): break
        kind = kinds[n]
        fn, W_, D_ = bd.BUILDINGS[kind]
        x0, z0 = r.randint(30, 160), r.randint(30, 160)
        mxc, mzc = x0 + 4, z0 + 4
        nx, nz = min(roadl, key=lambda q: (q[0] - mxc) ** 2 + (q[1] - mzc) ** 2)
        ddx, ddz = nx - mxc, nz - mzc
        face = ('east' if ddx > 0 else 'west') if abs(ddx) > abs(ddz) else ('south' if ddz > 0 else 'north')
        fw, fd = (W_, D_) if face in ('south', 'north') else (D_, W_)
        if not ok(x0 - 1, z0 - 1, fw + 2, fd + 2): continue
        ys = [w.ground(x, z) for x in range(x0, x0 + fw) for z in range(z0, z0 + fd)]
        if max(ys) - min(ys) > 4: continue
        kw = {}
        if kind == 'cottage':
            job, prof = JOBS[ji % len(JOBS)]; ji += 1
            kw = {'job': job, 'villager': f'vill:{prof}' if prof else None}
        town_building(kind, x0, z0, face, **kw)
        placed.append((x0 - 1, z0 - 1, fw + 2, fd + 2)); n += 1
        # a short path from the door toward the road
        d = math.hypot(ddx, ddz) or 1
        for i in range(int(d)):
            px, pz = mxc + ddx * i / d, mzc + ddz * i / d
            q = (int(round(px)), int(round(pz)))
            if q in road: break
            occupied = any(a_ <= q[0] < a_ + c_ and b_ <= q[1] < b_ + e_ for (a_, b_, c_, e_) in placed[-1:])
            if not occupied: w.put(q[0], w.ground(q[0], q[1]) - 1, q[1], 'path')
    # outside the walls: wheat fields, a windmill
    for (fx, fz, fw, fd) in ((C + 70, C - 30, 18, 14), (C + 72, C + 20, 16, 16), (C - 40, C + 74, 22, 12), (C + 30, C + 76, 20, 12)):
        if 0 < fx and fx + fw < w.X - 1 and 0 < fz and fz + fd < w.Z - 1: w.farm(fx, fz, fw, fd)
    w.windmill(C + 82, C + 2)
    for (gx, gz) in ((C + 4, C + 70), (C - 4, C + 70), (C + 4, C - 70), (C, C + 26), (C + 3, C + 24)): w.garrison.append((gx, w.ground(gx, gz), gz))
    import interiors; interiors.dress_courtyard(w, C, C, 16, 6, pal='royal', plan=['barracks'], extras=('well', 'benches', 'flowers', 'stores'))
    knights(w, 2, 4); w.scatter_life(2400)
    print('kingsreach houses', n)
    return w

ALL = {'hollowmere': hollowmere, 'thornwatch': thornwatch, 'highspire': highspire, 'ironhold': ironhold, 'grimfang': grimfang, 'kingsreach': kingsreach}
if __name__ == '__main__':
    import json, sys
    for name in (sys.argv[1:] or ALL):
        w = ALL[name](); populate.populate(name, w); np.save(f'castle_{name}.npy', w.g)
        json.dump({'chests': w.chests, 'spawns': w.spawns, 'meta': [[k[0], k[1], k[2], v] for k, v in w.meta.items()]}, open(f'castle_{name}_meta.json', 'w'))
        print(name, w.g.shape, int((w.g > 0).sum()), len(w.chests), len(w.spawns))
