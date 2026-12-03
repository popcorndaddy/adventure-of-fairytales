"""Feywood Village: a great tree with a hollow trunk room, root cellar and a sky observatory, ringed by smaller
tree-house trees joined with rope bridges. Five house designs in different woods. Loot markers for every room."""
import numpy as np, math, random
from blocks import ID
LEAVES = {ID[k] for k in ('leaf_oak', 'leaf_jg', 'leaf_az', 'leaf_fl')}

class World:
    def __init__(s, X, Y, Z, seed):
        s.g = np.zeros((X, Y, Z), np.uint16); s.X, s.Y, s.Z = X, Y, Z
        s.rnd = random.Random(seed); s.chests = []; s.spawns = []
    def put(s, x, y, z, b, over=True):
        x, y, z = int(round(x)), int(round(y)), int(round(z))
        if 0 <= x < s.X and 0 <= y < s.Y and 0 <= z < s.Z and (over or s.g[x, y, z] == 0 or s.g[x, y, z] in LEAVES and b not in ('leaf_oak', 'leaf_jg', 'leaf_az', 'leaf_fl', 'vine')):
            s.g[x, y, z] = ID[b] if b else 0
    def get(s, x, y, z):
        x, y, z = int(round(x)), int(round(y)), int(round(z))
        return s.g[x, y, z] if 0 <= x < s.X and 0 <= y < s.Y and 0 <= z < s.Z else 0
    def clear(s, x, y, z): s.put(x, y, z, None)
    def chest(s, x, y, z, table):
        s.put(x, y, z, 'chest'); s.chests.append((int(round(x)), int(round(y)), int(round(z)), table))

# ---------------------------------------------------------------- trees

class Tree:
    def __init__(t, w, cx, cz, base, top, r0, r1, seed, lean=2.0):
        t.w, t.cx, t.cz, t.base, t.top, t.r0, t.r1 = w, cx, cz, base, top, r0, r1
        t.ph = seed * 1.7; t.lean = lean
    def centre(t, y):
        k = (y - t.base) / (t.top - t.base)
        return t.cx + t.lean * math.sin(k * 2.4 + t.ph), t.cz + t.lean * 0.75 * math.sin(k * 1.7 + 1 + t.ph)
    def radius(t, y):
        k = max(0, (y - t.base) / (t.top - t.base))
        return t.r0 - (t.r0 - t.r1) * k + 2.6 * max(0, 1 - (y - t.base) / 6) ** 2
    def trunk(t):
        w = t.w; rnd = w.rnd
        for y in range(t.base - 3, t.top + 1):
            ox, oz = t.centre(y); r = t.radius(y)
            for x in range(int(ox - r - 2), int(ox + r + 3)):
                for z in range(int(oz - r - 2), int(oz + r + 3)):
                    a = math.atan2(z - oz, x - ox); d = math.hypot(x - ox, z - oz)
                    rr = r + 0.7 * math.sin(a * 5 + y * 0.35)
                    if d <= rr:
                        b = 'log_do' if (int(a * 3 + y * 0.4) % 3) else 'log_sp'
                        if d > rr - 1.4 and z < oz and y < t.base + 16 and rnd.random() < 0.35: b = 'wood_moss'
                        w.put(x, y, z, b)
        # glow lichen on the shaded side
        for _ in range(int(40 * t.r0)):
            y = rnd.randint(t.base, t.top - 6); ox, oz = t.centre(y)
            a = rnd.uniform(3.4, 6.0); r = t.radius(y) + 0.9
            x, z = ox + math.cos(a) * r, oz + math.sin(a) * r
            if w.get(x, y, z) == 0 and rnd.random() < 0.5: w.put(x, y, z, 'lichen', over=False)
    def roots(t, n, length, rise=2.4):
        w = t.w; rnd = w.rnd; sx, sz = t.centre(t.base)
        for i in range(n):
            a = i * 2 * math.pi / n + rnd.uniform(-.2, .2); L = rnd.uniform(*length)
            for s in np.linspace(0, 1, 70):
                d = t.r0 - 1 + s * L
                x = sx + math.cos(a + s * 0.5) * d; z = sz + math.sin(a + s * 0.5) * d
                yy = t.base + rise * (1 - s) ** 1.4 - 3.5 * s ** 2 + rise * 1.1 * math.sin(s * math.pi)
                th = (t.r0 * 0.32) * (1 - s) + 0.6
                for dx in range(-3, 4):
                    for dy in range(-3, 4):
                        for dz in range(-3, 4):
                            if dx * dx + dy * dy + dz * dz <= th * th:
                                w.put(x + dx, yy + dy, z + dz, 'log_do' if rnd.random() < .72 else 'wood_moss', over=False)
    def crown(t, branches, blob_r, top_blob=True):
        w = t.w; rnd = w.rnd; blobs = []
        for i, (a, y0, L, rise) in enumerate(branches):
            bx, bz = t.centre(y0); pts = []
            for s in np.linspace(0, 1, 50):
                x = bx + math.cos(a) * L * s; z = bz + math.sin(a) * L * s; y = y0 + rise * (s ** 0.8)
                th = (t.r1 * 0.85) * (1 - s) + 0.8
                for dx in range(-3, 4):
                    for dy in range(-3, 4):
                        for dz in range(-3, 4):
                            if dx * dx + dy * dy + dz * dz <= th * th: w.put(x + dx, y + dy, z + dz, 'log_do' if i % 2 else 'log_sp', over=False)
                pts.append((x, y, z))
            blobs.append(pts[-1]); blobs.append(pts[30])
        if top_blob:
            tx, tz = t.centre(t.top); blobs.append((tx, t.top + 6, tz))
        leaves = ['leaf_oak', 'leaf_jg', 'leaf_az', 'leaf_oak', 'leaf_jg']
        for (bx, by, bz) in blobs:
            R = rnd.uniform(*blob_r); ry = R * 0.58
            for x in range(int(bx - R - 2), int(bx + R + 3)):
                for y in range(int(by - ry - 2), int(by + ry + 3)):
                    for z in range(int(bz - R - 2), int(bz + R + 3)):
                        n = 0.9 * math.sin(x * 0.55) * math.cos(z * 0.5) + 0.7 * math.sin(y * 0.8 + x * 0.3)
                        q = ((x - bx) / R) ** 2 + ((y - by) / ry) ** 2 + ((z - bz) / R) ** 2
                        if q < 1 + 0.18 * n and not (y < by - ry * 0.35 and q > 0.55):
                            w.put(x, y, z, leaves[(x * 7 + y * 3 + z * 5) % 5] if rnd.random() < .86 else 'leaf_fl', over=False)

# ---------------------------------------------------------------- decks, stairs, bridges

def deck(w, tree, fy, a, reach, size):
    """A platform from the trunk out to a house site; returns the house centre."""
    ox, oz = tree.centre(fy); r = tree.radius(fy)
    hx, hz = ox + math.cos(a) * (r + reach), oz + math.sin(a) * (r + reach)
    for x in range(int(min(ox, hx) - size - 3), int(max(ox, hx) + size + 4)):
        for z in range(int(min(oz, hz) - size - 3), int(max(oz, hz) + size + 4)):
            dT = math.hypot(x - ox, z - oz); dH = max(abs(x - hx), abs(z - hz))
            # distance from the line trunk->house, for the connecting walkway
            vx, vz = hx - ox, hz - oz; L = math.hypot(vx, vz); t_ = max(0, min(1, ((x - ox) * vx + (z - oz) * vz) / (L * L)))
            dl = math.hypot(x - (ox + vx * t_), z - (oz + vz * t_))
            inside = dT < r + 2.2 or dH <= size + 1.5 or dl < 2.2
            if inside and w.get(x, fy, z) == 0:
                w.put(x, fy, z, 'deck')
                inner = dT < r + 1.2 or dH <= size + .5 or dl < 1.2
                if not inner: w.put(x, fy + 1, z, 'fence', over=False)
    for s in np.linspace(0, 1, 24):                    # braces
        for sg in (-1, 1):
            bx = hx + sg * size * math.sin(a); bz = hz - sg * size * math.cos(a)
            w.put(bx + (ox - bx) * s * 0.8, fy - 1 - 6 * s, bz + (oz - bz) * s * 0.8, 'frame', over=False)
    return hx, hz

def spiral(w, tree, y0, y1, a0=1.2):
    i = 0
    while True:
        y = y0 + i * 0.2
        if y > y1: break
        a = a0 + i * 0.105; ox, oz = tree.centre(int(y)); r = tree.radius(y) + 1.5
        for k in (0, 1): w.put(ox + math.cos(a) * (r + k), int(y), oz + math.sin(a) * (r + k), 'deck', over=False)
        if i % 5 == 0: w.put(ox + math.cos(a) * (r + 2), int(y) + 1, oz + math.sin(a) * (r + 2), 'fence', over=False)
        if i % 37 == 0: w.put(ox + math.cos(a) * (r + 2), int(y) + 2, oz + math.sin(a) * (r + 2), 'lantern', over=False)
        i += 1

def bridge(w, p, q, sag=2.5):
    """A rope bridge you can walk: an unbroken plank deck (no diagonal gaps, never more than one step up or down),
    reaching a block past each end so it sits on both landings, rope posts and lanterns along the sides."""
    (x0, y0, z0), (x1, y1, z1) = p, q
    L = math.hypot(x1 - x0, z1 - z0); ux, uz = (x1 - x0) / L, (z1 - z0) / L; nx, nz = -uz, ux
    prev = None; cells = []
    for i in range(int(L * 3) + 7):
        s_ = (i / 3 - 1) / L
        x = x0 + ux * (s_ * L); z = z0 + uz * (s_ * L)
        y = y0 + (y1 - y0) * min(1, max(0, s_)) - sag * math.sin(min(1, max(0, s_)) * math.pi)
        c = (int(round(x)), int(round(y)), int(round(z)))
        if prev and c[0] != prev[0] and c[2] != prev[2]: cells.append((c[0], prev[1], prev[2]))     # fill the diagonal step
        if prev and abs(c[1] - prev[1]) > 1: c = (c[0], prev[1] + (1 if c[1] > prev[1] else -1), c[2])
        cells.append(c); prev = c
    for k, (x, y, z) in enumerate(cells):
        for o in (-1, 0, 1):
            w.put(x + nx * o, y, z + nz * o, 'plank' if o == 0 else 'deck', over=True)
            for dy in (1, 2):
                if w.get(x + nx * o, y + dy, z + nz * o) in (ID['leaf_oak'], ID['leaf_az'], ID['leaf_fl'], ID['fence']): w.put(x + nx * o, y + dy, z + nz * o, None)
        if k % 4 == 0:
            for sg in (2, -2): w.put(x + nx * sg, y, z + nz * sg, 'deck', over=False); w.put(x + nx * sg, y + 1, z + nz * sg, 'fence', over=False)
        if k % 12 == 6: w.put(x + nx * 2, y + 2, z + nz * 2, 'lantern', over=False)

# ---------------------------------------------------------------- houses

PAL = {
    'spruce':  dict(wall='plank', frame='frame', roof='roof', roof2='roof2', floor='plank_do'),
    'darkoak': dict(wall='plank_do', frame='frame_do', roof='roof_ms', roof2='roof_ms', floor='plank'),
    'mangrove': dict(wall='plank_mg', frame='frame_mg', roof='roof', roof2='roof_mg', floor='plank_do'),
    'cherry':  dict(wall='plank_ch', frame='frame', roof='roof_ch', roof2='roof_ch', floor='plank'),
    'birch':   dict(wall='plank_bi', frame='frame_do', roof='roof_mg', roof2='roof_mg', floor='plank_do'),
}

def furnish(w, x0, z0, x1, z1, fy, kind, table):
    put = w.put
    if kind == 'home':
        put(x0 + 1, fy + 1, z0 + 1, 'bed'); put(x0 + 1, fy + 1, z0 + 2, 'bed')
        put(x1 - 1, fy + 1, z1 - 1, 'pot')
    elif kind == 'alchemist':
        put(x0 + 1, fy + 1, z0 + 1, 'brewing'); put(x0 + 2, fy + 1, z0 + 1, 'cauldron'); put(x1 - 1, fy + 1, z1 - 1, 'bookshelf')
    elif kind == 'smith':
        put(x0 + 1, fy + 1, z0 + 1, 'anvil'); put(x0 + 1, fy + 1, z0 + 2, 'barrel'); put(x1 - 1, fy + 1, z1 - 1, 'table')
    elif kind == 'library':
        for z in range(z0 + 1, z1): put(x0 + 1, fy + 1, z, 'bookshelf'); put(x0 + 1, fy + 2, z, 'bookshelf')
        put(x1 - 1, fy + 1, z1 - 1, 'lectern')
    put(x1 - 1, fy + 1, z0 + 1, 'barrel'); put(x1 - 1, fy + 2, z0 + 1, 'barrel')
    w.chest(x1 - 1, fy + 1, z0 + 2, table)
    cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
    put(cx, fy + 1, cz, 'table'); put(cx, fy + 2, cz, 'candle')
    for x in range(x0 + 2, x1 - 1):
        for z in range(z0 + 2, z1 - 1):
            if w.get(x, fy + 1, z) == 0: put(x, fy + 1, z, 'carpet')

def house_cottage(w, hx, hz, fy, a, pal, hw=4, wh=5, kind='home', table='house'):
    P = PAL[pal]; x0, x1, z0, z1 = int(hx - hw), int(hx + hw), int(hz - hw), int(hz + hw)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            w.put(x, fy, z, P['floor'])
            for y in range(fy + 1, fy + wh + 1):
                wall = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
                if wall:
                    b = P['frame'] if corner or y == fy + wh else P['wall']
                    if (((x - x0) % 3 == 2 and z in (z0, z1)) or ((z - z0) % 3 == 2 and x in (x0, x1))) and fy + 2 <= y <= fy + 3 and not corner: b = 'window'
                    w.put(x, y, z, b)
                else: w.clear(x, y, z)
    for k in range(0, hw + 3):                              # gable roof
        y = fy + wh + 1 + k
        for x in range(x0 - 1 + k, x1 + 2 - k):
            for z in range(z0 - 2, z1 + 3):
                edge = x in (x0 - 1 + k, x1 + 1 - k)
                w.put(x, y, z, P['roof'] if edge else P['roof2'])
                if edge and w.rnd.random() < .22: w.put(x, y + 1, z, 'roof_moss', over=False)
    door(w, hx, hz, fy, a, hw)
    furnish(w, x0, z0, x1, z1, fy, kind, table)
    w.put(hx, fy + wh, hz, 'chain'); w.put(hx, fy + wh - 1, hz, 'lantern')

def door(w, hx, hz, fy, a, hw):
    dx, dz = int(round(hx - math.cos(a) * hw)), int(round(hz - math.sin(a) * hw))
    w.put(dx, fy + 1, dz, 'door'); w.put(dx, fy + 2, dz, 'door')
    w.put(dx - math.sin(a) * 1.4, fy + 3, dz + math.cos(a) * 1.4, 'lantern')

def house_tower(w, hx, hz, fy, a, pal, R=3.4, wh=8, kind='library', table='house'):
    P = PAL[pal]
    for x in range(int(hx - R - 3), int(hx + R + 4)):
        for z in range(int(hz - R - 3), int(hz + R + 4)):
            d = math.hypot(x - hx, z - hz)
            if d <= R + .5:
                w.put(x, fy, z, P['floor'])
                for y in range(fy + 1, fy + wh + 1):
                    if d > R - .6:
                        ang = math.atan2(z - hz, x - hx)
                        b = P['wall'] if (y - fy) % 4 else P['frame']
                        if (y - fy) % 4 in (2, 3) and int((ang + 3.2) * 8 / 6.28) % 2 == 0: b = 'window'
                        w.put(x, y, z, b)
                    else: w.clear(x, y, z)
                if d <= R - .6: w.put(x, fy + 4, z, P['floor'])          # upper floor
            # cone roof
            for k in range(0, int(R * 2.6)):
                rr = R + 1.6 - k * (R + 1.6) / (R * 2.6)
                if d <= rr: w.put(x, fy + wh + 1 + k, z, P['roof2'] if d > rr - 1.2 else None, over=True) if d > rr - 1.2 else None
    w.put(hx, fy + wh + int(R * 2.6) + 1, hz, 'lantern')
    for y in range(fy + 1, fy + 5): w.put(hx + R - 1.5, y, hz, 'ladder'); w.clear(hx + R - 1.5, fy + 4, hz)
    door(w, hx, hz, fy, a, int(R))
    x0, x1, z0, z1 = int(hx - R + 1), int(hx + R - 1), int(hz - R + 1), int(hz + R - 1)
    furnish(w, x0, z0, x1, z1, fy, kind, table)
    furnish(w, x0, z0, x1, z1, fy + 4, 'home', 'house')

def house_aframe(w, hx, hz, fy, a, pal, hw=4, kind='alchemist', table='house'):
    P = PAL[pal]; H = hw + 5
    x0, x1, z0, z1 = int(hx - hw), int(hx + hw), int(hz - hw - 1), int(hz + hw + 1)
    for z in range(z0, z1 + 1):
        for k in range(0, H):
            y = fy + 1 + k; half = hw + 1 - k * (hw + 1) / H
            for x in range(int(hx - half - .5), int(hx + half + 1.5)):
                edge = abs(x - hx) >= half - .6
                endwall = z in (z0, z1)
                if edge: w.put(x, y, z, P['roof2'] if (z + k) % 4 else P['roof'])
                elif endwall: w.put(x, y, z, 'window' if (k in (2, 3, 5) and abs(x - hx) <= 1) else P['wall'])
                else: w.clear(x, y, z)
        for x in range(x0 - 1, x1 + 2): w.put(x, fy, z, P['floor'])
    # balcony on the front gable
    for x in range(int(hx - 3), int(hx + 4)):
        for dz in (1, 2): w.put(x, fy + 5, z1 + dz, 'deck')
        w.put(x, fy + 6, z1 + 3, 'fence')
    w.put(hx, fy + 6, z1 + 1, 'lantern')
    door(w, hx, hz, fy, a, hw)
    furnish(w, x0 + 1, z0 + 1, x1 - 1, z1 - 1, fy, kind, table)

def house_mushroom(w, hx, hz, fy, a, pal, R=3, kind='home', table='house'):
    P = PAL[pal]
    for x in range(int(hx - R - 4), int(hx + R + 5)):
        for z in range(int(hz - R - 4), int(hz + R + 5)):
            d = math.hypot(x - hx, z - hz)
            if d <= R + .5:
                w.put(x, fy, z, P['floor'])
                for y in range(fy + 1, fy + 5):
                    if d > R - .6: w.put(x, y, z, 'window' if y == fy + 2 and int(math.atan2(z - hz, x - hx) * 2) % 2 == 0 else P['wall'])
                    else: w.clear(x, y, z)
            for dy in range(0, 5):                           # big domed cap
                q = (d / (R + 3.2)) ** 2 + (dy / 4.2) ** 2
                if q <= 1 and (q > .55 or dy == 0):
                    w.put(x, fy + 5 + dy, z, 'shroomlight' if w.rnd.random() < .1 else ('shroom_brown' if pal != 'cherry' else 'shroom_cap'))
    door(w, hx, hz, fy, a, R)
    furnish(w, int(hx - R + 1), int(hz - R + 1), int(hx + R - 1), int(hz + R - 1), fy, kind, table)

# ---------------------------------------------------------------- special rooms

def hollow(w, t, door_a):
    """A room inside the great trunk, a ladder up through the trunk, and a root cellar below."""
    y0 = t.base + 1; ox, oz = t.centre(y0)
    R = t.r0 - 2.2
    for y in range(y0, y0 + 6):
        for x in range(int(ox - R - 1), int(ox + R + 2)):
            for z in range(int(oz - R - 1), int(oz + R + 2)):
                if math.hypot(x - ox, z - oz) <= R: w.clear(x, y, z)
    for x in range(int(ox - R - 1), int(ox + R + 2)):
        for z in range(int(oz - R - 1), int(oz + R + 2)):
            if math.hypot(x - ox, z - oz) <= R: w.put(x, y0 - 1, z, 'plank_do')
    # arched doorway through the bark
    for s in np.linspace(0, t.r0 + 3, 30):
        x, z = ox + math.cos(door_a) * s, oz + math.sin(door_a) * s
        for y in range(y0, y0 + 3): w.clear(x, y, z)
        if s > R: w.put(x, y0 - 1, z, 'plank_do')
    dx_, dz_ = ox + math.cos(door_a) * (t.radius(y0) - .5), oz + math.sin(door_a) * (t.radius(y0) - .5)
    w.put(dx_, y0, dz_, 'door'); w.put(dx_, y0 + 1, dz_, 'door')
    for sg in (-1, 1): w.put(dx_ - math.sin(door_a) * 2 * sg + math.cos(door_a) * 1.2, y0 + 2, dz_ + math.cos(door_a) * 2 * sg + math.sin(door_a) * 1.2, 'lantern')
    # an old study: bookshelves round the wall, cobwebs, a lectern with the tree's history, candles
    for k in range(40):
        a = k * 2 * math.pi / 40
        if abs(((a - door_a + math.pi) % (2 * math.pi)) - math.pi) < 0.5: continue
        x, z = ox + math.cos(a) * (R - .3), oz + math.sin(a) * (R - .3)
        w.put(x, y0, z, 'bookshelf'); w.put(x, y0 + 1, z, 'bookshelf' if k % 5 else 'candle')
        if w.rnd.random() < .3: w.put(x, y0 + 4, z, 'cobweb')
    w.put(ox, y0, oz + 1.5, 'lectern'); w.put(ox - 1.5, y0, oz - 1, 'table'); w.put(ox - 1.5, y0 + 1, oz - 1, 'candle')
    w.chest(ox + 1.5, y0, oz - 1.5, 'hollow')
    w.put(ox, y0 + 5, oz, 'chain'); w.put(ox, y0 + 4, oz, 'lantern')
    # ladder shaft up the middle of the trunk to the first deck
    w.ladder_top = None
    # root cellar: hatch and ladder down into a damp cave among the roots
    cy = y0 - 8
    for y in range(cy, y0 - 1):
        for x in range(int(ox - R - 2), int(ox + R + 3)):
            for z in range(int(oz - R - 2), int(oz + R + 3)):
                d = math.hypot(x - ox, z - oz) + 0.8 * math.sin(x * 1.3 + z)
                if d <= R + .8 and y >= cy: w.clear(x, y, z)
                elif d <= R + 2.2: w.put(x, y, z, 'rootdirt' if w.rnd.random() < .6 else 'log_do')
    for x in range(int(ox - R - 2), int(ox + R + 3)):
        for z in range(int(oz - R - 2), int(oz + R + 3)):
            if math.hypot(x - ox, z - oz) <= R + 2.2: w.put(x, cy - 1, z, 'rootdirt')
    lx, lz = ox - R + 1.2, oz
    for y in range(cy, y0): w.put(lx, y, lz, 'ladder')
    w.clear(lx, y0 - 1, lz)
    w.put(ox, cy, oz, 'spawner'); w.spawns.append((int(ox), cy, int(oz), 'minecraft:cave_spider'))
    w.chest(ox + R - 1, cy, oz + 1, 'cellar'); w.put(ox + R - 1, cy, oz - 1, 'barrel')
    for _ in range(25):
        x, z = ox + w.rnd.uniform(-R, R), oz + w.rnd.uniform(-R, R)
        if w.get(x, cy + 5, z) == 0 and w.rnd.random() < .5: w.put(x, cy + 5, z, 'cobweb')
    w.put(ox + 1, cy + 3, oz + 2, 'lantern')

def observatory(w, t, y=None):
    """The reward at the top: a wooden lookout nested in the crown of the great tree, centred on the canopy,
    with a shingled cone roof, open sides, lanterns on the eaves, a telescope, a lectern and the best chest."""
    # centre on the canopy mass above the trunk top, and find the leaf surface there
    ys, = np.nonzero(np.isin(w.g, list(LEAVES)).any(axis=(0, 2)))
    xs_, _, zs_ = np.nonzero(np.isin(w.g[:, t.top:, :], list(LEAVES)))
    near = np.hypot(xs_ - t.cx, zs_ - t.cz) < 26
    ox, oz = float(np.mean(xs_[near])), float(np.mean(zs_[near]))
    col = np.isin(w.g[int(ox) - 2:int(ox) + 3, :, int(oz) - 2:int(oz) + 3], list(LEAVES)).any(axis=(0, 2))
    surface = int(np.nonzero(col)[0].max())
    y = surface - 3                                         # sunk into the leaves so it sits in a nest
    tx, tz = t.centre(t.top)
    for yy in range(t.top, y):                              # trunk continues up as a ladder pillar
        k = (yy - t.top) / max(1, y - t.top); px, pz = tx + (ox - tx) * k, tz + (oz - tz) * k
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): w.put(px + dx, yy, pz + dz, 'log_do')
        w.put(px + 2, yy, pz, 'ladder')
    R = 5
    def octd(x, z): return max(abs(x - ox), abs(z - oz), (abs(x - ox) + abs(z - oz)) / 1.42)
    for x in range(int(ox - R - 4), int(ox + R + 5)):
        for z in range(int(oz - R - 4), int(oz + R + 5)):
            d = octd(x, z)
            for yy in range(y + 1, y + 7):                  # clear the leaves inside the lookout
                if d <= R + 1: w.clear(x, yy, z)
            if d <= R + 1.5: w.put(x, y, z, 'plank_do' if d <= R - .5 else 'deck')
            if R + .5 < d <= R + 1.5: w.put(x, y + 1, z, 'fence')
    # eight log posts and a beam ring
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        px, pz = ox + math.cos(a) * R, oz + math.sin(a) * R
        for yy in range(y + 1, y + 6): w.put(px, yy, pz, 'log_sp')
        w.put(px + math.cos(a) * .9, y + 4, pz + math.sin(a) * .9, 'chain'); w.put(px + math.cos(a) * .9, y + 3, pz + math.sin(a) * .9, 'lantern')
    # shingled cone roof with a deep overhang and moss
    H = 9
    for x in range(int(ox - R - 4), int(ox + R + 5)):
        for z in range(int(oz - R - 4), int(oz + R + 5)):
            d = octd(x, z)
            for k in range(H):
                rr = (R + 2.5) * (1 - k / H)
                if rr - 1.3 < d <= rr:
                    b = 'roof' if (k + int(d)) % 3 == 0 else 'roof2'
                    if w.rnd.random() < .12: b = 'roof_ms'
                    w.put(x, y + 6 + k, z, b)
    w.put(ox, y + 6 + H, oz, 'log_sp'); w.put(ox, y + 7 + H, oz, 'lantern')
    w.put(ox, y + 5 + H, oz, 'chain'); w.put(ox, y + 4 + H - 1, oz, 'chain'); w.put(ox, y + 5, oz, 'lantern')
    # telescope on a tripod pointing out over the forest, lectern, best chest, a bench
    for k in range(5): w.put(ox + 1 + k * .7, y + 2 + k * .45, oz - 1 - k * .4, 'copper')
    for dx, dz in ((0, -1), (2, -1), (1, 1)): w.put(ox + dx, y + 1, oz + dz, 'fence')
    w.put(ox - 2, y + 1, oz + 2, 'lectern'); w.chest(ox - 3, y + 1, oz - 1, 'observatory')
    w.put(ox - 3, y + 1, oz, 'barrel'); w.put(ox + 2, y + 1, oz + 3, 'bookshelf'); w.put(ox + 2, y + 2, oz + 3, 'candle')
    w.lookout = (ox, y, oz)

# ---------------------------------------------------------------- the village

def generate(seed=11):
    X, Y, Z = 156, 112, 156
    w = World(X, Y, Z, seed); rnd = w.rnd
    C = 78
    # ground: an island of meadow (the in-game version sits on real terrain)
    gy = np.full((X, Z), 7)
    for x in range(X):
        for z in range(Z):
            d = math.hypot(x - C, z - C) + 4 * math.sin(math.atan2(z - C, x - C) * 3)
            gy[x, z] = 7 + int(1.5 * math.sin(x / 7) * math.cos(z / 8) + max(0, 2.5 - d / 18))
            if d > 70: gy[x, z] = 7               # flat at the edges; the world's terrain is blended in around it
            for y in range(gy[x, z]): w.g[x, y, z] = ID['dirt']
            w.g[x, gy[x, z], z] = ID['grass']
    w.gy = gy
    great = Tree(w, C, C, 10, 82, 8.0, 3.2, 0, lean=2.6)
    smalls = [Tree(w, C + int(44 * math.cos(a)), C + int(44 * math.sin(a)), 9, top, 4.6, 2.2, i + 1, lean=1.4)
              for i, (a, top) in enumerate([(0.35, 46), (2.45, 52), (4.35, 44)])]
    for t in [great] + smalls: t.trunk()
    great.roots(11, (12, 19), rise=3.2)
    for t in smalls: t.roots(7, (6, 10), rise=2)
    great.crown([(0.3, 66, 17, 9), (1.4, 70, 16, 10), (2.5, 64, 18, 8), (3.6, 69, 17, 10), (4.7, 66, 16, 9), (5.6, 72, 13, 10)], (8, 11))
    for i, t in enumerate(smalls):
        tp = t.top
        t.crown([(0.5 + i, tp - 10, 9, 6), (2.6 + i, tp - 8, 9, 7), (4.6 + i, tp - 11, 8, 6)], (6, 8.5))

    # houses on the great tree: five designs climbing the trunk
    plan = [  # (tree, fy, angle, kind, palette, extra)
        (great, 20, -0.5, 'cottage', 'spruce', 'home'),
        (great, 31, 1.6, 'tower', 'mangrove', 'library'),
        (great, 42, 3.4, 'aframe', 'cherry', 'alchemist'),
        (great, 53, 5.0, 'mushroom', 'birch', 'home'),
        (smalls[0], 20, 0.35 + math.pi, 'cottage', 'darkoak', 'smith'),
        (smalls[0], 33, 1.9, 'mushroom', 'cherry', 'home'),
        (smalls[1], 26, 2.45 + math.pi, 'tower', 'spruce', 'home'),
        (smalls[2], 19, 4.35 + math.pi, 'aframe', 'mangrove', 'home'),
        (smalls[2], 31, 5.6, 'cottage', 'birch', 'alchemist'),
    ]
    anchors = []
    for (t, fy, a, style, pal, kind) in plan:
        reach = {'cottage': 6.5, 'tower': 5.5, 'aframe': 7, 'mushroom': 5.5}[style]
        hx, hz = deck(w, t, fy, a, reach, 5)
        if style == 'cottage': house_cottage(w, hx, hz, fy, a, pal, kind=kind)
        elif style == 'tower': house_tower(w, hx, hz, fy, a, pal, kind=kind)
        elif style == 'aframe': house_aframe(w, hx, hz, fy, a, pal, kind=kind)
        else: house_mushroom(w, hx, hz, fy, a, pal, kind=kind)
        anchors.append((t, fy, a, hx, hz))
    # stairs: spiral round the great tree from the ground to the top house; smaller ones to their decks
    spiral(w, great, great.base + 1, 53)
    for i, t in enumerate(smalls): spiral(w, t, t.base + 1, max(fy for (tt, fy, *_ ) in plan if tt is t), a0=i)
    # rope bridges between the trees, at the heights of their decks
    def edge_point(t, fy, toward):
        ox, oz = t.centre(fy); a = math.atan2(toward[1] - oz, toward[0] - ox); r = t.radius(fy) + 1.8
        return (ox + math.cos(a) * r, fy, oz + math.sin(a) * r)
    links = [(great, 20, smalls[0], 20), (great, 31, smalls[1], 26), (great, 20, smalls[2], 19), (smalls[0], 33, smalls[1], 26), (smalls[2], 31, great, 42)]
    for (ta, ya, tb, yb) in links:
        pa = edge_point(ta, ya, tb.centre(yb)); pb = edge_point(tb, yb, ta.centre(ya))
        for (t, y, p) in ((ta, ya, pa), (tb, yb, pb)):          # landing pads round each trunk
            ox, oz = t.centre(y)
            for x in range(int(ox - t.radius(y) - 3), int(ox + t.radius(y) + 4)):
                for z in range(int(oz - t.radius(y) - 3), int(oz + t.radius(y) + 4)):
                    if math.hypot(x - ox, z - oz) < t.radius(y) + 2.6 and w.get(x, y, z) == 0: w.put(x, y, z, 'deck')
        bridge(w, pa, pb, sag=2.5 + math.hypot(pa[0] - pb[0], pa[2] - pb[2]) / 14)
    hollow(w, great, door_a=1.9)
    observatory(w, great)

    # hanging lanterns under canopies and decks
    placed = 0
    for _ in range(60000):
        if placed > 140: break
        x, z = rnd.randrange(X), rnd.randrange(Z)
        for y in range(Y - 2, 12, -1):
            b = w.g[x, y, z]
            if b != 0 and b in LEAVES | {ID['log_do'], ID['log_sp'], ID['deck']} and w.get(x, y - 1, z) == 0 and y > 16:
                L = rnd.randint(2, 7)
                if all(w.get(x, y - 1 - k, z) == 0 for k in range(L + 2)):
                    for k in range(L): w.put(x, y - 1 - k, z, 'chain')
                    w.put(x, y - 1 - L, z, 'lantern'); placed += 1
                break
            if b != 0 and b not in LEAVES and b != ID['vine']: break
    # vines from the canopy undersides
    for x in range(X):
        for z in range(Z):
            for y in range(Y - 1, 30, -1):
                if w.g[x, y, z] in LEAVES and w.get(x, y - 1, z) == 0:
                    if rnd.random() < 0.05:
                        for k in range(rnd.randint(2, 6)):
                            if w.get(x, y - 1 - k, z) != 0: break
                            w.put(x, y - 1 - k, z, 'vine')
                    break
    # ground life: a pond, glowing mushrooms, a garden plot, a campfire circle, flowers, a path
    px, pz = C + 16, C - 22
    for x in range(X):
        for z in range(Z):
            e = ((x - px) / 10) ** 2 + ((z - pz) / 7) ** 2
            if e < 1:
                t_ = gy[x, z]
                for y in range(t_ - 2, t_ + 1): w.g[x, y, z] = ID['water']
                if rnd.random() < .09: w.put(x, t_ + 1, z, 'lily')
            elif e < 1.35 and rnd.random() < .55: w.g[x, gy[x, z], z] = ID['stone' if rnd.random() < .5 else 'moss']
    for (mx, mz, h, r) in [(C - 16, C + 10, 7, 3), (C - 11, C + 17, 4, 2), (C + 13, C + 12, 5, 3), (C - 19, C - 8, 3, 2), (C + 22, C + 30, 6, 3), (C - 30, C - 26, 5, 2)]:
        gyy = gy[mx, mz]
        for y in range(gyy + 1, gyy + h + 1): w.put(mx, y, mz, 'shroom_stem')
        for dx in range(-r - 1, r + 2):
            for dz in range(-r - 1, r + 2):
                for dy in range(0, r + 1):
                    q = (dx * dx + dz * dz) / ((r + .6) ** 2) + (dy / (r * .75 + .4)) ** 2
                    if q <= 1 and q > (0.45 if dy < r * .5 else 0):
                        w.put(mx + dx, gyy + h + dy, mz + dz, 'shroomlight' if rnd.random() < .12 else 'shroom_cap')
    gx, gz = C - 26, C + 24                                   # garden with a scarecrow-free fence
    for dx in range(-4, 5):
        for dz in range(-3, 4):
            y = gy[gx + dx, gz + dz]
            edge = abs(dx) == 4 or abs(dz) == 3
            if edge: w.put(gx + dx, y + 1, gz + dz, 'fence')
            else: w.g[gx + dx, y, gz + dz] = ID['farmland']; w.put(gx + dx, y + 1, gz + dz, 'crop')
    fx, fz = C + 4, C + 24                                     # campfire circle with log seats and hay
    y = gy[fx, fz]; w.put(fx, y + 1, fz, 'campfire')
    for k in range(8):
        a = k * math.pi / 4
        if k % 2 == 0: w.put(fx + math.cos(a) * 3, y + 1, fz + math.sin(a) * 3, 'log_sp')
    w.put(fx + 4, y + 1, fz - 3, 'hay'); w.put(fx + 4, y + 2, fz - 3, 'hay'); w.put(fx + 5, y + 1, fz - 3, 'barrel')
    for _ in range(2200):
        x, z = rnd.randrange(X), rnd.randrange(Z)
        y = gy[x, z]
        if w.g[x, y, z] == ID['grass'] and w.get(x, y + 1, z) == 0 and math.hypot(x - C, z - C) < 66:
            w.put(x, y + 1, z, rnd.choice(['fern', 'fern', 'fern', 'flower_p', 'flower_y', 'flower_r', 'flower_p']))
    # spawn points for Leafy Travelers (traders and tameable ones)
    for (t, fy, a, hx, hz) in anchors[:4]:
        ox, oz = t.centre(fy); r = t.radius(fy) + 1.5
        w.spawns.append((ox + math.cos(a) * r, fy + 1, oz + math.sin(a) * r, 'aof_buddies:leafy_traveler'))
    return w

if __name__ == '__main__':
    import json, time
    t0 = time.time(); w = generate()
    np.save('/home/claude/structures/feywood2.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('/home/claude/structures/feywood2_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), 'blocks', len(w.chests), 'chests', round(time.time() - t0, 1), 's')
