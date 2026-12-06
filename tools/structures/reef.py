"""Pearlhollow: a reef town of Vel'Mara on a coral shelf.

The town stands on a reef that rises out of the seabed in an uneven shelf, its slopes a riot of living coral.
An avenue of pale sandstone runs the length of the shelf from a gate of whale bones to the conduit spire, with
curving lanes off it. The houses are shells: tall spiral conch towers striped pink and white, and low scallop houses
with ribbed, barrel-vaulted roofs. Every house holds its own air behind a door. In the middle is the pearl market
under striped canopies, and kelp grows in terraced beds down the southern slope."""
import math, numpy as np
from blocks import ID
from townhouse import V
from hilltown import Town, outline_fn, smooth
import deepkit as dk
import fixups

JOB = {'vill:fisherman': 'barrel', 'vill:librarian': 'lectern', 'vill:cartographer': 'cartography', 'vill:cleric': 'brewing', 'vill:shepherd': 'loom', 'vill:mason': 'stonecut'}
VEC = {(0, -1): 'north', (0, 1): 'south', (1, 0): 'east', (-1, 0): 'west'}

STRIPES = [('t_pink', 'calcite'), (V('minecraft:orange_terracotta'), 'calcite'), ('t_white', V('minecraft:light_blue_terracotta')),
           (V('minecraft:magenta_terracotta'), 't_white'), (V('minecraft:yellow_terracotta'), 'calcite')]


def conch(w, cx, cz, y0, H, R0, face, stripe, villager, table='house'):
    """A spiral shell tower: whorls that narrow toward a point, a raised spiral ridge in the stripe colour, a round door,
    portholes, floors joined by a ladder, and a pearl at the tip."""
    a_col, b_col = stripe; r = w.rnd
    turn = r.choice((-1, 1)) * .42
    for k in range(H):
        t = k / H; R = R0 * (1 - t) ** .75 + .6
        ox, oz = cx + math.cos(k * .3) * t * 1.2, cz + math.sin(k * .3) * t * 1.2        # the tip leans a little
        y = y0 + k
        for x in range(int(ox - R - 2), int(ox + R + 3)):
            for z in range(int(oz - R - 2), int(oz + R + 3)):
                d = math.hypot(x - ox, z - oz); a = math.atan2(z - oz, x - ox)
                ridge = ((a - k * turn) % (2 * math.pi)) < 1.1
                Ro = R + (.8 if ridge else 0)
                if d <= Ro + .5:
                    if d < R - 1.1 and k < H - 3 and k > 0: w.put(x, y, z, 'airx')
                    else: w.put(x, y, z, a_col if ridge else (b_col if k % 5 else 't_white'))
    w.put(cx + math.cos(H * .3) * 1.2, y0 + H, cz + math.sin(H * .3) * 1.2, 'pearl')
    # floor, ladder, door, portholes, furniture
    for x in range(int(cx - R0), int(cx + R0 + 1)):
        for z in range(int(cz - R0), int(cz + R0 + 1)):
            if math.hypot(x - cx, z - cz) < R0 - 1: w.put(x, y0, z, V('minecraft:smooth_sandstone'))
    fx, fz = face
    ux, uz = -fz, fx
    door = (int(round(cx + fx * (R0 - .2))), int(round(cz + fz * (R0 - .2))))
    for dy in (1, 2): w.put(door[0], y0 + dy, door[1], 'door_w')
    for k in (1, 2):
        w.put(door[0] - fx * k, y0 + 1, door[1] - fz * k, 'airx'); w.put(door[0] - fx * k, y0 + 2, door[1] - fz * k, 'airx')
    for k in (1, 2, 3):
        for dy in (1, 2): w.put(door[0] + fx * k, y0 + dy, door[1] + fz * k, None)
    w.put(door[0], y0 + 3, door[1], 'pearl')
    lx, lz = int(round(cx - fx * (R0 - 2))), int(round(cz - fz * (R0 - 2)))
    for y in range(y0 + 1, y0 + int(H * .55)): w.put(lx, y, lz, 'ladder')
    lad_back = (int(round(cx - fx * (R0 - 1))), int(round(cz - fz * (R0 - 1))))
    for y in range(y0 + 1, y0 + int(H * .55)):
        if w.get(lad_back[0], y, lad_back[1]) == ID['airx']: w.put(lad_back[0], y, lad_back[1], 'calcite')
    for fy in range(y0 + 5, y0 + int(H * .55), 5):                  # upper floors round the ladder well
        for x in range(int(cx - R0), int(cx + R0 + 1)):
            for z in range(int(cz - R0), int(cz + R0 + 1)):
                if w.get(x, fy, z) == ID['airx'] and (x, z) != (lx, lz): w.put(x, fy, z, 'deck')
        for (px, pz) in ((cx + ux * (R0 - .6), cz + uz * (R0 - .6)), (cx - ux * (R0 - .6), cz - uz * (R0 - .6))):
            w.put(px, fy + 2, pz, 'glass')
        # the first floor up is the bedroom, the ones above are store rooms
        first = fy == y0 + 5
        side = (int(ux), int(uz)) if abs(ux) + abs(uz) == 1 else (1, 0)
        fx1, fz1 = cx + side[0], cz + side[1]
        if first and w.get(fx1, fy + 1, fz1) == ID['airx'] and w.get(fx1 + side[0], fy + 1, fz1 + side[1]) == ID['airx']:
            w.put(fx1, fy + 1, fz1, V('minecraft:light_blue_bed')); w.put(fx1 + side[0], fy + 1, fz1 + side[1], V('minecraft:light_blue_bed'))
            w.mark(fx1, fy + 1, fz1, ('foot', VEC[side])); w.mark(fx1 + side[0], fy + 1, fz1 + side[1], ('head', VEC[side]))
            w.put(cx - side[0], fy + 1, cz - side[1], 'carpet_r')
        else:
            for (a, b_) in ((1, 0), (-1, 0)):
                q = (cx + side[0] * a * 1.6, cz + side[1] * a * 1.6)
                if w.get(q[0], fy + 1, q[1]) == ID['airx']: w.put(q[0], fy + 1, q[1], r.choice(['barrel', 'bookshelf', 'sack', 'pot_deco']))
    w.chest(cx + ux * (R0 - 2.2), y0 + 1, cz + uz * (R0 - 2.2), table)
    job = JOB.get(villager, r.choice(['barrel', 'pot_deco']))
    w.put(cx - ux * (R0 - 2.2), y0 + 1, cz - uz * (R0 - 2.2), job)
    w.put(cx + fx * 1.2, y0 + 1, cz + fz * 1.2, 'table') if w.get(cx + fx * 1.2, y0 + 1, cz + fz * 1.2) == ID['airx'] else None
    w.put(cx, y0 + 1, cz, 'carpet_r' if R0 > 3 else 'carpet')
    w.put(cx, y0 + 4, cz, 'sea_lantern')
    if villager:
        w.spawns.append((cx + ux * .5, y0 + 1, cz + uz * .5, villager))
        if r.random() < .35: w.spawns.append((cx - ux * .5, y0 + 1, cz - uz * .5, 'kid:x'))


def scallop(w, ox, oz, y0, Wd, D, face, stripe, villager, table='house'):
    """A scallop house: pale walls, coral corner pillars, a barrel-vaulted roof of striped ribs, its front edge
    scalloped like the rim of a shell; a door under a round window."""
    from buildings import Frame
    f = Frame(w, ox, oz, y0, face, Wd, D); r = w.rnd
    a_col, b_col = stripe
    c = (Wd - 1) / 2; Rv = c + .6; wall_h = 4
    for u in range(Wd):
        for v in range(D):
            edge = u in (0, Wd - 1) or v in (0, D - 1)
            f.put(u, v, 0, V('minecraft:smooth_sandstone'))
            for dy in range(1, wall_h + 1):
                if edge:
                    corner = u in (0, Wd - 1) and v in (0, D - 1)
                    f.put(u, v, dy, a_col if corner else ('calcite' if dy < wall_h else V('minecraft:cut_sandstone')))
                else: f.put(u, v, dy, 'airx')
            # the vault: rib colours alternate across the house, each rib running front to back
            h = math.sqrt(max(0, Rv * Rv - (u - c) ** 2))
            top = wall_h + int(round(h))
            for dy in range(wall_h + 1, top + 1):
                inside = (u not in (0, Wd - 1)) and v not in (0, D - 1) and dy < top
                f.put(u, v, dy, 'airx' if inside else (a_col if (u % 2 == 0) else b_col))
            if v in (0, D - 1):                                       # gable ends closed up to the vault
                for dy in range(wall_h + 1, top): f.put(u, v, dy, b_col if v == 0 else 'calcite')
            if v == 0 and u % 2 == 0: f.put(u, -1, top - 1, a_col)    # the scalloped lip
    for u in range(Wd):                                                # the hinge: a ridge cap of froglight pearls
        if u % 3 == 1 and Wd > 5: pass
    f.put(int(c), D - 1, wall_h + int(Rv) + 1, 'pearl')
    # door, round window, side portholes
    cu = int(c)
    f.put(cu, 0, 1, 'door_w'); f.put(cu, 0, 2, 'door_w')
    f.put(cu, 0, wall_h + 1, 'glass'); f.put(cu - 1, 0, wall_h + 1, 'glass_lb'); f.put(cu + 1, 0, wall_h + 1, 'glass_lb')
    for v in range(2, D - 2, 3):
        f.put(0, v, 2, 'glass'); f.put(Wd - 1, v, 2, 'glass')
    f.put(cu - 1, -1, 3, 'pearl'); f.put(cu + 1, -1, 3, 'pearl')
    # inside
    f.chest(1, D - 2, 1, table, face='front')
    f.bed(Wd - 2, D - 2, D - 3, face='back')                      # the bed against the back wall
    if Wd >= 9: f.bed(Wd - 3, D - 2, D - 3, face='back')          # a wider house sleeps two
    f.put(1, D - 3, 1, r.choice(['barrel', 'bookshelf', 'sack']))
    f.put(1, 2, 1, JOB.get(villager, r.choice(['barrel', 'smoker', 'loom'])))
    f.put(Wd - 2, 2, 1, r.choice(['table', 'pot_deco', 'composter']))
    f.put(Wd - 2, 1, 1, 'pot')
    for v in range(1, D - 3): f.put(cu, v, 1, 'carpet_r' if v % 2 else 'carpet') if v != 1 else None   # a runner from the door
    f.put(cu, D // 2, wall_h + int(Rv) - 1, 'sea_lantern')
    if villager:
        x, z = f.xz(cu, D // 2); w.spawns.append((x, y0 + 1, z, villager))
        if r.random() < .35: x, z = f.xz(cu, D // 2 + 1); w.spawns.append((x, y0 + 1, z, 'kid:x'))


def whale_gate(w, x0, z0, y0, L, axis_dir):
    """The bones of a great whale arching over the road: a spine, ribs down to the sand on both sides, the skull."""
    dx, dz = axis_dir
    for k in range(L):
        t = k / (L - 1)
        hy = y0 + 9 + int(round(2.5 * math.sin(t * math.pi)))
        sx, sz = x0 + dx * k, z0 + dz * k
        w.put(sx, hy, sz, 'bone_x' if dx else 'bone_z')
        if k % 2 == 0 and .12 < t < .9:
            span = 6 + 1.5 * math.sin(t * math.pi)
            for sgn in (-1, 1):
                for a in np.linspace(0, math.pi / 2, 18):
                    ox = -dz * sgn * span * math.sin(a); oz = dx * sgn * span * math.sin(a)
                    y = hy - (hy - y0) * (1 - math.cos(a))
                    w.put(sx + ox, y, sz + oz, 'bone')
    # skull at the far end
    ex, ez = x0 + dx * L, z0 + dz * L
    for ax in range(-3, 4):
        for ay in range(-2, 3):
            for az in range(-3, 4):
                if (ax / 3.5) ** 2 + (ay / 2.5) ** 2 + (az / 3.5) ** 2 < 1:
                    w.put(ex + dx * (ax + 2) - dz * az, y0 + 7 + ay, ez + dz * (ax + 2) + dx * az, 'bone')
    # inside the skull: a hollow with an old diver's hoard, reached through the eye socket
    hx, hz = ex + dx * 2, ez + dz * 2
    for a in (-1, 0, 1):
        for b in (0, 1):
            for c in (-1, 0, 1): w.put(hx + a * (1 if dx else 0) - c * dz, y0 + 6 + b, hz + a * (1 if dz else 0) + c * dx, None)
    for k in range(2, 5): w.put(hx - dz * k, y0 + 7, hz + dx * k, None)
    w.chest(hx, y0 + 6, hz, 'whale'); w.put(hx, y0 + 5, hz, 'bone')
    w.put(hx + dx, y0 + 6, hz + dz, 'pickle'); w.mark(hx + dx, y0 + 6, hz + dz, {'pickles': '3', 'waterlogged': 'true'})
    for k in range(4):                                         # the jaw resting on the sand
        w.put(ex + dx * (4 + k) - dz * 2, y0 + 1, ez + dz * (4 + k) + dx * 2, 'bone_x' if dx else 'bone_z')
        w.put(ex + dx * (4 + k) + dz * 2, y0 + 1, ez + dz * (4 + k) - dx * 2, 'bone_x' if dx else 'bone_z')


def spire(w, cx, cz, y0, H):
    """The conduit spire: a twisting prismarine needle on a coral plinth, the conduit caged in its frame near the top
    where the whole town can breathe by it, and copper fins down its sides."""
    r = w.rnd
    for k in range(H):
        t = k / H; R = 3.6 * (1 - t) + .8
        for x in range(int(cx - 5), int(cx + 6)):
            for z in range(int(cz - 5), int(cz + 6)):
                d = math.hypot(x - cx, z - cz); a = math.atan2(z - cz, x - cx)
                fin = abs(((a + k * .22) % (math.pi / 2)) - math.pi / 4) < .2 and d < R + 1.4
                if d <= R or fin:
                    w.put(x, y0 + k, z, 'pris_d' if fin else ('pris_b' if (k // 3) % 2 else 'pris'))
    for k in range(0, H, 4): w.put(cx, y0 + k, cz, 'sea_lantern')
    top = y0 + H
    w.put(cx, top, cz, 'pris_b')                              # the needle runs on into the frame
    dk.conduit(w, cx, top + 3, cz)
    # the keeper's offering box at the foot of the spire, between two lamps
    w.chest(cx - 6, y0 + 1, cz, 'spire')
    for s_ in (-1, 1):
        for y in (y0 + 1, y0 + 2): w.put(cx - 6, y, cz + s_ * 2, V('minecraft:prismarine_wall'))
        w.put(cx - 6, y0 + 3, cz + s_ * 2, 'sea_lantern')
    for k in range(3): w.put(cx, top + 6 + k, cz, V('minecraft:prismarine_wall'))
    w.put(cx, top + 9, cz, 'pearl')


def coral_tree(w, x, y, z, r):
    """A branching tree of coral blocks with fans on its tips."""
    h = r.randint(3, 6); col = r.choice(dk.CORAL)
    for k in range(h): w.put(x, y + k, z, col)
    for _ in range(r.randint(2, 4)):
        dx, dz = r.choice(((1, 0), (-1, 0), (0, 1), (0, -1)))
        by = y + r.randint(1, h - 1); c2 = r.choice(dk.CORAL)
        for k in (1, 2):
            w.put(x + dx * k, by + k - 1, z + dz * k, c2)
        w.put(x + dx * 2, by + 2, z + dz * 2, r.choice(dk.plants()))
    w.put(x, y + h, z, r.choice(dk.plants()) if r.random() < .7 else 'pickle')


def arch(w, x0, z0, a, y0, r):
    """A natural reef arch: a curved span of coral and calcite leaning out from the shelf."""
    col = r.choice(dk.CORAL); ux, uz = math.cos(a), math.sin(a); L = r.uniform(10, 16); Hh = r.uniform(7, 11)
    for t in np.linspace(0, 1, 60):
        cx, cz = x0 + ux * L * t, z0 + uz * L * t
        cy = y0 - 4 * t + Hh * math.sin(t * math.pi)
        rad = 1.6 - .5 * math.sin(t * math.pi)
        for dx in range(-2, 3):
            for dy in range(-2, 3):
                for dz in range(-2, 3):
                    if dx * dx + dy * dy + dz * dz <= rad * rad + .3:
                        w.put(cx + dx, cy + dy, cz + dz, col if (dx + dy + dz) % 4 else 'calcite')


def build(seed=21):
    S, Y, GY = 150, 46, 8
    w = Town(S, Y, S, seed); r = w.rnd; w.GY = GY
    C = S // 2
    Rf = outline_fn(38, r, (.16, .10, .07), 1.3)
    shelf = GY + 7
    pp = [r.uniform(0, 6.28) for _ in range(3)]
    def patch(x, y, z):
        n = math.sin(x * .23 + pp[0]) + math.cos(z * .21 + pp[1]) + math.sin(y * .5 + x * .07 + pp[2])
        if abs(n) < .35: return 'calcite'
        return dk.CORAL[int((n + 3) * 1.4) % 5]
    H = dk.seabed(w, GY, 1.3, skip=lambda x, z: math.hypot(x - C, z - C) < Rf(math.atan2(z - C, x - C)) + 9)
    inside = np.zeros((S, S), bool)
    # the reef: a shelf of coral rock whose sides slope away in bands of coral
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C); Rw = Rf(a)
            if d < Rw: top = shelf; inside[x, z] = d < Rw - 3
            elif d < Rw + 9: top = int(round(shelf - (shelf - H[x, z]) * smooth((d - Rw) / 9) + r.uniform(-.6, .6)))
            else: continue
            for y in range(0, top + 1):
                if y < top - 3: b = 'sand'
                elif d >= Rw - 1: b = patch(x, y, z)
                else: b = r.choice(['ssand', 'sand', 'sand', 'calcite'])
                w.put(x, y, z, b)
    occ = np.zeros((S, S), np.int8)
    occ[~inside] = 9
    pave_main, pave = V('minecraft:smooth_sandstone'), V('minecraft:cut_sandstone')
    def lay(x, z, main):
        x, z = int(round(x)), int(round(z))
        if 0 <= x < S and 0 <= z < S and inside[x, z]:
            w.put(x, shelf, z, pave_main if main or r.random() < .7 else pave); occ[x, z] = 1
    # the avenue along the long axis, gently snaking, and lanes curling off it
    ax_len = 50
    av = []
    for k in np.arange(-ax_len, ax_len, .5):
        x = C + k; z = C + math.sin(k / 17) * 4
        av.append((x, z))
        for b in range(-2, 3): lay(x, z + b, True)
    lanes = []
    for k0 in range(-40, 41, 20):
        for sgn in (-1, 1):
            x, z = C + k0 + r.randint(-2, 2), C + math.sin(k0 / 17) * 4
            bend = r.uniform(-.35, .35); L = []
            for st in range(60):
                x += math.sin(bend * st / 10) * .5; z += sgn * .5
                if not (0 <= int(x) < S and 0 <= int(z) < S) or not inside[int(x), int(z)]: break
                for b in (-1, 0, 1): lay(x + b, z, False)
                L.append((x, z))
            lanes.append((L, sgn))
    # the market square in the middle: a lozenge of paving, striped stalls, a coral garden in the centre
    mx, mz = C - 4, int(C + math.sin(-4 / 17) * 4)
    for x in range(mx - 11, mx + 12):
        for z in range(mz - 8, mz + 9):
            if abs(x - mx) / 11 + abs(z - mz) / 8 <= 1 and inside[x, z]:
                w.put(x, shelf, z, 'calcite' if (x + z) % 2 else pave_main); occ[x, z] = 2
    for (sx, sz, cols) in ((mx - 7, mz - 3, ('w_red', 'w_white')), (mx + 6, mz - 3, ('w_blue', 'w_white')), (mx - 7, mz + 3, ('w_yellow', 'w_white')),
                           (mx + 6, mz + 3, ('w_green', 'w_white'))):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                for y in (shelf + 1, shelf + 2, shelf + 3):
                    if abs(dx) == 1 and abs(dz) == 1: w.put(sx + dx, y, sz + dz, V('minecraft:prismarine_wall'))
                w.put(sx + dx, shelf + 4, sz + dz, cols[(dx + dz) % 2])
        w.put(sx, shelf + 1, sz, 'barrel'); w.put(sx + 1, shelf + 1, sz, 'crate'); w.chest(sx - 1, shelf + 1, sz, 'market')
    for (dx, dz) in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)): w.put(mx + dx, shelf + 1, mz + dz, r.choice(dk.CORAL))
    w.put(mx, shelf + 2, mz, 'pearl')
    # the conduit spire at the east end of the avenue, the whale gate at the west end
    ex_, ez_ = av[-1]; spire(w, int(ex_) - 6, int(ez_), shelf, 13)
    for x in range(int(ex_) - 12, int(ex_)):
        for z in range(int(ez_) - 6, int(ez_) + 7): occ[min(S - 1, max(0, x)), min(S - 1, max(0, z))] = 3
    wx, wz = av[0]; whale_gate(w, int(wx) - 14, int(wz), H[int(wx) - 14, int(wz)] if int(wx) - 14 >= 0 else GY, 22, (1, 0))
    # houses along the lanes and the avenue
    jobs = ['vill:fisherman', 'vill:fisherman', 'vill:librarian', 'vill:cartographer', 'vill:cleric', 'vill:shepherd', 'vill:mason', None]
    def free(x0, z0, x1, z1):
        if x0 < 2 or z0 < 2 or x1 >= S - 2 or z1 >= S - 2: return False
        return bool((occ[x0 + 1:x1, z0 + 1:z1] == 0).all() and (occ[x0:x1 + 1, z0:z1 + 1] <= 1).all())
    placed = []
    from scipy.ndimage import distance_transform_edt
    paved = (occ == 1) | (occ == 2)
    dist, (ix, iz) = distance_transform_edt(~paved, return_indices=True)
    cand = [(x, z) for x in range(3, S - 3) for z in range(3, S - 3) if inside[x, z] and 3 <= dist[x, z] <= 8]
    r.shuffle(cand)
    for (x, z) in cand:
        if occ[x, z] != 0: continue
        px, pz = ix[x, z], iz[x, z]; vx, vz = px - x, pz - z
        if abs(vx) >= abs(vz): sx, sz = (1 if vx > 0 else -1), 0
        else: sx, sz = 0, (1 if vz > 0 else -1)
        # (sx, sz) points from the house toward its street
        if r.random() < .45:
            R0 = r.choice((4, 4, 5, 3)); 
            cx, cz = px - sx * (R0 + 2) if sx else x, pz - sz * (R0 + 2) if sz else z
            if free(cx - R0 - 1, cz - R0 - 1, cx + R0 + 1, cz + R0 + 1):
                occ[cx - R0 - 1:cx + R0 + 2, cz - R0 - 1:cz + R0 + 2] = 5
                jb = r.choice(jobs); conch(w, cx, cz, shelf, r.randint(8, 14) + R0, R0, (sx, sz), r.choice(STRIPES), jb, 'diver' if jb == 'vill:fisherman' else 'home')
                placed.append('conch')
        else:
            Wd, D = r.choice(((7, 9), (9, 10), (7, 8), (9, 8)))
            face = {(1, 0): 'east', (-1, 0): 'west', (0, 1): 'south', (0, -1): 'north'}[(sx, sz)]
            if face == 'east': x1 = px - 2; x0 = x1 - D + 1; z0 = z - Wd // 2; z1 = z0 + Wd - 1
            elif face == 'west': x0 = px + 2; x1 = x0 + D - 1; z0 = z - Wd // 2; z1 = z0 + Wd - 1
            elif face == 'south': z1 = pz - 2; z0 = z1 - D + 1; x0 = x - Wd // 2; x1 = x0 + Wd - 1
            else: z0 = pz + 2; z1 = z0 + D - 1; x0 = x - Wd // 2; x1 = x0 + Wd - 1
            if free(x0 - 1, z0 - 1, x1 + 1, z1 + 1):
                occ[x0 - 1:x1 + 2, z0 - 1:z1 + 2] = 5
                jb = r.choice(jobs); scallop(w, x0, z0, shelf, Wd, D, face, r.choice(STRIPES), jb, 'diver' if jb == 'vill:fisherman' else 'home')
                placed.append('scallop')
    # coral trees and reef arches in what's left of the shelf: colour and height between the houses
    for (x, z) in cand[::7]:
        if occ[max(0, x - 2):x + 3, max(0, z - 2):z + 3].any(): continue
        occ[x - 2:x + 3, z - 2:z + 3] = 6; coral_tree(w, x, shelf + 1, z, r)
    # kelp terraces down the southern slope: stepped sand beds held by mud-brick kerbs, rows of tall kelp
    for x in range(S):
        for z in range(S):
            a = math.atan2(z - C, x - C); d = math.hypot(x - C, z - C); Rw = Rf(a)
            if Rw + 1 < d < Rw + 9 and .5 < a < 2.6:
                top = int(np.nonzero(w.g[x, :, z])[0].max())
                band = int((d - Rw) // 3)
                if int(d - Rw) % 3 == 0: w.put(x, top, z, V('minecraft:mud_bricks')); w.put(x, top + 1, z, V('minecraft:mud_brick_wall'))
                else:
                    w.put(x, top, z, 'sand')
                    if x % 2 == 0: dk.kelp(w, x, top + 1, z, 8 + band * 2 + r.randint(0, 3))
    # pearl lamps along the avenue and lanes
    for (x, z) in av[6::14]:
        for dz in (-3.4, 3.4):
            px, pz = int(round(x)), int(round(z + dz))
            if occ[px, pz] == 0:
                for y in (shelf + 1, shelf + 2): w.put(px, y, pz, V('minecraft:prismarine_wall'))
                w.put(px, shelf + 3, pz, 'pearl')
    # coral gardens on every open patch of the shelf, life in the water
    for x in range(2, S - 2):
        for z in range(2, S - 2):
            if occ[x, z] == 0 and inside[x, z] and r.random() < .05:
                w.put(x, shelf + 1, z, r.choice(dk.CORAL));
                if r.random() < .5: w.put(x, shelf + 2, z, r.choice(dk.plants()))
    dk.overgrow(w, density=.07, kelp_p=.0, pickle_p=.012, encrust=0, keep_clear=lambda x, z: occ[x, z] in (1, 2))
    dk.overgrow(w, density=0, kelp_p=.05, pickle_p=0, encrust=0, area=lambda x, z: not inside[x, z] and math.hypot(x - C, z - C) > Rf(math.atan2(z - C, x - C)) + 10)
    for _ in range(5):                                   # natural coral arches leaning off the shelf edge
        a = r.uniform(0, 6.28); d0 = Rf(a) - 1
        arch(w, C + math.cos(a) * d0, C + math.sin(a) * d0, a, shelf, r)
    for _ in range(6): w.spawns.append((r.randint(10, S - 10), shelf + 4, r.randint(10, S - 10), 'tropical_fish'))
    for _ in range(3): w.spawns.append((r.randint(10, S - 10), shelf + 8, r.randint(10, S - 10), 'glow_squid'))
    w.spawns.append((C, shelf + 12, C + 20, 'dolphin'))
    w.sea = True; w.fixes = fixups.all_fixes(w)
    w.stats = dict(houses=len(placed), conch=placed.count('conch'), scallop=placed.count('scallop'), fixes=w.fixes)
    return w


if __name__ == '__main__':
    import sys, rq
    w = build(); print(w.stats, len(w.chests))
    np.save('/home/claude/structures/reef.npy', w.g)
    if 'see' in sys.argv:
        S = w.X; C = S // 2
        rq.see(w.g, '/tmp/reef.jpg', True, views=[((-20, 70, -20), (C, 10, C)), ((C - 30, 22, C - 6), (C + 10, 15, C + 4)), ((C + 60, 28, C + 40), (C, 14, C))])
