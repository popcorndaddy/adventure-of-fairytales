"""The ready-made Blueprints, built block by block (docs/superpowers/specs/2026-12-24-industry-blueprints.md).
Studied first from the pack's own villages (Towns and Towers, ChoiceTheorem's Overhauled Village, Moog's Voyager Structures):
stone footings of mixed stone, timber frames with posts that stand proud of the wall, plaster or plank infill, shuttered
windows with sills and window boxes, deep roofs with thick eaves, stone chimneys, and lanterns at the door.
Fronts face north (z = 0), so the preview, seen from the north-east, shows the front and the east side.
Every building: a door you can use, windows, a roof that keeps rain out, lit inside so nothing spawns, and room for its job.
Interiors keep only building blocks and lights; beds, chests and decorations are left for the player.
"""
from build import B, st, ridge, window, planter, eaves, chimney, lamp_post, gable_trim, gable_frame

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


BUILDINGS = {'settlers_cottage': cottage, 'family_house': family_house, 'storage_barn': storage_barn, 'greenhouse': greenhouse}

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
