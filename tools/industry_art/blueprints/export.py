"""Writes the ready-made Blueprints (buildings.py) as data files the mod reads:
industry-mod/res/data/aof_industry/recipes/blueprints/<name>.json, recipe type aof_industry:blueprint, so they reach every client
with the recipes (the Blueprint Table's Write list and JEI read them there).

Format, for pack makers adding their own:
  "type": "aof_industry:blueprint"
  "found": true for the ones only found in chests (never written at the table)
  "size": [x, y, z]
  "ground": optional, how many of the bottom layers go below the ground the Stake stands on (the Dock's basin)
  "palette": block states, "minecraft:oak_stairs[facing=east,half=bottom]"
  "blocks": runs of [palette index + 1, how many] (0 = leave as it is), x fastest, then z, then y
  "boats": optional, [{"pos": [x, y, z], "item": "minecraft:oak_boat", "yaw": 90}]
Run: python3 tools/industry_art/blueprints/export.py
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from buildings import BUILDINGS
from world import parse

FOUND = {'wizards_tower', 'great_hall', 'castle_keep', 'hilltop_chapel', 'clock_tower', 'nether_outpost', 'end_watch'}
OUT = os.path.join(os.path.dirname(__file__), '../../../industry-mod/res/data/aof_industry/recipes/blueprints')


def export(name, b):
    cells = {}
    for (x, y, z), s in b.b.items():
        n, p = parse(s)
        if n == 'minecraft:air': continue
        if n == 'minecraft:water' and p.get('level', '0') != '0': continue   # flowing water: the game makes it
        cells[(x, y, z)] = s
    xs = [k[0] for k in cells]; ys = [k[1] for k in cells]; zs = [k[2] for k in cells]
    ox, oy, oz = min(xs), min(ys), min(zs)
    sx, sy, sz = max(xs) - ox + 1, max(ys) - oy + 1, max(zs) - oz + 1
    palette, index, runs = [], {}, []
    for y in range(sy):
        for z in range(sz):
            for x in range(sx):
                s = cells.get((x + ox, y + oy, z + oz))
                v = 0
                if s:
                    if s not in index: index[s] = len(palette); palette.append(s)
                    v = index[s] + 1
                if runs and runs[-2] == v: runs[-1] += 1
                else: runs += [v, 1]
    out = {'type': 'aof_industry:blueprint', 'found': name in FOUND, 'size': [sx, sy, sz], 'palette': palette, 'blocks': runs}
    if oy < 0: out['ground'] = -oy
    boats = getattr(b, 'boats', None)
    if boats:
        out['boats'] = [{'pos': [x - ox, y - oy, z - oz], 'item': item, 'yaw': yaw} for x, y, z, item, yaw in boats]
    return out


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, fn in BUILDINGS.items():
        data = export(name, fn())
        with open(os.path.join(OUT, name + '.json'), 'w') as f:
            json.dump(data, f, separators=(',', ':'))
            f.write('\n')
        n = sum(data['blocks'][i + 1] for i in range(0, len(data['blocks']), 2) if data['blocks'][i])
        print(f"{name}: {data['size']} {n} blocks, {len(data['palette'])} states")


if __name__ == '__main__':
    main()
