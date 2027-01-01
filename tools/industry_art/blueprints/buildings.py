"""The ready-made Blueprints, built block by block (docs/superpowers/specs/2026-12-24-industry-blueprints.md).
Studied first from the pack's own villages (Towns and Towers, ChoiceTheorem's Overhauled Village, Moog's Voyager Structures):
stone footings of mixed stone, timber frames with posts that stand proud of the wall, plaster or plank infill, shuttered
windows with sills and window boxes, deep roofs with thick eaves, stone chimneys, and lanterns at the door.
Fronts face north (z = 0), so the preview, seen from the north-east, shows the front and the east side.
Every building: a door you can use, windows, a roof that keeps rain out, lit inside so nothing spawns, and room for its job.
Interiors keep only building blocks and lights; beds, chests and decorations are left for the player.
"""
from build import B, st, ridge, hip, ladder, window, planter, eaves, chimney, lamp_post, gable_trim, gable_frame

STONE = [('minecraft:cobblestone', 5), ('minecraft:mossy_cobblestone', 2), ('minecraft:andesite', 2), ('minecraft:stone', 1)]
BRICKS = [('minecraft:stone_bricks', 6), ('minecraft:mossy_stone_bricks', 2), ('minecraft:cracked_stone_bricks', 1)]
DEEP = [('minecraft:cobbled_deepslate', 5), ('minecraft:deepslate_bricks', 3), ('minecraft:cracked_deepslate_bricks', 1)]
PLASTER = [('minecraft:calcite', 6), ('minecraft:diorite', 1)]
LOGY = lambda w: st(f'{w}_log', axis='y')
LOGX = lambda w: st(f'{w}_log', axis='x')
LOGZ = lambda w: st(f'{w}_log', axis='z')

def door(b, x, y, z, wood, facing, hinge='left'):
    b.put(x, y, z, st(f'{wood}_door', facing=facing, half='lower', hinge=hinge, open='false'))
    b.put(x, y + 1, z, st(f'{wood}_door', facing=facing, half='upper', hinge=hinge, open='false'))

def plates(b, x0, x1, z0, z1, y, wood):
    """A ring of logs laid flat on top of the walls, ends showing."""
    b.fill(x0, y, z0, x1, y, z0, LOGX(wood)); b.fill(x0, y, z1, x1, y, z1, LOGX(wood))
    b.fill(x0, y, z0 + 1, x0, y, z1 - 1, LOGZ(wood)); b.fill(x1, y, z0 + 1, x1, y, z1 - 1, LOGZ(wood))

def posts(b, xs, zs, y0, y1, wood):
    for x in xs:
        for z in zs: b.fill(x, y0, z, x, y1, z, LOGY(wood))


def cottage():
    """Settler's Cottage, 9 x 7: one warm room with a sleeping loft, stone footing, dark timber frame with plaster, shuttered
    windows with window boxes, a deep dark oak roof and a stone chimney on the east gable."""
    b = B(seed=4); X, Z = 8, 6; W = 'dark_oak'
    b.fill(0, 0, 0, X, 0, Z, STONE)                                     # footing
    b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:spruce_planks')         # floor
    b.box(0, 1, 0, X, 1, Z, BRICKS)                                     # stone course
    b.box(0, 2, 0, X, 4, Z, PLASTER)                                    # plaster
    posts(b, (0, 2, 6, X), (0, Z), 1, 4, 'stripped_dark_oak'); posts(b, (0, X), (3,), 1, 4, 'stripped_dark_oak')
    b.fill(1, 3, 0, 1, 3, 0, PLASTER)
    plates(b, 0, X, 0, Z, 5, W)
    b.fill(1, 5, 1, X - 1, 5, Z - 1, 'minecraft:spruce_planks')          # loft floor
    # front: door in the middle bay under a little hood, windows either side
    door(b, 4, 1, 0, 'spruce', 'south')
    b.fill(3, 4, -1, 5, 4, -1, st('dark_oak_stairs', facing='south', half='bottom'))
    b.put(3, 3, -1, st('dark_oak_fence')); b.put(5, 3, -1, st('dark_oak_fence'))
    b.put(3, 2, -1, st('dark_oak_fence')); b.put(5, 2, -1, st('dark_oak_fence')); b.put(3, 1, -1, st('dark_oak_fence')); b.put(5, 1, -1, st('dark_oak_fence'))
    b.put(4, 0, -1, st('stone_brick_stairs', facing='south'))
    b.put(3, 0, -1, st('stone_brick_slab', type='bottom')); b.put(5, 0, -1, st('stone_brick_slab', type='bottom'))
    for x in (1, 7):
        window(b, x, 2, 0, 'north', 'spruce'); planter(b, x, 1, 0, 'north', 1)
    window(b, 4, 2, Z, 'south', 'spruce'); planter(b, 4, 1, Z, 'south', 1)   # the back: one window like the front ones
    # (no side windows: the chimney fills the east gable and the woodshed the west one)
    # roof: dark oak, overhang 1, thick eaves, plank gables with a loft window
    top = b.gable(0, X, 0, Z, 6, 'dark_oak_stairs', 'dark_oak_slab', along='x', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, 0, Z, 6, 'spruce_stairs', along='x', over=1)
    gable_trim(b, 0, X, 0, Z, 6, 'dark_oak_stairs', along='x', over=1)
    for x in (0, X): gable_frame(b, 'x', x, 0, Z, 6, top, PLASTER, 'stripped_dark_oak')
    # chimney on the east gable, standing out from the wall, above the ridge
    chimney(b, X, 3, 'east', ridge(b) + 1, BRICKS, base=STONE)
    # a woodshed against the west wall: a log pile under a lean-to roof
    b.fill(-2, 0, 1, -1, 0, Z - 1, STONE)
    b.fill(-2, 1, 1, -2, 3, 1, st('spruce_fence')); b.fill(-2, 1, Z - 1, -2, 3, Z - 1, st('spruce_fence'))
    b.fill(-1, 1, 2, -1, 2, Z - 2, LOGX('oak')); b.fill(-2, 1, 3, -2, 1, Z - 3, LOGX('oak'))
    b.fill(-3, 4, 0, -3, 4, Z, st('spruce_slab', type='bottom')); b.fill(-2, 4, 0, -1, 4, Z, st('spruce_stairs', facing='east'))
    # light inside and at the door
    for x in (2, 6):                                                    # lanterns under the loft, on it, and at the door
        for z in (1, Z - 1): b.put(x, 4, z, st('lantern', hanging='true'))
        b.put(x, 6, 3, st('lantern'))
    b.put(4, 3, -1, st('lantern', hanging='true'))
    b.finish()
    return b


def family_house():
    """Family House, 13 x 9, two floors: downstairs a kitchen with a hearth, a living room and a storage room; upstairs two
    bedrooms under the roof. Deepslate footing, stone ground floor, a timber upper floor jettied out over the street, a deep
    roof with a cross gable over the door."""
    b = B(seed=7); X, Z = 12, 8; W = 'spruce'
    b.fill(0, 0, 0, X, 0, Z, DEEP); b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:spruce_planks')
    b.box(0, 1, 0, X, 3, Z, BRICKS)                                     # stone ground floor
    posts(b, (0, X), (0, Z), 1, 3, W)
    plates(b, 0, X, 0, Z, 4, 'dark_oak')
    b.fill(1, 4, 1, X - 1, 4, Z - 1, 'minecraft:spruce_planks')          # upper floor
    # jettied upper floor: one out on the front and back, timber framed plaster
    b.fill(0, 4, -1, X, 4, -1, st('dark_oak_stairs', facing='south', half='top'))
    b.fill(0, 4, Z + 1, X, 4, Z + 1, st('dark_oak_stairs', facing='north', half='top'))
    b.fill(0, 4, 0, X, 4, 0, 'minecraft:spruce_planks'); b.fill(0, 4, Z, X, 4, Z, 'minecraft:spruce_planks')
    b.fill(0, 5, -1, X, 7, -1, PLASTER); b.fill(0, 5, Z + 1, X, 7, Z + 1, PLASTER)
    b.fill(0, 5, 0, 0, 7, Z, PLASTER); b.fill(X, 5, 0, X, 7, Z, PLASTER)
    for x in (0, 3, 6, 9, X):
        b.fill(x, 5, -1, x, 7, -1, LOGY(W)); b.fill(x, 5, Z + 1, x, 7, Z + 1, LOGY(W))
    for z in (0, 4, Z): b.fill(0, 5, z, 0, 7, z, LOGY(W)); b.fill(X, 5, z, X, 7, z, LOGY(W))
    b.fill(0, 8, -1, X, 8, -1, LOGX('dark_oak')); b.fill(0, 8, Z + 1, X, 8, Z + 1, LOGX('dark_oak'))
    b.fill(0, 8, 0, 0, 8, Z, LOGZ('dark_oak')); b.fill(X, 8, 0, X, 8, Z, LOGZ('dark_oak'))
    b.fill(0, 4, -1, 0, 4, -1, LOGY(W)) ; b.fill(X, 4, -1, X, 4, -1, LOGY(W))
    # rooms downstairs: kitchen west (x1-4), living middle (x6-8), storage east (x10-11); plank walls with doors
    b.fill(5, 1, 1, 5, 3, Z - 1, 'minecraft:spruce_planks'); b.fill(9, 1, 1, 9, 3, Z - 1, 'minecraft:spruce_planks')
    door(b, 5, 1, 5, 'spruce', 'east'); door(b, 9, 1, 3, 'spruce', 'west')
    # front door into the living room, under a cross gable porch
    door(b, 7, 1, 0, 'spruce', 'south')
    b.fill(6, 0, -2, 8, 0, -1, BRICKS); b.put(7, 0, -3, st('stone_brick_stairs', facing='south'))
    b.put(6, 1, -2, st('stone_brick_wall')); b.put(8, 1, -2, st('stone_brick_wall'))
    b.put(6, 2, -2, st('spruce_fence')); b.put(8, 2, -2, st('spruce_fence'))
    b.put(6, 3, -2, st('spruce_fence')); b.put(8, 3, -2, st('spruce_fence'))
    b.fill(6, 4, -2, 8, 4, -2, st('dark_oak_slab', type='bottom'))
    # windows downstairs, one or two per room
    window(b, 2, 2, 0, 'north', W, w=2); window(b, 10, 2, 0, 'north', W, w=2)
    window(b, 2, 2, Z, 'south', W, w=2); window(b, 7, 2, Z, 'south', W, w=1); window(b, 10, 2, Z, 'south', W, w=2)
    for z in (1, Z - 1): window(b, 0, 2, z, 'west', W)                  # either side of the kitchen chimney
    for z in (2, Z - 2): window(b, X, 2, z, 'east', W)
    # windows upstairs: two bedrooms split by a plank wall
    b.fill(6, 5, 0, 6, 7, Z, 'minecraft:spruce_planks'); door(b, 6, 5, 4, 'spruce', 'east')
    for x in (1, 4, 7, 10):
        b.fill(x + 0, 6, -1, x + 1, 6, -1, st('glass_pane')); b.fill(x, 6, Z + 1, x + 1, 6, Z + 1, st('glass_pane'))
    for z in (1, Z - 1): window(b, 0, 6, z, 'west', W, h=1)
    for z in (2, Z - 2): window(b, X, 6, z, 'east', W, h=1)
    # stairs up in the living room (along the back wall, west to east)
    for i, x in enumerate(range(6, 9)): b.put(x, 1 + i, Z - 1, st('spruce_stairs', facing='east'))
    b.clear(7, 4, Z - 1, 8, 4, Z - 1); b.clear(8, 4, Z - 2, 8, 4, Z - 2)
    # roof along x over the whole house, a cross gable over the front door
    top = b.gable(0, X, -1, Z + 1, 9, 'dark_oak_stairs', 'dark_oak_slab', along='x', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, -1, Z + 1, 9, 'spruce_stairs', along='x', over=1)
    gable_trim(b, 0, X, -1, Z + 1, 9, 'dark_oak_stairs', along='x', over=1)
    for x in (0, X): gable_frame(b, 'x', x, -1, Z + 1, 9, top, PLASTER, 'dark_oak', window=False)
    for x in (3, 9):                                                    # two dormer windows on the front slope
        b.fill(x - 1, 9, -2, x + 1, 9, -2, 'minecraft:air') if False else None
    # kitchen hearth on the west wall, its chimney up through the roof
    chimney(b, 0, Z // 2, 'west', ridge(b) + 1, BRICKS, base=DEEP)
    # light in every room and at the door
    for (x, z) in ((2, 2), (2, Z - 2), (7, 2), (10, 2), (10, Z - 2)):  # hanging under the upper floor
        b.put(x, 3, z, st('lantern', hanging='true'))
    for (x, z) in ((3, 2), (3, 6), (9, 2), (9, 6)): b.put(x, 5, z, st('lantern'))
    b.put(7, 3, -2, st('lantern', hanging='true'))
    b.finish()
    return b


def storage_barn():
    """Storage Barn, 11 x 15: stone footing, spruce frame and planks, wide double doors, a loft under a gambrel roof with its
    own windows, room on both floors for chests and barrels."""
    b = B(seed=11); X, Z = 10, 14; W = 'spruce'
    b.fill(0, 0, 0, X, 0, Z, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:coarse_dirt')
    b.fill(1, 0, 1, X - 1, 0, Z - 1, [('minecraft:spruce_planks', 3), ('minecraft:coarse_dirt', 1)])
    b.box(0, 1, 0, X, 2, Z, STONE)                                      # two courses of fieldstone
    b.box(0, 3, 0, X, 5, Z, 'minecraft:spruce_planks')
    b.box(0, 3, 0, X, 3, Z, LOGX('stripped_spruce'))                    # a sill beam on the stone
    for z in range(1, Z): b.put(0, 3, z, LOGZ('stripped_spruce')); b.put(X, 3, z, LOGZ('stripped_spruce'))
    for z in range(0, Z + 1, 2): b.fill(0, 1, z, 0, 5, z, LOGY('spruce')); b.fill(X, 1, z, X, 5, z, LOGY('spruce'))
    for x in (0, 3, 7, X): b.fill(x, 1, 0, x, 5, 0, LOGY('spruce')); b.fill(x, 1, Z, x, 5, Z, LOGY('spruce'))
    plates(b, 0, X, 0, Z, 6, 'dark_oak')
    b.fill(1, 6, 1, X - 1, 6, Z - 1, 'minecraft:spruce_planks')          # loft floor
    b.clear(1, 6, Z - 3, 2, 6, Z - 1)                                   # ladder hole
    for y in range(1, 7): b.put(1, y, Z - 1, st('ladder', facing='north'))
    # big front doors: a 3 wide opening with fence gates either side, a beam over it
    b.clear(4, 1, 0, 6, 4, 0)
    door(b, 4, 1, 0, 'spruce', 'south', 'left'); door(b, 6, 1, 0, 'spruce', 'south', 'right')
    b.put(5, 1, 0, st('spruce_fence_gate', facing='north')); b.put(5, 2, 0, st('spruce_fence_gate', facing='north'))
    b.fill(4, 3, 0, 6, 4, 0, 'minecraft:spruce_planks'); b.fill(3, 5, 0, 7, 5, 0, LOGX('dark_oak'))
    b.fill(3, 0, -1, 7, 0, -1, st('cobblestone_slab', type='bottom'))
    # side windows, small and high
    for z in (3, 7, 11):
        window(b, X, 3, z, 'east', W, h=2, sill='spruce_stairs'); window(b, 0, 3, z, 'west', W, h=2, sill='spruce_stairs')
    # gambrel roof: a steep lower slope of stairs, a shallow upper slope of slabs, along z
    for z in range(-1, Z + 2):
        for x, y, f in ((-1, 7, 'east'), (0, 8, 'east'), (1, 9, 'east'), (X + 1, 7, 'west'), (X, 8, 'west'), (X - 1, 9, 'west')):
            b.put(x, y, z, st('dark_oak_stairs', facing=f))
        for x in (0, X): b.put(x, 7, z, 'minecraft:dark_oak_planks')
        for x in (1, X - 1): b.put(x, 8, z, 'minecraft:dark_oak_planks')
        b.put(2, 9, z, 'minecraft:dark_oak_planks'); b.put(X - 2, 9, z, 'minecraft:dark_oak_planks')
        for x in (2, X - 2): b.put(x, 10, z, st('dark_oak_slab', type='bottom'))
        for x in (3, X - 3): b.put(x, 10, z, st('dark_oak_slab', type='top'))
        for x in range(4, X - 3): b.put(x, 11, z, st('dark_oak_slab', type='bottom'))
        b.put(5, 11, z, st('dark_oak_slab', type='top'))
    for zz in (0, Z):                                                   # gable ends: board and batten
        for x in range(1, X):
            for y in range(7, 11):
                inside = (y <= 8) or (y == 9 and 2 <= x <= X - 2) or (y == 10 and 3 <= x <= X - 3)
                if inside: b.put(x, y, zz, LOGY('stripped_spruce') if x % 2 else 'minecraft:spruce_planks')
        b.fill(2, 9, zz, X - 2, 9, zz, LOGX('dark_oak'))                # a collar beam across the gable
        b.fill(4, 8, zz, 6, 8, zz, st('glass_pane'))   # loft windows, the same both ends
        face = 'north' if zz == 0 else 'south'; o = -1 if zz == 0 else 1
        b.put(3, 8, zz + o, st('spruce_trapdoor', facing=face, half='bottom', open='true'))
        b.put(7, 8, zz + o, st('spruce_trapdoor', facing=face, half='bottom', open='true'))
        b.put(5, 7, zz + o, st('spruce_stairs', facing=('south' if zz == 0 else 'north'), half='top')) if False else None
    for zz, f in ((-1, 'north'), (Z + 1, 'south')):                    # barge boards under the end rafters
        for x, y, ff in ((-1, 6, 'east'), (0, 7, 'east'), (1, 8, 'east'), (X + 1, 6, 'west'), (X, 7, 'west'), (X - 1, 8, 'west')):
            if (x, y, zz) not in b.b: b.put(x, y, zz, st('dark_oak_stairs', facing=ff, half='top'))
        for x in (2, X - 2): b.put(x, 9, zz, st('dark_oak_slab', type='top'))
    # a little louvred cupola on the ridge with a weathervane
    b.fill(4, 11, 6, 6, 11, 8, 'minecraft:dark_oak_planks')
    for x in (4, 6):
        for z in (6, 8): b.put(x, 12, z, st('spruce_fence'))
    b.put(5, 12, 7, 'minecraft:dark_oak_planks')                        # a post inside, the louvres hung on it
    for x, z, f in ((5, 6, 'north'), (5, 8, 'south'), (4, 7, 'west'), (6, 7, 'east')):
        b.put(x, 12, z, st('spruce_trapdoor', facing=f, half='bottom', open='true'))
    for x, z, f in ((4, 6, 'south'), (5, 6, 'south'), (6, 6, 'south'), (4, 8, 'north'), (5, 8, 'north'), (6, 8, 'north'), (4, 7, 'east'), (6, 7, 'west')):
        b.put(x, 13, z, st('dark_oak_stairs', facing=f))
    b.put(5, 13, 7, 'minecraft:dark_oak_planks'); b.put(5, 14, 7, st('lightning_rod', facing='up'))
    # an open lean-to on the east side for carts and hay: a shallow slab roof on spruce posts
    L = X + 3
    b.fill(X + 1, 0, 1, L, 0, 10, STONE)
    for z in (1, 5, 10):
        b.put(L, 1, z, st('cobblestone_wall')); b.fill(L, 2, z, L, 3, z, LOGY('spruce'))
    for z in range(0, 12):
        b.put(X + 1, 5, z, st('spruce_stairs', facing='west')); b.put(X + 2, 5, z, st('spruce_slab', type='bottom'))
        b.put(L, 4, z, st('spruce_slab', type='top')); b.put(L + 1, 4, z, st('spruce_slab', type='bottom'))
    for z in range(1, 11):
        if z not in (1, 5, 10): b.put(L, 3, z, LOGZ('stripped_spruce'))
    for x, z in ((X + 1, 7), (X + 2, 7), (X + 1, 8)): b.put(x, 1, z, st('hay_block', axis='y'))
    b.put(X + 1, 2, 7, st('hay_block', axis='x')); b.put(X + 2, 1, 3, st('hay_block', axis='z'))
    b.put(X + 2, 4, 5, st('lantern', hanging='true'))                  # under the lean-to
    # light: lanterns on both floors, and either side of the doors on fence brackets from the header beam
    for (x, z) in ((2, 4), (8, 4), (2, 10), (8, 10)): b.put(x, 5, z, st('lantern', hanging='true'))
    for z in (3, 7, 11): b.put(5, 7, z, st('lantern'))
    for x in (3, 7): b.put(x, 5, -1, st('spruce_fence')); b.put(x, 4, -1, st('lantern', hanging='true'))
    b.finish()
    return b


def greenhouse():
    """Greenhouse, 11 x 17 with an entrance porch: a glass house on a stone knee wall, dark oak posts and roof ribs, a green
    copper ridge with a vented lantern on top, a small stove whose chimney keeps the beds warm, window boxes outside, and
    inside raised beds either side of a stone path, each watered, with a mossy corner at the back for hives."""
    b = B(seed=13); X, Z = 10, 16; W = 'dark_oak'
    COPPER = 'minecraft:weathered_cut_copper'
    # footing and floor
    b.fill(-1, 0, -1, X + 1, 0, Z + 1, STONE)
    b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:coarse_dirt')
    # knee wall of stone bricks with a capping of slabs, then glass between dark oak posts
    b.box(0, 1, 0, X, 1, Z, BRICKS)
    b.box(0, 2, 0, X, 4, Z, st('glass_pane'))
    for z in range(0, Z + 1, 4): posts(b, (0, X), (z,), 1, 4, 'stripped_dark_oak')
    for x in (0, 3, 7, X): posts(b, (x,), (0, Z), 1, 4, 'stripped_dark_oak')
    plates(b, 0, X, 0, Z, 5, 'dark_oak')
    # roof: a dark oak eave band, glass in between ribs, weathered copper along the ridge
    for z in range(0, Z + 2):
        rib = z % 4 == 0 or z == Z + 1
        for k in range(0, 5):
            y = 5 + k; xa, xb = k, X - k
            if k == 0:                                                  # a clean dark oak eave along the wall tops
                b.put(xa, y, z, st('dark_oak_stairs', facing='east')); b.put(xb, y, z, st('dark_oak_stairs', facing='west'))
                continue
            if rib:
                b.put(xa, y, z, st('dark_oak_stairs', facing='east')); b.put(xb, y, z, st('dark_oak_stairs', facing='west'))
                b.put(xa + 1, y, z, 'minecraft:dark_oak_planks'); b.put(xb - 1, y, z, 'minecraft:dark_oak_planks')
            else:
                for xx in (xa, xa + 1, xb - 1, xb): b.put(xx, y, z, 'minecraft:glass')
        b.put(5, 10, z, COPPER)
        b.put(5, 9, z, 'minecraft:dark_oak_planks' if rib else 'minecraft:glass')
    # the gable ends: glass framed by a king post and a collar beam
    for zz in (0, Z):
        for k in range(1, 5):
            for xx in range(k, X - k + 1): b.put(xx, 5 + k, zz, 'minecraft:glass')
        b.fill(2, 6, zz, X - 2, 6, zz, LOGX('stripped_dark_oak'))
        b.fill(5, 6, zz, 5, 9, zz, LOGY('stripped_dark_oak'))
    # a vented lantern on the ridge: fence posts, glass, a copper cap and a lightning rod
    for x in (4, 6):
        for z in (7, 9): b.put(x, 11, z, st('dark_oak_fence'))
    for x, z in ((5, 7), (5, 9), (4, 8), (6, 8)): b.put(x, 11, z, st('glass_pane'))
    b.put(5, 11, 8, 'minecraft:air')
    for x, z, f in ((4, 7, 'south'), (5, 7, 'south'), (6, 7, 'south'), (4, 9, 'north'), (5, 9, 'north'), (6, 9, 'north'),
                    (4, 8, 'east'), (6, 8, 'west')):
        b.put(x, 12, z, st('weathered_cut_copper_stairs', facing=f))
    b.put(5, 12, 8, COPPER); b.put(5, 13, 8, st('lightning_rod', facing='up'))
    b.put(5, 10, 8, 'minecraft:glass')
    # entrance porch: stone pillars, a little gable roof with a copper ridge, lanterns either side
    for x in (3, 7): b.fill(x, 1, -3, x, 1, -1, BRICKS); posts(b, (x,), (-3,), 2, 3, 'stripped_dark_oak')
    b.fill(4, 1, -1, 6, 1, -1, BRICKS)
    for x in (3, 7): b.fill(x, 2, -2, x, 3, -1, st('glass_pane'))
    b.fill(3, 4, -3, 7, 4, -1, LOGX('stripped_dark_oak'))
    for z in range(-4, 0):
        b.put(2, 4, z, st('dark_oak_stairs', facing='east')); b.put(8, 4, z, st('dark_oak_stairs', facing='west'))
        b.put(3, 5, z, st('dark_oak_stairs', facing='east')); b.put(7, 5, z, st('dark_oak_stairs', facing='west'))
        b.put(4, 6, z, st('dark_oak_stairs', facing='east')); b.put(6, 6, z, st('dark_oak_stairs', facing='west'))
        b.put(5, 6, z, COPPER); b.put(5, 7, z, st('weathered_cut_copper_slab', type='bottom'))
        b.put(4, 5, z, 'minecraft:dark_oak_planks'); b.put(6, 5, z, 'minecraft:dark_oak_planks'); b.put(5, 5, z, 'minecraft:dark_oak_planks')
    b.put(5, 5, -3, st('glass_pane')); b.put(4, 5, -3, LOGY('stripped_dark_oak')); b.put(6, 5, -3, LOGY('stripped_dark_oak'))
    b.fill(4, 1, -2, 6, 3, -2, 'minecraft:air'); b.fill(4, 2, -1, 6, 3, -1, 'minecraft:air')
    b.fill(3, 0, -3, 7, 0, -1, BRICKS)
    door(b, 5, 1, -3, W, 'south'); b.put(4, 1, -3, BRICKS); b.put(6, 1, -3, BRICKS)
    b.put(4, 2, -3, st('glass_pane')); b.put(6, 2, -3, st('glass_pane')); b.put(4, 3, -3, st('glass_pane')); b.put(6, 3, -3, st('glass_pane')); b.put(5, 3, -3, st('glass_pane'))
    b.fill(4, 1, 0, 6, 3, 0, 'minecraft:air'); door(b, 5, 1, 0, W, 'south') if False else None
    for x in range(1, X):                                               # a paved forecourt with a step down
        for z in (-4, -3, -2):
            if (x, 0, z) not in b.b: b.put(x, 0, z, STONE)
    b.put(5, 0, -5, st('stone_brick_stairs', facing='south'))
    for x in (1, 9): lamp_post(b, x, 1, -4, fence='dark_oak_fence', h=2)
    # a flower bed the length of each long side, edged with trapdoors all round
    for z0, z1 in ((1, Z - 1),):
        for x, face in ((0, 'west'), (X, 'east')):
            d = -1 if face == 'west' else 1
            for z in range(z0, z1 + 1):
                b.put(x + d, 1, z, 'minecraft:rooted_dirt'); b.put(x + 2 * d, 1, z, st('spruce_trapdoor', facing=face, half='bottom', open='true'))
            b.put(x + d, 1, z0 - 1, st('spruce_trapdoor', facing='north', half='bottom', open='true'))
            b.put(x + d, 1, z1 + 1, st('spruce_trapdoor', facing='south', half='bottom', open='true'))
    # inside: raised beds edged with stone brick, a path of stone bricks and moss down the middle, water in each bed
    for x0, x1 in ((1, 3), (7, 9)):
        b.fill(x0, 1, 1, x1, 1, Z - 5, 'minecraft:farmland' if False else 'minecraft:dirt')
        b.fill(x0, 1, Z - 5, x1, 1, Z - 5, st('stone_brick_slab', type='bottom'))
    for x in (3, 7): b.fill(x, 1, 1, x, 1, Z - 5, st('stone_brick_slab', type='bottom'))
    for z in (4, 8): b.put(2, 1, z, 'minecraft:water'); b.put(8, 1, z, 'minecraft:water')
    for z in range(1, Z):
        for x in (4, 5, 6): b.put(x, 0, z, b.pick([('minecraft:stone_bricks', 4), ('minecraft:mossy_stone_bricks', 2), ('minecraft:moss_block', 1)]))
    b.fill(1, 0, Z - 4, X - 1, 0, Z - 1, 'minecraft:moss_block')           # the back: room for hives
    b.fill(1, 1, Z - 1, 3, 1, Z - 1, st('spruce_slab', type='top'))         # a potting bench
    # a stove at the back: a fireplace in the knee wall, its chimney up past the ridge
    chimney(b, Z, 8, 'south', 11, BRICKS, base=STONE)
    # light: lanterns on chains down the ridge, and by the beds
    for z in (2, 6, 10, 14):
        if z == 8: continue
        b.put(5, 9, z, st('chain', axis='y')); b.put(5, 8, z, st('lantern', hanging='true'))
    for x, z in ((1, Z - 2), (9, Z - 2)): b.put(x, 1, z, st('lantern'))
    b.finish()
    return b


WORK = [('minecraft:stone_bricks', 5), ('minecraft:andesite', 2), ('minecraft:cracked_stone_bricks', 1), ('minecraft:mossy_stone_bricks', 1)]
PAVING = [('minecraft:stone_bricks', 3), ('minecraft:polished_andesite', 2), ('minecraft:cracked_stone_bricks', 1)]

def bracket_lantern(b, x, y, z, face, fence='spruce_fence'):
    """A lantern on a fence bracket sticking out of a wall: the fence at (x, y + 1) beside the wall, the lantern under it."""
    from build import OUT
    ox, oz = OUT[face]
    b.put(x + ox, y + 1, z + oz, st(fence)); b.put(x + ox, y, z + oz, st('lantern', hanging='true'))


def workshop():
    """Artificer's Workshop, 14 x 11: one tall open workroom with room for the first machines (belts, the Water Wheel's
    drive, the Assembler), wide double doors, stone walls under half-timbered gables, a deepslate tile roof that won't
    catch fire, tie beams with lanterns, and a forge chimney on the east gable."""
    b = B(seed=21); X, Z = 13, 10; W = 'spruce'
    b.fill(0, 0, 0, X, 0, Z, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, PAVING)
    b.box(0, 1, 0, X, 5, Z, WORK)
    posts(b, (0, 4, 9, X), (0, Z), 1, 5, 'stripped_spruce'); posts(b, (0, X), (5,), 1, 5, 'stripped_spruce')
    plates(b, 0, X, 0, Z, 6, 'dark_oak')
    # double doors under a beam, a lantern either side
    door(b, 6, 1, 0, W, 'south', 'left'); door(b, 7, 1, 0, W, 'south', 'right')
    b.fill(5, 3, 0, 8, 3, 0, LOGX('dark_oak'))
    # a timber canopy over the doors on two posts, lanterns hanging from its beam
    b.fill(4, 0, -3, 9, 0, -1, PAVING)
    for x in range(5, 9): b.put(x, 0, -4, st('stone_brick_stairs', facing='south'))   # a step up to the doors
    for x in (5, 8): b.put(x, 1, -3, st('cobblestone_wall')); b.fill(x, 2, -3, x, 3, -3, LOGY('stripped_spruce'))
    b.fill(5, 4, -3, 8, 4, -3, LOGX('stripped_spruce'))
    for z in range(-4, 0):                     # a solid little gable roof: stairs on top, boards under them
        for x, y, f in ((4, 4, 'east'), (9, 4, 'west'), (5, 5, 'east'), (8, 5, 'west'), (6, 6, 'east'), (7, 6, 'west')):
            b.put(x, y, z, st('deepslate_tile_stairs', facing=f))
        b.fill(5, 4, z, 8, 4, z, 'minecraft:spruce_planks'); b.fill(6, 5, z, 7, 5, z, 'minecraft:spruce_planks')
    b.fill(5, 4, -3, 8, 4, -3, LOGX('stripped_spruce'))
    for x in (6, 7): b.put(x, 3, -3, st('lantern', hanging='true'))
    # windows: two on the front, three on the back, two on each gable end (the east ones either side of the chimney)
    for x in (2, 10): window(b, x, 2, 0, 'north', W, w=2, h=3)
    for x in (2, 6, 10): window(b, x, 2, Z, 'south', W, w=2, h=3)
    for z in (1, Z - 2): window(b, 0, 2, z, 'west', W, w=2, h=3); window(b, X, 2, z, 'east', W, w=2, h=3)
    # tie beams across the workroom, lanterns hanging from them
    for x in (4, 9):
        b.fill(x, 6, 1, x, 6, Z - 1, LOGZ('dark_oak'))
        for z in (3, Z - 3): b.put(x, 5, z, st('lantern', hanging='true'))
    # roof: deepslate tiles, spruce eaves, half-timbered gables with a window either side of the king post
    top = b.gable(0, X, 0, Z, 7, 'deepslate_tile_stairs', 'deepslate_tile_slab', along='x', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, 0, Z, 7, 'spruce_stairs', along='x', over=1)
    gable_trim(b, 0, X, 0, Z, 7, 'deepslate_tile_stairs', along='x', over=1)
    for x in (0, X): gable_frame(b, 'x', x, 0, Z, 7, top, PLASTER, 'stripped_spruce', window=False)
    chimney(b, X, Z // 2, 'east', ridge(b) + 1, WORK, base=STONE)
    b.finish()
    return b


def watchtower():
    """Watchtower, 7 x 7 (9 x 9 at the top), three floors: a stone tower with a sloped plinth, ladders up through each floor,
    narrow windows on every side, a timber lookout that overhangs on carved brackets, a pyramid roof, and a lantern on a
    post at the very top that can be seen from far off."""
    b = B(seed=31); X = Z = 6; W = 'dark_oak'
    b.fill(-1, 0, -1, X + 1, 0, Z + 1, STONE)
    b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:cobblestone')
    for y in range(1, 15): b.box(0, y, 0, X, y, Z, STONE)
    for x in (0, X):                                                    # stone brick corners and floor bands
        for z in (0, Z): b.fill(x, 1, z, x, 14, z, 'minecraft:stone_bricks')
    for y in (5, 10): b.box(0, y, 0, X, y, Z, 'minecraft:stone_bricks')
    for x in range(-1, X + 2):                                          # a sloped stone skirt round the foot
        b.put(x, 1, -1, st('stone_brick_stairs', facing='south')); b.put(x, 1, Z + 1, st('stone_brick_stairs', facing='north'))
    for z in range(0, Z + 1):
        b.put(-1, 1, z, st('stone_brick_stairs', facing='east')); b.put(X + 1, 1, z, st('stone_brick_stairs', facing='west'))
    # door, with the skirt stepped down in front of it
    door(b, 3, 1, 0, 'spruce', 'south'); b.put(3, 1, -1, 'minecraft:air'); b.put(3, 0, -2, st('stone_brick_stairs', facing='south'))
    b.put(3, 3, 0, 'minecraft:stone_bricks')
    # floors with a hole for the ladder, which runs up the back corner
    for y in (5, 10): b.fill(1, y, 1, X - 1, y, Z - 1, 'minecraft:spruce_planks'); b.put(X - 1, y, Z - 1, 'minecraft:air')
    ladder(b, X - 1, Z - 1, 1, 15, 'north')
    # narrow windows: every side on the two upper floors, the sides and back on the ground floor
    for y in (2, 7, 12):
        for (x, z, f) in ((3, Z, 'south'), (0, 3, 'west'), (X, 3, 'east')) + (((3, 0, 'north'),) if y > 2 else ()):
            window(b, x, y, z, f, W, shutters=False)
    # the lookout: a 9 x 9 floor on brackets, posts, a rail and a pyramid roof
    b.fill(-1, 15, -1, X + 1, 15, Z + 1, 'minecraft:spruce_planks'); b.put(X - 1, 15, Z - 1, 'minecraft:air')
    eaves(b, -1 + 1, X + 1 - 1, -1 + 1, Z + 1 - 1, 15, 'dark_oak_stairs', along='x', over=1)
    eaves(b, -1 + 1, X + 1 - 1, -1 + 1, Z + 1 - 1, 15, 'dark_oak_stairs', along='z', over=1)
    for x in (-1, 3, X + 1):
        for z in (-1, 3, Z + 1):
            if (x, z) != (3, 3): b.fill(x, 16, z, x, 18, z, LOGY('stripped_dark_oak'))
    for x in range(-1, X + 2):
        for z in (-1, Z + 1):
            if (x, 16, z) not in b.b: b.put(x, 16, z, st('dark_oak_fence'))
    for z in range(0, Z + 1):
        for x in (-1, X + 1):
            if (x, 16, z) not in b.b: b.put(x, 16, z, st('dark_oak_fence'))
    b.box(-1, 19, -1, X + 1, 19, Z + 1, LOGX('dark_oak'))
    for z in range(0, Z + 1): b.put(-1, 19, z, LOGZ('dark_oak')); b.put(X + 1, 19, z, LOGZ('dark_oak'))
    b.fill(0, 19, 0, X, 19, Z, 'minecraft:spruce_planks')
    apex = hip(b, -2, X + 2, -2, Z + 2, 19, 'dark_oak_stairs', 'minecraft:dark_oak_planks', under='minecraft:dark_oak_planks')
    b.put(3, apex + 1, 3, st('dark_oak_fence')); b.put(3, apex + 2, 3, st('lantern'))
    # light on every floor
    for y in (4, 9, 14, 18): b.put(2, y, 2, st('lantern', hanging='true'))
    b.finish()
    return b


def blacksmiths_workshop():
    """Blacksmith's Workshop, 11 x 9: an open front under the roof so the heat can get out, the forge on the back wall with its own
    chimney and a stone hood, room for an anvil and a grindstone, a stone quenching trough outside, and a store window
    either side of the chimney."""
    b = B(seed=41); X, Z = 10, 8; W = 'spruce'
    b.fill(0, 0, 0, X, 0, Z, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, PAVING)
    for y in range(1, 5):                                               # back and sides of stone, the front open
        b.fill(0, y, 1, 0, y, Z, WORK); b.fill(X, y, 1, X, y, Z, WORK); b.fill(1, y, Z, X - 1, y, Z, WORK)
    posts(b, (0, 3, 7, X), (0,), 1, 4, 'stripped_spruce'); posts(b, (0, X), (Z,), 1, 4, 'stripped_spruce')
    for x in (1, 2, 8, 9): b.put(x, 1, 0, WORK)                         # a low wall each side of the way in
    for x in (1, 2, 8, 9): b.put(x, 2, 0, st('spruce_slab', type='bottom'))
    for x in (4, 5, 6): b.put(x, 0, -1, st('stone_brick_stairs', facing='south'))   # a step up into the open front
    plates(b, 0, X, 0, Z, 5, 'dark_oak')
    for x in (3, 7): b.fill(x, 5, 1, x, 5, Z - 1, LOGZ('dark_oak'))     # tie beams
    # the forge: a fireplace in the back wall (the chimney makes it), stone cheeks and a hood of upside-down stairs
    for x in (4, 6): b.fill(x, 1, Z - 1, x, 2, Z - 1, WORK)
    for x in (4, 5, 6): b.put(x, 3, Z - 1, st('stone_brick_stairs', facing='south', half='top'))
    # windows on the sides and either side of the chimney
    for x in (0, X): window(b, x, 2, Z // 2, 'west' if x == 0 else 'east', W)
    for x in (2, X - 2): window(b, x, 2, Z, 'south', W)
    # quenching trough outside the east wall: 2 x 2 water, so it fills itself again when a bucket is taken
    b.fill(X + 1, 0, 1, X + 4, 0, 4, STONE)
    b.box(X + 1, 1, 1, X + 4, 1, 4, 'minecraft:stone_bricks'); b.fill(X + 2, 1, 2, X + 3, 1, 3, 'minecraft:water')
    # roof: spruce with dark oak trim, deep over the open front
    top = b.gable(0, X, 0, Z, 6, 'spruce_stairs', 'spruce_slab', along='x', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, 0, Z, 6, 'dark_oak_stairs', along='x', over=1)
    gable_trim(b, 0, X, 0, Z, 6, 'spruce_stairs', along='x', over=1)
    for x in (0, X): gable_frame(b, 'x', x, 0, Z, 6, top, PLASTER, 'stripped_spruce', window=False)
    chimney(b, Z, X // 2, 'south', ridge(b) + 1, WORK, base=STONE)
    # light: under the tie beams and over the way in
    for x in (3, 7): b.put(x, 4, 3, st('lantern', hanging='true')); b.put(x, 4, Z - 2, st('lantern', hanging='true'))
    b.put(5, 4, 0, st('lantern', hanging='true'))
    b.finish()
    return b


def mill_house():
    """Mill House, 11 x 13, two floors: a stone ground floor for the millstones and a half-timbered upper floor for the
    sacks, a ladder between them, and a stone mill race along the east wall. The race is fed by one water source at its
    upper end, so the water runs past the Water Wheel's spot; two stone piers mark the spot and the axle comes through
    the wall between them."""
    b = B(seed=51); X, Z = 10, 12; W = 'spruce'
    b.fill(0, 0, 0, X, 0, Z, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, 'minecraft:spruce_planks')
    b.box(0, 1, 0, X, 4, Z, WORK)
    posts(b, (0, X), (0, Z), 1, 4, 'stripped_spruce')
    plates(b, 0, X, 0, Z, 5, 'dark_oak')
    b.fill(1, 5, 1, X - 1, 5, Z - 1, 'minecraft:spruce_planks'); b.put(1, 5, Z - 1, 'minecraft:air')
    ladder(b, 1, Z - 1, 1, 5, 'north')
    b.box(0, 6, 0, X, 8, Z, PLASTER)                                    # upper floor: plaster in a spruce frame
    posts(b, (0, 5, X), (0, Z), 6, 8, W); posts(b, (0, X), (4, 8), 6, 8, W)
    b.box(0, 9, 0, X, 9, Z, LOGX('dark_oak'))
    for z in range(1, Z): b.put(0, 9, z, LOGZ('dark_oak')); b.put(X, 9, z, LOGZ('dark_oak'))
    # front door with lanterns either side, windows on both floors
    door(b, 5, 1, 0, W, 'south'); b.put(5, 0, -1, st('stone_brick_stairs', facing='south'))
    for x in (4, 6): bracket_lantern(b, x, 3, 0, 'north')
    for x in (2, X - 2): window(b, x, 2, 0, 'north', W); window(b, x, 2, Z, 'south', W)
    for x in (2, 7): window(b, x, 7, 0, 'north', W, w=2, h=1); window(b, x, 7, Z, 'south', W, w=2, h=1)
    for z in (2, Z - 2): window(b, 0, 2, z, 'west', W); window(b, 0, 7, z, 'west', W, h=1); window(b, X, 7, z, 'east', W, h=1)
    # roof along z, the gables facing front and back
    top = b.gable(0, X, 0, Z, 10, 'dark_oak_stairs', 'dark_oak_slab', along='z', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, 0, Z, 10, 'spruce_stairs', along='z', over=1)
    gable_trim(b, 0, X, 0, Z, 10, 'dark_oak_stairs', along='z', over=1)
    for z in (0, Z): gable_frame(b, 'z', z, 0, X, 10, top, PLASTER, 'stripped_dark_oak', window=False)
    # the mill race: a stone channel along the east wall, its bed one below the floor, one source at the upper (south) end
    R = X + 1
    b.fill(R, -1, 2, R + 1, -1, Z, STONE)
    for z in range(2, Z + 1): b.put(R + 1, 0, z, 'minecraft:stone_bricks')
    b.put(R, 0, 2, 'minecraft:stone_bricks'); b.put(R, 0, Z, 'minecraft:stone_bricks')
    b.put(R, 0, Z - 1, 'minecraft:water')
    for i, z in enumerate(range(Z - 2, 2, -1)):                          # what the game makes of it: running water
        if i < 7: b.put(R, 0, z, f'minecraft:water[level={i + 1}]')
    for z in range(3, Z - 1):
        if (R, 0, z) not in b.b: b.put(R, 0, z, 'minecraft:air')
    # the Water Wheel's spot, marked by two piers, with its axle coming through the wall
    wz = 6                                     # the wheel sits on the water at (R, 1, wz), its axle through the wall
    for z in (wz - 1, wz + 1): b.fill(R + 1, 1, z, R + 1, 2, z, st('stone_brick_wall'))
    b.put(X, 1, wz, st('stripped_oak_log', axis='x'))
    # light on both floors
    for (x, z) in ((3, 3), (7, 3), (3, Z - 3), (7, Z - 3)): b.put(x, 4, z, st('lantern', hanging='true'))
    for (x, z) in ((3, 6), (7, 6)): b.put(x, 6, z, st('lantern'))
    b.finish()
    return b


BRIDGE = [('minecraft:stone_bricks', 6), ('minecraft:mossy_stone_bricks', 3), ('minecraft:cracked_stone_bricks', 1)]

def stone_bridge():
    """Stone Bridge, 14 long and 5 wide (12 between the first steps): one stone arch over a stream, a humped deck you walk up by stairs from either
    bank, stone brick parapets, a keystone over the arch, and a lantern on each corner of the parapets."""
    b = B(seed=61); L, W = 11, 4                                         # x 0..11 along the bridge, z 0..4 across
    # deck height (top block) along the bridge: stairs up from the banks, flat over the arch
    h = {0: 1, 1: 2, 2: 3, 3: 4, 4: 4, 5: 4, 6: 4, 7: 4, 8: 4, 9: 3, 10: 2, 11: 1}
    stair = {0: 'east', 1: 'east', 2: 'east', 9: 'west', 10: 'west', 11: 'west'}
    # the arch: open from the stream (y 0) up to these heights, the ring of stone just above
    opening = {2: 1, 3: 2, 4: 2, 5: 2, 6: 2, 7: 2, 8: 2, 9: 1}
    for x in range(0, L + 1):
        for z in range(0, W + 1):
            top = h[x]
            for y in range(0, top):                                     # the body of the bridge under the deck
                if x in opening and y <= opening[x]: continue
                b.put(x, y, z, BRIDGE)
            if x in stair: b.put(x, top, z, st('stone_brick_stairs', facing=stair[x]))
            else: b.put(x, top, z, PAVING if 0 < z < W else 'minecraft:stone_bricks')
    for z in range(0, W + 1):                                           # the arch ring, a keystone at the crown
        b.put(2, 2, z, st('stone_brick_stairs', facing='west', half='top'))
        b.put(9, 2, z, st('stone_brick_stairs', facing='east', half='top'))
        b.put(3, 3, z, st('stone_brick_stairs', facing='west', half='top'))
        b.put(8, 3, z, st('stone_brick_stairs', facing='east', half='top'))
        for x in (4, 7): b.put(x, 3, z, 'minecraft:stone_bricks')
        for x in (5, 6): b.put(x, 3, z, 'minecraft:chiseled_stone_bricks')
    # parapets on both sides: stone brick walls on the deck's edge, a lantern on each corner post
    for x in range(0, L + 1):
        for z in (0, W):
            b.put(x, h[x] + 1, z, st('stone_brick_wall'))
    for x in (0, L):
        for z in (0, W): b.put(x, h[x] + 2, z, st('lantern'))
    # the banks: the abutments go one block into the ground so the bridge sits firm, and a first step at each end
    for x in (0, 1, 10, 11): b.fill(x, -1, 0, x, -1, W, 'minecraft:stone_bricks')
    for z in range(0, W + 1):
        b.put(-1, 0, z, st('stone_brick_stairs', facing='east')); b.put(L + 1, 0, z, st('stone_brick_stairs', facing='west'))
        b.put(-1, -1, z, 'minecraft:stone_bricks'); b.put(L + 1, -1, z, 'minecraft:stone_bricks')
    b.finish()
    return b


def farm_plot():
    """Farm Plot, 21 x 21: four 9 x 9 fields of farmland, each with one water block in the middle so every block of the
    field is watered, a path cross between them with a lamp post where the paths meet, a fence all round on a stone
    curb with log corner posts and lanterns, and a gate in the middle of every side."""
    b = B(seed=71); N = 20
    b.fill(0, 0, 0, N, 0, N, STONE)                                     # the curb under the fence
    b.fill(1, 0, 1, N - 1, 0, N - 1, st('farmland', moisture='7'))
    b.fill(10, 0, 1, 10, 0, N - 1, 'minecraft:dirt_path'); b.fill(1, 0, 10, N - 1, 0, 10, 'minecraft:dirt_path')
    for x, z in ((5, 5), (15, 5), (5, 15), (15, 15)):
        b.put(x, 0, z, 'minecraft:water'); b.put(x, -1, z, 'minecraft:dirt')
    for x in range(0, N + 1):                                           # fence on the curb, a gate on each side's path
        for z in (0, N): b.put(x, 1, z, st('spruce_fence'))
    for z in range(1, N):
        for x in (0, N): b.put(x, 1, z, st('spruce_fence'))
    b.put(10, 1, 0, st('spruce_fence_gate', facing='north')); b.put(10, 1, N, st('spruce_fence_gate', facing='south'))
    b.put(0, 1, 10, st('spruce_fence_gate', facing='west')); b.put(N, 1, 10, st('spruce_fence_gate', facing='east'))
    for x, z in ((0, 0), (N, 0), (0, N), (N, N)):                       # log corner posts with lanterns on top
        b.fill(x, 1, z, x, 2, z, LOGY('stripped_spruce')); b.put(x, 3, z, st('lantern'))
    for x, z in ((9, 0), (11, 0), (9, N), (11, N), (0, 9), (0, 11), (N, 9), (N, 11)):   # lanterns either side of each gate
        b.put(x, 2, z, st('lantern'))
    lamp_post(b, 10, 1, 10, fence='spruce_fence', h=3)                  # where the paths meet
    b.put(10, 0, 10, 'minecraft:stone_bricks')
    b.finish()
    return b


def dock():
    """Dock, 13 x 18: built out over water you already have (owner, 26 Dec: "the dock shouldn't contain water, you're building it
    over water"). A spruce pier on log piles going three blocks down, a mooring post with a lantern at each of the three boat
    spots (the boats are part of the build: the Rune Core sets them on the water from boat items, or you place them by hand at
    the marked spots), lanterns along the pier, and a landing at the shore with steps up. Set the Stake on the shore with the
    water in front of you."""
    b = B(seed=81); X, Z0 = 10, -14                                       # the pier reaches out over x 0..10, z -14..-1
    # the landing on the shore, with stone steps up to it and lanterns on posts
    b.fill(-1, -1, 0, X + 1, -1, 0, BRIDGE); b.fill(-1, 0, 0, X + 1, 0, 3, STONE); b.fill(2, 1, 0, 8, 1, 2, 'minecraft:spruce_planks')
    for x in (2, 8): b.fill(x, 1, 0, x, 1, 2, LOGZ('stripped_spruce'))
    for x in range(3, 8): b.put(x, 1, 3, st('spruce_stairs', facing='north'))
    for x in range(3, 8): b.put(x, 0, 4, st('stone_brick_stairs', facing='north'))   # a step up from the shore
    for x in (1, 9): lamp_post(b, x, 1, 1, fence='spruce_fence', h=2)
    # the pier: spruce planks over the water, log edges, on log piles three blocks down
    for z in range(Z0 + 1, 0):
        b.put(4, 1, z, LOGZ('stripped_spruce')); b.put(6, 1, z, LOGZ('stripped_spruce')); b.put(5, 1, z, 'minecraft:spruce_planks')
    for z in range(Z0 + 1, 0, 3):
        for x in (4, 6): b.fill(x, -2, z, x, 0, z, LOGY('spruce'))
    b.fill(3, 1, Z0 + 1, 7, 1, Z0 + 2, 'minecraft:spruce_planks')        # a wider end to turn round on
    for x in (3, 7): b.fill(x, -2, Z0 + 1, x, 0, Z0 + 1, LOGY('spruce'))
    for x in (3, 7): lamp_post(b, x, 2, Z0 + 1, fence='spruce_fence', h=1, base='spruce_fence')
    # mooring posts at the three boat spots, each with a lantern (two on the east side, one on the west)
    b.boats = []
    for x, z, side in ((6, -4, 1), (6, -10, 1), (4, -7, -1)):
        b.put(x, 2, z, st('spruce_fence')); b.put(x, 3, z, st('lantern'))
        b.boats.append((x + 2 * side, 0, z, 'minecraft:oak_boat', 90 if side > 0 else 270))
    b.finish()
    return b


DEEPWALL = [('minecraft:deepslate_bricks', 5), ('minecraft:cobbled_deepslate', 2), ('minecraft:cracked_deepslate_bricks', 1),
            ('minecraft:deepslate_tiles', 1)]
CASTLE = [('minecraft:stone_bricks', 6), ('minecraft:cobblestone', 2), ('minecraft:andesite', 1), ('minecraft:mossy_stone_bricks', 2),
          ('minecraft:cracked_stone_bricks', 1)]

def wizards_tower():
    """Wizard's Tower (found only), 9 x 9 and 24 high: an eight-sided deepslate tower on a stone plinth, four floors joined by
    a ladder, windows on every side, a little balcony off the top floor, and a tall deepslate tile spire with an amethyst
    point. Polished deepslate bands mark each floor."""
    from build import octagon, ring, cone
    b = B(seed=91); C = 4
    for (x, z) in octagon(C, C, 5): b.put(x, 0, z, STONE)               # plinth
    inner = octagon(C, C, 3); wall = ring(octagon(C, C, 4))
    for (x, z) in octagon(C, C, 4):
        if (x, z) not in wall: b.put(x, 0, z, 'minecraft:polished_deepslate')
    for y in range(1, 20):
        for (x, z) in wall: b.put(x, y, z, 'minecraft:polished_deepslate' if y in (5, 10, 15) else DEEPWALL)
    for y in (5, 10, 15):                                               # floors, a hole for the ladder at the back
        for (x, z) in octagon(C, C, 4):
            if (x, z) not in wall: b.put(x, y, z, 'minecraft:dark_oak_planks')
        b.put(C - 1, y, C + 3, 'minecraft:air')
    ladder(b, C - 1, C + 3, 1, 15, 'north')
    door(b, C, 1, 0, 'dark_oak', 'south'); b.put(C, 0, -2, st('deepslate_brick_stairs', facing='south'))
    # windows: every side on every floor (the front door takes the ground floor's), tall ones on the top floor
    for y, h in ((2, 2), (7, 2), (12, 2), (16, 3)):
        for (x, z, f) in ((C, 8, 'south'), (0, C, 'west'), (8, C, 'east')) + (((C, 0, 'north'),) if y in (7, 12) else ()):
            window(b, x, y, z, f, 'dark_oak', h=h, shutters=False, sill='deepslate_brick_stairs', glass='purple_stained_glass_pane')
    # the balcony off the top floor, on brackets, with a rail and lanterns at its corners
    door(b, C, 16, 0, 'dark_oak', 'south')
    for x in range(C - 1, C + 2):
        for z in (-2, -1):
            b.put(x, 15, z, 'minecraft:dark_oak_planks'); b.put(x, 14, z, st('deepslate_brick_stairs', facing='south', half='top'))
    for x in range(C - 2, C + 3): b.put(x, 16, -3, st('dark_oak_fence'))
    for z in (-2, -1): b.put(C - 2, 16, z, st('dark_oak_fence')); b.put(C + 2, 16, z, st('dark_oak_fence'))
    for x in (C - 2, C + 2): b.put(x, 17, -3, st('lantern'))
    # the spire
    for (x, z) in ring(octagon(C, C, 5)): b.put(x, 19, z, st('deepslate_brick_stairs', facing='south', half='top')) if False else None
    cone(b, C, C, 5, 20, 'deepslate_tile_stairs', 'minecraft:deepslate_tiles', 'minecraft:amethyst_block', steep=True)
    b.put(C, ridge(b) + 2, C, st('lightning_rod', facing='up')) if False else None
    for y in (4, 9, 14): b.put(C, y, C - 1, st('lantern', hanging='true'))
    b.put(C - 1, 16, C, st('lantern'))
    b.finish()
    return b


def great_hall():
    """Great Hall (found only), 12 x 19: one long, tall feasting hall. Stone walls below, half-timber above with a row of
    tall windows down each side, a steep dark oak roof, big double doors under a stone porch at the front, a hearth and
    chimney halfway along the east wall, and lanterns hanging from the tie beams."""
    b = B(seed=101); X, Z = 11, 18; W = 'dark_oak'
    b.fill(0, 0, 0, X, 0, Z, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, PAVING)
    b.box(0, 1, 0, X, 3, Z, BRICKS)
    b.box(0, 4, 0, X, 7, Z, PLASTER)
    for z in range(0, Z + 1, 3): posts(b, (0, X), (z,), 1, 7, W)
    for x in (0, 3, 8, X): posts(b, (x,), (0, Z), 1, 7, W)
    b.box(0, 4, 0, X, 4, Z, LOGX(W))
    for z in range(1, Z): b.put(0, 4, z, LOGZ(W)); b.put(X, 4, z, LOGZ(W))
    plates(b, 0, X, 0, Z, 8, W)
    # tall windows in every bay along both sides, the east middle bay left for the hearth
    for z in range(1, Z, 3):
        window(b, 0, 5, z, 'west', W, w=2, h=2, shutters=False)
        if z not in (7,): window(b, X, 5, z, 'east', W, w=2, h=2, shutters=False)
    for x in (1, 9): window(b, x, 5, Z, 'south', W, w=2, h=2, shutters=False)
    # double doors under a stone porch with a step
    door(b, 5, 1, 0, W, 'south', 'left'); door(b, 6, 1, 0, W, 'south', 'right')
    b.fill(3, 0, -3, 8, 0, -1, PAVING)
    for x in (5, 6): b.put(x, 0, -4, st('stone_brick_stairs', facing='south'))
    for x in (3, 8): b.fill(x, 1, -3, x, 3, -3, 'minecraft:stone_bricks')
    b.fill(3, 4, -3, 8, 4, -3, LOGX(W))
    for z in range(-4, 0):
        for x, y, f in ((2, 4, 'east'), (9, 4, 'west'), (3, 5, 'east'), (8, 5, 'west'), (4, 6, 'east'), (7, 6, 'west')):
            b.put(x, y, z, st('dark_oak_stairs', facing=f))
        b.fill(3, 4, z, 8, 4, z, 'minecraft:dark_oak_planks'); b.fill(4, 5, z, 7, 5, z, 'minecraft:dark_oak_planks')
        b.fill(5, 6, z, 6, 6, z, st('dark_oak_slab', type='bottom'))
    b.fill(3, 4, -3, 8, 4, -3, LOGX(W))
    for x in (4, 7): b.put(x, 3, -3, st('lantern', hanging='true'))
    # tie beams, lanterns hanging from them on chains
    for z in (3, 9, 15):
        b.fill(1, 8, z, X - 1, 8, z, LOGX(W))
        for x in (3, 8): b.put(x, 7, z, st('chain', axis='y')); b.put(x, 6, z, st('lantern', hanging='true'))
    top = b.gable(0, X, 0, Z, 9, 'dark_oak_stairs', 'dark_oak_slab', along='z', over=1, gable_fill='minecraft:spruce_planks')
    eaves(b, 0, X, 0, Z, 9, 'spruce_stairs', along='z', over=1)
    gable_trim(b, 0, X, 0, Z, 9, 'dark_oak_stairs', along='z', over=1)
    for z in (0, Z): gable_frame(b, 'z', z, 0, X, 9, top, PLASTER, 'dark_oak', window=False)
    chimney(b, X, 7, 'east', ridge(b) + 1, BRICKS, base=STONE)
    b.finish()
    return b


def castle_keep():
    """Castle Keep (found only), 15 x 15 and 22 high: a square stone keep with a round of battlements on its roof, a solid
    turret at each corner rising above them, three floors joined by a ladder up to a hatch onto the roof, arrow-slit
    windows, and a door under a carved stone arch with steps and lanterns."""
    b = B(seed=111); N = 12
    b.fill(-2, 0, -2, N + 2, 0, N + 2, STONE); b.fill(1, 0, 1, N - 1, 0, N - 1, PAVING)
    for y in range(1, 18): b.box(0, y, 0, N, y, N, CASTLE)
    for cx in (0, N):                                                   # corner turrets, 3 x 3, up past the battlements
        for cz in (0, N):
            b.fill(cx - 1, 1, cz - 1, cx + 1, 19, cz - 1 + 2, CASTLE)
            for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1), (0, -1), (0, 1), (-1, 0), (1, 0)):
                if (dx + dz) % 2 == 0: b.put(cx + dx, 20, cz + dz, 'minecraft:stone_bricks')
            b.put(cx, 20, cz, 'minecraft:stone_bricks'); b.put(cx, 21, cz, st('lantern'))
    for y in (6, 12, 17):                                               # floors and the roof
        b.fill(1, y, 1, N - 1, y, N - 1, 'minecraft:spruce_planks' if y < 17 else 'minecraft:stone_bricks')
        b.put(N - 2, y, N - 2, 'minecraft:air')
    ladder(b, N - 2, N - 2, 1, 17, 'west') if False else None
    for y in range(1, 18): b.put(N - 2, y, N - 2, st('ladder', facing='north'))
    for y in range(1, 18): b.put(N - 2, y, N - 1, CASTLE)               # the wall the ladder hangs on
    b.put(N - 2, 18, N - 2, st('spruce_trapdoor', facing='north', half='bottom', open='false')) if False else None
    b.put(N - 2, 17, N - 2, st('spruce_trapdoor', facing='north', half='top', open='false'))
    b.put(N - 2, 17, N - 2, st('ladder', facing='north')); b.put(N - 2, 18, N - 2, 'minecraft:air')
    for x in range(1, N):                                               # battlements round the roof
        for z in (0, N):
            if x % 2 == 0: b.put(x, 18, z, 'minecraft:stone_bricks')
    for z in range(1, N):
        for x in (0, N):
            if z % 2 == 0: b.put(x, 18, z, 'minecraft:stone_bricks')
    # arrow slits
    for y in (3, 8, 14):
        for p in (3, N - 3):
            for (x, z, f) in ((p, N, 'south'), (0, p, 'west'), (N, p, 'east'), (p, 0, 'north')):
                b.put(x, y, z, st('glass_pane')); b.put(x, y + 1, z, st('glass_pane'))
    # the door: a stone arch, steps and lanterns on brackets
    door(b, 6, 1, 0, 'spruce', 'south')
    b.put(5, 3, 0, st('stone_brick_stairs', facing='east', half='top')); b.put(7, 3, 0, st('stone_brick_stairs', facing='west', half='top'))
    b.put(6, 3, 0, 'minecraft:chiseled_stone_bricks')
    for x in (5, 6, 7): b.put(x, 0, -1, PAVING); b.put(x, 0, -2, PAVING); b.put(x, 0, -3, st('stone_brick_stairs', facing='south'))
    for x in (4, 8): bracket_lantern(b, x, 3, 0, 'north', fence='dark_oak_fence')
    for y in (5, 11, 16):
        for (x, z) in ((3, 3), (9, 3), (3, 9), (6, 6)): b.put(x, y, z, st('lantern', hanging='true'))
    b.finish()
    return b


def hilltop_chapel():
    """Hilltop Chapel (found only), 9 x 20: a stone chapel with a bell tower at the front. Tall windows down both sides
    between stone buttresses, a steep deepslate tile roof, a round window in the back gable, a raised altar step inside,
    and a bell in the belfry under a pointed spire, reached by a ladder."""
    b = B(seed=121); X, Z = 8, 14
    b.fill(-1, 0, -5, X + 1, 0, Z + 1, STONE); b.fill(1, 0, 1, X - 1, 0, Z - 1, PAVING)
    b.box(0, 1, 0, X, 6, Z, BRICKS)
    plates(b, 0, X, 0, Z, 7, 'dark_oak')
    for z in range(3, Z, 3):                                            # buttresses between the windows
        for x, f in ((-1, 'east'), (X + 1, 'west')):
            b.fill(x, 1, z, x, 3, z, 'minecraft:stone_bricks'); b.put(x, 4, z, st('stone_brick_stairs', facing=f))
    for z in (1, 4, 7, 10, 13):                                         # tall windows
        if z == 13: continue
        for x, f in ((0, 'west'), (X, 'east')):
            window(b, x, 2, z + 1, f, 'dark_oak', h=3, shutters=False)
    # inside: the altar step at the back, lanterns hanging from the tie beams
    b.fill(1, 1, Z - 3, X - 1, 1, Z - 1, st('stone_brick_slab', type='bottom'))
    b.put(4, 2, Z - 2, 'minecraft:chiseled_stone_bricks') if False else None
    b.put(4, 1, Z - 2, 'minecraft:chiseled_stone_bricks')
    for z in (3, 7, 11):
        b.fill(1, 7, z, X - 1, 7, z, LOGX('dark_oak'))
        for x in (2, 6): b.put(x, 6, z, st('lantern', hanging='true'))
    # roof, and a round window in the back gable
    top = b.gable(0, X, 0, Z, 8, 'deepslate_tile_stairs', 'deepslate_tile_slab', along='z', over=1, gable_fill='minecraft:stone_bricks')
    eaves(b, 0, X, 0, Z, 8, 'stone_brick_stairs', along='z', over=1)
    gable_trim(b, 0, X, 0, Z, 8, 'deepslate_tile_stairs', along='z', over=1)
    for x, y in ((3, 10), (4, 10), (5, 10), (4, 9), (4, 11)): b.put(x, y, Z, st('glass_pane'))
    # the bell tower at the front: door into it, open into the nave, a ladder up to the belfry
    T0, T1 = 2, 6
    for y in range(1, 18): b.box(T0, y, -4, T1, y, 0, BRICKS)
    b.fill(T0 + 1, 1, 0, T1 - 1, 3, 0, 'minecraft:air')                    # open into the nave
    door(b, 4, 1, -4, 'dark_oak', 'south'); b.put(4, 0, -6, st('stone_brick_stairs', facing='south')); b.put(4, 0, -5, PAVING)
    b.put(4, 3, -4, 'minecraft:chiseled_stone_bricks')
    for y in range(1, 14): b.put(T1 - 1, y, -3, st('ladder', facing='west'))
    b.fill(T0 + 1, 13, -3, T1 - 1, 13, -1, 'minecraft:spruce_planks'); b.put(T1 - 1, 13, -3, st('ladder', facing='west'))
    for (x, z) in ((4, -4), (4, 0), (T0, -2), (T1, -2)):                  # belfry openings on all four sides
        b.fill(x, 14, z, x, 15, z, 'minecraft:air')
    b.fill(T0 + 1, 17, -3, T1 - 1, 17, -1, 'minecraft:spruce_planks')
    b.put(4, 16, -2, st('bell', attachment='ceiling', facing='north'))
    hip(b, T0 - 1, T1 + 1, -5, 1, 18, 'deepslate_tile_stairs', 'minecraft:deepslate_tiles', under='minecraft:deepslate_tiles', steep=True)
    b.put(4, 4, -2, st('lantern', hanging='true')) if False else None
    b.put(4, 12, -2, st('lantern', hanging='true')); b.put(3, 14, -2, st('lantern'))
    b.put(4, 3, -2, st('lantern', hanging='true')) if False else None
    b.finish()
    return b


def clock_tower():
    """Clock Tower (found only in the abandoned workshop), 9 x 9 and about 27 high: a brick tower with stone corners and floor
    bands, three floors joined by a ladder, a clock face five across on every side, an open belfry with a bell, and a steep
    roof. The hands are fences standing one block proud of the face, the way players build them; change them to suit."""
    b = B(seed=131); N = 6; C = 3; W = 'dark_oak'
    b.fill(-1, 0, -1, N + 1, 0, N + 1, STONE); b.fill(1, 0, 1, N - 1, 0, N - 1, PAVING)
    for y in range(1, 19): b.box(0, y, 0, N, y, N, [('minecraft:bricks', 7), ('minecraft:granite', 1)])
    for x in (0, N):
        for z in (0, N): b.fill(x, 1, z, x, 18, z, 'minecraft:stone_bricks')
    for y in (1, 6, 11, 18): b.box(0, y, 0, N, y, N, 'minecraft:stone_bricks')
    for y in (6, 11): b.fill(1, y, 1, N - 1, y, N - 1, 'minecraft:spruce_planks'); b.put(N - 1, y, N - 1, 'minecraft:air')
    door(b, C, 1, 0, 'spruce', 'south'); b.put(C, 3, 0, 'minecraft:chiseled_stone_bricks'); b.put(C, 0, -2, st('stone_brick_stairs', facing='south'))
    for x in (C - 1, C + 1): bracket_lantern(b, x, 3, 0, 'north', fence='dark_oak_fence')
    for y in (2, 8):
        for (x, z, f) in ((C, N, 'south'), (0, C, 'west'), (N, C, 'east')) + (((C, 0, 'north'),) if y > 2 else ()): window(b, x, y, z, f, W, shutters=y > 2)
    # the clock faces: a white round, dark hour marks at 12, 3, 6 and 9, and hands at ten past two or so
    cy = 15
    def on(face, i, y, d=0):
        return {'north': (C + i, y, -d), 'south': (C - i, y, N + d), 'east': (N + d, y, C + i), 'west': (-d, y, C - i)}[face]
    for face in ('north', 'south', 'east', 'west'):
        for i in range(-2, 3):
            for j in range(-2, 3):
                edge = abs(i) + abs(j) == 4; mark = (i == 0 or j == 0) and abs(i) + abs(j) == 2
                b.put(*on(face, i, cy + j), 'minecraft:' + ('bricks' if edge else 'deepslate_tiles' if mark else 'calcite'))
        for p in ((0, 0), (0, 1), (-1, 0)): b.put(*on(face, p[0], cy + p[1], 1), st('dark_oak_fence'))
    # the belfry: a floor, four corner posts, a rail and the bell on its beam
    b.fill(1, 18, 1, N - 1, 18, N - 1, 'minecraft:spruce_planks'); b.put(N - 1, 18, N - 1, 'minecraft:air')
    for x in (0, N):
        for z in (0, N): b.fill(x, 19, z, x, 21, z, 'minecraft:stone_bricks')
    for t in range(1, N):
        for p in ((t, 0), (t, N), (0, t), (N, t)): b.put(p[0], 19, p[1], st('stone_brick_wall'))
    b.box(0, 22, 0, N, 22, N, 'minecraft:stone_bricks'); b.fill(1, 22, 1, N - 1, 22, N - 1, 'minecraft:spruce_planks')
    b.put(C, 21, C, st('bell', attachment='ceiling', facing='north'))
    ladder(b, N - 1, N - 1, 1, 18, 'north')
    hip(b, -1, N + 1, -1, N + 1, 23, 'deepslate_tile_stairs', 'minecraft:deepslate_tiles', under='minecraft:deepslate_tiles', steep=True)
    b.fill(0, 23, 0, N, 23, N, 'minecraft:deepslate_tiles')
    for y in (5, 10, 17): b.put(2, y, 2, st('lantern', hanging='true'))
    b.put(2, 21, 2, st('lantern', hanging='true')); b.put(4, 21, 4, st('lantern', hanging='true'))
    b.finish()
    return b


def nether_outpost():
    """Nether Outpost (found only in the collapsed foundry), 15 x 18: a walled yard with room for a Nether portal, a gate tall
    enough to ride through, and a two-floor keep behind it with a battlement you can walk. Blackstone all through, which a
    ghast's fireballs barely mark."""
    b = B(seed=141); X, Z = 12, 16; K = 9
    DARK = [('minecraft:polished_blackstone_bricks', 7), ('minecraft:cracked_polished_blackstone_bricks', 2), ('minecraft:gilded_blackstone', 1)]
    FLOOR = [('minecraft:polished_blackstone', 4), ('minecraft:blackstone', 2), ('minecraft:polished_basalt', 1)]
    b.fill(-1, 0, -1, X + 1, 0, Z + 1, [('minecraft:blackstone', 4), ('minecraft:basalt', 1)]); b.fill(1, 0, 1, X - 1, 0, Z - 1, FLOOR)
    def merlons(y, x0, x1, z0, z1):
        for x in range(x0, x1 + 1):
            for z in (z0, z1):
                if (x - x0) % 2 == 0: b.put(x, y, z, 'minecraft:polished_blackstone_bricks')
        for z in range(z0, z1 + 1):
            for x in (x0, x1):
                if (z - z0) % 2 == 0: b.put(x, y, z, 'minecraft:polished_blackstone_bricks')
    for y in range(1, 5): b.box(0, y, 0, X, y, K, DARK)                              # the yard's wall
    merlons(5, 0, X, 0, K)
    for y in range(1, 11): b.box(0, y, K, X, y, Z, DARK)                             # the keep
    for y in (5, 10): b.fill(1, y, K + 1, X - 1, y, Z - 1, 'minecraft:crimson_planks' if y == 5 else 'minecraft:polished_blackstone'); b.put(X - 1, y, Z - 1, 'minecraft:air')
    merlons(11, 0, X, K, Z)
    for x in (0, X):                                                                  # corner posts, thicker and taller, with a fire bowl's worth of light on each
        for z, top in ((0, 6), (K, 12), (Z, 12)):
            b.fill(x, 1, z, x, top, z, 'minecraft:polished_blackstone'); b.put(x, top + 1, z, 'minecraft:shroomlight')
            ox = -1 if x == 0 else X + 1
            b.fill(ox, 1, z, ox, top - 2, z, 'minecraft:basalt'); b.put(ox, top - 1, z, st('polished_blackstone_brick_stairs', facing='east' if x == 0 else 'west'))
    # the gate: three wide and three high under an arch, with a path in
    b.fill(5, 1, 0, 7, 3, 0, 'minecraft:air'); b.fill(4, 1, -1, 4, 4, -1, 'minecraft:polished_blackstone'); b.fill(8, 1, -1, 8, 4, -1, 'minecraft:polished_blackstone')
    b.put(5, 3, 0, st('polished_blackstone_brick_stairs', facing='west', half='top')); b.put(7, 3, 0, st('polished_blackstone_brick_stairs', facing='east', half='top'))
    for x in (4, 8): b.put(x, 5, -1, st('soul_lantern'))
    for x in (5, 6, 7): b.put(x, 0, -2, st('polished_blackstone_brick_stairs', facing='south')); b.put(x, 0, -1, 'minecraft:polished_blackstone')
    # the keep: a door from the yard, slits with iron bars, the ladder up through both floors to the roof
    door(b, 6, 1, K, 'crimson', 'south'); b.put(6, 3, K, 'minecraft:chiseled_polished_blackstone')
    for x in (5, 7): bracket_lantern(b, x, 3, K, 'north', fence='nether_brick_fence')
    for y in (2, 7):
        for p in (3, 9): b.fill(p, y, Z, p, y + 1, Z, st('iron_bars')); b.fill(p, y, K, p, y + 1, K, st('iron_bars'))
        for x in (0, X): b.fill(x, y, K + 4, x, y + 1, K + 4, st('iron_bars'))
    ladder(b, X - 1, Z - 1, 1, 10, 'north')
    for y in (4, 9):
        for x in (3, 9): b.put(x, y, K + 3, st('lantern', hanging='true'))
    for x, z in ((1, 1), (X - 1, 1), (1, K - 1), (X - 1, K - 1)): b.put(x, 1, z, 'minecraft:polished_basalt'); b.put(x, 2, z, st('lantern'))
    b.put(3, 11, K + 3, st('lantern')); b.put(9, 11, K + 3, st('lantern'))
    b.finish()
    return b


def end_watch():
    """End Watch (found only in the void observatory), 11 x 11 and about 27 high: an eight-sided purpur tower on an End stone
    foot. The door is two high, so endermen can't follow you in; two floors, then a glazed lookout on top with a view all
    round, under a purpur roof with an end rod at its point."""
    from build import octagon, ring, cone
    b = B(seed=151); C = 5; W = 'birch'
    wall = ring(octagon(C, C, 4)); inside = octagon(C, C, 4) - wall
    for (x, z) in octagon(C, C, 5): b.put(x, 0, z, [('minecraft:end_stone_bricks', 5), ('minecraft:end_stone', 2)])
    for (x, z) in inside: b.put(x, 0, z, 'minecraft:purpur_block')
    for y in range(1, 15):
        for (x, z) in wall: b.put(x, y, z, 'minecraft:end_stone_bricks' if y in (1, 6, 12) else 'minecraft:purpur_block')
    for (x, z) in wall:                                                              # pillars up the eight corners
        if (abs(x - C), abs(z - C)) in ((4, 2), (2, 4)): b.fill(x, 2, z, x, 14, z, st('purpur_pillar', axis='y'))
    for y in (6, 12):
        for (x, z) in inside: b.put(x, y, z, 'minecraft:birch_planks')
        b.put(C - 1, y, C + 3, 'minecraft:air')
    ladder(b, C - 1, C + 3, 1, 15, 'north')
    door(b, C, 1, 1, W, 'south'); b.put(C, 3, 1, 'minecraft:purpur_pillar[axis=y]')
    b.put(C, 0, -1, st('end_stone_brick_stairs', facing='south')); b.put(C, 0, 0, 'minecraft:end_stone_bricks')
    for x in (C - 1, C + 1): b.put(x, 1, 0, st('end_stone_brick_wall')); b.put(x, 2, 0, st('end_rod', facing='up'))
    for y in (2, 8):
        for (x, z, f) in ((C, 9, 'south'), (1, C, 'west'), (9, C, 'east')) + (((C, 1, 'north'),) if y > 2 else ()): window(b, x, y, z, f, W, h=3, shutters=False, sill='end_stone_brick_stairs', glass='magenta_stained_glass_pane')
    # the lookout: a wider floor on upside-down stairs, glass all round between pillars
    big = octagon(C, C, 5); rim = ring(big)
    for (x, z) in big: b.put(x, 15, z, 'minecraft:end_stone_bricks' if (x, z) in rim else 'minecraft:birch_planks')
    for (x, z) in rim:
        if (x, z) not in wall:
            dx, dz = C - x, C - z; b.put(x, 14, z, st('end_stone_brick_stairs', facing=('east' if dx > 0 else 'west') if abs(dx) >= abs(dz) else ('south' if dz > 0 else 'north'), half='top'))
    b.put(C - 1, 15, C + 3, st('ladder', facing='north')); 
    for (x, z) in rim:
        post = (abs(x - C), abs(z - C)) in ((5, 2), (2, 5))
        for y in range(16, 20): b.put(x, y, z, st('purpur_pillar', axis='y') if post else 'minecraft:purpur_block' if y == 19 else 'minecraft:end_stone_bricks' if y == 16 else 'minecraft:glass')
    for (x, z) in big: b.put(x, 20, z, 'minecraft:purpur_block')
    cone(b, C, C, 5, 21, 'purpur_stairs', 'minecraft:purpur_block', 'minecraft:purpur_pillar[axis=y]')
    b.put(C, max(y for (x, y, z) in b.b) + 1, C, st('end_rod', facing='up'))
    for y in (5, 11): b.put(C, y, C - 1, st('lantern', hanging='true'))
    b.put(C + 1, 19, C, st('lantern', hanging='true')); b.put(C - 1, 19, C, st('lantern', hanging='true'))
    b.finish()
    return b


BUILDINGS = {'settlers_cottage': cottage, 'family_house': family_house, 'storage_barn': storage_barn, 'greenhouse': greenhouse,
             'artificers_workshop': workshop, 'watchtower': watchtower, 'blacksmiths_workshop': blacksmiths_workshop, 'mill_house': mill_house,
             'stone_bridge': stone_bridge, 'farm_plot': farm_plot, 'dock': dock,
             'wizards_tower': wizards_tower, 'great_hall': great_hall, 'castle_keep': castle_keep, 'hilltop_chapel': hilltop_chapel,
             'clock_tower': clock_tower, 'nether_outpost': nether_outpost, 'end_watch': end_watch}

def preview(name, b, out):
    """Two views (front-east and back-west), each as large as fits, with the size and the main materials."""
    from PIL import Image, ImageDraw, ImageChops
    xs, ys, zs = zip(*b.b); size = (max(xs) - min(xs) + 1, max(ys) - min(ys) + 1, max(zs) - min(zs) + 1)
    W, H = 760, 700
    def fit(yaw):
        sc = 60
        while sc > 8:
            im = b.render(scale=sc, size=(W, H), yaw=yaw)
            box = ImageChops.difference(im, Image.new('RGB', im.size, (139, 139, 139))).getbbox()
            if box and box[0] > 10 and box[1] > 10 and box[2] < W - 10 and box[3] < H - 10: return im
            sc -= 3
        return im
    im = Image.new('RGB', (W * 2, H + 44), (139, 139, 139)); im.paste(fit(35), (0, 44)); im.paste(fit(215), (W, 44))
    d = ImageDraw.Draw(im); m = b.materials()
    d.text((10, 8), f"{name.replace('_', ' ').title()}  {size[0]} x {size[2]}, {size[1]} high   {sum(m.values())} blocks", fill=(0, 0, 0))
    d.text((10, 24), ', '.join(f'{v} {k.replace("_", " ")}' for k, v in m.most_common(10)), fill=(30, 30, 30))
    im.save(out)

if __name__ == '__main__':
    import sys
    for name in (sys.argv[1:] or BUILDINGS):
        preview(name, BUILDINGS[name](), f'/tmp/bp_{name}.png')
