"""The Great City of Vel'Mara: the drowned capital. Marble and prismarine districts in rings around a breathable
Palace Dome, four avenues to great gates, an aqueduct, towers held by the drowned, and the royal treasury."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World

def generate(seed=31):
    X, Y, Z = 152, 44, 152
    w = World(X, Y, Z, seed); r = w.rnd; GY = 6; C = (76, 76)
    def d0(x, z): return math.hypot(x - C[0], z - C[1])
    marble = lambda: 'qz_b' if r.random() < .8 else 'calcite'
    def wall(): q = r.random(); return 'pris_b' if q < .62 else 'pris' if q < .82 else 'qz_b' if q < .95 else 'pris_d'
    # ---------------- seabed and paving
    for x in range(X):
        for z in range(Z):
            h = GY - 1 + int(round(.6 * math.sin(x * .09) * math.cos(z * .11)))
            for y in range(0, h + 1): w.put(x, y, z, 'sand' if y >= h - 1 else 'gravel')
            d = d0(x, z)
            if d < 70:
                ang = math.atan2(z - C[1], x - C[0]); avenue = min(abs(x - C[0]), abs(z - C[1])) < 4
                if d < 33 or avenue or 34 < d < 38:
                    if r.random() < .93: w.put(x, GY - 1 if h < GY - 1 else h, z, ('pris_b' if 34 < d < 38 else 'qz_b' if avenue and (x + z) % 7 else 'ssand_c') if r.random() < .9 else 'pris_d')
                elif r.random() < .35: w.put(x, h, z, 'ssand_c')
    ground = lambda x, z: GY
    # ---------------- the Palace Dome: glass and prismarine ribs, air inside, palace on a marble terrace
    R = 25; inside = set()
    for x in range(C[0] - R - 1, C[0] + R + 2):
        for z in range(C[1] - R - 1, C[1] + R + 2):
            for y in range(GY, GY + int(R * .86) + 3):
                dx, dz, dy = x - C[0], z - C[1], (y - GY) / .86
                dd = math.sqrt(dx * dx + dz * dz + dy * dy)
                if dd < R - .6:
                    if y > GY: w.put(x, y, z, 'airx'); inside.add((x, y, z))
                    else: w.put(x, y, z, 'qz_b')
                elif dd < R + .5:
                    ang = math.atan2(dz, dx); rib = abs(((ang / (2 * math.pi) * 16) % 1) - .5) > .45
                    ring = (y - GY) in (0, 1) or abs(dy - R * .5) < .5 or abs(dy - R * .8) < .5
                    if dy > R * .965: w.put(x, y, z, 'sea_lantern')
                    else: w.put(x, y, z, 'pris_d' if rib or ring else ('glass' if r.random() < .85 else 'glass_lb'))
    # terrace, colonnade and throne hall
    for x in range(C[0] - 14, C[0] + 15):
        for z in range(C[1] - 12, C[1] + 13):
            for y in range(GY + 1, GY + 3): w.put(x, y, z, 'qz_b' if abs(x - C[0]) == 14 or abs(z - C[1]) == 12 else 'qz')
    for k in range(-3, 4):                                                              # grand stair to the south
        for y in range(GY + 1, GY + 3):
            for z in range(C[1] + 13, C[1] + 13 + (GY + 3 - y)): w.put(C[0] + k, y, z, 'qz_c' if abs(k) == 3 else 'qz')
    HX0, HX1, HZ0, HZ1 = C[0] - 7, C[0] + 7, C[1] - 9, C[1] + 6
    for x in range(HX0, HX1 + 1):
        for z in range(HZ0, HZ1 + 1):
            edge = x in (HX0, HX1) or z in (HZ0, HZ1)
            for y in range(GY + 3, GY + 14):
                if edge:
                    if z == HZ1 and abs(x - C[0]) <= 2 and y < GY + 9: w.put(x, y, z, 'airx'); continue          # the doorway
                    w.put(x, y, z, 'qz_p' if (x - HX0) % 3 == 0 and z in (HZ0, HZ1) or (z - HZ0) % 3 == 0 and x in (HX0, HX1) else 'qz_b')
                    if y in (GY + 7, GY + 8, GY + 9) and not ((x - HX0) % 3 == 0 or (z - HZ0) % 3 == 0): w.put(x, y, z, 'glass_lb')
                else: w.put(x, y, z, 'airx')
            w.put(x, GY + 14, z, 'pris_d' if edge else 'pris_b')
            if not edge: w.put(x, GY + 3, z, 'carpet' if abs(x - C[0]) <= 1 else 'qz')
    for x in range(HX0 - 1, HX1 + 2):                                                    # gable roof in teal
        for z in range(HZ0 - 1, HZ1 + 2):
            h = 4 - abs(x - C[0]) * 4 // 8
            for y in range(GY + 15, GY + 15 + h): w.put(x, y, z, 'pris' if y == GY + 14 + h else 'pris_b')
    tx, tz = C[0], HZ0 + 2                                                               # the throne
    for dx in (-1, 0, 1):
        w.put(tx + dx, GY + 4, tz, 'gold_t'); w.put(tx + dx, GY + 4, tz - 1, 'qz_c')
    w.put(tx, GY + 5, tz - 1, 'gold_t'); w.put(tx, GY + 6, tz - 1, 'gold_t'); w.put(tx - 1, GY + 5, tz, 'qz_c'); w.put(tx + 1, GY + 5, tz, 'qz_c')
    for (x, z) in ((HX0 + 2, HZ0 + 2), (HX1 - 2, HZ0 + 2), (HX0 + 2, HZ1 - 2), (HX1 - 2, HZ1 - 2)):
        for y in range(GY + 4, GY + 13): w.put(x, y, z, 'qz_p')
        w.put(x, GY + 13, z, 'sea_lantern')
    w.put(tx - 4, GY + 4, tz + 1, 'lectern')
    # treasury vault behind the throne, sealed with an iron-barred window
    for x in range(C[0] - 3, C[0] + 4):
        for z in range(HZ0 - 5, HZ0 + 1):
            for y in range(GY + 3, GY + 8):
                edge = x in (C[0] - 3, C[0] + 3) or z in (HZ0 - 5, HZ0) or y in (GY + 3, GY + 7)
                w.put(x, y, z, 'pris_d' if edge else 'airx')
    w.put(C[0], GY + 4, HZ0, 'door_w'); w.put(C[0], GY + 5, HZ0, 'door_w')
    for (x, z) in ((C[0] - 2, HZ0 - 4), (C[0] + 2, HZ0 - 4), (C[0], HZ0 - 4)): w.chest(x, GY + 4, z, 'treasury')
    for (x, z) in ((C[0] - 2, HZ0 - 2), (C[0] + 2, HZ0 - 2)): w.put(x, GY + 4, z, 'gold_t')
    # palace gardens with a fountain either side of the terrace
    for sx in (-1, 1):
        fx, fz = C[0] + sx * 18, C[1] + 4
        for x in range(fx - 4, fx + 5):
            for z in range(fz - 6, fz + 7):
                if (x, GY + 1, z) not in inside: continue
                dd = math.hypot(x - fx, z - fz)
                if dd < 2.2: w.put(x, GY + 1, z, 'qz_c' if dd > 1.4 else 'water'); continue
                w.put(x, GY, z, 'grass' if r.random() < .85 else 'moss')
                if r.random() < .25: w.put(x, GY + 1, z, r.choice(['tall_grass', 'flower_p', 'flower_y', 'flower_r', 'azalea']))
        w.put(fx, GY + 2, fz, 'qz_p'); w.put(fx, GY + 3, fz, 'qz_c'); w.put(fx, GY + 4, fz, 'sea_lantern')
    # airlock to the south avenue
    for k in range(R - 2, R + 5):
        for s_ in range(-2, 3):
            for y in range(GY, GY + 6):
                x, z = C[0] + s_, C[1] + k
                if (x, y, z) in inside and k < R - 1: continue
                if y == GY: w.put(x, y, z, 'qz_b')
                elif abs(s_) == 2 or y == GY + 5: w.put(x, y, z, 'pris_d' if k % 3 == 0 else 'glass')
                else: w.put(x, y, z, 'airx'); inside.add((x, y, z))
    ez = C[1] + R + 5
    for s_ in range(-2, 3):
        for y in range(GY, GY + 6): w.put(C[0] + s_, y, ez, 'pris_d')
    w.put(C[0], GY + 1, ez, 'door_w'); w.put(C[0], GY + 2, ez, 'door_w'); w.put(C[0], GY + 4, ez, 'sea_lantern')
    # ---------------- the conduit obelisk before the palace gate
    ox, oz = C[0] + 9, C[1] + R + 9
    for y in range(GY, GY + 9):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): w.put(ox + dx, y, oz + dz, 'pris_d' if (dx, dz) != (0, 0) or y < GY + 8 else 'pris_d')
    sy = GY + 12
    for a in range(-2, 3):
        for b in range(-2, 3):
            if max(abs(a), abs(b)) == 2:
                w.put(ox + a, sy + b, oz, 'pris'); w.put(ox + a, sy, oz + b, 'pris_b'); w.put(ox, sy + a, oz + b, 'pris')
    w.put(ox, sy, oz, 'conduit')
    # ---------------- avenues: lamp posts, the four gates, a broken city wall
    for k in range(40, 68, 7):
        for (ax, az) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for sg in (-1, 1):
                x, z = C[0] + ax * k + az * sg * 5, C[1] + az * k + ax * sg * 5
                for y in range(GY, GY + 5): w.put(x, y, z, 'pris_d')
                w.put(x, GY + 5, z, 'sea_lantern')
    for (ax, az) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        gx, gz = C[0] + ax * 66, C[1] + az * 66
        for s_ in range(-7, 8):
            for y in range(GY, GY + 17):
                x, z = gx + az * s_, gz + ax * s_
                inner = abs(s_) <= 4 and (y - GY < 9 or math.hypot(s_, (y - GY - 9) * 1.1) < 4.6)
                if inner: continue
                if (ax, az) == (0, -1) and y > GY + 9 and s_ > 0: continue                  # the north gate half fallen
                w.put(x, y, z, 'qz_p' if abs(s_) in (5, 7) else marble())
        for s_ in range(-7, 8):
            w.put(gx + az * s_, GY + 17, gz + ax * s_, 'pris_d' if s_ % 2 else 'sea_lantern')
    for a in np.arange(0, 2 * math.pi, .008):                                              # the wall: broken stretches
        x, z = C[0] + math.cos(a) * 68, C[1] + math.sin(a) * 68
        if min(abs(x - C[0]), abs(z - C[1])) < 8: continue
        hgt = int(8 + 4 * math.sin(a * 7) + r.uniform(-1, 1)) if math.sin(a * 5 + 1) > -.4 else r.randint(0, 3)
        for y in range(GY, GY + hgt): w.put(x, y, z, marble() if y < GY + hgt - 1 else 'pris_d')
    # ---------------- districts: houses, towers, temples, the library
    taken = []
    def free(x, z, s):
        if d0(x, z) < 44 or d0(x, z) > 63: return False
        if min(abs(x - C[0]), abs(z - C[1])) < 7 + s: return False
        return all(abs(x - a) > s + b + 1 or abs(z - c) > s + b + 1 for a, c, b in taken)
    def ruin(y0, y1, frac):
        return lambda y: r.random() > frac * max(0, (y - y0) / max(1, y1 - y0)) ** 1.5
    def house(x0, z0, s, hgt):
        keep = ruin(GY, GY + hgt, r.uniform(.3, 1.2)); dome = r.random() < .5
        for x in range(x0 - s, x0 + s + 1):
            for z in range(z0 - s, z0 + s + 1):
                edge = abs(x - x0) == s or abs(z - z0) == s; corner = abs(x - x0) == s and abs(z - z0) == s
                w.put(x, GY, z, 'pris_b')
                for y in range(GY + 1, GY + hgt + 1):
                    if not edge: continue
                    if not keep(y): continue
                    win = (y - GY) % 4 in (2, 3) and not corner and (x + z) % 3 == 0
                    w.put(x, y, z, 'qz_p' if corner else 'water' if win else ('qz_c' if y == GY + hgt else wall()))
                if not edge and r.random() < .1: w.put(x, GY + 1, z, r.choice(['seagrass', 'pickle']))
        door = r.choice([(0, 1), (0, -1), (1, 0), (-1, 0)])
        for y in (GY + 1, GY + 2): w.put(x0 + door[0] * s, y, z0 + door[1] * s, 'water')
        if dome:
            for x in range(x0 - s, x0 + s + 1):
                for z in range(z0 - s, z0 + s + 1):
                    for k in range(0, s + 1):
                        dd = math.sqrt((x - x0) ** 2 + (z - z0) ** 2 + (k * 1.2) ** 2)
                        if s - .4 < dd < s + .7 and keep(GY + hgt + k + 3) and r.random() < .9: w.put(x, GY + hgt + 1 + k, z, 'pris_d' if r.random() < .3 else 'pris')
        else:
            for x in range(x0 - s, x0 + s + 1):
                for z in range(z0 - s, z0 + s + 1):
                    if r.random() < .7: w.put(x, GY + hgt + 1, z, 'pris_d')
        if r.random() < .7: w.chest(x0 - s + 1, GY + 1, z0 - s + 1, 'house')
    def tower(x0, z0, R_, hgt, lair):
        keep = ruin(GY + hgt // 2, GY + hgt, .9)
        for x in range(x0 - R_ - 1, x0 + R_ + 2):
            for z in range(z0 - R_ - 1, z0 + R_ + 2):
                dd = math.hypot(x - x0, z - z0)
                for y in range(GY, GY + hgt):
                    if R_ - .5 < dd < R_ + .6 and keep(y):
                        w.put(x, y, z, 'water' if (y - GY) % 6 in (3, 4) and (x + z) % 4 == 0 else ('pris_d' if (y - GY) % 6 == 0 else wall()))
                    elif dd < R_ - .5 and (y - GY) % 6 == 0 and keep(y) and r.random() < .85: w.put(x, y, z, 'pris_b')
        if lair:
            w.put(x0, GY + 1, z0, 'spawner'); w.spawns.append((x0, GY + 1, z0, 'minecraft:drowned')); w.chest(x0 + 1, GY + 7, z0, 'tower')
    def temple(x0, z0, ax):
        for x in range(x0 - 6, x0 + 7):
            for z in range(z0 - 9, z0 + 10):
                for y in range(GY, GY + 2): w.put(x, y, z, 'qz_b')
        for x in range(x0 - 6, x0 + 7, 3):
            for z in range(z0 - 9, z0 + 10, 3):
                if abs(x - x0) in (6,) or abs(z - z0) == 9:
                    top = GY + 2 + (10 if r.random() < .75 else r.randint(2, 7))
                    for y in range(GY + 2, top): w.put(x, y, z, 'qz_p')
                    if top == GY + 12: w.put(x, top, z, 'qz_c')
        for x in range(x0 - 6, x0 + 7):                                                       # what's left of the entablature
            for z in range(z0 - 9, z0 + 10):
                if (abs(x - x0) == 6 or abs(z - z0) == 9) and r.random() < .55: w.put(x, GY + 13, z, 'qz_b')
        w.put(x0, GY + 2, z0, 'qz_c'); w.put(x0, GY + 3, z0, 'gold_t'); w.chest(x0, GY + 2, z0 + 1, 'temple')
        for y in range(GY + 4, GY + 8): w.put(x0, y, z0, 'qz_p' if y < GY + 7 else 'sea_lantern')
    def library(x0, z0):
        s = 8
        for x in range(x0 - s, x0 + s + 1):
            for z in range(z0 - s + 2, z0 + s - 1):
                edge = abs(x - x0) == s or abs(z - z0) == s - 2
                w.put(x, GY, z, 'qz_b')
                for y in range(GY + 1, GY + 10):
                    if edge: w.put(x, y, z, 'water' if (y - GY) in (4, 5, 6) and x % 2 == 0 else marble())
                    elif abs(x - x0) % 3 == 0 and abs(z - z0) > 1 and y < GY + 5: w.put(x, y, z, 'bookshelf2')
                if r.random() < .6: w.put(x, GY + 10, z, 'pris_d')
        for (x, z) in ((x0 - 4, z0), (x0 + 4, z0), (x0, z0 + 3)): w.chest(x, GY + 1, z, 'library')
        w.put(x0, GY + 1, z0, 'lectern')
    # ---------------- ancient works: canal ring, bridges, obelisks, amphitheater, step pyramid, guardian statues
    for x in range(X):
        for z in range(Z):
            d = d0(x, z)
            if 38.6 < d < 42.4:
                av = min(abs(x - C[0]), abs(z - C[1])) < 5
                if 39.4 < d < 41.6:
                    for y in range(GY - 2, GY + 1): w.put(x, y, z, 'water' if y > GY - 2 else 'pris_d')
                else:
                    for y in range(GY - 2, GY + 2): w.put(x, y, z, 'qz_b' if y < GY + 1 else 'qz_c')
                if av:                                                                   # arched bridge over the canal
                    w.put(x, GY + 1, z, 'qz_b')
                    if abs(min(abs(x - C[0]), abs(z - C[1]))) >= 4: w.put(x, GY + 2, z, 'qz_p')
    for k in range(4):                                                                     # obelisks on the four diagonals
        a = math.pi / 4 + k * math.pi / 2; ox_, oz_ = int(C[0] + math.cos(a) * 36), int(C[1] + math.sin(a) * 36)
        for y in range(GY, GY + 20):
            s_ = 2 if y < GY + 2 else 1 if y < GY + 17 else 0
            for dx in range(-s_, s_ + 1):
                for dz in range(-s_, s_ + 1): w.put(ox_ + dx, y, oz_ + dz, 'qz_c' if y < GY + 2 else ('pris_d' if (y - GY) % 5 == 0 else 'qz'))
        w.put(ox_, GY + 20, oz_, 'gold_t')
    def amphitheater(ax, az, face):
        for x in range(ax - 16, ax + 17):
            for z in range(az - 16, az + 17):
                dd = math.hypot(x - ax, z - az); ang = math.atan2(z - az, x - ax)
                if dd > 16.5: continue
                front = math.cos(ang - face) > -.15
                if not front:
                    if dd < 7: w.put(x, GY, z, 'qz_b' if (x + z) % 2 else 'qz')                # the stage
                    continue
                if dd < 6.5: w.put(x, GY, z, 'qz'); continue                                     # the orchestra floor
                row = int((dd - 6.5) / 1.5)
                for y in range(GY, GY + row + 1):
                    if y == GY + row and r.random() < .08: continue                              # missing stones
                    w.put(x, y, z, 'qz_b' if y == GY + row else 'pris_b')
        for k in range(-3, 4):                                                                    # columns behind the stage
            x, z = ax - math.cos(face) * 7 + math.sin(face) * k * 2.2, az - math.sin(face) * 7 - math.cos(face) * k * 2.2
            top = GY + (9 if r.random() < .7 else r.randint(3, 6))
            for y in range(GY + 1, top): w.put(x, y, z, 'qz_p')
            if top == GY + 9: w.put(x, top, z, 'qz_c')
        w.chest(int(ax - math.cos(face) * 4), GY + 1, int(az - math.sin(face) * 4), 'temple')
    def ziggurat(zx, zz):
        for lvl in range(6):
            s_ = 10 - lvl * 2 + (0 if lvl < 5 else 1)
            for x in range(zx - s_, zx + s_ + 1):
                for z in range(zz - s_, zz + s_ + 1):
                    for y in range(GY + lvl * 3, GY + lvl * 3 + 3):
                        edge = max(abs(x - zx), abs(z - zz)) == s_
                        w.put(x, y, z, ('qz_c' if y == GY + lvl * 3 + 2 else 'pris_b') if edge else 'pris')
            for y in range(GY + lvl * 3, GY + lvl * 3 + 3):                                      # the stair up the north face
                for dx in (-1, 0, 1): w.put(zx + dx, y, zz - s_ - 1 + (y - GY - lvl * 3) * 0, 'qz_b' if y - GY - lvl * 3 < 3 else None)
        for y in range(GY + 1, GY + 18):
            for dx in (-1, 0, 1):
                k = y - GY; zz_ = zz - 11 + k * 2 // 3
                if zz_ < zz - 1: w.put(zx + dx, y, zz_, 'qz_b')
        top = GY + 18                                                                              # the shrine on top
        for (x, z) in ((zx - 1, zz - 1), (zx + 1, zz - 1), (zx - 1, zz + 1), (zx + 1, zz + 1)):
            for y in range(top, top + 4): w.put(x, y, z, 'qz_p')
        for x in range(zx - 1, zx + 2):
            for z in range(zz - 1, zz + 2): w.put(x, top + 4, z, 'pris_d')
        w.put(zx, top + 5, zz, 'sea_lantern'); w.chest(zx, top, zz, 'temple')
    def statue(sx, sz, face, broken=False):
        fx, fz = math.cos(face), math.sin(face); px, pz = -fz, fx
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for y in range(GY, GY + 3): w.put(sx + dx, y, sz + dz, 'qz_c' if y == GY + 2 else 'qz_b')
        def P(a, b, h, blk):
            w.put(sx + px * a + fx * b, GY + 3 + h, sz + pz * a + fz * b, blk)
        for h in range(0, 6):
            P(-1, 0, h, 'pris'); P(1, 0, h, 'pris')                                                   # legs and robe
            if h < 3: P(0, 0, h, 'pris')
        for h in range(6, 11):
            for a in (-1, 0, 1):
                for b in (0, 1) if h < 10 else (0,): P(a, b * 0, h, 'pris_b' if h != 9 else 'gold_t')
        for h in range(7, 11): P(-2, 0, h, 'pris'); P(2, 0, h, 'pris')                              # arms
        if not broken:
            for a in (-1, 0, 1):
                for h in (11, 12, 13): P(a, 0, h, 'calcite' if h < 13 or a == 0 else 'calcite')
            for h in range(4, 17): P(3, 1, h, 'pris_d')                                                # the trident
            for a in (2, 3, 4): P(a, 1, 17, 'gold_t'); P(a, 1, 18, 'gold_t' if a != 3 else 'gold_t')
            P(3, 1, 19, 'gold_t')
        else:
            for k in range(5): w.put(sx + fx * (4 + k), GY + 1, sz + fz * (4 + k) + (k % 2), 'calcite' if k < 2 else 'pris_b')
    # place the landmark buildings, then fill the districts
    amphitheater(C[0] - 26, C[1] - 46, math.radians(240) + math.pi); taken.append((C[0] - 26, C[1] - 46, 17))
    ziggurat(C[0] - 23, C[1] + 47); taken.append((C[0] - 23, C[1] + 47, 12))
    for (ax_, az_) in ((0, 1), (1, 0), (0, -1), (-1, 0)):
        for sg in (-1, 1):
            gx_, gz_ = C[0] + ax_ * 60 + az_ * sg * 10, C[1] + az_ * 60 + ax_ * sg * 10
            statue(int(gx_), int(gz_), math.atan2(-az_, -ax_), broken=(ax_, az_, sg) == (-1, 0, 1))
            taken.append((int(gx_), int(gz_), 4))
    library(C[0] + 47, C[1] - 30); taken.append((C[0] + 47, C[1] - 30, 8))
    temple(C[0] - 46, C[1] + 34, 0); taken.append((C[0] - 46, C[1] + 34, 9))
    temple(C[0] + 40, C[1] + 44, 1); taken.append((C[0] + 40, C[1] + 44, 9))
    lairs = 0
    for _ in range(2600):
        x, z = r.randint(10, X - 11), r.randint(10, Z - 11)
        if r.random() < .14:
            if free(x, z, 4):
                tower(x, z, r.randint(3, 4), r.randint(16, 28), lairs < 3); lairs += 1; taken.append((x, z, 5))
        else:
            s = r.randint(3, 5)
            if free(x, z, s): house(x, z, s, r.randint(5, 10)); taken.append((x, z, s))
    # ---------------- the aqueduct: arches sweeping across the western quarter
    for t in np.arange(0, 1, .004):
        a = math.pi * (.84 + .32 * t); x, z = C[0] + math.cos(a) * 52, C[1] + math.sin(a) * 52
        if min(abs(x - C[0]), abs(z - C[1])) < 6 and False: continue
        L = t * 80; ph = (L % 8) / 8
        if 0.42 < t < 0.5: continue                                                            # a collapsed span
        for y in range(GY, GY + 15):
            under = y < GY + 10 and abs(math.cos(ph * math.pi)) < .85 and math.sqrt(max(0, 1 - (math.cos(ph * math.pi)) ** 2)) * 6 > (y - GY) - 4
            if under and y > GY + 1: continue
            w.put(x, y, z, 'pris_b' if y < GY + 13 else 'pris_d')
        w.put(x, GY + 15, z, 'water')
    # ---------------- life: kelp in the yards, coral on the roofs, sea creatures
    for _ in range(420):
        x, z = r.uniform(2, X - 3), r.uniform(2, Z - 3)
        if d0(x, z) < R + 2 or (d0(x, z) < 66 and r.random() < .85): continue
        y = GY
        while w.get(x, y, z) and y < Y - 2: y += 1
        if y > GY + 2: continue
        if r.random() < (.35 if d0(x, z) > 66 else .1):
            hgt = r.randint(6, 20)
            for k in range(hgt - 1):
                if w.get(x, y + k, z): break
                w.put(x, y + k, z, 'kelp')
            else: w.put(x, y + hgt - 1, z, 'kelp_top')
        else: w.put(x, y, z, 'seagrass' if r.random() < .85 else 'pickle')
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['pris_b'], ID['pris'], ID['pris_d'], ID['qz_b'], ID['calcite']]))
    for k in range(len(xs)):
        x, y, z = xs[k], ys[k], zs[k]
        if (x, y + 1, z) in inside or y > Y - 2 or w.g[x, y + 1, z] != 0: continue
        if y > GY + 4 and r.random() < .05: w.put(x, y + 1, z, r.choice(['c_tube', 'c_brain', 'c_horn', 'c_bubble', 'f_tube', 'f_brain', 'f_horn', 'pickle']))
    for _ in range(10): w.spawns.append((r.randint(20, 130), GY + r.randint(4, 14), r.randint(20, 130), r.choice(['glow_squid', 'tropical_fish', 'tropical_fish'])))
    for _ in range(3):
        a = r.uniform(0, 6.28); w.spawns.append((int(C[0] + math.cos(a) * 18), GY + 3, int(C[1] + math.sin(a) * 18), 'axolotl'))
    # inside the dome: nothing that holds water (it would flood the palace)
    g = w.g; I = ID
    for (x, y, z) in list(inside):
        n = g[x, y, z]
        if n == I['chest']: g[x, y, z] = I['lbarrel']
        elif n in (I['lantern'], ): g[x, y, z] = I['sea_lantern']
    for p in list(w.chests):
        if (p[0], p[1], p[2]) in inside: g[p[0], p[1], p[2]] = I['lbarrel']
    w.inside = inside
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('city.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('city_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), len(w.chests), len(w.spawns))
