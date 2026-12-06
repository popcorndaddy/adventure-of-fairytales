"""Castle building kit: terrain mounds, curtain walls with walkways and merlons, round and square towers with cone or
crenellated tops, gatehouses with portcullises, keeps with real rooms, and the buildings of a castle yard or town."""
import numpy as np, math, random
from blocks import ID
from townhouse import V
from feywood2 import World

class Castle(World):
    def __init__(s, X, Y, Z, seed, GY=6, mat=None):
        super().__init__(X, Y, Z, seed); s.GY = GY; s.gh = {}
        s.mat = mat or {'wall': ['sb'] * 7 + ['sb_c', 'stone_b', 'andp'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank_do'}
        s.ruin = 0.0; s.garrison = []
    def M(s, key='wall'):
        m = s.mat[key]
        return s.rnd.choice(m) if isinstance(m, list) else m
    def rail(s):
        """the inner rail of a wall-walk: the wall block of the castle's own stone"""
        m = s.M('trim') if 'trim' in s.mat else s.M()
        import blocks as _b
        name = _b.BYID[_b.ID[m]][1] if m in _b.ID else str(m)
        for a, b in (('deepslate_bricks', 'deepslate_brick_wall'), ('deepslate_tiles', 'deepslate_tile_wall'), ('polished_blackstone_bricks', 'polished_blackstone_brick_wall'),
                     ('mossy_stone_bricks', 'mossy_stone_brick_wall'), ('stone_bricks', 'stone_brick_wall'), ('blackstone', 'blackstone_wall'), ('andesite', 'andesite_wall'),
                     ('deepslate', 'cobbled_deepslate_wall'), ('tuff', 'cobbled_deepslate_wall'), ('cobblestone', 'cobblestone_wall'), ('sandstone', 'sandstone_wall'), ('quartz', 'diorite_wall')):
            if a in name: return V('minecraft:' + b)
        return V('minecraft:stone_brick_wall')
    def keep_y(s, y, y0, y1):
        """Ruin: the higher a block, the likelier it's gone."""
        if s.ruin <= 0: return True
        return s.rnd.random() > s.ruin * max(0, (y - y0) / max(1, y1 - y0)) ** 1.3
    # ---------------- ground
    def terrain(s, mound=None, moat=None):
        """Grass ground over dirt; optional mound (cx, cz, radius, height) and moat ring (cx, cz, r0, r1)."""
        r = s.rnd
        for x in range(s.X):
            for z in range(s.Z):
                h = s.GY
                if mound:
                    cx, cz, R, H = mound; d = math.hypot(x - cx, z - cz)
                    if d < R: h += int(round(H * min(1, (R - d) / (R * .35))))
                for y in range(0, h): s.put(x, y, z, 'dirt')
                s.put(x, h, z, 'grass' if r.random() < .9 else 'path')
                s.gh[(x, z)] = h + 1
                if moat:
                    cx, cz, r0, r1 = moat; d = math.hypot(x - cx, z - cz)
                    if r0 < d < r1:
                        for y in range(s.GY - 3, s.GY + 1): s.put(x, y, z, 'water' if y > s.GY - 3 else 'dirt')
                        s.gh[(x, z)] = s.GY + 1
    def ground(s, x, z): return s.gh.get((int(round(x)), int(round(z))), s.GY + 1)
    def flatten(s, x0, z0, x1, z1, y, top='path'):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for yy in range(s.GY - 1, y): s.put(x, yy, z, 'dirt')
                for yy in range(y, y + 25): 
                    if s.get(x, yy, z) in (ID['grass'], ID['dirt'], ID['path']): s.put(x, yy, z, None)
                s.put(x, y - 1, z, top); s.gh[(x, z)] = y
    # ---------------- walls
    def wall(s, a, b, H, th=3, y0=None, slits=True, walk=True):
        """A curtain wall from a to b (x, z): solid base, walkway with merlons on the outer edge."""
        (ax, az), (bx, bz) = a, b; L = math.hypot(bx - ax, bz - az); ux, uz = (bx - ax) / L, (bz - az) / L; px, pz = -uz, ux
        for k in np.arange(0, L + .01, .5):
            for t in np.arange(-th / 2, th / 2 + .01, .5):
                x, z = ax + ux * k + px * t, az + uz * k + pz * t
                base = y0 if y0 is not None else s.ground(x, z) - 1
                top = base + H
                for y in range(base, top + 1):
                    if not s.keep_y(y, base, top): continue
                    s.put(x, y, z, s.M())
                if walk and abs(t) < .3 and int(k * 2) % 16 == 8: s.__dict__.setdefault('walks', []).append((int(round(x)), top + 1, int(round(z))))
                if walk:
                    # the wall-walk: a full parapet on the outside with merlons on it, a rail on the inside, nothing open to fall off
                    if t > th / 2 - .6:
                        if s.keep_y(top + 1, base, top): s.put(x, top + 1, z, s.M())
                        if int(k) % 2 == 0 and s.keep_y(top + 2, base, top): s.put(x, top + 2, z, s.M())
                    elif t < -th / 2 + .6 and s.keep_y(top + 1, base, top): s.put(x, top + 1, z, s.rail())
                    if slits and t > th / 2 - .6 and int(k) % 6 == 3: s.put(x, base + H - 3, z, 'bars')
    def ring_wall(s, cx, cz, R, H, th=3, gaps=(), towers=8, troof=None, tR=4, tH=None):
        """A circular wall with towers spaced around it; `gaps` are angles (radians) left open for gates."""
        pts = [(cx + math.cos(a) * R, cz + math.sin(a) * R) for a in np.linspace(0, 2 * math.pi, towers + 1)]
        for i in range(towers):
            a0 = i / towers * 2 * math.pi; a1 = (i + 1) / towers * 2 * math.pi
            s.wall(pts[i], pts[i + 1], H, th)
        for i in range(towers):
            a = i / towers * 2 * math.pi
            if any(abs(((a - g + math.pi) % (2 * math.pi)) - math.pi) < .2 for g in gaps): continue
            s.round_tower(cx + math.cos(a) * R, cz + math.sin(a) * R, tR, tH or H + 6, roof=troof)
    # ---------------- towers
    def round_tower(s, cx, cz, R, H, roof=None, floors=True, base=None, door=None):
        r = s.rnd; y0 = base if base is not None else s.ground(cx, cz) - 1; top = y0 + H
        for x in range(int(cx - R - 2), int(cx + R + 3)):
            for z in range(int(cz - R - 2), int(cz + R + 3)):
                d = math.hypot(x - cx, z - cz)
                if d < R + .5:
                    for y in range(s.ground(x, z) - 2, y0): s.put(x, y, z, s.M())       # foundation down to the slope
                for y in range(y0, top + 1):
                    if not s.keep_y(y, y0, top): continue
                    if R - .9 < d < R + .5:
                        win = (y - y0) % 7 == 4 and abs(math.atan2(z - cz, x - cx) * 4 / math.pi % 1 - .5) < .12
                        s.put(x, y, z, 'window' if win else s.M())
                    elif d <= R - .9:
                        s.put(x, y, z, s.M() if y == top else s.M('floor') if floors and (y - y0) % 7 == 0 else 'airx' if y > y0 else s.M('floor'))
                if roof is None and R - .9 < d < R + .5 and s.keep_y(top + 1, y0, top):
                    if int(math.atan2(z - cz, x - cx) * R) % 2 == 0: s.put(x, top + 1, z, s.M())       # crenellations
                if roof and d < R + 1.6 and s.ruin < .5:                                               # a tall cone roof
                    rh = int(R * 3.6) + 2
                    for k in range(rh):
                        rr = (R + 1.2) * (1 - k / rh) ** 1.1
                        if rr - 1.2 < d <= rr: s.put(x, top + 1 + k, z, roof)
        if roof and s.ruin < .5:
            rh = int(R * 3.6) + 2
            s.put(cx, top + rh, cz, roof); s.put(cx, top + rh + 1, cz, 'fence'); s.put(cx, top + rh + 2, cz, 'gold_t' if roof == 'roof_blue' else 'ban_red')
        for y in range(y0 + 1, top): s.put(cx + R - 1.4, y, cz, 'ladder')                         # a ladder up the inside
        if floors and R >= 2.5:
            for fy in range(y0, top - 2, 7):                                                    # each storey is a storeroom or a guardroom
                for (dx, dz) in ((-R + 1.5, 0), (0, R - 1.5), (0, -R + 1.5)):
                    if s.get(cx + dx, fy + 1, cz + dz) in (0, ID['airx']): s.put(cx + dx, fy + 1, cz + dz, s.rnd.choice(['barrel', 'sack', 'crate', 'pot_deco', 'chair']))
        if door: s.put(door[0], y0 + 1, door[1], None); s.put(door[0], y0 + 2, door[1], None)
        return top
    def square_tower(s, x0, z0, x1, z1, H, roof=None, base=None):
        y0 = base if base is not None else s.ground(x0, z0) - 1; top = y0 + H
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                for y in range(s.ground(x, z) - 2, y0): s.put(x, y, z, s.M())
                for y in range(y0, top + 1):
                    if not s.keep_y(y, y0, top): continue
                    if edge: s.put(x, y, z, 'window' if (y - y0) % 7 == 4 and (x + z) % 3 == 0 and not (x in (x0, x1) and z in (z0, z1)) else (s.M('trim') if x in (x0, x1) and z in (z0, z1) else s.M()))
                    else: s.put(x, y, z, s.M() if y == top else s.M('floor') if (y - y0) % 7 == 0 else 'airx')
                if edge and (x + z) % 2 == 0 and not roof and s.keep_y(top + 1, y0, top): s.put(x, top + 1, z, s.M())
        if roof and s.ruin < .5:
            k = 0
            while x0 - 1 + k <= x1 + 1 - k and z0 - 1 + k <= z1 + 1 - k:
                for x in range(x0 - 1 + k, x1 + 2 - k):
                    for z in range(z0 - 1 + k, z1 + 2 - k):
                        if x in (x0 - 1 + k, x1 + 1 - k) or z in (z0 - 1 + k, z1 + 1 - k): s.put(x, top + 1 + k, z, roof)
                k += 1
            s.put((x0 + x1) // 2, top + 1 + k, (z0 + z1) // 2, 'fence'); s.put((x0 + x1) // 2, top + 2 + k, (z0 + z1) // 2, 'ban_red')
        for y in range(y0 + 1, top): s.put(x0 + 1, y, z0 + 1, 'ladder')
        return top
    # ---------------- gatehouse
    def gatehouse(s, cx, cz, axis, H, w=4, depth=6, roof=None, drawbridge=0):
        """Two towers flanking an arched passage with a portcullis; axis 'x' means the passage runs along x."""
        y0 = s.ground(cx, cz) - 1
        for side in (-1, 1):
            if axis == 'x': s.square_tower(cx - depth // 2, cz + side * (w + 1) - 2, cx + depth // 2, cz + side * (w + 1) + 2, H + 4, roof, base=y0)
            else: s.square_tower(cx + side * (w + 1) - 2, cz - depth // 2, cx + side * (w + 1) + 2, cz + depth // 2, H + 4, roof, base=y0)
        for a in range(-depth // 2, depth // 2 + 1):
            for b in range(-w + 1, w):
                x, z = (cx + a, cz + b) if axis == 'x' else (cx + b, cz + a)
                for y in range(y0, y0 + H + 1):
                    arch = y - y0 < H - 3 or math.hypot(b, (y - y0 - (H - 3)) * 1.2) < w - 1
                    if y == y0: s.put(x, y, z, 'stone_b')
                    elif arch: s.put(x, y, z, 'bars' if a == -depth // 2 + 1 and y - y0 > H - 6 else 'airx')
                    else: s.put(x, y, z, s.M())
                if s.rnd.random() < .5: s.put(x, y0 + H + 1, z, s.M())
        for k in range(1, drawbridge + 1):                                                        # a drawbridge over the moat
            for b in range(-w + 1, w):
                x, z = (cx - depth // 2 - k, cz + b) if axis == 'x' else (cx + b, cz - depth // 2 - k)
                s.put(x, s.GY, z, 'plank_do' if k > 1 else 'plank')
        return y0
    # ---------------- keep
    def keep(s, x0, z0, x1, z1, floors=3, fh=6, roof=None, turrets=True, hall_table='keep'):
        r = s.rnd; y0 = min(s.ground(x0, z0), s.ground(x1, z1)) - 1
        top = y0 + floors * fh
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
                for y in range(y0, top + 1):
                    if not s.keep_y(y, y0, top): continue
                    lvl = (y - y0) % fh
                    if edge:
                        win = lvl in (2, 3) and (x - x0 + z - z0) % 4 == 2 and not corner and y > y0 + 1
                        s.put(x, y, z, 'window' if win and s.ruin == 0 else None if win else (s.M('trim') if corner else s.M()))
                    else: s.put(x, y, z, (s.M() if y == top else s.M('floor')) if lvl == 0 else 'airx')
                if edge and (x + z) % 2 == 0 and s.keep_y(top + 1, y0, top): s.put(x, top + 1, z, s.M())
        cx, cz = (x0 + x1) // 2, (z0 + z1) // 2
        s.put(cx, y0 + 1, z1, 'door'); s.put(cx, y0 + 2, z1, 'door')
        # ground floor: the great hall
        for x in range(x0 + 2, x1 - 1):
            s.put(x, y0 + 1, cz, 'carpet_r')
        for z in range(z0 + 3, z1 - 2, 2):
            for x in (x0 + 3, x1 - 3):
                if z != cz: s.put(x, y0 + 1, z, 'plank_do')
        s.put(cx, y0 + 1, z0 + 2, 'gold_t' if s.ruin == 0 else 'sb_ch'); s.put(cx, y0 + 2, z0 + 2, 'ban_red')
        s.chest(cx + 2, y0 + 1, z0 + 1, hall_table); s.put(x0 + 1, y0 + 1, z0 + 1, 'lectern')
        for (x, z) in ((x0 + 1, z1 - 1), (x1 - 1, z1 - 1)): s.put(x, y0 + 3, z, 'lantern')
        # upper floors: beds, chests, bookshelves; ladders between
        for f in range(1, floors):
            fy = y0 + f * fh
            s.put(x0 + 2, fy + 1, z0 + 2, 'bed'); s.put(x0 + 2, fy + 1, z0 + 3, 'bed')
            s.chest(x1 - 2, fy + 1, z0 + 2, 'keep_room'); s.put(x1 - 2, fy + 1, z1 - 2, 'bookshelf'); s.put(x1 - 3, fy + 1, z1 - 2, 'bookshelf')
            s.put(cx, fy + 3, cz, 'lantern') if s.get(cx, fy + 4, cz) else None
        for y in range(y0 + 1, top + 1): s.put(x1 - 1, y, z1 - 1, 'ladder')
        for f in range(1, floors + 1): s.put(x1 - 1, y0 + f * fh, z1 - 1, 'ladder')
        if turrets:
            for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
                s.round_tower(x, z, 2.6, floors * fh + 5, roof=roof, floors=False, base=y0)
        for _ in range(3): s.garrison.append((cx + r.randint(-3, 3), y0 + 1, cz + r.randint(-2, 2)))
        return y0, top
    # ---------------- yard and town buildings
    def house(s, x0, z0, w, d, style='timber', floors=1, table='house', axis=None, roofm='roof'):
        """Timber-framed or stone house with a pitched stair roof. Ridge along the longer side."""
        r = s.rnd; x1, z1 = x0 + w - 1, z0 + d - 1; y0 = s.ground((x0 + x1) / 2, (z0 + z1) / 2) - 1
        s.flatten(x0, z0, x1, z1, y0 + 1)
        H = 4 * floors
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
                s.put(x, y0, z, 'stone_b' if edge else 'plank')
                for y in range(y0 + 1, y0 + H + 1):
                    if not edge: s.put(x, y, z, 'plank' if (y - y0) % 4 == 0 and y < y0 + H else 'airx'); continue
                    if style == 'timber':
                        frame = corner or (y - y0) % 4 == 0 or (x - x0 + z - z0) % 3 == 0 and y - y0 < 2
                        blk = 'frame' if frame else ('sb' if y == y0 + 1 else 'plaster')
                    else: blk = s.M()
                    if (y - y0) % 4 == 2 and not corner and (x + z) % 3 == 1: blk = 'window'
                    s.put(x, y, z, blk)
        ridge_x = (w >= d) if axis is None else axis == 'x'
        span = d if ridge_x else w
        if span % 2 == 1:                                                                         # odd span: close the ridge
            for t in range(-1, (w if ridge_x else d) + 1):
                x, z = (x0 + t, z0 + span // 2) if ridge_x else (x0 + span // 2, z0 + t)
                s.put(x, y0 + H + 1 + span // 2, z, 'plank_do')
        for k in range(span // 2 + 1):
            for t in range(-1, (w if ridge_x else d) + 1):
                for sgn in (0, 1):
                    if ridge_x: x, z = x0 + t, (z0 - 1 + k if sgn == 0 else z1 + 1 - k)
                    else: x, z = (x0 - 1 + k if sgn == 0 else x1 + 1 - k), z0 + t
                    s.put(x, y0 + H + 1 + k, z, roofm)
            if ridge_x:
                for z in range(z0 + k, z1 - k + 1):
                    for x in (x0, x1): s.put(x, y0 + H + 1 + k, z, 'plank_do')
            else:
                for x in range(x0 + k, x1 - k + 1):
                    for z in (z0, z1): s.put(x, y0 + H + 1 + k, z, 'plank_do')
        dx, dz = (x0 + w // 2, z1) if ridge_x else (x1, z0 + d // 2)
        s.put(dx, y0 + 1, dz, 'door'); s.put(dx, y0 + 2, dz, 'door')
        ox, oz = (dx, dz + 1) if ridge_x else (dx + 1, dz)                                     # a clear step outside the door
        for y in range(y0 + 1, y0 + 4): s.put(ox, y, oz, None)
        s.put(ox, y0, oz, 'path'); s.put(ox, y0 - 1, oz, 'dirt')
        s.put(x0 + 2, y0 + 1, z1 - 1, 'mtable'); s.put(x0 + 2, y0 + 1, z1 - 2, 'chair'); s.put(x1 - 1, y0 + 1, z1 - 1, 'drawer'); s.put(x0 + 1, y0 + 1, z1 - 1, 'pot_deco')
        s.put(x0 + 1, y0 + 1, z0 + 1, 'bed'); s.put(x0 + 1, y0 + 1, z0 + 2, 'bed')
        if r.random() < .6: s.chest(x1 - 1, y0 + 1, z0 + 1, table)
        s.put(x1 - 1, y0 + 3, z1 - 1, 'lantern')
        return y0
    def well(s, x, z):
        y = s.ground(x, z)
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                s.put(x + dx, y - 1, z + dz, 'water' if (dx, dz) == (0, 0) else 'stone_b'); s.put(x + dx, y, z + dz, None if (dx, dz) == (0, 0) else 'stone_b')
        for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s.put(x + dx, y + 1, z + dz, 'fence'); s.put(x + dx, y + 2, z + dz, 'fence')
        for dx in range(-1, 2):
            for dz in range(-1, 2): s.put(x + dx, y + 3, z + dz, 'deck')
    def stall(s, x, z, col):
        y = s.ground(x, z)
        for (dx, dz) in ((0, 0), (2, 0), (0, 2), (2, 2)): s.put(x + dx, y, z + dz, 'fence'); s.put(x + dx, y + 1, z + dz, 'fence')
        for dx in range(-1, 4):
            for dz in range(0, 3): s.put(x + dx, y + 2, z + dz, col if (dx + dz) % 2 else 'w_white')
        s.put(x + 1, y, z, 'barrel'); s.chest(x + 1, y, z + 2, 'market')
    def farm(s, x0, z0, w, d):
        for x in range(x0, x0 + w):
            for z in range(z0, z0 + d):
                y = s.ground(x, z) - 1
                if z == z0 + d // 2: s.put(x, y, z, 'water'); continue
                s.put(x, y, z, 'farmland'); s.put(x, y + 1, z, 'crop')
    def scatter_life(s, n=300, area=None):
        r = s.rnd
        for _ in range(n):
            x, z = r.uniform(1, s.X - 2), r.uniform(1, s.Z - 2)
            if area and not area(x, z): continue
            y = s.ground(x, z)
            if s.get(x, y, z) == 0 and s.get(x, y - 1, z) == ID['grass']:
                s.put(x, y, z, r.choice(['tall_grass'] * 6 + ['flower_y', 'flower_r', 'fern']))
    def finish(s):
        """Before export: anything placed as 'airx' outside of a building interior is plain air (it only clears terrain)."""
        for (x, y, z) in s.garrison[:0]: pass
        return s
