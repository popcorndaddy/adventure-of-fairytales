"""Feywood tree: a giant twisted tree with three houses, spiral stairs, rope bridges, hanging lanterns, a pond."""
import numpy as np, math, random
from blocks import ID

def generate(seed=7):
    rnd = random.Random(seed); rs = np.random.default_rng(seed)
    X, Y, Z = 72, 100, 72
    g = np.zeros((X, Y, Z), np.uint8)
    cx, cz = 34, 36
    def put(x, y, z, b, over=True):
        x, y, z = int(round(x)), int(round(y)), int(round(z))
        if 0 <= x < X and 0 <= y < Y and 0 <= z < Z and (over or g[x, y, z] == 0):
            g[x, y, z] = ID[b]
    def get(x, y, z):
        return g[x, y, z] if 0 <= x < X and 0 <= y < Y and 0 <= z < Z else 0

    # ---- ground: a gentle mound with a pond on the south-east
    gy = np.zeros((X, Z), int)
    for x in range(X):
        for z in range(Z):
            d = math.hypot(x - cx, z - cz)
            h = 5 + max(0, 3 - d / 9) + 0.8 * math.sin(x / 5.0) * math.cos(z / 6.0)
            gy[x, z] = int(h)
    px, pz = cx + 15, cz + 14                     # pond
    def d_isl(x, z): return math.hypot(x - cx, z - cz) + 2.5 * math.sin(math.atan2(z - cz, x - cx) * 3)
    for x in range(X):
        for z in range(Z):
            pond = ((x - px) / 9.5) ** 2 + ((z - pz) / 7.0) ** 2 < 1
            top = gy[x, z]
            if d_isl(x, z) > 33: continue
            for y in range(top + 1):
                g[x, y, z] = ID['dirt'] if y < top else ID['grass']
            if pond:
                for y in range(top - 2, top + 1): g[x, y, z] = ID['water']
                g[x, top - 3, z] = ID['dirt']
                if rnd.random() < 0.09: g[x, top + 1, z] = ID['lily']
    # stone edging and moss around the pond
    for x in range(X):
        for z in range(Z):
            e = ((x - px) / 9.5) ** 2 + ((z - pz) / 7.0) ** 2
            if 1 <= e < 1.35 and rnd.random() < 0.55 and g[x, gy[x, z], z]: g[x, gy[x, z], z] = ID['stone' if rnd.random() < .5 else 'moss']

    # ---- trunk: thick, flaring at the base, leaning and twisting as it rises
    base = 9; top = 66
    def centre(y):
        t = (y - base) / (top - base)
        return cx + 2.2 * math.sin(t * 2.4) , cz + 1.6 * math.sin(t * 1.7 + 1)
    for y in range(base - 2, top + 1):
        t = (y - base) / (top - base)
        r = 5.6 - 2.9 * t + (2.8 * max(0, 1 - (y - base) / 6) ** 2)
        ox, oz = centre(y)
        for x in range(int(ox - r - 2), int(ox + r + 3)):
            for z in range(int(oz - r - 2), int(oz + r + 3)):
                a = math.atan2(z - oz, x - ox)
                rr = r + 0.7 * math.sin(a * 5 + y * 0.35)          # fluted bark ridges that spiral
                d = math.hypot(x - ox, z - oz)
                if d <= rr:
                    edge = d > rr - 1.4
                    b = 'log_do' if (int(a * 3 + y * 0.4) % 3) else 'log_sp'
                    if edge and z < oz and y < base + 14 and rnd.random() < 0.35: b = 'wood_moss'
                    put(x, y, z, b)

    for _ in range(500):
        y = rnd.randint(base, top - 6); ox, oz = centre(y)
        a = rnd.uniform(3.4, 6.0); r = 6.5 - 2.9 * (y - base) / (top - base)
        x, z = ox + math.cos(a) * r, oz + math.sin(a) * r
        if get(int(round(x)), y, int(round(z))) == 0 and rnd.random() < 0.5: put(x, y, z, 'lichen', over=False)
    # ---- roots: buttresses that arch out and dive into the ground
    for i in range(9):
        a = i * 2 * math.pi / 9 + rnd.uniform(-.2, .2)
        L = rnd.uniform(9, 15); sx, sz = centre(base)
        for s in np.linspace(0, 1, 60):
            d = 4.5 + s * L
            x = sx + math.cos(a + s * 0.5) * d; z = sz + math.sin(a + s * 0.5) * d
            yy = base + 2.5 * (1 - s) ** 1.4 - 3.5 * s ** 2 + 2.2 * math.sin(s * math.pi)
            th = 1.8 * (1 - s) + 0.6
            for dx in range(-2, 3):
                for dy in range(-2, 3):
                    for dz in range(-2, 3):
                        if dx * dx + dy * dy + dz * dz <= th * th:
                            put(x + dx, yy + dy, z + dz, 'log_do' if rnd.random() < .7 else 'wood_moss', over=False)

    # ---- branches and canopy
    blobs = []
    for i, (a, y0, L, rise) in enumerate([(0.3, 49, 15, 9), (1.6, 53, 14, 10), (2.9, 47, 16, 8), (4.2, 52, 15, 10), (5.3, 57, 11, 10), (1.0, 60, 8, 9)]):
        bx, bz = centre(y0)
        pts = []
        for s in np.linspace(0, 1, 50):
            x = bx + math.cos(a) * L * s; z = bz + math.sin(a) * L * s
            y = y0 + rise * (s ** 0.8)
            th = 2.4 * (1 - s) + 0.8
            for dx in range(-3, 4):
                for dy in range(-3, 4):
                    for dz in range(-3, 4):
                        if dx * dx + dy * dy + dz * dz <= th * th: put(x + dx, y + dy, z + dz, 'log_do' if i % 2 else 'log_sp', over=False)
            pts.append((x, y, z))
        blobs.append(pts[-1]); blobs.append(pts[30])
    tx, tz = centre(top); blobs.append((tx, top + 8, tz))
    leaves = ['leaf_oak', 'leaf_jg', 'leaf_az', 'leaf_oak', 'leaf_jg']
    for (bx, by, bz) in blobs:
        R = rnd.uniform(7, 9.5); ry = R * 0.58
        for x in range(int(bx - R - 2), int(bx + R + 3)):
            for y in range(int(by - ry - 2), int(by + ry + 3)):
                for z in range(int(bz - R - 2), int(bz + R + 3)):
                    n = 0.9 * math.sin(x * 0.55) * math.cos(z * 0.5) + 0.7 * math.sin(y * 0.8 + x * 0.3)
                    q = ((x - bx) / R) ** 2 + ((y - by) / ry) ** 2 + ((z - bz) / R) ** 2
                    if q < 1 + 0.18 * n and not (y < by - ry * 0.35 and q > 0.55):   # flatter, lumpy underside
                        b = leaves[(x * 7 + y * 3 + z * 5) % 5] if rnd.random() < .86 else 'leaf_fl'
                        put(x, y, z, b, over=False)
    # vines and glow lichen hanging from the canopy underside
    for x in range(X):
        for z in range(Z):
            for y in range(Y - 1, 30, -1):
                if get(x, y, z) in (ID['leaf_oak'], ID['leaf_jg'], ID['leaf_az'], ID['leaf_fl']) and get(x, y - 1, z) == 0:
                    if rnd.random() < 0.06:
                        for k in range(rnd.randint(2, 6)):
                            if get(x, y - 1 - k, z) != 0: break
                            put(x, y - 1 - k, z, 'vine')
                    break

    # ---- houses on decks around the trunk
    houses = [(-0.6, 15, 4, 5, 6), (2.0, 26, 4, 5, 5), (3.9, 37, 3, 4, 5)]   # angle, floor y, half-width, wall h, deck radius
    decks = []
    for (a, fy, hw, wh, dr) in houses:
        ox, oz = centre(fy)
        rtr = 5.6 - 2.9 * (fy - base) / (top - base)
        hxc = ox + math.cos(a) * (rtr + hw + 1.5); hzc = oz + math.sin(a) * (rtr + hw + 1.5)
        decks.append((hxc, fy, hzc, a))
        # deck: ring around the trunk plus the house footprint, with a fence edge
        for x in range(int(min(ox, hxc) - dr - hw), int(max(ox, hxc) + dr + hw + 1)):
            for z in range(int(min(oz, hzc) - dr - hw), int(max(oz, hzc) + dr + hw + 1)):
                dT = math.hypot(x - ox, z - oz); dH = max(abs(x - hxc), abs(z - hzc))
                inside = (dT < rtr + 2.4) or (dH <= hw + 2)
                if inside and get(x, fy, z) == 0:
                    put(x, fy, z, 'deck')
                    edge = not ((math.hypot(x - ox, z - oz) < rtr + 1.4) or (max(abs(x - hxc), abs(z - hzc)) <= hw + 1))
                    if edge: put(x, fy + 1, z, 'fence', over=False)
        # supports: diagonal braces down into the trunk
        for s in np.linspace(0, 1, 20):
            for sgn in (-1, 1):
                bx = hxc + sgn * hw * math.sin(a); bz = hzc - sgn * hw * math.cos(a)
                put(bx + (ox - bx) * s * 0.75, fy - 1 - 5 * s, bz + (oz - bz) * s * 0.75, 'frame', over=False)
        # house box
        x0, x1 = int(hxc - hw), int(hxc + hw); z0, z1 = int(hzc - hw), int(hzc + hw)
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                put(x, fy, z, 'plank_do')
                for y in range(fy + 1, fy + wh + 1):
                    wall = x in (x0, x1) or z in (z0, z1)
                    corner = x in (x0, x1) and z in (z0, z1)
                    if wall:
                        b = 'frame' if corner or y == fy + wh else 'plank'
                        mid_x = (x - x0) % 3 == 2 and z in (z0, z1); mid_z = (z - z0) % 3 == 2 and x in (x0, x1)
                        if (mid_x or mid_z) and fy + 2 <= y <= fy + 3 and not corner: b = 'window'
                        put(x, y, z, b)
                    else:
                        g[x, y, z] = 0
        # door on the trunk side
        dxs, dzs = int(round(hxc - math.cos(a) * hw)), int(round(hzc - math.sin(a) * hw))
        for y in (fy + 1, fy + 2): put(dxs, y, dzs, 'door')
        # steep gable roof with a moss overhang
        for k in range(0, hw + 3):
            y = fy + wh + 1 + k
            for x in range(x0 - 1 + k, x1 + 2 - k):
                for z in range(z0 - 2, z1 + 3):
                    edge = x in (x0 - 1 + k, x1 + 1 - k)
                    put(x, y, z, ('roof' if edge else 'roof2'), over=True)
                    if edge and rnd.random() < 0.25: put(x, y + 1, z, 'roof_moss', over=False)
        # interior: bed, barrels, bookshelf, table, candle, carpet
        put(x0 + 1, fy + 1, z0 + 1, 'bed'); put(x0 + 1, fy + 1, z0 + 2, 'bed')
        put(x1 - 1, fy + 1, z0 + 1, 'barrel'); put(x1 - 1, fy + 2, z0 + 1, 'barrel'); put(x1 - 1, fy + 1, z0 + 2, 'chest')
        put(x0 + 1, fy + 1, z1 - 1, 'bookshelf'); put(x0 + 1, fy + 2, z1 - 1, 'bookshelf'); put(x0 + 2, fy + 1, z1 - 1, 'bookshelf')
        put(int(hxc), fy + 1, int(hzc), 'table'); put(int(hxc), fy + 2, int(hzc), 'candle')
        put(x1 - 1, fy + 1, z1 - 1, 'pot')
        for x in range(x0 + 2, x1 - 1):
            for z in range(z0 + 2, z1 - 1):
                if get(x, fy + 1, z) == 0: put(x, fy + 1, z, 'carpet')
        put(int(hxc), fy + wh, int(hzc), 'chain'); put(int(hxc), fy + wh - 1, int(hzc), 'lantern')

    hxc, fy, hzc, a = decks[1]
    for y in range(fy + 3, fy + 15): put(hxc + 2, y, hzc + 2, 'stone')
    put(hxc + 2, fy + 15, hzc + 2, 'lantern')
    # ---- spiral stairs around the trunk from the ground to the top deck
    steps = []
    a0 = 1.2
    for i in range(0, 260):
        y = base + 1 + i * 0.2
        if y > houses[-1][1]: break
        a = a0 + i * 0.105
        ox, oz = centre(int(y))
        r = 5.6 - 2.9 * (y - base) / (top - base) + 1.6
        for w in (0, 1):
            x = ox + math.cos(a) * (r + w); z = oz + math.sin(a) * (r + w)
            put(x, int(y), z, 'deck', over=False)
        xr = ox + math.cos(a) * (r + 2); zr = oz + math.sin(a) * (r + 2)
        if i % 5 == 0: put(xr, int(y) + 1, zr, 'fence', over=False)
        steps.append((ox + math.cos(a) * (r + 1), y, oz + math.sin(a) * (r + 1)))

    # ---- rope bridge from the lowest deck to a lookout over the pond
    lx, lz, ly = px - 2, pz - 9, gy[int(px - 2), int(pz - 9)]
    for y in range(ly + 1, ly + 10):
        for dx in (-1, 1):
            for dz in (-1, 1): put(lx + dx, y, lz + dz, 'log_sp')
    for dx in range(-2, 3):
        for dz in range(-2, 3): put(lx + dx, ly + 10, lz + dz, 'deck')
    for dx in range(-2, 3):
        for dz in (-2, 2): put(lx + dx, ly + 11, lz + dz, 'fence'); put(lx + dz, ly + 11, lz + dx, 'fence')
    put(lx, ly + 13, lz, 'chain'); put(lx, ly + 12, lz, 'lantern')
    hx, hy, hz, _ = decks[0]
    sx, sz = hx + 3, hz + 3; ex, ez = lx, lz
    n = int(math.hypot(ex - sx, ez - sz) * 1.4)
    for i in range(n + 1):
        s = i / n
        x = sx + (ex - sx) * s; z = sz + (ez - sz) * s
        y = hy + (ly + 10 - hy) * s - 2.2 * math.sin(s * math.pi)          # sag
        nx, nz = -(ez - sz), (ex - sx); L = math.hypot(nx, nz); nx /= L; nz /= L
        for w in (-1, 0, 1): put(x + nx * w, y, z + nz * w, 'deck', over=False)
        if i % 3 == 0:
            put(x + nx * 2, y + 1, z + nz * 2, 'fence', over=False); put(x - nx * 2, y + 1, z - nz * 2, 'fence', over=False)
        if i % 6 == 3: put(x + nx * 2, y + 2, z + nz * 2, 'lantern', over=False)

    # ---- hanging lanterns on chains of different lengths under branches and decks
    placed = 0
    for _ in range(20000):
        if placed > 55: break
        x, z = rnd.randrange(X), rnd.randrange(Z)
        for y in range(Y - 2, 8, -1):
            b = get(x, y, z)
            if b in (ID['log_do'], ID['log_sp'], ID['deck'], ID['leaf_oak'], ID['leaf_jg'], ID['leaf_az'], ID['leaf_fl']) and get(x, y - 1, z) == 0 and y > 14:
                L = rnd.randint(2, 7); ok = all(get(x, y - 1 - k, z) == 0 for k in range(L + 2))
                if ok:
                    for k in range(L): put(x, y - 1 - k, z, 'chain')
                    put(x, y - 1 - L, z, 'lantern'); placed += 1
                break
            if b != 0 and b not in (ID['leaf_oak'], ID['leaf_jg'], ID['leaf_az'], ID['leaf_fl'], ID['vine']): break

    # ---- glowing mushrooms and flowers at the roots
    for (mx, mz, h, r) in [(cx - 13, cz + 8, 6, 3), (cx - 9, cz + 14, 4, 2), (cx + 12, cz - 11, 5, 3), (cx - 15, cz - 6, 3, 2), (cx + 4, cz + 16, 3, 2)]:
        gyy = gy[mx, mz]
        for y in range(gyy + 1, gyy + h + 1): put(mx, y, mz, 'shroom_stem')
        for dx in range(-r - 1, r + 2):
            for dz in range(-r - 1, r + 2):
                for dy in range(0, r + 1):
                    q = (dx * dx + dz * dz) / ((r + .6) ** 2) + (dy / (r * .75 + .4)) ** 2
                    if q <= 1 and q > (0.45 if dy < r * .5 else 0):        # a dome with a hollow underside
                        put(mx + dx, gyy + h + dy, mz + dz, 'shroomlight' if rnd.random() < .12 else 'shroom_cap')
        put(mx, gyy + h, mz, 'shroomlight')
    for _ in range(900):
        x, z = rnd.randrange(X), rnd.randrange(Z)
        y = gy[x, z]
        if g[x, y, z] == ID['grass'] and get(x, y + 1, z) == 0:
            d = math.hypot(x - cx, z - cz)
            if d < 28 and rnd.random() < 0.8:
                put(x, y + 1, z, rnd.choice(['fern', 'fern', 'flower_p', 'flower_y', 'flower_r', 'flower_p']))
    # a dirt path from the edge to the stairs
    sx0, _, sz0 = steps[0]
    for s in np.linspace(0, 1, 80):
        x = int(sx0 + (2 - sx0) * s + 3 * math.sin(s * 5)); z = int(sz0 + (cz - 10 - sz0) * s)
        for w in (-1, 0, 1):
            if 0 <= x + w < X: 
                y = gy[x + w, z]
                if g[x + w, y, z] == ID['grass']: g[x + w, y, z] = ID['path']; g[x + w, y + 1, z] = 0 if g[x + w, y + 1, z] in (ID['fern'], ID['flower_p'], ID['flower_y'], ID['flower_r']) else g[x + w, y + 1, z]
    return g

if __name__ == '__main__':
    g = generate()
    print(g.shape, int((g > 0).sum()), 'blocks')
    np.save('/home/claude/structures/feywood.npy', g)
