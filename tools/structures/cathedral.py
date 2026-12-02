"""The Drowned Cathedral of Vel'Mara: a gothic cathedral sunk with the capital. Flooded, roof half fallen in,
kelp rising through the breaks toward the light. Altar hoard in the apse, a crypt beneath with the drowned dead."""
import numpy as np, math, random
from blocks import ID
from feywood2 import World

def generate(seed=13):
    X, Y, Z = 104, 52, 64
    w = World(X, Y, Z, seed); r = w.rnd; GY = 8; CZ = 32
    def stone(p_moss=.15):
        q = r.random()
        return 'ds_cb' if q < .16 else 'msb' if q < .16 + p_moss * .3 else 'cobble_m' if q < .2 + p_moss * .3 else 'ds_b'
    for x in range(X):
        for z in range(Z):
            h = GY - 1 + int(round(.7 * math.sin(x * .12) * math.cos(z * .17)))
            for y in range(0, h + 1): w.put(x, y, z, 'sand' if y >= h - 1 else 'gravel')
    def pointed(u, v, half, spring, top):
        """Inside a pointed (gothic) opening of half-width `half`, sides rising to `spring`, apex at `top`."""
        if v < 0 or abs(u) > half: return False
        if v <= spring: return True
        t = (v - spring) / max(1, top - spring)
        return abs(u) <= half * (1 - t ** 1.4) and t <= 1
    # ---------------- plan: nave x 14..78, aisles either side, transept at x 56..66, apse to x 88
    N0, N1, T0, T1, A = 14, 78, 54, 66, 88
    NW, AW = 6, 11            # nave half-width, aisle outer half-width
    TW = 19                   # transept half-length
    WH, NH = 14, 25           # aisle wall height, nave wall height
    def in_plan(x, z, hw_extra=0):
        if N0 <= x <= N1 and abs(z - CZ) <= AW + hw_extra: return True
        if T0 <= x <= T1 and abs(z - CZ) <= TW + hw_extra: return True
        if N1 < x and math.hypot(x - N1, z - CZ) <= AW + hw_extra: return True       # the apse
        return False
    # floors: checker of tiles and polished slate; crypt beneath the crossing
    for x in range(X):
        for z in range(Z):
            if in_plan(x, z, 1):
                for y in range(GY - 7, GY + 1): w.put(x, y, z, 'ds_t')
                w.put(x, GY, z, 'ds_p' if (x + z) % 2 else 'ds_t')
    # walls: outer aisle walls and the apse, with lancet windows
    for x in range(X):
        for z in range(Z):
            if not in_plan(x, z, 1) or in_plan(x, z, 0): continue
            for y in range(GY + 1, GY + WH + 1): w.put(x, y, z, stone())
    def windows():
        for x in range(N0 + 4, N1 - 1, 6):
            if T0 - 2 <= x <= T1 + 2: continue
            for sg in (-1, 1):
                z = CZ + sg * (AW + 1)
                for u in range(-2, 3):
                    for v in range(0, 10):
                        if pointed(u, v, 1.6, 5, 9):
                            if r.random() < .25: w.put(x + u, GY + 3 + v, z, None)           # broken panes
                            else: w.put(x + u, GY + 3 + v, z, 'sg_blue' if (u + v) % 3 else 'sg_purple')
        for k in range(8):                                                              # apse windows
            a = -math.pi / 2 + (k + .5) / 8 * math.pi; x = N1 + math.cos(a) * (AW + 1); z = CZ + math.sin(a) * (AW + 1)
            for v in range(0, 10):
                if pointed(0, v, 1, 5, 9): w.put(x, GY + 3 + v, z, 'sg_red' if v > 6 else 'sg_blue')
    windows()
    # transept end walls with rose windows
    for sg in (-1, 1):
        z = CZ + sg * (TW + 1)
        for x in range(T0 - 1, T1 + 2):
            for y in range(GY + 1, GY + WH + 9): w.put(x, y, z, stone())
        cx, cy = (T0 + T1) / 2, GY + WH
        for x in range(T0, T1 + 1):
            for y in range(GY + 4, GY + WH + 9):
                d = math.hypot(x - cx, (y - cy))
                if d < 4.6: w.put(x, y, z, 'sg_cyan' if d < 1.2 else 'sg_blue' if int(math.atan2(y - cy, x - cx) * 8 / math.pi) % 2 else 'sg_purple' if d > 2.4 else 'ds_c')
    # nave arcade: pillars with pointed arches, clerestory walls above them
    for x in range(N0, N1 + 1):
        for sg in (-1, 1):
            z = CZ + sg * NW
            pillar = (x - N0) % 6 == 0
            crossing = T0 <= x <= T1
            for y in range(GY + 1, GY + NH + 1):
                if crossing and y < GY + NH - 4: continue
                bay = ((x - N0) % 6) - 3
                if y < GY + WH - 2 and not pillar and pointed(bay, y - GY - 1, 2.4, 6, WH - 3): continue      # arch openings
                w.put(x, y, z, 'ds_p' if pillar else stone(.08))
            if pillar and not crossing:                                     # pillar capitals
                w.put(x, GY + 8, z + sg, 'ds_c'); w.put(x, GY + 8, z - sg, 'ds_c')
            if (x - N0) % 6 == 3 and not crossing:                          # clerestory windows
                for v in range(0, 7):
                    if pointed(0, v, 1, 3, 6): w.put(x, GY + WH + 3 + v, z, 'sg_purple' if v < 4 else 'sg_blue')
    # flying buttresses: piers outside the aisles, arches leaping up to the clerestory, pinnacles on top
    for x in range(N0 + 6, N1 + 1, 6):
        if T0 - 1 <= x <= T1 + 1: continue
        for sg in (-1, 1):
            if x == 42 and sg == 1: continue                                     # one has fallen
            pz = CZ + sg * (AW + 4)
            for y in range(GY + 1, GY + WH + 5):
                for dz in (0, sg):
                    for dx in (0, 1): w.put(x + dx, y, pz + dz, 'ds_p' if y > GY + WH else stone(.05))
            for k in range(3): w.put(x, GY + WH + 5 + k, pz, 'ds_p' if k < 2 else 'ds_c')
            for z in range(AW + 1, AW + 4): 
                for dx in (0, 1): w.put(x + dx, GY + WH - 2, CZ + sg * z, 'ds_b')
            for t in np.arange(0, 1.001, .04):                                    # the flying arch
                zz = (AW + 3.5) * (1 - t) + (NW + 1.5) * t
                yy = GY + WH + 3 + (NH - WH - 4) * t + 3.2 * math.sin(t * math.pi) * .9
                for dx in (0, 1): w.put(x + dx, yy, CZ + sg * zz, 'ds_b'); w.put(x + dx, yy - 1, CZ + sg * zz, 'ds_b' if t > .15 else 'ds_p')
    # aisle roofs (flat, slate) and the nave vault (stepped pointed roof); some of it has fallen in
    holes = [((40, CZ), 8), ((70, CZ + 6), 5), ((26, CZ - 2), 4)]
    def broken(x, z): return any(math.hypot(x - hx, z - hz) < hr + r.random() * 2 for (hx, hz), hr in holes)
    for x in range(X):
        for z in range(Z):
            if not in_plan(x, z, 1): continue
            dz = abs(z - CZ); apse = x > N1
            if dz > NW and not (T0 <= x <= T1) and not apse:
                if not broken(x, z): w.put(x, GY + WH + 1, z, 'ds_t')
            else:
                half = TW + 1 if T0 <= x <= T1 and dz > NW else NW + 1
                ridge = GY + NH + 7
                yv = ridge - int(dz * 7 / (NW + 1)) if not (T0 <= x <= T1 and dz > NW) else GY + WH + 8 - int((dz - NW) * .45)
                if apse: yv = GY + WH + 6 - int(math.hypot(x - N1, z - CZ) * .5)
                if broken(x, z): continue
                w.put(x, yv, z, 'ds_t'); w.put(x, yv - 1, z, 'ds_b')
    # rubble mound under the big hole, and a fallen pillar
    for _ in range(180):
        x, z = 40 + r.gauss(0, 3.5), CZ + r.gauss(0, 3)
        y = GY + 1
        while w.get(x, y, z) and y < GY + 8: y += 1
        w.put(x, y, z, r.choice(['ds_b', 'ds_cb', 'ds_t', 'cobble_m', 'gravel']))
    # ---------------- west front: great door, rose window, two towers (one fallen)
    for z in range(CZ - AW - 1, CZ + AW + 2):
        for y in range(GY + 1, GY + NH + 9):
            u = z - CZ; v = y - GY - 1
            if not (y <= GY + WH + 1 or (abs(u) <= NW + 1 and y <= GY + NH + 7 - abs(u))): continue
            if pointed(u, v, 3, 5, 10): continue                                  # the great door
            d = math.hypot(u, y - (GY + 19))
            if d < 5.6:
                if d < 1.3: w.put(N0 - 1, y, z, 'ds_c')
                elif d < 4.6: w.put(N0 - 1, y, z, 'sg_purple' if int((math.atan2(y - GY - 19, u) + 3.2) * 8 / math.pi) % 2 else 'sg_blue')
                else: w.put(N0 - 1, y, z, 'ds_p')
                continue
            w.put(N0 - 1, y, z, 'ds_p' if abs(u) in (4, 5) and v < 12 else stone())
            if abs(u) == 4 and v < 12: w.put(N0 - 2, y, z, 'ds_p')                 # jambs framing the door
    for y in range(GY + NH + 8, GY + NH + 12): w.put(N0 - 1, y, CZ, 'ds_p' if y < GY + NH + 11 else 'ds_c')   # gable finial
    for sg, height, top in ((-1, 30, True), (1, 19, False)):
        tz = CZ + sg * (AW - 2)
        for y in range(GY + 1, GY + height):
            for x in range(N0 - 8, N0):
                for z in range(tz - 4, tz + 5):
                    edge = x in (N0 - 8, N0 - 1) or z in (tz - 4, tz + 4)
                    if not top and y > GY + height - 5 and r.random() < (y - (GY + height - 5)) / 5: continue
                    if edge: w.put(x, y, z, 'ds_p' if (x in (N0 - 8, N0 - 1) and z in (tz - 4, tz + 4)) else stone())
                    elif y % 8 == 0: w.put(x, y, z, 'ds_t')
            if (y - GY) % 8 in (3, 4, 5, 6) and y > GY + 9:                     # belfry openings
                for z in range(tz - 1, tz + 2): w.put(N0 - 8, y, z, None); w.put(N0 - 1, y, z, None)
        if top:
            bx = N0 - 4
            for k in range(0, 12):                                                # a needle spire
                i0 = min(3, k // 3)
                for x in range(N0 - 8 + i0, N0 - i0):
                    for z in range(tz - 4 + i0, tz + 5 - i0):
                        if x in (N0 - 8 + i0, N0 - 1 - i0) or z in (tz - 4 + i0, tz + 4 - i0): w.put(x, GY + height + k, z, 'ds_t')
            for k in range(4): w.put(N0 - 4.5, GY + height + 12 + k, tz, 'ds_p' if k < 3 else 'ds_c')
            for (px, pz) in ((N0 - 8, tz - 4), (N0 - 1, tz - 4), (N0 - 8, tz + 4), (N0 - 1, tz + 4)):          # corner pinnacles
                for k in range(4): w.put(px, GY + height + k, pz, 'ds_p' if k < 3 else 'ds_c')
            w.put(bx, GY + 27, tz, 'chain'); w.put(bx, GY + 26, tz, 'bell')
            w.spawns.append((bx, GY + 17, tz, 'minecraft:drowned')); w.put(bx, GY + 17, tz, 'spawner')
    # the fallen spire, lying on the seabed beside the cathedral
    for k in range(22):
        cx, cz, cy = N0 - 20 + k * .9, CZ + AW + 14 + k * .35, GY + 1 + max(0, 3 - k * .12)
        s = max(1, 4 - k // 6)
        for dx in range(-s, s + 1):
            for dy in range(0, s * 2):
                if r.random() < .82: w.put(cx, cy + dy, cz + dx, 'ds_t' if dy % 3 else 'ds_b')
    # ---------------- inside: pews, altar in the apse, lectern
    for x in range(N0 + 3, T0 - 2, 2):
        if 34 < x < 46: continue                                                   # under the rubble
        for z in list(range(CZ - NW + 1, CZ - 1)) + list(range(CZ + 2, CZ + NW)):
            if r.random() < .85: w.put(x, GY + 1, z, 'pew')
    ax = N1 + 6
    for z in range(CZ - 2, CZ + 3):
        w.put(ax, GY + 1, z, 'ds_c'); w.put(ax, GY + 2, z, 'gold_t' if abs(z - CZ) < 2 else 'ds_p')
    w.chest(ax, GY + 3, CZ, 'altar'); w.put(ax, GY + 3, CZ - 2, 'pickle'); w.put(ax, GY + 3, CZ + 2, 'pickle')
    w.put(ax - 3, GY + 1, CZ + 3, 'lectern')
    for z in (CZ - 4, CZ + 4):
        for y in range(GY + 1, GY + 4): w.put(ax - 1, y, z, 'ds_p')
        w.put(ax - 1, GY + 4, z, 'sea_lantern')
    for x in range(N0 + 4, N1, 12):                                                  # sea lanterns hung down the nave
        if T0 - 2 <= x <= T1 + 2 or 34 < x < 46: continue
        for y in range(GY + NH - 2, GY + NH + 5): w.put(x, y, CZ, 'chain')
        w.put(x, GY + NH - 3, CZ, 'sea_lantern')
    # ---------------- crypt under the crossing: a stair down, sarcophagi, the drowned keepers
    cx0, cx1, cz0, cz1 = T0 - 2, T1 + 2, CZ - 8, CZ + 8
    for x in range(cx0, cx1 + 1):
        for z in range(cz0, cz1 + 1):
            for y in range(GY - 6, GY):
                edge = x in (cx0, cx1) or z in (cz0, cz1)
                w.put(x, y, z, 'ds_b' if edge else ('ds_t' if y == GY - 6 else 'water'))
    for x in range(cx0 + 2, cx1 - 1, 4):                                              # crypt pillars
        for z in (cz0 + 4, cz1 - 4):
            for y in range(GY - 5, GY): w.put(x, y, z, 'ds_p')
    for k, x in enumerate(range(cx0 + 3, cx1 - 2, 4)):                               # sarcophagi
        for z in (CZ - 2, CZ + 2):
            for dz in (0, 1): w.put(x, GY - 5, z + dz * (1 if z > CZ else -1), 'sstone'); w.put(x + 1, GY - 5, z + dz * (1 if z > CZ else -1), 'sstone')
    w.chest(cx1 - 2, GY - 5, CZ, 'crypt'); w.chest(cx0 + 2, GY - 5, CZ, 'crypt')
    for (x, z) in ((cx0 + 2, cz0 + 2), (cx1 - 2, cz1 - 2)):
        w.put(x, GY - 5, z, 'spawner'); w.spawns.append((x, GY - 5, z, 'minecraft:drowned'))
    for y in range(GY - 5, GY + 1):                                                    # the opening in the floor
        for x in (T0 + 4, T0 + 5): 
            for z in (CZ - 1, CZ, CZ + 1): w.put(x, y, z, 'water' if y < GY + 1 else None)
    # ---------------- the sea takes it back: kelp through the breaks, lichen, coral on the ridges, a graveyard
    for _ in range(140):
        x, z = r.uniform(1, X - 2), r.uniform(1, Z - 2)
        y = GY + 1
        while w.get(x, y, z) and y < Y - 2: y += 1
        if w.get(x, y - 1, z) in (ID['ds_t'], ID['ds_p'], ID['sand'], ID['gravel'], ID['cobble_m'], ID['ds_b']):
            if r.random() < .3 and (broken(x, z) or not in_plan(x, z, 1)):
                hgt = r.randint(8, 26)
                for k in range(hgt - 1):
                    if w.get(x, y + k, z): break
                    w.put(x, y + k, z, 'kelp')
                else: w.put(x, y + hgt - 1, z, 'kelp_top')
            else: w.put(x, y, z, r.choice(['seagrass', 'seagrass', 'pickle']))
    xs, ys, zs = np.nonzero(np.isin(w.g, [ID['ds_b'], ID['ds_cb'], ID['ds_t'], ID['ds_p'], ID['msb']]))
    for k in range(len(xs)):
        x, y, z = xs[k], ys[k], zs[k]
        if y < Y - 1 and w.g[x, y + 1, z] == 0 and y > GY + 10 and r.random() < .07:
            w.put(x, y + 1, z, r.choice(['f_tube', 'f_brain', 'f_horn', 'c_tube', 'c_brain', 'c_horn', 'c_fire', 'pickle']))
        elif r.random() < .003:
            for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if w.get(x + dx, y, z + dz) == 0: w.put(x + dx, y, z + dz, 'lichen'); break
    for k in range(14):                                                                 # the graveyard
        x, z = N0 + 4 + (k % 7) * 5, CZ - AW - 8 - (k // 7) * 4
        if r.random() < .2: continue
        w.put(x, GY + 1, z, 'ds_c' if r.random() < .5 else 'ds_t'); w.put(x, GY + 2, z, 'ds_b' if r.random() < .6 else None)
        if r.random() < .3: w.put(x + 1, GY + 1, z, 'skull')
    return w

if __name__ == '__main__':
    import json
    w = generate(); np.save('cathedral.npy', w.g)
    json.dump({'chests': w.chests, 'spawns': w.spawns}, open('cathedral_meta.json', 'w'))
    print(w.g.shape, int((w.g > 0).sum()), w.chests, w.spawns)
