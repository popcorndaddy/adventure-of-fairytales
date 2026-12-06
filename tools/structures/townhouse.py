"""Townhouses and civic buildings for the castle cities. Every building is laid out in its own Frame (u along the
street front, v inwards, door in the front) so it can face any street. Townhouses are timber-framed, two or three
storeys, with a jettied upper floor over a little arcade, a steep gable roof, flower boxes and lanterns; the ground
floor is a shop with the trade's job block and its villager, the floors above are lived in."""
import math
from blocks import ID, mod
import buildings as bd
from buildings import Frame, ff, deco

EMPTY = (0, ID['airx'])


COL = [('dead_', (130, 123, 119)), ('diorite', (196, 196, 194)), ('prismarine_brick', (99, 171, 158)), ('dark_prismarine', (51, 91, 75)), ('prismarine', (99, 156, 151)), ('clay', (160, 166, 179)), ('soul_sand', (81, 62, 50)), ('magma', (142, 63, 31)), ('froglight', (240, 230, 200)), ('ochre', (250, 220, 150)), ('white_terracotta', (210, 178, 161)), ('yellow_terracotta', (186, 133, 35)), ('light_blue_terracotta', (113, 109, 138)),
       ('pink_terracotta', (162, 78, 79)), ('orange_terracotta', (162, 84, 38)), ('cyan_terracotta', (87, 91, 91)), ('gray_terracotta', (58, 42, 36)),
       ('light_gray_terracotta', (135, 107, 98)), ('black_terracotta', (37, 23, 16)), ('red_terracotta', (143, 61, 47)), ('purple_terracotta', (118, 70, 86)),
       ('calcite', (223, 224, 220)), ('smooth_sandstone', (223, 214, 170)), ('sandstone', (216, 203, 155)), ('mud_brick', (137, 104, 79)),
       ('stripped_birch', (196, 176, 118)), ('stripped_spruce', (115, 89, 52)), ('stripped_dark_oak', (96, 76, 49)), ('dark_oak', (66, 43, 20)),
       ('spruce', (114, 84, 48)), ('birch', (196, 179, 123)), ('mangrove', (117, 54, 48)), ('crimson', (101, 48, 70)), ('warped', (43, 104, 99)),
       ('oak_leaves', (60, 120, 40)), ('spruce_leaves', (40, 80, 50)), ('_leaves', (50, 100, 40)), ('oak_log', (109, 85, 50)), ('oak', (162, 130, 78)),
       ('deepslate_tile', (54, 54, 55)), ('deepslate', (80, 80, 82)), ('blackstone', (42, 36, 41)), ('red_nether', (69, 7, 9)),
       ('oxidized', (82, 162, 132)), ('copper', (192, 107, 79)), ('brick', (150, 97, 83)), ('granite', (154, 106, 89)), ('mossy', (100, 118, 94)),
       ('cobble', (127, 127, 127)), ('stone_brick', (122, 121, 122)), ('andesite', (132, 134, 133)), ('smooth_stone', (158, 158, 158)), ('tuff', (108, 109, 102)),
       ('gravel', (131, 127, 126)), ('coarse_dirt', (119, 85, 59)), ('dirt_path', (148, 122, 65)), ('moss', (89, 109, 45)), ('quartz', (235, 229, 222)),
       ('awning_red', (160, 40, 35)), ('awning_blue', (50, 60, 160)), ('awning_yellow', (220, 190, 50)), ('awning_green', (80, 110, 30)),
       ('awning_white', (230, 230, 230)), ('awning_orange', (220, 120, 30)), ('awning_purple', (120, 50, 160)), ('glass_pane', (150, 180, 200)),
       ('lantern', (230, 190, 90)), ('fence', (90, 70, 45)), ('door', (100, 75, 45)), ('flower_box', (110, 80, 50)), ('crop', (180, 170, 60)),
       ('carrots', (90, 150, 40)), ('potatoes', (90, 150, 40)), ('beetroots', (90, 140, 40)), ('wool', (220, 220, 220)), ('gold', (240, 200, 60))]


def V(name):
    if ':' not in name: return name
    rgb = next((c for k, c in COL if k in name), (150, 120, 90))
    import blocks
    if name in blocks.B and blocks.B[name][2] == (150, 120, 90) and rgb != (150, 120, 90):
        v = blocks.B[name]; blocks.B[name] = (v[0], v[1], rgb, v[3]); blocks.BYID[v[0]] = (name,) + blocks.B[name][1:]
    return mod(name, rgb, glow='lantern' in name)


def leaves(name):
    return V(name)


class Inside:
    """Free-cell bookkeeping for one storey of a frame: u0..u1, v0..v1 interior, dy = floor level of that storey."""
    def __init__(s, f, u0, u1, v0, v1, dy):
        s.f, s.u0, s.u1, s.v0, s.v1, s.dy = f, u0, u1, v0, v1, dy
        s.res = set()

    def reserve(s, u, v): s.res.add((u, v))

    def free(s, u, v, h=0):
        if not (s.u0 <= u <= s.u1 and s.v0 <= v <= s.v1) or (u, v) in s.res: return False
        return s.f.get(u, v, s.dy + 1 + h) in EMPTY

    table = 'house'

    def put(s, u, v, name, face=None, props=None, h=0):
        if not s.free(u, v, h): return False
        if name == 'minecraft:chest':
            s.f.chest(u, v, s.dy + 1 + h, s.table, face or 'front'); s.res.add((u, v)); return True
        s.f.put(u, v, s.dy + 1 + h, V(name), face, props)
        if h == 0: s.res.add((u, v))
        return True

    def cells(s):
        return [(u, v) for v in range(s.v0, s.v1 + 1) for u in range(s.u0, s.u1 + 1) if s.free(u, v)]


# ---------------------------------------------------------------- shop fittings (ground floor)
def walls_of(I):
    """Cells against the walls, back wall first, then the sides."""
    out = [(u, I.v1) for u in range(I.u0, I.u1 + 1)] + [(I.u0, v) for v in range(I.v1 - 1, I.v0, -1)] + [(I.u1, v) for v in range(I.v1 - 1, I.v0, -1)]
    return [c for c in out if I.free(*c)]


def facing_in(I, u, v):
    if v == I.v1: return 'front'
    if u == I.u0: return 'right'
    if u == I.u1: return 'left'
    return 'back'


def line_walls(I, items, pal):
    """Put items along the walls, each facing into the room."""
    k = 0
    for (u, v) in walls_of(I):
        if k >= len(items): break
        it = items[k]
        if it is None: k += 1; continue
        name, extra = (it, None) if isinstance(it, str) else it
        if I.put(u, v, name, facing_in(I, u, v), extra): k += 1
    return k


def counter_row(I, pal, deco_names=()):
    """A shop counter across the room two rows in from the door, with goods on top and the keeper behind it."""
    v = I.v0 + 2
    if v >= I.v1: return None
    cu = (I.u0 + I.u1) // 2
    for i, u in enumerate(range(I.u0, I.u1 + 1)):
        if abs(u - cu) <= 0 and I.u1 - I.u0 >= 3: continue                 # a gap to walk behind the counter
        if I.put(u, v, ff(pal, 'counter'), 'front', {'connection': 'single'}) and deco_names:
            I.f.put(u, v, I.dy + 2, V(deco_names[i % len(deco_names)]), 'front')
    return (cu, v + 1)


SHOPS = {
    # kind: (villager, wall items, counter decorations)
    'bakery': ('farmer', ['smoker', 'farmersdelight:stove', 'composter', 'barrel', 'minecraft:hay_block', 'farmersdelight:rice_bag', 'barrel'],
               ['minecraft:cake', 'fantasyfurniture:decorations/nordic_sweetrolls', 'farmersdelight:apple_pie', 'fantasyfurniture:decorations/nordic_boiled_creme_treats']),
    'butcher': ('butcher', ['smoker', 'farmersdelight:cutting_board', 'barrel', 'farmersdelight:stove', 'barrel', 'minecraft:chest'],
                ['fantasyfurniture:decorations/bowl_mushroom_stew', 'farmersdelight:cutting_board']),
    'smith': ('weaponsmith', ['blast', 'grindstone', 'anvil', 'smithing', 'barrel', 'supplementaries:bellows', 'minecraft:lava_cauldron'],
              ['fantasyfurniture:decorations/coin_stack_iron']),
    'armorer': ('armorer', ['blast', 'anvil', 'barrel', 'minecraft:armor_stand', 'smithing'], ['fantasyfurniture:decorations/coin_stack_iron']),
    'tailor': ('shepherd', ['loom', 'minecraft:white_wool', 'minecraft:red_wool', 'minecraft:blue_wool', 'minecraft:yellow_wool', 'barrel', 'minecraft:green_wool'],
               ['minecraft:white_carpet', 'minecraft:red_carpet']),
    'apothecary': ('cleric', ['brewing', 'minecraft:water_cauldron', 'bookshelf', 'barrel', 'supplementaries:jar', 'bookshelf'],
                   ['fantasyfurniture:decorations/potion_bottles', 'supplementaries:jar', 'fantasyfurniture:decorations/venthyr_candles']),
    'scribe': ('librarian', ['lectern', 'bookshelf', 'bookshelf', 'bookshelf', 'bookshelf', 'supplementaries:globe', 'bookshelf'],
               ['fantasyfurniture:decorations/book_stack', 'fantasyfurniture:decorations/paper_stack']),
    'cartographer': ('cartographer', ['cartography', 'supplementaries:globe', 'bookshelf', 'barrel', 'bookshelf'], ['fantasyfurniture:decorations/paper_stack']),
    'mason': ('mason', ['stonecut', 'minecraft:stone_bricks', 'minecraft:chiseled_stone_bricks', 'minecraft:polished_andesite', 'barrel', 'minecraft:bricks'], []),
    'fletcher': ('fletcher', ['fletching', 'minecraft:target', 'minecraft:hay_block', 'barrel', 'barrel'], []),
    'tanner': ('leatherworker', ['minecraft:water_cauldron', 'barrel', 'minecraft:armor_stand', 'barrel', 'minecraft:chest'], []),
    'grocer': ('farmer', ['composter', 'farmersdelight:cabbage_crate', 'farmersdelight:carrot_crate', 'farmersdelight:potato_crate', 'farmersdelight:tomato_crate',
                          'farmersdelight:onion_crate', 'farmersdelight:beetroot_crate', 'farmersdelight:rice_bag'], ['farmersdelight:basket', 'minecraft:melon']),
    'fishmonger': ('fisherman', ['barrel', 'barrel', 'farmersdelight:cutting_board', 'barrel', 'minecraft:chest'], []),
    'jeweler': ('none', ['minecraft:chest', 'barrel', 'minecraft:chest'], ['fantasyfurniture:decorations/coin_stack_gold', 'fantasyfurniture:decorations/royal_crown']),
    'florist': ('none', ['supplementaries:planter', 'minecraft:flowering_azalea', 'supplementaries:planter', 'minecraft:potted_red_tulip', 'supplementaries:planter'],
                ['minecraft:potted_poppy', 'minecraft:potted_dandelion', 'minecraft:potted_blue_orchid']),
    'toolsmith': ('toolsmith', ['smithing', 'grindstone', 'barrel', 'anvil'], []),
}


def fit_shop(I, kind, pal, r):
    vill, walls, decos = SHOPS[kind]
    keeper = counter_row(I, pal, decos)
    line_walls(I, [V(x) if ':' in x else x for x in walls], pal)
    for (u, v) in I.cells()[:1]:
        I.put(u, v, ff(pal, 'floor_light'))
    ceil = I.dy + 3
    cu = (I.u0 + I.u1) // 2; cv = (I.v0 + I.v1) // 2
    if I.f.get(cu, cv, ceil) in EMPTY and I.f.get(cu, cv, ceil + 1) not in EMPTY: I.f.put(cu, cv, ceil, ff(pal, 'chandelier'))
    if keeper:
        I.f.spawn(keeper[0], keeper[1], I.dy + 1, f'vill:{vill}')


def fit_home(I, pal, r, ground=False):
    """A lived-in storey: a kitchen corner and a table with chairs downstairs; beds, a wardrobe and a rug upstairs."""
    if ground:
        line_walls(I, ['farmersdelight:stove', 'farmersdelight:oak_cabinet', ff(pal, 'counter'), 'barrel', ff(pal, 'bookshelf'), 'minecraft:chest'], pal)
        cu, cv = (I.u0 + I.u1) // 2, (I.v0 + I.v1) // 2
        if I.put(cu, cv, ff(pal, 'table_small')):
            I.f.put(cu, cv, I.dy + 2, deco(r.choice(['tankards_empty', 'bowl_empty', 'nordic_sweetrolls', 'book_stack'])), 'front')
            I.put(cu - 1, cv, ff(pal, 'chair'), 'right'); I.put(cu + 1, cv, ff(pal, 'chair'), 'left')
        I.f.spawn(cu, cv + 1 if I.free(cu, cv + 1) else cv - 1, I.dy + 1, r.choice(['vill:none', 'kid:none', 'vill:none', 'cat']))
    else:
        beds = 0
        for (u, v) in walls_of(I):
            if beds >= 2: break
            if v == I.v1 and I.free(u, v) and I.free(u, v - 1) and I.free(u + 1, v):
                x, z = I.f.xz(u, v); I.f.bed(u, v, v - 1, dy=I.dy + 1, face='back'); I.reserve(u, v); I.reserve(u, v - 1)
                I.put(u + 1, v, ff(pal, 'drawer'), 'front'); I.f.put(u + 1, v, I.dy + 2, 'lantern'); beds += 1
        line_walls(I, [(ff(pal, 'wardrobe_bottom')), ff(pal, 'dresser'), 'minecraft:chest', ff(pal, 'bookshelf'), 'minecraft:flower_pot'], pal)
        for (u, v) in I.cells():
            if I.u0 < u < I.u1 and I.v0 < v < I.v1: I.put(u, v, ff(pal, 'carpet'))
        for (u, v) in [(u, v) for v in range(I.v0, I.v1 + 1) for u in range(I.u0, I.u1 + 1)]:
            if I.f.get(u, v, I.dy + 1) == ID.get(ff(pal, 'wardrobe_bottom')) and I.f.get(u, v, I.dy + 2) in EMPTY:
                I.f.put(u, v, I.dy + 2, ff(pal, 'wardrobe_top'), facing_in(I, u, v))


# ---------------------------------------------------------------- the townhouse
def townhouse(w, ox, oz, y, face, T, W, D, floors, shop, r):
    """W along the street (>= 5), D deep (>= 6). T is the city's theme."""
    f = Frame(w, ox, oz, y, face, W, D)
    pal = T['ff']
    H = 4
    plaster = r.choice(T['plaster']); stone = r.choice(T['ground']); beam = T['beam']; floor = T['floor']
    win = T['window']; roof = V(r.choice(T['roofs']))
    jetty = floors > 1 and D >= 7 and r.random() < .75
    g0 = 1 if jetty else 0                                              # ground floor front wall row
    for u in range(W):
        for v in range(D):
            for dy in range(-3, 0): f.put(u, v, dy, T['found'])
            inside = 0 < u < W - 1 and g0 < v < D - 1
            f.put(u, v, 0, floor if inside else (V(r.choice(T['pave'])) if v < g0 else T['found']))
    c = W // 2
    for fl in range(floors):
        vf = g0 if fl == 0 else 0
        base = fl * H
        for u in range(W):
            for v in range(vf, D):
                edge = u in (0, W - 1) or v in (vf, D - 1)
                corner = u in (0, W - 1) and v in (vf, D - 1)
                for lv in range(1, H + 1):
                    dy = base + lv
                    if lv == H:
                        f.put(u, v, dy, beam if edge else floor); continue
                    if not edge: f.put(u, v, dy, 'airx'); continue
                    front = v == vf; back = v == D - 1; side = u in (0, W - 1)
                    if fl == 0 and T.get('stone_ground', True): blk = beam if corner else stone
                    else: blk = beam if corner or ((front or back) and W >= 9 and u in (2, W - 3) and False) else plaster
                    wins_u = {2, W - 3} | ({c} if fl > 0 else set())
                    if not corner and lv in (2, 3):
                        if (front or back) and u in wins_u: blk = win
                        elif side and v % 4 == 2 and 0 < v < D - 1: blk = win
                    if fl == 0 and shop and front and lv == 2 and 0 < u < W - 1: blk = win      # a wide shop window
                    f.put(u, v, dy, blk)
        if fl > 0:                                                           # flower boxes under the front windows, shutters beside them
            for u in sorted({2, W - 3, c}):
                f.put(u, -1, base + 1, V('supplementaries:flower_box'), 'front', {'face': 'wall'})
    if jetty:
        for u in (0, W - 1):
            for dy in range(1, H): f.put(u, 0, dy, beam)
        for u in range(1, W - 1): f.put(u, 0, 1, 'airx'); f.put(u, 0, 2, 'airx'); f.put(u, 0, 3, 'airx')
        f.put(1, 0, 3, 'lantern'); f.put(W - 2, 0, 3, 'lantern')
    # the door, a step, a lantern beside it
    f.put(c, g0, 1, V(T['door']), 'front', {'half': 'lower', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    f.put(c, g0, 2, V(T['door']), 'front', {'half': 'upper', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    f.put(c, g0 - 1, 1, 'airx'); f.put(c, g0 - 1, 2, 'airx')
    if not jetty:
        if shop and T.get('awnings'):
            col = r.choice(T['awnings'])
            for u in range(0, W): f.put(u, -1, 3, V(f'supplementaries:awning_{col}'), 'front', {'slanted': 'true', 'bottom': 'true'})
        else:
            f.put(c + 1, -1, 2, 'sconce', 'front')
    top = floors * H
    # the roof: a steep gable, facing the street (ridge running inwards) unless the house is wide
    ridge_v = W <= 9
    span = W if ridge_v else D
    half = (span + 1) // 2
    st = {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'}
    for k in range(half + 1):
        a, b = -1 + k, span - k                                            # the two slope rows for this course
        if a > b: break
        for t in range(-1, (D if ridge_v else W) + 1):
            if ridge_v:
                if a <= b: f.put(a, t, top + 1 + k, roof, 'right', st); f.put(b, t, top + 1 + k, roof, 'left', st)
            else:
                f.put(t, a, top + 1 + k, roof, 'back', st); f.put(t, b, top + 1 + k, roof, 'front', st)
        # gable walls
        for gside in (0, 1):
            gv = (0 if gside == 0 else D - 1) if ridge_v else None
            gu = (0 if gside == 0 else W - 1) if not ridge_v else None
            for q in range(a + 1, b):
                if ridge_v: f.put(q, gv, top + 1 + k, win if (q == c and k == 1) else (beam if q in (a + 1, b - 1) or k == 0 else plaster))
                else: f.put(gu, q, top + 1 + k, win if (q == D // 2 and k == 1) else (beam if q in (a + 1, b - 1) or k == 0 else plaster))
        if b - a == 2:                                                      # odd span: a ridge cap on the middle row
            for t in range(-1, (D if ridge_v else W) + 1):
                if ridge_v: f.put(a + 1, t, top + 1 + k, V(T['ridge']), None, {'type': 'bottom', 'waterlogged': 'false'})
                else: f.put(t, a + 1, top + 1 + k, V(T['ridge']), None, {'type': 'bottom', 'waterlogged': 'false'})
    # a chimney at the back
    cu = W - 2
    for dy in range(1, top + half + 3): f.put(cu, D - 1, dy, T['found'] if dy > top else f.get(cu, D - 1, dy) and T['found'])
    f.put(cu, D - 1, top + half + 3, 'campfire')
    # stairs (or a ladder in a narrow house) up through every floor
    stair_ok = W >= 7
    for fl in range(floors - 1):
        base = fl * H
        if stair_ok:
            for k in range(H):
                f.put(1 + k, D - 2, base + 1 + k, 'step', 'right')
                for dy in range(base + 2 + k, min(base + H + 2, base + 4 + k)): f.put(1 + k, D - 2, dy, 'airx')
            for k in range(1, 3): f.put(1 + k, D - 3, base + H + 1, 'fence')
        else:
            for dy in range(base + 1, base + H + 1): f.put(1, D - 2, dy, 'ladder', 'front')
    # fit out each floor
    for fl in range(floors):
        I = Inside(f, 1, W - 2, (g0 if fl == 0 else 0) + 1, D - 2, fl * H)
        if stair_ok:
            for k in range(H + 1): I.reserve(1 + k, D - 2)
            for k in range(0, 4): I.reserve(1 + k, D - 3)
        else:
            I.reserve(1, D - 2); I.reserve(1, D - 3)
        I.reserve(c, I.v0); I.reserve(c, I.v0 + 1)                          # the way in
        if fl == 0 and shop:
            I.table = 'market'
            if 'minecraft:chest' not in SHOPS[shop][1]: SHOPS[shop][1].append('minecraft:chest')
            fit_shop(I, shop, pal, r)
        elif fl == 0: fit_home(I, pal, r, ground=True)
        else: fit_home(I, pal, r)
    return f


# ---------------------------------------------------------------- the cathedral
def cathedral(w, ox, oz, y, face, T, r):
    """A great church: buttressed nave with tall coloured windows, a rose window over a double door, a bell tower
    with a spire at the front corner, pews down both sides of the aisle, an altar under chandeliers."""
    W, D, H = 17, 33, 15
    f = Frame(w, ox, oz, y, face, W, D)
    pal = T['ff']; wall = T['church']; trim = T['church_trim']; glass = T.get('stained', 'glass_p')
    for u in range(W):
        for v in range(D):
            for dy in range(-3, 1): f.put(u, v, dy, T['found'] if dy < 0 else ('minecraft:polished_andesite' and V('minecraft:polished_andesite') if (u + v) % 2 else V('minecraft:smooth_stone')))
            edge = u in (0, W - 1) or v in (0, D - 1)
            for dy in range(1, H + 1):
                if not edge: f.put(u, v, dy, 'airx'); continue
                side = u in (0, W - 1)
                blk = wall
                if side and v % 4 == 2 and 3 <= dy <= H - 3: blk = glass            # tall lancet windows
                if v == D - 1 and abs(u - W // 2) <= 2 and 4 <= dy <= H - 3: blk = glass
                if v == 0 and math.hypot(u - W // 2, dy - (H - 5)) < 3.2 and dy > 6: blk = glass   # the rose window
                if (side and v % 4 == 0) or u in (0, W - 1) and v in (0, D - 1): blk = trim
                f.put(u, v, dy, blk)
    for v in range(0, D, 4):                                                       # buttresses
        for side, uu in ((0, -1), (1, W)):
            for dy in range(1, H - 2): f.put(uu, v, dy, trim)
            f.put(uu, v, H - 2, V(T['church_stairs']), 'right' if side else 'left', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'})
    # steep roof
    roof = V(T['church_roof'])
    half = W // 2 + 1
    for k in range(half + 1):
        a, b = -1 + k, W - k
        for v in range(-1, D + 1):
            if a < b:
                for dd in (0, 1):
                    f.put(a, v, H + 1 + 2 * k + dd, roof, 'right', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'}) if dd == 1 else f.put(a, v, H + 1 + 2 * k + dd, T['church_roof_full'])
                    f.put(b, v, H + 1 + 2 * k + dd, roof, 'left', {'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'}) if dd == 1 else f.put(b, v, H + 1 + 2 * k + dd, T['church_roof_full'])
            elif a == b:
                f.put(a, v, H + 1 + 2 * k, T['church_roof_full'])
        for v in (0, D - 1):
            for q in range(a + 1, b):
                for dd in (0, 1): f.put(q, v, H + 1 + 2 * k + dd, wall)
    # the double door
    c = W // 2
    for u in (c - 1, c, c + 1):
        for dy in range(1, 6): f.put(u, 0, dy, 'airx')
    for u, hinge in ((c - 1, 'left'), (c + 1, 'right')):
        f.put(u, 0, 1, V(T['door']), 'front', {'half': 'lower', 'hinge': hinge, 'open': 'false', 'powered': 'false'})
        f.put(u, 0, 2, V(T['door']), 'front', {'half': 'upper', 'hinge': hinge, 'open': 'false', 'powered': 'false'})
    for dy in (3, 4, 5): f.put(c, 0, dy, wall)
    f.put(c - 1, 0, 3, wall); f.put(c + 1, 0, 3, wall)
    for u in range(c - 2, c + 3): f.put(u, -1, 0, V('minecraft:polished_andesite'))
    # pews, aisle, altar
    for v in range(4, D - 8, 2):
        for u in list(range(2, c - 1)) + list(range(c + 2, W - 2)):
            f.put(u, v, 1, 'step', 'front')
    for v in range(1, D - 4): f.put(c, v, 1, 'carpet_r')
    for u in range(3, W - 3):
        for v in range(D - 6, D - 1): f.put(u, v, 1, V('minecraft:polished_andesite') if v == D - 6 else 'airx')
        f.put(u, D - 6, 0, V('minecraft:smooth_stone'))
    for u in range(3, W - 3):
        for v in range(D - 5, D - 1): f.put(u, v, 0, V('minecraft:quartz_block') if T.get('marble', True) else wall)
    f.put(c, D - 3, 1, V('minecraft:enchanting_table') if False else 'lectern', 'front')
    for u in (c - 2, c + 2): f.put(u, D - 3, 1, deco('royal_candelabra'), 'front')
    f.put(c, D - 2, 1, 'brewing'); f.put(c - 1, D - 2, 1, 'pot_deco'); f.put(c + 1, D - 2, 1, 'pot_deco')
    for v in range(6, D - 4, 6):
        f.put(c, v, H, ff(pal, 'chandelier'))
    f.spawn(c, D - 4, 1, 'vill:cleric'); f.spawn(c + 1, 6, 1, 'vill:none'); f.spawn(c - 2, 10, 1, 'kid:none')
    f.chest(W - 3, D - 2, 1, 'chapel', 'front')
    # the bell tower at the front left corner, with a spire
    tx, tz = f.xz(-3, 2)
    return f, (tx, tz)


# ---------------------------------------------------------------- yard and street furniture
def lamp(w, x, y, z, T):
    w.put(x, y, z, V(T.get('lamp_post', 'fence')))
    w.put(x, y + 1, z, V(T.get('lamp_post', 'fence'))); w.put(x, y + 2, z, V(T.get('lamp_post', 'fence')))
    w.put(x, y + 3, z, 'lantern')


def tree(w, x, y, z, T, r, h=None):
    """A round broadleaf town tree: a trunk and a full, persistent crown."""
    h = h or r.randint(4, 6); log = V(T['tree_log']); lf = V(T['tree_leaves'])
    for k in range(h): w.put(x, y + k, z, log)
    R = r.uniform(2.3, 3.0); cy = y + h
    for dx in range(-3, 4):
        for dy in range(-2, 4):
            for dz in range(-3, 4):
                d = math.sqrt(dx * dx + (dy * 1.25) ** 2 + dz * dz)
                if d <= R and w.get(x + dx, cy + dy, z + dz) in EMPTY and r.random() < .95:
                    w.put(x + dx, cy + dy, z + dz, lf); w.mark(x + dx, cy + dy, z + dz, {'persistent': 'true', 'distance': '1', 'waterlogged': 'false'})


def fountain(w, x, y, z, T, R=5):
    """A tiered fountain: a wide basin, a middle bowl on a column, a crowned top with water falling."""
    rim = V(T['fountain_rim']); body = V(T['fountain_body'])
    for dx in range(-R - 1, R + 2):
        for dz in range(-R - 1, R + 2):
            d = math.hypot(dx, dz)
            if d <= R + .5:
                w.put(x + dx, y, z + dz, body)
                if d > R - .6: w.put(x + dx, y + 1, z + dz, rim)
                else: w.put(x + dx, y + 1, z + dz, 'water')
            elif d <= R + 1.4:
                w.put(x + dx, y, z + dz, V('minecraft:polished_andesite'))
    for dy in range(1, 6): w.put(x, y + dy, z, body)
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            d = math.hypot(dx, dz)
            if d <= 2.5:
                w.put(x + dx, y + 5, z + dz, body)
                w.put(x + dx, y + 6, z + dz, rim if d > 1.4 else 'water')
    for dy in range(6, 10): w.put(x, y + dy, z, body)
    w.put(x, y + 10, z, 'water')
    for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)): w.put(x + dx, y + 9, z + dz, V(T['fountain_crown']))
