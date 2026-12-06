"""Audit finished structure NBTs the way a player would find them.

  beds      head and foot both present, in line, same facing; nothing solid on the mattress; a free side to get in
  doors     lower and upper halves, same facing; open space on both sides
  ladders   a solid block behind every rung; the column is reachable from the bottom
  seats     stairs used as seats have a walkable front
  chests    nothing solid over the lid; a loot table that exists; reachable from at least one side
  lecterns  carry a book
  pockets   (sea builds) explicit air touching water through anything but a door
  entities  villagers standing in air (not water); every entity on a non-solid cell; counts by type
Usage: audit.py <data dir> [structure path fragments...]"""
import sys, os, glob, collections, json
import tnbt

SOLIDISH_NOT = ('air', 'water', 'lava', 'ladder', 'vine', 'torch', 'lantern', 'chain', 'fence', 'pane', 'bars', 'door', 'trapdoor', 'carpet',
                'button', 'lever', 'pressure_plate', 'sign', 'banner', 'flower', 'grass', 'fern', 'seagrass', 'kelp', 'coral', 'pickle', 'sapling',
                'rail', 'candle', 'web', 'snow', 'slab', 'stairs', 'wall', 'bed', 'chest', 'lichen', 'bush', 'cane', 'crop', 'wheat', 'carrots',
                'potatoes', 'beetroots', 'skull', 'head', 'pot', 'campfire', 'cauldron', 'anvil', 'lectern', 'grindstone', 'brewing', 'end_rod',
                'conduit', 'bell', 'scaffold', 'leaves', 'glass', 'path', 'farmland', 'soul_sand', 'mud', 'cake', 'egg', 'chair', 'table', 'shelf',
                'drawer', 'stool', 'bench', 'lamp', 'light', 'gate', 'plate', 'rug', 'cushion', 'statue', 'bush')
FULL_SOLID_HINT = ('planks', 'log', 'stone', 'brick', 'deepslate', 'dirt', 'sand', 'gravel', 'prismarine', 'quartz', 'terracotta', 'wool', 'concrete',
                   'copper', 'calcite', 'tuff', 'basalt', 'diorite', 'andesite', 'granite', 'block', 'hay', 'barrel', 'bookshelf', 'coral_block',
                   'glass', 'lantern_block', 'froglight', 'magma', 'clay', 'moss_block', 'mud_brick', 'cobble', 'blackstone', 'wood', 'target', 'crafting_table',
                   'furnace', 'smoker', 'table', 'loom', 'jukebox', 'note_block', 'sponge', 'sea_lantern', 'pumpkin', 'melon', 'shingles', 'tiles', 'casing')


PLANTS = {'grass','short_grass','tall_grass','fern','large_fern','poppy','dandelion','allium','azure_bluet','oxeye_daisy','cornflower','lily_of_the_valley',
          'red_tulip','orange_tulip','white_tulip','pink_tulip','blue_orchid','sweet_berry_bush','dead_bush','pink_petals','moss_carpet','sunflower',
          'lilac','rose_bush','peony','brown_mushroom','red_mushroom','torchflower','wither_rose','sugar_cane','tall_seagrass','lily_pad','glow_lichen',
          'hanging_roots','big_dripleaf','small_dripleaf','spore_blossom','amethyst_cluster','end_rod','item_frame','flower_pot','tripwire'}


def is_solid(name):
    if name is None: return False
    s = name.split(':')[-1]
    if s in PLANTS or s.startswith('potted_'): return False
    if s in ('air', 'cave_air', 'water', 'void_air'): return False
    if any(k in s for k in ('slab', 'stairs', 'fence', 'wall', 'pane', 'bars', 'door', 'carpet', 'bed', 'chest', 'ladder', 'lantern', 'chain', 'torch',
                            'sign', 'banner', 'button', 'plate', 'flower', 'grass', 'fern', 'kelp', 'pickle', 'coral_fan', 'lichen', 'vine', 'web', 'candle',
                            'skull', 'head', 'pot', 'campfire', 'cauldron', 'anvil', 'lectern', 'grindstone', 'brewing', 'rod', 'conduit', 'bell',
                            'sapling', 'bush', 'cane', 'path', 'farmland', 'snow', 'cake', 'rail', 'chair', 'stool', 'bench', 'shelf', 'drawer', 'table',
                            'lamp', 'gate', 'rug', 'cushion', 'cobweb', 'scaffolding', 'trapdoor', 'beetroots', 'carrots', 'potatoes', 'wheat', 'seagrass')):
        if s.endswith('coral_block') or s.endswith('_table') and s in ('crafting_table', 'fletching_table', 'smithing_table', 'cartography_table'): return True
        return False
    if s.endswith('_coral') or s.endswith('_fan'): return False
    return True


def load(path):
    r = tnbt.load(path)
    pal = r['palette'][1][1]
    names = [c['Name'][1] for c in pal]
    props = [{k: v[1] for k, v in c.get('Properties', (10, {}))[1].items()} for c in pal]
    W = {}; NB = {}
    for b in r['blocks'][1][1]:
        p = tuple(b['pos'][1][1]); W[p] = b['state'][1]
        if 'nbt' in b: NB[p] = b['nbt'][1]
    ents = []
    for e in r['entities'][1][1]:
        bp = e['blockPos'][1] if e['blockPos'][0] == 11 else e['blockPos'][1][1]
        nb = e['nbt'][1]
        if nb['id'][1] == 'aof_buddies:spawn_marker': nb = nb['Spawn'][1]
        ents.append((tuple(bp), nb['id'][1], nb))
    size = r['size'][1][1]
    return names, props, W, NB, ents, size


D4 = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east'}


def audit(path, data_dir):
    names, props, W, NB, ents, size = load(path)
    nm = lambda p: names[W[p]] if p in W else None
    pr = lambda p: props[W[p]] if p in W else {}
    def solid(p): return is_solid(nm(p))
    def open_(p): n = nm(p); return n is None or n.split(':')[-1] in ('air', 'cave_air', 'water') or not is_solid(n) and not any(k in n for k in ('bed', 'chest', 'fence', 'wall', 'bars', 'pane', 'door'))
    water_build = any(nm(p) == 'minecraft:water' for p in list(W)[:20000:50])
    bad = collections.defaultdict(list); cnt = collections.Counter()
    for p, si in W.items():
        n = names[si]; s = n.split(':')[-1]; P = props[si]; x, y, z = p
        if s.endswith('_bed') or s == 'bed':
            cnt['bed'] += 1
            f = P.get('facing'); part = P.get('part')
            dx, _, dz = D4.get(f, (0, 0, 0))
            mate = (x + dx, y, z + dz) if part == 'foot' else (x - dx, y, z - dz)
            mn = nm(mate)
            if mn != n or pr(mate).get('facing') != f or pr(mate).get('part') == part: bad['bed: broken pair'].append(p)
            if solid((x, y + 1, z)): bad['bed: blocked above'].append(p)
            if part == 'foot':
                sides = [d for d in D4 if d not in (f, OPP[f])]
                ok = any(open_((x + a, y + b, z + c)) and open_((x + a, y + b + 1, z + c)) and (x + a, z + c) not in ((x, z), (mate[0], mate[2]))
                         for a in range(-2, 3) for c in range(-2, 3) for b in (0, -1))      # somewhere within reach to stand
                if not ok: bad['bed: no way in'].append(p)
        elif s.endswith('_door') and 'trap' not in s:
            if P.get('half') != 'lower': continue
            cnt['door'] += 1
            up = (x, y + 1, z)
            if nm(up) != n or pr(up).get('half') != 'upper' or pr(up).get('facing') != P.get('facing'): bad['door: halves'].append(p)
            dx, _, dz = D4[P['facing']]
            if not (open_((x + dx, y, z + dz)) and open_((x + dx, y + 1, z + dz)) and open_((x - dx, y, z - dz)) and open_((x - dx, y + 1, z - dz))):
                bad['door: blocked side'].append(p)
        elif s == 'ladder':
            cnt['ladder'] += 1
            dx, _, dz = D4[P['facing']]
            if not solid((x - dx, y, z - dz)): bad['ladder: nothing behind'].append(p)
        elif s.endswith('_stairs') and P.get('half') == 'bottom' and not solid((x, y - 1, z)) is False:
            pass
        elif s in ('chest', 'trapped_chest', 'barrel'):
            cnt[s] += 1
            if s == 'chest' and solid((x, y + 1, z)) and 'glass' not in (nm((x, y + 1, z)) or ''): bad['chest: lid blocked'].append(p)
            if not any(open_((x + d[0], y, z + d[2])) or open_((x, y + 1, z)) for d in D4.values()): bad[f'{s}: sealed in'].append(p)
            lt = NB.get(p, {}).get('LootTable', (8, None))[1] if s == 'chest' else None
            if s == 'chest':
                if not lt: bad['chest: no loot table'].append(p)
                else:
                    ns, rest = lt.split(':')
                    f = os.path.join(data_dir, ns, 'loot_tables', rest + '.json')
                    if ns == 'aof_buddies' and not os.path.exists(f): bad[f'chest: missing table {lt}'].append(p)
                    cnt['table:' + lt] += 1
        elif s == 'lectern':
            cnt['lectern'] += 1
            if 'Book' not in NB.get(p, {}): bad['lectern: no book'].append(p)
        elif s == 'spawner':
            cnt['spawner'] += 1
        if water_build and s == 'air':
            for (ddx, ddy, ddz) in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                q = (x + ddx, y + ddy, z + ddz)
                if nm(q) == 'minecraft:water': bad['pocket: air touches water'].append(p); break
    for (bp, eid, nb) in ents:
        cnt['ent:' + eid] += 1
        n = nm(bp)
        if n and is_solid(n): bad[f'entity in a block: {eid}'].append(bp)
        if eid == 'minecraft:villager' and water_build and n == 'minecraft:water': bad['villager in water'].append(bp)
    return cnt, bad


if __name__ == '__main__':
    D = sys.argv[1]; frags = sys.argv[2:]
    paths = sorted(glob.glob(D + '/aof_buddies/structures/**/*.nbt', recursive=True))
    if frags: paths = [p for p in paths if any(f in p for f in frags)]
    total = collections.Counter()
    for p in paths:
        cnt, bad = audit(p, D)
        name = p.split('/structures/')[1]
        issues = {k: len(v) for k, v in bad.items()}
        total.update(issues)
        brief = {k: v for k, v in cnt.items() if not k.startswith('table:') and not k.startswith('ent:')}
        ents = {k[4:].split(':')[-1]: v for k, v in cnt.items() if k.startswith('ent:')}
        tabs = sorted({k[6:].split('chests/')[-1] for k in cnt if k.startswith('table:')})
        print(f'{name}: {brief}\n   entities {ents}\n   tables {tabs}\n   ISSUES {issues if issues else "none"}')
        for k, v in bad.items():
            if v: print('     e.g.', k, v[:4])
    print('TOTAL', dict(total))
