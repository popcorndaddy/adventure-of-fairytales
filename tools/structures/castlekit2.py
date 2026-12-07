"""Castle kit v2: castles that sit on rocky hills like the references. Contour walls, spire towers with flags, timber-topped
halls with steep roofs and dormers, grand gatehouses with portcullises and Create gear mechanisms, stairways up the hill,
and town pieces: houses, striped market stalls, windmills with Create sails, farms."""
import numpy as np, math
from blocks import ID
from castlekit import Castle

ROCK = ['rock', 'rock', 'rock2', 'tuff2', 'cobble2', 'stone']

class Castle2(Castle):
    def __init__(s, *a, **k):
        super().__init__(*a, **k); s.meta = {}
    def mark(s, x, y, z, v): s.meta[(int(round(x)), int(round(y)), int(round(z)))] = v
    # ---------------- the hill
    def hill(s, cx, cz, R, H, plateau=.45, noise=1.5, base=None):
        r = s.rnd; base = s.GY if base is None else base
        hs = {}; s.hillinfo = (cx, cz, R); s.center = (cx, cz)
        for x in range(s.X):
            for z in range(s.Z):
                d = math.hypot(x - cx, z - cz) / R
                n = noise * (math.sin(x * .21 + z * .07) + math.cos(z * .19 - x * .05)) * .5
                if d < plateau: h = H
                elif d < 1: t = (d - plateau) / (1 - plateau); h = H * (1 - t * t * (3 - 2 * t)) + n * math.sin(t * math.pi)
                else: h = 0
                if 0 < h < H: h = math.floor(h / 3) * 3 + (h % 3) * .25          # terraces with rocky steps
                hs[(x, z)] = base + int(round(h))
        for x in range(s.X):
            for z in range(s.Z):
                h = hs[(x, z)]
                steep = max(abs(h - hs.get((x + dx, z + dz), h)) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                for y in range(0, h): s.put(x, y, z, 'dirt' if y < h - 3 or steep < 2 else r.choice(ROCK))
                s.put(x, h, z, r.choice(ROCK) if steep >= 2 else ('grass' if r.random() < .93 else 'path'))
                s.gh[(x, z)] = h + 1
        for _ in range(int(R * 1.4)):                                         # boulders and outcrops on the slopes
            a = r.uniform(0, 2 * math.pi); d = r.uniform(.55, 1.0) * R
            bx, bz = cx + math.cos(a) * d, cz + math.sin(a) * d; by = s.ground(bx, bz) - 1
            rad = r.uniform(1.5, 3.6)
            for dx in range(-4, 5):
                for dz in range(-4, 5):
                    for dy in range(-2, 5):
                        if dx * dx + dz * dz * 1.2 + (dy * 1.4) ** 2 < rad * rad and r.random() < .92:
                            s.put(bx + dx, by + dy, bz + dz, r.choice(ROCK))
    # ---------------- towers with needle spires and flags
    def spire(s, cx, cz, R, H, roof='roof_slate', flag='flag_red', base=None, cren=True):
        top = s.round_tower(cx, cz, R, H, roof=None, base=base)
        hx, hz = getattr(s, 'center', (cx, cz + 10))
        d = math.hypot(hx - cx, hz - cz) or 1
        dx, dz = (hx - cx) / d, (hz - cz) / d
        y0 = (base if base is not None else s.ground(cx, cz) - 1)
        for k in np.arange(R - 1.2, R + 1.6, .5):                                                   # a doorway at the foot, toward the courtyard
            px, pz = cx + dx * k, cz + dz * k
            for y in (y0 + 1, y0 + 2): s.put(px, y, pz, 'airx')
        s.put(cx + dx * (R + 1.5), y0, cz + dz * (R + 1.5), 'stone_b')
        rh = int(R * 5.2) + 6
        for x in range(int(cx - R - 2), int(cx + R + 3)):
            for z in range(int(cz - R - 2), int(cz + R + 3)):
                d = math.hypot(x - cx, z - cz)
                if d < R + 1.3 and s.get(x, top + 1, z): s.put(x, top + 1, z, None)
                for k in range(rh):
                    rr = (R + .7) * (1 - k / rh) ** 1.1
                    if rr - 1.25 < d <= rr: s.put(x, top + 1 + k, z, roof)
        py = top + rh
        for y in range(max(top + 1, py - 5), py): s.put(cx, y, cz, roof)                     # the narrow tip only, so nothing pokes into the room below
        for k in range(3): s.put(cx, py + k, cz, 'fence')
        if flag: s.put(cx, py + 3, cz, flag); s.mark(cx, py + 3, cz, 'east')                    # the flag (which carries its own pole) on top of the pole
        return top
    # ---------------- halls: stone below, timber above, steep roof, dormers, chimney
    def hall(s, x0, z0, x1, z1, stone=2, timber=1, roof='roof_orange', fh=5, base=None, table='keep'):
        r = s.rnd; y0 = base if base is not None else min(s.ground(x0, z0), s.ground(x1, z1), s.ground(x0, z1), s.ground(x1, z0)) - 1
        s.flatten(x0 - 1, z0 - 1, x1 + 1, z1 + 1, y0 + 1, top='stone_b')
        floors = stone + timber; H = floors * fh
        along_x = (x1 - x0) >= (z1 - z0)
        for f in range(floors):
            o = 1 if f >= stone else 0                                          # the timber storey jetties out a block
            fy = y0 + f * fh
            for x in range(x0 - o, x1 + o + 1):
                for z in range(z0 - o, z1 + o + 1):
                    edge = x in (x0 - o, x1 + o) or z in (z0 - o, z1 + o); corner = x in (x0 - o, x1 + o) and z in (z0 - o, z1 + o)
                    for y in range(fy, fy + fh):
                        lv = y - fy
                        if edge:
                            if f < stone:
                                win = lv in (2, 3) and not corner and (x + z) % 4 == 0 and y > y0 + 1
                                s.put(x, y, z, 'window' if win else (s.M('trim') if corner else s.M()))
                            else:
                                frame = corner or lv == 0 or (x + z) % 3 == 0
                                win = lv in (2, 3) and not frame
                                s.put(x, y, z, 'frame' if frame else ('window' if win else 'plaster'))
                        else: s.put(x, y, z, s.M('floor') if lv == 0 else 'airx')
        # steep roof, 3 up for every 2 in
        top = y0 + H
        span = (z1 - z0 + 3) if along_x else (x1 - x0 + 3)
        half = span // 2 + 1
        for i in range(half + 1):
            ytop = top + int(i * 1.5)
            for t in range(-2, ((x1 - x0) if along_x else (z1 - z0)) + 3):
                for side in (0, 1):
                    if along_x: x, z = x0 + t, (z0 - 2 + i if side == 0 else z1 + 2 - i)
                    else: x, z = (x0 - 2 + i if side == 0 else x1 + 2 - i), z0 + t
                    for y in range(top + int(max(0, i - 1) * 1.5), ytop + 1): s.put(x, y, z, roof)
            for side in (0, 1):                                                  # gable ends: timber
                for k in range(i, span - i):
                    if along_x: x, z = (x0 - 1 if side == 0 else x1 + 1), z0 - 2 + k
                    else: x, z = x0 - 2 + k, (z0 - 1 if side == 0 else z1 + 1)
                    if 0 <= k - i and k <= span - i - 1:
                        for y in range(top, ytop):
                            if s.get(x, y, z) == 0 or s.get(x, y, z) == ID['airx']: s.put(x, y, z, 'frame' if (k + y) % 4 == 0 else 'plaster')
        # dormers
        L = (x1 - x0) if along_x else (z1 - z0)
        for k in range(3, L - 2, 6):
            for side in (0, 1):
                if along_x: x, z, dz_ = x0 + k, (z0 - 1 if side == 0 else z1 + 1), (-1 if side == 0 else 1)
                else: x, z, dz_ = (x0 - 1 if side == 0 else x1 + 1), z0 + k, 0
                for a in (-1, 0, 1):
                    for y in range(top, top + 3):
                        px, pz = (x + a, z) if along_x else (x, z + a)
                        s.put(px, y, pz, 'window' if a == 0 and y == top + 1 else 'frame')
                    px, pz = (x + a, z) if along_x else (x, z + a)
                    s.put(px, top + 3, pz, roof); s.put(px if along_x else px, top + 4, pz, roof if a == 0 else None)
        cx, cz = (x0 + x1) // 2, (z0 + z1) // 2                                # a chimney
        for y in range(top, top + int(half * 1.5) + 3): s.put(x1 - 2, y, z0 + 2 if along_x else z1 - 2, 'stone_b')
        # inside: the great hall on the ground floor, rooms above
        if along_x: door = (cx, z1)
        else: door = (x1, cz)
        s.put(door[0], y0 + 1, door[1], 'door'); s.put(door[0], y0 + 2, door[1], 'door')
        s.put(door[0] - 1, y0 + 3, door[1] + 1 if along_x else door[1], 'sconce'); s.mark(door[0] - 1, y0 + 3, door[1] + 1 if along_x else door[1], 'south')
        import interiors
        interiors.furnish_hall(s, x0, z0, x1, z1, y0, floors, fh, along_x, table)
        s.doors = getattr(s, 'doors', []) + [door]
        s.halls = getattr(s, 'halls', []) + [(x0, z0, x1, z1, y0, floors, fh, along_x)]
        s.garrison += [(cx - 2, y0 + 1, cz), (cx + 2, y0 + 1, cz)]
        return y0, top
    def furnish_floor(s, kind, x0, z0, x1, z1, fy, along_x, table):
        """Rooms with a purpose: dining hall, library, bedrooms, storage. Leaves the ladder corner (x1-1, z0+2) clear."""
        r = s.rnd; cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
        free = lambda x, z: s.get(x, fy + 1, z) in (0, ID['airx']) and (x, z) != (x1 - 1, z0 + 2) and (x, z) != (x1 - 1, z0 + 1)
        P = lambda x, z, n, face=None: (s.put(x, fy + 1, z, n), face and s.mark(x, fy + 1, z, face)) if free(x, z) else None
        if kind == 'dining':
            for x in range(x0 + 2, x1 - 1): P(x, cz, 'carpet_r')
            for zz, face in ((cz - 2, 'south'), (cz + 2, 'north')):                         # two long tables with chairs either side
                for x in range(x0 + 3, x1 - 2):
                    P(x, zz, 'mtable')
                    if x % 2 == 0: P(x, zz - 1 if face == 'south' else zz + 1, 'chair', face)
            s.put(cx, fy + 1, z0 + 1, 'gold_t'); s.put(cx, fy + 2, z0 + 1, 'ban_red')              # the lord's seat
            P(cx - 2, z0 + 1, 'chair', 'south'); P(cx + 2, z0 + 1, 'chair', 'south')
            s.chest(x0 + 1, fy + 1, z0 + 1, table); P(x0 + 1, z1 - 1, 'barrel'); P(x0 + 2, z1 - 1, 'smoker')
            if s.get(cx, fy + 4, cz) in (0, ID['airx']): s.put(cx, fy + 4, cz, 'chandelier')
        elif kind == 'library':
            for x in range(x0 + 1, x1):
                for z in (z0 + 1, z1 - 1): P(x, z, 'bshelf2', 'south' if z == z0 + 1 else 'north'); free(x, z) or None
                for z in (z0 + 1, z1 - 1):
                    if s.get(x, fy + 2, z) in (0, ID['airx']) and s.get(x, fy + 1, z) == ID['bshelf2']: s.put(x, fy + 2, z, 'bookshelf')
            P(cx, cz, 'mtable'); P(cx + 1, cz, 'mtable'); P(cx, cz - 1, 'chair', 'south'); P(cx + 1, cz + 1, 'chair', 'north')
            P(cx - 2, cz, 'lectern'); P(cx + 3, cz, 'globe'); P(x0 + 1, cz, 'hourglass'); s.chest(x0 + 1, fy + 1, cz + 1, table)
        elif kind == 'bedrooms':
            for k, x in enumerate(range(x0 + 1, x1 - 1, 3)):
                P(x, z0 + 1, 'bed'); P(x, z0 + 2, 'bed'); P(x + 1, z0 + 1, 'drawer', 'south')
            for x in range(x0 + 2, x1 - 1, 4): P(x, z1 - 1, 'drawer', 'north'); P(x + 1, z1 - 1, 'pot_deco')
            s.chest(x1 - 2, fy + 1, z1 - 1, table); P(cx, cz, 'carpet_r'); P(cx + 1, cz, 'carpet_r')
        else:                                                                                    # storage
            for x in range(x0 + 1, x1):
                for z in (z0 + 1, z1 - 1): P(x, z, r.choice(['barrel', 'crate', 'sack', 'sack', 'pot_deco', 'hay']))
            s.chest(cx, fy + 1, z0 + 1, 'armory')
        s.garrison.append((cx, fy + 1, cz))

    # ---------------- grand gatehouse: big arch, portcullis, gear mechanism, flanking spires
    def grand_gate(s, cx, cz, face, w=3, H=9, roof='roof_slate', flag='flag_red'):
        """face: 'south' / 'north' / 'east' / 'west' — the side the road comes from."""
        y0 = min(s.ground(cx, cz), s.GY + 50) - 1
        ax = face in ('east', 'west'); out = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}[face]
        s.gates = getattr(s, 'gates', []) + [(cx, cz, face)]
        for sgn in (-1, 1):
            tx, tz = (cx, cz + sgn * (w + 3)) if ax else (cx + sgn * (w + 3), cz)
            s.spire(tx, tz, 3.4, H + 6, roof=roof, flag=flag, base=y0)
        for a in range(-3, 4):
            for b in range(-w - 1, w + 2):
                x, z = (cx + a, cz + b) if ax else (cx + b, cz + a)
                for y in range(y0, y0 + H + 2):
                    open_ = abs(b) <= w and (y - y0 < H - 3 or math.hypot(b * 1.0, (y - y0 - (H - 3)) * 1.3) < w + .5)
                    if y == y0: s.put(x, y, z, 'stone_b')
                    elif open_ and abs(b) < w + 1: s.put(x, y, z, 'airx')
                    else: s.put(x, y, z, s.M('trim') if abs(b) == w + 1 and (y - y0) % 3 == 0 else s.M())
                if abs(b) % 2 == 0: s.put(x, y0 + H + 2, z, s.M())
        # a working portcullis: iron bars raised into a slot above the arch, hung from a Create rope pulley on the roof.
        # Turn the hand crank beside the pulley to lower it (sneak to raise it again); the bars are glued together on load.
        oa = 2 * (out[0] if ax else out[1])
        ph = H - 4                                          # how tall the passage is that the gate has to close
        top = y0 + 2 * ph                                   # top row of the raised gate
        for b in range(-w, w + 1):
            x, z = (cx + oa, cz + b) if ax else (cx + b, cz + oa)
            for y in range(y0 + ph + 1, top + 1): s.put(x, y, z, 'bars')
        px, pz = (cx + oa, cz) if ax else (cx, cz + oa)
        py = top + 1                                        # the pulley sits right on the gate: it lifts whatever is directly below it
        s.put(px, py, pz, 'pulley'); s.mark(px, py, pz, 'z' if ax else 'x')
        kx, kz = (px, pz + 1) if ax else (px + 1, pz)
        s.put(kx, py, kz, 'crank'); s.mark(kx, py, kz, 'south' if ax else 'east')
        for y in range(py + 1, py + 3): s.put(kx, y, kz, 'airx'); s.put(px, y, pz, 'airx')
        s.spawns.append((px, top, pz, 'aof_buddies:gate_rig'))
        # a ladder up the inside of the gatehouse to reach the crank
        lx, lz = (cx - 4 * (1 if out[0] > 0 else -1), cz + w + 1) if ax else (cx + w + 1, cz - 4 * (1 if out[1] > 0 else -1))
        for y in range(y0 + 1, max(py, y0 + H + 2) + 1): s.put(lx, y, lz, "ladder")
        for k in (-w - 1, w + 1):
            px, pz = (cx + oa + out[0], cz + k) if ax else (cx + k, cz + oa + out[1])
            s.put(px, y0 + 4, pz, 'sconce'); s.mark(px, y0 + 4, pz, face)
        return y0
    def stairway(s, x, z, face, length, w=2, to_y=None):
        """A wide stone stair from a gate down the hill, following the ground."""
        out = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}[face]
        y = s.ground(x, z) - 1 if to_y is None else to_y
        for k in range(1, length):
            px, pz = x + out[0] * k, z + out[1] * k
            gy = s.ground(px, pz) - 1
            y = max(gy, y - 1) if gy < y else gy
            for b in range(-w, w + 1):
                qx, qz = (px + b, pz) if out[0] == 0 else (px, pz + b)
                for yy in range(gy - 2, y + 1): s.put(qx, yy, qz, 'stone_b' if abs(b) == w else 'sb')
                for yy in range(y + 1, y + 4): 
                    if s.get(qx, yy, qz) in (ID['grass'], ID['dirt'], ID['path']) or ID.get('rock') == s.get(qx, yy, qz): s.put(qx, yy, qz, None)
                if abs(b) == w + 0 and k % 5 == 0: s.put(qx, y + 1, qz, 'fence'); s.put(qx, y + 2, qz, 'lantern')
                s.gh[(int(qx), int(qz))] = y + 1
    # ---------------- town pieces
    def stall2(s, x, z, cols=('w_red', 'w_white')):
        y = s.ground(x, z)
        for (dx, dz) in ((0, 0), (3, 0), (0, 2), (3, 2)): s.put(x + dx, y, z + dz, 'fence'); s.put(x + dx, y + 1, z + dz, 'fence')
        for dx in range(-1, 5):
            for dz in range(-1, 4): s.put(x + dx, y + 2, z + dz, cols[dx % 2])
        s.put(x + 1, y, z, 'barrel'); s.put(x + 2, y, z, 'crate'); s.chest(x + 1, y, z + 2, 'market')
    def windmill(s, x, z, face='south'):
        y = s.ground(x, z) - 1
        s.flatten(x - 3, z - 3, x + 3, z + 3, y + 1)
        for k in range(0, 14):
            R = 3 if k < 8 else 2.4
            for dx in range(-3, 4):
                for dz in range(-3, 4):
                    d = max(abs(dx), abs(dz))
                    if d == round(R) or (k == 0 and d < R): s.put(x + dx, y + k, z + dz, ('stone_b' if k < 6 else 'frame' if (dx + dz + k) % 3 == 0 else 'plaster'))
                    elif d < R and k > 0: s.put(x + dx, y + k, z + dz, 'airx')
        for k in range(4):
            for dx in range(-3 + k, 4 - k):
                for dz in range(-3 + k, 4 - k):
                    if max(abs(dx), abs(dz)) == 3 - k: s.put(x + dx, y + 14 + k, z + dz, 'roof_brown')
        s.put(x, y + 1, z + 3, 'door'); s.put(x, y + 2, z + 3, 'door')
        by = y + 11; bz = z + 3
        s.put(x, by, bz, 'wbearing'); s.mark(x, by, bz, 'south')
        s.put(x, by, bz + 1, 'plank_do')
        for (ux, uy) in ((1, 0), (-1, 0), (0, 1), (0, -1)):                     # four blades of Create sails (right-click the bearing to set them turning)
            for k in range(1, 9):
                for t in (0, 1):
                    px, py = x + ux * k + (0 if ux else t * (1 if uy > 0 else -1)), by + uy * k + (t * (1 if ux > 0 else -1) if ux else 0)
                    s.put(px, py, bz + 1, 'sail_frame' if t == 0 else 'sail'); s.mark(px, py, bz + 1, 'south')
        s.put(x + 1, y + 1, z + 1, 'barrel'); s.put(x - 1, y + 1, z + 1, 'hay')
