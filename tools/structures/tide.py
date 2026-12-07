"""A Tide Village of Vel'Mara: glass domes on the deep-sea floor holding a little coral-coloured town in air.
Doors in the glass are the airlocks (water cannot pass a door); a conduit shrine outside lets you breathe around the city."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World

ROOF = ['t_cyan', 't_lblue', 't_pink', 't_white']

def generate(seed=21):
    X, Y, Z = 100, 30, 100
    w = World(X, Y, Z, seed); r = w.rnd; GY = 3
    w.air = set()
    for x in range(X):
        for z in range(Z):
            h = GY + int(round(.8 * math.sin(x * .13) * math.cos(z * .11) + .4 * math.sin(x * .41 + z * .3)))
            for y in range(0, h): w.put(x, y, z, 'sand' if y >= h - 2 else 'gravel')
            w.put(x, h, z, 'sand' if r.random() < .85 else 'gravel')
    def floor_y(x, z): return GY
    domes = []
    def dome(cx, cz, R, ribs=12):
        """Glass dome: dark prismarine ribs and rings, clear glass between, sea lantern crown. Air inside."""
        domes.append((cx, cz, R))
        for x in range(int(cx - R - 1), int(cx + R + 2)):
            for z in range(int(cz - R - 1), int(cz + R + 2)):
                for y in range(GY, GY + int(R * .9) + 3):
                    dx, dz, dy = x - cx, z - cz, (y - GY) / .9
                    d = math.sqrt(dx * dx + dz * dz + dy * dy)
                    if d < R - .6:
                        if y > GY: w.put(x, y, z, 'airx')
                        else: w.put(x, y, z, 'ssand')                      # the floor
                        for yy in range(0, GY): w.put(x, yy, z, 'sand')
                    elif d < R + .5:
                        ang = math.atan2(dz, dx); rib = abs(((ang / (2 * math.pi) * ribs) % 1) - .5) > .44
                        ring = (y - GY) in (0, 1) or abs(dy - R * .55) < .5 or dy > R * .86
                        if y == GY: w.put(x, y, z, 'pris_d')
                        elif dy > R * .975: w.put(x, y, z, "sea_lantern")
                        else: w.put(x, y, z, 'pris_d' if rib or ring else ('glass' if r.random() < .8 else 'glass_lb'))
    def tunnel(a, b):
        """A glass tube on a prismarine floor, 3 wide and 3 tall inside."""
        (ax, az), (bx, bz) = a, b; L = math.hypot(bx - ax, bz - az); ux, uz = (bx - ax) / L, (bz - az) / L
        for k in np.arange(0, L, .4):
            x0, z0 = ax + ux * k, az + uz * k
            for s in np.arange(-2.5, 2.6, .5):
                x, z = x0 - uz * s, z0 + ux * s
                for y in range(GY, GY + 5):
                    if any(math.hypot(x - cx, z - cz) < R - 1 and (y - GY) < R * .8 for cx, cz, R in domes): continue
                    edge = abs(s) > 1.6 or y == GY + 4
                    if y == GY: w.put(x, y, z, 'pris_b')
                    elif edge: w.put(x, y, z, 'pris_d' if int(k) % 6 == 0 or y == GY + 1 and abs(s) > 1.6 else 'glass')
                    else: w.put(x, y, z, 'airx')
    def house(hx, hz, face, roof, kind, table='house'):
        """Round coral house: prismarine brick drum, terracotta dome roof, door toward the plaza."""
        Rr = 2.6
        for x in range(hx - 4, hx + 5):
            for z in range(hz - 4, hz + 5):
                d = math.hypot(x - hx, z - hz)
                for y in range(GY + 1, GY + 9):
                    dy = y - (GY + 5)
                    if y <= GY + 5:
                        if Rr - .5 < d < Rr + .6: w.put(x, y, z, 'pris_b' if y not in (GY + 3,) or r.random() < .5 else 'glass')
                        elif d <= Rr - .5: w.put(x, y, z, 'airx')
                    else:
                        dd = math.sqrt(d * d + (dy * 1.3) ** 2)
                        if dd < Rr + .9: w.put(x, y, z, roof if dd > Rr - .4 else 'airx')
                if d < Rr + .6: w.put(x, GY, z, 'pris')
        fx, fz = face; dx_, dz_ = int(round(fx * 3)), int(round(fz * 3))
        w.put(hx + dx_, GY + 1, hz + dz_, 'door_w'); w.put(hx + dx_, GY + 2, hz + dz_, 'door_w')
        w.put(hx + dx_, GY + 4, hz + dz_, 'sea_lantern')
        w.put(hx + int(round(fx * 3.4)), GY + 1, hz + int(round(fz * 3.4)), 'airx')
        bx, bz = hx - int(round(fx * 1.6)), hz - int(round(fz * 1.6))
        w.chest(bx, GY + 1, bz, table)
        w.put(hx - int(round(fz * 1.6)), GY + 1, hz + int(round(fx * 1.6)), {'fisher': 'barrel', 'library': 'lectern', 'map': 'cartography', 'temple': 'brewing'}.get(kind, 'barrel'))
        w.put(hx + int(round(fz * 1.6)), GY + 1, hz - int(round(fx * 1.6)), 'pot')
        w.put(hx, GY + 7, hz, 'lantern')
        w.spawns.append((hx + int(round(fx * 5)), GY + 1, hz + int(round(fz * 5)), 'villager_' + kind))
    # ---------------- the main dome and its town
    C = (50, 50); R = 21
    dome(*C, R)
    dome(20, 78, 10); dome(80, 22, 9)
    tunnel((C[0] - 14, C[1] + 14), (27, 71)); tunnel((C[0] + 14, C[1] - 14), (74, 28))
    # airlock: a short tunnel out to the east ending in a door
    for k in range(R - 2, R + 5):
        for s in range(-2, 3):
            for y in range(GY, GY + 5):
                x, z = C[0] + k, C[1] + s
                if y == GY: w.put(x, y, z, 'pris_b')
                elif abs(s) == 2 or y == GY + 4: w.put(x, y, z, 'pris_d' if k % 3 == 0 else 'glass')
                else: w.put(x, y, z, 'airx')
    ex_ = C[0] + R + 5
    for s in range(-2, 3):
        for y in range(GY, GY + 5): w.put(ex_, y, C[1] + s, 'pris_d')
    w.put(ex_, GY + 1, C[1], 'door_w'); w.put(ex_, GY + 2, C[1], 'door_w'); w.put(ex_ + 1, GY + 4, C[1], 'sea_lantern')
    w.put(ex_, GY + 4, C[1] - 1, 'sea_lantern'); w.put(ex_, GY + 4, C[1] + 1, 'sea_lantern')
    for k in range(1, 9): 
        for s in (-1, 0, 1): w.put(ex_ + k, GY, C[1] + s, 'pris_b' if (k + s) % 3 else 'sea_lantern')     # a lit path out to the shrine
    # plaza: a ring of sea lanterns in the floor, garden channels, the tower in the middle
    for x in range(C[0] - R, C[0] + R + 1):
        for z in range(C[1] - R, C[1] + R + 1):
            d = math.hypot(x - C[0], z - C[1])
            if d > R - 1.5: continue
            if 7.5 < d < 8.5: w.put(x, GY, z, 'sea_lantern' if (x + z) % 4 == 0 else 'pris_b')
            elif 15.5 < d < 17.2 and r.random() < .9:
                ang = math.atan2(z - C[1], x - C[0])
                if abs(math.sin(ang * 3)) > .25: w.put(x, GY, z, 'water' if 16 < d < 16.8 else 'moss')       # channels with gardens
            elif d < 7.5: w.put(x, GY, z, 'ssand' if (x * 3 + z) % 5 else 'pris')
    for _ in range(140):                                                       # garden planting along the channels
        a = r.uniform(0, 2 * math.pi); d = r.uniform(14.5, 18.5); x, z = C[0] + math.cos(a) * d, C[1] + math.sin(a) * d
        if w.get(x, GY, z) in (ID['moss'], ID['ssand']) and w.get(x, GY + 1, z) == ID['airx']:
            w.put(x, GY, z, 'moss'); w.put(x, GY + 1, z, r.choice(['tall_grass', 'fern', 'flower_p', 'flower_y', 'flower_r', 'leaf_az', 'leaf_az']))
    # tower: up to the dome's crown, a lamp room at the top
    TH = GY + 16
    for y in range(GY + 1, TH + 1):
        for x in range(C[0] - 3, C[0] + 4):
            for z in range(C[1] - 3, C[1] + 4):
                d = math.hypot(x - C[0], z - C[1])
                if 2 < d < 3.4: w.put(x, y, z, ('glass' if y % 5 == 2 and abs(x - C[0]) < 1 or abs(z - C[1]) < 1 and y % 5 == 2 else 'pris_b' if y < TH - 3 else 'glass') if y != TH - 4 else 'pris_d')
                elif d <= 2: w.put(x, y, z, 'airx')
    for y in range(GY + 1, TH - 1): w.put(C[0], y, C[1] + 2, 'ladder')
    for x in range(C[0] - 3, C[0] + 4):
        for z in range(C[1] - 3, C[1] + 4):
            if math.hypot(x - C[0], z - C[1]) < 3.4: w.put(x, TH + 1, z, 'pris_d'); w.put(x, TH - 4, z, 'pris_d' if (x, z) != (C[0], C[1] + 2) else 'ladder')
    w.put(C[0], TH, C[1], 'sea_lantern')
    w.put(C[0] - 1, TH - 3, C[1] - 1, 'lectern'); w.chest(C[0] + 1, TH - 3, C[1] - 1, 'tower')
    w.put(C[0] + 2, GY + 1, C[1], 'door_w'); w.put(C[0] + 2, GY + 2, C[1], 'door_w')
    # houses around the plaza
    for i in range(7):
        a = i / 7 * 2 * math.pi + .3; hx, hz = int(round(C[0] + math.cos(a) * 11.5)), int(round(C[1] + math.sin(a) * 11.5))
        house(hx, hz, (-math.cos(a), -math.sin(a)), ROOF[i % 4], ['fisher', 'library', 'map', 'temple', 'fisher', 'map', 'library'][i])
    # hanging lanterns from the dome's ribs
    for i in range(10):
        a = i / 10 * 2 * math.pi; d = 15
        x, z = C[0] + math.cos(a) * d, C[1] + math.sin(a) * d
        top = GY + int(math.sqrt(max(0, (R - .6) ** 2 - d * d)) * .9)
        for y in range(top - 2, top + 1): w.put(x, y, z, 'chain')
        w.put(x, top - 3, z, 'lantern')
    # garden dome: an orchard under glass; market dome: stalls
    gx, gz = 20, 78
    for x in range(gx - 9, gx + 10):
        for z in range(gz - 9, gz + 10):
            d = math.hypot(x - gx, z - gz)
            if d < 8.5: w.put(x, GY, z, 'grass' if r.random() < .8 else 'moss')
            if d < 7.5 and r.random() < .3: w.put(x, GY + 1, z, r.choice(['tall_grass', 'flower_p', 'flower_y', 'fern']))
    for (tx, tz) in ((gx - 3, gz - 2), (gx + 3, gz + 2), (gx, gz + 4)):
        for y in range(GY + 1, GY + 5): w.put(tx, y, tz, 'log_do')
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                for dy in range(0, 3):
                    if dx * dx + dz * dz + (dy - 1) ** 2 * 1.5 < 6 and w.get(tx + dx, GY + 4 + dy, tz + dz) == ID['airx']: w.put(tx + dx, GY + 4 + dy, tz + dz, 'leaf_fl' if r.random() < .3 else 'leaf_oak')
    w.put(gx, GY, gz, 'water'); w.chest(gx + 5, GY + 1, gz - 3, 'garden')
    mx, mz = 80, 22
    for i in range(4):
        a = i / 4 * 2 * math.pi + .4; sx, sz = int(mx + math.cos(a) * 5), int(mz + math.sin(a) * 5)
        w.put(sx, GY + 1, sz, 'barrel'); w.put(sx, GY + 2, sz, 'fence'); w.put(sx, GY + 3, sz, ROOF[i])
        w.put(sx + 1, GY + 3, sz, ROOF[i]); w.put(sx - 1, GY + 3, sz, ROOF[i])
    w.chest(mx, GY + 1, mz, 'market'); w.put(mx, GY + 1, mz + 1, 'lantern')
    w.spawns.append((mx + 2, GY + 1, mz, 'villager_map')); w.spawns.append((mx - 2, GY + 1, mz + 1, 'villager_fisher'))
    # ---------------- outside: the conduit shrine, a reef, kelp forests
    sx, sy, sz = C[0] + R + 13, GY + 4, C[1]
    for y in range(GY + 1, sy - 1):
        for dx in range(-1, 2):
            for dz in range(-1, 2): w.put(sx + dx, y, sz + dz, 'pris_b')
    for a in range(-2, 3):                                                     # the conduit's three frame rings
        for b in range(-2, 3):
            if max(abs(a), abs(b)) == 2:
                w.put(sx + a, sy + b, sz, 'pris'); w.put(sx + a, sy, sz + b, 'pris_b'); w.put(sx, sy + a, sz + b, 'pris')
    w.put(sx, sy, sz, 'conduit')
    for _ in range(46):                                                       # coral reef clusters
        while True:
            x, z = r.uniform(2, X - 3), r.uniform(2, Z - 3)
            if all(math.hypot(x - cx, z - cz) > Rr + 3 for cx, cz, Rr in domes) and math.hypot(x - sx, z - sz) > 4: break
        c = r.choice(['c_tube', 'c_brain', 'c_bubble', 'c_fire', 'c_horn'])
        for _ in range(r.randint(3, 9)):
            x2, z2 = x + r.uniform(-2, 2), z + r.uniform(-2, 2); y = GY + 1
            while w.get(x2, y, z2): y += 1
            if y < GY + 4: w.put(x2, y, z2, c)
            if r.random() < .5: w.put(x2, y + 1, z2, r.choice(['f_tube', 'f_brain', 'f_horn', 'pickle']))
    for _ in range(420):                                                      # seagrass and kelp on the open sand
        x, z = r.uniform(1, X - 2), r.uniform(1, Z - 2)
        if any(math.hypot(x - cx, z - cz) < Rr + 1.5 for cx, cz, Rr in domes): continue
        y = GY + 1
        while w.get(x, y, z): y += 1
        if y > GY + 3: continue
        if r.random() < .25:
            hgt = r.randint(6, 18)
            for k in range(hgt - 1): w.put(x, y + k, z, 'kelp')
            w.put(x, y + hgt - 1, z, 'kelp_top')
        else: w.put(x, y, z, 'seagrass')
    # nothing that can hold water may stand inside the domes: placed into the sea it would come out waterlogged and flood them
    g = w.g; I = ID
    g[g == I['chest']] = I['lbarrel']; g[g == I['lantern']] = I['sea_lantern']; g[g == I['chain']] = I['airx']; g[g == I['fence']] = I['log_do']
    g[g == I['leaf_az']] = I['azalea']
    for k in ('leaf_oak', 'leaf_fl'):
        m = g == I[k]; g[m] = I['moss']
    xs, ys, zs = np.nonzero(g == I['moss'])
    for k in range(len(xs)):
        if ys[k] > GY + 2 and g[xs[k], ys[k] + 1, zs[k]] == I['airx'] and r.random() < .6: g[xs[k], ys[k] + 1, zs[k]] = I['petals']
    xs, ys, zs = np.nonzero(g == I['ladder'])
    for k in range(len(xs)):
        g[xs[k], ys[k], zs[k]] = I['twist_top'] if g[xs[k], ys[k] + 1, zs[k]] != I['ladder'] else I['twist']
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('tide.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('tide_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), len(w.chests), w.spawns)
