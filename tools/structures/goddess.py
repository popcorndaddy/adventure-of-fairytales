"""The Goddess Garden: a tall marble goddess with purple butterfly wings on a tiered pedestal, a butterfly mosaic and a
plaque, a reflecting pool, purple flower beds, cherry trees, lit paths and butterflies."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World

def generate(seed=14):
    X, Y, Z = 80, 84, 80
    w = World(X, Y, Z, seed); r = w.rnd; GY = 4; C = 40
    def d0(x, z): return math.hypot(x - C, z - C)
    for x in range(X):
        for z in range(Z):
            for y in range(0, GY): w.put(x, y, z, 'dirt')
            w.put(x, GY, z, 'grass')
    # ---------------- the pedestal: three white tiers, chamfered corners
    tiers = [(11, GY + 1, GY + 2, 'qz_b'), (9.5, GY + 3, GY + 4, 'sqz'), (8, GY + 5, GY + 9, 'qz')]
    for (h, y0, y1, m) in tiers:
        for x in range(C - int(h), C + int(h) + 1):
            for z in range(C - int(h), C + int(h) + 1):
                if abs(x - C) > h or abs(z - C) > h or abs(x - C) + abs(z - C) > h * 1.55: continue
                for y in range(y0, y1 + 1):
                    trim = y == y1 and (abs(x - C) == int(h) or abs(z - C) == int(h) or abs(x - C) + abs(z - C) >= int(h * 1.55))
                    w.put(x, y, z, 'qz_c' if trim and m == 'qz' else m)
    top = GY + 10                                                                     # the statue stands here
    for x in range(C - 8, C + 9):
        for z in range(C - 8, C + 9):
            if abs(x - C) + abs(z - C) <= 12 and (abs(x - C) == 8 or abs(z - C) == 8 or abs(x - C) + abs(z - C) == 12): w.put(x, GY + 9, z, 'gold_t' if (x + z) % 2 == 0 else 'qz_c')
    # butterfly mosaic in the south face of the top tier, and the plaque below it
    art = ["MP...PM", "PMPBPMP", ".PPBPP.", ".MPBPM.", "..M.M.."]
    for row, line in enumerate(art):
        for col, ch in enumerate(line):
            m = {'M': 'magenta_c', 'P': 'purple_c', 'B': 'bs_pp', '.': None}[ch]
            if m: w.put(C - 3 + col, GY + 8 - row, C + 8, m)
    w.put(C, GY + 3, C + 10, 'plaque')                                                 # on the front of the middle tier
    w.plaque = (C, GY + 3, C + 10)
    for (x, z) in ((C - 4, C + 9), (C + 4, C + 9), (C - 9, C + 4), (C + 9, C + 4), (C - 9, C - 4), (C + 9, C - 4), (C - 4, C - 9), (C + 4, C - 9)):
        w.put(x, GY + 5, z, 'pcandle')
    for (x, z) in ((C - 9, C), (C + 9, C), (C, C - 9), (C - 6, C + 9), (C + 6, C + 9)): w.put(x, GY + 5, z, 'amethyst_cl')
    # ---------------- the goddess (built from soft shapes, about 30 blocks tall, scale S)
    S = 1.6
    def P(a, b, c): return np.array([C + a * S, top + b * S, C + c * S])
    def ball(p, rad, m):
        R_ = int(math.ceil(rad))
        for dx in range(-R_, R_ + 1):
            for dy in range(-R_, R_ + 1):
                for dz in range(-R_, R_ + 1):
                    if dx * dx + dy * dy + dz * dz <= rad * rad + .2: w.put(p[0] + dx, p[1] + dy, p[2] + dz, m)
    def limb(pts, r0, r1, m='sqz'):
        L = len(pts) - 1
        for i in range(L):
            a, b = np.array(pts[i], float), np.array(pts[i + 1], float)
            for t in np.arange(0, 1.001, .1):
                rr = (r0 + (r1 - r0) * (i + t) / L) * S
                ball(a + (b - a) * t, rr, m)
    def ell(c, rx, ry, rz, m):
        cx, cy, cz = P(*c)
        for x in range(int(cx - rx * S - 1), int(cx + rx * S + 2)):
            for y in range(int(cy - ry * S - 1), int(cy + ry * S + 2)):
                for z in range(int(cz - rz * S - 1), int(cz + rz * S + 2)):
                    if ((x - cx) / (rx * S)) ** 2 + ((y - cy) / (ry * S)) ** 2 + ((z - cz) / (rz * S)) ** 2 <= 1: w.put(x, y, z, m)
    # the gown: flares from the waist to a hem with folds, a little train behind
    for yy in np.arange(0, 13.01, .5):
        t = yy / 13; rad = 1.7 + 3.1 * (1 - t) ** 1.7 + .25 * math.sin(t * math.pi)
        for th in np.arange(0, 2 * math.pi, .05):
            fold = 1 + .09 * math.sin(7 * th + yy * .35) * (1 - t)
            for k in np.arange(0, 1.01, .34):
                rr = rad * fold * k
                x, z = math.cos(th) * rr * 1.05, math.sin(th) * rr * .9 - (1.2 * (1 - t) ** 2 if math.sin(th) < 0 else 0)
                w.put(*P(x, yy, z), 'sqz' if k > .9 else 'qz')
    ell((0, 13, 0), 1.9, .6, 1.4, 'gold_t')                                                 # the gold sash
    ell((0, 16.4, 0), 1.75, 3.5, 1.3, 'sqz')                                                 # bodice
    ell((-.85, 18.2, .75), .85, .8, .7, 'sqz'); ell((.85, 18.2, .75), .85, .8, .7, 'sqz')
    ell((0, 19.6, 0), 2.6, .9, 1.3, 'sqz')                                                   # shoulders
    limb([P(0, 20, 0), P(0, 21.6, .1)], .65, .6)                                               # neck
    ell((0, 23.4, .2), 1.35, 1.85, 1.5, 'sqz')                                               # head
    ell((0, 23.6, -.55), 1.6, 2.0, 1.4, 'calcite')                                           # hair, gathered behind
    limb([P(0, 22.5, -1.3) / 1, P(.3, 19, -1.7), P(-.2, 16, -1.6), P(.2, 13.5, -1.3)], 1.25, .55, 'calcite')    # long hair down the back
    for k, a in enumerate(np.linspace(0, 2 * math.pi, 11)[:-1]):                              # crown of gold, an amethyst at the front
        p = P(math.cos(a) * 1.35, 25.4 + (.6 if k % 2 == 0 else 0), .2 + math.sin(a) * 1.4)
        w.put(*p, 'gold_t')
    w.put(*P(0, 26.2, 1.6), 'amethyst')
    # arms: the right raised, holding a glowing flower; the left lowered, lifting her gown
    limb([P(2.4, 19.8, 0), P(3.5, 23.3, .5), P(3.0, 27.0, .7)], .62, .5)
    fp = P(2.9, 28.4, .8); w.put(*fp, 'pearl'); w.put(fp[0], fp[1] + 1, fp[2], 'amethyst_cl')
    for d_ in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1)): w.put(fp[0] + d_[0], fp[1], fp[2] + d_[2], 'sg_magenta')
    limb([P(-2.4, 19.8, 0), P(-3.2, 16.6, .3), P(-3.5, 13.4, .9)], .62, .5)
    # wings: butterfly wings of stained glass at her back, outlined, veined, with white spots
    root = np.array([C, top + 18.5 * S, C - 1.9 * S]); WS = 1.35
    for sg in (-1, 1):
        for u in np.arange(0, 15, .37):
            for v in np.arange(-10, 14, .37):
                upper = ((u - 6.5) / 6.6) ** 2 + ((v - 5.5) / 6.4) ** 2 <= 1
                lower = ((u - 4.6) / 4.6) ** 2 + ((v + 4.2) / 4.4) ** 2 <= 1
                if not (upper or lower): continue
                edge = (upper and ((u - 6.5) / 6.6) ** 2 + ((v - 5.5) / 6.4) ** 2 > .72 and not lower) or (lower and ((u - 4.6) / 4.6) ** 2 + ((v + 4.2) / 4.4) ** 2 > .66 and not upper)
                ang = math.atan2(v, u + .01); vein = any(abs(ang - a) < .045 for a in (-.9, -.3, .35, .9, 1.3))
                spot = upper and ((u - 10.5) ** 2 + (v - 8) ** 2 < 1.1 or (u - 9.5) ** 2 + (v - 3.5) ** 2 < .8)
                rad = math.hypot(u, v) / 14
                m = 'purple_c' if edge or vein else 'sg_white' if spot else ('sg_purple' if rad < .45 else 'sg_magenta' if rad < .8 else 'sg_pink')
                p = root + np.array([sg * (u + 1.2), v, -u * .32]) * WS
                w.put(*p, m, over=False)
    # ---------------- the garden: reflecting pool, a ring walk, flower beds, cherry trees, lights, benches
    for x in range(X):
        for z in range(Z):
            d = d0(x, z)
            if 12.2 < d < 14.4:
                w.put(x, GY, z, 'water'); w.put(x, GY - 1, z, 'sqz')
                if r.random() < .12: w.put(x, GY + 1, z, 'lily')
            elif 14.4 <= d < 15.2 or 11.4 < d <= 12.2: w.put(x, GY, z, 'qz_b')
            elif 15.2 <= d < 17.6: w.put(x, GY, z, 'calcite' if (int(math.atan2(z - C, x - C) * 20) % 2) else 'sqz')
            elif 17.6 <= d < 35 and abs(x - C) > 1.6:
                w.put(x, GY, z, 'grass')
                q = r.random()
                if q < .30: w.put(x, GY + 1, z, 'flower_p')
                elif q < .44: w.put(x, GY + 1, z, 'lilac'); w.put(x, GY + 2, z, 'lilac_top')
                elif q < .58: w.put(x, GY + 1, z, 'petals')
                elif q < .64: w.put(x, GY + 1, z, r.choice(['lotv', 'flower_w']))
                elif q < .70: w.put(x, GY + 1, z, 'tall_grass')
    for z in range(int(C + 15), Z):                                                           # the path in from the south, lit with froglights
        for x in range(C - 1, C + 2):
            w.put(x, GY, z, 'sqz' if x == C else 'calcite'); w.put(x, GY + 1, z, None)
        if z % 3 == 0:
            w.put(C - 2, GY, z, 'pearl'); w.put(C + 2, GY, z, 'pearl')
    for x in range(C - 1, C + 2):                                                             # a little bridge over the pool
        for z in range(C + 11, C + 16): w.put(x, GY, z, 'sqz'); w.put(x, GY + 1, z, None)
    for i in range(8):                                                                         # lantern posts around the walk
        a = i / 8 * 2 * math.pi + math.pi / 8; x, z = C + math.cos(a) * 17.2, C + math.sin(a) * 17.2
        for y in range(GY + 1, GY + 4): w.put(x, y, z, 'qz_p')
        w.put(x, GY + 4, z, 'lantern')
    for (x, z) in ((C - 6, C + 17), (C + 4, C + 17)):                                         # benches facing her
        for dx in range(3): w.put(x + dx, GY + 1, z, 'bench')
    for i in range(9):                                                                          # cherry trees around the edge
        a = i / 9 * 2 * math.pi + .35; tx, tz = C + math.cos(a) * 29, C + math.sin(a) * 29
        if abs(tx - C) < 5 and tz > C: continue
        h = r.randint(5, 7)
        for k in range(h): w.put(tx, GY + 1 + k, tz, 'cherry_log')
        for dx in range(-4, 5):
            for dz in range(-4, 5):
                for dy in range(-1, 3):
                    if dx * dx + dz * dz + (dy * 1.8) ** 2 < 15 + r.random() * 4: w.put(tx + dx, GY + h + dy, tz + dz, 'cherry_leaf', over=False)
        for _ in range(12):
            px, pz = tx + r.uniform(-4, 4), tz + r.uniform(-4, 4)
            if w.get(px, GY + 1, pz) == 0: w.put(px, GY + 1, pz, 'petals')
    for _ in range(14):                                                                         # butterflies
        a = r.uniform(0, 2 * math.pi); d = r.uniform(10, 30)
        w.spawns.append((int(C + math.cos(a) * d), GY + r.randint(3, 9), int(C + math.sin(a) * d), 'aof_buddies:butterfly'))
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('goddess.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('goddess_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), int(np.nonzero(w.g.any(axis=(0, 2)))[0].max()))
