"""Five camps, each its own place:

  tourney   - a tourney field: the lists with a painted tilt barrier, a roofed stand for the watchers, a row of round
              heraldic pavilions with pennants, a quintain, an armourer's corner and a hitching rail.
  fort      - a road fort: a square bank with a sharpened-log palisade, a gate tower, a tall corner watchtower with a
              brazier, a long barracks tent, a cookhouse, an archery range and horse lines.
  stream    - a camp either side of a stream: pavilions and a ridge tent, a plank footbridge, a jetty, drying racks.
  siege     - (abandoned) an old siege camp the meadow has taken back: a wrecked trebuchet, fallen pavilions, the
              trench, rows of graves with makeshift crosses, the last captain's journal.
  hideout   - (deserters) a horseshoe of rock with the deserters' hold built into it: plank platforms and ladders, a
              rope bridge between the horns, a lookout nest, a stolen wagon, loot, a cage with a prisoner.
"""
import math, numpy as np
from blocks import ID
from townhouse import V
from hilltown import Town
import camps as old
import fixups

VEC = {(0, -1): 'north', (0, 1): 'south', (1, 0): 'east', (-1, 0): 'west'}


def bed2(w, x, y, z, facing, colour='bed'):
    """A whole bed: foot at (x, z), head one step toward `facing`."""
    dx, dz = fixups.D4[facing]
    w.put(x, y, z, colour); w.put(x + dx, y, z + dz, colour)
    w.mark(x, y, z, ('foot', facing)); w.mark(x + dx, y, z + dz, ('head', facing))


def table_(w, x, y, z, top='lantern'):
    """A camp table: a post with a plate on it, something on top."""
    w.put(x, y, z, 'fence'); w.put(x, y + 1, z, V('minecraft:spruce_pressure_plate')) if top is None else w.put(x, y + 1, z, top)

HERALD = [('w_red', 'w_yellow'), ('w_blue', 'w_white'), ('w_green', 'w_yellow'), ('w_black', 'w_white'), ('w_red', 'w_white'),
          (V('minecraft:purple_wool'), 'w_yellow'), (V('minecraft:cyan_wool'), 'w_white'), (V('minecraft:orange_wool'), 'w_black')]
BANNERS = ['ban_red', 'ban_blue', 'ban_green', 'ban_black']


def settle(w):
    """Move any placed person or animal that ended up inside a block to the nearest spot with two free blocks over solid ground."""
    out = []
    for s in w.spawns:
        x, y, z, e = int(s[0]), int(s[1]), int(s[2]), s[3]
        ok = lambda a, b, c: fixups.free(w.g, a, b, c) and fixups.free(w.g, a, b + 1, c) and fixups.solid(w.g, a, b - 1, c)
        if not ok(x, y, z) and e not in ('knight_stand', 'remains_stand'):
            best = min(((abs(a) + abs(c) + abs(b) * 2, (x + a, y + b, z + c)) for a in range(-6, 7) for b in range(-4, 5) for c in range(-6, 7) if ok(x + a, y + b, z + c)), default=None)
            if best: x, y, z = best[1]
        out.append((x, y, z, e))
    w.spawns = out


def field(w, gy, worn=(), wild=.0):
    """Grass over dirt; worn patches (centre, radius) of path, coarse dirt and gravel; wildflowers round the edge."""
    r = w.rnd; X, Z = w.X, w.Z
    for x in range(X):
        for z in range(Z):
            for y in range(gy): w.put(x, y, z, 'dirt')
            b = 'grass'
            for (cx, cz, R) in worn:
                d = math.hypot(x - cx, z - cz) + r.uniform(-1.5, 1.5)
                if d < R: b = r.choice(['path', 'path', 'cdirt', 'gravel', 'podzol']); break
                if d < R + 2 and r.random() < .4: b = r.choice(['cdirt', 'path'])
            w.put(x, gy, z, b)


def flowers(w, gy, n, keep=None, kinds=('tall_grass', 'tall_grass', 'fern', 'flower_p', 'flower_y', 'flower_r', 'flower_w')):
    r = w.rnd
    for _ in range(n):
        x, z = r.randrange(w.X), r.randrange(w.Z)
        if keep and keep(x, z): continue
        if w.get(x, gy + 1, z) == 0 and w.get(x, gy, z) == ID['grass']: w.put(x, gy + 1, z, r.choice(kinds))


def pavilion(w, cx, cz, gy, R, cols, face, table='pavilion', ruined=False, banner=None, stand=False):
    """A round pavilion: striped wall panels, a cone roof up to the centre pole, a scalloped valance, a pennant."""
    r = w.rnd; a_c, b_c = cols; wall = 3; Hc = R + 3
    fx, fz = face
    door_a = math.atan2(fz, fx)
    if ruined:                                              # fallen in: a sagging disc of faded canvas, holed
        for x in range(cx - R - 1, cx + R + 2):
            for z in range(cz - R - 1, cz + R + 2):
                d = math.hypot(x - cx, z - cz)
                if d <= R + .6 and r.random() < .78:
                    w.put(x, gy + 1 + (1 if d < 1.5 else 0), z, a_c if int((math.atan2(z - cz, x - cx) + 3.2) * 8 / 6.28) % 2 else b_c)
        for k in range(1, 4): w.put(cx + 1, gy + k, cz + 1, 'fence' if k < 3 else None)   # the snapped pole
        w.put(cx + 2, gy + 1, cz - 1, 'log_hz')
        return
    for k in range(Hc + 1):
        y = gy + 1 + k
        rad = R if k < wall else R * (1 - (k - wall) / (Hc - wall + .5))
        for x in range(cx - R - 1, cx + R + 2):
            for z in range(cz - R - 1, cz + R + 2):
                d = math.hypot(x - cx, z - cz); a = math.atan2(z - cz, x - cx)
                sector = int((a + math.pi) / (2 * math.pi) * 12) % 2
                if k < wall:
                    if rad - .55 <= d <= rad + .45:
                        da = abs(((a - door_a + math.pi) % (2 * math.pi)) - math.pi)
                        if da < .32 and k < 2: continue                     # the door flap, tied back
                        w.put(x, y, z, a_c if sector else b_c)
                    elif d < rad - .55: w.put(x, y, z, 'airx')
                else:
                    if rad - .9 <= d <= rad + .45: w.put(x, y, z, a_c if sector else b_c)
                    elif d < rad - .9: w.put(x, y, z, 'airx')
    # valance: tabs hanging just outside the top of the wall, alternating colours
    for i in range(int(2 * math.pi * (R + 1))):
        a = i / (R + 1)
        x, z = cx + math.cos(a) * (R + .9), cz + math.sin(a) * (R + .9)
        if i % 2 == 0: w.put(x, gy + wall, z, b_c if i % 4 else a_c, over=False)
    for k in range(1, Hc + 3): w.put(cx, gy + k, cz, 'fence')
    w.put(cx, gy + Hc + 3, cz, banner or 'ban_red')
    w.put(cx, gy + wall + 1, cz, 'lantern')
    ux, uz = -fz, fx
    back = VEC[(-fx, -fz)]
    # the bed along one side, its head toward the back of the tent; the chest at its foot; a table and stool by the pole
    bx, bz = cx - ux * (R - 2) - fx * (R - 3), cz - uz * (R - 2) - fz * (R - 3)
    bed2(w, bx, gy + 1, bz, back, r.choice(['bed', V('minecraft:blue_bed'), V('minecraft:white_bed'), V('minecraft:yellow_bed')]))
    w.chest(bx + fx, gy + 1, bz + fz, table); w.mark(bx + fx, gy + 1, bz + fz, VEC[(ux, uz)])
    w.put(cx + ux * (R - 2) - fx * (R - 3), gy + 1, cz + uz * (R - 2) - fz * (R - 3), r.choice(['barrel', 'crate', 'sack']))
    table_(w, cx + ux * 1, gy + 1, cz + uz * 1, top=r.choice(['candle', None]))
    w.put(cx + ux * 1 + fx, gy + 1, cz + uz * 1 + fz, 'stool' if 'stool' in ID else 'deck')
    for (a, b) in ((0, 1), (1, 1), (0, 0)): w.put(cx + a * ux - fx * b, gy + 1, cz + a * uz - fz * b, V('minecraft:red_carpet') if (a + b) % 2 else 'carpet')
    if stand: w.spawns.append((cx - ux * (R - 2) + fx, gy + 1, cz - uz * (R - 2) + fz, 'knight_stand'))


def hitching(w, x0, z0, gy, L, horses):
    for k in range(L):
        w.put(x0 + k, gy + 1, z0, 'fence')
        if k % 4 == 0: w.put(x0 + k, gy + 2, z0, 'fence')
    w.put(x0, gy + 1, z0 + 1, 'hay'); w.put(x0 + L - 1, gy + 1, z0 + 1, 'cauldron')
    for i, h in enumerate(horses): w.spawns.append((x0 + 2 + i * 3, gy + 1, z0 + 2, h))


def quintain(w, x, z, gy):
    """A tilting quintain: a post with a swinging arm, a shield target at one end and a sack at the other."""
    for k in range(1, 5): w.put(x, gy + k, z, 'log_do')
    for k in (-2, -1, 1, 2): w.put(x + k, gy + 4, z, 'fence')
    w.put(x - 3, gy + 4, z, 'target'); w.put(x + 3, gy + 4, z, 'sack'); w.put(x + 3, gy + 3, z, 'chain')


def brazier(w, x, y, z):
    w.put(x, y, z, 'cauldron'); w.put(x, y + 1, z, 'campfire')


def watchtower(w, x0, z0, gy, H, banner):
    """A square timber watchtower: four corner logs, cross bracing, a ladder up the middle, a railed platform with a
    brazier and a little hip roof."""
    for (dx, dz) in ((0, 0), (4, 0), (0, 4), (4, 4)):
        for k in range(1, H + 5): w.put(x0 + dx, gy + k, z0 + dz, 'log_sp')
    for k in range(3, H, 4):                                      # bracing
        for d in range(1, 4):
            for (a, b) in (((x0 + d, z0), (x0 + d, z0 + 4)), ((x0, z0 + d), (x0 + 4, z0 + d))):
                w.put(a[0], gy + k, a[1], 'fence'); w.put(b[0], gy + k, b[1], 'fence')
    for k in range(1, H + 1): w.put(x0 + 2, gy + k, z0 + 3, 'ladder'); w.put(x0 + 2, gy + k, z0 + 4, 'log_sp')
    for x in range(x0 - 1, x0 + 6):
        for z in range(z0 - 1, z0 + 6):
            if (x, z) != (x0 + 2, z0 + 3): w.put(x, gy + H, z, 'plank')
            if x in (x0 - 1, x0 + 5) or z in (z0 - 1, z0 + 5): w.put(x, gy + H + 1, z, 'fence')
    for k in range(1, 3):                                        # the ladder goes on through the floor
        w.put(x0 + 2, gy + H + k - 1, z0 + 3, 'ladder')
    for k in range(4):
        for x in range(x0 - 1 + k, x0 + 6 - k):
            for z in range(z0 - 1 + k, z0 + 6 - k):
                if x in (x0 - 1 + k, x0 + 5 - k) or z in (z0 - 1 + k, z0 + 5 - k): w.put(x, gy + H + 5 + k, z, 'roof_slate' if k < 3 else 'plank_do')
    brazier(w, x0 + 1, gy + H + 1, z0 + 1)
    w.put(x0 + 4, gy + H + 9, z0 + 4, 'fence'); w.put(x0 + 4, gy + H + 10, z0 + 4, banner)


# ---------------------------------------------------------------- the five camps
def tourney(seed=3):
    X, Y, Z = 64, 26, 54; gy = 4
    w = Town(X, Y, Z, seed); r = w.rnd; w.GY = gy
    LZ = 24
    field(w, gy, worn=[(32, LZ, 15), (14, 42, 7), (50, 42, 7)])
    # the lists: two sanded lanes either side of a painted tilt barrier, a low fence round it, open ends
    for x in range(12, 53):
        for z in range(LZ - 4, LZ + 5):
            w.put(x, gy, z, V('minecraft:sand') if abs(z - LZ) > 0 else 'path')
        for z in (LZ - 5, LZ + 5):
            if 14 < x < 50: w.put(x, gy + 1, z, 'fence')
        if 16 <= x <= 48:
            w.put(x, gy + 1, LZ, 'w_red' if (x // 2) % 2 else 'w_yellow'); w.put(x, gy + 2, LZ, 'fence')
    for x in (16, 48): w.put(x, gy + 2, LZ, 'fence'); w.put(x, gy + 3, LZ, 'fence'); w.put(x, gy + 4, LZ, 'ban_red' if x == 16 else 'ban_blue')
    # the stand for the watchers: three rising rows of seats under a striped canopy, banners along the top
    sx0, sx1, sz = 20, 44, LZ - 8
    for x in range(sx0, sx1 + 1):
        for k in range(3):
            z = sz - k
            for y in range(gy + 1, gy + 1 + k): w.put(x, y, z, 'plank')
            w.put(x, gy + 1 + k, z, 'step'); w.mark(x, gy + 1 + k, z, 'north')
        for z in range(sz - 3, sz + 1):
            w.put(x, gy + 7, z, 'w_red' if (x // 2) % 2 else 'w_white')
        w.put(x, gy + 6, sz + 1, ('w_red' if (x // 2) % 2 else 'w_white') if x % 2 == 0 else None)       # valance
        if (x - sx0) % 6 == 0:
            for z in (sz - 3, sz + 1):
                for y in range(gy + 1, gy + 7): w.put(x, y, z, 'log_do')
            w.put(x, gy + 8, sz - 1, 'fence'); w.put(x, gy + 9, sz - 1, BANNERS[(x // 6) % 4])
    for z in range(sz - 3, sz + 1):                              # the lord's box in the middle, a size up
        for x in range(30, 35): w.put(x, gy + 8, z, 'w_yellow' if (x + z) % 2 else 'w_red')
    w.put(32, gy + 4, sz - 2, 'chair' if 'chair' in ID else 'step')
    # pavilions in a row along the south, each its own colours, doors toward the lists
    for i, x in enumerate((10, 22, 34, 46, 57)):
        z = LZ + 15 + (2 if i % 2 else 0)
        pavilion(w, x, z, gy, 4 if i != 2 else 5, HERALD[(seed + i) % len(HERALD)], (0, -1), banner=BANNERS[i % 4], stand=i % 2 == 0)
    # quintain, armourer's corner, hitching rail
    quintain(w, 6, LZ, gy)
    for (x, z, b) in ((56, LZ - 10, 'anvil'), (57, LZ - 10, 'grindstone'), (58, LZ - 10, 'smithing'), (56, LZ - 9, 'barrel'), (58, LZ - 9, 'crate')):
        w.put(x, gy + 1, z, b)
    w.chest(57, gy + 1, LZ - 9, 'armory')
    w.chest(32, gy + 1, sz - 4, 'lord'); w.put(31, gy + 1, sz - 4, 'barrel'); w.put(33, gy + 1, sz - 4, 'crate')
    # the cook's stall by the hitching rail: a fire with a pot over it, a smoker, the larder
    for (x, z, b) in ((2, LZ - 8, 'smoker'), (3, LZ - 8, 'cauldron'), (4, LZ - 8, 'barrel'), (6, LZ - 8, 'campfire')):
        w.put(x, gy + 1, z, b)
    for x in range(1, 8):
        for z in (LZ - 9, LZ - 8, LZ - 7): w.put(x, gy + 4, z, 'w_white' if x % 2 else 'w_red')
    for (x, z) in ((1, LZ - 9), (7, LZ - 9), (1, LZ - 7), (7, LZ - 7)):
        for y in range(gy + 1, gy + 4): w.put(x, y, z, 'fence')
    w.chest(2, gy + 1, LZ - 7, 'supply')
    w.spawns += [(3, gy + 1, LZ - 6, 'vill:butcher'), (57, gy + 1, LZ - 8, 'vill:weaponsmith')]
    for k in range(3): w.spawns.append((54 + k * 2, gy + 1, LZ - 12, 'knight_stand'))
    hitching(w, 4, LZ - 14, gy, 12, ['horse_brown', 'horse_white', 'horse_chestnut'])
    old.cart(w, 8, LZ + 8, gy)
    # people
    w.spawns += [(20, gy + 1, LZ - 2, 'knight'), (44, gy + 1, LZ + 2, 'knight'), (32, gy + 1, LZ + 9, 'knight'), (57, gy + 1, LZ - 7, 'knight')]
    w.spawns += [(30, gy + 4, sz - 2, 'vill:shepherd'), (35, gy + 4, sz - 2, 'vill:farmer'), (25, gy + 3, sz - 1, 'kid:x'), (40, gy + 2, sz, 'kid:x'), (24, gy + 2, sz, 'vill:mason')]
    w.put(4, gy + 1, LZ + 4, 'lectern')
    flowers(w, gy, 220)
    w.fixes = fixups.all_fixes(w)
    settle(w)
    return w


def fort(seed=4):
    X, Y, Z = 56, 30, 56; gy = 4
    w = Town(X, Y, Z, seed); r = w.rnd; w.GY = gy
    C = 28; R = 20
    field(w, gy, worn=[(C, C, 15)])
    # the bank: two blocks of earth, grassed outside, a path along the top; the palisade on its crest
    for x in range(X):
        for z in range(Z):
            d = max(abs(x - C), abs(z - C)) + .35 * math.sin(x * .7) * math.cos(z * .6)
            if R - 1.5 <= d <= R + 1.5:
                gate = abs(x - C) <= 2 and z > C
                if gate: w.put(x, gy, z, 'path'); continue
                h = 2 if abs(d - R) < 1 else 1
                for y in range(gy + 1, gy + 1 + h): w.put(x, y, z, 'dirt')
                w.put(x, gy + h, z, 'grass' if abs(d - R) >= .6 else 'path')
                if abs(d - (R + 1)) < .5:
                    hh = r.randint(4, 5)
                    for y in range(gy + h + 1, gy + h + hh): w.put(x, y, z, 'log_sp')
                    w.put(x, gy + h + hh, z, 'fence')
    # the gate tower: two posts, a walkway across with a rail, banners, a lantern over the road
    for (x, z) in ((C - 3, C + R + 1), (C + 3, C + R + 1)):
        for y in range(gy + 1, gy + 10): w.put(x, y, z, 'log_do')
    for x in range(C - 3, C + 4):
        w.put(x, gy + 7, C + R + 1, 'plank'); w.put(x, gy + 8, C + R + 2, 'fence'); w.put(x, gy + 8, C + R, 'fence')
    w.put(C - 3, gy + 10, C + R + 1, 'ban_red'); w.put(C + 3, gy + 10, C + R + 1, 'ban_red'); w.put(C, gy + 6, C + R + 1, 'lantern')
    watchtower(w, C - R + 1, C - R + 1, gy, 11, 'ban_red')
    w.chest(C - R + 4, gy + 12, C - R + 2, 'watch')
    w.spawns.append((C - R + 4, gy + 12, C - R + 4, 'knight'))
    # barracks: a long ridge tent; the captain's pavilion; the cookhouse under a lean-to
    old.tent(w, C - 5, C - 9, gy, 7, 3, 5, 'x', ('w_red', 'w_white'), 'knight', 'barracks', False)
    for u in range(-3, 7, 2):                                   # two rows of bunks down the barracks, a walk between them
        bed2(w, C - 5 + u, gy + 1, C - 10, 'north', V('minecraft:red_bed')); bed2(w, C - 5 + u, gy + 1, C - 8, 'south', V('minecraft:red_bed'))
    pavilion(w, C + 10, C - 8, gy, 4, HERALD[seed % len(HERALD)], (0, 1), table='captain', banner='ban_red', stand=True)
    for x in range(C + 6, C + 15):                              # cookhouse
        for z in range(C + 6, C + 11):
            if z == C + 10 or x in (C + 6, C + 14):
                for y in range(gy + 1, gy + 4 + (1 if z == C + 10 else 0)): w.put(x, y, z, 'log_sp' if x in (C + 6, C + 14) and z in (C + 6, C + 10) else (None if z != C + 10 else 'plank'))
            w.put(x, gy + 4 + (z - C - 6) // 4, z, 'deck')
    for (dx, b) in ((0, 'smoker'), (1, 'cauldron'), (2, 'barrel'), (3, 'barrel'), (4, 'crate'), (5, 'furnace')): w.put(C + 7 + dx, gy + 1, C + 9, b)
    w.chest(C + 13, gy + 1, C + 9, 'cookhouse')
    for k in range(3): w.put(C + 8 + k * 2, gy + 1, C + 7, 'log_hz')
    w.put(C + 10, gy + 1, C + 4, 'campfire')
    # archery range along the west bank: three butts on hay
    for k in range(3):
        z = C - 4 + k * 5
        w.put(C - 16, gy + 1, z, 'hay'); w.put(C - 16, gy + 2, z, 'target'); w.put(C - 16, gy + 1, z + 1, 'hay')
        w.put(C - 5, gy + 1, z, 'fence')
    w.put(C - 6, gy + 1, C + 8, 'fletching'); w.put(C - 5, gy + 1, C + 8, 'barrel')
    # the armoury: a lean-to against the bank with a forge, racks of arms and the armoury chest
    for x in range(C - 17, C - 11):
        for z in (C + 12, C + 13, C + 14):
            w.put(x, gy + 4, z, 'deck')
        for y in range(gy + 1, gy + 4): w.put(x, y, C + 15, 'plank_do') if x in (C - 17, C - 12) else None
    for (x, b) in ((C - 16, 'blast'), (C - 15, 'anvil'), (C - 14, 'grindstone')): w.put(x, gy + 1, C + 14, b)
    w.chest(C - 13, gy + 1, C + 14, 'armory')
    w.spawns += [(C - 15, gy + 1, C + 13, 'knight_stand'), (C - 13, gy + 1, C + 12, 'knight_stand')]
    w.spawns += [(C - 6, gy + 1, C + 9, 'vill:fletcher'), (C + 9, gy + 1, C + 8, 'vill:butcher'), (C - 15, gy + 1, C + 12, 'vill:armorer')]
    hitching(w, C + 4, C + 15, gy, 12, ['horse_brown', 'horse_black'])
    w.put(C - 10, gy + 1, C + 12, 'lectern')
    old.dummy(w, C - 10, C + 6, gy)
    w.spawns += [(C - 2, gy + 1, C + 2, 'knight'), (C + 8, gy + 1, C, 'knight'), (C - 12, gy + 1, C, 'knight'), (C - R + 3, gy + 12, C - R + 3, 'knight')]
    for (x, z) in ((C - 8, C + 2), (C + 2, C - 2), (C + 4, C + 14)): w.put(x, gy + 1, z, 'fence'); w.put(x, gy + 2, z, 'lantern')
    flowers(w, gy, 160, keep=lambda x, z: max(abs(x - C), abs(z - C)) < R - 2)
    w.fixes = fixups.all_fixes(w)
    settle(w)
    return w


def stream(seed=5):
    X, Y, Z = 60, 24, 52; gy = 4
    w = Town(X, Y, Z, seed); r = w.rnd; w.GY = gy
    field(w, gy, worn=[(18, 26, 9), (44, 24, 9)])
    def sx(z): return 31 + 4 * math.sin(z / 8)
    # the stream rises from a spring under a mossy rock at the north end and runs into a reed pond at the south end:
    # all of its water stays inside the camp, banked on every side
    z0, z1 = 6, Z - 10; pcx, pcz, pR = sx(z1) + 1, z1, 5.5
    for x in range(X):                                           # the stream, two deep in the middle, reeds on its banks
        for z in range(Z):
            d = abs(x - sx(z)) if z0 <= z <= z1 else 99
            dp = math.hypot(x - pcx, z - pcz)
            if dp < pR: d = min(d, dp * 3.2 / pR)
            if z < z0 and abs(x - sx(z0)) < 2.4 and z >= z0 - 2: d = min(d, 1.0 + (z0 - z))
            if d < 3.2:
                depth = 2 if d < 1.8 else 1
                for y in range(gy - depth + 1, gy + 1): w.put(x, y, z, 'water')
                w.put(x, gy - depth, z, r.choice(['gravel', 'sand', 'gravel', 'clay' if 'clay' in ID else 'gravel']))
            elif d < 4.5:
                w.put(x, gy, z, r.choice(['sand', 'gravel', 'grass', 'grass']))
                if r.random() < .25: w.put(x, gy + 1, z, V('minecraft:sugar_cane') if r.random() < .4 else 'tall_grass')
    for x in range(int(sx(z0)) - 3, int(sx(z0)) + 4):            # the spring rock the water wells up from
        for z in range(z0 - 5, z0 - 1):
            for y in range(gy + 1, gy + 4):
                if math.hypot((x - sx(z0)) / 3.2, (z - (z0 - 3)) / 2.2, (y - gy - .5) / 2.6) < 1 and r.random() < .95:
                    w.put(x, y, z, r.choice([V('minecraft:mossy_cobblestone'), V('minecraft:mossy_cobblestone'), V('minecraft:moss_block'), V('minecraft:andesite')]))
    for (x, z) in ((pcx - 4, pcz + 3), (pcx + 4, pcz - 2), (pcx - 2, pcz - 4), (pcx + 3, pcz + 4)):
        if w.get(int(x), gy, int(z)) == ID['water']: w.put(x, gy + 1, z, 'lily')
    # the footbridge
    bz = 26
    for x in range(int(sx(bz)) - 5, int(sx(bz)) + 6):
        for z in (bz - 1, bz, bz + 1): w.put(x, gy + 1, z, 'deck')
        for z in (bz - 2, bz + 2):
            if abs(x - sx(bz)) < 4: w.put(x, gy + 2, z, 'fence')
    # west bank: two pavilions round a fire with log seats; east bank: ridge tent, drying racks, the jetty
    pavilion(w, 12, 16, gy, 4, HERALD[(seed + 1) % 8], (1, 0), table='tent', banner='ban_green', stand=True)
    pavilion(w, 12, 37, gy, 4, HERALD[(seed + 3) % 8], (1, 0), table='tent', banner='ban_green')
    w.put(18, gy + 1, 26, 'campfire')
    for (dx, dz) in ((-3, 0), (3, 0), (0, -3), (0, 3)): w.put(18 + dx, gy + 1, 26 + dz, 'log_hz')
    for k in (-1, 0, 1): w.put(18 + k, gy + 3, 26, 'chain' if k == 0 else 'fence')
    old.tent(w, 46, 15, gy, 4, 3, 4, 'x', ('w_green', 'w_white'), 'knight', 'tent', False)
    for k in range(3):                                           # drying racks with hides and fish
        x = 42 + k * 4
        for y in (gy + 1, gy + 2, gy + 3): w.put(x, y, 34, 'fence'); w.put(x + 2, y, 34, 'fence')
        w.put(x + 1, gy + 3, 34, 'fence'); w.put(x + 1, gy + 2, 34, r.choice(['hide', 'carpet', 'w_brown']))
    jx = int(sx(40)) + 2
    for x in range(jx - 5, jx + 1):
        w.put(x, gy + 1, 40, 'deck'); w.put(x, gy + 1, 41, 'deck')
    for x in (jx - 5, jx - 2):
        for y in range(gy - 1, gy + 1): w.put(x, y, 40, 'log_sp'); w.put(x, y, 41, 'log_sp')
    w.put(jx - 5, gy + 2, 40, 'barrel'); w.put(jx, gy + 2, 41, 'lantern')
    w.chest(jx - 4, gy + 2, 41, 'fishing')
    w.put(48, gy + 1, 36, 'cauldron'); w.put(49, gy + 1, 36, 'barrel')
    w.spawns += [(jx - 3, gy + 2, 40, 'vill:fisherman'), (47, gy + 1, 37, 'vill:leatherworker'), (20, gy + 1, 30, 'kid:x')]
    w.chest(50, gy + 1, 22, 'supply')
    old.cart(w, 46, 42, gy)
    hitching(w, 40, 6, gy, 10, ['horse_white', 'cow' if seed % 2 else 'sheep'])
    w.put(16, gy + 1, 30, 'lectern')
    w.spawns += [(16, gy + 1, 24, 'knight'), (20, gy + 1, 28, 'knight'), (44, gy + 1, 26, 'knight')]
    w.spawns += [(int(sx(10)), gy, 10, 'minecraft:salmon'), (int(sx(30)), gy, 30, 'minecraft:salmon')]
    flowers(w, gy, 260)
    w.fixes = fixups.all_fixes(w)
    settle(w)
    return w


def siege(seed=6):
    X, Y, Z = 64, 26, 64; gy = 4
    w = Town(X, Y, Z, seed); r = w.rnd; w.GY = gy
    field(w, gy, worn=[(32, 32, 12)])
    # the trench: a sunken line with sharpened stakes leaning out of its lip
    for x in range(4, 60):
        z = int(10 + 2 * math.sin(x / 6))
        for dz in (0, 1):
            w.put(x, gy, z + dz, 'cdirt'); w.put(x, gy - 1, z + dz, 'cdirt')
            w.put(x, gy, z + dz, None)
        if x % 3 == 0 and r.random() < .7: w.put(x, gy + 1, z - 1, 'fence'); w.put(x, gy + 2, z - 1, 'fence' if r.random() < .5 else None)
    # the trebuchet: a frame of dark logs, its throwing arm fallen and lying across the grass, the sling rotted
    tx, tz = 40, 30
    for dz in (-3, 3):
        for k in range(10):                                         # A-frame legs
            for s in (-1, 1): w.put(tx + s * (4 - k * .4), gy + 1 + k, tz + dz, 'log_do')
        for x in range(tx - 6, tx + 7): w.put(x, gy + 1, tz + dz, 'log_do')
    for dz in range(-3, 4): w.put(tx, gy + 10, tz + dz, 'log_do')
    for k in range(16):                                             # the fallen arm
        w.put(tx - 2 - k, gy + 1 + max(0, 4 - k // 3), tz + int(k * .3), 'log_do')
    for dx in range(-2, 3):                                          # the counterweight box, burst
        for dz in range(-2, 3):
            for y in range(gy + 1, gy + 3):
                if abs(dx) == 2 or abs(dz) == 2 or y == gy + 1: w.put(tx + 6 + dx, y, tz + dz, 'plank_do' if r.random() < .8 else None)
            if r.random() < .5: w.put(tx + 6 + dx, gy + 3, tz + dz, 'cobble_m')
    for k in range(6): w.put(tx - 18 - k, gy + 1, tz + 5 + k % 2, 'w_brown' if k % 2 else None)
    for _ in range(14):
        x, z = tx + r.randint(-7, 9), tz + r.randint(-4, 4); y = gy + 1
        while w.get(x, y, z) and y < gy + 11: y += 1
        if r.random() < .6: w.put(x, y, z, 'vine' if w.get(x, y - 1, z) == ID['log_do'] else 'cobweb')
    # stone shot piled where the ammunition wagon stood
    for (dx, dz, h) in ((0, 0, 2), (1, 0, 1), (0, 1, 1), (-1, 0, 1)):
        for y in range(h): w.put(tx - 8 + dx, gy + 1 + y, tz - 9 + dz, 'cobble_m')
    old.cart(w, tx - 6, tz - 12, gy, broken=True)
    # fallen pavilions and a still-standing ridge tent with its canvas rotted
    for (x, z, i) in ((14, 24, 0), (14, 40, 1), (26, 48, 2), (48, 48, 3)):
        pavilion(w, x, z, gy, 4, [('w_lgray', 'w_brown'), ('w_white', 'w_lgray'), ('w_brown', 'w_lgray'), ('w_lgray', 'w_white')][i], (1, 0), ruined=True)
    old.tent(w, 26, 32, gy, 3, 3, 4, 'z', ('w_lgray', 'w_brown'), 'abandoned', 'captain', True, commander=True)
    w.put(26, gy + 1, 35, 'lectern')
    # the graves: rows of low mounds, a cross of fence posts at each head, some with a helm on the cross
    for k in range(18):
        gx, gz = 46 + (k % 6) * 3, 6 + (k // 6) * 5 + 14
        if gz > 58: continue
        for dz in range(3): w.put(gx, gy + 1, gz + dz, 'cdirt' if dz else 'podzol')
        w.put(gx, gy + 1, gz - 1, 'fence'); w.put(gx, gy + 2, gz - 1, 'fence'); w.put(gx, gy + 3, gz - 1, 'fence')
        if r.random() < .3: w.put(gx, gy + 4, gz - 1, 'skull')
        if r.random() < .5: w.put(gx, gy + 2, gz + 2, r.choice(['flower_w', 'flower_p', 'flower_y']))
    old.remains(w, 32, 30, gy); old.remains(w, 20, 18, gy); old.remains(w, 44, 40, gy); old.remains(w, 38, 22, gy)
    for (x, z) in ((32, 32), (20, 30)):
        w.put(x, gy + 1, z, 'campfire_off')
        for (dx, dz) in ((-2, 0), (2, 0)): w.put(x + dx, gy + 1, z + dz, 'log_hz')
    w.chest(tx - 10, gy + 1, tz - 9, 'quartermaster'); w.chest(16, gy + 1, 27, 'tent'); w.chest(48, gy + 1, 52, 'tent')
    for (gx, gz) in ((49, 20), (55, 30)): w.chest(gx, gy + 1, gz, 'grave')            # a soldier's box left on his grave
    w.spawns += [(50, gy + 1, 36, 'wolf'), (52, gy + 1, 37, 'wolf'), (8, gy + 1, 16, 'wolf')]
    for (x, z) in ((8, 12), (30, 8), (56, 20)):                     # tattered standards still up
        for y in range(gy + 1, gy + 6): w.put(x, y, z, 'fence')
        if r.random() < .6: w.put(x, gy + 6, z, 'ban_green')
    # the meadow takes it back: grass, ferns, flowers, moss creeping over the worn ground
    for x in range(X):
        for z in range(Z):
            if w.get(x, gy, z) in (ID['path'], ID['cdirt'], ID['gravel']) and r.random() < .35: w.put(x, gy, z, r.choice(['grass', 'moss']))
    flowers(w, gy, 900, kinds=('tall_grass', 'tall_grass', 'tall_grass', 'fern', 'flower_w', 'flower_y', 'flower_p', 'flower_r', 'dead_bush'))
    w.fixes = fixups.all_fixes(w)
    settle(w)
    return w


def hideout(seed=7):
    X, Y, Z = 64, 32, 58; gy = 4
    w = Town(X, Y, Z, seed); r = w.rnd; w.GY = gy
    C = 32
    field(w, gy, worn=[(C, 30, 13)])
    rock = ['rock', 'rock', 'rock2', 'tuff2', 'cobble2', 'stone', 'cobble_m', V('minecraft:andesite')]
    # the horseshoe: a ring of rock lumps, open to the south, tallest at the back
    H = np.zeros((X, Z), int)
    for k in range(90):
        a = math.pi * (-.15 + 1.3 * k / 89) + math.pi           # from west, round the north, to the east
        rad = 20 + r.uniform(-1.5, 2.5)
        cx, cz = C + math.cos(a) * rad, 30 + math.sin(a) * rad * .9
        top = 7 + int(7 * math.sin(k / 89 * math.pi)) + r.randint(-1, 2)
        br = r.uniform(3.5, 5.5)
        for x in range(int(cx - br - 1), int(cx + br + 2)):
            for z in range(int(cz - br - 1), int(cz + br + 2)):
                if 0 <= x < X and 0 <= z < Z:
                    d = math.hypot(x - cx, z - cz)
                    if d < br: H[x, z] = max(H[x, z], int(top * (1 - (d / br) ** 2.2)))
    for x in range(X):
        for z in range(Z):
            for y in range(gy + 1, gy + 1 + H[x, z]): w.put(x, y, z, rock[(x * 5 + y * 3 + z) % len(rock)])
            if H[x, z] > 1 and r.random() < .3: w.put(x, gy + H[x, z] + 1, z, r.choice(['tall_grass', 'fern', 'moss']))
    # platforms on the inner face of the rock, joined by plank walks and ladders
    def platform(x0, z0, x1, z1, y):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if w.get(x, y, z) == 0 or w.get(x, y, z) in [ID[k] for k in ('tall_grass', 'fern')]: w.put(x, y, z, 'plank')
                if (x in (x0, x1) and z in (z0, z1)):
                    for yy in range(gy + 1, y):
                        if w.get(x, yy, z) == 0: w.put(x, yy, z, 'log_sp')
                if (x in (x0, x1) or z in (z0, z1)) and w.get(x, y + 1, z) == 0: w.put(x, y + 1, z, 'fence')
    platform(C - 14, 14, C - 8, 20, gy + 6); platform(C + 8, 13, C + 14, 19, gy + 7)
    platform(C - 4, 9, C + 4, 14, gy + 11)
    for (x, z, y0, y1) in ((C - 11, 21, gy + 1, gy + 7), (C + 11, 20, gy + 1, gy + 8), (C, 15, gy + 1, gy + 12)):
        for y in range(y0, y1): w.put(x, y, z, 'ladder')
        w.put(x, y0 - 1 + (y1 - y0), z, None)
        for y in range(y0, y1):
            if w.get(x, y, z - 1) == 0: w.put(x, y, z - 1, 'log_sp')
    # the rope bridge between the horns across the mouth, sagging, with chain rails
    za = 44
    xa, xb = C - 18, C + 18
    for x in range(xa, xb + 1):
        t = (x - xa) / (xb - xa); y = gy + 10 - int(round(3 * math.sin(t * math.pi)))
        w.put(x, y, za, 'deck'); w.put(x, y + 1, za - 1, 'chain'); w.put(x, y + 1, za + 1, 'chain')
    for x in (xa, xb):
        for y in range(gy + 1, gy + 12): w.put(x, y, za - 1, 'log_sp'); w.put(x, y, za + 1, 'log_sp')
    # the lookout nest on the tallest rock
    ln = (C, 5); topy = gy + 1 + int(H[C - 2:C + 3, 2:9].max())
    for x in range(C - 2, C + 3):
        for z in range(3, 8):
            w.put(x, topy, z, 'plank')
            if x in (C - 2, C + 2) or z in (3, 7): w.put(x, topy + 1, z, 'fence')
    for (x, z) in ((C - 2, 3), (C + 2, 3), (C - 2, 7), (C + 2, 7)):
        for y in range(topy + 1, topy + 4): w.put(x, y, z, 'fence')
    for x in range(C - 3, C + 4):
        for z in range(2, 9): w.put(x, topy + 4, z, 'w_black' if (x + z) % 2 else 'w_red')
    brazier(w, C + 1, topy + 1, 6)
    w.chest(C - 1, topy + 1, 4, 'lookout')
    w.spawns.append((C, topy + 1, 5, 'deserter'))
    # the hold: black and red tents, the stolen wagon, loot piles, a cage with a prisoner, the fire
    old.tent(w, C - 9, 30, gy, 3, 3, 4, 'z', ('w_black', 'w_red'), 'deserter', 'captain', False, commander=True)
    old.tent(w, C + 10, 28, gy, 2, 3, 4, 'z', ('w_gray', 'w_black'), 'deserter', 'loot', False)
    old.cart(w, C + 4, 40, gy)
    for (x, z, h) in ((C - 3, 18, 2), (C - 2, 18, 1), (C - 3, 19, 1), (C + 3, 18, 2), (C + 4, 18, 1)):
        for y in range(h): w.put(x, gy + 1 + y, z, 'barrel' if (x + y) % 2 else 'crate')
    w.chest(C - 2, gy + 1, 19, 'stash'); w.chest(C + 4, gy + 1, 19, 'stash'); w.chest(C, gy + 12, 11, 'stash')
    for x in range(C + 12, C + 16):
        for z in range(36, 40):
            edge = x in (C + 12, C + 15) or z in (36, 39)
            for y in (gy + 1, gy + 2):
                if edge: w.put(x, y, z, 'bars')
            w.put(x, gy + 3, z, 'plank_do')
    w.spawns.append((C + 13, gy + 1, 37, 'vill:cartographer'))       # someone they took on the road
    w.put(C + 14, gy + 1, 38, 'bed'); w.put(C + 14, gy + 1, 37, 'bed')   # a straw pallet in the cage
    w.put(C, gy + 1, 30, 'campfire')
    for (dx, dz) in ((-3, 0), (3, 0), (0, -3)): w.put(C + dx, gy + 1, 30 + dz, 'log_hz')
    for k in (-1, 0, 1): w.put(C + k, gy + 3, 30, 'chain' if k == 0 else 'fence')
    for (x, z) in ((C - 5, 52), (C + 5, 52)):                        # a warning at the mouth
        for y in range(gy + 1, gy + 4): w.put(x, y, z, 'fence')
        w.put(x, gy + 4, z, 'skull')
    w.put(C - 12, gy + 1, 26, 'lectern')
    w.spawns += [(C - 4, gy + 1, 32, 'deserter'), (C + 4, gy + 1, 28, 'deserter'), (C - 10, gy + 7, 15, 'deserter'), (C + 10, gy + 8, 15, 'deserter'),
                 (C - 8, gy + 1, 38, 'deserter'), (C + 6, gy + 1, 22, 'horse_black')]
    flowers(w, gy, 200)
    w.fixes = fixups.all_fixes(w)
    settle(w)
    return w


ALL = {'tourney': tourney, 'fort': fort, 'stream': stream, 'siege': siege, 'hideout': hideout}

if __name__ == '__main__':
    import sys, rq
    for k in (sys.argv[1:] or ALL):
        w = ALL[k](); g = w.g; X, Y, Z = g.shape
        print(k, g.shape, len(w.chests), len(w.spawns))
        rq.see(g, f'/tmp/camp_{k}.jpg', False, views=[((-12, 40, -14), (X / 2, 4, Z / 2)), ((X / 2, 18, Z + 20), (X / 2, 6, Z / 2))], W=800, H=460)
