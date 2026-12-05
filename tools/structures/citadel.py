"""Castle cities. Each one is a whole walled town around a raised citadel:

  * the citadel: a plateau behind a tall retaining curtain wall ringed with spired towers you can climb, reached by a
    monumental stair and a giant arched gate; inside, the palace hall, a soaring stacked donjon and a palace garden;
  * a wide tree-lined promenade round the citadel's foot, broad avenues out to four gatehouses, a ring road, lanes;
  * open plazas: the market (tiered fountain, coloured stalls), the cathedral square, the inn yard, the drill yard;
  * townhouses set along every street with room between them and gardens behind - shops with their trades below,
    homes above - plus the inn, smithies, stables and barracks;
  * a walkable town wall with towers and gatehouses; beyond it wheat fields, farmhouses, windmills and pastures.

Everything is driven by a theme, so each city has its own stone, roofs, plaster colours, furniture and character."""
import math, numpy as np
from scipy.ndimage import distance_transform_edt
from blocks import ID, mod
from castlekit2 import Castle2
import buildings as bd
import townhouse as th
from townhouse import V

CARD = {'south': (0, 1), 'north': (0, -1), 'east': (1, 0), 'west': (-1, 0)}


def theme(**k):
    base = dict(
        size=224, plateau_r=34, plateau_h=11, wall_r=92, wall_h=12, towers=16,
        castle_mat={'wall': ['sb'] * 7 + ['sb_c', 'stone_b', 'andp'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank_do'},
        spire_roof='roof_blue', flags=('flag_red', 'flag_yellow'), hall_roof='roof_blue', pal='royal',
        plaster=['minecraft:white_terracotta', 'minecraft:calcite', 'minecraft:yellow_terracotta', 'minecraft:light_gray_terracotta'],
        ground=['minecraft:stone_bricks', 'minecraft:cobblestone'], found='stone_b', beam='minecraft:stripped_dark_oak_log',
        floor='plank', window='glass_p', door='minecraft:spruce_door',
        roofs=['minecraft:dark_oak_stairs', 'minecraft:spruce_stairs', 'minecraft:deepslate_tile_stairs'], ridge='minecraft:dark_oak_slab',
        pave=['minecraft:stone_bricks', 'minecraft:cobblestone', 'minecraft:andesite', 'minecraft:polished_andesite', 'minecraft:cracked_stone_bricks', 'minecraft:gravel'],
        pave_main=['minecraft:polished_andesite', 'minecraft:stone_bricks', 'minecraft:smooth_stone', 'minecraft:stone_bricks'],
        awnings=['red', 'blue', 'yellow', 'green', 'white', 'orange'],
        church='minecraft:stone_bricks', church_trim='minecraft:chiseled_stone_bricks', church_stairs='minecraft:stone_brick_stairs',
        church_roof='minecraft:deepslate_tile_stairs', church_roof_full='minecraft:deepslate_tiles', stained='minecraft:light_blue_stained_glass_pane',
        tree_log='minecraft:oak_log', tree_leaves='minecraft:oak_leaves', lamp_post='minecraft:dark_oak_fence',
        fountain_rim='minecraft:polished_andesite', fountain_body='minecraft:stone_bricks', fountain_crown='minecraft:gold_block',
        shops=['bakery', 'butcher', 'smith', 'tailor', 'apothecary', 'scribe', 'grocer', 'florist', 'jeweler', 'cartographer', 'mason', 'fletcher', 'tanner', 'armorer', 'toolsmith'],
        home_share=.45, ruin=0.0, moat=False, field_crops=['crop', 'minecraft:carrots', 'minecraft:potatoes', 'crop', 'minecraft:beetroots'],
        knights=(3, 6), guards=18, cats=6, kids=8, golems=2,
    )
    base.update(k)
    def reg(v):
        if isinstance(v, str) and ':' in v and not v.startswith(('vill:', 'kid:')): return V(v)
        if isinstance(v, list): return [reg(x) for x in v]
        if isinstance(v, dict): return {a: reg(b) for a, b in v.items()}
        return v
    base = {a: reg(b) for a, b in base.items()}
    base['ff'] = bd.PALETTES[base['pal']]
    return base


THEMES = {
    # the royal capital: white citadel, blue spires, colourful plaster town, cathedral, the biggest of them all
    'kingsreach': theme(size=232, plateau_r=36, plateau_h=12, wall_r=96, towers=18, pal='royal',
                        castle_mat={'wall': ['calcite'] * 5 + ['qz_b', 'qz_b', 'sb'], 'trim': 'qz_p', 'roof': 'roof_blue', 'floor': 'plank_bi'},
                        spire_roof='roof_blue', hall_roof='roof_blue', flags=('flag_blue', 'flag_yellow'),
                        plaster=['minecraft:white_terracotta', 'minecraft:yellow_terracotta', 'minecraft:light_blue_terracotta', 'minecraft:calcite', 'minecraft:pink_terracotta', 'minecraft:white_terracotta'],
                        roofs=['minecraft:dark_oak_stairs', 'minecraft:deepslate_tile_stairs', 'minecraft:spruce_stairs', 'minecraft:brick_stairs'],
                        church='minecraft:calcite', church_trim='minecraft:quartz_pillar', church_stairs='minecraft:quartz_stairs', stained='minecraft:light_blue_stained_glass_pane'),
    # the spire city on its lake: pale stone, terracotta roofs, a moat round the citadel, many needle towers
    'highspire': theme(size=224, plateau_r=34, plateau_h=12, wall_r=90, pal='royal', moat=True,
                       castle_mat={'wall': ['minecraft:smooth_sandstone'] * 2 + ['sb'] * 4 + ['minecraft:polished_diorite'], 'trim': 'minecraft:cut_sandstone', 'roof': 'roof_orange', 'floor': 'plank'},
                       spire_roof='roof_orange', hall_roof='roof_orange', flags=('flag_yellow', 'flag_red'),
                       plaster=['minecraft:white_terracotta', 'minecraft:smooth_sandstone', 'minecraft:orange_terracotta', 'minecraft:calcite', 'minecraft:yellow_terracotta'],
                       roofs=['minecraft:brick_stairs', 'minecraft:granite_stairs', 'minecraft:mangrove_stairs', 'minecraft:brick_stairs'], ridge='minecraft:brick_slab',
                       beam='minecraft:stripped_spruce_log', church='minecraft:smooth_sandstone', church_trim='minecraft:cut_sandstone',
                       church_stairs='minecraft:sandstone_stairs', church_roof='minecraft:brick_stairs', church_roof_full='minecraft:bricks', stained='minecraft:orange_stained_glass_pane',
                       awnings=['orange', 'yellow', 'red', 'white', 'light_blue']),
    # the iron mountain fortress-town: dark stone, green copper roofs, forges and barracks
    'ironhold': theme(size=224, plateau_r=34, plateau_h=13, wall_r=90, pal='dunmer',
                      castle_mat={'wall': ['ds_b'] * 4 + ['sb', 'sb', 'ds_cb', 'stone_b'], 'trim': 'ds_c', 'roof': 'sh_green', 'floor': 'plank_do'},
                      spire_roof='sh_green', hall_roof='sh_green', flags=('flag_green', 'flag_black'),
                      plaster=['minecraft:light_gray_terracotta', 'minecraft:cyan_terracotta', 'minecraft:white_terracotta', 'minecraft:gray_terracotta', 'minecraft:mud_bricks'],
                      ground=['minecraft:deepslate_bricks', 'minecraft:cobbled_deepslate', 'minecraft:stone_bricks'],
                      roofs=['minecraft:oxidized_cut_copper_stairs', 'minecraft:deepslate_tile_stairs', 'minecraft:warped_stairs', 'minecraft:deepslate_tile_stairs'],
                      ridge='minecraft:deepslate_tile_slab', beam='minecraft:dark_oak_log',
                      church='minecraft:deepslate_bricks', church_trim='minecraft:chiseled_deepslate', church_stairs='minecraft:deepslate_brick_stairs',
                      church_roof='minecraft:oxidized_cut_copper_stairs', church_roof_full='minecraft:oxidized_cut_copper', stained='minecraft:green_stained_glass_pane',
                      pave=['minecraft:deepslate_bricks', 'minecraft:cobbled_deepslate', 'minecraft:stone_bricks', 'minecraft:andesite', 'minecraft:tuff', 'minecraft:gravel'],
                      shops=['smith', 'armorer', 'toolsmith', 'smith', 'mason', 'fletcher', 'tanner', 'bakery', 'butcher', 'grocer', 'apothecary', 'cartographer', 'tailor'],
                      awnings=['green', 'gray', 'brown', 'cyan'], guards=26, knights=(4, 8)),
    # the gothic black city: blackstone citadel, red roofs, purple glass, soul lanterns
    'grimfang': theme(size=224, plateau_r=34, plateau_h=12, wall_r=90, pal='venthyr',
                      castle_mat={'wall': ['bs_b'] * 6 + ['bs_cb', 'bs_p', 'ds_b'], 'trim': 'bs_g', 'roof': 'roof_red', 'floor': 'plank_do'},
                      spire_roof='roof_red', hall_roof='roof_red', flags=('flag_red', 'flag_black'),
                      plaster=['minecraft:gray_terracotta', 'minecraft:black_terracotta', 'minecraft:red_terracotta', 'minecraft:purple_terracotta', 'minecraft:light_gray_terracotta'],
                      ground=['minecraft:polished_blackstone_bricks', 'minecraft:blackstone', 'minecraft:deepslate_bricks'],
                      roofs=['minecraft:red_nether_brick_stairs', 'minecraft:crimson_stairs', 'minecraft:deepslate_tile_stairs', 'minecraft:blackstone_stairs'],
                      ridge='minecraft:red_nether_brick_slab', beam='minecraft:dark_oak_log', door='minecraft:dark_oak_door',
                      church='minecraft:polished_blackstone_bricks', church_trim='minecraft:chiseled_polished_blackstone', church_stairs='minecraft:polished_blackstone_brick_stairs',
                      church_roof='minecraft:deepslate_tile_stairs', church_roof_full='minecraft:deepslate_tiles', stained='minecraft:purple_stained_glass_pane',
                      pave=['minecraft:polished_blackstone_bricks', 'minecraft:blackstone', 'minecraft:cobbled_deepslate', 'minecraft:deepslate_tiles', 'minecraft:gravel'],
                      pave_main=['minecraft:polished_blackstone_bricks', 'minecraft:deepslate_tiles', 'minecraft:polished_blackstone'],
                      tree_log='minecraft:dark_oak_log', tree_leaves='minecraft:dark_oak_leaves', fountain_body='minecraft:polished_blackstone_bricks',
                      fountain_rim='minecraft:polished_blackstone', fountain_crown='minecraft:crying_obsidian', marble=False,
                      awnings=['purple', 'red', 'black', 'gray']),
    # the nordic forest town: dark timber, mossy stone, spruce roofs, mead hall, lots of trees
    'hollowmere': theme(size=208, plateau_r=30, plateau_h=10, wall_r=84, towers=14, pal='nordic',
                        castle_mat={'wall': ['sb', 'sb', 'msb', 'msb', 'sb_c', 'stone', 'stone_b'], 'trim': 'sb_ch', 'roof': 'roof_slate', 'floor': 'plank'},
                        spire_roof='roof_slate', hall_roof='roof_brown', flags=('flag_red', 'flag_blue'),
                        plaster=['minecraft:stripped_spruce_log', 'minecraft:spruce_planks', 'minecraft:white_terracotta', 'minecraft:stripped_birch_log', 'minecraft:mud_bricks'],
                        ground=['minecraft:mossy_cobblestone', 'minecraft:cobblestone', 'minecraft:mossy_stone_bricks'],
                        roofs=['minecraft:spruce_stairs', 'minecraft:dark_oak_stairs', 'minecraft:spruce_stairs'], ridge='minecraft:spruce_slab',
                        beam='minecraft:dark_oak_log', floor='plank', door='minecraft:spruce_door',
                        church='minecraft:mossy_stone_bricks', church_trim='minecraft:spruce_log', church_stairs='minecraft:mossy_stone_brick_stairs',
                        church_roof='minecraft:spruce_stairs', church_roof_full='minecraft:spruce_planks', stained='minecraft:yellow_stained_glass_pane',
                        tree_log='minecraft:spruce_log', tree_leaves='minecraft:spruce_leaves', marble=False,
                        pave=['minecraft:mossy_cobblestone', 'minecraft:cobblestone', 'minecraft:gravel', 'minecraft:coarse_dirt', 'minecraft:dirt_path', 'minecraft:mossy_stone_bricks'],
                        pave_main=['minecraft:cobblestone', 'minecraft:mossy_stone_bricks', 'minecraft:stone_bricks'],
                        awnings=['brown', 'red', 'green', 'white']),
    # the fallen city: an overgrown ruin, roofs caved in, vines and cobwebs, no living soul but the dead
    'thornwatch': theme(size=208, plateau_r=30, plateau_h=10, wall_r=84, towers=14, pal='bone', ruin=.45,
                        castle_mat={'wall': ['msb', 'msb', 'sb', 'minecraft:cracked_stone_bricks', 'cobble_m', 'stone'], 'trim': 'sb_ch', 'roof': 'roof_moss', 'floor': 'plank'},
                        spire_roof='roof_moss', hall_roof='roof_moss', flags=(None, None),
                        plaster=['minecraft:mossy_cobblestone', 'minecraft:cracked_stone_bricks', 'minecraft:mud_bricks', 'minecraft:stripped_dark_oak_log'],
                        ground=['minecraft:mossy_cobblestone', 'minecraft:mossy_stone_bricks', 'minecraft:cracked_stone_bricks'],
                        roofs=['minecraft:mossy_cobblestone_stairs', 'minecraft:dark_oak_stairs'], ridge='minecraft:mossy_cobblestone_slab',
                        pave=['minecraft:mossy_cobblestone', 'minecraft:gravel', 'minecraft:coarse_dirt', 'minecraft:moss_block', 'minecraft:cracked_stone_bricks', 'minecraft:grass_block'],
                        pave_main=['minecraft:mossy_stone_bricks', 'minecraft:cracked_stone_bricks', 'minecraft:mossy_cobblestone'],
                        church='minecraft:mossy_stone_bricks', church_trim='minecraft:cracked_stone_bricks', church_stairs='minecraft:mossy_stone_brick_stairs',
                        church_roof='minecraft:mossy_cobblestone_stairs', church_roof_full='minecraft:mossy_cobblestone', marble=False,
                        tree_log='minecraft:dark_oak_log', tree_leaves='minecraft:dark_oak_leaves', awnings=[],
                        guards=0, cats=0, kids=0, golems=0, knights=(0, 0)),
}


class City(Castle2):
    pass


def build(name, seed=None):
    T = THEMES[name]
    S = T['size']; C = S // 2
    seed = seed if seed is not None else sum(map(ord, name))
    w = City(S, 130, S, seed, mat=T['castle_mat']); r = w.rnd
    w.pal = T['pal']; w.ruin = 0.0
    GY = w.GY
    w.hillinfo = (C, C, S * .72); w.center = (C, C)
    Rp, P, Rw = T['plateau_r'], T['plateau_h'], T['wall_r']
    occ = np.zeros((S, S), np.int8)          # 0 open, 1 street, 2 building, 3 plaza, 4 wall/tower, 5 field, 6 garden
    # ---------------------------------------------------------------- ground: town level everywhere, the citadel plateau
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - C, z - C)
            h = GY + (P if d <= Rp else 0)
            for y in range(0, h): w.put(x, y, z, 'dirt')
            w.put(x, h, z, 'grass')
            w.gh[(x, z)] = h + 1
            if d <= Rp + 1: occ[x, z] = 4
    if T['moat']:
        for x in range(S):
            for z in range(S):
                d = math.hypot(x - C, z - C)
                if Rp + 2 < d < Rp + 8 and not (abs(x - C) <= 6 and z > C):
                    for y in range(GY - 3, GY + 1): w.put(x, y, z, 'water')
                    w.put(x, GY - 4, z, 'minecraft:gravel' and V('minecraft:gravel')); occ[x, z] = 4
    # ---------------------------------------------------------------- streets
    def pave(x, z, main=False, kind=1):
        if not (0 <= x < S and 0 <= z < S) or occ[x, z] == 4: return
        y = w.gh[(x, z)] - 1
        w.put(x, y, z, V(r.choice(T['pave_main'] if main else T['pave'])))
        occ[x, z] = kind
    prom0, prom1 = Rp + 2, Rp + 10                                         # the promenade round the citadel
    if T['moat']: prom0, prom1 = Rp + 8, Rp + 15
    ring1 = (Rp + Rw) / 2 + 2                                              # the ring road
    lane_w0 = Rw - 9                                                       # the lane inside the town wall
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - C, z - C)
            if prom0 <= d <= prom1: pave(x, z, main=True)
            elif abs(d - ring1) <= 2.5: pave(x, z)
            elif lane_w0 <= d <= lane_w0 + 4: pave(x, z)
    for face, (dx, dz) in CARD.items():                                     # avenues to the four gates, the south one widest
        half = 4 if face == 'south' else 3
        for k in range(int(prom0) - 1, Rw + 14):
            for b in range(-half, half + 1):
                x, z = (C + dx * k + (b if dz else 0), C + dz * k + (b if dx else 0))
                if math.hypot(x - C, z - C) > Rw + 3 and not (0 < x < S - 1 and 0 < z < S - 1): continue
                pave(x, z, main=True)
    for a in (math.pi / 4, 3 * math.pi / 4, 5 * math.pi / 4, 7 * math.pi / 4):   # diagonal lanes
        for k in np.arange(prom1, lane_w0 + 3, .5):
            for b in (-1.5, -.5, .5, 1.5):
                x = int(round(C + math.cos(a) * k - math.sin(a) * b)); z = int(round(C + math.sin(a) * k + math.cos(a) * b))
                pave(x, z)
    # ---------------------------------------------------------------- plazas
    plazas = {}
    def plaza(cx, cz, hw, hd, name, main=True):
        for x in range(int(cx - hw), int(cx + hw) + 1):
            for z in range(int(cz - hd), int(cz + hd) + 1):
                if 0 <= x < S and 0 <= z < S and occ[x, z] != 4:
                    w.put(x, w.gh[(x, z)] - 1, z, V(r.choice(T['pave_main'] if (x + z) % 5 else T['pave']))); occ[x, z] = 3
        plazas[name] = (int(cx), int(cz), hw, hd)
    mr = int(ring1)
    plaza(C, C + mr, 17, 12, 'market')                                       # on the main avenue at the ring road
    plaza(C + mr + 2, C, 13, 12, 'cathedral')
    plaza(C - mr, C, 14, 12, 'inn')
    plaza(C, C - mr, 16, 11, 'drill')
    # ---------------------------------------------------------------- the town wall, its towers and four gatehouses
    walls = []
    nt = T['towers']
    pts = [(C + math.cos(a) * Rw, C + math.sin(a) * Rw) for a in np.linspace(0, 2 * math.pi, nt * 2 + 1)]
    wall_top = GY + T['wall_h']
    for i in range(nt * 2):
        w.wall(pts[i], pts[i + 1], T['wall_h'], th=4, y0=GY)
    for x in range(S):
        for z in range(S):
            if abs(math.hypot(x - C, z - C) - Rw) <= 3: occ[x, z] = 4
    gate_ang = {'east': 0, 'south': math.pi / 2, 'west': math.pi, 'north': 3 * math.pi / 2}
    tower_pts = []
    for i in range(nt):
        a = (i + .5) / nt * 2 * math.pi
        if any(abs(((a - g + math.pi) % (2 * math.pi)) - math.pi) < .22 for g in gate_ang.values()): continue
        tx, tz = C + math.cos(a) * Rw, C + math.sin(a) * Rw
        w.spire(tx, tz, 4.2, T['wall_h'] + 9, roof=T['spire_roof'], flag=T['flags'][i % 2], base=GY)
        tower_pts.append((tx, tz, a))
    for face, a in gate_ang.items():
        gx, gz = int(round(C + math.cos(a) * Rw)), int(round(C + math.sin(a) * Rw))
        w.grand_gate(gx, gz, face, w=4, H=12, roof=T['spire_roof'], flag=T['flags'][0])
    # doorways from the wall-walk into every tower, and a floor at wall-walk height inside
    def tower_door(tx, tz, R, walk_y, a):
        for x in range(int(tx - R - 1), int(tx + R + 2)):
            for z in range(int(tz - R - 1), int(tz + R + 2)):
                if math.hypot(x - tx, z - tz) < R - .9: w.put(x, walk_y - 1, z, w.M('floor'))
        for sgn in (-1, 1):                                                 # along the wall, both ways
            ux, uz = -math.sin(a) * sgn, math.cos(a) * sgn
            for k in np.arange(R - 1.5, R + 1.0, .5):
                px, pz = tx + ux * k, tz + uz * k
                w.put(px, walk_y, pz, 'airx'); w.put(px, walk_y + 1, pz, 'airx')
    for (tx, tz, a) in tower_pts: tower_door(tx, tz, 4.2, wall_top + 1, a)
    # broad stairs up the inside face of the wall beside every gate
    def wall_stair(a0, sgn, base_y, top_y, R_in):
        """Climb along the inner face of a ring wall from angle a0, going round by sgn, from base_y to top_y."""
        y = base_y; ang = a0
        dang = 1.0 / R_in
        while y < top_y:
            for b in (0, 1, 2):
                rr = R_in - b
                x, z = C + math.cos(ang) * rr, C + math.sin(ang) * rr
                for yy in range(base_y - 1, y): w.put(x, yy, z, w.M())
                tx_, tz_ = -math.sin(ang) * sgn, math.cos(ang) * sgn
                w.put(x, y, z, 'stairs_sb')
                face = 'east' if abs(tx_) > abs(tz_) and tx_ > 0 else 'west' if abs(tx_) > abs(tz_) else 'south' if tz_ > 0 else 'north'
                w.mark(x, y, z, face)
                for yy in range(y + 1, y + 4):
                    if w.get(x, yy, z) not in (0, ID['airx']) and yy > base_y + 1: pass
                    w.put(x, yy, z, 'airx')
                occ[int(round(x)), int(round(z))] = 4
            y += 1; ang += dang * sgn
    for face, a in gate_ang.items():
        for sgn in (-1, 1):
            wall_stair(a + sgn * 12.0 / Rw, sgn, GY + 1, wall_top + 1, Rw - 2.5)
    # ---------------------------------------------------------------- the citadel
    top_y = GY + P + 1                                                     # people stand at top_y on the plateau
    cmat_walk_h = P + 7
    np_ = 10
    cpts = [(C + math.cos(a) * Rp, C + math.sin(a) * Rp) for a in np.linspace(0, 2 * math.pi, np_ * 2 + 1)]
    for i in range(np_ * 2): w.wall(cpts[i], cpts[i + 1], cmat_walk_h, th=4, y0=GY)
    citadel_towers = []
    for i in range(np_):
        a = (i + .5) / np_ * 2 * math.pi
        if abs(((a - math.pi / 2 + math.pi) % (2 * math.pi)) - math.pi) < .3: continue
        tx, tz = C + math.cos(a) * Rp, C + math.sin(a) * Rp
        w.spire(tx, tz, 5.0, cmat_walk_h + 12 - P, roof=T['spire_roof'], flag=T['flags'][i % 2], base=GY + P)
        citadel_towers.append((tx, tz, a))
    for (tx, tz, a) in citadel_towers: tower_door(tx, tz, 5.0, GY + cmat_walk_h + 1, a)
    # the monumental stair from the promenade up to the citadel gate (south), and the gate itself
    gz = C + Rp
    sy = GY + 1
    for k in range(0, P + 1):
        z = gz + 3 + (P - k) + (2 if T['moat'] else 0)
        for z2 in (z,):
            for b in range(-6, 7):
                x = C + b
                for yy in range(GY - 1, sy + k): w.put(x, yy, z2, w.M())
                if abs(b) == 6:
                    w.put(x, sy + k, z2, w.M('trim'))
                    if k % 3 == 0: w.put(x, sy + k + 1, z2, 'lantern')
                else:
                    w.put(x, sy + k, z2, 'stairs_sb'); w.mark(x, sy + k, z2, 'north')
                for yy in range(sy + k + 1, sy + k + 6):
                    if abs(b) < 6: w.put(x, yy, z2, 'airx')
                occ[x, z2] = 4
    for z in range(gz - 2, gz + 4):                                         # the landing before the gate
        for b in range(-6, 7):
            for yy in range(GY - 1, top_y - 1): w.put(C + b, yy, z, w.M())
            w.put(C + b, top_y - 1, z, V(r.choice(T['pave_main'])))
            w.gh[(C + b, z)] = top_y
            for yy in range(top_y, top_y + 4): w.put(C + b, yy, z, 'airx')
    w.gh[(C, gz)] = top_y
    w.grand_gate(C, gz, 'south', w=4, H=13, roof=T['spire_roof'], flag=T['flags'][1])
    # stairs from the citadel yard up to its wall-walk, beside the gate
    for sgn in (-1, 1): wall_stair(math.pi / 2 + sgn * 14.0 / Rp, sgn, top_y, GY + cmat_walk_h + 1, Rp - 2.5)
    # the palace: a great hall across the back, the donjon rising from its middle, side spires
    hx0, hx1 = C - 19, C + 19; hz0, hz1 = C - Rp + 9, C - Rp + 25
    for x in range(hx0 - 2, hx1 + 3):
        for z in range(hz0 - 2, hz1 + 3): w.gh[(x, z)] = top_y
    y0, htop = w.hall(hx0, hz0, hx1, hz1, stone=2, timber=1, roof=T['hall_roof'], fh=6, base=top_y - 1, table='keep')
    dx0, dz0 = C - 8, hz0 - 6
    dtop = w.square_tower(dx0, dz0, dx0 + 16, dz0 + 12, 46, roof=None, base=top_y - 1)
    # the donjon's upper stage: a narrower tower set back, then a tall crown spire with four corner turrets
    utop = w.square_tower(dx0 + 3, dz0 + 2, dx0 + 13, dz0 + 10, 16, roof=T['spire_roof'], base=dtop)
    for (sx, sz) in ((dx0, dz0), (dx0 + 16, dz0), (dx0, dz0 + 12), (dx0 + 16, dz0 + 12)):
        w.spire(sx, sz, 2.4, 8, roof=T['spire_roof'], flag=T['flags'][0], base=dtop)
    for (sx, sz) in ((hx0 - 1, hz1 + 1), (hx1 + 1, hz1 + 1)):
        w.spire(sx, sz, 4.0, 30, roof=T['spire_roof'], flag=T['flags'][1], base=top_y - 1)
    # a grand staircase up the donjon's inside (the square tower only has a ladder): stairs round the walls
    for lvl in range(0, 46 - 7, 7):
        fy = top_y - 1 + lvl
        run = [(dx0 + 1 + k, dz0 + 11) for k in range(7)]
        for k, (x, z) in enumerate(run):
            w.put(x, fy + 1 + k, z, 'stairs_sb'); w.mark(x, fy + 1 + k, z, 'east')
            for yy in range(fy + 2 + k, fy + 5 + k): w.put(x, yy, z, 'airx')
        w.put(dx0 + 8, fy + 7, dz0 + 11, w.M('floor'))
    for x in range(dx0 + 1, dx0 + 16):                                     # a doorway from the hall into the donjon
        pass
    for yy in (top_y, top_y + 1, top_y + 2):
        for xx in (C - 1, C, C + 1): w.put(xx, yy, dz0 + 12, 'airx'); w.put(xx, yy, hz0, 'airx')
    # the palace garden: hedged beds, trees, benches and a fountain on the axis from the gate to the hall
    th.fountain(w, C, top_y - 1, C + 6, T, R=4)
    for x in range(C - Rp + 6, C + Rp - 5):
        for z in range(hz1 + 3, gz - 3):
            d = math.hypot(x - C, z - C)
            if d > Rp - 5: continue
            if abs(x - C) <= 2 or abs(z - (C + 6)) <= 6 and abs(x - C) <= 6:
                if w.get(x, top_y - 1, z) == ID['grass']: w.put(x, top_y - 1, z, V(r.choice(T['pave_main'])))
                continue
            if (x - C) % 9 == 0 and (z - C) % 7 == 0 and w.get(x, top_y, z) in (0, ID['airx']): th.tree(w, x, top_y, z, T, r)
            elif abs(x - C) in (4, 5) or (z - C) % 7 == 3:
                if w.get(x, top_y, z) in (0, ID['airx']) and w.get(x, top_y - 1, z) == ID['grass']:
                    w.put(x, top_y, z, V('minecraft:oak_leaves' if T['pal'] != 'venthyr' else 'minecraft:dark_oak_leaves')); w.mark(x, top_y, z, {'persistent': 'true', 'distance': '1', 'waterlogged': 'false'})
            elif w.get(x, top_y, z) in (0, ID['airx']) and r.random() < .35:
                w.put(x, top_y, z, r.choice(['flower_r', 'flower_y', 'flower_w', 'flower_p', 'tall_grass']))
    for (bx, bz) in ((C - 3, C + 14), (C + 3, C + 14), (C - 3, C - 2), (C + 3, C - 2)):
        if w.get(bx, top_y, bz) in (0, ID['airx']): w.put(bx, top_y, bz, 'bench')
    w.garrison += [(C - 2, top_y, gz - 4), (C + 2, top_y, gz - 4), (C, top_y, hz1 + 3)]
    # ---------------------------------------------------------------- the cathedral and the great buildings on their squares
    def nearest_street_face(x0, z0, fw, fd):
        cx_, cz_ = x0 + fw / 2, z0 + fd / 2
        best = None
        for (dx, dz), face in (((0, 1), 'south'), ((0, -1), 'north'), ((1, 0), 'east'), ((-1, 0), 'west')):
            for k in range(1, 30):
                x, z = int(cx_ + dx * k), int(cz_ + dz * k)
                if not (0 <= x < S and 0 <= z < S): break
                if occ[x, z] in (1, 3):
                    if best is None or k < best[0]: best = (k, face)
                    break
        return best[1] if best else 'south'

    def claim(x0, z0, fw, fd, val=2, m=0):
        occ[max(0, x0 - m):x0 + fw + m, max(0, z0 - m):z0 + fd + m] = val

    def free(x0, z0, fw, fd, m=1):
        if x0 - m < 2 or z0 - m < 2 or x0 + fw + m > S - 2 or z0 + fd + m > S - 2: return False
        if occ[x0:x0 + fw, z0:z0 + fd].any(): return False
        ring = occ[x0 - m:x0 + fw + m, z0 - m:z0 + fd + m]
        return not (np.isin(ring, (2, 4, 5))).any()

    def level(x0, z0, fw, fd, y):
        for x in range(x0 - 1, x0 + fw + 1):
            for z in range(z0 - 1, z0 + fd + 1):
                if occ[x, z] in (1, 3): continue
                w.put(x, y, z, 'grass' if (x < x0 or z < z0 or x >= x0 + fw or z >= z0 + fd) else T['found'])

    px, pz, hw, hd = plazas['cathedral']
    cx0 = int(C + ring1 + 3); cz1 = pz - hd - 1
    f, (tx, tz) = th.cathedral(w, cx0, cz1 - 33, GY, 'south', T, r)       # on the north side of its square, facing it
    claim(cx0 - 2, cz1 - 34, 21, 35)
    w.spire(cx0 - 4, cz1 - 3, 4.0, 32, roof=T['spire_roof'], flag=T['flags'][0], base=GY)     # the bell tower at its front corner
    claim(cx0 - 9, cz1 - 9, 10, 10)
    # the inn on its yard (a tavern), with the stable beside it
    px, pz, hw, hd = plazas['inn']
    bd.tavern(w, px - hw - 11, pz - 5, GY, 'east', T['ff']); claim(px - hw - 12, pz - 6, 13, 13)
    bd.stable(w, px - 6, pz - hd - 8, GY, 'south', T['ff']) if 'stable' in bd.BUILDINGS else None; claim(px - 7, pz - hd - 9, 15, 9)
    th.fountain(w, px, GY, pz, T, R=3)
    # the drill yard: barracks, smithy, training ground
    px, pz, hw, hd = plazas['drill']
    bd.barracks(w, px - 15, pz - hd - 8, GY, 'south', T['ff']); claim(px - 16, pz - hd - 9, 13, 10)
    bd.smithy(w, px + 4, pz - hd - 8, GY, 'south', T['ff']); claim(px + 3, pz - hd - 9, 11, 10)
    bd.training_yard(w, px - 4, pz - 3, GY)
    # the market: the big fountain in the middle, coloured stalls round it, a well, crates and carts
    px, pz, hw, hd = plazas['market']
    th.fountain(w, px, GY, pz, T, R=5)
    k = 0
    for (sx, sz, face) in ((px - 14, pz - 9, 'south'), (px - 7, pz - 9, 'south'), (px + 3, pz - 9, 'south'), (px + 10, pz - 9, 'south'),
                           (px - 14, pz + 7, 'north'), (px - 7, pz + 7, 'north'), (px + 3, pz + 7, 'north'), (px + 10, pz + 7, 'north')):
        if not T['awnings']: break
        col = T['awnings'][k % len(T['awnings'])]; k += 1
        goods = r.choice([('farmersdelight:carrot_crate', 'farmersdelight:potato_crate'), ('farmersdelight:cabbage_crate', 'farmersdelight:tomato_crate'),
                          ('farmersdelight:onion_crate', 'farmersdelight:beetroot_crate'), ('minecraft:melon', 'minecraft:pumpkin')])
        bd.market_stall(w, sx, sz, GY, face, T['ff'], color=col, goods=goods, job=r.choice(['loom', 'composter', 'smoker', 'cartography', 'fletching']))
    for (lx, lz) in ((px - 16, pz), (px + 16, pz), (px, pz - 11), (px, pz + 11)): th.lamp(w, lx, GY + 1, lz, T)
    # ---------------------------------------------------------------- townhouses along every street
    dist, idx = distance_transform_edt(~np.isin(occ, (1, 3)), return_indices=True)
    town = lambda x, z: prom1 + .5 < math.hypot(x - C, z - C) < lane_w0 - .5
    cand = [(x, z) for x in range(4, S - 4) for z in range(4, S - 4) if town(x, z) and 1.0 <= dist[x, z] <= 2.5 and occ[x, z] == 0]
    r.shuffle(cand)
    cand.sort(key=lambda q: dist[q])
    shops = list(T['shops']); r.shuffle(shops)
    houses = 0; si = 0; dbg = {'fail': 0}
    for (x, z) in cand:
        if occ[x, z]: continue
        sx, sz = idx[0][x, z], idx[1][x, z]
        ddx, ddz = sx - x, sz - z
        face = ('east' if ddx > 0 else 'west') if abs(ddx) >= abs(ddz) else ('south' if ddz > 0 else 'north')
        placed_ok = None
        for (Wd, Dp, sb) in [(q[0], q[1], b) for q in sorted([(r.choice([7, 8, 9, 9, 11]), r.choice([8, 9, 10])), (7, 8), (7, 7), (6, 7)], key=lambda q: -q[0] * q[1]) for b in (0, 1, 2)]:
            fw, fd = (Wd, Dp) if face in ('south', 'north') else (Dp, Wd)
            fx, fz = CARD[face]
            if face == 'south': x0, z0 = x - fw // 2, z - fd + 1 - sb
            elif face == 'north': x0, z0 = x - fw // 2, z + sb
            elif face == 'east': x0, z0 = x - fd + 1 - sb, z - fw // 2
            else: x0, z0 = x + sb, z - fw // 2
            if not all(town(a, b) for a, b in ((x0, z0), (x0 + fw, z0), (x0, z0 + fd), (x0 + fw, z0 + fd))): continue
            if not free(x0, z0, fw, fd, m=2): continue
            placed_ok = (Wd, Dp, fw, fd, fx, fz, x0, z0); break
        if not placed_ok:
            dbg['fail'] += 1; continue
        Wd, Dp, fw, fd, fx, fz, x0, z0 = placed_ok
        floors = r.choice([2, 2, 3, 3, 2]) if T['ruin'] < .3 else r.choice([1, 2])
        shop = shops[si % len(shops)] if r.random() > T['home_share'] else None
        if shop: si += 1
        level(x0, z0, fw, fd, GY)
        th.townhouse(w, x0, z0, GY, face, T, Wd, Dp, floors, shop, r)
        claim(x0, z0, fw, fd, 2, m=1); houses += 1
        # a little garden behind: a tree or a vegetable bed and a fence
        bx, bz = x0 + fw // 2 - fx * (fd // 2 + 3), z0 + fd // 2 - fz * (fd // 2 + 3)
        if 0 < bx < S - 1 and 0 < bz < S - 1 and occ[int(bx), int(bz)] == 0 and town(bx, bz):
            if r.random() < .6: th.tree(w, int(bx), GY + 1, int(bz), T, r)
            else:
                for a in (-1, 0, 1):
                    q = (int(bx) + (a if fz else 0), int(bz) + (a if fx else 0))
                    if occ[q] == 0: w.put(q[0], GY, q[1], 'farmland'); w.put(q[0], GY + 1, q[1], V(r.choice(T['field_crops'])))
            occ[int(bx), int(bz)] = 6
    # ---------------------------------------------------------------- the open spaces: trees along the promenade, lamps along the streets, gardens
    for a in np.arange(0, 2 * math.pi, 9.0 / prom1):
        for rr in (prom1 + 1.5,):
            x, z = int(round(C + math.cos(a) * rr)), int(round(C + math.sin(a) * rr))
            if 0 < x < S - 1 and 0 < z < S - 1 and occ[x, z] == 0:
                th.tree(w, x, GY + 1, z, T, r); occ[x, z] = 6
    for a in np.arange(0, 2 * math.pi, 7.0 / prom0):
        x, z = int(round(C + math.cos(a) * (prom0 + .5))), int(round(C + math.sin(a) * (prom0 + .5)))
        if 0 < x < S - 1 and 0 < z < S - 1 and occ[x, z] in (1, 0) and w.get(x, GY + 1, z) in (0, ID['airx']): th.lamp(w, x, GY + 1, z, T)
    for face, (dx, dz) in CARD.items():                                     # lamps along both sides of the avenues
        half = 5 if face == 'south' else 4
        for k in range(int(prom1) + 4, Rw - 6, 8):
            for b in (-half, half):
                x, z = (C + dx * k + (b if dz else 0), C + dz * k + (b if dx else 0))
                if occ[x, z] in (0, 6) and w.get(x, GY + 1, z) in (0, ID['airx']): th.lamp(w, x, GY + 1, z, T)
    for x in range(3, S - 3):                                               # open lots: lawns with flowers and the odd tree
        for z in range(3, S - 3):
            if occ[x, z] == 0 and town(x, z) and w.get(x, GY + 1, z) in (0, ID['airx']):
                q = r.random()
                if q < .012 and occ[x - 2:x + 3, z - 2:z + 3].max() <= 0: th.tree(w, x, GY + 1, z, T, r); occ[x, z] = 6
                elif q < .2: w.put(x, GY + 1, z, r.choice(['tall_grass', 'tall_grass', 'flower_r', 'flower_y', 'flower_w', 'flower_p']))
    # ---------------------------------------------------------------- outside the walls: fields, farmhouses, windmills, pastures
    farms = 0
    for x0 in range(4, S - 18, 17):
        for z0 in range(4, S - 14, 13):
            ok_ = all(math.hypot(a - C, b - C) > Rw + 9 for a, b in ((x0, z0), (x0 + 15, z0), (x0, z0 + 11), (x0 + 15, z0 + 11)))
            if not ok_ or occ[x0:x0 + 16, z0:z0 + 12].any(): continue
            crop = r.choice(T['field_crops'])
            for x in range(x0, x0 + 15):
                for z in range(z0, z0 + 11):
                    if x in (x0, x0 + 14) or z in (z0, z0 + 10):
                        w.put(x, GY, z, 'path'); continue
                    if z == z0 + 5: w.put(x, GY, z, 'water'); continue
                    if T['ruin'] > 0:
                        w.put(x, GY, z, V('minecraft:coarse_dirt') if r.random() < .5 else 'grass')
                        if r.random() < .5: w.put(x, GY + 1, z, 'tall_grass')
                        continue
                    w.put(x, GY, z, 'farmland'); w.put(x, GY + 1, z, V(crop))
                    if crop == 'crop' or 'carrots' in crop or 'potatoes' in crop: w.mark(x, GY + 1, z, {'age': '7'})
            occ[x0:x0 + 15, z0:z0 + 11] = 5; farms += 1
            if farms % 3 == 1:                                              # a scarecrow
                sx, sz = x0 + 7, z0 + 2
                w.put(sx, GY + 1, sz, 'fence'); w.put(sx, GY + 2, sz, 'hay'); w.put(sx, GY + 3, sz, V('minecraft:carved_pumpkin')); w.mark(sx, GY + 3, sz, 'south')
                w.spawns.append((x0 + 3, GY + 1, z0 + 1, 'vill:farmer'))
            if farms % 4 == 2:
                for (hx, hz) in ((x0 + 2, z0 + 3), (x0 + 3, z0 + 3), (x0 + 2, z0 + 4)): w.put(hx, GY + 2, hz, 'hay')
    for (mx, mz) in ((C + Rw + 18, C + Rw // 2 + 8), (C - Rw - 18, C - Rw // 2 - 8)):
        if 6 < mx < S - 6 and 6 < mz < S - 6 and not occ[mx - 4:mx + 5, mz - 4:mz + 5].any():
            w.windmill(mx, mz); occ[mx - 4:mx + 5, mz - 4:mz + 5] = 2
    for (hx, hz, face) in ((C + Rw // 2 + 20, C + Rw + 4, 'north'), (C - Rw // 2 - 26, C + Rw + 4, 'north'), (C + Rw + 6, C - Rw // 2 - 20, 'west')):
        if 3 < hx < S - 10 and 3 < hz < S - 10 and free(hx, hz, 7, 6, m=1):
            bd.cottage(w, hx, hz, GY, face, T['ff'], job='composter', villager='vill:farmer'); claim(hx, hz, 7, 6)
    # pastures with animals near the gates
    for (qx, qz) in ((C + 16, C + Rw + 10), (C - 26, C - Rw - 18)):
        if 3 < qx < S - 14 and 3 < qz < S - 12 and not occ[qx:qx + 11, qz:qz + 8].any():
            for x in range(qx, qx + 11):
                for z in range(qz, qz + 8):
                    if x in (qx, qx + 10) or z in (qz, qz + 7): w.put(x, GY + 1, z, 'fence')
            w.put(qx + 5, GY + 1, qz, V('minecraft:oak_fence_gate')); w.mark(qx + 5, GY + 1, qz, 'north')
            for k_ in range(3): w.spawns.append((qx + 2 + k_ * 3, GY + 1, qz + 3, r.choice(['sheep', 'cow', 'minecraft:pig', 'minecraft:chicken'])))
            occ[qx:qx + 11, qz:qz + 8] = 5
    # ---------------------------------------------------------------- people
    import populate
    if T['guards']: populate.guards(w, T['guards'], gates=[(C - 3, C + Rw - 6), (C + 3, C + Rw - 6), (C - 3, gz + 2), (C + 3, gz + 2), (C + Rw - 6, C), (C - Rw + 6, C), (C, C - Rw + 6)])
    if T['kids'] or T['cats']: populate.town_life(w, C, C, prom1 + 2, lane_w0, kids=T['kids'], cats=T['cats'], golems=T['golems'])
    for _ in range(int(houses * .25)): pass
    from castles import knights
    knights(w, *T['knights'])
    if T['ruin'] > 0: ruinate(w, T, r)
    w.scatter_life(int(S * S * .02))
    w.city_stats = dict(houses=houses, shops=si, farms=farms, cand=len(cand), fail=dbg['fail']); w.occ = occ
    return w


def ruinate(w, T, r):
    """The fallen city: cone roofs gone, every block of the town broken off at a ragged height that changes from place
    to place (lower in the town, higher in the citadel), the people gone, moss, vines and cobwebs everywhere."""
    S = w.X; GY = w.GY; g = w.g; C = S // 2
    w.spawns[:] = [s_ for s_ in w.spawns if not str(s_[3]).startswith(('vill:', 'kid:', 'cat', 'golem', 'sheep', 'cow', 'minecraft:'))]
    cone = ID[T['spire_roof']]
    g[g == cone] = 0
    for flag in ('flag_red', 'flag_blue', 'flag_yellow', 'flag_green', 'flag_black'): g[g == ID[flag]] = 0
    keep_terrain = {ID[k] for k in ('dirt', 'grass', 'path', 'farmland', 'water') if k in ID}
    rnd = np.random.default_rng(11)
    cell = 6
    for cx in range(0, S, cell):
        for cz in range(0, S, cell):
            d = math.hypot(cx - C, cz - C)
            base = 18 if d < T['plateau_r'] + 4 else 7
            cut = GY + base + int(rnd.integers(0, 14 if d < T['plateau_r'] else 9))
            for x in range(cx, min(S, cx + cell)):
                for z in range(cz, min(S, cz + cell)):
                    jag = cut + int(rnd.integers(-1, 2))
                    col = g[x, jag:, z]
                    m = ~np.isin(col, list(keep_terrain))
                    col[m] = 0
    web = V('minecraft:cobweb'); vine = V('minecraft:vine'); moss = V('minecraft:moss_carpet')
    for _ in range(int(S * S * .06)):
        x, z = r.randint(2, S - 3), r.randint(2, S - 3)
        col = np.nonzero(g[x, :, z])[0]
        if not len(col): continue
        y = int(col.max()) + 1
        if math.hypot(x - C, z - C) > T['wall_r'] + 3: continue
        if y < g.shape[1] - 1 and r.random() < .55: w.put(x, y, z, moss)
    for _ in range(int(S * S * .03)):
        x, y, z = r.randint(2, S - 3), r.randint(GY + 1, GY + 20), r.randint(2, S - 3)
        if w.get(x, y, z) in (0, ID['airx']) and w.get(x, y + 1, z) not in (0, ID['airx']): w.put(x, y, z, web)
    for k in range(8): w.spawns.append((C + r.randint(-50, 50), GY + 1, C + r.randint(-50, 50), 'aof_buddies:deserter'))


ALL = {k: (lambda k=k: build(k)) for k in THEMES}
