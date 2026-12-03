"""Hand-authored buildings, each laid out once in its own frame (u along the front, v from the front wall inwards,
door in the middle of the front) and placed facing any way. Interiors use Fantasy's Furniture sets, Supplementaries,
Farmer's Delight and Macaw's pieces, and every building carries the job block its villager needs."""
import math
from blocks import ID, mod

EMPTY = (0, ID['airx'])
DIRS = ['south', 'west', 'north', 'east']
VEC = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}


def ff(pal, piece):
    return mod(f"fantasyfurniture:{pal['set']}/{piece}", glow=piece in ('chandelier', 'wall_light', 'floor_light'))


def deco(name):
    return mod(f'fantasyfurniture:decorations/{name}', glow=name.endswith('candelabra') or 'candles' in name)


class Frame:
    """A building's own coordinates. face: the way its front (door) looks. u: 0..W-1 left to right as you face the door
    from outside; v: 0 = the front wall row, D-1 = the back wall row. y: the floor block level (people stand at y+1)."""
    def __init__(s, w, ox, oz, y, face, W, D):
        s.w, s.ox, s.oz, s.y, s.face, s.W, s.D = w, ox, oz, y, face, W, D
        ru = {'south': 'east', 'north': 'west', 'east': 'north', 'west': 'south'}[face]            # the +u direction in the world
        s.local = {'front': face, 'back': DIRS[(DIRS.index(face) + 2) % 4], 'right': ru, 'left': DIRS[(DIRS.index(ru) + 2) % 4]}

    def xz(s, u, v):
        W, D, ox, oz = s.W, s.D, s.ox, s.oz
        return {'south': (ox + u, oz + D - 1 - v), 'north': (ox + W - 1 - u, oz + v),
                'east': (ox + D - 1 - v, oz + W - 1 - u), 'west': (ox + v, oz + u)}[s.face]

    def dirn(s, d):
        return s.local.get(d, d)

    def put(s, u, v, dy, name, face=None, props=None, force=True):
        x, z = s.xz(u, v); y = s.y + dy
        if not force and s.w.get(x, y, z) not in EMPTY: return False
        s.w.put(x, y, z, name)
        if props: s.w.mark(x, y, z, {**props, **({'facing': s.dirn(face)} if face else {})})
        elif face: s.w.mark(x, y, z, s.dirn(face))
        return True

    def get(s, u, v, dy):
        x, z = s.xz(u, v); return s.w.get(x, s.y + dy, z)

    def chest(s, u, v, dy, table, face='front'):
        x, z = s.xz(u, v); s.w.chest(x, s.y + dy, z, table); s.w.mark(x, s.y + dy, z, s.dirn(face))

    def bed(s, u, v_head, v_foot, dy=1, face='back'):
        """A vanilla bed: head cell, foot cell; face = the way the head points."""
        for v, part in ((v_head, 'head'), (v_foot, 'foot')):
            x, z = s.xz(u, v); s.w.put(x, s.y + dy, z, 'bed'); s.w.mark(x, s.y + dy, z, (part, s.dirn(face)))

    def spawn(s, u, v, dy, what):
        x, z = s.xz(u, v); s.w.spawns.append((x, s.y + dy, z, what))


# ---------------------------------------------------------------- shells
def shell(f, H, pal, floors=1, windows=True, door=True, open_front=False):
    """Foundation, floor(s), walls with a timber frame or stone, windows, a door in the middle of the front."""
    W, D = f.W, f.D
    for u in range(W):
        for v in range(D):
            edge = u in (0, W - 1) or v in (0, D - 1); corner = u in (0, W - 1) and v in (0, D - 1)
            for dy in range(-3, 1): f.put(u, v, dy, pal['found'] if edge or dy < 0 else pal['floor'])
            for fl in range(floors):
                for dy in range(1 + fl * H, 1 + (fl + 1) * H):
                    lv = dy - fl * H
                    if not edge:
                        f.put(u, v, dy, pal['floor'] if (lv == H and fl < floors - 1) else 'airx'); continue
                    if open_front and v == 0 and not corner and fl == 0: f.put(u, v, dy, 'airx'); continue
                    if pal.get('timber') and (fl > 0 or pal.get('timber_all')):
                        blk = pal['beam'] if corner or lv == H or (u + v) % 3 == 0 and lv == 1 else pal['plaster']
                    else:
                        blk = pal['beam'] if corner else pal['wall']
                    if windows and lv in (2, 3) and not corner and ((u % 3 == 1 and v in (0, D - 1)) or (v % 3 == 1 and u in (0, W - 1))): blk = pal['window']
                    f.put(u, v, dy, blk)
    if door and not open_front:
        c = W // 2
        f.put(c, 0, 1, 'door', 'front'); f.put(c, 0, 2, 'door', 'front')
        f.put(c, -1, 0, pal['found']); f.put(c, -1, 1, 'airx'); f.put(c, -1, 2, 'airx')       # a step and a clear doorway outside
    return floors * H


def gable(f, top, pal, overhang=1):
    """A pitched stair roof, ridge along u; the slopes face the ridge, gable ends filled, a ridge cap."""
    W, D = f.W, f.D
    half = (D + 1) // 2
    roof = mod(pal['roof'])
    for k in range(half):
        for u in range(-overhang, W + overhang):
            f.put(u, -overhang + k, top + 1 + k, roof, 'back', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'})
            f.put(u, D - 1 + overhang - k, top + 1 + k, roof, 'front', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'})
        for u in (0, W - 1):
            for v in range(-overhang + k + 1, D - 1 + overhang - k):
                if 0 <= v < D: f.put(u, v, top + 1 + k, pal['plaster'] if pal.get('timber') else pal['wall'])
    if True:
        for u in range(-overhang, W + overhang):
            for v in range(-overhang + half, D - 1 + overhang - half + 1): f.put(u, v, top + 1 + half, mod(pal['ridge']), None, {'type': 'bottom', 'waterlogged': 'false'} if 'slab' in pal['ridge'] else None)
    return top + 1 + half


def chimney(f, u, v, base, top):
    for dy in range(base, top + 3): f.put(u, v, dy, 'stone_b')
    f.put(u, v, top + 3, 'campfire')


def stair_up(f, u0, v, H, run='right'):
    """A one-wide staircase along the wall from floor 0 to floor 1 (rising toward +u), with its hatch."""
    for k in range(H):
        f.put(u0 + k, v, 1 + k, 'step', 'right' if run == 'right' else 'left')
        for dy in range(2 + k, min(H + 2, 4 + k)): f.put(u0 + k, v, dy, 'airx')


# ---------------------------------------------------------------- the buildings
def cottage(w, ox, oz, y, face, pal, job=None, table='house', villager=None):
    f = Frame(w, ox, oz, y, face, 7, 6)
    top = shell(f, 4, pal)
    gable(f, top, pal)
    chimney(f, 6, 4, 1, top + 3)
    # bed in the back corner with a nightstand and lamp, a chest at its foot
    f.bed(1, 4, 3, face='back'); f.put(2, 4, 1, ff(pal, 'drawer'), 'front'); f.put(2, 4, 2, 'lantern')
    f.chest(1, 2, 1, table, 'right')
    # table and chairs, a hearth corner, shelf and light
    f.put(4, 2, 1, ff(pal, 'table_small')); f.put(4, 1, 1, ff(pal, 'chair'), 'back'); f.put(4, 3, 1, ff(pal, 'chair'), 'front')
    f.put(4, 2, 2, deco(pal.get('table_deco', 'tankards_empty')), 'front')
    f.put(5, 4, 1, 'furnace', 'front'); f.put(5, 1, 1, 'barrel')
    f.put(3, 4, 2, ff(pal, 'shelf'), 'front', {'connection': 'single'})
    f.put(3, 4, 3, ff(pal, 'wall_light'), 'front')
    f.put(3, 2, 1, ff(pal, 'carpet'))
    if job: f.put(5, 2, 1, job, 'left')
    if villager: f.spawn(3, 2, 1, villager)
    return f


def tavern(w, ox, oz, y, face, pal, villager=True):
    f = Frame(w, ox, oz, y, face, 11, 9)
    H = 5
    top = shell(f, H, pal, floors=2)
    gable(f, top, pal)
    chimney(f, 10, 6, 1, top + 4)
    # the bar along the back-left: counter with stools, kegs behind
    for u in range(1, 6):
        f.put(u, 5, 1, ff(pal, 'counter'), 'front', {'connection': 'single'})
        f.put(u, 4, 1, ff(pal, 'stool'))
        f.put(u, 7, 1, 'barrel', None, None); f.put(u, 7, 2, 'barrel')
        if u % 2: f.put(u, 5, 2, deco('tankards_honeymead'), 'front', {'tankards': 2})
    f.put(3, 6, 1, 'smoker', 'front')                                          # the barkeep stands behind the counter
    # tables with chairs and drinks
    for (tu, tv) in ((7, 2), (7, 5), (2, 2)):
        f.put(tu, tv, 1, ff(pal, 'table_small')); f.put(tu, tv, 2, deco(['tankards_sweetberry', 'tankards_milk', 'royal_food_0'][(tu + tv) % 3]), 'front')
        f.put(tu - 1, tv, 1, ff(pal, 'chair'), 'right'); f.put(tu + 1, tv, 1, ff(pal, 'chair'), 'left')
    # hearth
    f.put(9, 7, 1, 'campfire'); f.put(8, 7, 1, 'stone_b'); f.put(9, 7, 2, 'stone_b'); f.put(8, 7, 2, 'stone_b')
    f.put(5, 1, 3, mod('supplementaries:notice_board'), 'back')
    f.put(5, 4, 4, ff(pal, 'chandelier')); f.put(2, 4, 4, ff(pal, 'chandelier'))
    # stairs up the right wall, guest rooms above
    for k in range(H):
        f.put(9, 1 + k, 1 + k, 'step', 'back')
        for dy in range(2 + k, min(H + 3, 4 + k)): f.put(9, 1 + k, dy, 'airx')
    for k in range(H - 1): f.put(8, 1 + k, H + 1, 'fence')
    for (bu, bv) in ((1, 6), (4, 6), (6, 6)):
        f.bed(bu, 7, 6, dy=H + 1, face='back')
        f.put(bu + 1, 7, H + 1, ff(pal, 'drawer'), 'front'); f.put(bu + 1, 7, H + 2, 'candle')
    for u in (2, 5): f.put(u, 3, H + 1, ff(pal, 'chest'), 'back')
    f.put(4, 4, 2 * H, ff(pal, 'chandelier'))
    if villager: f.spawn(3, 6, 1, 'vill:butcher'); f.spawn(6, 3, 1, 'vill:none')
    return f


def smithy(w, ox, oz, y, face, pal):
    f = Frame(w, ox, oz, y, face, 9, 7)
    sp = dict(pal); sp['timber'] = False
    top = shell(f, 4, sp, open_front=True)
    for u in (0, 8):
        for dy in range(1, 5): f.put(u, 0, dy, pal['beam'])
    for u in range(-1, 10):
        for v in range(-1, 8): f.put(u, v, top + 1, 'stone_b' if v in (-1, 7) or u in (-1, 9) else pal['roof_flat'])
    # the forge: a lava hearth under a hood, bellows beside it
    for (u, v) in ((6, 5), (7, 5), (6, 4), (7, 4)): f.put(u, v, 1, 'stone_b')
    f.put(6, 5, 2, mod('minecraft:lava_cauldron')); f.put(7, 5, 2, 'blast', 'front')
    for u in (5, 6, 7, 8):
        for dy in (3, 4): f.put(u, 5, dy, 'stone_b')
    chimney(f, 7, 6, 1, top + 1)
    f.put(5, 5, 1, mod('supplementaries:bellows'))
    f.put(4, 3, 1, 'anvil', 'right'); f.put(2, 3, 1, 'grindstone', 'front'); f.put(1, 5, 1, 'smithing')
    f.put(1, 4, 1, mod('minecraft:water_cauldron'), None, {'level': '3'})
    f.chest(2, 5, 1, 'armory', 'front'); f.put(3, 5, 1, 'barrel')
    for u in (2, 3, 4): f.put(u, 5, 3, mod('supplementaries:item_shelf'), 'front')
    f.spawn(3, 2, 1, 'vill:armorer'); f.spawn(5, 2, 1, 'vill:weaponsmith')
    return f


def chapel(w, ox, oz, y, face, pal):
    f = Frame(w, ox, oz, y, face, 9, 13)
    sp = dict(pal); sp['timber'] = False; sp['window'] = pal.get('stained', 'glass_p')
    top = shell(f, 7, sp)
    gable(f, top, pal)
    for v in range(2, 9, 2):                                                    # pews either side of the aisle
        for u in (1, 2, 3, 5, 6, 7): f.put(u, v, 1, 'step', 'front')
    for u in range(2, 7):
        for v in (10, 11): f.put(u, v, 1, pal['dais'])
    f.put(4, 11, 2, ff(pal, 'table_wide'), 'front'); f.put(4, 11, 3, deco('royal_candelabra'), 'front')
    f.put(3, 11, 2, deco('royal_chalices'), 'front', {'chalices': 1}); f.put(5, 11, 2, deco('floating_tomes'), 'front')
    f.put(6, 10, 2, 'brewing'); f.put(2, 10, 2, 'lectern', 'front')
    for v in (2, 6, 10): f.put(4, v, 6, ff(pal, 'chandelier'))
    f.spawn(4, 9, 2, 'vill:cleric')
    return f


def stable(w, ox, oz, y, face, pal):
    f = Frame(w, ox, oz, y, face, 12, 7)
    sp = dict(pal); sp['timber'] = False; sp['wall'] = pal['plank']
    top = shell(f, 4, sp, open_front=True, windows=False)
    for u in (0, 4, 8, 11):
        for dy in range(1, 5): f.put(u, 0, dy, pal['beam'])
    gable(f, top, pal)
    for u in (4, 8):                                                           # stall dividers
        for v in range(1, 5): f.put(u, v, 1, 'fence')
    for (a, b) in ((1, 3), (5, 7), (9, 10)):
        for u in range(a, b + 1): f.put(u, 5, 1, 'hay')
        f.put(a, 4, 1, mod('minecraft:water_cauldron'), None, {'level': '3'})
        f.spawn((a + b) // 2, 2, 1, ['horse_brown', 'horse_white', 'horse_chestnut'][a % 3])
    f.put(10, 3, 1, 'composter')
    f.spawn(6, -2, 1, 'vill:farmer')
    return f


def barracks(w, ox, oz, y, face, pal):
    f = Frame(w, ox, oz, y, face, 11, 7)
    sp = dict(pal); sp['timber'] = False
    top = shell(f, 4, sp)
    gable(f, top, pal)
    for u in (1, 3, 7, 9):
        f.bed(u, 5, 4, face='back'); f.chest(u, 3, 1, 'armory', 'front')
    for u in (2, 8): f.put(u, 5, 1, ff(pal, 'drawer'), 'front'); f.put(u, 5, 2, 'lantern')
    f.put(5, 3, 1, ff(pal, 'table_small')); f.put(4, 3, 1, ff(pal, 'stool')); f.put(6, 3, 1, ff(pal, 'stool'))
    f.put(5, 3, 2, deco('coin_stack_iron'), 'front')
    for u in (4, 6): f.put(u, 5, 2, mod('supplementaries:item_shelf'), 'front')
    f.put(5, 5, 1, 'fletching')
    f.put(5, 3, 4, ff(pal, 'chandelier'))
    f.spawn(5, 2, 1, 'vill:fletcher')
    return f


def market_stall(w, ox, oz, y, face, pal, color='red', goods=('farmersdelight:carrot_crate', 'farmersdelight:potato_crate'), job='loom'):
    f = Frame(w, ox, oz, y, face, 5, 3)
    for (u, v) in ((0, 0), (4, 0), (0, 2), (4, 2)):
        for dy in (1, 2, 3): f.put(u, v, dy, pal['beam'] if dy < 3 else 'fence')
    for u in range(-1, 6):
        f.put(u, -1, 4, mod(f'supplementaries:awning_{color}'), 'front', {'slanted': 'true', 'bottom': 'true'})
        for v in range(0, 3): f.put(u, v, 4, mod(f'supplementaries:awning_{color}'), 'front', {'slanted': 'false', 'bottom': 'true'})
    for u in (1, 2, 3): f.put(u, 0, 1, ff(pal, 'counter'), 'front', {'connection': 'single'})
    f.put(1, 2, 1, mod(goods[0])); f.put(3, 2, 1, mod(goods[1])); f.put(2, 2, 1, job, 'front')
    f.put(2, 0, 2, deco('berry_basket_sweetberry'), 'front')
    return f


def forge(w, ox, oz, y, face, pal):
    """A lean-to forge against a wall: an open front under a sloped roof, lava hearth, anvil, grindstone, quench tub."""
    f = Frame(w, ox, oz, y, face, 6, 4)
    for u in range(6):
        for v in range(4):
            for dy in range(-3, 1): f.put(u, v, dy, pal['found'] if dy < 0 else 'stone_b')
            if v == 3 or u in (0, 5):
                for dy in range(1, 4 + (v == 3)): f.put(u, v, dy, pal['wall'] if not (u in (0, 5) and v in (0, 3)) else pal['beam'])
            else:
                for dy in range(1, 5): f.put(u, v, dy, 'airx')
    for u in range(-1, 7):
        for v in range(-1, 5):
            dy = 4 if v < 2 else 5
            f.put(u, v, dy, mod(pal['roof']), 'back', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'})
    f.put(4, 2, 1, 'stone_b'); f.put(4, 2, 2, mod('minecraft:lava_cauldron')); f.put(4, 2, 3, 'stone_b')
    f.put(3, 2, 1, mod('supplementaries:bellows'), 'left')
    f.put(2, 1, 1, 'anvil', 'right'); f.put(1, 2, 1, 'grindstone', 'front'); f.put(1, 1, 1, mod('minecraft:water_cauldron'), None, {'level': '3'})
    f.put(3, 2, 2, 'blast', 'front'); f.chest(2, 2, 1, 'armory', 'front')
    f.put(2, 2, 3, mod('supplementaries:item_shelf'), 'front')
    f.spawn(3, 0, 1, 'vill:armorer')
    return f


def well(w, x, z, y):
    for a in range(-1, 2):
        for b in range(-1, 2):
            w.put(x + a, y, z + b, 'water' if (a, b) == (0, 0) else 'stone_b')
            w.put(x + a, y + 1, z + b, None if (a, b) == (0, 0) else 'stone_b')
            for k in range(1, 5): w.put(x, y - k, z, 'water')
    for (a, b) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): w.put(x + a, y + 2, z + b, 'fence'); w.put(x + a, y + 3, z + b, 'fence')
    for a in range(-1, 2):
        for b in range(-1, 2): w.put(x + a, y + 4, z + b, 'deck')
    w.put(x, y + 3, z, 'chain'); w.put(x, y + 2, z, 'lantern')


def fountain(w, x, z, y, R=3):
    for a in range(-R, R + 1):
        for b in range(-R, R + 1):
            d = math.hypot(a, b) * 3 / R
            if d <= 3.3: w.put(x + a, y, z + b, 'stone_b')
            if 2.4 < d <= 3.3: w.put(x + a, y + 1, z + b, 'stone_b' if R < 3 else 'stairs_sb')
            elif d <= 2.4: w.put(x + a, y + 1, z + b, 'water')
    for k in range(1, 4): w.put(x, y + 1 + k, z, 'stone_b')
    w.put(x, y + 5, z, 'water')


def lamp_post(w, x, z, y):
    for k in (1, 2, 3): w.put(x, y + k, z, 'fence')
    w.put(x, y + 4, z, 'lantern')


def training_yard(w, x, z, y):
    for a in range(0, 7):
        for b in range(0, 5): w.put(x + a, y, z + b, 'gravel')
    for a in (0, 3, 6):
        w.put(x + a, y + 1, z, 'fence'); w.put(x + a, y + 2, z, 'hay'); w.put(x + a, y + 3, z, 'pumpkin')
    for a in (1, 5): w.put(x + a, y + 1, z + 4, 'hay'); w.put(x + a, y + 2, z + 4, 'target')
    w.put(x + 3, y + 1, z + 4, mod('supplementaries:item_shelf'))


BUILDINGS = {'cottage': (cottage, 7, 6), 'tavern': (tavern, 11, 9), 'smithy': (smithy, 9, 7), 'chapel': (chapel, 9, 13),
             'stable': (stable, 12, 7), 'barracks': (barracks, 11, 7), 'stall': (market_stall, 5, 3), 'forge': (forge, 6, 4)}


# ---------------------------------------------------------------- palettes: one per castle
PALETTES = {
    'nordic': dict(set='nordic', found='stone_b', floor='plank', wall='sb', beam='frame', plaster='plaster', window='window', timber=True,
                   roof='minecraft:spruce_stairs', ridge='minecraft:spruce_slab', roof_flat='deck', plank='plank', dais='sb', stained='sg_white'),
    'royal': dict(set='royal', found='sb', floor='minecraft:polished_diorite', wall='calcite', beam='qz_b', plaster='calcite', window='window', timber=False,
                  roof='minecraft:deepslate_tile_stairs', ridge='minecraft:deepslate_tile_slab', roof_flat='minecraft:deepslate_tile_slab', plank='plank_bi', dais='qz_b', stained='sg_blue'),
    'dunmer': dict(set='dunmer', found='sb', floor='plank_do', wall='minecraft:mud_bricks', beam='frame_do', plaster='minecraft:packed_mud', window='window', timber=True,
                   roof='minecraft:dark_oak_stairs', ridge='minecraft:dark_oak_slab', roof_flat='minecraft:dark_oak_slab', plank='plank_do', dais='sb', stained='sg_red'),
    'venthyr': dict(set='venthyr', found='minecraft:deepslate_bricks', floor='minecraft:polished_blackstone', wall='minecraft:deepslate_bricks',
                    beam='minecraft:polished_deepslate', plaster='minecraft:deepslate_tiles', window='minecraft:iron_bars', timber=False,
                    roof='minecraft:blackstone_stairs', ridge='minecraft:blackstone_slab', roof_flat='minecraft:blackstone_slab', plank='plank_do', dais='minecraft:polished_blackstone', stained='sg_red'),
    'bone': dict(set='bone/skeleton', found='cobble_m', floor='cobble_m', wall='msb', beam='sb_c', plaster='msb', window='minecraft:iron_bars', timber=False,
                 roof='minecraft:mossy_cobblestone_stairs', ridge='minecraft:mossy_cobblestone_slab', roof_flat='minecraft:mossy_cobblestone_slab', plank='plank', dais='msb', stained='sg_white'),
}
for _p in PALETTES.values():
    for _k in ('floor', 'wall', 'beam', 'plaster', 'window', 'found', 'plank', 'dais', 'roof_flat'):
        if ':' in _p[_k]: mod(_p[_k])
