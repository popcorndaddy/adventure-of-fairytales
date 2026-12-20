"""What the Sifter finds in loose ground (owner, 20 Dec: no dead ends). One find per block, picked by weight, or nothing.
Run from the repo root: python3 tools/industry_data/sifting_finds.py"""
import json, os

OUT = "industry-mod/res/data/aof_industry/recipes/sifting_finds"
def it(i): return {"tag": i[1:]} if i.startswith("#") else {"item": i}
TABLES = {
    "gravel": ("minecraft:gravel", 30, [("minecraft:flint", 35), ("minecraft:iron_nugget", 12), ("#forge:nuggets/copper", 8),
               ("minecraft:gold_nugget", 5), ("minecraft:wheat_seeds", 6), ("aof_industry:moonsilver_nugget", 2),
               ("mysticalagriculture:inferium_essence", 2, "mysticalagriculture"), ("mysticalagriculture:prosperity_shard", 1, "mysticalagriculture")]),
    "sand": ("#forge:sand/colorless", 35, [("minecraft:clay_ball", 20), ("minecraft:bone_meal", 10), ("minecraft:gold_nugget", 6),
               ("minecraft:melon_seeds", 4), ("minecraft:pumpkin_seeds", 4), ("minecraft:cactus", 2)]),
    "red_sand": ("#forge:sand/red", 35, [("minecraft:clay_ball", 14), ("minecraft:gold_nugget", 12), ("minecraft:dead_bush", 6),
               ("minecraft:cactus", 3), ("minecraft:raw_gold", 1)]),
    "soul_sand": ("minecraft:soul_sand", 35, [("minecraft:quartz", 25), ("minecraft:glowstone_dust", 20), ("minecraft:gold_nugget", 10),
               ("minecraft:nether_wart", 6), ("minecraft:blaze_powder", 3), ("minecraft:ghast_tear", 1)]),
}
os.makedirs(OUT, exist_ok=True)
for f in os.listdir(OUT): os.remove(f"{OUT}/{f}")
for name, (ing, nothing, finds) in TABLES.items():
    l = []
    for f in finds:
        d = {"item": it(f[0]), "weight": f[1]}
        if len(f) > 2: d["mod"] = f[2]
        l.append(d)
    with open(f"{OUT}/{name}.json", "w") as fh:
        json.dump({"type": "aof_industry:sifting_finds", "ingredient": it(ing), "nothing": nothing, "finds": l}, fh, indent=2); fh.write("\n")
print(len(TABLES), "tables")
