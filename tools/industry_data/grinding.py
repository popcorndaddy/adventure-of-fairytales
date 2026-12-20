"""Writes the Crusher's grinding recipes (owner, 20 Dec: no dead ends; the Crusher grinds everything, not just ore).
Each gives more than the vanilla way where there is one, so the Crusher is worth building for its own sake.
Run from the repo root: python3 tools/industry_data/grinding.py"""
import json, os, glob

OUT = "industry-mod/res/data/aof_industry/recipes/crushing"

def item(i): return {"tag": i[1:]} if i.startswith("#") else {"item": i}

R = {
    # stone into rubble
    "cobblestone_to_gravel": ("#forge:cobblestone/normal", "minecraft:gravel", 1, 60),
    "stone_to_gravel": ("minecraft:stone", "minecraft:gravel", 1, 60),
    "gravel_to_sand": ("minecraft:gravel", "minecraft:sand", 1, 60),
    "sandstone_to_sand": ("minecraft:sandstone", "minecraft:sand", 4, 60),
    "red_sandstone_to_red_sand": ("minecraft:red_sandstone", "minecraft:red_sand", 4, 60),
    "clay_to_clay_balls": ("minecraft:clay", "minecraft:clay_ball", 4, 40),
    "glowstone_to_dust": ("minecraft:glowstone", "minecraft:glowstone_dust", 4, 60),
    "amethyst_block_to_shards": ("minecraft:amethyst_block", "minecraft:amethyst_shard", 4, 60),
    "wool_to_string": ("#minecraft:wool", "minecraft:string", 4, 40),
    # more than the vanilla way
    "bone_to_bone_meal": ("minecraft:bone", "minecraft:bone_meal", 5, 40),
    "blaze_rod_to_powder": ("minecraft:blaze_rod", "minecraft:blaze_powder", 3, 60),
    "sugar_cane_to_sugar": ("minecraft:sugar_cane", "minecraft:sugar", 2, 40),
}
FLOWERS = {  # vanilla gives 1 dye (2 for tall flowers); the Crusher gives double
    "dandelion": "yellow", "poppy": "red", "blue_orchid": "light_blue", "allium": "magenta", "azure_bluet": "light_gray",
    "red_tulip": "red", "orange_tulip": "orange", "white_tulip": "light_gray", "pink_tulip": "pink", "oxeye_daisy": "light_gray",
    "cornflower": "blue", "lily_of_the_valley": "white", "wither_rose": "black", "torchflower": "orange",
    "sunflower": "yellow", "lilac": "magenta", "rose_bush": "red", "peony": "pink", "pitcher_plant": "cyan",
}
TALL = {"sunflower", "lilac", "rose_bush", "peony", "pitcher_plant"}
for f, d in FLOWERS.items():
    R[f"{f}_to_dye"] = ("minecraft:" + f, f"minecraft:{d}_dye", 4 if f in TALL else 2, 40)
# ties to other mods, only when they are installed
MODS = {
    "wheat_to_flour": ("create", "minecraft:wheat", "create:wheat_flour", 2, 40),
    "netherrack_to_cinder_flour": ("create", "minecraft:netherrack", "create:cinder_flour", 1, 60),
    "honeycomb_to_wax": ("productivebees", "minecraft:honeycomb", "productivebees:wax", 2, 40),
}

def write(name, ing, res, n, t, mod=None):
    j = {}
    if mod: j["conditions"] = [{"type": "forge:mod_loaded", "modid": mod}]
    j |= {"type": "aof_industry:crushing", "inputs": [{"ingredient": item(ing), "count": 1}],
          "result": {"item": res} | ({"count": n} if n > 1 else {}), "time": t}
    with open(f"{OUT}/{name}.json", "w") as f: json.dump(j, f, indent=2); f.write("\n")

for p in glob.glob(f"{OUT}/grind_*.json"): os.remove(p)
for k, (i, r, n, t) in R.items(): write("grind_" + k, i, r, n, t)
for k, (m, i, r, n, t) in MODS.items(): write("grind_" + k, i, r, n, t, m)
print(len(R) + len(MODS), "recipes")
