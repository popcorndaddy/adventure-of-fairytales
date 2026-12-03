"""Knight campsites in three states from one layout: a living camp, an abandoned one and a deserters' camp."""
import numpy as np, math, random, json
from blocks import ID
from feywood2 import World

STRIPES = {'knight': [('w_red', 'w_white'), ('w_green', 'w_white'), ('w_blue', 'w_white'), ('w_green', 'w_white')],
           'abandoned': [('w_lgray', 'w_brown'), ('w_lgray', 'w_white'), ('w_brown', 'w_lgray'), ('w_white', 'w_lgray')],
           'deserter': [('w_black', 'w_red'), ('w_gray', 'w_black'), ('w_black', 'w_gray'), ('w_red', 'w_black')]}
BANNER = {'knight': 'ban_red', 'abandoned': 'ban_green', 'deserter': 'ban_black'}

def tent(w, cx, cz, gy, L, hw, H, axis, cols, kind, table, ruined=False, commander=False):
    """A ridged canvas tent: striped walls stepping up to a ridge pole, a closed back, open flaps at the front."""
    rnd = w.rnd; a, b = cols
    def P(u, v):    # u along the tent's length, v across it
        return (cx + u, cz + v) if axis == 'x' else (cx + v, cz + u)
    Hh = H if not ruined else max(2, H - 2)
    for u in range(-L, L + 1):
        for k in range(Hh):
            half = hw - k * hw / Hh
            for v in range(-hw - 1, hw + 2):
                x, z = P(u, v)
                outer = half - 1 < abs(v) <= half + .5
                if ruined and rnd.random() < .18: continue                # holes in a rotten tent
                if outer:
                    w.put(x, gy + 1 + k, z, a if (u // 2) % 2 == 0 else b)
                elif u == -L and abs(v) <= half:                          # back wall
                    w.put(x, gy + 1 + k, z, a)
                elif u == L and abs(v) <= half and abs(v) >= half - 1 and k < Hh - 1:   # flaps pinned open
                    w.put(x, gy + 1 + k, z, b)
    # ridge pole and end posts
    for u in range(-L - 1, L + 2):
        x, z = P(u, 0)
        if -L <= u <= L: w.put(x, gy + Hh, z, 'log_hz' if not ruined or rnd.random() < .7 else None)
    for u in (-L - 1, L + 1):
        x, z = P(u, 0)
        for y in range(gy + 1, gy + Hh + 1 + (3 if commander else 0)): w.put(x, y, z, 'fence')
        if commander: w.put(x, gy + Hh + 4, z, BANNER[kind])
    # guy ropes: fence posts out to the sides
    if not ruined:
        for u in (-L + 1, L - 1):
            for sg in (-1, 1):
                x, z = P(u, sg * (hw + 2)); w.put(x, gy + 1, z, 'fence')
    # inside
    fx, fz = P(-L + 1, -1); w.put(fx, gy + 1, fz, 'bed' if not ruined else 'cobweb'); fx2, fz2 = P(-L + 2, -1); w.put(fx2, gy + 1, fz2, 'bed' if not ruined else 'w_lgray')
    x, z = P(-L + 1, 1); w.chest(x, gy + 1, z, table)
    x, z = P(-L + 2, 1); w.put(x, gy + 1, z, 'barrel')
    if commander:
        x, z = P(0, 0); w.put(x, gy + 1, z, 'cartography'); x, z = P(1, 0); w.put(x, gy + 1, z, 'candle' if not ruined else None)
        x, z = P(0, 1); w.put(x, gy + 1, z, 'lectern')
    if not ruined:
        x, z = P(0, 0); w.put(x, gy + Hh, z, 'chain'); w.put(x, gy + Hh - 1, z, 'lantern')
    else:
        for _ in range(4):
            x, z = P(rnd.randint(-L, L), rnd.randint(-1, 1))
            w.put(x, gy + rnd.randint(1, 2), z, 'cobweb', over=False)

def dummy(w, x, z, gy):
    w.put(x, gy + 1, z, 'fence'); w.put(x, gy + 2, z, 'hay'); w.put(x, gy + 3, z, 'pumpkin')
    w.put(x - 1, gy + 2, z, 'fence'); w.put(x + 1, gy + 2, z, 'fence')

def cart(w, x, z, gy, broken=False):
    """A covered wagon: plank bed on two axles, four spoked wheels, canvas hoops, a load of barrels and sacks, shafts out front."""
    r = w.rnd; tilt = 1 if broken else 0
    for dx in range(-3, 4):                                             # the bed, with side boards
        for dz in (-1, 0, 1):
            yb = gy + 2 - (tilt if broken and dx >= 2 and dz == 1 else 0)
            w.put(x + dx, yb, z + dz, 'plank_do' if dz == 0 else 'plank')
            if abs(dz) == 1 and abs(dx) < 3: w.put(x + dx, yb + 1, z + dz, 'trapdoor')
        w.put(x + dx, gy + 1, z, 'log_sp') if dx in (-2, 2) else None    # the axles
    for ax_ in (-2, 2):                                                 # wheels: a hub with four spokes and a rim
        for sz in (-2, 2):
            if broken and ax_ == 2 and sz == 2: continue
            cx, cy, cz = x + ax_, gy + 1, z + sz
            w.put(cx, cy, cz, 'log_do')
            for (u, v) in ((-1, 0), (1, 0), (0, 1), (0, -1)): w.put(cx + u, cy + v, cz, 'frame_do')
            for (u, v) in ((-1, 1), (1, 1), (-1, -1), (1, -1)):
                if cy + v > gy: w.put(cx + u, cy + v, cz, 'fence')
    if broken: w.put(x + 3, gy + 1, z + 2, 'frame_do')                    # the lost wheel, lying in the grass
    for dx in (-3, -1, 1, 3):                                            # canvas on hoops
        for dz in (-2, 2): w.put(x + dx, gy + 3, z + dz, 'fence'); w.put(x + dx, gy + 4, z + dz, 'fence')
    for dx in range(-3, 4):
        if broken and dx > 1: continue
        for dz in (-2, -1, 0, 1, 2):
            y = gy + 5 if abs(dz) < 2 else gy + 4
            w.put(x + dx, y, z + dz, 'w_white' if not broken or r.random() < .7 else None)
        for dz in (-2, 2): w.put(x + dx, gy + 4, z + dz, 'w_white') if not broken else None
    for (dx, dz, n) in ((-2, 0, 'barrel'), (-1, -1, 'sack'), (0, 0, 'hay'), (1, 1, 'sack'), (2, 0, 'crate'), (-1, 1, 'barrel')):
        w.put(x + dx, gy + 3, z + dz, n)
    for k in range(1, 5): w.put(x + 3 + k, gy + 2, z - 1, 'fence'); w.put(x + 3 + k, gy + 2, z + 1, 'fence')     # shafts
    w.put(x + 8, gy + 2, z, 'fence')

def remains(w, x, z, gy):
    """What's left of a warrior: bones, a skull, a rusted helmet on a post nearby."""
    w.put(x - 1, gy + 1, z + 1, 'bone')
    w.spawns.append((x, gy + 1, z, 'remains_stand'))                    # exported as a Realm RPG skeleton
    if w.rnd.random() < .6: w.spawns.append((x + 2, gy + 1, z - 1, 'remains_stand'))

def generate(kind='knight', seed=3):
    X, Y, Z = 48, 22, 48
    w = World(X, Y, Z, seed + hash(kind) % 97); rnd = w.rnd
    gy = 4; C = 24
    for x in range(X):
        for z in range(Z):
            for y in range(gy): w.g[x, y, z] = ID['dirt']
            d = math.hypot(x - C, z - C)
            # worn ground: a trampled clearing of dirt, podzol and gravel that fades into grass
            r = 9 + 2 * math.sin(math.atan2(z - C, x - C) * 3) + rnd.uniform(-1, 1)
            if d < r: b = rnd.choice(['cdirt', 'cdirt', 'path', 'podzol', 'gravel'] if kind != 'abandoned' else ['cdirt', 'podzol', 'moss', 'grass', 'grass'])
            elif d < r + 3 and rnd.random() < .5: b = rnd.choice(['cdirt', 'podzol', 'path'])
            else: b = 'grass'
            w.g[x, gy, z] = ID[b]
    # campfire ring with log seats and barrels
    w.put(C, gy + 1, C, 'campfire' if kind != 'abandoned' else 'campfire_off')
    for k in range(8):
        a = k * math.pi / 4
        w.put(C + round(math.cos(a) * 1.5), gy + 1, C + round(math.sin(a) * 1.5), 'stone_b' if k % 2 else None)
    for (dx, dz, ax) in ((-4, 0, 'z'), (4, 0, 'z'), (0, -4, 'x'), (0, 4, 'x')):
        for k in (-1, 0, 1):
            if kind == 'abandoned' and rnd.random() < .3: continue
            w.put(C + dx + (k if ax == 'x' else 0), gy + 1, C + dz + (k if ax == 'z' else 0), 'log_hz')
    w.put(C + 3, gy + 1, C + 3, 'barrel'); w.put(C - 3, gy + 1, C - 3, 'cauldron'); w.put(C - 3, gy + 1, C + 3, 'barrel')
    # tents round the fire, doors facing in
    cols = STRIPES[kind]; ruined = kind == 'abandoned'
    t_tab = {'knight': 'camp', 'abandoned': 'abandoned', 'deserter': 'deserter'}[kind]
    tent(w, C - 13, C, gy, 3, 3, 4, 'x', cols[0], kind, t_tab, ruined, commander=True)
    tent(w, C + 13, C - 6, gy, 2, 3, 4, 'x', cols[1], kind, t_tab, ruined)
    tent(w, C + 3, C - 14, gy, 2, 3, 4, 'z', cols[2], kind, t_tab, ruined)
    tent(w, C + 11, C + 11, gy, 2, 2, 3, 'x', cols[3], kind, t_tab, ruined)
    # banners and lantern posts
    for (x, z) in ((C - 6, C - 6), (C + 6, C + 7), (C - 7, C + 8)):
        for y in range(gy + 1, gy + 5): w.put(x, y, z, 'fence')
        if kind == 'abandoned' and rnd.random() < .5: continue
        w.put(x, gy + 5, z, BANNER[kind] if (x + z) % 2 else 'lantern')
    # hay, crates and a supply cart
    for (x, z, h) in ((C - 9, C - 10, 2), (C - 8, C - 10, 1), (C - 9, C - 9, 1)):
        for y in range(h): w.put(x, gy + 1 + y, z, 'hay')
    for (x, z, h) in ((C + 8, C + 2, 2), (C + 9, C + 2, 1), (C + 8, C + 3, 1)):
        for y in range(h): w.put(x, gy + 1 + y, z, 'crate' if y == 0 else 'barrel')
    cart(w, C - 2, C + 15, gy, broken=ruined)
    w.chest(C + 9, gy + 1, C + 3, {'knight': 'supply', 'abandoned': 'abandoned', 'deserter': 'stash'}[kind])
    if kind == 'knight':
        # training yard: dummies and a weapon rack; a horse pen with hay and a trough
        for x in (C - 15, C - 12): dummy(w, x, C + 12, gy)
        for dz in range(-1, 2): w.put(C - 18, gy + 1, C + 12 + dz, 'fence')
        w.spawns += [(C - 18, gy + 1, C + 11, 'knight_stand'), (C - 18, gy + 1, C + 13, 'knight_stand')]
        for x in range(C + 15, C + 23):
            for z in range(C - 18, C - 11):
                if x in (C + 15, C + 22) or z in (C - 18, C - 12): w.put(x, gy + 1, z, 'fence')
        w.put(C + 20, gy + 1, C - 16, 'hay'); w.put(C + 17, gy + 1, C - 16, 'cauldron')
        w.spawns += [(C + 18, gy + 1, C - 14, 'horse_brown'), (C + 20, gy + 1, C - 13, 'horse_white')]
        w.spawns += [(C - 20, gy + 1, C - 12, 'cow' if seed % 2 else 'sheep')]      # wandering by the crop plot
        w.put(C + 3, gy + 1, C + 8, 'anvil'); w.put(C + 4, gy + 1, C + 8, 'grindstone'); w.put(C + 5, gy + 1, C + 8, 'smithing')
        w.spawns += [(C - 5, gy + 1, C + 1, 'knight'), (C + 2, gy + 1, C - 5, 'knight'), (C + 6, gy + 1, C + 6, 'knight')]
    elif kind == 'abandoned':
        remains(w, C + 2, C + 3, gy); remains(w, C - 11, C + 4, gy); remains(w, C + 12, C - 2, gy)
        for _ in range(260):                                   # the meadow taking it back
            x, z = rnd.randrange(X), rnd.randrange(Z)
            if w.get(x, gy + 1, z) == 0 and w.g[x, gy, z] in (ID['grass'], ID['moss']): w.put(x, gy + 1, z, rnd.choice(['tall_grass', 'fern', 'flower_y']))
        w.put(C - 13, gy + 1, C + 2, 'lectern')                 # the last captain's journal
    else:
        # a palisade of sharpened logs round the back half, a cage, stolen goods
        for k in range(0, 52):
            a = math.pi * 0.55 + k * math.pi * 1.0 / 52
            x, z = C + math.cos(a) * 21, C + math.sin(a) * 21
            h = rnd.randint(4, 6)
            for y in range(gy + 1, gy + h): w.put(x, y, z, 'log_sp')
            w.put(x, gy + h, z, 'fence')
        for x in range(C - 4, C):
            for z in range(C + 9, C + 13):
                edge = x in (C - 4, C - 1) or z in (C + 9, C + 12)
                for y in (gy + 1, gy + 2):
                    if edge: w.put(x, y, z, 'bars')
                w.put(x, gy + 3, z, 'crate')
        w.put(C - 2, gy + 1, C + 11, 'skull')
        w.spawns += [(C + 10, gy + 1, C - 12, 'horse_black')]                 # a stolen warhorse, still saddled
        for (x, z) in ((C + 6, C + 12), (C + 7, C + 12), (C + 6, C + 13)): w.put(x, gy + 1, z, 'barrel'); w.put(x, gy + 2, z, 'barrel')
        w.chest(C + 8, gy + 1, C + 12, 'stash')
        w.spawns += [(C - 5, gy + 1, C + 1, 'deserter'), (C + 3, gy + 1, C - 5, 'deserter'), (C + 6, gy + 1, C + 5, 'deserter'), (C - 9, gy + 1, C - 4, 'deserter')]
    # the busy details: lanterns on crates, firewood, bedrolls by the fire, a spit, a fenced crop plot
    if kind != 'abandoned':
        w.put(C + 8, gy + 3, C + 2, 'lantern'); w.put(C - 9, gy + 3, C - 10, 'lantern'); w.put(C + 3, gy + 2, C + 3, 'lantern')
        for k in (-1, 0, 1): w.put(C + k, gy + 3, C, 'chain' if k == 0 else 'fence')   # a cooking spit over the fire
    for dz in range(3): 
        for dy in range(2 if kind != 'abandoned' else 1): w.put(C - 7, gy + 1 + dy, C - 2 + dz, 'log_hz')      # stacked firewood
    for (x, z, c) in ((C - 2, C + 6, 'w_red'), (C + 6, C - 2, 'w_green'), (C - 6, C - 3, 'w_blue')):
        w.put(x, gy + 1, z, 'carpet'); w.put(x + 1, gy + 1, z, 'carpet')                            # bedrolls
    if kind == 'knight':
        px0, pz0 = C - 22, C - 20
        for dx in range(9):
            for dz in range(7):
                x, z = px0 + dx, pz0 + dz
                if dx in (0, 8) or dz in (0, 6): w.put(x, gy + 1, z, 'fence')
                else: w.g[x, gy, z] = ID['farmland']; w.put(x, gy + 1, z, 'crop')
        w.put(px0 + 4, gy + 2, pz0, 'lantern')
        # a table under an awning with a map: the quartermaster
        for dx in range(-1, 2): w.put(C + 6 + dx, gy + 1, C + 8 - 4, 'crate')
        for dx in range(-2, 3):
            for dz in range(-1, 2): w.put(C + 6 + dx, gy + 4, C + 4 + dz, 'w_red' if (dx + 2) % 2 == 0 else 'w_white')
            for sg in (-1, 1): w.put(C + 6 + dx, gy + 3, C + 4 + sg * 2, None)
        for dx in (-2, 2):
            for dz in (-1, 1):
                for y in range(gy + 1, gy + 4): w.put(C + 6 + dx, y, C + 4 + dz, 'fence')
    # wildflowers and grass round the edges
    for _ in range(140):
        x, z = rnd.randrange(X), rnd.randrange(Z)
        if w.get(x, gy + 1, z) == 0 and w.g[x, gy, z] == ID['grass'] and math.hypot(x - C, z - C) > 12:
            w.put(x, gy + 1, z, rnd.choice(['tall_grass', 'tall_grass', 'fern', 'flower_p', 'flower_y', 'flower_r']))
    return w

if __name__ == '__main__':
    for k in ('knight', 'abandoned', 'deserter'):
        w = generate(k)
        np.save(f'/home/claude/structures/camp_{k}.npy', w.g)
        json.dump({'chests': w.chests, 'spawns': [list(map(lambda v: float(v) if isinstance(v, (int, float)) else v, s)) for s in w.spawns]}, open(f'/home/claude/structures/camp_{k}_meta.json', 'w'))
        print(k, int((w.g > 0).sum()), len(w.chests), 'chests', len(w.spawns), 'spawns')
