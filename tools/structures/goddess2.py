"""The Butterfly Goddess garden, v2: the sculpted goddess (sculpt.py) with her staff and butterfly wings, on a tiered
marble pedestal with a butterfly mosaic and the plaque, in a garden of purple flowers, cherry trees, water and light."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World
import sculpt

def generate(seed=14):
    X, Y, Z = 118, 108, 118
    w = World(X, Y, Z, seed); r = w.rnd; GY = 4; C = 59
    def d0(x, z): return math.hypot(x - C, z - C)
    for x in range(X):
        for z in range(Z):
            for y in range(0, GY): w.put(x, y, z, 'dirt')
            w.put(x, GY, z, 'grass')
    # ---------------- pedestal
    tiers = [(19, GY + 1, GY + 2, 'qz_b'), (17, GY + 3, GY + 4, 'sqz'), (15, GY + 5, GY + 14, 'qz')]
    for (h, y0, y1, m) in tiers:
        for x in range(C - h, C + h + 1):
            for z in range(C - h, C + h + 1):
                if abs(x - C) + abs(z - C) > h * 1.5: continue
                for y in range(y0, y1 + 1):
                    trim = y == y1 and (abs(x - C) == h or abs(z - C) == h or abs(x - C) + abs(z - C) >= int(h * 1.5))
                    w.put(x, y, z, 'qz_c' if trim and m == 'qz' else m)
    for x in range(C - 15, C + 16):
        for z in range(C - 15, C + 16):
            if abs(x - C) + abs(z - C) <= 22 and (abs(x - C) == 15 or abs(z - C) == 15 or abs(x - C) + abs(z - C) == 22): w.put(x, GY + 14, z, 'gold_t' if (x + z) % 2 == 0 else 'qz_c')
    top = GY + 15
    # the butterfly mosaic: angled forewings, smaller hindwings with tails, a body and antennae
    art = ["...A...A...",
           "....A.A....",
           "M....B....M",
           "PM...B...MP",
           "PPM..B..MPP",
           ".PPMMBMMPP.",
           "..PPPBPPP..",
           "...MPBPM...",
           "..PM.B.MP..",
           "..M..B..M.."]
    for row, line in enumerate(art):
        for col, ch in enumerate(line):
            m = {'M': 'magenta_c', 'P': 'purple_c', 'B': 'bs_pp', 'A': 'bs_pp', '.': None}[ch]
            if m: w.put(C - 5 + col, GY + 14 - row, C + 15, m)
    w.put(C, GY + 3, C + 18, 'plaque'); w.plaque = (C, GY + 3, C + 18)
    for k in range(12):
        a = k / 12 * 2 * math.pi; w.put(C + math.cos(a) * 16, GY + 5, C + math.sin(a) * 16, 'pcandle' if k % 2 else 'amethyst_cl')
    # ---------------- the goddess
    S, solid, info = sculpt.goddess(); names = sculpt.shade(solid, info['eyes'])
    OX, OZ = C - 30 - 1, C - 26                                                   # sculpt grid origin (30, 0, 26) sits at the pedestal centre
    xs, ys, zs = np.nonzero(solid)
    ymin = int(ys.min()); base = top - ymin                                       # stand on the pedestal, not above it
    for k in range(len(xs)):
        w.put(xs[k] + OX, ys[k] + base, zs[k] + OZ, names[xs[k], ys[k], zs[k]])
    # her head, carved block by block: a real face (brow, eyes, nose, lips, chin) framed by hair, a crown on top
    hx, hz, hy = 30 + OX, 27 + OZ, 55 + base                                   # chin level, centre of the head
    widths = [3, 5, 7, 7, 7, 7, 7, 7, 7, 5]                                       # layer by layer, chin to crown
    depths = [3, 5, 6, 6, 7, 7, 7, 7, 7, 5]
    for ly, (wd, dp) in enumerate(zip(widths, depths)):
        for dx in range(-(wd // 2), wd // 2 + 1):
            for dz in range(-(dp // 2) + (1 if dp < 7 else 0), dp // 2 + 1):
                if abs(dx) == wd // 2 and abs(dz) == dp // 2 and wd > 3: continue                 # round the corners
                front = dz == dp // 2
                back = dz <= -1
                hair = (back and ly >= 2) or (abs(dx) == 3 and ly >= 4) or ly >= 8
                w.put(hx + dx, hy + ly, hz + dz, 'calcite' if hair else 'sqz')
    F = hz + 3                                                                      # the plane of the face
    art = {7: "BBBBB", 6: "E.E.E", 5: "SSNSS", 4: "SSNSS", 3: ".MMM.", 2: "SSSSS"}   # rows above the chin, columns -2..2
    for ly, row in art.items():
        for i, ch in enumerate(row):
            x = hx - 2 + i
            if ch == 'B': w.put(x, hy + ly, F + 1, 'sqz')                               # the brow stands out and shades the eyes
            elif ch == 'E': w.put(x, hy + ly, F, 'andp'); w.put(x, hy + ly, F + 1, None)  # eyes, set in under the brow
            elif ch == 'N' and ly == 5: w.put(x, hy + ly, F + 1, 'sqz')                 # bridge of the nose
            elif ch == 'N': w.put(x, hy + ly, F + 1, 'sqz'); w.put(x, hy + ly - 1, F + 1, None)
            elif ch == 'M': w.put(x, hy + ly, F, 'pdio')                                 # lips
    w.put(hx - 2, hy + 6, F, 'andp'); w.put(hx + 2, hy + 6, F, 'andp'); w.put(hx, hy + 6, F, 'sqz')   # two eyes either side of the nose bridge
    w.put(hx - 1, hy + 6, F, 'sqz'); w.put(hx + 1, hy + 6, F, 'sqz')
    w.put(hx - 1, hy + 6, F, 'andp'); w.put(hx + 1, hy + 6, F, 'andp')
    for dx in (-3, 3):                                                              # hair falling either side of the face
        for ly in range(2, 9): w.put(hx + dx, hy + ly, hz + 2, 'calcite'); w.put(hx + dx, hy + ly, hz + 3, 'calcite' if ly > 5 else None)
    for k, (dx, dz) in enumerate(((-3, -2), (-2, -3), (0, -3), (2, -3), (3, -2), (3, 0), (3, 2), (2, 3), (0, 3), (-2, 3), (-3, 2), (-3, 0))):
        w.put(hx + dx, hy + 10, hz + dz, 'gold_t')
        if k % 2 == 0: w.put(hx + dx, hy + 11, hz + dz, 'gold_t')
    w.put(hx, hy + 12, hz + 3, 'amethyst'); w.put(hx, hy + 11, hz + 3, 'gold_t')
    # her staff, dark stone, with a glowing amethyst butterfly at the head
    hx, hz = int(round(info['hand'][0] + OX)), int(round(info['hand'][2] + OZ)); top = base + 0
    for y in range(top, top + 74): w.put(hx, y, hz, 'bs_pp', over=False)
    fy = top + 74
    w.put(hx, fy, hz, 'pearl'); w.put(hx, fy + 1, hz, 'bs_pp'); w.put(hx, fy + 2, hz, 'bs_pp')
    for (u, v) in ((1, 1), (2, 1), (2, 2), (1, 0), (2, 0), (1, -1), (2, -2), (3, 2), (3, 1)):
        for sg in (-1, 1): w.put(hx + sg * u, fy + v, hz, 'sg_purple' if u < 3 else 'sg_magenta')
    w.put(hx - 1, fy + 3, hz, 'bs_pp'); w.put(hx + 1, fy + 3, hz, 'bs_pp')
    # ---------------- wings: real butterfly wings, pointed forewings and rounded hindwings with tails
    root = np.array([C - 1, top + 48, C - 4.5])
    up = np.array([0, 1, 0]); back = np.array([0, 0, -1])
    for sg in (-1, 1):
        side = np.array([sg, 0, 0])
        for (a0, a1, Rf, fore) in ((10, 86, 33, True), (-80, 6, 21, False)):
            for a in np.arange(a0, a1, .7):
                t = (a - a0) / (a1 - a0)
                Rmax = Rf * ((.42 + .58 * math.sin(t * math.pi) ** .55) if fore else (.45 + .55 * math.sin(t * math.pi) ** .7))
                if fore and t > .55: Rmax *= 1 - (t - .55) * .55                       # the forewing's tip leans out and up
                if not fore and .12 < t < .3: Rmax *= 1.25                              # the hindwing's tail
                ar = math.radians(a)
                for R_ in np.arange(1.5, Rmax, .45):
                    q = R_ / Rmax
                    u, v = R_ * math.cos(ar), R_ * math.sin(ar)
                    edge = q > .9 or t < .04 or t > .96
                    vein = any(abs(a - va) < .9 for va in ((30, 50, 68) if fore else (-55, -30, -10))) and q < .9
                    spot = fore and q > .74 and q < .86 and int(a) % 9 < 3
                    m = 'purple_c' if edge or vein else 'sg_white' if spot else ('sg_purple' if q < .45 else 'sg_magenta' if q < .78 else 'sg_pink')
                    p = root + side * (u + 3.5) + up * v + back * (u * .22)
                    w.put(*p, m, over=False)
    # ---------------- garden
    for x in range(X):
        for z in range(Z):
            d = d0(x, z)
            if 21.2 < d < 24.4:
                w.put(x, GY, z, 'water'); w.put(x, GY - 1, z, 'sqz')
                if r.random() < .1: w.put(x, GY + 1, z, 'lily')
            elif 24.4 <= d < 25.2 or 20.4 < d <= 21.2: w.put(x, GY, z, 'qz_b')
            elif 25.2 <= d < 28.6: w.put(x, GY, z, 'calcite' if (int(math.atan2(z - C, x - C) * 30) % 2) else 'sqz')
            elif 28.6 <= d < 54 and abs(x - C) > 1.6:
                q = r.random()
                if q < .30: w.put(x, GY + 1, z, 'flower_p')
                elif q < .44: w.put(x, GY + 1, z, 'lilac'); w.put(x, GY + 2, z, 'lilac_top')
                elif q < .58: w.put(x, GY + 1, z, 'petals')
                elif q < .63: w.put(x, GY + 1, z, r.choice(['lotv', 'flower_w']))
                elif q < .70: w.put(x, GY + 1, z, 'tall_grass')
    for z in range(C + 24, Z):
        for x in range(C - 1, C + 2): w.put(x, GY, z, 'sqz' if x == C else 'calcite'); w.put(x, GY + 1, z, None); w.put(x, GY + 2, z, None)
        if z % 3 == 0: w.put(C - 2, GY, z, 'pearl'); w.put(C + 2, GY, z, 'pearl')
    for x in range(C - 1, C + 2):
        for z in range(C + 19, C + 26): w.put(x, GY, z, 'sqz'); w.put(x, GY + 1, z, None)
    for i in range(10):
        a = i / 10 * 2 * math.pi + math.pi / 10; x, z = C + math.cos(a) * 27, C + math.sin(a) * 27
        for y in range(GY + 1, GY + 4): w.put(x, y, z, 'qz_p')
        w.put(x, GY + 4, z, 'lantern')
    for (x, z) in ((C - 7, C + 27), (C + 5, C + 27)):
        for dx in range(3): w.put(x + dx, GY + 1, z, 'bench')
    for i in range(12):
        a = i / 12 * 2 * math.pi + .26; tx, tz = C + math.cos(a) * 46, C + math.sin(a) * 46
        if abs(tx - C) < 6 and tz > C: continue
        h = r.randint(6, 8)
        for k in range(h): w.put(tx, GY + 1 + k, tz, 'cherry_log')
        for dx in range(-5, 6):
            for dz in range(-5, 6):
                for dy in range(-1, 3):
                    if dx * dx + dz * dz + (dy * 1.8) ** 2 < 22 + r.random() * 6: w.put(tx + dx, GY + h + dy, tz + dz, 'cherry_leaf', over=False)
    for _ in range(18):
        a = r.uniform(0, 2 * math.pi); d = r.uniform(18, 48)
        w.spawns.append((int(C + math.cos(a) * d), GY + r.randint(3, 10), int(C + math.sin(a) * d), 'aof_buddies:butterfly'))
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('goddess.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns, 'plaque': w.plaque}, open('goddess_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), int(np.nonzero(w.g.any(axis=(0, 2)))[0].max()))
