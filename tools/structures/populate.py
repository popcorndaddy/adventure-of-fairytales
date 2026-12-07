"""People for the castles: villagers at real workstations (so they keep their trades), children, cats, iron golems,
and guards posted on the wall-walks and at the gates."""
import math
from blocks import ID

JOB = {'farmer': 'composter', 'fisherman': 'barrel', 'butcher': 'smoker', 'leatherworker': 'cauldron', 'mason': 'stonecut',
       'librarian': 'lectern', 'cleric': 'brewing', 'toolsmith': 'smithing', 'weaponsmith': 'grindstone', 'armorer': 'blast',
       'fletcher': 'fletching', 'shepherd': 'loom', 'cartographer': 'cartography'}
OPEN_TOP = None

def spots(w, cx, cz, r0, r1, n, near=None, tries=4000):
    """Open standing spots (solid ground, two air blocks above) in a ring around (cx, cz)."""
    out = []; r = w.rnd
    floor_ok = {ID[k] for k in ('grass', 'path', 'stone_b', 'sb', 'plank', 'plank_do', 'carpet_r', 'cobble2', 'andp', 'farmland', 'rock', 'rock2', 'tuff2', 'qz', 'calcite', 'plank_bi') if k in ID}
    for _ in range(tries):
        if len(out) >= n: break
        a = r.uniform(0, 2 * math.pi); d = r.uniform(r0, r1)
        x, z = int(cx + math.cos(a) * d), int(cz + math.sin(a) * d)
        if not (2 <= x < w.X - 2 and 2 <= z < w.Z - 2): continue
        y = w.ground(x, z)
        empty = lambda v: v in (0, ID['airx'])
        if w.get(x, y - 1, z) in floor_ok and empty(w.get(x, y, z)) and empty(w.get(x, y + 1, z)) and all(empty(w.get(x + dx, y, z + dz)) for dx, dz in ((1, 0), (0, 1))):
            if any(abs(x - p[0]) < 3 and abs(z - p[2]) < 3 for p in out): continue
            out.append((x, y, z))
    return out

def worker(w, prof, cx, cz, r0, r1):
    sp = spots(w, cx, cz, r0, r1, 1)
    if not sp: return False
    x, y, z = sp[0]
    w.put(x, y, z, JOB[prof]); w.spawns.append((x + 1, y, z, f'vill:{prof}'))
    return True

def guards(w, n, gates=()):
    walks = list(getattr(w, 'walks', [])); w.rnd.shuffle(walks)
    placed = 0
    for (x, y, z) in walks:
        if placed >= n: break
        if w.get(x, y, z) in (0, ID['airx']) and w.get(x, y + 1, z) in (0, ID['airx']):
            w.spawns.append((x, y, z, 'guard')); placed += 1
    for (x, z) in gates:
        y = w.ground(x, z); w.spawns.append((x, y, z, 'guard'))

def town_life(w, cx, cz, r0, r1, kids=0, cats=0, golems=0):
    for p in spots(w, cx, cz, r0, r1, kids + cats + golems):
        if kids: w.spawns.append((p[0], p[1], p[2], 'kid:none')); kids -= 1
        elif cats: w.spawns.append((p[0], p[1], p[2], 'cat')); cats -= 1
        elif golems: w.spawns.append((p[0], p[1], p[2], 'golem')); golems -= 1

def populate(name, w):
    if name == 'hollowmere':
        C = 42
        for prof in ('armorer', 'weaponsmith', 'farmer', 'cleric'): worker(w, prof, C, C + 4, 3, 11)
        guards(w, 4, gates=((C - 2, C + 19), (C + 2, C + 19))); town_life(w, C, C + 4, 3, 11, cats=1)
    elif name == 'highspire':
        C = 43
        for prof in ('librarian', 'cleric', 'shepherd', 'cartographer'): worker(w, prof, C, C + 6, 3, 13)
        guards(w, 4, gates=((C - 2, C + 20), (C + 2, C + 20))); town_life(w, C, C + 6, 3, 13, cats=2)
    elif name == 'ironhold':
        C = 58
        for prof in ('weaponsmith', 'toolsmith', 'fletcher', 'butcher', 'leatherworker', 'cleric', 'mason'): worker(w, prof, C, C + 10, 4, 20)
        guards(w, 6, gates=((C - 3, C + 29), (C + 3, C + 29))); town_life(w, C, C + 10, 4, 20, cats=1, golems=1)
    elif name == 'grimfang':
        C = 52
        for prof in ('armorer', 'cleric', 'weaponsmith'): worker(w, prof, C, C - 4, 3, 14)
        guards(w, 5, gates=((C + 29, C - 9), (C + 29, C - 3)))
    elif name == 'kingsreach':
        C = 105
        plan = [('farmer', C + 76, C - 22, 0, 6), ('farmer', C + 78, C + 26, 0, 6), ('farmer', C - 30, C + 76, 0, 6),
                ('fisherman', 22, C, 0, 6), ('shepherd', C + 80, C + 8, 2, 8), ('butcher', C - 30, C + 44, 9, 16),
                ('leatherworker', C - 30, C + 44, 9, 16), ('mason', C, C, 30, 55), ('toolsmith', C, C, 30, 55),
                ('weaponsmith', C, C, 30, 55), ('armorer', C, C, 30, 55), ('librarian', C, C, 26, 40), ('cleric', C + 40, C + 38, 2, 8),
                ('cleric', C, C, 30, 55), ('cartographer', C - 30, C + 44, 3, 9), ('fletcher', C, C, 30, 55), ('farmer', C, C, 30, 55)]
        for (prof, x, z, r0, r1) in plan: worker(w, prof, x, z, r0, r1)
        for _ in range(3): w.spawns.append((C + 80 + w.rnd.randint(-4, 4), w.ground(C + 80, C + 10), C + 10 + w.rnd.randint(0, 4), 'sheep'))
        town_life(w, C - 30, C + 44, 2, 14, kids=4, cats=2, golems=1)
        town_life(w, C, C, 28, 56, kids=3, cats=2, golems=1)
        guards(w, 14, gates=((C - 3, C + 70), (C + 3, C + 70), (C - 3, C - 70), (C + 3, C - 70), (C - 2, C + 24), (C + 2, C + 24)))
