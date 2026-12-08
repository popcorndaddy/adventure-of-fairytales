"""Vel'Mara, the drowned capital, on the lip of a trench.

A chasm splits the seabed, glowing at the bottom where magma and amethyst show through. On the near rim are the
Tidewards: streets of tall narrow prismarine houses with quartz bands, arched windows and domed roofs of dark
prismarine, gold or green copper, many broken off where the water took them. On the far rim the palace stands on a
stepped platform: a colonnaded hall, and on its roof the glass crown with air still inside, where the King's throne
waits. Three crossings span the chasm: the King's Bridge between his statues, a bridge broken in the middle, and the
aqueduct striding over everything on its arches."""
import math, numpy as np
from blocks import ID
from townhouse import V
from hilltown import Town
import deepkit as dk, fixups

ROOFS = ['dome', 'dome', 'gold', 'copper', 'step']


def vhouse(w, x0, z0, W, D, h, roof, door_face, ruin, table, GY):
    """A Velmaran house: tall and narrow, prismarine brick with quartz bands, dark corner piers, arched windows on
    every floor, a domed (or stepped, or gold, or copper) roof."""
    r = w.rnd; x1, z1 = x0 + W - 1, z0 + D - 1
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
            w.put(x, GY, z, 'pris_b')
            for y in range(GY + 1, GY + h + 1):
                if corner: w.put(x, y, z, 'pris_d')
                elif edge: w.put(x, y, z, 'qz_b' if (y - GY) % 5 == 0 else ('pris_b' if r.random() < .8 else 'pris'))
                elif (y - GY) % 5 == 0: w.put(x, y, z, 'pris')            # floors
                else: w.put(x, y, z, None)
    # windows: an arched pair on every face of every floor
    for fl in range(GY + 2, GY + h - 1, 5):
        for (x, z) in [(x, z0) for x in range(x0 + 2, x1 - 1, 3)] + [(x, z1) for x in range(x0 + 2, x1 - 1, 3)] + \
                      [(x0, z) for z in range(z0 + 2, z1 - 1, 3)] + [(x1, z) for z in range(z0 + 2, z1 - 1, 3)]:
            w.put(x, fl, z, 'glass_lb' if r.random() < .6 else None); w.put(x, fl + 1, z, 'glass_lb' if r.random() < .6 else None)
            w.put(x, fl + 2, z, 'sea_lantern' if r.random() < .12 else 'qz_c')
    # the door: an arch in the middle of the front
    fx = {'west': (x0, None), 'east': (x1, None), 'north': (None, z0), 'south': (None, z1)}[door_face]
    if fx[0] is not None: dx_, dz_ = fx[0], (z0 + z1) // 2
    else: dx_, dz_ = (x0 + x1) // 2, fx[1]
    for y in (GY + 1, GY + 2, GY + 3): w.put(dx_, y, dz_, None)
    w.put(dx_, GY + 4, dz_, 'gold_t' if roof == 'gold' else 'qz_c')
    # inside: a chest, an urn, a ladder up the back; every floor above furnished for what the house was
    w.chest((x0 + x1) // 2, GY + 1, z0 + 1 if door_face != 'north' else z1 - 1, table)
    w.put(x0 + 1, GY + 1, z1 - 1, r.choice(['pot_deco', 'barrel', 'bookshelf', 'lectern' if table == 'library' else 'pot_deco']))
    KIT = {'library': ['bookshelf', 'bookshelf', 'bookshelf2', 'lectern', 'mtable', 'pot_deco'],
           'temple': ['pot_deco', 'gold_t', 'qz_c', 'mtable', 'pot_deco', 'sea_lantern'],
           'tower': ['barrel', 'barrel', 'crate', 'mtable', 'pot_deco'],
           'house': ['barrel', 'mtable', 'chair', 'pot_deco', 'drawer', 'bookshelf', 'crate']}.get(table, ['barrel', 'pot_deco'])
    for fl in range(GY + 5, GY + h - 1, 5):
        spots = [(x0 + 1, z0 + 1), (x1 - 2, z1 - 1), (x0 + 1, z1 - 1), ((x0 + x1) // 2, (z0 + z1) // 2)]
        for (sx, sz) in spots[:2 + (W > 5)]:
            if w.get(sx, fl + 1, sz) == 0 and w.get(sx, fl, sz) != 0: w.put(sx, fl + 1, sz, r.choice(KIT))
        if r.random() < .3 and w.get(x0 + 2, fl + 1, z1 - 1) == 0: w.chest(x0 + 2, fl + 1, z1 - 1, table)    # an upper-floor chest
        if r.random() < .25: w.put(x1 - 2, fl + 1, z0 + 2, 'pickle'); w.mark(x1 - 2, fl + 1, z0 + 2, {'pickles': '2', 'waterlogged': 'true'})
    for y in range(GY + 1, GY + h):
        if w.get(x1 - 1, y, z0 + 1) in (0, ID['pris']): w.put(x1 - 1, y, z0 + 1, 'ladder')
    top = GY + h
    cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
    # the roof
    if roof in ('dome', 'gold'):
        Rx, Rz = W / 2 + .2, D / 2 + .2; Rh = min(W, D) * .55 + 1
        for x in range(x0 - 1, x1 + 2):
            for z in range(z0 - 1, z1 + 2):
                for k in range(0, int(Rh) + 2):
                    q = ((x - cx) / Rx) ** 2 + ((z - cz) / Rz) ** 2 + (k / Rh) ** 2
                    if q <= 1: w.put(x, top + k, z, 'gold_t' if roof == 'gold' and k > Rh * .45 else ('pris_d' if q > .55 else None))
        w.put(cx, top + int(Rh) + 1, cz, 'qz_p'); w.put(cx, top + int(Rh) + 2, cz, 'sea_lantern' if roof == 'dome' else 'gold_t')
    elif roof == 'copper':
        for k in range(0, max(W, D) // 2 + 2):
            for x in range(x0 - 1 + k, x1 + 2 - k):
                for z in range(z0 - 1 + k, z1 + 2 - k):
                    if x in (x0 - 1 + k, x1 + 1 - k) or z in (z0 - 1 + k, z1 + 1 - k): w.put(x, top + k, z, 'cu_o' if (x + z) % 3 else 'cu_ob')
    else:                                                     # stepped crown with corner pinnacles
        for k in range(3):
            for x in range(x0 + k, x1 + 1 - k):
                for z in range(z0 + k, z1 + 1 - k):
                    if x in (x0 + k, x1 - k) or z in (z0 + k, z1 - k): w.put(x, top + 1 + k, z, 'pris_d' if k % 2 else 'qz_b')
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)): w.put(x, top + 1, z, 'qz_p'); w.put(x, top + 2, z, 'sea_lantern')
    if ruin:                                                   # broken off: a jagged cut, the top tumbled down beside it
        cut = GY + int(h * r.uniform(.35, .75)); fallen = []
        for x in range(x0 - 1, x1 + 2):
            for z in range(z0 - 1, z1 + 2):
                c = cut + int(2.2 * math.sin(x * 1.3 + z * .7)) + r.randint(-1, 1)
                for y in range(c, top + 14):
                    v = w.get(x, y, z)
                    if v and v != ID['ladder']: fallen.append(v)
                    w.put(x, y, z, None)
        a = r.uniform(0, 6.28); ux, uz = math.cos(a), math.sin(a)
        for i, v in enumerate(fallen[::3]):
            d = r.uniform(W / 2 + 1, W / 2 + 7)
            x, z = cx + ux * d + r.uniform(-3, 3), cz + uz * d + r.uniform(-3, 3)
            y = GY + 1
            while w.get(x, y, z) and y < GY + 5: y += 1
            xi, yi, zi = int(round(x)), y, int(round(z))
            if 0 <= xi < w.X and 0 <= zi < w.Z: w.g[xi, yi, zi] = v


def statue(w, x, z, y0, face):
    """The Drowned King: a robed figure four times a man's height with a gold crown, holding a trident."""
    fx, fz = face; ux, uz = -fz, fx
    for k in range(3):                                        # plinth
        for a in range(-2, 3):
            for b in range(-2, 3): w.put(x + a, y0 + k, z + b, 'qz_b' if k < 2 else 'qz_c')
    base = y0 + 3
    for k in range(10):                                       # robe widening to the hem, body, shoulders
        rad = 1.6 - k * .09 if k < 7 else 1.0
        for a in range(-2, 3):
            for b in range(-2, 3):
                if a * a + b * b <= rad * rad + .3: w.put(x + a, base + k, z + b, 'pris_b' if k < 7 else 'pris')
    for s in (-1, 1): w.put(x + ux * 2 * s, base + 7, z + uz * 2 * s, 'pris')    # shoulders
    for k in range(2):                                        # head
        for a in (-1, 0, 1):
            for b in (-1, 0, 1):
                if abs(a) + abs(b) < 2 or k == 0: w.put(x + a, base + 10 + k, z + b, V('minecraft:smooth_stone'))
    for a in (-1, 0, 1):                                      # crown
        for b in (-1, 0, 1):
            if abs(a) == 1 or abs(b) == 1: w.put(x + a, base + 12, z + b, 'gold_t')
    w.put(x, base + 13, z, 'gold_t')
    tx, tz = x + ux * 3, z + uz * 3                           # trident
    for k in range(-1, 14): w.put(tx, base + k, tz, V('minecraft:prismarine_wall'))
    for s in (-1, 0, 1): w.put(tx + fx * s, base + 13, tz + fz * s, 'gold_t'); w.put(tx + fx * s, base + 14, tz + fz * s, V('minecraft:prismarine_wall'))
    w.put(x + ux * 3, base + 6, z + uz * 3, 'pris')           # the hand


def build(seed=31):
    S, Y = 176, 64
    GY = 16
    w = Town(S, Y, S, seed); r = w.rnd; w.GY = GY
    C = S // 2; ph = r.uniform(0, 6.28)
    def xt(z): return C - 2 + 8 * math.sin(z / 29 + ph)
    def hw(z, y): return 9 - (GY - y) * .2                    # trench half-width narrows with depth
    # seabed with the trench cut through it, its walls layered dark rock with glowing seams
    H = dk.seabed(w, GY, 1.2)
    deep = 3
    for x in range(S):
        for z in range(S):
            d = abs(x - xt(z))
            if d < 12:
                for y in range(deep, GY + 3):
                    if d < hw(z, y): w.put(x, y, z, None)
                    elif w.get(x, y, z) or y < GY: w.put(x, y, z, r.choice(['pris_d', V('minecraft:deepslate'), V('minecraft:tuff'), V('minecraft:deepslate')]))
                if d < hw(z, deep):
                    w.put(x, deep - 1, z, V('minecraft:ochre_froglight') if r.random() < .14 else V('minecraft:basalt') if r.random() < .6 else V('minecraft:blackstone'))   # glows like magma, no bubbles or burns
                    for y in range(0, deep - 1): w.put(x, y, z, V('minecraft:basalt'))
    # glowing seams and crystals on the trench walls
    for z in range(S):
        for y in range(deep, GY):
            for sgn in (-1, 1):
                x = int(round(xt(z) + sgn * (hw(z, y) + .5)))
                if 0 <= x < S and r.random() < .1:
                    w.put(x, y, z, r.choice([V('minecraft:verdant_froglight'), V('minecraft:ochre_froglight'), 'sea_lantern', V('minecraft:amethyst_block')]))
                    xi = int(round(xt(z) + sgn * (hw(z, y) - .5)))
                    if r.random() < .4 and w.get(xi, y, z) == 0: w.put(xi, y, z, 'lichen')
    occ = np.zeros((S, S), np.int8)
    for x in range(S):
        for z in range(S):
            if abs(x - xt(z)) < 12: occ[x, z] = 9
    pave = [ID[k] for k in ('pris_b', 'pris_b', 'qz_b', 'pris', 'sqz')]
    def lay(x, z, main=False):
        x, z = int(round(x)), int(round(z))
        if 0 <= x < S and 0 <= z < S and occ[x, z] != 9:
            w.g[x, H[x, z], z] = ID['sqz'] if main and (x + z) % 2 else pave[(x * 3 + z) % len(pave)]
            occ[x, z] = 1
            for y in range(H[x, z] + 1, GY + 1): w.put(x, y, z, None)
    def ground(x, z): return GY
    # flatten the city floor to GY
    for x in range(S):
        for z in range(S):
            if occ[x, z] == 9: continue
            for y in range(0, GY):
                if w.get(x, y, z) == 0: w.put(x, y, z, 'sand')
            for y in range(GY, GY + 3): w.put(x, y, z, None)
            w.put(x, GY - 1, z, 'sand')
            H[x, z] = GY - 1
    # ---- streets of the Tidewards: avenues that follow the trench rim, cross streets down to it
    for off in (17, 39, 61):
        for z in np.arange(4, S - 4, .5):
            for b in range(-1, 2 + (off == 17)): lay(xt(z) - off + b, z, off == 17)
    crossz = [C - 52, C - 26, C, C + 26, C + 52]
    for z0 in crossz:
        for x in np.arange(4, C + 10, .5):
            for b in range(-1, 2): lay(x, z0 + b + math.sin(x / 9) * 1.5, z0 == C)
    # ---- the palace precinct on the far rim: a three-tier platform, a stair down to the King's Bridge
    px0 = int(max(xt(z) for z in range(S))) + 14; px1 = S - 8
    pz0, pz1 = C - 40, C + 40
    tiers = [(px0, pz0, px1, pz1, 0), (px0 + 6, pz0 + 6, px1 - 4, pz1 - 6, 4), (px0 + 12, pz0 + 13, px1 - 9, pz1 - 13, 8)]
    for (a0, b0, a1, b1, hgt) in tiers:
        for x in range(a0, a1 + 1):
            for z in range(b0, b1 + 1):
                edge = x in (a0, a1) or z in (b0, b1)
                for y in range(GY, GY + hgt + 1): w.put(x, y, z, 'pris_d' if edge and (x + z) % 4 == 0 else 'pris_b')
                w.put(x, GY + hgt, z, 'qz_b' if edge else ('sqz' if (x // 3 + z // 3) % 2 else 'pris'))
                if edge and (x + z) % 2 == 0: w.put(x, GY + hgt + 1, z, V('minecraft:prismarine_wall'))
                occ[x, z] = 7
    for i, (a0, b0, a1, b1, hgt) in enumerate(tiers[1:]):       # stairs up the front of each tier
        prev = tiers[i][4]
        for k in range(prev, hgt + 1):
            for z in range(C - 3, C + 4):
                x = a0 - (hgt - k)
                for y in range(GY, GY + k + 1): w.put(x, y, z, 'qz_b' if y == GY + k else 'pris_b')
                for y in range(GY + k + 1, GY + k + 4): w.put(x, y, z, None)
    # the hall: a colonnade of quartz pillars round a hall of dark prismarine, then the glass crown on its roof
    a0, b0, a1, b1, top0 = tiers[2][0] + 3, tiers[2][1] + 3, tiers[2][2] - 3, tiers[2][3] - 3, GY + 8
    hh = 10
    for x in range(a0, a1 + 1):
        for z in range(b0, b1 + 1):
            edge = x in (a0, a1) or z in (b0, b1)
            for y in range(top0 + 1, top0 + hh + 1):
                if edge: w.put(x, y, z, 'qz_p' if (x - a0) % 4 == 0 or (z - b0) % 4 == 0 else (None if top0 + 2 < y < top0 + hh - 1 else 'pris_d'))
            w.put(x, top0 + hh + 1, z, 'gold_t' if edge else 'pris_d')
    for z in range(C - 1, C + 2):
        for y in range(top0 + 1, top0 + 6): w.put(a0, y, z, None)
    for x in range(a0 + 3, a1 - 2, 5):                         # hanging lights in the hall
        for z in (C - 5, C + 5):
            for y in range(top0 + hh - 2, top0 + hh + 1): w.put(x, y, z, 'chain')
            w.put(x, top0 + hh - 3, z, 'sea_lantern')
    w.chest(a1 - 2, top0 + 1, C - 3, 'treasury'); w.chest(a1 - 2, top0 + 1, C + 3, 'temple')
    w.put(a1 - 3, top0 + 1, C, 'lectern')
    w.put(a0 + 3, top0 + 1, C - 6, 'spawner'); w.spawns.append((a0 + 3, top0 + 1, C - 6, 'minecraft:guardian'))
    w.put(a0 + 3, top0 + 1, C + 6, 'spawner'); w.spawns.append((a0 + 3, top0 + 1, C + 6, 'minecraft:guardian'))
    # the glass crown: a ribbed glass dome with air inside, a door in its side, the gold throne
    cx, cz, cy = (a0 + a1) // 2, C, top0 + hh + 1; R = 8
    for x in range(cx - R - 1, cx + R + 2):
        for z in range(cz - R - 1, cz + R + 2):
            for k in range(0, R + 2):
                d = math.sqrt((x - cx) ** 2 + (z - cz) ** 2 + (k * 1.15) ** 2)
                if d < R - .7:
                    w.put(x, cy + k, z, 'airx' if k > 0 else 'gold_t' if math.hypot(x - cx, z - cz) < 2 else 'sqz')
                elif d < R + .5:
                    rib = abs(((math.atan2(z - cz, x - cx) / (2 * math.pi) * 10) % 1) - .5) > .42
                    w.put(x, cy + k, z, 'gold_t' if rib or k == 0 else 'glass')
    w.put(cx, cy + int(R / 1.15) + 1, cz, 'sea_lantern')
    for y in (cy + 1, cy + 2): w.put(cx - R + .2, y, cz, 'door_w')
    for (dx, dz) in ((0, 0), (1, 0), (0, -1), (0, 1)):        # the throne
        w.put(cx + 3 + dx, cy + 1, cz + dz, 'gold_t')
    w.put(cx + 4, cy + 2, cz, 'gold_t'); w.put(cx + 4, cy + 3, cz, 'gold_t'); w.put(cx + 3, cy + 2, cz - 1, 'gold_t'); w.put(cx + 3, cy + 2, cz + 1, 'gold_t')
    w.chest(cx + 1, cy + 1, cz + 3, 'throne'); w.chest(cx + 1, cy + 1, cz - 3, 'treasury'); w.put(cx - 2, cy + 1, cz, 'lectern')
    w.spawns.append((cx + 2, cy + 1, cz, 'drowned_king'))         # he is waiting still
    for (dz_, b) in ((-5, 'gold_t'), (5, 'gold_t')):
        w.put(cx + 3, cy + 1, cz + dz_, 'qz_p'); w.put(cx + 3, cy + 2, cz + dz_, 'sea_lantern')
    # ---- crossings: the King's Bridge on its arches between his statues, a broken bridge, the aqueduct
    def bridge(z0, broken=False):
        xa, xb = int(xt(z0) - 13), int(xt(z0) + 14) if not broken else int(xt(z0) + 14)
        for x in range(xa, xb + 1):
            mid = abs(x - xt(z0))
            if broken and mid < 4: continue
            for z in range(z0 - 2, z0 + 3):
                w.put(x, GY, z, 'pris_b' if abs(z - z0) < 2 else 'pris_d')
                if abs(z - z0) == 2: w.put(x, GY + 1, z, V('minecraft:prismarine_wall'))
            # the arch underneath
            under = GY - 1 - int(10 * (1 - (mid / 12) ** 2)) if mid < 12 else GY - 1
            for y in range(deep, GY):
                for z in range(z0 - 2, z0 + 3):
                    if y >= under or mid > 9:
                        if w.get(x, y, z) == 0: w.put(x, y, z, 'pris_b' if y < GY - 1 else 'qz_b')
        if broken:                                            # the fallen middle, lying in the chasm
            for k in range(40):
                x = xt(z0) + r.uniform(-5, 5); z = z0 + r.uniform(-4, 4); y = deep
                while w.get(x, y, z) and y < GY: y += 1
                w.put(x, y, z, r.choice(['pris_b', 'pris_d', 'qz_b']))
    bridge(C); bridge(C - 30, broken=True)
    for (x, z) in ((int(xt(C) - 12), C - 1), (int(xt(C) - 12), C + 1), (px0 + 2, C - 2), (px0 + 2, C + 2)):
        w.spawns.append((x, GY + 1 if x < px0 else GY + 1, z, 'drowned_guard'))
    statue(w, int(xt(C) - 15), C - 6, GY, (1, 0)); statue(w, int(xt(C) - 15), C + 6, GY, (1, 0))
    statue(w, int(xt(C) + 16), C - 6, GY, (-1, 0)); statue(w, int(xt(C) + 16), C + 6, GY, (-1, 0))
    for x in range(int(xt(C) - 13), px0 + 1):
        for z in range(C - 2, C + 3):
            if occ[x, z] == 0: w.put(x, GY - 1, z, 'qz_b'); occ[x, z] = 1
    az = C + 64                                                 # the aqueduct, west to east across everything
    for x in range(2, S - 2):
        top = GY + 15
        pier = (x % 9) in (0, 1)
        for y in range(deep if abs(x - xt(az)) < 12 else GY, top + 1):
            arch_y = top - 3 - int(4 * math.sin(((x % 9) - 1) / 8 * math.pi)) if not pier else 0
            if pier or y >= arch_y:
                for z in (az - 1, az, az + 1):
                    if pier or y >= arch_y: w.put(x, y, z, 'pris_b' if y < top - 1 else 'qz_b')
        for z in (az - 1, az + 1): w.put(x, top + 1, z, 'pris_d')
        w.put(x, top + 1, az, 'sea_lantern' if x % 18 == 0 else None)
        if pier:
            for z in (az - 1, az, az + 1): occ[x, z] = 8
    occ[:, az - 2:az + 3] = np.maximum(occ[:, az - 2:az + 3], 8)
    # ---- the Tidewards' houses, packed along the streets
    from scipy.ndimage import distance_transform_edt
    paved = occ == 1
    dist, (ix, iz) = distance_transform_edt(~paved, return_indices=True)
    cand = [(x, z) for x in range(3, S - 3) for z in range(3, S - 3) if occ[x, z] == 0 and 2 <= dist[x, z] <= 9 and x < C + 8]
    r.shuffle(cand)
    tables = ['house'] * 6 + ['library', 'tower', 'temple']
    n = 0
    def free(x0, z0, x1, z1):
        if x0 < 2 or z0 < 2 or x1 >= S - 2 or z1 >= S - 2: return False
        return bool((occ[x0 + 1:x1, z0 + 1:z1] == 0).all() and (occ[x0:x1 + 1, z0:z1 + 1] <= 1).all())
    for (x, z) in cand:
        if occ[x, z] != 0: continue
        px, pz = ix[x, z], iz[x, z]; vx, vz = px - x, pz - z
        Wd, D = r.choice(((5, 5), (5, 7), (7, 7), (7, 9), (6, 6), (9, 7)))
        if abs(vx) >= abs(vz):
            face = 'east' if vx > 0 else 'west'
            x0 = px - 1 - D if vx > 0 else px + 2; z0 = z - Wd // 2; x1, z1 = x0 + D - 1, z0 + Wd - 1
        else:
            face = 'south' if vz > 0 else 'north'
            z0 = pz - 1 - D if vz > 0 else pz + 2; x0 = x - Wd // 2; x1, z1 = x0 + Wd - 1, z0 + D - 1
        if not free(x0 - 1, z0 - 1, x1 + 1, z1 + 1): continue
        occ[x0 - 1:x1 + 2, z0 - 1:z1 + 2] = 5
        tall = r.randint(9, 19) if dist[x, z] < 5 else r.randint(7, 13)
        vhouse(w, x0, z0, x1 - x0 + 1, z1 - z0 + 1, tall, r.choice(ROOFS), face, r.random() < .38, r.choice(tables), GY - 1)
        n += 1
        if r.random() < .12:
            mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
            w.put(mx, GY + 1, mz, 'spawner'); w.spawns.append((mx, GY + 1, mz, 'minecraft:drowned'))
    # east-rim temples either side of the palace
    for (zq, face) in ((pz0 - 16, 'north'), (pz1 + 6, 'south')):
        if zq > 4 and zq + 10 < S - 4:
            vhouse(w, px0 + 6, zq, 13, 10, 14, 'gold', 'west', False, 'temple', GY - 1)
    # lamps along the avenue, the sea moving back in
    for z in range(6, S - 6, 11):
        x = int(xt(z) - 15)
        if 0 < x < S and occ[x, z] in (0, 1):
            for y in (GY, GY + 1, GY + 2): w.put(x, y, z, V('minecraft:prismarine_wall'))
            w.put(x, GY + 3, z, 'sea_lantern')
    dk.overgrow(w, density=.05, kelp_p=.02, pickle_p=.015, encrust=.025, keep_clear=lambda x, z: occ[x, z] == 1)
    w.sea = True; w.fixes = fixups.all_fixes(w)
    for _ in range(5): w.spawns.append((r.randint(10, S - 10), GY + 12, r.randint(10, S - 10), 'glow_squid'))
    for _ in range(5): w.spawns.append((r.randint(10, S - 10), GY + 5, r.randint(10, S - 10), 'tropical_fish'))
    w.stats = dict(houses=n)
    return w


if __name__ == '__main__':
    import sys, rq
    w = build(); g = w.g
    print(w.stats, len(w.chests), g.shape)
    np.save('/home/claude/structures/velmara.npy', g)
    if 'see' in sys.argv:
        X, Y, Z = g.shape
        rq.see(g, '/tmp/velmara.jpg', True, views=[((-40, 110, -40), (X / 2, 10, Z / 2)), ((X / 2 - 30, 30, Z / 2 - 10), (X - 20, 26, Z / 2)), ((X / 2, 24, -10), (X / 2, 10, Z / 2))])
