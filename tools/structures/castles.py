"""Six castles from the kit, all different: Hollowmere, Thornwatch (ruin), Highspire (fairytale), Ironhold (concentric),
Grimfang (besieged) and Kingsreach (a walled castle-town)."""
import numpy as np, math, random
from blocks import ID
from castlekit import Castle
import camps

STONE = {'wall': ['sb'] * 7 + ['sb_c', 'stone_b', 'andp'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank_do'}
MOSSY = {'wall': ['sb', 'sb', 'msb', 'msb', 'sb_c', 'stone', 'stone_b'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank'}
WHITE = {'wall': ['calcite'] * 5 + ['qz_b', 'qz_b', 'qz'], 'trim': 'qz_p', 'roof': 'roof_blue', 'floor': 'plank_bi'}
DARK = {'wall': ['bs_b'] * 6 + ['bs_cb', 'bs_p', 'ds_b'], 'trim': 'bs_g', 'roof': 'roof_red', 'floor': 'plank_do'}

def knights(w, n_errant=1, n_sworn=2):
    pts = w.garrison[:]; w.rnd.shuffle(pts)
    for i, p in enumerate(pts[:n_errant + n_sworn]):
        w.spawns.append((p[0], p[1], p[2], 'aof_buddies:errant_knight' if i < n_errant else 'aof_buddies:sworn_knight'))

def hollowmere(seed=1):
    w = Castle(60, 56, 60, seed, mat=STONE); C = 30
    w.terrain(mound=(C, C, 22, 4), moat=(C, C, 23, 26))
    w.ring_wall(C, C, 18, 7, th=3, gaps=(math.pi / 2,), towers=6, troof=None, tR=3.4)
    w.gatehouse(C, C + 19, 'z', 7, w=3, depth=6, drawbridge=6)
    w.keep(C - 6, C - 7, C + 6, C + 5, floors=3, fh=6, roof='roof_slate')
    w.well(C + 9, C + 7); w.house(C - 13, C + 4, 7, 5, style='stone', table='barracks')
    w.put(C + 10, w.ground(C + 10, C - 8), C - 8, 'anvil'); w.put(C + 11, w.ground(C + 11, C - 8), C - 8, 'blast')
    w.garrison += [(C + 3, w.ground(C + 3, C + 10), C + 10), (C - 4, w.ground(C - 4, C + 11), C + 11)]
    knights(w, 1, 2); w.scatter_life(250); return w

def thornwatch(seed=2):
    w = Castle(74, 44, 74, seed, mat=MOSSY); C = 37; r = w.rnd
    w.terrain(mound=(C, C, 30, 3))
    w.ruin = .55
    corners = [(C - 24, C - 22), (C + 24, C - 22), (C + 24, C + 22), (C - 24, C + 22)]
    for i in range(4):
        a, b = corners[i], corners[(i + 1) % 4]
        if i == 1: w.wall(a, ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2 - 6), 9); continue          # a breached wall
        w.wall(a, b, 9)
    for (x, z) in corners: w.square_tower(x - 3, z - 3, x + 3, z + 3, 16)
    w.ruin = .4; y0, top = w.keep(C - 8, C - 9, C + 8, C + 7, floors=3, fh=6)
    w.ruin = .7; w.gatehouse(C, C + 23, 'z', 8, w=3)
    w.ruin = 0
    for (x, y, z) in [(C - 5, y0 + 1, C - 5), (C + 21, w.GY + 2, C - 19)]:
        w.put(x, y, z, 'spawner'); w.spawns.append((x, y, z, 'minecraft:skeleton'))
    for _ in range(120):                                                       # rubble at the breach and in the yard
        x, z = r.gauss(C + 24, 3), r.gauss(C + 4, 6); y = w.ground(x, z)
        while w.get(x, y, z) and y < 40: y += 1
        w.put(x, y, z, r.choice(['sb_c', 'msb', 'stone', 'gravel']))
    for (tx, tz) in ((C + 12, C + 12), (C - 14, C + 10), (C + 14, C - 13)):     # trees grown up in the yard
        y = w.ground(tx, tz)
        for k in range(7): w.put(tx, y + k, tz, 'log_do')
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                for dy in range(0, 4):
                    if dx * dx + dz * dz + (dy - 1) ** 2 * 2 < 11 and r.random() < .9: w.put(tx + dx, y + 6 + dy, tz + dz, 'leaf_oak', over=False)
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['sb'], ID['msb'], ID['sb_c'], ID['stone'], ID['stone_b']]))
    for k in range(len(xs)):                                                   # ivy and cobwebs
        x, y, z = xs[k], ys[k], zs[k]
        if y > w.GY + 2 and r.random() < .03:
            for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if w.get(x + dx, y, z + dz) == 0:
                    for dy in range(r.randint(2, 6)):
                        if w.get(x + dx, y - dy, z + dz) == 0: w.put(x + dx, y - dy, z + dz, 'vine')
                    break
        if w.g[x, y, z] and y < Y_ and r.random() < .004: pass
    for _ in range(25):
        x, z = r.uniform(C - 7, C + 7), r.uniform(C - 8, C + 6); y = y0 + 1 + 6 * r.randint(0, 2)
        if w.get(x, y + 2, z) == ID['airx']: w.put(x, y + 2, z, 'cobweb')
    for k in range(4): w.spawns.append((C + r.randint(-15, 15), w.ground(C, C + 15), C + r.randint(8, 16), 'aof_buddies:deserter'))
    w.chest(C + 20, w.GY + 2, C + 18, 'ruin'); w.scatter_life(500); return w
Y_ = 999

def highspire(seed=3):
    w = Castle(70, 84, 70, seed, mat=WHITE); C = 35; r = w.rnd
    w.terrain(mound=(C, C, 26, 3))
    pts = [(C + math.cos(a) * 24, C + math.sin(a) * 22) for a in np.linspace(0, 2 * math.pi, 7)]
    for i in range(6): w.wall(pts[i], pts[i + 1], 6, th=2)
    for i, a in enumerate(np.linspace(0, 2 * math.pi, 7)[:-1]):
        if abs(a - math.pi / 2) < .3: continue
        w.round_tower(C + math.cos(a) * 24, C + math.sin(a) * 22, 2.6, 12 + (i % 3) * 3, roof='roof_blue')
    w.gatehouse(C, C + 22, 'z', 7, w=3, roof='roof_blue')
    y0, top = w.keep(C - 8, C - 7, C + 8, C + 6, floors=3, fh=7, roof='roof_blue')
    for (tx, tz, R, H) in ((C - 9, C - 8, 3.4, 40), (C + 9, C - 8, 3, 34), (C, C - 9, 4, 46), (C + 9, C + 7, 2.6, 30), (C - 9, C + 7, 2.6, 27)):
        w.round_tower(tx, tz, R, H, roof='roof_blue', base=y0)
    for x in range(C - 18, C + 19):                                            # gardens: flower beds and hedges
        for z in range(C + 9, C + 19):
            y = w.ground(x, z)
            if w.get(x, y, z): continue
            if (x - C) % 6 == 0: w.put(x, y, z, 'leaf_oak')
            elif r.random() < .5: w.put(x, y, z, r.choice(['flower_r', 'flower_p', 'flower_y', 'tall_grass']))
    fy = w.ground(C + 12, C + 13)
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if abs(dx) == 2 or abs(dz) == 2: w.put(C + 12 + dx, fy, C + 13 + dz, 'qz_b')
            else: w.put(C + 12 + dx, fy - 1, C + 13 + dz, 'water')
    w.put(C + 12, fy, C + 13, 'qz_p'); w.put(C + 12, fy + 1, C + 13, 'qz_p'); w.put(C + 12, fy + 2, C + 13, 'water')
    w.garrison += [(C - 3, w.ground(C - 3, C + 12), C + 12), (C + 4, w.ground(C + 4, C + 16), C + 16)]
    for p in ('villager_priest', 'villager_shepherd'): w.spawns.append((C + r.randint(-10, 10), w.ground(C, C + 14), C + 14, p))
    knights(w, 1, 2); w.scatter_life(250); return w

def ironhold(seed=4):
    w = Castle(108, 62, 108, seed, mat=STONE); C = 54; r = w.rnd
    w.terrain(moat=(C, C, 47, 51))
    w.ring_wall(C, C, 44, 9, th=3, gaps=(math.pi / 2,), towers=12, tR=4)
    w.gatehouse(C, C + 45, 'z', 9, w=4, depth=7, drawbridge=6)
    for (a, b) in (((C - 22, C - 22), (C + 22, C - 22)), ((C + 22, C - 22), (C + 22, C + 22)), ((C - 22, C + 22), (C - 22, C - 22))):
        w.wall(a, b, 13, th=3)
    w.wall((C - 22, C + 22), (C - 5, C + 22), 13); w.wall((C + 5, C + 22), (C + 22, C + 22), 13)
    for (x, z) in ((C - 22, C - 22), (C + 22, C - 22), (C + 22, C + 22), (C - 22, C + 22)): w.square_tower(x - 4, z - 4, x + 4, z + 4, 20, roof='roof_slate')
    w.gatehouse(C, C + 22, 'z', 13, w=3, depth=6, roof='roof_slate')
    w.keep(C - 10, C - 14, C + 10, C + 4, floors=4, fh=6, roof='roof_slate')
    # outer bailey: barracks, stables, smithy, chapel, training yard
    w.house(C - 36, C - 10, 12, 7, style='stone', table='barracks'); w.house(C - 36, C + 4, 12, 7, style='stone', table='barracks')
    sy = w.house(C + 26, C - 12, 13, 8, style='timber', table='stable')
    for k in range(3): w.spawns.append((C + 29 + k * 3, sy + 1, C - 9, r.choice(['horse_brown', 'horse_white', 'horse_chestnut'])))
    w.put(C + 28, sy + 1, C - 7, 'hay'); w.put(C + 34, sy + 1, C - 7, 'hay')
    y = w.ground(C + 30, C + 12)
    for (dx, n) in ((0, 'anvil'), (1, 'blast'), (2, 'furnace'), (3, 'smithing'), (4, 'grindstone')): w.put(C + 28 + dx, y, C + 12, n)
    w.chest(C + 33, y, C + 13, 'armory'); w.spawns.append((C + 30, y, C + 14, 'villager_armorer'))
    cy = w.house(C - 8, C - 38, 10, 8, style='stone', table='chapel')
    for x in range(C - 7, C + 1): w.put(x, cy + 3, C - 38, 'sg_blue' if x % 2 else 'sg_red')
    for k in range(5):                                                         # training yard
        x, z = C + 12 + k * 3, C + 30; y = w.ground(x, z)
        w.put(x, y, z, 'fence'); w.put(x, y + 1, z, 'hay'); w.put(x, y + 2, z, 'pumpkin')
        w.put(x, y, z + 4, 'target')
    w.well(C - 30, C + 28)
    w.garrison += [(C + 15, w.ground(C + 15, C + 33), C + 33), (C - 30, w.ground(C - 30, C + 24), C + 24), (C + 5, w.ground(C + 5, C + 36), C + 36)]
    knights(w, 2, 4); w.scatter_life(400); return w

def grimfang(seed=5):
    w = Castle(96, 66, 96, seed, mat=DARK); C = 48; r = w.rnd
    w.terrain(mound=(C, C - 6, 30, 4))
    corners = [(C - 26, C - 32), (C + 26, C - 32), (C + 26, C + 20), (C - 26, C + 20)]
    for i in range(4):
        a, b = corners[i], corners[(i + 1) % 4]
        if i == 2:                                                              # the breach the besiegers made
            w.wall(a, (C + 7, C + 20), 11); w.wall((C - 4, C + 20), b, 11); continue
        w.wall(a, b, 11, th=4)
    for (x, z) in corners: w.square_tower(x - 4, z - 4, x + 4, z + 4, 18, roof=None)
    w.gatehouse(C + 26, C - 6, 'x', 11, w=3)
    y0, top = w.keep(C - 10, C - 22, C + 10, C - 4, floors=5, fh=6, roof='roof_red')
    for _ in range(160):                                                       # rubble from the breach
        x, z = r.gauss(C + 1, 3), r.gauss(C + 22, 2.5); y = w.ground(x, z)
        while w.get(x, y, z) and y < 50: y += 1
        w.put(x, y, z, r.choice(['bs_cb', 'bs_b', 'gravel', 'bs_p']))
    # the siege camp: tents, a catapult, a siege tower against the wall, campfires
    for i, (tx, tz) in enumerate(((C - 22, C + 36), (C - 8, C + 40), (C + 10, C + 38), (C + 24, C + 34))):
        camps.tent(w, tx, tz, w.ground(tx, tz) - 1, 4, 3, 5, 'x', ('w_black', 'w_red'), 'deserter', 'siege')
    for (fx, fz) in ((C - 14, C + 31), (C + 4, C + 32), (C + 18, C + 30)):
        w.put(fx, w.ground(fx, fz), fz, 'fire')
    cx, cz = C + 30, C + 44; y = w.ground(cx, cz)                              # catapult
    for dx in range(-2, 3):
        for dz in (-1, 1): w.put(cx + dx, y, cz + dz, 'log_do')
    for dy in range(1, 4): w.put(cx, y + dy, cz - 1, 'log_do'); w.put(cx, y + dy, cz + 1, 'log_do')
    for k in range(6): w.put(cx - 1 + k * .2, y + 3 + k * .9, cz, 'log_sp')
    w.put(cx + .3, y + 8.5, cz, 'stone')
    sx, sz = C - 18, C + 23; y = w.ground(sx, sz)                               # siege tower
    for dy in range(0, 14):
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                if abs(dx) == 2 or abs(dz) == 2: w.put(sx + dx, y + dy, sz + dz, 'plank' if dy % 4 else 'log_sp')
    for k in range(4): w.spawns.append((C - 20 + k * 12, w.ground(C, C + 36), C + 36, 'aof_buddies:deserter'))
    for k in range(4): w.spawns.append((C - 10 + k * 7, w.GY + 2, C + 26, 'aof_buddies:deserter'))
    w.garrison += [(C - 3, w.ground(C - 3, C + 8), C + 8), (C + 5, w.ground(C + 5, C + 10), C + 10), (C, w.ground(C, C + 2), C + 2)]
    knights(w, 1, 4); w.scatter_life(300, area=lambda x, z: z > C + 26); return w

def kingsreach(seed=6):
    w = Castle(200, 72, 200, seed, mat=STONE); C = 100; r = w.rnd
    w.terrain(mound=(C, C, 34, 7))
    # town wall: twelve towers, four gates
    pts = [(C + math.cos(a) * 92, C + math.sin(a) * 92) for a in np.linspace(0, 2 * math.pi, 17)]
    gates = [0, math.pi / 2, math.pi, 3 * math.pi / 2]
    for i in range(16):
        a = (i + .5) / 16 * 2 * math.pi
        w.wall(pts[i], pts[i + 1], 8, th=3)
    for i in range(16):
        a = i / 16 * 2 * math.pi
        if any(abs(((a - g + math.pi) % (2 * math.pi)) - math.pi) < .1 for g in gates): continue
        w.round_tower(pts[i][0], pts[i][1], 3.6, 13, roof='roof_red' if i % 2 else 'roof_slate')
    for (gx, gz, ax) in ((C + 92, C, 'x'), (C - 92, C, 'x'), (C, C + 92, 'z'), (C, C - 92, 'z')):
        w.gatehouse(gx, gz, ax, 8, w=3, roof='roof_red')
    # roads: four from the gates to the castle hill, a ring road through the town
    for x in range(w.X):
        for z in range(w.Z):
            d = math.hypot(x - C, z - C)
            if d > 90: continue
            road = (min(abs(x - C), abs(z - C)) < 3 and d > 30) or 52 < d < 56
            if road: y = w.ground(x, z) - 1; w.put(x, y, z, 'path' if r.random() < .7 else 'stone_b')
    # the castle on the hill
    hy = w.ground(C, C)
    w.ring_wall(C, C, 27, 9, th=3, gaps=(math.pi / 2,), towers=8, troof='roof_blue', tR=3.6, tH=17)
    w.gatehouse(C, C + 28, 'z', 9, w=3, roof='roof_blue')
    w.keep(C - 11, C - 12, C + 11, C + 6, floors=4, fh=6, roof='roof_blue')
    w.round_tower(C, C - 14, 4, 34, roof='roof_blue', base=hy - 1)
    # town: market square, church, tavern, smithy, houses along the roads, farms by the walls
    mx, mz = C + 38, C + 38
    for x in range(mx - 8, mx + 9):
        for z in range(mz - 8, mz + 9): w.put(x, w.ground(x, z) - 1, z, 'stone_b' if (x + z) % 3 else 'andp')
    w.well(mx, mz)
    for i, (sx, sz) in enumerate(((mx - 7, mz - 7), (mx + 4, mz - 7), (mx - 7, mz + 4), (mx + 4, mz + 4))): w.stall(sx, sz, ['w_red', 'w_blue', 'w_green', 'w_red'][i])
    cy = w.house(C - 52, C + 30, 9, 16, style='stone', table='chapel', axis='z')
    w.square_tower(C - 51, C + 44, C - 45, C + 50, 18, roof='roof_slate')
    w.house(C + 30, C - 48, 12, 9, style='timber', floors=2, table='tavern')
    y = w.house(C - 44, C - 46, 8, 7, style='stone', table='armory')
    for (dx, n) in ((0, 'anvil'), (1, 'blast'), (2, 'smithing')): w.put(C - 43 + dx, w.ground(C - 43 + dx, C - 48), C - 48, n)
    placed = [(C - 52, C + 30, 9, 16), (C + 30, C - 48, 12, 9), (C - 44, C - 46, 8, 7), (mx - 9, mz - 9, 18, 18), (C - 52, C + 44, 8, 8)]
    def ok(x0, z0, w_, d_):
        for (a, b, c, e) in placed:
            if x0 < a + c + 2 and a < x0 + w_ + 2 and z0 < b + e + 2 and b < z0 + d_ + 2: return False
        for x in range(x0 - 1, x0 + w_ + 1):
            for z in range(z0 - 1, z0 + d_ + 1):
                d = math.hypot(x - C, z - C)
                if d < 36 or d > 84 or (min(abs(x - C), abs(z - C)) < 4) or 51 < d < 57: return False
        return True
    n = 0
    for _ in range(4000):
        w_, d_ = r.randint(6, 10), r.randint(5, 8)
        x0, z0 = r.randint(12, 188 - w_), r.randint(12, 188 - d_)
        if ok(x0, z0, w_, d_):
            w.house(x0, z0, w_, d_, style='timber' if r.random() < .75 else 'stone', floors=1 + (r.random() < .35), roofm=r.choice(['roof', 'roof2']))
            placed.append((x0, z0, w_, d_)); n += 1
            if n % 4 == 0: w.spawns.append((x0 + w_ // 2, w.ground(x0, z0 + d_ + 1), z0 + d_ + 1, r.choice(['villager_farmer', 'villager_mason', 'villager_baker', 'villager_shepherd', 'villager_priest'])))
    for (fx, fz) in ((C + 60, C + 60), (C - 70, C - 20), (C + 66, C - 30), (C - 30, C + 70)):
        if ok(fx, fz, 12, 9): w.farm(fx, fz, 12, 9)
    for (gx, gz) in ((C + 86, C + 6), (C - 86, C - 6), (C + 6, C + 86), (C - 6, C - 86), (C + 4, C + 34), (C - 4, C + 34)): w.garrison.append((gx, w.ground(gx, gz), gz))
    knights(w, 2, 4); w.scatter_life(1200)
    print('kingsreach houses', n)
    return w

ALL = {'hollowmere': hollowmere, 'thornwatch': thornwatch, 'highspire': highspire, 'ironhold': ironhold, 'grimfang': grimfang, 'kingsreach': kingsreach}
if __name__ == '__main__':
    import json, sys
    for name in (sys.argv[1:] or ALL):
        w = ALL[name](); np.save(f'castle_{name}.npy', w.g)
        json.dump({'chests': w.chests, 'spawns': w.spawns}, open(f'castle_{name}_meta.json', 'w'))
        print(name, w.g.shape, int((w.g > 0).sum()), len(w.chests), len(w.spawns))
